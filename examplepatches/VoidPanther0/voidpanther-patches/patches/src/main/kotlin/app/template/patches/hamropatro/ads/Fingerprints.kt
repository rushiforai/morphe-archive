package app.template.patches.hamropatro.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * Hamro Patro's own ad fulfilment parser, Lac;->b(AdRequest, Response).
 * The class and method names are R8-obfuscated, so the fingerprint follows the
 * readable ad model types and the NOCREATIVES error path.
 */
object AdFulfilmentResponseFingerprint : Fingerprint(
    returnType = "Lcom/hamropatro/library/ads/request/AdResponse;",
    parameters = listOf(
        "Lcom/hamropatro/library/ads/request/AdRequest;",
        "Lokhttp3/Response;",
    ),
    isStatic = true,
    filters = listOf(
        methodCall(definingClass = "Lokhttp3/Response;", name = "code", returnType = "I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        literal(200),
        methodCall(
            definingClass = "Lcom/hamropatro/library/ads/fulfilment/FulfilmentResponse;",
            name = "getOrders",
        ),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "isEmpty"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        newInstance("Lcom/hamropatro/library/ads/request/AdResponse;"),
        methodCall(
            definingClass = "Lcom/hamropatro/library/ads/request/AdResponse;",
            name = "<init>",
            parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
        ),
        fieldAccess(
            definingClass = "Lcom/hamropatro/library/ads/request/ResponseError;",
            name = "NOCREATIVES",
            type = "Lcom/hamropatro/library/ads/request/ResponseError;",
        ),
    ),
)

/*
 * Base interstitial activity, InterstitialAdActivity.onCreate(Bundle).
 * It already finishes when the creative is null, so the fingerprint anchors on
 * that branch instead of the obfuscated field or activity internals.
 */
object InterstitialAdOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/hamropatro/library/ads/interstitial/InterstitialAdActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            smali = "Landroidx/fragment/app/FragmentActivity;->onCreate(Landroid/os/Bundle;)V",
        ),
        checkCast("Lcom/hamropatro/library/ads/fulfilment/Creative;"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "finish"),
        methodCall(
            definingClass = "Lcom/hamropatro/library/ads/fulfilment/Creative;",
            name = "getCreativeImage",
        ),
    ),
)

/*
 * HamroAdsPlacements.getAdString(String) is the single placement lookup used by
 * the banner, fullscreen, native and roadblock getters.
 */
object AdPlacementLookupFingerprint : Fingerprint(
    definingClass = "Lcom/hamropatro/library/nativeads/HamroAdsPlacements;",
    name = "getAdString",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = false,
    filters = listOf(
        methodCall(definingClass = "this", name = "getCountryCode"),
        string("_"),
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "isEmpty"),
    ),
)

/*
 * RoadblockAdActivity.onCreate(Bundle). It already has a finish-and-return path
 * before the super call, which is what the fingerprint follows.
 */
object RoadblockAdOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/hamropatro/library/ads/interstitial/RoadblockAdActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "finish"),
        methodCall(
            definingClass = "Lcom/hamropatro/library/ads/interstitial/InterstitialAdActivity;",
            name = "onCreate",
        ),
    ),
)
