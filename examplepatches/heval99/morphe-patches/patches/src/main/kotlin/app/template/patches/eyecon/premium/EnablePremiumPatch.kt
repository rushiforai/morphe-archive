package app.template.patches.eyecon.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionsChecked

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks Premium features that are checked on the device.",
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // 1. The cached entitlement getter returns Boolean.TRUE instead of re-checking the cache.
        // p0 is reused for the result because the method returns at once.
        CachedPremiumFingerprint.method.addInstructionsChecked(
            0,
            """
                sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object p0
            """,
        )

        // 2. The free-premium window is always open.
        FreePremiumActiveFingerprint.method.returnEarly(true)

        // 3. Every one-off feature purchase reads as bought. This unlocks the locally gated
        // features (Ai chat, Talk to me, Whatsapp Id, Custom background); AI replies and lookups
        // still come from Eyecon's servers.
        FeaturePurchasedFingerprint.method.returnEarly(true)
    }
}
