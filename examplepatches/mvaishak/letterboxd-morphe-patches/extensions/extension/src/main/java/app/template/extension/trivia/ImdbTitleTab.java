package app.template.extension.trivia;

import app.template.extension.settings.FilmSections;
import java.util.Locale;

enum ImdbTitleTab {
    TRIVIA("Trivia", "trivia"),
    PARENTS_GUIDE("Parents Guide", "parentalguide"),
    TECHNICAL_SPECS("Technical Specs", "technical"),
    SOUNDTRACK("Soundtrack", "soundtrack");

    final String label;
    final String key;
    final String path;

    ImdbTitleTab(String label, String path) {
        this.label = label;
        this.key = label.toLowerCase(Locale.ROOT);
        this.path = path;
    }

    boolean shown() {
        return FilmSections.tabShown(key);
    }

    String source(String imdbId) {
        return "https://www.imdb.com/title/" + imdbId + "/" + path + "/";
    }

    String loadLabel() {
        return this == TRIVIA ? key : "the " + key;
    }
}
