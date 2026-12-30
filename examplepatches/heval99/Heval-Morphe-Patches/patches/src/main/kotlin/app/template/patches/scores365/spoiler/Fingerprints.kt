package app.template.patches.scores365.spoiler

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val GAME_OBJ = "Lcom/scores365/entitys/GameObj;"
internal const val BASE_OBJ = "Lcom/scores365/entitys/BaseObj;"
internal const val GCM_NOTIFICATION = "Lcom/scores365/entitys/GCMNotificationObj;"
internal const val ABNORMAL_TEXTS = "Lcom/scores365/entitys/extensions/AbnormalGameStatusTexts;"
internal const val GAME_CENTER_ACTIVITY = "Lcom/scores365/gameCenter/GameCenterBaseActivity;"
internal const val ENTITY_ACTIVITY = "Lcom/scores365/dashboard/singleEntity/SingleEntityDashboardActivity;"
internal const val STATUS_OBJ = "Lcom/scores365/entitys/StatusObj;"
internal const val TEXT_VIEW = "Landroid/widget/TextView;"

/** The bell log line both toolbar builders share (match page and entity page). */
private const val BELL_ERROR = "Error adding notification bell"

/**
 * The notification manager's per-notification handler (15.0.0: com.scores365.c.w): every push
 * that FirebaseMessageService turns into a GCMNotificationObj ends up here before it is built and
 * posted. The "IAA silencing push notification" log line only exists in this handler.
 */
internal object NotificationHandlerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(GCM_NOTIFICATION, "Ljava/lang/Boolean;"),
    filters = listOf(string("IAA silencing push notification", StringComparisonType.STARTS_WITH)),
)

/**
 * Shows the app's own alert banner over the open screen (15.0.4: ci9.e(Context, InAppAlertEvent)): a new alert and one
 * that had to wait both come here. The analytics names are those of the event it sends for the banner.
 */
internal object InAppAlertFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L"),
    strings = listOf("in_app_alerts_show", "game_id", "competition_id"),
)

/**
 * GameCenterBaseActivity's toolbar builder (15.0.0: y0): it empties the given group and adds the
 * follow bell ImageView to it; the catch block logs [BELL_ERROR].
 */
internal object MatchToolbarFingerprint : Fingerprint(
    definingClass = GAME_CENTER_ACTIVITY,
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;"),
    filters = listOf(string(BELL_ERROR, StringComparisonType.STARTS_WITH)),
)

/**
 * The entity page header observer (15.0.0: oug.onChanged, an R8-merged lambda of the
 * "SingleEntityMainPage" fragment): one of its cases adds the follow bell to the header's
 * LinearLayoutCompat; the catch block logs [BELL_ERROR].
 */
internal object EntityHeaderFingerprint : Fingerprint(
    name = "onChanged",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("SingleEntityMainPage"),
    filters = listOf(string(BELL_ERROR, StringComparisonType.STARTS_WITH)),
)

/**
 * Opens the page of a competition or team from the activity's intent (15.0.4: SingleEntityDashboardActivity.l0). A
 * link's "entitytype" becomes the page type in "entityTypeTag", with a competition as its default.
 */
internal object EntityPageFingerprint : Fingerprint(
    definingClass = ENTITY_ACTIVITY,
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;", "Z"),
    strings = listOf("entityIdTag", "entityTypeTag", "entitytype"),
)

/**
 * The list rows' score formatter (15.0.0: static n87.c): (GameObj, boolean, AbnormalGameStatusTexts)
 * -> the kickoff time before the match, else "home - away".
 */
internal object RowScoreFormatterFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(GAME_OBJ, "Z", ABNORMAL_TEXTS),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

/**
 * The match page's own update (15.0.4: GameCenterBaseActivity.t0), run on every live update and on resume: header,
 * cards, and the tabs when GameObj.availabilitySignature() changed.
 */
internal object MatchPageUpdateFingerprint : Fingerprint(
    definingClass = GAME_CENTER_ACTIVITY,
    returnType = "V",
    parameters = listOf(GAME_OBJ),
    filters = listOf(string("updating UI for game, startingTab=", StringComparisonType.STARTS_WITH)),
)

/** Builds the cards of the Details tab (15.0.4: m08.s2): one branch per match state. */
internal object DetailsListFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    strings = listOf("Error creating pre-game details list", "Error creating live game details list"),
)

/** The news and social cards of Details (15.0.4: m08.X2). */
internal object DetailsNewsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    strings = listOf("GCDETAILS_PREVIEW", "GCDETAILS_NEWS", "GCDETAILS_RECAP"),
)

/** The league position card of Details (15.0.4: m08.T2). */
internal object DetailsStandingFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(GAME_OBJ, GAME_CENTER_ACTIVITY),
    strings = listOf("GAME_CENTER_STANDING_POSITION"),
)

/**
 * The player cards of Details before kickoff (15.0.4: t08.j): baseball's pitchers, hockey's goalies and the season
 * leaders (k), whose numbers the server replaces with those of the match once it runs.
 */
internal object DetailsPlayersFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(GAME_OBJ, "L", "Z", GAME_CENTER_ACTIVITY),
    filters = listOf(methodCall(definingClass = GAME_OBJ, name = "getExpectedGoalies")),
)

/** Writes the running clock of the match page header, every second (15.0.4: c2b.a). */
internal object HeaderClockFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(TEXT_VIEW, GAME_OBJ),
    filters = listOf(methodCall(definingClass = GAME_OBJ, name = "getPreciseGameTimeAt")),
)

/** Writes the status of a match row, its clock included (15.0.4: static fgh.w). */
internal object RowClockFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(GAME_OBJ, STATUS_OBJ, TEXT_VIEW),
    filters = listOf(methodCall(definingClass = STATUS_OBJ, name = "getHasGameTime")),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

/** Builds the standings page of a table with groups (15.0.4: zzi.a): a group without a row gets no card. */
internal object GroupedStandingsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    filters = listOf(string("creating groups page items, competition=", StringComparisonType.STARTS_WITH)),
)
