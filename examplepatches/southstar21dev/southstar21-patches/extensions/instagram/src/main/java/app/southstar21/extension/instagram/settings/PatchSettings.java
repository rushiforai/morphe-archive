package app.southstar21.extension.instagram.settings;

import android.text.TextUtils;

import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * One patch's page in the menu: an on/off switch plus its settings.
 * <p>
 * The extension contains every patch's code, so {@link #included} tells whether this patch
 * was actually selected in Morphe Manager. Patches that weren't are hidden from the menu.
 */
public final class PatchSettings {
    public final String title;
    public final String description;
    /** The patch's switch. Not final only so {@link #switchesLive()} can swap it while the patch is set up. */
    public BooleanSetting enabled;
    /** Every setting, in page order. */
    public final List<Setting> settings;
    /** The settings as shown on the patch's page. */
    public final List<SettingsGroup> groups;
    private final Callable<Boolean> included;

    /** Shown in the menu list and on the patch's page. */
    public Icons.Glyph glyph = Icons.Glyph.PATCH;
    public int color = SystemColors.INSTAGRAM_BLUE;

    /** Shown behind the "What is this?" link on the patch's page: what it does, and what it's for. */
    public String aboutWhat, aboutWhy;

    /** Builds a live preview pinned above the settings of the customization page. */
    public interface PreviewFactory {
        /** @param refresh rebuilds the page, e.g. after the preview applied a preset */
        android.view.View create(android.app.Activity activity, Runnable refresh);
    }

    /**
     * Opens a full screen editor for some of the patch's settings, in place of a customization
     * page; search opens it on the setting it found.
     */
    public interface Studio {
        /**
         * @param focus   the setting to show first, or null
         * @param onClose runs once it's closed, e.g. to rebuild the page under it
         * @param fromIcon the patch's icon it was opened from, to fly in from, or null
         */
        void open(android.app.Activity activity, Setting focus, Runnable onClose, android.view.View fromIcon);
    }

    /** Builds a short looping demo of one setting, shown behind its "?" button. */
    public interface DemoFactory {
        android.view.View create(android.app.Activity activity, Setting setting);
    }

    /** Demos for the "?" buttons, or null to explain in words only. */
    public DemoFactory demo;

    /** Builds a drawn scene that acts out the patch's options in each "?" sheet. */
    public interface SceneFactory {
        /**
         * @param focus the option to act out, or null for the patch as a whole
         */
        android.view.View create(android.app.Activity activity, Setting focus);
    }

    /** The patch's scene, or null. */
    public SceneFactory scene;

    /** Builds the top of the patch's page: the object that stands for it and moves as options change. */
    public interface HeroFactory {
        android.view.View create(android.app.Activity activity);
    }

    /** The patch's page header, or null for the plain title. */
    public HeroFactory hero;

    /** What its page is called in the menu, where that isn't the patch's name. */
    public String pageTitle;

    /** Calls the patch's page {@code title} in the menu; the patch itself keeps its name. */
    public PatchSettings pageTitled(String title) {
        pageTitle = title;
        return this;
    }

    /** A short line on what the patch is for, under its name in the header. */
    public String tagline;

    /** Sets the top of the patch's page: {@code hero} over its name and {@code tagline}. */
    public PatchSettings heroes(HeroFactory hero, String tagline) {
        this.hero = hero;
        this.tagline = tagline;
        return this;
    }

    /** An extra page of settings with a live preview, opened from a row on the patch's page. */
    public static final class CustomizePage {
        public final String title, summary;
        public final PreviewFactory preview;
        public final List<SettingsGroup> groups;
        /** The page's settings, for resetting it. */
        public final List<Setting> settings;

        CustomizePage(String title, String summary, PreviewFactory preview, List<SettingsGroup> groups,
                      List<Setting> settings) {
            this.title = title;
            this.summary = summary;
            this.preview = preview;
            this.groups = groups;
            this.settings = settings;
        }
    }

    /** The customization pages, in the order added; only one at a time has a row on the patch's page. */
    public List<CustomizePage> customizePages = new ArrayList<>();
    /** Which page the row opens, by index; null for the first. */
    private Callable<Integer> customizeChooser;
    /** Every customization page's settings together, each once, for resetting. */
    public List<Setting> customizeSettings = new ArrayList<>();

    /** Built under the patch's on/off switch, e.g. a choice of styles; null for nothing. */
    public PreviewFactory header;
    /** Stored settings without a row of their own (chosen in the {@link #header}), reset with the patch. */
    private final List<Setting> unlisted = new ArrayList<>();

    /**
     * @param key      prefix for the stored values, e.g. "liquid_glass"
     * @param included usually the patch's {@code isIncluded()}, which the patch makes return true
     */
    public PatchSettings(String key, String title, String description, Callable<Boolean> included,
                         SettingsGroup... groups) {
        this(key, title, description, included, true, groups);
    }

    /**
     * @param enabledByDefault whether the patch is switched on until the user changes it; off
     *                         for patches that change how the app is used, which the user
     *                         should choose to turn on
     */
    public PatchSettings(String key, String title, String description, Callable<Boolean> included,
                         boolean enabledByDefault, SettingsGroup... groups) {
        this.title = title;
        this.pageTitle = title;
        this.description = description;
        this.included = included;
        this.enabled = new BooleanSetting(key + "_enabled", "Enabled", null, true, enabledByDefault);
        List<Setting> all = new ArrayList<>();
        List<SettingsGroup> list = new ArrayList<>();
        for (SettingsGroup group : groups) {
            if (group.settings.isEmpty()) continue;
            list.add(group);
            all.addAll(group.settings);
        }
        this.groups = Collections.unmodifiableList(list);
        this.settings = Collections.unmodifiableList(all);
    }

    /** All settings in one untitled group. */
    public PatchSettings(String key, String title, String description, Callable<Boolean> included,
                         Setting... settings) {
        this(key, title, description, included, new SettingsGroup(null, settings));
    }

    /**
     * The patch starts and stops while the app runs, so its switch doesn't ask for a restart.
     * Call it while setting the patch up, before anything reads {@link #enabled}.
     */
    public PatchSettings switchesLive() {
        enabled = new BooleanSetting(enabled.key, enabled.title, enabled.summary, false, enabled::getDefault);
        return this;
    }

    /** Still being worked on: the menu shows a "Beta" badge by its name. */
    public boolean beta;

    /** Marks the patch as a beta: a "Beta" badge by its name on its menu row and page. */
    public PatchSettings beta() {
        beta = true;
        return this;
    }

    /** Sets the icon shown for this patch. */
    public PatchSettings icon(Icons.Glyph glyph, int color) {
        this.glyph = glyph;
        this.color = color;
        return this;
    }

    /** Sets the explanation behind the "What is this?" link on the patch's page. */
    public PatchSettings about(String what, String why) {
        this.aboutWhat = what;
        this.aboutWhy = why;
        // The patch's own switch gets the same words behind its "?".
        if (!TextUtils.isEmpty(what)) enabled.help = what;
        return this;
    }

    /**
     * Adds a customization page: a live preview pinned at the top, with {@code groups} under
     * it. It's opened from a row on the patch's page.
     */
    public PatchSettings customize(String title, String summary, PreviewFactory preview, SettingsGroup... groups) {
        List<SettingsGroup> list = new ArrayList<>();
        List<Setting> all = new ArrayList<>();
        for (SettingsGroup group : groups) {
            if (group.settings.isEmpty()) continue;
            list.add(group);
            for (Setting setting : group.settings) {
                if (!all.contains(setting)) all.add(setting);
                if (!customizeSettings.contains(setting)) customizeSettings.add(setting);
            }
        }
        customizePages.add(new CustomizePage(title, summary, preview, Collections.unmodifiableList(list),
                Collections.unmodifiableList(all)));
        return this;
    }

    /** The full screen editor, its name and its settings in groups (for search), or null. */
    public Studio studio;
    public String studioTitle;
    public List<SettingsGroup> studioGroups = Collections.emptyList();

    /**
     * Adds a full screen editor for {@code groups}. It has no row of its own (the patch's
     * {@link #header} opens it); search finds its settings and opens it on them.
     */
    public PatchSettings studio(String title, Studio studio, SettingsGroup... groups) {
        List<SettingsGroup> list = new ArrayList<>();
        for (SettingsGroup group : groups) {
            if (group.settings.isEmpty()) continue;
            list.add(group);
            for (Setting setting : group.settings) {
                if (!customizeSettings.contains(setting)) customizeSettings.add(setting);
            }
        }
        this.studio = studio;
        this.studioTitle = title;
        this.studioGroups = Collections.unmodifiableList(list);
        return this;
    }

    /** The full screen editor is the patch's page: its row and its search results open it. */
    public boolean studioIsPage;

    /** Makes the {@link #studio} the patch's page. */
    public PatchSettings opensStudio() {
        studioIsPage = true;
        return this;
    }

    /** With several customization pages: which one the patch's page links to, by index; -1 for none. */
    public PatchSettings chooseCustomize(Callable<Integer> chooser) {
        this.customizeChooser = chooser;
        return this;
    }

    /** The customization page the patch's page links to now, or null if there is none. */
    public CustomizePage activeCustomizePage() {
        if (customizePages.isEmpty()) return null;
        int index = 0;
        try {
            if (customizeChooser != null) index = customizeChooser.call();
        } catch (Exception ignored) {
            // The first page.
        }
        if (index < 0) return null;
        return customizePages.get(Math.min(customizePages.size() - 1, index));
    }

    /** Adds a block under the patch's on/off switch. */
    public PatchSettings header(PreviewFactory header) {
        this.header = header;
        return this;
    }

    /** Settings stored without a row of their own (the {@link #header} sets them), reset with the patch. */
    public PatchSettings unlisted(Setting... settings) {
        Collections.addAll(unlisted, settings);
        return this;
    }

    /**
     * Sets the patch's scene: the demo behind every "?" of its settings and of its own switch.
     */
    public PatchSettings scenes(SceneFactory scene) {
        this.scene = scene;
        if (demo == null) demo = (activity, setting) -> scene.create(activity, setting);
        return this;
    }

    /** Sets the demos shown behind the settings' "?" buttons. */
    public PatchSettings demos(DemoFactory demo) {
        this.demo = demo;
        return this;
    }

    /** Every setting reset with the patch: its switch, its rows, unlisted ones and customization. */
    public List<Setting> allSettings() {
        List<Setting> all = new ArrayList<>();
        all.add(enabled);
        for (Setting s : settings) if (!all.contains(s)) all.add(s);
        for (Setting s : unlisted) if (!all.contains(s)) all.add(s);
        for (Setting s : customizeSettings) if (!all.contains(s)) all.add(s);
        return all;
    }

    /**
     * What the patch's row says: Off, On, or "Nothing picked" when it is on but every setting is a
     * plain switch and none of them is, so it changes nothing yet.
     */
    public String stateWord() {
        if (!enabled.get()) return "Off";
        List<Setting> inside = pageSettings();
        if (inside.isEmpty()) return "On";
        for (Setting s : inside) {
            if (!(s instanceof BooleanSetting) || ((BooleanSetting) s).get()) return "On";
        }
        return "Nothing picked";
    }

    /**
     * What "Reset to defaults" on the patch's page puts back: {@link #allSettings()} without the
     * patch's own switch, which only the user turns on or off.
     */
    public List<Setting> pageSettings() {
        List<Setting> all = allSettings();
        all.remove(enabled);
        return all;
    }

    /** Forgets every stored value of this patch but its on/off switch, for "Reset to defaults" on its page. */
    public void resetSettings() {
        for (Setting s : settings) s.reset();
        for (Setting s : unlisted) s.reset();
        resetCustomization();
    }

    /** Forgets every stored value of the customization page. */
    public void resetCustomization() {
        for (Setting s : customizeSettings) s.reset();
    }

    public boolean isIncluded() {
        try {
            return included.call();
        } catch (Exception e) {
            return false;
        }
    }

    /** Included in the patched app and switched on in the menu. */
    public boolean isActive() {
        return isIncluded() && enabled.get();
    }

    /** Forgets every stored value of this patch, including the on/off switch. */
    public void reset() {
        enabled.reset();
        resetSettings();
    }
}
