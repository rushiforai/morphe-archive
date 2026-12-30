package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.CompetitionKinds;

/** Reads the kind of a competition from Sofascore's models (CompetitionKinds has the rules) and names the sports' icons. */
final class SofascoreKinds extends CompetitionKinds {
    static final SofascoreKinds INSTANCE = new SofascoreKinds();

    private SofascoreKinds() { }

    /** The slug of the sport of {@code category}, or null. */
    static String sport(Object category) throws Exception {
        Object sport = category == null ? null : CountryFilter.call(category, "getSport");
        return sport == null ? null : text(CountryFilter.call(sport, "getSlug"));
    }

    /** The kind of {@code uniqueTournament} in {@code category}; {@code event} is a match of it or null. */
    static Kind kind(Object uniqueTournament, Object category, Object event) throws Exception {
        String tournamentType = null;
        Boolean nationalTeams = null;
        if (event != null) {
            Object tournament = CountryFilter.call(event, "getTournament");
            Object type = tournament == null ? null : CountryFilter.call(tournament, "getCompetitionType");
            if (type instanceof Enum) tournamentType = ((Enum<?>) type).name();
            nationalTeams = national(event);
        }
        Object gender = CountryFilter.call(uniqueTournament, "getGender");
        boolean country = text(CountryFilter.call(category, "getAlpha2")) != null;
        return kind(gender instanceof Enum ? Boolean.valueOf(((Enum<?>) gender).name().startsWith("F")) : null,
                own(text(CountryFilter.call(uniqueTournament, "getCompetitionType")), tournamentType, country), nationalTeams, country,
                text(CountryFilter.call(category, "getSlug")), text(CountryFilter.call(uniqueTournament, "getName")),
                text(CountryFilter.call(uniqueTournament, "getSlug")));
    }

    /** What Sofascore's two type fields say: the competition's own words, else the tournament's LEAGUE, CUP or FRIENDLY. */
    static String own(String competitionType, String tournamentType, boolean country) {
        if ("FRIENDLY".equals(tournamentType)) return FRIENDLIES;
        if (competitionType != null) {
            switch (competitionType) {
                case "domestic-league":
                    return LEAGUES;
                case "domestic-cup":
                    return CUPS;
                case "international-cup":
                    return CONTINENTAL;
                case "national":
                    return NATIONAL;
                default:
                    break;
            }
        }
        return country && "CUP".equals(tournamentType) ? CUPS : null;
    }

    /** True for two national teams, null when only one side is one (a guest) or a side is missing. */
    private static Boolean national(Object event) throws Exception {
        Object home = CountryFilter.call(event, "getHomeTeam"), away = CountryFilter.call(event, "getAwayTeam");
        if (home == null || away == null) return null;
        Object first = CountryFilter.call(home, "getNational"), second = CountryFilter.call(away, "getNational");
        return first instanceof Boolean && first.equals(second) ? (Boolean) first : null;
    }

    private static String text(Object value) {
        return value instanceof String && !((String) value).trim().isEmpty() ? ((String) value).trim() : null;
    }

    /** The same drawables as sportIcon in HideSportsPatch.kt. */
    @Override
    protected String sportIcon(String sport) {
        switch (sport) {
            case "futsal":
            case "minifootball":
                return "app:ic_" + sport + "_24";
            case "esports":
                return "app:ic_sport_menu_esport";
            case "beach-volley":
                return "app:ic_sport_menu_beach_volleyball";
            default:
                return "app:ic_sport_menu_" + sport.replace('-', '_');
        }
    }
}
