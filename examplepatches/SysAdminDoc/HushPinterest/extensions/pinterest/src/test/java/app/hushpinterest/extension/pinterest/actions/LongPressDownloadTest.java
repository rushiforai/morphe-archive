/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.ProviderInfo;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowDownloadManager;
import org.robolectric.shadows.ShadowToast;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Drives the long-press hook against a stand-in for Pinterest's circular menu that lays its
 * buttons out the way the real one does: an origin marker of its own first, then each button.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = LongPressDownloadTest.NativeMenu.class)
public class LongPressDownloadTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    /**
     * The hide switches, in the order of the buttons they take out: Save, Send, Search image. A
     * method, not a field, so Settings loads after the rule has given it a context.
     */
    private static BooleanSetting[] hides() {
        return new BooleanSetting[] {Settings.LONG_PRESS_HIDE_SAVE, Settings.LONG_PRESS_HIDE_SEND, Settings.LONG_PRESS_HIDE_SEARCH};
    }
    /** Stand-ins for Pinterest's "Delete" and "Unsave Pin" string resources. */
    static final int DELETE = android.R.string.cancel, UNSAVE = android.R.string.no;
    private ActivityController<Activity> screen;
    private Activity activity;

    @Before public void prepare() {
        NativeMenu.reattached.clear();
        screen = Robolectric.buildActivity(Activity.class).setup();
        activity = screen.get();
        Utils.setActivity(activity);
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS, PatchFamily.Capability.LONG_PRESS_MENU,
                PatchFamily.Capability.LONG_PRESS_CHOICES, PatchFamily.Capability.LONG_PRESS_VIEW, PatchFamily.Capability.LONG_PRESS_COPY,
                PatchFamily.Capability.LONG_PRESS_DELETE, PatchFamily.Capability.LONG_PRESS_STAYS));
        Settings.DOWNLOAD_PINS.save(true);
        Settings.LONG_PRESS_DOWNLOAD.save(true);
        NativeMenu.label = android.R.string.ok;
        NativeMenu.copyLabel = android.R.string.copy;
        NativeMenu.deleteLabel = DELETE;
        NativeMenu.mine.clear();
        NativeMenu.ownCheckFails = false;
        NativeMenu.asked.clear();
        NativeMenu.builtWith = 0;
        // A View tap fetches the picture: here every fetch fails at once, without the network.
        CopyImage.connection = uri -> { throw new IOException("offline"); };
    }

    @After public void reset() {
        for (Dialog shown : ShadowDialog.getShownDialogs()) shown.dismiss();
        drain();
        for (BooleanSetting hide : hides()) hide.save(false);
        Settings.LONG_PRESS_HIDE_SEND_APP.save(false);
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_VIEW.save(false);
        Settings.LONG_PRESS_COPY.save(false);
        Settings.LONG_PRESS_DELETE.save(false);
        Settings.LONG_PRESS_STAYS.save(false);
        Settings.DOWNLOAD_PINS.save(false);
        // Forget any menu a test left open, so the next one starts with none.
        LongPressDownload.opened(null);
        CopyImage.connection = PinTransfer.NETWORK;
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Utils.setActivity(null);
    }

    @Test public void aLongPressedPinGetsDownloadAfterPinterestsOwnButtonsAndReleasingOnItSavesThePin() throws Exception {
        Menu menu = menu(3);
        List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
        menu.show(new Event(pin("7")));
        assertEquals(5, menu.items.size());
        assertEquals(5, menu.getChildCount());
        assertEquals(pinterest, menu.items.subList(1, 4));
        View download = (View) menu.items.get(4);
        assertEquals(LongPressDownload.ITEM_TAG, download.getTag());
        assertEquals(2, menu.layouts);
        for (Object item : menu.items) assertSame(menu, ((View) item).getParent());

        assertTrue(download.performClick());
        settle();
        ShadowDownloadManager downloads = Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE));
        assertEquals(1, downloads.getRequestCount());
        assertEquals("https://i.pinimg.com/originals/7.jpg",
                Shadow.<ShadowDownloadManager.ShadowRequest>extract(downloads.getRequest(0)).getUri().toString());
        List<DownloadLedger.Job> history = new DownloadLedger(activity).reconcile();
        assertEquals(1, history.size());
        assertEquals("7", history.get(0).pinId);
    }

    /**
     * Taking Pinterest's buttons out to lay them out again marks their springs detached for good,
     * as the real buttons' detach handler does, so each one put back gets the mark cleared. Without
     * that they stayed at zero size on a phone and only Download showed.
     */
    @Test public void pinterestsButtonsPutBackCanStillSpringIn() {
        Menu menu = menu(3);
        List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
        for (Object button : pinterest) assertTrue(((View) button).isAttachedToWindow());
        menu.show(new Event(pin("7")));
        for (Object button : pinterest) {
            assertTrue(((View) button).isAttachedToWindow());
            assertFalse(((Button) button).springsDetached);
        }
        assertEquals(pinterest, NativeMenu.reattached);
    }

    @Test public void showingTheSameButtonsAgainAddsOneDownloadButtonOnly() {
        Menu menu = menu(2);
        menu.show(new Event(pin("7")));
        menu.show(new Event(pin("7")));
        assertEquals(4, menu.items.size());
        assertEquals(4, menu.getChildCount());
        assertEquals(2, menu.layouts);
    }

    @Test public void aBoardOrAnyOtherLongPressKeepsPinterestsMenu() {
        for (Object model : new Object[]{new Board(), null}) {
            Menu menu = menu(3);
            List<Object> before = new ArrayList<>(menu.items);
            menu.show(new Event(model));
            assertUntouched(menu, before);
        }
        Menu menu = menu(3);
        List<Object> before = new ArrayList<>(menu.items);
        LongPressDownload.show(menu, null);
        assertUntouched(menu, before);
    }

    @Test public void withASwitchOffOrPausedThePinKeepsPinterestsMenu() {
        Runnable[] offs = {
                () -> Settings.LONG_PRESS_DOWNLOAD.save(false),
                () -> Settings.DOWNLOAD_PINS.save(false),
                () -> PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS)),
                () -> PauseForTests.pause(HushPinterestPause.Reason.SWITCH),
        };
        for (Runnable off : offs) {
            off.run();
            Menu menu = menu(3);
            List<Object> before = new ArrayList<>(menu.items);
            menu.show(new Event(pin("7")));
            assertUntouched(menu, before);
            prepare();
        }
    }

    /** Each hide switch takes out its own button only, and the buttons that stay get their springs back. */
    @Test public void eachHideSwitchTakesOutOnlyItsOwnButton() {
        for (int hidden = 0; hidden < hides().length; hidden++) {
            hides()[hidden].save(true);
            Menu menu = menu(3);
            List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
            List<Object> kept = new ArrayList<>(pinterest);
            kept.remove(hidden);
            menu.show(new Event(pin("7")));
            assertEquals(hides()[hidden].key, 4, menu.items.size());
            assertEquals(kept, menu.items.subList(1, 3));
            assertEquals(LongPressDownload.ITEM_TAG, ((View) menu.items.get(3)).getTag());
            assertNull(((View) pinterest.get(hidden)).getParent());
            assertEquals(kept, NativeMenu.reattached);
            reset();
            prepare();
        }
    }

    /** The hide switches don't need Download: with it off, the menu is Pinterest's minus what's hidden. */
    @Test public void withDownloadOffTheHideSwitchesStillWork() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_HIDE_SEND.save(true);
        Menu menu = menu(3);
        List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
        menu.show(new Event(pin("7")));
        assertEquals(List.of(pinterest.get(0), pinterest.get(2)), menu.items.subList(1, 3));
        assertEquals(3, menu.items.size());
        assertEquals(2, menu.layouts);
    }

    /** With every button hidden, Download alone fills the menu, and with Download off too, nothing changes. */
    @Test public void aMenuIsNeverLeftEmpty() {
        for (BooleanSetting hide : hides()) hide.save(true);
        Menu menu = menu(3);
        menu.show(new Event(pin("7")));
        assertEquals(2, menu.items.size());
        assertEquals(LongPressDownload.ITEM_TAG, ((View) menu.items.get(1)).getTag());

        Settings.LONG_PRESS_DOWNLOAD.save(false);
        menu = menu(3);
        List<Object> before = new ArrayList<>(menu.items);
        menu.show(new Event(pin("7")));
        assertUntouched(menu, before);
    }

    /** Buttons that aren't Save, Send or Search image stay whatever is switched on. */
    @Test public void otherButtonsAreNeverHidden() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        for (BooleanSetting hide : hides()) hide.save(true);
        Menu menu = new Menu(activity);
        activity.setContentView(menu);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Button save = new Button(activity, LongPressDownload.SAVE), other = new Button(activity, LongPressDownload.OTHER);
        menu.layout(List.of(save, other));
        menu.show(new Event(pin("7")));
        assertEquals(List.of(other), menu.items.subList(1, menu.items.size()));
    }

    /**
     * The button that sends straight to WhatsApp or the app last shared with (#35) has a switch of its
     * own: Hide Send leaves it, and its switch takes out only it.
     */
    @Test public void sendWithAnAppHasItsOwnSwitch() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_HIDE_SEND.save(true);
        Button send = new Button(activity, LongPressDownload.SEND), app = new Button(activity, LongPressDownload.SEND_APP);
        assertEquals(List.of(app), shown(send, app));

        Settings.LONG_PRESS_HIDE_SEND.save(false);
        Settings.LONG_PRESS_HIDE_SEND_APP.save(true);
        send = new Button(activity, LongPressDownload.SEND);
        app = new Button(activity, LongPressDownload.SEND_APP);
        Button search = new Button(activity, LongPressDownload.SEARCH);
        assertEquals(List.of(send, search), shown(send, app, search));
        assertNull(app.getParent());
    }

    /** Pinterest's buttons a long-pressed pin's menu of [buttons] shows. */
    private List<Object> shown(Button... buttons) {
        Menu menu = new Menu(activity);
        activity.setContentView(menu);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        menu.layout(List.of(buttons));
        menu.show(new Event(pin("7")));
        return new ArrayList<>(menu.items.subList(1, menu.items.size()));
    }

    /** Off, paused, or on a build whose button ids weren't found, the hide switches leave the menu alone. */
    @Test public void withoutTheirHookOrPausedTheHideSwitchesHideNothing() {
        Runnable[] offs = {
                () -> PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS, PatchFamily.Capability.LONG_PRESS_MENU)),
                () -> PauseForTests.pause(HushPinterestPause.Reason.SWITCH),
        };
        for (Runnable off : offs) {
            Settings.LONG_PRESS_DOWNLOAD.save(false);
            for (BooleanSetting hide : hides()) hide.save(true);
            off.run();
            Menu menu = menu(3);
            List<Object> before = new ArrayList<>(menu.items);
            menu.show(new Event(pin("7")));
            assertUntouched(menu, before);
            reset();
            prepare();
        }
    }

    @Test public void aReleaseAfterTheMenuMovedOnOrClosedSavesNothing() throws Exception {
        Menu menu = menu(2);
        menu.show(new Event(pin("7")));
        View download = (View) menu.items.get(3);
        menu.shown = null;
        assertTrue(download.performClick());
        menu.shown = "8";
        assertTrue(download.performClick());
        menu.shown = "7";
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        assertTrue(download.performClick());
        settle();
        assertEquals(0, Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
        assertTrue(new DownloadLedger(activity).reconcile().isEmpty());
    }

    /**
     * View (#37) comes after Download, with Pinterest's own "View" label, and releasing on it opens the
     * picture full screen over the grid instead of saving anything.
     */
    @Test public void aLongPressedPictureGetsViewAfterDownloadAndReleasingOnItOpensThePicture() throws Exception {
        Settings.LONG_PRESS_VIEW.save(true);
        Menu menu = menu(3);
        List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
        menu.show(new Event(pin("7")));
        assertEquals(6, menu.items.size());
        assertEquals(6, menu.getChildCount());
        assertEquals(pinterest, menu.items.subList(1, 4));
        assertEquals(LongPressDownload.ITEM_TAG, ((View) menu.items.get(4)).getTag());
        View view = (View) menu.items.get(5);
        assertEquals(LongPressDownload.VIEW_TAG, view.getTag());
        assertEquals("built with the app's own View label", android.R.string.ok, NativeMenu.builtWith);
        assertEquals(pinterest, NativeMenu.reattached);
        assertEquals(2, menu.layouts);

        assertTrue(view.performClick());
        assertEquals(1, ShadowDialog.getShownDialogs().size());
        assertTrue(ShadowDialog.getLatestDialog() instanceof PinViewer.Screen);
        assertTrue(ShadowDialog.getLatestDialog().isShowing());
        settle();
        assertEquals("View saves nothing", 0,
                Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
    }

    /** View doesn't need Download pins or Long-press download: with both off it's the one button added. */
    @Test public void viewWorksWithDownloadPinsOff() {
        Settings.DOWNLOAD_PINS.save(false);
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_VIEW.save(true);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_MENU, PatchFamily.Capability.LONG_PRESS_VIEW));
        Menu menu = menu(3);
        List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
        menu.show(new Event(pin("7")));
        assertEquals(pinterest, menu.items.subList(1, 4));
        assertEquals(5, menu.items.size());
        View view = (View) menu.items.get(4);
        assertEquals(LongPressDownload.VIEW_TAG, view.getTag());
        assertTrue(view.performClick());
        assertTrue(ShadowDialog.getLatestDialog() instanceof PinViewer.Screen);
    }

    /** A video has no picture to show, so its menu gets Download only. */
    @Test public void aVideoPinGetsNoView() {
        Settings.LONG_PRESS_VIEW.save(true);
        Menu menu = menu(3);
        menu.show(new Event(video("9")));
        assertEquals(5, menu.items.size());
        assertEquals(LongPressDownload.ITEM_TAG, ((View) menu.items.get(4)).getTag());
        for (Object item : menu.items) assertNotEquals(LongPressDownload.VIEW_TAG, ((View) item).getTag());
    }

    /** Switched off, on a build without the hook, paused, or with no View label in the app: no View. */
    @Test public void withoutItsSwitchHookOrLabelThereIsNoView() {
        Runnable[] offs = {
                () -> Settings.LONG_PRESS_VIEW.save(false),
                () -> PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS, PatchFamily.Capability.LONG_PRESS_MENU)),
                () -> PauseForTests.pause(HushPinterestPause.Reason.SWITCH),
                () -> NativeMenu.label = 0,
        };
        for (Runnable off : offs) {
            Settings.LONG_PRESS_DOWNLOAD.save(false);
            Settings.LONG_PRESS_VIEW.save(true);
            off.run();
            Menu menu = menu(3);
            List<Object> before = new ArrayList<>(menu.items);
            menu.show(new Event(pin("7")));
            assertUntouched(menu, before);
            reset();
            prepare();
        }
    }

    @Test public void aViewReleaseAfterTheMenuMovedOnOrClosedOpensNothing() throws Exception {
        Settings.LONG_PRESS_VIEW.save(true);
        Menu menu = menu(2);
        menu.show(new Event(pin("7")));
        View view = (View) menu.items.get(4);
        assertEquals(LongPressDownload.VIEW_TAG, view.getTag());
        menu.shown = null;
        assertTrue(view.performClick());
        menu.shown = "8";
        assertTrue(view.performClick());
        menu.shown = "7";
        Settings.LONG_PRESS_VIEW.save(false);
        assertTrue(view.performClick());
        settle();
        assertTrue(ShadowDialog.getShownDialogs().isEmpty());
    }

    /**
     * Copy (#72) comes last, with Pinterest's own "Copy" label, and releasing on it puts the full-size
     * picture on the clipboard. It needs neither Download pins nor the pin menu's Copy image.
     */
    @Test public void aLongPressedPictureGetsCopyLastAndReleasingOnItCopiesThePicture() throws Exception {
        Settings.LONG_PRESS_VIEW.save(true);
        Settings.LONG_PRESS_COPY.save(true);
        Menu menu = menu(3);
        List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
        menu.show(new Event(pin("7")));
        assertEquals(7, menu.items.size());
        assertEquals(pinterest, menu.items.subList(1, 4));
        assertEquals(LongPressDownload.ITEM_TAG, ((View) menu.items.get(4)).getTag());
        assertEquals(LongPressDownload.VIEW_TAG, ((View) menu.items.get(5)).getTag());
        assertEquals(LongPressDownload.COPY_TAG, ((View) menu.items.get(6)).getTag());
        assertEquals("built with the app's own Copy label", android.R.string.copy, NativeMenu.builtWith);
        assertEquals(pinterest, NativeMenu.reattached);
        assertEquals(2, menu.layouts);
        menu.show(new Event(pin("7")));
        assertEquals("showing it again adds nothing", 7, menu.items.size());

        Settings.LONG_PRESS_VIEW.save(false);
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.DOWNLOAD_PINS.save(false);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_MENU, PatchFamily.Capability.LONG_PRESS_COPY));
        menu = menu(3);
        menu.show(new Event(pin("7")));
        assertEquals(5, menu.items.size());
        View copy = (View) menu.items.get(4);
        assertEquals(LongPressDownload.COPY_TAG, copy.getTag());
        serveCopies();
        assertTrue(copy.performClick());
        settle();
        assertCopied();
        assertTrue("Copy opens nothing", ShadowDialog.getShownDialogs().isEmpty());
        assertEquals("and saves nothing", 0,
                Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
    }

    @Test public void theNewerListGetsCopyLastAndTappingItCopiesThePicture() throws Exception {
        Settings.LONG_PRESS_VIEW.save(true);
        Settings.LONG_PRESS_COPY.save(true);
        ArrayList<Object> pinterest = options();
        ArrayList<Object> shown = LongPressDownload.composeItems(pinterest, new Event(pin("7")));
        assertEquals(6, shown.size());
        assertEquals(pinterest, shown.subList(0, 3));
        assertEquals("view", ((ComposeOption) shown.get(4)).getAnalyticsName());
        assertEquals("copy", ((ComposeOption) shown.get(5)).getAnalyticsName());

        Settings.LONG_PRESS_VIEW.save(false);
        Settings.DOWNLOAD_PINS.save(false);
        shown = LongPressDownload.composeItems(options(), new Event(pin("7")));
        assertEquals(4, shown.size());
        ComposeOption copy = (ComposeOption) shown.get(3);
        assertSame(NativeMenu.COPY_ICON, copy.iconAndLabel());
        assertEquals("copy", copy.getAnalyticsName());
        assertEquals(android.R.string.copy, NativeMenu.builtWith);
        serveCopies();
        assertTrue(LongPressDownload.composeClick(copy, pin("7")));
        settle();
        assertCopied();
    }

    /** Switched off, on a build without the hook, paused, with no Copy label, or for a video: no Copy in either menu. */
    @Test public void withoutItsSwitchHookOrLabelOrForAVideoThereIsNoCopy() {
        Runnable[] offs = {
                () -> Settings.LONG_PRESS_COPY.save(false),
                () -> PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS, PatchFamily.Capability.COPY_IMAGE,
                        PatchFamily.Capability.LONG_PRESS_MENU)),
                () -> PauseForTests.pause(HushPinterestPause.Reason.SWITCH),
                () -> NativeMenu.copyLabel = 0,
                () -> {},
        };
        for (int way = 0; way < offs.length; way++) {
            Settings.LONG_PRESS_DOWNLOAD.save(false);
            Settings.LONG_PRESS_COPY.save(true);
            offs[way].run();
            // The last way changes nothing: there it's the pin that has no picture.
            Event event = new Event(way == offs.length - 1 ? video("9") : pin("7"));
            Menu menu = menu(3);
            List<Object> before = new ArrayList<>(menu.items);
            menu.show(event);
            assertUntouched(menu, before);
            ArrayList<Object> pinterest = options();
            assertSame(pinterest, LongPressDownload.composeItems(pinterest, event));
            reset();
            prepare();
        }
    }

    /** The menu closed or moved on, another pin, or Copy switched off in between: nothing is copied. */
    @Test public void aStaleCopyLeavesTheClipboardAlone() throws Exception {
        Settings.LONG_PRESS_COPY.save(true);
        serveCopies();
        Menu menu = menu(2);
        menu.show(new Event(pin("7")));
        View copy = (View) menu.items.get(4);
        assertEquals(LongPressDownload.COPY_TAG, copy.getTag());
        menu.shown = null;
        assertTrue(copy.performClick());
        menu.shown = "8";
        assertTrue(copy.performClick());
        Object otherPin = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(4);
        assertTrue(LongPressDownload.composeClick(otherPin, pin("8")));
        Object noPin = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(4);
        assertTrue(LongPressDownload.composeClick(noPin, null));
        Object off = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(4);
        menu.shown = "7";
        Settings.LONG_PRESS_COPY.save(false);
        assertTrue(copy.performClick());
        assertTrue(LongPressDownload.composeClick(off, pin("7")));
        settle();
        assertNull(((ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE)).getPrimaryClip());
    }

    /**
     * Long-press delete comes last on a pin of yours, with Pinterest's "Delete" when you made it and its
     * "Unsave Pin" when you saved it. Releasing on it asks through Pinterest's own alert, once, for that pin.
     */
    @Test public void aPinOfYoursGetsDeleteLastAndReleasingOnItAsksPinterestOnce() {
        Settings.LONG_PRESS_VIEW.save(true);
        Settings.LONG_PRESS_COPY.save(true);
        Settings.LONG_PRESS_DELETE.save(true);
        for (boolean saved : new boolean[]{false, true}) {
            NativeMenu.asked.clear();
            NativeMenu.reattached.clear();
            Object pin = own("7", saved);
            Menu menu = menu(3);
            List<Object> pinterest = new ArrayList<>(menu.items.subList(1, 4));
            menu.show(new Event(pin));
            assertEquals(8, menu.items.size());
            assertEquals(pinterest, menu.items.subList(1, 4));
            assertEquals(LongPressDownload.COPY_TAG, ((View) menu.items.get(6)).getTag());
            View delete = (View) menu.items.get(7);
            assertEquals(LongPressDownload.DELETE_TAG, delete.getTag());
            assertEquals("Pinterest's own words, saved " + saved, saved ? UNSAVE : DELETE, NativeMenu.builtWith);
            assertEquals(pinterest, NativeMenu.reattached);
            assertEquals(2, menu.layouts);
            menu.show(new Event(pin));
            assertEquals("showing it again adds nothing", 8, menu.items.size());
            assertTrue("the menu alone asks nothing", NativeMenu.asked.isEmpty());

            assertTrue(delete.performClick());
            assertEquals(1, NativeMenu.asked.size());
            assertSame(pin, NativeMenu.asked.get(0));
            assertSame("asked on Pinterest's screen", activity, NativeMenu.askedOn);
            assertEquals("no toast of ours", 0, ShadowToast.shownToastCount());
        }
    }

    @Test public void theNewerListGetsDeleteLastOnAPinOfYoursAndTappingItAsksPinterestOnce() {
        Settings.LONG_PRESS_COPY.save(true);
        Settings.LONG_PRESS_DELETE.save(true);
        for (boolean saved : new boolean[]{false, true}) {
            NativeMenu.asked.clear();
            Object pin = own("7", saved);
            ArrayList<Object> pinterest = options();
            ArrayList<Object> shown = LongPressDownload.composeItems(pinterest, new Event(pin));
            assertEquals(6, shown.size());
            assertEquals(pinterest, shown.subList(0, 3));
            assertEquals("copy", ((ComposeOption) shown.get(4)).getAnalyticsName());
            ComposeOption delete = (ComposeOption) shown.get(5);
            assertEquals("delete", delete.getAnalyticsName());
            assertSame(NativeMenu.DELETE_ICON, delete.iconAndLabel());
            assertEquals("Pinterest's own words, saved " + saved, saved ? UNSAVE : DELETE, NativeMenu.builtWith);
            assertTrue("the list alone asks nothing", NativeMenu.asked.isEmpty());

            assertTrue(LongPressDownload.composeClick(delete, pin));
            assertTrue("a second tap on the same option", LongPressDownload.composeClick(delete, pin));
            assertEquals(1, NativeMenu.asked.size());
            assertSame(pin, NativeMenu.asked.get(0));
            assertSame(activity, NativeMenu.askedOn);
        }
    }

    /** It needs neither Download pins nor any other button of ours. */
    @Test public void deleteWorksWithEveryOtherSwitchOff() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.DOWNLOAD_PINS.save(false);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_MENU, PatchFamily.Capability.LONG_PRESS_DELETE));
        Settings.LONG_PRESS_DELETE.save(true);
        Event event = new Event(own("7", false));
        Menu menu = menu(3);
        menu.show(event);
        assertEquals(5, menu.items.size());
        assertEquals(LongPressDownload.DELETE_TAG, ((View) menu.items.get(4)).getTag());
        assertEquals(4, LongPressDownload.composeItems(options(), event).size());
    }

    /**
     * Somebody else's pin, one whose owner Pinterest's check can't tell, the switch off, a build without
     * the hook, HushPinterest paused or no label: both menus stay exactly Pinterest's.
     */
    @Test public void withoutItsSwitchHookOrLabelOrOnSomeoneElsesPinThereIsNoDelete() {
        Runnable[] offs = {
                () -> Settings.LONG_PRESS_DELETE.save(false),
                () -> PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS, PatchFamily.Capability.LONG_PRESS_MENU,
                        PatchFamily.Capability.LONG_PRESS_COPY)),
                () -> PauseForTests.pause(HushPinterestPause.Reason.SWITCH),
                () -> NativeMenu.deleteLabel = 0,
                () -> NativeMenu.mine.clear(),
                () -> NativeMenu.ownCheckFails = true,
        };
        for (int way = 0; way < offs.length; way++) {
            Settings.LONG_PRESS_DOWNLOAD.save(false);
            Settings.LONG_PRESS_DELETE.save(true);
            Event event = new Event(own("7", false));
            offs[way].run();
            Menu menu = menu(3);
            List<Object> before = new ArrayList<>(menu.items);
            menu.show(event);
            assertUntouched(menu, before);
            ArrayList<Object> pinterest = options();
            assertSame("way " + way, pinterest, LongPressDownload.composeItems(pinterest, event));
            reset();
            prepare();
        }
    }

    /** An own-pin check that throws costs Delete only. */
    @Test public void aFailedOwnerCheckStillAddsTheOtherButtons() {
        Settings.LONG_PRESS_DELETE.save(true);
        Event event = new Event(own("7", false));
        NativeMenu.ownCheckFails = true;
        Menu menu = menu(3);
        menu.show(event);
        assertEquals(5, menu.items.size());
        assertEquals(LongPressDownload.ITEM_TAG, ((View) menu.items.get(4)).getTag());
        assertEquals("download", ((ComposeOption) LongPressDownload.composeItems(options(), event).get(3)).getAnalyticsName());
    }

    /** The menu closed or moved on, another pin, another account signed in, or the switch off in between: nothing is asked. */
    @Test public void aStaleDeleteAsksNothing() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_DELETE.save(true);
        Object pin = own("7", false), other = own("8", false);
        Menu menu = menu(2);
        menu.show(new Event(pin));
        View delete = (View) menu.items.get(3);
        assertEquals(LongPressDownload.DELETE_TAG, delete.getTag());
        Object[] tapped = new Object[5];
        for (int at = 0; at < tapped.length; at++) tapped[at] = LongPressDownload.composeItems(options(), new Event(pin)).get(3);

        menu.shown = null;
        assertTrue(delete.performClick());
        menu.shown = "8";
        assertTrue(delete.performClick());
        menu.shown = "7";
        assertTrue(LongPressDownload.composeClick(tapped[0], other));
        assertTrue(LongPressDownload.composeClick(tapped[1], null));
        NativeMenu.mine.remove(pin);
        assertTrue(delete.performClick());
        assertTrue(LongPressDownload.composeClick(tapped[2], pin));
        NativeMenu.mine.add(pin);
        Utils.setActivity(null);
        assertTrue("no screen to ask on", LongPressDownload.composeClick(tapped[3], pin));
        Utils.setActivity(activity);
        Settings.LONG_PRESS_DELETE.save(false);
        assertTrue(delete.performClick());
        assertTrue(LongPressDownload.composeClick(tapped[4], pin));
        assertTrue(NativeMenu.asked.isEmpty());
    }

    /** A picture pin the signed-in account pinned: one it made, or one it [saved] from somebody else. */
    private static Object own(String id, boolean saved) {
        Map<String, Object> pin = new HashMap<>((Map<String, Object>) pin(id));
        pin.put("is_repin", saved);
        NativeMenu.mine.add(pin);
        return pin;
    }

    /** Copies work here: Pinterest's screen has focus, its share provider is in the manifest, and the host has the picture. */
    private void serveCopies() {
        screen.windowFocusChanged(true);
        ProviderInfo info = new ProviderInfo();
        info.authority = activity.getPackageName() + ".hushpinterest.share";
        info.name = SharePreviewProvider.class.getName();
        info.packageName = activity.getPackageName();
        info.grantUriPermissions = true;
        Shadows.shadowOf(activity.getPackageManager()).addOrUpdateProvider(info);
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a, 0, 0, 0, 0};
        CopyImage.connection = uri -> new FileHostForTests.Answer(uri.toURL(), 200, new FileHostForTests.Body(png))
                .header("Content-Type", "image/png").header("Content-Length", String.valueOf(png.length));
    }

    private void assertCopied() {
        ClipData clip = ((ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE)).getPrimaryClip();
        assertNotNull("the picture is on the clipboard", clip);
        assertEquals("image/png", clip.getDescription().getMimeType(0));
        assertEquals(activity.getPackageName() + ".hushpinterest.share", clip.getItemAt(0).getUri().getAuthority());
    }

    /** The list accounts in android_longpress_menu_v2 get in place of the round menu (#16, #18). */
    @Test public void theNewerListGetsDownloadAfterPinterestsOptionsAndTappingItSavesThePin() throws Exception {
        ArrayList<Object> pinterest = options();
        ArrayList<Object> shown = LongPressDownload.composeItems(pinterest, new Event(pin("7")));
        assertEquals(4, shown.size());
        assertEquals(pinterest, shown.subList(0, 3));
        ComposeOption download = (ComposeOption) shown.get(3);
        assertSame(NativeMenu.ICON, download.iconAndLabel());
        assertEquals("download", download.getAnalyticsName());
        assertEquals(download, shown.get(3));
        assertNotEquals(download, shown.get(0));

        assertTrue(LongPressDownload.composeClick(download, pin("7")));
        settle();
        ShadowDownloadManager downloads = Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE));
        assertEquals(1, downloads.getRequestCount());
        assertEquals("https://i.pinimg.com/originals/7.jpg",
                Shadow.<ShadowDownloadManager.ShadowRequest>extract(downloads.getRequest(0)).getUri().toString());
        assertEquals("7", new DownloadLedger(activity).reconcile().get(0).pinId);
    }

    @Test public void pinterestsOwnOptionsInTheNewerListStayWithPinterest() throws Exception {
        for (Object option : LongPressDownload.composeItems(options(), new Event(pin("7")))) {
            if (option instanceof NativeOption) assertFalse(LongPressDownload.composeClick(option, pin("7")));
        }
        settle();
        assertEquals(0, Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
    }

    /** Another pin, no pin or a switch turned off in between: the tap is ours and nothing saves. */
    @Test public void aStaleTapInTheNewerListSavesNothing() throws Exception {
        Object otherPin = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(3);
        assertTrue(LongPressDownload.composeClick(otherPin, pin("8")));
        Object noPin = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(3);
        assertTrue(LongPressDownload.composeClick(noPin, null));
        Object off = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(3);
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        assertTrue(LongPressDownload.composeClick(off, pin("7")));
        settle();
        assertEquals(0, Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
        assertTrue(new DownloadLedger(activity).reconcile().isEmpty());
    }

    @Test public void oneDownloadOptionSavesOnceHoweverOftenItIsTapped() throws Exception {
        Object download = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(3);
        assertTrue(LongPressDownload.composeClick(download, pin("7")));
        assertTrue(LongPressDownload.composeClick(download, pin("7")));
        settle();
        assertEquals(1, Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
    }

    @Test public void eachHideSwitchTakesItsOwnOptionOutOfTheNewerList() {
        for (int hidden = 0; hidden < hides().length; hidden++) {
            hides()[hidden].save(true);
            ArrayList<Object> pinterest = options();
            ArrayList<Object> shown = LongPressDownload.composeItems(pinterest, new Event(pin("7")));
            assertEquals(hides()[hidden].key, 3, shown.size());
            assertFalse(hides()[hidden].key, shown.contains(pinterest.get(hidden)));
            assertTrue(hides()[hidden].key, shown.get(2) instanceof ComposeOption && !(shown.get(2) instanceof NativeOption));
            reset();
            prepare();
        }
    }

    /** With Download off the hide switches still work, and a list they'd empty keeps Pinterest's options. */
    @Test public void theNewerListHidesWithDownloadOffAndIsNeverLeftEmpty() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_HIDE_SEND.save(true);
        ArrayList<Object> pinterest = options();
        assertEquals(List.of(pinterest.get(0), pinterest.get(2)), LongPressDownload.composeItems(pinterest, new Event(pin("7"))));

        for (BooleanSetting hide : hides()) hide.save(true);
        pinterest = options();
        assertSame(pinterest, LongPressDownload.composeItems(pinterest, new Event(pin("7"))));

        Settings.LONG_PRESS_DOWNLOAD.save(true);
        ArrayList<Object> alone = LongPressDownload.composeItems(options(), new Event(pin("7")));
        assertEquals(1, alone.size());
        assertFalse(alone.get(0) instanceof NativeOption);
    }

    /** A board, nothing at all, a list that already has ours, a switch off or a pause: the list as it came. */
    @Test public void anythingElseKeepsTheNewerListAsItCame() {
        for (Object event : new Object[]{new Event(new Board()), new Event(null), null}) {
            ArrayList<Object> pinterest = options();
            assertSame(pinterest, LongPressDownload.composeItems(pinterest, event));
        }
        ArrayList<Object> already = LongPressDownload.composeItems(options(), new Event(pin("7")));
        assertSame(already, LongPressDownload.composeItems(already, new Event(pin("7"))));
        assertNull(LongPressDownload.composeItems(null, new Event(pin("7"))));

        Runnable[] offs = {
                () -> Settings.LONG_PRESS_DOWNLOAD.save(false),
                () -> Settings.DOWNLOAD_PINS.save(false),
                () -> PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS)),
                () -> PauseForTests.pause(HushPinterestPause.Reason.SWITCH),
        };
        for (Runnable off : offs) {
            off.run();
            ArrayList<Object> pinterest = options();
            assertSame(pinterest, LongPressDownload.composeItems(pinterest, new Event(pin("7"))));
            reset();
            prepare();
        }
    }

    @Test public void theNewerListGetsViewAfterDownloadAndTappingItOpensThePicture() throws Exception {
        Settings.LONG_PRESS_VIEW.save(true);
        ArrayList<Object> pinterest = options();
        ArrayList<Object> shown = LongPressDownload.composeItems(pinterest, new Event(pin("7")));
        assertEquals(5, shown.size());
        assertEquals(pinterest, shown.subList(0, 3));
        assertEquals("download", ((ComposeOption) shown.get(3)).getAnalyticsName());
        ComposeOption view = (ComposeOption) shown.get(4);
        assertSame(NativeMenu.VIEW_ICON, view.iconAndLabel());
        assertEquals("view", view.getAnalyticsName());
        assertEquals(android.R.string.ok, NativeMenu.builtWith);
        assertNotEquals(view, shown.get(3));

        assertTrue(LongPressDownload.composeClick(view, pin("7")));
        assertTrue(ShadowDialog.getLatestDialog() instanceof PinViewer.Screen);
        settle();
        assertEquals(0, Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
    }

    /** With Download off, or Download pins off altogether, the newer list gets View alone. */
    @Test public void theNewerListGetsViewWithDownloadOff() {
        Settings.LONG_PRESS_VIEW.save(true);
        Settings.DOWNLOAD_PINS.save(false);
        ArrayList<Object> pinterest = options();
        ArrayList<Object> shown = LongPressDownload.composeItems(pinterest, new Event(pin("7")));
        assertEquals(4, shown.size());
        assertEquals(pinterest, shown.subList(0, 3));
        assertEquals("view", ((ComposeOption) shown.get(3)).getAnalyticsName());

        ArrayList<Object> clip = options();
        assertEquals("a video gets no View", 3, LongPressDownload.composeItems(clip, new Event(video("9"))).size());
        NativeMenu.label = 0;
        ArrayList<Object> unlabeled = options();
        assertSame(unlabeled, LongPressDownload.composeItems(unlabeled, new Event(pin("7"))));
    }

    /** Another pin, no pin or View switched off in between: the tap is ours and nothing opens. */
    @Test public void aStaleViewTapInTheNewerListOpensNothing() throws Exception {
        Settings.LONG_PRESS_VIEW.save(true);
        Object otherPin = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(4);
        assertTrue(LongPressDownload.composeClick(otherPin, pin("8")));
        Object noPin = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(4);
        assertTrue(LongPressDownload.composeClick(noPin, null));
        Object off = LongPressDownload.composeItems(options(), new Event(pin("7"))).get(4);
        Settings.LONG_PRESS_VIEW.save(false);
        assertTrue(LongPressDownload.composeClick(off, pin("7")));
        settle();
        assertTrue(ShadowDialog.getShownDialogs().isEmpty());
    }

    /**
     * With Keep the long-press menu open on (#48), the lift that opened the menu on no button leaves it
     * open, focused so Back reaches it. A tap on a button then clicks it once, though Pinterest hands
     * the menu each press twice, and closes the menu at once, the way a release on it does.
     */
    @Test public void aLiftOnNoButtonLeavesTheMenuOpenAndATapOnAButtonClicksIt() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        List<Object> clicked = clicks(menu);
        openAndLift(menu);
        assertTrue(menu.isShown());
        assertTrue(menu.closes.isEmpty());
        assertTrue("Back reaches the menu", menu.isFocused());

        tap(menu, 160, 50, 160, 50);
        assertEquals(List.of(menu.items.get(2)), clicked);
        assertEquals("closed at once, as after a release on it", List.of(false), menu.closes);
        assertFalse(menu.isFocused());
        assertFalse(menu.isFocusableInTouchMode());
    }

    /**
     * A press anywhere but a button goes to Pinterest, which closes the menu on it. That press's lift
     * is a later one, so it doesn't keep the menu again while the close animates.
     */
    @Test public void aPressOffTheButtonsClosesAKeptMenuTheWayPinterestDoes() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        List<Object> clicked = clicks(menu);
        openAndLift(menu);
        tap(menu, 150, 300, 150, 300);
        assertTrue(clicked.isEmpty());
        assertEquals("Pinterest's own animated close, once", List.of(true), menu.closes);
        assertTrue("still closing", menu.isShown());
        assertFalse(menu.isFocused());
    }

    @Test public void aReleaseOnAButtonStaysPinterests() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        List<Object> clicked = clicks(menu);
        menu.choice = menu.items.get(1);
        openAndLift(menu);
        assertEquals(List.of(menu.items.get(1)), clicked);
        assertEquals(List.of(false), menu.closes);
        assertFalse(menu.isFocused());
    }

    @Test public void slidingOffAPressedButtonClicksNothingAndKeepsTheMenu() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        List<Object> clicked = clicks(menu);
        openAndLift(menu);
        tap(menu, 50, 50, 150, 300);
        assertTrue(clicked.isEmpty());
        assertTrue(menu.closes.isEmpty());
        assertTrue(menu.isFocused());

        tap(menu, 270, 50, 270, 50);
        assertEquals(List.of(menu.items.get(3)), clicked);
        assertEquals(List.of(false), menu.closes);
    }

    @Test public void backClosesAKeptMenuAndIsPinterestsAgainAfter() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        openAndLift(menu);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue(activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)));
        assertTrue(activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK)));
        assertEquals(List.of(true), menu.closes);
        assertFalse(menu.isFocused());
        assertFalse(activity.isFinishing());

        activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
        activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK));
        assertEquals(List.of(true), menu.closes);
        assertTrue("with the menu let go, Back goes back", activity.isFinishing());
    }

    /**
     * An app that takes back callbacks gets no Back key, so from Android 13 on a kept menu has a
     * callback too: registered while it's held, gone once it closes, whichever way that was.
     */
    @Config(sdk = {33, 36})
    @Test public void aKeptMenuHasABackCallbackUntilItCloses() {
        Settings.LONG_PRESS_DOWNLOAD.save(false);
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        BackHost host = new BackHost(activity);
        ((ViewGroup) menu.getParent()).removeView(menu);
        host.addView(menu);
        activity.setContentView(host);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        openAndLift(menu);
        assertEquals(1, host.dispatcher.callbacks.size());
        host.dispatcher.callbacks.get(0).onBackInvoked();
        assertEquals("Pinterest's own animated close", List.of(true), menu.closes);
        assertTrue(host.dispatcher.callbacks.isEmpty());
        assertFalse(menu.isFocused());

        openAndLift(menu);
        assertEquals(1, host.dispatcher.callbacks.size());
        tap(menu, 160, 50, 160, 50);
        assertTrue(host.dispatcher.callbacks.isEmpty());
    }

    /** The menu's parent in a window that takes back callbacks, with the ones registered now. */
    static final class BackHost extends FrameLayout {
        final BackCalls dispatcher = new BackCalls();

        BackHost(Context context) { super(context); }

        @Override public OnBackInvokedDispatcher findOnBackInvokedDispatcherForChild(View child, View requester) {
            return dispatcher;
        }
    }

    static final class BackCalls implements OnBackInvokedDispatcher {
        final List<OnBackInvokedCallback> callbacks = new ArrayList<>();

        @Override public void registerOnBackInvokedCallback(int priority, OnBackInvokedCallback callback) {
            assertEquals(PRIORITY_OVERLAY, priority);
            callbacks.add(callback);
        }

        @Override public void unregisterOnBackInvokedCallback(OnBackInvokedCallback callback) {
            assertTrue(callbacks.remove(callback));
        }
    }

    /** Off, paused or in a build without its hook, the lift on no button closes the menu as Pinterest does. */
    @Test public void offPausedOrWithoutItsHookALiftOnNoButtonClosesTheMenu() {
        Runnable[] ways = {
                () -> {},
                () -> {
                    Settings.LONG_PRESS_STAYS.save(true);
                    PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
                },
                () -> {
                    Settings.LONG_PRESS_STAYS.save(true);
                    PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PIN_DOWNLOADS, PatchFamily.Capability.LONG_PRESS_MENU));
                },
        };
        for (Runnable way : ways) {
            Settings.LONG_PRESS_DOWNLOAD.save(false);
            way.run();
            Menu menu = placedMenu();
            openAndLift(menu);
            assertEquals(List.of(true), menu.closes);
            assertFalse(menu.isFocused());
            reset();
            prepare();
        }
    }

    /** Download in a kept menu saves the pin: the tap clicks it while the menu still names the pin. */
    @Test public void tappingDownloadInAKeptMenuSavesThePin() throws Exception {
        Settings.LONG_PRESS_STAYS.save(true);
        Menu menu = placedMenu();
        openAndLift(menu);
        View download = (View) menu.items.get(4);
        assertEquals(LongPressDownload.ITEM_TAG, download.getTag());
        place(download, 0, 150);
        tap(menu, 50, 200, 50, 200);
        assertEquals(List.of(false), menu.closes);
        settle();
        assertEquals(1, Shadows.shadowOf((DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE)).getRequestCount());
    }

    /** A menu on screen with Save, Send and Search image side by side along its top, 100 pixels square each. */
    private Menu placedMenu() {
        Menu menu = new Menu(activity);
        activity.setContentView(menu);
        List<Object> buttons = new ArrayList<>();
        for (int i = 0; i < 3; i++) buttons.add(place(new Button(activity, LongPressDownload.SAVE + i), i * 110, 0));
        menu.layout(buttons);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return menu;
    }

    private static View place(View button, int left, int top) {
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(100, 100);
        at.leftMargin = left;
        at.topMargin = top;
        button.setLayoutParams(at);
        return button;
    }

    private static List<Object> clicks(Menu menu) {
        List<Object> clicked = new ArrayList<>();
        for (Object item : menu.items.subList(1, menu.items.size())) ((View) item).setOnClickListener(clicked::add);
        return clicked;
    }

    /** A pin held until the menu opens for it, then lifted where no button is. */
    private void openAndLift(Menu menu) {
        long down = SystemClock.uptimeMillis();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));
        menu.show(new Event(pin("7")));
        menu.touch(MotionEvent.obtain(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, 150, 300, 0));
    }

    /** A later press at one point and lift at another. Pinterest hands the menu the press twice, from its intercept and its listener. */
    private void tap(Menu menu, float x, float y, float liftX, float liftY) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100));
        long down = SystemClock.uptimeMillis();
        MotionEvent press = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0);
        menu.touch(press);
        menu.touch(press);
        menu.touch(MotionEvent.obtain(down, down + 10, MotionEvent.ACTION_MOVE, liftX, liftY, 0));
        menu.touch(MotionEvent.obtain(down, down + 20, MotionEvent.ACTION_UP, liftX, liftY, 0));
    }

    /** Pinterest's own options in the newer list, in the order its builder adds them. */
    private static ArrayList<Object> options() {
        return new ArrayList<>(List.of(NativeOption.SAVE, NativeOption.SEND, NativeOption.SEARCH));
    }

    /** The newer menu's two-method option interface. */
    interface ComposeOption {
        Object iconAndLabel();
        String getAnalyticsName();
    }

    /** The enum of Pinterest's options that interface comes with. */
    enum NativeOption implements ComposeOption {
        SAVE, SEND, SEARCH;
        @Override public Object iconAndLabel() { return this; }
        @Override public String getAnalyticsName() { return name(); }
    }

    private static void assertUntouched(Menu menu, List<Object> before) {
        assertEquals(before, menu.items);
        assertEquals(before.size(), menu.getChildCount());
        assertEquals(1, menu.layouts);
        assertTrue(NativeMenu.reattached.isEmpty());
    }

    /**
     * A menu on screen, so its buttons attach and detach the way the real ones do. Its buttons are
     * Save, Send and Search image in that order, the way Pinterest lays out a pin's, then others.
     */
    private Menu menu(int buttons) {
        Menu menu = new Menu(activity);
        activity.setContentView(menu);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        List<Object> pinterest = new ArrayList<>();
        for (int i = 0; i < buttons; i++) pinterest.add(new Button(activity, i < 3 ? LongPressDownload.SAVE + i : LongPressDownload.OTHER));
        menu.layout(pinterest);
        return menu;
    }

    /**
     * One of Pinterest's buttons, with the kind its builder's id makes it: leaving the window marks
     * its springs detached, and nothing clears it.
     */
    static final class Button extends View {
        final int kind;
        boolean springsDetached;

        Button(Context context) { this(context, LongPressDownload.OTHER); }

        Button(Context context, int kind) {
            super(context);
            this.kind = kind;
        }

        @Override protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            springsDetached = true;
        }
    }

    private static Object pin(String id) {
        return Map.of("id", id, "title", "Picture " + id, "images",
                Map.of("orig", Map.of("url", "https://i.pinimg.com/originals/" + id + ".jpg")));
    }

    private static Object video(String id) {
        return Map.of("id", id, "title", "Clip " + id, "videos", Map.of("video_list", Map.of("V_720P",
                Map.of("url", "https://v.pinimg.com/videos/720p/" + id + ".mp4", "width", 720, "height", 1280))));
    }

    private void settle() throws Exception {
        for (int i = 0; i < 5; i++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    /** {@link #settle} for the reset, so a viewer a test left loading lets go before the next one. */
    private void drain() {
        try {
            settle();
        } catch (Exception failure) {
            throw new AssertionError(failure);
        }
    }

    /** What the long-press carries: a pin, a board, or nothing Pinterest could name. */
    static final class Event {
        final Object model;
        Event(Object model) { this.model = model; }
    }

    static final class Board {}

    /**
     * Pinterest's menu: lays out an origin marker and the buttons, and keeps the shown model's id.
     * Its touch handling and close work the way the real one's do: a press closes an open menu, and a
     * release clicks the button its own pick chose, if any, then closes. An animated close keeps the
     * menu showing until the animation ends, and a second close meanwhile does nothing.
     */
    static final class Menu extends FrameLayout {
        final ArrayList<Object> items = new ArrayList<>();
        String shown;
        int layouts;
        boolean open, closing;
        /** The button the menu's own pick answers for any release. */
        Object choice;
        /** Each close that went through, true for an animated one. */
        final List<Boolean> closes = new ArrayList<>();

        Menu(Context context) { super(context); }

        @Override public boolean isShown() { return super.isShown() && open; }

        /** The menu's touch listener: the hook first, then Pinterest's own handling. */
        boolean touch(MotionEvent event) {
            if (LongPressDownload.menuTouch(this, event) != 0) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (open) close(true);
                    return false;
                case MotionEvent.ACTION_UP:
                    if (!open) return false;
                    if (choice != null) ((View) choice).performClick();
                    close(choice == null);
                    return true;
                default:
                    return false;
            }
        }

        void close(boolean animated) {
            if (closing) return;
            closes.add(animated);
            shown = null;
            if (animated) closing = true;
            else open = false;
        }

        void layout(List<Object> buttons) {
            for (Object item : items) removeView((View) item);
            items.clear();
            View origin = new View(getContext());
            addView(origin);
            items.add(origin);
            for (Object button : buttons) {
                addView((View) button);
                items.add(button);
            }
            layouts++;
        }

        /** The show call: the hook at its head, then Pinterest names the model it's showing. */
        void show(Event event) {
            LongPressDownload.show(this, event);
            if (event.model instanceof Map) shown = (String) ((Map<?, ?>) event.model).get("id");
            open = true;
            closing = false;
        }
    }

    @Implements(value = LongPressDownload.class, isInAndroidSdk = false)
    public static final class NativeMenu {
        @Implementation protected static Object eventPin(Object event) {
            Object model = event == null ? null : ((Event) event).model;
            return model instanceof Map ? model : null;
        }
        @Implementation protected static String menuModel(Object menu) { return ((Menu) menu).shown; }
        @Implementation protected static String modelId(Object model) { return (String) ((Map<?, ?>) model).get("id"); }
        @Implementation protected static ArrayList<Object> menuItems(Object menu) { return ((Menu) menu).items; }
        @Implementation protected static void layoutItems(Object menu, List<Object> buttons) { ((Menu) menu).layout(buttons); }
        static final List<Object> reattached = new ArrayList<>();
        @Implementation protected static void springsReattached(Object button) {
            ((Button) button).springsDetached = false;
            reattached.add(button);
        }
        @Implementation protected static View downloadItem(Context context) { return new View(context); }
        @Implementation protected static int buttonKind(Object button) {
            return button instanceof Button ? ((Button) button).kind : LongPressDownload.OTHER;
        }
        static final Object ICON = new Object();
        @Implementation protected static Class<?> composeOptionType() { return ComposeOption.class; }
        @Implementation protected static Object composeIconAndLabel() { return ICON; }
        @Implementation protected static int composeKind(Object option) {
            return option instanceof NativeOption ? LongPressDownload.SAVE + ((NativeOption) option).ordinal() : LongPressDownload.OTHER;
        }
        /** The app's View string resource, or 0 for a build without one. */
        static int label;
        /** The label the last View button or option was built with. */
        static int builtWith;
        static final Object VIEW_ICON = new Object();
        @Implementation protected static int viewLabel(Context context) { return label; }
        @Implementation protected static View viewItem(Context context, int label) {
            builtWith = label;
            return new View(context);
        }
        @Implementation protected static Object composeViewIconAndLabel(int label) {
            builtWith = label;
            return VIEW_ICON;
        }
        /** The app's Copy string resource, or 0 for a build without one. */
        static int copyLabel;
        static final Object COPY_ICON = new Object();
        @Implementation protected static int copyLabel(Context context) { return copyLabel; }
        @Implementation protected static View copyItem(Context context, int label) {
            builtWith = label;
            return new View(context);
        }
        @Implementation protected static Object composeCopyIconAndLabel(int label) {
            builtWith = label;
            return COPY_ICON;
        }
        /** The app's "Delete" string resource, or 0 for a build with neither label. */
        static int deleteLabel;
        /** The pins the signed-in account pinned, by identity, and what the check does when it can't tell. */
        static final Set<Object> mine = Collections.newSetFromMap(new IdentityHashMap<>());
        static boolean ownCheckFails;
        /** The pins Pinterest's alert was opened for, in order, and the context of the last one. */
        static final List<Object> asked = new ArrayList<>();
        static Context askedOn;
        static final Object DELETE_ICON = new Object();
        @Implementation protected static int deleteLabel(Context context, boolean saved) {
            return deleteLabel == 0 ? 0 : saved ? UNSAVE : deleteLabel;
        }
        @Implementation protected static View deleteItem(Context context, int label) {
            builtWith = label;
            return new View(context);
        }
        @Implementation protected static Object composeDeleteIconAndLabel(int label) {
            builtWith = label;
            return DELETE_ICON;
        }
        @Implementation protected static boolean ownPin(Object pin) {
            if (ownCheckFails) throw new IllegalStateException("no signed-in account");
            return mine.contains(pin);
        }
        @Implementation protected static void confirmDelete(Context context, Object pin) {
            asked.add(pin);
            askedOn = context;
        }
        @Implementation protected static Object menuChoice(Object menu, int x, int y) { return ((Menu) menu).choice; }
        @Implementation protected static void closeMenu(Object menu, boolean animated) { ((Menu) menu).close(animated); }
    }
}
