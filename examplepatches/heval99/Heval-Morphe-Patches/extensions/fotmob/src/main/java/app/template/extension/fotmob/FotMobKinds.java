package app.template.extension.fotmob;

import app.template.extension.hevalcontrols.CompetitionKinds;

/** The kinds of FotMob's competitions: football only, so the picker has no sports. */
final class FotMobKinds extends CompetitionKinds {
    static final FotMobKinds INSTANCE = new FotMobKinds();

    private FotMobKinds() { }

    /** Whether a league of country {@code code} is a second or lower one, by its name in FotMob's data. */
    static boolean isLower(String code, String... names) {
        if (CountrySeeds.INTERNATIONAL_CLUBS.equalsIgnoreCase(code) || CountrySeeds.INTERNATIONAL.equalsIgnoreCase(code)) return false;
        return isLowerLeague(country(code), names);
    }

    private static String country(String code) {
        String name = code == null ? null : CountrySeeds.NAMES.get(code);
        return name == null ? "" : name;
    }

    /**
     * The kind of a league of country {@code code}, which FotMob writes "INT" for national teams and "INT-2" for clubs;
     * null for a raw "INT", which can be either ({@code resolved} is false), when the name says nothing special.
     */
    static Kind kind(String code, boolean resolved, boolean female, String... names) {
        boolean clubs = CountrySeeds.INTERNATIONAL_CLUBS.equalsIgnoreCase(code), international = clubs || CountrySeeds.INTERNATIONAL.equalsIgnoreCase(code);
        Boolean nationalTeams = clubs ? Boolean.FALSE : international && resolved ? Boolean.TRUE : null;
        // The name says which leagues are lower ones ("1st Division" is only in some countries).
        return kind(female ? Boolean.TRUE : null, null, nationalTeams, !international, international ? "international" : country(code), names);
    }
}
