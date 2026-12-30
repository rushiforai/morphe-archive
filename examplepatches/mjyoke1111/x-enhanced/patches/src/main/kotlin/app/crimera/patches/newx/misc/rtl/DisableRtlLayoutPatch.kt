/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.rtl

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.inlineactions.provesParameterValue
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettingsPatch
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.NewXMainActivityOnCreateFingerprint
import app.crimera.patches.newx.utils.NewXMainActivityOnResumeFingerprint
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode

private const val ACTIVITY_DESCRIPTOR = "Landroid/app/Activity;"
private const val RTL_OVERRIDE_HELPER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/RtlOverrideHelper;"
private const val APPLY_CONFIGURATION_LTR_METHOD =
    "$RTL_OVERRIDE_HELPER_DESCRIPTOR->applyConfigurationLtr($ACTIVITY_DESCRIPTOR)V"
private const val APPLY_TO_ACTIVITY_METHOD =
    "$RTL_OVERRIDE_HELPER_DESCRIPTOR->applyToActivity($ACTIVITY_DESCRIPTOR)V"

@Suppress("unused")
val newXDisableRtlLayoutPatch =
    patch(
        name = "NewX: Disable RTL layout",
        description = "Forces left-to-right (LTR) layout direction on MainActivity for RTL system locales.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXSettingsPatch, newXExtensionPatch)

        newXToggle(
            id = "newx.appearance.disable_rtl",
            category = Categories.APPEARANCE,
            strings = settingStrings("piko_newx_disable_rtl"),
            order = 170,
            defaultValue = false,
            rebootApp = true,
        )

        execute {
            val onCreateMethod =
                requireExactlyOne(
                    "NewX MainActivity.onCreate",
                    NewXMainActivityOnCreateFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method
            onCreateMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(APPLY_CONFIGURATION_LTR_METHOD), onCreateMethod.p0Register)
            }

            val onResumeMethod =
                requireExactlyOne(
                    "NewX MainActivity.onResume",
                    NewXMainActivityOnResumeFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method
            val onResumeReturnIndex =
                requireExactlyOne(
                    "NewX MainActivity.onResume return-void",
                    onResumeMethod.instructions.indices.filter { index ->
                        onResumeMethod.instructions[index].opcode == Opcode.RETURN_VOID
                    },
                )
            if (!onResumeMethod.provesParameterValue(
                    onResumeReturnIndex,
                    onResumeMethod.p0Register,
                    onResumeMethod.p0Register,
                )
            ) {
                throw PatchException(
                    "NewX MainActivity.onResume clobbers receiver register before return",
                )
            }
            onResumeMethod.insertHook(
                index = onResumeReturnIndex,
                relocateBranchTargets = true,
            ) {
                invokeStatic(methodReference(APPLY_TO_ACTIVITY_METHOD), onResumeMethod.p0Register)
            }
        }
    }
