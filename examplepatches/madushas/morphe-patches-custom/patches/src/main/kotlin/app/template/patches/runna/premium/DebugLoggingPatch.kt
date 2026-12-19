package app.template.patches.runna.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * ALPHA diagnostic — must not ship in a release bundle.
 *
 * Adds PII-safe `Log.i("MorpheRunna", …)` markers to the two premium hooks:
 *
 * - at the head of the RevenueCat entitlement mapper: proof that the JS layer
 *   pulled customer info through the bridge (the entitlement spoof was consulted);
 * - in the Expo fetch text callback, before the plan-marker gate: whether each
 *   response is plan-shaped (gate will rewrite) or not (gate skips). The
 *   hit/skip distribution is the evidence for screen-freeze triage: account and
 *   billing screens must log SKIP, plan loads must log HIT.
 *
 * Message constants only — no payload content ever reaches logcat.
 */
@Suppress("unused")
val runnaDebugLoggingPatch = bytecodePatch(
    name = "Debug: log premium hooks (alpha)",
    description = "ALPHA ONLY — log markers for the premium entitlement spoof and the " +
        "plan-response rewrite gate (tag MorpheRunna). Use to triage freezes and " +
        "verify the gate scopes correctly. Remove before any release build.",
    default = false,
) {
    category("Debug")
    compatibleWith(COMPATIBILITY_RUNNA)

    dependsOn(unlockPremiumPatch)

    execute {
        // The dependency ran first, so the text callback already carries the gate.
        // Re-locate the decode anchor — its index is unchanged (the gate was
        // inserted after it) — and log before the gate block.
        val textCallback = ExpoFetchTextResponseFingerprint.method
        val decodeIndex = textCallback.implementation!!.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Ljava/lang/String;" &&
                        reference.name == "<init>" &&
                        reference.parameterTypes == listOf("[B", "Ljava/nio/charset/Charset;")
                } == true
        }
        check(decodeIndex >= 0) {
            "Could not find the Expo fetch UTF-8 body decode for debug logging."
        }

        // Same dead scratch registers the gate uses (bytes + charset die at the
        // decode); the gate re-initialises them right after this block.
        val decode = textCallback.getInstruction<FiveRegisterInstruction>(decodeIndex)
        val bodyRegister = decode.getRegisterC()
        val bytesRegister = decode.getRegisterD()
        val charsetRegister = decode.getRegisterE()
        check(setOf(bodyRegister, bytesRegister, charsetRegister).size == 3) {
            "Expo fetch text decode uses overlapping registers."
        }

        val body = smaliRegisterName(textCallback, bodyRegister)
        val scratchA = smaliRegisterName(textCallback, bytesRegister)
        val scratchB = smaliRegisterName(textCallback, charsetRegister)

        textCallback.addInstructions(
            decodeIndex + 1,
            """
                const-string $scratchA, "\"lockedV3\""
                invoke-virtual {$body, $scratchA}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result $scratchB
                if-eqz $scratchB, :morphe_dbg_nonplan
                const-string $scratchA, "MorpheRunna"
                const-string $scratchB, "premium gate: HIT (plan payload, rewriting)"
                invoke-static {$scratchA, $scratchB}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                goto :morphe_dbg_done
                :morphe_dbg_nonplan
                const-string $scratchA, "MorpheRunna"
                const-string $scratchB, "premium gate: SKIP (non-plan payload)"
                invoke-static {$scratchA, $scratchB}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                :morphe_dbg_done
                const-string $scratchA, "sticker"
                invoke-virtual {$body, $scratchA}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result $scratchB
                if-eqz $scratchB, :morphe_dbg_no_dump
                invoke-virtual {$body}, Ljava/lang/String;->length()I
                move-result $scratchB
                const/16 $scratchA, 0x320
                invoke-static {$scratchB, $scratchA}, Ljava/lang/Math;->min(II)I
                move-result $scratchB
                const/4 $scratchA, 0x0
                invoke-virtual {$body, $scratchA, $scratchB}, Ljava/lang/String;->substring(II)Ljava/lang/String;
                move-result-object $scratchA
                const-string $scratchB, "MorpheRunna-CAT"
                invoke-static {$scratchB, $scratchA}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                :morphe_dbg_no_dump
                const-string $scratchA, "subscriptionStatus"
                invoke-virtual {$body, $scratchA}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result $scratchB
                if-eqz $scratchB, :morphe_dbg_no_sub
                invoke-virtual {$body}, Ljava/lang/String;->length()I
                move-result $scratchB
                const/16 $scratchA, 0x320
                invoke-static {$scratchB, $scratchA}, Ljava/lang/Math;->min(II)I
                move-result $scratchB
                const/4 $scratchA, 0x0
                invoke-virtual {$body, $scratchA, $scratchB}, Ljava/lang/String;->substring(II)Ljava/lang/String;
                move-result-object $scratchA
                const-string $scratchB, "MorpheRunna-SUB"
                invoke-static {$scratchB, $scratchA}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                :morphe_dbg_no_sub
            """,
        )

        // Proof of life for the entitlement spoof: log when the JS bridge pulls
        // the customer-info map through the patched mapper.
        EntitlementInfosMapperFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "MorpheRunna"
                const-string v1, "entitlement mapper: called (spoof active)"
                invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
    }
}
