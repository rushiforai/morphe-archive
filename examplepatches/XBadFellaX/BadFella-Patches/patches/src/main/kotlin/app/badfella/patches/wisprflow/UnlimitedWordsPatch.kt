/*
 * Copyright (C) 2026 V4inwald
 *
 * Based on V4inwald/wispr-flow-patches (GPL-3.0).
 */

package app.badfella.patches.wisprflow

import app.badfella.patches.wisprflow.Constants.COMPATIBILITY_WISPR_FLOW
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val POLICY_CLASS = "Lcom/wispr/payment/wordlimit/WordLimitPolicy;"
private const val ENGINE_CLASS = "Lcom/wispr/payment/wordlimit/WordLimitEngine;"

internal object WordLimitPolicyComputeStateFingerprint : Fingerprint(
    definingClass = POLICY_CLASS,
    name = "computeState",
    returnType = "Lcom/wispr/payment/wordlimit/WordLimitState;",
    parameters = listOf("Z", "I", "Lcom/wispr/payment/wordlimit/WeeklyWordLimits;", "J"),
)

internal object WordLimitEngineResolveLimitedFingerprint : Fingerprint(
    definingClass = ENGINE_CLASS,
    name = "resolveLimited",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("J"),
)

/**
 * Removes the free-plan weekly word limit so dictation keeps working past the quota.
 */
@Suppress("unused")
val unlimitedWordsPatch = bytecodePatch(
    name = "Unlimited words",
    description = "Removes the free-plan weekly word limit, so dictation keeps working past the quota.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    execute {
        WordLimitPolicyComputeStateFingerprint.method.addInstructions(
            0,
            """
                sget-object p0, Lcom/wispr/payment/wordlimit/WordLimitState${'$'}None;->INSTANCE:Lcom/wispr/payment/wordlimit/WordLimitState${'$'}None;
                return-object p0
            """,
        )

        WordLimitEngineResolveLimitedFingerprint.method.addInstructions(
            0,
            """
                sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object p0
            """,
        )
    }
}
