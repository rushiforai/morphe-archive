package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.shared.settings.Tr;

/**
 * One patch as the menu shows it: its row on the home page (colored icon, name, the first
 * sentence of its description, a status like "2 on"), its page (a big title, its settings in
 * groups, Reset to defaults) and its "What is this?" page. Declared in {@link Patches}.
 * <p>
 * The extension holds every patch's code, so {@link #isIncluded} tells whether the patch was
 * selected in Morphe Manager; patches that weren't aren't listed.
 */
public final class PatchSettings {
    /** The groups of a page whose settings change, like the Home shelves seen so far. */
    public interface Groups {
        List<SettingsGroup> get();
    }

    /** The status at the end of the patch's row on the home page, e.g. "Lightweight". */
    public interface Status {
        String text();
    }

    public final String title;
    public final String description;
    public final Icons.Glyph glyph;
    public final int color;
    /** Behind "What is this?": what it does, and what it's for. */
    public String aboutWhat, aboutWhy;
    /**
     * The patch's own switch, if it has one: in a card of its own at the top of its page, with
     * the patch's icon, and its On or Off is the patch's status.
     */
    public BooleanSetting master;
    /** What Reset to defaults puts back, in a sentence, for its confirmation. */
    public String resetNote;
    /** Its name in Morphe Manager, where that differs from {@link #title}, so search finds it by either. */
    public String managerName;

    private final Setting.Condition included;
    private Groups groups = Collections::emptyList;
    private Status status;
    private Runnable alsoReset;
    private Setting.Apply afterReset;

    public PatchSettings(String title, String description, Icons.Glyph glyph, int color, Setting.Condition included) {
        this.title = title;
        this.description = description;
        this.glyph = glyph;
        this.color = color;
        this.included = included;
    }

    // region Declaring

    public PatchSettings about(String what, String why) {
        this.aboutWhat = what;
        this.aboutWhy = why;
        return this;
    }

    public PatchSettings managerName(String name) {
        this.managerName = name;
        return this;
    }

    public PatchSettings master(BooleanSetting master) {
        this.master = master;
        return this;
    }

    public PatchSettings groups(SettingsGroup... groups) {
        List<SettingsGroup> list = Collections.unmodifiableList(Arrays.asList(groups));
        this.groups = () -> list;
        return this;
    }

    /** Groups worked out each time the page is built or searched. */
    public PatchSettings groups(Groups groups) {
        this.groups = groups;
        return this;
    }

    /** A status of its own on the home page, in place of "On" or "N on". */
    public PatchSettings status(Status status) {
        this.status = status;
        return this;
    }

    public PatchSettings resetNote(String note) {
        this.resetNote = note;
        return this;
    }

    /** Also run on Reset to defaults, for what's stored without a row (a remembered filter). */
    public PatchSettings alsoReset(Runnable reset) {
        this.alsoReset = reset;
        return this;
    }

    /** Also run after a reset or its undo, to put it all into effect. */
    public PatchSettings afterReset(Setting.Apply apply) {
        this.afterReset = apply;
        return this;
    }

    // endregion

    // region Reading

    public boolean isIncluded() {
        try {
            return included.test();
        } catch (Throwable t) {
            return false;
        }
    }

    /** The groups of its page, empty ones left out unless they say something while empty. */
    public List<SettingsGroup> groups() {
        List<SettingsGroup> list = new ArrayList<>();
        try {
            for (SettingsGroup group : groups.get()) {
                if (!group.settings.isEmpty() || group.empty != null) list.add(group);
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Settings of " + title + " failed", t);
        }
        return list;
    }

    /** Every setting, the patch's switch first, each once. */
    public List<Setting> settings() {
        List<Setting> all = new ArrayList<>();
        if (master != null) all.add(master);
        for (SettingsGroup group : groups()) {
            for (Setting s : group.settings) if (!all.contains(s)) all.add(s);
        }
        return all;
    }

    /** How many of its settings are on, as listed now. */
    public int onCount() {
        int on = 0;
        for (Setting s : settings()) if (s != master && s.isOn()) on++;
        return on;
    }

    /** What its row on the home page says: its own status, its switch's On or Off, or "N on". */
    public String statusText() {
        if (status != null) return status.text();
        if (master != null) return master.get() ? "On" : "Off";
        int on = onCount();
        return on == 0 ? "Off" : Tr.f("%s on", on);
    }

    /** Whether anything of it is on, for the home page's "N of M patches on". */
    public boolean isOn() {
        return !"Off".equals(statusText());
    }

    // endregion

    // region Reset and undo

    /** Every setting back to its default, then put into effect once. */
    public void reset(Activity activity) {
        List<Setting> all = settings();
        for (Setting s : all) s.store(s.defaultValue());
        if (alsoReset != null) alsoReset.run();
        applyAll(all, activity);
    }

    /** Whether the patch has something besides its settings that a reset forgets. */
    public boolean hasExtras() {
        return alsoReset != null;
    }

    /** Only what the patch resets besides its settings, for a reset with every setting already at its default. */
    public void resetExtras() {
        if (alsoReset != null) alsoReset.run();
    }

    /** What puts each setting back as it is now, for {@link #restore}. */
    public Map<Setting, Object> snapshot() {
        Map<Setting, Object> values = new LinkedHashMap<>();
        for (Setting s : settings()) values.put(s, s.undoValue());
        return values;
    }

    /** Puts back what {@link #snapshot} kept, then puts it into effect once. */
    public void restore(Map<Setting, Object> values, Activity activity) {
        for (Map.Entry<Setting, Object> e : values.entrySet()) e.getKey().store(e.getValue());
        applyAll(values.keySet(), activity);
    }

    /** Runs each different {@link Setting.Apply} of {@code settings} once, then the patch's own. */
    private void applyAll(Iterable<Setting> settings, Activity activity) {
        Map<Setting.Apply, Boolean> ran = new IdentityHashMap<>();
        for (Setting s : settings) {
            if (s.apply == null || ran.containsKey(s.apply)) continue;
            ran.put(s.apply, Boolean.TRUE);
            s.applied(activity);
        }
        if (afterReset != null && !ran.containsKey(afterReset)) {
            try {
                afterReset.run(YouTubeMusicHooks.mainOr(activity));
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Reset of " + title + " failed", t);
            }
        }
    }

    // endregion
}
