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
        // LH0/e.c(Object)Ld1/c - DataTransport CCT POST stub.
        // The caller (smali/l1.1/k.smali:1886) does make-result-object, iget-object ->c and
        // check-cast to java.net.URL (null is castable), then compares ->a against 0xc8. So the
        // method must return a real Ld1/c; returning void/null would NPE the uploader thread.
        // .locals 21, so v0..v4 are valid. Ld1/c ctor is (ILjava/net/URL;J)V with fields
        // a=I(int), c=Object(URL), b=J(long); the long occupies v3/v4.
        val cctPostMethod = CctPostFingerprint.methodOrNull
            ?: CctPostFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the OK Transporte Madrid CCT uploader (H0/e.c).")

        cctPostMethod.addInstructions(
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

        // Optional, safe: Lo4/C referrer callback lambda. Overwrite the referrer result (p2) with
        // "{}" before the original MainActivity.s("onGetPlayStoreReferrerJSONSuccess", p2, p1)
        // call, so the web never receives the real Play install-referrer payload. The synthetic
        // method name may drift, so skip silently if it is not found. .locals 1; p2 is a parameter.
        ReferrerCallbackFingerprint.methodOrNull?.addInstructions(
            0,
            "const-string p2, \"{}\""
        )
    }
}
