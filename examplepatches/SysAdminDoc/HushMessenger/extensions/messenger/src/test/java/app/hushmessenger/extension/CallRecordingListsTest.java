package app.hushmessenger.extension;

import android.app.Application;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;

/** Find recordings in Calls and chats (#443): the list of recordings, who each was with, and one person's list. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class CallRecordingListsTest {
    private static final long BASE = 1_790_000_000_000L;
    private static final long MINUTE = TimeUnit.MINUTES.toMillis(1);
    private Application app;
    private Executor worker;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CallRecording.resetForTests();
        new File(app.getFilesDir(), CallRecordingIndex.FILE).delete();
        CallRecordingIndex.resetForTests();
        // The files these entries name aren't there, so the tidy-up that drops gone ones stays out of these tests.
        worker = CallRecordingLists.worker;
        CallRecordingLists.worker = task -> {};
    }

    @After public void restore() {
        CallRecordingLists.worker = worker;
        new File(app.getFilesDir(), CallRecordingIndex.FILE).delete();
        CallRecordingIndex.resetForTests();
    }

    private static CallRecordingIndex.Entry entry(long time, String chat, String name, int id) {
        return new CallRecordingIndex.Entry(time, 65_000, chat, name, "content://media/external/audio/media/" + id, "Call with " + name + ".wav");
    }

    @Test public void theListKeepsEachRecordingNewestFirstAndReadsItBackAfterARestart() throws Exception {
        CallRecordingIndex.add(app, entry(BASE, "", "Ana\tKim", 1));
        CallRecordingIndex.add(app, entry(BASE + MINUTE, "222222", "Ben", 2));
        CallRecordingIndex.add(app, entry(BASE, "", "Ana Kim", 1));
        CallRecordingIndex.learnChat(app, "content://media/external/audio/media/1", "ONE_TO_ONE:111111:999999");
        CallRecordingIndex.learnChat(app, "content://media/external/audio/media/2", "333333");

        CallRecordingIndex.resetForTests();
        List<CallRecordingIndex.Entry> all = CallRecordingIndex.all(app);
        assertEquals("One entry per file, the newer first", 2, all.size());
        assertEquals("Ben", all.get(0).name);
        assertEquals("A chat already known stays", "222222", all.get(0).chat);
        assertEquals("Ana Kim", all.get(1).name);
        assertEquals("ONE_TO_ONE:111111:999999", all.get(1).chat);
        assertEquals(65_000, all.get(1).millis);
        assertEquals("audio/wav", all.get(1).mime());

        CallRecordingIndex.remove(app, "content://media/external/audio/media/2");
        assertEquals(1, CallRecordingIndex.all(app).size());

        Uri uri = Uri.parse("content://media/external/audio/media/9");
        CallRecordingIndex.Entry named = CallRecordingIndex.fromName("Call with Ana Kim 2026-10-31 14.05.33.wav", uri);
        assertEquals("Ana Kim", named.name);
        assertEquals(new SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.ROOT).parse("2026-10-31 14.05.33").getTime(), named.time);
        assertEquals("", named.chat);
        assertEquals("", CallRecordingIndex.fromName("Call 2026-10-31 14.05.33.m4a", uri).name);
        assertNull(CallRecordingIndex.fromName("Voice 2026-10-31 14.05.33.m4a", uri));
    }

    @Test public void aPersonsListFindsTheirRecordingsByChatOrNameAndACallsTheOnesMadeDuringIt() {
        List<CallRecordingIndex.Entry> all = new ArrayList<>(Arrays.asList(
            entry(BASE + 60 * MINUTE, "ONE_TO_ONE:111111:999999", "Ana", 1),
            entry(BASE + 30 * MINUTE, "222222", "Ben", 2),
            entry(BASE, "", "ana", 3),
            entry(BASE - 60 * MINUTE, "", "Cara", 4)));

        Set<String> ana = CallRecordingLists.personIds(Collections.singletonList("ONE_TO_ONE:111111:999999"), "999999");
        assertEquals(Collections.singleton("111111"), ana);
        assertEquals("With no account known, only the chat's own first number", Collections.singleton("111111"),
            CallRecordingLists.personIds(Collections.singletonList("ONE_TO_ONE:111111:999999"), null));

        assertEquals(Arrays.asList(all.get(0), all.get(2)), CallRecordingIndex.forPerson(all, ana, Collections.emptyList()));
        assertEquals(Collections.singletonList(all.get(1)), CallRecordingIndex.forPerson(all, Collections.singleton("222222"), Collections.emptyList()));
        assertEquals(Collections.singletonList(all.get(3)), CallRecordingIndex.forPerson(all, new LinkedHashSet<>(), Collections.singletonList("CARA")));
        assertTrue("This account's own id matches nobody", CallRecordingIndex.forPerson(all,
            CallRecordingLists.personIds(Collections.singletonList("999999"), "999999"), Collections.emptyList()).isEmpty());
        assertEquals(Collections.singletonList(all.get(1)), CallRecordingIndex.forCall(all, BASE + 29 * MINUTE, 10 * MINUTE));

        CallRecordingLists.Call call = CallRecordingLists.Call.parse("CallLog(threadKey=ONE_TO_ONE:111111:999999, A08=x, callTime=" + BASE
            + ", callDuration=65000, callState=OUTGOING, isVideo=false, isSeen=true, itemTitle=Ana Kim, itemSubtitle=Outgoing, groupedCallLogIDs=[7], "
            + "threadNameWithoutNickname=Ana Kim)");
        assertEquals(BASE, call.start);
        assertEquals(65_000, call.millis);
        assertEquals(Collections.singletonList("ONE_TO_ONE:111111:999999"), call.keys);
        assertEquals(Collections.singletonList("Ana Kim"), call.names);

        List<String[]> recent = Collections.singletonList(new String[] {"ONE_TO_ONE:111111:999999", "Ana"});
        assertEquals("ONE_TO_ONE:111111:999999", CallRecordingIndex.chatFor("ONE_TO_ONE:111111:999999", "Ana", recent));
        assertNull("A ring named for someone else isn't this call's", CallRecordingIndex.chatFor("ONE_TO_ONE:111111:999999", "Ben", recent));
        assertEquals("ONE_TO_ONE:111111:999999", CallRecordingIndex.chatFor(null, "ana", recent));
        assertNull(CallRecordingIndex.chatFor(null, null, recent));
    }

    @Test public void aChatsListOpensStraightIntoThatPersonsRecordingsAndDeletesOne() {
        Settings.preferences.edit().putBoolean(CallRecording.KEY, true).putBoolean(CallRecordings.LISTS, true).commit();
        assertEquals(CallRecording.KEY, Settings.SUB_SWITCHES.get(CallRecordings.LISTS));
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(CallRecordings.LISTS));
        CallRecordingIndex.add(app, entry(BASE + 60 * MINUTE, "ONE_TO_ONE:111111:999999", "Ana", 1));
        CallRecordingIndex.add(app, entry(BASE + 30 * MINUTE, "222222", "Ben", 2));
        CallRecordingIndex.add(app, entry(BASE, "", "Ana", 3));

        CallRecordingLists.open(app, Collections.singleton("111111"), Collections.singletonList("Ana"), "Ana", 0, 0);
        Intent intent = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull(intent);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            SettingsActivity page = screen.get();
            View settings = ((ViewGroup) page.findViewById(android.R.id.content)).getChildAt(0);
            assertEquals("Settings doesn't show behind the list", View.INVISIBLE, settings.getVisibility());
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Dialog sheet = ShadowDialog.getLatestDialog();
            assertNotNull(sheet);
            View root = sheet.getWindow().getDecorView();
            assertTrue(texts(root).contains(SettingsText.ENGLISH.get("call_recording_list_for").replace("%s", "Ana")));
            assertNotNull(root.findViewWithTag("call_recording_list_row_content://media/external/audio/media/1"));
            assertNotNull("A recording that only knows the name comes too", root.findViewWithTag("call_recording_list_row_content://media/external/audio/media/3"));
            assertNull("Someone else's stays out", root.findViewWithTag("call_recording_list_row_content://media/external/audio/media/2"));

            View row = root.findViewWithTag("call_recording_list_row_content://media/external/audio/media/3");
            row.findViewWithTag("call_recording_list_delete").performClick();
            assertNull(root.findViewWithTag("call_recording_list_row_content://media/external/audio/media/3"));
            assertEquals(2, CallRecordingIndex.all(app).size());

            root.findViewWithTag("call_recording_list_close").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("Closing goes back to Messenger", page.isFinishing());
        }
    }

    private static List<String> texts(View view) {
        List<String> found = new ArrayList<>();
        if (view instanceof TextView) found.add(((TextView) view).getText().toString());
        if (view instanceof ViewGroup)
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) found.addAll(texts(((ViewGroup) view).getChildAt(i)));
        return found;
    }
}
