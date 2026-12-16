package app.saketh.extension.controls;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import app.saketh.extension.comments.TranslateButton;
import app.saketh.extension.comments.TranslateLanguage;
import app.saketh.extension.fonts.FontHooks;
import app.saketh.extension.gifs.GifSearch;
import app.saketh.extension.navigation.NavigationHooks;
import app.saketh.extension.navigation.NavigationPolicy;
import app.saketh.extension.theme.ThemeHooks;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** A hub of setting groups. Each group opens this activity again with {@link #PAGE} set. */
public final class PatchControlsActivity extends Activity {
    private static final String PAGE = "page";
    private static final String BLOCKING = "blocking", APPEARANCE = "appearance", TABS = "tabs",
            READER = "reader", COMMENTS = "comments", LIBRARY = "library";
    // Shared by every page and kept across theme recreation, until WebNovel restarts or the hub closes.
    private static boolean restartNeeded;

    private String page;
    private ControlsUi ui;
    private FontControls fonts;
    private ThemeGallery themes;
    private LibraryBackupControls libraryBackup;
    private ScrollView scroll;
    private LinearLayout body;
    private View restartBar;

    @Override public void onCreate(Bundle state) {
        PatchSettings.initialize(this);
        boolean communityThemes = PatchSettings.installed("community_themes");
        boolean dark = communityThemes ? ThemeHooks.isAppDark(this)
                : PatchSettings.installed("material_you") || PatchSettings.installed("amoled") ? ThemeHooks.isDark()
                : (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        page = getIntent().getStringExtra(PAGE);
        String title = title(page);
        setTitle(title);
        ui = new ControlsUi(this, dark);
        fonts = new FontControls(this, ui);
        LinearLayout root = ui.column();
        root.setBackgroundColor(ui.background);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        getWindow().getDecorView().setSystemUiVisibility(dark ? 0
                : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(ui.background);
        getWindow().setNavigationBarColor(ui.background);
        toolbar(root, title);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        body = ui.column();
        body.setPadding(ui.dp(16), ui.dp(4), ui.dp(16), ui.dp(24));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        restartBar = restartBar(root);
        setContentView(root);

        // The hub is built in onResume so its summaries reflect changes made on a group page.
        if (BLOCKING.equals(page)) blocking();
        else if (APPEARANCE.equals(page)) appearance(dark);
        else if (TABS.equals(page)) tabs();
        else if (READER.equals(page)) reader();
        else if (COMMENTS.equals(page)) comments();
        else if (LIBRARY.equals(page)) {
            libraryBackup = new LibraryBackupControls(this, ui);
            libraryBackup.add(body);
        }
        if (state != null) scroll.post(() -> scroll.scrollTo(0, state.getInt("scroll")));
    }

    private static String title(String page) {
        if (BLOCKING.equals(page)) return "Blocking";
        if (APPEARANCE.equals(page)) return "Appearance";
        if (TABS.equals(page)) return "Bottom tabs";
        if (READER.equals(page)) return "Reader";
        if (COMMENTS.equals(page)) return "Comments";
        if (LIBRARY.equals(page)) return "Library";
        return "Patch controls";
    }

    private void hub() {
        body.removeAllViews();
        LinearLayout hero = ui.column();
        hero.setBackground(ui.shape(ui.accentSurface, ui.accentSurface, 20));
        hero.setPadding(ui.dp(18), ui.dp(16), ui.dp(18), ui.dp(18));
        TextView version = ui.text("WEBNOVEL 8.26.0", 11, ui.accent, true);
        version.setLetterSpacing(0.08f);
        hero.addView(version);
        TextView headline = ui.text("Changes save automatically", 19, ui.text, true);
        headline.setPadding(0, ui.dp(6), 0, ui.dp(4));
        hero.addView(headline);
        hero.addView(ui.text("If a change needs WebNovel restarted, a prompt appears at the bottom.", 13, ui.muted, false));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, -2);
        heroParams.setMargins(0, ui.dp(8), 0, ui.dp(14));
        body.addView(hero, heroParams);

        LinearLayout card = ui.card(body);
        if (anyInstalled("hide_ads", "hide_popups", "hide_featured_works")) {
            ui.hubRow(card, "s_c_no_ad", "Blocking", blockingSummary(), () -> open(BLOCKING));
        }
        if (anyInstalled("community_themes", "material_you", "amoled", "custom_fonts")) {
            ui.hubRow(card, "s_c_brush", "Appearance", appearanceSummary(), () -> open(APPEARANCE));
        }
        if (PatchSettings.installed("app_icon")) {
            AppIcons.Icon current = AppIcons.active(AppIcons.list(this));
            ImageView badge = new ImageView(this);
            if (current != null) badge.setImageDrawable(current.image);
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            ui.hubRow(card, badge, "App icon", current == null ? "WebNovel default" : current.title,
                    () -> AppIcons.choose(this, ui, this::hub));
        }
        if (anyInstalled("navigation_controls", "bottom_bar_style")) {
            ui.hubRow(card, "s_c_layout_grid", "Bottom tabs", tabsSummary(), () -> open(TABS));
        }
        if (anyInstalled("disable_reward_timer", "custom_fonts")) {
            ui.hubRow(card, "s_c_read_page", "Reader", readerSummary(), () -> open(READER));
        }
        if (anyInstalled("copy_translate", "gif_providers")) {
            ui.hubRow(card, "s_c_comment", "Comments", commentsSummary(), () -> open(COMMENTS));
        }
        if (PatchSettings.installed("library_backup")) {
            ui.hubRow(card, "s_c_book_open", "Library", "Back up or restore books and reading positions", () -> open(LIBRARY));
        }
        // WebNovel's own block list, which it otherwise opens only from the menu on your profile.
        ui.hubRow(card, "s_c_person", "Blocked accounts", "See and unblock people you blocked",
                () -> startActivity(new Intent().setClassName(this, "com.qidian.Int.reader.user.UserBlockedListActivity")));
    }

    private void open(String target) {
        startActivity(new Intent(this, PatchControlsActivity.class).putExtra(PAGE, target));
    }

    private static boolean anyInstalled(String... keys) {
        for (String key : keys) if (PatchSettings.installed(key)) return true;
        return false;
    }

    private String blockingSummary() {
        List<String> hidden = new ArrayList<>();
        if (PatchSettings.installed("hide_ads") && PatchSettings.hideAds()) hidden.add("ads");
        if (PatchSettings.installed("hide_popups") && PatchSettings.hidePopups()) hidden.add("popups");
        if (PatchSettings.installed("hide_featured_works") && PatchSettings.hideFeaturedWorks()) hidden.add("Featured Works");
        if (hidden.isEmpty()) return "Nothing hidden";
        String list = hidden.size() == 1 ? hidden.get(0)
                : String.join(", ", hidden.subList(0, hidden.size() - 1)) + " and " + hidden.get(hidden.size() - 1);
        return Character.toUpperCase(list.charAt(0)) + list.substring(1) + " hidden";
    }

    private String appearanceSummary() {
        List<String> parts = new ArrayList<>();
        if (PatchSettings.installed("community_themes")) parts.add(ThemeGallery.themeLabel());
        if (PatchSettings.materialYou()) parts.add("Material You");
        if (PatchSettings.amoled()) parts.add("AMOLED black");
        if (PatchSettings.installed("custom_fonts") && FontHooks.hasCustom(this, false)) parts.add("Custom font");
        return parts.isEmpty() ? "WebNovel default" : String.join(" · ", parts);
    }

    private static String tabsSummary() {
        List<String> parts = new ArrayList<>();
        if (PatchSettings.installed("navigation_controls")) {
            Set<String> hidden = NavigationHooks.hidden();
            List<String> shown = new ArrayList<>();
            for (String tab : NavigationHooks.order()) if (!hidden.contains(tab)) shown.add(NavigationPolicy.label(tab));
            parts.add(String.join(", ", shown));
        }
        if (PatchSettings.installed("bottom_bar_style")) parts.add(BottomBarControls.summary());
        return String.join(" · ", parts);
    }

    private void tabs() {
        if (PatchSettings.installed("bottom_bar_style")) {
            ui.section(body, "STYLE");
            BottomBarControls.add(body, ui, this::showRestart);
            if (PatchSettings.installed("liquid_glass")) {
                toggle(ui.card(body), "liquid_glass", "Liquid glass",
                        "Turn on Floating bar to use this finish. Android 12 or newer blurs the page behind it.", true);
            }
        }
        if (PatchSettings.installed("navigation_controls")) {
            ui.section(body, "TABS");
            NavigationControls.add(body, ui);
        }
    }

    private String readerSummary() {
        List<String> parts = new ArrayList<>();
        if (PatchSettings.installed("disable_reward_timer")) {
            parts.add(PatchSettings.disableRewardTimer() ? "Reward timer off" : "Reward timer on");
        }
        if (PatchSettings.installed("custom_fonts")) {
            parts.add(FontHooks.hasCustom(this, true) ? "Custom font" : "Original font");
        }
        return String.join(" · ", parts);
    }

    private static String commentsSummary() {
        List<String> parts = new ArrayList<>();
        if (PatchSettings.installed("copy_translate")) {
            String place = TranslateButton.label();
            parts.add("Translate " + Character.toLowerCase(place.charAt(0)) + place.substring(1));
            parts.add(TranslateLanguage.label());
        }
        if (PatchSettings.installed("gif_providers")) parts.add(GifSearch.providerLabel() + " GIFs");
        return String.join(" · ", parts);
    }

    private void blocking() {
        LinearLayout card = ui.card(body);
        toggle(card, "hide_ads", "Hide ads", "Launch, reader and Library promotions. Rewarded ads stay available.", true);
        toggle(card, "hide_popups", "Hide promotional popups", "Campaigns and automatic prompts. Manual check-in stays available.", true);
        toggle(card, "hide_featured_works", "Hide Featured Works", "The full-screen launch page and its shortcut above the tabs.", true);
    }

    private void appearance(boolean dark) {
        if (PatchSettings.installed("community_themes")) {
            ui.section(body, "THEME");
            themes = new ThemeGallery(ui, dark, this::appearanceChanged);
            themes.addAppearance(ui.card(body));
        }
        if (anyInstalled("material_you", "reader_material_you", "amoled")) {
            ui.section(body, "COLORS");
            LinearLayout colors = ui.card(body);
            toggle(colors, "material_you", "Material You colors", "Use wallpaper colors for accents and backgrounds.", false);
            toggle(colors, "reader_material_you", "Material You reader", "Matching reader pages. Turn off to restore your saved page theme.", true);
            toggle(colors, "amoled", "AMOLED black", "Pure black backgrounds and reader pages while dark mode is on.", true);
        }
        if (PatchSettings.installed("custom_fonts")) {
            ui.section(body, "FONT");
            fonts.add(body, false);
            fontNote();
        }
    }

    private void reader() {
        if (PatchSettings.installed("disable_reward_timer")) {
            ui.section(body, "READING");
            toggle(ui.card(body), "disable_reward_timer", "Disable reading reward timer",
                    "Hide the corner widget and stop its timer. Rewards from this timer stop.", false);
        }
        if (PatchSettings.installed("custom_fonts")) {
            ui.section(body, "FONT");
            fonts.add(body, true);
            fontNote();
        }
    }

    private void fontNote() {
        TextView note = ui.text("Import .ttf or .otf files up to 16 MiB. The reader font overrides the reader's own font choice until reset.",
                12, ui.muted, false);
        note.setPadding(ui.dp(6), 0, ui.dp(6), ui.dp(4));
        body.addView(note);
    }

    private void comments() {
        if (PatchSettings.installed("copy_translate")) {
            ui.section(body, "TRANSLATE");
            LinearLayout card = ui.card(body);
            ui.valueRow(card, "Translate button", "Where Translate appears on comments, reviews and replies.",
                    value -> TranslateButton.choose(this, () -> {
                        value.setText(TranslateButton.label());
                        showRestart();
                    })).setText(TranslateButton.label());
            ui.divider(card);
            ui.valueRow(card, "Translate to", "You can also change it from the translation window.",
                    value -> TranslateLanguage.choose(this, () -> value.setText(TranslateLanguage.label())))
                    .setText(TranslateLanguage.label());
        }
        if (PatchSettings.installed("gif_providers")) {
            ui.section(body, "GIFS");
            LinearLayout card = ui.card(body);
            ui.valueRow(card, "GIF search", "Provider for the GIF picker in comments.",
                    value -> GifSearch.chooseProvider(this, () -> {
                        value.setText(GifSearch.providerLabel());
                        showRestart();
                    })).setText(GifSearch.providerLabel());
            ui.divider(card);
            ui.valueRow(card, "GIPHY API key", "Needed for GIPHY. Create a free key at developers.giphy.com.",
                    value -> GifSearch.editKey(this, () -> value.setText(GifSearch.keyLabel())))
                    .setText(GifSearch.keyLabel());
        }
    }

    private void toolbar(LinearLayout root, String title) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(ui.dp(4), ui.dp(4), ui.dp(16), ui.dp(4));
        View back = ui.icon("s_c_arrow_left", ui.text);
        if (back == null) {
            TextView fallback = ui.text("‹", 32, ui.text, false);
            fallback.setGravity(Gravity.CENTER);
            back = fallback;
        } else {
            ((ImageView) back).setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            back.setPadding(ui.dp(12), ui.dp(12), ui.dp(12), ui.dp(12));
            back.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        }
        back.setContentDescription("Back");
        back.setOnClickListener(view -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)));
        TextView heading = ui.text(title, 20, ui.text, true);
        heading.setSingleLine(true);
        heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
        heading.setPadding(ui.dp(8), 0, 0, 0);
        if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        bar.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(bar, new LinearLayout.LayoutParams(-1, ui.dp(64)));
    }

    private View restartBar(LinearLayout root) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(ui.dp(16), ui.dp(6), ui.dp(8), ui.dp(6));
        bar.setBackground(ui.shape(ui.text, ui.text, 14));
        bar.setElevation(ui.dp(6));
        bar.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bar.addView(ui.text("Restart WebNovel to apply your changes.", 14, ui.background, false),
                new LinearLayout.LayoutParams(0, -2, 1));
        Button restart = ui.button("Restart", true);
        restart.setOnClickListener(view -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch == null) return;
            restartNeeded = false;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(launch);
            finish();
        });
        bar.addView(restart, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(ui.dp(12), ui.dp(4), ui.dp(12), ui.dp(12));
        root.addView(bar, params);
        bar.setVisibility(restartNeeded ? View.VISIBLE : View.GONE);
        return bar;
    }

    private void showRestart() {
        restartNeeded = true;
        restartBar.setVisibility(View.VISIBLE);
    }

    private void toggle(LinearLayout card, String key, String title, String detail, boolean initial) {
        if (!PatchSettings.installed(key)) return;
        boolean enabled = true;
        boolean wallpaper = "material_you".equals(key) || "reader_material_you".equals(key);
        boolean appearance = wallpaper || "amoled".equals(key);
        if (wallpaper && Build.VERSION.SDK_INT < 31) {
            enabled = false;
            detail = "Wallpaper colors require Android 12 or newer.";
        }
        if ("reader_material_you".equals(key) && enabled && !PatchSettings.materialYou()) {
            enabled = false;
            detail = "Turn on Material You colors first. Your saved page theme is kept.";
        }
        if (card.getChildCount() > 0) ui.divider(card);
        Switch control = ui.switchRow(card, title, detail,
                enabled && PatchSettings.preferences().getBoolean(key, initial), enabled);
        control.setOnCheckedChangeListener((button, checked) -> {
            PatchSettings.preferences().edit().putBoolean(key, checked).apply();
            if (appearance) appearanceChanged();
            else showRestart();
        });
    }

    private void appearanceChanged() {
        restartNeeded = true;
        // The reader patch inserts palette invalidation at this call.
        recreate();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("scroll", scroll.getScrollY());
        super.onSaveInstanceState(state);
    }

    @Override protected void onResume() {
        super.onResume();
        if (page == null) hub();
        restartBar.setVisibility(restartNeeded ? View.VISIBLE : View.GONE);
        fonts.refresh();
    }

    @Override protected void onDestroy() {
        if (themes != null) themes.close();
        if (page == null && isFinishing()) restartNeeded = false;
        super.onDestroy();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        fonts.result(request, result, data);
        if (libraryBackup != null) libraryBackup.result(request, result, data);
    }
}
