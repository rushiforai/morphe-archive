/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MainTabsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.HIDE_CONTACTS_TAB);
        Settings.HIDE_CONTACTS_TAB.resetToDefault();
        SettingReadsForTests.mend(Settings.HIDE_NEWS_TAB);
        Settings.HIDE_NEWS_TAB.resetToDefault();
        SettingReadsForTests.mend(Settings.COMPACT_TAB_BAR);
        Settings.COMPACT_TAB_BAR.resetToDefault();
        SettingReadsForTests.mend(Settings.HIDE_NEW_MESSAGE);
        Settings.HIDE_NEW_MESSAGE.resetToDefault();
        SettingReadsForTests.mend(Settings.BAR_OUTLINE);
        Settings.BAR_OUTLINE.resetToDefault();
        SettingReadsForTests.mend(Settings.HIDE_DOWNLOADS_BUTTON);
        Settings.HIDE_DOWNLOADS_BUTTON.resetToDefault();
        SettingReadsForTests.mend(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON);
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.resetToDefault();
        MainTabs.clearDownloadsForTests();
        MainTabs.clearNewMessageButtonsForTests();
        HookStatus.clear();
    }

    private static String report() { return String.join("\n", HookStatus.report()); }

    @Test public void offByDefaultEverySwipeGoesAsTelegramDecides() {
        assertFalse(Settings.HIDE_CONTACTS_TAB.get());
        assertEquals(1, MainTabs.skipsContacts(0, 1));
        assertEquals(1, MainTabs.skipsContacts(2, 1));
        assertEquals(1.5f, MainTabs.barPosition(new Object(), 1.5f), 0f);
        MainTabs.tabsShown(new Object(), false);
        assertTrue(report().contains(FamilyNames.HIDE_CONTACTS_TAB));
        assertFalse(report().contains("Contacts tab hidden"));
        assertFalse(report().contains(MainTabs.SWIPE_PAST));
    }

    @Test public void onASwipeThatWouldLandOnContactsGoesPastIt() {
        Settings.HIDE_CONTACTS_TAB.save(true);
        // From Chats on to the page after Contacts, and from there back to Chats (#12).
        assertEquals(2, MainTabs.skipsContacts(0, 1));
        assertEquals(0, MainTabs.skipsContacts(2, 1));
        assertTrue(report().contains(MainTabs.SWIPE_PAST));
        // Every other swipe, including off the Contacts page itself, goes where Telegram sends it.
        assertEquals(2, MainTabs.skipsContacts(1, 2));
        assertEquals(0, MainTabs.skipsContacts(1, 0));
        assertEquals(3, MainTabs.skipsContacts(2, 3));
        assertEquals(2, MainTabs.skipsContacts(3, 2));
        assertEquals(1, MainTabs.skipsContacts(-1, 1));
        assertEquals(1, MainTabs.skipsContacts(1, 1));
    }

    @Test public void theBarsLightGoesFromChatsToThePagePastContactsWithoutLightingContacts() {
        // The pager's position on a swipe from Chats to the page past Contacts runs from 0 to 2.
        for (float position = 0.05f; position < 2f; position += 0.05f) {
            float lit = MainTabs.pastContacts(position);
            assertNotEquals("at " + position, 1, Math.round(lit));
            assertEquals("at " + position, position < 1f ? 0 : 2, Math.round(lit));
        }
        assertEquals(0.25f, MainTabs.pastContacts(0.5f), 0f);
        assertEquals(1.75f, MainTabs.pastContacts(1.5f), 0f);
        // Off the main screen (the unpatched stub finds none), at rest and past the page after Contacts, it's Telegram's.
        Settings.HIDE_CONTACTS_TAB.save(true);
        assertEquals(1.5f, MainTabs.barPosition(new Object(), 1.5f), 0f);
        assertEquals(0f, MainTabs.barPosition(new Object(), 0f), 0f);
        assertEquals(2f, MainTabs.barPosition(new Object(), 2f), 0f);
        assertEquals(2.5f, MainTabs.barPosition(new Object(), 2.5f), 0f);
    }

    @Test public void theScreenLeavesContactsOnlyWhenItShowsThatPage() {
        assertEquals(1, MainTabs.CONTACTS);
        assertTrue(MainTabs.leavesContacts(1));
        assertTrue(report().contains("moved from Contacts to Chats"));
        assertFalse(MainTabs.leavesContacts(0));
        assertFalse(MainTabs.leavesContacts(-1));
        assertFalse(MainTabs.leavesContacts(2));
    }

    @Test public void anUnbuiltBarOrANullScreenIsLeftAlone() {
        Settings.HIDE_CONTACTS_TAB.save(true);
        // The unpatched stub finds no bar, the way the first call before the bar is built does.
        MainTabs.tabsShown(new Object(), false);
        MainTabs.tabsShown(new Object(), true);
        MainTabs.tabsShown(null, true);
        assertFalse(report().contains("Contacts tab hidden"));
        assertFalse(report().contains("moved from Contacts to Chats"));
        assertEquals(-1, MainTabs.page(new Object()));
    }

    @Test public void aPagerWithoutTheMainScreenSwipesAsTelegramDecides() {
        Settings.HIDE_CONTACTS_TAB.save(true);
        // The unpatched stubs find no main screen behind the pager and no Contacts page on it.
        assertNull(MainTabs.pagerScreen(new Object()));
        assertFalse(MainTabs.contactsShown(new Object()));
        assertEquals(1, MainTabs.swipeTarget(new Object(), 1));
        assertEquals(1, MainTabs.swipeTarget(null, 1));
        assertEquals(3, MainTabs.swipeTarget(new Object(), 3));
        assertFalse(report().contains(MainTabs.SWIPE_PAST));
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchKeepsTheTab() {
        Settings.HIDE_CONTACTS_TAB.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), MainTabs.on());
            assertEquals(reason.name(), 1, MainTabs.skipsContacts(0, 1));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(1, MainTabs.skipsContacts(0, 1)));
        SettingReadsForTests.breakReads(Settings.HIDE_CONTACTS_TAB);
        assertFalse(MainTabs.on());
        assertEquals(1, MainTabs.skipsContacts(0, 1));
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void hideNewsTabBlocksNewsOnlyWhenOnAndUnpaused() {
        assertFalse(Settings.HIDE_NEWS_TAB.get());
        assertTrue(MainTabs.newsTabAllowed(true));
        assertFalse(MainTabs.newsTabAllowed(false));
        assertFalse(report().contains("News tab hidden"));

        Settings.HIDE_NEWS_TAB.save(true);
        assertFalse(MainTabs.newsTabAllowed(true));
        assertFalse(MainTabs.newsTabAllowed(false));
        assertTrue(report().contains("News tab hidden"));

        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertTrue(reason.name(), MainTabs.newsTabAllowed(true));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertTrue(MainTabs.newsTabAllowed(true)));
        SettingReadsForTests.breakReads(Settings.HIDE_NEWS_TAB);
        assertTrue(MainTabs.newsTabAllowed(true));
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    /** Telegram's own sizes, the ones the patched code hands in. */
    private static void assertStockBar(String why) {
        assertEquals(why, 12f, MainTabs.barPadding(12f), 0f);
        assertEquals(why, 28f, MainTabs.barCorner(28f), 0f);
        assertEquals(why, 72, MainTabs.barHeight(72));
        assertEquals(why, 320f, MainTabs.barMinWidth(320f), 0f);
    }

    @Test public void offByDefaultTheBarKeepsTelegramsSizes() {
        assertFalse(Settings.COMPACT_TAB_BAR.get());
        assertStockBar("off");
        assertTrue(report().contains(FamilyNames.HIDE_CONTACTS_TAB));
        assertFalse(report().contains("bar built compact"));
    }

    @Test public void compactTrimsTheBarButNotItsTabs() {
        Settings.COMPACT_TAB_BAR.save(true);
        assertEquals(8f, MainTabs.barPadding(12f), 0f);
        assertEquals(24f, MainTabs.barCorner(28f), 0f);
        assertEquals(64, MainTabs.barHeight(72));
        assertEquals(192f, MainTabs.barMinWidth(320f), 0f);
        assertTrue(report().contains("bar built compact"));
        // The tabs get the bar's height less its padding: 48 dp either way, Android's touch target.
        assertEquals(72 - 2 * 12, MainTabs.barHeight(72) - 2 * (int) MainTabs.barPadding(12f));
        assertEquals(48, MainTabs.COMPACT_HEIGHT - 2 * (int) MainTabs.COMPACT_PADDING);
        // Four tabs stretched to the least width get 48 dp each, and the padding stays outside the
        // glass background's 7.67 dp inset, so the tabs sit inside it.
        assertEquals(4 * 48f, MainTabs.COMPACT_MIN_WIDTH, 0f);
        assertTrue(MainTabs.COMPACT_PADDING > 8f - 0.334f);
        // The corner is half the glass's height, the way Telegram's 28 dp is.
        assertEquals((MainTabs.COMPACT_HEIGHT - 2 * (8f - 0.334f)) / 2f, MainTabs.COMPACT_CORNER, 0.5f);
        assertEquals((72 - 2 * (8f - 0.334f)) / 2f, 28f, 0.5f);
    }

    @Test public void theTwoSwitchesWorkApart() {
        Settings.COMPACT_TAB_BAR.save(true);
        assertFalse(MainTabs.on());
        assertEquals(1, MainTabs.skipsContacts(0, 1));
        assertEquals(64, MainTabs.barHeight(72));

        Settings.COMPACT_TAB_BAR.save(false);
        Settings.HIDE_CONTACTS_TAB.save(true);
        assertEquals(2, MainTabs.skipsContacts(0, 1));
        assertStockBar("Contacts hidden, bar not compact");
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchKeepsTelegramsSizes() {
        Settings.COMPACT_TAB_BAR.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertStockBar(reason.name());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertStockBar("before the settings are ready"));
        assertEquals(64, MainTabs.barHeight(72));
        SettingReadsForTests.breakReads(Settings.COMPACT_TAB_BAR);
        assertStockBar("unreadable");
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    private static boolean hidden(View button) {
        MainTabs.newMessageButton(button);
        return button.getVisibility() == View.GONE;
    }

    @Test public void theNewMessageButtonStaysUnlessTheSwitchIsOn() {
        View button = new View(RuntimeEnvironment.getApplication());
        assertFalse(Settings.HIDE_NEW_MESSAGE.get());
        assertFalse(hidden(button));
        assertEquals(View.VISIBLE, button.getVisibility());
        assertFalse(report().contains("new message button hidden"));

        Settings.HIDE_NEW_MESSAGE.save(true);
        assertTrue(hidden(button));
        assertTrue(report().contains("new message button hidden"));
        // Hiding it takes no part in the Contacts tab or the bar.
        assertFalse(MainTabs.on());
        assertEquals(72, MainTabs.barHeight(72));
    }

    @Test public void anythingButAViewIsLeftAlone() {
        Settings.HIDE_NEW_MESSAGE.save(true);
        MainTabs.newMessageButton(null);
        MainTabs.newMessageButton("not a view");
        MainTabs.newMessageDone(null);
        MainTabs.newMessageVisibility("not a view", View.VISIBLE);
        assertTrue(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void animationFramesCannotReshowComposeOrHideOtherFloatingViews() {
        Settings.HIDE_NEW_MESSAGE.save(true);
        View compose = new View(RuntimeEnvironment.getApplication());
        View story = new View(RuntimeEnvironment.getApplication());
        View done = new View(RuntimeEnvironment.getApplication());
        View progress = new View(RuntimeEnvironment.getApplication());
        View contacts = new View(RuntimeEnvironment.getApplication());
        MainTabs.newMessageButton(compose);
        MainTabs.newMessageDone(done);
        for (int visibility : new int[] {View.GONE, View.VISIBLE, View.VISIBLE, View.GONE, View.VISIBLE}) {
            // The native animator decides visibility again after the compose icon was assigned.
            MainTabs.newMessageVisibility(compose, visibility);
            assertEquals(View.GONE, compose.getVisibility());
            for (View other : new View[] {story, done, progress, contacts}) {
                MainTabs.newMessageVisibility(other, visibility);
                assertEquals(visibility, other.getVisibility());
            }
        }
    }

    @Test public void doneRoleRestoresTheLatestNativeVisibilityAndStopsFilteringThatInstance() {
        Settings.HIDE_NEW_MESSAGE.save(true);
        View button = new View(RuntimeEnvironment.getApplication());
        MainTabs.newMessageButton(button);
        MainTabs.newMessageVisibility(button, View.VISIBLE);
        // Reassigning the compose icon must not mistake our GONE for Telegram's requested state.
        MainTabs.newMessageButton(button);
        MainTabs.newMessageDone(button);
        assertEquals(View.VISIBLE, button.getVisibility());
        MainTabs.newMessageVisibility(button, View.VISIBLE);
        assertEquals(View.VISIBLE, button.getVisibility());

        MainTabs.newMessageButton(button);
        MainTabs.newMessageVisibility(button, View.GONE);
        MainTabs.newMessageDone(button);
        assertEquals("a natively hidden Done button stays hidden", View.GONE, button.getVisibility());
    }

    @Test public void hiddenComposeIsExcludedFromNativeTouchAndAccessibilityChildren() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        try {
            Activity activity = controller.get();
            FrameLayout parent = new FrameLayout(activity);
            View compose = new View(activity);
            compose.setClickable(true);
            compose.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            parent.addView(compose, new FrameLayout.LayoutParams(64, 64));
            activity.setContentView(parent);
            controller.visible();
            parent.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY));
            parent.layout(0, 0, 320, 480);
            assertTrue(compose.isAttachedToWindow());
            Settings.HIDE_NEW_MESSAGE.save(true);
            MainTabs.newMessageButton(compose);
            MainTabs.newMessageVisibility(compose, View.VISIBLE);
            assertFalse(parent.getTouchables().contains(compose));
            ArrayList<View> accessible = new ArrayList<>();
            parent.addChildrenForAccessibility(accessible);
            assertFalse(accessible.contains(compose));

            Settings.HIDE_NEW_MESSAGE.save(false);
            MainTabs.newMessageVisibility(compose, View.VISIBLE);
            assertTrue(parent.getTouchables().contains(compose));
            parent.addChildrenForAccessibility(accessible);
            assertTrue(accessible.contains(compose));
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test public void offPauseEarlyContextAndReadFailurePassThroughNativeVisibility() {
        View button = new View(RuntimeEnvironment.getApplication());
        Settings.HIDE_NEW_MESSAGE.save(true);
        MainTabs.newMessageButton(button);
        assertEquals(View.GONE, button.getVisibility());
        Settings.HIDE_NEW_MESSAGE.save(false);
        MainTabs.newMessageVisibility(button, View.VISIBLE);
        assertEquals(View.VISIBLE, button.getVisibility());
        MainTabs.newMessageVisibility(button, View.INVISIBLE);
        assertEquals(View.INVISIBLE, button.getVisibility());
        Settings.HIDE_NEW_MESSAGE.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            MainTabs.newMessageVisibility(button, View.VISIBLE);
            assertEquals(reason.name(), View.VISIBLE, button.getVisibility());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> {
            MainTabs.newMessageVisibility(button, View.VISIBLE);
            assertEquals(View.VISIBLE, button.getVisibility());
        });
        SettingReadsForTests.breakReads(Settings.HIDE_NEW_MESSAGE);
        MainTabs.newMessageVisibility(button, View.VISIBLE);
        assertEquals(View.VISIBLE, button.getVisibility());
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchKeepsTheButton() {
        Settings.HIDE_NEW_MESSAGE.save(true);
        View button = new View(RuntimeEnvironment.getApplication());
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), hidden(button));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertFalse(hidden(button)));
        SettingReadsForTests.breakReads(Settings.HIDE_NEW_MESSAGE);
        assertFalse(hidden(button));
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void theDownloadsButtonKeepsTelegramsFactorUntilTheSwitchIsOn() {
        assertFalse(Settings.HIDE_DOWNLOADS_BUTTON.get());
        for (float stock : new float[] {0f, 0.25f, 1f}) assertEquals(stock, MainTabs.downloadsButton(stock), 0f);
        assertTrue(report().contains(FamilyNames.HIDE_CONTACTS_TAB));
        assertFalse(report().contains("Downloads button hidden"));
    }

    @Test public void theSwitchFadesTheDownloadsButtonOutEvenMidDownload() {
        Settings.HIDE_DOWNLOADS_BUTTON.save(true);
        assertEquals(0f, MainTabs.downloadsButton(1f), 0f);
        assertEquals(0f, MainTabs.downloadsButton(0.5f), 0f);
        assertEquals(0f, MainTabs.downloadsButton(0f), 0f);
        assertTrue(report().contains("Downloads button hidden"));
        // The chat list asks again as it comes back, so turning it off brings the button back.
        Settings.HIDE_DOWNLOADS_BUTTON.save(false);
        assertEquals(1f, MainTabs.downloadsButton(1f), 0f);
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchKeepsTheDownloadsButton() {
        Settings.HIDE_DOWNLOADS_BUTTON.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 1f, MainTabs.downloadsButton(1f), 0f);
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(1f, MainTabs.downloadsButton(1f), 0f));
        SettingReadsForTests.breakReads(Settings.HIDE_DOWNLOADS_BUTTON);
        assertEquals(0.75f, MainTabs.downloadsButton(0.75f), 0f);
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    /**
     * Telegram's chat list as the patched app runs it: {@link #look} works its Downloads flag out the
     * way it does on resume, on a download list change (forced) and around search, and {@link #show}
     * turns the flag into the button's factor, times the search animation, the way it does every frame.
     */
    private static final class ChatList {
        boolean downloading;
        boolean unopened;
        float search;
        boolean flag;
        int visibility = View.GONE;
        float alpha;
        /** A chat picker's list never builds the button. */
        Object button = new Object();

        void look(boolean forced) {
            if (unopened || downloading) flag = true;
            else flag = MainTabs.downloadsKept(visibility) == View.VISIBLE && alpha == 1f && !forced;
            show();
        }

        void show() {
            float factor = MainTabs.downloadsWanted(flag ? 1 : 0) != 0 ? 1f : 0f;
            alpha = MainTabs.downloadsButton(factor * (1f - search));
            MainTabs.downloadsDrawn(this, button);
            visibility = alpha > 0f ? View.VISIBLE : View.GONE;
        }

        boolean up() { return visibility == View.VISIBLE; }
    }

    @Test public void alwaysShowIsOffByDefaultAndTelegramDecidesAsBefore() {
        assertFalse(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.get());
        assertEquals(0, MainTabs.downloadsWanted(0));
        assertEquals(1, MainTabs.downloadsWanted(1));
        assertEquals(View.VISIBLE, MainTabs.downloadsKept(View.VISIBLE));
        assertEquals(View.GONE, MainTabs.downloadsKept(View.GONE));
        ChatList chats = new ChatList();
        chats.look(false);
        assertFalse(chats.up());
        chats.downloading = true;
        chats.look(true);
        assertTrue(chats.up());
        // Telegram keeps a button that's up once the download ends, until the list changes.
        chats.downloading = false;
        chats.look(false);
        assertTrue(chats.up());
        chats.look(true);
        assertFalse(chats.up());
        assertTrue(report().contains(FamilyNames.HIDE_CONTACTS_TAB));
        assertFalse(report().contains("Downloads button always shown"));
    }

    @Test public void theSwitchKeepsTheDownloadsButtonUpWithNothingDownloadingButSearchStillHidesIt() {
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        ChatList chats = new ChatList();
        chats.look(false);
        assertTrue(chats.up());
        assertEquals(1f, chats.alpha, 0f);
        assertTrue(report().contains("Downloads button always shown"));
        // Telegram's own flag stays its own: the button being up doesn't make Telegram want it.
        chats.look(false);
        assertTrue(chats.up());
        assertFalse(chats.flag);
        // Search fades it out the way it fades a download's button, and it comes back after.
        chats.search = 0.5f;
        chats.show();
        assertEquals(0.5f, chats.alpha, 0f);
        chats.search = 1f;
        chats.show();
        assertFalse(chats.up());
        chats.search = 0f;
        chats.look(false);
        assertTrue(chats.up());
        // A download changes nothing while the switch is on.
        chats.downloading = true;
        chats.look(true);
        assertTrue(chats.up());
        assertTrue(chats.flag);
    }

    @Test public void turningAlwaysShowOffTakesTheButtonAwayWithoutARestart() {
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        ChatList chats = new ChatList();
        chats.look(false);
        chats.look(false);
        assertTrue(chats.up());
        // Back from settings Telegram looks again first, not forced, and must not keep it.
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(false);
        chats.look(false);
        assertFalse(chats.up());
        chats.look(false);
        assertFalse(chats.up());
        // The same when a frame shows the button before Telegram looks again.
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        chats.look(false);
        assertTrue(chats.up());
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(false);
        chats.show();
        assertFalse(chats.up());
        chats.look(false);
        assertFalse(chats.up());
    }

    @Test public void aButtonUpForARealDownloadIsStillTelegramsToKeepAfterTheSwitchGoesOff() {
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        ChatList chats = new ChatList();
        chats.downloading = true;
        chats.look(true);
        chats.downloading = false;
        chats.look(false);
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(false);
        chats.look(false);
        assertTrue("Telegram keeps a button its own download put up", chats.up());
        chats.look(true);
        assertFalse(chats.up());
    }

    @Test public void hideDownloadsButtonWinsOverAlwaysShow() {
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        Settings.HIDE_DOWNLOADS_BUTTON.save(true);
        assertEquals(0, MainTabs.downloadsWanted(0));
        ChatList chats = new ChatList();
        chats.look(false);
        assertFalse(chats.up());
        chats.downloading = true;
        chats.look(true);
        assertFalse(chats.up());
        assertFalse(report().contains("Downloads button always shown"));
        // Hide off again, Always show takes over the next time the chat list looks.
        Settings.HIDE_DOWNLOADS_BUTTON.save(false);
        chats.downloading = false;
        chats.look(true);
        assertTrue(chats.up());
    }

    @Test public void aButtonUpOnlyForTheSwitchHasItsIconSettledEachLook() {
        List<Object> settled = new ArrayList<>();
        FrameLayout button = new FrameLayout(RuntimeEnvironment.getApplication());
        View image = new View(RuntimeEnvironment.getApplication());
        View icon = new View(RuntimeEnvironment.getApplication());
        View after = new View(RuntimeEnvironment.getApplication());
        button.addView(image);
        button.addView(icon);
        button.addView(after);
        MainTabs.downloadsSettle = view -> {
            settled.add(view);
            return view == icon;
        };
        ChatList chats = new ChatList();
        chats.button = button;
        chats.look(false);
        assertTrue("off, Telegram's icon is its own", settled.isEmpty());

        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        chats.look(false);
        assertTrue(chats.up());
        assertEquals("up to the icon and no further", List.of(image, icon), settled);
        // The icon starts its arrow again when it's first attached, so every look settles it.
        chats.look(false);
        assertEquals(4, settled.size());

        // A real download is Telegram's to draw.
        settled.clear();
        chats.downloading = true;
        chats.look(true);
        assertTrue(chats.up());
        assertTrue(settled.isEmpty());

        // Hide Downloads button wins, even mid-frame.
        chats.downloading = false;
        chats.look(true);
        assertEquals(2, settled.size());
        settled.clear();
        Settings.HIDE_DOWNLOADS_BUTTON.save(true);
        chats.show();
        assertTrue(settled.isEmpty());

        // A stub that throws is reported, and the button still draws.
        Settings.HIDE_DOWNLOADS_BUTTON.save(false);
        MainTabs.downloadsSettle = view -> {
            throw new IllegalStateException("icon");
        };
        chats.look(false);
        assertTrue(chats.up());
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchLeavesTheDownloadsButtonToTelegram() {
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, MainTabs.downloadsWanted(0));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(0, MainTabs.downloadsWanted(0)));
        ChatList chats = new ChatList();
        chats.look(false);
        assertTrue(chats.up());
        SettingReadsForTests.breakReads(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON);
        assertEquals(0, MainTabs.downloadsWanted(0));
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
        // A button the switch put up isn't kept once the switch can't be read.
        chats.look(false);
        assertFalse(chats.up());
    }

    @Test public void closingTheSettingsHasTheChatListThatDrewTheButtonDrawItOnce() {
        List<Object> redrawn = new ArrayList<>();
        MainTabsForTests.redrawWith(redrawn::add);
        ChatList chats = new ChatList();
        chats.look(false);
        MainTabs.settingsClosed();
        assertEquals(List.of(chats), redrawn);
        // A chat picker's list draws with no button and doesn't take the main list's place.
        ChatList picker = new ChatList();
        picker.button = null;
        picker.look(false);
        MainTabs.settingsClosed();
        assertEquals(List.of(chats, chats), redrawn);
        assertTrue(report().contains("Downloads button drawn again"));
    }

    @Test public void closingTheSettingsWithNoChatListDrawnYetDoesNothing() {
        List<Object> redrawn = new ArrayList<>();
        MainTabsForTests.redrawWith(redrawn::add);
        MainTabs.settingsClosed();
        assertEquals(List.of(), redrawn);
        // The stub as shipped, on a build the patch couldn't fill it for, does nothing either.
        MainTabsForTests.restore();
        new ChatList().look(false);
        MainTabs.settingsClosed();
        assertFalse(report().contains("Downloads button after the settings"));
    }

    @Test public void aChatListThatIsGoneIsNotDrawnAgain() {
        List<Object> redrawn = new ArrayList<>();
        MainTabsForTests.redrawWith(redrawn::add);
        new ChatList().look(false);
        MainTabs.downloadsScreen.clear();
        MainTabs.settingsClosed();
        assertEquals(List.of(), redrawn);
    }

    @Test public void bothDownloadsSwitchesTakeHoldAsTheSettingsClose() {
        MainTabsForTests.redrawWith(screen -> ((ChatList) screen).show());
        ChatList chats = new ChatList();
        chats.downloading = true;
        chats.look(true);
        assertTrue(chats.up());
        // Hide Downloads button turned on over a button that's up takes it away as the settings close.
        Settings.HIDE_DOWNLOADS_BUTTON.save(true);
        MainTabs.settingsClosed();
        assertFalse(chats.up());
        Settings.HIDE_DOWNLOADS_BUTTON.save(false);
        MainTabs.settingsClosed();
        assertTrue(chats.up());
        // Always show puts it up with nothing downloading, and turning it off takes it away again.
        chats.downloading = false;
        chats.look(true);
        assertFalse(chats.up());
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(true);
        MainTabs.settingsClosed();
        assertTrue(chats.up());
        Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.save(false);
        MainTabs.settingsClosed();
        assertFalse(chats.up());
    }

    @Test public void aChatListThatFailsToDrawAgainIsReportedAndTheSettingsStillClose() {
        MainTabsForTests.redrawWith(screen -> { throw new IllegalStateException("gone"); });
        new ChatList().look(false);
        MainTabs.settingsClosed();
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void theBarOutlineIsOffByDefaultAndTelegramsZeroStays() {
        Object bar = new Object();
        MainTabs.barGlass(bar);
        assertFalse(Settings.BAR_OUTLINE.get());
        assertEquals(0, MainTabs.barOutlineColor(bar, 0));
        assertEquals(0f, MainTabs.barOutlineWidth(bar, 0f), 0f);
        assertFalse(report().contains("bar outline drawn"));
    }

    @Test public void onOnlyTheMainScreensBarGlassGetsATelegramBlueOutline() {
        Settings.BAR_OUTLINE.save(true);
        Object bar = new Object();
        Object topPanel = new Object();
        MainTabs.barGlass(bar);
        assertEquals(0xFF2AABEE, MainTabs.barOutlineColor(bar, 0));
        float density = RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
        assertEquals(density, MainTabs.barOutlineWidth(bar, 0f), 0.001f);
        assertTrue(report().contains("bar outline drawn"));
        // Telegram's other glass asks the same kind of colors and keeps its own zero.
        assertEquals(0, MainTabs.barOutlineColor(topPanel, 0));
        assertEquals(0f, MainTabs.barOutlineWidth(topPanel, 0f), 0f);
        assertEquals(0, MainTabs.barOutlineColor(null, 0));
        MainTabs.barGlass(null);
        // A main screen built again outlines its new bar as well.
        Object rebuilt = new Object();
        MainTabs.barGlass(rebuilt);
        assertEquals(0xFF2AABEE, MainTabs.barOutlineColor(rebuilt, 0));
        Settings.BAR_OUTLINE.save(false);
        assertEquals(0, MainTabs.barOutlineColor(bar, 0));
        assertEquals(0f, MainTabs.barOutlineWidth(rebuilt, 0f), 0f);
    }

    @Test public void colorsThatDrawTheirOwnOutlineKeepIt() {
        Settings.BAR_OUTLINE.save(true);
        MainTabs.barGlass(new Object());
        // A theme's colors of the same kind answer with an outline of their own, and it comes back as they gave it.
        Object themed = new Object();
        assertEquals(0x33FFFFFF, MainTabs.barOutlineColor(themed, 0x33FFFFFF));
        assertEquals(1.5f, MainTabs.barOutlineWidth(themed, 1.5f), 0f);
        Settings.BAR_OUTLINE.save(false);
        Object bar = new Object();
        MainTabs.barGlass(bar);
        assertEquals(0x33FFFFFF, MainTabs.barOutlineColor(bar, 0x33FFFFFF));
        assertEquals(1.5f, MainTabs.barOutlineWidth(bar, 1.5f), 0f);
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchLeavesTheBarPlain() {
        Settings.BAR_OUTLINE.save(true);
        Object bar = new Object();
        MainTabs.barGlass(bar);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, MainTabs.barOutlineColor(bar, 0));
            assertEquals(reason.name(), 0f, MainTabs.barOutlineWidth(bar, 0f), 0f);
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(0, MainTabs.barOutlineColor(bar, 0)));
        SettingReadsForTests.breakReads(Settings.BAR_OUTLINE);
        assertEquals(0, MainTabs.barOutlineColor(bar, 0));
        assertEquals(0f, MainTabs.barOutlineWidth(bar, 0f), 0f);
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }
}
