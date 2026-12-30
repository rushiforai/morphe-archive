package app.template.extension.hevalcontrols;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One feature of the patched app, as registered by its patch at patch time. Immutable.
 *
 * <p>Runtime features are gated in the app's code by {@link HevalSettings#isEnabled(String)}.
 * Build-time-only features were applied at patch time (manifest, resources, removed code) and are
 * listed for information only; they cannot be switched at runtime.
 *
 * <p>A list feature ({@link #isList()}, kind {@link #KIND_LIST}) is not a switch: the user picks
 * items to hide in a picker, and app hooks read the picked keys through
 * {@link HevalSettings#getHidden(String)}. An empty pick is stock behaviour, so a list feature is
 * never on by default and never build-time-only.
 */
@SuppressWarnings("unused")
public final class Feature {
    /** Feature ids: lower case, digits, '_' and '.', starting with a letter, at most 64 chars. */
    public static boolean isValidId(String id) {
        if (id == null || id.isEmpty() || id.length() > 64) return false;
        char first = id.charAt(0);
        if (first < 'a' || first > 'z') return false;
        for (int i = 1; i < id.length(); i++) {
            char c = id.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '.';
            if (!ok) return false;
        }
        return true;
    }

    /** An on/off switch (every feature before list settings existed). */
    public static final String KIND_SWITCH = "switch";
    /** A multi-select "pick items to hide" list. */
    public static final String KIND_LIST = "list";
    /**
     * A list ({@link #isList()}) that holds a time range ({@link QuietHours}) or the user's own words
     * ({@link NameRules}). The row asks for them in a dialog instead of opening a picker. Added 2026-12-24.
     */
    public static final String KIND_HOURS = "hours", KIND_WORDS = "words";
    /**
     * A row that opens a settings page of the app's own extension (for example the floating bar's
     * "Navigation bar" page). Not a switch: never on, never saved, never exported; the page keeps
     * its own values. {@link #page} names the class that builds the page.
     */
    public static final String KIND_PAGE = "page";

    /**
     * Page class names: dot-separated Java identifiers (ASCII letters, digits, '_' and '$'), at most
     * 200 chars, at least one package.
     */
    public static boolean isValidPageClass(String name) {
        if (name == null || name.isEmpty() || name.length() > 200 || name.indexOf('.') < 0) return false;
        for (String part : name.split("\\.", -1)) {
            if (part.isEmpty()) return false;
            char first = part.charAt(0);
            if (!(Character.isLetter(first) && first < 128) && first != '_' && first != '$') return false;
            for (int i = 1; i < part.length(); i++) {
                char c = part.charAt(i);
                boolean ok = c < 128 && (Character.isLetterOrDigit(c) || c == '_' || c == '$');
                if (!ok) return false;
            }
        }
        return true;
    }

    public final String id;
    public final String name;
    public final String description;
    public final String category;
    public final boolean defaultEnabled;
    /** The app reads this feature once per process, so a change applies after a restart. */
    public final boolean restartRequired;
    /** Applied at patch time; shown read-only. */
    public final boolean buildTimeOnly;
    /** Ids of features that must be on for this one to take effect. */
    public final List<String> dependencies;
    /** {@link #KIND_SWITCH}, {@link #KIND_LIST} (or {@link #KIND_HOURS}, {@link #KIND_WORDS}) or {@link #KIND_PAGE}. */
    public final String kind;

    /**
     * For a page row: the fully qualified class with
     * {@code public static View create(Activity activity, Runnable close, Runnable restart)}; empty otherwise.
     */
    public final String page;

    /**
     * Key of the row's icon on the settings screen (for example {@code "eye_off"}), or empty to use
     * the icon of the feature's category. Purely visual; an unknown key draws the generic icon.
     */
    public final String icon;

    /**
     * Title of a single-choice group this switch belongs to, or empty. Switches of one category that
     * share a non-empty title are shown as ONE row ("Animation speed: Normal, Faster, Off") instead
     * of one switch each: picking an option turns that switch on and the others off, and "Normal"
     * turns all of them off. The switches and their ids are unchanged, so hooks and saved choices
     * work as before. Only meaningful for switches.
     */
    public final String choice;

    /**
     * Part of the "Calm mode" preset: the preset turns this switch on. Only meaningful for runtime
     * switches; a list or a patch-time-only feature is never calm.
     */
    public final boolean calm;

    /**
     * Home-screen group key (see {@link Groups}), or empty to infer it from {@link #category}. The category
     * is then the section inside the group's page. Added 2026-12-19.
     */
    public final String group;

    /** Extra search words, space separated (synonyms a user may type), or empty. Added 2026-12-19. */
    public final String keywords;

    /**
     * Title of a checklist this switch belongs to, or empty. Switches of one category that share a title are
     * shown as ONE row ("Hide team page tabs: Media, Fantasy") that opens a list of {@link #label}s to tick, any
     * number of them. The switches, their ids and saved choices are unchanged. Added 2026-12-23.
     */
    public final String checklist;

    /** The option's short name in its checklist ("Media"); empty without a checklist. */
    public final String label;

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, KIND_SWITCH);
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, kind, "");
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind, String icon) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, kind, icon, "");
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind, String icon,
                   String choice) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, kind, icon, choice, false);
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind, String icon,
                   String choice, boolean calm) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, kind, icon,
                choice, calm, "");
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind, String icon,
                   String choice, boolean calm, String page) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, kind, icon,
                choice, calm, page, "", "");
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind, String icon,
                   String choice, boolean calm, String page, String group, String keywords) {
        this(id, name, description, category, defaultEnabled, restartRequired, buildTimeOnly, dependencies, kind, icon,
                choice, calm, page, group, keywords, "", "");
    }

    public Feature(String id, String name, String description, String category, boolean defaultEnabled,
                   boolean restartRequired, boolean buildTimeOnly, List<String> dependencies, String kind, String icon,
                   String choice, boolean calm, String page, String group, String keywords, String checklist, String label) {
        if (!isValidId(id)) throw new IllegalArgumentException("Invalid feature id");
        boolean list = isListKind(kind);
        boolean isPage = KIND_PAGE.equals(kind);
        if (list && buildTimeOnly) throw new IllegalArgumentException("A list feature cannot be build-time-only");
        if (isPage && (buildTimeOnly || !isValidPageClass(page))) {
            throw new IllegalArgumentException("A page feature needs a page class and cannot be build-time-only");
        }
        this.kind = list ? kind : isPage ? KIND_PAGE : KIND_SWITCH;
        this.page = isPage ? page : "";
        this.icon = icon == null ? "" : icon;
        // A choice option is a runtime switch: a list, a page or a patch-time-only row cannot join one.
        this.choice = list || isPage || buildTimeOnly || choice == null ? "" : choice;
        this.calm = calm && !list && !isPage && !buildTimeOnly;
        // Like a choice option, and never both.
        this.checklist = list || isPage || buildTimeOnly || !this.choice.isEmpty() || checklist == null ? "" : checklist;
        this.label = this.checklist.isEmpty() ? "" : label == null || label.isEmpty() ? (name == null || name.isEmpty() ? id : name) : label;
        this.id = id;
        this.name = name == null || name.isEmpty() ? id : name;
        this.description = description == null ? "" : description;
        this.category = category == null || category.isEmpty() ? "General" : category;
        // A list starts empty (stock), whatever the record says; a page is never on.
        this.defaultEnabled = !list && !isPage && defaultEnabled;
        this.restartRequired = restartRequired;
        this.buildTimeOnly = buildTimeOnly;
        this.group = Groups.isValidKey(group) ? group : "";
        this.keywords = keywords == null ? "" : keywords;
        this.dependencies = dependencies == null || dependencies.isEmpty()
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(dependencies));
    }

    /** Whether this holds a set of entries (picked items, hours or words) rather than being a switch. */
    public boolean isList() {
        return isListKind(kind);
    }

    static boolean isListKind(String kind) {
        return KIND_LIST.equals(kind) || KIND_HOURS.equals(kind) || KIND_WORDS.equals(kind);
    }

    /** Whether the row asks for two times. */
    public boolean isHours() {
        return KIND_HOURS.equals(kind);
    }

    /** Whether the row asks for the user's own words. */
    public boolean isWords() {
        return KIND_WORDS.equals(kind);
    }

    /** Whether this row opens an app page rather than being a switch or a list. */
    public boolean isPage() {
        return KIND_PAGE.equals(kind);
    }

    /** Whether this is an on/off switch (runtime or patch-time), not a list or a page. */
    public boolean isSwitch() {
        return KIND_SWITCH.equals(kind);
    }
}
