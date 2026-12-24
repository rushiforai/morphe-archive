package app.template.extension.zalo.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AvatarsTest {
    @Test
    public void initials() {
        assertEquals("NL", Avatars.initials("Nguyễn Văn Lợi"));
        assertEquals("L", Avatars.initials("lợi"));
        assertEquals("Đ", Avatars.initials("  đặng "));
        assertEquals("AB", Avatars.initials("An Bình"));
        assertEquals("", Avatars.initials("   "));
        assertEquals("", Avatars.initials(null));
        assertEquals("\uD83D\uDE00F", Avatars.initials("\uD83D\uDE00 Fun"));
        assertEquals("\uD83D\uDE00", Avatars.initials("\uD83D\uDE00"));
    }

    @Test
    public void sampleSizes() {
        assertEquals(1, Avatars.sampleSize(100, 100, 144));
        assertEquals(1, Avatars.sampleSize(200, 200, 144));
        assertEquals(2, Avatars.sampleSize(300, 300, 144));
        assertEquals(4, Avatars.sampleSize(1024, 1024, 144));
        assertEquals(1, Avatars.sampleSize(0, 0, 144));
        assertEquals(2, Avatars.sampleSize(1000, 300, 144));
    }
}
