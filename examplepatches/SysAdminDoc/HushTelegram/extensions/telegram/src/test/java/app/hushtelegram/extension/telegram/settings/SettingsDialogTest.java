/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Fragment;
import android.content.pm.ApplicationInfo;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.preference.Preference;
import android.view.View;
import android.view.ViewGroup;

import app.hushtelegram.extension.shared.HostLanguageForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.telegram.misc.MainTabs;
import app.hushtelegram.extension.telegram.misc.MainTabsForTests;
import app.hushtelegram.extension.telegram.misc.PinnedSearch;
import app.hushtelegram.extension.telegram.misc.PinnedSearchForTests;
import app.hushtelegram.extension.telegram.misc.TranslateBar;
import app.hushtelegram.extension.telegram.misc.TranslateBarForTests;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

/**
 * The settings dialog as Telegram hosts it: a dialog fragment over an activity that isn't ours,
 * with the preference page in the dialog's child manager.
 *
 * <p>The recovery page's Retry used to commit through the activity's manager, which can't see the
 * dialog's container; its Back finished the activity when the activity's back stack was empty,
 * which inside Telegram is Telegram itself; and a new container id on every view creation left a
 * page restored after rotation with no container to go back into.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class SettingsDialogTest {
    private static final String TAG = "hushtelegram_settings";
    private static final String ERROR = "morphe_settings_error_message";
    private static final String RETRY = "morphe_settings_error_retry";
    private static final String BACK = "morphe_settings_error_back";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();

    @After
    public void tearDown() {
        HushTelegramPreferenceFragment.failNextInitialization = null;
        controller.close();
    }

    @Test
    public void aFailedInitializationShowsATitledReadableRecoveryPage() {
        HushTelegramPreferenceFragment.failNextInitialization = new IllegalStateException("injected");
        HushTelegramPreferenceFragment page = pageOf(show(controller.get()));

        Preference message = page.findPreference(ERROR);
        assertNotNull("no recovery page", message);
        assertEquals(String.valueOf(page.initializationErrorTitle(controller.get())), String.valueOf(message.getTitle()));
        assertTrue(String.valueOf(message.getTitle()), String.valueOf(message.getTitle()).contains("couldn't open"));
        for (String key : new String[]{ERROR, RETRY, BACK}) {
            Preference row = page.findPreference(key);
            assertNotNull(key, row);
            assertTrue(key + " has no title", row.getTitle() != null && row.getTitle().length() > 0);
            assertLightText(row);
        }
    }

    @Test
    public void retryRebuildsThePageInsideTheDialog() {
        HushTelegramPreferenceFragment.failNextInitialization = new IllegalStateException("injected");
        SettingsDialog dialog = show(controller.get());
        HushTelegramPreferenceFragment failed = pageOf(dialog);

        click(failed.findPreference(RETRY));
        dialog.getChildFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();

        HushTelegramPreferenceFragment rebuilt = pageOf(dialog);
        assertNotSame("Retry left the failed page in place", failed, rebuilt);
        assertNull("the rebuilt page is still the recovery page", rebuilt.findPreference(ERROR));
        assertTrue("the rebuilt page is empty", rebuilt.getPreferenceScreen().getPreferenceCount() > 0);
        assertEquals(1, pages(dialog).size());
        assertFalse(controller.get().isFinishing());
    }

    @Test
    public void theRecoveryPagesBackClosesOnlyTheSettings() {
        HushTelegramPreferenceFragment.failNextInitialization = new IllegalStateException("injected");
        Activity activity = controller.get();
        click(pageOf(show(activity)).findPreference(BACK));
        activity.getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();

        assertNull("the settings stayed open", activity.getFragmentManager().findFragmentByTag(TAG));
        assertFalse("Back finished the host activity", activity.isFinishing());
    }

    @Test
    public void closingTheSettingsLetsTheChatUnderThemDecideOnItsPinnedBar() {
        Object chat = new Object();
        List<Object> decided = new ArrayList<>();
        TranslateBarForTests.decideWith(decided::add);
        try {
            TranslateBar.pinnedBarChanged(chat);
            SettingsDialog dialog = show(controller.get());
            Settings.HIDE_PINNED_BAR.save(true);
            dialog.getDialog().dismiss();
            ShadowLooper.idleMainLooper();
            assertEquals(List.of(chat), decided);
        } finally {
            TranslateBarForTests.restore();
            Settings.HIDE_PINNED_BAR.resetToDefault();
        }
    }

    @Test
    public void closingTheSettingsHasTheChatListUnderThemDrawItsDownloadsButtonAgain() {
        Object chats = new Object();
        List<Object> redrawn = new ArrayList<>();
        MainTabsForTests.redrawWith(redrawn::add);
        try {
            MainTabs.downloadsDrawn(chats, new Object());
            SettingsDialog dialog = show(controller.get());
            Settings.HIDE_DOWNLOADS_BUTTON.save(true);
            assertEquals("nothing draws while the settings are open", List.of(), redrawn);
            dialog.getDialog().dismiss();
            ShadowLooper.idleMainLooper();
            assertEquals(List.of(chats), redrawn);
        } finally {
            MainTabsForTests.restore();
            Settings.HIDE_DOWNLOADS_BUTTON.resetToDefault();
        }
    }

    @Test
    public void closingTheSettingsHasTheChatListMoveItsTopBarAgain() {
        Object chats = new Object();
        List<Object> moved = new ArrayList<>();
        PinnedSearchForTests.scrollWith((screen, offset) -> moved.add(screen));
        try {
            PinnedSearch.offset(0, chats, -100f);
            SettingsDialog dialog = show(controller.get());
            Settings.KEEP_SEARCH_FIELD.save(true);
            assertEquals("nothing moves while the settings are open", List.of(), moved);
            dialog.getDialog().dismiss();
            ShadowLooper.idleMainLooper();
            assertEquals(List.of(chats), moved);
        } finally {
            PinnedSearchForTests.restore();
            Settings.KEEP_SEARCH_FIELD.resetToDefault();
        }
    }

    @Test
    public void theBackKeyClosesOnlyTheSettings() {
        Activity activity = controller.get();
        show(activity).getDialog().onBackPressed();
        activity.getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();

        assertNull("the settings stayed open", activity.getFragmentManager().findFragmentByTag(TAG));
        assertFalse("Back finished the host activity", activity.isFinishing());
    }

    @Test
    @Config(sdk = 28, qualifiers = "ar-rXB")
    public void settingsMirrorWhenTheHostDisablesFrameworkRtl() {
        Activity activity = controller.get();
        ApplicationInfo host = activity.getApplicationInfo();
        int originalFlags = host.flags;
        host.flags &= ~ApplicationInfo.FLAG_SUPPORTS_RTL;
        int retainedFlags = host.flags;
        try {
            assertEquals(View.LAYOUT_DIRECTION_RTL, activity.getResources().getConfiguration().getLayoutDirection());
            SettingsDialog dialog = show(activity);
            View root = dialog.getView();
            root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 1080, 1920);
            assertEquals("settings root stayed left to right", View.LAYOUT_DIRECTION_RTL, root.getLayoutDirection());
            HushTelegramPreferenceFragment page = pageOf(dialog);
            assertEquals("settings list stayed left to right", View.LAYOUT_DIRECTION_RTL,
                    page.getView().findViewById(android.R.id.list).getLayoutDirection());
            // The bar is the scrolling column's first row; the restart and undo bars sit under the column.
            ViewGroup bar = (ViewGroup) ((ViewGroup) ((ViewGroup) root).getChildAt(0)).getChildAt(0);
            assertTrue("Back didn't move to the right of the brand", bar.getChildAt(0).getLeft() > bar.getChildAt(1).getLeft());
            assertTrue((page.getPreferenceScreen().getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_SUPPORTS_RTL) != 0);
            assertEquals("settings changed the host's flags", retainedFlags, host.flags);
        } finally { host.flags = originalFlags; }
    }

    /**
     * Telegram picks its language with {@code config.locale} on the application's resources and the
     * JVM default, so the activity's own configuration still reads left to right (device pass,
     * 2026-12-30). The settings still mirror from the language itself.
     */
    @Test
    public void settingsMirrorInArabicSetTheWayTelegramSetsIt() {
        ActivityController<HostLanguageForTests.Host> own = Robolectric.buildActivity(HostLanguageForTests.Host.class).setup();
        Activity activity = own.get();
        ApplicationInfo host = activity.getApplicationInfo();
        int originalFlags = host.flags;
        host.flags &= ~ApplicationInfo.FLAG_SUPPORTS_RTL;
        try (ActivityController<HostLanguageForTests.Host> closed = own;
             HostLanguageForTests arabic = HostLanguageForTests.set(new java.util.Locale("ar"))) {
            assertEquals("the activity reads left to right, as on the phone",
                    View.LAYOUT_DIRECTION_LTR, activity.getResources().getConfiguration().getLayoutDirection());
            SettingsDialog dialog = show(activity);
            View root = dialog.getView();
            root.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 1080, 1920);
            assertEquals("settings root stayed left to right", View.LAYOUT_DIRECTION_RTL, root.getLayoutDirection());
            HushTelegramPreferenceFragment page = pageOf(dialog);
            assertEquals("settings list stayed left to right", View.LAYOUT_DIRECTION_RTL,
                    page.getView().findViewById(android.R.id.list).getLayoutDirection());
            ViewGroup bar = (ViewGroup) ((ViewGroup) ((ViewGroup) root).getChildAt(0)).getChildAt(0);
            assertTrue("Back didn't move to the right of the brand", bar.getChildAt(0).getLeft() > bar.getChildAt(1).getLeft());
        } finally { host.flags = originalFlags; }
    }

    /**
     * Recreation hands back the page the framework saved, with its state, rather than a fresh one
     * built over it. A marker in the saved page's arguments is how the test tells the two apart: a
     * dialog that built a new page on every view would pass the count and container checks alone,
     * and the list would jump back to the top on every rotation.
     */
    @Test
    public void recreationKeepsOnePageInItsContainer() {
        android.os.Bundle marker = new android.os.Bundle();
        marker.putString("marker", "the page the framework saved");
        pageOf(show(controller.get())).setArguments(marker);

        controller.recreate();
        ShadowLooper.idleMainLooper();

        SettingsDialog restored = (SettingsDialog) controller.get().getFragmentManager().findFragmentByTag(TAG);
        assertNotNull("the settings didn't come back after recreation", restored);
        assertEquals("pages after recreation", 1, pages(restored).size());
        HushTelegramPreferenceFragment page = pageOf(restored);
        assertNotNull("recreation replaced the saved page with a new one", page.getArguments());
        assertEquals("the page the framework saved", page.getArguments().getString("marker"));
        View view = page.getView();
        assertNotNull("the restored page has no view", view);
        assertEquals(SettingsDialog.CONTAINER_ID, ((View) view.getParent()).getId());
        assertNull(page.findPreference(ERROR));
        assertTrue(page.getPreferenceScreen().getPreferenceCount() > 0);
    }

    private static SettingsDialog show(Activity activity) {
        SettingsDialog dialog = new SettingsDialog();
        dialog.show(activity.getFragmentManager(), TAG);
        activity.getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        return dialog;
    }

    private static HushTelegramPreferenceFragment pageOf(SettingsDialog dialog) {
        Fragment page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no preference page in the dialog: " + page, page instanceof HushTelegramPreferenceFragment);
        return (HushTelegramPreferenceFragment) page;
    }

    private static List<Fragment> pages(SettingsDialog dialog) {
        List<Fragment> pages = new ArrayList<>();
        for (Fragment fragment : dialog.getChildFragmentManager().getFragments()) {
            if (fragment instanceof HushTelegramPreferenceFragment) pages.add(fragment);
        }
        return pages;
    }

    private static void click(Preference row) {
        assertNotNull("no such row", row);
        row.getOnPreferenceClickListener().onPreferenceClick(row);
    }

    private static void assertLightText(Preference row) {
        TypedArray styled = row.getContext().obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary});
        try {
            ColorStateList primary = styled.getColorStateList(0);
            assertNotNull(primary);
            assertTrue("\"" + row.getTitle() + "\" is drawn dark on the black page",
                    Color.luminance(primary.getDefaultColor()) > 0.5f);
        } finally {
            styled.recycle();
        }
    }
}
