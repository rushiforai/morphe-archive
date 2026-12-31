package dev.jason.gboardpatches.extension.spacebargesture;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardSpacebarWebSearchTest {
    @Test
    public void normalizeQueryTrimsCollapsesAndTruncates() {
        Assert.assertNull(GboardSpacebarWebSearch.normalizeQuery(null));
        Assert.assertNull(GboardSpacebarWebSearch.normalizeQuery("   \n\t  "));
        Assert.assertEquals("hello world",
                GboardSpacebarWebSearch.normalizeQuery("  hello \n\t  world  "));

        StringBuilder longInput = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longInput.append('a');
        }
        String normalized = GboardSpacebarWebSearch.normalizeQuery(longInput.toString());
        Assert.assertNotNull(normalized);
        Assert.assertEquals(GboardSpacebarWebSearch.MAX_QUERY_LENGTH, normalized.length());
    }

    @Test
    public void isPasswordEditorBlocksAllPasswordVariations() {
        Assert.assertFalse(GboardSpacebarWebSearch.isPasswordEditor(null));

        EditorInfo normal = new EditorInfo();
        normal.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL;
        Assert.assertFalse(GboardSpacebarWebSearch.isPasswordEditor(normal));

        EditorInfo textPwd = new EditorInfo();
        textPwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        Assert.assertTrue(GboardSpacebarWebSearch.isPasswordEditor(textPwd));

        EditorInfo webPwd = new EditorInfo();
        webPwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        Assert.assertTrue(GboardSpacebarWebSearch.isPasswordEditor(webPwd));

        EditorInfo visiblePwd = new EditorInfo();
        visiblePwd.inputType =
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        Assert.assertTrue(GboardSpacebarWebSearch.isPasswordEditor(visiblePwd));

        EditorInfo numPwd = new EditorInfo();
        numPwd.inputType = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        Assert.assertTrue(GboardSpacebarWebSearch.isPasswordEditor(numPwd));
    }

    @Test
    public void buildSearchUrlEncodesQuerySafely() {
        String url = GboardSpacebarWebSearch.buildSearchUrl("hello world & more");
        Assert.assertTrue(url.startsWith("https://www.google.com/search?q="));
        Assert.assertFalse(url.contains(" "));
        Assert.assertTrue(url.contains("%26"));
    }
}
