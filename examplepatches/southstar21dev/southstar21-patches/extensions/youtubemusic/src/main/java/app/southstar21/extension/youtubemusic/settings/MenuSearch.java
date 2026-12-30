package app.southstar21.extension.youtubemusic.settings;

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

import app.southstar21.extension.shared.community.CommunityPatch;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SpringSwitch;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;

/** The menu's search over every setting, and its page of results. */
@SuppressWarnings("deprecation")
final class MenuSearch {
    private final SettingsMenu menu;
    private final Activity activity;
    private final float density;
    private final boolean dark;
    /** What's typed in search, kept so the page comes back with it after opening a result. */
    private String searchQuery = "";

    MenuSearch(SettingsMenu menu) {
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

    /**
     * A setting as search finds it: its patch (null for the menu's own) and its group. Or one of
     * the App card's actions, with no setting: search finds it by its name and shows where it is.
     */
    private static final class Hit {
        final PatchSettings patch;
        final String group;
        final Setting setting;
        final String key, title, summary, help, icon;

        Hit(PatchSettings patch, String group, Setting setting) {
            this.patch = patch;
            this.group = group;
            this.setting = setting;
            this.key = setting.key;
            this.title = setting.title;
            this.summary = setting.summary;
            this.help = setting.help;
            this.icon = PatchIcons.kindFor(setting);
        }

        /** An action on the App card. */
        Hit(String key, String title, String summary, String icon) {
            this.patch = null;
            this.group = "App";
            this.setting = null;
            this.key = key;
            this.title = title;
            this.summary = summary;
            this.help = null;
            this.icon = icon;
        }
    }

    static final String RESTART_KEY = "app_restart", RESET_ALL_KEY = "app_reset_all",
            ABOUT_KEY = "app_about", COMMUNITY_KEY = "app_community", BUG_KEY = "app_bug", SUGGEST_KEY = "app_suggest",
            REPORTS_KEY = "app_reports";
    static final String COMPAT_KEY = "app_compatibility";
    static final String RESTART_TITLE = "Restart YouTube Music", RESET_ALL_TITLE = "Reset all settings";

    /** How many of {@code hits} are settings, not actions. */
    static int settingCount(List<Hit> hits) {
        int n = 0;
        for (Hit hit : hits) if (hit.setting != null) n++;
        return n;
    }

    /** Every setting listed now, in menu order, each once; the menu's own and the App card's actions last. */
    static List<Hit> searchIndex() {
        List<Hit> hits = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (PatchSettings patch : Patches.included()) {
            if (patch.master != null && seen.add(patch.master.key)) hits.add(new Hit(patch, null, patch.master));
            for (SettingsGroup group : patch.groups()) {
                for (Setting s : group.settings) {
                    // One that shows with a choice of another is found either way, so the count
                    // stays the same whatever is chosen.
                    if ((s.isShown() || s.shownWith != null) && seen.add(s.key)) hits.add(new Hit(patch, group.title, s));
                }
            }
        }
        hits.add(new Hit(null, "App", Patches.MENU_BUTTON_SETTING));
        hits.add(new Hit(null, "Performance", Performance.LIGHTER_MENU));
        if (CommunityPatch.isIncluded()) {
            if (LiquidGlassNavBarPatch.isIncluded()) {
                hits.add(new Hit(COMMUNITY_KEY, MenuHome.COMMUNITY, MenuHome.THEMES, "people"));
            }
            hits.add(new Hit(BUG_KEY, MenuHome.BUG, MenuHome.BUG_LINE, "bug"));
            hits.add(new Hit(SUGGEST_KEY, MenuHome.SUGGEST, MenuHome.SUGGEST_LINE, "light"));
            hits.add(new Hit(REPORTS_KEY, Reports.TITLE, Reports.LINE, "message"));
        }
        hits.add(new Hit(ABOUT_KEY, AboutPage.TITLE, AboutPage.LINE, "info"));
        hits.add(new Hit(RESTART_KEY, RESTART_TITLE, "Puts changes that wait for a restart into effect.", "restart"));
        if (!Patches.included().isEmpty()) {
            hits.add(new Hit(RESET_ALL_KEY, RESET_ALL_TITLE, "Every patch back to its defaults.", "reset"));
        }
        return hits;
    }

    /** Search across every setting: by name, by what it does, or by words in its help. */
    View buildSearchPage() {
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
        glass.setImageDrawable(PatchIcons.line("search", p.sub, density, 20, 2.2f));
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
        x.setImageDrawable(PatchIcons.line("close", p.sub, density, 18, 2.2f));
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
        SettingsMenu.dipOnPress(clear, x, 0.85f);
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

        View page = menu.shell("Patches", false, null, list, box);
        if (searchQuery.isEmpty()) {
            field.postDelayed(() -> {
                field.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                        activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(field, 0);
            }, SettingsMenu.PUSH_MS);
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
        List<Hit> all = searchIndex();
        if (q.isEmpty()) {
            int patches = Patches.included().size();
            results.addView(menu.home.homeFootnote(Tr.f("Search %1$s of your %2$s by their name, what they do, or words in their help.",
                    Tr.n(settingCount(all), "the 1 setting", "the %s settings"), Tr.n(patches, "1 patch", "%s patches"))));
            return;
        }
        // Name matches first, then what it does, then its help, then its patch's name (or its
        // name in Morphe Manager).
        List<Hit> found = new ArrayList<>();
        for (int pass = 0; pass < 4; pass++) {
            for (Hit hit : all) {
                if (found.contains(hit)) continue;
                String text = pass == 0 ? hit.title : pass == 1 ? hit.summary
                        : pass == 2 ? hit.help : hit.patch == null ? null
                        : hit.patch.managerName == null ? hit.patch.title : hit.patch.title + "\n" + hit.patch.managerName;
                if (has(text, q)) found.add(hit);
            }
        }
        if (found.isEmpty()) {
            results.addView(menu.home.homeFootnote(Tr.f("No setting matches “%s”.", query.trim())));
            return;
        }
        Map<String, List<Hit>> byPatch = new LinkedHashMap<>();
        for (Hit hit : found) {
            String name = hit.patch != null ? hit.patch.title : "App";
            List<Hit> list = byPatch.get(name);
            if (list == null) byPatch.put(name, list = new ArrayList<>());
            list.add(hit);
        }
        boolean anySwitch = false;
        for (Map.Entry<String, List<Hit>> entry : byPatch.entrySet()) {
            results.addView(menu.home.homeHeading(entry.getKey()));
            LinearLayout card = menu.home.homeCard();
            List<Hit> hits = entry.getValue();
            for (int i = 0; i < hits.size(); i++) {
                if (i > 0) card.addView(menu.home.homeDivider(false));
                card.addView(resultRow(hits.get(i), q));
                anySwitch |= flipsHere(hits.get(i));
            }
            results.addView(card);
        }
        results.addView(menu.home.homeFootnote(Tr.n(found.size(), "1 setting matches", "%s settings match") + ". "
                + Tr.t(anySwitch ? "A switch flips right here; tap a row to open where it lives." : "Tap one to open where it lives.")));
    }

    /** Whether a result's switch can flip right in the list: a plain switch that can be used now. */
    private static boolean flipsHere(Hit hit) {
        return hit.setting instanceof BooleanSetting && hit.setting.isUsable();
    }

    /**
     * A result: the setting's line icon, its name, where it lives (in the accent) and what it does.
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
        icon.setImageDrawable(PatchIcons.line(hit.icon, p.icon, density, 22));
        row.addView(icon, new LinearLayout.LayoutParams(dp(22), dp(22)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        String shownTitle = Tr.t(hit.title);
        TextView title = Fluid.text(activity, shownTitle, 17, p.text, Fluid.REGULAR);
        title.setText(highlight(shownTitle, q));
        if (s != null && s.badge != null) {
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.setMarginStart(dp(8));
            titleRow.addView(Fluid.badge(activity, p, s.badge), badgeLp);
            labels.addView(titleRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            labels.addView(title);
        }
        // The group, unless the title already says it ("Fade" over "Fade in" adds nothing): then the patch.
        boolean groupAdds = hit.group != null && !hit.title.toLowerCase(java.util.Locale.ROOT)
                .contains(hit.group.toLowerCase(java.util.Locale.ROOT));
        String where = Tr.t(groupAdds ? hit.group : hit.patch != null ? hit.patch.title : "App");
        TextView path = Fluid.text(activity, where, 12, p.accentInk, Fluid.BOLD);
        path.setText(highlight(where, q));
        path.setSingleLine(true);
        path.setEllipsize(TextUtils.TruncateAt.END);
        path.setPadding(0, dp(4), 0, 0);
        labels.addView(path);
        String summary = hit.summary == null ? "" : Tr.t(hit.summary);
        String about;
        if (!has(hit.title, q) && !has(hit.summary, q) && has(hit.help, q)) {
            about = Tr.f("In its help: %s", snippet(Tr.t(hit.help), q));
        } else {
            about = summary;
        }
        if (s != null && s.shownWhen != null && !s.shownWhen.get()) {
            about += (about.isEmpty() ? "" : " ") + Tr.f("Shows when %s is on.", Tr.t(s.shownWhen.title));
        } else if (s != null && s.shownWith != null && !s.isShown()) {
            about += (about.isEmpty() ? "" : " ") + Tr.f("Shows when %s.", Tr.t(s.shownWithWords));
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
                setting.set(checked, activity);
                menu.restart.trackChange(setting, !checked, checked);
                menu.refreshDots(setting);
            });
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            String value = s != null ? s.valueText() : null;
            if (value != null) {
                TextView v = Fluid.text(activity, value, 14, p.sub, Typeface.DEFAULT);
                v.setSingleLine(true);
                row.addView(v);
            }
            row.addView(menu.chevron());
        }
        row.setBackground(menu.ripple());
        SettingsMenu.dipOnPress(row, icon, SettingsMenu.PRESS_ICON);
        row.setOnClickListener(v -> {
            if (menu.animating) return;
            hideKeyboard(v);
            if (hit.patch == null) {
                // The menu's own and the App card's actions: on the first page, under search. Shown
                // once search has slid away, on the page then on top.
                menu.pop(home -> revealRow(home, hit.key));
                return;
            }
            // Hidden until another setting's choice: that setting, where it's chosen.
            menu.pendingReveal = s != null && s.shownWith != null && !s.isShown() ? s.shownWith.key : hit.key;
            menu.home.openPatch(hit.patch);
        });
        return row;
    }

    /** {@code text} with each place {@code q} appears in it tinted. */
    /**
     * Whether {@code text} (English, as the code has it) has {@code q} in it, in the menu's language or in
     * English, each lowercased by its own language's rules.
     */
    private static boolean has(String text, String q) {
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
        return (start > 0 ? "…" : "") + text.substring(start, end) + (end < text.length() ? "…" : "");
    }

    /** Scrolls {@code page} to the row of the setting {@code key} and makes it glow twice, so it's easy to find. */
    void revealRow(View page, String key) {
        if (!(page instanceof ViewGroup)) return;
        View row = page.findViewWithTag("setting:" + key);
        if (row == null || !row.isShown()) return;
        ScrollView scroll = SettingsMenu.findScroll((ViewGroup) page);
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
