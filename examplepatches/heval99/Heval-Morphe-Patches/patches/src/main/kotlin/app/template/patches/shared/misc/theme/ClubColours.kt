package app.template.patches.shared.misc.theme

/**
 * The clubs "Accent colours" can use. One line per club: add a club by adding a line, and a later
 * in-app picker can read the same list.
 *
 * hex values from colour-reference sites, not club brand guidelines; unverified against official sources
 * (teamcolorcodes.com, brandcolorcode.com, brandpalettes.com; no official brand page was reachable,
 * checked 2026-12-01).
 *
 * [primary] is the club's main colour and [secondary] its second one (null when it has none worth using).
 * The accent for each mode is derived from [primary] by [deriveAccent]: it is darkened (day) or lightened
 * (night) until it is readable, and only a neutral primary with a colourful [secondary] uses the
 * secondary instead. [nightPrimary] is an optional hand-picked night starting colour.
 */
internal data class ClubColour(
    val name: String,
    val primary: String,
    val secondary: String? = null,
    val nightPrimary: String? = null,
)

internal val CLUB_COLOURS: List<ClubColour> = listOf(
    ClubColour("Arsenal", "#EF0107", "#063672"),
    ClubColour("Aston Villa", "#670E36", "#95BFE5"),
    ClubColour("Chelsea", "#034694", "#DBA111"),
    ClubColour("Liverpool", "#C8102E", "#F6EB61"),
    ClubColour("Manchester City", "#6CABDD", "#1C2C5B"),
    ClubColour("Manchester United", "#DA291C", "#FBE122"),
    ClubColour("Newcastle", "#241F20", "#FFFFFF"),
    ClubColour("Tottenham", "#132257", "#FFFFFF"),
    ClubColour("Real Madrid", "#00529F", "#FEBE10"),
    ClubColour("Barcelona", "#A50044", "#004D98"),
    ClubColour("Atlético Madrid", "#CB3524", "#272E61"),
    ClubColour("Juventus", "#000000", "#FFFFFF"),
    ClubColour("Inter", "#010E80", "#000000"),
    ClubColour("AC Milan", "#FB090B", "#000000"),
    ClubColour("Napoli", "#12A0D7", "#003C82"),
    ClubColour("Roma", "#8E1F2F", "#F0BC42"),
)
