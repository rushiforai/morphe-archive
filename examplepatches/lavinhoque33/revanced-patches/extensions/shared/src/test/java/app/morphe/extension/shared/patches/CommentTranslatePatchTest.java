/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7044
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.URLSpan;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.patches.CommentTranslatePatch.TranslationStyle;
import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class CommentTranslatePatchTest {

    private record TestContext(String path) implements ContextInterface {
        @Override
        public String patch_getIdentifier() {
            return null;
        }

        @Override
        public StringBuilder patch_getPathBuilder() {
            return new StringBuilder(path);
        }

        @Override
        public Integer patch_getHeightConstraint() {
            return null;
        }

        @Override
        public Object patch_getHorizontalCollectionSwipeProtector() {
            return null;
        }
    }

    @Before
    public void setUp() {
        var context = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = context.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(context);
        SharedYouTubeSettings.COMMENT_TRANSLATE.resetToDefault();
        SharedYouTubeSettings.COMMENT_TRANSLATE_STYLE.resetToDefault();
        SharedYouTubeSettings.COMMENT_TRANSLATE_LANGUAGE.save("en");
    }

    private static boolean isCommentTextPath(String path) {
        return CommentTranslatePatch.isCommentTextPath(new StringBuilder(path));
    }

    private static String commentPath(int containers) {
        return "comment_thread.e|abc|comment.e|def|" + "ContainerType|".repeat(containers) + "TextType|";
    }

    @Test
    public void recognizesCommentBodyPath() {
        assertTrue(isCommentTextPath(commentPath(7)));
        assertTrue(isCommentTextPath(commentPath(9)));
        // The author and the time are nested less deeply than the body.
        assertFalse(isCommentTextPath(commentPath(3)));
        assertFalse(isCommentTextPath(commentPath(7).replace("|comment.e|def", "")));
        assertFalse(isCommentTextPath(commentPath(7) + "ContainerType|"));
        assertFalse(isCommentTextPath("|comment.e"));
    }

    @Test
    public void handlesOnlyCommentBodiesWhileTheSettingIsOn() {
        String text = "ありがとう";
        var body = new TestContext(commentPath(7));
        assertSame(text, CommentTranslatePatch.onLithoTextLoaded(body, text));

        SharedYouTubeSettings.COMMENT_TRANSLATE.save(true);
        assertSame(text, CommentTranslatePatch.onLithoTextLoaded(new TestContext(commentPath(3)), text));
        assertSame(text, CommentTranslatePatch.onLithoTextLoaded(new Object(), text));
        assertNull(CommentTranslatePatch.onLithoTextLoaded(body, null));

        CharSequence waiting = CommentTranslatePatch.onLithoTextLoaded(body, text);
        assertEquals(text, waiting.toString());
        assertEquals(1, ((Spanned) waiting).getSpans(0, waiting.length(),
                LithoRelayoutPatch.RelayoutSpan.class).length);
    }

    @Test
    public void skipsTextsWithoutWords() {
        assertTrue(CommentTranslatePatch.shouldTranslate("Great video, thanks!"));
        assertTrue(CommentTranslatePatch.shouldTranslate("ありがとう"));
        assertFalse(CommentTranslatePatch.shouldTranslate("12:34 !!!"));
        assertFalse(CommentTranslatePatch.shouldTranslate("https://example.com/video"));
        assertTrue(CommentTranslatePatch.shouldTranslate("https://example.com/video\nGreat"));
        assertFalse(CommentTranslatePatch.shouldTranslate("a".repeat(2_001)));
    }

    @Test
    public void removesOnlyShortcodesFromWords() {
        assertEquals("hello   world", LithoTextTranslator.extractWords("hello :wave: world", 0));
        // The minutes of a timestamp are not a shortcode.
        assertEquals("1:23:45 best part\n😀", LithoTextTranslator.extractWords("1:23:45 best part\n😀", 0));
    }

    @Test
    public void stylesKeepLinksOnlyOnTheOriginal() {
        SpannableString original = new SpannableString("@user hola");
        URLSpan mention = new URLSpan("https://example.com");
        ForegroundColorSpan color = new ForegroundColorSpan(0xFF123456);
        original.setSpan(mention, 0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        original.setSpan(color, 0, original.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        Spanned both = CommentTranslatePatch.buildTranslatedComment(original, "@user hello");
        assertEquals("@user hola\n\n(@user hello)", both.toString());
        assertEquals(0, both.getSpanStart(mention));
        assertEquals(5, both.getSpanEnd(mention));

        SharedYouTubeSettings.COMMENT_TRANSLATE_STYLE.save(TranslationStyle.TRANSLATED_ONLY);
        Spanned translated = CommentTranslatePatch.buildTranslatedComment(original, "@user hello");
        assertEquals("@user hello", translated.toString());
        assertEquals(0, translated.getSpans(0, translated.length(), URLSpan.class).length);
        assertEquals(0, translated.getSpanStart(color));
        assertEquals(translated.length(), translated.getSpanEnd(color));
    }
}
