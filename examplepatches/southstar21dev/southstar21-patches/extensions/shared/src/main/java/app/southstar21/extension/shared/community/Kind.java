package app.southstar21.extension.shared.community;

/** What is sent: a bug report or a suggestion. */
enum Kind {
    BUG("bug", "bug: ", "bug", "bug_report"),
    SUGGESTION("suggestion", "feat: ", "enhancement", "feature_request");

    /** The server's word for it. */
    final String id;
    /** How its issue's title starts on GitHub, and the label it gets there. */
    final String prefix, label;
    /** GitHub's own form for it. */
    final String form;

    Kind(String id, String prefix, String label, String form) {
        this.id = id;
        this.prefix = prefix;
        this.label = label;
        this.form = form;
    }

    /** A server from before suggestions doesn't say: its reports are bugs. */
    static Kind of(String id) {
        return SUGGESTION.id.equals(id) ? SUGGESTION : BUG;
    }
}
