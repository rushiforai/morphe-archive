package app.template.extension.scores365;

import app.template.extension.hevalcontrols.Continents;

/**
 * The continents of 365Scores' countries. Their keys are the app's own numbers, so the continent goes by the name in the
 * app's language; whether an entry is a country at all is the app's own mark. ListFilters reports what it finds.
 */
final class Scores365Countries extends Continents {
    static final Scores365Countries INSTANCE = new Scores365Countries();

    private Scores365Countries() {
        super(Scores365Kinds.INSTANCE);
    }

    static String group(boolean international, boolean notReal, String name) {
        if (international) return INTERNATIONAL;
        String group = of(isoOf(name));
        return group != null ? group : notReal ? TOURS : COUNTRY;
    }

    /** Saved in earlier versions without a group: the name says it, or it stays unsorted until the app shows it again. */
    @Override
    protected String continent(String key, String label) {
        return of(isoOf(label));
    }
}
