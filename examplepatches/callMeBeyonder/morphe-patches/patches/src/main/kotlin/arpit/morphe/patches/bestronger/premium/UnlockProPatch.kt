package arpit.morphe.patches.bestronger.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.bestronger.shared.Constants.COMPATIBILITY_BESTRONGER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * Product identifier of a real annual Pro purchase.
 *
 * The `shavgerfm` spelling is the one shipped by the app (`com.shavgerfm.bestronger`),
 * not a typo of the package name: it is present exactly once in the 7.8.2 Hermes
 * string table and nowhere in smali or `resources.arsc`. The synthetic purchase
 * reports this product so react-native-iap's JavaScript sees the Pro SKU.
 */
private const val PREMIUM_PRODUCT = "com.shavgerfm.bestronger.yearpremium"

/** Name of the synthetic helper injected into `HybridRnIap`. */
private const val INJECT_HELPER = "morpheInjectPro"

/** Package name written into the synthetic purchase JSON. */
private const val APP_PACKAGE = "com.shvagerfm.bestronger"

/**
 * Builds `public static synthetic morpheInjectPro(java.util.List)java.util.List` on
 * `HybridRnIap`.
 *
 * The helper copies the Play Billing query result into a fresh `ArrayList` (the input
 * can be null when Billing reports an error), appends one synthetic
 * `com.android.billingclient.api.Purchase` and returns the list. The SDK's own
 * `convertToNitroPurchase` then maps every entry, so the synthetic purchase reaches
 * JavaScript through exactly the same `NitroPurchase` conversion as a real one.
 *
 * The purchase JSON is the contract verified from `convertToNitroPurchase`
 * (`HybridRnIap.smali:748`): `orderId` -> id, `productIds` -> productId,
 * `purchaseTime` -> transactionDate, `purchaseToken` -> purchaseToken and
 * purchaseTokenAndroid, `autoRenewing`, `purchaseState` (anything but 4 maps to
 * PURCHASED), `acknowledged` (default true), `packageName` -> packageNameAndroid.
 * `dataAndroid`/`signatureAndroid` come from the `Purchase` fields, i.e. this JSON and
 * the dummy signature. The `NitroPurchase` constructor only null-checks `id`,
 * `productId` and `platform`, all of which are always non-null here.
 *
 * The method is `public` (not `private` as in the old patch): it is called from the
 * nested coroutine class `HybridRnIap$getAvailablePurchases$1`, and ART rejects a
 * private cross-class invoke with `IllegalAccessError`.
 *
 * Registers (`.registers 5`, one parameter in `p0`/`v4`):
 * - `v0` = new `ArrayList`, later the returned list
 * - `v1` = synthetic `Purchase`
 * - `v2` = purchase JSON
 * - `v3` = dummy signature
 */
private fun buildInjectProHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            INJECT_HELPER,
            listOf(ImmutableMethodParameter("Ljava/util/List;", null, "purchases")),
            "Ljava/util/List;",
            AccessFlags.PUBLIC.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(5),
        )
    )

    method.addInstructions(
        0,
        """
            new-instance v0, Ljava/util/ArrayList;
            invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

            if-eqz p0, :skip_original
            invoke-interface {v0, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z
            :skip_original

            new-instance v1, Lcom/android/billingclient/api/Purchase;
            const-string v2, "{\"orderId\":\"morphe-pro\",\"productIds\":[\"${PREMIUM_PRODUCT}\"],\"purchaseTime\":1730000000000,\"purchaseToken\":\"morphe-pro-token\",\"autoRenewing\":true,\"purchaseState\":0,\"acknowledged\":true,\"packageName\":\"${APP_PACKAGE}\"}"
            const-string v3, "morphe-signature"
            invoke-direct {v1, v2, v3}, Lcom/android/billingclient/api/Purchase;-><init>(Ljava/lang/String;Ljava/lang/String;)V

            invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
            return-object v0
        """,
    )

    return method
}

/**
 * Unlocks BeStronger Pro.
 *
 * BeStronger is a React Native app: the premium decision lives in the Hermes bundle and
 * the only DEX-level seam is the react-native-iap (NitroIap) module that feeds Google
 * Play Billing purchases to JavaScript. In 7.8.2 **RevenueCat was removed entirely**
 * (no `com.revenuecat` classes, no `CustomerInfo`, no `RNPurchasesModule`), so the old
 * anchors — the obfuscated `CustomerInfo -> Map` converter and
 * `RNPurchasesModule.syncPurchases()` — no longer exist and cannot be re-pointed; the
 * injection strategy itself had to change.
 *
 * Seams:
 * 1. `HybridRnIap$getAvailablePurchases$1.invokeSuspend` (primary): right after the
 *    `check-cast p1, Ljava/util/List;` that receives the Play Billing query result, the
 *    list is passed through `HybridRnIap.morpheInjectPro(List)`, which appends one
 *    synthetic `Purchase` for [PREMIUM_PRODUCT]. The SDK's own
 *    `convertToNitroPurchase` maps it like a real purchase, so no `NitroPurchase`
 *    internals are hand-built. `p1` is reused as the iterator source right after the
 *    cast, so clobbering it with the helper result is safe.
 * 2. `HybridRnIap$getAvailablePurchases$1$result$1$1.onQueryPurchasesResponse`
 *    (re-signed-build guard): when the billing result is not OK the callback normally
 *    resumes the coroutine with an `Exception`, which aborts the flow before seam 1
 *    runs. The patch resumes it with an empty list instead; seam 1 then appends the
 *    synthetic purchase exactly once. This replaces the old `syncPurchases` no-op.
 *
 * The `Purchase` JSON is consumed only through `convertToNitroPurchase`, which was
 * verified field by field; the `Purchase(String, String)` constructor parses it.
 *
 * Unverified (no DEX evidence either way):
 * - Whether the JavaScript premium gate trusts `getAvailablePurchases` directly or
 *   first the persisted MMKV/Redux `iap.buyedItem` flag (the Hermes bundle was not
 *   decompiled; there is no DEX seam for MMKV, its API is native C++).
 * - Whether react-native-iap's JS-side validation accepts a synthetic `Purchase`
 *   (product id/state/acknowledged are filled; the signature is not a Play signature).
 * - Whether `finishTransaction`/acknowledgement against the synthetic purchase logs an
 *   error (harmless but noisy).
 * - Whether any server-side subscription check exists in the Hermes logic.
 */
@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock BeStronger Pro",
    description = "Unlocks BeStronger Pro by appending a synthetic Play Billing purchase " +
        "for the annual Pro product to the purchase list react-native-iap hands to " +
        "JavaScript, and by keeping the billing callback from failing the flow on a " +
        "re-signed build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BESTRONGER)

    execute {
        val iapClass = GetAvailablePurchasesFingerprint.classDef
        val coroutine = GetAvailablePurchasesCoroutineFingerprint.method

        // Locate the single `check-cast p1, Ljava/util/List;` that receives the
        // billing query result and require it to target p1 (the last register of a
        // two-parameter method). Fail loudly instead of trusting a shifting index.
        val listCasts = coroutine.instructions
            .withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.CHECK_CAST &&
                    (instruction as? ReferenceInstruction)
                        ?.reference
                        .let { it is TypeReference && it.type == "Ljava/util/List;" }
            }
        check(listCasts.size == 1) {
            "getAvailablePurchases coroutine has ${listCasts.size} check-cast to " +
                "java.util.List; expected exactly one (version-pinned 7.8.2 patch)."
        }
        val (castIndex, castInstruction) = listCasts.single()
        val castRegister = (castInstruction as OneRegisterInstruction).registerA
        val registerCount = coroutine.implementation?.registerCount ?: 0
        check(castRegister == registerCount - 1) {
            "getAvailablePurchases coroutine casts to java.util.List in v$castRegister; " +
                "expected p1 (v${registerCount - 1}) (version-pinned 7.8.2 patch)."
        }
        check(coroutine.getInstruction(castIndex + 1).opcode == Opcode.IGET_OBJECT) {
            "Instruction after the java.util.List cast is " +
                "${coroutine.getInstruction(castIndex + 1).opcode}; expected iget-object " +
                "(version-pinned 7.8.2 patch)."
        }

        iapClass.methods.add(buildInjectProHelper(iapClass.type))

        coroutine.addInstructions(
            castIndex + 1,
            """
                invoke-static {p1}, ${iapClass.type}->$INJECT_HELPER(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """,
        )

        // Error path of the billing callback: resume with an empty list instead of an
        // Exception. Seam 1 appends the synthetic purchase on the resumed list, so it
        // is not duplicated here. On a successful billing result the original code
        // runs unchanged.
        GetAvailablePurchasesCallbackFingerprint.method.addInstructionsWithLabels(
            0,
            """
                iget v0, p1, LL3/j;->a:I
                if-eqz v0, :morphe_billing_ok
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                iget-object p1, p0, Lcom/margelo/nitro/iap/HybridRnIap${'$'}getAvailablePurchases${'$'}1${'$'}result${'$'}1${'$'}1;->${'$'}continuation:Lgd/l;
                invoke-interface {p1, v0}, LMc/c;->resumeWith(Ljava/lang/Object;)V
                return-void
                :morphe_billing_ok
                nop
            """,
        )
    }
}
