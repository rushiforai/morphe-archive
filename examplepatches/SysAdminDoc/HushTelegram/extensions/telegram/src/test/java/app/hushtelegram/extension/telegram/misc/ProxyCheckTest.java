/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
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

/** Check all now on Telegram's proxy screen (#163). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ProxyCheckTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** One saved proxy: whether Telegram is timing it and when it last did. */
    private static final class Entry {
        boolean checking;
        long at = SystemClock.elapsedRealtime();
    }

    /** Telegram's proxy screen: its view, its saved proxies, and its row update, which times every proxy due as Telegram's does. */
    private static final class FakeScreen implements ProxyCheck.Host {
        final FrameLayout view = new FrameLayout(RuntimeEnvironment.getApplication());
        final List<Entry> entries = new ArrayList<>(Arrays.asList(new Entry(), new Entry(), new Entry()));
        int updates;

        FakeScreen() {
            FrameLayout list = new FrameLayout(view.getContext());
            for (Entry entry : entries) list.addView(new Row(entry));
            view.addView(list);
        }

        @Override public View viewOf(Object screen) {
            assertSame(this, screen);
            return view;
        }

        @Override public List<?> entries() { return entries; }
        @Override public boolean checking(Object entry) { return ((Entry) entry).checking; }
        @Override public void checkedAt(Object entry, long at) { ((Entry) entry).at = at; }

        @Override public void update(Object screen) {
            assertSame(this, screen);
            updates++;
            for (Entry entry : entries) {
                if (!entry.checking && SystemClock.elapsedRealtime() - entry.at >= ProxyCheck.RECHECK_MS) entry.checking = true;
            }
        }

        /** Telegram's row writes its state when it's told to, never on the row update alone. */
        public boolean refresh(View view) {
            if (!(view instanceof Row)) return false;
            ((Row) view).show();
            return true;
        }

        void answered() {
            for (Entry entry : entries) {
                entry.checking = false;
                entry.at = SystemClock.elapsedRealtime();
            }
        }
    }

    /** One proxy's row, which says what its proxy was doing when it was last told to look. */
    private static final class Row extends TextView {
        final Entry entry;

        Row(Entry entry) {
            super(RuntimeEnvironment.getApplication());
            this.entry = entry;
            show();
        }

        void show() {
            setText(entry.checking ? "Checking" : "Available");
        }
    }

    private FakeScreen screen;

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.PROXY_CHECK_ALL);
        screen = new FakeScreen();
        ProxyCheck.host = screen;
    }

    @After public void restore() {
        ProxyCheck.host = ProxyCheck.TELEGRAM;
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.PROXY_CHECK_ALL);
        Settings.PROXY_CHECK_ALL.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
    }

    private TextView button() {
        return (TextView) screen.view.findViewWithTag(ProxyCheck.TAG);
    }

    private TextView resumed() {
        ProxyCheck.resumed(screen);
        shadowOf(Looper.getMainLooper()).idle();
        return button();
    }

    private String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test public void theSwitchStartsOffAndAddsNothing() {
        assertFalse(Settings.PROXY_CHECK_ALL.get());
        assertNull(resumed());
        assertEquals("only Telegram's list", 1, screen.view.getChildCount());
    }

    @Test public void aTapChecksEveryProxyAgainTheWayTelegramDoes() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        assertNotNull(button);
        assertEquals(View.VISIBLE, button.getVisibility());
        assertEquals("Check all now", button.getText().toString());
        assertTrue(report(), report().contains("Check all now shown on the proxy screen"));

        // Each timed a moment ago, so Telegram's own update would skip them all.
        screen.update(screen);
        assertFalse(screen.entries.get(0).checking);

        button.performClick();
        assertEquals(2, screen.updates);
        for (Entry entry : screen.entries) assertTrue(entry.checking);
        assertEquals("Checking proxies", button.getText().toString());
        assertTrue(report(), report().contains("every proxy checked again"));
    }

    @Test public void longAfterThePhoneStartedADueProxyIsTelegramsOwnNever() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(10));
        Settings.PROXY_CHECK_ALL.save(true);
        screen.answered();
        assertTrue(ProxyCheck.checkAll(screen));
        for (Entry entry : screen.entries) {
            assertEquals(0L, entry.at);
            assertTrue(entry.checking);
        }
    }

    @Test public void aTapWhileARoundIsGoingDoesNothing() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        screen.entries.get(1).checking = true;
        long before = screen.entries.get(0).at;
        button.performClick();
        assertEquals(0, screen.updates);
        assertEquals(before, screen.entries.get(0).at);
        assertFalse(screen.entries.get(0).checking);
        assertTrue(report(), report().contains("Check all now waited for the round going on"));
    }

    @Test public void theButtonComesBackOnceEveryAnswerIsIn() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        button.performClick();
        assertEquals("Checking proxies", button.getText().toString());
        int busy = pill(button);
        screen.answered();
        ProxyCheck.place(screen);
        assertEquals("Check all now", button.getText().toString());
        assertNotEquals("the pill shows a round is going", busy, pill(button));
        button.performClick();
        assertEquals("a second round once the first is done", 2, screen.updates);
    }

    /** The row update alone leaves every row saying what it said before the tap. */
    @Test public void aTapShowsEveryRowChecking() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        ViewGroup list = (ViewGroup) screen.view.getChildAt(0);
        button.performClick();
        for (int i = 0; i < list.getChildCount(); i++) {
            assertEquals("row " + i, "Checking", ((TextView) list.getChildAt(i)).getText().toString());
        }
    }

    /**
     * A centered single-line label is laid out in a line about a million pixels wide, and Android
     * scrolls it into the button before it draws. With that lost the button is a blank pill.
     */
    @Test public void theLabelIsInsideThePillIdleAndRunning() {
        Settings.PROXY_CHECK_ALL.save(true);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.setContentView(screen.view);
        TextView button = resumed();
        assertLabelShows(button, "Check all now");
        button.performClick();
        assertLabelShows(button, "Checking proxies");
    }

    private static void assertLabelShows(TextView button, String label) {
        shadowOf(Looper.getMainLooper()).idle();
        button.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(label, button.getText().toString());
        Layout layout = button.getLayout();
        assertTrue(label + " is laid out", layout != null && button.getWidth() > 0);
        int inside = button.getWidth() - button.getCompoundPaddingLeft() - button.getCompoundPaddingRight();
        float left = layout.getLineLeft(0) - button.getScrollX();
        float right = layout.getLineRight(0) - button.getScrollX();
        assertTrue(label + " runs from " + left + " to " + right + " in a pill with room for " + inside,
                left >= -1f && right <= inside + 1f && right > left);
    }

    /** The label against the pill as they come out on Telegram's list, in both themes, idle and running. */
    @Test public void theLabelReadsOnThePillInBothThemes() throws Exception {
        Settings.PROXY_CHECK_ALL.save(true);
        Field override = Utils.class.getDeclaredField("isDarkModeEnabled");
        override.setAccessible(true);
        Object before = override.get(null);
        try {
            for (boolean dark : new boolean[] {false, true}) {
                Utils.setIsDarkModeEnabled(dark);
                screen.answered();
                TextView button = resumed();
                ProxyCheck.place(screen);
                assertReads(button, dark, "idle");
                screen.entries.get(0).checking = true;
                ProxyCheck.place(screen);
                assertReads(button, dark, "running");
            }
        } finally {
            override.set(null, before);
        }
    }

    private static void assertReads(TextView button, boolean dark, String state) {
        int list = dark ? 0xFF1D2733 : 0xFFFFFFFF;
        double label = luminance(over(button.getCurrentTextColor(), list, button.getAlpha()));
        double pill = luminance(over(pill(button), list, button.getAlpha()));
        double contrast = (Math.max(label, pill) + 0.05) / (Math.min(label, pill) + 0.05);
        assertTrue((dark ? "dark " : "light ") + state + ": " + contrast, contrast >= 4.5);
    }

    private static double luminance(int color) {
        double[] share = {0.2126, 0.7152, 0.0722};
        double sum = 0;
        for (int i = 0; i < 3; i++) {
            double channel = ((color >> (16 - 8 * i)) & 0xFF) / 255.0;
            sum += share[i] * (channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4));
        }
        return sum;
    }

    private static int over(int color, int under, float alpha) {
        int mixed = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            mixed |= Math.round(((color >> shift) & 0xFF) * alpha + ((under >> shift) & 0xFF) * (1 - alpha)) << shift;
        }
        return mixed;
    }

    private static int pill(TextView button) {
        return ((GradientDrawable) button.getBackground()).getColor().getDefaultColor();
    }

    @Test public void noSavedProxyNoButton() {
        Settings.PROXY_CHECK_ALL.save(true);
        screen.entries.clear();
        TextView button = resumed();
        assertNotNull(button);
        assertEquals(View.GONE, button.getVisibility());
        assertFalse(ProxyCheck.checkAll(screen));
    }

    @Test public void resumingAgainAddsNoSecondButton() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView first = resumed();
        TextView second = resumed();
        assertSame(first, second);
        assertEquals("Telegram's list and one button", 2, screen.view.getChildCount());
    }

    @Test public void turningTheSwitchOffPutsTheButtonAway() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        Settings.PROXY_CHECK_ALL.save(false);
        ProxyCheck.place(screen);
        assertEquals(View.GONE, button.getVisibility());
    }

    @Test public void aBuildWithoutThePatchsPartAddsNothing() {
        PatchFamilyForTests.installed();
        Settings.PROXY_CHECK_ALL.save(true);
        assertNull(resumed());
    }

    @Test public void pausingOrAnUnreadableSwitchAddsNothing() {
        Settings.PROXY_CHECK_ALL.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertNull(reason.name(), resumed());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.PROXY_CHECK_ALL);
        assertNull(resumed());
        assertFalse(HookStatus.missing(FamilyNames.FREE_PROXIES).isEmpty());
    }
}
