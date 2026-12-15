package app.dutchpharaoh.patches.sofascore.standings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Width (in dp) Sofascore gives the team-name column of the header row before the score columns.
 * In the compact view it adds 32dp for the logo first, in the full and form views it does not.
 */
internal const val TEAM_COLUMN_WIDTH_DP = 108

/** Space (in dp) the team logo takes in front of the team name. */
internal const val LOGO_WIDTH_DP = 32

/**
 * Binds one team row of a standings table (`standings_cell` layout).
 *
 * 26.11.23: `ha9.F(pkm, anm, List, Map)`. After loading the team logo with `eic.q(ImageView, teamId)`
 * it switches on the view mode (compact, full, form): compact shows the logo, full and form do
 * `logo.setVisibility(GONE)`. Up to 26.11.09 this depended on the table being at least 580dp wide.
 */
internal object StandingsRowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "Ljava/util/List;", "Ljava/util/Map;"),
    filters = listOf(
        // Form column value for "overtime loss" (ice hockey).
        string("OTL"),
    ),
)

/**
 * Binds the header row of a standings table (same `standings_cell` layout).
 *
 * 26.11.23: `ha9.E(pkm, qmm, List)`. It sets the width of the team-name column to
 * `dp(logoSpace + 108 + extra)`, where `logoSpace` is 32 in the compact view and 0 in the full and
 * form views, so the header columns line up with the rows.
 */
internal object StandingsHeaderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "Ljava/util/List;"),
    filters = listOf(
        // Rank column title of the header row.
        string("#"),
    ),
)

/**
 * Builds the column lists of a standings table.
 *
 * 26.11.23: `nnm.invokeSuspend`. The full view starts from all standings columns and filters out
 * the ones that do not belong to the sport. One of those filters is
 * `if (!sportsWithDiffInFullView.contains(sport) && column == SCORE_DIFF) skip`, where that set
 * is handball, rugby, water polo, basketball and baseball. Football therefore loses its goal
 * difference ("Diff") column in the full view, while the compact view keeps it.
 *
 * Up to 26.11.09 the method also held the string "afc|nfc|american|national"; since 26.11.23 that
 * regex lives in a static initializer, so the method is found by its division names instead.
 */
internal object StandingsColumnsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(" - ", "AFC East", "NFC West"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Ljava/util/LinkedHashSet;"),
        methodCall(definingClass = "Ljava/util/Set;", name = "contains", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        // SCORE_DIFF column.
        opcode(Opcode.SGET_OBJECT, MatchAfterImmediately()),
        // column == SCORE_DIFF -> skip it.
        opcode(Opcode.IF_EQ, MatchAfterImmediately()),
    ),
)

/** 580f as raw float bits (`const/high16 vX, 0x44110000`). */
internal const val LOGO_MIN_WIDTH_DP_FLOAT_BITS = 0x44110000

/**
 * Compose version of the standings table (used by the standings tab since 26.11.23).
 *
 * 26.11.23: `jmm.invoke` (a `BoxWithConstraints` content lambda). It computes
 * `showLogo = maxWidth >= 580.dp` and passes it on with the view mode; the rows then hide the logo
 * (and the header drops its 32dp) in the full and form views when `showLogo` is false.
 */
internal object ComposeStandingsWidthFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        literal(LOGO_MIN_WIDTH_DP_FLOAT_BITS),
        // Dp.compareTo(maxWidth, 580.dp)
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        // maxWidth < 580.dp -> no logo
        opcode(Opcode.IF_LTZ, MatchAfterImmediately()),
    ),
)

/**
 * Compose header of the standings table: the section name followed by the column titles
 * (P, W, D, L, GLS, Diff, PTS).
 *
 * 26.11.23: `tmm.c(String, long, gmc, hmm, Modifier, TextAutoSize, ...)`. Each column title is a
 * `Text` with `softWrap = fontScale <= 1`, `maxLines = 2` and an auto-size of 8–12sp, so a title
 * that does not fit wraps ("PT / S") before it shrinks. With a large font scale it uses
 * `softWrap = false` and a 6–12sp auto-size instead.
 */
internal object ComposeStandingsHeaderTitlesFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J", "L", "L", "L", "L", "L", "L", "L", "L", "I", "I"),
    filters = listOf(
        methodCall(name = "getFontScale"),
        // softWrap = !largeFont
        opcode(Opcode.XOR_INT_LIT8),
    ),
)
