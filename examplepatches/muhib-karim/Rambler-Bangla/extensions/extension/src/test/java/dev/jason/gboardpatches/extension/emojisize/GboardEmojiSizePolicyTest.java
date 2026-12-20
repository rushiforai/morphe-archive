package dev.jason.gboardpatches.extension.emojisize;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardEmojiSizePolicyTest {
    @Test public void forcesOnlyExactFalseBooleanWhenEnabled() {
        assertEquals(Boolean.TRUE, GboardEmojiSizePolicy.maybeForce("emoji_scale_supported", Boolean.FALSE, true));
        assertSame(Boolean.FALSE, GboardEmojiSizePolicy.maybeForce("emoji_scale_supported", Boolean.FALSE, false));
        assertSame(Boolean.TRUE, GboardEmojiSizePolicy.maybeForce("emoji_scale_supported", Boolean.TRUE, true));
        assertSame(Boolean.FALSE, GboardEmojiSizePolicy.maybeForce("unrelated", Boolean.FALSE, true));
    }
}
