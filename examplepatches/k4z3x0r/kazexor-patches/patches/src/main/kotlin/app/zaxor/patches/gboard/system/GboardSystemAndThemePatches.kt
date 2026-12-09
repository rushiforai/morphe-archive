// patches/src/main/kotlin/app/zaxor/patches/gboard/system/GboardSystemAndThemePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Gboard Haptics, AMOLED Themes, Hub & Clone patches (10 patches)

package app.zaxor.patches.gboard.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.gboard.settings.gboardSettingsMenuPatch
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_HAPTICS
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_SYSTEM
import app.zaxor.patches.gboard.shared.GboardConstants.COMPATIBILITY_GBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.EXTENSION_PREFIX
import app.zaxor.patches.gboard.shared.GboardConstants.HOOKS_CLASS
import app.zaxor.patches.gboard.shared.GboardConstants.PACKAGE_NAME
import app.zaxor.patches.gboard.shared.GboardFeatureId
import app.zaxor.patches.gboard.shared.ensureGboardFlagEngineHooked
import app.zaxor.patches.gboard.shared.gbContainsAllStrings
import app.zaxor.patches.gboard.shared.gbIntLiteral
import app.zaxor.patches.gboard.shared.gbLocalRegisterCount
import app.zaxor.patches.gboard.shared.gbMethodRef
import app.zaxor.patches.gboard.shared.hookGboardEarlyReturnVoid
import app.zaxor.patches.gboard.shared.markGboardFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import org.w3c.dom.Element
import java.util.Base64

// Pure AMOLED #000000 keyboard stylesheet binarypbs (GPL-3.0 credit: assc0d3r/GLYPHCHEMY & johninnld/NL-Morphe-Patches)
private val AMOLED_COLOR_BLACK_PB by lazy {
    Base64.getDecoder().decode(
        "EjUKK2RlZmF1bHRfa2V5Ym9hcmRfYmFja2dyb3VuZF9zZWNvbmRhcnlfY29sb3ISBgiAgID4DxIzCilkZWZhdWx0X2tleWJvYXJkX2JhY2tncm91bmRfcHJpbWFyeV9jb2xvchIGCICAgPgPEi4KJGRlZmF1bHRfZ2VuZXJpY19hY2NlbnRfY29sb3JfcHJlc3NlZBIGCLTkyPkPEiYKHGRlZmF1bHRfZ2VuZXJpY19hY2NlbnRfY29sb3ISBgieuPD4DxIsCiJkZWZhdWx0X2JvcmRlcmVkX2tleV9jb2xvcl9wcmVzc2VkEgYIqNCg+Q8SJAoaZGVmYXVsdF9ib3JkZXJlZF9rZXlfY29sb3ISBgiUqND4DxIxCidkZWZhdWx0X2JvcmRlcmVkX2tleV9kYXJrX2NvbG9yX3ByZXNzZWQSBgiixIj5DxIpCh9kZWZhdWx0X2JvcmRlcmVkX2tleV9kYXJrX2NvbG9yEgYIjpy4+A8SNgosY29sb3JfZ2VuZXJpY19leHRlbnNpb25fYmFja2dyb3VuZF9hY3RpdmF0ZWQSBgimzJj5DxItCiNkZWZhdWx0X2FjdGlvbl9rZXlfYmFja2dyb3VuZF9jb2xvchIGCJ648PgPEjUKK2RlZmF1bHRfYWN0aW9uX2tleV9iYWNrZ3JvdW5kX2NvbG9yX3ByZXNzZWQSBgi05Mj5Dw==",
    )
}

private val AMOLED_COLOR_COMMON_PB by lazy {
    Base64.getDecoder().decode(
        "CjsKIi50b29sdGlwLm91dGxpbmVkX2J1dHRvbi5jbGlwYm9hcmQQAiITZGVmYXVsdF9sYWJlbF9jb2xvcgo7CiIudG9vbHRpcC5vdXRsaW5lZF9idXR0b24uY2xpcGJvYXJkEB4iE2RlZmF1bHRfbGFiZWxfY29sb3IKdwobLmtleWJvYXJkLWNsaXBib2FyZC10b29sdGlwCiEua2V5Ym9hcmQtY2xpcGJvYXJkLXRvb2x0aXAucGFuZWwQASIsY29sb3JfZ2VuZXJpY19leHRlbnNpb25fYmFja2dyb3VuZF9hY3RpdmF0ZWQyBQ0AAIA/CjkKFy5zb2Z0a2V5LWhpZ2hsaWdodC1maWxsEAEiHGNvbG9yX3NvZnRrZXlfaGlnaGxpZ2h0X2ZpbGwKOQoXLnNvZnRrZXktb3V0bGluZS1zdHJva2UQAiIcY29sb3Jfc29mdGtleV9vdXRsaW5lX3N0cm9rZRIlChhkZWZhdWx0X2tleXRvcF9lbGV2YXRpb24SCVEAAAAAAADwPxIvCiVjb2xvcl9pY29uX21vcmVfY2FuZGlkYXRlc19iYWNrZ3JvdW5kEgYI////5wwSNAoqZGVmYXVsdF9ib3JkZXJsZXNzX3NwYWNlX2Jhcl9jb2xvcl9wcmVzc2VkEgYI////9wwSKAoiZGVmYXVsdF9ib3JkZXJsZXNzX3NwYWNlX2Jhcl9jb2xvchICCAASTQoeZGVmYXVsdF9wb3B1cF9iYWNrZ3JvdW5kX2NvbG9yGitkZWZhdWx0X2tleWJvYXJkX2JhY2tncm91bmRfc2Vjb25kYXJ5X2NvbG9yEiIKHGNvbG9yX2tleWJvYXJkX3RvcF9zZXBhcmF0b3ISAggAEh8KGWNvbG9yX2NhbmRpZGF0ZV9zZXBhcmF0b3ISAggAEikKH2NvbG9yX2NhbmRpZGF0ZV9wYW5lbF9zZXBhcmF0b3ISBgj////XARI2Cixjb2xvcl9nZW5lcmljX2V4dGVuc2lvbl9iYWNrZ3JvdW5kX2FjdGl2YXRlZBIGCICAgOgEEiwKImNvbG9yX2dlbmVyaWNfZXh0ZW5zaW9uX2JhY2tncm91bmQSBgiZs+b8DxIuCiRjb2xvcl9rZXlib2FyZF9lZGl0aW5nX2VkZ2VfZGlzYWJsZWQSBgi3iO3+DxI4ChFjb2xvcl9ub3RpY2VfdGV4dBojZGVmYXVsdF9nZW5lcmljX2FjY2VudF9jb2xvcl9zdHJvbmcSNQoWY29sb3Jfbm90aWNlX2xpbmtfdGV4dBobZGVmYXVsdF9sYWJlbF9jb2xvcl92YXJpYW50EkcKKWRyYWdfaGFuZGxlcl9hY2Nlc3NfcG9pbnRfaXRlbV9iYWNrZ3JvdW5kGhpkZWZhdWx0X2JvcmRlcmVkX2tleV9jb2xvchJPCixhY2Nlc3NfcG9pbnRfY3VzdG9taXplZF9zdGF0ZV9pbmRpY2F0b3JfZmlsbBofZGVmYXVsdF9ib3JkZXJlZF9rZXlfZGFya19jb2xvchJVCihhY2Nlc3MtcG9pbnQtZWR1Y2F0aW9uLWZvb3Rlci1iYWNrZ3JvdW5kGilkZWZhdWx0X2tleWJvYXJkX2JhY2tncm91bmRfcHJpbWFyeV9jb2xvchJFChxjb2xvcl9zb2Z0a2V5X2hpZ2hsaWdodC1maWxsGiVkZWZhdWx0X3RyYW5zcGFyZW50X2tleV9jb2xvcl9wcmVzc2VkEkgKHGNvbG9yX3NvZnRrZXlfb3V0bGluZV9zdHJva2UaKGRlZmF1bHRfYm9yZGVyZWRfa2V5X2RhcmtfY29sb3JfY29udHJhc3QSHgoYY29sb3Jfa2V5Ym9hcmRfc2VwYXJhdG9yEgIIAA==",
    )
}

private const val USAGE_TOUCH = 18

// =========================================================================
// Haptics & Themes (5)
// =========================================================================

@Suppress("unused")
val gboardAmoledBlackThemePatch = patch(
    name = "Pure AMOLED black keyboard theme",
    description = "Replaces Gboard's dark keyboard theme stylesheets (style_sheet_color_black.binarypb & style_sheet_color_common.binarypb) with pure #000000 OLED black and applies AMOLED surfaces to Gboard Settings (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, johninnld).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.AMOLED_BLACK_THEME)
        var replaced = 0
        val blackSheet = resourceFile("assets/theme/style_sheet_color_black.binarypb")
        if (blackSheet.exists()) {
            blackSheet.writeBytes(AMOLED_COLOR_BLACK_PB)
            replaced++
        }
        val commonSheet = resourceFile("assets/theme/style_sheet_color_common.binarypb")
        if (commonSheet.exists()) {
            commonSheet.writeBytes(AMOLED_COLOR_COMMON_PB)
            replaced++
        }
        if (replaced == 0) {
            throw PatchException("Gboard: AMOLED theme binarypb assets not found in APK.")
        }
    }
}

@Suppress("unused")
val gboardModernHapticsPatch = patch(
    name = "Modern keypress haptics",
    description = "Lowers vibration_effect_min_sdk to API 26 via the Dynamic Flag Engine to unlock crisp Android haptic tick primitives (GPL-3.0 credit: JZ6/Flexboard, jasonwu1994, kveld9).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.MODERN_KEYPRESS_HAPTICS)
    }
}

@Suppress("unused")
val gboardIndependentVibrationPatch = patch(
    name = "Independent keyboard vibration",
    description = "Decouples Gboard keypress haptics from Android system Touch Feedback mute so keyboard vibration keeps working when system haptics are disabled (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.INDEPENDENT_VIBRATION)
        var hooked = 0

        // 1. Prevent PressEffectPlayerModuleProvider updateVibrationPreference from resetting keypress vibration
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val updatePref = cls.methods.firstOrNull { m ->
                m.returnType == "V" && m.gbContainsAllStrings("PressEffectPlayerModuleProvider.java", "updateVibrationPreference")
            } ?: return@classDefForEach
            val mut = mutableClassDefBy(cls.type).methods.single {
                it.name == updatePref.name && it.parameterTypes == updatePref.parameterTypes && it.returnType == "V"
            }
            if (mut.gbLocalRegisterCount() >= 1) {
                hookGboardEarlyReturnVoid(mut, "isDecoupleHapticsActive")
                hooked++
            }
        }

        // 2. Replace View.performHapticFeedback(I)Z & USAGE_TOUCH(18) in PressEffectPlayerImpl
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isPlayer = cls.methods.any { m ->
                m.gbContainsAllStrings(
                    "PressEffectPlayerImpl.performBasicTapEffect",
                    "PressEffectPlayerImpl.performKeyReleaseEffect",
                )
            }
            if (!isPlayer) return@classDefForEach
            val mutCls = mutableClassDefBy(cls.type)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                // (a) View.performHapticFeedback(int)Z -> GboardHooks.performHapticFeedback(View, int)Z
                val hapticSites = insns.withIndex().filter { (_, ins) ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL && ins.gbMethodRef()?.let { r ->
                        r.definingClass == "Landroid/view/View;" &&
                            r.name == "performHapticFeedback" &&
                            r.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                            r.returnType == "Z"
                    } == true
                }.map { it.index to (it.value as Instruction35c) }.toList()
                for ((idx, call) in hapticSites.asReversed()) {
                    m.replaceInstruction(
                        idx,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, $HOOKS_CLASS->performHapticFeedback(Landroid/view/View;I)Z",
                    )
                    hooked++
                }

                // (b) USAGE_TOUCH (18) in single-int void vibration helper
                if (m.parameterTypes.map(CharSequence::toString) == listOf("I") && m.returnType == "V") {
                    val curInsns = m.instructions.toList()
                    val usageSites = curInsns.withIndex().filter { (_, ins) ->
                        (ins.opcode == Opcode.CONST_16 || ins.opcode == Opcode.CONST_4) &&
                            ins.gbIntLiteral() == USAGE_TOUCH
                    }.map { it.index to (it.value as OneRegisterInstruction).registerA }.toList()
                    for ((idx, reg) in usageSites.asReversed()) {
                        m.addInstructions(
                            idx + 1,
                            """
                                invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->getVibrationUsage(I)I
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Gboard: Could not locate PressEffectPlayer haptics decoupling targets.")
        }
    }
}

@Suppress("unused")
val gboardScreenComfortDimmerPatch = patch(
    name = "OLED screen comfort dimmer",
    description = "Adds a warm amber or neutral night dimmer overlay to Gboard Settings and the Aurora Control Hub (adjustable 0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.SCREEN_COMFORT_DIMMER)
    }
}

@Suppress("unused")
val gboardHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode on Gboard Settings and Aurora Control Hub windows.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.HIGH_REFRESH_RATE)
    }
}

// =========================================================================
// System, Hub & Personalization (5)
// =========================================================================

@Suppress("unused")
val gboardFloatingSettingsPillPatch = patch(
    name = "Floating X0R settings pill",
    description = "Displays a draggable in-window X0R quick-access badge on Gboard Settings (zero overlay permission required).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.FLOATING_SETTINGS_PILL)
    }
}

@Suppress("unused")
val gboardCrashHandlerLogsPatch = patch(
    name = "Crash handler and Safe Mode",
    description = "Installs a redacted uncaught-exception ring buffer and automatic CrashGuard Safe Mode recovery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.CRASH_HANDLER_LOGS)
    }
}

@Suppress("unused")
val gboardLocalSnippetVaultPatch = patch(
    name = "Offline phrase and snippet vault",
    description = "Enables the 100% offline reusable snippet & phrase vault inside the Gboard X0R Aurora Hub for instant 1-tap sensitive copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.LOCAL_SNIPPET_VAULT)
    }
}

private val customGboardAppNameOption = stringOption(
    key = "appName",
    default = "Gboard X0R",
    title = "Custom app name",
    description = "Display name shown in the launcher and Android Manage Keyboards list.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val gboardCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Renames Gboard's displayed app label (e.g. Gboard X0R) in the launcher and system keyboard picker.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)
    customGboardAppNameOption()

    execute {
        markGboardFeatureApplied(GboardFeatureId.CUSTOM_APP_NAME)
        val label = customGboardAppNameOption.value?.trim().takeIf { !it.isNullOrEmpty() } ?: "Gboard X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Gboard: AndroidManifest.xml missing <application>.")
            app.setAttribute("android:label", label)
        }
    }
}

private val gboardClonePackageOption = stringOption(
    key = "packageName",
    default = "com.google.android.inputmethod.latin.x0r",
    title = "Clone package name",
    description = "Unique Android package name for side-by-side installation next to stock Gboard.",
    required = true,
) { pkg -> !pkg.isNullOrBlank() && pkg != PACKAGE_NAME && Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$").matches(pkg) }

@Suppress("unused")
val gboardChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Renames Gboard's package, ContentProvider authorities, custom permissions, process tags, and XML authority references so Gboard X0R installs alongside stock Gboard (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, JZ6/Flexboard).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)
    gboardClonePackageOption()

    execute {
        markGboardFeatureApplied(GboardFeatureId.CHANGE_PACKAGE_NAME)
        val newPkg = gboardClonePackageOption.value?.trim()
            ?: "com.google.android.inputmethod.latin.x0r"

        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("package", newPkg)

            val providers = doc.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val p = providers.item(i) as? Element ?: continue
                val auth = p.getAttribute("android:authorities")
                if (auth.contains(PACKAGE_NAME)) {
                    p.setAttribute("android:authorities", auth.replace(PACKAGE_NAME, newPkg))
                }
            }

            for (tag in listOf("permission", "permission-group", "permission-tree", "uses-permission")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name.startsWith(PACKAGE_NAME)) {
                        el.setAttribute("android:name", name.replaceFirst(PACKAGE_NAME, newPkg))
                    }
                }
            }

            for (tag in listOf("activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name.startsWith(".")) el.setAttribute("android:name", PACKAGE_NAME + name)
                    if (el.hasAttribute("android:targetActivity")) {
                        val t = el.getAttribute("android:targetActivity")
                        if (t.startsWith(".")) el.setAttribute("android:targetActivity", PACKAGE_NAME + t)
                    }
                    val proc = el.getAttribute("android:process")
                    if (proc.startsWith(PACKAGE_NAME)) {
                        el.setAttribute("android:process", proc.replaceFirst(PACKAGE_NAME, newPkg))
                    }
                    val perm = el.getAttribute("android:permission")
                    if (perm.startsWith(PACKAGE_NAME)) {
                        el.setAttribute("android:permission", perm.replaceFirst(PACKAGE_NAME, newPkg))
                    }
                }
            }
        }

        // Update any res/xml authority references cleanly
        try {
            val decodedXmls = decode("res/xml/*.xml", "res/xml-*/*.xml")
            val authAttrs = setOf("android:authorities", "authorities", "android:contentAuthority", "contentAuthority", "android:targetPackage")
            for (relPath in decodedXmls) {
                val file = resourceFile(relPath)
                if (!file.isFile || !file.readText().contains(PACKAGE_NAME)) continue
                document(relPath).use { xml ->
                    val elems = xml.getElementsByTagName("*")
                    for (i in 0 until elems.length) {
                        val node = elems.item(i) as? Element ?: continue
                        for (attr in authAttrs) {
                            if (node.hasAttribute(attr)) {
                                val v = node.getAttribute(attr)
                                if (v.contains(PACKAGE_NAME)) {
                                    node.setAttribute(attr, v.replace(PACKAGE_NAME, newPkg))
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }
}
