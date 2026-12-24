package fr.josselinonduty.snapchat.travel;

/** Snap Map palette + shared measurements for the Location Spoofer rail button, panel and dialogs. */
public final class TravelStyle {
    public static final int RAIL_BG = 0xFF5A1138;
    public static final int RAIL_BG_PRESSED = 0xFF711646;
    public static final int ACCENT = 0xFFFF299B;
    public static final int BG = 0xFF160A14;
    public static final int PANEL = 0xF2230E1B;
    public static final int CARD = 0xFF351327;
    public static final int STROKE = 0xFF5C2342;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int SUB = 0xFFE6B9CC;
    public static final int FAINT = 0xFFB88CA1;
    public static final int GOOD = 0xFF32D74B;
    public static final int WARN = 0xFFFF9F0A;

    private TravelStyle() {}

    /**
     * Forces Roboto sans-serif across a travel view tree so the Snap Map rail panel and dialogs
     * match Snapchat's own chrome even when the SnapTweaks hub font choice is set to serif.
     * Bold spans keep their weight via sans-serif-medium.
     */
    public static void sansify(android.view.View root) {
        if (root == null) return;
        if (root instanceof android.widget.TextView) {
            android.widget.TextView tv = (android.widget.TextView) root;
            android.graphics.Typeface tf = tv.getTypeface();
            boolean bold = tf != null && tf.isBold();
            tv.setTypeface(android.graphics.Typeface.create(bold ? "sans-serif-medium" : "sans-serif",
                    bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL));
        }
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) sansify(group.getChildAt(i));
        }
    }
}
