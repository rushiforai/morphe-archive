/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.os.Looper;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.ss.android.ugc.aweme.comment.translation.model.CommentMultiTranslationResult;
import com.ss.android.ugc.aweme.comment.translation.model.CommentTranslationResult;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * Translate under one comment: the answer is read by the names PineDrama's dex gives it, and a
 * tap asks for each listed language and shows each answer under the original, only on that row.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "en")
public class CommentLanguagesTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private CommentLanguages.Translator saved;

    /** A comment with the getters PineDrama's Comment keeps. */
    public static final class Comment {
        final String cid;
        final String text;

        Comment(String cid, String text) {
            this.cid = cid;
            this.text = text;
        }

        public String getCid() { return cid; }
        public String getAwemeId() { return "7001"; }
        public String getText() { return text; }
    }

    @Before public void setUp() {
        saved = CommentLanguages.translator;
        SettingsStatus.commentLanguagesEnabled = true;
    }

    @After public void tearDown() {
        CommentLanguages.translator = saved;
        SettingsStatus.commentLanguagesEnabled = false;
        Settings.COMMENT_TRANSLATION_LANGUAGES.save("");
    }

    private static CommentMultiTranslationResult answer(String id, String text) {
        return new CommentMultiTranslationResult(List.of(new CommentTranslationResult(id, text)));
    }

    @Test public void theAnswerIsReadForThatCommentOnly() {
        assertEquals("Hola", CommentLanguages.result(answer("c1", "Hola"), "c1"));
        assertNull("an answer for another comment", CommentLanguages.result(answer("c2", "Hola"), "c1"));
        CommentMultiTranslationResult refused = answer("c1", "Hola");
        refused.status_code = 7;
        assertNull("a refused request", CommentLanguages.result(refused, "c1"));
        CommentMultiTranslationResult untranslated = answer("c1", "Hola");
        untranslated.results.get(0).translationStatusCode = 3;
        assertNull("a row PineDrama didn't translate", CommentLanguages.result(untranslated, "c1"));
        assertEquals("no text for a language it doesn't translate into", "",
                CommentLanguages.result(answer("c1", null), "c1"));
    }

    @Test public void aTapShowsEachLanguageUnderTheOriginal() throws Exception {
        Settings.COMMENT_TRANSLATION_LANGUAGES.save("es, de");
        List<String> asked = new ArrayList<>();
        CommentLanguages.translator = (comment, language, group) -> {
            synchronized (asked) {
                asked.add(language + "/" + group);
            }
            return answer("c1", language.equals("es") ? "Hola" : "Hallo");
        };
        FrameLayout row = new FrameLayout(RuntimeEnvironment.getApplication());
        TextView original = new TextView(row.getContext());
        original.setText("Hello there");
        row.addView(original);

        CommentLanguages.bind(row, new Comment("c1", "Hello there"));
        CommentLanguages panel = (CommentLanguages) row.getChildAt(1);
        ((TextView) panel.getChildAt(0)).performClick();
        Utils.awaitBackgroundTasksForTests();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals(List.of("es/7001", "de/7001"), asked);
        assertEquals("Show original", ((TextView) panel.getChildAt(0)).getText().toString());
        assertEquals("Hola", ((TextView) panel.getChildAt(2)).getText().toString());
        assertEquals("Hallo", ((TextView) panel.getChildAt(4)).getText().toString());
    }
}
