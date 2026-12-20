package app.laftel.patches.misc.clone

import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.extension.MainApplicationOnCreateFingerprint
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element
import java.io.File

private const val EXTENSION_CLASS = "Lapp/laftel/extension/clone/CloneApp;"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private const val DEFAULT_PACKAGE_NAME = "laftel.net.laftel.clone"
private const val DEFAULT_APP_NAME = "라프텔 클론"

/** Java-style package name with at least two segments, as Android requires. */
private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

/**
 * Legacy launcher bitmaps of every density (ic_launcher, ic_launcher_round). Android 8+ uses the
 * adaptive icons instead; these stay for completeness. ic_launcher_foreground is left alone: the
 * Android 12+ splash screen (`SplashTheme` windowSplashScreenAnimatedIcon) shows it without an inset.
 */
private val LAUNCHER_BITMAP_REGEX = Regex("^res/mipmap-[^/]+/ic_launcher(_round)?\\.png$")

/** The xxxhdpi launcher bitmap, whose folder receives the new icon resource. */
private val XXXHDPI_LAUNCHER_REGEX = Regex("^(res/mipmap-xxxhdpi[^/]*)/ic_launcher\\.png$")

/** New mipmap that holds the custom image (one density: Android scales it down). */
private const val CUSTOM_ICON_NAME = "laftel_patches_clone_icon"

/** Upper bound for the icon file. Every launcher bitmap is a copy, and launchers decode it whole. */
private const val MAX_ICON_BYTES = 1024 * 1024

/** Adaptive icons (API 26+): mipmap-anydpi-v26/ic_launcher.xml and ic_launcher_round.xml. */
private val LAUNCHER_ADAPTIVE_REGEX = Regex("^res/mipmap-anydpi[^/]*/ic_launcher(_round)?\\.xml$")

/**
 * Adaptive icon for a custom image. The image goes in [CUSTOM_ICON_NAME], inset by 1/6 on each
 * side so it fills the 72dp visible area of the 108dp layer (like a legacy icon). The launcher
 * mask (circle, squircle) then trims only its corners. Background: the app's own white
 * `ic_launcher_background`, seen through transparent pixels.
 */
private val ADAPTIVE_ICON_XML = """
    <?xml version="1.0" encoding="utf-8"?>
    <adaptive-icon xmlns:android="$ANDROID_NS">
        <background android:drawable="@color/ic_launcher_background" />
        <foreground>
            <inset android:drawable="@mipmap/$CUSTOM_ICON_NAME" android:inset="16.667%" />
        </foreground>
    </adaptive-icon>
""".trimIndent()

/**
 * Manifest elements whose `android:name` is a permission name, not a class name. Class names
 * (`laftel.net.laftel.MainActivity`, ...) must keep the original package: the dex is unchanged.
 */
private val PERMISSION_TAGS = setOf(
    "permission",
    "permission-group",
    "permission-tree",
    "uses-permission",
    "uses-permission-sdk-23",
)

/** Attributes that may name a permission defined by the app. */
private val PERMISSION_ATTRIBUTES = listOf("permission", "readPermission", "writePermission")

@Suppress("unused")
val cloneAppPatch = patch(
    name = "Clone app",
    description = "패키지명을 바꿔 원본 라프텔 앱과 함께 설치할 수 있는 클론 앱을 만듭니다. " +
        "앱 이름, 아이콘, 패키지명을 정할 수 있습니다. " +
        "주의: 클론 앱에서는 Google Play 인앱 결제를 할 수 없습니다. 멤버십 구매·변경·해지는 원본 라프텔 앱에서 하세요. " +
        "Google·카카오·Facebook 계정으로 로그인하지 못할 수 있습니다. " +
        "푸시 알림이 오지 않을 수 있습니다. " +
        "클론 앱을 처음 실행하면 이 내용을 알려 줍니다. " +
        "로그인, 설정, 다운로드한 에피소드는 원본 앱과 따로 저장됩니다.",
    // Off by default: changes the app identity (separate data, no in-app purchases).
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch)

    val packageName by stringOption(
        key = "packageName",
        default = DEFAULT_PACKAGE_NAME,
        values = mapOf("기본값" to DEFAULT_PACKAGE_NAME),
        title = "패키지명",
        description = "클론 앱의 패키지명입니다. 원본(laftel.net.laftel)과 달라야 하며, " +
            "영문자로 시작하는 마디를 점으로 이어 씁니다(예: $DEFAULT_PACKAGE_NAME). " +
            "같은 패키지명으로 다시 패치해야 클론 앱을 업데이트할 수 있습니다.",
        required = true,
        validator = { it != null && it.matches(PACKAGE_NAME_REGEX) && it != COMPATIBILITY_LAFTEL.packageName },
    )

    val appName by stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        values = mapOf("기본값" to DEFAULT_APP_NAME),
        title = "앱 이름",
        description = "홈 화면과 최근 앱 목록에 보이는 클론 앱의 이름입니다.",
        required = true,
        // A leading @ or ? would be read as a resource reference.
        validator = { it != null && it.isNotBlank() && it.trim().length <= 50 && it.trim()[0] !in "@?" },
    )

    val iconPath by imageOption(
        key = "iconPath",
        default = null,
        title = "앱 아이콘",
        description = "클론 앱의 아이콘으로 쓸 이미지입니다. 비워 두면 원본 아이콘을 씁니다. " +
            "512×512 정사각형 이미지를 권장하며, 파일 크기는 1MB 이하여야 합니다. " +
            "홈 화면의 아이콘 모양(원형 등)에 따라 모서리가 잘릴 수 있습니다. 앱을 열 때 보이는 시작 화면의 로고는 바뀌지 않습니다.",
        required = false,
        allowedExtensions = listOf("png", "jpg", "jpeg", "webp"),
        recommendedSize = ImageSize(512, 512),
        validator = { it.isNullOrBlank() || File(it).let { file -> file.isFile && file.length() in 1..MAX_ICON_BYTES } },
    )

    execute {
        val originalPackage = packageMetadata.packageName
        val newPackage = packageName!!
        if (newPackage == originalPackage) {
            throw PatchException("The clone package name must differ from $originalPackage")
        }
        val label = appName!!.trim()

        renameManifest(originalPackage, newPackage, label)

        iconPath?.takeIf { it.isNotBlank() }?.let { replaceLauncherIcon(File(it)) }

        // react-native-keys reads BuildConfig by the runtime package name. The class keeps its
        // original name, so point the lookup back at it before Class.forName.
        KeysModuleGetPublicKeysFingerprint.let { fingerprint ->
            val forNameIndex = fingerprint.instructionMatches[1].index
            val register = when (val call = fingerprint.method.getInstruction(forNameIndex)) {
                is FiveRegisterInstruction -> call.registerC
                is RegisterRangeInstruction -> call.startRegister
                else -> throw PatchException("Unexpected Class.forName call: $call")
            }
            fingerprint.method.addInstructions(
                forNameIndex,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getBuildConfigClassName(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }

        // Runs after Utils.setContext: the shared extension patch inserts that at index 0 in its
        // finalize, which comes after every execute.
        MainApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { }, $EXTENSION_CLASS->onApplicationCreate()V",
        )
    }
}

/**
 * Gives the app a new package name so it installs next to the original.
 *
 * - `manifest@package`: the patcher sees the change when it rebuilds the resources and renames the
 *   resource table package too, so `getIdentifier(name, type, getPackageName())` keeps working.
 * - Provider authorities and the app's own permission must be unique on the device, otherwise the
 *   install fails (INSTALL_FAILED_CONFLICTING_PROVIDER / DUPLICATE_PERMISSION). The app builds them
 *   at runtime from `getPackageName()` (no hard-coded `laftel.net.laftel` string in the dex,
 *   findings 2026-12-19-clone-app), so the manifest is the only place to change.
 * - Intent filter hosts built from the package name (Facebook Login `fbconnect://cct.<package>`)
 *   follow the new name.
 * - Labels that use the app name become the literal [label].
 */
private fun renameManifest(originalPackage: String, newPackage: String, label: String) {
    val prefix = "$originalPackage."
    fun rename(value: String) = if (value.startsWith(prefix)) newPackage + "." + value.removePrefix(prefix) else value

    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        if (manifest.getAttribute("package") != originalPackage) {
            throw PatchException("Unexpected manifest package: ${manifest.getAttribute("package")}")
        }
        manifest.setAttribute("package", newPackage)

        val application = document.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("No application element in the manifest")
        val appLabel = application.getAttribute("android:label")

        var authorities = 0
        var permissions = 0
        var labels = 0
        val elements = document.getElementsByTagName("*")
        for (i in 0 until elements.length) {
            val element = elements.item(i) as Element

            element.getAttributeNode("android:authorities")?.let { attribute ->
                val renamed = attribute.value.split(';').joinToString(";") { rename(it) }
                if (renamed != attribute.value) {
                    attribute.value = renamed
                    authorities++
                }
            }

            val permissionAttributes = PERMISSION_ATTRIBUTES.toMutableList()
            if (element.tagName in PERMISSION_TAGS) permissionAttributes += "name"
            for (name in permissionAttributes) {
                val attribute = element.getAttributeNode("android:$name") ?: continue
                val renamed = rename(attribute.value)
                if (renamed != attribute.value) {
                    attribute.value = renamed
                    if (element.tagName == "permission") permissions++
                }
            }

            // Facebook Login returns to fbconnect://cct.<getPackageName()> (CustomTabUtils).
            element.getAttributeNode("android:host")?.let { attribute ->
                if (attribute.value.endsWith(".$originalPackage")) {
                    attribute.value = attribute.value.removeSuffix(originalPackage) + newPackage
                }
            }

            element.getAttributeNode("android:label")?.let { attribute ->
                if (appLabel.isNotEmpty() && attribute.value == appLabel) {
                    attribute.value = label
                    labels++
                }
            }
        }

        // Fail loudly if the manifest layout changed: a clone with a clashing provider cannot install.
        if (authorities == 0) throw PatchException("No provider authority starts with $prefix")
        // The app defines DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION (androidx core). A second app
        // defining it with another key fails to install (INSTALL_FAILED_DUPLICATE_PERMISSION).
        if (permissions == 0) throw PatchException("No <permission> name starts with $prefix")
        if (labels == 0) throw PatchException("No label uses the application label $appLabel")
    }
}

/**
 * Adds [image] as the new mipmap [CUSTOM_ICON_NAME], points the adaptive icons at it and writes it
 * over the legacy launcher bitmaps.
 */
private fun replaceLauncherIcon(image: File) {
    if (!image.isFile) throw PatchException("Icon image not found: $image")
    if (image.length() > MAX_ICON_BYTES) throw PatchException("Icon image is larger than 1 MB: $image")

    val files = listDecodableFiles("res/**")
    val bitmaps = files.filter { it.matches(LAUNCHER_BITMAP_REGEX) }
    val adaptive = files.filter { it.matches(LAUNCHER_ADAPTIVE_REGEX) }
    val iconFolder = files.firstNotNullOfOrNull { XXXHDPI_LAUNCHER_REGEX.matchEntire(it)?.groupValues?.get(1) }
    if (bitmaps.isEmpty() || adaptive.isEmpty() || iconFolder == null) {
        throw PatchException("Launcher icon resources not found (bitmaps: $bitmaps, adaptive: $adaptive)")
    }

    // The bytes are copied as they are. Android decodes the file by its content, not its
    // extension, so JPEG and WebP images work in a .png entry.
    image.copyTo(resourceFile("$iconFolder/$CUSTOM_ICON_NAME.png", false), overwrite = true)
    bitmaps.forEach { image.copyTo(resourceFile(it, false), overwrite = true) }
    adaptive.forEach { resourceFile(it, false).writeText(ADAPTIVE_ICON_XML) }
}
