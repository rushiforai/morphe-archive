package patches.sggmega

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.fieldRef
import patches.common.literalValue
import patches.common.methodRef
import patches.common.planPatchPass
import patches.common.startsWithConstReturn

/*
 * The rewarded-ad button in the shop dialog (zv0.a) is enabled only when z70.d() returns true, then
 * takes the loaded s92 (z70.b) and posts wh2(z70, s92, 4) on the game view. wh2.run()'s case 4
 * (:pswitch_18) is the only path that shows that s92 and hands it the reward listener x23(6, this).
 *
 * After the Remove ads patch no rewarded ad is ever loaded, so z70.d() is forced true and the case 4
 * block is replaced with a direct call to the callback the AdMob listener would have invoked:
 * x23.b(Low). That callback is the real reward path: it adds the amount to currency 1 (`t`, tokens),
 * refreshes the token HUD (yu0.H(value, 1)) and, in this patch, also adds the same amount to
 * currency 0 (`c`, coins) and refreshes the coin HUD (yu0.H(value, 0)).
 *
 * The coin-credit block is prepended to x23.b so it runs on every reward; the token amount is the
 * constant 25 that replaces the AdMob RewardItem.getAmount()/getType() calls. The original
 * "if (tokens >= xo1.j) xo1.h(0)" check and the "zv0 screen null" branch stay intact.
 *
 * Re-patch safety: each of the three anchors (z70.d, x23.b, wh2.run case 4) is classified as STOCK,
 * ALREADY_PATCHED (exact post-patch shape, accepted from both this Morphe patch and the standalone
 * noads build) or UNRECOGNIZED before anything is edited. Already-patched anchors are skipped with a
 * log line, so a second patch round is a clean no-op instead of failing on the missing
 * RewardItem.getType() / RewardedAd.show anchors.
 */
private const val PATCH_NAME = "Free ad rewards (I Love Crosswords)"
private const val NETWORK_AD_MANAGER = "Lz70;"
private const val REWARD_RUNNABLE = "Lwh2;"
private const val REWARD_CALLBACK = "Lx23;"
private const val REWARD_AMOUNT_SMALI = "0x19" // 25 tokens + 25 coins per tap
private const val REWARD_AMOUNT_ADD = "0x19"

private fun rewardCallbackState(reward: MutableMethod): AnchorState {
    val insns = reward.instructions
    val hasStockRewardRead = insns.any { ins ->
        ins.methodRef()?.let { ref ->
            ref.definingClass == "Low;" && ref.name == "getType" &&
                ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty()
        } == true
    }
    if (hasStockRewardRead) return AnchorState.STOCK

    // Post-patch shape (both this bundle's output and the hand-built noads APK): no RewardItem read,
    // a fixed const/16 25 amount, two ca.h(II) credits (tokens + coins) and two yu0.H(II) HUD refreshes.
    val hasFixedAmount = insns.any { it.opcode == Opcode.CONST_16 && it.literalValue() == 0x19 }
    val creditCalls = insns.count { ins ->
        ins.methodRef()?.let { ref ->
            ref.definingClass == "Lca;" && ref.name == "h" &&
                ref.returnType == "V" && ref.parameterTypes == listOf("I", "I")
        } == true
    }
    val hudCalls = insns.count { ins ->
        ins.methodRef()?.let { ref ->
            ref.definingClass == "Lyu0;" && ref.name == "H" &&
                ref.returnType == "V" && ref.parameterTypes == listOf("I", "I")
        } == true
    }
    return if (hasFixedAmount && creditCalls >= 2 && hudCalls >= 2) {
        AnchorState.ALREADY_PATCHED
    } else {
        AnchorState.UNRECOGNIZED
    }
}

private fun rewardRunnableState(run: MutableMethod): AnchorState {
    val insns = run.instructions
    val hasShowCall = insns.any { ins ->
        ins.methodRef()?.let { ref ->
            ref.definingClass == "Ls92;" && ref.name == "b" &&
                ref.returnType == "V" &&
                ref.parameterTypes == listOf("Landroid/app/Activity;", "Lga0;")
        } == true
    }
    if (hasShowCall) return AnchorState.STOCK

    val hasInjectedCtor = insns.any { ins ->
        ins.methodRef()?.let { ref ->
            ref.definingClass == "Lx23;" && ref.name == "<init>" &&
                ref.returnType == "V" &&
                ref.parameterTypes == listOf("I", "Ljava/lang/Object;")
        } == true
    }
    val hasInjectedRewardCall = insns.any { ins ->
        ins.methodRef()?.let { ref ->
            ref.definingClass == "Lx23;" && ref.name == "b" &&
                ref.returnType == "V" && ref.parameterTypes == listOf("Low;")
        } == true
    }
    return if (hasInjectedCtor && hasInjectedRewardCall) {
        AnchorState.ALREADY_PATCHED
    } else {
        AnchorState.UNRECOGNIZED
    }
}

@Suppress("unused")
val xwordsFreeRewardPatch = patch(
    name = PATCH_NAME,
    description = "Rewarded button grants 25 tokens and 25 coins per tap without a video.",
) {
    compatibleWith(COMPATIBILITY_XWORDS)
    dependsOn(xwordsRemoveAdsPatch)

    execute {
        val manager = mutableClassDefBy(NETWORK_AD_MANAGER)
        val rewardedReady = manager.methods.firstOrNull {
            it.name == "d" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: error("I Love Crosswords: rewarded-ready z70.d() not found")

        val callback = mutableClassDefBy(REWARD_CALLBACK)
        val reward = callback.methods.firstOrNull {
            it.name == "b" && it.returnType == "V" && it.parameterTypes == listOf("Low;")
        } ?: error("I Love Crosswords: reward callback x23.b(Low) not found")

        val runnable = mutableClassDefBy(REWARD_RUNNABLE)
        val run = runnable.methods.firstOrNull {
            it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: error("I Love Crosswords: wh2.run() not found")

        val anchors = linkedMapOf(
            "z70.d()" to if (rewardedReady.startsWithConstReturn(1)) {
                AnchorState.ALREADY_PATCHED
            } else {
                AnchorState.STOCK
            },
            "x23.b(Low)" to rewardCallbackState(reward),
            "wh2.run() case 4" to rewardRunnableState(run),
        )
        if (planPatchPass(PATCH_NAME, anchors) == PatchPass.ALREADY_APPLIED) return@execute

        if (anchors["z70.d()"] == AnchorState.STOCK) {
            rewardedReady.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        // --- x23.b(Low): real reward callback, now credits coins too ---
        if (anchors["x23.b(Low)"] == AnchorState.STOCK) {
            // Prepend the coin (currency 0) credit. v0-v2 are the method's own 3 locals and the
            // original body writes them before reading, so this leaves the token path untouched.
            reward.addInstructions(
                0,
                """
                    sget-object v0, Lcom/sgg/mega/b;->a:Lca;
                    const/4 v1, 0x0
                    invoke-virtual {v0, v1}, Lca;->d(I)I
                    move-result v2
                    add-int/lit8 v2, v2, $REWARD_AMOUNT_ADD
                    invoke-virtual {v0, v1, v2}, Lca;->h(II)V
                """.trimIndent(),
            )

            // Replace the RewardItem reads (getType(); getAmount() -> p0) with the fixed 25 amount.
            val amountIdx = reward.instructions.indexOfFirst { ins ->
                val ref = ins.methodRef()
                ref != null && ref.definingClass == "Low;" && ref.name == "getType" &&
                    ref.parameterTypes.isEmpty() && ref.returnType == "Ljava/lang/String;"
            }
            check(amountIdx >= 0) { "I Love Crosswords: RewardItem.getType() call not found in x23.b" }
            reward.replaceInstructions(amountIdx, "const/16 p0, $REWARD_AMOUNT_SMALI\nnop\nnop")

            // After the existing token HUD refresh (yu0.H(tokens, 1)), refresh the coin HUD too.
            // Inserted right after the H call and before the return-void location that carries :cond_1,
            // so the "screen is null" branch still skips both HUD updates while the balance persists.
            val hudIdx = reward.instructions.indexOfFirst { ins ->
                val ref = ins.methodRef()
                ref != null && ref.definingClass == "Lyu0;" && ref.name == "H" &&
                    ref.returnType == "V" && ref.parameterTypes == listOf("I", "I")
            }
            check(hudIdx >= 0) { "I Love Crosswords: token HUD refresh Lyu0.H(II) not found in x23.b" }
            reward.addInstructions(
                hudIdx + 1,
                """
                    sget-object p1, Lcom/sgg/mega/b;->a:Lca;
                    const/4 v2, 0x0
                    invoke-virtual {p1, v2}, Lca;->d(I)I
                    move-result v1
                    invoke-virtual {p0, v1, v2}, Lyu0;->H(II)V
                """.trimIndent(),
            )
        }

        // --- wh2.run() case 4: skip the RewardedAd.show call, invoke the reward callback directly ---
        if (anchors["wh2.run() case 4"] == AnchorState.STOCK) {
            val runInsns = run.instructions
            val showCallIdx = runInsns.indexOfFirst { ins ->
                val ref = ins.methodRef()
                ref != null && ref.definingClass == "Ls92;" && ref.name == "b" &&
                    ref.returnType == "V" &&
                    ref.parameterTypes == listOf("Landroid/app/Activity;", "Lga0;")
            }
            check(showCallIdx >= 0) {
                "I Love Crosswords: RewardedAd show call s92.b not found in wh2.run"
            }
            // Shape of the case-4 block: 11 instructions before the show call, starting with
            // `iget-object v0, p0, Lwh2;->s` and ending with the single return-void after the call.
            val blockStart = showCallIdx - 11
            check(blockStart >= 0) { "I Love Crosswords: wh2 case-4 block start out of range" }
            val firstRef = runInsns[blockStart].fieldRef()
            check(firstRef != null && firstRef.definingClass == "Lwh2;" && firstRef.name == "s") {
                "I Love Crosswords: wh2 case-4 block does not start with wh2.s read"
            }
            // Keep the MethodLocation (and the packed-switch :pswitch_18 label) on the first slot:
            // replace instruction 0, insert the remaining 5 after it, then drop the 12 old instructions.
            run.replaceInstruction(blockStart, "new-instance v0, Lx23;")
            run.addInstructions(
                blockStart + 1,
                """
                    const/4 v1, 0x6
                    invoke-direct {v0, v1, p0}, Lx23;-><init>(ILjava/lang/Object;)V
                    const/4 v1, 0x0
                    invoke-virtual {v0, v1}, Lx23;->b(Low;)V
                    return-void
                """.trimIndent(),
            )
            run.removeInstructions(blockStart + 6, 12)
        }
    }
}
