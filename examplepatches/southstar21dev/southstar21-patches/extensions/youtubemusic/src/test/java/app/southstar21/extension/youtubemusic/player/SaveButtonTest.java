package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

/** The command that opens the Save to playlist list, byte for byte as a protobuf message stores it. */
public class SaveButtonTest {
    @Test
    public void command() {
        // Field 123046178, 5 bytes long, holding field 1, 3 bytes long: "abc".
        assertArrayEquals(new byte[]{(byte) 0x92, (byte) 0x92, (byte) 0xB1, (byte) 0xD5, 0x03, 5, 10, 3, 'a', 'b', 'c'},
                SaveButton.command("abc"));
    }
}
