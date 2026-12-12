package semicoloncolonel.mobilestream.patches.weatherchannel.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.weatherchannel.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Experimental. The app decides premium from one list on AppState:
// getPremiumSubscriptions() returns an ImmutableList<String>, and every
// feature check reads it with isEmpty() (or joins it for a web view). An
// empty list means free; any entry means premium.
//
// This rewrites that getter to return a one-element list. The UI then treats
// the user as premium. Whether the locked content actually loads depends on
// whether the server re-checks the entitlement on the request. Marked
// experimental until that is confirmed on a device.
// ─────────────────────────────────────────────────────────────────────────────

private object GetPremiumSubscriptionsFingerprint : Fingerprint(
    definingClass = "Lcom/weather/corgikit/context/AppState;",
    name = "getPremiumSubscriptions",
    returnType = "Lkotlinx/collections/immutable/ImmutableList;",
    parameters = emptyList(),
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Makes the app treat the user as premium by " +
        "returning a non-empty subscription list. Locked content may still " +
        "be withheld by the server.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        GetPremiumSubscriptionsFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                const-string v1, "premium"
                invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                invoke-static {v0}, Lkotlinx/collections/immutable/ExtensionsKt;->toImmutableList(Ljava/lang/Iterable;)Lkotlinx/collections/immutable/ImmutableList;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
