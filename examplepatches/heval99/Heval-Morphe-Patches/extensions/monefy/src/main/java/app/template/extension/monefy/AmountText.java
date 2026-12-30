package app.template.extension.monefy;

/** The shown and the hidden text of one amount, kept free of Android types so it runs in plain JVM tests. */
final class AmountText {
    /** Always the same length, so it does not tell how large the amount is. */
    static final String DOTS = "\u2022\u2022\u2022\u2022\u2022";

    final CharSequence shown;
    final CharSequence hidden;

    private AmountText(CharSequence shown, CharSequence hidden) {
        this.shown = shown;
        this.hidden = hidden;
    }

    /**
     * @param parts title, separator and amount, as the app joins them
     * @param shown the joined text
     * @return null when there is no amount to hide
     */
    static AmountText of(CharSequence[] parts, CharSequence shown) {
        if (parts == null || parts.length != 3 || parts[2] == null || parts[2].length() == 0) return null;
        return new AmountText(shown, "" + parts[0] + parts[1] + DOTS);
    }

    CharSequence text(boolean hide) {
        return hide ? hidden : shown;
    }
}
