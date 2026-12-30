package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.community.Diagnostics;
import app.southstar21.extension.shared.community.Host;
import app.southstar21.extension.shared.community.Pages;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.BuildConfig;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.compat.Compatibility;
import app.southstar21.extension.youtubemusic.liquidglass.GlassGarage;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;

/** What Community is told about YouTube Music: its patches with their settings, and Morphe Patches' changed ones. */
final class MusicCommunity extends CommunityApp {
    private static final String MORPHE = "Morphe Patches"; // i18n: skip

    @Override
    public String id() {
        return "youtubemusic"; // i18n: skip
    }

    @Override
    public String name() {
        return "YouTube Music"; // i18n: skip
    }

    @Override
    public String patchesVersion() {
        return BuildConfig.PATCHES_VERSION;
    }

    @Override
    public Context context() {
        return Settings.context();
    }

    @Override
    public SharedPreferences state() {
        return Settings.preferences();
    }

    @Override
    public String logTag() {
        return YouTubeMusicHooks.TAG;
    }

    /** Always dark, like YouTube Music. */
    @Override
    public Fluid.Palette palette(Activity activity) {
        return new Fluid.Palette(true);
    }

    /** The menu keeps its pages clear of the navigation bar itself. */
    @Override
    public boolean underNavigationBar() {
        return false;
    }

    @Override
    public List<Subject> subjects() {
        List<Subject> subjects = new ArrayList<>();
        for (PatchSettings patch : Patches.included()) {
            subjects.add(new Subject(patch.title, patch.isOn()) {
                @Override
                public Drawable tile(float density, float sizeDp) {
                    return PatchIcons.tile(patch.glyph, patch.color, density, sizeDp);
                }

                @Override
                public List<String[]> settings() {
                    return rows(patch.settings());
                }
            });
        }
        return subjects;
    }

    /**
     * {title, value} in English of each that shows. Without the lists you order or pick yourself, and without
     * the shelves of your Home: their names come from YouTube Music and say what you listen to.
     */
    static List<String[]> rows(List<Setting> settings) {
        List<Setting> shown = new ArrayList<>();
        Map<String, Integer> names = new HashMap<>();
        for (Setting s : settings) {
            if (!s.isShown() || value(s) == null) continue;
            shown.add(s);
            names.put(s.title, names.containsKey(s.title) ? 2 : 1);
        }
        List<String[]> rows = new ArrayList<>();
        for (Setting s : shown) {
            // Two with one name say which switch they hang off, or where they are.
            String where = names.get(s.title) < 2 ? null : s.shownWhen != null ? s.shownWhen.title : s.summary;
            rows.add(new String[]{where == null ? s.title : s.title + " (" + where + ")", value(s)});
        }
        return rows;
    }

    private static String value(Setting s) {
        if (s.key == null || s.key.startsWith(Patches.SHELF_KEY)) return null;
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? "On" : "Off";
        if (s instanceof IntSetting) return ((IntSetting) s).valueText();
        if (s instanceof ChoiceSetting) return ((ChoiceSetting) s).labels[((ChoiceSetting) s).get()];
        return null;
    }

    @Override
    public List<Diagnostics.OtherSet> otherSets(Context context) {
        List<Diagnostics.OtherSet> sets = new ArrayList<>();
        List<String[]> changed = Compatibility.changed();
        if (changed != null) sets.add(new Diagnostics.OtherSet(MORPHE, changed));
        return sets;
    }

    @Override
    public String noOtherSets() {
        return Tr.f("Like %s. Nothing about other patches is sent.", MORPHE);
    }

    /** The themes are for the glass bar, which can be left out of a build. */
    @Override
    public Looks looks() {
        return LiquidGlassNavBarPatch.isIncluded() ? LOOKS : null;
    }

    private static final Looks LOOKS = GlassGarage.looksToShare();

    /** Community in {@code menu}'s pages. */
    static Pages pages(SettingsMenu menu) {
        return new Pages(menu.activity(), new Host() {
            @Override
            public void push(PageBuilder page) {
                menu.push(page::build, true);
            }

            @Override
            public void back() {
                if (!menu.pop()) menu.close();
            }

            @Override
            public void refresh() {
                // An answer can come while a page still slides in: it's drawn once that has settled.
                if (menu.animating && !menu.closing) menu.pages.postDelayed(this::refresh, 60);
                else if (!menu.closing) menu.replaceTop();
            }

            @Override
            public View frame(String backLabel, String title, LinearLayout content) {
                return menu.page(backLabel, title, content);
            }

            @Override
            public LinearLayout list() {
                return menu.pageList();
            }
        }, Reports.TITLE, Reports.LINE);
    }
}
