package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

/** A problem report: versions, what was patched and left out, what changed and stopped, the log; nothing typed. */
public class ReportTest {
    private static final String LEDGER = "{\"twitch\":\"32.2.0\",\"applied\":{\"danmaku.chat\":[\"x\"],\"chat.filters\":[\"y\"]},"
            + "\"skipped\":{\"fix.push_notifications\":\"matched 2\",\"chat.filters.part\":\"matched 0\"}}";

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    /** Every setting changed from its default, every feature applied and stopped: the longest report a viewer can make. */
    @Test
    public void theLongestReportStillFitsTheAddressGitHubTakes() throws ReflectiveOperationException {
        StringBuilder applied = new StringBuilder("{\"twitch\":\"32.2.0\",\"applied\":{");
        for (int feature = 0; feature < Features.COUNT; feature++) {
            applied.append(feature == 0 ? "" : ",").append('"').append(Features.KEYS[feature]).append("\":[\"x\"]");
            if (Features.SWITCH[feature]) Switches.set(feature, !Features.DEFAULT_ON[feature]);
            Guard.failed(feature, new IllegalStateException("x"));
        }
        for (int choice = 0; choice < Features.CHOICE_COUNT; choice++) {
            for (String value : Features.CHOICE_VALUES[choice]) if (!value.equals(Features.CHOICE_DEFAULT[choice])) Switches.choose(choice, value);
        }
        for (int check = 0; check < Features.CHECK_COUNT; check++) Switches.tick(check, !Features.CHECK_DEFAULT[check]);
        Field lists = Settings.class.getDeclaredField("lists");
        lists.setAccessible(true);
        String[][] words = new String[Features.LIST_COUNT][];
        for (int list = 0; list < Features.LIST_COUNT; list++) words[list] = new String[] {"a", "b"};
        lists.set(null, words);
        String every = Report.issue("tv.twitch.android.app.violatv", "Samsung SM-F966Q, Android 16 (SDK 36)",
                Patched.parse(applied.append("},\"skipped\":{}}").toString()), java.util.Collections.emptyList(), 0);
        assertTrue("the longest report is " + every.length() + " characters", every.length() <= Report.MOST);
        // And every feature left out by a newer Twitch, each with its reason.
        StringBuilder skipped = new StringBuilder("{\"twitch\":\"33.0.0\",\"applied\":{},\"skipped\":{");
        for (int feature = 0; feature < Features.COUNT; feature++) {
            skipped.append(feature == 0 ? "" : ",").append('"').append(Features.KEYS[feature]).append("\":\"the target chatLineBuilder matched 0 places\"");
        }
        String left = Report.issue("tv.twitch.android.app.violatv", "Samsung SM-F966Q, Android 16 (SDK 36)",
                Patched.parse(skipped.append("}}").toString()), java.util.Collections.emptyList(), 0);
        assertTrue("every feature left out makes " + left.length() + " characters", left.length() <= Report.MOST);
        assertTrue(left, left.contains(Report.encode("Left out (the reasons are in a saved log): ")));
    }

    @Test
    public void featuresLeftOutAreAllNamedWhenTheirNamesFitAndAReportThatCantFitIsCopied() {
        // Thirty left out with long reasons: the reasons can't fit, the names can, and all were never named (QA 1.1.0, Q13b).
        StringBuilder skipped = new StringBuilder("{\"twitch\":\"33.0.0\",\"applied\":{},\"skipped\":{");
        String reason = new String(new char[300]).replace('\0', 'r');
        for (int feature = 0; feature < 30; feature++) {
            skipped.append(feature == 0 ? "" : ",").append('"').append(Features.KEYS[feature]).append("\":\"").append(reason).append('"');
        }
        Patched patched = Patched.parse(skipped.append("}}").toString());
        String address = Report.issue("app", "device", patched, java.util.Collections.emptyList(), -1);
        assertTrue(address.length() <= Report.MOST);
        assertFalse(address, address.contains(Report.encode(" more")));
        for (int feature = 0; feature < 30; feature++) assertTrue(Features.KEYS[feature], address.contains(Report.encode(" " + Features.KEYS[feature])));
        // A phone whose name alone is too long: the form asks for the report it copied, and still opens.
        String huge = new String(new char[Report.MOST]).replace('\0', 'd');
        String copied = Report.issue("app", huge, patched, java.util.Collections.emptyList(), -1);
        assertTrue(copied.length() <= Report.MOST);
        assertTrue(copied.contains(Report.encode(Report.TOO_LONG)));
    }

    @Test
    public void theReportSaysWhatChangedButNotWhatWasTyped() throws ReflectiveOperationException {
        Switches.set(Features.DANMAKU_CHAT, true);
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_SPEED, "fast");
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        Field lists = Settings.class.getDeclaredField("lists");
        lists.setAccessible(true);
        String[][] words = new String[Features.LIST_COUNT][0];
        words[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS] = new String[] {"secret word"};
        lists.set(null, words);
        Guard.failed(Features.CHAT_FILTERS, new IllegalStateException("x"));
        String text = Report.text("tv.twitch.android.app.violatv", "Google Pixel, Android 17 (SDK 37)", Patched.parse(LEDGER),
                Arrays.asList("11-27 08:00:00 started; 2 features patched"));
        assertTrue(text.contains("App: tv.twitch.android.app.violatv, Twitch 32.2.0"));
        assertTrue(text.contains("Paused: no"));
        assertTrue(text.contains("Patched: 2 features"));
        assertTrue(text.contains("Left out: fix.push_notifications (matched 2)"));
        // Q11b-3: a part a feature went in without.
        assertTrue(text.contains("Left out: chat.filters.part (matched 0)"));
        assertTrue(text.contains("danmaku.chat=on"));
        assertTrue(text.contains("danmaku.chat.speed=fast"));
        assertTrue(text.contains("playback.hide_buttons.share=on"));
        assertTrue(text.contains("chat.filters.hidden_words=1 entries"));
        assertFalse(text.contains("secret word"));
        assertTrue(text.contains("Stopped in this start: chat.filters"));
        assertTrue(text.endsWith("started; 2 features patched\n"));
    }

    @Test
    public void nothingChangedReadsAsNothing() {
        String text = Report.text("app", "device", Patched.parse("{}"), Arrays.asList());
        assertTrue(text.contains("Changed: nothing"));
        assertTrue(text.contains("Stopped in this start: nothing"));
    }

    @Test
    public void aRestartOpensTheLauncherScreenAndEndsTheProcess() {
        Context context = mock(Context.class);
        PackageManager packages = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packages);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(packages.getLaunchIntentForPackage("tv.twitch.android.app")).thenReturn(mock(Intent.class));
        int[] exits = {0};
        Restart.now(context, () -> exits[0]++);
        verify(context).startActivity(any());
        when(packages.getLaunchIntentForPackage("tv.twitch.android.app")).thenReturn(null);
        Context bare = mock(Context.class);
        when(bare.getPackageManager()).thenReturn(packages);
        when(bare.getPackageName()).thenReturn("tv.twitch.android.app");
        Restart.now(bare, () -> exits[0]++);
        verify(bare, never()).startActivity(any());
        assertTrue(exits[0] == 2);
    }

    @Test
    public void onGitHubTheTitleNamesTheStoppedFeatureAndItsErrorAndTheLogIsCutToFit() {
        Guard.failed(Features.DANMAKU_CHAT, new IllegalStateException("no player"));
        java.util.List<String> log = new java.util.ArrayList<>();
        for (int i = 0; i < 400; i++) log.add("11-27 08:00:00 started; 67 features patched, line " + i);
        log.add("11-27 08:01:00 danmaku.chat failed and is off until the app restarts: java.lang.IllegalStateException: no player at a.b:1");
        String address = Report.issue("app", "device", Patched.parse(LEDGER), log, Report.stopped());
        assertTrue(address.startsWith(Report.NEW_ISSUE + "&title=%5BBug%5D%20Fly%20chat%20across%20the%20video%20%28danmaku%29%20stopped%20after%20an%20error%20%28IllegalStateException%29&feature=Fly%20chat%20across%20the%20video%20%28danmaku%29&report="));
        assertTrue(address.length() <= Report.MOST);
        assertTrue(address.contains("older%20log%20lines%20left%20out"));
        assertTrue("the newest line stays", address.contains("no%20player"));
        Switches.reset();
        assertTrue(Report.issue("app", "device", Patched.parse("{}"), java.util.Collections.emptyList(), -1).contains("&title=%5BBug%5D%20&feature=&report="));
        assertEquals(-1, Report.stopped());
    }

    @Test
    public void theTitleTellsWhatWentWrongAsTheHealthListDoes() {
        Patched patched = Patched.parse(LEDGER);
        // With self-repair off the feature keeps running, so the title doesn't say it stopped.
        Switches.set(Features.CORE_SELF_REPAIR, false);
        Guard.failed(Features.DANMAKU_CHAT, new IllegalStateException("no player"));
        assertTrue(Report.issue("app", "device", patched, java.util.Collections.emptyList(), Features.DANMAKU_CHAT)
                .contains("&title=%5BBug%5D%20Fly%20chat%20across%20the%20video%20%28danmaku%29%20hit%20an%20error%2C%20self-repair%20off%20%28IllegalStateException%29&"));
        // Stopped by the search for what made Twitch close at its start: no error, and the title says so.
        Switches.reset();
        Guard.stop(new int[] {Features.CHAT_FILTERS});
        assertTrue(Report.issue("app", "device", patched, java.util.Collections.emptyList(), Features.CHAT_FILTERS)
                .contains("&title=%5BBug%5D%20Hide%20and%20highlight%20messages%20was%20stopped%20because%20Twitch%20kept%20closing%20right%20after%20it%20started&"));
        // A feature that works gets its name only.
        assertTrue(Report.issue("app", "device", patched, java.util.Collections.emptyList(), Features.DANMAKU_CHAT)
                .contains("&title=%5BBug%5D%20Fly%20chat%20across%20the%20video%20%28danmaku%29&feature=Fly%20chat%20across%20the%20video%20%28danmaku%29&"));
    }

    @Test
    public void aReportFromTheHealthListNamesTheFeatureThisTwitchLeftOut() {
        String address = Report.issue("app", "device", Patched.parse(LEDGER), java.util.Collections.emptyList(), Features.FIX_PUSH_NOTIFICATIONS);
        assertTrue(address.contains("&title=%5BBug%5D%20Receive%20push%20notifications%20is%20left%20out%20on%20Twitch%2032.2.0&feature=Receive%20push%20notifications&"));
        String text = Report.text("app", "device", Patched.parse(LEDGER), java.util.Collections.emptyList());
        assertTrue(text.contains("App: app, Twitch 32.2.0, ViolaTV " + Features.VERSION + "\n"));
    }

    @Test
    public void anAddressPartKeepsLettersAndDigitsAndEncodesTheRestAsUtf8() {
        assertEquals("a-Z_0.~%20%2B%26%E5%BC%BE", Report.encode("a-Z_0.~ +&弾"));
    }

    @Test
    public void withoutABrowserNothingOpens() {
        Context context = mock(Context.class);
        assertTrue(Report.open(context, "https://github.com/"));
        org.mockito.Mockito.doThrow(new android.content.ActivityNotFoundException("none")).when(context).startActivity(any());
        assertFalse(Report.open(context, "https://github.com/"));
    }

    @Test
    public void aStoppedFeatureIsToldOnceWhereThereIsAnApp() throws ReflectiveOperationException {
        StopNotice.show(Features.DANMAKU_CHAT);
        Field app = App.class.getDeclaredField("context");
        app.setAccessible(true);
        Object before = app.get(null);
        app.set(null, mock(Context.class));
        try {
            StopNotice.show(Features.DANMAKU_CHAT);
            java.util.Locale was = java.util.Locale.getDefault();
            java.util.Locale.setDefault(java.util.Locale.JAPANESE);
            StopNotice.show(Features.DANMAKU_CHAT);
            java.util.Locale.setDefault(was);
        } finally {
            app.set(null, before);
        }
    }
}
