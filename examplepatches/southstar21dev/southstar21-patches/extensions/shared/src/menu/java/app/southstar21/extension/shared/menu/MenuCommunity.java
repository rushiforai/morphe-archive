package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.ChoiceSetting;
import app.southstar21.extension.shared.bar.CommunityLooks;
import app.southstar21.extension.shared.bar.IntSetting;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.community.CommunityIcons;
import app.southstar21.extension.shared.community.Diagnostics;
import app.southstar21.extension.shared.community.Host;
import app.southstar21.extension.shared.community.Pages;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/** What Community is told about an app with the shared menu. */
public class MenuCommunity extends CommunityApp {
    private final MenuApp app;
    private final String id;
    private String others;
    private Function<Context, List<String[]>> find;

    /** {@code id} is what the server calls the app. */
    public MenuCommunity(MenuApp app, String id) {
        this.app = app;
        this.id = id;
    }

    /**
     * The other patch set people use in this app: its name, and its changed settings as {title, value,
     * "clash" or ""}, or null when it isn't in the app.
     */
    public MenuCommunity looksFor(String name, Function<Context, List<String[]>> changed) {
        others = name;
        find = changed;
        return this;
    }

    @Override
    public final List<Diagnostics.OtherSet> otherSets(Context context) {
        List<Diagnostics.OtherSet> sets = new ArrayList<>();
        List<String[]> changed = find == null ? null : find.apply(context);
        if (changed != null) sets.add(new Diagnostics.OtherSet(others, changed));
        return sets;
    }

    @Override
    public final String noOtherSets() {
        return others == null ? super.noOtherSets() : Tr.f("Like %s. Nothing about other patches is sent.", others);
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final String name() {
        return app.name();
    }

    @Override
    public final String patchesVersion() {
        return app.version;
    }

    @Override
    public final Context context() {
        return BarKit.application();
    }

    @Override
    public final SharedPreferences state() {
        return BarKit.bookkeeping();
    }

    @Override
    public final Fluid.Palette palette(Activity activity) {
        return new Fluid.Palette(app.bar.dark(activity));
    }

    /** The bar is the one patch with settings here. */
    @Override
    public final List<Subject> subjects() {
        return Collections.singletonList(new Subject(MenuPages.BAR, BarSettings.ON.get()) {
            @Override
            public Drawable tile(float density, float sizeDp) {
                return CommunityIcons.tile(Icons.Glyph.GLASS, SystemColors.INDIGO, density, sizeDp);
            }

            @Override
            public List<String[]> settings() {
                return MenuCommunity.this.settings();
            }
        });
    }

    /** The style, then every setting this build shows, those of the garages only for the style that is on. */
    private List<String[]> settings() {
        List<Setting> all = new ArrayList<>();
        all.add(BarSettings.ON);
        all.addAll(BarSettings.behavior());
        List<Setting> onPage = new ArrayList<>(all);
        all.addAll(BarSettings.all());
        for (MenuRow row : app.rows()) {
            if (row.setting != null) {
                all.add(row.setting);
                onPage.add(row.setting);
            }
        }
        int style = BarMenu.style();
        List<Setting> shown = new ArrayList<>();
        for (Setting s : Values.once(all)) {
            // Said by the style.
            if (s == BarSettings.SOLID || s == BarSettings.EXPRESSIVE) continue;
            if (!app.shows(s) || !Values.shown(s)) continue;
            if (!onPage.contains(s) && (!Garages.offers(app, s) || Garages.of(s) != style)) continue;
            shown.add(s);
        }
        List<String[]> rows = rows(shown);
        rows.add(0, new String[]{MenuHome.STYLE, BarMenu.STYLES[style]});
        return rows;
    }

    /** {title, value} of each, in English. Two with one name say which switch they hang off. */
    static List<String[]> rows(List<Setting> settings) {
        Map<String, Integer> names = new HashMap<>();
        for (Setting s : settings) names.put(s.title, names.containsKey(s.title) ? 2 : 1);
        List<String[]> rows = new ArrayList<>();
        for (Setting s : settings) {
            String value = value(s);
            if (value == null) continue;
            String title = names.get(s.title) > 1 && s.shownWhen != null ? s.title + " (" + s.shownWhen.title + ")" : s.title;
            rows.add(new String[]{title, value});
        }
        return rows;
    }

    /** What it is set to, in the menu's own English: it goes to GitHub. */
    private static String value(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? "On" : "Off";
        if (s instanceof IntSetting) {
            IntSetting number = (IntSetting) s;
            if (number.unit == null || number.unit.isEmpty()) return String.valueOf(number.get());
            return number.get() + ("%".equals(number.unit) ? "" : " ") + number.unit;
        }
        if (s instanceof ChoiceSetting) {
            ChoiceSetting choice = (ChoiceSetting) s;
            int i = choice.get();
            return choice.isCustom(i) ? String.format("#%06X", choice.getCustomColor() & 0xFFFFFF) : choice.labels[i];
        }
        return null;
    }

    @Override
    public final Looks looks() {
        return LOOKS;
    }

    private static final Looks LOOKS = new CommunityLooks();

    /** Community in {@code menu}'s pages. */
    static Pages pages(PatchesMenu menu) {
        return new Pages(menu.activity, new Host() {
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
