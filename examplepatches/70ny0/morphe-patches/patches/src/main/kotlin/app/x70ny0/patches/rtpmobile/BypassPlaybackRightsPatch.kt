package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

// Removes the client-side rights check that blocks titles marked without online broadcast rights.
// The app reads a "rights" integer from the rights_api URL (no auth) into RtpChannel and
// RtpEpisodeAsset, then b2.f(url) returns a t0 result: a = allowed, b = optional block image URL.
// It sets a = false when rights != 1. Forcing f to return an allowed result covers the phone and
// TV layouts and the Cast callers, since they all read their rights through this one method.
// t0 has fields a:Z (allowed) and b:Ljava/lang/String; (image). b2.f is pinned to 2.0.75.
@Suppress("unused")
val bypassPlaybackRightsPatch = patch(
    name = "Bypass playback rights check",
    description = "Treats every title as having online broadcast rights, so playback is never " +
        "blocked by the client-side rights check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        Fingerprint(
            definingClass = "Lpt/rtp/play/utils/b2;",
            name = "f",
            returnType = "Lpt/rtp/play/utils/t0;",
            parameters = listOf("Ljava/lang/String;"),
        ).method.addInstructions(
            0,
            """
                new-instance v0, Lpt/rtp/play/utils/t0;
                invoke-direct {v0}, Lpt/rtp/play/utils/t0;-><init>()V
                const/4 v1, 0x1
                iput-boolean v1, v0, Lpt/rtp/play/utils/t0;->a:Z
                const-string v1, ""
                iput-object v1, v0, Lpt/rtp/play/utils/t0;->b:Ljava/lang/String;
                return-object v0
            """.trimIndent(),
        )
    }
}
