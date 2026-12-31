/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.linkedin.extension;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.loki.extension.LokiLog;
import app.loki.extension.LokiPrefs;
import app.loki.extension.MenuInfo;
import app.loki.extension.SplitwiseFeatures;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Map;
import java.util.List;
import java.util.Locale;

/**
 * Loki Patches' own settings screen, the same in every app: LinkedIn opens it as SettingsActivity, every other
 * app as app.loki.extension.MenuActivity (a subclass with nothing of its own). The app's own pages are chosen
 * from the package the screen runs in; the standard pages (patch status, backup, diagnostics, general, about)
 * are shared.
 *
 * Three things live here: the page list (what the user sees), the palette used to draw it, and a small set of
 * view helpers at the bottom that every screen part is made of. The screen is built in code because extensions
 * cannot ship Android resources; the manifest entry is added by the settings patch.
 */
@SuppressWarnings("unused")
public class SettingsActivity extends Activity {
    static final String AUTHOR = "Lokesh Sparrow";
    static final String BRAND = "Loki Patches";

    /** Fallback accent when the wallpaper has no usable colour: teal, lifted on dark, deeper on light. */
    static final int ACCENT_DARK = 0xFF2DBCB1;
    static final int ACCENT_LIGHT = 0xFF00897B;

    private static final String MORPHE_WEBSITE = "https://morphe.software";

    // region The page model
    //
    // Everything the screen lists is data: pages of rows. A row is a switch bound to a stored preference, or a
    // line that reports a value and may open something. Drawing then never needs to know which row it is on,
    // which keeps the page definitions below readable as a plain list.

    /** Text worked out at draw time, e.g. the folder downloads currently go to. */
    interface Live {
        String text();
    }

    /** A condition that can change between draws, such as whether a row may be tapped right now. */
    interface Check {
        boolean ok();
    }

    static final Check YES = () -> true;

    /** A switch whose value is not a LinkedIn preference (Loki's own settings in other apps, the drawer icon). */
    interface Toggle {
        boolean get();

        void set(boolean on);
    }

    static final class Row {
        /** Stored preference for a switch row; {@code null} means the row is not a switch. */
        final String pref;
        final boolean fallback;
        final String title;
        /** Fixed second line, or {@code null} when {@link #live} fills it in. */
        final String note;
        final Live live;
        /** {@code null} for a row that only reports something. */
        final Runnable open;
        /** Runs after this switch flips, for rows that change what another row shows. */
        final Runnable afterwards;
        final Check usable;
        /** Reads and writes a switch that is not a LinkedIn preference; {@code null} for preference rows. */
        Toggle toggle;
        /** Whether flipping this switch needs an app restart (LinkedIn's feature switches do). */
        boolean restart = true;

        Row(String pref, boolean fallback, String title, String note, Live live, Runnable open,
            Runnable afterwards, Check usable) {
            this.pref = pref;
            this.fallback = fallback;
            this.title = title;
            this.note = note;
            this.live = live;
            this.open = open;
            this.afterwards = afterwards;
            this.usable = usable;
        }
    }

    static final class Page {
        final String title;
        final String icon;
        final List<Row> rows = new ArrayList<>();
        /** Patch status only: the patches grouped for the collapsible view ({@code null} on every other page). */
        List<String> applied;
        List<String> notApplied;

        Page(String title, String icon) {
            this.title = title;
            this.icon = icon;
        }

        Page sw(String pref, boolean fallback, String title, String note) {
            return sw(pref, fallback, title, note, null);
        }

        Page sw(String pref, boolean fallback, String title, String note, Runnable afterwards) {
            rows.add(new Row(pref, fallback, title, note, null, null, afterwards, null));
            return this;
        }

        /** A line that shows current state; {@code open} may be null, and then the row only reads. */
        Page shown(String title, Live live, Runnable open, Check usable) {
            rows.add(new Row(null, false, title, null, live, open, null, usable));
            return this;
        }

        /** A line with a fixed description that runs {@code run} when tapped. */
        Page act(String title, String note, Runnable run) {
            return shown(title, () -> note, run, YES);
        }

        /** A read-only line: title and its current value. */
        Page info(String title, Live live) {
            return shown(title, live, null, YES);
        }

        /** A switch backed by {@code toggle} that takes effect at once. */
        Page toggle(String title, String note, Toggle toggle) {
            return toggle(title, note, toggle, false);
        }

        /** A switch backed by {@code toggle}; with {@code restart} the screen offers to restart the app after it. */
        Page toggle(String title, String note, Toggle toggle, boolean restart) {
            Row row = new Row("", false, title, note, null, null, null, null);
            row.toggle = toggle;
            row.restart = restart;
            rows.add(row);
            return this;
        }
    }

    private List<Page> pages() {
        List<Page> all = new ArrayList<>();
        if (linkedIn) {
            all.add(ads());
            all.add(feed());
            all.add(feedFilters());
            all.add(navigationPage());
            all.add(appearance());
            all.add(downloads());
            all.add(chat());
            all.add(privacy());
        } else {
            HostPages.add(this, all);
        }
        firstStandardPage = all.size();
        all.add(patchStatus());
        all.add(backup());
        all.add(diagnostics());
        all.add(general());
        // A page with no rows means none of its patches are in this install.
        List<Page> listed = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            if (i == firstStandardPage) firstStandardPage = listed.size();
            if (!all.get(i).rows.isEmpty()) listed.add(all.get(i));
        }
        return listed;
    }

    /** Index in {@link #pages} where the standard pages start; a gap is drawn above it on the home list. */
    private int firstStandardPage;

    private Page ads() {
        Page page = new Page("Ads & promotions", IconDrawable.BLOCK);
        if (Settings.isHideAdsIncluded()) {
            page.sw(Settings.HIDE_ADS, true, "Hide ads", "Ads disguised as posts in your feed (marked \"Promoted\").");
        }
        if (Settings.isHidePromotedJobsIncluded()) {
            page.sw(Settings.HIDE_PROMOTED_JOBS, true, "Hide promoted jobs",
                    "Paid job listings marked \"Promoted\", in the Jobs tab and in search.");
        }
        if (Settings.isHideSuggestedIncluded()) {
            page.sw(Settings.HIDE_SUGGESTED, true, "Hide suggested posts",
                    "Posts LinkedIn pushes from people you don't follow (\"Suggested\").");
        }
        if (Settings.isHidePremiumIncluded()) {
            page.sw(Settings.HIDE_PREMIUM, true, "Hide Premium upsells",
                    "Premium and AI upsell cards on the feed, profiles, Jobs and the Me panel.");
        }
        return page;
    }

    private Page feed() {
        Page page = new Page("Feed", IconDrawable.FEED);
        if (Settings.isDisableDoubleTapLikeIncluded()) {
            page.sw(Settings.DISABLE_DOUBLE_TAP_LIKE, true, "Disable double-tap like",
                    "A double tap on a post or photo won't add a like.");
        }
        if (Settings.isExpandPostsIncluded()) {
            page.sw(Settings.EXPAND_POSTS, false, "Expand posts",
                    "Long posts open already expanded, with no \"...more\" to tap. Takes effect on posts loaded after you turn it on.");
        }
        if (Settings.isCopyTextIncluded()) {
            page.sw(Settings.COPY_TEXT, true, "Copy text",
                    "Long press a post, comment, or any text to select and copy it, like on Reddit.");
            page.sw(Settings.COPY_TEXT_LONG_SHEET, true, "Long posts in a sheet",
                    "Long posts open in a scrollable sheet with the whole text. Off: selected in place like short text.");
        }
        if (Settings.isPostMenuIncluded()) {
            page.sw(Settings.POST_MENU, true, "Post menu items",
                    "Copy text, Download photos and videos, and Save document as PDF in the ⋯ menu of posts.");
        }
        if (Settings.isSwipeFeedsIncluded()) {
            page.sw(Settings.SWIPE_FEEDS, true, "Swipe between feeds",
                    "Swipe left for Network and right for For you, when the tabs are on screen.");
        }
        if (Settings.isViewerTapToHideIncluded()) {
            page.sw(Settings.VIEWER_TAP_TO_HIDE, true, "Tap to hide in viewers",
                    "Tap a video or document in full screen to hide the caption and buttons, like photos.");
        }
        if (Settings.isKeepFeedIncluded()) {
            page.sw(Settings.KEEP_FEED, true, "Keep feed on reopen",
                    "Stay where you were when you come back. Pull down or tap \"New posts\" for new posts.");
        }
        return page;
    }

    /** The filter switches, which all start off but Hide games: each one takes ordinary content out of the feed. */
    private Page feedFiltersPage() {
        Page page = new Page("Feed filters", IconDrawable.FUNNEL);
        if (!Settings.isFeedFiltersIncluded()) return page;
        page.sw(Settings.FOCUS_MODE, false, "Focus mode", "Hide the number of likes, comments and reposts.")
                .sw(Settings.HIDE_CELEBRATIONS, false, "Hide celebration posts",
                        "Updates such as work anniversaries and job changes.")
                .sw(Settings.HIDE_FEED_JOBS, false, "Hide job cards in the feed", "Job suggestions mixed into your home feed.")
                .sw(Settings.HIDE_REPOSTS, false, "Hide reposts", "Reshares of someone else's post.")
                .sw(Settings.HIDE_ACTIVITY_POSTS, false, "Hide \"liked / commented by\" posts",
                        "Posts that appear only because a connection liked, commented or reacted.")
                .sw(Settings.HIDE_RECOMMENDATIONS, false, "Hide \"Recommended for you\"",
                        "\"People and pages to follow\" suggestions in the feed.")
                .sw(Settings.HIDE_VIDEO_POSTS, false, "Hide video posts", "Any post with a video in it.")
                .sw(Settings.HIDE_NEW_POSTS_PILL, false, "Hide the \"New posts\" pill",
                        "The button that pops up at the top of the feed when new posts arrive.")
                .sw(Settings.HIDE_TRANSLATION, false, "Hide \"See translation\"",
                        "The translate option under posts written in another language.")
                .sw(Settings.HIDE_AI, false, "Hide AI suggestions",
                        "AI prompts, suggestions, and assistant cards. Experimental.")
                .shown("Muted words", SettingsActivity::mutedWordsLine, this::editMutedWords, YES);
        return page;
    }

    private static String mutedWordsLine() {
        String words = Settings.mutedWords().trim();
        if (words.isEmpty()) return I18n.tr("Posts with these words or phrases are hidden.");
        return words.replace("\n", ", ");
    }

    private Page feedFilters() {
        return feedFiltersPage();
    }

    /** Bottom-bar tabs, the More page and the panels: where LinkedIn puts things, not what a post shows. */
    private Page navigationPage() {
        Page page = new Page("Navigation & panels", IconDrawable.PHONE_NAV);
        if (Settings.isFeedFiltersIncluded()) {
            page.sw(Settings.HIDE_GAMES, true, "Hide games everywhere",
                    "LinkedIn's daily puzzle games in the Me panel, search and feed.");
        }
        if (Settings.isHideTabsIncluded()) {
            page.sw(Settings.HIDE_TAB_NETWORK, false, "Hide the My Network tab",
                    "Takes My Network out of the bottom bar. Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_TAB_JOBS, false, "Hide the Jobs tab",
                    "Takes Jobs out of the bottom bar. Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_TAB_MORE, true, "Hide the More tab",
                    "Takes More out of the bottom bar, instead of a page that often shows \"Something went wrong\". "
                            + "Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_MORE_GAMES, false, "More page: Puzzle games row",
                    "Hides just this row. Only used when the More tab is shown. Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_MORE_DASHBOARD, false, "More page: Dashboard row",
                    "Hides just this row. Only used when the More tab is shown. Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_MORE_GROUPS, false, "More page: Groups row",
                    "Hides just this row. Only used when the More tab is shown. Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_MORE_EVENTS, false, "More page: Events row",
                    "Hides just this row. Only used when the More tab is shown. Restart LinkedIn after changing it.");
            page.sw(Settings.HIDE_MORE_NEWSLETTERS, false, "More page: Newsletters row",
                    "Hides just this row. Only used when the More tab is shown. Restart LinkedIn after changing it.");
        }
        return page;
    }

    private Page appearance() {
        Page page = new Page("Appearance", IconDrawable.PALETTE);
        if (app.loki.extension.MenuInfo.on(this, "app.loki.menu.liquidglass")) {
            page.shown("Liquid Glass", () -> "The bottom bar as glass, with a live preview", this::openGlassPage, YES);
        }
        if (Settings.isRemoveGapsAndDividersIncluded()) {
            page.sw(Settings.REMOVE_GAPS_AND_DIVIDERS, true, "Remove gaps and dividers",
                    "Removes the spacing between posts and the lines between list items. Restart " +
                    "LinkedIn to apply.");
        }
        if (Settings.isMaterialYouIncluded()) {
            page.sw(Settings.MATERIAL_YOU, true, "Material You",
                    "Uses your wallpaper colors for accents, backgrounds, cards and borders. Restart " +
                    "LinkedIn to apply. Older screens keep the colors picked at patch time.");
            page.sw(Settings.AMOLED_BLACK, false, "AMOLED black",
                    "Real black instead of dark grey in dark mode. AMOLED screens switch black " +
                    "pixels off, which saves battery. Restart LinkedIn to apply.");
        }
        return page;
    }

    private Page downloads() {
        Page page = new Page("Download", IconDrawable.DOWNLOAD);
        if (!Settings.isDownloadMediaIncluded()) return page;
        page.sw(Settings.DOWNLOAD_MEDIA, true, "Download button",
                "Shown on photos, videos, profile photos and banners. Long press it to come back " +
                "to this page.");
        // Read-only summary of the two rows under it; follows them without being tapped.
        page.shown("Save location", () -> Settings.downloadSplitByType()
                ? f("Photos: %1$s\nVideos: %2$s", Downloads.location(false), Downloads.location(true))
                : Downloads.location(false), null, YES);
        page.shown("Main folder", () -> Settings.downloadSplitByType()
                ? "Chosen for you (Split photos & videos is on)" : Settings.downloadBaseDir(),
                this::chooseBaseDir, () -> !Settings.downloadSplitByType());
        page.shown("Subfolder name", () -> {
            String folder = Settings.downloadFolder();
            return folder.isEmpty() ? "(main folder, no subfolder)" : folder;
        }, this::editFolder, YES);
        page.sw(Settings.DOWNLOAD_SPLIT_BY_TYPE, false, "Split photos & videos",
                "Photos are saved to Pictures, videos to Movies.", this::refresh);
        return page;
    }

    private Page chat() {
        Page page = new Page("Chat", IconDrawable.CHAT);
        if (!Settings.isMessagingIncluded()) return page;
        page.sw(Settings.HIDE_SPONSORED_MESSAGES, true, "Hide sponsored messages",
                "Sponsored InMail and ad messages in your inbox list.");
        page.sw(Settings.GHOST_MODE, false, "Ghost mode",
                "Others won't see you typing or that you've read their message. Mark a chat as " +
                "read yourself from the chat list.");
        return page;
    }

    private Page privacy() {
        Page page = new Page("Privacy", IconDrawable.SHIELD);
        if (Settings.isOpenLinksDirectlyIncluded()) {
            page.sw(Settings.OPEN_LINKS_DIRECTLY, true, "Open links directly",
                    "Opens links in posts and chats without LinkedIn's \"leaving LinkedIn\" warning " +
                    "page.");
            page.sw(Settings.RESOLVE_SHORT_LINKS, true, "Skip lnkd.in redirects",
                    "lnkd.in links in the feed are resolved quietly in the background, so a tap goes " +
                    "straight to the real site.");
        }
        if (Settings.isSanitizeShareLinksIncluded()) {
            page.sw(Settings.SANITIZE_SHARE_LINKS, true, "Clean share links",
                    "Strips tracking tags (utm, trk, rcm, …) from LinkedIn links you copy or share.");
        }
        if (Settings.isAnonymousProfileViewingIncluded()) {
            page.sw(Settings.ANONYMOUS_PROFILE_VIEWING, false, "Anonymous profile viewing",
                    "Doesn't send the analytics events of profile pages, so your visits aren't listed in other people's viewers. Experimental.");
        }
        if (Settings.isDisableScreenshotSheetIncluded()) {
            page.sw(Settings.DISABLE_SCREENSHOT_SHEET, true, "Disable screenshot share sheet",
                    "Taking a screenshot of a post no longer opens LinkedIn's share sheet.");
        }
        if (Settings.isBlockTrackingIncluded()) {
            page.sw(Settings.BLOCK_TRACKING, false, "Block tracking",
                    "Stops most analytics from being sent. If something misbehaves, switch this off.");
        }
        return page;
    }

    // The standard pages, identical in every app.

    private Page patchStatus() {
        Page page = new Page("Patch status", IconDrawable.CHECKLIST);
        page.applied = new ArrayList<>();
        page.notApplied = new ArrayList<>();
        if (linkedIn) {
            for (Object[] patch : patches()) {
                boolean applied = (Boolean) patch[1];
                (applied ? page.applied : page.notApplied).add((String) patch[0]);
                page.info((String) patch[0], () -> applied ? "Applied" : "Not applied");
            }
        } else {
            for (String[] patch : MenuInfo.patches(this)) {
                boolean applied = "true".equals(patch[1]);
                (applied ? page.applied : page.notApplied).add(patch[0]);
                page.info(patch[0], () -> applied ? "Applied" : "Not applied");
            }
        }
        return page;
    }

    private Page backup() {
        Page page = new Page("Backup & restore", IconDrawable.CLOUD);
        page.act("Export to file", "Save every " + BRAND + " setting as a file you choose, e.g. in Downloads " +
                "or Google Drive. It survives uninstalling the app.", this::exportToFile);
        page.act("Import from file", "Restore settings from a backup file.", this::importFromFile);
        page.act("Reset to defaults", "Reset all " + BRAND + " settings.", this::resetSettings);
        return page;
    }

    private Page diagnostics() {
        Page page = new Page("Diagnostics", IconDrawable.BUG);
        String logging = "Records extra detail for the diagnostic report. Switch it on, reproduce the issue, " +
                "then copy or share the report.";
        if (linkedIn) {
            page.sw(Settings.DEBUG_LOGGING, false, "Diagnostic logging", logging);
            page.rows.get(page.rows.size() - 1).restart = false;
        } else {
            page.toggle("Diagnostic logging", logging, new Toggle() {
                public boolean get() {
                    return LokiPrefs.debug(SettingsActivity.this);
                }

                public void set(boolean on) {
                    LokiPrefs.setDebug(SettingsActivity.this, on);
                }
            });
        }
        page.act("Copy report", "Puts the report on the clipboard, to paste into a GitHub issue or a chat. " +
                "Links and IDs are stripped. Nothing is saved to a file.",
                this::copyDiagnosticReport);
        page.act("Share report", "Sends the report to WhatsApp, Gmail, Telegram or any other app.",
                this::shareDiagnosticReport);
        page.act("Save report to file", "Writes the full report - the whole log and the app's own warnings - to "
                + "Downloads/Loki Patches, keeping this app's newest 10 reports. Nothing is cut to fit a paste.",
                this::saveDiagnosticReport);
        page.act("Clear log", "Deletes the saved log.", this::clearDiagnosticLog);
        return page;
    }

    private Page general() {
        Page page = new Page("General", IconDrawable.GEAR);
        if (launcherAlias() != null) {
            page.toggle("Show in the app drawer", "Adds a " + BRAND + " icon to your app list. Off by default; " +
                    "the menu is always inside the app and on a long press of its icon.", new Toggle() {
                public boolean get() {
                    return drawerIconOn();
                }

                public void set(boolean on) {
                    setDrawerIcon(on);
                }
            });
        }
        if (linkedIn && Settings.isGmsCoreSupportIncluded()) {
            page.sw(Settings.GMS_CORE_BATTERY_REMINDER, true, "microG RE battery reminder",
                    "Reminds you when Android limits microG RE in the background. Notifications and Google sign-in "
                            + "go through microG RE, so they can arrive late or fail while it is limited.");
            page.rows.get(page.rows.size() - 1).restart = false;
        }
        if (linkedIn) {
            page.shown("Language", () -> languageNames()[languageIndex()], this::chooseLanguage, YES);
        }
        return page;
    }

    // endregion

    // Palette, fixed once per screen.

    private boolean dark;
    private int background, surface, divider, ink, inkMuted, accent;

    private List<Page> pages;
    /** True inside LinkedIn; every other app gets the same screen with its own pages. */
    boolean linkedIn;
    /** Page on screen, or {@code null} for the page list. */
    private Page openPage;
    /** "About" or "Credits" while that page fills the screen, otherwise null. */
    private String cardPage;
    private boolean searching;
    private String query = "";

    private TextView titleView;
    private EditText searchField;
    private ImageButton searchButton;
    private LinearLayout content;
    private ScrollView scroll;

    // Where each screen was left scrolled. Every app shares this screen, and every visit
    // used to start at the top: going back from a page (or About) threw away the position the user had
    // scrolled to. Keyed by screen (see screenKey), so a page also reopens where it was left.
    private final Map<String, Integer> scrollOffsets = new HashMap<>();

    /** The screen currently drawn: the page list, one page, About, Credits or the search results. */
    private String screenKey() {
        if (searching) return "search";
        if (cardPage != null) return "card:" + cardPage;
        if (openPage != null) return "page:" + openPage.title;
        return "home";
    }

    /** State change to another screen: remember this one's position, draw the next, restore its own. */
    private void navigate(Runnable change) {
        scrollOffsets.put(screenKey(), scroll.getScrollY());
        change.run();
        render();
    }
    private View restartBanner;

    // region Called from other classes

    /**
     * Recolours the buttons of a dialog that opens over one of LinkedIn's own screens, where the inherited theme
     * can leave button text invisible. The dialog gets a panel and plain text buttons in the accent colour, so
     * it reads the same under every phone maker's theme.
     */
    static void tintButtons(AlertDialog dialog, Context context) {
        Configuration config = context.getResources().getConfiguration();
        boolean phoneInNightMode = (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        boolean lightOnDark = showsLightText(dialog.getContext(), phoneInNightMode);
        int tint = MaterialYou.settingsAccent(lightOnDark, lightOnDark ? ACCENT_DARK : ACCENT_LIGHT);
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(lightOnDark ? 0xFF1E1F22 : 0xFFFFFFFF);
            panel.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24,
                    context.getResources().getDisplayMetrics()));
            window.setBackgroundDrawable(panel);
        }
        int[] buttons = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL};
        for (int which : buttons) {
            android.widget.Button button = dialog.getButton(which);
            if (button == null) continue;
            button.setBackgroundColor(0x00000000);
            button.setTextColor(tint);
            button.setAllCaps(false);
            button.setTypeface(Typeface.DEFAULT_BOLD);
        }
    }

    /**
     * Whether that theme paints light text, and so needs a dark panel behind it. LinkedIn's own screens may be
     * light while the phone is in dark mode, so the answer comes from the resolved text colour, not the device.
     */
    private static boolean showsLightText(Context context, boolean fallback) {
        TypedValue resolved = new TypedValue();
        if (!context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, resolved, true)) return fallback;
        int color;
        if (resolved.resourceId != 0) {
            color = context.getColorStateList(resolved.resourceId).getDefaultColor();
        } else if (resolved.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && resolved.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            color = resolved.data;
        } else {
            return fallback;
        }
        double brightness = (0.299 * ((color >> 16) & 0xFF) + 0.587 * ((color >> 8) & 0xFF)
                + 0.114 * (color & 0xFF)) / 255;
        return brightness > 0.5;
    }

    private AlertDialog tinted(AlertDialog dialog) {
        tintButtons(dialog, this);
        return dialog;
    }

    static void open(Context context) {
        Intent intent = new Intent(context, SettingsActivity.class);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    /** {patch name, applied}, in the order Morphe Manager lists the patches. */
    static Object[][] patches() {
        return new Object[][]{
                entry("Hide ads", Settings.isHideAdsIncluded()),
                entry("Hide promoted jobs", Settings.isHidePromotedJobsIncluded()),
                entry("Hide suggested posts", Settings.isHideSuggestedIncluded()),
                entry("Hide Premium upsells", Settings.isHidePremiumIncluded()),
                entry("Feed filters", Settings.isFeedFiltersIncluded()),
                entry("Disable double-tap like", Settings.isDisableDoubleTapLikeIncluded()),
                entry("Disable screenshot share sheet", Settings.isDisableScreenshotSheetIncluded()),
                entry("Expand posts", Settings.isExpandPostsIncluded()),
                entry("Copy text", Settings.isCopyTextIncluded()),
                entry("Keep feed on reopen", Settings.isKeepFeedIncluded()),
                entry("Post menu items", Settings.isPostMenuIncluded()),
                entry("Tap to hide in viewers", Settings.isViewerTapToHideIncluded()),
                entry("Swipe between feeds", Settings.isSwipeFeedsIncluded()),
                entry("Hide the My Network tab", Settings.isHideTabsIncluded()),
                entry("Hide the Jobs tab", Settings.isHideTabsIncluded()),
                entry("Hide the More tab", Settings.isHideTabsIncluded()),
                entry("Anonymous profile viewing", Settings.isAnonymousProfileViewingIncluded()),
                entry("Download media", Settings.isDownloadMediaIncluded()),
                entry("Messaging", Settings.isMessagingIncluded()),
                entry("Open links directly", Settings.isOpenLinksDirectlyIncluded()),
                entry("Sanitize share links", Settings.isSanitizeShareLinksIncluded()),
                entry("Block tracking", Settings.isBlockTrackingIncluded()),
                entry("Remove gaps and dividers", Settings.isRemoveGapsAndDividersIncluded()),
                entry("Material You", Settings.isMaterialYouIncluded()),
                entry("GmsCore support", Settings.isGmsCoreSupportIncluded()),
        };
    }

    private static Object[] entry(String name, boolean applied) {
        return new Object[]{name, applied};
    }

    // endregion

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        linkedIn = getPackageName().startsWith("com.linkedin.android");
        // The top bar below carries the title; the window's own title bar would only repeat it.
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        ActionBar bar = getActionBar();
        if (bar != null) bar.hide();

        // An app with its own theme setting (MX Player) decides dark or light from it, not from the system. Only
        // that choice is taken: the colours stay Loki's own, pure black in the dark, the same in every app.
        boolean nightMode = HostPalette.dark(this);
        dark = nightMode;
        background = nightMode ? 0xFF000000 : 0xFFFFFFFF;
        surface = nightMode ? 0xFF161616 : 0xFFF2F4F5;
        divider = nightMode ? 0xFF2A2A2A : 0xFFE3E5E8;
        ink = nightMode ? 0xFFFFFFFF : 0xFF141414;
        inkMuted = nightMode ? 0xFFA6A6A6 : 0xFF5F6368;
        accent = nightMode ? ACCENT_DARK : ACCENT_LIGHT;
        int[] wallpaper = MaterialYou.settingsColors(nightMode);
        if (wallpaper != null) {
            background = wallpaper[0];
            surface = wallpaper[1];
            divider = wallpaper[2];
            accent = wallpaper[3];
        }
        if (nightMode && Settings.amoledBlack()) {
            // Pure black wins over the tinted dark surface Material You would paint.
            background = 0xFF000000;
            surface = 0xFF161616;
        }
        Window window = getWindow();
        window.setStatusBarColor(background);
        window.setNavigationBarColor(background);
        if (!dark) {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }

        pages = pages();
        setContentView(buildLayout());
        if (savedInstanceState != null) restoreScreen(savedInstanceState);
        render();
        // From the Move to free notification: straight to its progress page.
        if (savedInstanceState == null && getIntent() != null
                && "free".equals(getIntent().getStringExtra(app.loki.extension.PhotosFreeMoveService.OPEN_PAGE))) {
            openPhotosPage(FREE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        scrollOffsets.put(screenKey(), scroll.getScrollY());
        String[] keys = scrollOffsets.keySet().toArray(new String[0]);
        int[] values = new int[keys.length];
        for (int i = 0; i < keys.length; i++) values[i] = scrollOffsets.get(keys[i]);
        out.putString("loki.screen", screenKey());
        out.putStringArray("loki.scroll.keys", keys);
        out.putIntArray("loki.scroll.values", values);
    }

    /** Rebuild the remembered positions, and reopen the page that was open before the screen was recreated. */
    private void restoreScreen(Bundle saved) {
        String[] keys = saved.getStringArray("loki.scroll.keys");
        int[] values = saved.getIntArray("loki.scroll.values");
        if (keys != null && values != null) {
            for (int i = 0; i < keys.length && i < values.length; i++) scrollOffsets.put(keys[i], values[i]);
        }
        String screen = saved.getString("loki.screen");
        if (screen == null) return;
        if (screen.startsWith("page:")) {
            String title = screen.substring("page:".length());
            for (Page page : pages) {
                if (page.title.equals(title)) {
                    openPage = page;
                    return;
                }
            }
        } else if (screen.startsWith("card:")) {
            cardPage = screen.substring("card:".length());
        }
    }

    private View buildLayout() {
        content = column();
        // Room at the bottom so the last row can scroll clear of the restart banner.
        content.setPadding(0, 0, 0, dp(96));
        scroll = scrolling(content);

        LinearLayout top = column();
        top.addView(buildTopBar());
        top.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout root = pageFrame();
        root.addView(top);
        restartBanner = buildRestartBanner();
        root.addView(restartBanner);
        return root;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (searching) {
            setSearching(false);
        } else if ("Credits".equals(cardPage)) {
            navigate(() -> cardPage = "About");
        } else if (cardPage != null) {
            navigate(() -> cardPage = null);
        } else if (openPage != null) {
            navigate(() -> openPage = null);
        } else {
            super.onBackPressed();
        }
    }

    /**
     * Apps targeting Android 16 never get onBackPressed(): the back gesture goes to the OnBackInvokedDispatcher
     * and, with nothing registered, closes the screen. While a page, About or search is open a callback is
     * registered that steps back one level; on the page list it is removed so back leaves as usual.
     */
    private Object backCallback;

    private void updateBackCallback() {
        if (Build.VERSION.SDK_INT < 33) return;
        boolean nested = searching || openPage != null || cardPage != null;
        android.window.OnBackInvokedDispatcher dispatcher = getOnBackInvokedDispatcher();
        if (nested && backCallback == null) {
            android.window.OnBackInvokedCallback callback = this::onBackPressed;
            dispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            backCallback = callback;
        } else if (!nested && backCallback != null) {
            dispatcher.unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) backCallback);
            backCallback = null;
        }
    }

    // region Drawing

    private void render() {
        updateBackCallback();
        titleView.setVisibility(searching ? View.GONE : View.VISIBLE);
        searchField.setVisibility(searching ? View.VISIBLE : View.GONE);
        if (!searching) {
            titleView.setText(cardPage != null ? tr(cardPage)
                    : openPage == null ? BRAND : tr(openPage.title));
        }
        // Search covers the settings rows; About and Credits have none, so the button goes.
        searchButton.setVisibility(cardPage != null ? View.GONE : View.VISIBLE);
        fill();
        restoreScroll(scrollOffsets.getOrDefault(screenKey(), 0));
    }

    /**
     * Scroll back to a remembered offset. The rows were just rebuilt, so the new range only exists after the next
     * layout pass; the second post re-applies the offset if the first ran before the content was measured.
     */
    private void restoreScroll(int offset) {
        scroll.post(() -> scroll.scrollTo(0, offset));
        scroll.post(() -> scroll.scrollTo(0, offset));
    }

    /** Redraw in place and stay at the same scroll offset, after a change made on this page. */
    private void refresh() {
        int offset = scroll.getScrollY();
        fill();
        scroll.post(() -> scroll.scrollTo(0, offset));
    }

    private void fill() {
        content.removeAllViews();
        if (searching) {
            drawResults();
        } else if (STORAGE.equals(cardPage)) {
            drawStorage();
        } else if (PICK.equals(cardPage)) {
            drawPick();
        } else if (LARGEST.equals(cardPage) || COPIES.equals(cardPage)) {
            drawSpace();
        } else if (FREE.equals(cardPage)) {
            drawFreeMove();
        } else if (GLASS.equals(cardPage)) {
            drawGlass();
        } else if (DAMAGED.equals(cardPage)) {
            drawDamaged();
        } else if ("About".equals(cardPage)) {
            drawAbout();
        } else if ("Credits".equals(cardPage)) {
            drawCredits();
        } else if (openPage == null) {
            drawPageList();
        } else if (openPage.applied != null) {
            drawStatus(openPage);
        } else {
            drawRows(openPage.rows, null);
        }
    }

    /** Patch status filter: 0 all, 1 on, 2 off, 3 not applied. */
    private int statusFilter;

    private static final int ON = 0;
    private static final int ALWAYS = 1;
    private static final int OFF = 2;
    private static final int ABSENT = 3;
    /** Purple for a patch that is in the app but switched off: apart from the teal of on and the grey of absent. */
    private int offColor() {
        return dark ? 0xFFC88AD6 : 0xFF7B1FA2;
    }

    /** A patch for Patch status: its state, and how many switches it has and how many of them are on. */
    private static final class Status {
        final String name;
        final int state;
        final int switches;
        final int on;

        Status(String name, int state, int switches, int on) {
            this.name = name;
            this.state = state;
            this.switches = switches;
            this.on = on;
        }
    }

    /** Reads the live value of every switch that belongs to the patch. A patch with no switch is always on. */
    private Status statusOf(String name, boolean applied) {
        if (!applied) return new Status(name, ABSENT, 0, 0);
        String[] keys = linkedIn ? PatchSwitches.linkedIn(name) : new String[0];
        String title = linkedIn ? null : PatchSwitches.host(name);
        int switches = 0;
        int on = 0;
        for (Page page : pages) {
            for (Row row : page.rows) {
                boolean mine;
                if (row.toggle != null) {
                    mine = title != null && title.equals(row.title);
                } else {
                    mine = row.pref != null && Arrays.asList(keys).contains(row.pref);
                }
                if (!mine) continue;
                switches++;
                if (row.toggle != null ? row.toggle.get() : Settings.get(row.pref, row.fallback)) on++;
            }
        }
        if (switches == 0) return new Status(name, ALWAYS, 0, 0);
        return new Status(name, on > 0 ? ON : OFF, switches, on);
    }

    /** Patch status: how many patches are on right now, filter chips, then a card per patch with what it does. */
    private void drawStatus(Page page) {
        List<Status> all = new ArrayList<>();
        for (String name : page.applied) all.add(statusOf(name, true));
        for (String name : page.notApplied) all.add(statusOf(name, false));
        int total = all.size();
        int[] count = new int[4];
        for (Status status : all) count[status.state]++;
        int running = count[ON] + count[ALWAYS];

        LinearLayout summary = column();
        summary.setPadding(dp(20), dp(16), dp(20), dp(18));
        summary.setBackground(rounded(surface, 20));
        LinearLayout figures = new LinearLayout(this);
        figures.setOrientation(LinearLayout.HORIZONTAL);
        figures.setGravity(Gravity.BOTTOM);
        figures.addView(label(String.valueOf(running), 34, ink, true));
        TextView of = label(f("of %1$s patches on", total), 15, inkMuted, false);
        of.setPadding(dp(8), 0, 0, dp(5));
        figures.addView(of);
        summary.addView(figures);
        StringBuilder rest = new StringBuilder();
        if (count[OFF] > 0) rest.append(f("%1$s off", count[OFF]));
        if (count[ABSENT] > 0) {
            if (rest.length() > 0) rest.append("  \u00B7  ");
            rest.append(f("%1$s not applied", count[ABSENT]));
        }
        if (rest.length() > 0) {
            TextView line = label(rest.toString(), 14, inkMuted, false);
            line.setPadding(0, dp(2), 0, 0);
            summary.addView(line);
        }
        if (total > 0) {
            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            GradientDrawable track = new GradientDrawable();
            track.setCornerRadius(dp(6));
            track.setColor((inkMuted & 0x00FFFFFF) | 0x40000000);
            bar.setBackground(track);
            bar.setClipToOutline(true);
            View done = new View(this);
            done.setBackgroundColor(accent);
            bar.addView(done, new LinearLayout.LayoutParams(0, dp(12), (float) running));
            View off = new View(this);
            off.setBackgroundColor(offColor());
            bar.addView(off, new LinearLayout.LayoutParams(0, dp(12), (float) count[OFF]));
            bar.addView(new View(this), new LinearLayout.LayoutParams(0, dp(12), (float) count[ABSENT]));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(12));
            barParams.topMargin = dp(12);
            summary.addView(bar, barParams);
        }
        LinearLayout.LayoutParams summaryParams = wide();
        summaryParams.setMargins(dp(16), dp(8), dp(16), dp(4));
        summary.setLayoutParams(summaryParams);
        content.addView(summary);

        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(dp(16), dp(10), dp(16), dp(6));
        chips.addView(statusChip(tr("All") + " " + total, 0));
        chips.addView(statusChip(tr("On") + " " + running, 1));
        chips.addView(statusChip(tr("Off") + " " + count[OFF], 2));
        chips.addView(statusChip(tr("Not applied") + " " + count[ABSENT], 3));
        content.addView(chips);

        boolean shown = false;
        for (Status status : all) {
            boolean keep = statusFilter == 0
                    || (statusFilter == 1 && (status.state == ON || status.state == ALWAYS))
                    || (statusFilter == 2 && status.state == OFF)
                    || (statusFilter == 3 && status.state == ABSENT);
            if (!keep) continue;
            content.addView(statusCard(status));
            shown = true;
        }
        if (!shown) {
            TextView none = label(tr("Nothing here."), 15, inkMuted, false);
            none.setPadding(dp(20), dp(16), dp(20), dp(16));
            content.addView(none);
        }
        if ((statusFilter == 0 || statusFilter == 3) && count[ABSENT] > 0) {
            TextView hint = label("To add the ones that are not applied, patch the app again in Morphe Manager "
                    + "with them ticked.", 13, inkMuted, false);
            hint.setPadding(dp(20), dp(6), dp(20), dp(16));
            content.addView(hint);
        }
    }

    private View statusChip(String text, int which) {
        boolean on = statusFilter == which;
        TextView chip = label(text, 14, on ? background : ink, false);
        chip.setPadding(dp(12), dp(7), dp(12), dp(7));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(40));
        if (on) shape.setColor(accent);
        else shape.setStroke(dp(1), divider);
        chip.setBackground(shape);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(6);
        chip.setLayoutParams(params);
        chip.setOnClickListener(v -> {
            statusFilter = which;
            refresh();
        });
        return chip;
    }

    private View statusCard(Status status) {
        int tone = status.state == OFF ? offColor() : status.state == ABSENT ? inkMuted : accent;
        String word = status.state == ON ? "On" : status.state == ALWAYS ? "Applied"
                : status.state == OFF ? "Off" : "Not applied";
        LinearLayout card = column();
        card.setPadding(dp(16), dp(13), dp(16), dp(14));
        card.setBackground(rounded(surface, 20));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(label(status.name, 16, status.state == ABSENT ? inkMuted : ink, true), weightOne());
        TextView pill = label(tr(word), 12, tone, true);
        pill.setPadding(dp(10), dp(3), dp(10), dp(3));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(40));
        shape.setColor((tone & 0x00FFFFFF) | (status.state == ALWAYS ? 0x1F000000 : 0x2E000000));
        pill.setBackground(shape);
        top.addView(pill);
        card.addView(top);
        String line = PatchBlurbs.of(status.name);
        if (status.switches > 1) {
            line = f("%1$s of %2$s switches on.", status.on, status.switches) + (line.isEmpty() ? "" : " " + line);
        }
        if (!line.isEmpty()) {
            TextView blurb = label(line, 13, inkMuted, false);
            blurb.setPadding(0, dp(4), 0, 0);
            card.addView(blurb);
        }
        LinearLayout.LayoutParams params = wide();
        params.setMargins(dp(16), dp(5), dp(16), dp(5));
        card.setLayoutParams(params);
        return card;
    }

    private void drawPageList() {
        content.addView(homeHeader());
        for (int i = 0; i < pages.size(); i++) {
            Page page = pages.get(i);
            if (i == firstStandardPage && i > 0) content.addView(sectionGap());
            content.addView(navRow(page.icon, page.title, v -> navigate(() -> openPage = page)));
        }
        content.addView(navRow(IconDrawable.INFO, "About", v -> showAbout()));
    }


    /**
     * The Loki mark in the header and the About card. The app's own icon was used from 3.0 so the screen said which
     * app it was running in, but it is the host's mark, not ours - and on a device whose launcher shows a contact
     * photo it reads as a stranger's face at the top of our screen.
     */
    private android.graphics.drawable.Drawable lokiMark() {
        int id = getResources().getIdentifier("loki_logo", "drawable", getPackageName());
        if (id == 0) id = getResources().getIdentifier("loki_patches_icon", "drawable", getPackageName());
        if (id != 0) return getDrawable(id);
        return getApplicationInfo().loadIcon(getPackageManager());
    }

    /** Brand card at the top of the page list: the Loki mark, name, author, version and the update state. */
    private View homeHeader() {
        LinearLayout card = column();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        card.setBackground(bordered());

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(lokiMark());
        card.addView(icon, square(64));
        card.addView(placed(label(BRAND, 24, ink, true), Gravity.CENTER, 10, 0));
        card.addView(placed(label(f("Made by %1$s", AUTHOR), 15, accent, false), Gravity.CENTER, 2, 0));
        card.addView(placed(label(BRAND + " " + version() + "  •  " + appName() + " " + appVersion(), 13,
                inkMuted, false), Gravity.CENTER, 4, 0));
        TextView state = placed(label("Checking for updates…", 14, accent, true), Gravity.CENTER, 10, 0);
        card.addView(state);
        UpdateChecker.check((status, latest) -> {
            switch (status) {
                case UPDATE_AVAILABLE:
                    state.setText(f("Update available: %1$s", latest));
                    break;
                case UP_TO_DATE:
                    state.setText(tr("Up to date"));
                    break;
                case NO_RELEASE:
                    state.setText(tr("No stable release yet"));
                    break;
                default:
                    state.setText(tr("Can't check for updates"));
                    break;
            }
        });
        card.setOnClickListener(v -> showAbout());
        card.setForeground(ripple(false));

        LinearLayout.LayoutParams params = wide();
        params.setMargins(dp(16), dp(8), dp(16), dp(12));
        card.setLayoutParams(params);
        return card;
    }

    /** Space between the app's own pages and the standard ones. */
    private View sectionGap() {
        View line = hairline();
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) line.getLayoutParams();
        params.setMargins(dp(24), dp(8), dp(24), dp(8));
        return line;
    }

    /** Rows in order; with {@code fromPages}, each row carries the name of the page it came from. */
    private void drawRows(List<Row> rows, List<String> fromPages) {
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            String pageName = fromPages == null ? null : fromPages.get(i);
            boolean isSwitch = row.pref != null;
            content.addView(isSwitch ? switchRow(row, pageName) : infoRow(row, pageName));
        }
    }

    private void drawResults() {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Row> hits = new ArrayList<>();
        List<String> origins = new ArrayList<>();
        for (Page page : pages) {
            for (Row row : page.rows) {
                String haystack = (tr(row.title) + " "
                        + (row.note == null ? "" : tr(row.note)) + " "
                        + tr(page.title)).toLowerCase(Locale.ROOT);
                if (needle.isEmpty() || haystack.contains(needle)) {
                    hits.add(row);
                    origins.add(page.title);
                }
            }
        }
        if (hits.isEmpty()) {
            TextView empty = label("No matching settings.", 15, inkMuted, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(24), dp(48), dp(24), 0);
            content.addView(empty);
            return;
        }
        drawRows(hits, origins);
    }

    // endregion

    // region Header and rows

    private View buildTopBar() {
        LinearLayout bar = strip(4, 6, 4, 6);

        ImageButton back = iconButton(IconDrawable.ARROW_BACK, "Back");
        back.setOnClickListener(v -> onBackPressed());
        bar.addView(back);

        titleView = label(BRAND, 22, ink, true);
        titleView.setPadding(dp(12), 0, 0, 0);
        bar.addView(titleView, weightOne());

        searchField = new EditText(this);
        searchField.setHint(tr("Search settings"));
        searchField.setSingleLine(true);
        searchField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchField.setTextColor(ink);
        searchField.setHintTextColor(inkMuted);
        searchField.setBackground(null);
        searchField.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        searchField.setVisibility(View.GONE);
        searchField.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            public void afterTextChanged(Editable s) {
                query = s.toString();
                if (searching) fill();
            }
        });
        bar.addView(searchField, weightOne());

        searchButton = iconButton(IconDrawable.SEARCH, "Search");
        searchButton.setOnClickListener(v -> setSearching(!searching));
        bar.addView(searchButton);
        return bar;
    }

    private void setSearching(boolean on) {
        // Leaving or entering search is a screen change too: keep the list's position for when search closes.
        scrollOffsets.put(screenKey(), scroll.getScrollY());
        searching = on;
        searchButton.setImageDrawable(new IconDrawable(on ? IconDrawable.CLOSE : IconDrawable.SEARCH, ink));
        InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (!on) {
            keyboard.hideSoftInputFromWindow(searchField.getWindowToken(), 0);
            render();
            return;
        }
        query = "";
        searchField.setText("");
        render();
        searchField.requestFocus();
        keyboard.showSoftInput(searchField, InputMethodManager.SHOW_IMPLICIT);
    }

    /** Main-list entry: page icon, then its name. */
    private View navRow(String icon, String title, View.OnClickListener tap) {
        LinearLayout row = strip(24, 20, 24, 20);
        row.setOnClickListener(tap);
        row.addView(glyph(icon, ink, 26));
        TextView name = label(title, 18, ink, false);
        name.setPadding(dp(28), 0, 0, 0);
        row.addView(name);
        return row;
    }

    private View switchRow(Row row, String pageName) {
        LinearLayout line = strip(24, 16, 20, 16);
        line.addView(texts(row.title, row.note, pageName, null), weightOne());

        Switch toggle = new Switch(this);
        toggle.setChecked(row.toggle != null ? row.toggle.get() : Settings.get(row.pref, row.fallback));
        int[][] states = {{android.R.attr.state_checked}, {}};
        toggle.setThumbTintList(new ColorStateList(states, new int[]{accent, dark ? 0xFFB0B0B0 : 0xFFFFFFFF}));
        toggle.setTrackTintList(new ColorStateList(states, new int[]{
                (accent & 0x00FFFFFF) | 0x80000000, dark ? 0xFF474747 : 0xFFBDBDBD}));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            if (row.toggle != null) {
                row.toggle.set(checked);
            } else {
                Settings.set(row.pref, checked);
            }
            if (row.restart) showRestartBanner();
            if (row.afterwards != null) row.afterwards.run();
        });
        line.addView(toggle);
        // The whole row toggles; the switch itself keeps its own listener.
        line.setOnClickListener(v -> toggle.toggle());
        return line;
    }

    private View infoRow(Row row, String pageName) {
        LinearLayout line = strip(24, 16, 20, 16);
        String current = row.live.text();
        if (row.open == null) {
            // Nothing to open, so the current value is the whole message and is painted as such.
            line.addView(texts(row.title, current, pageName, accent), weightOne());
            line.setBackground(null);
            return line;
        }
        line.addView(texts(row.title, current, pageName, null), weightOne());
        ImageView chevron = glyph(IconDrawable.CHEVRON_RIGHT, inkMuted, 24);
        line.addView(chevron);
        boolean usable = row.usable == null || row.usable.ok();
        line.setEnabled(usable);
        line.setAlpha(usable ? 1f : 0.45f);
        line.setOnClickListener(v -> row.open.run());
        return line;
    }

    /**
     * Text block of a row: optional page label, title, optional second line.
     *
     * @param secondLineColor accent for a read-only value, {@code null} for the muted colour.
     */
    private LinearLayout texts(String title, String secondLine, String pageName, Integer secondLineColor) {
        LinearLayout block = column();
        if (pageName != null) {
            TextView page = label(tr(pageName).toUpperCase(Locale.ROOT), 11, accent, true);
            page.setLetterSpacing(0.06f);
            block.addView(page);
        }
        block.addView(label(title, 17, ink, false));
        if (secondLine != null) {
            TextView text = label(secondLine, 14, secondLineColor == null ? inkMuted : secondLineColor, false);
            text.setPadding(0, dp(3), dp(12), 0);
            block.addView(text);
        }
        return block;
    }

    // endregion

    // region About and its dialogs

    private void showAbout() {
        navigate(() -> cardPage = "About");
    }

    private void drawAbout() {
        LinearLayout card = cardShell(28, 24, true);

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(lokiMark());
        card.addView(icon, square(88));

        card.addView(placed(label(BRAND, 26, ink, true), Gravity.CENTER, 16, 4));
        card.addView(placed(label("Loki Patches  •  built for Morphe", 14, inkMuted, false),
                Gravity.CENTER, 0, 20));

        // Update box: shows this build until the GitHub check answers, then the answer.
        LinearLayout update = column();
        update.setGravity(Gravity.CENTER_HORIZONTAL);
        update.setPadding(dp(20), dp(16), dp(20), dp(16));
        update.setBackground(bordered());
        TextView updateTitle = placed(label("Checking for updates…", 17, accent, true), Gravity.CENTER, 0, 0);
        update.addView(updateTitle);
        TextView updateBody = placed(label(f("Installed: %1$s %2$s", BRAND,
                version()), 15, inkMuted, false), Gravity.CENTER, 6, 0);
        update.addView(updateBody);
        card.addView(update, wide());
        String thisBuild = BRAND + " " + version() + "  •  " + appName() + " " + appVersion()
                + "\n" + f("Made by %1$s", AUTHOR);
        UpdateChecker.check((status, latest) -> {
            switch (status) {
                case UPDATE_AVAILABLE:
                    updateTitle.setText(tr("Update available"));
                    updateBody.setText(f("Installed version: %1$s.\n\nNewer version: %2$s\n\nPatch %3$s again in Morphe " +
                                              "Manager to update.",
                            version(), latest, appName()));
                    break;
                case UP_TO_DATE:
                    updateTitle.setText(tr("Up to date"));
                    updateBody.setText(thisBuild);
                    break;
                case NO_RELEASE:
                    updateTitle.setText(tr("No stable release yet"));
                    updateBody.setText(thisBuild + "\n\n"
                            + tr("GitHub has no stable release to compare against yet."));
                    break;
                default:
                    updateTitle.setText(tr("Can't connect"));
                    updateBody.setText(thisBuild + "\n\n"
                            + tr("Couldn't reach GitHub. Check your connection and reopen this page."));
                    break;
            }
        });

        card.addView(sectionTitle("Official links"));
        LinearLayout links = column();
        links.setBackground(bordered());
        String repo = "https://github.com/" + UpdateChecker.REPO;
        link(links, IconDrawable.CODE, "GitHub", () -> openUrl(repo));
        link(links, IconDrawable.HISTORY, "Changelog", () -> openUrl(repo + "/releases"));
        link(links, IconDrawable.BUG, "Report a bug", () -> openUrl(repo + "/issues/new/choose"));
        link(links, IconDrawable.PEOPLE, "Credits", () -> navigate(() -> cardPage = "Credits"));
        card.addView(links, wide());

        card.addView(placed(label(f("%1$s is not made by %2$s and is not part of the Morphe project.",
                BRAND, appName()), 12, inkMuted, false), Gravity.CENTER, 16, 0));

        showCard(card);
    }

    private void drawCredits() {
        LinearLayout card = titledCard(null, f("Who made %1$s possible.", BRAND));
        card.addView(credit(IconDrawable.PEOPLE, AUTHOR, f("Creator of %1$s", BRAND),
                "github.com/lokesh-sparrow", "https://github.com/lokesh-sparrow"));
        card.addView(credit(IconDrawable.CODE, "Morphe", "The patcher engine, Morphe Manager and the patch template",
                "morphe.software", MORPHE_WEBSITE));
        card.addView(credit(IconDrawable.INFO, appName(),
                f("The app being patched. %1$s has no connection to %2$s.", BRAND, appName()), null, null));
        showCard(card);
    }

    private View credit(String icon, String title, String role, String linkLabel, String url) {
        LinearLayout card = stripPlain(18, 16, 14, 16);
        card.setBackground(bordered());
        card.addView(glyph(icon, accent, 28));

        LinearLayout words = column();
        words.setPadding(dp(18), 0, dp(8), 0);
        words.addView(label(title, 17, ink, true));
        TextView roleView = label(role, 14, inkMuted, false);
        roleView.setPadding(0, dp(2), 0, 0);
        words.addView(roleView);
        if (linkLabel != null) {
            TextView address = label(linkLabel, 13, accent, false);
            address.setPadding(0, dp(4), 0, 0);
            words.addView(address);
        }
        card.addView(words, weightOne());

        if (url != null) {
            card.addView(glyph(IconDrawable.CHEVRON_RIGHT, accent, 24));
            card.setOnClickListener(v -> openUrl(url));
            card.setForeground(ripple(false));
        }
        LinearLayout.LayoutParams params = wide();
        params.topMargin = dp(10);
        card.setLayoutParams(params);
        return card;
    }

    /** Page with an optional centred title and a subtitle under it; the frame the About pages share. */
    private LinearLayout titledCard(String title, String subtitle) {
        LinearLayout card = cardShell(24, 24, false);
        if (title != null) card.addView(placed(label(title, 24, ink, true), Gravity.CENTER, 0, 0), wide());
        card.addView(placed(label(subtitle, 14, inkMuted, false), Gravity.CENTER, 4, 16), wide());
        return card;
    }

    /**
     * Puts an About page into the screen itself, edge to edge like every settings page. It used to open as a
     * dialog, which Android sizes to a fraction of the screen width.
     */
    private void showCard(LinearLayout card) {
        card.setBackground(null);
        content.addView(card, wide());
    }

    private TextView sectionTitle(String title) {
        return placed(label(title, 18, ink, true), Gravity.CENTER, 24, 12);
    }

    private void link(LinearLayout links, String icon, String title, Runnable tap) {
        if (links.getChildCount() > 0) links.addView(hairline());
        LinearLayout row = strip(18, 18, 14, 18);
        row.setOnClickListener(v -> tap.run());
        row.addView(glyph(icon, accent, 26));
        TextView caption = label(title, 18, ink, true);
        caption.setPadding(dp(20), 0, 0, 0);
        row.addView(caption, weightOne());
        row.addView(glyph(IconDrawable.CHEVRON_RIGHT, accent, 24));
        links.addView(row);
    }

    /** One pixel rule between two rows of a card. */
    private View hairline() {
        View line = new View(this);
        line.setBackgroundColor(divider);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.setMargins(dp(18), 0, dp(18), 0);
        line.setLayoutParams(params);
        return line;
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            toast("Can't open the link");
        }
    }

    // endregion

    // region Language

    /** "auto" first, then every language with a translation file, in languages.json order. */
    private static String[] languageCodes() {
        List<String> codes = new ArrayList<>();
        codes.add(I18n.LANGUAGE_AUTO);
        codes.addAll(Translations.LANGUAGES.keySet());
        return codes.toArray(new String[0]);
    }

    /** Names stay in their own language; only the automatic entry is translated. */
    private static String[] languageNames() {
        String[] codes = languageCodes();
        String[] names = new String[codes.length];
        names[0] = I18n.tr("Automatic (device language)");
        for (int i = 1; i < codes.length; i++) names[i] = Translations.LANGUAGES.get(codes[i]);
        return names;
    }

    private int languageIndex() {
        int index = Arrays.asList(languageCodes()).indexOf(Settings.language());
        return Math.max(index, 0);
    }

    private void chooseLanguage() {
        String[] codes = languageCodes();
        tinted(ask("Language")
                .setSingleChoiceItems(languageNames(), languageIndex(), (dialog, which) -> {
                    Settings.setString(Settings.LANGUAGE, codes[which]);
                    dialog.dismiss();
                    // Every label is read again from the translations, so the pick applies at once.
                    recreate();
                })
                .show());
    }

    // endregion

    // region Backup and diagnostics

    private String diagnosticReport() {
        return shortReport();
    }

    /** What the clipboard gets: the newest lines only, short enough to paste. */
    private String shortReport() {
        return linkedIn ? Diagnostics.report(this) : LokiLog.report(this);
    }

    /** What a file gets: nothing cut. */
    private String fullReport() {
        return linkedIn ? Diagnostics.report(this, true) : LokiLog.report(this, true);
    }

    /** Keeps a copy on disk, so a report outlives the clipboard, the log and an app update. */
    private String saveReportCopy() {
        return app.loki.extension.ReportFiles.save(this, appName(), getPackageName(), fullReport());
    }

    /** Clipboard only; Save report is the separate button that writes a file. */
    private void copyDiagnosticReport() {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText(BRAND, shortReport()));
            toast("Report copied — paste it into your bug report.");
        } catch (Exception e) {
            toast("Couldn't copy the report");
        }
    }

    private void shareDiagnosticReport() {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, BRAND + " diagnostic report");
            send.putExtra(Intent.EXTRA_TEXT, diagnosticReport());
            startActivity(Intent.createChooser(send, tr("Share report")));
        } catch (Exception e) {
            toast("Couldn't share the report");
        }
    }

    /** Saves the full report straight to Downloads/Loki Patches; the picker only when that is refused. */
    private void saveDiagnosticReport() {
        String where = saveReportCopy();
        if (where != null) {
            toast("Report saved to " + where);
            return;
        }
        String app = appName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        String time = new SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.ROOT).format(new Date());
        Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        save.addCategory(Intent.CATEGORY_OPENABLE);
        save.setType("text/plain");
        save.putExtra(Intent.EXTRA_TITLE, "loki-" + app + "-report-" + time + ".txt");
        try {
            startActivityForResult(save, REQUEST_SAVE_REPORT);
        } catch (Exception e) {
            toast("No app can save files on this phone");
        }
    }

    private void writeReport(Uri file) {
        try (java.io.OutputStream out = getContentResolver().openOutputStream(file, "wt")) {
            if (out == null) throw new IllegalStateException("no stream");
            String text = fullReport();
            out.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            toast("Report saved");
        } catch (Exception e) {
            toast("Couldn't save the report");
        }
    }

    private void clearDiagnosticLog() {
        if (linkedIn) {
            Diagnostics.clear();
        } else {
            LokiLog.clear(this);
        }
        toast("Diagnostic log cleared");
    }

    private static final int REQUEST_EXPORT = 0x4C01;
    private static final int REQUEST_IMPORT = 0x4C02;
    private static final int REQUEST_WORDS_BACKUP = 0x4C03;
    private static final int REQUEST_WORDS_RESTORE = 0x4C04;
    private static final int REQUEST_SAVE_REPORT = 0x4C05;
    private static final int REQUEST_TRASH_OLD = 0x4C06;
    /** Old files Android was already asked about on this screen, so each is asked once, not on every refresh. */
    private final java.util.Set<android.net.Uri> trashAsked = new java.util.HashSet<>();

    /** Gboard: the apps whose text boxes always get incognito; picked from the apps in the launcher. */
    void pickIncognitoApps() {
        PackageManager pm = getPackageManager();
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        java.util.TreeMap<String, String> byLabel = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (android.content.pm.ResolveInfo info : pm.queryIntentActivities(launcher, 0)) {
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            String label = String.valueOf(info.loadLabel(pm));
            byLabel.put(byLabel.containsKey(label) ? label + " (" + pkg + ")" : label, pkg);
        }
        String[] labels = byLabel.keySet().toArray(new String[0]);
        String[] pkgs = byLabel.values().toArray(new String[0]);
        java.util.Set<String> chosen = app.loki.extension.GboardIncognito.apps(this);
        boolean[] ticked = new boolean[pkgs.length];
        for (int i = 0; i < pkgs.length; i++) ticked[i] = chosen.contains(pkgs[i]);
        tinted(ask("Incognito in these apps")
                .setMultiChoiceItems(labels, ticked, (dialog, which, isChecked) -> ticked[which] = isChecked)
                .setPositiveButton(tr("Save"), (dialog, which) -> {
                    java.util.Set<String> apps = new java.util.HashSet<>();
                    for (int i = 0; i < pkgs.length; i++) if (ticked[i]) apps.add(pkgs[i]);
                    app.loki.extension.GboardIncognito.setApps(this, apps);
                    refresh();
                })
                .show());
    }

    // region Google Photos: Backup doctor and Storage audit (full pages, laid out like Patch status)

    /** Google Photos: one page for backup and storage, a picker for Move to free, and its progress page. */
    static final String STORAGE = "Backup & storage";
    static final String PICK = "Make photos free";
    static final String FREE = "Moving to free storage";
    static final String LARGEST = "Largest files on this phone";
    static final String COPIES = "Exact duplicates";
    private app.loki.extension.PhotosSpace.Result spaceData;
    private boolean spaceLoading;
    /** Ticked for removal from the phone (by file address). */
    private final java.util.Set<String> spacePicked = new java.util.LinkedHashSet<>();
    private int spaceShown = 30;
    /** Picked for Move to free (by dedup key). */
    private final java.util.Set<String> freePicked = new java.util.LinkedHashSet<>();
    private app.loki.extension.PhotosLibrary.Doctor doctorData;
    private app.loki.extension.PhotosLibrary.Audit auditData;
    private boolean photosLoading;
    private int pickShown = 30;
    private final java.util.Set<String> photosOpen = new java.util.HashSet<>();

    static final String GLASS = "Liquid Glass";

    void openGlassPage() {
        navigate(() -> cardPage = GLASS);
    }

    private void drawGlass() {
        android.widget.FrameLayout stage = new android.widget.FrameLayout(this);
        android.widget.ScrollView tiles = new android.widget.ScrollView(this) {
            @Override
            public boolean dispatchTouchEvent(android.view.MotionEvent event) {
                // A swipe on the preview scrolls the preview alone, not the page around it.
                getParent().requestDisallowInterceptTouchEvent(true);
                return super.dispatchTouchEvent(event);
            }
        };
        tiles.setNestedScrollingEnabled(false);
        LinearLayout grid = column();
        java.util.Random random = new java.util.Random(7);
        for (int row = 0; row < 14; row++) {
            LinearLayout line = new LinearLayout(this);
            for (int i = 0; i < 4; i++) {
                View tile = new View(this);
                GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{
                        0xFF000000 | random.nextInt(0xFFFFFF), 0xFF000000 | random.nextInt(0xFFFFFF)});
                tile.setBackground(fill);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(62), 1);
                p.setMargins(dp(1), dp(1), dp(1), dp(1));
                line.addView(tile, p);
            }
            grid.addView(line);
        }
        tiles.addView(grid);
        stage.addView(tiles, new android.widget.FrameLayout.LayoutParams(-1, -1));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(dp(5), dp(5), dp(5), dp(5));
        String[] names = getPackageName().startsWith("com.Splitwise")
                ? new String[]{"Groups", "Friends", "Activity", "Account"}
                : linkedIn ? new String[]{"Home", "Jobs", "Network", "Alerts"}
                : new String[]{"Photos", "Collections", "Create"};
        for (String name : names) {
            TextView tab = label(name, 13, ink, true);
            tab.setGravity(Gravity.CENTER);
            tab.setSingleLine(true);
            tab.setSelected(tabs.getChildCount() == 0);
            tab.setOnClickListener(v -> {
                for (int i = 0; i < tabs.getChildCount(); i++) tabs.getChildAt(i).setSelected(tabs.getChildAt(i) == v);
                v.invalidate();
            });
            tabs.addView(tab, new LinearLayout.LayoutParams(-2, dp(44)));
            int side = dp(names.length > 4 ? 5 : names.length > 3 ? 11 : 16);
            tab.setPadding(side, 0, side, 0);
        }
        android.widget.FrameLayout.LayoutParams bottom = new android.widget.FrameLayout.LayoutParams(-2, -2,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bottom.bottomMargin = dp(12);
        stage.addView(tabs, bottom);
        app.loki.extension.LokiGlass.attach(tabs, tabs);

        LinearLayout preview = photosCard();
        preview.setPadding(dp(8), dp(8), dp(8), dp(8));
        stage.setClipToOutline(true);
        stage.setBackground(rounded(background, 14));
        preview.addView(stage, new LinearLayout.LayoutParams(-1, dp(210)));
        content.addView(preview);
        // The preview stays in view while the controls scroll under it.
        preview.setTranslationZ(dp(2));
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) ->
                preview.setTranslationY(GLASS.equals(cardPage) ? Math.max(0, y) : 0));

        LinearLayout controls = photosCard();
        controls.addView(glassSwitch("Liquid Glass bar", app.loki.extension.LokiGlass.ON, tabs));
        LinearLayout head0 = stripPlain(0, 8, 0, 0);
        head0.addView(label("While scrolling", 15, ink, true), weightOne());
        controls.addView(head0);
        int chosen = app.loki.extension.LokiGlass.whileScrolling(this);
        String[] choices = {"Stay", "Shrink", "Hide"};
        TextView[] picks = new TextView[choices.length];
        for (int c = 0; c < choices.length; c++) {
            final int choice = c;
            picks[c] = photosButton(choices[c], c == chosen, () -> {
                app.loki.extension.LokiGlass.setWhileScrolling(this, choice);
                refresh();
            });
        }
        controls.addView(photosButtons(picks));
        controls.addView(photosMuted(chosen == 2 ? "Scroll down and the bar leaves the screen; scroll up to bring it back."
                : chosen == 1 ? "Scroll down and the bar keeps its icons only; scroll up for the words."
                : "The bar never changes."));
        int sliders = app.loki.extension.LokiGlass.SLIDERS.length;
        for (int at = 0; at < sliders; at++) {
            // Width and height, listed last, are shown first.
            final int i = (at + sliders - 2) % sliders;
            final int index = i;
            String[] slider = app.loki.extension.LokiGlass.SLIDERS[i];
            LinearLayout head = stripPlain(0, 10, 0, 0);
            head.addView(label(slider[1], 14, ink, false), weightOne());
            int now = app.loki.extension.LokiGlass.value(this, i);
            TextView shown = label(String.valueOf(now), 13, inkMuted, false);
            head.addView(shown);
            controls.addView(head);
            android.widget.SeekBar bar = new android.widget.SeekBar(this);
            bar.setMax(Integer.parseInt(slider[3]));
            bar.setProgress(now);
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
            bar.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));
            bar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(android.widget.SeekBar s, int value, boolean fromUser) {
                    if (!fromUser) return;
                    app.loki.extension.LokiGlass.put(SettingsActivity.this, index, value);
                    shown.setText(String.valueOf(value));
                    tabs.invalidate();
                }

                @Override
                public void onStartTrackingTouch(android.widget.SeekBar s) {
                }

                @Override
                public void onStopTrackingTouch(android.widget.SeekBar s) {
                }
            });
            controls.addView(bar, new LinearLayout.LayoutParams(-1, dp(36)));
        }
        controls.addView(photosButtons(photosButton("Reset to default", false, () -> {
            app.loki.extension.LokiGlass.reset(this);
            refresh();
        })));
        content.addView(controls);
    }

    private View glassSwitch(String name, String key, View bar) {
        LinearLayout row = stripPlain(0, 6, 0, 6);
        row.addView(label(name, 15, ink, true), weightOne());
        Switch toggle = new Switch(this);
        toggle.setChecked(app.loki.extension.LokiSwitches.get(this, key));
        toggle.setOnCheckedChangeListener((v, on) -> {
            app.loki.extension.LokiSwitches.set(this, key, on);
            bar.invalidate();
        });
        row.addView(toggle);
        return row;
    }

    void openPhotosPage(String which) {
        navigate(() -> cardPage = which);
        app.loki.extension.PhotosFreeMove.start(this);
        app.loki.extension.PhotosFreeMoveService.start(this);
        if (FREE.equals(which)) return;
        loadPhotos(false);
    }

    private void openSpace(String which) {
        navigate(() -> cardPage = which);
        spacePicked.clear();
        spaceShown = 30;
        spaceData = null;
        loadSpace();
    }

    private void loadSpace() {
        if (spaceLoading) return;
        spaceLoading = true;
        thumbTried.clear();
        new Thread(() -> {
            app.loki.extension.PhotosSpace.Result result = app.loki.extension.PhotosSpace.read(getApplicationContext());
            runOnUiThread(() -> {
                spaceData = result;
                spaceLoading = false;
                // Copies start ticked, the one to keep does not.
                if (COPIES.equals(cardPage)) {
                    spacePicked.clear();
                    for (List<app.loki.extension.PhotosLibrary.Item> group : result.duplicates) {
                        for (int i = 1; i < group.size(); i++) spacePicked.add(group.get(i).dedupKey);
                    }
                }
                if (!isFinishing() && (LARGEST.equals(cardPage) || COPIES.equals(cardPage))) refresh();
            });
        }, "loki-space").start();
    }

    private void drawSpace() {
        boolean copies = COPIES.equals(cardPage);
        content.addView(photosHeader(spaceData == null ? "Reading this phone\u2026" : "On this phone", cardPage));
        app.loki.extension.PhotosSpace.Result data = spaceData;
        LinearLayout top = photosCard();
        if (data == null) {
            top.addView(photosMuted(copies ? "Comparing files. A large library takes a while." : "Reading file sizes."));
            content.addView(top);
            return;
        }
        if (data.error != null) {
            top.addView(photosMuted("Could not read the files: " + data.error));
            content.addView(top);
            return;
        }
        List<app.loki.extension.PhotosLibrary.Item> items = new ArrayList<>();
        if (copies) for (List<app.loki.extension.PhotosLibrary.Item> group : data.duplicates) items.addAll(group);
        else items.addAll(data.largest);
        long bytes = 0;
        List<app.loki.extension.PhotosLibrary.Item> picked = new ArrayList<>();
        for (app.loki.extension.PhotosLibrary.Item item : items) {
            if (!spacePicked.contains(item.dedupKey)) continue;
            picked.add(item);
            bytes += item.bytes;
        }
        top.addView(photosTitle(picked.size() + " ticked", app.loki.extension.PhotosLibrary.size(bytes), chargedColor(), false));
        top.addView(photosMuted(copies
                ? "These files are the same byte for byte. One of each is kept; the other copies are ticked."
                : "The biggest photos and videos on this phone."));
        top.addView(photosMuted("Removed files go to the phone's Trash for 30 days. Google Photos is not changed."));
        long total = bytes;
        top.addView(photosButtons(photosButton("Remove " + picked.size() + " from this phone", true,
                () -> removeFromPhone(picked, data, total))));
        content.addView(top);

        LinearLayout list = photosCard();
        if (items.isEmpty()) list.addView(photosMuted(copies ? "No two files are the same." : "No photos or videos found."));
        int show = Math.min(items.size(), spaceShown);
        for (int i = 0; i < show; i++) {
            app.loki.extension.PhotosLibrary.Item item = items.get(i);
            LinearLayout row = stripPlain(0, 0, 0, 0);
            android.widget.CheckBox box = new android.widget.CheckBox(this);
            box.setChecked(spacePicked.contains(item.dedupKey));
            box.setButtonTintList(ColorStateList.valueOf(accent));
            row.addView(box);
            String detail = (data.backedUp.contains(item.dedupKey) ? "Backed up" : "NOT backed up")
                    + " \u00b7 " + item.folder;
            row.addView(photosItem(item, detail, app.loki.extension.PhotosLibrary.size(item.bytes)), weightOne());
            View.OnClickListener toggle = v -> {
                if (!spacePicked.remove(item.dedupKey)) spacePicked.add(item.dedupKey);
                refresh();
            };
            box.setOnClickListener(toggle);
            row.getChildAt(1).setOnClickListener(toggle);
            list.addView(row, wide());
        }
        if (items.size() > show) {
            TextView more = label("Show " + Math.min(30, items.size() - show) + " more", 14, accent, true);
            more.setPadding(0, dp(8), 0, 0);
            more.setOnClickListener(v -> {
                spaceShown += 30;
                refresh();
            });
            list.addView(more);
        }
        content.addView(list);
        List<app.loki.extension.PhotosLibrary.Item> visible = new ArrayList<>(items.subList(0, show));
        boolean missing = false;
        for (app.loki.extension.PhotosLibrary.Item item : visible) {
            if (item.thumb == null && !thumbTried.contains(item.dedupKey)) missing = true;
        }
        if (missing) {
            for (app.loki.extension.PhotosLibrary.Item item : visible) thumbTried.add(item.dedupKey);
            String page = cardPage;
            new Thread(() -> {
                app.loki.extension.PhotosLibrary.thumbs(this, visible, visible.size());
                runOnUiThread(() -> {
                    if (page.equals(cardPage)) refresh();
                });
            }, "loki-space-thumbs").start();
        }
    }

    /** Android asks the user itself; a file Google Photos does not have is named in Loki's own question first. */
    private void removeFromPhone(List<app.loki.extension.PhotosLibrary.Item> picked,
            app.loki.extension.PhotosSpace.Result data, long bytes) {
        if (picked.isEmpty()) {
            toast("Tick at least one file");
            return;
        }
        if (android.os.Build.VERSION.SDK_INT < 30) {
            toast("Needs Android 11 or newer");
            return;
        }
        int only = 0;
        List<android.net.Uri> uris = new ArrayList<>();
        for (app.loki.extension.PhotosLibrary.Item item : picked) {
            if (!data.backedUp.contains(item.dedupKey)) only++;
            uris.add(item.uri);
        }
        int allCopies = 0;
        if (COPIES.equals(cardPage)) {
            for (List<app.loki.extension.PhotosLibrary.Item> group : data.duplicates) {
                boolean every = true;
                for (app.loki.extension.PhotosLibrary.Item item : group) every &= spacePicked.contains(item.dedupKey);
                if (every) allCopies++;
            }
        }
        ask("Remove " + picked.size() + " files?")
                .setMessage(app.loki.extension.PhotosLibrary.size(bytes) + " goes to the phone's Trash and is deleted after "
                        + "30 days."
                        + (allCopies > 0 ? "\n\nFor " + allCopies + " of them EVERY copy is ticked: none stays on the phone."
                        : "")
                        + (only > 0 ? "\n\n" + only + " of them are NOT backed up to Google Photos. After 30 days they are gone."
                        : ""))
                .setPositiveButton("Continue", (d, w) -> {
                    try {
                        startIntentSenderForResult(android.provider.MediaStore
                                .createTrashRequest(getContentResolver(), uris, true).getIntentSender(),
                                SPACE_TRASH, null, 0, 0, 0);
                    } catch (Throwable error) {
                        app.loki.extension.LokiLog.note("photos space: trash request failed: " + error);
                        toast("Android did not allow it");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static final int SPACE_TRASH = 7311;

    static final String DAMAGED = "Damaged videos";
    private app.loki.extension.PhotosDamaged.Result damagedData;
    private boolean damagedLoading;

    private void loadDamaged() {
        if (damagedLoading) return;
        damagedLoading = true;
        new Thread(() -> {
            app.loki.extension.PhotosDamaged.Result result =
                    app.loki.extension.PhotosDamaged.read(getApplicationContext());
            runOnUiThread(() -> {
                damagedData = result;
                damagedLoading = false;
                if (!isFinishing() && DAMAGED.equals(cardPage)) refresh();
            });
        }, "loki-damaged").start();
    }

    private void drawDamaged() {
        app.loki.extension.PhotosDamaged.Result data = damagedData;
        LinearLayout top = photosCard();
        if (data == null) {
            loadDamaged();
            top.addView(photosMuted("Checking your videos\u2026"));
            content.addView(top);
            return;
        }
        if (data.error != null) {
            top.addView(photosMuted("Could not check: " + data.error));
            content.addView(top);
            return;
        }
        top.addView(photosTitle(data.restorable.size() + " to restore", data.checked + (data.checked == 1 ? " video checked" : " videos checked"), inkMuted, false));
        top.addView(photosMuted(data.restorable.isEmpty()
                ? "No video has a smaller copy in your library with its original in Trash."
                : "These were replaced by a smaller copy, and the original is still in Trash. Restoring deletes "
                        + "nothing: you then have both, and the small copy is yours to delete. Restored originals count "
                        + "against your storage again."));
        if (!data.restorable.isEmpty()) {
            top.addView(photosButtons(photosButton("Restore " + data.restorable.size() + (data.restorable.size() == 1 ? " original" : " originals"), true,
                    () -> restoreDamaged(new ArrayList<>(data.restorable)))));
        }
        content.addView(top);
        if (data.restored > 0) {
            LinearLayout back = photosCard();
            back.addView(photosMuted(data.restored + (data.restored == 1 ? " small copy has" : " small copies have")
                    + " the original back in your library. You can delete the small one in Photos."));
            content.addView(back);
        }
        if (!data.restorable.isEmpty()) content.addView(damagedList(data.restorable, true));
        if (!data.small.isEmpty()) {
            LinearLayout note = photosCard();
            note.addView(photosTitle(data.small.size() + " to check yourself", null, 0, false));
            note.addView(photosMuted("Small videos uploaded recently with no original in Trash. Some were always this "
                    + "small. If one should be sharper, upload it again from a phone or computer that still has it."));
            content.addView(note);
            content.addView(damagedList(data.small, false));
        }
    }

    private View damagedList(List<app.loki.extension.PhotosDamaged.Video> videos, boolean withOriginal) {
        LinearLayout list = photosCard();
        java.text.DateFormat date = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,
                java.text.DateFormat.SHORT);
        // Photos keeps the time the camera showed as if it were UTC.
        date.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        for (int i = 0; i < Math.min(videos.size(), 100); i++) {
            app.loki.extension.PhotosDamaged.Video v = videos.get(i);
            list.addView(photosTitle(v.name == null ? "Video" : v.name, null, 0, false));
            list.addView(photosMuted(date.format(new java.util.Date(v.takenAt)) + " \u00b7 now " + v.width + "\u00d7"
                    + v.height + ", " + app.loki.extension.PhotosLibrary.size(v.bytes)
                    + (withOriginal ? " \u00b7 original " + v.originalWidth + "\u00d7" + v.originalHeight + ", "
                    + app.loki.extension.PhotosLibrary.size(v.originalBytes) : "")));
        }
        if (videos.size() > 100) list.addView(photosMuted("and " + (videos.size() - 100) + " more"));
        return list;
    }

    private void restoreDamaged(List<app.loki.extension.PhotosDamaged.Video> videos) {
        ask("Restore " + videos.size() + (videos.size() == 1 ? " original?" : " originals?"))
                .setMessage("They come out of Google Photos' Trash. Nothing is deleted.")
                .setPositiveButton("Restore", (d, w) -> {
                    toast("Restoring\u2026");
                    new Thread(() -> {
                        int done = app.loki.extension.PhotosDamaged.restore(getApplicationContext(), videos);
                        runOnUiThread(() -> {
                            toast(done == videos.size() ? "Restored " + done
                                    : "Restored " + done + " of " + videos.size() + ". Restore the rest in Trash.");
                            damagedData = null;
                            if (!isFinishing() && DAMAGED.equals(cardPage)) refresh();
                        });
                    }, "loki-restore").start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadPhotos(boolean again) {
        if (photosLoading || (!again && doctorData != null && auditData != null)) return;
        photosLoading = true;
        long started = System.currentTimeMillis();
        new Thread(() -> {
            app.loki.extension.PhotosLibrary.Doctor d = null;
            app.loki.extension.PhotosLibrary.Audit a = null;
            try {
                d = app.loki.extension.PhotosLibrary.doctor(this);
                a = app.loki.extension.PhotosLibrary.audit(this);
            } catch (Throwable error) {
                app.loki.extension.LokiLog.note("photos library: " + error);
            } finally {
                app.loki.extension.PhotosLibrary.Doctor doctor = d;
                app.loki.extension.PhotosLibrary.Audit audit = a;
                app.loki.extension.LokiLog.debug("photos library: read in " + (System.currentTimeMillis() - started) + " ms");
                runOnUiThread(() -> {
                    photosLoading = false;
                    if (doctor != null) doctorData = doctor;
                    if (audit != null) auditData = audit;
                    if (doctor == null || audit == null) toast("Couldn't read Photos' library; tap Refresh");
                    if (!isFinishing() && (STORAGE.equals(cardPage) || PICK.equals(cardPage))) refresh();
                });
            }
        }, "loki-photos-library").start();
    }

    private int chargedColor() {
        return dark ? 0xFFF2B45A : 0xFFB26A00;
    }

    private int failedColor() {
        return dark ? 0xFFFF7A7A : 0xFFC62828;
    }

    private int faint(int color) {
        return (color & 0x00FFFFFF) | 0x40000000;
    }

    private LinearLayout photosCard() {
        LinearLayout card = column();
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(rounded(surface, 20));
        LinearLayout.LayoutParams params = wide();
        params.setMargins(dp(16), dp(6), dp(16), dp(6));
        card.setLayoutParams(params);
        return card;
    }

    /** A bar split in proportion; zero parts are left out. */
    private View photosTrack(int heightDp, long[] parts, int[] colors) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(6));
        track.setColor(faint(inkMuted));
        bar.setBackground(track);
        bar.setClipToOutline(true);
        long sum = 0;
        for (long part : parts) sum += Math.max(0, part);
        for (int i = 0; i < parts.length && sum > 0; i++) {
            if (parts[i] <= 0) continue;
            View piece = new View(this);
            if (colors[i] != 0) piece.setBackgroundColor(colors[i]);
            bar.addView(piece, new LinearLayout.LayoutParams(0, dp(heightDp), (float) parts[i] / sum));
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp));
        params.topMargin = dp(heightDp > 9 ? 12 : 9);
        params.bottomMargin = dp(4);
        bar.setLayoutParams(params);
        return bar;
    }

    /** Coloured dot, name, value, count. */
    private View photosLine(int color, String name, String value, String count) {
        LinearLayout row = stripPlain(0, 4, 0, 4);
        View dot = new View(this);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        dot.setBackground(circle);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(9), dp(9));
        dotParams.rightMargin = dp(9);
        row.addView(dot, dotParams);
        row.addView(label(name, 14, ink, false), weightOne());
        row.addView(label(value, 14, ink, true));
        if (count != null) {
            TextView c = label(count, 12, inkMuted, false);
            c.setGravity(Gravity.END);
            row.addView(c, new LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return row;
    }

    private View photosTitle(String title, String right, int rightColor, boolean pill) {
        LinearLayout top = stripPlain(0, 0, 0, 0);
        top.addView(label(title, 16, ink, true), weightOne());
        if (right != null) {
            TextView end = label(right, pill ? 12 : 15, rightColor, true);
            if (pill) {
                end.setPadding(dp(10), dp(3), dp(10), dp(3));
                end.setBackground(rounded((rightColor & 0x00FFFFFF) | 0x2E000000, 40));
            }
            top.addView(end);
        }
        return top;
    }

    private TextView photosMuted(String text) {
        TextView view = label(text, 13, inkMuted, false);
        view.setPadding(0, dp(4), 0, 0);
        view.setLineSpacing(0, 1.1f);
        return view;
    }

    private View photosChip(String text, boolean on, Runnable tap) {
        TextView chip = label(text, 14, on ? background : ink, false);
        chip.setPadding(dp(12), dp(7), dp(12), dp(7));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(40));
        if (on) shape.setColor(accent);
        else shape.setStroke(dp(1), divider);
        chip.setBackground(shape);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(6);
        chip.setLayoutParams(params);
        chip.setOnClickListener(v -> tap.run());
        return chip;
    }

    private View photosChips(View... chips) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(16), dp(8), dp(16), dp(4));
        for (View chip : chips) row.addView(chip);
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(this);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.addView(row);
        return scroller;
    }

    private TextView photosButton(String text, boolean primary, Runnable tap) {
        TextView button = label(text, 14, primary ? background : ink, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(12), dp(9), dp(12), dp(9));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(40));
        if (primary) shape.setColor(accent);
        else shape.setStroke(dp(1), divider);
        button.setBackground(shape);
        button.setOnClickListener(v -> tap.run());
        return button;
    }

    private LinearLayout photosButtons(TextView... buttons) {
        LinearLayout row = stripPlain(0, 12, 0, 0);
        for (int i = 0; i < buttons.length; i++) {
            LinearLayout.LayoutParams params = weightOne();
            if (i > 0) params.leftMargin = dp(8);
            row.addView(buttons[i], params);
        }
        return row;
    }

    private View photosItem(app.loki.extension.PhotosLibrary.Item item, String detail, String right) {
        LinearLayout row = stripPlain(0, 9, 0, 9);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumb.setBackground(rounded(faint(inkMuted), 8));
        thumb.setClipToOutline(true);
        if (item.thumb != null) thumb.setImageBitmap(item.thumb);
        LinearLayout.LayoutParams thumbParams = new LinearLayout.LayoutParams(dp(40), dp(40));
        thumbParams.rightMargin = dp(12);
        row.addView(thumb, thumbParams);
        LinearLayout text = column();
        TextView name = label(item.name, 14, ink, false);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        text.addView(name);
        text.addView(label(detail, 12, inkMuted, false));
        row.addView(text, weightOne());
        if (right != null) row.addView(label(right, 14, ink, true));
        if (item.uri != null) {
            row.setBackground(ripple(false));
            row.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(item.uri, item.video ? "video/*" : "image/*")
                            .setPackage(getPackageName()).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                } catch (Exception e) {
                    toast("Couldn't open it");
                }
            });
        }
        return row;
    }

    private View photosHeader(String text, String which) {
        LinearLayout row = stripPlain(20, 2, 12, 4);
        row.addView(label(text, 13, inkMuted, false), weightOne());
        TextView again = label("Refresh", 13, accent, true);
        again.setPadding(dp(8), dp(6), dp(8), dp(6));
        again.setOnClickListener(v -> {
            if (LARGEST.equals(which) || COPIES.equals(which)) {
                spacePicked.clear();
                spaceData = null;
                loadSpace();
            } else {
                loadPhotos(true);
            }
            refresh();
        });
        row.addView(again);
        return row;
    }

    private boolean photosWaiting(Object data) {
        if (data != null && !photosLoading) return false;
        if (data == null) loadPhotos(false);
        TextView wait = label("Reading your library\u2026", 15, inkMuted, false);
        wait.setPadding(dp(20), dp(24), dp(20), dp(24));
        content.addView(wait);
        return true;
    }

    private String clock(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(millis));
    }

    private void photosFooter(String note, String title, String text) {
        if (note != null) {
            TextView n = label(note, 12, inkMuted, false);
            n.setPadding(dp(20), dp(6), dp(20), dp(4));
            content.addView(n);
        }
        LinearLayout row = photosButtons(
                photosButton("Copy report", false, () -> {
                    try {
                        ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(title, text));
                        toast("Report copied");
                    } catch (Exception e) {
                        toast("Couldn't copy the report");
                    }
                }),
                photosButton("Save report", false, () -> {
                    String where = app.loki.extension.ReportFiles.save(this, appName() + " " + title, getPackageName(), text);
                    toast(where == null ? "Couldn't save the report" : "Report saved to " + where);
                }));
        row.setPadding(dp(16), dp(10), dp(16), dp(16));
        content.addView(row);
    }

    private void drawStorage() {
        app.loki.extension.PhotosLibrary.Doctor d = doctorData;
        app.loki.extension.PhotosLibrary.Audit a = auditData;
        if (photosWaiting(d == null || a == null ? null : d)) return;
        content.addView(photosHeader("Read " + clock(d.readAt), STORAGE));

        // 1. Google storage: what is free, what counts, and the one button that fixes it.
        LinearLayout storage = photosCard();
        storage.addView(photosTitle("Google storage", null, 0, false));
        if (a.error != null) {
            storage.addView(photosMuted("Could not read Photos' library: " + a.error));
        } else {
            app.loki.extension.PhotosLibrary.Split all = a.all;
            long free = all.free + all.estimate;
            storage.addView(photosTrack(12, new long[]{free, all.charged}, new int[]{accent, chargedColor()}));
            storage.addView(photosLine(accent, "Free (does not use your storage)",
                    (all.estimate > 0 ? "\u2248 " : "") + app.loki.extension.PhotosLibrary.size(free), null));
            storage.addView(photosLine(chargedColor(), "Uses your storage (" + all.chargedItems + " items)",
                    app.loki.extension.PhotosLibrary.size(all.charged), null));
            for (app.loki.extension.PhotosLibrary.Account account : a.accounts) {
                if (account.usage < 0 || account.limit <= 0) continue;
                storage.addView(photosMuted("Google account: " + app.loki.extension.PhotosLibrary.size(account.usage)
                        + " of " + app.loki.extension.PhotosLibrary.size(account.limit) + " used (Photos, Gmail and Drive)"));
            }
            String why = app.loki.extension.PhotosFreeMove.unavailable(this);
            boolean jobs = !app.loki.extension.PhotosFreeMove.snapshot(this).isEmpty();
            List<TextView> buttons = new ArrayList<>();
            if (all.chargedItems > 0 && why == null) {
                buttons.add(photosButton("Make them free", true, () -> openPhotosPage(PICK)));
            }
            if (jobs) buttons.add(photosButton("Progress", false, () -> openPhotosPage(FREE)));
            List<android.net.Uri> oldFiles = app.loki.extension.PhotosFreeMove.oldPhoneFiles(this);
            if (!oldFiles.isEmpty()) askTrashOnce(oldFiles);
            if (all.chargedItems > 0) {
                storage.addView(photosMuted(why != null ? why + "."
                        : "Make them free: each photo is uploaded again as a free Pixel XL upload, then the old copy goes to Trash."));
            }
            if (!buttons.isEmpty()) storage.addView(photosButtons(buttons.toArray(new TextView[0])));
        }
        content.addView(storage);

        // 2. This phone: what is not backed up and why.
        LinearLayout phone = photosCard();
        phone.addView(photosTitle("This phone", null, 0, false));
        if (d.error != null) {
            phone.addView(photosMuted("Could not read Photos' library: " + d.error));
            content.addView(phone);
            return;
        }
        int failed = d.byKind[app.loki.extension.PhotosLibrary.FAILED];
        int waiting = d.byKind[app.loki.extension.PhotosLibrary.WAITING];
        int folder = d.byKind[app.loki.extension.PhotosLibrary.FOLDER_OFF];
        int other = d.byKind[app.loki.extension.PhotosLibrary.OTHER];
        int done = Math.max(0, d.onPhone - d.notBackedUp);
        phone.addView(photosTrack(12, new long[]{done, waiting, failed, folder + other},
                new int[]{accent, chargedColor(), failedColor(), 0}));
        phone.addView(photosLine(accent, "Backed up", String.valueOf(done), null));
        if (waiting > 0) phone.addView(photosLine(chargedColor(), "Waiting to upload", String.valueOf(waiting), null));
        if (failed > 0) phone.addView(photosLine(failedColor(), "Upload failed", String.valueOf(failed), null));
        if (other > 0) phone.addView(photosLine(faint(inkMuted), "Not started", String.valueOf(other), null));
        if (folder > 0) phone.addView(photosLine(faint(inkMuted), "In folders you don't back up", String.valueOf(folder), null));
        phone.addView(photosButtons(photosButton("Largest files", false, () -> openSpace(LARGEST)),
                photosButton("Find duplicates", false, () -> openSpace(COPIES))));
        content.addView(phone);

        LinearLayout damaged = photosCard();
        damaged.addView(photosTitle("Videos moved to free storage", null, 0, false));
        damaged.addView(photosMuted("Versions up to 3.12.2 could replace a video that was only in Google Photos with a "
                + "low-quality copy. Check yours, and put originals back from Trash."));
        damaged.addView(photosButtons(photosButton("Find damaged videos", true, () -> {
            damagedData = null;
            navigate(() -> cardPage = DAMAGED);
        })));
        content.addView(damaged);

        if (d.notBackedUp > 0) drawBackupGroups(d);
        photosFooter(null, STORAGE, d.report() + "\n\n" + a.report());
    }

    private void drawBackupGroups(app.loki.extension.PhotosLibrary.Doctor d) {
        for (app.loki.extension.PhotosLibrary.Group g : d.groups) {
            int n = g.items.size();
            int tone = g.kind == app.loki.extension.PhotosLibrary.FAILED ? failedColor()
                    : g.kind == app.loki.extension.PhotosLibrary.WAITING ? chargedColor() : inkMuted;
            String word = g.kind == app.loki.extension.PhotosLibrary.FAILED ? "Failed \u00b7 " + n
                    : g.kind == app.loki.extension.PhotosLibrary.WAITING ? "Waiting \u00b7 " + n : String.valueOf(n);
            LinearLayout card = photosCard();
            card.addView(photosTitle(g.title, word, tone, true));
            String why = g.why;
            if (g.nextAttempt > 0) why = "Attempt " + g.attempts + " \u00b7 next try " + clock(g.nextAttempt) + ". " + why;
            card.addView(photosMuted(why));
            if (g.kind == app.loki.extension.PhotosLibrary.FOLDER_OFF || g.folders.size() > 1) {
                StringBuilder where = new StringBuilder();
                int shown = 0;
                for (java.util.Map.Entry<String, Integer> e : g.folders.entrySet()) {
                    if (shown++ == 4) { where.append(" \u00b7 \u2026"); break; }
                    if (where.length() > 0) where.append(" \u00b7 ");
                    where.append(e.getKey()).append(" (").append(e.getValue()).append(")");
                }
                card.addView(photosMuted(where.toString()));
            }
            String key = "d:" + g.title;
            boolean open = photosOpen.contains(key);
            int show = open ? Math.min(n, 100) : Math.min(n, 3);
            LinearLayout list = column();
            list.setPadding(0, dp(6), 0, 0);
            for (int i = 0; i < show; i++) {
                app.loki.extension.PhotosLibrary.Item item = g.items.get(i);
                list.addView(photosItem(item, item.folder + " \u00b7 " + app.loki.extension.PhotosLibrary.day(item.time)
                        + (item.bytes > 0 ? " \u00b7 " + app.loki.extension.PhotosLibrary.size(item.bytes) : ""), null));
            }
            if (n > 3) {
                TextView more = label(open ? "Show less" : "Show " + (n - 3) + " more", 14, accent, true);
                more.setPadding(0, dp(8), 0, 0);
                more.setOnClickListener(v -> {
                    if (!photosOpen.remove(key)) {
                        photosOpen.add(key);
                        new Thread(() -> {
                            app.loki.extension.PhotosLibrary.thumbs(this, g.items, 100);
                            runOnUiThread(this::refresh);
                        }, "loki-photos-thumbs").start();
                    }
                    refresh();
                });
                list.addView(more);
            }
            card.addView(list, wide());
            if (g.kind == app.loki.extension.PhotosLibrary.FAILED) {
                card.addView(photosButtons(photosButton("Retry all " + n, true, () -> photosRetry(g, false)),
                        photosButton("Open Backup", false, () -> photosOpenBackup(d.account))));
            } else if (g.nextAttempt > 0) {
                card.addView(photosButtons(photosButton("Try now", true, () -> photosRetry(g, true))));
            } else if (g.kind == app.loki.extension.PhotosLibrary.FOLDER_OFF) {
                card.addView(photosButtons(photosButton("Choose folders to back up", false, () -> {
                    try {
                        startActivity(app.loki.extension.PhotosLibrary.folderScreen(this));
                    } catch (Exception e) {
                        toast("Open Photos \u203a Backup \u203a Backup device folders");
                    }
                })));
            } else {
                card.addView(photosButtons(photosButton("Back up now", true, () -> confirmBackUp(g)),
                        photosButton("Open Backup", false, () -> photosOpenBackup(d.account))));
            }
            content.addView(card);
        }
    }

    private void photosOpenBackup(int account) {
        try {
            startActivity(app.loki.extension.PhotosLibrary.backupScreen(this, account));
        } catch (Exception e) {
            toast("Open Photos \u203a Settings \u203a Backup");
        }
    }

    private void photosRetry(app.loki.extension.PhotosLibrary.Group group, boolean openAfter) {
        List<app.loki.extension.PhotosLibrary.Item> items = new ArrayList<>(group.items);
        new Thread(() -> {
            int changed = app.loki.extension.PhotosLibrary.retry(this, items);
            int started = app.loki.extension.PhotosLibrary.lastHandedOver;
            runOnUiThread(() -> {
                if (started > 0) {
                    toast(started + (started == 1 ? " item is" : " items are") + " uploading now (Photos' Back up now)");
                } else {
                    toast(changed == 0 ? "Nothing to reset" : changed + (changed == 1 ? " item is" : " items are")
                            + " back in the upload queue; " + app.loki.extension.PhotosInternals.lastError);
                }
                loadPhotos(true);
            });
        }, "loki-photos-retry").start();
    }

    /** Asks first when a tap would upload more than a handful of items. */
    private void confirmBackUp(app.loki.extension.PhotosLibrary.Group group) {
        if (group.items.size() <= 5) {
            photosBackUpNow(group);
            return;
        }
        long bytes = 0;
        for (app.loki.extension.PhotosLibrary.Item item : group.items) bytes += item.bytes;
        ask("Back up " + group.items.size() + " items?")
                .setMessage(tr(app.loki.extension.PhotosLibrary.size(bytes) + " will be uploaded now with Photos' own "
                        + "Back up now. The folders' backup setting is not changed."))
                .setPositiveButton(tr("Back up"), (d, w) -> photosBackUpNow(group))
                .show();
    }

    /** Photos' own Back up now for a group (one time: the folder's backup setting is not changed). */
    private void photosBackUpNow(app.loki.extension.PhotosLibrary.Group group) {
        java.util.Map<Integer, List<String>> keys = new java.util.HashMap<>();
        for (app.loki.extension.PhotosLibrary.Item item : group.items) {
            List<String> list = keys.get(item.account);
            if (list == null) keys.put(item.account, list = new ArrayList<>());
            list.add(item.dedupKey);
        }
        new Thread(() -> {
            int started = 0;
            boolean failed = false;
            for (java.util.Map.Entry<Integer, List<String>> e : keys.entrySet()) {
                int n = app.loki.extension.PhotosInternals.backUpNow(this, e.getKey(), e.getValue());
                if (n < 0) failed = true;
                else started += n;
            }
            int total = started;
            boolean error = failed;
            runOnUiThread(() -> {
                toast(error && total == 0 ? "Couldn't start: " + app.loki.extension.PhotosInternals.lastError
                        : total + (total == 1 ? " item is" : " items are") + " uploading now");
                loadPhotos(true);
            });
        }, "loki-photos-backup-now").start();
    }

    /** Make photos free: filter, sort, search by name, then tick. */
    private int pickWhere;   // 0 all, 1 on this phone, 2 only in Google Photos
    private int pickSort;    // 0 largest, 1 newest, 2 oldest
    private String pickQuery = "";

    private void drawPick() {
        app.loki.extension.PhotosLibrary.Audit a = auditData;
        if (photosWaiting(a)) return;
        List<app.loki.extension.PhotosLibrary.Item> all = new ArrayList<>();
        int here = 0;
        for (app.loki.extension.PhotosLibrary.Item item : a.largest) {
            if (item.dedupKey == null || (item.uri == null && item.mediaKey == null)) continue;
            all.add(item);
            if (item.uri != null) here++;
        }
        String q = pickQuery.trim().toLowerCase(Locale.ROOT);
        List<app.loki.extension.PhotosLibrary.Item> items = new ArrayList<>();
        for (app.loki.extension.PhotosLibrary.Item item : all) {
            if (pickWhere == 1 && item.uri == null) continue;
            if (pickWhere == 2 && item.uri != null) continue;
            if (!q.isEmpty() && (item.name == null || !item.name.toLowerCase(Locale.ROOT).contains(q))) continue;
            items.add(item);
        }
        if (pickSort == 1) java.util.Collections.sort(items, (x, y) -> Long.compare(y.time, x.time));
        else if (pickSort == 2) java.util.Collections.sort(items, (x, y) -> Long.compare(x.time, y.time));
        long bytes = 0;
        for (app.loki.extension.PhotosLibrary.Item item : all) if (freePicked.contains(item.dedupKey)) bytes += item.bytes;
        boolean allShownPicked = !items.isEmpty();
        for (app.loki.extension.PhotosLibrary.Item item : items) if (!freePicked.contains(item.dedupKey)) allShownPicked = false;

        LinearLayout top = photosCard();
        top.addView(photosTitle(freePicked.size() + " picked", app.loki.extension.PhotosLibrary.size(bytes), chargedColor(), false));
        top.addView(photosMuted("These use your Google storage. Each picked item is downloaded from Google if it is not "
                + "on this phone, uploaded again as a free copy, and the old copy goes to Trash only after Google "
                + "confirms the new one is free."));
        android.widget.EditText search = new android.widget.EditText(this);
        search.setSingleLine(true);
        search.setHint(tr("Search by name, e.g. IMG_20261215"));
        search.setText(pickQuery);
        search.setTextColor(ink);
        search.setHintTextColor(inkMuted);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        search.setOnEditorActionListener((v, action, event) -> {
            pickQuery = v.getText().toString();
            pickShown = 30;
            refresh();
            return true;
        });
        top.addView(search, wide());
        List<app.loki.extension.PhotosLibrary.Item> shown = items;
        long total = bytes;
        boolean untick = allShownPicked;
        top.addView(photosButtons(
                photosButton(untick ? "Untick shown" : "Tick " + items.size() + " shown", false, () -> {
                    for (app.loki.extension.PhotosLibrary.Item item : shown) {
                        if (untick) freePicked.remove(item.dedupKey);
                        else freePicked.add(item.dedupKey);
                    }
                    refresh();
                }),
                photosButton("Make " + freePicked.size() + " free", true, () -> {
                    if (freePicked.isEmpty()) {
                        toast("Tick at least one item");
                        return;
                    }
                    confirmFreeMove(all, total);
                })));
        content.addView(top);

        content.addView(photosChips(
                photosChip("All " + all.size(), pickWhere == 0, () -> { pickWhere = 0; pickShown = 30; refresh(); }),
                photosChip("On this phone " + here, pickWhere == 1, () -> { pickWhere = 1; pickShown = 30; refresh(); }),
                photosChip("Not on this phone " + (all.size() - here), pickWhere == 2, () -> { pickWhere = 2; pickShown = 30; refresh(); })));
        content.addView(photosChips(
                photosChip("Largest", pickSort == 0, () -> { pickSort = 0; pickShown = 30; refresh(); }),
                photosChip("Newest", pickSort == 1, () -> { pickSort = 1; pickShown = 30; refresh(); }),
                photosChip("Oldest", pickSort == 2, () -> { pickSort = 2; pickShown = 30; refresh(); })));

        LinearLayout list = photosCard();
        if (items.isEmpty()) list.addView(photosMuted(q.isEmpty() ? "Nothing here." : "No name contains \"" + pickQuery.trim() + "\"."));
        int show = Math.min(items.size(), pickShown);
        for (int i = 0; i < show; i++) {
            app.loki.extension.PhotosLibrary.Item item = items.get(i);
            LinearLayout row = stripPlain(0, 0, 0, 0);
            android.widget.CheckBox box = new android.widget.CheckBox(this);
            box.setChecked(freePicked.contains(item.dedupKey));
            box.setButtonTintList(ColorStateList.valueOf(accent));
            row.addView(box);
            String where = item.uri != null ? "On this phone \u00b7 " + item.folder : "Not on this phone \u00b7 in Google Photos";
            row.addView(photosItem(item, where + " \u00b7 " + app.loki.extension.PhotosLibrary.day(item.time),
                    app.loki.extension.PhotosLibrary.size(item.bytes)), weightOne());
            View.OnClickListener toggle = v -> {
                if (!freePicked.remove(item.dedupKey)) freePicked.add(item.dedupKey);
                refresh();
            };
            box.setOnClickListener(toggle);
            row.getChildAt(1).setOnClickListener(toggle);
            list.addView(row, wide());
        }
        if (items.size() > show) {
            TextView more = label("Show " + Math.min(30, items.size() - show) + " more", 14, accent, true);
            more.setPadding(0, dp(8), 0, 0);
            more.setOnClickListener(v -> {
                pickShown += 30;
                refresh();
            });
            list.addView(more);
        }
        content.addView(list);
        // Thumbnails for what is on screen, in the background.
        List<app.loki.extension.PhotosLibrary.Item> visible = new ArrayList<>(items.subList(0, show));
        boolean missing = false;
        for (app.loki.extension.PhotosLibrary.Item item : visible) if (item.thumb == null && !thumbTried.contains(item.dedupKey)) missing = true;
        if (missing) {
            for (app.loki.extension.PhotosLibrary.Item item : visible) thumbTried.add(item.dedupKey);
            new Thread(() -> {
                app.loki.extension.PhotosLibrary.thumbs(this, visible, visible.size());
                runOnUiThread(() -> {
                    if (PICK.equals(cardPage)) refresh();
                });
            }, "loki-photos-thumbs").start();
        }
    }

    private final java.util.Set<String> thumbTried = new java.util.HashSet<>();

    private void confirmFreeMove(List<app.loki.extension.PhotosLibrary.Item> items, long bytes) {
        List<app.loki.extension.PhotosLibrary.Item> picked = new ArrayList<>();
        for (app.loki.extension.PhotosLibrary.Item item : items) if (freePicked.contains(item.dedupKey)) picked.add(item);
        android.widget.CheckBox free = new android.widget.CheckBox(this);
        free.setText(tr("Free phone space too: remove these from this phone (they stay in Google Photos)"));
        free.setChecked(true);
        free.setPadding(dp(8), 0, dp(8), 0);
        LinearLayout holder = new LinearLayout(this);
        holder.setPadding(dp(18), 0, dp(18), 0);
        holder.addView(free, wide());
        ask("Make " + picked.size() + " free?")
                .setView(holder)
                .setMessage(tr("The first photo goes alone as a test. If Google does not store its new copy free, "
                        + "everything stops and nothing is deleted.\n\n"
                        + "Dates are kept. If one cannot be, the item is still moved and says so.\n\n"
                        + "Favourite, archive and your own albums are kept. Not kept: shared albums, description and "
                        + "people tags.\n\n"
                        + "When done, empty Trash in Photos to get " + app.loki.extension.PhotosLibrary.size(bytes) + " back."))
                .setPositiveButton(tr("Start"), (d, w) -> {
                    app.loki.extension.LokiSwitches.set(this, app.loki.extension.PhotosFreeMove.KEEP, !free.isChecked());
                    int added = app.loki.extension.PhotosFreeMove.add(this, picked);
                    freePicked.clear();
                    toast(added + (added == 1 ? " photo" : " photos") + " queued");
                    openPhotosPage(FREE);
                })
                .show();
    }

    /** Asks Android about old files not asked about yet on this screen (new ones appear as moves finish). */
    private void askTrashOnce(List<android.net.Uri> old) {
        if (trashAsked.containsAll(old)) return;
        trashAsked.addAll(old);
        content.post(() -> trashOldFiles(old));
    }

    /** One Android request for all old files; with Photos' "Manage media" access it needs no tap. */
    private void trashOldFiles(List<android.net.Uri> uris) {
        try {
            android.app.PendingIntent request = android.provider.MediaStore.createTrashRequest(getContentResolver(), uris, true);
            startIntentSenderForResult(request.getIntentSender(), REQUEST_TRASH_OLD, null, 0, 0, 0);
        } catch (Exception e) {
            toast("Couldn't move the old files: " + e.getMessage());
        }
    }

    private final Runnable freeTick = () -> {
        if (FREE.equals(cardPage) && !isFinishing()) refresh();
    };

    private void drawFreeMove() {
        List<app.loki.extension.PhotosFreeMove.Job> jobs = app.loki.extension.PhotosFreeMove.snapshot(this);
        String halted = app.loki.extension.PhotosFreeMove.halted(this);
        boolean running = app.loki.extension.PhotosFreeMove.running();
        int done = 0, failed = 0, open = 0;
        long freed = 0, pending = 0;
        for (app.loki.extension.PhotosFreeMove.Job j : jobs) {
            if (j.state == app.loki.extension.PhotosFreeMove.DONE && !app.loki.extension.PhotosFreeMove.open(j)) {
                done++;
                freed += j.chargedBytes;
            } else if (j.state == app.loki.extension.PhotosFreeMove.FAILED) {
                failed++;
            } else {
                open++;
                pending += j.chargedBytes;
            }
        }
        LinearLayout summary = photosCard();
        summary.setGravity(Gravity.CENTER_HORIZONTAL);
        summary.addView(label("Moved to free storage", 14, inkMuted, false));
        summary.addView(label(app.loki.extension.PhotosLibrary.size(freed), 36, accent, true));
        summary.addView(label(done + " done \u00b7 " + open + " in progress (" + app.loki.extension.PhotosLibrary.size(pending)
                + ") \u00b7 " + failed + " stopped", 14, inkMuted, false));
        summary.addView(photosTrack(12, new long[]{done, open, failed}, new int[]{accent, chargedColor(), failedColor()}));
        summary.addView(label(running ? "Working \u2014 keep Photos open; it carries on next time you open it"
                : open > 0 ? "Paused" : "Finished", 13, inkMuted, false));
        content.addView(summary);
        if (!halted.isEmpty()) {
            LinearLayout stop = photosCard();
            stop.addView(photosTitle("Stopped", null, 0, false));
            stop.addView(photosMuted(halted));
            content.addView(stop);
        }
        app.loki.extension.PhotosFreeMove.oldPhoneFilesTrashed(this);
        List<android.net.Uri> old = app.loki.extension.PhotosFreeMove.oldPhoneFiles(this);
        if (!old.isEmpty()) {
            LinearLayout clean = photosCard();
            clean.addView(photosTitle("Old phone files", String.valueOf(old.size()), chargedColor(), true));
            clean.addView(photosMuted("Their free copies are confirmed. The old files go to the phone's Trash (kept 30 "
                    + "days), and each free copy takes the old file's folder and name."));
            clean.addView(photosButtons(photosButton("Finish", true, () -> trashOldFiles(old))));
            content.addView(clean);
            askTrashOnce(old);
        }
        // Under way first, then stopped, done and waiting; thousands of cards every five seconds would freeze the page.
        List<app.loki.extension.PhotosFreeMove.Job> shown = new ArrayList<>();
        for (int pass = 0; pass < 4; pass++) {
            for (app.loki.extension.PhotosFreeMove.Job j : jobs) {
                int group = j.state == app.loki.extension.PhotosFreeMove.QUEUED ? 3
                        : j.state == app.loki.extension.PhotosFreeMove.FAILED ? 1
                        : j.state == app.loki.extension.PhotosFreeMove.DONE ? 2 : 0;
                if (group == pass && shown.size() < 100) shown.add(j);
            }
        }
        for (app.loki.extension.PhotosFreeMove.Job j : shown) {
            LinearLayout card = photosCard();
            int tone = !app.loki.extension.PhotosFreeMove.open(j) && j.state == app.loki.extension.PhotosFreeMove.DONE ? accent
                    : j.state == app.loki.extension.PhotosFreeMove.FAILED ? failedColor() : chargedColor();
            card.addView(photosTitle(j.name, app.loki.extension.PhotosFreeMove.step(j), tone, true));
            card.addView(photosMuted(app.loki.extension.PhotosLibrary.size(j.chargedBytes) + " charged"
                    + (j.note.isEmpty() ? "" : " \u00b7 " + j.note)));
            content.addView(card);
        }
        if (jobs.size() > shown.size()) {
            LinearLayout more = photosCard();
            more.addView(photosMuted("and " + (jobs.size() - shown.size()) + " more"));
            content.addView(more);
        }
        List<TextView> buttons = new ArrayList<>();
        if (running) {
            buttons.add(photosButton("Pause", false, () -> {
                app.loki.extension.PhotosFreeMove.stop();
                content.postDelayed(this::refresh, 600);
            }));
        } else if (open > 0) {
            buttons.add(photosButton(halted.isEmpty() ? "Continue" : "Try again", true, () -> {
                if (!halted.isEmpty()) {
                    ask("Try again?").setMessage(tr("The last copy came back charged. Only continue after checking that "
                            + "Unlimited backup (Pixel XL) is on and Photos was restarted."))
                            .setPositiveButton(tr("Continue"), (d, w) -> {
                                app.loki.extension.PhotosFreeMove.add(this, new ArrayList<>());
                                refresh();
                            }).show();
                    return;
                }
                app.loki.extension.PhotosFreeMove.start(this);
                app.loki.extension.PhotosFreeMoveService.start(this);
                refresh();
            }));
        }
        if (failed > 0 && !running) {
            buttons.add(photosButton("Retry stopped", true, () -> {
                int n = app.loki.extension.PhotosFreeMove.retryStopped(this);
                toast(n + (n == 1 ? " item" : " items") + " going again");
                refresh();
            }));
        }
        if (done + failed > 0) {
            buttons.add(photosButton("Clear finished", false, () -> {
                app.loki.extension.PhotosFreeMove.clearFinished(this);
                refresh();
            }));
        }
        if (!buttons.isEmpty()) {
            LinearLayout row = photosButtons(buttons.toArray(new TextView[0]));
            row.setPadding(dp(16), dp(10), dp(16), 0);
            content.addView(row);
        }
        photosFooter("Empty Trash in Photos to get the space back. Retry stopped tries the stopped items again; Clear "
                + "finished removes done and stopped items from this list (nothing in Photos changes).", FREE,
                app.loki.extension.PhotosFreeMove.report(this));
        content.removeCallbacks(freeTick);
        if (running || open > 0) content.postDelayed(freeTick, 5000);
    }

    // endregion

    /** Gboard: how many recent clips the clipboard keeps showing. */
    void pickClipCount() {
        int[] choices = app.loki.extension.GboardClipboard.CHOICES;
        String[] labels = new String[choices.length];
        int current = app.loki.extension.GboardClipboard.count(this);
        int checked = 0;
        for (int i = 0; i < choices.length; i++) {
            labels[i] = tr(app.loki.extension.GboardClipboard.countLabel(choices[i]));
            if (choices[i] == current) checked = i;
        }
        tinted(ask("Clips in history")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    app.loki.extension.GboardClipboard.setCount(this, choices[which]);
                    refresh();
                    dialog.dismiss();
                })
                .show());
    }

    /** Gboard: how many silent seconds before Rambler stops listening. */
    void pickRamblerStop() {
        int[] choices = app.loki.extension.GboardRambler.CHOICES;
        String[] labels = new String[choices.length];
        int current = app.loki.extension.GboardRambler.seconds(this);
        int checked = 0;
        for (int i = 0; i < choices.length; i++) {
            labels[i] = tr(app.loki.extension.GboardRambler.label(choices[i]));
            if (choices[i] == current) checked = i;
        }
        tinted(ask("Rambler auto-stop")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    app.loki.extension.GboardRambler.setSeconds(this, choices[which]);
                    refresh();
                    dialog.dismiss();
                })
                .show());
    }

    /** Gboard: saves its learned words and personal dictionary to a zip the user picks. */
    void backupGboardWords() {
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        save.addCategory(Intent.CATEGORY_OPENABLE);
        save.setType("application/zip");
        save.putExtra(Intent.EXTRA_TITLE, "gboard-words-" + day + ".zip");
        try {
            startActivityForResult(save, REQUEST_WORDS_BACKUP);
        } catch (Exception e) {
            toast("No app can save files on this phone");
        }
    }

    void restoreGboardWords() {
        Intent open = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        open.addCategory(Intent.CATEGORY_OPENABLE);
        open.setType("*/*");
        open.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/octet-stream"});
        try {
            startActivityForResult(open, REQUEST_WORDS_RESTORE);
        } catch (Exception e) {
            toast("No app can open files on this phone");
        }
    }

    private void writeGboardWords(Uri file) {
        try (OutputStream stream = getContentResolver().openOutputStream(file, "wt")) {
            if (stream == null) throw new IllegalStateException("no stream");
            int count = app.loki.extension.GboardWords.backup(this, stream);
            toast(count == 0 ? "Gboard has no learned words yet" : f("Saved %1$s files of words", String.valueOf(count)));
        } catch (Exception e) {
            toast(f("Backup failed: %1$s", String.valueOf(e.getMessage())));
        }
    }

    private void readGboardWords(Uri file) {
        int count;
        try (InputStream stream = getContentResolver().openInputStream(file)) {
            if (stream == null) throw new IllegalStateException("no stream");
            count = app.loki.extension.GboardWords.restore(this, stream);
        } catch (Exception e) {
            toast(f("Restore failed: %1$s", String.valueOf(e.getMessage())));
            return;
        }
        if (count < 0) {
            toast("That file is not a Gboard words backup");
            return;
        }
        if (count == 0) {
            toast("The backup has no words in it");
            return;
        }
        // Gboard keeps the words in memory and writes them back on exit; restarting it makes it read the restored files.
        toast("Words restored. Gboard restarts now");
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                () -> android.os.Process.killProcess(android.os.Process.myPid()), 1500);
    }
    /** Marks a backup file as ours; anything else is refused on import. */
    private static final String BACKUP_FORMAT = "loki-patches-settings";

    /** Opens Android's "Save to" picker with a dated file name; the file is written in onActivityResult. */
    private void exportToFile() {
        String app = appName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        save.addCategory(Intent.CATEGORY_OPENABLE);
        save.setType("application/json");
        save.putExtra(Intent.EXTRA_TITLE, "loki-" + app + "-settings-" + day + ".json");
        try {
            startActivityForResult(save, REQUEST_EXPORT);
        } catch (Exception e) {
            toast("No app can save files on this phone");
        }
    }

    private void importFromFile() {
        Intent open = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        open.addCategory(Intent.CATEGORY_OPENABLE);
        open.setType("*/*");
        open.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
        try {
            startActivityForResult(open, REQUEST_IMPORT);
        } catch (Exception e) {
            toast("No app can open files on this phone");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPACE_TRASH) {
            if (resultCode == RESULT_OK) {
                toast("Moved to the phone's Trash");
                spacePicked.clear();
                spaceData = null;
                loadSpace();
                refresh();
            }
            return;
        }
        if (requestCode == REQUEST_TRASH_OLD) {
            new Thread(() -> {
                int n = app.loki.extension.PhotosFreeMove.oldPhoneFilesTrashed(this);
                runOnUiThread(() -> {
                    if (n > 0) toast(n + (n == 1 ? " old file" : " old files") + " moved to the phone's Trash");
                    refresh();
                });
            }, "loki-photos-old-files").start();
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri file = data.getData();
        if (requestCode == REQUEST_EXPORT) {
            writeBackup(file);
        } else if (requestCode == REQUEST_IMPORT) {
            readBackup(file);
        } else if (requestCode == REQUEST_WORDS_BACKUP) {
            writeGboardWords(file);
        } else if (requestCode == REQUEST_SAVE_REPORT) {
            writeReport(file);
        } else if (requestCode == REQUEST_WORDS_RESTORE) {
            readGboardWords(file);
        }
    }

    /** The backup: which app and versions it came from, when, and the settings themselves. */
    private JSONObject backupJson() throws Exception {
        JSONObject out = new JSONObject();
        out.put("format", BACKUP_FORMAT);
        out.put("formatVersion", 1);
        out.put("app", getPackageName());
        out.put("appName", appName());
        out.put("appVersion", appVersion());
        out.put("patches", version());
        out.put("created", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.ROOT).format(new Date()));
        out.put("settings", linkedIn ? new JSONObject(Settings.exportJson()) : LokiPrefs.toJson(this));
        if (launcherAlias() != null) out.put("drawerIcon", drawerIconOn());
        return out;
    }

    private void writeBackup(Uri file) {
        try (OutputStream stream = getContentResolver().openOutputStream(file, "wt")) {
            if (stream == null) throw new IllegalStateException("no stream");
            stream.write(backupJson().toString(2).getBytes(StandardCharsets.UTF_8));
            toast("Settings saved");
        } catch (Exception e) {
            toast(f("Export failed: %1$s", String.valueOf(e.getMessage())));
        }
    }

    private void readBackup(Uri file) {
        String text;
        try (InputStream stream = getContentResolver().openInputStream(file)) {
            if (stream == null) throw new IllegalStateException("no stream");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int read; (read = stream.read(chunk)) > 0; ) bytes.write(chunk, 0, read);
            text = bytes.toString("UTF-8");
        } catch (Exception e) {
            toast("Couldn't read the file");
            return;
        }
        final JSONObject backup;
        final JSONObject settings;
        try {
            JSONObject parsed = new JSONObject(text.trim());
            if (BACKUP_FORMAT.equals(parsed.optString("format"))) {
                backup = parsed;
                settings = parsed.getJSONObject("settings");
            } else if (linkedIn) {
                // A backup from before the file format: LinkedIn's settings as a bare JSON object.
                backup = null;
                settings = parsed;
            } else {
                toast("This is not a " + BRAND + " backup");
                return;
            }
        } catch (Exception e) {
            toast("This is not a " + BRAND + " backup");
            return;
        }
        if (backup != null && !sameApp(backup.optString("app"))) {
            toast(f("This backup is for %1$s, not %2$s", backup.optString("appName", backup.optString("app")),
                    appName()));
            return;
        }
        String from = backup == null ? tr("an older backup")
                : f("%1$s %2$s, saved %3$s", backup.optString("appName"), backup.optString("appVersion"),
                        backup.optString("created").replace('T', ' ').replaceAll("[+-]\\d{4}$", ""));
        tinted(ask("Import settings?")
                .setMessage(f("Restore %1$s settings from %2$s? Your current settings are replaced.",
                        String.valueOf(settings.length()), from))
                .setPositiveButton(tr("Import"), (dialog, which) -> {
                    try {
                        int count = linkedIn ? Settings.importJson(settings.toString())
                                : LokiPrefs.fromJson(this, settings);
                        if (backup != null && backup.has("drawerIcon") && launcherAlias() != null) {
                            setDrawerIcon(backup.getBoolean("drawerIcon"));
                        }
                        toast(f("%1$s settings imported", count));
                        refresh();
                        if (linkedIn) showRestartBanner();
                    } catch (Exception e) {
                        toast("Import failed");
                    }
                })
                .show());
    }

    /** A clone (Change package name) and the original share settings: compare without the suffix. */
    private boolean sameApp(String backupPackage) {
        String here = getPackageName();
        return !backupPackage.isEmpty() && (here.startsWith(backupPackage) || backupPackage.startsWith(here));
    }

    private void editMutedWords() {
        EditText input = multiline("One word or phrase per line, for example:\nthrilled to announce\nhiring");
        input.setText(Settings.mutedWords());
        tinted(ask("Muted words")
                .setMessage(tr("Posts containing any of these, as whole words, are hidden from your feed. "
                        + "Upper and lower case don't matter."))
                .setView(fieldBox(input))
                .setPositiveButton(tr("Save"), (dialog, which) -> {
                    Settings.setMutedWords(input.getText().toString().trim());
                    refresh();
                })
                .show());
    }

    private void resetSettings() {
        tinted(ask("Reset to defaults?")
                .setMessage(linkedIn
                        ? f("This resets every %1$s setting, including where downloads are saved.", BRAND)
                        : f("This resets every %1$s setting.", BRAND))
                .setPositiveButton(tr("Reset"), (dialog, which) -> {
                    if (linkedIn) {
                        Settings.resetAll();
                    } else {
                        LokiPrefs.reset(this);
                    }
                    toast("Settings reset to defaults");
                    refresh();
                    if (linkedIn) showRestartBanner();
                })
                .show());
    }

    // endregion

    // region Download location

    private void chooseBaseDir() {
        String[] baseDirs = Settings.DOWNLOAD_BASE_DIRS;
        int checked = Math.max(Arrays.asList(baseDirs).indexOf(Settings.downloadBaseDir()), 0);
        tinted(ask("Main folder")
                .setSingleChoiceItems(baseDirs, checked, (dialog, which) -> {
                    Settings.setString(Settings.DOWNLOAD_BASE_DIR, baseDirs[which]);
                    refresh();
                    dialog.dismiss();
                })
                .show());
    }

    private void editFolder() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(Settings.downloadFolder());
        input.setHint(Settings.DEFAULT_DOWNLOAD_FOLDER);
        input.setSelection(input.getText().length());

        TextView help = label("Separate folder levels with \"/\", e.g. LinkedIn/Media. Leave blank to use the " +
                              "main folder.", 13, inkMuted, false);
        help.setPadding(0, dp(8), 0, 0);

        LinearLayout box = column();
        box.setPadding(dp(24), dp(8), dp(24), 0);
        box.addView(input);
        box.addView(help);

        tinted(ask("Subfolder name")
                .setView(box)
                .setPositiveButton(tr("Save"), (dialog, which) -> {
                    Settings.setString(Settings.DOWNLOAD_FOLDER, Settings.sanitizeFolder(input.getText().toString()));
                    refresh();
                })
                .setNeutralButton(tr("Default"), (dialog, which) -> {
                    Settings.setString(Settings.DOWNLOAD_FOLDER, Settings.DEFAULT_DOWNLOAD_FOLDER);
                    refresh();
                })
                .show());
    }

    // endregion

    // region Restart banner

    private View buildRestartBanner() {
        LinearLayout banner = strip(18, 10, 10, 10);
        banner.setBackground(rounded(dark ? 0xFF262626 : 0xFF202124, 16));
        banner.setElevation(dp(8));

        TextView message = label(f("Restart %1$s for the changes to take effect.", appName()), 14, 0xFFFFFFFF, false);
        banner.addView(message, weightOne());

        TextView action = label("RESTART", 14, MaterialYou.settingsAccent(true, 0xFF2DBCB1), true);
        action.setPadding(dp(12), dp(10), dp(12), dp(10));
        action.setBackground(ripple(false));
        action.setOnClickListener(v -> restartApp());
        banner.addView(action);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        params.setMargins(dp(16), 0, dp(16), dp(16));
        banner.setLayoutParams(params);
        banner.setVisibility(View.GONE);
        return banner;
    }

    /** Shown once after the first change, and stays until LinkedIn is restarted. */
    private void showRestartBanner() {
        if (restartBanner.getVisibility() == View.VISIBLE) return;
        restartBanner.setVisibility(View.VISIBLE);
        restartBanner.setTranslationY(dp(24));
        restartBanner.setAlpha(0f);
        restartBanner.animate().alpha(1f).translationY(0f).setDuration(200).start();
    }

    // endregion

    // region View helpers
    //
    // Every screen part above is assembled from these, so paddings and shapes are stated once.

    /** Container that scrolls whatever is put in it. */
    private ScrollView scrolling(View body) {
        ScrollView view = new ScrollView(this);
        view.addView(body);
        return view;
    }

    /** Root frame behind everything, inset for the system bars. */
    private FrameLayout pageFrame() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(background);
        // Apps targeting Android 15+ are drawn edge to edge: keep the screen clear of the status and nav bars.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top, bottom, left, right;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.ime());
                top = bars.top;
                bottom = bars.bottom;
                left = bars.left;
                right = bars.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });
        return root;
    }

    /** Text positioned in its parent: gravity plus the space above and below it. */
    private TextView placed(TextView view, int gravity, int above, int below) {
        view.setGravity(gravity);
        view.setPadding(0, dp(above), 0, dp(below));
        return view;
    }

    /** Dialog builder that already carries the screen's theme, a title and a Cancel button. */
    private AlertDialog.Builder ask(String title) {
        return new AlertDialog.Builder(this, dialogTheme())
                .setTitle(tr(title))
                .setNegativeButton(tr("Cancel"), null);
    }

    /** Plain vertical container. */
    private LinearLayout column() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        return box;
    }

    /** Tappable row: horizontal, vertically centred, padded, with the standard ripple. */
    private LinearLayout strip(int left, int top, int right, int bottom) {
        LinearLayout row = stripPlain(left, top, right, bottom);
        row.setBackground(ripple(false));
        return row;
    }

    private LinearLayout stripPlain(int left, int top, int right, int bottom) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(left), dp(top), dp(right), dp(bottom));
        return row;
    }

    /** Icon of a fixed size, tinted. */
    private ImageView glyph(String path, int color, int sizeDp) {
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(new IconDrawable(path, color));
        icon.setLayoutParams(square(sizeDp));
        return icon;
    }

    /** Dialog or About page: the column the page content sits in. */
    private LinearLayout cardShell(int padTop, int padBottom, boolean centered) {
        LinearLayout card = column();
        if (centered) card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(24), dp(padTop), dp(24), dp(padBottom));
        boolean wallpaperColors = MaterialYou.settingsColors(dark) != null;
        card.setBackground(rounded(wallpaperColors ? background : dark ? 0xFF0B0B0B : 0xFFFFFFFF, 28));
        return card;
    }

    private ImageButton iconButton(String path, String description) {
        ImageButton button = new ImageButton(this);
        button.setImageDrawable(new IconDrawable(path, ink));
        button.setBackground(ripple(true));
        button.setContentDescription(tr(description));
        button.setPadding(dp(13), dp(13), dp(13), dp(13));
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(50), dp(50)));
        return button;
    }

    private TextView label(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(tr(value));
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private EditText multiline(String hint) {
        EditText input = new EditText(this);
        input.setHint(tr(hint));
        input.setMinLines(4);
        input.setGravity(Gravity.TOP);
        return input;
    }

    private LinearLayout fieldBox(EditText input) {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(24), dp(8), dp(24), 0);
        box.addView(input, wide());
        return box;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    /** Card surface with a hairline border. */
    private GradientDrawable bordered() {
        GradientDrawable shape = rounded(surface, 20);
        shape.setStroke(dp(1), divider);
        return shape;
    }

    private LinearLayout.LayoutParams wide() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams weightOne() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private LinearLayout.LayoutParams square(int sizeDp) {
        return new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
    }

    private Drawable ripple(boolean borderless) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(borderless
                ? android.R.attr.selectableItemBackgroundBorderless
                : android.R.attr.selectableItemBackground, value, true);
        return getDrawable(value.resourceId);
    }

    private int dialogTheme() {
        return dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    private String appVersion() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    /** Relaunches LinkedIn from its launcher entry and ends this process, so the patches start again. */
    private void restartApp() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(launch);
        }
        finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    /** LinkedIn's screen is translated; the other apps are English only. */
    private String tr(String text) {
        return linkedIn ? I18n.tr(text) : text;
    }

    private String f(String template, Object... values) {
        return String.format(tr(template), values);
    }

    private void toast(String text) {
        android.widget.Toast.makeText(this, tr(text), android.widget.Toast.LENGTH_SHORT).show();
    }

    String appName() {
        if (linkedIn) return "LinkedIn";
        return LokiLog.appLabel(this);
    }

    /** Version of the bundle that patched this app, stamped at patch time. */
    private String version() {
        return linkedIn ? Settings.patchesVersion() : MenuInfo.patchesVersion();
    }

    /** The disabled launcher entry the patches declare, or {@code null} when this install has none. */
    private ComponentName launcherAlias() {
        ComponentName alias = new ComponentName(this, linkedIn
                ? "app.linkedin.extension.SettingsLauncher" : "app.loki.extension.MenuLauncher");
        try {
            getPackageManager().getActivityInfo(alias, PackageManager.MATCH_DISABLED_COMPONENTS);
            return alias;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean drawerIconOn() {
        ComponentName alias = launcherAlias();
        return alias != null && getPackageManager().getComponentEnabledSetting(alias)
                == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
    }

    private void setDrawerIcon(boolean on) {
        ComponentName alias = launcherAlias();
        if (alias == null) return;
        getPackageManager().setComponentEnabledSetting(alias, on
                        ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
    }

    // endregion
}
