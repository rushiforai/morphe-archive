package com.hfbauman.patches.colgate

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.hfbauman.patches.colgate.ColgateConstants.COMPATIBILITY_COLGATE_CONNECT

private const val INTERCEPTOR_CLASS = "Lcom/hfbauman/morphe/extension/colgate/OfflineInterceptor;"
private const val CONFIG_CLASS = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;"

@Suppress("unused")
val offlineModePatch = patch(
    name = "Offline backend fallback",
    description = "Passes API requests through while live servers are available, and seamlessly falls back to local mock responses when offline or after server shutdown. Supports initializing from exported profile data via patch options or Android/data/com.colgate.hum/files/seed.json.",
    default = true
) {
    compatibleWith(COMPATIBILITY_COLGATE_CONNECT)

    extendWith("extensions/colgate.mpe")

    val forceOffline by booleanOption(
        key = "forceOffline",
        default = false,
        title = "Force offline mode",
        description = "Skip live server requests immediately and always use local mock responses."
    )

    val accountEmail by stringOption(
        key = "accountEmail",
        default = "offline@local.hum",
        title = "Offline profile email",
        description = "Email used for the local fallback account (overridden by files/seed.json if present)."
    )

    val firstName by stringOption(
        key = "firstName",
        default = "Colgate User",
        title = "Offline profile first name",
        description = "First name used for the local fallback profile."
    )

    val accountId by stringOption(
        key = "accountId",
        default = "100001",
        title = "Account ID",
        description = "Numeric account ID from your Colgate data export."
    )

    val profileId by stringOption(
        key = "profileId",
        default = "200001",
        title = "Owner Profile ID",
        description = "Numeric owner_profile_id from your Colgate data export."
    )

    val brushingGoalTime by stringOption(
        key = "brushingGoalTime",
        default = "120",
        title = "Brushing goal time (seconds)",
        description = "Target brushing duration in seconds (default 120)."
    )

    val handedness by stringOption(
        key = "handedness",
        default = "R",
        title = "Handedness (R or L)",
        description = "Brushing handedness: R or L."
    )

    execute {
        // 1. Attach OfflineInterceptor right before the first addInterceptor() call in n.c(...)
        val insertIndex = OkHttpClientCreateFingerprint.instructionMatches.first().index
        val forceFlag = if (forceOffline == true) "0x1" else "0x0"
        val escEmail = (accountEmail ?: "offline@local.hum").replace("\\", "\\\\").replace("\"", "\\\"")
        val escName = (firstName ?: "Colgate User").replace("\\", "\\\\").replace("\"", "\\\"")
        val escAccId = (accountId ?: "100001").trim().replace("\"", "")
        val escProfId = (profileId ?: "200001").trim().replace("\"", "")
        val escGoal = (brushingGoalTime ?: "120").trim().replace("\"", "")
        val escHand = (handedness ?: "R").replace("\\", "\\\\").replace("\"", "\\\"")

        // Attach OfflineInterceptor using p0 (OkHttpClient.Builder) — zero temp registers touched.
        OkHttpClientCreateFingerprint.method.addInstruction(
            insertIndex,
            "invoke-static {p0}, $INTERCEPTOR_CLASS->attach(Ljava/lang/Object;)V"
        )

        // Override OfflineConfig default getters (each guaranteed to have >= 1 register).
        DefaultForceOfflineFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, $forceFlag
                return v0
            """
        )
        DefaultAccountIdFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$escAccId"
                return-object v0
            """
        )
        DefaultProfileIdFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$escProfId"
                return-object v0
            """
        )
        DefaultEmailFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$escEmail"
                return-object v0
            """
        )
        DefaultFirstNameFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$escName"
                return-object v0
            """
        )
        DefaultGoalTimeFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$escGoal"
                return-object v0
            """
        )
        DefaultHandednessFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$escHand"
                return-object v0
            """
        )

        // 2. Neutralize TokenAuthenticator so failed 401 refreshes never wipe the local session
        TokenAuthenticatorFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
