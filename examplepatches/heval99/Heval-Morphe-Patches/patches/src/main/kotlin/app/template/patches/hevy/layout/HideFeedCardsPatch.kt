package app.template.patches.hevy.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.hevy.pro.HermesBytecode
import app.template.patches.hevy.pro.editHevyBundle
import app.template.patches.hevy.pro.find
import app.template.patches.hevy.pro.functionNamed
import app.template.patches.hevy.pro.hex
import app.template.patches.hevy.pro.namesRead
import app.template.patches.hevy.pro.operand
import app.template.patches.hevy.pro.requireVersion99
import app.template.patches.shared.Constants.COMPATIBILITY_HEVY

internal const val HIDE_FEED_CARDS = "Hide feed cards"

/** Picks the one card above the feed: fills a list with every card that is due, sorts it and returns the first. */
internal const val TOP_CARD = "get topCell"

/** The cards that go, and the one that stays: it says that a subscription payment failed. */
internal val HIDDEN_CARDS = setOf(
    "promoCell", "yearInReviewCell", "monthlyReportCell", "appleWatchFeedCell", "wearOsWatchFeedCell", "connectToStravaCell",
    "powerUserReviewCell", "webAppCell", "socialCell", "connectWithFriendsCell", "hevyCoachCell", "tryHevyGPTCell", "trainerCell",
)
internal const val PAYMENT_CARD = "gracePeriodCell"

/** What else the function reads: when a card is due, and the cards of a running experiment, which go too. */
private val OTHER_NAMES = setOf(
    "isInGracePeriod", "isYearInReviewActive", "isYearInReview2026FeedCellActive", "isMonthlyReportActive",
    "isUserEligibleForAppleWatchFeed", "isUserEligibleForWearOSWatchFeed", "isUserEligibleConnectToStravaCell",
    "isUserEligiblePowerUserReview", "isUserEligibleWebAppCell", "isUserEligibleSocialCell", "isUserEligibleConnectWithFriendsCell",
    "isUserEligibleForHevyCoachCell", "isUserEligibleHevyGPTCell", "isUserEligibleForTrainerCell", "isUserEligible",
    "eligibleAmplitudeExperimentFeedCells", "CurrentUserWorkoutsStore", "workouts", "sort",
)

/** The new bytes by file offset. */
internal fun HermesBytecode.feedCardEdits(): Map<Int, ByteArray> {
    requireVersion99()
    val function = functionNamed(TOP_CARD)

    // 1. No card this patch does not know: a new one could be another account notice.
    val names = namesRead(function).toSet()
    val known = HIDDEN_CARDS + PAYMENT_CARD + OTHER_NAMES
    if (names != known) {
        throw PatchException("$HIDE_FEED_CARDS: $TOP_CARD changed: ${names - known} are new, ${known - names} are gone")
    }

    // 2. The function starts with: list = []; if (promoCell) list.push(promoCell); if (isInGracePeriod) list.push(gracePeriodCell).
    // LoadParam 89, NewArray 09, GetById 45, GetByIdShort 44, JmpFalse b3, Call2 6e; list is the list's register.
    val list = "%02x".format(bytes[function.offset + 4])
    fun read(name: String) = "45 ?? ?? ?? ${operand(name, 2)}"
    val push = "44 ?? $list ?? ${operand("push", 1)}"
    fun add(condition: String, card: String) = "${read(condition)} b3 13 ?? $push ${read(card)} 6e ?? ?? $list ??"
    val start = "89 ?? 00 09 $list 00 00"
    if (find(function, "$start ${add("promoCell", "promoCell")} ${add("isInGracePeriod", PAYMENT_CARD)}") != listOf(0)) {
        throw PatchException("$HIDE_FEED_CARDS: $TOP_CARD does not start with the promotion and the payment card")
    }
    // It ends with: return list[0] (GetByIndex 5e, Ret 76).
    val end = function.bytecodeSize - 6
    val result = "%02x".format(bytes[function.offset + end + 1])
    if (end !in find(function, "5e $result $result 00 76 $result")) {
        throw PatchException("$HIDE_FEED_CARDS: $TOP_CARD does not end with the list's first card")
    }

    // 3. The promotion is jumped over (Jmp af, relative to itself), and behind the payment card the function returns
    // list[0] itself: that card when it is due, else nothing, which its reader takes as "no card".
    val promo = 7
    val payment = 32
    val others = 57
    return mapOf(
        function.offset + promo to hex("af %02x".format(payment - promo)),
        function.offset + others to hex("5e $result $list 00 76 $result"),
    )
}

// 2026-12-26, 3.6.2: read in the Hermes bundle. The stock app has no setting for these cards.
@Suppress("unused")
val hideFeedCardsPatch = rawResourcePatch(
    name = HIDE_FEED_CARDS,
    description = "Hides the promotion and report cards above the feed. A card about a failed payment stays.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HEVY)

    execute { editHevyBundle { it.feedCardEdits() } }
}
