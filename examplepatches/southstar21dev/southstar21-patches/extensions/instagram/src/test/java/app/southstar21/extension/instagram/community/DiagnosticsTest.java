package app.southstar21.extension.instagram.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;

/**
 * What another patch set's stored settings may put in a public issue: plain settings in words,
 * never who someone is, never bookkeeping, never anything typed.
 */
public class DiagnosticsTest {
    private static String word(String key, Object value) {
        return Diagnostics.word(key, value);
    }

    @Test
    public void plainSettingsInWords() {
        assertEquals("On", word("hushgram_glass_tab_bar", true));
        assertEquals("Off", word("hide_stories", false));
        assertEquals("62", word("hushgram_blur_radius", 62));
        assertEquals("12", word("piko_font_size", 12L));
        assertEquals("1.5", word("hushgram_speed", 1.5f));
        assertEquals("80", word("hushgram_opacity", "80"));
        assertEquals("On Reels", word("hushgram_glass_tab_bar_reels_hide", "ON_REELS"));
        assertEquals("Liquid glass", word("bar_style", "liquid_glass"));
        assertEquals("AMOLED", word("theme", "AMOLED"));
        assertEquals("#FF00AA", word("hushgram_tint", "#FF00AA"));
        assertEquals("home,reels", word("hushgram_tabs_order", "home,reels"));
        assertEquals("DMs, Reels", word("hidden_tabs", new HashSet<>(Arrays.asList("reels", "dms"))));
        assertEquals("None", word("hidden_tabs", new HashSet<>()));
    }

    @Test
    public void neverWhoSomeoneIs() {
        assertNull(word("hushgram_account_switcher", "main"));
        assertNull(word("last_user", "southstar"));
        assertNull(word("user_fbid", 12345));
        assertNull(word("hushgram_email", "someone"));
        assertNull(word("display_name", "someone"));
        assertNull(word("session_cookie", "abc"));
        assertNull(word("hushgram_login", true));
    }

    @Test
    public void neverBookkeeping() {
        assertNull(word("migration_done", true));
        assertNull(word("hushgram_last_seen_version", 24));
        assertNull(word("install_id", "abcdef"));
        assertNull(word("changelog_dismissed", true));
        assertNull(word("hushgram_backup_time", 5));
    }

    @Test
    public void neverAnIdOrATime() {
        assertNull(word("hushgram_since", 1_700_000_000));
        assertNull(word("hushgram_since", 1_733_000_000_000L));
        assertNull(word("hushgram_since", "1733000000000"));
        assertNull(word("hushgram_ratio", Float.NaN));
        assertNull(word("hushgram_ratio", Float.POSITIVE_INFINITY));
    }

    @Test
    public void neverAnythingTyped() {
        assertNull(word("hushgram_reply", "see you at 8"));
        assertNull(word("hushgram_reply", "me@example.com"));
        assertNull(word("hushgram_reply", "example.com/me"));
        // One word typed into a text setting looks like a choice: the key, or its mixed case, gives it away.
        assertNull(word("hushgram_custom_text", "hello"));
        assertNull(word("hushgram_status_message", "brb"));
        assertNull(word("hushgram_hidden_tags", "cats"));
        assertNull(word("hushgram_filter_keywords", new HashSet<>(Arrays.asList("spoiler", "news"))));
        assertNull(word("hushgram_greeting", "Southstar21"));
        assertNull(word("hushgram_greeting", "Hi+there"));
        assertNull(word("hushgram_greeting", "50%off"));
        assertNull(word("hushgram_tabs", new HashSet<>(Arrays.asList("reels", "my nickname"))));
        assertNull(word("hushgram_mode", "   "));
        assertNull(word("hushgram_mode", "A_VERY_LONG_CHOICE_NAME_THAT_NOBODY_WOULD_MAKE"));
    }

    @Test
    public void notAStoredKind() {
        assertNull(word("hushgram_blob", new byte[]{1, 2}));
        assertNull(word("hushgram_blob", null));
    }

    @Test
    public void stoppedMessagesKeepOnlyJavasOwnWords() {
        assertEquals("Attempt to invoke virtual method 'int android.view.View.getWidth()' on a null object reference",
                Diagnostics.safeMessage("Attempt to invoke virtual method 'int android.view.View.getWidth()' on a "
                        + "null object reference"));
        assertEquals("Index 5 out of bounds for length 3", Diagnostics.safeMessage("Index 5 out of bounds for length 3"));
        // Quoted text could be anything on the screen.
        assertEquals("For input string: \"...\"", Diagnostics.safeMessage("For input string: \"my secret caption\""));
        assertEquals("Unknown tab '...'", Diagnostics.safeMessage("Unknown tab 'holiday pics'"));
        // Links, handles, paths and long numbers.
        assertEquals("Bad ... at ...", Diagnostics.safeMessage("Bad https://example.com/x at @someone"));
        assertEquals("Can't open ...", Diagnostics.safeMessage("Can't open /data/user/0/com.instagram.android/x"));
        assertEquals("No user #", Diagnostics.safeMessage("No user 17841400000000000"));
        // Only the first line, and nothing written in another script or with emoji.
        assertEquals("first", Diagnostics.safeMessage("first\nsecond with text"));
        assertNull(Diagnostics.safeMessage("Не найдено"));
        assertNull(Diagnostics.safeMessage("caption \uD83D\uDE00"));
        assertNull(Diagnostics.safeMessage("   "));
        assertNull(Diagnostics.safeMessage(null));
        String longer = Diagnostics.safeMessage("word ".repeat(60));
        assertTrue(longer.length() <= Diagnostics.MAX_SAFE_MESSAGE);
        assertTrue(longer.endsWith("..."));
    }

    @Test
    public void stoppedFramesAreWhereItWasThrownThenOurs() {
        java.util.List<String> frames = java.util.Arrays.asList("android.graphics.Canvas.drawRect(Canvas.java:1)",
                "android.view.View.draw(View.java:2)", "...", "app.southstar21.extension.instagram.look.PostGlow.draw(PostGlow.java:3)",
                "...", "app.southstar21.extension.instagram.look.PostGlow.onDraw(PostGlow.java:4)");
        assertEquals(java.util.Arrays.asList("android.graphics.Canvas.drawRect(Canvas.java:1)",
                "app.southstar21.extension.instagram.look.PostGlow.draw(PostGlow.java:3)",
                "app.southstar21.extension.instagram.look.PostGlow.onDraw(PostGlow.java:4)"), Diagnostics.topFrames(frames));
    }
}
