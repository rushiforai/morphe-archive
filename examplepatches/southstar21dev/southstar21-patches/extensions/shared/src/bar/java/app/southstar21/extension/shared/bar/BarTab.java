package app.southstar21.extension.shared.bar;

/** One tab, as the app hands it over. Doesn't change: hand over a new list for new tabs or badges. */
public final class BarTab {
    /** {@link #badge}: a dot without a number. */
    public static final int DOT = -1;

    /** The app's own name for it, which every callback gives back. */
    public final String id;
    /** In the user's language: the Expressive bars show it. Empty for a tab without. */
    public final CharSequence label;
    /** Null while there is none (the app is still making it): the tab keeps the one it had. */
    public final BarIcon icon;
    /** 0 for none, {@link #DOT}, or how many. */
    public final int badge;
    /** How much of a ring around the icon is filled (an upload), 0 to 1, or less than 0 for no ring. */
    public final float progress;
    /** False for a button that opens something over the page (Create) and is never the open tab. */
    public final boolean opens;
    /** What TalkBack reads. */
    final CharSequence spoken;

    public BarTab(String id, CharSequence label, BarIcon icon) {
        this(id, label, icon, 0, -1f, true, label);
    }

    private BarTab(String id, CharSequence label, BarIcon icon, int badge, float progress, boolean opens, CharSequence spoken) {
        if (id == null) throw new IllegalArgumentException("A tab needs an id");
        this.id = id;
        this.label = label != null ? label : "";
        this.icon = icon;
        this.badge = badge;
        this.progress = progress;
        this.opens = opens;
        this.spoken = spoken != null ? spoken : "";
    }

    public BarTab badge(int badge) {
        return new BarTab(id, label, icon, badge, progress, opens, spoken);
    }

    /** A ring around the icon, {@code progress} (0 to 1) of it filled; less than 0 for none. */
    public BarTab progress(float progress) {
        return new BarTab(id, label, icon, badge, progress, opens, spoken);
    }

    /** What TalkBack reads instead of the label: for a tab without one. */
    public BarTab spoken(CharSequence spoken) {
        return new BarTab(id, label, icon, badge, progress, opens, spoken);
    }

    /** A button in the bar rather than a tab: tapped, the selection stays where it is. */
    public BarTab button() {
        return new BarTab(id, label, icon, badge, progress, false, spoken);
    }

    /** What a badge says: "" for a dot, at most three characters. */
    static String badgeText(int badge) {
        return badge <= 0 ? "" : badge > 99 ? "99+" : String.valueOf(badge);
    }

    boolean sameAs(BarTab other) {
        return id.equals(other.id) && label.toString().equals(other.label.toString()) && icon == other.icon
                && badge == other.badge && progress == other.progress && opens == other.opens
                && spoken.toString().equals(other.spoken.toString());
    }
}
