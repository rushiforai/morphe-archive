package app.hushmessenger.extension;

import android.content.Context;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * #390, #391: Translate messages shows a message in another language in the phone's language, with the words it came
 * with under it, through the phone's own translator, the one Live captions on calls uses. The fake phone here takes any
 * message with "hola" in it for Spanish and translates that one word.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ChatTranslateTest {
    private final List<String> made = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();
    private Locale locale;

    @Before public void start() {
        locale = Locale.getDefault();
        Locale.setDefault(Locale.US);
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        HiddenWords.resetForTests();
        ChatTranslate.resetForTests();
        ChatTranslate.work = Runnable::run;
        ChatTranslate.detector = (context, text) -> text.contains("hola") ? "es" : "en";
        CallCaptions.parts = new Phone(true);
    }

    @After public void stop() {
        ChatTranslate.resetForTests();
        HiddenWords.resetForTests();
        CallCaptions.parts = null;
        Locale.setDefault(locale);
    }

    @Test public void offLeavesEveryMessageAsItCame() {
        assertEquals("hola amigo", Settings.labelKeptUnsent("hola amigo", "m1"));
        idle();
        assertEquals("hola amigo", Settings.labelKeptUnsent("hola amigo", "m1"));
        assertEquals(List.of(), made);
        assertEquals(0, Settings.lastActive(ChatTranslate.KEY));
    }

    @Test public void aMessageInAnotherLanguageShowsTranslatedTheNextTimeItsRowDraws() {
        on();
        // The first draw can't wait on the translator, so it shows the words as they came.
        assertEquals("hola amigo", Settings.labelKeptUnsent("hola amigo", "m1"));
        idle();
        assertEquals("hello amigo\n(hola amigo)", Settings.labelKeptUnsent("hola amigo", "m1"));
        assertTrue(Settings.lastActive(ChatTranslate.KEY) > 0);
        // An encrypted chat's row goes through its own getter, and the same translator serves the next message.
        assertEquals("hola otra vez", Settings.labelKeptUnsentRow("hola otra vez", "m2", "t2", 1L, 2L, 0, 0));
        idle();
        assertEquals("hello otra vez\n(hola otra vez)", Settings.labelKeptUnsentRow("hola otra vez", "m2", "t2", 1L, 2L, 0, 0));
        assertEquals(List.of("es>en-US"), made);
        // A message already in the phone's language never reaches the translator.
        assertEquals("good morning", Settings.labelKeptUnsent("good morning", "m3"));
        idle();
        assertEquals("good morning", Settings.labelKeptUnsent("good morning", "m3"));
        assertEquals(List.of("hola amigo", "hola otra vez"), asked);
    }

    @Test public void anArrivingMessageIsTranslatedBeforeItsRowFirstDraws() {
        assertFalse(Settings.logReceivedMessages());
        on();
        // The notification hook's gate lets the message through for this switch alone.
        assertTrue(Settings.logReceivedMessages());
        Settings.recordReceivedMessage("hola amigo", "ONE_TO_ONE:1:2");
        idle();
        assertEquals("hello amigo\n(hola amigo)", Settings.labelKeptUnsent("hola amigo", "m1"));
    }

    @Test public void aPhoneWithNoTranslatorForTheLanguageLeavesTheWordsAndAsksOnce() {
        CallCaptions.parts = new Phone(false);
        on();
        Settings.labelKeptUnsent("hola amigo", "m1");
        idle();
        assertEquals("hola amigo", Settings.labelKeptUnsent("hola amigo", "m1"));
        Settings.labelKeptUnsent("hola otra vez", "m2");
        idle();
        assertEquals("hola otra vez", Settings.labelKeptUnsent("hola otra vez", "m2"));
        assertEquals(List.of("es>en-US"), made);
        assertEquals(0, Settings.lastActive(ChatTranslate.KEY));
    }

    @Test public void aHiddenMessageStaysHidden() {
        on();
        Settings.preferences.edit().putBoolean(HiddenWords.KEY, true).putString(HiddenWords.WORDS, "hola").commit();
        assertEquals(HiddenWords.MASK, Settings.labelKeptUnsent("hola amigo", "m1"));
        idle();
        assertEquals(HiddenWords.MASK, Settings.labelKeptUnsent("hola amigo", "m1"));
        assertEquals(List.of(), made);
    }

    @Test public void theTranslationKeepsTheWordsWhenTheTranslatorHasNothingNew() {
        assertEquals("hola", ChatTranslate.shown("hola", null));
        assertEquals("hola", ChatTranslate.shown("hola", " hola "));
        assertEquals("hello\n(hola)", ChatTranslate.shown("hola", "hello"));
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(ChatTranslate.KEY, true).commit();
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private final class Phone implements CallCaptions.Parts {
        private final boolean has;

        Phone(boolean has) {
            this.has = has;
        }

        @Override public CallCaptions.Listening listen(Context context, CallCaptions.Feed feed, String language) {
            throw new AssertionError("messages never listen");
        }

        @Override public void translator(Context context, String from, String to, Consumer<CallCaptions.Translating> ready) {
            made.add(from + ">" + to);
            ready.accept(!has ? null : new CallCaptions.Translating() {
                @Override public void translate(String said, Consumer<String> done) {
                    asked.add(said);
                    done.accept(said.replace("hola", "hello"));
                }

                @Override public void close() {
                }
            });
        }

        @Override public CallCaptions.Speaking voice(Context context, String language, boolean duck) {
            throw new AssertionError("messages never speak");
        }

        @Override public void heardLanguages(Context context, BiConsumer<List<String>, List<String>> ready) {
        }

        @Override public void shownLanguages(Context context, String from, Consumer<List<String>> ready) {
        }

        @Override public void download(Context context, String language) {
        }

        @Override public void tryHearing(Context context, String language, IntConsumer answer) {
        }
    }
}
