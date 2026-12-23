/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.hushtelegram.extension.shared.L10nTablesForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.List;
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
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

/** Pack creator: which packs get the row, whose ID it reads, and what a tap opens or copies. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {PackCreatorTest.PackMenu.class, PackCreatorTest.FirstAccount.class}, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class PackCreatorTest {
    private static final String UNKNOWN = "Unknown on this phone. ID copied";

    /** A pack the account 123456789 made: its ID in the upper half, and a lower half that says nothing more. */
    private static final long PACK = (123456789L << 32) | 0x0000_1234L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Fixture tests verify these two bridges against each build's sheet menu. */
    @Implements(value = PackCreator.class, isInAndroidSdk = false)
    public static class PackMenu {
        static int closed;
        @Implementation protected static View addRow(Object menu, String text) {
            TextView row = new TextView(((View) menu).getContext());
            row.setText(text);
            ((FrameLayout) menu).addView(row);
            return row;
        }
        @Implementation protected static void closeMenu(Object menu) { closed++; }
    }

    /** There's no UserConfig here to ask which account is showing. */
    @Implements(value = Accounts.class, isInAndroidSdk = false)
    public static class FirstAccount {
        @Implementation protected static int selected() { return 0; }
    }

    /** Named the way Telegram's TL classes name them. */
    public static class StickerSet { public long id; public boolean official; }
    public static class Pack { public StickerSet set; }

    /** An emoji pack's header, which knows its sheet only as an inner class does. */
    private static final class Header {
        static final Dialog elsewhere = null;
        final String name = "header";
        final Dialog sheet;
        Header(Dialog sheet) { this.sheet = sheet; }
    }

    /** Users the app's tables hold, and what was asked of them. */
    private static final class Tables implements OpenById.Tables {
        final List<Long> users = new ArrayList<>();
        final List<String> asked = new ArrayList<>();
        boolean broken, runs = true;
        Runnable waiting;

        @Override public void post(int account, Runnable work) {
            if (runs) work.run();
            else waiting = work;
        }
        @Override public boolean user(int account, long id) {
            asked.add("user " + id);
            if (broken) throw new IllegalStateException("closed");
            return users.contains(id);
        }
        @Override public boolean chat(int account, long id) {
            asked.add("chat " + id);
            return true;
        }
    }

    private final OpenById.Tables real = OpenById.tables;
    private Tables tables;
    private ActivityController<Activity> controller;
    private Dialog sheet;

    @Before public void setUp() throws Exception {
        PatchFamilyForTests.installed(PatchFamily.Capability.PACK_CREATOR);
        Settings.SHOW_PACK_CREATOR.save(true);
        OpenById.tables = tables = new Tables();
        controller = Robolectric.buildActivity(Activity.class).setup();
        sheet = new Dialog(controller.get());
        sheet.show();
    }

    @After public void restore() throws Exception {
        ShadowLooper.idleMainLooper();
        OpenById.tables = real;
        PauseForTests.resume();
        Settings.SHOW_PACK_CREATOR.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        PackMenu.closed = 0;
        HookStatus.clear();
        ShadowToast.reset();
        sheet.dismiss();
        controller.pause().stop().destroy();
    }

    @Test public void aPacksIdCarriesTheAccountThatMadeIt() {
        assertEquals("the upper half", 123456789L, PackCreator.creatorId(PACK));
        assertEquals("a user ID past 31 bits marks its top bit in the third byte", 0x80000000L | 0x0ABCDEF1L,
                PackCreator.creatorId((0x0ABCDEF1L << 32) | 0x003F_0007L));
        assertEquals("which changes nothing when the top bit is there already", 0x8ABCDEF1L,
                PackCreator.creatorId((0x8ABCDEF1L << 32) | 0x003F_0007L));
        assertEquals("a user ID past 32 bits marks the byte above it", 0x100000000L + 1_234_567L,
                PackCreator.creatorId((1_234_567L << 32) | 0x0100_0007L));
        assertEquals("both marks at once", 0x100000000L + (0x80000000L | 5L),
                PackCreator.creatorId((5L << 32) | 0xFF3F_0000L));
        assertEquals("only the exact third byte counts", 5L, PackCreator.creatorId((5L << 32) | 0x003E_FFFFL));
    }

    @Test public void aPackSomeoneMadeGetsTheRowOnce() {
        FrameLayout menu = menu();
        PackCreator.opened(menu, pack(PACK), sheet);
        PackCreator.opened(menu, pack(PACK), sheet);
        assertEquals("opening the menu again adds nothing", 1, menu.getChildCount());
        assertEquals("Pack creator", ((TextView) menu.getChildAt(0)).getText().toString());
        assertEquals(View.VISIBLE, menu.getChildAt(0).getVisibility());
        assertTrue("nothing is looked up until a tap", tables.asked.isEmpty());
    }

    @Test public void telegramsOwnPacksAndOnesStillLoadingGetNoRow() {
        FrameLayout menu = menu();
        Pack own = pack(PACK);
        own.set.official = true;
        for (Object pack : new Object[]{own, pack(0), new Pack(), null, "not a pack"}) PackCreator.opened(menu, pack, sheet);
        assertEquals(0, menu.getChildCount());
        PackCreator.opened(null, pack(PACK), sheet);
        PackCreator.opened("not a menu", pack(PACK), sheet);
        // A header that shows another pack next, one of Telegram's, hides the row it had.
        PackCreator.opened(menu, pack(PACK), sheet);
        PackCreator.opened(menu, own, sheet);
        assertEquals(View.GONE, menu.getChildAt(0).getVisibility());
        PackCreator.opened(menu, pack(PACK), sheet);
        assertEquals(View.VISIBLE, menu.getChildAt(0).getVisibility());
        assertEquals(1, menu.getChildCount());
    }

    @Test public void theSwitchPauseAndABuildWithoutTheHooksKeepTelegramsMenu() throws Exception {
        FrameLayout menu = menu();
        Settings.SHOW_PACK_CREATOR.save(false);
        PackCreator.opened(menu, pack(PACK), sheet);
        Settings.SHOW_PACK_CREATOR.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            PackCreator.opened(menu, pack(PACK), sheet);
            PauseForTests.resume();
        }
        PatchFamilyForTests.installed();
        PackCreator.opened(menu, pack(PACK), sheet);
        assertEquals(0, menu.getChildCount());
        // A row that's already there goes out of sight, and a tap that beats it does nothing.
        PatchFamilyForTests.installed(PatchFamily.Capability.PACK_CREATOR);
        PackCreator.opened(menu, pack(PACK), sheet);
        Settings.SHOW_PACK_CREATOR.save(false);
        menu.getChildAt(0).performClick();
        assertTrue(tables.asked.isEmpty());
        PackCreator.opened(menu, pack(PACK), sheet);
        assertEquals(View.GONE, menu.getChildAt(0).getVisibility());
    }

    @Test public void someoneThisPhoneKnowsOpensAndTheSheetCloses() {
        tables.users.add(123456789L);
        tap(sheet);
        assertEquals("the menu closes first", 1, PackMenu.closed);
        assertEquals("a chat with the same number is never asked about", java.util.Collections.singletonList("user 123456789"), tables.asked);
        Intent opened = Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertEquals("tg://openmessage?user_id=123456789", opened.getDataString());
        assertEquals("org.telegram.ui.LaunchActivity", opened.getComponent().getClassName());
        assertFalse(sheet.isShowing());
        assertNull("no toast on top of the chat", ShadowToast.getLatestToast());
        assertNull(clip());
    }

    @Test public void anEmojiPacksHeaderClosesTheSheetItBelongsTo() {
        tables.users.add(123456789L);
        tap(new Header(sheet));
        assertNotNull(Shadows.shadowOf(controller.get()).getNextStartedActivity());
        assertFalse(sheet.isShowing());
        assertNull(PackCreator.dialogOf(null));
        assertNull("a holder with no sheet", PackCreator.dialogOf("nothing"));
    }

    @Test public void someoneThisPhoneDoesntKnowHasTheirIdCopied() {
        tap(sheet);
        assertEquals("123456789", clip());
        assertEquals(UNKNOWN, ShadowToast.getTextOfLatestToast());
        assertNull(Shadows.shadowOf(controller.get()).getNextStartedActivity());
        assertTrue("the pack stays open", sheet.isShowing());
        assertEquals("a chat with that number isn't who made it", java.util.Collections.singletonList("user 123456789"), tables.asked);
    }

    @Test public void tablesThatCantBeReadStillGiveTheIdWithoutCallingItUnknown() {
        tables.broken = true;
        tap(sheet);
        assertEquals("123456789", clip());
        assertEquals("ID copied", ShadowToast.getTextOfLatestToast());
    }

    @Test public void backingOutWhileItLooksCallsItOff() {
        tables.users.add(123456789L);
        tables.runs = false;
        tap(sheet);
        sheet.dismiss();
        tables.waiting.run();
        ShadowLooper.idleMainLooper();
        assertNull(Shadows.shadowOf(controller.get()).getNextStartedActivity());
        assertNull(clip());
        assertNull(ShadowToast.getLatestToast());
    }

    @Test public void theToastFitsTwoLinesInEveryLanguage() {
        assertFitsATwoLineToast("en", UNKNOWN);
        for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr"}) {
            String row = L10nTablesForTests.of(language).get(UNKNOWN);
            assertNotNull(language, row);
            assertFitsATwoLineToast(language, row);
        }
    }

    /** Opens the menu of a pack 123456789 made and taps its row. */
    private void tap(Object holder) {
        FrameLayout menu = menu();
        PackCreator.opened(menu, pack(PACK), holder);
        menu.getChildAt(0).performClick();
        ShadowLooper.idleMainLooper();
    }

    private FrameLayout menu() {
        return new FrameLayout(controller.get());
    }

    private static Pack pack(long id) {
        Pack pack = new Pack();
        pack.set = new StickerSet();
        pack.set.id = id;
        return pack;
    }

    private String clip() {
        ClipboardManager clipboard = (ClipboardManager) controller.get().getSystemService(Context.CLIPBOARD_SERVICE);
        return clipboard.getPrimaryClip() == null ? null : clipboard.getPrimaryClip().getItemAt(0).getText().toString();
    }

    /** A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters. */
    private static void assertFitsATwoLineToast(String language, String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > 28) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        assertTrue(language + ": " + text, lines.size() <= 2);
        for (String each : lines) assertTrue(language + ": " + each, each.length() <= 28);
    }
}
