// patches/src/main/kotlin/app/zaxor/patches/line/LinePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 9 Non-Root Policy-Clean Patches for LINE X0R
// GPL-3.0 credits: andrewliang25/morphe-patches (e3f2a01), uta-a/linimal (4be7cd1), MorpheApp

package app.zaxor.patches.line

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.line.shared.LineConstants.CATEGORY_ADS
import app.zaxor.patches.line.shared.LineConstants.CATEGORY_SETTINGS
import app.zaxor.patches.line.shared.LineConstants.CATEGORY_SYSTEM
import app.zaxor.patches.line.shared.LineConstants.CATEGORY_UI
import app.zaxor.patches.line.shared.LineConstants.COMPATIBILITY_LINE
import app.zaxor.patches.line.shared.LineConstants.CORE_CLASS
import app.zaxor.patches.line.shared.LineConstants.EXTENSION_FILE
import app.zaxor.patches.line.shared.LineConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.line.shared.LineFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val LN_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun lnLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveLineAppOnCreate(): MutableMethod {
    val target = "Ljp/naver/line/android/LineApplication;"
    if (classDefByOrNull(target) != null) {
        val mut = mutableClassDefBy(target)
        val existing = mut.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        if (existing != null) return existing
        val superType = mut.superclass ?: "Landroid/app/Application;"
        val synth = ImmutableMethod(
            mut.type, "onCreate", emptyList(), "V", AccessFlags.PUBLIC.value,
            null, null, MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(0, "invoke-super { p0 }, $superType->onCreate()V\nreturn-void")
        }
        mut.methods.add(synth)
        return mut.methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    }
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null && cls.superclass == "Landroid/app/Application;" &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) fallback = cls
    }
    val chosen = fallback ?: throw PatchException("LINE X0R: Could not locate LineApplication.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

private fun resolveLineBootstrap(): MutableMethod {
    val onCreate = resolveLineAppOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Application;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markLineFeatureApplied(featureId: String) {
    val boot = resolveLineBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// Zero-R8 Structural Fingerprints
internal object LnSettingTextNewBadgeFingerprint : Fingerprint(
    name = "setNewBadgeVisible",
    returnType = "V",
    parameters = listOf("Z"),
    custom = { _, cls -> cls.type.endsWith("LineUserSettingTextItemView;") },
)

internal object LnSettingSwitchNewBadgeFingerprint : Fingerprint(
    name = "setIsNewMarkVisible",
    returnType = "V",
    parameters = listOf("Z"),
    custom = { _, cls -> cls.type.endsWith("LineUserSettingSwitchItemView;") },
)

// 1. Settings Hub
@Suppress("unused")
val lineSettingsMenuPatch = patch(
    name = "LINE X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles & hook diagnostics) with floating X0R pill and zaxor-line://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveLineBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-line", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Hide LINE & OpenChat Ad Views (Safe /range helper preserving super.onAttachedToWindow)
@Suppress("unused")
val lineHideAdViewsPatch = patch(
    name = "Hide LINE & OpenChat ad views",
    description = "Hides LadAdView and LyadAdView containers cleanly without skipping View lifecycle hooks. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_ADS)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markLineFeatureApplied(LineFeatureId.HIDE_AD_VIEWS)
        val matched = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.endsWith("LadAdView;") || cls.type.endsWith("LyadAdView;")) matched += cls.type
        }
        for (clsType in matched) {
            val mut = mutableClassDefBy(clsType)
            mut.methods.firstOrNull { it.name == "onAttachedToWindow" && it.returnType == "V" }?.let { m ->
                m.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $CORE_CLASS->hideAdViewIfActive(Ljava/lang/Object;)V",
                )
            }
        }
    }
}

// 4. Block Analytics & Telemetry
@Suppress("unused")
val lineBlockAnalyticsPatch = patch(
    name = "Block analytics & telemetry",
    description = "Strips AD_ID / AdServices permissions and deactivates Firebase Analytics telemetry.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_ADS)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markLineFeatureApplied(LineFeatureId.BLOCK_ANALYTICS)
        document("AndroidManifest.xml").use { doc ->
            val perms = setOf(
                "com.google.android.gms.permission.AD_ID",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            )
            val nodes = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("android:name") in perms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 4. Hide New Item Badges
@Suppress("unused")
val lineHideNewBadgesPatch = patch(
    name = "Hide green dots & N badges",
    description = "Suppresses green dots and N feature badges on settings rows and navigation bars. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_UI)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markLineFeatureApplied(LineFeatureId.HIDE_NEW_BADGES)
        for (fp in listOf(LnSettingTextNewBadgeFingerprint, LnSettingSwitchNewBadgeFingerprint)) {
            fp.methodOrNull?.let { m ->
                m.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $CORE_CLASS->overrideNewBadgeVisible(Z)Z
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
    }
}

// 5–7. AMOLED, 120Hz, Privacy Curtain
@Suppress("unused")
val lineAmoledNightComfortPatch = patch(
    name = "AMOLED Black & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_UI)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markLineFeatureApplied(LineFeatureId.AMOLED_NIGHT_COMFORT) }
}

@Suppress("unused")
val lineHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode for silky chat scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_UI)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markLineFeatureApplied(LineFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val linePrivacyCurtainPatch = patch(
    name = "Recents privacy curtain (FLAG_SECURE)",
    description = "Opt-in FLAG_SECURE screen curtain hiding LINE chats in Android Recents and screen shares.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_ADS)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markLineFeatureApplied(LineFeatureId.PRIVACY_CURTAIN) }
}

// 17. Custom App Name
@Suppress("unused")
val lineCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of LINE.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_SYSTEM)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "LINE X0R",
        title = "Custom app name",
        description = "Launcher display name (default: LINE X0R).",
    )

    execute {
        markLineFeatureApplied(LineFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "LINE X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 18. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val lineChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs LINE X0R alongside official LINE by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LINE)
    category(CATEGORY_SYSTEM)
    dependsOn(lineSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "jp.naver.line.android.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: jp.naver.line.android.x0r).",
    )

    execute {
        markLineFeatureApplied(LineFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "jp.naver.line.android.x0r"
        if (!LN_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }
            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
