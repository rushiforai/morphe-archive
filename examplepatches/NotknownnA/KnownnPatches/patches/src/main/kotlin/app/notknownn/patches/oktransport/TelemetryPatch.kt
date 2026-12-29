package app.notknownn.patches.oktransport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.oktransport.Constants.COMPATIBILITY_OKTRANSPORT

@Suppress("unused")
val oktTelemetryPatch = patch(
    name = "Reduce telemetry",
    description = "Reduces analytics and crash reporting.",
    default = true
) {
    compatibleWith(COMPATIBILITY_OKTRANSPORT)

    execute {
        // DataTransport CCT POST stub. The caller (1.53: p1.1/k.smali:1881; 1.51: l1.1/k.smali)
        // dereferences the result (iget-object ->c, check-cast URL, compare ->a to 0xc8), so the
        // method must return a real response object; void/null would NPE the uploader thread.
        // .locals 21 on both; v0..v4 valid (v3/v4 wide pair for J).
        // 1.53 response class LX4/p (ctor (ILjava/net/URL;J)V, fields a/b/c);
        // 1.51 response class Ld1/c (case-sensitive, not Play-Core LD1/c).
        val cctPostV153 = CctPostV153Fingerprint.matchSingleOrNull("1.53 LI3/b.b")
            ?: CctPostV153FallbackFingerprint.matchSingleOrNull("1.53 LX4/p return type")
        if (cctPostV153 != null) {
            cctPostV153.addInstructions(
                0,
                """
                    new-instance v0, LX4/p;
                    const/16 v1, 0xc8
                    const/4 v2, 0x0
                    const-wide/16 v3, 0x0
                    invoke-direct {v0, v1, v2, v3, v4}, LX4/p;-><init>(ILjava/net/URL;J)V
                    return-object v0
                """
            )
        } else {
            val cctPostV151 = CctPostFingerprint.matchSingleOrNull("1.51 H0/e.c")
                ?: CctPostFallbackFingerprint.matchSingleOrNull("1.51 Ld1/c return type")
                ?: throw PatchException(
                    "Could not find the OK Transporte Madrid CCT uploader " +
                        "(1.53 LI3/b.b or 1.51 H0/e.c)."
                )
            cctPostV151.addInstructions(
                0,
                """
                    new-instance v0, Ld1/c;
                    const/16 v1, 0xc8
                    const/4 v2, 0x0
                    const-wide/16 v3, 0x0
                    invoke-direct {v0, v1, v2, v3, v4}, Ld1/c;-><init>(ILjava/net/URL;J)V
                    return-object v0
                """
            )
        }

        // Optional, safe: referrer callback lambda (1.53 LP4/J, 1.51 Lo4/C). Overwrite p2 with
        // "{}" before the original MainActivity.s("onGetPlayStoreReferrerJSONSuccess", p2, p1)
        // call, so the web never receives the real Play install-referrer payload. The synthetic
        // method name may drift, so skip silently if neither locator resolves.
        // .locals 1; p2 is a parameter.
        val referrerMethod = ReferrerCallbackV153Fingerprint.matchSingleOrNull("1.53 P4/J referrer lambda")
            ?: ReferrerCallbackFingerprint.matchSingleOrNull("1.51 Lo4/C referrer lambda")
        referrerMethod?.addInstructions(
            0,
            "const-string p2, \"{}\""
        )
    }
}
