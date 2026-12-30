package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SpringSwitch;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's search over every setting, and its page of results. */
@SuppressWarnings("deprecation")
final class MenuSearch {
    private final PatchesMenu menu;
    private final Activity activity;
    private final float density;
    private final boolean dark;
    /** What's typed in search, kept so the page comes back with it after opening a result. */
    private String searchQuery = "";

    MenuSearch(PatchesMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
        this.density = menu.density;
        this.dark = menu.dark;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    static final String STYLE_KEY = "menu_style", LANGUAGE_KEY = "menu_language", RESTART_KEY = "menu_restart",
            RESET_KEY = "menu_reset", COMMUNITY_KEY = "menu_community", BUG_KEY = "menu_bug", SUGGEST_KEY = "menu_suggest", REPORTS_KEY = "menu_reports";

    /** Something search finds: a setting, or a row that does or opens something. */
    static final class Hit {
        final String key, title, summary, help, icon, where;
        /** Null for a row. */
        final Setting setting;
        final Runnable open;

        Hit(Setting setting, String where, Runnable open) {
            this.key = setting.key;
            this.title = setting.title;
            this.summary = setting.summary;
            this.help = setting.help;
            this.icon = MenuIcons.of(setting);
            this.where = where;
            this.setting = setting;
            this.open = open;
        }

        Hit(String key, String icon, String title, String summary, String where, Runnable open) {
            this.key = key;
            this.icon = icon;
            this.title = title;
            this.summary = summary;
            this.help = null;
            this.where = where;
            this.setting = null;
            this.open = open;
        }
    }

    /** How many settings search goes through. */
    int settingCount() {
        int n = 0;
        for (Hit hit : index()) if (hit.setting != null) n++;
        return n;
    }

    /** Everything the menu has, each once, in its order. */
    private List<Hit> index() {
        List<Hit> hits = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        String own = "Menu";
        hits.add(new Hit(STYLE_KEY, "tabs", MenuHome.STYLE, "Solid, Liquid Glass or Material 3 Expressive.", MenuPages.BAR,
                () -> home(STYLE_KEY)));
        // The style is the row above; what it's stored as isn't a setting to anyone.
        seen.add(BarSettings.SOLID.key);
        seen.add(BarSettings.EXPRESSIVE.key);
        List<Setting> onPage = new ArrayList<>(BarSettings.behavior());
        onPage.add(0, BarSettings.ON);
        for (Setting s : onPage) {
            if (menu.app.shows(s) && seen.add(s.key)) hits.add(new Hit(s, MenuPages.BAR, () -> page(menu.pageBuilders::bar, s)));
        }
        for (Setting s : BarSettings.all()) {
            if (!Garages.offers(menu.app, s) || !seen.add(s.key)) continue;
            hits.add(new Hit(s, Garages.name(Garages.of(s)), () -> Garages.openAt(activity, s, menu.home::afterGarage)));
        }
        for (MenuRow row : menu.app.rows()) {
            if (row.setting != null && !menu.app.shows(row.setting) || !seen.add(row.key())) continue;
            String where = row.heading.isEmpty() ? own : row.heading;
            hits.add(row.setting != null ? new Hit(row.setting, where, () -> home(row.key()))
                    : new Hit(row.key(), row.icon, row.title, row.line, where, () -> row.opens.accept(activity)));
        }
        List<Overlap> overlaps = menu.app.overlaps(activity);
        if (overlaps != null) {
            hits.add(new Hit("menu_compatibility", "shield", MenuPages.COMPATIBILITY, "What other patches do that these do too.",
                    own, () -> menu.push(menu.pageBuilders::compatibility, true)));
        }
        Reports reports = menu.reports();
        if (reports != null) {
            hits.add(new Hit(COMMUNITY_KEY, "people", MenuHome.COMMUNITY, MenuHome.THEMES, MenuHome.COMMUNITY,
                    menu.community()::open));
            hits.add(new Hit(BUG_KEY, "bug", MenuHome.BUG, "No account needed. You can follow it here once it's on GitHub.",
                    MenuHome.COMMUNITY, () -> reports.reportBug(null)));
            hits.add(new Hit(SUGGEST_KEY, "light", MenuHome.SUGGEST, "Something these patches should do.", MenuHome.COMMUNITY,
                    reports::suggest));
            hits.add(new Hit(REPORTS_KEY, "list", Reports.TITLE, Reports.LINE, MenuHome.COMMUNITY, reports::open));
        }
        hits.add(new Hit(LANGUAGE_KEY, "globe", MenuHome.LANGUAGE, "The language of this menu.", own, () -> home(LANGUAGE_KEY)));
        hits.add(new Hit("menu_about", "info", MenuPages.ABOUT, "Versions, source code, bug reports", own,
                () -> menu.push(menu.pageBuilders::about, true)));
        hits.add(new Hit(RESTART_KEY, "restart", menu.home.restartTitle(), "Puts changes that wait for a restart into effect.",
                own, () -> home(RESTART_KEY)));
        hits.add(new Hit(RESET_KEY, "reset", MenuHome.RESET_ALL, "Everything back to its defaults.", own, () -> home(RESET_KEY)));
        return hits;
    }

    /** Back to the first page, where the row {@code key} is, once search has slid away. */
    private void home(String key) {
        menu.pop(home -> revealRow(home, key));
    }

    /** To the page with {@code setting} on it, or with the switch that shows it while it's hidden. */
    private void page(PatchesMenu.Page page, Setting setting) {
        menu.pendingReveal = Values.shown(setting) ? setting.key : setting.shownWhen.key;
        menu.push(page, true);
    }

    /**
     * What of {@code all} matches {@code query}: by name first, then by what it does, then by its help, then
     * by where it is.
     */
    static List<Hit> find(List<Hit> all, String query) {
        List<Hit> found = new ArrayList<>();
        for (int pass = 0; pass < 4; pass++) {
            for (Hit hit : all) {
                String text = pass == 0 ? hit.title : pass == 1 ? hit.summary : pass == 2 ? hit.help : hit.where;
                if (!found.contains(hit) && has(text, query)) found.add(hit);
            }
        }
        return found;
    }

    /** Search across every setting: by name, by what it does, or by words in its help. */
    View build() {
        menu.pageBuilders.newPage();
        Fluid.Palette p = pal();
        LinearLayout list = menu.pageList();

        // The field sits in the glass band, next to the back button, ringed in the accent.
        LinearLayout box = new LinearLayout(activity);
        box.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.track);
        shape.setCornerRadius(dp(24));
        shape.setStroke(Math.max(1, Dims.dp(density, 1.5f)), p.accent);
        box.setBackground(shape);
        box.setPaddingRelative(dp(16), 0, dp(6), 0);
        ImageView glass = new ImageView(activity);
        glass.setImageDrawable(MenuIcons.line("search", p.sub, density, 20, 2.2f));
        box.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        EditText field = new EditText(activity);
        field.setBackground(null);
        field.setSingleLine(true);
        field.setHint(Tr.t("Search settings"));
        field.setHintTextColor(p.sub);
        field.setTextColor(p.text);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setPaddingRelative(dp(10), 0, dp(4), 0);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable caret = new GradientDrawable();
            caret.setColor(p.accent);
            caret.setSize(Math.max(2, dp(2)), dp(22));
            field.setTextCursorDrawable(caret);
        }
        field.setHighlightColor((p.accent & 0x00FFFFFF) | 0x4D000000);
        field.setText(searchQuery);
        field.setSelection(field.getText().length());
        box.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        FrameLayout clear = new FrameLayout(activity);
        ImageView x = new ImageView(activity);
        x.setImageDrawable(MenuIcons.line("close", p.sub, density, 18, 2.2f));
        clear.addView(x, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
        clear.setContentDescription(Tr.t("Clear search"));
        // Cleared, the field is ready for the next words: focused, the keyboard up.
        clear.setOnClickListener(v -> {
            field.setText("");
            field.requestFocus();
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, 0);
        });
        PatchesMenu.dipOnPress(clear, x, 0.85f);
        box.addView(clear, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        list.addView(results);
        renderResults(results, searchQuery);
        clear.setVisibility(searchQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                searchQuery = s.toString();
                clear.setVisibility(searchQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
                renderResults(results, searchQuery);
            }
        });
        field.setOnEditorActionListener((v, actionId, event) -> {
            hideKeyboard(field);
            return true;
        });

        View page = menu.shell(null, false, null, list, box);
        if (searchQuery.isEmpty()) {
            field.postDelayed(() -> {
                field.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                        activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(field, 0);
            }, PatchesMenu.PUSH_MS);
        }
        return page;
    }

    void hideKeyboard(View view) {
        if (view == null) return;
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void renderResults(LinearLayout results, String query) {
        results.removeAllViews();
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        List<Hit> all = index();
        if (q.isEmpty()) {
            results.addView(menu.footnote("Find a setting by its name, what it does, or words in its help."));
            return;
        }
        List<Hit> found = find(all, q);
        if (found.isEmpty()) {
            results.addView(menu.footnote(Tr.f("No setting matches \u201c%s\u201d.", query.trim())));
            return;
        }
        Map<String, List<Hit>> byPlace = new LinkedHashMap<>();
        for (Hit hit : found) {
            List<Hit> there = byPlace.get(hit.where);
            if (there == null) byPlace.put(hit.where, there = new ArrayList<>());
            there.add(hit);
        }
        boolean anySwitch = false;
        for (Map.Entry<String, List<Hit>> entry : byPlace.entrySet()) {
            results.addView(menu.sectionHeader(entry.getKey()));
            LinearLayout card = menu.cardView();
            List<Hit> hits = entry.getValue();
            for (int i = 0; i < hits.size(); i++) {
                if (i > 0) card.addView(menu.home.divider());
                card.addView(resultRow(hits.get(i), q));
                anySwitch |= flipsHere(hits.get(i));
            }
            results.addView(card);
        }
        results.addView(menu.footnote(Tr.n(found.size(), "1 setting matches", "%s settings match") + ". "
                + Tr.t(anySwitch ? "A switch flips right here; tap a row to open where it lives." : "Tap one to open where it lives.")));
    }

    /** Whether a result's switch can flip right in the list: a plain switch that can be used now. */
    private static boolean flipsHere(Hit hit) {
        return hit.setting instanceof BooleanSetting && Values.shown(hit.setting) && Values.applies(hit.setting);
    }

    /**
     * A result: the setting's line icon, its name and what it does.
     * A switch flips right here; anything else shows its value and opens where it lives.
     */
    private View resultRow(Hit hit, String q) {
        Fluid.Palette p = pal();
        Setting s = hit.setting;
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(66));
        row.setPaddingRelative(dp(20), dp(10), dp(18), dp(10));
        row.setTag("result:" + hit.key);

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(MenuIcons.line(hit.icon, p.icon, density, 22));
        row.addView(icon, new LinearLayout.LayoutParams(dp(22), dp(22)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        String shownTitle = Tr.t(hit.title);
        TextView title = Fluid.text(activity, shownTitle, 17, p.text, Fluid.REGULAR);
        title.setText(highlight(shownTitle, q));
        labels.addView(title);
        String summary = hit.summary == null ? "" : Tr.t(hit.summary);
        String about;
        if (!has(hit.title, q) && !has(hit.summary, q) && has(hit.help, q)) {
            about = Tr.f("In its help: %s", snippet(Tr.t(hit.help), q));
        } else {
            about = summary;
        }
        if (s != null && s.shownWhen != null && !s.shownWhen.get()) {
            about += (about.isEmpty() ? "" : " ") + Tr.f("Shows when %s is on.", Tr.t(s.shownWhen.title));
        }
        if (!about.isEmpty()) {
            TextView sub = Fluid.text(activity, about, 13, p.sub, Typeface.DEFAULT);
            sub.setText(highlight(about, q));
            sub.setLineSpacing(0f, 1.12f);
            sub.setMaxLines(3);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setPadding(0, dp(3), 0, 0);
            labels.addView(sub);
        }
        String warning = s != null ? menu.app.warning(activity, s) : null;
        if (warning != null) {
            TextView line = Fluid.text(activity, warning, 13, p.text, Fluid.MEDIUM);
            line.setPadding(0, dp(3), 0, 0);
            labels.addView(line);
        }
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsLp.setMarginStart(dp(14));
        labelsLp.setMarginEnd(dp(10));
        row.addView(labels, labelsLp);

        if (flipsHere(hit)) {
            BooleanSetting setting = (BooleanSetting) s;
            SpringSwitch toggle = new SpringSwitch(activity, dark, p.accent);
            toggle.setChecked(setting.get(), false);
            toggle.setContentDescription(Tr.t(s.title));
            toggle.setListener(checked -> {
                setting.set(checked);
                menu.restart.trackChange(setting, !checked, checked);
            });
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            String value = s != null ? Values.text(s) : null;
            if (value != null) {
                TextView v = Fluid.text(activity, value, 14, p.sub, Typeface.DEFAULT);
                v.setSingleLine(true);
                row.addView(v);
            }
        }
        row.setBackground(menu.ripple());
        PatchesMenu.dipOnPress(row, icon, PatchesMenu.PRESS_ICON);
        row.setOnClickListener(v -> {
            if (menu.animating) return;
            hideKeyboard(v);
            hit.open.run();
        });
        return row;
    }

    /**
     * Whether {@code text} (English, as the code has it) has {@code q} in it, in the menu's language or in
     * English, each lowercased by its own language's rules.
     */
    static boolean has(String text, String q) {
        if (text == null) return false;
        java.util.Locale l = Tr.locale();
        return Tr.t(text).toLowerCase(l).contains(q.toLowerCase(l))
                || text.toLowerCase(java.util.Locale.ROOT).contains(q.toLowerCase(java.util.Locale.ROOT));
    }

    /** {@code text} (already in the menu's language) with each place {@code q} appears in it tinted. */
    private CharSequence highlight(String text, String q) {
        android.text.SpannableString span = new android.text.SpannableString(text);
        java.util.Locale l = Tr.locale();
        String lower = text.toLowerCase(l);
        q = q.toLowerCase(l);
        if (lower.length() != text.length()) return span;
        for (int at = lower.indexOf(q); at >= 0 && !q.isEmpty(); at = lower.indexOf(q, at + q.length())) {
            span.setSpan(new android.text.style.BackgroundColorSpan((pal().accent & 0x00FFFFFF) | 0x66000000),
                    at, at + q.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new android.text.style.ForegroundColorSpan(pal().text), at, at + q.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return span;
    }

    /** A few words of {@code text} around where {@code q} appears. */
    private static String snippet(String text, String q) {
        int at = text.toLowerCase(Tr.locale()).indexOf(q.toLowerCase(Tr.locale()));
        if (at < 0) return text;
        int start = Math.max(0, text.lastIndexOf(' ', Math.max(0, at - 24)) + 1);
        int end = Math.min(text.length(), at + q.length() + 40);
        int space = text.indexOf(' ', end);
        if (space > 0 && space < end + 12) end = space;
        return (start > 0 ? "\u2026" : "") + text.substring(start, end) + (end < text.length() ? "\u2026" : "");
    }

    /** Scrolls {@code page} to the row of the setting {@code key} and makes it glow twice, so it's easy to find. */
    void revealRow(View page, String key) {
        if (!(page instanceof ViewGroup)) return;
        View row = page.findViewWithTag("setting:" + key);
        if (row == null || !row.isShown()) return;
        ScrollView scroll = PatchesMenu.findScroll((ViewGroup) page);
        if (scroll == null) return;
        int top = row.getTop();
        for (View p = (View) row.getParent(); p != null && p != scroll; p = (View) p.getParent()) top += p.getTop();
        // Clear of the glass band the page scrolls under.
        scroll.smoothScrollTo(0, Math.max(0, top - scroll.getPaddingTop() - dp(96)));
        ColorDrawable glow = new ColorDrawable((pal().accent & 0x00FFFFFF) | 0x40000000);
        glow.setAlpha(0);
        View lit = row;
        lit.setForeground(glow);
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setStartDelay(250);
        animator.setDuration(1500);
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            glow.setAlpha(Math.round(255 * Math.abs((float) Math.sin(f * Math.PI * 2))));
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                lit.setForeground(null);
            }
        });
        animator.start();
    }
}
