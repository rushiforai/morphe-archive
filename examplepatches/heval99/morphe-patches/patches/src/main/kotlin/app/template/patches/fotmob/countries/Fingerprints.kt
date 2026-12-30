package app.template.patches.fotmob.countries

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.template.patches.fotmob.models.T_LEAGUE
import app.template.patches.fotmob.models.T_TEAM
import com.android.tools.smali.dexlib2.Opcode

internal const val LIVE_MATCHES = "Lcom/fotmob/models/LiveMatches;"
internal const val LIVE_MATCHES_AND_LEAGUE_RANK = "Lcom/fotmob/models/LiveMatchesAndLeagueRank;"
internal const val LEAGUE_CONVERTER = "Lcom/fotmob/network/converters/LeagueConverter;"
internal const val SUGGESTION = "Lcom/fotmob/models/search/Suggestion;"

/**
 * The match lists' data holder: the coroutine that combines the live matches response with the
 * ranked leagues builds it (240: oo7.invokeSuspend), and every match list screen reads its
 * LiveMatches. The class is a model (name kept); its constructor stores the LiveMatches first.
 */
internal object LiveMatchesAndLeagueRankInitFingerprint : Fingerprint(
    definingClass = LIVE_MATCHES_AND_LEAGUE_RANK,
    name = "<init>",
    returnType = "V",
    // 242 added a SystemMessage third parameter (241: LiveMatches, List).
    parameters = listOf(LIVE_MATCHES, "Ljava/util/List;", "Lcom/fotmob/models/SystemMessage;"),
    filters = listOf(
        fieldAccess(definingClass = LIVE_MATCHES_AND_LEAGUE_RANK, type = LIVE_MATCHES, opcode = Opcode.IPUT_OBJECT),
    ),
)

/**
 * The leagues list ("allLeagues" XML): Retrofit's converter for it parses the body with
 * FotMobDataParser.parseAvailableLeagues and returns the List<League>. Its only consumers are the
 * leagues repository's list (the Leagues tab and onboarding's league picker). The bundled-file
 * reader (the user's own country) calls the parser directly and is left alone.
 */
internal object LeagueConverterFingerprint : Fingerprint(
    definingClass = LEAGUE_CONVERTER,
    name = "convert",
    returnType = "Ljava/util/List;",
    parameters = listOf("Lokhttp3/ResponseBody;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/fotmob/network/parser/FotMobDataParser;",
            name = "parseAvailableLeagues",
            returnType = "Ljava/util/List;",
        ),
    ),
)

/**
 * FotMob's in-memory index of the favourite leagues (246: Lft4;) and teams (Lbw4;): each favourites
 * repository builds one from its database list at start-up and after every change. The constructor
 * collects the model ids in a HashSet, which the repository's own isFavorite(int) reads.
 */
private fun followedIndexFilters(model: String) = listOf(
    fieldAccess(definingClass = model, type = "I", opcode = Opcode.IGET),
    methodCall(definingClass = "Ljava/util/HashSet;", name = "add"),
    fieldAccess(type = "Ljava/util/HashSet;", opcode = Opcode.IPUT_OBJECT),
)

internal object FollowedLeaguesIndexFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = followedIndexFilters(T_LEAGUE),
)

internal object FollowedTeamsIndexFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = followedIndexFilters(T_TEAM),
)
