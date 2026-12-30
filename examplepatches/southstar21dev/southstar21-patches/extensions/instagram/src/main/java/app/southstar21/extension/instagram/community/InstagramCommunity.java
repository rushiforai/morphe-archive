package app.southstar21.extension.instagram.community;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.southstar21.extension.instagram.BuildConfig;
import app.southstar21.extension.instagram.Crashes;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.PatchRegistry;
import app.southstar21.extension.instagram.compat.Compatibility;
import app.southstar21.extension.instagram.liquidglass.BarSizes;
import app.southstar21.extension.instagram.liquidglass.Builds;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.preview.PageHeroes;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.StoppedNote;
import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.community.Diagnostics;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.HeroHeader;
import app.southstar21.extension.shared.settings.Tr;

/** What Community is told about Instagram: its patches and their settings, the other patch sets in it, and its crashes. */
public final class InstagramCommunity extends CommunityApp {
    /** Community's own accent, and its lighter tint for words in the dark. */
    private static final int ACCENT = 0xFF4F5BD5, INK_DARK = 0xFF9BA3F5;
    /** Piko's settings. */
    private static final String PIKO_PREFS = "piko_settings";
    /** A tab's name in Piko's list. */
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9_-]{1,24}");
    /** Frames of ours a report carries per feature, after the one it was thrown at. */
    static final int REPORT_FRAMES = 6;
    /** Frames a crash carries: where it crashed in Instagram, then ours. */
    static final int CRASH_FRAMES = 10;

    @Override
    public String id() {
        return "instagram";
    }

    @Override
    public String name() {
        return "Instagram"; // i18n: skip
    }

    @Override
    public String patchesVersion() {
        return BuildConfig.PATCHES_VERSION;
    }

    @Override
    public Context context() {
        return Settings.applicationOrNull();
    }

    @Override
    public SharedPreferences state() {
        return Settings.stateOrNull();
    }

    @Override
    public SharedPreferences account() {
        return Settings.accountOrNull();
    }

    @Override
    public String logTag() {
        return InstagramHooks.TAG;
    }

    @Override
    public int accent(Fluid.Palette palette) {
        return ACCENT;
    }

    @Override
    public int onAccent(Fluid.Palette palette) {
        return 0xFFFFFFFF;
    }

    @Override
    public int accentInk(Fluid.Palette palette) {
        return palette.dark ? INK_DARK : ACCENT;
    }

    /** The menu keeps its pages clear of the navigation bar itself. */
    @Override
    public boolean underNavigationBar() {
        return false;
    }

    @Override
    public View header(Activity activity, String title, String line) {
        return HeroHeader.build(activity, PageHeroes.bugs(activity), title, line, null, null);
    }

    // region These patches

    @Override
    public List<Subject> subjects() {
        List<Subject> subjects = new ArrayList<>();
        for (PatchSettings p : PatchRegistry.includedPatches()) {
            subjects.add(new Subject(p.title, p.isActive()) {
                @Override
                public Drawable tile(float density, float sizeDp) {
                    return PatchIcons.tile(p, density, sizeDp);
                }

                @Override
                public List<String[]> settings() {
                    return settingsOf(p);
                }
            });
        }
        return subjects;
    }

    /** The patch's settings as its page shows them, {title, value}. */
    static List<String[]> settingsOf(PatchSettings patch) {
        List<String[]> rows = new ArrayList<>();
        if (patch == null) return rows;
        try {
            Map<Setting, String> groups = groupTitles(patch);
            List<Setting> shown = new ArrayList<>();
            Set<String> keys = new HashSet<>();
            for (Setting s : patch.allSettings()) {
                if (s == patch.enabled || s.key == null || s.key.isEmpty() || !keys.add(s.key)) continue;
                if (s.shownWhen != null && !s.shownWhen.get()) continue;
                if (value(s) != null) shown.add(s);
            }
            // Two settings with one name (a blur for the bar and one for the header) say where they are.
            Map<String, Integer> names = new HashMap<>();
            for (Setting s : shown) names.put(s.title, names.containsKey(s.title) ? names.get(s.title) + 1 : 1);
            for (Setting s : shown) {
                String title = s.title;
                if (names.get(title) > 1) {
                    // The switch it hangs off says most (Glass text field); else its group (Sheets).
                    String where = s.shownWhen != null && s.shownWhen.title != null ? s.shownWhen.title : groups.get(s);
                    if (where != null) title += " (" + where + ")";
                }
                rows.add(new String[]{title, value(s)});
            }
            rows.addAll(reelsRows(patch, names.keySet()));
        } catch (Throwable ignored) {
            // What was read so far.
        }
        return rows;
    }

    /**
     * For a report about the bar or the glass: how Reels are set up, whichever of the two pages
     * the setting is on, and how the Reels tab sat on this screen. Both decide what's under a reel.
     */
    private static List<String[]> reelsRows(PatchSettings patch, Set<String> listed) {
        List<String[]> rows = new ArrayList<>();
        if (patch != LiquidGlassNavBarPatch.SETTINGS && patch != LiquidGlassNavBarPatch.EFFECTS) return rows;
        for (Setting s : LiquidGlassNavBarPatch.reelsSettings()) {
            if (listed.contains(s.title)) continue;
            // Named as on its page, where "Full screen" sits under Reels.
            rows.add(new String[]{s.title.startsWith("Reels") ? s.title : s.title + " (Reels)", value(s)});
        }
        String sizes = BarSizes.reels();
        if (sizes != null) rows.add(new String[]{"Reels sizes in pixels", sizes}); // i18n: skip
        return rows;
    }

    /** A setting's value as the menu words it: "On", "62", "60 min", "22:30", "Liquid Glass"; null to leave out. */
    private static String value(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? "On" : "Off";
        if (s instanceof IntSetting) return format((IntSetting) s, ((IntSetting) s).get());
        if (s instanceof ChoiceSetting) {
            ChoiceSetting c = (ChoiceSetting) s;
            int i = c.get();
            return c.isCustom(i) ? String.format("#%06X", c.getCustomColor() & 0xFFFFFF) : c.labels[i];
        }
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        // Typed text (a custom message) never goes, and buttons have no value.
        return null;
    }

    /** The same words as the menu's slider: "62", "83%", "1.2×" and "60 min". */
    private static String format(IntSetting s, int value) {
        // No unit, or an empty one (the glass steps): the bare number, without a space after it.
        if (s.unit == null || s.unit.isEmpty()) return String.valueOf(value);
        if (":00".equals(s.unit)) return TimeSetting.format(value * 60);
        boolean attached = "%".equals(s.unit) || s.unit.startsWith(":") || "×".equals(s.unit);
        return attached ? value + s.unit : value + " " + s.unit;
    }

    private static Map<Setting, String> groupTitles(PatchSettings patch) {
        Map<Setting, String> out = new HashMap<>();
        List<SettingsGroup> all = new ArrayList<>(patch.groups);
        for (PatchSettings.CustomizePage page : patch.customizePages) {
            for (SettingsGroup g : page.groups) {
                all.add(g);
                for (Setting s : g.settings) if (g.title == null && !out.containsKey(s)) out.put(s, page.title);
            }
        }
        all.addAll(patch.studioGroups);
        for (SettingsGroup g : all) {
            if (g.title == null) continue;
            for (Setting s : g.settings) if (!out.containsKey(s)) out.put(s, g.title);
        }
        return out;
    }

    // endregion

    // region What stopped working

    @Override
    public List<Diagnostics.Stopped> stopped() {
        return stoppedNow();
    }

    @Override
    public String[] crashNote(Activity activity) {
        List<Health.Failure> crashes = Crashes.recent();
        if (crashes.isEmpty()) return null;
        boolean clock24 = android.text.format.DateFormat.is24HourFormat(activity);
        String when = StoppedNote.when(crashes.get(0).time, System.currentTimeMillis(), clock24);
        return new String[]{crashes.size() == 1 ? Tr.t("Crash attached") : Tr.f("%s crashes attached", crashes.size()),
                Tr.f(crashes.size() > 1
                        ? "Instagram closed %s (the latest). Where it crashed goes with this report, under What stopped "
                        + "working. Switch that off below to leave it out."
                        : "Instagram closed %s. Where it crashed goes with this report, under What stopped working. "
                        + "Switch that off below to leave it out.", when)};
    }

    /** What stopped working in this session and the last, as a report carries it. Never throws. */
    static List<Diagnostics.Stopped> stoppedNow() {
        List<Diagnostics.Stopped> out = new ArrayList<>();
        try {
            for (Health.Failure f : Health.snapshot()) out.add(stopped(f));
            // And Instagram's crashes of the last day: the reason a report is sent, often.
            for (Health.Failure f : Crashes.recent()) out.add(stopped(f));
        } catch (Throwable ignored) {
            // What was read so far.
        }
        return out;
    }

    static Diagnostics.Stopped stopped(Health.Failure f) {
        String safe = Diagnostics.safeMessage(f.message);
        // A crash keeps the frames where it happened, Instagram's too: they're what says why.
        List<String> frames = Crashes.isCrash(f) ? crashFrames(f.frames) : topFrames(f.frames);
        // A crash's context is our own words (the glass parts drawing then): safe to send as it is.
        String context = Crashes.isCrash(f) && f.context != null ? "; " + f.context : "";
        return new Diagnostics.Stopped(f.feature, f.patch, f.typeLine() + (safe != null ? ": " + safe : "") + context, frames,
                f.lastSession);
    }

    /** A crash's frames as kept (see Crashes#keep), without the gaps, at most {@link #CRASH_FRAMES}. */
    static List<String> crashFrames(List<String> frames) {
        List<String> out = new ArrayList<>();
        for (int i = 0; frames != null && i < frames.size() && out.size() < CRASH_FRAMES; i++) {
            String frame = frames.get(i);
            if (frame != null && !"...".equals(frame)) out.add(frame);
        }
        return out;
    }

    /** Where it was thrown, then our frames under it: the ones that say which of our code it was. */
    static List<String> topFrames(List<String> frames) {
        List<String> out = new ArrayList<>();
        for (int i = 0; frames != null && i < frames.size() && out.size() < REPORT_FRAMES + 1; i++) {
            String frame = frames.get(i);
            if (frame == null || "...".equals(frame)) continue;
            if (i == 0 || frame.startsWith(Health.OURS)) out.add(frame);
        }
        return out;
    }

    // endregion

    // region Other patch sets

    @Override
    public List<Diagnostics.OtherSet> otherSets(Context context) {
        return findOtherSets(context);
    }

    @Override
    public String noOtherSets() {
        return "Like Piko or HushGram. Nothing about other patches is sent.";
    }

    /** Patch sets other than ours found in this Instagram; empty when none. Never throws. */
    static List<Diagnostics.OtherSet> findOtherSets(Context c) {
        List<Diagnostics.OtherSet> sets = new ArrayList<>();
        try {
            // As Compatibility tells: the status class alone is in other Morphe sets too.
            if (Compatibility.Source.PIKO.installed()) sets.add(new Diagnostics.OtherSet("Piko", piko(c)));
        } catch (Throwable ignored) {
            // Not listed.
        }
        try {
            if (Compatibility.hushGramInstalled()) sets.add(new Diagnostics.OtherSet("HushGram", hushGram()));
        } catch (Throwable ignored) {
            // Not listed.
        }
        return sets;
    }

    /**
     * Piko's changed settings. It stores a setting once it's been changed, so what's stored is
     * what was touched; a switch stored off is taken as back at its default, since its switches
     * start off.
     */
    private static List<String[]> piko(Context c) {
        List<String[]> rows = new ArrayList<>();
        Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        SharedPreferences prefs = app.getSharedPreferences(PIKO_PREFS, Context.MODE_PRIVATE);
        Map<String, ?> all = prefs.getAll();
        for (String key : Diagnostics.sorted(all.keySet())) {
            Object value = all.get(key);
            if (Boolean.FALSE.equals(value)) continue;
            String worded = "navigation_tabs".equals(key) ? pikoTabs(value) : Diagnostics.word(key, value);
            if (worded == null) continue;
            rows.add(new String[]{Diagnostics.title(key, ""), worded, Compatibility.clashOn(key) ? "clash" : ""});
        }
        return rows;
    }

    /** "v2|home:1,reels:0,search:1|home" to "Home, Search": the tabs that show, in order. */
    private static String pikoTabs(Object value) {
        if (!(value instanceof String)) return null;
        String[] parts = ((String) value).split("\\|");
        String list = parts.length >= 2 ? parts[1] : parts[0];
        List<String> shown = new ArrayList<>();
        for (String tab : list.split(",")) {
            String[] kv = tab.split(":");
            if (kv.length != 2 || !TOKEN.matcher(kv[0]).matches()) return null;
            if ("1".equals(kv[1])) shown.add(Diagnostics.readable(kv[0]));
        }
        String out = String.join(", ", shown);
        return shown.isEmpty() || out.length() > 120 ? null : out;
    }

    /** HushGram's changed settings, the known clashes named as its settings name them. */
    private static List<String[]> hushGram() {
        List<String[]> rows = new ArrayList<>();
        Map<String, ?> changed = Compatibility.hushGramChanged();
        Map<String, String[]> byTitle = new LinkedHashMap<>();
        for (String key : Diagnostics.sorted(changed.keySet())) {
            String worded = Diagnostics.word(key, changed.get(key));
            if (worded == null) continue;
            String named = Compatibility.clashTitle(key);
            String title = named != null ? named : Diagnostics.title(key, "hushgram_");
            byTitle.put(title, new String[]{title, worded, Compatibility.clashOn(key) ? "clash" : ""});
        }
        rows.addAll(byTitle.values());
        // Clashes first: they're what the person is asked about.
        Collections.sort(rows, (a, b) -> Boolean.compare("clash".equals(b[2]), "clash".equals(a[2])));
        return rows;
    }

    // endregion

    // region Themes

    @Override
    public Looks looks() {
        return LOOKS;
    }

    private static final Looks LOOKS = new Looks() {
        @Override
        public String canonical(String code) {
            return Builds.canonical(code);
        }

        @Override
        public String problem(String code) {
            return Builds.problem(code);
        }

        @Override
        public List<String[]> saved() {
            return Builds.saved();
        }

        @Override
        public String barCode() {
            return Builds.barCode();
        }

        @Override
        public Map<String, Integer> values(String code) {
            return Builds.values(code);
        }

        @Override
        public String roundness() {
            return Builds.ROUNDNESS;
        }

        @Override
        public List<String> starters() {
            return Builds.starterCodes();
        }

        @Override
        public boolean isSaved(String code) {
            return Builds.isSaved(code);
        }

        @Override
        public String save(String name, String code) {
            return Builds.save(name, code);
        }

        @Override
        public void tryInGarage(Activity activity, String name, String code) {
            Builds.tryInGarage(activity, name, code, null);
        }

        @Override
        public Stage stage(Activity activity, String code, int cornerPx, boolean live) {
            float wide = Builds.barWidthDp(activity);
            Builds.Stage stage = Builds.stage(activity, code, wide, cornerPx, live);
            return stage != null ? new OnStage(activity, stage, wide) : null;
        }

        @Override
        public String[] backdrops() {
            return new String[]{"Photos", "Colors", "White", "Black"};
        }
    };

    /** A build on the garage's own stage. */
    private static final class OnStage implements Stage {
        /** The post's header at the top of the stage, which small pictures leave out. */
        private static final float HEADER_DP = 58f;
        private final Builds.Stage stage;
        private final boolean dark;
        private final float topCut;

        OnStage(Activity activity, Builds.Stage stage, float wideDp) {
            this.stage = stage;
            dark = Fluid.Palette.of(activity).dark;
            topCut = HEADER_DP / wideDp;
        }

        @Override
        public View view() {
            return stage.view;
        }

        @Override
        public void poster(int index) {
            stage.poster(index);
        }

        /** Photos and Colors in the system's light or dark, as the stage starts. */
        @Override
        public void backdrop(int index) {
            stage.backdrop(index == 0 ? 0 : index == 1 ? 2 : 1, index < 2 ? dark : index == 3);
        }

        @Override
        public float barShape(RectF out) {
            return stage.barShape(out);
        }

        @Override
        public float topCut() {
            return topCut;
        }
    }

    // endregion
}
