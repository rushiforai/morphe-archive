package app.darkbyte.patches.divyabhaskar

import app.darkbyte.patches.shared.Constants.DIVYABHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val dismissMediaPreviewNudgeAndVideoGatePatch = patch {
    execute {
        MediaPreviewSubscriptionNudgeOnCreateFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "video_subscription_continue_video"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/features/mediapreview/ui/MediaPreviewSubscriptionNudgeFragment;->i(Ljava/lang/String;)V
                return-void
            """
        )
        VideoViewHolderShowSubscriptionFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val hideNewsFeedAdsPatch = patch {
    execute {
        AdsViewHolderBindFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val spoofLocalSubscriptionEntityPatch = patch {
    execute {
        SubscriptionStatusEntityConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p1, "ACTIVE"
                const-string p2, "PREMIUM"
            """
        )
    }
}

private val spoofSubsDataDtoPatch = patch {
    execute {
        SubsDataDTOConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p3, "ACTIVE"
                const-string p4, "PREMIUM"
            """
        )
    }
}

private val removeEpaperTrialBannerPatch = patch {
    execute {
        EpaperNudgeFilterFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                move-object/from16 p2, v0
            """
        )
    }
}

private val unlockEpaperSubPatch = patch {
    execute {
        EpaperEditionFetchNetworkFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                iput-boolean v0, p0, Lys3;->e:Z
            """
        )
        EpaperResponseHandlerFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p1, Lur2;->b:Ljava/lang/String;
                iget-object v1, p1, Lur2;->c:Ljava/util/List;
                iget-boolean v2, p1, Lur2;->d:Z
                const/4 v3, 0x0
                new-instance v4, Lur2;
                invoke-direct {v4, v3, v0, v1, v2}, Lur2;-><init>(ILjava/lang/String;Ljava/util/List;Z)V
                move-object p1, v4
            """
        )
        EpaperSubsIntroFragmentFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscription_expire_open_epaper"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionIntroFragment;->i(Ljava/lang/String;)V
            """
        )
        EpaperSubsExpireFragmentFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscription_expire_open_epaper"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionExpireFragment;->i(Ljava/lang/String;)V
            """
        )
        EpaperDetailSubsIntroFragmentFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscription_expire_open_epaper"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperDetailSubscriptionIntroFragment;->i(Ljava/lang/String;)V
            """
        )
    }
}

private val removeBlockerPromptsSubPatch = patch {
    execute {
        BlockerScreenActivityFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            """
        )
    }
}

private val bypassNewsDetailLockPatch = patch {
    execute {
        NewsDetailDtoGetPromptFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
        NewsDetailDtoGetArticleLockTypeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}

private val newsDetailApiVersionPatch = patch {
    execute {
        val remoteMethod = NewsDetailRemoteGetNewsDetailFingerprint.method
        val remoteInsns = remoteMethod.implementation!!.instructions

        for ((index, insn) in remoteInsns.withIndex()) {
            if (insn.opcode == Opcode.CONST_STRING && insn is OneRegisterInstruction) {
                val ref = (insn as ReferenceInstruction).reference
                if (ref is StringReference && (ref.string == "2.0" || ref.string == "1.0")) {
                    val reg = insn.registerA
                    remoteMethod.replaceInstruction(
                        index,
                        "invoke-static {}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->getApiVersion()Ljava/lang/String;"
                    )
                    remoteMethod.addInstructions(
                        index + 1,
                        """
                            move-result-object v$reg
                        """
                    )
                    break
                }
            }
        }
    }
}

private val injectApiToolbarButtonPatch = patch {
    execute {
        val setupMethod = NewsDetailSetupToolbarFingerprint.method
        val setupInsns = setupMethod.implementation!!.instructions
        val returnIndex = setupInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex >= 0) {
            setupMethod.addInstructions(
                returnIndex,
                """
                    invoke-static {p0, p1}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->onToolbarReady(Ljava/lang/Object;Ljava/lang/Object;)V
                """
            )
        }

        UpdateOptionMenuShareNudgeStateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->setFragmentRef(Ljava/lang/Object;)V
                invoke-static {p2}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->injectApiToggleButton(Ljava/lang/Object;)V
            """
        )
    }
}

private val newsDetailAutoRetryPatch = patch {
    execute {
        GetNewsDetailFetchFromNetworkFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->onFetchStarted()V
            """
        )

        val dtoCtor = NewsDetailDtoSerializationConstructorFingerprint.method
        val ctorInsns = dtoCtor.implementation!!.instructions
        for (index in ctorInsns.indices.reversed()) {
            if (ctorInsns[index].opcode == Opcode.RETURN_VOID) {
                dtoCtor.addInstructions(
                    index,
                    """
                        invoke-static/range {p0 .. p0}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->onNewsDetailDtoParsed(Ljava/lang/Object;)V
                    """
                )
            }
        }
    }
}

private val forceActivePremiumStatusUiPatch = patch {
    execute {
        val method = SubscriptionStatusEmitFingerprint.method
         method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->forceActivePremiumState(Ljava/lang/Object;Ljava/lang/Object;)V
            """
        )
    }
}

// ─── Top-level exported patch ────────────────────────────────────────────────

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks e-paper access on login, unlock full news and video without login and adds manual premium switching in news feed.",
    default = true
) {
    compatibleWith(DIVYABHASKAR_COMPATIBILITY)
    extendWith("extensions/divyabhaskar.mpe")

    dependsOn(dismissMediaPreviewNudgeAndVideoGatePatch)
    dependsOn(hideNewsFeedAdsPatch)
    dependsOn(newsDetailAutoRetryPatch)
    dependsOn(spoofLocalSubscriptionEntityPatch)
    dependsOn(spoofSubsDataDtoPatch)
    dependsOn(removeEpaperTrialBannerPatch)
    dependsOn(unlockEpaperSubPatch)
    dependsOn(removeBlockerPromptsSubPatch)
    dependsOn(bypassNewsDetailLockPatch)
    dependsOn(newsDetailApiVersionPatch)
    dependsOn(injectApiToolbarButtonPatch)
    dependsOn(forceActivePremiumStatusUiPatch)
}