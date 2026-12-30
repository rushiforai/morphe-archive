package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.Continents;

/** The continents of Sofascore's country keys (CountryFilter.key): alpha2 codes, with some of its own, or "slug:" and a slug. */
final class SofascoreCountries extends Continents {
    static final SofascoreCountries INSTANCE = new SofascoreCountries();
    private static final String SLUG = "slug:";

    private SofascoreCountries() {
        super(SofascoreKinds.INSTANCE);
    }

    @Override
    protected String continent(String key, String label) {
        return continent(key);
    }

    static String continent(String key) {
        // World, the continents and their youth and amateur groups have an icon; tours and games have none.
        if (key.startsWith(SLUG)) return CountryIcons.slugIcon(key.substring(SLUG.length())) != null ? INTERNATIONAL : TOURS;
        String group = of(iso(key));
        return group == null ? COUNTRY : group;
    }

    private static String iso(String key) {
        switch (key) {
            case "EN":
                return "GB-ENG";
            case "SX":
                return "GB-SCT";
            case "WA":
                return "GB-WLS";
            case "NX":
                return "GB-NIR";
            case "TU":
                return "TV";
            case "SW":
                return "SX";
            default:
                return key;
        }
    }
}
