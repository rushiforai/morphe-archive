package app.morphe.patches.nicovideo.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The app's own display-ad decision call: OX banner service
 * "getAdvertisementsAndLogImpressionForSpApp".
 *
 * Every in-app display ad (banner and native) in this app is gated by
 * this one method. The in-app-ad containers (the Compose
 * InAppAdContainer / NativeAdContainer of ui.inappad.v2 and the older
 * view-based banner holder used by the watch and live pages) first ask
 * niconico's ad server (OxBannerService) which advertisements, if any,
 * to show for a placement; only a non-empty answer makes them build an
 * ad unit (AdMob/GAM banner or native, or ADG banner or native) and
 * load it. The full-screen native ads of the shorts player go through
 * the same decision. A server answer with an empty advertisement list
 * is the normal "no fill" case and every consumer handles it by
 * showing nothing.
 *
 * Fingerprint design: no obfuscated names anywhere. The parameter list
 * is made only of framework types (List/String), which ALONE matches
 * exactly one method in all dexes of both 9.20.0 (485) and 9.21.0
 * (486); the endpoint path and the response-token header name inside
 * the body are kept as additional anchors. Between the two versions
 * only the obfuscated class names changed (the client class and the
 * result pair class were both renamed); the signature, the strings and
 * the instruction layout are identical.
 */
object GetAdvertisementsFingerprint : Fingerprint(
    parameters = listOf(
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("/OxBannerService/v1/getAdvertisementsAndLogImpressionForSpApp.json"),
        string("x-ads-vus-token"),
    ),
)

/**
 * Block display ads.
 *
 * Short-circuits the display-ad decision call above so that it
 * immediately returns an empty advertisement list (with no token),
 * exactly as if the ad server had answered "no fill" for every
 * placement. No ad unit is ever built or loaded, and no network
 * request is made. The containers fall back to their designed
 * no-ad state (the same state they show before/without a filled ad),
 * so no surface keeps a placeholder ad.
 *
 * The return type is the app's own result pair (list, token); its
 * obfuscated name is re-derived from the matched method's return type
 * at patch time, and the (Object, Object) constructor used to build
 * the empty result is verified against the matched method's own
 * instructions (the original body builds its result the same way).
 * The patch throws instead of guessing if the method's shape differs.
 *
 * Scope: this covers the display ads delivered through the app's ad
 * decision service — the banner/native ads on the home top and feeds,
 * my page, search, timeline, video/ranking/comment/mylist/series and
 * other list screens, the watch and live pages, and the shorts
 * player's full-screen native ads. It does not cover video (IMA) ads
 * (see "Block video ads"), full-screen interstitial/app-open ads, or
 * "Nicoad" promoted videos, which are first-party content items
 * delivered with the regular content API, not through this service.
 */
@Suppress("unused")
val blockDisplayAdsPatch = patch(
    name = "Block display ads",
    description = "Blocks display ads (banner and native ads) such as the home, search results and the watch page.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        val method = GetAdvertisementsFingerprint.method
        val implementation = method.implementation
            ?: throw PatchException("getAdvertisements method has no implementation")
        val returnType = method.returnType

        // The original body must build its result pair through an
        // (Object, Object) constructor of the return type; the empty
        // result inserted below is built the very same way.
        val ctorOk = implementation.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == returnType &&
                reference.name == "<init>" &&
                reference.parameterTypes == listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
        }
        if (!ctorOk) {
            throw PatchException("result pair constructor (Object, Object) not found in getAdvertisements method")
        }

        // v0-v2 must be local registers (not parameters) at the method
        // head: parameters are "this" plus six reference parameters,
        // i.e. the last 7 registers.
        if (implementation.registerCount - 7 < 3) {
            throw PatchException("not enough local registers in getAdvertisements method")
        }

        method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                new-instance v1, $returnType
                const/4 v2, 0x0
                invoke-direct {v1, v0, v2}, $returnType-><init>(Ljava/lang/Object; Ljava/lang/Object;)V
                return-object v1
            """,
        )
    }
}
