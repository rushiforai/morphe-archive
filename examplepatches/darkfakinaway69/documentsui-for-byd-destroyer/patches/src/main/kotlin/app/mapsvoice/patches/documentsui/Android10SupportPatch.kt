package app.mapsvoice.patches.documentsui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Google's Files (DocumentsUI, the "Files" that comes with Android) on Android 10. It is built for Android 12 and
// newer, as a system app. To run on Android 10, as an ordinary app, it needs:
//
// - The manifest: Android 10 as the minimum, storage access, and its own provider names. The car's own file picker
//   (com.android.documentsui) already uses the original ones, and Android refuses a second app with the same names.
// - Newer Android code replaced: see CALLS. Most of it is in Google's libraries, whose "is this Android 12?" checks
//   were compiled away.
// - Its own storage: Android opens the system's storage providers only to its own file picker, so the app would show
//   nothing. The extension's StorageProvider and DownloadsProvider take their place.
// - Android 12's wallpaper colors replaced with their default values: see SYSTEM_COLORS.

private const val PACKAGE = "com.google.android.documentsui"
private const val EXTENSION = "app.mapsvoice.extension.documentsui"
private const val COMPAT = "Lapp/mapsvoice/extension/documentsui/Android10;"
private const val SDK_LEVEL = "Lcom/android/modules/utils/build/SdkLevel;"
private const val INSETS = "Landroidx/core/view/WindowInsetsCompat;"
private const val INSETS_29 = "Landroidx/core/view/WindowInsetsCompat\$Impl29;"
private const val VERSION = "17"
private const val BUILD = 370401260

private val logger = Logger.getLogger("app.mapsvoice.patches.documentsui.Android10SupportPatch")

internal val COMPATIBILITY = Compatibility(
    name = "Files (Google DocumentsUI)",
    packageName = PACKAGE,
    description = "Only version $VERSION, build $BUILD (Android 12+, nodpi) is supported.",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x1A73E8,
    signatures = setOf("9a4b85344486ecf51ff805eb9d23179779beb7ec8191935aca67f0f409025297"),
    // Locked to one build: the version alone ("17") is the same for every Android 17 build.
    targets = listOf(
        // minSdk is the patched app's, not the original's (31), so that Morphe offers it on Android 10. Morphe's
        // --validate reports the difference as an error; it is meant.
        AppTarget(version = VERSION, versionCode = BUILD, minSdk = 29, description = "Build $BUILD"),
    ),
)

/** Provider names (authorities): the original, and the patched app's. */
private val AUTHORITIES = mapOf(
    // The app's own. The car's file picker has these.
    "com.android.documentsui.archives" to "$PACKAGE.archives",
    "com.android.documentsui.lastAccessed" to "$PACKAGE.lastAccessed",
    "com.android.documentsui.pickCountRecord" to "$PACKAGE.pickCountRecord",
    // The system's, closed to ordinary apps: the extension's instead.
    "com.android.externalstorage.documents" to "$PACKAGE.externalstorage",
    "com.android.providers.downloads.documents" to "$PACKAGE.downloads",
)

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val URI = "Landroid/net/Uri;"
private const val NODE = "Landroid/view/accessibility/AccessibilityNodeInfo;"
private const val ACTION = "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;"
private const val WINDOW_UTILS = "Lcom/google/android/material/internal/WindowUtils\$Api30Impl;"

/** Calls to replace: the original to the extension's method that takes the object itself as its first parameter. */
private val CALLS: Map<String, String> = mapOf(
    // Java, Android 11.
    "Ljava/util/List;->of($OBJECT)Ljava/util/List;" to "of($OBJECT)Ljava/util/List;",
    "Ljava/util/List;->of($OBJECT$OBJECT)Ljava/util/List;" to "of($OBJECT$OBJECT)Ljava/util/List;",
    "Ljava/util/List;->of([$OBJECT)Ljava/util/List;" to "of([$OBJECT)Ljava/util/List;",
    "Ljava/util/Map;->of($OBJECT$OBJECT$OBJECT$OBJECT)Ljava/util/Map;" to
        "of($OBJECT$OBJECT$OBJECT$OBJECT)Ljava/util/Map;",
    "Ljava/util/Set;->of($OBJECT$OBJECT$OBJECT$OBJECT)Ljava/util/Set;" to
        "setOf($OBJECT$OBJECT$OBJECT$OBJECT)Ljava/util/Set;",
    // Android 11 to 13.
    "Landroid/content/res/TypedArray;->close()V" to "close(Landroid/content/res/TypedArray;)V",
    "Landroid/graphics/Outline;->setPath(Landroid/graphics/Path;)V" to
        "setPath(Landroid/graphics/Outline;Landroid/graphics/Path;)V",
    "Landroid/view/Display;->getRoundedCorner(I)Landroid/view/RoundedCorner;" to
        "getRoundedCorner(Landroid/view/Display;I)Landroid/view/RoundedCorner;",
    "Landroid/view/WindowInsets;->getRoundedCorner(I)Landroid/view/RoundedCorner;" to
        "getRoundedCorner(Landroid/view/WindowInsets;I)Landroid/view/RoundedCorner;",
    "Landroid/view/View;->getStateDescription()$TEXT" to "getStateDescription(Landroid/view/View;)$TEXT",
    "Landroid/view/View;->setStateDescription($TEXT)V" to "setStateDescription(Landroid/view/View;$TEXT)V",
    "$NODE->getStateDescription()$TEXT" to "getStateDescription($NODE)$TEXT",
    "$NODE->setStateDescription($TEXT)V" to "setStateDescription($NODE$TEXT)V",
    "Landroid/view/Window;->setDecorFitsSystemWindows(Z)V" to "setDecorFitsSystemWindows(Landroid/view/Window;Z)V",
    "Landroid/view/Window;->getInsetsController()Landroid/view/WindowInsetsController;" to
        "getInsetsController(Landroid/view/Window;)Landroid/view/WindowInsetsController;",
    "Landroid/view/WindowInsets;->isVisible(I)Z" to "isVisible(Landroid/view/WindowInsets;I)Z",
    "$WINDOW_UTILS->getCurrentWindowBounds(Landroid/view/WindowManager;)Landroid/graphics/Rect;" to
        "getCurrentWindowBounds(Landroid/view/WindowManager;)Landroid/graphics/Rect;",
    "Landroid/os/ext/SdkExtensions;->getExtensionVersion(I)I" to "getExtensionVersion(I)I",
    "Landroid/content/Intent;->getParcelableArrayListExtra(${STRING}Ljava/lang/Class;)Ljava/util/ArrayList;" to
        "getParcelableArrayListExtra(Landroid/content/Intent;${STRING}Ljava/lang/Class;)Ljava/util/ArrayList;",
    "Landroid/provider/DocumentsContract;->buildDocumentUriAsUser($STRING${STRING}Landroid/os/UserHandle;)$URI" to
        "buildDocumentUriAsUser($STRING${STRING}Landroid/os/UserHandle;)$URI",
    // Only for system apps: Android stops an ordinary app that calls these.
    "Landroid/content/ContentResolver;->getCache($URI)Landroid/os/Bundle;" to
        "getCache(Landroid/content/ContentResolver;$URI)Landroid/os/Bundle;",
    "Landroid/content/ContentResolver;->putCache(${URI}Landroid/os/Bundle;)V" to
        "putCache(Landroid/content/ContentResolver;${URI}Landroid/os/Bundle;)V",
    "Landroid/content/ContentProviderClient;->setDetectNotResponding(J)V" to
        "setDetectNotResponding(Landroid/content/ContentProviderClient;J)V",
    "Landroid/content/ContentProviderClient;->setDetectNotRespondingOnCancel(JJ)V" to
        "setDetectNotRespondingOnCancel(Landroid/content/ContentProviderClient;JJ)V",
)

/** Fields to read through the extension. */
private val FIELDS: Map<String, String> = mapOf(
    "Landroid/content/res/Configuration;->fontWeightAdjustment:I" to
        "fontWeightAdjustment(Landroid/content/res/Configuration;)I",
    "$ACTION->ACTION_PRESS_AND_HOLD:$ACTION" to "pressAndHold()$ACTION",
    "$ACTION->ACTION_IME_ENTER:$ACTION" to "imeEnter()$ACTION",
)

private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_STATIC,
    Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_STATIC_RANGE,
)

private val FIELD_READS = setOf(Opcode.IGET, Opcode.SGET_OBJECT)

private fun method(type: String, name: String, vararg parameters: String): MutableMethod =
    mutableClassDefBy(type).methods.firstOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters.toList()
    } ?: throw PatchException("Android 10 support: no $type->$name(${parameters.joinToString("")})")

/** Sends every call in CALLS and field in FIELDS to the extension. */
private fun replaceNewerAndroidCode() {
    fun Method.targets() = implementation?.instructions?.withIndex()?.mapNotNull { (index, instruction) ->
        val target = when (instruction.opcode) {
            in INVOKES -> CALLS[instruction.getReference<MethodReference>().toString()]
            in FIELD_READS -> FIELDS[instruction.getReference<FieldReference>().toString()]
            else -> null
        }
        target?.let { index to it }
    }.orEmpty()

    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        // The extension itself uses the newer code, after checking the Android version.
        if (classDef.type.startsWith("Lapp/mapsvoice/extension/")) return@classDefForEach
        classDef.methods.filter { it.targets().isNotEmpty() }.forEach { found += classDef.type to it }
    }

    val used = mutableSetOf<String>()
    var replaced = 0
    for ((type, original) in found) {
        val method = method(type, original.name, *original.parameterTypes.map(CharSequence::toString).toTypedArray())
        // Last first: a field read becomes two instructions, which moves the ones after it.
        for ((index, target) in method.targets().reversed()) {
            when (val instruction = method.getInstruction(index)) {
                is Instruction35c -> {
                    val registers = listOf(
                        instruction.registerC, instruction.registerD, instruction.registerE,
                        instruction.registerF, instruction.registerG,
                    ).take(instruction.registerCount).joinToString { "v$it" }
                    method.replaceInstruction(index, "invoke-static { $registers }, $COMPAT->$target")
                }

                is Instruction3rc -> {
                    val last = instruction.startRegister + instruction.registerCount - 1
                    method.replaceInstruction(
                        index, "invoke-static/range { v${instruction.startRegister} .. v$last }, $COMPAT->$target",
                    )
                }

                is TwoRegisterInstruction -> {
                    val (value, owner) = instruction.registerA to instruction.registerB
                    method.replaceInstruction(index, "invoke-static { v$owner }, $COMPAT->$target")
                    method.addInstruction(index + 1, "move-result v$value")
                }

                is OneRegisterInstruction -> {
                    val value = instruction.registerA
                    method.replaceInstruction(index, "invoke-static { }, $COMPAT->$target")
                    method.addInstruction(index + 1, "move-result-object v$value")
                }

                else -> throw PatchException("Android 10 support: unexpected ${instruction.opcode} in $method")
            }
            used += target
            replaced++
        }
    }
    val unused = (CALLS.values + FIELDS.values) - used
    if (unused.isNotEmpty()) throw PatchException("Android 10 support: not found in the app: $unused")
    logger.info("Android 10 support: $replaced uses of newer Android code replaced")
}

/** On Android older than the one [check] asks about, [method] returns at once ([result]: how). */
private fun skipBefore(check: String, method: MutableMethod, result: String) {
    val (target, start) = if (method.implementation!!.registerCount > method.parameterRegisters()) {
        method to 0
    } else {
        method.addFreeRegisters(1)
    }
    val free = if (start == 0) 0 else method.implementation!!.registerCount
    target.addInstructionsWithLabels(
        start,
        """
            invoke-static { }, $COMPAT->$check()Z
            move-result v$free
            if-eqz v$free, :newer
            $result
        """,
        ExternalLabel("newer", target.getInstruction(start)),
    )
}

private fun Method.parameterRegisters() = parameterTypes.sumOf { type ->
    (if (type.toString() == "J" || type.toString() == "D") 2 else 1).toInt()
} + if (accessFlags and 0x8 != 0) 0 else 1

/** Library code without a single call to replace. */
private fun fixLibraries() {
    // Window insets (status and navigation bar sizes): the library's own Android 10 version is still in the app, but
    // nothing picks it any more.
    method(INSETS, "<init>", "Landroid/view/WindowInsets;").apply {
        val start = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT } + 1
        addInstructionsWithLabels(
            start,
            """
                invoke-static { }, $COMPAT->beforeAndroid11()Z
                move-result v0
                if-eqz v0, :newer
                new-instance v0, $INSETS_29
                invoke-direct { v0, p0, p1 }, $INSETS_29-><init>(${INSETS}Landroid/view/WindowInsets;)V
                iput-object v0, p0, $INSETS->mImpl:Landroidx/core/view/WindowInsetsCompat${'$'}Impl;
                return-void
            """,
            ExternalLabel("newer", getInstruction(start)),
        )
    }
    // Only the Android 10 version asks this, and the app's copy always throws. Null: no answer, which it allows.
    method("Landroidx/core/view/WindowInsetsCompat\$Impl20;", "getVisibleInsets", "Landroid/view/View;")
        .returnEarly(null as Void?)

    // Moving with the keyboard as it slides in.
    skipBefore(
        "beforeAndroid11",
        method(
            "Landroidx/core/view/WindowInsetsAnimationCompat;", "setCallback",
            "Landroid/view/View;", "Landroidx/core/view/WindowInsetsAnimationCompat\$Callback;",
        ),
        "return-void",
    )
    // Changing the app's colors while it runs.
    skipBefore(
        "beforeAndroid11",
        method(
            "Lcom/google/android/material/color/ResourcesLoaderUtils;", "addResourcesLoaderToContext",
            "Landroid/content/Context;", "Ljava/util/Map;",
        ),
        "const/4 v0, 0x0\nreturn v0",
    )
    // Reading a system font's file. Null: use the font as it is.
    skipBefore(
        "beforeAndroid12",
        method("Landroidx/core/graphics/TypefaceCompat;", "guessPrimaryFont", "Landroid/graphics/Typeface;"),
        "const/4 v0, 0x0\nreturn-object v0",
    )
    // What a screen reader says for a check box.
    skipBefore(
        "beforeAndroid11",
        method("Lcom/google/android/material/checkbox/MaterialCheckBox;", "setDefaultStateDescription"),
        "return-void",
    )
}

private fun fixApp() {
    // First of all in the app.
    method("Lcom/android/documentsui/DocumentsApplication;", "<clinit>")
        .addInstruction(0, "invoke-static { }, $COMPAT->allowHiddenMethods()V")
    method("Lcom/android/documentsui/DocumentsApplication;", "onCreate")
        .addInstruction(0, "invoke-static/range { p0 .. p0 }, $COMPAT->onCreate(Landroid/app/Application;)V")

    // The app's own version checks; "Android 11" and "Android 12" always said yes. Always no: the code for older
    // Android works everywhere, and the newer code also needs permissions only system apps get.
    for (version in listOf("R", "S", "T", "U", "V", "B")) method(SDK_LEVEL, "isAtLeast$version").returnEarly(false)

    // Usage statistics for Google, through Android 11 code.
    val statistics = mutableClassDefBy("Lcom/android/documentsui/DocumentsStatsLog;").methods.filter { it.name == "write" }
    if (statistics.isEmpty()) throw PatchException("Android 10 support: no usage statistics")
    statistics.forEach { it.returnEarly() }

    // Leave out the storage providers of other apps: they are closed to this one, and trying stops the app.
    method(
        "Lcom/android/documentsui/roots/ProvidersCache;", "loadRootsForAuthority",
        "Lcom/android/documentsui/roots/ProvidersCache\$UserAuthority;", "Z",
    ).apply {
        val call = instructions.indexOfFirst {
            it.getReference<MethodReference>()?.name == "resolveContentProvider"
        }
        if (call < 0) throw PatchException("Android 10 support: no provider lookup in $this")
        val provider = getInstruction<OneRegisterInstruction>(call + 1).registerA
        val type = "Landroid/content/pm/ProviderInfo;"
        addInstruction(call + 2, "invoke-static/range { v$provider .. v$provider }, $COMPAT->readable($type)$type")
        addInstruction(call + 3, "move-result-object v$provider")
    }
}

private fun fixManifest() = resourceXml("AndroidManifest.xml").use { manifest ->
    val sdk = manifest.elements("uses-sdk").firstOrNull() ?: manifest.root.insertChild(0, "uses-sdk")
    sdk.setAttribute("android:minSdkVersion", "29")
    // Android 10's rules: with a newer target, Android 11 and newer would block reading storage by path.
    sdk.setAttribute("android:targetSdkVersion", "29")

    for (permission in listOf("READ_EXTERNAL_STORAGE", "WRITE_EXTERNAL_STORAGE", "REQUEST_INSTALL_PACKAGES")) {
        manifest.root.appendChild("uses-permission") { setAttribute("android:name", "android.permission.$permission") }
    }

    for (provider in manifest.elements("provider")) {
        val name = provider.attribute("android:authorities") ?: continue
        AUTHORITIES[name]?.let { provider.setAttribute("android:authorities", it) }
    }

    val application = manifest.elements("application").first()
    application.setAttribute("android:requestLegacyExternalStorage", "true")
    for ((name, authority) in listOf("StorageProvider" to "externalstorage", "DownloadsProvider" to "downloads")) {
        application.appendChild("provider") {
            setAttribute("android:name", "$EXTENSION.$name")
            setAttribute("android:authorities", "$PACKAGE.$authority")
            // As Android requires of every storage provider. The app itself needs no permission for its own.
            setAttribute("android:exported", "true")
            setAttribute("android:grantUriPermissions", "true")
            setAttribute("android:permission", "android.permission.MANAGE_DOCUMENTS")
            appendChild("intent-filter") {
                appendChild("action") { setAttribute("android:name", "android.content.action.DOCUMENTS_PROVIDER") }
            }
        }
    }
}

private const val COLOR_PREFIX = "@android:color/"

private fun fixResources() {
    // The place the app opens on.
    resourceXml("res/values/strings.xml").use { strings ->
        val start = strings.resource("default_root_uri")
        val old = AUTHORITIES.keys.firstOrNull { start.text.orEmpty().contains(it) }
            ?: throw PatchException("Android 10 support: unexpected start folder ${start.text}")
        start.text = start.text.orEmpty().replace(old, AUTHORITIES.getValue(old))
    }

    var colors = 0
    fun color(reference: String?, tone: String? = null): String? {
        val name = reference?.takeIf { it.startsWith(COLOR_PREFIX + "system_") }?.removePrefix(COLOR_PREFIX) ?: return null
        val key = if (tone == null) name else name + "@" + tone.toFloat().toInt()
        colors++
        return SYSTEM_COLORS[key] ?: throw PatchException("Android 10 support: no value for the color $key")
    }
    for (path in listOf("values/colors", "values-night/colors", "values/styles", "values-night/styles")) {
        resourceXml("res/$path.xml").use { file ->
            for (element in file.elements()) color(element.text)?.let { element.text = it }
        }
    }
    for (path in listDecodableFiles("res/color/m3_ref_palette_dynamic_*.xml")) {
        resourceXml(path).use { file ->
            for (item in file.elements("item")) {
                val value = color(item.attribute("android:color"), item.attribute("android:lStar")) ?: continue
                item.setAttribute("android:color", value)
                item.removeAttribute("android:lStar")
            }
        }
    }
    if (colors == 0) throw PatchException("Android 10 support: no Android 12 colors found")
    logger.info("Android 10 support: $colors Android 12 colors replaced")
}

@Suppress("unused")
val android10SupportPatch = patch(
    name = "Android 10 support",
    description = "Runs Google's Files (made for Android 12 and newer) on Android 10, as an ordinary app beside the " +
        "system's file picker, with internal storage, Downloads, SD cards and USB drives.",
) {
    compatibleWith(COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        fixManifest()
        fixResources()
        replaceStrings(AUTHORITIES.map { (old, new) -> string(old) to new })
        replaceNewerAndroidCode()
        fixLibraries()
        fixApp()
    }
}
