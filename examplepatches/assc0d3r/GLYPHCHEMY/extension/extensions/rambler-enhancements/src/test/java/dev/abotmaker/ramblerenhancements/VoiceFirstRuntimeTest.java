package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.preference.PreferenceManager;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class VoiceFirstRuntimeTest {
    @After
    public void tearDown() {
        VoiceFirstRuntime.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_VERBATIM_MODE = false;
        RamblerDynamicConfig.FEATURE_FULL_TRANSCRIPT_CHIP = false;
    }

    // -------------------------------------------------------------------------
    // b758f19 Trailing-period suppression in computeShouldShowFullTranscript
    // -------------------------------------------------------------------------

    @Test
    public void computeShouldShowFullTranscript_suppressesLoneTrailingPeriodDifference() {
        assertFalse(VoiceFirstRuntime.computeShouldShowFullTranscript(
                "Hello world", "Hello world.", false));
        assertFalse(VoiceFirstRuntime.computeShouldShowFullTranscript(
                "Hello world. ", "Hello world", false));
        assertEquals("Hello", VoiceFirstRuntime.stripOneTrailingPeriod("Hello."));
        assertEquals("Wait..", VoiceFirstRuntime.stripOneTrailingPeriod("Wait.."));
    }

    @Test
    public void computeShouldShowFullTranscript_surfacesRealAiEditsAndRewrites() {
        assertTrue(VoiceFirstRuntime.computeShouldShowFullTranscript(
                "um hello world", "Hello world.", false));
        assertTrue(VoiceFirstRuntime.computeShouldShowFullTranscript(
                "same", "same.", true));
        assertFalse(VoiceFirstRuntime.computeShouldShowFullTranscript(
                "   ", "Hello", false));
        assertFalse(VoiceFirstRuntime.computeShouldShowFullTranscript(
                null, "Hello", false));
    }

    // -------------------------------------------------------------------------
    // Whitespace & surrounding text stripping helpers
    // -------------------------------------------------------------------------

    @Test
    public void stripSurroundingAndJoinBeforeAndSpoken_handleBoundariesCleanly() {
        assertEquals("um test", VoiceFirstRuntime.stripSurrounding("Hello um test!", "Hello ", "!"));
        assertEquals("um test", VoiceFirstRuntime.stripSurrounding("Hello um test", "Hello", ""));
        assertEquals("Hello world", VoiceFirstRuntime.joinBeforeAndSpoken("Hello", "world"));
        assertEquals("Hello world", VoiceFirstRuntime.joinBeforeAndSpoken("Hello ", "world"));
        assertEquals("Hello, world", VoiceFirstRuntime.joinBeforeAndSpoken("Hello", ", world"));
        assertEquals("(world", VoiceFirstRuntime.joinBeforeAndSpoken("(", "world"));
        assertEquals("world", VoiceFirstRuntime.joinBeforeAndSpoken("", "world"));
        assertEquals(" world", VoiceFirstRuntime.computeInsertForContext("Hello", "world"));
        assertEquals("world", VoiceFirstRuntime.computeInsertForContext("Hello ", "world"));
    }

    // -------------------------------------------------------------------------
    // DE-first vs CE-fallback SharedPreferences read
    // -------------------------------------------------------------------------

    @Test
    public void isVerbatimModeEnabled_prefersDeviceProtectedOverCredentialProtected() {
        Context base = RuntimeEnvironment.getApplication();
        Context ceContext = base;
        Context deContext = base.createDeviceProtectedStorageContext();

        PreferenceManager.getDefaultSharedPreferences(ceContext)
                .edit().putBoolean(VoiceFirstRuntime.PREF_KEY_VERBATIM_MODE, true).commit();
        PreferenceManager.getDefaultSharedPreferences(deContext)
                .edit().clear().commit();

        // Key absent in DE -> falls back to CE (true)
        assertTrue(VoiceFirstRuntime.isVerbatimModeEnabled(ceContext));

        // Key present in DE (false) overrides CE (true)
        PreferenceManager.getDefaultSharedPreferences(deContext)
                .edit().putBoolean(VoiceFirstRuntime.PREF_KEY_VERBATIM_MODE, false).commit();
        assertFalse(VoiceFirstRuntime.isVerbatimModeEnabled(ceContext));

        // DE true overrides CE false
        PreferenceManager.getDefaultSharedPreferences(ceContext)
                .edit().putBoolean(VoiceFirstRuntime.PREF_KEY_VERBATIM_MODE, false).commit();
        PreferenceManager.getDefaultSharedPreferences(deContext)
                .edit().putBoolean(VoiceFirstRuntime.PREF_KEY_VERBATIM_MODE, true).commit();
        assertTrue(VoiceFirstRuntime.isVerbatimModeEnabled(new ContextWrapper(ceContext)));
    }

    // -------------------------------------------------------------------------
    // Cloud S3 directive + S3 raw segment capture/restore
    // -------------------------------------------------------------------------

    @Test
    public void applyVerbatimSessionPreferences_appendsAndIsIdempotent() {
        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.FALSE);
        Bundle offBundle = new Bundle();
        VoiceFirstRuntime.applyVerbatimSessionPreferences(offBundle);
        assertNull(offBundle.getStringArrayList("user_preferences"));

        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.TRUE);
        Bundle bundle = new Bundle();
        VoiceFirstRuntime.applyVerbatimSessionPreferences(bundle);
        VoiceFirstRuntime.applyVerbatimSessionPreferences(bundle);
        ArrayList<String> prefs = bundle.getStringArrayList("user_preferences");
        assertNotNull(prefs);
        assertEquals(1, prefs.size());
        assertTrue(prefs.get(0).contains(VoiceFirstRuntime.VERBATIM_SESSION_MARKER));
    }

    @Test
    public void s3RawSegment_restoresOverwrittenRawTranscriptWhenEnabled() {
        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.TRUE);
        FakeS3Input input = new FakeS3Input("I went to buy um apples scratch that Wait");
        FakeS3Output output = new FakeS3Output("Wait", "Wait");

        VoiceFirstRuntime.stashS3RawSegment(input);
        Object returned = VoiceFirstRuntime.inspectS3FinalResult(output);

        assertEquals(output, returned);
        assertEquals("I went to buy um apples scratch that Wait", output.j.d);
        assertNull(VoiceFirstRuntime.getLastS3RawSegmentForTesting());
    }

    // -------------------------------------------------------------------------
    // onVoiceText filter + reversed chip + dynamic labels + teardown
    // -------------------------------------------------------------------------

    @Test
    public void filterVerbatimVoiceText_rewritesSpanLatchesCleanedAndSwapsChip() {
        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.TRUE);
        FakeExtension ext = new FakeExtension("Hi", "", "");
        FakeAction action = new FakeAction(0x10, 0, "Hi um hello", new FakeDiff(7, "Hi ", "hello", ""));
        FakeSpan span = new FakeSpan("hello", true, action);
        FakeVoiceTextProto proto = new FakeVoiceTextProto(Collections.singletonList(span));

        VoiceFirstRuntime.filterVerbatimVoiceText(ext, proto);

        assertEquals("um hello", span.c);
        assertEquals("Hi um hello", action.e.c);
        assertEquals("", action.e.d);
        assertEquals("", action.e.e);
        assertEquals(3, action.c);

        // Chip builder consumes latch when latestUndoRange != null
        String resolved = VoiceFirstRuntime.vfResolveChipArg1(new Object(), "raw-ignored");
        assertEquals(" hello", resolved);
        assertTrue(VoiceFirstRuntime.isActiveReversedChipForTesting());
        assertEquals(VoiceFirstConfig.LABEL_CLEANED_UP,
                VoiceFirstRuntime.vfActionChipLabel(VoiceFirstConfig.LABEL_FULL_TRANSCRIPT));
        assertEquals(VoiceFirstConfig.LABEL_FULL_TRANSCRIPT,
                VoiceFirstRuntime.vfCustomUndoLabel(VoiceFirstConfig.LABEL_CLEANED_UP));

        // Teardown resets state
        VoiceFirstRuntime.vfClearReversedChip();
        assertFalse(VoiceFirstRuntime.isActiveReversedChipForTesting());
        assertEquals(VoiceFirstConfig.LABEL_FULL_TRANSCRIPT,
                VoiceFirstRuntime.vfActionChipLabel(VoiceFirstConfig.LABEL_FULL_TRANSCRIPT));
    }

    @Test
    public void filterVerbatimVoiceText_clearsDiffWhenSurroundingEmpty_andBailsOnMatchingLiteOrEdit() {
        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.TRUE);
        FakeExtension emptyExt = new FakeExtension("", "", "");

        // Lite: cleaned == raw -> leave untouched (no bogus chip!)
        FakeAction liteAction = new FakeAction(0, 0, "hello world", null);
        FakeSpan liteSpan = new FakeSpan("hello world", true, liteAction);
        VoiceFirstRuntime.filterVerbatimVoiceText(emptyExt,
                new FakeVoiceTextProto(Collections.singletonList(liteSpan)));
        assertEquals(0, liteAction.c);
        assertNull(VoiceFirstRuntime.getPendingCleanedForTesting());

        // Spoken edit command -> leave untouched
        FakeAction editCmd = new FakeAction(0, 0, "delete last word", null);
        FakeSpan editSpan = new FakeSpan("trimmed", true, editCmd);
        VoiceFirstRuntime.filterVerbatimVoiceText(emptyExt,
                new FakeVoiceTextProto(Collections.singletonList(editSpan)));
        assertEquals(0, editCmd.c);
        assertNull(VoiceFirstRuntime.getPendingCleanedForTesting());

        // AI altered with empty surrounding -> clears diff & 0x10
        FakeAction altered = new FakeAction(0x10, 0, "um test", new FakeDiff(7, "", "test", ""));
        FakeSpan alteredSpan = new FakeSpan("test", true, altered);
        VoiceFirstRuntime.filterVerbatimVoiceText(emptyExt,
                new FakeVoiceTextProto(Collections.singletonList(alteredSpan)));
        assertEquals("um test", alteredSpan.c);
        assertNull(altered.e);
        assertEquals(0, altered.b & 0x10);
        assertEquals(3, altered.c);
        assertEquals("test", VoiceFirstRuntime.getPendingCleanedForTesting());

        // Null latestUndoRange drains latch without activating reversed chip
        String kept = VoiceFirstRuntime.vfResolveChipArg1(null, "original");
        assertEquals("original", kept);
        assertFalse(VoiceFirstRuntime.isActiveReversedChipForTesting());
        assertNull(VoiceFirstRuntime.getPendingCleanedForTesting());
    }

    // -------------------------------------------------------------------------
    // MUSE_LITE threshold bypass through shared RamblerFlagRuntime
    // -------------------------------------------------------------------------

    @Test
    public void liteSkipCleanupThreshold_returnsMaxLongOnlyWhenVerbatimEnabled() {
        RamblerDynamicConfig.FEATURE_VERBATIM_MODE = true;
        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.FALSE);
        Object flag = new Object();

        Object offResult = RamblerFlagRuntime.applyFlagByName(
                flag, RamblerFlagRuntime.LITE_SKIP_CLEANUP_THRESHOLD_FLAG, Long.valueOf(128L));
        assertEquals(Long.valueOf(128L), offResult);

        VoiceFirstRuntime.setVerbatimModeOverrideForTesting(Boolean.TRUE);
        Object onResult = RamblerFlagRuntime.applyFlagByName(
                flag, RamblerFlagRuntime.LITE_SKIP_CLEANUP_THRESHOLD_FLAG, Long.valueOf(128L));
        assertTrue(onResult instanceof Long);
        assertEquals(Long.valueOf(Long.MAX_VALUE), onResult);
    }

    // -------------------------------------------------------------------------
    // Reflective fake Gboard 18.8.3 objects matching VoiceFirstConfig field names
    // -------------------------------------------------------------------------

    private static final class FakeS3Input {
        @SuppressWarnings("unused")
        String c;

        FakeS3Input(String raw) {
            this.c = raw;
        }
    }

    private static final class FakeS3Output {
        @SuppressWarnings("unused")
        String c;
        FakeAction j;

        FakeS3Output(String text, String actionRaw) {
            this.c = text;
            this.j = new FakeAction(0, 0, actionRaw, null);
        }
    }

    private static final class FakeVoiceTextProto {
        @SuppressWarnings("unused")
        List<FakeSpan> b;

        FakeVoiceTextProto(List<FakeSpan> spans) {
            this.b = spans;
        }
    }

    private static final class FakeSpan {
        String c;
        @SuppressWarnings("unused")
        boolean d;
        @SuppressWarnings("unused")
        FakeAction j;

        FakeSpan(String text, boolean isFinal, FakeAction action) {
            this.c = text;
            this.d = isFinal;
            this.j = action;
        }
    }

    private static final class FakeAction {
        int b;
        int c;
        String d;
        FakeDiff e;

        FakeAction(int flags, int intent, String raw, FakeDiff diff) {
            this.b = flags;
            this.c = intent;
            this.d = raw;
            this.e = diff;
        }
    }

    private static final class FakeDiff {
        int b;
        String c;
        String d;
        String e;

        FakeDiff(int flags, String prefix, String middle, String suffix) {
            this.b = flags;
            this.c = prefix;
            this.d = middle;
            this.e = suffix;
        }
    }

    private static final class FakeSurrounding {
        private final String before;
        private final String selected;
        private final String after;

        FakeSurrounding(String before, String selected, String after) {
            this.before = before;
            this.selected = selected;
            this.after = after;
        }

        @SuppressWarnings("unused")
        CharSequence o() {
            return before;
        }

        @SuppressWarnings("unused")
        CharSequence m() {
            return selected;
        }

        @SuppressWarnings("unused")
        CharSequence n() {
            return after;
        }
    }

    private static final class FakeExtension {
        @SuppressWarnings("unused")
        FakeSurrounding j;

        FakeExtension(String before, String selected, String after) {
            this.j = new FakeSurrounding(before, selected, after);
        }
    }
}
