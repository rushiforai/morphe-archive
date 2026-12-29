/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.net.Uri;
import android.os.Environment;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowDownloadManager;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import app.hushpinterest.extension.pinterest.actions.BoardDownloads;
import app.hushpinterest.extension.pinterest.actions.BoardFolders;
import app.hushpinterest.extension.pinterest.actions.BoardShuffle;
import app.hushpinterest.extension.pinterest.actions.ExternalBrowser;
import app.hushpinterest.extension.pinterest.actions.PinchZoom;
import app.hushpinterest.extension.pinterest.actions.LongPressDownloadForTests;
import app.hushpinterest.extension.pinterest.actions.LongPressDownloadTest;
import app.hushpinterest.extension.pinterest.actions.PinDownloads;
import app.hushpinterest.extension.pinterest.actions.SaveAndDownloadForTests;
import app.hushpinterest.extension.pinterest.actions.SystemShare;
import app.hushpinterest.extension.pinterest.ads.Ads;
import app.hushpinterest.extension.pinterest.ads.AiPins;
import app.hushpinterest.extension.pinterest.ads.BlockedPeople;
import app.hushpinterest.extension.pinterest.ads.BlockedPeopleForTests;
import app.hushpinterest.extension.pinterest.ads.BlurredPinsForTests;
import app.hushpinterest.extension.pinterest.ads.SavesFirst;
import app.hushpinterest.extension.pinterest.ads.SavesFirstTest;
import app.hushpinterest.extension.pinterest.ads.FeedFilter;
import app.hushpinterest.extension.pinterest.ads.HomeFeed;
import app.hushpinterest.extension.pinterest.ads.SavedPins;
import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.ads.SeenPinsForTests;
import app.hushpinterest.extension.pinterest.ads.Shopping;
import app.hushpinterest.extension.pinterest.privacy.ActivityHistory;
import app.hushpinterest.extension.pinterest.privacy.ActivityHistoryForTests;
import app.hushpinterest.extension.pinterest.privacy.Analytics;
import app.hushpinterest.extension.pinterest.privacy.AdvertisingId;
import app.hushpinterest.extension.pinterest.notifications.PushNotificationsTest;
import app.hushpinterest.extension.pinterest.privacy.LinkTracking;
import app.hushpinterest.extension.pinterest.privacy.PlainPinLinks;
import app.hushpinterest.extension.pinterest.privacy.RecentsPreview;
import app.hushpinterest.extension.pinterest.ui.AmoledBlack;
import app.hushpinterest.extension.pinterest.ui.CloseupButtons;
import app.hushpinterest.extension.pinterest.ui.CustomFontForTests;
import app.hushpinterest.extension.pinterest.ui.InterfaceControls;
import app.hushpinterest.extension.pinterest.ui.Experiments;
import app.hushpinterest.extension.pinterest.ui.MessagesBar;
import app.hushpinterest.extension.pinterest.ui.PostedDate;
import app.hushpinterest.extension.pinterest.ui.SaveToBoard;
import app.hushpinterest.extension.pinterest.ui.SaveToBoardTest;
import app.hushpinterest.extension.pinterest.ui.SearchSuggestions;
import app.hushpinterest.extension.pinterest.ui.UiHooks;
import app.hushpinterest.extension.pinterest.ui.UiHooksForTests;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * What Pause and safe mode promise: every hook a switch runs takes Pinterest's own path, and every
 * saved value stays as it is.
 *
 * <p>Each probe is one hook with its switch on. It must change what Pinterest does while HushPinterest
 * runs, which is the control, and leave it alone while paused. A family that gains a switch
 * without a probe here fails the first test.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = LongPressDownloadTest.NativeMenu.class)
public class PausedHooksTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int MEASURE_SPEC = View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST);
    private static final String TRACKED_LINK = "https://www.pinterest.com/pin/123456/?utm_source=share&keep=1";
    private static final String INVITE_LINK = "https://pin.it/Probe123";

    /** Pinterest's kind of shared object, as its enum names a pin. */
    enum ProbeKind { PIN }
    private static final Map<String, Object> PIN = Map.of("id", "123456", "images", Map.of(
            "orig", Map.of("url", "https://i.pinimg.com/originals/pin.jpg")));
    /** A pin as a board's own page carries it: saved to board 4242. */
    private static final Map<String, Object> BOARD_PIN = Map.of("id", "654321", "images", Map.of(),
            "board", Map.of("id", "4242"));
    private enum Tab { CREATE, NOTIFICATIONS, SEARCH }
    private enum Source { PIN }
    private enum Task { TAG_APPSFLYER_INIT }

    /** Stands in for Pinterest's obfuscated Gson annotation: any annotation with a String value(). */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Json {
        String value();

        String[] alternate() default {};
    }

    /** A pin with the fields the feed families read. */
    static final class ProbePin {
        @Json("is_promoted") Boolean promoted;
        @Json("ai_disclosures") List<Integer> aiDisclosures;
        @Json("is_shoppable") Boolean shoppable;
        @Json("affiliate_link") String affiliateLink;
        @Json("grid_title") String gridTitle;
        @Json("is_video") Boolean video;
        @Json("created_at") Date createdAt;
        @Json("is_owned_by_viewer") Boolean owned;
    }

    /** One of Home's extra tabs, a Deal Board. */
    static final class ProbeDealTab {
        @Json("tab_type") String type = "deal_ads_board";
    }

    /** A pin with an ID, which Hide pins you've already seen notes by. */
    static final class ProbeSeenPin {
        @Json("id") String id = "5252";
        @Json("grid_title") String gridTitle = "";
    }

    /** 14.44.0's "More ideas for your board" card: a board's name and header over its images. */
    static final class ProbeBoardIdeas {
        @Json("board_id") String boardId = "4242";
        @Json("board_name") String boardName = "Kitchen";
        @Json("header_text") String header = "More ideas for your board";
        @Json("image_dominant_color_rgb") List<String> colors = Collections.singletonList("#aabbcc");
    }

    /** A "Refine your search" list on a results page, known by its story type (14.45.0, #48). */
    static final class ProbeRefineStory {
        @Json("story_type") String storyType = "related_searches_organic";
    }

    /** Someone blocked on Pinterest, and a pin they saved (#65). */
    static final class ProbeBlockedUser {
        @Json("id") String id = "6565";
        @Json("username") String username = "probe_blocked";
    }

    static final class ProbeBlockedPin {
        @Json("id") String id = "6566";
        @Json("grid_title") String gridTitle = "";
        @Json("pinner") ProbeBlockedUser pinner = new ProbeBlockedUser();
    }

    /** One hook with its switch on: true when it changed what Pinterest would have done. */
    interface Probe {
        boolean changedPinterest();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        for (BooleanSetting setting : settingsSwitches()) setting.resetToDefault();
        PatchFamily.capabilitiesForTests = null;
        PatchFamily.inBuildForTests = null;
        ReleaseCheckForTests.forget();
        BackupFile.forget();
        Utils.setActivity(null);
        HookStatus.clear();
    }

    /**
     * The settings entry's own switches, which no family owns, one probe each, held to the same
     * promise as a family's: paused, or before the settings are ready, a start makes no request and
     * writes no file.
     */
    private static Map<BooleanSetting, Probe> entryProbes() {
        Map<BooleanSetting, Probe> probes = new LinkedHashMap<>();
        // Loads the check's own settings here, with the context, so a probe run without one reads
        // them rather than loading them.
        ReleaseCheck.Stored.CHECKED_AT.savedValue();
        // A Pinterest start a day after the last try asks GitHub for the newest release.
        probes.put(Settings.CHECK_FOR_RELEASES, ReleaseCheckForTests::aStartAsksGitHub);
        // A start with a backup file picked has a write due.
        BackupFile.Stored.FILE.savedValue();
        probes.put(Settings.KEEP_BACKUP, () -> {
            BackupFile.forgetTheWaitForTests();
            BackupFile.onPinterestStart();
            return BackupFile.isWaiting();
        });
        return probes;
    }

    /** A page of a promoted or labeled pin and a plain one: true when the filter took one out. */
    private static boolean filtersOut(ProbePin marked) {
        List<Object> page = new ArrayList<>(Arrays.asList(marked, new ProbePin()));
        return FeedFilter.filter(page).size() != page.size();
    }

    /** A download toast reaching the container: true when the hook drops it. */
    private static boolean dropsDownloadToast() {
        UiHooksForTests.downloadToast(StringBuilder.class);
        try {
            return UiHooks.hideSaveToast(new StringBuilder());
        } finally {
            UiHooksForTests.downloadToast(null);
        }
    }

    /** A dark-mode toast with its white fill, as the container hands it over: true when it turned black. */
    private static boolean paintsToastBlack() {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        LinearLayout toast = new LinearLayout(context.createConfigurationContext(night));
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(Color.WHITE);
        toast.setBackground(fill);
        AmoledBlack.toast(toast);
        return fill.getColor().getDefaultColor() == Color.BLACK;
    }

    /** A save toast reaching the container: true when the hook drops it. */
    private static boolean dropsSaveToast() {
        UiHooksForTests.saveToast(StringBuilder.class);
        try {
            return UiHooks.hideSaveToast(new StringBuilder());
        } finally {
            UiHooksForTests.saveToast(null);
        }
    }

    /** A topic suggestion row Pinterest binds: true when the hook hid it. */
    private static boolean hidesTopicRow() {
        View row = new View(RuntimeEnvironment.getApplication());
        UiHooks.topicSuggestions(row);
        return row.getVisibility() == View.GONE;
    }

    /** The id Pinterest's resources give the title row's chevron, which the test app doesn't have. */
    private static final int TITLE_CHEVRON_ID = 0x7f0b1234;

    /** A pop-up banner whose X, the one id its resources know, closes it the way Pinterest's dismissal does. */
    private static boolean closesPopupBanner() {
        Context app = RuntimeEnvironment.getApplication();
        Resources base = app.getResources();
        Resources named = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) {
                return "bannerOverlay_dismiss_icon_button".equals(name) && "id".equals(type) ? TITLE_CHEVRON_ID : 0;
            }
        };
        FrameLayout banner = new FrameLayout(app) {
            @Override public Resources getResources() { return named; }
        };
        View dismiss = new View(app);
        dismiss.setId(TITLE_CHEVRON_ID);
        dismiss.setOnClickListener(clicked -> banner.setVisibility(View.GONE));
        banner.addView(dismiss);
        UiHooks.popupBanner(banner);
        return banner.getVisibility() != View.VISIBLE;
    }

    /** A creator row with an avatar and a name: true when the name was hidden. */
    private static boolean hidesCreatorName() {
        Context app = RuntimeEnvironment.getApplication();
        LinearLayout row = new LinearLayout(app);
        View avatar = new View(app);
        TextView name = new TextView(app);
        row.addView(avatar);
        row.addView(name);
        UiHooks.creatorName(avatar);
        return name.getVisibility() != View.VISIBLE;
    }

    /** A closeup title module holding its row, the way Pinterest builds it. */
    private static LinearLayout titleModule() {
        // Pinterest's resources know the title row's chevron by name; the test app's don't.
        Context app = RuntimeEnvironment.getApplication();
        Resources base = app.getResources();
        Resources named = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) {
                return "closeup_metadata_expand_chevron".equals(name) && "id".equals(type) ? TITLE_CHEVRON_ID : super.getIdentifier(name, type, owner);
            }
        };
        Context pinterest = new ContextWrapper(app) {
            @Override public Resources getResources() { return named; }
        };
        LinearLayout module = new LinearLayout(pinterest);
        LinearLayout row = new LinearLayout(pinterest);
        row.addView(new TextView(pinterest));
        View chevron = new View(pinterest);
        chevron.setId(TITLE_CHEVRON_ID);
        row.addView(chevron);
        module.addView(row);
        return module;
    }

    /** A closeup title module taking a pin with a date: true when a line was added under its row. */
    private static boolean addsPostedDate() {
        LinearLayout module = titleModule();
        ProbePin pin = new ProbePin();
        pin.createdAt = new Date(1_791_806_400_000L);
        PostedDate.show(module, pin);
        return module.getChildCount() > 1;
    }

    /** A closeup title module taking a picture with a known size: true when a line was added. */
    private static boolean addsImageSize() {
        Map<String, Object> image = new LinkedHashMap<>();
        image.put("url", "https://i.pinimg.com/736x/aa/bb/cc/aabbcc.jpg");
        image.put("width", 736);
        image.put("height", 1104);
        Map<String, Object> pin = new LinkedHashMap<>();
        pin.put("id", "123456789");
        pin.put("images", Collections.singletonMap("736x", image));
        pin.put("videos", null);
        LinearLayout module = titleModule();
        PostedDate.showSize(module, pin);
        return module.getChildCount() > 1;
    }

    /** A pin page's visual search crops handed over: true when they were withheld. */
    private static boolean withholdsVisualSearchCrops() {
        ArrayList<Object> crops = new ArrayList<>();
        return UiHooks.visualSearchThumbnails(crops) != crops;
    }

    /** A closeup button handed over: true when it went GONE. */
    private static boolean hidesCloseupButton(boolean back) {
        View button = new View(RuntimeEnvironment.getApplication());
        if (back) CloseupButtons.backArrow(button);
        else CloseupButtons.lens(button);
        return button.getVisibility() == View.GONE;
    }

    /** A closeup button handed over that Pinterest then shows: true when it was kept GONE. */
    private static boolean keepsCloseupButtonHidden(boolean back) {
        View button = new View(RuntimeEnvironment.getApplication());
        if (back) CloseupButtons.backArrow(button);
        else CloseupButtons.lens(button);
        return CloseupButtons.visibility(button, View.VISIBLE) != View.VISIBLE;
    }

    /** One button of the row under a pin's picture: hidden when handed over, and kept GONE after. */
    private static List<Probe> actionButton(int which) {
        return Arrays.asList(() -> UiHooksForTests.hidesActionButton(which, false), () -> UiHooksForTests.hidesActionButton(which, true));
    }

    /** The Remix button Pinterest builds: true when the hook hid it. */
    private static boolean hidesRemix() {
        View remix = new View(RuntimeEnvironment.getApplication());
        CloseupButtons.remix(remix);
        return remix.getVisibility() == View.GONE;
    }

    /** A topic suggestion row Pinterest binds and then measures: true when the measure folded. */
    private static boolean foldsTopicRow() {
        View row = new View(RuntimeEnvironment.getApplication());
        UiHooks.topicSuggestions(row);
        return UiHooks.topicSuggestionsMeasureSpec(row, MEASURE_SPEC) != MEASURE_SPEC;
    }

    /** A recent search Pinterest binds on the typing screen: true when the hook hid it. */
    private static boolean hidesRecentSearchRow() {
        View row = new View(RuntimeEnvironment.getApplication());
        UiHooks.recentSearchRow(row, true);
        return row.getVisibility() == View.GONE;
    }

    /** A recent search Pinterest binds and then measures: true when the measure folded. */
    private static boolean foldsRecentSearchRow() {
        View row = new View(RuntimeEnvironment.getApplication());
        UiHooks.recentSearchRow(row, true);
        return UiHooks.recentSearchRowMeasureSpec(row, MEASURE_SPEC) != MEASURE_SPEC;
    }

    /** Pinterest's consent vendors, the constant the Meta ad SDK check is asked with. */
    private enum ConsentVendor { META_AUDIENCE_NETWORK }

    private static Map<BooleanSetting, List<Probe>> probes() {
        // Every hook is in this build, so the filter reads each family's switch.
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS, PatchFamily.HIDE_ADVERTISING_ID,
                PatchFamily.FIX_PUSH_NOTIFICATIONS, PatchFamily.FOLD_RELATED_PINS, PatchFamily.HIDE_RECENTS_PREVIEW);
        Map<BooleanSetting, List<Probe>> probes = new LinkedHashMap<>();
        // A promoted pin leaves the page, and an ad-only view stays hidden and sizeless.
        probes.put(Settings.HIDE_ADS, Arrays.asList(
                () -> {
                    ProbePin ad = new ProbePin();
                    ad.promoted = true;
                    return filtersOut(ad);
                },
                () -> Ads.adViewVisibility(View.VISIBLE) != View.VISIBLE,
                Ads::skipGoogleAds,
                () -> Ads.skipMetaConsent(ConsentVendor.META_AUDIENCE_NETWORK),
                Ads::killInterstitials,
                Ads::skipInterstitials,
                () -> Ads.adViewMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC));
        // A pin Pinterest labels as AI-modified leaves the page.
        probes.put(Settings.HIDE_AI_PINS, Collections.singletonList(() -> {
            ProbePin labeled = new ProbePin();
            labeled.aiDisclosures = Collections.singletonList(1);
            return filtersOut(labeled);
        }));
        // A pin whose own title says it's AI art leaves the page.
        probes.put(Settings.HIDE_AI_SELF_DESCRIBED, Collections.singletonList(() -> {
            ProbePin says = new ProbePin();
            says.gridTitle = "AI art";
            return filtersOut(says);
        }));
        // Every pin list asks for the AI label, and the pin page binds it with the pin.
        probes.put(Settings.AI_LABEL_FIRST, Collections.singletonList(AiPins::labelFirst));
        // An AI-labeled pin stays in place with its cell blurred, and a tap shows it.
        probes.put(Settings.BLUR_AI_PINS, Collections.singletonList(BlurredPinsForTests::blursAiPin));
        probes.put(Settings.HIDE_SHOPPING, Arrays.asList(() -> {
            ProbePin product = new ProbePin();
            product.shoppable = true;
            return filtersOut(product);
        }, () -> Shopping.withoutDealBoards(Collections.singletonList(new ProbeDealTab())).isEmpty(),
                () -> UiHooks.closeupShoppingVisibility(View.INVISIBLE) != View.INVISIBLE,
                () -> UiHooks.closeupShoppingMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC));
        // A pin tagged Paid link leaves the page.
        probes.put(Settings.HIDE_PAID_LINKS, Collections.singletonList(() -> {
            ProbePin paid = new ProbePin();
            paid.affiliateLink = "https://shop.example/desk";
            return filtersOut(paid);
        }));
        // A pin Pinterest marks as a video leaves the page.
        probes.put(Settings.HIDE_VIDEO_PINS, Collections.singletonList(() -> {
            ProbePin video = new ProbePin();
            video.gridTitle = "";
            video.video = true;
            return filtersOut(video);
        }));
        // Home's request asks whether each pin is saved, which is what its pages are judged by.
        probes.put(Settings.HIDE_SAVED_PINS, Collections.singletonList(
                () -> !"pin.{id}".equals(SavedPins.homeFields("pin.{id}"))));
        // Search's and More to explore's requests ask the same, a saved pin leaves a search page, and More
        // to explore's filter is told to drop one.
        probes.put(Settings.HIDE_SAVED_PINS_ELSEWHERE, Arrays.asList(
                () -> !"pin.{id}".equals(SavedPins.elsewhereFields("pin.{id}")),
                () -> {
                    ProbePin mine = new ProbePin();
                    mine.owned = true;
                    List<Object> page = Arrays.asList(mine, new ProbePin());
                    return SavedPins.searchPage(page) != page;
                },
                () -> {
                    ProbePin mine = new ProbePin();
                    mine.owned = true;
                    return SavedPins.dropRelated(mine);
                }));
        // A pin Home brought comes on screen, and the next Home page leaves it out (#52).
        probes.put(Settings.HIDE_SEEN_PINS, Collections.singletonList(() -> {
            SeenPinsForTests.clear();
            ProbeSeenPin pin = new ProbeSeenPin();
            SeenPinsForTests.homePage(new ArrayList<>(Collections.singletonList(pin)));
            SeenPins.shown(pin);
            List<Object> next = new ArrayList<>(Collections.singletonList(pin));
            SeenPinsForTests.homePage(next);
            return next.isEmpty();
        }));
        // The same for a search page, on its own switch.
        probes.put(Settings.HIDE_SEEN_PINS_SEARCH, Collections.singletonList(() -> {
            SeenPinsForTests.clear();
            ProbeSeenPin pin = new ProbeSeenPin();
            List<Object> page = Arrays.asList(pin, new ProbePin());
            SavedPins.searchPage(page);
            SeenPins.shown(pin);
            return SavedPins.searchPage(page) != page;
        }));
        // Home's board ideas card leaves the page, and a pin's "See more like this?" bubble is turned down.
        probes.put(Settings.HIDE_HOME_SUGGESTIONS, Arrays.asList(() -> {
            List<Object> page = new ArrayList<>(Arrays.asList(new ProbeBoardIdeas(), new ProbePin()));
            return FeedFilter.filter(page).size() != page.size();
        }, () -> UiHooks.feedbackFlyout(Boolean.TRUE) != Boolean.TRUE));
        // A results page's "Refine your search" lists leave it.
        probes.put(Settings.HIDE_REFINE_SEARCH, Arrays.asList(() -> {
            List<Object> page = new ArrayList<>(Arrays.asList(new ProbeRefineStory(), new ProbePin()));
            return FeedFilter.filter(page).size() != page.size();
        }));
        // A block that went through is noted, and that person's pin leaves the page (#65). Blur blocked
        // people's pins would keep it in place instead, and has its own probe, so it's off for this one.
        probes.put(Settings.HIDE_BLOCKED_PEOPLE, Arrays.asList(() -> {
            boolean blur = Settings.BLUR_BLOCKED_PINS.savedValue();
            Settings.BLUR_BLOCKED_PINS.save(false);
            try {
                BlockedPeopleForTests.clear();
                BlockedPeople.changed(new ProbeBlockedUser(), "6565", 1);
                List<Object> page = new ArrayList<>(Arrays.asList(new ProbeBlockedPin(), new ProbePin()));
                return FeedFilter.filter(page).size() != page.size();
            } finally {
                Settings.BLUR_BLOCKED_PINS.save(blur);
            }
        }));
        // A board Pinterest would move to its recommendations tab stays on All saves.
        probes.put(Settings.BOARDS_OPEN_ON_SAVES, Collections.singletonList(() -> SavesFirst.staysOnSaves(SavesFirstTest.Tab.Ideas)));
        // A pin a muted word takes out stays in place with its cell blurred, and a tap shows it.
        probes.put(Settings.BLUR_MUTED_PINS, Collections.singletonList(BlurredPinsForTests::blursMutedPin));
        // A pin from someone you've blocked stays in place with its cell blurred, and a tap shows it.
        probes.put(Settings.BLUR_BLOCKED_PINS, Collections.singletonList(BlurredPinsForTests::blursBlockedPin));
        probes.put(Settings.KEEP_HOME_FEED, Arrays.asList(() -> HomeFeed.holdResumeRefresh(10 * 60 * 1000L),
                () -> HomeFeed.holdHomeRefresh(null, 1)));
        // Back on a scrolled-down Home goes on out instead of jumping to the top.
        probes.put(Settings.BACK_LEAVES_HOME, Arrays.asList(HomeFeed::leave));
        // Home's refresh pill never comes up after time away (#48).
        probes.put(Settings.HIDE_REFRESH_PILL, Arrays.asList(HomeFeed::hideRefreshPill));
        probes.put(Settings.DISABLE_ANALYTICS, Arrays.asList(Analytics::blockUpload,
                () -> Analytics.blockTask(Task.TAG_APPSFLYER_INIT), PausedHooksTest::quietsSdkConnection));
        probes.put(Settings.STRIP_LINK_TRACKING, Arrays.asList(
                () -> !TRACKED_LINK.equals(LinkTracking.cleanText(TRACKED_LINK).toString()),
                () -> !TRACKED_LINK.equals(LinkTracking.putStringExtra(new Intent(), Intent.EXTRA_TEXT,
                        TRACKED_LINK).getStringExtra(Intent.EXTRA_TEXT)),
                () -> !TRACKED_LINK.contentEquals(LinkTracking.putTextExtra(new Intent(), Intent.EXTRA_TEXT,
                        TRACKED_LINK).getCharSequenceExtra(Intent.EXTRA_TEXT)),
                () -> !TRACKED_LINK.contentEquals(LinkTracking.newPlainText("Pin link", TRACKED_LINK)
                        .getItemAt(0).getText())));
        // A pin's own invite link, seen as Pinterest makes it, is shared and copied as the plain link.
        probes.put(Settings.PLAIN_PIN_LINKS, Arrays.asList(
                () -> {
                    PlainPinLinks.invite(ProbeKind.PIN, "123456", INVITE_LINK);
                    return !INVITE_LINK.equals(LinkTracking.cleanText(INVITE_LINK).toString());
                },
                () -> !INVITE_LINK.equals(LinkTracking.putStringExtra(new Intent(), Intent.EXTRA_TEXT,
                        INVITE_LINK).getStringExtra(Intent.EXTRA_TEXT)),
                () -> !INVITE_LINK.contentEquals(LinkTracking.newPlainText("Pin link", INVITE_LINK)
                        .getItemAt(0).getText()),
                // A share straight to one app gets the plain link in its text before the app opens.
                () -> {
                    Intent share = new Intent().putExtra(Intent.EXTRA_TEXT, INVITE_LINK);
                    PlainPinLinks.directShare(null, INVITE_LINK, share);
                    return !INVITE_LINK.equals(share.getStringExtra(Intent.EXTRA_TEXT));
                }));
        probes.put(Settings.HIDE_ADVERTISING_ID, Arrays.asList(
                () -> !"real".equals(AdvertisingId.id("real")),
                () -> AdvertisingId.limitTracking(false),
                () -> AdvertisingId.skipBrowserId("pid")));
        probes.put(Settings.HIDE_RECENTS_PREVIEW, Collections.singletonList(RecentsPreview::hidden));
        // A like, an unlike, a comment and a reply each change the list.
        probes.put(Settings.LIKE_COMMENT_HISTORY, Arrays.asList(
                () -> ActivityHistoryForTests.notes(() -> ActivityHistory.likeSent(null, "4242", 1)),
                () -> ActivityHistoryForTests.unlikes("4242"),
                () -> ActivityHistoryForTests.notes(() -> ActivityHistory.commentPosted("4242", "Nice")),
                () -> ActivityHistoryForTests.notes(() -> ActivityHistory.replyPosted("4242", "Thanks"))));
        probes.put(Settings.DOWNLOAD_PINS, Collections.singletonList(PausedHooksTest::queuesPinDownload));
        probes.put(Settings.SAVE_IN_PINTEREST_FOLDER, Collections.singletonList(PausedHooksTest::savesInPinterestsFolder));
        probes.put(Settings.DOWNLOAD_UNMETERED_ONLY, Collections.singletonList(
                () -> queuesWithDownloadPins(request -> !request.getAllowedOverMetered())));
        probes.put(Settings.DOWNLOAD_NO_ROAMING, Collections.singletonList(
                () -> queuesWithDownloadPins(request -> !request.getAllowedOverRoaming())));
        probes.put(Settings.COPY_IMAGE, Collections.singletonList(() -> offersImageRow("CopyImage")));
        probes.put(Settings.SHARE_IMAGE, Collections.singletonList(() -> offersImageRow("ShareImage")));
        probes.put(Settings.SAVE_DOWNLOADED_PINS, Collections.singletonList(() -> withDownloadPins(() -> SaveAndDownloadForTests.savesADownload(PIN))));
        probes.put(Settings.DOWNLOAD_SAVED_PINS, Collections.singletonList(() -> withDownloadPins(() -> SaveAndDownloadForTests.downloadsASave(PIN))));
        probes.put(Settings.DOWNLOAD_BOARD, Collections.singletonList(() -> BoardDownloads.record(Collections.singletonList(BOARD_PIN))));
        probes.put(Settings.BOARD_FOLDERS, Collections.singletonList(BoardFolders::on));
        probes.put(Settings.SHUFFLE_BOARDS, Collections.singletonList(BoardShuffle::active));
        probes.put(Settings.LONG_PRESS_DOWNLOAD, Collections.singletonList(PausedHooksTest::addsLongPressDownload));
        probes.put(Settings.LONG_PRESS_VIEW, Collections.singletonList(LongPressDownloadForTests::addsViewButton));
        probes.put(Settings.VIEWER_ARROWS, Collections.singletonList(LongPressDownloadForTests::viewerHasArrows));
        probes.put(Settings.LONG_PRESS_COPY, Collections.singletonList(LongPressDownloadForTests::addsCopyButton));
        probes.put(Settings.LONG_PRESS_DELETE, Collections.singletonList(LongPressDownloadForTests::addsDeleteButton));
        probes.put(Settings.LONG_PRESS_STAYS, Collections.singletonList(() -> withActivity(LongPressDownloadForTests::keepsMenuOpen)));
        probes.put(Settings.LONG_PRESS_HIDE_SAVE, Collections.singletonList(() -> LongPressDownloadForTests.hidesButton(LongPressDownloadForTests.SAVE)));
        probes.put(Settings.LONG_PRESS_HIDE_SEND, Collections.singletonList(() -> LongPressDownloadForTests.hidesButton(LongPressDownloadForTests.SEND)));
        probes.put(Settings.LONG_PRESS_HIDE_SEARCH, Collections.singletonList(() -> LongPressDownloadForTests.hidesButton(LongPressDownloadForTests.SEARCH)));
        probes.put(Settings.LONG_PRESS_HIDE_SEND_APP, Collections.singletonList(() -> LongPressDownloadForTests.hidesButton(LongPressDownloadForTests.SEND_APP)));
        probes.put(Settings.LONG_PRESS_HIDE_SEE_MORE, Collections.singletonList(
                () -> Experiments.group("android_see_more_see_less_long_press") != null));
        probes.put(Settings.EXTERNAL_BROWSER, Collections.singletonList(() -> withActivity(activity -> {
            ResolveInfo browser = new ResolveInfo();
            browser.activityInfo = new ActivityInfo();
            browser.activityInfo.packageName = "com.example.browser";
            browser.activityInfo.name = "com.example.browser.BrowserActivity";
            browser.activityInfo.exported = true;
            Intent query = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/"))
                    .addCategory(Intent.CATEGORY_BROWSABLE);
            Shadows.shadowOf(activity.getPackageManager()).addResolveInfoForIntent(query, browser);
            boolean opened = ExternalBrowser.open("https://example.org/recipe?keep=1", PIN);
            Intent launched = Shadows.shadowOf(activity).getNextStartedActivity();
            assertEquals("browser result must match an actual launch", opened, launched != null);
            if (launched != null) {
                assertEquals("com.example.browser", launched.getPackage());
                assertEquals("https://example.org/recipe?keep=1", launched.getDataString());
            }
            return launched != null;
        })));
        probes.put(Settings.SYSTEM_SHARE, Collections.singletonList(() -> withActivity(activity -> {
            boolean opened = SystemShare.open(PIN, Source.PIN);
            Intent launched = Shadows.shadowOf(activity).getNextStartedActivity();
            assertEquals("share result must match an actual chooser", opened, launched != null);
            if (launched != null) {
                assertEquals(Intent.ACTION_CHOOSER, launched.getAction());
                Intent send = launched.getParcelableExtra(Intent.EXTRA_INTENT);
                assertEquals("https://www.pinterest.com/pin/123456/", send.getStringExtra(Intent.EXTRA_TEXT));
            }
            return launched != null;
        })));
        probes.put(Settings.HIDE_SCREENSHOT_SHARE, Collections.singletonList(UiHooks::hideScreenshotShare));
        probes.put(Settings.HIDE_ASSISTANT, Collections.singletonList(UiHooks::hideAssistant));
        probes.put(Settings.HIDE_AI_TIPS, Collections.singletonList(
                () -> Experiments.group("android_closeup_genai_insights") != null));
        probes.put(Settings.HIDE_SEARCH_HISTORY, Arrays.asList(
                () -> UiHooks.searchHistoryVisibility(View.INVISIBLE) != View.INVISIBLE,
                () -> UiHooks.searchHistoryMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC,
                PausedHooksTest::hidesRecentSearchRow, PausedHooksTest::foldsRecentSearchRow));
        probes.put(Settings.HIDE_NAV_CREATE, Arrays.asList(() -> hidesNavigation(Tab.CREATE),
                () -> hidesGreetingButton("home_feed_greeting_header_create_icon")));
        probes.put(Settings.HIDE_NAV_NOTIFICATIONS, Arrays.asList(() -> hidesNavigation(Tab.NOTIFICATIONS),
                () -> hidesGreetingButton("home_feed_greeting_header_newshub_icon")));
        probes.put(Settings.HIDE_NAV_SEARCH, Arrays.asList(() -> hidesNavigation(Tab.SEARCH),
                () -> InterfaceControls.searchBarBelow(1) == 0));
        // The dot on the bell at the top of Home is hidden as Pinterest's indicator shows it (#48).
        probes.put(Settings.HIDE_NAV_BADGE, Collections.singletonList(PausedHooksTest::hidesNotificationsDot));
        probes.put(Settings.MESSAGES_TAB, Collections.singletonList(MessagesBar::addsMessages));
        probes.put(Settings.HIDE_BAR_NAMES, Collections.singletonList(() -> !InterfaceControls.barNames(1)));
        probes.put(Settings.SEARCH_BAR_TOP, Collections.singletonList(
                () -> Experiments.group("android_search_fos_parity_v3") != null));
        probes.put(Settings.SEARCH_TAB_KEYBOARD, Collections.singletonList(() -> {
            UiHooksForTests.SearchWindow window = new UiHooksForTests.SearchWindow();
            return window.press(window.searchTab, UiHooksForTests.Screen.SEARCH_LANDING) != 0;
        }));
        probes.put(Settings.BLANK_SEARCH_PAGE, Arrays.asList(PausedHooksTest::blanksSearchPage,
                () -> InterfaceControls.searchBarBelow(1) == 0));
        probes.put(Settings.HIDE_SEARCH_SUGGESTIONS, Collections.singletonList(() -> SearchSuggestions.drop(
                "{\"action\":{\"search_query\":\"x\"},\"display\":{\"background_color_hex\":\"#E8DCCB\"}}")));
        probes.put(Settings.HIDE_HOME_TABS, Collections.singletonList(() -> InterfaceControls.homeTabsHeight(
                namedView("home_feed_view_pager_tab_layout"), MEASURE_SPEC, MEASURE_SPEC) != MEASURE_SPEC));
        probes.put(Settings.HIDE_HEADER_BUTTONS, Collections.singletonList(() -> {
            View header = namedView("end_container_icon_bt");
            InterfaceControls.headerButtons(header);
            return header.getVisibility() != View.INVISIBLE;
        }));
        probes.put(Settings.HIDE_CREATOR_HUB, Arrays.asList(() -> {
            List<Object> buttons = new ArrayList<>();
            UiHooks.creatorHubButton(buttons, "Creator Hub");
            return buttons.isEmpty();
        }, () -> UiHooks.boardSuggestionsVisibility(View.VISIBLE) != View.VISIBLE,
                () -> UiHooks.boardSuggestionsMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC));
        probes.put(Settings.BLACK_BOTTOM_BAR, Collections.singletonList(PausedHooksTest::paintsBottomBarBlack));
        probes.put(Settings.BLACK_GESTURE_STRIP, Collections.singletonList(UiHooksForTests::paintsGestureStripBlack));
        probes.put(Settings.BLACK_COMMENTS, Collections.singletonList(() -> paintsSheetBlack("comment_bottom_bar")));
        probes.put(Settings.BLACK_PIN_MENU, Arrays.asList(() -> paintsSheetBlack("modal_container"), PausedHooksTest::paintsMenuCardBlack));
        probes.put(Settings.BLACK_SAVE_SHEET, Collections.singletonList(() -> paintsSheetBlack("draggable_sheet")));
        probes.put(Settings.BLACK_SHEETS, Arrays.asList(() -> paintsSheetBlack("gestalt_sheet_footer"), () -> paintsSheetBlack("lego_modal_container")));
        probes.put(Settings.BLACK_BOARDS, Arrays.asList(PausedHooksTest::paintsBoardBarBlack,
                PausedHooksTest::paintsBoardHeaderBlack, PausedHooksTest::tintsProfileFilters));
        probes.put(Settings.BLACK_TOASTS, Collections.singletonList(PausedHooksTest::paintsToastBlack));
        probes.put(Settings.BLACK_BUTTONS, Collections.singletonList(UiHooksForTests::tintsButtonBlack));
        probes.put(Settings.HIDE_CLOSEUP_BACK, Arrays.asList(() -> hidesCloseupButton(true), () -> keepsCloseupButtonHidden(true)));
        probes.put(Settings.HIDE_CLOSEUP_LENS, Arrays.asList(() -> hidesCloseupButton(false), () -> keepsCloseupButtonHidden(false)));
        probes.put(Settings.HIDE_CLOSEUP_SEARCH_LABEL, Collections.singletonList(() -> !CloseupButtons.searchLabel(true)));
        probes.put(Settings.HIDE_CLOSEUP_LIKE, actionButton(UiHooksForTests.LIKE));
        probes.put(Settings.HIDE_CLOSEUP_COMMENTS, actionButton(UiHooksForTests.COMMENTS));
        probes.put(Settings.HIDE_CLOSEUP_SHARE, actionButton(UiHooksForTests.SHARE));
        probes.put(Settings.HIDE_CLOSEUP_MORE, actionButton(UiHooksForTests.MORE));
        probes.put(Settings.HIDE_CLOSEUP_REMIX, Arrays.asList(PausedHooksTest::hidesRemix, () -> {
            View remix = new View(RuntimeEnvironment.getApplication());
            CloseupButtons.remix(remix);
            return CloseupButtons.visibility(remix, View.VISIBLE) != View.VISIBLE;
        }));
        // #48: a pin made with Shuffles answers that it wasn't, so the chip is never added.
        probes.put(Settings.HIDE_CLOSEUP_SHUFFLES, Collections.singletonList(() -> CloseupButtons.shuffles(1) == 0));
        // #48: a remixed pin answers that it wasn't, so the Remixed from line is never added.
        probes.put(Settings.HIDE_CLOSEUP_REMIXED_FROM, Collections.singletonList(() -> CloseupButtons.remixedFrom(1) == 0));
        probes.put(Settings.HIDE_CLOSEUP_VISIT_SITE, Arrays.asList(
                () -> UiHooksForTests.hidesVisitSite(false), () -> UiHooksForTests.hidesVisitSite(true)));
        probes.put(Settings.SMALLER_SAVE_BUTTON, Collections.singletonList(UiHooksForTests::shrinksSaveButton));
        probes.put(Settings.SAVE_COLOR_ON_RED_BUTTONS, Collections.singletonList(UiHooksForTests::paintsRedButton));
        probes.put(Settings.HIDE_PIN_MENU_COLLAGE, Collections.singletonList(() -> hidesMenuItem("overflow_menu_add_to_collage")));
        probes.put(Settings.HIDE_PIN_MENU_VISUAL_SEARCH, Collections.singletonList(() -> hidesMenuItem("contextmenu_visual_search_image")));
        probes.put(Settings.HIDE_PIN_MENU_PIN_BOOST, Collections.singletonList(() -> hidesMenuItem("overflow_menu_pin_boost")));
        probes.put(Settings.HIDE_PIN_MENU_ROWS, Collections.singletonList(UiHooksForTests::foldsPinMenuRow));
        probes.put(Settings.HIDE_COMMENTS, Arrays.asList(
                () -> UiHooks.commentsVisibility(View.INVISIBLE) != View.INVISIBLE,
                () -> UiHooks.commentsMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC,
                () -> !UiHooks.commentsVisible(true),
                () -> UiHooks.commentPreviewsVisibility(View.INVISIBLE) != View.INVISIBLE,
                () -> UiHooks.commentPreviewsMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC));
        probes.put(Settings.HIDE_SUGGESTED_REPLIES, Arrays.asList(
                () -> UiHooks.suggestedRepliesVisibility(View.INVISIBLE) != View.INVISIBLE,
                () -> UiHooks.suggestedRepliesMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC));
        probes.put(Settings.HIDE_COMMENT_PREVIEWS, Arrays.asList(
                () -> UiHooks.commentPreviewsVisibility(View.INVISIBLE) != View.INVISIBLE,
                () -> UiHooks.commentPreviewsMeasureSpec(MEASURE_SPEC) != MEASURE_SPEC));
        probes.put(Settings.HIDE_TOPIC_SUGGESTIONS, Arrays.asList(PausedHooksTest::hidesTopicRow, PausedHooksTest::foldsTopicRow));
        probes.put(Settings.HIDE_INBOX_UPDATES, Collections.singletonList(UiHooks::hideInboxUpdates));
        probes.put(Settings.QUIET_EMAIL_REMINDER, Collections.singletonList(UiHooks::quietEmailReminder));
        probes.put(Settings.HIDE_SURVEY_PROMPTS, Arrays.asList(UiHooks::hideSurveyPrompts, UiHooks::hideSponsoredPolls));
        probes.put(Settings.HIDE_POPUP_BANNERS, Collections.singletonList(PausedHooksTest::closesPopupBanner));
        // The bar that says you're offline is skipped before it's built (#48).
        probes.put(Settings.HIDE_OFFLINE_BANNER, Collections.singletonList(() -> UiHooks.hideOfflineBanner(0)));
        // A how-to tip is turned down before it's built (#48).
        probes.put(Settings.HIDE_TIPS, Collections.singletonList(UiHooksForTests::declinesTip));
        // The save-for-later hint on the Save button, on its own switch, goes the same way.
        probes.put(Settings.HIDE_SAVE_BUTTON_HINT, Collections.singletonList(UiHooksForTests::declinesTip));
        probes.put(Settings.HIDE_RELATED_PINS, Collections.singletonList(UiHooks::hideRelatedPins));
        probes.put(Settings.HIDE_CREATOR_NAME, Collections.singletonList(PausedHooksTest::hidesCreatorName));
        probes.put(Settings.HIDE_PIN_AUTHOR, Collections.singletonList(UiHooksForTests::hidesPinAuthor));
        probes.put(Settings.HIDE_PIN_DESCRIPTION, Collections.singletonList(UiHooksForTests::hidesPinDescription));
        // #57: a grid pin's title comes back blank, and its "..." button isn't picked.
        probes.put(Settings.HIDE_GRID_TITLES, Collections.singletonList(UiHooks::hideGridTitles));
        probes.put(Settings.HIDE_GRID_MENU_BUTTON, Collections.singletonList(() -> UiHooks.gridMenuButton(1) == 0));
        probes.put(Settings.SHOW_IMAGE_SIZE, Collections.singletonList(PausedHooksTest::addsImageSize));
        probes.put(Settings.SWIPE_TO_CLOSE_PINS, Collections.singletonList(
                () -> Experiments.group("android_closeup_pull_to_dismiss") != null));
        // #48: a pin page's pager gets its arrows only while running.
        probes.put(Settings.PIN_PAGE_ARROWS, Collections.singletonList(UiHooksForTests::pinPageArrows));
        probes.put(Settings.PIN_PAGE_FULL_SCREEN, Collections.singletonList(UiHooksForTests::fullScreenButton));
        probes.put(Settings.PLAIN_ARROWS, Collections.singletonList(UiHooksForTests::plainArrows));
        probes.put(Settings.VOLUME_KEYS_CHANGE_PINS, Collections.singletonList(UiHooksForTests::volumeKeys));
        // #67: a pin page keeps more pins ready only while running.
        probes.put(Settings.LOAD_PINS_AHEAD, Collections.singletonList(UiHooksForTests::loadsPinsAhead));
        // #67: a pin Pinterest would open alone gets its neighbors only while running.
        probes.put(Settings.SWIPE_BETWEEN_PINS, Collections.singletonList(UiHooksForTests::swipesBetweenPins));
        probes.put(Settings.FULL_SIZE_PROFILE_PHOTOS, Collections.singletonList(
                () -> Experiments.group("ce_android_enlarge_other_user_profile_pic") != null));
        probes.put(Settings.BEST_VIDEO_QUALITY, Collections.singletonList(
                () -> Experiments.group("android_video_remove_track_selector_max_video_size") != null));
        probes.put(Settings.TRANSPARENT_GESTURE_BAR, Collections.singletonList(
                () -> Experiments.group("hfp_global_nav_transparent_navbar_android") != null));
        // #56: the band under the clock clears, and a pin, Home and Search scroll under it, only while running.
        probes.put(Settings.TRANSPARENT_STATUS_BAR, Arrays.asList(UiHooksForTests::clearsStatusBar,
                UiHooksForTests::pinScrollsUnderTheClock, UiHooksForTests::listScrollsUnderTheClock));
        probes.put(Settings.HIDE_HIGHLIGHT_RING, Collections.singletonList(UiHooks::hideHighlightRing));
        probes.put(Settings.HIDE_VISUAL_SEARCH_THUMBNAILS, Collections.singletonList(PausedHooksTest::withholdsVisualSearchCrops));
        probes.put(Settings.FOLD_RELATED_PINS, Collections.singletonList(UiHooksForTests::foldSwitchedOn));
        probes.put(Settings.LET_SCREEN_SLEEP, Collections.singletonList(UiHooksForTests::letsScreenSleep));
        probes.put(Settings.CUSTOM_SAVE_SOUND, Arrays.asList(() -> UiHooksForTests.playsPickedSaveSound(false),
                () -> UiHooksForTests.playsPickedSaveSound(true)));
        // #67: a save's taps lose their click only while running.
        probes.put(Settings.SILENT_SAVE_TAPS, Collections.singletonList(UiHooksForTests::silencesSaveTaps));
        probes.put(Settings.CUSTOM_SPLASH_LOGO, Collections.singletonList(UiHooksForTests::nextStartShowsPickedLogo));
        probes.put(Settings.HIDE_HOLIDAY_ANIMATION, Collections.singletonList(UiHooksForTests::skipsHolidayAnimation));
        probes.put(Settings.CUSTOM_FONT, Collections.singletonList(CustomFontForTests::swaps));
        probes.put(Settings.HIDE_BOARD_TAB_BUTTON, Collections.singletonList(UiHooksForTests::foldsBoardTabButton));
        probes.put(Settings.HIDE_BOARD_TAB_SUBTITLE, Collections.singletonList(UiHooksForTests::foldsBoardTabSubtitle));
        probes.put(Settings.BOARD_TAB_COVERS, Collections.singletonList(UiHooksForTests::coversBoardTab));
        probes.put(Settings.HIDE_SAVE_TOASTS, Arrays.asList(PausedHooksTest::dropsSaveToast, UiHooksForTests::quietsSavedToast));
        probes.put(Settings.HIDE_DOWNLOAD_TOASTS, Arrays.asList(PausedHooksTest::dropsDownloadToast, UiHooks::quietDownloads));
        probes.put(Settings.ORIGINAL_IMAGES, Arrays.asList(UiHooks::originalImages, () -> {
            Set<String> sizes = new HashSet<>();
            UiHooks.imageSizes(sizes);
            return !sizes.isEmpty();
        }));
        probes.put(Settings.SHOW_POSTED_DATE, Collections.singletonList(PausedHooksTest::addsPostedDate));
        probes.put(Settings.HIDE_SUGGESTED_BOARDS, Arrays.asList(() -> {
            List<Object> cells = new ArrayList<>();
            UiHooks.suggestedBoard(cells, "suggested board");
            return cells.isEmpty();
        }, () -> {
            List<Object> names = new ArrayList<>(Collections.singletonList("suggested name"));
            UiHooks.suggestedBoardNames(names);
            return names.isEmpty() || UiHooks.suggestedBoardNameCount(1) != 1;
        }));
        probes.put(Settings.EXPAND_BOARD_LIST, Arrays.asList(() -> UiHooks.saveSheetHeight(73) != 73,
                () -> UiHooks.boardSheetState(null, 4) != 4));
        probes.put(Settings.SAVE_RIGHT_AWAY, Collections.singletonList(() -> UiHooks.boardSavePause(800L) != 800L));
        probes.put(Settings.BOARD_SEARCH, Collections.singletonList(
                () -> Experiments.group("hfp_android_board_picker_searchbar") != null));
        probes.put(Settings.BOARD_ORDER_WHEN_SAVING, Collections.singletonList(() -> {
            UiHooks.profileBoardSort("custom");
            return !"alphabetical".equals(UiHooks.boardPickerSort("alphabetical"));
        }));
        probes.put(Settings.ALWAYS_ASK_FOR_BOARD, Arrays.asList(() -> SaveToBoard.opensPicker(new Object()),
                SaveToBoard::asksForBoard, SaveToBoard::skipsHolidaySave,
                () -> SaveToBoard.declinesQuicksave(SaveToBoardTest.Experience.ANDROID_QUICKSAVE)));
        probes.put(Settings.NO_PIN_VIDEO_AUTOPLAY, Collections.singletonList(() -> UiHooks.pinVideoWaits() != 0));
        probes.put(Settings.START_PIN_VIDEOS_MUTED, Collections.singletonList(() -> UiHooks.pinVideoStartsMuted() != 0));
        probes.put(Settings.PINCH_TO_ZOOM_ONLY, Collections.singletonList(() -> PinchZoom.pinch(null) != 0));
        probes.put(Settings.DISABLE_UPDATE_NAG, Collections.singletonList(UiHooks::disableUpdateNag));
        probes.put(Settings.FIX_PUSH_NOTIFICATIONS, Collections.singletonList(PushNotificationsTest::fixesACertificate));
        return probes;
    }

    private static boolean withActivity(Function<Activity, Boolean> action) {
        org.robolectric.android.controller.ActivityController<Activity> controller =
                Robolectric.buildActivity(Activity.class).setup();
        Utils.setActivity(controller.get());
        try { return action.apply(controller.get()); }
        finally {
            Utils.setActivity(null);
            controller.pause().stop().destroy();
        }
    }

    /**
     * The long-press button saves through Download pins, so it needs that switch on as well. When
     * a test has it off, the probe turns it on for its own run and puts it back.
     */
    private static boolean addsLongPressDownload() {
        boolean pins = Settings.DOWNLOAD_PINS.savedValue();
        if (!pins) Settings.DOWNLOAD_PINS.save(true);
        try {
            return LongPressDownloadForTests.addsDownloadButton();
        } finally {
            if (!pins) Settings.DOWNLOAD_PINS.save(false);
        }
    }

    /** Robolectric records the queued request without transferring data or opening a socket. */
    private static boolean queuesPinDownload() {
        return withActivity(activity -> queuedDownload(activity) != null);
    }

    /**
     * Save in Pinterest's folder only moves where Download pins saves, so like the long-press button
     * its probe turns that switch on for its own run. It answers whether the download it queued went
     * to Pictures/100PINT/Pins.
     */
    private static boolean savesInPinterestsFolder() {
        boolean pins = Settings.DOWNLOAD_PINS.savedValue();
        if (!pins) Settings.DOWNLOAD_PINS.save(true);
        try {
            return withActivity(activity -> {
                ShadowDownloadManager.ShadowRequest request = queuedDownload(activity);
                Uri destination = request == null ? null : request.getDestination();
                return destination != null && destination.equals(Uri.withAppendedPath(Uri.fromFile(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)),
                        "100PINT/Pins/" + destination.getLastPathSegment()));
            });
        } finally {
            if (!pins) Settings.DOWNLOAD_PINS.save(false);
        }
    }

    /**
     * A network limit only narrows what Download pins queues, so its probe turns that switch on for its
     * own run, like the folder's. It answers whether a download was queued and [limited] says it took the limit.
     */
    private static boolean queuesWithDownloadPins(Function<ShadowDownloadManager.ShadowRequest, Boolean> limited) {
        boolean pins = Settings.DOWNLOAD_PINS.savedValue();
        if (!pins) Settings.DOWNLOAD_PINS.save(true);
        try {
            return withActivity(activity -> {
                ShadowDownloadManager.ShadowRequest request = queuedDownload(activity);
                return request != null && limited.apply(request);
            });
        } finally {
            if (!pins) Settings.DOWNLOAD_PINS.save(false);
        }
    }

    /** Save pins you download and Download pins you save ride on Download pins, so their probe turns it on. */
    private static boolean withDownloadPins(Probe probe) {
        boolean pins = Settings.DOWNLOAD_PINS.savedValue();
        if (!pins) Settings.DOWNLOAD_PINS.save(true);
        try {
            return probe.changedPinterest();
        } finally {
            if (!pins) Settings.DOWNLOAD_PINS.save(false);
        }
    }

    /**
     * Copy image and Share image ride on Download pins, so their probe turns that switch on for its own
     * run. It answers whether the pin would get the row [action] adds.
     */
    private static boolean offersImageRow(String action) {
        boolean pins = Settings.DOWNLOAD_PINS.savedValue();
        if (!pins) Settings.DOWNLOAD_PINS.save(true);
        try {
            Class<?> media = Class.forName("app.hushpinterest.extension.pinterest.actions.PinMedia");
            Method resolve = media.getDeclaredMethod("resolve", Object.class);
            resolve.setAccessible(true);
            Object resolved = resolve.invoke(null, PIN);
            Class<?> row = Class.forName("app.hushpinterest.extension.pinterest.actions." + action);
            Method offered = row.getDeclaredMethod("offered", resolved.getClass());
            offered.setAccessible(true);
            return (Boolean) offered.invoke(null, resolved);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        } finally {
            if (!pins) Settings.DOWNLOAD_PINS.save(false);
        }
    }

    /** Starts a pin download and returns the request it queued, or null when none was. */
    private static ShadowDownloadManager.ShadowRequest queuedDownload(Activity activity) {
        ShadowDownloadManager manager = Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE));
        int before = manager.getRequestCount();
        try {
            Method start = PinDownloads.class.getDeclaredMethod("start", Object.class, Context.class);
            start.setAccessible(true);
            boolean queued = (Boolean) start.invoke(null, PIN, activity);
            Method await = Utils.class.getDeclaredMethod("awaitBackgroundTasksForTests");
            await.setAccessible(true);
            await.invoke(null);
            boolean changed = manager.getRequestCount() != before;
            assertEquals("download result must match a queued media request", queued, changed);
            return changed ? Shadow.extract(manager.getRequest(manager.getRequestCount() - 1)) : null;
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    private static boolean quietsSdkConnection() {
        try {
            URLConnection[] original = new URLConnection[1];
            URL url = new URL(null, "https://example.com/sdk-events", new URLStreamHandler() {
                @Override protected URLConnection openConnection(URL address) {
                    return original[0] = new URLConnection(address) {
                        @Override public void connect() {}
                    };
                }
            });
            URLConnection connection = Analytics.openConnection(url);
            return original[0] == null && connection != null;
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    /** The Search page with its header showing the search field, since a page without one stays whole (#63). */
    private static boolean blanksSearchPage() {
        FrameLayout page = new FrameLayout(RuntimeEnvironment.getApplication());
        View list = namedView("swipe_container");
        page.addView(list);
        FrameLayout header = UiHooksForTests.namedFrame("header_bar");
        View field = namedView("header_static_search_bar");
        field.setVisibility(View.VISIBLE);
        header.addView(field);
        page.addView(header);
        InterfaceControls.searchLanding(page);
        return list.getVisibility() != View.INVISIBLE;
    }

    private static boolean hidesNavigation(Tab tab) {
        View view = new View(RuntimeEnvironment.getApplication());
        view.setVisibility(View.INVISIBLE);
        InterfaceControls.bindNavigation(view, tab);
        return view.getVisibility() != View.INVISIBLE;
    }

    /** Home's greeting header row holding just the button [name], handed over the way its builder does. */
    private static boolean hidesGreetingButton(String name) {
        LinearLayout row = new LinearLayout(RuntimeEnvironment.getApplication());
        View button = namedView(name);
        row.addView(button);
        InterfaceControls.greetingHeader(row);
        return button.getVisibility() != View.INVISIBLE;
    }

    /** The indicator in the frame at the top of Home that holds the bell, handed over as it shows. */
    private static boolean hidesNotificationsDot() {
        Context context = RuntimeEnvironment.getApplication();
        Resources original = context.getResources();
        Resources resources = new Resources(context.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public String getResourceEntryName(int id) { return "home_feed_greeting_header_newshub_icon"; }
        };
        FrameLayout bell = new FrameLayout(context) {
            @Override public Resources getResources() { return resources; }
        };
        bell.setId(1);
        View dot = new View(context);
        bell.addView(dot);
        InterfaceControls.navigationBadge(dot, View.VISIBLE);
        return dot.getVisibility() != View.VISIBLE;
    }

    private static boolean hidesMenuItem(String resource) {
        View row = new View(RuntimeEnvironment.getApplication());
        row.setVisibility(View.INVISIBLE);
        InterfaceControls.pinMenuItem(row, resource);
        return row.getVisibility() != View.INVISIBLE;
    }

    /** Supplies a real header resource name without borrowing an ID from another application. */
    /** A dark-mode bar whose tab row has Pinterest's gray fill turns black. */
    private static boolean paintsBottomBarBlack() {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        LinearLayout bar = new LinearLayout(context.createConfigurationContext(night));
        LinearLayout tabs = new LinearLayout(bar.getContext());
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xFF33332E);
        tabs.setBackground(fill);
        bar.addView(tabs);
        AmoledBlack.bottomBar(bar);
        return fill.getColor().getDefaultColor() == Color.BLACK;
    }

    /** A dark-mode comments screen or pin menu, with one of the gray fills Pinterest's ids name: true when it turned black. */
    /**
     * A dark-mode sheet whose view [named] holds the gray, handed to the hook that sheet calls: true
     * when it turned black. The Save to sheet holds its gray as a layer of a transition, as 14.44.0 does.
     */
    private static boolean paintsSheetBlack(String named) {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        Context dark = context.createConfigurationContext(night);
        Resources original = dark.getResources();
        Resources resources = new Resources(dark.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) { return named.equals(name) ? 1 : 0; }
        };
        LinearLayout sheet = new LinearLayout(dark) {
            @Override public Resources getResources() { return resources; }
        };
        View holder = new View(dark);
        holder.setId(1);
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xFF33332E);
        boolean save = "draggable_sheet".equals(named);
        holder.setBackground(save ? new TransitionDrawable(new Drawable[] {fill, new GradientDrawable()}) : fill);
        sheet.addView(holder);
        if ("comment_bottom_bar".equals(named)) AmoledBlack.comments(sheet);
        else if (save) AmoledBlack.saveSheet(sheet);
        else if ("gestalt_sheet_footer".equals(named)) AmoledBlack.gestaltSheet(sheet);
        else if ("lego_modal_container".equals(named)) AmoledBlack.legoModal(sheet);
        else AmoledBlack.pinMenu(sheet);
        // Painting a transition mutates it, which rebuilds its layers, so the gray is read back from the view.
        GradientDrawable painted = save ? (GradientDrawable) ((LayerDrawable) holder.getBackground()).getDrawable(0) : fill;
        return painted.getColor().getDefaultColor() == Color.BLACK;
    }

    private static Context dark() {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        return context.createConfigurationContext(night);
    }

    /** A dark-mode bar over a board, a card in its gray: true when its tint turned black. */
    private static boolean paintsBoardBarBlack() {
        View bar = new View(dark());
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xFF33332E);
        bar.setBackground(fill);
        AmoledBlack.boardToolBar(bar);
        ColorStateList tint = bar.getBackgroundTintList();
        return tint != null && tint.getDefaultColor() == Color.BLACK;
    }

    /**
     * A dark-mode board header with no image picked, its view holding the secondary gray as the
     * rounded bitmap Pinterest's image view makes of it: true when it turned black.
     */
    private static boolean paintsBoardHeaderBlack() {
        Context dark = dark();
        Resources original = dark.getResources();
        Resources resources = new Resources(dark.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) { return name.startsWith("board_header_image") ? 1 : 0; }
        };
        LinearLayout header = new LinearLayout(dark) {
            @Override public Resources getResources() { return resources; }
        };
        View image = new View(dark);
        image.setId(1);
        Bitmap gray = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        gray.eraseColor(0x4D72727E);
        image.setBackground(new BitmapDrawable(original, gray));
        header.addView(image);
        AmoledBlack.boardHeader(header);
        Drawable now = image.getBackground();
        return now instanceof ColorDrawable && ((ColorDrawable) now).getColor() == Color.BLACK;
    }

    /** A dark-mode row of profile filter buttons, one in Pinterest's gray: true when its tint turned black. */
    private static boolean tintsProfileFilters() {
        Context dark = dark();
        FrameLayout row = new FrameLayout(dark);
        View button = new View(dark);
        button.setBackground(new GradientDrawable());
        button.setBackgroundTintList(ColorStateList.valueOf(0xFF222226));
        row.addView(button);
        AmoledBlack.profileFilters(row);
        ColorStateList tint = button.getBackgroundTintList();
        return tint != null && tint.getDefaultColor() == Color.BLACK;
    }

    /** A dark-mode See more card from a pin's menu, its gray shape under a ripple: true when it turned black. */
    private static boolean paintsMenuCardBlack() {
        Context context = RuntimeEnvironment.getApplication();
        Configuration night = new Configuration(context.getResources().getConfiguration());
        night.uiMode = Configuration.UI_MODE_NIGHT_YES | (night.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        LinearLayout card = new LinearLayout(context.createConfigurationContext(night));
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xFF494943);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(Color.WHITE), fill, null));
        AmoledBlack.pinMenuCard(card);
        return ((GradientDrawable) ((RippleDrawable) card.getBackground()).getDrawable(0)).getColor().getDefaultColor() == Color.BLACK;
    }

    private static View namedView(String name) {
        Context context = RuntimeEnvironment.getApplication();
        Resources original = context.getResources();
        Resources resources = new Resources(context.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public String getResourceEntryName(int id) { return name; }
        };
        View view = new View(context) {
            @Override public Resources getResources() { return resources; }
        };
        view.setId(1);
        view.setVisibility(View.INVISIBLE);
        return view;
    }

    /** Every switch the settings screen can show, read off the class so a new one can't hide. */
    static List<BooleanSetting> settingsSwitches() {
        List<BooleanSetting> switches = new ArrayList<>();
        for (Field field : Settings.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != BooleanSetting.class) continue;
            try {
                switches.add((BooleanSetting) field.get(null));
            } catch (IllegalAccessException unreadable) {
                throw new AssertionError(unreadable);
            }
        }
        return switches;
    }

    private static Set<BooleanSetting> familySwitches() {
        Set<BooleanSetting> switched = new HashSet<>();
        for (PatchFamily family : PatchFamily.values()) {
            switched.addAll(family.switches);
        }
        return switched;
    }

    /** Adds a line to [wrong] for every probe that didn't answer [changes]. */
    private static void everyProbe(Map<BooleanSetting, List<Probe>> probes, boolean changes, String when,
                                   List<String> wrong) {
        for (Map.Entry<BooleanSetting, List<Probe>> entry : probes.entrySet()) {
            for (int i = 0; i < entry.getValue().size(); i++) {
                if (entry.getValue().get(i).changedPinterest() != changes) {
                    wrong.add(entry.getKey().key + ", probe " + i + ", " + when
                            + (changes ? ": left Pinterest alone" : ": still changed Pinterest"));
                }
            }
        }
    }

    /** Adds a line to [wrong] for every entry probe that didn't answer [changes]. */
    private static void everyEntryProbe(Map<BooleanSetting, Probe> probes, boolean changes, String when,
                                        List<String> wrong) {
        for (Map.Entry<BooleanSetting, Probe> entry : probes.entrySet()) {
            if (entry.getValue().changedPinterest() != changes) {
                wrong.add(entry.getKey().key + ", " + when + (changes ? ": left Pinterest alone" : ": still changed Pinterest"));
            }
        }
    }

    @Test
    public void everyHookASwitchRunsTakesPinterestsOwnPathWhilePaused() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<BooleanSetting, List<Probe>> probes = probes();
        assertEquals("every family's switch needs a probe here", familySwitches(), probes.keySet());
        Map<BooleanSetting, Probe> entry = entryProbes();
        assertEquals("every switch of the settings entry needs a probe here",
                new HashSet<>(PatchFamily.ENTRY_SWITCHES), entry.keySet());

        // Every hook is asked every time, so one run names every hook that broke the promise.
        List<String> wrong = new ArrayList<>();
        everyProbe(probes, true, "running", wrong);
        everyEntryProbe(entry, true, "running", wrong);

        for (HushPinterestPause.Reason why : new HushPinterestPause.Reason[]{
                HushPinterestPause.Reason.SWITCH, HushPinterestPause.Reason.CRASH_LOOP,
                HushPinterestPause.Reason.MARKER_FILE}) {
            PauseForTests.pause(why);
            everyProbe(probes, false, "paused by " + why, wrong);
            everyEntryProbe(entry, false, "paused by " + why, wrong);
        }

        PauseForTests.resume();
        everyProbe(probes, true, "running again", wrong);
        everyEntryProbe(entry, true, "running again", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    /** With its switch off, each hook leaves Pinterest alone too, so a probe can't pass by luck. */
    @Test
    public void everyHookLeavesPinterestAloneWithItsSwitchOff() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        List<String> wrong = new ArrayList<>();
        everyProbe(probes(), false, "switched off", wrong);
        everyEntryProbe(entryProbes(), false, "switched off", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    @Test
    public void eachHookReadsItsOwnSwitchWhenEveryOtherSwitchIsOff() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        Map<BooleanSetting, List<Probe>> probes = probes();
        assertEquals("every family's switch needs a probe here", familySwitches(), probes.keySet());
        List<String> wrong = new ArrayList<>();
        for (Map.Entry<BooleanSetting, List<Probe>> entry : probes.entrySet()) {
            entry.getKey().save(true);
            everyProbe(Collections.singletonMap(entry.getKey(), entry.getValue()), true, "its switch alone is on", wrong);
            entry.getKey().save(false);
        }
        assertEquals(Collections.emptyList(), wrong);
    }

    /**
     * Pinterest can call a hook before its application's onCreate hands HushPinterest the context,
     * from a thread it starts early, and again while setContext is still deciding whether this
     * start runs paused. Until both are done, every hook takes Pinterest's own path whatever is
     * saved (see Utils.settingsReady). This JVM's Setting class loaded with a context, so a hook
     * that reads its switch anyway answers on here and is named.
     */
    @Test
    public void untilTheSettingsAreReadyEveryHookTakesPinterestsOwnPath() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<BooleanSetting, List<Probe>> probes = probes();
        assertEquals("every family's switch needs a probe here", familySwitches(), probes.keySet());
        Map<BooleanSetting, Probe> entry = entryProbes();

        List<String> wrong = new ArrayList<>();
        SettingsContextRule.withoutContext(() -> {
            everyProbe(probes, false, "before the context is set", wrong);
            everyEntryProbe(entry, false, "before the context is set", wrong);
        });
        // Safe mode on, as after three crashed starts: the context is set and the pause undecided.
        BaseSettings.SAFE_MODE.save(true);
        try {
            SettingsContextRule.beforeThePauseIsDecided(() -> {
                everyProbe(probes, false, "before the pause is decided", wrong);
                everyEntryProbe(entry, false, "before the pause is decided", wrong);
            });
        } finally {
            BaseSettings.SAFE_MODE.resetToDefault();
        }
        everyProbe(probes, true, "once they're ready", wrong);
        everyEntryProbe(entry, true, "once they're ready", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    @Test
    public void pausedEverySwitchAnswersOffAndKeepsWhatWasSaved() {
        List<BooleanSetting> switches = settingsSwitches();
        assertFalse("found no switches to check", switches.isEmpty());
        for (BooleanSetting setting : switches) setting.save(true);

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        for (BooleanSetting setting : switches) {
            assertFalse(setting.key + " answered on while paused", setting.get());
            assertTrue(setting.key + " lost what was saved", setting.savedValue());
        }

        PauseForTests.resume();
        for (BooleanSetting setting : switches) {
            assertTrue(setting.key + " stayed off after the pause ended", setting.get());
        }
    }

    /**
     * The Pause row and the paused card say Debug logging keeps working, which is how a paused
     * start gets logged for a report.
     */
    @Test
    public void debugLoggingKeepsWorkingWhilePaused() {
        BaseSettings.DEBUG.save(true);
        try {
            for (HushPinterestPause.Reason why : HushPinterestPause.Reason.values()) {
                if (why == HushPinterestPause.Reason.NONE) continue;
                PauseForTests.pause(why);
                assertTrue("Debug logging answered off while paused by " + why, BaseSettings.DEBUG.get());
            }
        } finally {
            BaseSettings.DEBUG.resetToDefault();
        }
    }
}
