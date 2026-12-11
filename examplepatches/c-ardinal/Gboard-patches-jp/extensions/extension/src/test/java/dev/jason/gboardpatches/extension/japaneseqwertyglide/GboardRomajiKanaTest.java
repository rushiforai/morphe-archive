package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.Assert;
import org.junit.Test;

public final class GboardRomajiKanaTest {
    @Test
    public void convertsBasicPalatalAndLongVowelRomaji() {
        Assert.assertEquals("きょう", GboardRomajiKana.toHiragana("kyou"));
        Assert.assertEquals("あした", GboardRomajiKana.toHiragana("asita"));
        Assert.assertEquals("しゃしん", GboardRomajiKana.toHiragana("shasinn"));
        Assert.assertEquals("らーめん", GboardRomajiKana.toHiragana("ra-men"));
        Assert.assertEquals("ちぇっく", GboardRomajiKana.toHiragana("chekku"));
    }

    @Test
    public void handlesSyllabicNAndLeftovers() {
        Assert.assertEquals("ぽけもん", GboardRomajiKana.toHiragana("pokemon"));
        Assert.assertEquals("かんじ", GboardRomajiKana.toHiragana("kanji"));
        Assert.assertEquals("こんや", GboardRomajiKana.toHiragana("kon'ya"));
        Assert.assertEquals("ぽlけもん", GboardRomajiKana.toHiragana("polkemon"));
    }
}
