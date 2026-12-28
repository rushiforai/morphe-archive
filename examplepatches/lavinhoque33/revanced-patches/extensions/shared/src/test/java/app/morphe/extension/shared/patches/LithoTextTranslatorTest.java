/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.view.View;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.translation.TextTranslator.Translation;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class LithoTextTranslatorTest {

    private static final class TestTranslator extends LithoTextTranslator {
        final LinkedBlockingQueue<List<String>> requests = new LinkedBlockingQueue<>();
        boolean enabled = true;
        String language = "en";
        String excluded = "";

        @Override
        protected boolean isEnabled() {
            return enabled;
        }

        @Override
        protected String languageSetting() {
            return language;
        }

        @Override
        protected String excludedLanguages() {
            return excluded;
        }

        /** The first word of a text is its language, and a translation starts with the target language. */
        @Override
        protected List<Translation> requestTranslations(List<String> texts, String language) {
            List<Translation> translations = new ArrayList<>();
            for (String text : texts) {
                translations.add(new Translation(language + " " + text, text.substring(0, text.indexOf(' '))));
            }
            requests.add(texts);
            return translations;
        }

        @Override
        protected int styleHash() {
            return 0;
        }

        @Override
        protected Message findMessage(CharSequence text) {
            return new Message(0, text.toString());
        }

        @Override
        protected boolean shouldTranslate(Message message) {
            return true;
        }

        @Override
        protected SpannableStringBuilder buildTranslatedText(CharSequence originalText, Message message,
                                                             String translation) {
            return new SpannableStringBuilder(translation);
        }
    }

    private final TestTranslator translator = new TestTranslator();

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    private static void runMainThread() {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200));
    }

    /** Loads the text until the request made for it is done. */
    private CharSequence loadTranslated(CharSequence text, String expected) throws InterruptedException {
        CharSequence loaded = translator.loadText(text);
        for (int i = 0; i < 200 && !expected.equals(loaded.toString()); i++) {
            runMainThread();
            Thread.sleep(10);
            loaded = translator.loadText(text);
        }
        assertEquals(expected, loaded.toString());
        return loaded;
    }

    @Test
    public void translatesTheTextsLoadedTogetherWithOneRequest() throws Exception {
        CharSequence first = "ja one";
        CharSequence second = "ko two";
        translator.loadText(first);
        translator.loadText(second);
        translator.loadText(new StringBuilder("ja one").toString());

        CharSequence translated = loadTranslated(first, "en ja one");
        loadTranslated(second, "en ko two");

        assertEquals(List.of("ja one", "ko two"), translator.requests.poll(1, TimeUnit.SECONDS));
        assertNull(translator.requests.poll());
        // The app can store the returned text and load it again.
        assertSame(translated, translator.loadText(translated));
        assertEquals("en ja one", translator.getTranslatedText(translated.subSequence(0, 4)));
    }

    @Test
    public void rebuildsFromTheOriginalWhenTheLanguageChanges() throws Exception {
        CharSequence translated = loadTranslated("ja one", "en ja one");

        translator.language = "de";

        loadTranslated(translated, "de ja one");
    }

    @Test
    public void showsTheOriginalOfTheTargetAndExcludedLanguages() throws Exception {
        CharSequence english = "en-GB one";
        CharSequence korean = "ko two";
        CharSequence japanese = "ja three";
        translator.excluded = "fr, ko";
        translator.loadText(english);
        translator.loadText(korean);
        loadTranslated(japanese, "en ja three");

        assertSame(english, translator.loadText(english));
        assertSame(korean, translator.loadText(korean));
    }

    @Test
    public void makesNoRequestAfterTheSettingIsTurnedOff() {
        translator.loadText("ja one");
        translator.enabled = false;

        runMainThread();

        assertEquals(0, translator.requests.size());
    }

    @Test
    public void stopsLayingOutAHostThatKeepsTheOldText() {
        CharSequence waiting = translator.loadText("ja one");
        LithoRelayoutPatch.RelayoutSpan span = ((Spanned) waiting).getSpans(0, waiting.length(),
                LithoRelayoutPatch.RelayoutSpan.class)[0];
        View shownHost = new View(RuntimeEnvironment.getApplication()) {
            @Override
            public boolean isShown() {
                return true;
            }
        };

        int relayouts = 0;
        while (relayouts < 100 && span.canRelayoutHost(shownHost)) {
            relayouts++;
        }

        assertTrue("Relayouts: " + relayouts, relayouts > 0 && relayouts < 100);
    }
}
