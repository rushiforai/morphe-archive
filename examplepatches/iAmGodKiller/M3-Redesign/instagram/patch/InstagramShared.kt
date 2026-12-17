package app.morphe.patches.instagram.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val INSTAGRAM_LAYOUT_EXTENSION_CLASS =
    "Lapp/morphe/extension/instagram/patches/layout/InstagramLayoutCoordinator;"

private const val INSTAGRAM_APPLICATION_CLASS =
    "Lcom/instagram/app/InstagramAppShell;"

private const val INSTAGRAM_MAIN_ACTIVITY_CLASS =
    "Lcom/instagram/mainactivity/InstagramMainActivity;"

private const val HUSHGRAM_TAB_BAR_CATEGORY_CLASS =
    "Lapp/hushgram/extension/instagram/settings/TabBarCategory;"

private const val HUSHGRAM_PREF_FRAGMENT_CLASS =
    "Lapp/hushgram/extension/instagram/settings/HushgramPreferenceFragment;"

internal val FEATURE_TOGGLE_VALUES = mapOf(
    "Enabled" to "true",
    "Disabled" to "false",
)

internal val COMPATIBILITY_INSTAGRAM_ANY = Compatibility(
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

internal fun hookInstagramLifecycleIfNeeded(patchLabel: String) {
    val appOnCreateHooked = hookBeforeReturnVoidInHierarchy(
        startClassType = INSTAGRAM_APPLICATION_CLASS,
        methodName = "onCreate",
        parameters = listOf(),
        targetMethodName = "install",
        instruction = "invoke-static/range { p0 .. p0 }, $INSTAGRAM_LAYOUT_EXTENSION_CLASS->install(Landroid/content/Context;)V",
    )

    val mainActivityHooked = hookBeforeReturnVoidInHierarchy(
        startClassType = INSTAGRAM_MAIN_ACTIVITY_CLASS,
        methodName = "onCreate",
        parameters = listOf("Landroid/os/Bundle;"),
        targetMethodName = "onActivityReady",
        instruction = "invoke-static/range { p0 .. p0 }, $INSTAGRAM_LAYOUT_EXTENSION_CLASS->onActivityReady(Landroid/app/Activity;)V",
    )

    if (!appOnCreateHooked && !mainActivityHooked) {
        throw PatchException(
            "$patchLabel: could not find onCreate() in $INSTAGRAM_APPLICATION_CLASS or $INSTAGRAM_MAIN_ACTIVITY_CLASS"
        )
    }
}

internal fun hookHushgramTabBarCategoryIfNeeded() {
    HushgramTabBarCategoryAddFingerprint.clearMatch()
    HushgramTabBarCategoryAddFingerprint.matchOrNull()?.let { match ->
        val method = match.method
        val impl = method.implementation ?: return
        val instructions = impl.instructions.toList()
        val alreadyHooked = instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
            ref != null &&
                ref.definingClass == INSTAGRAM_LAYOUT_EXTENSION_CLASS &&
                ref.name == "onHushgramTabBarCategory"
        }
        if (alreadyHooked) return

        // Static (page, screen, context, build) -> p1 is registerCount - 3, p2 is registerCount - 2.
        val p1Reg = impl.registerCount - 3
        val p2Reg = impl.registerCount - 2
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
                            "$INSTAGRAM_LAYOUT_EXTENSION_CLASS->onHushgramTabBarCategory(Landroid/preference/PreferenceScreen;Landroid/content/Context;)V",
                    )
                    method.addInstruction(i + 1, "return-void")
                }
            }
        }
    }
}

private fun hookBeforeReturnVoidInHierarchy(
    startClassType: String,
    methodName: String,
    parameters: List<String>,
    targetMethodName: String,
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
                val alreadyHooked = instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null &&
                        ref.definingClass == INSTAGRAM_LAYOUT_EXTENSION_CLASS &&
                        ref.name == targetMethodName
                }
                if (alreadyHooked) return true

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
