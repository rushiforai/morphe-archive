package app.hushmessenger.extension;

import android.app.AlarmManager;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlarmManager;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class ScheduledMessagesTest {
    private static final long NOW = 1_800_000_000_000L;

    /** One send the reply was handed: the chat its intent named, the address it carried and the text. */
    private static final class Sent {
        final String thread, address, text;

        Sent(Intent reply, String text) {
            thread = reply.getStringExtra(ScheduledMessages.THREAD_EXTRA);
            address = String.valueOf(reply.getData());
            this.text = text;
        }

        @Override public String toString() {
            return thread + ":" + text;
        }
    }

    private Context context;
    private final List<Sent> sent = new ArrayList<>();
    private Object answer;
    private long now;

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().putBoolean(ScheduledMessages.KEY, true).commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        ShadowAlarmManager.reset();
        ShadowAlarmManager.setCanScheduleExactAlarms(true);
        File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        account("100");
        ChatHiding.resetForTests();
        PreviewTaps.resetForTests();
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
        ScheduledMessages.resetForTests();
        now = NOW;
        answer = CompletableFuture.completedFuture(null);
        ScheduledMessages.clock = () -> now;
        ScheduledMessages.ready = () -> true;
        ScheduledMessages.worker = Runnable::run;
        ScheduledMessages.sender = (from, reply, text) -> {
            sent.add(new Sent(reply, text));
            if (answer instanceof RuntimeException) throw (RuntimeException) answer;
            return answer;
        };
    }

    @After public void restore() {
        ScheduledMessages.clock = System::currentTimeMillis;
        ScheduledMessages.ready = Settings::scheduledSends;
        ScheduledMessages.sender = Settings::scheduledSendText;
        ScheduledMessages.worker = Runnable::run;
        ScheduledMessages.resetForTests();
        ShadowAlarmManager.reset();
    }

    private void account(String id) throws IOException {
        assertTrue(new File(context.getDatabasePath(ChatHiding.KEY).getParentFile(), "msys_database_" + id).createNewFile());
    }

    private void signOut(String id) {
        assertTrue(new File(context.getDatabasePath(ChatHiding.KEY).getParentFile(), "msys_database_" + id).delete());
    }

    private ShadowAlarmManager alarms() {
        return shadowOf(context.getSystemService(AlarmManager.class));
    }

    private ShadowAlarmManager.ScheduledAlarm alarm() {
        List<ShadowAlarmManager.ScheduledAlarm> armed = alarms().getScheduledAlarms();
        assertTrue("one alarm at a time: " + armed.size(), armed.size() <= 1);
        return armed.isEmpty() ? null : armed.get(0);
    }

    /** What a reboot or a force stop does to the alarm. ShadowAlarmManager.reset() only clears its static flags. */
    private void dropAlarms() {
        AlarmManager manager = context.getSystemService(AlarmManager.class);
        for (ShadowAlarmManager.ScheduledAlarm armed : alarms().getScheduledAlarms()) {
            if (armed.operation != null) manager.cancel(armed.operation);
            else if (armed.onAlarmListener != null) manager.cancel(armed.onAlarmListener);
        }
        assertNull(alarm());
    }

    private String text(String key, Object... arguments) {
        return new SettingsText(context).get(key, arguments);
    }

    private List<String> waiting() {
        List<String> all = new ArrayList<>();
        for (ScheduledMessages.Waiting message : ScheduledMessages.list(context))
            all.add(message.thread + ":" + message.text + (message.missed ? " missed" : ""));
        return all;
    }

    private ArrayList<Object> menuRows(ChatHidingTest.Summary chat, Object mute) {
        ArrayList<Object> rows = new ArrayList<>(Arrays.asList(mute, null, null));
        ChatHiding.menuRows(new ChatHidingTest.Menu(chat), rows);
        return rows;
    }

    @Test public void aChatsMenuGetsScheduleAMessageThatOpensTheSheetForThatChat() {
        Object mute = new Object();
        ChatHidingTest.Summary ana = new ChatHidingTest.Summary("ONE_TO_ONE:200:100");
        ana.name = "Ana";
        ArrayList<Object> rows = menuRows(ana, mute);
        assertSame(mute, rows.get(0));
        ChatHidingTest.Built row = (ChatHidingTest.Built) rows.get(1);
        assertNull(rows.get(2));
        assertEquals(ScheduledMessages.ROW_ID, row.builder.id);
        assertEquals("hush_schedule_message", row.name);
        assertEquals(text("scheduled_messages_row"), row.builder.label.toString());
        assertEquals("No calendar icon in this menu, so the clock", ChatHidingTest.Icons.CLOCK, row.builder.picture);

        assertTrue(ChatHiding.menuTapped(new ChatHidingTest.Menu(ana), ScheduledMessages.ROW_ID));
        Intent opened = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals(HostScreens.intentFor(context, HostScreens.SETTINGS).getComponent(), opened.getComponent());
        assertEquals("ONE_TO_ONE:200:100", opened.getStringExtra(ScheduledMessages.OPEN_EXTRA));
        assertEquals("Ana", opened.getStringExtra(ScheduledMessages.NAME_EXTRA));
        assertTrue("settings left open behind Messenger would come forward without the sheet",
            (opened.getFlags() & Intent.FLAG_ACTIVITY_CLEAR_TASK) != 0);
        assertFalse("Messenger's own rows stay its own", ChatHiding.menuTapped(new ChatHidingTest.Menu(ana), 0x4b));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theRowStaysOutWhenItsOffPausedOrThisMessengerCantSend() {
        Object mute = new Object();
        ChatHidingTest.Summary chat = new ChatHidingTest.Summary("ONE_TO_ONE:200:100");
        Settings.preferences.edit().putBoolean(ScheduledMessages.KEY, false).commit();
        assertEquals(Arrays.asList(mute, null, null), menuRows(chat, mute));
        Settings.preferences.edit().putBoolean(ScheduledMessages.KEY, true).putBoolean("paused", true).commit();
        assertEquals(Arrays.asList(mute, null, null), menuRows(chat, mute));
        Settings.preferences.edit().putBoolean("paused", false).commit();
        ScheduledMessages.ready = () -> false;
        assertEquals(Arrays.asList(mute, null, null), menuRows(chat, mute));
        assertFalse("and its switch says why", Settings.available(ScheduledMessages.KEY));
        // A stale menu's tap after the switch went off opens nothing.
        Settings.preferences.edit().putBoolean(ScheduledMessages.KEY, false).commit();
        assertTrue(ChatHiding.menuTapped(new ChatHidingTest.Menu(chat), ScheduledMessages.ROW_ID));
        assertNull(shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
    }

    @Test public void aNewMessageNeedsWordsATimeAMinuteOutAndRoomOnTheList() throws Exception {
        assertEquals("scheduled_messages_no_text", ScheduledMessages.add(context, "t", "Ana", "  ", NOW + 3_600_000));
        assertEquals("scheduled_messages_too_soon", ScheduledMessages.add(context, "t", "Ana", "hi", NOW + 59_000));
        assertTrue(waiting().isEmpty());
        assertNull(alarm());
        for (int i = 0; i < ScheduledMessages.MAX_WAITING; i++) assertNull(ScheduledMessages.add(context, "t", "Ana", "hi " + i, NOW + 60_000 + i));
        assertEquals("scheduled_messages_full", ScheduledMessages.add(context, "t", "Ana", "one more", NOW + 3_600_000));
        // Signed out, there's no account to keep one under.
        signOut("100");
        assertEquals("scheduled_messages_failed", ScheduledMessages.add(context, "t", "Ana", "nobody", NOW + 3_600_000));
        // The limit is per account: another account on this phone has its own fifty, and sees none of the first one's.
        account("300");
        assertTrue(ScheduledMessages.list(context).isEmpty());
        assertNull(ScheduledMessages.add(context, "t", "Ana", "from 300", NOW + 3_600_000));
        String long_ = new String(new char[ScheduledMessages.MAX_LENGTH + 10]).replace('\0', 'a');
        assertNull(ScheduledMessages.add(context, "t", "Ana", long_, NOW + 3_600_001));
        assertEquals(2, ScheduledMessages.list(context).size());
        assertEquals(ScheduledMessages.MAX_LENGTH, ScheduledMessages.list(context).get(1).text.length());
    }

    @Test public void theAlarmIsSetForTheSoonestMessageExactWhenAndroidAllowsIt() {
        assertNull(ScheduledMessages.add(context, "t_ben", "Ben", "later", NOW + 7_200_000));
        assertNull(ScheduledMessages.add(context, "t_ana", "Ana", "sooner", NOW + 3_600_000));
        ShadowAlarmManager.ScheduledAlarm armed = alarm();
        assertNotNull(armed);
        assertEquals(NOW + 3_600_000, armed.getTriggerAtMs());
        assertEquals(AlarmManager.RTC_WAKEUP, armed.getType());
        assertTrue(armed.isAllowWhileIdle());
        assertEquals(ShadowAlarmManager.WINDOW_EXACT, armed.getWindowLengthMs());
        assertNotNull("the receiver the patch declares takes it", armed.operation);

        if (Build.VERSION.SDK_INT >= 31) {
            // Without Alarms and reminders it still goes off, just maybe a little late.
            ShadowAlarmManager.setCanScheduleExactAlarms(false);
            assertFalse(ScheduledMessages.exactAlarms(context));
            ScheduledMessages.arm(context);
            armed = alarm();
            assertEquals(NOW + 3_600_000, armed.getTriggerAtMs());
            assertNotEquals(ShadowAlarmManager.WINDOW_EXACT, armed.getWindowLengthMs());
        } else {
            assertTrue(ScheduledMessages.exactAlarms(context));
        }

        String sooner = ScheduledMessages.list(context).get(0).id;
        assertTrue(ScheduledMessages.cancel(context, sooner));
        assertEquals(NOW + 7_200_000, alarm().getTriggerAtMs());
        assertTrue(ScheduledMessages.cancel(context, ScheduledMessages.list(context).get(0).id));
        assertNull("nothing waiting, no alarm", alarm());
        assertFalse(ScheduledMessages.cancel(context, sooner));
    }

    @Test public void theAlarmSendsWhatsDueThroughTheReplyAndArmsTheNext() {
        assertNull(ScheduledMessages.add(context, "ONE_TO_ONE:200:100", "Ana", "happy birthday", NOW + 3_600_000));
        assertNull(ScheduledMessages.add(context, "GROUP:77", "Team", "standup", NOW + 7_200_000));
        now = NOW + 3_600_000 + 4_000;
        new ScheduledSendReceiver().onReceive(context, new Intent(ScheduledMessages.ACTION));
        assertEquals(1, sent.size());
        assertEquals("ONE_TO_ONE:200:100", sent.get(0).thread);
        assertEquals("hushmessenger://scheduled", sent.get(0).address);
        assertEquals("happy birthday", sent.get(0).text);
        assertEquals(Arrays.asList("GROUP:77:standup"), waiting());
        assertEquals(NOW + 7_200_000, alarm().getTriggerAtMs());
        assertTrue(Settings.lastActive(ScheduledMessages.KEY) > 0);

        // The same alarm again sends nothing twice.
        new ScheduledSendReceiver().onReceive(context, new Intent(ScheduledMessages.ACTION));
        assertEquals(1, sent.size());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aMessageThatCantGoOutStaysOnTheListAsMissed() throws Exception {
        // Due over an hour ago: the phone was off.
        assertNull(ScheduledMessages.add(context, "t_late", "Late", "late", NOW + 60_000));
        // Written on another account than the one signed in now.
        assertNull(ScheduledMessages.add(context, "t_other", "Other", "other", NOW + 60_000 + ScheduledMessages.LATE_MS));
        // Turned down by Messenger: no account, a failed send, a send that threw.
        assertNull(ScheduledMessages.add(context, "t_none", "None", "none", NOW + 60_000 + ScheduledMessages.LATE_MS));
        now = NOW + 60_000 + ScheduledMessages.LATE_MS + 1;
        signOut("100");
        account("300");
        answer = null;
        ScheduledMessages.sendDue(context);
        assertTrue("nothing goes out from another account", sent.isEmpty());
        signOut("300");
        account("100");
        assertEquals(Arrays.asList("t_late:late missed", "t_other:other missed", "t_none:none missed"), waiting());
        assertNull("missed messages don't arm anything", alarm());

        CompletableFuture<Object> failed = new CompletableFuture<>();
        failed.completeExceptionally(new IllegalStateException("no network"));
        for (Object outcome : new Object[] {null, failed, new IllegalStateException("gone")}) {
            sent.clear();
            answer = outcome;
            assertNull(ScheduledMessages.add(context, "t_now", "Now", "now", now + 60_000));
            now += 60_000;
            assertEquals(0, ScheduledMessages.sendDue(context));
            assertEquals(1, sent.size());
            assertTrue(String.valueOf(outcome), waiting().contains("t_now:now missed"));
            ScheduledMessages.cancel(context, ScheduledMessages.list(context).get(ScheduledMessages.list(context).size() - 1).id);
        }

        // Due while the switch was off, paused or the build couldn't send.
        answer = CompletableFuture.completedFuture(null);
        sent.clear();
        for (Runnable off : new Runnable[] {
            () -> Settings.preferences.edit().putBoolean(ScheduledMessages.KEY, false).commit(),
            () -> Settings.preferences.edit().putBoolean("paused", true).commit(),
            () -> ScheduledMessages.ready = () -> false,
        }) {
            assertNull(ScheduledMessages.add(context, "t_off", "Off", "off", now + 60_000));
            off.run();
            now += 60_000;
            assertEquals(0, ScheduledMessages.sendDue(context));
            Settings.preferences.edit().putBoolean(ScheduledMessages.KEY, true).putBoolean("paused", false).commit();
            ScheduledMessages.ready = () -> true;
        }
        assertTrue(sent.isEmpty());
        assertEquals(3, waiting().stream().filter(line -> line.equals("t_off:off missed")).count());
    }

    @Test public void aRebootOrAnUpdateArmsTheAlarmAgainWithoutSending() {
        assertNull(ScheduledMessages.add(context, "t_ana", "Ana", "hi", NOW + 3_600_000));
        for (String action : new String[] {Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED}) {
            dropAlarms();
            new ScheduledSendReceiver().onReceive(context, new Intent(action));
            assertEquals(action, NOW + 3_600_000, alarm().getTriggerAtMs());
        }
        assertTrue(sent.isEmpty());
        // So does Messenger's own start, after a force stop took the alarm away.
        dropAlarms();
        Settings.initialize(context);
        assertEquals(NOW + 3_600_000, alarm().getTriggerAtMs());
    }

    private static List<String> texts(View root) {
        List<String> all = new ArrayList<>();
        if (root instanceof TextView && !(root instanceof EditText)) all.add(((TextView) root).getText().toString());
        if (root instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) root).getChildCount(); i++) all.addAll(texts(((ViewGroup) root).getChildAt(i)));
        return all;
    }

    /** #275: the chat menu's row opens the sheet alone, Schedule saves and goes back to Messenger. */
    @Test public void theSheetSchedulesTheMessageAndClosesBackToMessenger() {
        Intent intent = HostScreens.intentFor(context, HostScreens.SETTINGS)
            .putExtra(ScheduledMessages.OPEN_EXTRA, "ONE_TO_ONE:200:100").putExtra(ScheduledMessages.NAME_EXTRA, "Ana");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            SettingsActivity page = screen.get();
            View settings = ((ViewGroup) page.findViewById(android.R.id.content)).getChildAt(0);
            assertEquals("Settings doesn't show behind the sheet", View.INVISIBLE, settings.getVisibility());
            shadowOf(Looper.getMainLooper()).idle();
            Dialog sheet = ShadowDialog.getLatestDialog();
            assertNotNull(sheet);
            assertSame(sheet, page.scheduledMessages.openSheet());
            View root = sheet.getWindow().getDecorView();
            assertTrue(texts(root).contains(text("scheduled_messages_to", "Ana")));
            long first = ScheduledMessagesRow.firstPick(NOW);
            assertTrue(first >= NOW + ScheduledMessagesRow.FIRST_PICK_MS && first < NOW + ScheduledMessagesRow.FIRST_PICK_MS + 5 * 60_000);

            Button schedule = root.findViewWithTag("scheduled_messages_schedule");
            schedule.performClick();
            assertEquals(text("scheduled_messages_no_text"), ShadowToast.getTextOfLatestToast());
            assertTrue(sheet.isShowing());

            ((EditText) root.findViewWithTag("scheduled_messages_field")).setText("see you at 8");
            schedule.performClick();
            shadowOf(Looper.getMainLooper()).idle();
            assertEquals(Arrays.asList("ONE_TO_ONE:200:100:see you at 8"), waiting());
            ScheduledMessages.Waiting saved = ScheduledMessages.list(context).get(0);
            assertEquals("Ana", saved.name);
            assertEquals(first, saved.at);
            assertEquals(text("scheduled_messages_saved", page.scheduledMessages.when(first)), ShadowToast.getTextOfLatestToast());
            assertFalse(sheet.isShowing());
            assertTrue("Schedule leaves settings too", page.isFinishing());
            assertEquals(first, alarm().getTriggerAtMs());
        }
    }

    @Test public void turningThePhoneKeepsWhatWasWritten() {
        Intent intent = HostScreens.intentFor(context, HostScreens.SETTINGS)
            .putExtra(ScheduledMessages.OPEN_EXTRA, "ONE_TO_ONE:200:100").putExtra(ScheduledMessages.NAME_EXTRA, "Ana");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            shadowOf(Looper.getMainLooper()).idle();
            ((EditText) ShadowDialog.getLatestDialog().getWindow().getDecorView().findViewWithTag("scheduled_messages_field")).setText("half written");
            SettingsActivity before = screen.get();
            screen.recreate();
            shadowOf(Looper.getMainLooper()).idle();
            assertFalse("A rotation isn't Cancel", before.isFinishing());
            Dialog sheet = screen.get().scheduledMessages.openSheet();
            assertNotNull(sheet);
            assertEquals("half written", ((EditText) sheet.getWindow().getDecorView().findViewWithTag("scheduled_messages_field")).getText().toString());
            sheet.getWindow().getDecorView().findViewWithTag("scheduled_messages_close").performClick();
            shadowOf(Looper.getMainLooper()).idle();
            assertTrue("Cancel goes back to Messenger", screen.get().isFinishing());
            assertTrue(waiting().isEmpty());
        }
    }

    @Test public void settingsListWhatsWaitingWithCancelAndMissedOnesWithRemove() {
        assertNull(ScheduledMessages.add(context, "t_ana", "Ana", "lunch?", NOW + 3 * 3_600_000));
        assertNull(ScheduledMessages.add(context, "t_ben", "", "late one", NOW + 60_000));
        now = NOW + 60_000 + ScheduledMessages.LATE_MS + 1;
        ScheduledMessages.sendDue(context);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View list = screen.get().getWindow().getDecorView().findViewWithTag("scheduled_messages_list");
            assertNotNull(list);
            List<String> shown = texts(list);
            assertTrue(shown.toString(), shown.contains("Ana"));
            assertTrue(shown.contains("lunch?"));
            assertTrue("an unnamed chat", shown.contains(text("hidden_chats_unnamed")));
            ScheduledMessages.Waiting late = ScheduledMessages.list(context).get(0);
            ScheduledMessages.Waiting ana = ScheduledMessages.list(context).get(1);
            assertTrue(late.missed);
            assertEquals(text("scheduled_messages_remove"), ((Button) list.findViewWithTag("scheduled_messages_cancel_" + late.id)).getText().toString());
            Button cancel = list.findViewWithTag("scheduled_messages_cancel_" + ana.id);
            assertEquals(text("scheduled_messages_cancel"), cancel.getText().toString());
            cancel.performClick();
            assertEquals(text("scheduled_messages_canceled"), ShadowToast.getTextOfLatestToast());
            assertEquals(Arrays.asList("t_ben:late one missed"), waiting());
            assertNull(alarm());
            ((Button) list.findViewWithTag("scheduled_messages_cancel_" + late.id)).performClick();
            assertEquals(text("scheduled_messages_removed"), ShadowToast.getTextOfLatestToast());
            assertNotNull(list.findViewWithTag("scheduled_messages_none"));
        }
    }

    @Test @Config(sdk = 36) public void withoutExactAlarmsSettingsOfferToAllowThem() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View allow = screen.get().getWindow().getDecorView().findViewWithTag("scheduled_messages_exact");
            assertNotNull(allow);
            allow.performClick();
            Intent opened = shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, opened.getAction());
            assertEquals("package:" + context.getPackageName(), String.valueOf(opened.getData()));
        }
        ShadowAlarmManager.setCanScheduleExactAlarms(true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertNull(screen.get().getWindow().getDecorView().findViewWithTag("scheduled_messages_exact"));
        }
    }
}
