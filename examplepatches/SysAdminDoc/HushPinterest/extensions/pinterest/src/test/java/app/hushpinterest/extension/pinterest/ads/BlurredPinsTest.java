/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Blur instead of removing, against stand-in pins and plain Views as grid cells: which pin a cell
 * shows and the cell's own drawing come from the test host, as the patch's stubs give them in the app.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class BlurredPinsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    static final class Pin {
        @Json("id") String id;
        @Json("grid_title") String gridTitle = "";
        @Json("ai_disclosures") List<Integer> aiDisclosures;
        @Json("is_video") Boolean isVideo;
        @Json("pinner") User pinner;

        Pin(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    static final class User {
        @Json("id") String id;
        @Json("username") String username;

        User(String id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    /** A module like Pinterest's dynamic story, with its pins in a list of their own. */
    static final class Module {
        @Json("id") String id = "ideas";
        @Json("story_type") String storyType = "ideas_for_you";
        List<Object> objects;

        Module(Object... objects) {
            this.objects = new ArrayList<>(Arrays.asList(objects));
        }

        @Override public String toString() {
            return id + objects;
        }
    }

    /** What each cell shows, and how often a cell's own drawing ran. */
    private final Map<Object, Object> shows = new IdentityHashMap<>();
    private int pinterestDraws;

    private final Pin labeled = labeled("labeled");
    private final Pin plain = new Pin("plain");
    private final Pin says = new Pin("says");
    private final Pin cake = new Pin("cake");
    private final User blocked = new User("77", "someone_blocked");
    private final Pin theirs = new Pin("theirs");

    private static Pin labeled(String id) {
        Pin pin = new Pin(id);
        pin.aiDisclosures = Collections.singletonList(1);
        return pin;
    }

    @Before
    public void installed() {
        says.gridTitle = "My AI art";
        cake.gridTitle = "Wedding Cake Ideas";
        theirs.pinner = blocked;
        BlurredPins.clearForTests();
        BlockedPeople.clearForTests();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_AI_PINS, PatchFamily.Capability.BLUR_AI_PINS,
                PatchFamily.Capability.FEED_MUTED_WORDS, PatchFamily.Capability.FEED_BLOCKED_PEOPLE,
                PatchFamily.Capability.BLUR_FILTERED_PINS, PatchFamily.Capability.FEED_VIDEO_PINS));
        BlurredPins.hostForTests = new BlurredPins.Host() {
            @Override public Object pinOf(Object cell) {
                return shows.get(cell);
            }

            @Override public void drawCell(Object cell, Canvas canvas) {
                pinterestDraws++;
                canvas.drawColor(0xFFFF0000);
            }
        };
    }

    @After
    public void restore() {
        BlurredPins.clearForTests();
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_AI_PINS.resetToDefault();
        Settings.HIDE_AI_SELF_DESCRIBED.resetToDefault();
        Settings.BLUR_AI_PINS.resetToDefault();
        Settings.MUTED_WORDS.resetToDefault();
        Settings.HIDE_BLOCKED_PEOPLE.resetToDefault();
        Settings.BLUR_MUTED_PINS.resetToDefault();
        Settings.BLUR_BLOCKED_PINS.resetToDefault();
        Settings.HIDE_VIDEO_PINS.resetToDefault();
        BlockedPeople.clearForTests();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        FeedFilter.clearForTests();
        HookStatus.clear();
    }

    private static List<Object> page(Object... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    private View cell(Object pin) {
        View cell = new View(RuntimeEnvironment.getApplication());
        cell.layout(0, 0, 200, 300);
        shows.put(cell, pin);
        return cell;
    }

    /** Draws [cell] the way its patched onDraw does: the hook first, then Pinterest's own drawing on a no. */
    private int draw(View cell) {
        Bitmap bitmap = Bitmap.createBitmap(200, 300, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        if (!BlurredPins.draw(cell, canvas)) BlurredPins.hostForTests.drawCell(cell, canvas);
        return bitmap.getPixel(100, 4);
    }

    private static boolean touch(View cell, int action, float x, float y) {
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action, x, y, 0);
        try {
            return BlurredPins.touch(cell, event);
        } finally {
            event.recycle();
        }
    }

    private static String line(String family) {
        for (String line : HookStatus.report()) {
            if (line.startsWith(family + ":")) return line;
        }
        return "";
    }

    @Test
    public void itStartsOffSoTheFilterStillRemoves() {
        assertFalse(Settings.BLUR_AI_PINS.get());
        Settings.HIDE_AI_PINS.save(true);
        assertEquals("[plain]", FeedFilter.filter(page(labeled, plain)).toString());
        View cell = cell(labeled);
        assertEquals(0xFFFF0000, draw(cell));
        assertFalse(BlurredPins.click(cell));
        assertFalse(touch(cell, MotionEvent.ACTION_DOWN, 10, 10));
    }

    /** With Blur AI pins on, the labeled pin keeps its place and is counted as blurred, not removed. */
    @Test
    public void blurKeepsTheLabeledPinInItsPlace() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        List<Object> items = page(plain, labeled, new Pin("after"));
        assertSame(items, FeedFilter.filter(items));
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("AI-labeled pin blurred 1"));
        assertFalse(ai, ai.contains("AI-labeled pin removed"));
    }

    /** Its cell draws a cover over a blur instead of the pin; another cell, or the same cell reused for another pin, draws as before. */
    @Test
    public void aBlurredCellDrawsTheCoverAndAReusedCellItsNewPin() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        FeedFilter.filter(page(plain, labeled));
        View cell = cell(labeled);
        assertEquals(BlurredPins.SOLID, draw(cell));
        assertEquals("the pin's own drawing is never shown", 0, pinterestDraws);
        assertEquals(0xFFFF0000, draw(cell(plain)));
        shows.put(cell, plain);
        assertEquals(0xFFFF0000, draw(cell));
        assertFalse(BlurredPins.click(cell));
        shows.put(cell, labeled);
        assertEquals(BlurredPins.SOLID, draw(cell));
    }

    /**
     * A press that starts and ends on a blurred cell shows its pin for the rest of the session without
     * Pinterest seeing the tap, so the pin doesn't open. After that, the cell is Pinterest's again.
     */
    @Test
    public void aTapShowsThePinWithoutOpeningIt() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        FeedFilter.filter(page(labeled));
        View cell = cell(labeled);
        assertTrue(touch(cell, MotionEvent.ACTION_DOWN, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_MOVE, 52, 51));
        assertEquals(BlurredPins.SOLID, draw(cell));
        assertTrue(touch(cell, MotionEvent.ACTION_UP, 52, 51));
        assertEquals(0xFFFF0000, draw(cell));
        assertFalse(touch(cell, MotionEvent.ACTION_DOWN, 50, 50));
        assertFalse(BlurredPins.click(cell));
        assertTrue(line(FamilyNames.HIDE_AI_PINS), line(FamilyNames.HIDE_AI_PINS).contains("blurred pin shown 1"));
        // Shown stays shown when the same pin comes back on a later page, in a new cell.
        FeedFilter.filter(page(labeled));
        assertEquals(0xFFFF0000, draw(cell(labeled)));
    }

    /** A scroll the grid takes over with a cancel, a press ending off the cell, or one started on another cell shows nothing. */
    @Test
    public void onlyATapStartedAndEndedOnTheCellShowsIt() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        Pin other = labeled("other");
        FeedFilter.filter(page(labeled, other));
        View cell = cell(labeled);
        View next = cell(other);
        assertTrue(touch(cell, MotionEvent.ACTION_DOWN, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_CANCEL, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_UP, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_DOWN, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_UP, 50, 400));
        assertTrue(touch(next, MotionEvent.ACTION_DOWN, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_UP, 50, 50));
        assertEquals(BlurredPins.SOLID, draw(cell));
        assertEquals(BlurredPins.SOLID, draw(next));
    }

    /**
     * TalkBack reads a blurred cell as blurred with its reason, offers Show pin as its click and no
     * long press, and its click shows the pin. Once shown, the cell reads as Pinterest made it.
     */
    @Test
    public void talkBackReadsTheReasonAndItsClickShowsThePin() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        FeedFilter.filter(page(labeled));
        View cell = cell(labeled);
        // Only a view in a window fills in TalkBack's node from what it was given, as cells on screen do.
        Robolectric.buildActivity(Activity.class).setup().get().setContentView(cell);
        cell.setContentDescription("Pinterest's own words");
        cell.setLongClickable(true);
        draw(cell);
        AccessibilityNodeInfo info = cell.createAccessibilityNodeInfo();
        assertEquals("Blurred pin, AI-labeled pin", String.valueOf(info.getContentDescription()));
        assertFalse(info.isLongClickable());
        assertFalse(info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK));
        AccessibilityNodeInfo.AccessibilityAction click = null;
        for (AccessibilityNodeInfo.AccessibilityAction action : info.getActionList()) {
            if (action.getId() == AccessibilityNodeInfo.ACTION_CLICK) click = action;
        }
        assertEquals("Show pin", String.valueOf(click == null ? null : click.getLabel()));
        assertFalse(cell.performAccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK, null));
        assertTrue(BlurredPins.click(cell));
        assertEquals("Pinterest's own words", String.valueOf(cell.createAccessibilityNodeInfo().getContentDescription()));
        // A cell reused for another blurred pin reads that one.
        Pin next = labeled("next");
        FeedFilter.filter(page(next));
        shows.put(cell, next);
        assertEquals("Blurred pin, AI-labeled pin", String.valueOf(cell.createAccessibilityNodeInfo().getContentDescription()));
    }

    /** Hide pins that say they're AI blurs on the same switch, under its own reason and count. */
    @Test
    public void aPinThatSaysItsAiBlursOnTheSameSwitch() {
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        Settings.BLUR_AI_PINS.save(true);
        List<Object> items = page(says, plain);
        assertSame(items, FeedFilter.filter(items));
        View cell = cell(says);
        draw(cell);
        assertEquals("Blurred pin, Says it's AI", String.valueOf(cell.createAccessibilityNodeInfo().getContentDescription()));
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("self-described AI pin blurred 1"));
    }

    /** A pin inside a module has no cell of its own to blur, so it still goes; so does one with no ID. */
    @Test
    public void aPinInsideAModuleOrWithoutAnIdStillGoes() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        Pin noId = labeled(null);
        Module module = new Module(labeled("inside"), plain);
        assertEquals("[ideas[plain], labeled]", FeedFilter.filter(page(module, noId, labeled)).toString());
    }

    /** A newer screen's own object around a pin, which it draws itself. */
    static final class ScreenItem {
        final Object pin;

        ScreenItem(Object pin) {
            this.pin = pin;
        }

        @Override public String toString() {
            return "item " + pin;
        }
    }

    /**
     * Visual search draws its pins itself, in no grid cell, so a pin Blur would keep goes there. One a
     * grid list already kept to blur stays in the page made from that list, whose screen draws it in
     * a grid cell, and is counted once.
     */
    @Test
    public void aPinOnANewerScreenGoesUnlessAGridListAlreadyKeptIt() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        assertEquals("[item plain]", FeedFilter.filterPage(page(new ScreenItem(labeled), new ScreenItem(plain))).toString());
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("AI-labeled pin removed 1"));
        assertFalse(ai, ai.contains("blurred"));

        Pin kept = labeled("kept");
        FeedFilter.filter(page(kept));
        List<Object> screen = page(new ScreenItem(kept));
        assertSame(screen, FeedFilter.filterPage(screen));
        ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("AI-labeled pin blurred 1"));
        assertTrue(ai, ai.contains("AI-labeled pin removed 1"));
    }

    /** Every other switch that takes a pin out of a grid takes it off a newer page too. */
    @Test
    public void everySwitchTakesItsPinOffANewerScreen() {
        Pin video = new Pin("video");
        video.isVideo = true;
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        Settings.HIDE_VIDEO_PINS.save(true);
        Settings.MUTED_WORDS.save("cake");
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        assertEquals("[item plain, item labeled]", FeedFilter.filterPage(page(new ScreenItem(says), new ScreenItem(video),
                new ScreenItem(plain), new ScreenItem(cake), new ScreenItem(theirs), new ScreenItem(labeled))).toString());
        String feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("muted word pin removed 1"));
        assertTrue(feed, feed.contains("blocked account pin removed 1"));
    }

    /** Whose page it is gets read off every pin on it, the ones another list already kept included. */
    @Test
    public void aBlockedPersonsPinGoesWhenTheRestOfThePageWasKeptBefore() {
        // On too, so a page of one person's pins still goes through the filter.
        Settings.HIDE_AI_PINS.save(true);
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        plain.pinner = new User("5", "someone_else");
        FeedFilter.filter(page(plain));
        assertEquals("[item plain]", FeedFilter.filterPage(page(new ScreenItem(plain), new ScreenItem(theirs))).toString());
        // A page of nothing but theirs is their own, opened on purpose. The same pin on a mixed page goes.
        List<Object> own = page(new ScreenItem(theirs));
        assertSame(own, FeedFilter.filterPage(own));
        assertEquals("[item plain]", FeedFilter.filterPage(page(new ScreenItem(plain), new ScreenItem(theirs))).toString());
    }

    /** Someone blocked after their pin was kept is gone from the next newer page, and so is a word muted since. */
    @Test
    public void aKeptPinIsJudgedAgainOnceItsPersonIsBlockedOrItsWordIsMuted() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(new User("78", "someone_else"), "78", 1);
        plain.pinner = new User("5", "a_friend");
        FeedFilter.filter(page(theirs, cake, plain));
        List<Object> before = page(new ScreenItem(theirs), new ScreenItem(cake), new ScreenItem(plain));
        assertSame(before, FeedFilter.filterPage(before));
        BlockedPeople.changed(blocked, blocked.id, 1);
        assertEquals("[item cake, item plain]", FeedFilter.filterPage(before).toString());
        Settings.MUTED_WORDS.save("cake");
        assertEquals("[item plain]", FeedFilter.filterPage(before).toString());
    }

    /**
     * One person's own page leaves out who its pins are from, and a list from anywhere else can load
     * between it and the newer page made from it. What it kept to blur stays either way, but only on
     * their own page.
     */
    @Test
    public void aPinBlurredOnItsPersonsPageStaysThereWhateverElseLoads() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        labeled.pinner = blocked;
        plain.pinner = new User("5", "a_friend");
        FeedFilter.filter(page(labeled, theirs));
        FeedFilter.filter(page(plain, new Pin("other")));
        List<Object> own = page(new ScreenItem(labeled), new ScreenItem(theirs));
        assertSame(own, FeedFilter.filterPage(own));
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("AI-labeled pin blurred 1"));
        assertFalse(ai, ai.contains("AI-labeled pin removed"));
        assertEquals("[item plain]", FeedFilter.filterPage(page(new ScreenItem(plain), new ScreenItem(labeled),
                new ScreenItem(theirs))).toString());
    }

    /** What's left of a mixed list can be one person's pins. The ones it kept to blur stay in the page made from it. */
    @Test
    public void aMixedListLeftWithOnePersonsPinsKeepsTheirBlurredOnes() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        Settings.HIDE_VIDEO_PINS.save(true);
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        labeled.pinner = blocked;
        Pin video = new Pin("video");
        video.isVideo = true;
        video.pinner = new User("5", "a_friend");
        assertEquals("[labeled, theirs]", FeedFilter.filter(page(video, labeled, theirs)).toString());
        List<Object> left = page(new ScreenItem(labeled), new ScreenItem(theirs));
        assertSame(left, FeedFilter.filterPage(left));
    }

    /** A row from a person's own page says nothing about whose it is once it's the only thing on a page. It's still theirs. */
    @Test
    public void aRowFromAPersonsPageStaysWholeOnAPageOfItsOwn() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        Pin more = new Pin("more");
        more.pinner = blocked;
        Module row = new Module(more);
        FeedFilter.filter(page(theirs, row));
        List<Object> alone = page(new ScreenItem(row));
        assertSame(alone, FeedFilter.filterPage(alone));
        assertEquals("[more]", row.objects.toString());
        // Beside someone else's pin it's judged like anything else there.
        plain.pinner = new User("5", "a_friend");
        assertEquals("[item plain]", FeedFilter.filterPage(page(new ScreenItem(plain), new ScreenItem(row))).toString());
    }

    /** A list that was still loading when someone was blocked doesn't make a newer list's blurred pins forgotten. */
    @Test
    public void aListThatBeganBeforeABlockForgetsNothingFromALaterOne() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(new User("78", "someone_else"), "78", 1);
        plain.pinner = new User("5", "a_friend");
        boolean[] blockedSince = {false};
        List<Object> slow = new ArrayList<Object>(page(cake, plain)) {
            @Override public Object get(int index) {
                if (!blockedSince[0]) {
                    blockedSince[0] = true;
                    BlockedPeople.changed(blocked, blocked.id, 1);
                    FeedFilter.filter(page(theirs, plain));
                }
                return super.get(index);
            }
        };
        assertSame(slow, FeedFilter.filter(slow));
        assertTrue(blockedSince[0]);
        List<Object> items = page(new ScreenItem(theirs), new ScreenItem(plain));
        assertSame(items, FeedFilter.filterPage(items));
    }

    /** The same with a switch turned off and on again while the slow list loads. */
    @Test
    public void aListThatBeganWhileASwitchWasOffForgetsNothingFromALaterOne() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        plain.pinner = new User("5", "a_friend");
        FeedFilter.filter(page(theirs, plain));
        Settings.BLUR_BLOCKED_PINS.save(false);
        boolean[] onAgain = {false};
        List<Object> slow = new ArrayList<Object>(page(cake, plain)) {
            @Override public Object get(int index) {
                if (!onAgain[0]) {
                    onAgain[0] = true;
                    Settings.BLUR_BLOCKED_PINS.save(true);
                    FeedFilter.filter(page(theirs, plain));
                }
                return super.get(index);
            }
        };
        assertSame(slow, FeedFilter.filter(slow));
        assertTrue(onAgain[0]);
        List<Object> items = page(new ScreenItem(theirs), new ScreenItem(plain));
        assertSame(items, FeedFilter.filterPage(items));
    }

    /**
     * Someone's own page, opened on purpose, shows their pins clear. The same pin on Home, an object of
     * its own there, stays blurred for when you go back.
     */
    @Test
    public void aBlockedPersonsOwnPageShowsTheirPinsClearAndHomeKeepsThemBlurred() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        plain.pinner = new User("5", "a_friend");
        Pin onTheirPage = new Pin("theirs");
        onTheirPage.pinner = blocked;
        View home = cell(theirs), page = cell(onTheirPage);
        FeedFilter.filter(page(theirs, plain));
        assertEquals(BlurredPins.SOLID, draw(home));
        assertEquals(BlurredPins.SOLID, draw(page));
        List<Object> own = page(onTheirPage);
        assertSame(own, FeedFilter.filter(own));
        assertEquals(0xFFFF0000, draw(page));
        assertEquals(BlurredPins.SOLID, draw(home));
        // Home loading once more changes neither.
        FeedFilter.filter(page(theirs, plain));
        assertEquals(0xFFFF0000, draw(page));
        assertEquals(BlurredPins.SOLID, draw(home));
        // The very object a page of theirs had is covered once a mixed list shows it.
        FeedFilter.filter(page(onTheirPage, plain));
        assertEquals(BlurredPins.SOLID, draw(page));
    }

    /** The same when their page loads before Home ever showed the pin, and for one object both pages share. */
    @Test
    public void aBlockedPersonsOwnPageIsClearWhateverLoadedFirst() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        plain.pinner = new User("5", "a_friend");
        Pin onTheirPage = new Pin("theirs");
        onTheirPage.pinner = blocked;
        FeedFilter.filter(page(onTheirPage));
        FeedFilter.filter(page(theirs, plain));
        assertEquals(0xFFFF0000, draw(cell(onTheirPage)));
        View home = cell(theirs);
        assertEquals(BlurredPins.SOLID, draw(home));
        FeedFilter.filter(page(theirs));
        assertEquals(0xFFFF0000, draw(home));
    }

    /** Someone unblocked and blocked again has a pin their page once showed covered like any other. */
    @Test
    public void aPinOnceClearOnItsPersonsPageIsBlurredAfterANewBlock() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(new User("78", "someone_else"), "78", 1);
        BlockedPeople.changed(blocked, blocked.id, 1);
        plain.pinner = new User("5", "a_friend");
        Pin onTheirPage = new Pin("theirs");
        onTheirPage.pinner = blocked;
        FeedFilter.filter(page(onTheirPage));
        BlockedPeople.remove(BlockedPeople.person(blocked.id, blocked.username));
        FeedFilter.filter(page(theirs, plain));
        FeedFilter.filter(page(onTheirPage, plain));
        BlockedPeople.changed(blocked, blocked.id, 1);
        FeedFilter.filter(page(theirs, plain));
        assertEquals(BlurredPins.SOLID, draw(cell(onTheirPage)));
    }

    /** On their own page a pin another Blur switch covers is still covered. */
    @Test
    public void anAiPinOnABlockedPersonsOwnPageStaysBlurred() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        labeled.pinner = blocked;
        FeedFilter.filter(page(theirs, labeled));
        assertEquals(0xFFFF0000, draw(cell(theirs)));
        assertEquals(BlurredPins.SOLID, draw(cell(labeled)));
    }

    /** Pinterest's Blocked accounts list moves people around in the store. The same people are still the same. */
    @Test
    public void aBlurredPinStaysWhenTheSamePeopleAreOnlyReordered() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        BlockedPeople.changed(new User("78", "someone_else"), "78", 1);
        plain.pinner = new User("5", "a_friend");
        FeedFilter.filter(page(theirs, plain));
        BlockedPeople.add(Collections.singletonList(BlockedPeople.person(blocked.id, blocked.username)));
        List<Object> items = page(new ScreenItem(theirs), new ScreenItem(plain));
        assertSame(items, FeedFilter.filterPage(items));
    }

    /** A newer page never takes the blur off a pin a grid still shows. */
    @Test
    public void aNewerPageLeavesAGridsBlurAlone() {
        // On too, so a page of one person's pins still goes through the filter.
        Settings.HIDE_AI_PINS.save(true);
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        Settings.BLUR_BLOCKED_PINS.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        plain.pinner = new User("5", "a_friend");
        FeedFilter.filter(page(theirs, plain));
        View cell = cell(theirs);
        assertEquals(BlurredPins.SOLID, draw(cell));
        List<Object> own = page(new ScreenItem(theirs));
        assertSame(own, FeedFilter.filterPage(own));
        assertEquals(BlurredPins.SOLID, draw(cell));
    }

    /**
     * A video pin still goes, counted as removed: Pinterest puts its player on top of the grid cell,
     * where it would play over the blur. The same pin without a video keeps its place.
     */
    @Test
    public void aVideoPinStillGoes() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        Pin video = labeled("video");
        video.isVideo = true;
        assertEquals("[plain]", FeedFilter.filter(page(video, plain)).toString());
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("AI-labeled pin removed 1"));
        assertFalse(ai, ai.contains("blurred"));
        assertEquals(0xFFFF0000, draw(cell(video)));

        video.isVideo = false;
        List<Object> items = page(video, plain);
        assertSame(items, FeedFilter.filter(items));
    }

    /**
     * A pin that another filter takes out for good goes, whatever blurs it: an AI-labeled video with
     * Hide video pins on is counted as a video pin removed, and never drawn blurred.
     */
    @Test
    public void aPinAnotherFilterRemovesGoesInsteadOfBlurring() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        Settings.HIDE_VIDEO_PINS.save(true);
        Pin video = labeled("video");
        video.isVideo = true;
        List<Object> items = page(video, labeled, plain);
        assertEquals("[labeled, plain]", FeedFilter.filter(items).toString());
        String feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("video pin removed 1"));
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(ai, ai.contains("AI-labeled pin blurred 1"));
        assertFalse(ai, ai.contains("AI-labeled pin removed"));
        assertEquals(0xFFFF0000, draw(cell(video)));
        assertEquals(BlurredPins.SOLID, draw(cell(labeled)));
    }

    /**
     * A muted pin from someone you've blocked goes while only Blur muted pins is on, counted as that
     * person's, since Hide pins from people you've blocked still removes. With both Blur switches on
     * it keeps its place under the first reason, Muted.
     */
    @Test
    public void aMutedPinFromSomeoneBlockedGoesUnlessBothBlur() {
        Settings.MUTED_WORDS.save("cake");
        Settings.BLUR_MUTED_PINS.save(true);
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        cake.pinner = blocked;
        assertEquals("[plain]", FeedFilter.filter(page(cake, plain)).toString());
        String feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("blocked account pin removed 1"));
        assertFalse(feed, feed.contains("blurred"));
        assertEquals(0xFFFF0000, draw(cell(cake)));

        HookStatus.clear();
        Settings.BLUR_BLOCKED_PINS.save(true);
        List<Object> items = page(cake, plain);
        assertSame(items, FeedFilter.filter(items));
        feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("muted word pin blurred 1"));
        assertFalse(feed, feed.contains("removed"));
        View cell = cell(cake);
        assertEquals(BlurredPins.SOLID, draw(cell));
        assertEquals("Blurred pin, Muted", String.valueOf(cell.createAccessibilityNodeInfo().getContentDescription()));
    }

    /**
     * Pause, Remove and a filter turned off restore what Pinterest shows today: a pin already kept
     * blurred draws as itself, and a page filtered with Remove takes the pin out again.
     */
    @Test
    public void pauseRemoveAndAFilterTurnedOffLeaveNoBlur() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        FeedFilter.filter(page(labeled));
        View cell = cell(labeled);
        assertEquals(BlurredPins.SOLID, draw(cell));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(0xFFFF0000, draw(cell));
        List<Object> paused = page(labeled, plain);
        assertSame(paused, FeedFilter.filter(paused));
        assertFalse(touch(cell, MotionEvent.ACTION_DOWN, 50, 50));
        PauseForTests.resume();
        assertEquals(BlurredPins.SOLID, draw(cell));

        Settings.HIDE_AI_PINS.save(false);
        assertEquals(0xFFFF0000, draw(cell));
        Settings.HIDE_AI_PINS.save(true);

        Settings.BLUR_AI_PINS.save(false);
        assertEquals(0xFFFF0000, draw(cell));
        assertEquals("[plain]", FeedFilter.filter(page(labeled, plain)).toString());
    }

    /** A build without the cell hooks never keeps a pin to blur. */
    @Test
    public void withoutTheCellHooksThePinGoes() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_AI_PINS));
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        assertEquals("[plain]", FeedFilter.filter(page(labeled, plain)).toString());
        assertEquals(0xFFFF0000, draw(cell(labeled)));
    }

    /** A pin a later page brings without the label loses its blur, as removing would have kept it then. */
    @Test
    public void aPinNoLongerMatchedIsNoLongerBlurred() {
        Settings.HIDE_AI_PINS.save(true);
        Settings.BLUR_AI_PINS.save(true);
        FeedFilter.filter(page(labeled));
        View cell = cell(labeled);
        assertEquals(BlurredPins.SOLID, draw(cell));
        Pin relabeled = new Pin("labeled");
        FeedFilter.filter(page(relabeled));
        assertEquals(0xFFFF0000, draw(cell));
        assertNull(BlurredPins.id(new Module()));
    }

    /**
     * A pin a muted word takes out blurs on Blur muted pins alone, under its own reason and count.
     * Blur AI pins doesn't reach it, and with its own switch off it goes as before.
     */
    @Test
    public void aMutedPinBlursOnItsOwnSwitch() {
        Settings.MUTED_WORDS.save("cake");
        Settings.BLUR_AI_PINS.save(true);
        assertEquals("[plain]", FeedFilter.filter(page(cake, plain)).toString());
        assertEquals(0xFFFF0000, draw(cell(cake)));

        HookStatus.clear();
        Settings.BLUR_MUTED_PINS.save(true);
        List<Object> items = page(cake, plain);
        assertSame(items, FeedFilter.filter(items));
        String feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("muted word pin blurred 1"));
        assertFalse(feed, feed.contains("muted word pin removed"));
        View cell = cell(cake);
        assertEquals(BlurredPins.SOLID, draw(cell));
        assertEquals("Blurred pin, Muted", String.valueOf(cell.createAccessibilityNodeInfo().getContentDescription()));
        assertTrue(BlurredPins.click(cell));
        assertEquals(0xFFFF0000, draw(cell));
        feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("blurred pin shown 1"));
        assertFalse(line(FamilyNames.HIDE_AI_PINS), line(FamilyNames.HIDE_AI_PINS).contains("blurred pin shown"));
    }

    /**
     * A pin from someone you've blocked blurs on Blur blocked people's pins alone, under its own reason
     * and count, and goes as before with that switch off.
     */
    @Test
    public void aBlockedPersonsPinBlursOnItsOwnSwitch() {
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        Settings.BLUR_MUTED_PINS.save(true);
        assertEquals("[plain]", FeedFilter.filter(page(theirs, plain)).toString());

        Settings.BLUR_BLOCKED_PINS.save(true);
        List<Object> items = page(theirs, plain);
        assertSame(items, FeedFilter.filter(items));
        String feed = line(FamilyNames.FILTER_FEED);
        assertTrue(feed, feed.contains("blocked account pin blurred 1"));
        View cell = cell(theirs);
        assertEquals(BlurredPins.SOLID, draw(cell));
        assertEquals("Blurred pin, Blocked account", String.valueOf(cell.createAccessibilityNodeInfo().getContentDescription()));
        assertTrue(touch(cell, MotionEvent.ACTION_DOWN, 50, 50));
        assertTrue(touch(cell, MotionEvent.ACTION_UP, 50, 50));
        assertEquals(0xFFFF0000, draw(cell));
    }

    /**
     * Emptying the muted words or turning Hide pins from people you've blocked off shows a pin already
     * kept blurred as Pinterest would, and so does Pause; turning them back on blurs it again.
     */
    @Test
    public void aFilterTurnedOffShowsMutedAndBlockedPinsAgain() {
        Settings.MUTED_WORDS.save("cake");
        Settings.BLUR_MUTED_PINS.save(true);
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        BlockedPeople.changed(blocked, blocked.id, 1);
        Settings.BLUR_BLOCKED_PINS.save(true);
        FeedFilter.filter(page(cake, theirs, plain));
        View muted = cell(cake);
        View theirCell = cell(theirs);
        assertEquals(BlurredPins.SOLID, draw(muted));
        assertEquals(BlurredPins.SOLID, draw(theirCell));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(0xFFFF0000, draw(muted));
        assertEquals(0xFFFF0000, draw(theirCell));
        PauseForTests.resume();

        Settings.MUTED_WORDS.save("");
        assertEquals(0xFFFF0000, draw(muted));
        assertEquals(BlurredPins.SOLID, draw(theirCell));
        Settings.HIDE_BLOCKED_PEOPLE.save(false);
        assertEquals(0xFFFF0000, draw(theirCell));
        Settings.HIDE_BLOCKED_PEOPLE.save(true);
        assertEquals(BlurredPins.SOLID, draw(theirCell));
    }

    /** A build where Filter feed's cell hooks didn't go in never keeps a muted or blocked pin to blur. */
    @Test
    public void withoutFilterFeedsCellHooksMutedPinsGo() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_MUTED_WORDS, PatchFamily.Capability.BLUR_AI_PINS));
        Settings.MUTED_WORDS.save("cake");
        Settings.BLUR_MUTED_PINS.save(true);
        assertEquals("[plain]", FeedFilter.filter(page(cake, plain)).toString());
        assertEquals(0xFFFF0000, draw(cell(cake)));
    }
}
