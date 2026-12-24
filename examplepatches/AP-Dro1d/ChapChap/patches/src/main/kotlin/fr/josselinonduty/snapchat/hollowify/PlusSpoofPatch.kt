package fr.josselinonduty.snapchat.hollowify

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"

// Snapchat+ client-side subscription state: Valdi record nmg0 is SubscriptionInfo(isSubscribed=...)
// built in fpq.m() from the view-model boolean and handed to Valdi views. Hooked at the constructor
// tail so the runtime switch can flip the isSubscribed field (field 'a') to true.
object SubscriptionInfoCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "I"),
    // 14.33.1.0: Lnmg0; 14.37.0.56: Lbih0; — single boolean isSubscribed (field a).
    custom = { _, classDef -> classDef.type == "Lnmg0;" || classDef.type == "Lbih0;" },
)

// The real Valdi gate: dx01.a() maps vx01.c (x7j0 PlusSubscriptionState) through eux0.q0, which
// returns x7j0.b; that Observable<Boolean> is the isSnapchatPlusObservable given to Valdi contexts
// (e.g. si71 chat wallpapers). Hook x7j0.<init>(mw01) tail and force field b (subscribed) true.
object PlusStateCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    // Structural: PlusSubscriptionState exposes a():SubscriptionInfo and boolean fields b..f.
    // 14.33.1.0: Lx7j0;, 14.37.0.56: Lkak0;.
    custom = { _, classDef ->
        classDef.fields.any { it.name == "b" && it.type == "Z" } &&
            classDef.methods.any {
                it.name == "a" && it.returnType == "Lcom/snap/modules/plus_api/SubscriptionInfo;"
            }
    },
)

val plusSpoofPatch = patch(
    name = "Snapchat+ state spoof",
    description = "Account risk: Client-side Snapchat+ subscription state hook: forces the subscribed flag on " +
        "PlusSubscriptionState (x7j0.<init>, the source of Valdi isSnapchatPlusObservable via " +
        "eux0.q0/dx01.a) and on Valdi SubscriptionInfo records (nmg0.<init>) when the runtime " +
        "switch is on. Local UI state only; server-gated Plus features stay server-side. " +
        "Runtime switch: Auto & Score -> Snapchat+ state spoof.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        val ctor = SubscriptionInfoCtorFingerprint.method
        val last = ctor.implementation!!.instructions.count() - 1
        ctor.addInstructions(
            last,
            "invoke-static/range {p0 .. p0}, $HOOKS->onSubscriptionInfoBuilt(Ljava/lang/Object;)V",
        )
        val stateCtor = PlusStateCtorFingerprint.method
        val stateLast = stateCtor.implementation!!.instructions.count() - 1
        stateCtor.addInstructions(
            stateLast,
            "invoke-static/range {p0 .. p0}, $HOOKS->onPlusStateBuilt(Ljava/lang/Object;)V",
        )
        // Unlock Snapchat+ FeatureCatalog: force every Boolean catalog field true at construction.
        val catalog = mutableClassDefBy("Lcom/snap/plus/FeatureCatalog;")
        catalog.methods.filter { it.name == "<init>" && it.implementation != null }.forEach { ctor ->
            val last = ctor.implementation!!.instructions.count() - 1
            ctor.addInstructions(
                last,
                "invoke-static/range {p0 .. p0}, $HOOKS->onFeatureCatalogBuilt(Ljava/lang/Object;)V",
            )
        }
        addManifestMeta(META_PREFIX + "plus_spoof")
    }
}
