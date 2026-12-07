// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/MultiAccountSwitcherPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Multi-account switcher & Android hidden-account sign-in fix
// Portions derived from Allvoid/arsound AccountSwitchPatch & SignInAccountPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.ACCOUNT_SWITCH_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ACCOUNT_MANAGER = "Landroid/accounts/AccountManager;"

@Suppress("unused")
val multiAccountSwitcherPatch = patch(
    name = "Multi-account switcher & sign-in fix",
    description = "Fixes Android's hidden-account sign-in refusal and adds a quick multi-account switcher inside SoundCloud X0R that waits cleanly for user data purge before switching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.MULTI_ACCOUNT_SWITCHER)

        // 1. AccountOperations.e(AccountUser, Token)Z: intercept AccountManager.addAccountExplicitly.
        exactMethodOrNull(
            "${SC_ROOT}onboardingaccounts/AccountOperations;",
            returnType = "Z",
        )?.let { method ->
            val insns = method.implementation?.instructions?.toList() ?: emptyList()
            val addIdx = insns.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_VIRTUAL && ins.methodRefOrNull()?.let { mr ->
                    mr.definingClass == ACCOUNT_MANAGER && mr.name == "addAccountExplicitly"
                } == true
            }
            if (addIdx >= 0 && addIdx + 1 < insns.size && insns[addIdx + 1].opcode == Opcode.MOVE_RESULT) {
                val call = insns[addIdx] as? FiveRegisterInstruction
                val addedReg = (insns[addIdx + 1] as? OneRegisterInstruction)?.registerA
                if (call != null && addedReg != null &&
                    call.registerC <= 15 && call.registerD <= 15 &&
                    call.registerE <= 15 && call.registerF <= 15 && addedReg <= 15
                ) {
                    val mgr = call.registerC
                    val acc = call.registerD
                    val pw = call.registerE
                    val ext = call.registerF
                    method.replaceInstruction(
                        addIdx,
                        "invoke-static { v$mgr, v$acc, v$pw, v$ext }, $ACCOUNT_SWITCH_CLASS->addAccountExplicitly(${ACCOUNT_MANAGER}Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;)Landroid/accounts/Account;",
                    )
                    method.replaceInstruction(addIdx + 1, "move-result-object v$acc")
                    method.addInstructions(
                        addIdx + 2,
                        """
                            invoke-static { v$acc }, $ACCOUNT_SWITCH_CLASS->wasAdded(Ljava/lang/Object;)Z
                            move-result v$addedReg
                        """.trimIndent(),
                    )
                }
            }
        }

        // 2. AuthenticatorService$SoundCloudAuthenticator.getAccountRemovalAllowed: await UserDataPurger Completable.
        exactMethodOrNull(
            "${SC_ROOT}onboarding/auth/AuthenticatorService\$SoundCloudAuthenticator;",
            name = "getAccountRemovalAllowed",
        )?.let { method ->
            val insns = method.implementation?.instructions?.toList() ?: emptyList()
            val subIdx = insns.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_VIRTUAL && ins.methodRefOrNull()?.let { mr ->
                    mr.definingClass == "Lio/reactivex/rxjava3/core/Completable;" &&
                        mr.name == "subscribe" &&
                        mr.parameterTypes.isEmpty()
                } == true
            }
            if (subIdx >= 0 && (subIdx + 1 >= insns.size || insns[subIdx + 1].opcode != Opcode.MOVE_RESULT_OBJECT)) {
                val purgeReg = (insns[subIdx] as? FiveRegisterInstruction)?.registerC
                if (purgeReg != null && purgeReg <= 15) {
                    method.replaceInstruction(
                        subIdx,
                        "invoke-static { v$purgeReg }, $ACCOUNT_SWITCH_CLASS->subscribePurge(Ljava/lang/Object;)V",
                    )
                }
            }
        }
    }
}
