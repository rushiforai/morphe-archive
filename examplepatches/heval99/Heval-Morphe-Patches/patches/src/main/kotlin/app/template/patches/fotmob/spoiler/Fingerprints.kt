package app.template.patches.fotmob.spoiler

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * FotMob's push handler (manifest-named service, Firebase override): every FCM data message,
 * including goal, card and result alerts, enters here before FotMob copies the data map into the
 * Bundle its notification pipeline reads ("m" match id, "lid"/"plid" league ids, "hs"/"as" score,
 * "status" the MatchStatus name).
 */
internal object PushMessageReceivedFingerprint : Fingerprint(
    definingClass = "Lcom/fotmob/android/feature/notification/push/PushMessagingService;",
    name = "onMessageReceived",
    returnType = "V",
    parameters = listOf("Lcom/google/firebase/messaging/RemoteMessage;"),
)

/** The intent extra that says the opening intent carries the score (a list row, the widget, a notification). */
internal const val HAS_SCORE_EXTRA = "PARAM_HASSCORE"

/** The intent extra with the match id (a String) that MatchActivity reads from the same Bundle. */
internal const val MATCH_ID_EXTRA = "PARAM_MATCHID"

/**
 * MatchActivity.onCreate (the class and method keep their names): before any Match is loaded it reads
 * the intent's "PARAM_HASSCORE" flag and, when it is true, writes the "PARAM_HOMESCORE" /
 * "PARAM_AWAYSCORE" extras into the header (245: ag8.d(Context, II)V); otherwise it hides the header's
 * score views. The anchor is that flag's Bundle.getBoolean(String, boolean) read and its result move.
 */
internal object MatchActivityExtrasFingerprint : Fingerprint(
    definingClass = "Lcom/fotmob/android/feature/match/ui/MatchActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string(HAS_SCORE_EXTRA),
        methodCall(name = "getBoolean", parameters = listOf("Ljava/lang/String;", "Z"), returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

/** The aggregate score text of the main match row ("( 2 - 3 )" with thin spaces and a direction mark). */
internal const val AGGREGATE_FORMAT = "( %d %s- %d )"

/**
 * The main match row's live binder (242: n58.A(l58)V): it shows the aggregate score of a two-legged
 * tie when the match has one, then hands the score to the row's score setter. The exact aggregate
 * format is its only string (the event row's "%s ( %d %s- %d )" differs).
 */
internal object MatchRowAggregateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string(AGGREGATE_FORMAT)),
)

/**
 * The league table row binder (243: i1e.w(d1e, Z)V): it fills one standings line and, when a live match
 * of that team is attached to the row (a field of the row's own class, typed Match), overlays the live
 * score and the win/draw/loss colour. The accessibility text "\nposition difference " is its only
 * string (unique in 243), and the own-class Match field read tells it from other table code.
 */
internal object TableRowBinderFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("\nposition difference "),
    custom = { method, classDef ->
        val matchFields = classDef.fields.filter { it.type == "Lcom/fotmob/models/Match;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        method.implementation?.instructions?.any { insn ->
            val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
            insn.opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == classDef.type &&
                matchFields.any { it.name == field.name }
        } == true
    },
)

/**
 * The match share text (242: foc.e(Activity, Match)String): "Home 2 - 1 Away #FotMob" once the match
 * has started, else the kickoff date and time. The Match parameter plus the hashtag keeps out the
 * event share text (Match, MatchFactEvent) that ends with the same tag.
 */
internal object MatchShareTextFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/app/Activity;", "Lcom/fotmob/models/Match;"),
    strings = listOf(" #FotMob"),
)

/**
 * The match event share text (246: wfd.d(Resources, Match, MatchFactEvent)String, the Facts tab event menu's
 * "Share"): "Home 1 - 0 Away. 23' Player scores for Home! #FotMob". 246 moved the wording (" scores for ") into
 * translated resources; the event parameter keeps out the match share text above.
 */
internal object EventShareTextFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Landroid/content/res/Resources;",
        "Lcom/fotmob/models/Match;",
        "Lcom/fotmob/models/MatchFactEvent;",
    ),
    strings = listOf(" #FotMob"),
)

/**
 * The team-vs-team row's name styling (245: a75.A(Match)V): it bolds the winner's name from Match's
 * aggregate status, the penalty scores (only after the "after penalties" status test) and a result
 * word compared with "won" and "lost". Those two words and the one Match parameter are the anchor.
 */
internal object WinnerNamesRowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/fotmob/models/Match;"),
    strings = listOf("won", "lost"),
)

/** The log line of the Facts tab's card builder, which is the only place that prints it. */
internal const val FACTS_LOG = "Should show new insight card"

/**
 * The match page's Facts tab card builder (243: aa8.invokeSuspend, the combine of a coroutine of the
 * match view model, one case of a switch on a byte): it adds the cards of the match (highlight clips,
 * stories, review article, odds, then the in-play cards or the pre-match cards, picked by Match's
 * started check) to the tab's list.
 */
internal object MatchFactsBuilderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(FACTS_LOG, StringComparisonType.STARTS_WITH)),
)

/**
 * A Kotlin data class found by the start of its toString text (R8 keeps those texts): the Facts
 * tab's cards ("MatchCards(match=", "OddsAdapterItems(matchOdds=", "OneTimeDownloadCards(matchTvCard=")
 * and the team widget's model ("OngoingMatchUiModel(matchId="). The same text starts only that class's toString.
 */
internal fun toStringStartingWith(text: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(text, StringComparisonType.STARTS_WITH)),
)

/**
 * The league page's knockout bracket node (not renamed by R8, it is inflated from a layout): its
 * bind method (243: d) takes the tie, the leg to show, the nation flag and highlight flags and the
 * highlight colour, and writes the two score boxes.
 */
internal object BracketNodeBindFingerprint : Fingerprint(
    definingClass = "Lcom/fotmob/android/feature/league/ui/playoffbracket/PlayOffBracketsMatchView;",
    returnType = "V",
    parameters = listOf("Lcom/fotmob/models/playoff/PlayOffMatchups;", "I", "Z", "Z", "I", "Z"),
)
