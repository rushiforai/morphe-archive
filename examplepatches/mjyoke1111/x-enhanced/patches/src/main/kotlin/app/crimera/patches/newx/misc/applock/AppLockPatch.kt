/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.applock

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.inlineactions.provesParameterValue
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.settings.newXSettingsPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.MAIN_ACTIVITY_DESCRIPTOR
import app.crimera.patches.newx.utils.NewXMainActivityOnCreateFingerprint
import app.crimera.patches.newx.utils.NewXMainActivityOnResumeFingerprint
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.singleChoice
import app.crimera.patches.settings.toggle
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode

private const val ACTIVITY_DESCRIPTOR = "Landroid/app/Activity;"
private const val APP_LOCK_MANAGER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/AppLockManager;"
private const val ON_ACTIVITY_CREATE_METHOD =
    "$APP_LOCK_MANAGER_DESCRIPTOR->onActivityCreate($ACTIVITY_DESCRIPTOR)V"
private const val ON_ACTIVITY_RESUME_METHOD =
    "$APP_LOCK_MANAGER_DESCRIPTOR->onActivityResume($ACTIVITY_DESCRIPTOR)V"
private const val ON_ACTIVITY_STOP_METHOD =
    "$APP_LOCK_MANAGER_DESCRIPTOR->onActivityStop($ACTIVITY_DESCRIPTOR)V"
private const val USE_BIOMETRIC_PERMISSION = "android.permission.USE_BIOMETRIC"

private object MainActivityOnStopFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onStop",
    parameters = emptyList(),
    returnType = "V",
)

@Suppress("unused")
val newXAppLockPatch =
    patch(
        name = "NewX: App lock",
        description =
            "Protects X with biometric or device credential authentication, configurable lock " +
                "timeout, and an option to hide app content in Android recents.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXSettingsPatch, newXExtensionPatch)

        newXSettings {
            category(Categories.ADVANCED) {
                toggle(
                    id = "newx.advanced.app_lock.enabled",
                    strings = settingStrings("piko_newx_app_lock_enabled"),
                    order = 210,
                    defaultValue = false,
                )
                singleChoice(
                    id = "newx.advanced.app_lock.timeout",
                    strings = settingStrings("piko_newx_app_lock_timeout"),
                    order = 212,
                    defaultValue = "60",
                    options =
                        listOf(
                            choice("0", "piko_newx_app_lock_timeout_immediately"),
                            choice("60", "piko_newx_app_lock_timeout_1m"),
                            choice("300", "piko_newx_app_lock_timeout_5m"),
                            choice("900", "piko_newx_app_lock_timeout_15m"),
                        ),
                )
                toggle(
                    id = "newx.advanced.app_lock.blank_recents",
                    strings = settingStrings("piko_newx_app_lock_blank_recents"),
                    order = 214,
                    defaultValue = false,
                )
            }
        }

        execute {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val hasBiometricPermission =
                    manifest.root.elements("uses-permission").any { permission ->
                        permission.attribute("android:name") == USE_BIOMETRIC_PERMISSION
                    }
                if (!hasBiometricPermission) {
                    manifest.root.appendChild("uses-permission") {
                        setAttribute("android:name", USE_BIOMETRIC_PERMISSION)
                    }
                }
            }

            val onCreateMethod =
                requireExactlyOne(
                    "NewX MainActivity.onCreate",
                    NewXMainActivityOnCreateFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method
            onCreateMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(ON_ACTIVITY_CREATE_METHOD), onCreateMethod.p0Register)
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
                invokeStatic(methodReference(ON_ACTIVITY_RESUME_METHOD), onResumeMethod.p0Register)
            }

            val onStopMethod =
                requireExactlyOne(
                    "NewX MainActivity.onStop",
                    MainActivityOnStopFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method
            onStopMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(ON_ACTIVITY_STOP_METHOD), onStopMethod.p0Register)
            }
        }
    }
