package app.template.patches.cricfy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_CRICFY_TV
import app.template.patches.shared.patching.addOptionMarker
import app.template.patches.shared.patching.checkOptionMarker
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val gotoOpcodes = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

@Suppress("unused")
val removeAdsAndRestrictionsPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Removes ad and sponsor interruptions, promo messages, and push notifications (silent Remote Config refreshes remain). Optional switches bypass forced-update and clone/sniffer checks and can auto-decline a fresh CashRaven consent request.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICFY_TV)

    val hidePromoMarquee by booleanOption(
        key = "hidePromoMarquee",
        default = true,
        title = "Hide promo message card",
        description = "Hides the message and its link on Home, Player, and Floating Player.",
    )
    val bypassUpdateGate by booleanOption(
        key = "bypassUpdateGate",
        default = true,
        title = "Skip forced-update block",
        description = "Keeps Remote Config and optional update information; only the forced block is bypassed.",
    )
    val blockPromoPushNotifications by booleanOption(
        key = "blockPromoPushNotifications",
        default = true,
        title = "Block push notifications",
        description = "Suppresses push notifications while preserving silent Remote Config refreshes.",
    )
    val bypassEnvironmentChecks by booleanOption(
        key = "bypassEnvironmentChecks",
        default = false,
        title = "Bypass clone and sniffer checks",
        description = "Skips clone, work-profile, and network-inspection checks. TV detection and notification permission handling remain.",
    )
    val autoDeclineCashRavenOnFreshInstall by booleanOption(
        key = "autoDeclineCashRavenOnFreshInstall",
        default = true,
        title = "Auto-decline fresh CashRaven consent",
        description = "On the verified Splash startup path, declines when no consent decision is saved. Manual requests and saved decisions keep the stock flow.",
    )

    execute {
        check(
            packageMetadata.packageName == "com.cricfytv.sports" &&
                packageMetadata.versionName == "7.6" && packageMetadata.versionCode == "56",
        ) { "This patch only supports CRICFy TV 7.6 (versionCode 56)." }

        val stockCashRavenGate = AppCashRavenEnabledFingerprint.matchOrNull() != null
        val optionMarkerToAdd = checkOptionMarker(
            "Lcom/android/vending/App;", "ginCricfyStage1Options",
            listOf(
                hidePromoMarquee,
                bypassUpdateGate,
                blockPromoPushNotifications,
                bypassEnvironmentChecks,
                autoDeclineCashRavenOnFreshInstall,
            ),
            pristine = stockCashRavenGate,
        ) ?: return@execute

        check(AdMavenManagerFingerprint.matchOrNull() != null) {
            "Could not locate the exact 7.6 AdMaven manager constructor."
        }

        check(AdMavenEligibilityFingerprint.matchOrNull() != null) {
            "Could not locate the 7.6 AdMaven eligibility/cooldown check."
        }
        replaceMethodBody(
            AdMavenEligibilityFingerprint.repairedMethod,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        check(SponsorBannerEnabledFingerprint.matchOrNull() != null) {
            "Could not locate the 7.6 sponsor-banner enable check."
        }
        replaceMethodBody(
            SponsorBannerEnabledFingerprint.repairedMethod,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        check(SponsorBannerRenderFingerprint.matchOrNull() != null) {
            "Could not locate the 7.6 sponsor-banner renderer."
        }
        replaceMethodBody(SponsorBannerRenderFingerprint.repairedMethod, "return-void")
        check(SponsorGateDispatcherFingerprint.matchOrNull() != null) {
            "Could not locate the 7.6 sponsor-gate dispatcher."
        }
        replaceMethodBody(
            SponsorGateDispatcherFingerprint.repairedMethod,
            """
                invoke-interface/range {p3 .. p3}, Lrz0;->invoke()Ljava/lang/Object;
                return-void
            """,
        )

        check(MainActivityStartupPromosFingerprint.matchOrNull() != null) {
            "Could not locate both 7.6 startup promotion flows in MainActivity.onCreate."
        }
        val mainCreate = MainActivityStartupPromosFingerprint.repairedMethod
        val mainMatches = MainActivityStartupPromosFingerprint.instructionMatches
        skipTelegramDialog(mainCreate, mainMatches[0].index, mainMatches[1].index, mainMatches[2].index)
        skipStartupCustomAd(mainCreate, mainMatches[2].index, mainMatches[3].index)

        if (hidePromoMarquee == true) {
            check(PromoMessageLoaderFingerprint.matchOrNull() != null) {
                "Could not locate the 7.6 promo message-card loader."
            }
            replaceMethodBody(
                PromoMessageLoaderFingerprint.repairedMethod,
                """
                    iget-object v0, p0, Lcom/cricfytv/sports/databinding/MessageLyBinding;->a:Lcom/google/android/material/card/MaterialCardView;
                    const/16 v1, 0x8
                    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                    return-void
                """,
            )
        }

        if (bypassEnvironmentChecks == true) {
            check(EnvironmentSnifferCheckFingerprint.matchOrNull() != null) {
                "Could not locate the 7.6 installed-sniffer scan."
            }
            replaceMethodBody(
                EnvironmentSnifferCheckFingerprint.repairedMethod,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
            check(SplashEnvironmentGateFingerprint.matchOrNull() != null) {
                "Could not locate the 7.6 Splash clone/profile admission flow."
            }
            val splash = SplashEnvironmentGateFingerprint.repairedMethod
            val finishCalls = splash.instructions.withIndex().filter { (_, instruction) ->
                val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                method?.definingClass == "Landroid/app/Activity;" && method.name == "finishAffinity"
            }.map { it.index }
            check(finishCalls.size == 2) {
                "Expected the two verified 7.6 Splash admission exits, found ${finishCalls.size}."
            }
            finishCalls.sortedDescending().forEach { splash.removeInstructions(it, 1) }
        }

        if (bypassUpdateGate == true) {
            check(SplashUpdateObserverFingerprint.matchOrNull() != null) {
                "Could not locate the 7.6 Splash update observer."
            }
            val observer = SplashUpdateObserverFingerprint.repairedMethod
            val putBooleanIdx = SplashUpdateObserverFingerprint.instructionMatches[1].index
            val putBoolean = observer.instructions[putBooleanIdx] as? FiveRegisterInstruction
                ?: error("The 7.6 forceUpdate bundle write no longer uses the expected register format.")
            val forceUpdateRegister = putBoolean.registerE
            check(forceUpdateRegister >= 0) { "Invalid forceUpdate register in Splash observer." }
            // Do not zero forceUpdateRegister: later update branches still read that value. Pick
            // a genuinely dead low local for this one call's false argument instead.
            val firstParameter = observer.receiverRegister()
            val falseRegister = observer.findFreeRegister(
                putBooleanIdx,
                listOf(putBoolean.registerC, putBoolean.registerD, forceUpdateRegister),
            )
            check(falseRegister in 0 until firstParameter && falseRegister < 16 &&
                falseRegister != forceUpdateRegister) {
                "No safe low local register for the forced-update false argument: $falseRegister"
            }
            observer.replaceInstruction(
                putBooleanIdx,
                "invoke-virtual {v${putBoolean.registerC}, v${putBoolean.registerD}, v$falseRegister}, " +
                    "Landroid/os/BaseBundle;->putBoolean(Ljava/lang/String;Z)V",
            )
            observer.addInstructions(putBooleanIdx, "const/4 v$falseRegister, 0x0")
            check(observer.instructions[putBooleanIdx + 1].let { instruction ->
                val call = instruction as? FiveRegisterInstruction
                call?.registerE == falseRegister &&
                    (instruction as? ReferenceInstruction)?.reference.toString() ==
                    "Landroid/os/BaseBundle;->putBoolean(Ljava/lang/String;Z)V"
            }) { "The forced-update argument rewrite was not emitted correctly" }
        }

        if (blockPromoPushNotifications == true) {
            check(PushNotificationHandlerFingerprint.matchOrNull() != null) {
                "Could not locate the 7.6 push handler and its silent Remote Config early return."
            }
            val pushMatches = PushNotificationHandlerFingerprint.instructionMatches
            val rcReturnIdx = pushMatches[1].index
            val notificationStartIdx = pushMatches[2].index
            check(notificationStartIdx > rcReturnIdx) {
                "The 7.6 push notification path no longer follows the type 3 Remote Config return."
            }
            suppressPushNotifications(
                PushNotificationHandlerFingerprint.repairedMethod,
                rcReturnIdx,
                notificationStartIdx,
            )
        }

        if (autoDeclineCashRavenOnFreshInstall == true) {
            installCashRavenAutoDecline()
        }

        addOptionMarker("Lcom/android/vending/App;", optionMarkerToAdd)
    }
}

private fun Opcode.isConditionalBranch() = this in setOf(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)

private fun skipTelegramDialog(method: MutableMethod, dialogConfigIdx: Int, bindingInflateIdx: Int, fullTriesIdx: Int) {
    val instructions = method.instructions.toList()
    require(dialogConfigIdx < bindingInflateIdx) { "Telegram dialog config anchor must precede its binding." }
    val dialogInflaterIdx = (dialogConfigIdx until bindingInflateIdx).singleOrNull { idx ->
        val reference = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == "Landroid/app/Activity;" && reference.name == "getLayoutInflater"
    } ?: error("Could not uniquely locate the Telegram dialog's inflater call.")
    val dialogWindowStart = maxOf(0, dialogInflaterIdx - 6)
    val candidates = (dialogWindowStart until dialogInflaterIdx).filter { instructions[it].opcode.isConditionalBranch() }
    val dialogEntryBranchIdx = candidates.lastOrNull() ?: error(
        "Could not locate a conditional entry immediately before the Telegram dialog; inflater=$dialogInflaterIdx, window=" +
            (dialogWindowStart until dialogInflaterIdx).joinToString { "$it:${instructions[it].opcode}" },
    )
    val dialogBranchTarget = (instructions[dialogEntryBranchIdx] as? BuilderOffsetInstruction)?.target?.location?.index
        ?: error("Telegram dialog entry branch has no control-flow target.")
    check(dialogBranchTarget == dialogInflaterIdx) {
        "Telegram dialog entry branch target $dialogBranchTarget does not land at its inflater entry $dialogInflaterIdx."
    }
    val skipTarget = (dialogEntryBranchIdx + 1 until dialogInflaterIdx).mapNotNull { idx ->
        (instructions[idx] as? BuilderOffsetInstruction)?.takeIf {
            it.opcode in gotoOpcodes &&
                it.target.location.index > bindingInflateIdx && it.target.location.index < fullTriesIdx
        }?.target
    }.singleOrNull() ?: error("Could not uniquely locate the Telegram dialog's normal-flow continuation.")
    method.replaceInstruction(dialogEntryBranchIdx, BuilderInstruction30t(Opcode.GOTO_32, skipTarget))
}

private fun skipStartupCustomAd(method: MutableMethod, fullTriesIdx: Int, customAdInflateIdx: Int) {
    val instructions = method.instructions.toList()
    fun targetOf(idx: Int) = (instructions[idx] as? BuilderOffsetInstruction)?.target?.location?.index

    val gates = (fullTriesIdx + 1 until customAdInflateIdx).filter { idx ->
        instructions[idx].opcode.isConditionalBranch() &&
            targetOf(idx)?.let { it in (fullTriesIdx + 1) until customAdInflateIdx } == true
    }
    val (gateIdx, skipTarget) = gates.mapNotNull { gate ->
        val gateTarget = (instructions[gate] as BuilderOffsetInstruction).target.location.index
        (gate + 1 until gateTarget).mapNotNull { idx ->
            (instructions[idx] as? BuilderOffsetInstruction)?.takeIf {
                it.opcode in gotoOpcodes && it.target.location.index > customAdInflateIdx
            }?.target
        }.singleOrNull()?.let { gate to it }
    }.singleOrNull() ?: error("Could not uniquely locate the custom full-screen ad gate and its normal-flow exit.")
    method.replaceInstruction(gateIdx, BuilderInstruction30t(Opcode.GOTO_32, skipTarget))
}


/**
 * Suppress only the visible-notification path. The type-3 Remote Config path is retained through
 * its original return; every other type branches to that same return. The old suffix is deliberately
 * left in place as unreachable code: deleting it would require retargeting labels and try/catch
 * regions, and the stock method has an exception region in that suffix.
 */
private fun suppressPushNotifications(
    method: MutableMethod,
    remoteConfigApplyIdx: Int,
    notificationStartIdx: Int,
) {
    val implementation = method.implementation ?: error("Push handler has no implementation")
    val instructions = implementation.instructions.toList()
    check(remoteConfigApplyIdx in instructions.indices && notificationStartIdx in instructions.indices &&
        remoteConfigApplyIdx < notificationStartIdx) {
        "Invalid push-handler anchors"
    }
    val returns = (remoteConfigApplyIdx + 1 until notificationStartIdx).filter {
        instructions[it].opcode == Opcode.RETURN_VOID
    }
    check(returns.size == 1 && returns.single() + 1 == notificationStartIdx) {
        "Expected the type-3 return immediately before the notification path"
    }
    val returnIdx = returns.single()

    val branches = (0 until remoteConfigApplyIdx).filter {
        implementation.branchTargetIndex(it) == notificationStartIdx
    }
    check(branches.size == 1) { "Expected one branch into the notification path" }
    val branchIdx = branches.single()
    val branch = instructions[branchIdx] as? TwoRegisterInstruction
        ?: error("The push type branch does not use two registers")
    check(branch.opcode == Opcode.IF_NE) { "Unexpected push type branch opcode" }
    val typeRegister = branch.registerB
    val typeConstantIdx = (branchIdx - 2 until branchIdx).singleOrNull { idx ->
        val constant = instructions[idx] as? NarrowLiteralInstruction
        constant?.narrowLiteral == 3 && (instructions[idx] as? OneRegisterInstruction)?.registerA == typeRegister
    } ?: error("Could not verify the type-3 constant and branch register")
    check(typeConstantIdx < branchIdx)

    // No retained branch may enter the suffix after the rewrite. Also reject any try region that
    // starts in the retained prefix, since its handler could otherwise provide another entry.
    val incoming = (0 until notificationStartIdx).filter { idx ->
        val target = implementation.branchTargetIndex(idx)
        target != null && target >= notificationStartIdx
    }
    check(incoming == listOf(branchIdx)) {
        "Unexpected retained branches into the notification suffix: $incoming"
    }
    val cutAddress = implementation.codeAddressAt(notificationStartIdx)
    check(implementation.tryBlocks.none { it.startCodeAddress < cutAddress }) {
        "A try region crosses the push truncation boundary; refusing to rewrite it"
    }

    implementation.retargetBranch(branchIdx, returnIdx)
    check(implementation.branchTargetIndex(branchIdx) == returnIdx)
    check((0 until notificationStartIdx).none { idx ->
        val target = implementation.branchTargetIndex(idx)
        target != null && target >= notificationStartIdx
    }) { "A retained branch still enters the notification suffix" }
}
