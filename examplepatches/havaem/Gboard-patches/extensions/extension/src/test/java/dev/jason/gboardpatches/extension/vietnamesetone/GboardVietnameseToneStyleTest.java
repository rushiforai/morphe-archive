package dev.jason.gboardpatches.extension.vietnamesetone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public final class GboardVietnameseToneStyleTest {
    private static String old(String text) {
        return GboardVietnameseToneStyle.apply(text, GboardVietnameseToneStyle.OLD).toString();
    }

    private static String modern(String text) {
        return GboardVietnameseToneStyle.apply(text, GboardVietnameseToneStyle.NEW).toString();
    }

    @Test
    public void movesTheToneInOpenOaOeUy() {
        assertEquals("hòa thủy khỏe Hóa THỦY", old("hoà thuỷ khoẻ Hoá THUỶ"));
        assertEquals("hoà thuỷ khoẻ Hoá THUỶ", modern("hòa thủy khỏe Hóa THỦY"));
        assertEquals("tòa, hòa.", old("toà, hoà."));
    }

    @Test
    public void leavesOtherWordsAlone() {
        // A final consonant, "qu", other marks or no tone: both styles agree already.
        for (String word : new String[] {"hoàn", "thuyền", "quý", "quả", "huỳnh", "khuya",
                "hoa", "mùa", "người", "toán", "hello", "café", "Noël", ""}) {
            assertEquals(word, old(word));
            assertEquals(word, modern(word));
        }
    }

    @Test
    public void offAndUnchangedTextReturnTheSameObject() {
        String text = "hòa";
        assertSame(text, GboardVietnameseToneStyle.apply(text, GboardVietnameseToneStyle.OFF));
        assertSame(text, GboardVietnameseToneStyle.apply(text, GboardVietnameseToneStyle.OLD));
    }
}
