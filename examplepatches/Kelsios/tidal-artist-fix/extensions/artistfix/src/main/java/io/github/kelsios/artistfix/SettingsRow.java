package io.github.kelsios.artistfix;

/** The entry in TIDAL's settings. The patch makes this one of TIDAL's own settings items. */
@SuppressWarnings("unused")
public final class SettingsRow {

    private final SettingsClick click = new SettingsClick();
    private volatile Object viewState;

    public Object getViewStateImpl() {
        return viewState;
    }

    public void refreshImpl() {
        ArtistBook book = ArtistFixInterceptor.book();
        int open = book == null ? 0 : book.waiting();
        int checked = book == null ? 0 : book.size();
        // TIDAL shows this until its settings are opened again, so it must not be anything that changes in between.
        viewState = Hooks.createRow(
                "Artist Fix",
                Look.text("Corrected artists, your choices, export and import",
                        "Korrigierte Künstler, deine Auswahl, Export und Import"),
                open > 0 ? Look.text(open + " to choose", open + " offen")
                        : Look.text(checked + " checked", checked + " geprüft"),
                click);
    }
}
