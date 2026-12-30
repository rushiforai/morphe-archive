package app.template.extension.scores365;

import app.template.extension.hevalcontrols.CompetitionKinds;

/** The sports of 365Scores (its SportTypesEnum ids) and the pictures the app has for them. */
final class Scores365Kinds extends CompetitionKinds {
    static final Scores365Kinds INSTANCE = new Scores365Kinds();

    private static final String[] SPORTS = {null, "football", "basketball", "tennis", "ice-hockey", "handball", "american-football",
            "baseball", "volleyball", "rugby", "olympic-games", "cricket", "table-tennis", "esports"};

    private Scores365Kinds() { }

    static String sport(int id) {
        return id > 0 && id < SPORTS.length ? SPORTS[id] : null;
    }

    @Override
    protected String sportIcon(String sport) {
        switch (sport) {
            case "football":
            case "basketball":
            case "tennis":
            case "table-tennis":
                return "app:ic_all_scores_" + sport.replace('-', '_') + "_unselected";
            case "ice-hockey":
                return "app:ic_all_scores_hockey_unselected";
            case "american-football":
                return "app:ic_all_scores_afootball_unselected";
            default:
                // The app has no picture of the others.
                return "ball";
        }
    }
}
