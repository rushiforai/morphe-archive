package org.ungoogled.waze;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import java.io.File;
import java.io.StringReader;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowMediaPlayer;
import org.robolectric.shadows.ShadowTextToSpeech;
import org.robolectric.shadows.util.DataSource;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, shadows = WazeAnnouncementsTest.Speech.class)
public class WazeAnnouncementsTest {
    private Context app;
    private SharedPreferences prefs;
    private Speech speech;

    @Implements(TextToSpeech.class)
    public static class Speech extends ShadowTextToSpeech {
        final List<String> spoken = new ArrayList<>();
        String id;
        boolean stopped;
        @Implementation protected int speak(CharSequence value, int queue, Bundle params, String id) {
            spoken.add(value.toString());
            this.id = id;
            return TextToSpeech.SUCCESS;
        }
        @Implementation protected boolean isSpeaking() { return !stopped; }
        @Implementation protected int stop() { stopped = true; return TextToSpeech.SUCCESS; }
    }

    private static void idle() { shadowOf(Looper.getMainLooper()).idle(); }
    private static Object active() { return ReflectionHelpers.getStaticField(WazePlayback.class, "active"); }

    @Before public void setup() {
        // Robolectric resets Android services between activities, but keeps application statics.
        ReflectionHelpers.callStaticMethod(WazePlayback.class, "resetEngine");
        app = RuntimeEnvironment.getApplication();
        prefs = app.getSharedPreferences("waze_system_voice_prompts", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("system-voice-enabled", true).putBoolean("diagnostics", true).apply();
        WazeVoicePrompts.init(app);
        idle();
        speech = Shadow.extract(ShadowTextToSpeech.getLastTextToSpeechInstance());
        speech.getOnInitListener().onInit(TextToSpeech.SUCCESS);
        idle();
    }

    private boolean play(String path) {
        boolean handled = WazeVoicePrompts.play(null, null, null, path, 100);
        idle();
        return handled;
    }

    @Test public void refreshKeepsReroutingUntilDoneButCancelsObsoleteTurn() {
        prefs.edit().putString("tickerpoints", "Calculating another way around the closure").apply();
        assertTrue(play("/pack/TickerPoints.mp3"));
        assertEquals("Calculating another way around the closure", speech.spoken.get(0));
        WazePlayback.beginRefresh();
        WazePlayback.stopPlayer();
        WazePlayback.endRefresh();
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(12));
        assertNotNull(active());
        assertFalse(speech.stopped);
        String previous = speech.id;
        speech.getUtteranceProgressListener().onDone(previous);
        idle();
        assertNull(active());
        WazeVoicePrompts.rememberText("chunk", "Turn right onto Main Street");
        assertTrue(play("chunk"));
        speech.getUtteranceProgressListener().onError(previous);
        idle();
        assertNotNull(active());
        WazePlayback.beginRefresh();
        WazePlayback.stopPlayer();
        WazePlayback.endRefresh();
        idle();
        assertTrue(speech.stopped);
        assertNull(active());
        assertFalse(prefs.contains("last-fallback"));
    }

    @Test public void cachedSpeechRetriesOriginalWordingThenYieldsToWaze() {
        prefs.edit().putString("police", "Custom alert").apply();
        WazeVoicePrompts.rememberDownload("opaque", "Police reported ahead!");
        WazeVoicePrompts.rememberFiles("opaque", Arrays.asList("/cache/1.2.3.exo"));
        assertTrue(play("/cache/1.2.3.exo"));
        speech.getUtteranceProgressListener().onError(speech.id);
        idle();
        assertEquals(Arrays.asList("Custom alert", "Police reported ahead!"), speech.spoken);
        speech.getUtteranceProgressListener().onError(speech.id);
        idle();
        assertNull(active());
        assertEquals("Police ahead", prefs.getString("last-fallback", ""));
        assertFalse(prefs.getAll().toString().contains("opaque"));
    }

    @Test public void existingCacheAcceptsOnlyKnownKeysAndNeverSpeaksAnOpaqueHash() {
        prefs.edit().putString("police", "Custom alert").apply();
        for (String key : Arrays.asList("Police reported ahead!", "TTS_APPTEXT_POLICE")) {
            String file = "/cache/" + key.hashCode() + ".exo";
            WazeVoicePrompts.rememberFiles(key, Arrays.asList(file));
            assertTrue(play(file));
            speech.getUtteranceProgressListener().onDone(speech.id);
            idle();
        }
        WazeVoicePrompts.rememberFiles("-810529304", Arrays.asList("/cache/5.6.7.exo"));
        assertFalse(play("/cache/5.6.7.exo"));
        assertEquals(Arrays.asList("Custom alert", "Custom alert"), speech.spoken);
        assertEquals("Unrecognized cached speech", prefs.getString("last-fallback", ""));
    }

    @Test public void masterSwitchAndExplicitStopDoNotReplayCancelledSpeech() {
        assertTrue(play("TickerPoints.mp3"));
        WazePlayback.stop();
        idle();
        assertTrue(speech.stopped);
        speech.getUtteranceProgressListener().onStop(speech.id, true);
        idle();
        assertNull(active());
        assertFalse(prefs.contains("last-fallback"));
        prefs.edit().putBoolean("system-voice-enabled", false).apply();
        assertFalse(play("TurnRight.mp3"));
        assertFalse(play("unknown.mp3"));
    }

    @Test public void legacyFilesRandomSelectionAndRemovalSurviveReload() throws Exception {
        File dir = new File(app.getFilesDir(), "waze-announcement-audio");
        assertTrue(dir.isDirectory() || dir.mkdirs());
        List<WazePromptAudio> clips = new ArrayList<>();
        for (String name : Arrays.asList("one", "two", "three")) {
            File file = new File(dir, UUID.randomUUID() + ".wav");
            assertTrue(file.createNewFile());
            prefs.edit().putString("audio-file:turnleft", file.getName()).putString("audio-name:turnleft", name).apply();
            clips.addAll(WazePromptAudio.load(app, prefs, "turnleft"));
        }
        SharedPreferences.Editor edit = prefs.edit();
        WazePromptAudio.save(prefs, edit, "turnleft", clips);
        edit.apply();
        clips = WazePromptAudio.load(app, prefs, "turnleft");
        Set<String> names = new HashSet<>();
        for (int i = 0; i < 200; i++) names.add(WazePromptAudio.pick(clips).name);
        assertEquals(new HashSet<>(Arrays.asList("one", "two", "three")), names);
        assertTrue(clips.get(1).file.delete());
        clips = WazePromptAudio.load(app, prefs, "turnleft");
        assertEquals("three", clips.get(1).name);
        clips.remove(0);
        edit = prefs.edit();
        WazePromptAudio.save(prefs, edit, "turnleft", clips);
        edit.apply();
        assertFalse(prefs.contains("audio-name:turnleft:1"));
        assertFalse(prefs.contains("audio-file:turnleft:2"));
        assertEquals("three", WazePromptAudio.load(app, prefs, "turnleft").get(0).name);
    }

    @Test public void audioOutlivesJingleAndFailedFileUsesSpokenPreset() throws Exception {
        File dir = new File(app.getFilesDir(), "waze-announcement-audio");
        assertTrue(dir.isDirectory() || dir.mkdirs());
        File file = new File(dir, UUID.randomUUID() + ".mp3");
        assertTrue(file.createNewFile());
        prefs.edit().putString("audio-file:tickerpoints", file.getName()).apply();
        DataSource source = DataSource.toDataSource(file.getAbsolutePath());
        ShadowMediaPlayer.addMediaInfo(source, new ShadowMediaPlayer.MediaInfo(12000, 20));
        assertTrue(play("TickerPoints.mp3"));
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));
        WazePlayback.beginRefresh();
        WazePlayback.stopPlayer();
        WazePlayback.endRefresh();
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(9));
        assertNotNull(active());
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertNull(active());
        assertTrue(speech.spoken.isEmpty());
        ShadowMediaPlayer.addException(source, new java.io.IOException());
        assertTrue(play("TickerPoints.mp3"));
        assertEquals(Arrays.asList("Rerouting"), speech.spoken);
        speech.getUtteranceProgressListener().onDone(speech.id);
        idle();
        assertNull(active());
    }

    private static View find(View view, String label) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (label.equals(view.getContentDescription())) return view;
        if (view instanceof TextView && (label.contentEquals(((TextView) view).getText())
                || label.equals(((TextView) view).getHint()))) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = find(group.getChildAt(i), label);
                if (match != null) return match;
            }
        }
        return null;
    }

    @Test public void screenFiltersGroupsAndSavesOnlyConfirmedChanges() throws Exception {
        WazePromptCatalog catalog = new WazePromptCatalog();
        catalog.loadAppText(new StringReader("TTS_APPTEXT_UNUSED=Never played\n"));
        catalog.loadSounds("res/sound/common", new String[]{"ping.mp3", "TickerPoints.mp3"});
        catalog.loadSounds("res/sound/eng", new String[]{"200.mp3", "200meters.mp3", "Police.mp3"});
        assertEquals(WazePromptEditor.ORIGINAL, WazePromptEditor.savedMode(prefs, catalog.forRecording("ping.mp3", null)));
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        WazeAnnouncementScreen screen = new WazeAnnouncementScreen(activity, prefs,
                new ArrayList<>(catalog.prompts(WazePromptCatalog.Units.METRIC, p -> false)));
        screen.show();
        idle();
        View root = screen.getWindow().getDecorView();
        for (String title : Arrays.asList("Directions", "Road alerts", "Trip messages", "Sound effects")) {
            assertNotNull(title, find(root, title));
        }
        assertNull(find(root, "Never played"));
        assertNull(find(root, "In 0.1 miles"));
        ((EditText) find(root, "Search announcements and sounds")).setText("rerouting");
        assertNull(find(root, "Directions"));
        View row = find(root, "Rerouting");
        while (!row.isClickable()) row = (View) row.getParent();
        row.performClick();
        find(root, "Phrases").performClick();
        ((EditText) find(root, "Phrase 1")).setText("First");
        find(root, "+ Add phrase").performClick();
        ((EditText) find(root, "Phrase 2")).setText("Second");
        find(root, "Save").performClick();
        assertEquals(Arrays.asList("First", "Second"), WazePromptPhrases.load(prefs, "tickerpoints"));
        assertNotNull(find(root, "2 phrases · Random"));
        row = find(root, "Rerouting");
        while (!row.isClickable()) row = (View) row.getParent();
        row.performClick();
        find(root, "Remove Phrase 1").performClick();
        find(root, "Cancel").performClick();
        assertEquals(Arrays.asList("First", "Second"), WazePromptPhrases.load(prefs, "tickerpoints"));
        screen.dismiss();
    }
}
