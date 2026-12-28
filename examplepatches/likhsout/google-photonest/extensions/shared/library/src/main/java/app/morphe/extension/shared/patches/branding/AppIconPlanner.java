package app.morphe.extension.shared.patches.branding;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure Java part of the in-app launcher icon switcher: which icon styles exist, what their launcher
 * entries are called, and which entries must be on or off for a chosen style.
 *
 * <p>Android only lets an app change its launcher icon by enabling one launcher entry and disabling
 * the others. Stock Google Photos puts its launcher entry on the real home activity, which must
 * never be disabled. So the "Custom branding" patch moves the launcher entry to an
 * {@code activity-alias} ({@link #DEFAULT_ALIAS}, enabled, same icon as before) and adds one
 * disabled alias per style. Only these aliases are ever switched.
 */
public final class AppIconPlanner {

    /** Stored choice meaning "the icon the app was patched with". */
    public static final String STYLE_DEFAULT = "";

    /** Class-name prefix of the launcher entries the patch adds. Nothing else may use it. */
    public static final String ALIAS_PREFIX = "app.morphe.extension.icon.";

    /** Style keys, in the order the picker shows them. Each has resources named photonest_icon_&lt;key&gt;. */
    private static final String[] STYLES = {
            "daylight", "dusk", "ember", "bloom",
            "outline", "daylight_outline", "dusk_outline", "ember_outline", "bloom_outline"};
    private static final String[] LABELS = {
            "Daylight", "Dusk", "Ember", "Bloom",
            "Outline", "Daylight outline", "Dusk outline", "Ember outline", "Bloom outline"};
    private static final String[] DESCRIPTIONS = {
            "Amber, orange, green and brown on cream", "Rose, violet and sky blue on indigo",
            "Gold to deep red on charcoal", "Teal, blue and amber on navy",
            "Line petals on dark green", "Line petals on cream", "Line petals on indigo",
            "Line petals on charcoal", "Line petals on navy"};

    /** The launcher entry that carries the icon the app was patched with. Enabled in the manifest. */
    public static final String DEFAULT_ALIAS = ALIAS_PREFIX + "Default";

    public static final int ENABLE = 1, DISABLE = 2, RESET = 0;

    /** One launcher entry and the state it must be put in. */
    public static final class Step {
        public final String className;
        public final int state;
        Step(String className, int state) { this.className = className; this.state = state; }
    }

    private AppIconPlanner() {}

    public static String[] styles() { return STYLES.clone(); }

    public static boolean isStyle(String style) { return indexOf(style) >= 0; }

    /** Unknown, damaged or missing values fall back to the default icon. */
    public static String normalize(String style) { return isStyle(style) ? style : STYLE_DEFAULT; }

    private static int indexOf(String style) {
        if (style == null) return -1;
        for (int i = 0; i < STYLES.length; i++) if (STYLES[i].equals(style)) return i;
        return -1;
    }

    public static String label(String style) {
        int i = indexOf(style);
        return i < 0 ? "Default" : LABELS[i];
    }

    public static String description(String style) {
        int i = indexOf(style);
        return i < 0 ? "The icon chosen when the app was patched" : DESCRIPTIONS[i];
    }

    /** Launcher entry class for a style, for example app.morphe.extension.icon.Dusk. */
    public static String aliasClass(String style) {
        int i = indexOf(style);
        if (i < 0) return null;
        StringBuilder sb = new StringBuilder(ALIAS_PREFIX);
        boolean upper = true;
        for (char c : STYLES[i].toCharArray()) {
            if (c == '_') { upper = true; continue; }
            sb.append(upper ? Character.toUpperCase(c) : c);
            upper = false;
        }
        return sb.toString();
    }

    public static String iconResourceName(String style) { return isStyle(style) ? "photonest_icon_" + style : null; }

    public static boolean isAlias(String className) { return className != null && className.startsWith(ALIAS_PREFIX); }

    /**
     * Steps that make {@code style} the only visible launcher entry. The entry to show comes first,
     * so the launcher never sees the app without an icon. Every step names one of the patch's own
     * aliases; RESET returns an entry to its manifest state (on for the default, off for a style).
     */
    public static List<Step> plan(String style) {
        List<Step> steps = new ArrayList<>();
        String chosen = normalize(style);
        if (chosen.isEmpty()) {
            steps.add(new Step(DEFAULT_ALIAS, RESET));
            for (String s : STYLES) steps.add(new Step(aliasClass(s), RESET));
            return steps;
        }
        steps.add(new Step(aliasClass(chosen), ENABLE));
        for (String s : STYLES) if (!s.equals(chosen)) steps.add(new Step(aliasClass(s), RESET));
        steps.add(new Step(DEFAULT_ALIAS, DISABLE));
        return steps;
    }

    /**
     * True when no launcher entry would be visible: the default is hidden and no style is on. That
     * can happen when a later build drops the style that was chosen. The fix is to reset the default.
     */
    public static boolean needsRepair(boolean defaultHidden, boolean anyStyleOn) {
        return defaultHidden && !anyStyleOn;
    }

    public static String summary(String style) {
        String chosen = normalize(style);
        return chosen.isEmpty() ? "Default — the icon chosen when patching" : label(chosen);
    }
}
