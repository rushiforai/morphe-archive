package app.southstar21.extension.instagram.menu;

import static app.southstar21.extension.instagram.menu.SettingsMenu.dipOnPress;
import static app.southstar21.extension.instagram.menu.SettingsMenu.PUSH_MS;
import static app.southstar21.extension.instagram.menu.SettingsMenu.format;
import static app.southstar21.extension.instagram.menu.MenuRows.choiceLabel;
import static app.southstar21.extension.instagram.menu.SettingsMenu.findScroll;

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
import app.southstar21.extension.instagram.PatchRegistry;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.menu.MenuSearch;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's search: the index of every patch, setting and studio part, the search page and its results. */
final class MenuSearch {
    private final SettingsMenu menu;

    MenuSearch(SettingsMenu menu) {
        this.menu = menu;
    }

    /** A setting as search finds it: its patch, the customization page it's on (or null) and its group. */
    private static final class Hit {
        final PatchSettings patch;
        final PatchSettings.CustomizePage page;
        final String group;
        final Setting setting;
        /** In the patch's full screen editor rather than on a page. */
        final boolean studio;

        Hit(PatchSettings patch, PatchSettings.CustomizePage page, String group, Setting setting) {
            this(patch, page, group, setting, false);
        }

        Hit(PatchSettings patch, PatchSettings.CustomizePage page, String group, Setting setting, boolean studio) {
            this.patch = patch;
            this.page = page;
            this.group = group;
            this.setting = setting;
            this.studio = studio;
        }
    }

    /** Every setting with a row, in menu order, each once. */
    static List<Hit> searchIndex() {
        List<Hit> hits = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (PatchSettings patch : PatchRegistry.includedPatches()) {
            // The patch's own switch is found by its name and what it does.
            hits.add(new Hit(patch, null, null, patch.enabled));
            for (SettingsGroup group : patch.groups) {
                for (Setting s : group.settings) {
                    if (seen.add(s.key)) hits.add(new Hit(patch, null, group.title, s, patch.studioIsPage));
                }
            }
            // A setting in both goes where the patch's page leads now: the editor unless a page is linked.
            boolean studioFirst = patch.studio != null && patch.activeCustomizePage() == null;
            if (studioFirst) addStudioHits(hits, seen, patch);
            for (PatchSettings.CustomizePage page : patch.customizePages) {
                for (SettingsGroup group : page.groups) {
                    for (Setting s : group.settings) {
                        if (seen.add(s.key)) hits.add(new Hit(patch, page, group.title, s));
                    }
                }
            }
            if (!studioFirst && patch.studio != null) addStudioHits(hits, seen, patch);
        }
        return hits;
    }

    private static void addStudioHits(List<Hit> hits, java.util.Set<String> seen, PatchSettings patch) {
        for (SettingsGroup group : patch.studioGroups) {
            for (Setting s : group.settings) {
                if (seen.add(s.key)) hits.add(new Hit(patch, null, group.title, s, true));
            }
        }
    }

    /** Search across every setting: by name, by what it does, or by words in its help. */
    View buildSearchPage() {
        Fluid.Palette p = menu.pal();
        LinearLayout list = menu.pageList();

        // The field sits in the glass band, next to the back button, ringed in the accent.
        LinearLayout box = new LinearLayout(menu.activity);
        box.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.track);
        shape.setCornerRadius(dp(24));
        shape.setStroke(Math.max(1, Dims.dp(menu.density, 1.5f)), p.accent);
        box.setBackground(shape);
        box.setPaddingRelative(dp(16), 0, dp(6), 0);
        ImageView glass = new ImageView(menu.activity);
        glass.setImageDrawable(PatchIcons.line("search", p.sub, menu.density, 20, 2.2f));
        box.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        EditText field = new EditText(menu.activity);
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
        field.setText(menu.searchQuery);
        field.setSelection(field.getText().length());
        box.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        FrameLayout clear = new FrameLayout(menu.activity);
        ImageView x = new ImageView(menu.activity);
        x.setImageDrawable(PatchIcons.line("close", p.sub, menu.density, 18, 2.2f));
        clear.addView(x, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
        clear.setContentDescription(Tr.t("Clear search"));
        clear.setOnClickListener(v -> {
            field.setText("");
            field.requestFocus();
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    menu.activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, 0);
        });
        dipOnPress(clear, x, 0.85f);
        box.addView(clear, new LinearLayout.LayoutParams(dp(36), dp(36)));
        Fluid.reach(clear);

        LinearLayout results = new LinearLayout(menu.activity);
        results.setOrientation(LinearLayout.VERTICAL);
        list.addView(results);
        renderResults(results, menu.searchQuery);
        clear.setVisibility(menu.searchQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                menu.searchQuery = s.toString();
                clear.setVisibility(menu.searchQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
                renderResults(results, menu.searchQuery);
            }
        });
        field.setOnEditorActionListener((v, actionId, event) -> {
            hideKeyboard(field);
            return true;
        });

        View page = menu.shell("Patches", false, null, list, null, box);
        if (menu.searchQuery.isEmpty()) {
            field.postDelayed(() -> {
                field.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                        menu.activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(field, 0);
            }, PUSH_MS);
        }
        return page;
    }

    void hideKeyboard(View view) {
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                menu.activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void renderResults(LinearLayout results, String query) {
        results.removeAllViews();
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        List<Hit> all = searchIndex();
        if (q.isEmpty()) {
            int patches = PatchRegistry.includedPatches().size();
            results.addView(menu.homeFootnote(Tr.f("Search %1$s of your %2$s by their name, what they do, or words in their help.",
                    Tr.n(all.size(), "the 1 setting", "the %s settings"), Tr.n(patches, "1 patch", "%s patches"))));
            return;
        }
        // Name matches first, then what it does, then its help.
        List<Hit> found = new ArrayList<>();
        for (int pass = 0; pass < 3; pass++) {
            for (Hit hit : all) {
                if (found.contains(hit)) continue;
                boolean master = hit.setting == hit.patch.enabled;
                String text = pass == 0 ? (master ? hit.patch.title : hit.setting.title)
                        : pass == 1 ? (master ? hit.patch.description : hit.setting.summary) : hit.setting.help;
                if (has(text, q) || pass == 0 && master && has(hit.patch.pageTitle, q)) found.add(hit);
            }
        }
        // The App card's actions: a row each, after the settings.
        List<View> appRows = new ArrayList<>();
        if ("restart instagram".contains(q) || q.contains("restart") || has("Restart Instagram", q)) appRows.add(menu.restartRow());
        if (!PatchRegistry.includedPatches().isEmpty() && ("reset all settings".contains(q) || q.contains("reset all")
                || has("Reset all settings", q))) appRows.add(menu.resetAllRow());
        if (q.length() >= 2 && StylePages.available() && isStyle(q)) appRows.add(menu.stylePages.row());
        if (q.length() >= 2 && (has("Language", q) || "language".contains(q))) appRows.add(menu.languageRow());
        if (q.length() >= 2) {
            if (has("Community", q) || has("themes", q)) appRows.add(menu.communityRow());
            if (has("Report a bug", q)) appRows.add(menu.reportRow());
            if (has("Suggest a feature", q) || has("Suggestions", q)) appRows.add(menu.suggestRow());
            if (has("Crash logs", q)) appRows.add(menu.crashLogsRow());
        }
        if (q.length() >= 2 && (has(AboutPage.TITLE, q) || has(AboutPage.LINE, q))) appRows.add(menu.about.row());
        if (q.length() >= 2 && app.southstar21.extension.shared.community.Community.healthShown()) {
            for (String word : new String[]{"health", "stopped", "errors", "not working"}) {
                if (word.contains(q) || q.contains(word) || has(word, q)) {
                    appRows.add(0, menu.healthRow());
                    break;
                }
            }
        }
        if (found.isEmpty() && appRows.isEmpty()) {
            results.addView(menu.homeFootnote(Tr.f("Nothing matches \u201C%s\u201D.", query.trim())));
            return;
        }
        Map<PatchSettings, List<Hit>> byPatch = new LinkedHashMap<>();
        for (Hit hit : found) {
            List<Hit> list = byPatch.get(hit.patch);
            if (list == null) byPatch.put(hit.patch, list = new ArrayList<>());
            list.add(hit);
        }
        // The App card's actions first: they're what "restart" most likely means.
        if (!appRows.isEmpty()) {
            results.addView(menu.homeHeading("App"));
            LinearLayout card = menu.homeCard();
            for (int i = 0; i < appRows.size(); i++) {
                if (i > 0) card.addView(menu.homeDivider(false));
                card.addView(appRows.get(i));
            }
            results.addView(card);
        }
        boolean anySwitch = false;
        for (Map.Entry<PatchSettings, List<Hit>> entry : byPatch.entrySet()) {
            results.addView(menu.homeHeading(entry.getKey().pageTitle));
            LinearLayout card = menu.homeCard();
            List<Hit> hits = entry.getValue();
            for (int i = 0; i < hits.size(); i++) {
                if (i > 0) card.addView(menu.homeDivider(false));
                card.addView(resultRow(hits.get(i), q));
                anySwitch |= flipsHere(hits.get(i));
            }
            results.addView(card);
        }
        int count = found.size() + appRows.size();
        results.addView(menu.homeFootnote(Tr.n(count, "1 setting matches", "%s settings match") + ". "
                + Tr.t(anySwitch ? "A switch flips right here; tap a row to open where it lives."
                        : "Tap one to open where it lives.")));
    }

    private static boolean isStyle(String q) {
        if (has("Style", q) || "style".contains(q) || "theme".contains(q)) return true;
        for (String name : app.southstar21.extension.instagram.liquidglass.InstagramStyle.NAMES) if (has(name, q)) return true;
        return false;
    }

    /** Whether a result's switch can flip right in the list: a plain switch, not one in an editor's draft. */
    private static boolean flipsHere(Hit hit) {
        // Not while its patch is off: the switch would do nothing until the patch is on.
        return hit.setting instanceof BooleanSetting && !hit.studio
                && (hit.setting == hit.patch.enabled || hit.patch.enabled.get());
    }

    /**
     * A result: the setting's line icon, its name, where it lives (in the accent) and what it does.
     * A switch flips right here; anything else shows its value and opens where it lives.
     */
    private View resultRow(Hit hit, String q) {
        Fluid.Palette p = menu.pal();
        Setting s = hit.setting;
        LinearLayout row = new LinearLayout(menu.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPaddingRelative(dp(20), dp(10), dp(18), dp(10));
        row.setTag("result:" + s.key);

        ImageView icon = new ImageView(menu.activity);
        icon.setImageDrawable(PatchIcons.line(PatchIcons.kindFor(s), p.icon, menu.density, 22));
        row.addView(icon, new LinearLayout.LayoutParams(dp(22), dp(22)));

        LinearLayout labels = new LinearLayout(menu.activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        String shownTitle = Tr.t(s == hit.patch.enabled ? hit.patch.pageTitle : s.title);
        TextView title = Fluid.text(menu.activity, shownTitle, 17, p.text, Fluid.REGULAR);
        title.setText(highlight(shownTitle, q));
        if (s.badge != null) {
            LinearLayout titleRow = new LinearLayout(menu.activity);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            titleRow.addView(menu.badge(s));
            labels.addView(titleRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            labels.addView(title);
        }
        String group = hit.group != null ? Tr.t(hit.group) : null;
        String where = hit.studio ? Tr.t(hit.patch.studioTitle) + (group != null ? ", " + group : "")
                : hit.page != null ? Tr.t(hit.page.title) + (group != null ? ", " + group : "")
                : (group != null ? group : Tr.t(hit.patch.pageTitle));
        TextView path = Fluid.text(menu.activity, where, 12, p.accentInk, Fluid.BOLD);
        path.setSingleLine(true);
        path.setEllipsize(TextUtils.TruncateAt.END);
        path.setPadding(0, dp(4), 0, 0);
        labels.addView(path);
        String summary = s.summary == null ? "" : Tr.t(s.summary);
        String about;
        if (!has(s.title, q) && !has(s.summary, q) && s.help != null) {
            about = Tr.f("In its help: %s", snippet(Tr.t(s.help), q));
        } else {
            about = summary;
        }
        if (s.shownWhen != null && !s.shownWhen.get()) {
            about += (about.isEmpty() ? "" : " ") + Tr.f("Shows when %s is on.", Tr.t(s.shownWhen.title));
        }
        if (!about.isEmpty()) {
            TextView sub = Fluid.text(menu.activity, about, 13, p.sub, Typeface.DEFAULT);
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
            SpringSwitch toggle = new SpringSwitch(menu.activity, menu.dark, p.accent);
            toggle.setChecked(setting.get(), false);
            toggle.setContentDescription(Tr.t(shownTitle));
            toggle.setListener(checked -> {
                setting.set(checked);
                menu.trackChange(setting, !checked, checked);
                menu.refreshDots(setting);
            });
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            String value = valueText(s);
            if (value != null) {
                TextView v = Fluid.text(menu.activity, value, 14, p.sub, Typeface.DEFAULT);
                v.setSingleLine(true);
                row.addView(v);
            }
            ImageView chev = new ImageView(menu.activity);
            chev.setImageDrawable(PatchIcons.line("chev", menu.dark ? SystemColors.CHEVRON_ON_DARK : p.off, menu.density, 16, 2.4f));
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            chevLp.setMarginStart(dp(10));
            row.addView(chev, chevLp);
        }
        row.setBackground(menu.rowHighlight());
        dipOnPress(row, icon, 0.92f);
        row.setOnClickListener(v -> {
            if (menu.animating) return;
            hideKeyboard(v);
            if (hit.studio && hit.patch.studioIsPage) {
                menu.pageBuilders.openStudio(hit.patch, s);
            } else if (hit.studio) {
                // The patch's page, then its editor over it, opened on the setting.
                menu.push(() -> menu.pageBuilders.buildPatchPage(hit.patch), true);
                v.postDelayed(() -> {
                    try {
                        hit.patch.studio.open(menu.activity, s, menu::replaceTop, null);
                    } catch (Throwable t) {
                        android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Editor failed", t);
                    }
                }, PUSH_MS);
            } else if (hit.page == null) {
                menu.pendingReveal = revealKey(s);
                menu.push(() -> menu.pageBuilders.buildPatchPage(hit.patch), true);
            } else {
                menu.push(() -> menu.pageBuilders.buildPatchPage(hit.patch), false);
                menu.pendingReveal = revealKey(s);
                menu.push(() -> menu.pageBuilders.buildCustomizePage(hit.patch, hit.page), true);
            }
        });
        return row;
    }

    /** The row to scroll to for a result: its own, or the switch that shows it while it's folded. */
    private static String revealKey(Setting s) {
        return s.shownWhen != null && !s.shownWhen.get() ? s.shownWhen.key : s.key;
    }

    /**
     * Whether {@code text} (English, as the code has it) has {@code q} in it, in the menu's language or in
     * English. Each is lowercased by its own language's rules: Turkish has a dotless ı.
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
        // Lowercasing can change a text's length (İ in some languages): only tint when it didn't.
        if (lower.length() != text.length()) return span;
        for (int at = lower.indexOf(q); at >= 0 && !q.isEmpty(); at = lower.indexOf(q, at + q.length())) {
            span.setSpan(new android.text.style.BackgroundColorSpan((menu.pal().accent & 0x00FFFFFF) | 0x66000000),
                    at, at + q.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new android.text.style.ForegroundColorSpan(menu.pal().text), at, at + q.length(),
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

    /** A setting's current value in words, for search results. */
    private String valueText(Setting s) {
        if (s instanceof BooleanSetting) return Tr.t(((BooleanSetting) s).get() ? "On" : "Off");
        if (s instanceof IntSetting) return format((IntSetting) s, ((IntSetting) s).get());
        if (s instanceof ChoiceSetting) return Tr.t(choiceLabel((ChoiceSetting) s, ((ChoiceSetting) s).get()));
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        return null;
    }

    /** Scrolls {@code page} to the setting's row and makes it glow twice, so it's easy to find. */
    void revealSetting(View page, String key) {
        View row = page.findViewWithTag("setting:" + key);
        if (row == null || !(page instanceof ViewGroup) || !row.isShown()) return;
        ScrollView scroll = findScroll((ViewGroup) page);
        if (scroll == null) return;
        int top = row.getTop();
        for (View p = (View) row.getParent(); p != null && p != scroll; p = (View) p.getParent()) top += p.getTop();
        // Clear of the glass band the page scrolls under.
        scroll.smoothScrollTo(0, Math.max(0, top - scroll.getPaddingTop() - dp(96)));
        ColorDrawable glow = new ColorDrawable((menu.pal().accent & 0x00FFFFFF) | 0x40000000);
        glow.setAlpha(0);
        row.setForeground(glow);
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
                row.setForeground(null);
            }
        });
        animator.start();
    }

    private int dp(float value) {
        return menu.dp(value);
    }
}
