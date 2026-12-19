package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.methodRef
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.resolveBaseViewDelegateMethods
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hidePromoBannersPatch = bytecodePatch(
    name = "Hide subscription and promotion banners",
    description = "Hides subscription, promotional, social gift sub, and post-ad Turbo upsell banners.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        // 1. React Native TargetedPromotionOffer & CreatorLedPromoStatus GQL filter
        enableGqlFilterFlag("isHidePromoBannersEnabled")

        // 2. Disable AndroidPromoBanners experiment evaluator (Lp0u;->invoke() around Lk7g;->i)
        val promoExpClass = findSingleClass("AndroidPromoBanners experiment") { cls ->
            cls.hasToStringLiteral("AndroidPromoBanners")
        }
        val promoExpEvaluator = findSingleClass("AndroidPromoBanners evaluator") { cls ->
            cls.methods.any { m ->
                "treatment" in m.constStrings() &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.SGET_OBJECT && ins.fieldRef()?.definingClass == promoExpClass.type
                    } == true
            }
        }
        val evalMethod = promoExpEvaluator.methods.first { m ->
            "treatment" in m.constStrings() &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT && ins.fieldRef()?.definingClass == promoExpClass.type
                } == true
        }
        val sgetExpIdx = evalMethod.indexOfFirstInsn("AndroidPromoBanners sget-object") { ins ->
            ins.opcode == Opcode.SGET_OBJECT && ins.fieldRef()?.definingClass == promoExpClass.type
        }
        val treatmentResultIdx = evalMethod.indexOfFirstInsn("AndroidPromoBanners treatment result", startIndex = sgetExpIdx) { ins ->
            ins.opcode == Opcode.MOVE_RESULT
        }
        val treatmentReg = (evalMethod.instructions[treatmentResultIdx] as OneRegisterInstruction).registerA
        val zeroTreatmentOp = if (treatmentReg < 16) "const/4 v$treatmentReg, 0x0" else "const/16 v$treatmentReg, 0x0"
        evalMethod.addInstructions(treatmentResultIdx + 1, zeroTreatmentOp)

        // 3. Theatre promo & campaign banner ComposeView container (Lyc40;->B()V -> Ll240;->O)
        val campaignVisibleClass = findSingleClass("CampaignBannerState.Visible") { cls ->
            cls.hasToStringLiteral("Visible(campaign=")
        }
        val theatreViewDelegate = findSingleClass("TheatreViewDelegate") { cls ->
            cls.fields.any { it.type == campaignVisibleClass.type }
        }
        val updatePromoBanner = theatreViewDelegate.methods.firstOrNull { m ->
            m.parameters.isEmpty() &&
                m.returnType == "V" &&
                m.implementation?.instructions?.let { insns ->
                    insns.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT && ins.fieldRef()?.type == campaignVisibleClass.type
                    } && insns.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT &&
                            ins.fieldRef()?.type == "Landroidx/compose/ui/platform/ComposeView;"
                    }
                } == true
        } ?: throw PatchException("Promo banner update method not found on ${theatreViewDelegate.type}")

        val promoContainerFieldRef = updatePromoBanner.instructions
            .firstOrNull { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ins.fieldRef()?.type == "Landroidx/compose/ui/platform/ComposeView;"
            }?.fieldRef()
            ?: throw PatchException("promo_banner_container field ref not found in ${theatreViewDelegate.type}")
        val bindingFieldRef = updatePromoBanner.instructions
            .firstOrNull { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ins.fieldRef()?.let {
                        it.definingClass == theatreViewDelegate.type &&
                            it.type == promoContainerFieldRef.definingClass
                    } == true
            }?.fieldRef()
            ?: throw PatchException("Theatre binding field ref not found in ${theatreViewDelegate.type}")

        replaceMethodBody(
            targetClass = theatreViewDelegate,
            method = updatePromoBanner,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${bindingFieldRef.definingClass}->${bindingFieldRef.name}:${bindingFieldRef.type}
                iget-object v0, v0, ${promoContainerFieldRef.definingClass}->${promoContainerFieldRef.name}:${promoContainerFieldRef.type}
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )

        // 4. Social Gift Subs Banner in player metadata (Lssg;->y) & channel profile (Lfcz;->a)
        val metadataViewDelegate = findSingleClass("PlayerMetadataViewDelegate") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                cls.fields.any { it.type == "Ltv/twitch/android/core/ui/kit/primitives/avatar/AvatarStories;" } &&
                cls.fields.any { it.type == "Ltv/twitch/android/feature/channelskins/ChannelSkinsCreatorBrandView;" }
        }
        val bindSocialGiftSubs = metadataViewDelegate.methods.firstOrNull { m ->
            m.parameters.size == 2 &&
                m.parameters[0].type == "Ltv/twitch/android/models/Tuid;" &&
                m.returnType == "V" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ins.fieldRef()?.let {
                            it.definingClass == metadataViewDelegate.type &&
                                it.type == "Landroidx/compose/ui/platform/ComposeView;"
                        } == true
                } == true
        } ?: throw PatchException("Social gift subs banner binder not found on ${metadataViewDelegate.type}")
        val socialGiftBannerField = bindSocialGiftSubs.instructions
            .first { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ins.fieldRef()?.let {
                        it.definingClass == metadataViewDelegate.type &&
                            it.type == "Landroidx/compose/ui/platform/ComposeView;"
                    } == true
            }.fieldRef()!!
        replaceMethodBody(
            targetClass = metadataViewDelegate,
            method = bindSocialGiftSubs,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${socialGiftBannerField.definingClass}->${socialGiftBannerField.name}:${socialGiftBannerField.type}
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )

        val socialGiftSubsVm = findSingleClass("SocialGiftSubsBannerViewModel") { cls ->
            cls.methods.any { m -> "social_gift_subs_component_type" in m.constStrings() }
        }
        val socialGiftComposableClass = findSingleClass("SocialGiftSubsBanner composable host") { cls ->
            cls.methods.any { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameters.size == 6 &&
                    m.parameters[0].type == "Ltv/twitch/android/models/Tuid;" &&
                    m.parameters[1].type == "Z" &&
                    m.parameters[3].type == socialGiftSubsVm.type &&
                    m.parameters[5].type == "I"
            }
        }
        val socialGiftComposable = socialGiftComposableClass.methods.first { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameters.size == 6 &&
                m.parameters[0].type == "Ltv/twitch/android/models/Tuid;" &&
                m.parameters[1].type == "Z" &&
                m.parameters[3].type == socialGiftSubsVm.type &&
                m.parameters[5].type == "I"
        }
        replaceMethodBody(
            targetClass = socialGiftComposableClass,
            method = socialGiftComposable,
            localsCount = 0,
            smaliBody = "return-void",
        )

        // 5. After-Ad Turbo Upsell Banner (Lhee;->v, Visible state Lna50;)
        val afterAdPresenter = findSingleClass("AfterAdTurboUpsellPresenter") { cls ->
            cls.methods.any { m -> "afterAdUpsellTimerDisposable" in m.constStrings() }
        }
        val afterAdCtor = afterAdPresenter.methods.first { it.name == "<init>" }
        val stateMachineNewIdx = afterAdCtor.indexOfFirstInsn("StateMachine new-instance in AfterAdPresenter") { ins ->
            ins.opcode == Opcode.NEW_INSTANCE &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                "Ltv/twitch/android/core/mvp/presenter/StateMachine;"
        }
        // The NEW_INSTANCE immediately preceding StateMachine is the initial Hidden state (Loa50;).
        var hiddenStateType: String? = null
        for (i in stateMachineNewIdx - 1 downTo 0) {
            val ins = afterAdCtor.instructions[i]
            if (ins.opcode == Opcode.NEW_INSTANCE) {
                hiddenStateType = ((ins as ReferenceInstruction).reference as TypeReference).type
                break
            }
        }
        val resolvedHiddenStateType = hiddenStateType
            ?: throw PatchException("Initial state class not found in ${afterAdPresenter.type}.<init>")
        val upsellStateBaseType = classDefByOrNull(resolvedHiddenStateType)?.superclass
            ?: throw PatchException("Superclass missing on $resolvedHiddenStateType")
        val upsellVisibleState = findSingleClass("AfterAdTurboUpsellState.Visible") { cls ->
            cls.superclass == upsellStateBaseType && cls.type != resolvedHiddenStateType
        }
        val upsellViewDelegate = findSingleClass("AfterAdTurboUpsellViewDelegate") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                cls.methods.any { m ->
                    m.parameters.size == 1 &&
                        m.parameters[0].type == "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;" &&
                        m.implementation?.instructions?.any { ins ->
                            ins.opcode == Opcode.INSTANCE_OF &&
                                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                                upsellVisibleState.type
                        } == true
                }
        }
        val upsellRender = upsellViewDelegate.methods.first { m ->
            m.parameters.size == 1 &&
                m.parameters[0].type == "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"
        }
        val baseViewDelegateMethods = resolveBaseViewDelegateMethods()
        val visibleCheckIdx = upsellRender.indexOfFirstInsn("AfterAdTurboUpsell Visible instance-of") { ins ->
            ins.opcode == Opcode.INSTANCE_OF &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == upsellVisibleState.type
        }
        val showCallIdx = upsellRender.indexOfFirstInsn(
            "BaseViewDelegate.${baseViewDelegateMethods.setVisibility.name}(I)V show call",
            startIndex = visibleCheckIdx,
        ) { ins ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ins.methodRef()?.let {
                    it.definingClass == baseViewDelegateMethods.setVisibility.definingClass &&
                        it.name == baseViewDelegateMethods.setVisibility.name &&
                        it.parameterTypes == listOf("I")
                } == true
        }
        val receiverReg = (upsellRender.instructions[showCallIdx] as FiveRegisterInstruction).registerC
        upsellRender.addInstructions(
            showCallIdx,
            """
            invoke-virtual/range {v$receiverReg .. v$receiverReg}, ${baseViewDelegateMethods.hide.ref()}
            return-void
            """.trimIndent(),
        )
    }
}
