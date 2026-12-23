/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

/**
 * Hide profile picture: the profile menu row that fills the list, that a hidden person's picture
 * reads as Telegram's empty photo on the account it was picked on and nowhere else, and that
 * everything answers Telegram's own values while the switch is off or HushTelegram is paused.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {HiddenPhotosTest.NativeMenu.class, HiddenPhotosTest.Natives.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class HiddenPhotosTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    static final long ME = 10L;
    static final long OTHER_ME = 20L;
    static final long ANN = 100L;
    static final long BEN = 200L;

    static final class User {
        final long id;
        final Object photo;
        User(long id, Object photo) { this.id = id; this.photo = photo; }
    }

    static final class Full {
        final long id;
        final Object photo;
        Full(long id, Object photo) { this.id = id; this.photo = photo; }
    }

    @Implements(value = LocalIds.class, isInAndroidSdk = false)
    public static class NativeMenu {
        static int dismisses;
        @Implementation protected static View nativeAddRow(Object menu, String text) {
            TextView row = new TextView(((View) menu).getContext());
            row.setText(text);
            ((FrameLayout) menu).addView(row);
            return row;
        }
        @Implementation protected static void nativeDismiss(Object menu) { dismisses++; }
    }

    /** The stubs the patch writes. Slot 1 is never signed in, as on a phone with a removed account. */
    @Implements(value = HiddenPhotos.class, isInAndroidSdk = false)
    public static class Natives {
        static int selected;
        static final Map<Integer, Long> owners = new HashMap<>();
        static final Map<String, Object> users = new HashMap<>();
        static final List<Integer> controllers = new ArrayList<>();
        static final Object EMPTY = "empty photo";

        @Implementation protected static Object nativePhoto(Object user) { return ((User) user).photo; }
        @Implementation protected static long nativeUserId(Object user) { return ((User) user).id; }
        @Implementation protected static Object nativeFullPhoto(Object full) { return ((Full) full).photo; }
        @Implementation protected static long nativeFullId(Object full) { return ((Full) full).id; }
        @Implementation protected static Object nativeEmptyPhoto() { return EMPTY; }
        @Implementation protected static int nativeSelected() { return selected; }
        @Implementation protected static long nativeOwner(int account) {
            Long owner = owners.get(account);
            return owner == null ? 0 : owner;
        }
        @Implementation protected static Object nativeUser(int account, long id) {
            controllers.add(account);
            return users.get(account + ":" + id);
        }
        @Implementation protected static Object nativeDialogPhotos(int account, long dialog) { return null; }
    }

    static final class Screens implements HiddenPhotos.Telegram {
        int redraws;
        final List<String> pagers = new ArrayList<>();
        @Override public int slots() { return 3; }
        @Override public void redraw(List<Accounts.Entry> accounts) { redraws++; }
        @Override public void refreshPager(int account, long person) { pagers.add(account + ":" + person); }
    }

    private final HiddenPhotos.Telegram stockTelegram = HiddenPhotos.telegram;
    private final LongPredicate stockMine = HiddenPhotos.mine;
    private final Screens screens = new Screens();
    private ActivityController<Activity> controller;
    private FrameLayout menu;
    private final User ann = new User(ANN, "ann's photo");
    private final User ben = new User(BEN, "ben's photo");

    @Before public void setUp() throws Exception {
        restore();
        HiddenPhotos.telegram = screens;
        HiddenPhotos.mine = id -> id == ME || id == OTHER_ME;
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDDEN_PHOTOS);
        Settings.HIDE_PROFILE_PICTURES.save(true);
        Natives.owners.put(0, ME);
        Natives.owners.put(2, OTHER_ME);
        Natives.users.put("0:" + ANN, ann);
        Natives.users.put("0:" + BEN, ben);
        controller = Robolectric.buildActivity(Activity.class).setup();
        menu = new FrameLayout(controller.get());
        controller.get().setContentView(menu);
        settle();
    }

    @After public void restore() throws Exception {
        PauseForTests.resume();
        SettingsLockForTests.forget();
        PatchFamilyForTests.resetCapabilities();
        Settings.HIDE_PROFILE_PICTURES.resetToDefault();
        Settings.HIDDEN_PROFILE_PICTURES.resetToDefault();
        settle();
        HiddenPhotos.telegram = stockTelegram;
        HiddenPhotos.mine = stockMine;
        NativeMenu.dismisses = 0;
        Natives.selected = 0;
        Natives.owners.clear();
        Natives.users.clear();
        Natives.controllers.clear();
        ShadowToast.reset();
        if (controller != null) controller.pause().stop().destroy();
        controller = null;
    }

    private static void settle() { shadowOf(Looper.getMainLooper()).idle(); }

    @Test public void aHiddenPersonsPictureReadsAsTelegramsEmptyPhoto() {
        assertTrue(HiddenPhotos.set(ME, ANN, true));

        assertSame(Natives.EMPTY, HiddenPhotos.photo(ann));
        assertSame("nobody else's picture is touched", ben.photo, HiddenPhotos.photo(ben));
        assertEquals("the object itself keeps its photo", "ann's photo", ann.photo);
        assertNull("someone without a picture stays without one", HiddenPhotos.photo(new User(ANN, null)));

        assertTrue(HiddenPhotos.set(ME, ANN, false));
        assertSame(ann.photo, HiddenPhotos.photo(ann));
    }

    @Test public void theProfilesOwnPagesAndMovingPictureGoToo() {
        assertTrue(HiddenPhotos.set(ME, ANN, true));
        Full annFull = new Full(ANN, "moving picture");
        Full benFull = new Full(BEN, "moving picture");

        assertNull(HiddenPhotos.fullPhoto(annFull));
        assertEquals("moving picture", HiddenPhotos.fullPhoto(benFull));
        assertNull(HiddenPhotos.pagerFull(annFull));
        assertSame(benFull, HiddenPhotos.pagerFull(benFull));
        assertNull(HiddenPhotos.pagerFull(null));

        List<Object> pages = new ArrayList<>(Arrays.asList("one", "two"));
        HiddenPhotos.pager(pages, BEN);
        HiddenPhotos.pager(pages, -ANN);
        assertEquals("another person's or a group's pages stay", 2, pages.size());
        HiddenPhotos.pager(pages, ANN);
        assertTrue(pages.isEmpty());
    }

    /** A notification or widget draws an account that isn't showing: the object's own account decides. */
    @Test public void onlyTheAccountItWasPickedOnHidesIt() {
        User annForOther = new User(ANN, "ann's photo");
        Natives.users.put("2:" + ANN, annForOther);
        assertTrue(HiddenPhotos.set(ME, ANN, true));

        assertSame(Natives.EMPTY, HiddenPhotos.photo(ann));
        assertSame(annForOther.photo, HiddenPhotos.photo(annForOther));
        assertFalse("an unused slot's controller is never made", Natives.controllers.contains(1));

        Natives.selected = 2;
        assertSame("the account showing doesn't change whose object it is", Natives.EMPTY, HiddenPhotos.photo(ann));
        assertSame(annForOther.photo, HiddenPhotos.photo(annForOther));
        assertSame("one no account holds goes by the account showing", "x", HiddenPhotos.photo(new User(ANN, "x")));
        Natives.selected = 0;
        assertSame(Natives.EMPTY, HiddenPhotos.photo(new User(ANN, "x")));
    }

    @Test public void offOrPausedEverythingIsTelegramsOwn() {
        assertTrue(HiddenPhotos.set(ME, ANN, true));
        Full full = new Full(ANN, "moving picture");
        List<Object> pages = new ArrayList<>(Arrays.asList("one", "two"));

        for (boolean pause : new boolean[]{false, true}) {
            if (pause) {
                Settings.HIDE_PROFILE_PICTURES.save(true);
                PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
            } else {
                Settings.HIDE_PROFILE_PICTURES.save(false);
            }
            assertSame(ann.photo, HiddenPhotos.photo(ann));
            assertSame(full.photo, HiddenPhotos.fullPhoto(full));
            assertSame(full, HiddenPhotos.pagerFull(full));
            HiddenPhotos.pager(pages, ANN);
            assertEquals(2, pages.size());
            HiddenPhotos.addToProfile(menu, ANN, 0);
            assertEquals(0, menu.getChildCount());
        }
        PauseForTests.resume();
        assertSame("the list was kept", Natives.EMPTY, HiddenPhotos.photo(ann));
    }

    @Test public void theProfileRowHidesAndShowsItAgain() {
        HiddenPhotos.addToProfile(menu, ANN, 0);
        TextView row = (TextView) menu.getChildAt(0);
        assertEquals("Hide profile picture", row.getText().toString());
        settle();
        int before = screens.redraws;

        row.performClick();
        settle();
        assertEquals("Profile picture hidden", ShadowToast.getTextOfLatestToast());
        assertEquals(ME + ":" + ANN, Settings.HIDDEN_PROFILE_PICTURES.get());
        assertEquals(1, NativeMenu.dismisses);
        assertEquals("an open profile's pages load again", Arrays.asList("0:" + ANN), screens.pagers);
        assertTrue("the pictures on screen are drawn again", screens.redraws > before);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("Show profile picture", row.getText().toString());

        row.performClick();
        settle();
        assertEquals("Profile picture is back", ShadowToast.getTextOfLatestToast());
        assertEquals("", Settings.HIDDEN_PROFILE_PICTURES.get());

        Settings.HIDE_PROFILE_PICTURES.save(false);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.GONE, row.getVisibility());
    }

    @Test public void yourOwnProfileAGroupsAndABuildWithoutItGetNoRow() throws Exception {
        HiddenPhotos.addToProfile(menu, ME, 0);
        HiddenPhotos.addToProfile(menu, OTHER_ME, 0);
        HiddenPhotos.addToProfile(menu, 0, 300L);
        PatchFamilyForTests.resetCapabilities();
        HiddenPhotos.addToProfile(menu, ANN, 0);
        assertEquals(0, menu.getChildCount());
    }

    @Test public void lockedSettingsKeepTheListAsItIs() throws Exception {
        HiddenPhotos.addToProfile(menu, ANN, 0);
        View row = menu.getChildAt(0);
        assertTrue(SettingsLockForTests.lock());

        row.performClick();
        settle();

        assertEquals("", Settings.HIDDEN_PROFILE_PICTURES.get());
        assertSame(ann.photo, HiddenPhotos.photo(ann));
        assertTrue(screens.pagers.isEmpty());

        SettingsLockForTests.forget();
        row.performClick();
        assertEquals(ME + ":" + ANN, Settings.HIDDEN_PROFILE_PICTURES.get());
    }

    @Test public void theListKeepsItsShapeAndItsLimit() {
        assertTrue(HiddenPhotos.allowed(""));
        assertTrue(HiddenPhotos.allowed("10:100,20:100,10:200"));
        assertEquals("someone hidden on two accounts is one person", 2, HiddenPhotos.count("10:100,20:100,10:200"));
        for (String bad : new String[]{"100", "10:", ":100", "-10:100", "10:-100", "10:100,", "10:100,10:100", "010:100", "10:1:2",
                "10:99999999999999999999", "0:100", " 10:100"}) {
            assertFalse(bad, HiddenPhotos.allowed(bad));
            assertEquals(bad, 0, HiddenPhotos.count(bad));
        }
        assertFalse(HiddenPhotos.allowed(null));

        for (long person = 1000; person < 1000 + HiddenPhotos.LIMIT + 1; person++) assertTrue(HiddenPhotos.set(ME, person, true));
        assertEquals(HiddenPhotos.LIMIT, HiddenPhotos.count(Settings.HIDDEN_PROFILE_PICTURES.get()));
        assertTrue(HiddenPhotos.allowed(Settings.HIDDEN_PROFILE_PICTURES.get()));
        assertFalse("the earliest added went", HiddenPhotos.hidden(0, 1000L));
        assertTrue(HiddenPhotos.hidden(0, 1000L + HiddenPhotos.LIMIT));

        assertFalse("not without an account or a person", HiddenPhotos.set(0, ANN, true));
        assertFalse(HiddenPhotos.set(ME, 0, true));
        Settings.HIDDEN_PROFILE_PICTURES.save("damaged");
        assertFalse(HiddenPhotos.hidden(0, ANN));
        assertTrue("a damaged list starts over", HiddenPhotos.set(ME, ANN, true));
        assertEquals(ME + ":" + ANN, Settings.HIDDEN_PROFILE_PICTURES.get());
    }
}
