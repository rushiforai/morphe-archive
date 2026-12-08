package app.zaxor.patches.maps.search.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * The four pieces of "hide ads" (amro, atyc, aiql live in ../../gms and
 * ../../misc; these four cover the search-results ad path). The oneof case
 * `chaq.c == 5` is the ad discriminator, not the `chaq.b & 1` bit, which is
 * set on every server-driven row regardless of whether it is sponsored --
 * getting this wrong (as an earlier round of this project's own shell-patch
 * work did) empties the whole results list instead of just the ad rows.
 */
/** The chaq oneof discriminator value for a sponsored/ad entry. */
internal const val AD_CASE = 5

/** The private method that builds the sponsored-ads list from a search response. */
internal object AdsListBuilderFingerprint : Fingerprint(
    name = "aq",
    returnType = "Ljava/util/List;",
    parameters = listOf("Lcqdk;", "Lcevw;"),
)

/** 26.44's sponsored-placemark builders return void and fill a list. */
internal object AdsListBuilderFingerprint2644A : Fingerprint(
    name = "h",
    returnType = "V",
    parameters = listOf("Lcewy;", "Llzt;"),
)

internal object AdsListBuilderFingerprint2644B : Fingerprint(
    name = "h",
    returnType = "V",
    parameters = listOf("Lcewy;", "Llzt;", "Lbwgj;"),
)


/**
 * Where the results processor decides whether to also merge in the response's
 * sponsored PLACEMARKS (as opposed to the unified list's ad rows, handled by
 * `an()` below): it calls the builder above, then branches on whether the
 * caller opted in. One call site for the builder in the whole APK.
 */
internal object SponsoredPlacemarksGateFingerprint : Fingerprint(
    name = "ak",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lavpa;", name = "aq", opcode = Opcode.INVOKE_DIRECT),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)

/**
 * The unified-list loop's own head: fetch the next entry and cast it. Ad
 * entries (case 5) are skipped here before either of the loop body's two
 * branches run, which is what "skipped at the loop top" means.
 */
internal object UnifiedListLoopHeadFingerprint : Fingerprint(
    name = "ao",
    returnType = "Lavux;",
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Iterator;", name = "hasNext", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/Iterator;", name = "next", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lavvs;", location = MatchAfterImmediately()),
    ),
)

/**
 * The loop's second, independent ad-building path (a fallback list, not the
 * chaq oneof): a placemark it just built answers its own is-ad query, which
 * is a genuinely separate signal from the chaq case above -- confirmed by the
 * shell patch this replaces needing both gates to fully hide sponsored
 * content live.
 */
internal object FallbackPlacemarkFingerprint : Fingerprint(
    name = "ao",
    returnType = "Lavux;",
    filters = listOf(
        methodCall(definingClass = "Lolj;", name = "a", opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

/** The sponsored-pin/ad placemark object's static factory, built from the ads proto. */
internal object AdPlacemarkFactoryFingerprint : Fingerprint(
    name = "c",
    returnType = "Lanis;",
    parameters = listOf("Lcewy;"),
)

/** The parsed unified rows handed to the search-list fragment. */
internal object SearchRowsFingerprint : Fingerprint(
    name = "M",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    custom = { method, _ ->
        method.definingClass == "Lavuz;" || method.definingClass == "Lawgw;" || method.definingClass == "Lawms;"
    },
)

/**
 * Search's promoted-pin drawer (issue #71): the search list and the place sheet hand it the search response's
 * ad pins with their prepared labels, and it draws them as the map's square pins carrying the ad's tagline.
 */
internal object SearchAdPinsDrawerFingerprint : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = listOf("Lcewz;", "I", "Llzt;"),
)

/** The callout pointing at an off-screen ad pin: picks one of the search response's ad pins, if any. */
internal object AdPinCalloutFingerprint : Fingerprint(
    name = "b",
    returnType = "Lbwgj;",
    parameters = listOf("Lcewz;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "isEmpty", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

/** 26.47 keeps the four ad paths under the new search-response types. */
internal object AdsListBuilderFingerprint2647A : Fingerprint(
    name = "h",
    returnType = "V",
    parameters = listOf("Lcfht;", "Llue;"),
)

internal object AdsListBuilderFingerprint2647B : Fingerprint(
    name = "h",
    returnType = "V",
    parameters = listOf("Lcfht;", "Llue;", "Lbdiw;"),
)

internal object SearchAdPinsDrawerFingerprint2647 : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = listOf("Lcfhu;", "I", "Llue;"),
)

internal object AdPinCalloutFingerprint2647 : Fingerprint(
    name = "b",
    returnType = "Lbwqd;",
    parameters = listOf("Lcfhu;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "isEmpty", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object AdPlacemarkFactoryFingerprint2647 : Fingerprint(
    name = "c",
    returnType = "Lantt;",
    parameters = listOf("Lcfht;"),
)

/** 26.49 keeps the four ad paths under the new search-response types. */
internal object AdsListBuilderFingerprint2649A : Fingerprint(
    name = "h",
    returnType = "V",
    parameters = listOf("Lcfld;", "Llve;"),
)

internal object AdsListBuilderFingerprint2649B : Fingerprint(
    name = "h",
    returnType = "V",
    parameters = listOf("Lcfld;", "Llve;", "Lbdor;"),
)

internal object SearchAdPinsDrawerFingerprint2649 : Fingerprint(
    name = "c",
    returnType = "V",
    parameters = listOf("Lcfle;", "I", "Llve;"),
)

internal object AdPinCalloutFingerprint2649 : Fingerprint(
    name = "b",
    returnType = "Lbwsl;",
    parameters = listOf("Lcfle;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "isEmpty", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object AdPlacemarkFactoryFingerprint2649 : Fingerprint(
    name = "c",
    returnType = "Lanyy;",
    parameters = listOf("Lcfld;"),
)
