/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.hushtelegram.extension.shared.L10nTablesForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.TLRPC;

/** View JSON (#144): the message menu item, the profile row and the dialog they open. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {ViewJsonTest.Menu.class, ViewJsonTest.Telegram.class, ViewJsonTest.ProfileMenu.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class ViewJsonTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int DETAILS_ICON = 0x7f010004;

    /** A message as the open chat holds it: Telegram's MessageObject around its TL message. */
    static final class Message {
        TLRPC.Message owner;
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Object selected;
        static Activity activity;
        static final List<File> shared = new ArrayList<>();

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static Activity activity(Object chat) { return activity; }
        @Implementation protected static int detailsIcon() { return DETAILS_ICON; }
        @Implementation protected static int id(Object message) { return 77; }
        @Implementation protected static long dialog(Object message) { return -100123L; }
        @Implementation protected static Uri uri(Context context, File file) {
            shared.add(file);
            return Uri.parse("content://org.telegram.messenger.provider/cache/" + file.getName());
        }
    }

    /** What MessagesController holds, by account and id. */
    @Implements(value = ViewJson.class, isInAndroidSdk = false)
    public static class Telegram {
        static final Map<String, Object> users = new HashMap<>(), fulls = new HashMap<>(), chats = new HashMap<>(), chatFulls = new HashMap<>();

        @Implementation protected static Object owner(Object message) { return message instanceof Message ? ((Message) message).owner : null; }
        @Implementation protected static Object user(int account, long id) { return users.get(account + ":" + id); }
        @Implementation protected static Object userFull(int account, long id) { return fulls.get(account + ":" + id); }
        @Implementation protected static Object chat(int account, long id) { return chats.get(account + ":" + id); }
        @Implementation protected static Object chatFull(int account, long id) { return chatFulls.get(account + ":" + id); }
    }

    /** Fixture tests verify these two bridges against each build's profile overflow menu. */
    @Implements(value = LocalIds.class, isInAndroidSdk = false)
    public static class ProfileMenu {
        static int dismisses;
        @Implementation protected static View nativeAddRow(Object menu, String text) {
            TextView row = new TextView(((View) menu).getContext());
            row.setText(text);
            ((FrameLayout) menu).addView(row);
            return row;
        }
        @Implementation protected static void nativeDismiss(Object menu) { dismisses++; }
    }

    private ActivityController<Activity> controller;

    @Before public void setUp() throws Exception {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.VIEW_JSON);
        Settings.VIEW_JSON.save(true);
        controller = Robolectric.buildActivity(Activity.class).setup();
        Menu.activity = controller.get();
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        Settings.VIEW_JSON.resetToDefault();
        Settings.SHOW_LOCAL_IDS.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        Menu.selected = null;
        Menu.activity = null;
        Menu.shared.clear();
        Telegram.users.clear();
        Telegram.fulls.clear();
        Telegram.chats.clear();
        Telegram.chatFulls.clear();
        ProfileMenu.dismisses = 0;
        HookStatus.clear();
        ShadowToast.reset();
        ShadowAlertDialog.reset();
        if (controller != null) {
            controller.pause().stop().destroy();
            controller = null;
        }
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static Message message() {
        Message message = new Message();
        message.owner = new TLRPC.Message();
        message.owner.id = 77;
        message.owner.out = true;
        TLRPC.TL_peerChat peer = new TLRPC.TL_peerChat();
        peer.chat_id = 100123;
        message.owner.peer_id = peer;
        return message;
    }

    private static List<Object> offered(Object message) {
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        MessageMenuTools.offer(new Object(), message, new ArrayList<>(Collections.singletonList(0)),
                new ArrayList<>(Collections.singletonList("Message details")), options, true);
        return options;
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    private static AlertDialog shownDialog() {
        AlertDialog dialog = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("the dialog opened", dialog);
        assertTrue(dialog.isShowing());
        return dialog;
    }

    private static String shownText(AlertDialog dialog) {
        return ((TextView) dialog.findViewById(android.R.id.text1)).getText().toString();
    }

    // ---- The message menu --------------------------------------------------------------------

    @Test public void theSwitchStartsOffAndNothingIsOffered() {
        Settings.VIEW_JSON.resetToDefault();
        assertFalse(Settings.VIEW_JSON.get());
        assertFalse(ViewJson.offered(message()));
        assertEquals(Collections.singletonList(MessageMenu.DETAILS), offered(message()));
        FrameLayout menu = new FrameLayout(Menu.activity);
        LocalIds.addToProfile(menu, 42, 0);
        assertEquals("no profile row either", 0, menu.getChildCount());
    }

    @Test public void theMenuOffersViewJsonBeforeDetailsOnlyWhenEverythingIsIn() {
        assertTrue(MessageMenuTools.any());
        List<Object> icons = new ArrayList<>(Collections.singletonList(0));
        List<Object> items = new ArrayList<>(Collections.singletonList("Message details"));
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        MessageMenuTools.offer(new Object(), message(), icons, items, options, true);
        assertEquals(Arrays.asList(MessageMenuTools.VIEW_JSON, MessageMenu.DETAILS), options);
        assertEquals("View JSON", items.get(0));
        assertEquals(DETAILS_ICON, icons.get(0));
        assertEquals(Settings.VIEW_JSON, MessageMenuTools.setting(MessageMenuTools.VIEW_JSON));
        assertTrue(MessageMenuTools.owns(MessageMenuTools.VIEW_JSON));

        Message unread = new Message();
        assertFalse("a message with no TL message behind it", ViewJson.offered(unread));
        PatchFamilyForTests.resetCapabilities();
        assertFalse("a build without the patch's part", ViewJson.offered(message()));
        PatchFamilyForTests.installed(PatchFamily.Capability.VIEW_JSON);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        assertFalse("paused", ViewJson.offered(message()));
        assertEquals(Collections.singletonList(MessageMenu.DETAILS), offered(message()));
    }

    @Test public void choosingItShowsTheMessagesJsonWithSearchCopyAndShare() throws Exception {
        Menu.selected = message();
        MessageMenu.chosen(new Object(), MessageMenuTools.VIEW_JSON);
        settle();
        AlertDialog dialog = shownDialog();
        assertEquals("View JSON", String.valueOf(shadowOf(dialog).getTitle()));
        assertEquals("the keyboard makes room", WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                dialog.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
        String json = shownText(dialog);
        JSONObject read = new JSONObject(json);
        assertEquals("Message", read.getString("_"));
        assertEquals(77, read.getInt("id"));
        assertTrue(read.getBoolean("out"));
        assertEquals(100123, read.getJSONObject("peer_id").getLong("chat_id"));
        assertTrue(report(), report().contains("view JSON shown 1"));
        assertNull("nothing hidden in this message, so no box", dialog.findViewById(android.R.id.checkbox));

        EditText search = dialog.findViewById(android.R.id.edit);
        assertEquals("Search", String.valueOf(search.getHint()));
        search.setText("CHAT_ID");
        assertEquals("    \"chat_id\": 100123,", shownText(dialog));
        search.setText("no such field");
        assertEquals("No lines match.", shownText(dialog));
        search.setText("");
        assertEquals(json, shownText(dialog));

        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
        settle();
        assertTrue("Copy leaves the dialog open", dialog.isShowing());
        ClipboardManager clipboard = (ClipboardManager) Menu.activity.getSystemService(Context.CLIPBOARD_SERVICE);
        assertEquals("the whole JSON, whatever the search shows", json, clipboard.getPrimaryClip().getItemAt(0).getText().toString());
        assertEquals("JSON copied", ShadowToast.getTextOfLatestToast());

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        settle();
        assertEquals(1, Menu.shared.size());
        File file = Menu.shared.get(0);
        assertEquals("message-100123-77.json", file.getName());
        assertEquals("hushtelegram_json", file.getParentFile().getName());
        assertEquals(json, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        Intent chooser = shadowOf(Menu.activity).getNextStartedActivity();
        assertEquals(Intent.ACTION_CHOOSER, chooser.getAction());
        Intent send = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
        assertEquals(Intent.ACTION_SEND, send.getAction());
        assertEquals("application/json", send.getType());
        assertEquals(Uri.parse("content://org.telegram.messenger.provider/cache/message-100123-77.json"),
                send.getParcelableExtra(Intent.EXTRA_STREAM));
        assertTrue((send.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0);
        assertTrue(report(), report().contains("view JSON shared 1"));
        assertFalse(report(), report().contains("threw"));
    }

    @Test public void aMessageThatLostItsTlMessageSaysSoAndOpensNothing() throws Exception {
        Menu.selected = new Message();
        MessageMenu.chosen(new Object(), MessageMenuTools.VIEW_JSON);
        settle();
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void theSwitchOffIgnoresTheChoice() throws Exception {
        Settings.VIEW_JSON.save(false);
        Menu.selected = message();
        MessageMenu.chosen(new Object(), MessageMenuTools.VIEW_JSON);
        settle();
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertNull(ShadowToast.getTextOfLatestToast());
    }

    @Test public void aShareSheetThatWontOpenSaysSo() throws Exception {
        ViewJson.share(new ShareRefusingContext(Menu.activity), "{}", "x.json");
        settle();
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        assertTrue(report(), report().contains("view JSON share"));
    }

    /** A screen whose share sheet won't open. */
    private static final class ShareRefusingContext extends android.content.ContextWrapper {
        ShareRefusingContext(Context base) { super(base); }
        @Override public void startActivity(Intent intent) { throw new android.content.ActivityNotFoundException("no share sheet"); }
    }

    @Test public void oldSharedFilesAreClearedAndNamesStayInTheFolder() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        File first = ViewJson.write(context, "{\"a\":1}", "a/b.json");
        assertEquals("a_b.json", first.getName());
        File old = new File(first.getParentFile(), "old.json");
        Files.write(old.toPath(), "{}".getBytes(StandardCharsets.UTF_8));
        assertTrue(old.setLastModified(System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000));
        ViewJson.write(context, "{}", "new.json");
        assertFalse("a day-old file is gone", old.exists());
        assertTrue(first.exists());
    }

    // ---- The profile menu --------------------------------------------------------------------

    @Test public void aPersonsProfileShowsTheUserAndTheFullUser() throws Exception {
        TLRPC.TL_user ann = new TLRPC.TL_user();
        ann.id = 42;
        ann.first_name = "Ann";
        ann.bot = true;
        ann.access_hash = 5551234567L;
        Telegram.users.put(Accounts.selected() + ":42", ann);
        FrameLayout menu = new FrameLayout(Menu.activity);
        LocalIds.addToProfile(menu, 42, 0);
        assertEquals("Show user and chat IDs' own row stays off", 1, menu.getChildCount());
        TextView row = (TextView) menu.getChildAt(0);
        assertEquals("View JSON", row.getText().toString());
        assertTrue(row.performClick());
        settle();
        assertEquals(1, ProfileMenu.dismisses);
        String hidden = shownText(shownDialog());
        JSONObject read = new JSONObject(hidden);
        assertEquals("TL_user", read.getJSONObject("user").getString("_"));
        assertEquals("Ann", read.getJSONObject("user").getString("first_name"));
        assertTrue(read.getJSONObject("user").getBoolean("bot"));
        assertEquals("the access hash stays hidden until asked", "<hidden>", read.getJSONObject("user").getString("access_hash"));
        assertFalse(hidden, hidden.contains("5551234567"));
        CheckBox keys = shownDialog().findViewById(android.R.id.checkbox);
        assertFalse(keys.isChecked());
        keys.performClick();
        assertEquals(5551234567L, new JSONObject(shownText(shownDialog())).getJSONObject("user").getLong("access_hash"));
        shownDialog().getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
        ClipboardManager clipboard = (ClipboardManager) Menu.activity.getSystemService(Context.CLIPBOARD_SERVICE);
        assertTrue("Copy takes what's shown", clipboard.getPrimaryClip().getItemAt(0).getText().toString().contains("5551234567"));
        keys.performClick();
        assertEquals(hidden, shownText(shownDialog()));
        assertTrue("full details Telegram hasn't loaded", read.isNull("full"));
        TLRPC.TL_userFull full = new TLRPC.TL_userFull();
        full.about = "Hi";
        Telegram.fulls.put(Accounts.selected() + ":42", full);
        assertEquals("Hi", new JSONObject(ViewJson.profileJson(Accounts.selected(), 42, 0)).getJSONObject("full").getString("about"));

        shownDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        settle();
        assertEquals("user-42.json", Menu.shared.get(0).getName());
    }

    @Test public void aGroupsOrChannelsProfileShowsTheChatAndTheFullChat() throws Exception {
        TLRPC.TL_channel channel = new TLRPC.TL_channel();
        channel.id = 900;
        channel.title = "News";
        Telegram.chats.put(Accounts.selected() + ":900", channel);
        TLRPC.TL_channelFull full = new TLRPC.TL_channelFull();
        full.id = 900;
        full.participants_count = 12;
        Telegram.chatFulls.put(Accounts.selected() + ":900", full);
        Settings.SHOW_LOCAL_IDS.save(true);
        FrameLayout menu = new FrameLayout(Menu.activity);
        LocalIds.addToProfile(menu, 0, 900);
        assertEquals("the ID row, then View JSON last", 2, menu.getChildCount());
        TextView row = (TextView) menu.getChildAt(1);
        assertEquals("View JSON", row.getText().toString());
        assertTrue(row.performClick());
        settle();
        JSONObject read = new JSONObject(shownText(shownDialog()));
        assertEquals("News", read.getJSONObject("chat").getString("title"));
        assertEquals("TL_channelFull", read.getJSONObject("full").getString("_"));
        assertEquals(12, read.getJSONObject("full").getInt("participants_count"));
    }

    @Test public void pauseHidesABuiltRowAndATapThenDoesNothing() throws Exception {
        FrameLayout menu = new FrameLayout(Menu.activity);
        LocalIds.addToProfile(menu, 42, 0);
        View row = menu.getChildAt(0);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.GONE, row.getVisibility());
        row.performClick();
        settle();
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        PauseForTests.resume();
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.VISIBLE, row.getVisibility());
        FrameLayout paused = new FrameLayout(Menu.activity);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        LocalIds.addToProfile(paused, 42, 0);
        assertEquals(0, paused.getChildCount());
    }

    @Test public void invalidProfilesGetNoRow() {
        for (long[] invalid : new long[][] {{0, 0}, {1, 2}, {-1, 0}, {0, -1}}) {
            FrameLayout menu = new FrameLayout(Menu.activity);
            LocalIds.addToProfile(menu, invalid[0], invalid[1]);
            assertEquals(Arrays.toString(invalid), 0, menu.getChildCount());
        }
    }

    @Test public void everyToastFitsTwoShortLinesInEveryLanguage() {
        for (String toast : new String[]{"JSON copied", "Couldn't copy that. Try again.", "Couldn't complete that action. Try again."}) {
            assertFitsATwoLineToast("en", toast);
            for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr", "zh-hans"}) {
                String row = L10nTablesForTests.of(language).get(toast);
                assertNotNull(language + ": " + toast, row);
                assertFitsATwoLineToast(language, row);
            }
        }
    }

    /**
     * A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters.
     * Chinese breaks between letters, each about as wide as two Latin ones.
     */
    private static void assertFitsATwoLineToast(String language, String text) {
        if (language.equals("zh-hans")) {
            int width = 0;
            for (int i = 0; i < text.length(); i++) width += text.charAt(i) >= 0x2E80 ? 2 : 1;
            assertTrue(language + ": " + text, width <= 56);
            return;
        }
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
