package app.template.extension.fotmob;

import app.template.extension.hevalcontrols.Continents;

/** The continents of FotMob's country codes (FIFA's three letters, "INT" and "INT-2"). */
final class FotMobCountries extends Continents {
    static final FotMobCountries INSTANCE = new FotMobCountries();

    private FotMobCountries() {
        super(FotMobKinds.INSTANCE);
    }

    @Override
    protected String continent(String key, String label) {
        return continent(key);
    }

    static String continent(String code) {
        switch (code) {
            case CountrySeeds.INTERNATIONAL:
            case CountrySeeds.INTERNATIONAL_CLUBS:
                return INTERNATIONAL;
            case "ENG":
            case "SCO":
            case "WAL":
                return "europe";
            case "ANT":
                return "north-america";
            default:
                String group = of(CountryIcons.iso(code));
                return group == null ? COUNTRY : group;
        }
    }
}
