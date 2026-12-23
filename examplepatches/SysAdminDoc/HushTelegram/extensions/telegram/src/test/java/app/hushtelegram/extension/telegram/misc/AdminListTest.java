/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.ui.DialogThemeForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import org.robolectric.shadows.ShadowAlertDialog;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLRPC;

/** Administrators (#143): the profile row, the request, and the list and rights it shows. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {AdminListTest.Telegram.class, AdminListTest.ProfileMenu.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class AdminListTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** What MessagesController holds, and the requests sent through ConnectionsManager. */
    @Implements(value = AdminList.class, isInAndroidSdk = false)
    public static class Telegram {
        static final Map<Long, Object> chats = new HashMap<>(), chatFulls = new HashMap<>(), users = new HashMap<>();
        static final List<Object> requests = new ArrayList<>();
        static final List<RequestDelegate> callbacks = new ArrayList<>();
        static boolean sends = true;

        @Implementation protected static Object chat(int account, long id) { return chats.get(id); }
        @Implementation protected static Object chatFull(int account, long id) { return chatFulls.get(id); }
        @Implementation protected static Object user(int account, long id) { return users.get(id); }
        @Implementation protected static Object request(int account, long chatId) { return "admins of " + chatId; }
        @Implementation protected static Class<?> requestDelegate() { return RequestDelegate.class; }
        @Implementation protected static boolean sendRequest(int account, Object request, Object callback) {
            if (!sends) return false;
            requests.add(request);
            callbacks.add((RequestDelegate) callback);
            return true;
        }
        @Implementation protected static String errorText(Object error) { return ((TLRPC.TL_error) error).text; }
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
        PatchFamilyForTests.installed(PatchFamily.Capability.ADMIN_LIST);
        Settings.ADMIN_LIST.save(true);
        controller = Robolectric.buildActivity(Activity.class).setup();
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        Settings.ADMIN_LIST.resetToDefault();
        Settings.SHOW_LOCAL_IDS.resetToDefault();
        Settings.VIEW_JSON.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        AdminList.resetForTests();
        Telegram.chats.clear();
        Telegram.chatFulls.clear();
        Telegram.users.clear();
        Telegram.requests.clear();
        Telegram.callbacks.clear();
        Telegram.sends = true;
        ProfileMenu.dismisses = 0;
        HookStatus.clear();
        ShadowAlertDialog.reset();
        if (controller != null) {
            controller.pause().stop().destroy();
            controller = null;
        }
    }

    @Test public void aSupergroupsMenuGetsAdministratorsWithTheCountTelegramGave() {
        supergroup(900, false, 3);
        Settings.SHOW_LOCAL_IDS.save(true);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        assertEquals("the ID row, then Administrators", 2, menu.getChildCount());
        assertEquals("Administrators (3)", ((TextView) menu.getChildAt(1)).getText().toString());
    }

    @Test public void withoutACountTheRowSaysAdministratorsAlone() {
        supergroup(900, false, 0);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        assertEquals("Administrators", rowText(menu));
    }

    @Test public void aPersonsProfileAChatTelegramDoesntHaveAndTheSwitchOffGetNoRow() {
        supergroup(900, false, 3);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 42, 0);
        LocalIds.addToProfile(menu, 0, 901);
        assertEquals(0, menu.getChildCount());
        Settings.ADMIN_LIST.save(false);
        LocalIds.addToProfile(menu, 0, 900);
        assertEquals(0, menu.getChildCount());
        Settings.ADMIN_LIST.save(true);
        PatchFamilyForTests.resetCapabilities();
        LocalIds.addToProfile(menu, 0, 900);
        assertEquals("a build without the stubs gets no row", 0, menu.getChildCount());
    }

    @Test public void tappingAsksTelegramAndListsTheOwnerFirstWithEachTitle() throws Exception {
        supergroup(900, false, 0);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        assertTrue(menu.getChildAt(0).performClick());
        assertEquals(1, ProfileMenu.dismisses);
        assertEquals(Arrays.asList((Object) "admins of 900"), Telegram.requests);
        // The list is up at once, saying it's loading.
        assertTrue(texts(shown()).contains("Loading..."));

        answer(0, participants(admin(7, null, rights("ban_users", "pin_messages", "manage_linked_peers")),
                creator(5, "Founder", rights("change_info", "delete_messages", "add_admins")), admin(8, "", null)),
                user(5, "Ada", "Lovelace", null), user(7, null, null, "bob"));
        AlertDialog list = shown();
        assertEquals("Administrators (3)", title(list));
        assertEquals(Arrays.asList("Ada Lovelace", "Founder", "@bob", "Admin", "User ID 8", "Admin"), rows(list));
        assertFalse(texts(list).contains("Loading..."));

        clickRow(list, 0);
        assertEquals("Ada Lovelace", title(shown()));
        assertEquals("Founder\n\nChange Group Info\nDelete Messages\nAdd New Admins", message(shown()));
        clickRow(list, 1);
        assertEquals("a right this doesn't know yet shows under its field name",
                "Admin\n\nBan Users\nPin Messages\nmanage linked peers", message(shown()));
        clickRow(list, 2);
        assertEquals("Admin\n\nTelegram doesn't list this admin's rights.", message(shown()));

        // The next menu knows the count from the list.
        FrameLayout again = menu();
        LocalIds.addToProfile(again, 0, 900);
        assertEquals("Administrators (3)", rowText(again));
        assertTrue(report().contains("administrators shown 1"));
    }

    @Test public void overADarkTelegramTheListAndItsRowsReadOnDark() throws Exception {
        DialogThemeForTests.lightWindow(controller.get());
        supergroup(900, false, 0);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        assertTrue(Utils.buildDark(() -> menu.getChildAt(0).performClick()));
        AlertDialog list = shown();
        assertEquals(Collections.emptyList(), DialogThemeForTests.notDark(list));
        answer(0, participants(creator(5, "Founder", rights("change_info"))), user(5, "Ada", "Lovelace", null));
        List<String> dark = new ArrayList<>();
        DialogThemeForTests.words(list(list).getAdapter().getView(0, null, list(list)), dark);
        assertEquals(Collections.emptyList(), dark);
        Utils.buildDark(() -> {
            clickRow(list, 0);
            return null;
        });
        assertEquals("Ada Lovelace", title(shown()));
        assertEquals(Collections.emptyList(), DialogThemeForTests.notDark(shown()));
    }

    @Test public void aChannelsRightsReadAsTelegramsChannelScreenLabelsThem() throws Exception {
        supergroup(900, true, 2);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        menu.getChildAt(0).performClick();
        answer(0, participants(admin(7, "Editor", rights("change_info", "post_messages", "delete_messages", "invite_users", "manage_call"))),
                user(7, "Eve", null, null));
        clickRow(shown(), 0);
        assertEquals("Editor\n\nChange Channel Info\nPost Messages\nDelete Messages of Others\nAdd Users\nManage Live Streams",
                message(shown()));
    }

    @Test public void anAdminWithEveryRightOffSaysSo() throws Exception {
        supergroup(900, false, 1);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        menu.getChildAt(0).performClick();
        answer(0, participants(admin(7, null, rights())), user(7, "Eve", null, null));
        clickRow(shown(), 0);
        assertEquals("Admin\n\nNo admin rights are turned on.", message(shown()));
    }

    @Test public void aRefusalSaysWhyInPlaceOfTheList() throws Exception {
        supergroup(900, false, 0);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        menu.getChildAt(0).performClick();
        refuse(0, "CHAT_ADMIN_REQUIRED");
        assertTrue(texts(shown()).contains("Telegram only shows this chat's administrators to its admins."));
        assertEquals(0, rows(shown()).size());

        menu.getChildAt(0).performClick();
        refuse(1, "FLOOD_WAIT_30");
        assertTrue(texts(shown()).contains("Wait 30 seconds, then try again."));

        menu.getChildAt(0).performClick();
        answer(2, participants());
        assertTrue(texts(shown()).contains("No administrators to show."));

        // A build that can't send it says so too.
        Telegram.sends = false;
        menu.getChildAt(0).performClick();
        assertTrue(texts(shown()).contains("Couldn't complete that action. Try again."));
        assertEquals(3, Telegram.requests.size());
    }

    @Test public void aBasicGroupListsItsLoadedAdminsWithTitlesOnlyAndAsksNothing() throws Exception {
        TLRPC.TL_chat chat = new TLRPC.TL_chat();
        chat.id = 700;
        Telegram.chats.put(700L, chat);
        TLRPC.TL_chatFull full = new TLRPC.TL_chatFull();
        full.participants = new TLRPC.TL_chatParticipants();
        full.participants.participants.add(member(new TLRPC.TL_chatParticipant(), 9));
        full.participants.participants.add(member(new TLRPC.TL_chatParticipantAdmin(), 6));
        full.participants.participants.add(member(new TLRPC.TL_chatParticipantCreator(), 5));
        Telegram.chatFulls.put(700L, full);
        Telegram.users.put(5L, user(5, "Ada", null, null));
        Telegram.users.put(6L, user(6, null, null, null));
        ((TLRPC.User) Telegram.users.get(6L)).deleted = true;
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 700);
        assertEquals("Administrators (2)", rowText(menu));
        menu.getChildAt(0).performClick();
        settle();
        assertEquals(0, Telegram.requests.size());
        AlertDialog list = shown();
        assertEquals(Arrays.asList("Ada", "Owner", "Deleted Account", "Admin"), rows(list));
        clickRow(list, 1);
        assertEquals("Admin\n\nTelegram doesn't list this admin's rights.", message(shown()));
    }

    @Test public void pauseHidesABuiltRowAndATapThenAsksNothing() throws Exception {
        supergroup(900, false, 3);
        FrameLayout menu = menu();
        LocalIds.addToProfile(menu, 0, 900);
        View row = menu.getChildAt(0);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.GONE, row.getVisibility());
        assertTrue(row.performClick());
        assertEquals(0, Telegram.requests.size());
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        PauseForTests.resume();
        FrameLayout fresh = menu();
        Settings.ADMIN_LIST.save(false);
        LocalIds.addToProfile(fresh, 0, 900);
        assertEquals(0, fresh.getChildCount());
    }

    @Test public void theRightsFollowTheOrderOfTelegramsAdminScreen() {
        assertEquals(Arrays.asList("change_info", "post_messages", "edit_messages", "delete_messages", "ban_users",
                "invite_users", "pin_messages", "post_stories", "edit_stories", "delete_stories", "manage_direct_messages",
                "manage_topics", "manage_ranks", "manage_call", "anonymous", "add_admins"), Arrays.asList(AdminList.RIGHTS));
        TLRPC.TL_chatAdminRights all = rights(AdminList.RIGHTS);
        all.other = true;
        all.flags = 0xffff;
        assertEquals(Arrays.asList("Change Group Info", "Post Messages", "Edit Messages of Others", "Delete Messages", "Ban Users",
                "Invite Users via Link", "Pin Messages", "Post Stories", "Edit Stories of Others", "Delete Stories of Others",
                "Manage Direct Messages", "Manage topics", "Edit Member Tags", "Manage Live Streams", "Remain Anonymous",
                "Add New Admins"), AdminList.rights(all, false));
    }

    // Helpers.

    private FrameLayout menu() {
        return new FrameLayout(controller.get());
    }

    private static String rowText(FrameLayout menu) {
        return ((TextView) menu.getChildAt(menu.getChildCount() - 1)).getText().toString();
    }

    private static void supergroup(long id, boolean broadcast, int admins) {
        TLRPC.TL_channel chat = new TLRPC.TL_channel();
        chat.id = id;
        chat.broadcast = broadcast;
        chat.megagroup = !broadcast;
        Telegram.chats.put(id, chat);
        TLRPC.TL_channelFull full = new TLRPC.TL_channelFull();
        full.id = id;
        full.admins_count = admins;
        Telegram.chatFulls.put(id, full);
    }

    private static TLRPC.TL_chatAdminRights rights(String... on) {
        TLRPC.TL_chatAdminRights rights = new TLRPC.TL_chatAdminRights();
        try {
            for (String name : on) TLRPC.TL_chatAdminRights.class.getField(name).setBoolean(rights, true);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
        return rights;
    }

    private static TLRPC.ChannelParticipant admin(long id, String rank, TLRPC.TL_chatAdminRights rights) {
        return participant(new TLRPC.TL_channelParticipantAdmin(), id, rank, rights);
    }

    private static TLRPC.ChannelParticipant creator(long id, String rank, TLRPC.TL_chatAdminRights rights) {
        return participant(new TLRPC.TL_channelParticipantCreator(), id, rank, rights);
    }

    private static TLRPC.ChannelParticipant participant(TLRPC.ChannelParticipant participant, long id, String rank,
                                                        TLRPC.TL_chatAdminRights rights) {
        TLRPC.TL_peerUser peer = new TLRPC.TL_peerUser();
        peer.user_id = id;
        participant.peer = peer;
        participant.rank = rank;
        participant.admin_rights = rights;
        return participant;
    }

    private static TLRPC.ChatParticipant member(TLRPC.ChatParticipant member, long id) {
        member.user_id = id;
        return member;
    }

    private static TLRPC.TL_channels_channelParticipants participants(TLRPC.ChannelParticipant... admins) {
        TLRPC.TL_channels_channelParticipants answer = new TLRPC.TL_channels_channelParticipants();
        answer.participants.addAll(Arrays.asList(admins));
        answer.count = admins.length;
        return answer;
    }

    private static TLRPC.User user(long id, String first, String last, String username) {
        TLRPC.TL_user user = new TLRPC.TL_user();
        user.id = id;
        user.first_name = first;
        user.last_name = last;
        user.username = username;
        return user;
    }

    /** Telegram answers request [index] with [answer] and the users it names. */
    private static void answer(int index, TLRPC.TL_channels_channelParticipants answer, TLRPC.User... users) throws Exception {
        answer.users.addAll(Arrays.asList(users));
        Telegram.callbacks.get(index).run(answer, null);
        settle();
    }

    private static void refuse(int index, String code) throws Exception {
        Telegram.callbacks.get(index).run(null, new TLRPC.TL_error(400, code));
        settle();
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static AlertDialog shown() {
        AlertDialog dialog = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        return dialog;
    }

    private static String title(AlertDialog dialog) {
        return String.valueOf(Shadows.shadowOf(dialog).getTitle());
    }

    private static String message(AlertDialog dialog) {
        return ((TextView) dialog.findViewById(android.R.id.message)).getText().toString();
    }

    /** Each row's two lines, in order. */
    private static List<String> rows(AlertDialog dialog) {
        List<String> lines = new ArrayList<>();
        ListView list = list(dialog);
        if (list == null || list.getVisibility() != View.VISIBLE || list.getAdapter() == null) return lines;
        for (int i = 0; i < list.getAdapter().getCount(); i++) {
            View row = list.getAdapter().getView(i, null, list);
            lines.add(((TextView) row.findViewById(android.R.id.text1)).getText().toString());
            lines.add(((TextView) row.findViewById(android.R.id.text2)).getText().toString());
        }
        return lines;
    }

    private static void clickRow(AlertDialog dialog, int position) {
        ListView list = list(dialog);
        assertTrue(list.performItemClick(list.getAdapter().getView(position, null, list), position, position));
    }

    private static ListView list(AlertDialog dialog) {
        List<View> found = new ArrayList<>();
        walk(dialog.getWindow().getDecorView(), found);
        for (View view : found) if (view instanceof ListView) return (ListView) view;
        return null;
    }

    /** The visible text views' text in the dialog. */
    private static List<String> texts(AlertDialog dialog) {
        List<View> found = new ArrayList<>();
        walk(dialog.getWindow().getDecorView(), found);
        List<String> texts = new ArrayList<>();
        for (View view : found) {
            if (view instanceof TextView && view.getVisibility() == View.VISIBLE) texts.add(((TextView) view).getText().toString());
        }
        return texts;
    }

    private static void walk(View view, List<View> into) {
        into.add(view);
        if (!(view instanceof ViewGroup) || view instanceof ListView) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), into);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }
}
