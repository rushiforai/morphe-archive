/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.settings

import app.jellyfinsta.patches.instagram.entity.instagramButton.instagramButtonEntity
import app.jellyfinsta.patches.instagram.entity.profileinfo.profileInfoEntity
import app.jellyfinsta.patches.instagram.misc.extension.hooks.instagramInitHook
import app.jellyfinsta.patches.instagram.misc.extension.sharedExtensionPatch
import app.jellyfinsta.patches.instagram.misc.notification.fixNotificationRegistrationCrashPatch
import app.jellyfinsta.patches.instagram.misc.originalsigners.originalSignersPatch
import app.jellyfinsta.patches.instagram.misc.userProfile.userProfileButtonPatch
import app.jellyfinsta.patches.instagram.utils.Constants.ACTIVITY_SETTINGS_CLASS
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.jellyfinsta.patches.instagram.utils.Constants.SSTS_DESCRIPTOR
import app.jellyfinsta.patches.instagram.utils.enableSettings
import app.jellyfinsta.patches.instagram.utils.parameterRegisterStart
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private object WhitehatIndicatorFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/base/activity/BaseFragmentActivity;",
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "whitehat_indicator_stub"),
        methodCall(smali = "Landroid/app/Activity;->requireViewById(I)Landroid/view/View;"),
    ),
)

internal val whitehatIndicatorPatch = patch {
    dependsOn(sharedExtensionPatch)
    execute {
        WhitehatIndicatorFingerprint.method.apply {
            val activityRegister = parameterRegisterStart(this)

            addInstructions(
                0,
                """
                    invoke-static/range {v$activityRegister .. v$activityRegister}, $ACTIVITY_SETTINGS_CLASS/ActivityHook;->isJellyfinsta(Landroid/app/Activity;)Z
                    move-result t0
                    if-eqz t0, :instagram_indicator
                    return-void
                """.trimIndent(),
                ExternalLabel("instagram_indicator", getInstruction(0)),
            )
        }
    }
}

val settingsPatch =
    patch(
        description = "Adds Jellyfinsta settings UI for configuring the Liquid Glass dock",
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(
            sharedExtensionPatch,
            originalSignersPatch,
            settingsResourcePatch,
            whitehatIndicatorPatch,
            userProfileButtonPatch,
            fixNotificationRegistrationCrashPatch,
            profileInfoEntity,
            instagramButtonEntity,
        )
        execute {
            enableSettings("addSettings")

            for (fingerprint in listOf(IgFragmentActivityOnCreate, IgFragmentActivityOnResume)) {
                fingerprint.method.addInstruction(
                    fingerprint.instructionMatches.first().index,
                    "invoke-static {p0}, Lapp/morphe/extension/shared/Utils;->setActivity(Landroid/app/Activity;)V",
                )
            }

            ModalActivityOnCreate.method.apply {
                val overrideIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_SUPER &&
                        getReference<MethodReference>()?.name == "onCreate"
                } + 1

                val thisRegister = parameterRegisterStart(this)

                addInstructions(
                    overrideIndex,
                    """
                        invoke-static/range { v$thisRegister .. v${thisRegister + 1} }, $ACTIVITY_SETTINGS_CLASS/ActivityHook;->create(Landroid/app/Activity;Landroid/os/Bundle;)Z
                        move-result t0
                        if-eqz t0, :not_jellyfinsta
                        return-void
                        :not_jellyfinsta
                        nop
                    """,
                )
            }

            ModalActivityOnPostCreate.method.apply {
                val overrideIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_SUPER &&
                        getReference<MethodReference>()?.name == "onPostCreate"
                } + 1

                val thisRegister = parameterRegisterStart(this)

                addInstructions(
                    overrideIndex,
                    """
                        invoke-static/range { v$thisRegister .. v$thisRegister }, $ACTIVITY_SETTINGS_CLASS/ActivityHook;->isJellyfinsta(Landroid/app/Activity;)Z
                        move-result t0
                        if-eqz t0, :not_jellyfinsta_post_create
                        return-void
                        :not_jellyfinsta_post_create
                        nop
                    """,
                )
            }

            ModalActivityInitStartingFragment.method.apply {
                val thisRegister = parameterRegisterStart(this)

                addInstructions(
                    0,
                    """
                        invoke-static/range { v$thisRegister .. v$thisRegister }, $ACTIVITY_SETTINGS_CLASS/ActivityHook;->isJellyfinsta(Landroid/app/Activity;)Z
                        move-result t0
                        if-eqz t0, :not_jellyfinsta_init
                        return-void
                        :not_jellyfinsta_init
                        nop
                    """,
                )
            }

            ModalActivityOnCreate.classDef.apply {
                val activityClass = type
                val existingOnBackPressed = methods.firstOrNull {
                    it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
                if (existingOnBackPressed != null) {
                    try {
                        existingOnBackPressed.apply {
                            val activityRegister = implementation!!.registerCount - 1

                            addInstructions(
                                0,
                                """
                                    invoke-static/range { v$activityRegister .. v$activityRegister }, $ACTIVITY_SETTINGS_CLASS/ActivityHook;->onBackPressed(Landroid/app/Activity;)Z
                                    move-result t0
                                    if-eqz t0, :continue_back_press
                                    return-void
                                    :continue_back_press
                                    nop
                                """,
                            )
                        }
                    } catch (exception: Exception) {
                        throw PatchException("Failed to hook ModalActivity.onBackPressed: ${exception.message}")
                    }
                } else {
                    val method =
                        ImmutableMethod(
                            activityClass,
                            "onBackPressed",
                            emptyList(),
                            "V",
                            AccessFlags.PUBLIC.value,
                            emptySet(),
                            emptySet(),
                            MutableMethodImplementation(2),
                        ).toMutable()

                    method.addInstructions(
                        0,
                        """
                            invoke-static { v1 }, $ACTIVITY_SETTINGS_CLASS/ActivityHook;->onBackPressed(Landroid/app/Activity;)Z
                            move-result v0
                            if-eqz v0, :continue_back_press
                            return-void
                            :continue_back_press
                            invoke-super { v1 }, $superclass->onBackPressed()V
                            return-void
                        """.trimIndent(),
                    )
                    methods.add(method)
                }
            }

            instagramInitHook.fingerprint.method.apply {
                val firstInvokeSuperIndex = indexOfFirstInstructionOrThrow(Opcode.INVOKE_SUPER)
                addInstructions(
                    firstInvokeSuperIndex + 1,
                    SSTS_DESCRIPTOR.format("load"),
                )
            }
        }
    }
