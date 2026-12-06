/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = ProfileNamesTest.NativeMenu.class,
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class ProfileNamesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Fixture tests verify these two bridges against each build's native overflow menu. */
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

    /** What Telegram holds: a person 42 and a channel 77, each asked for on the account the app has selected. */
    private final List<String> asked = new ArrayList<>();
    private final ProfileNames.Telegram original = ProfileNames.telegram;

    @Before public void reset() {
        restore();
        ProfileNames.telegram = (account, userId, chatId) -> {
            asked.add(userId + "/" + chatId);
            return userId == 42 ? "Ada Lovelace" : chatId == 77 ? "Night Owls" : null;
        };
    }

    @After public void restore() {
        ProfileNames.telegram = original;
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.COPY_PROFILE_NAME);
        Settings.COPY_PROFILE_NAME.resetToDefault();
        SettingReadsForTests.mend(Settings.SHOW_LOCAL_IDS);
        Settings.SHOW_LOCAL_IDS.resetToDefault();
        NativeMenu.dismisses = 0;
        HookStatus.clear();
        asked.clear();
        clipboard().setPrimaryClip(ClipData.newPlainText("sentinel", "unchanged"));
        ShadowToast.reset();
    }

    private static Context context() { return RuntimeEnvironment.getApplication(); }
    private static ClipboardManager clipboard() { return (ClipboardManager) context().getSystemService(Context.CLIPBOARD_SERVICE); }
    private static String copied() { return clipboard().getPrimaryClip().getItemAt(0).getText().toString(); }

    /**
     * The profile's name the way Telegram makes it: a plain view nothing can press, inside the
     * profile's layout. A press no listener takes goes on to the parents' context menu, as on a phone.
     */
    private static View name() {
        View name = new View(context());
        name.setFocusable(true);
        new FrameLayout(context()).addView(name);
        return name;
    }

    /** A long press as Android runs one: the touch starts, then the press fires. True when something took it. */
    private static boolean longPress(View view) {
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 5f, 5f, 0);
        try {
            view.dispatchTouchEvent(down);
        } finally {
            down.recycle();
        }
        return view.isLongClickable() && view.performLongClick();
    }

    private static FrameLayout menu(long userId, long chatId) {
        FrameLayout menu = new FrameLayout(context());
        LocalIds.addToProfile(menu, userId, chatId);
        return menu;
    }

    @Test public void offByDefaultTheNameStaysUntouchableAndTheMenuHasNoCopyName() {
        assertFalse(Settings.COPY_PROFILE_NAME.get());
        View name = name();
        ProfileNames.bindName(name, 42, 0);
        assertFalse("the name doesn't take a press", name.isLongClickable());
        assertFalse(longPress(name));
        assertFalse("a touch leaves it as Telegram made it", name.isLongClickable());
        assertEquals(0, menu(42, 0).getChildCount());
        assertEquals("unchanged", copied());
        assertTrue(asked.isEmpty());
        assertTrue(HookStatus.report().toString().contains(FamilyNames.SHOW_LOCAL_IDS));
    }

    @Test public void aLongPressOnTheNameCopiesWhatTheProfileShows() {
        Settings.COPY_PROFILE_NAME.save(true);
        View person = name();
        ProfileNames.bindName(person, 42, 0);
        assertTrue(longPress(person));
        assertEquals("Ada Lovelace", copied());
        assertEquals("Name copied", ShadowToast.getTextOfLatestToast());
        View channel = name();
        ProfileNames.bindName(channel, 0, 77);
        assertTrue(longPress(channel));
        assertEquals("Night Owls", copied());
        assertEquals(Arrays.asList("42/0", "0/77"), asked);
        String report = HookStatus.report().toString();
        assertTrue(report.contains("profile name copied"));
        assertFalse("no name goes in the report", report.contains("Ada") || report.contains("Night Owls"));
        // Off again, the next touch hands the name back to the page.
        Settings.COPY_PROFILE_NAME.save(false);
        assertFalse(longPress(person));
        assertFalse(person.isLongClickable());
        assertEquals("Night Owls", copied());
    }

    @Test public void theProfileMenuGetsCopyNameAfterTheIdRows() {
        Settings.COPY_PROFILE_NAME.save(true);
        FrameLayout alone = menu(42, 0);
        assertEquals(1, alone.getChildCount());
        TextView row = (TextView) alone.getChildAt(0);
        assertEquals("Copy name", row.getText().toString());
        assertTrue(row.performClick());
        assertEquals("Ada Lovelace", copied());
        assertEquals("Name copied", ShadowToast.getTextOfLatestToast());
        assertEquals(1, NativeMenu.dismisses);
        Settings.SHOW_LOCAL_IDS.save(true);
        FrameLayout both = menu(0, 77);
        assertEquals(2, both.getChildCount());
        assertEquals("Chat ID 77", ((TextView) both.getChildAt(0)).getText().toString());
        assertEquals("Copy name", ((TextView) both.getChildAt(1)).getText().toString());
        assertTrue(both.getChildAt(1).performClick());
        assertEquals("Night Owls", copied());
        // Turned off with the menu open, the row goes before its next draw and does nothing.
        Settings.COPY_PROFILE_NAME.save(false);
        View late = both.getChildAt(1);
        late.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.GONE, late.getVisibility());
        clipboard().setPrimaryClip(ClipData.newPlainText("sentinel", "unchanged"));
        late.performClick();
        assertEquals("unchanged", copied());
    }

    @Test public void aNameTelegramDoesntHoldCopiesNothingAndSaysSo() {
        Settings.COPY_PROFILE_NAME.save(true);
        View unknown = name();
        ProfileNames.bindName(unknown, 5, 0);
        assertFalse("an empty copy isn't a handled press", longPress(unknown));
        assertEquals("unchanged", copied());
        assertEquals("Couldn't copy that. Try again.", ShadowToast.getTextOfLatestToast());
        FrameLayout menu = menu(5, 0);
        assertTrue(menu.getChildAt(0).performClick());
        assertEquals("the menu stays open", 0, NativeMenu.dismisses);
        ProfileNames.telegram = (account, userId, chatId) -> { throw new IllegalStateException("no controller"); };
        ShadowToast.reset();
        assertFalse(longPress(unknown));
        assertEquals("Couldn't copy that. Try again.", ShadowToast.getTextOfLatestToast());
        assertFalse(HookStatus.missing(FamilyNames.SHOW_LOCAL_IDS).isEmpty());
    }

    @Test public void aNameTelegramAlreadyLetsYouPressKeepsItsOwnPress() {
        // Plus Messenger makes its profile name pressable before the hook runs.
        View name = name();
        name.setLongClickable(true);
        ProfileNames.bindName(name, 42, 0);
        assertTrue(name.isLongClickable());
        assertFalse("off, the press does what it did", longPress(name));
        assertTrue(name.isLongClickable());
        assertEquals("unchanged", copied());
        Settings.COPY_PROFILE_NAME.save(true);
        assertTrue(longPress(name));
        assertEquals("Ada Lovelace", copied());
    }

    @Test public void aBadIdOrNoNameLeavesEverythingAlone() {
        Settings.COPY_PROFILE_NAME.save(true);
        for (long[] invalid : new long[][]{{0, 0}, {1, 2}, {-1, 0}, {0, -1}}) {
            View name = name();
            ProfileNames.bindName(name, invalid[0], invalid[1]);
            assertFalse(longPress(name));
            assertEquals(0, menu(invalid[0], invalid[1]).getChildCount());
        }
        ProfileNames.bindName(null, 42, 0);
        assertEquals("unchanged", copied());
        assertTrue(asked.isEmpty());
    }

    @Test public void pauseAnEarlyStartOrAnUnreadableSwitchKeepsTheProfileAsTelegramHasIt() {
        Settings.COPY_PROFILE_NAME.save(true);
        View name = name();
        ProfileNames.bindName(name, 42, 0);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), longPress(name));
            assertEquals(reason.name(), 0, menu(42, 0).getChildCount());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertFalse(ProfileNames.on()));
        SettingReadsForTests.breakReads(Settings.COPY_PROFILE_NAME);
        assertFalse(longPress(name));
        assertEquals("unchanged", copied());
        assertTrue(asked.isEmpty());
    }
}
