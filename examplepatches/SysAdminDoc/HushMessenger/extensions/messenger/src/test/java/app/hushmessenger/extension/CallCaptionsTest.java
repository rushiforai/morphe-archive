package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class CallCaptionsTest {
    /** What the recognizer's end of the pipe was handed. */
    private static final class Taken implements CallCaptions.Sink {
        final List<byte[]> offers = new ArrayList<>();
        boolean closed, fails;

        @Override public int offer(byte[] data, int count) throws IOException {
            if (fails) throw new IOException("Broken pipe");
            offers.add(Arrays.copyOf(data, count));
            return count;
        }

        @Override public void close() {
            closed = true;
        }

        int bytes() {
            int all = 0;
            for (byte[] offer : offers) all += offer.length;
            return all;
        }
    }

    /** The phone's speech pieces, as a call would use them. */
    private static final class Phone implements CallCaptions.Parts {
        String listenedFor, translatedFrom, translatedTo, voiceFor, downloaded;
        CallCaptions.Feed feed;
        boolean ended, translatorClosed, voiceClosed, ducking, translates = true;
        final List<String> said = new ArrayList<>();
        List<String> installed = Arrays.asList("en-US", "es-ES"), more = Collections.singletonList("fr-FR"), targets = Arrays.asList("es", "de");

        @Override public CallCaptions.Listening listen(Context context, CallCaptions.Feed feed, String language) {
            this.feed = feed;
            listenedFor = language;
            return () -> ended = true;
        }

        @Override public void translator(Context context, String from, String to, Consumer<CallCaptions.Translating> ready) {
            translatedFrom = from;
            translatedTo = to;
            ready.accept(!translates ? null : new CallCaptions.Translating() {
                @Override public void translate(String text, Consumer<String> done) {
                    done.accept("[" + to + "] " + text);
                }

                @Override public void close() {
                    translatorClosed = true;
                }
            });
        }

        @Override public CallCaptions.Speaking voice(Context context, String language, boolean duck) {
            voiceFor = language;
            return new CallCaptions.Speaking() {
                @Override public void say(String text) {
                    said.add(text);
                }

                @Override public boolean ducking() {
                    return duck && ducking;
                }

                @Override public void close() {
                    voiceClosed = true;
                }
            };
        }

        @Override public void heardLanguages(Context context, BiConsumer<List<String>, List<String>> ready) {
            ready.accept(installed, installed == null ? null : more);
        }

        @Override public void shownLanguages(Context context, String from, Consumer<List<String>> ready) {
            ready.accept(targets);
        }

        @Override public void download(Context context, String language) {
            downloaded = language;
        }

        /** What the recognizer says about a language settings asks about, at once unless [answersLater]. */
        int hears = CallCaptions.HEARS;
        boolean answersLater;
        String triedFor;
        IntConsumer waiting;

        @Override public void tryHearing(Context context, String language, IntConsumer answer) {
            triedFor = language;
            if (answersLater) waiting = answer;
            else answer.accept(hears);
        }
    }

    private Phone phone;
    private ActivityController<Activity> screen;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CallRecording.resetForTests();
        phone = new Phone();
        CallCaptions.parts = phone;
        CallRecording.register(RuntimeEnvironment.getApplication());
    }

    @After public void tidy() {
        if (screen != null) screen.pause().stop().destroy();
        idle();
        CallRecording.resetForTests();
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private void on(String key) {
        Settings.preferences.edit().putBoolean(key, true).commit();
    }

    private void choose(String key, String language) {
        Settings.preferences.edit().putString(key, language).commit();
    }

    private void callStarts() {
        if (screen == null) {
            screen = Robolectric.buildActivity(Activity.class).setup();
            idle();
        }
        CallRecording.playoutStarted();
        idle();
    }

    private void callEnds() {
        CallRecording.playoutStopped();
        idle();
    }

    private static String shown() {
        TextView box = CallCaptions.box();
        return box == null ? null : box.getText().toString();
    }

    private static short[] tone(short value, int count) {
        short[] sound = new short[count];
        Arrays.fill(sound, value);
        return sound;
    }

    @Test public void theFeedHandsOverTheirSoundLittleEndianALittleBehind() {
        CallCaptions.Feed feed = new CallCaptions.Feed();
        Taken taken = new Taken();
        feed.into(taken);
        // 100 ms of them at 0x1234, ending 100 ms into the call.
        feed.side.offer(tone((short) 0x1234, 1600), 1600, 1, CallMix.RATE, 100);
        feed.pump(CallMix.LAG_MILLIS);
        assertEquals("Nothing is due until the lag has passed", 0, taken.bytes());
        feed.pump(CallMix.LAG_MILLIS + 100);
        assertEquals(3200, taken.bytes());
        byte[] first = taken.offers.get(0);
        assertEquals(0x34, first[0]);
        assertEquals(0x12, first[1]);
        assertEquals(0x34, first[3198]);
        assertEquals(0x12, first[3199]);
        feed.pump(CallMix.LAG_MILLIS + 100);
        assertEquals("What's handed over isn't handed over again", 3200, taken.bytes());
    }

    @Test public void withNowhereToGoTheSoundIsDroppedNotSavedUp() {
        CallCaptions.Feed feed = new CallCaptions.Feed();
        feed.pump(CallMix.LAG_MILLIS + 1000);
        Taken taken = new Taken();
        feed.into(taken);
        feed.pump(CallMix.LAG_MILLIS + 1100);
        assertEquals("Only the 100 ms since there was somewhere to go", 3200, taken.bytes());
        Taken next = new Taken();
        feed.into(next);
        assertTrue("A new session's pipe closes the last one", taken.closed);
        feed.finishUp();
        assertTrue(next.closed);
    }

    @Test public void aPipeTheRecognizerLetGoOfIsClosedAndLeftAlone() {
        CallCaptions.Feed feed = new CallCaptions.Feed();
        Taken taken = new Taken();
        taken.fails = true;
        feed.into(taken);
        feed.pump(CallMix.LAG_MILLIS + 100);
        assertTrue(taken.closed);
        taken.fails = false;
        feed.pump(CallMix.LAG_MILLIS + 200);
        assertTrue(taken.offers.isEmpty());
    }

    @Test public void theBoxKeepsTheLastTwoLinesAndWhatsStillBeingSaid() {
        CallCaptions.Lines lines = new CallCaptions.Lines();
        assertTrue(lines.isEmpty());
        assertNull("Nothing said is no line", lines.finish("  "));
        lines.partial("one");
        assertEquals("one", lines.text());
        lines.finish("One.");
        lines.finish("Two.");
        lines.partial("thr");
        lines.note("A note");
        assertEquals("A note keeps what's still being heard", "Two.\nA note\nthr", lines.text());
        lines.finish("Three.");
        assertEquals("A note\nThree.", lines.text());
        lines.clear();
        assertTrue(lines.isEmpty());

        StringBuilder long_ = new StringBuilder();
        for (int i = 0; i < 60; i++) long_.append("word").append(i).append(' ');
        lines.finish(long_.toString());
        String cut = lines.text();
        assertTrue(cut.length() <= CallCaptions.Lines.MOST_CHARACTERS);
        assertTrue("Cut at a word, newest kept", cut.startsWith("word") && cut.endsWith("word59"));
    }

    @Test public void theirVoiceIsTurnedDownInPlaceInThePhonesByteOrder() {
        ByteBuffer frame = ByteBuffer.allocateDirect(320).order(ByteOrder.nativeOrder());
        for (int i = 0; i < 160; i++) frame.putShort(i * 2, (short) 1000);
        frame.order(ByteOrder.BIG_ENDIAN).position(320);
        CallCaptions.duck(frame, 320, CallCaptions.DUCKED);
        ByteBuffer read = frame.duplicate().order(ByteOrder.nativeOrder());
        for (int i = 0; i < 160; i++) assertEquals(250, read.getShort(i * 2));
        assertEquals("The audio thread's own position is left alone", 320, frame.position());
    }

    @Test public void offNoCaptionsRun() {
        callStarts();
        assertFalse(CallCaptions.running());
        assertNull(phone.listenedFor);
    }

    @Config(sdk = 32)
    @Test public void android12CantRunThemAndCallsStayAsTheyAre() {
        on(CallCaptions.KEY);
        assertFalse(Settings.available(CallCaptions.KEY));
        callStarts();
        assertFalse(CallCaptions.running());
    }

    @Test public void aCallListensInTheirLanguageAndTheBoxShowsWhatsSaid() {
        on(CallCaptions.KEY);
        choose(CallCaptions.HEARD_LANGUAGE, "es-ES");
        choose(CallCaptions.SHOWN_LANGUAGE, CallCaptions.UNTRANSLATED);
        callStarts();
        assertTrue(CallCaptions.running());
        assertEquals("es-ES", phone.listenedFor);
        assertNull("Kept as spoken, so nothing's translated", phone.translatedTo);
        assertNull("Nothing's said yet", shown());

        CallCaptions.partial("hola qu");
        assertEquals("hola qu", shown());
        CallCaptions.finished("Hola, ¿qué tal?");
        assertEquals("Hola, ¿qué tal?", shown());
        View box = CallCaptions.box();
        assertSame(screen.get().findViewById(android.R.id.content), box.getParent());
        assertFalse("Taps go through to the call's buttons", box.isClickable());

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(CallCaptions.IDLE_MILLIS));
        assertNull("A quiet stretch clears the box", shown());
        CallCaptions.partial("y tú");
        assertEquals("y tú", shown());

        callEnds();
        assertFalse(CallCaptions.running());
        assertTrue(phone.ended);
        assertNull(shown());
    }

    @Test public void aTranslatedLineReplacesWhatWasHeardAndIsReadAloud() {
        on(CallCaptions.KEY);
        on(CallCaptions.SPEAK);
        choose(CallCaptions.HEARD_LANGUAGE, "es-ES");
        choose(CallCaptions.SHOWN_LANGUAGE, "en-US");
        callStarts();
        assertEquals("es-ES", phone.translatedFrom);
        assertEquals("en-US", phone.translatedTo);
        assertEquals("The voice speaks the shown language", "en-US", phone.voiceFor);

        CallCaptions.finished("Hola");
        assertEquals("[en-US] Hola", shown());
        assertEquals(Collections.singletonList("[en-US] Hola"), phone.said);

        callEnds();
        assertTrue(phone.translatorClosed);
        assertTrue(phone.voiceClosed);
    }

    @Test public void withoutATranslatorTheBoxSaysSoAndTheVoiceStaysQuiet() {
        on(CallCaptions.KEY);
        on(CallCaptions.SPEAK);
        phone.translates = false;
        choose(CallCaptions.HEARD_LANGUAGE, "es-ES");
        choose(CallCaptions.SHOWN_LANGUAGE, "en-US");
        callStarts();
        String note = new SettingsText(screen.get()).get("call_captions_untranslated");
        assertEquals(note, shown());
        CallCaptions.finished("Hola");
        assertEquals(note + "\nHola", shown());
        assertTrue("A Spanish line isn't read in an English voice", phone.said.isEmpty());
    }

    @Test public void theSameLanguageIsNeverTranslatedButIsReadAloud() {
        on(CallCaptions.KEY);
        on(CallCaptions.SPEAK);
        choose(CallCaptions.HEARD_LANGUAGE, "en-GB");
        choose(CallCaptions.SHOWN_LANGUAGE, "en-US");
        callStarts();
        assertNull(phone.translatedTo);
        CallCaptions.finished("Cheers");
        assertEquals(Collections.singletonList("Cheers"), phone.said);
    }

    /** #311: the recognizer switches to the language it heard, and captions are translated from that one from then on. */
    @Test public void aDetectedLanguageIsTranslatedFromAndTheVoiceOnlyReadsItsOwn() {
        on(CallCaptions.KEY);
        on(CallCaptions.SPEAK);
        choose(CallCaptions.DETECT_LANGUAGES, "en-US,es-ES");
        choose(CallCaptions.HEARD_LANGUAGE, CallCaptions.DETECT);
        choose(CallCaptions.SHOWN_LANGUAGE, "en-US");
        callStarts();
        assertEquals("The phone's language first", "en-US", phone.listenedFor);
        assertNull(phone.translatedTo);
        CallCaptions.finished("Hello");
        assertEquals(Collections.singletonList("Hello"), phone.said);

        CallCaptions.spokenIn("es-ES");
        assertEquals("es-ES", phone.translatedFrom);
        assertEquals("en-US", phone.translatedTo);
        CallCaptions.finished("Hola");
        assertEquals("Hello\n[en-US] Hola", shown());
        assertEquals(Arrays.asList("Hello", "[en-US] Hola"), phone.said);

        CallCaptions.spokenIn("en-GB");
        assertTrue("Back in the shown language, the translator goes", phone.translatorClosed);
        CallCaptions.finished("Cheers");
        assertEquals(Arrays.asList("Hello", "[en-US] Hola", "Cheers"), phone.said);
        callEnds();

        // Kept as spoken, a line in the other language is shown and never read in the wrong voice.
        choose(CallCaptions.SHOWN_LANGUAGE, CallCaptions.UNTRANSLATED);
        phone.said.clear();
        phone.translatedFrom = null;
        callStarts();
        assertEquals("en-US", phone.voiceFor);
        CallCaptions.spokenIn("es-ES");
        assertNull("Nothing's translated", phone.translatedFrom);
        CallCaptions.finished("Hola");
        assertEquals("Hola", shown());
        assertTrue(phone.said.isEmpty());
    }

    @Test public void detectTheLanguageIsOfferedWhenThePhoneHasTwoAndSavesThem() {
        on(CallCaptions.KEY);
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            Button heard = root.findViewWithTag("call_captions_heard");
            heard.performClick();
            idle();
            Dialog sheet = ShadowDialog.getLatestDialog();
            TextView detect = sheet.getWindow().getDecorView().findViewWithTag("call_captions_language_" + CallCaptions.DETECT);
            assertEquals(new SettingsText(page.get()).get("call_captions_detect"), detect.getText().toString());
            detect.performClick();
            idle();
            assertEquals(CallCaptions.DETECT, Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertEquals("en-US,es-ES", Settings.preferences.getString(CallCaptions.DETECT_LANGUAGES, null));
            assertTrue(CallCaptions.detecting());
            assertFalse(sheet.isShowing());
            assertEquals(new SettingsText(page.get()).get("call_captions_heard", "English, Spanish"), heard.getText().toString());

            phone.installed = Collections.singletonList("en-US");
            heard.performClick();
            idle();
            View one = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            assertNull("One language has nothing to tell apart", one.findViewWithTag("call_captions_language_" + CallCaptions.DETECT));
            TextView hint = one.findViewWithTag("call_captions_detect_needs_two");
            assertEquals("It says how to get it", new SettingsText(page.get()).get("call_captions_detect_needs_two"), hint.getText().toString());

            ShadowDialog.getLatestDialog().dismiss();
            idle();
            phone.more = Collections.emptyList();
            heard.performClick();
            idle();
            assertNull("Nothing to download, so no pointer to one",
                ShadowDialog.getLatestDialog().getWindow().getDecorView().findViewWithTag("call_captions_detect_needs_two"));
        }
    }

    @Test public void theirVoiceIsOnlyLoweredWhileACaptionIsReadAndThatsOn() {
        on(CallCaptions.KEY);
        on(CallCaptions.SPEAK);
        callStarts();
        AudioTrack speaker = new AudioTrack(AudioManager.STREAM_VOICE_CALL, 16000, AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT, 640, AudioTrack.MODE_STREAM);
        ByteBuffer frame = ByteBuffer.allocateDirect(320).order(ByteOrder.nativeOrder());
        for (int i = 0; i < 160; i++) frame.putShort(i * 2, (short) 1000);
        phone.ducking = true;
        CallRecording.heard(speaker, frame, 320);
        assertEquals("Lowering is its own switch", 1000, frame.getShort(0));
        callEnds();

        on(CallCaptions.DUCK);
        callStarts();
        phone.ducking = false;
        CallRecording.heard(speaker, frame, 320);
        assertEquals("Nothing's being read", 1000, frame.getShort(0));
        phone.ducking = true;
        CallRecording.heard(speaker, frame, 320);
        assertEquals(250, frame.getShort(0));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aRecognizerThatGivesUpSaysWhyOnceAndEndsThere() {
        on(CallCaptions.KEY);
        callStarts();
        CallCaptions.stopped("call_captions_stopped", null);
        CallCaptions.stopped("call_captions_stopped", null);
        assertEquals(new SettingsText(screen.get()).get("call_captions_stopped"), shown());
        assertTrue(phone.ended);
    }

    @Test public void settingsListsThePhonesLanguagesAndAPickSaves() {
        on(CallCaptions.KEY);
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            Button heard = root.findViewWithTag("call_captions_heard");
            assertNotNull(heard);
            String phoneLanguage = CallCaptions.name(java.util.Locale.getDefault().toLanguageTag());
            assertEquals(new SettingsText(page.get()).get("call_captions_heard", phoneLanguage), heard.getText().toString());

            heard.performClick();
            idle();
            View sheet = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            assertNotNull(sheet.findViewWithTag("call_captions_language_phone"));
            assertNotNull(sheet.findViewWithTag("call_captions_language_en-US"));
            TextView later = sheet.findViewWithTag("call_captions_language_fr-FR");
            assertEquals(new SettingsText(page.get()).get("call_captions_download", CallCaptions.name("fr-FR")), later.getText().toString());
            sheet.findViewWithTag("call_captions_language_es-ES").performClick();
            idle();
            assertEquals("es-ES", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertFalse(ShadowDialog.getLatestDialog().isShowing());
            assertEquals(new SettingsText(page.get()).get("call_captions_heard", CallCaptions.name("es-ES")), heard.getText().toString());

            heard.performClick();
            idle();
            ShadowDialog.getLatestDialog().getWindow().getDecorView().findViewWithTag("call_captions_language_fr-FR").performClick();
            idle();
            assertEquals("fr-FR", phone.downloaded);
            assertEquals("fr-FR", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));

            Button shownButton = root.findViewWithTag("call_captions_shown");
            shownButton.performClick();
            idle();
            Dialog shownSheet = ShadowDialog.getLatestDialog();
            assertNotNull(shownSheet.getWindow().getDecorView().findViewWithTag("call_captions_language_de"));
            shownSheet.getWindow().getDecorView().findViewWithTag("call_captions_language_" + CallCaptions.UNTRANSLATED).performClick();
            idle();
            assertTrue(CallCaptions.untranslated());
            assertEquals(new SettingsText(page.get()).get("call_captions_shown", new SettingsText(page.get()).get("call_captions_untranslated_choice")),
                shownButton.getText().toString());
        }
    }

    @Test public void theOtherLanguagesLeaveOutWhatThePhoneAlreadyOfferedAndReadInOrder() {
        List<String> others = CallCaptions.others(Arrays.asList("en-US", "es-ES", ""));

        assertFalse("English is already in the sheet", others.contains("en"));
        assertFalse("so is Spanish", others.contains("es"));
        assertTrue("Filipino isn't, and the phone never listed it", others.contains("fil"));
        List<String> names = new ArrayList<>();
        for (String language : others) names.add(CallCaptions.name(language));
        List<String> inOrder = new ArrayList<>(names);
        Collections.sort(inOrder, String::compareToIgnoreCase);
        assertEquals(inOrder, names);
    }

    /** #159: the reporter's language wasn't in what the phone reported, so the sheet has to offer the rest. */
    @Test public void aLanguageThePhoneNeverListedCanStillBePicked() {
        on(CallCaptions.KEY);
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            root.findViewWithTag("call_captions_heard").performClick();
            idle();
            View sheet = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            assertNull("the phone didn't report Filipino", sheet.findViewWithTag("call_captions_language_fil"));

            sheet.findViewWithTag("call_captions_language_other").performClick();
            idle();

            TextView filipino = sheet.findViewWithTag("call_captions_language_fil");
            assertEquals(CallCaptions.name("fil"), filipino.getText().toString());
            assertNull("the phone's own list stepped aside", sheet.findViewWithTag("call_captions_language_en-US"));
            filipino.performClick();
            idle();
            assertEquals("fil", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertEquals("the phone fetches the model first", "fil", phone.downloaded);

            phone.downloaded = null;
            Button shownButton = root.findViewWithTag("call_captions_shown");
            shownButton.performClick();
            idle();
            sheet = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            sheet.findViewWithTag("call_captions_language_other").performClick();
            idle();
            sheet.findViewWithTag("call_captions_language_fil").performClick();
            idle();
            assertEquals("fil", Settings.preferences.getString(CallCaptions.SHOWN_LANGUAGE, null));
            assertNull("nothing to download for a language captions are shown in", phone.downloaded);
        }
    }

    /** Opens the heard sheet, then every other language, and picks [language] there. */
    private static Dialog pickFromEveryLanguage(View root, String language) {
        root.findViewWithTag("call_captions_heard").performClick();
        idle();
        Dialog sheet = ShadowDialog.getLatestDialog();
        sheet.getWindow().getDecorView().findViewWithTag("call_captions_language_other").performClick();
        idle();
        sheet.getWindow().getDecorView().findViewWithTag("call_captions_language_" + language).performClick();
        idle();
        return sheet;
    }

    /** #244: Filipino, picked from every language, was only turned down by the S26 Ultra's recognizer once a call began. */
    @Test public void aLanguageThePhoneTurnsDownIsntSavedAndTheSheetSaysSo() {
        on(CallCaptions.KEY);
        choose(CallCaptions.HEARD_LANGUAGE, "es-ES");
        phone.hears = CallCaptions.HEARS_NEVER;
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            Dialog sheet = pickFromEveryLanguage(root, "fil");

            assertEquals("fil", phone.triedFor);
            assertTrue("The sheet stays open", sheet.isShowing());
            View body = sheet.getWindow().getDecorView();
            TextView why = body.findViewWithTag("call_captions_cant_hear");
            assertNotNull("and says why", why);
            assertEquals(new SettingsText(page.get()).get("call_captions_cant_hear", CallCaptions.name("fil")), why.getText().toString());
            assertNotNull("with the languages to pick from under it", body.findViewWithTag("call_captions_language_fil"));
            assertEquals("What was saved stays", "es-ES", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertNull("and nothing is fetched", phone.downloaded);
            assertEquals(new SettingsText(page.get()).get("call_captions_heard", CallCaptions.name("es-ES")),
                ((Button) root.findViewWithTag("call_captions_heard")).getText().toString());

            phone.hears = CallCaptions.HEARS;
            body.findViewWithTag("call_captions_language_de").performClick();
            idle();
            assertEquals("Another pick from the same list still saves", "de", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertFalse(sheet.isShowing());
        }
    }

    @Test public void aLanguageIsSavedOnlyOnceThePhoneTakesIt() {
        on(CallCaptions.KEY);
        phone.answersLater = true;
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            Dialog sheet = pickFromEveryLanguage(page.get().getWindow().getDecorView(), "fil");
            TextView asking = sheet.getWindow().getDecorView().findViewWithTag("call_captions_checking");
            assertEquals(new SettingsText(page.get()).get("call_captions_checking", CallCaptions.name("fil")), asking.getText().toString());
            assertNull("Nothing saved while the phone is asked", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertNull(phone.downloaded);

            phone.waiting.accept(CallCaptions.HEARS);
            idle();
            assertEquals("fil", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
            assertEquals("and its model is fetched", "fil", phone.downloaded);
            assertFalse(sheet.isShowing());
        }
    }

    @Test public void thePhonesLanguageIsAskedAboutOnlyWhenTheRecognizerDoesntHaveIt() {
        String phoneLanguage = java.util.Locale.getDefault().toLanguageTag();
        on(CallCaptions.KEY);
        choose(CallCaptions.HEARD_LANGUAGE, "es-ES");
        phone.installed = Arrays.asList(phoneLanguage, "es-ES");
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            root.findViewWithTag("call_captions_heard").performClick();
            idle();
            ShadowDialog.getLatestDialog().getWindow().getDecorView().findViewWithTag("call_captions_language_phone").performClick();
            idle();
            assertNull("The recognizer already has it", phone.triedFor);
            assertEquals("", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
        }

        choose(CallCaptions.HEARD_LANGUAGE, "es-ES");
        phone.installed = Collections.singletonList("es-ES");
        phone.more = Collections.emptyList();
        phone.hears = CallCaptions.HEARS_NEVER;
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            root.findViewWithTag("call_captions_heard").performClick();
            idle();
            Dialog sheet = ShadowDialog.getLatestDialog();
            sheet.getWindow().getDecorView().findViewWithTag("call_captions_language_phone").performClick();
            idle();
            assertEquals("The phone's own language goes past the recognizer too", phoneLanguage, phone.triedFor);
            assertTrue(sheet.isShowing());
            assertNotNull(sheet.getWindow().getDecorView().findViewWithTag("call_captions_cant_hear"));
            assertNotNull("The phone's choices come back", sheet.getWindow().getDecorView().findViewWithTag("call_captions_heard_choices"));
            assertEquals("es-ES", Settings.preferences.getString(CallCaptions.HEARD_LANGUAGE, null));
        }
    }

    @Test public void aPhoneWithoutOnDeviceRecognitionSaysSoInTheSheet() {
        phone.installed = null;
        phone.targets = Collections.emptyList();
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            root.findViewWithTag("call_captions_heard").performClick();
            idle();
            View sheet = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            assertNotNull(sheet.findViewWithTag("call_captions_no_recognizer"));
            assertNull(sheet.findViewWithTag("call_captions_heard_choices"));
            sheet.findViewWithTag("call_captions_cancel").performClick();
            idle();

            root.findViewWithTag("call_captions_shown").performClick();
            idle();
            sheet = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            assertNotNull(sheet.findViewWithTag("call_captions_no_translator"));
            assertNotNull("As spoken stays a choice", sheet.findViewWithTag("call_captions_language_" + CallCaptions.UNTRANSLATED));
        }
    }
}
