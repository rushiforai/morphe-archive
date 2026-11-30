package app.morphe.patches.instagram.layout.savedtab

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/instagram/patches/savedtab/InstagramSavedTabFilter;"

private const val INSTAGRAM_APPLICATION_CLASS =
    "Lcom/instagram/app/InstagramAppShell;"

private const val INSTAGRAM_MAIN_ACTIVITY_CLASS =
    "Lcom/instagram/mainactivity/InstagramMainActivity;"

private const val HUSHGRAM_TAB_BAR_CATEGORY_CLASS =
    "Lapp/hushgram/extension/instagram/settings/TabBarCategory;"

private const val HUSHGRAM_PREF_FRAGMENT_CLASS =
    "Lapp/hushgram/extension/instagram/settings/HushgramPreferenceFragment;"

private val SAVED_TAB_DEFAULT_ENABLED_VALUES = mapOf(
    "Enabled (show on tab bar)" to "true",
    "Disabled (turn on in Settings)" to "false",
)

private val SAVED_TAB_POSITION_VALUES = mapOf(
    "Before Profile (default)" to "before_profile",
    "After Home" to "after_home",
    "After Search" to "after_search",
    "Middle" to "middle",
    "End (after Profile)" to "end",
    "Start (before Home)" to "start",
)

private val COMPATIBILITY_INSTAGRAM_ANY = Compatibility(
    name = "Instagram",
    packageName = "com.instagram.android",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xE1306C,
    signatures = setOf(
        // Instagram original signing certificate (v3.0, Android 7-12L).
        "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305",
        // Meta rotated signing certificate (v3.1, Android 13+).
        "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014",
    ),
    targets = listOf(
        AppTarget(
            version = null,
            minSdk = 28,
        ),
    ),
)

private object SavedTabDefaultEnabledFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private object SavedTabDefaultPositionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultPosition",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private object HushgramTabBarCategoryAddFingerprint : Fingerprint(
    definingClass = HUSHGRAM_TAB_BAR_CATEGORY_CLASS,
    name = "add",
    returnType = "V",
    parameters = listOf(
        HUSHGRAM_PREF_FRAGMENT_CLASS,
        "Landroid/preference/PreferenceScreen;",
        "Landroid/content/Context;",
        "Ljava/util/Set;",
    ),
)

@Suppress("unused")
val savedTabOnTabBarPatch = patch(
    name = "Saved tab on tab bar",
    description = "Adds an option to place a Saved bookmark button directly on Instagram's bottom tab bar for one-tap access to your Saved posts and collections. Integrates cleanly with HushGram Settings > Tab bar (plus long-press quick settings) and matches HushGram's Glass/Liquid Glass tab bar, icon sizing, and accent colors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM_ANY)
    extendWith("extensions/igsavedtab.mpe")

    val enabledByDefault by stringOption(
        key = "savedTabEnabledByDefault",
        default = "true",
        values = SAVED_TAB_DEFAULT_ENABLED_VALUES,
        title = "Show Saved tab by default",
        description = "Whether the Saved bookmark button starts enabled on the bottom tab bar. Can be toggled live anytime inside HushGram Settings > Tab bar or by long-pressing the Saved button.",
    ) {
        it == null || SAVED_TAB_DEFAULT_ENABLED_VALUES.containsValue(it)
    }

    val defaultTabPosition by stringOption(
        key = "savedTabPosition",
        default = "before_profile",
        values = SAVED_TAB_POSITION_VALUES,
        title = "Default Saved tab position",
        description = "Where the Saved bookmark button sits on Instagram's bottom tab bar by default. Can be changed live anytime inside HushGram Settings > Tab bar or by long-pressing the Saved button.",
    ) {
        it == null || SAVED_TAB_POSITION_VALUES.containsValue(it)
    }

    finalize {
        val initialEnabled = enabledByDefault != "false"
        val initialPosition = defaultTabPosition ?: "before_profile"

        SavedTabDefaultEnabledFingerprint.clearMatch()
        SavedTabDefaultEnabledFingerprint.method.returnEarly(initialEnabled)

        SavedTabDefaultPositionFingerprint.clearMatch()
        SavedTabDefaultPositionFingerprint.method.returnEarly(initialPosition)

        // Hook InstagramAppShell.onCreate() before every return-void so we never collide
        // with HushGram's index-0 Application context hook.
        val appOnCreateHooked = hookBeforeReturnVoidInHierarchy(
            startClassType = INSTAGRAM_APPLICATION_CLASS,
            methodName = "onCreate",
            parameters = listOf(),
            instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->install(Landroid/content/Context;)V",
        )

        // Also hook InstagramMainActivity.onCreate(Bundle) as a belt-and-suspenders entry point.
        val mainActivityHooked = hookBeforeReturnVoidInHierarchy(
            startClassType = INSTAGRAM_MAIN_ACTIVITY_CLASS,
            methodName = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onActivityReady(Landroid/app/Activity;)V",
        )

        if (!appOnCreateHooked && !mainActivityHooked) {
            throw PatchException(
                "Saved tab on tab bar: could not find onCreate() in $INSTAGRAM_APPLICATION_CLASS or $INSTAGRAM_MAIN_ACTIVITY_CLASS"
            )
        }

        // Optional build-time integration with HushGram Settings > Tab bar when both patches
        // are applied together in Morphe Manager. If HushGram is not present in the classpool
        // here, InstagramSavedTabFilter's FragmentLifecycleCallbacks still handles it at runtime.
        HushgramTabBarCategoryAddFingerprint.clearMatch()
        HushgramTabBarCategoryAddFingerprint.matchOrNull()?.let { match ->
            val method = match.method
            val impl = method.implementation
            val instructions = impl?.instructions?.toList().orEmpty()
            // Static (page, screen, context, build) -> p1 is registerCount - 3, p2 is registerCount - 2.
            val p1Reg = (impl?.registerCount ?: 0) - 3
            val p2Reg = (impl?.registerCount ?: 0) - 2
            val paramsUntouched = p1Reg >= 0 && instructions.none { insn ->
                insn.opcode.setsRegister() &&
                    (insn as? OneRegisterInstruction)?.let {
                        it.registerA == p1Reg || it.registerA == p2Reg
                    } == true
            }
            if (paramsUntouched) {
                for (i in instructions.indices.reversed()) {
                    if (instructions[i].opcode == Opcode.RETURN_VOID) {
                        method.replaceInstruction(
                            i,
                            "invoke-static/range { p1 .. p2 }, " +
                                "$EXTENSION_CLASS->onHushgramTabBarCategory(Landroid/preference/PreferenceScreen;Landroid/content/Context;)V",
                        )
                        method.addInstruction(i + 1, "return-void")
                    }
                }
            }
        }
    }
}

private fun hookBeforeReturnVoidInHierarchy(
    startClassType: String,
    methodName: String,
    parameters: List<String>,
    instruction: String,
): Boolean {
    var currentType: String? = startClassType
    val visited = HashSet<String>()
    while (currentType != null && visited.add(currentType)) {
        val fp = Fingerprint(
            definingClass = currentType,
            name = methodName,
            returnType = "V",
            parameters = parameters,
        )
        val match = fp.matchOrNull()
        if (match != null) {
            val method = match.method
            val impl = method.implementation
            val instructions = impl?.instructions?.toList()
            if (instructions != null) {
                // Instance method: p0 is registerCount - (1 + parameters.size).
                val p0Reg = impl.registerCount - (1 + parameters.size)
                val p0Untouched = p0Reg >= 0 && instructions.none { insn ->
                    insn.opcode.setsRegister() &&
                        (insn as? OneRegisterInstruction)?.registerA == p0Reg
                }
                if (p0Untouched) {
                    var inserted = false
                    for (i in instructions.indices.reversed()) {
                        if (instructions[i].opcode == Opcode.RETURN_VOID) {
                            method.replaceInstruction(i, instruction)
                            method.addInstruction(i + 1, "return-void")
                            inserted = true
                        }
                    }
                    if (inserted) return true
                } else {
                    method.addInstruction(0, instruction)
                    return true
                }
            }
        }
        val classDef = runCatching { classDefBy(currentType) }.getOrNull() ?: break
        currentType = classDef.superclass
    }
    return false
}
