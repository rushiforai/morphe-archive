package app.schweizerle.extension.beeper;

import java.util.Arrays;

public final class PortraitPaletteTest {
    public static void main(String[] args) {
        int sand = 0xffe6ac66, sea = 0xff478aa4;
        int[] pixels = new int[64];
        assert PortraitPalette.extract(pixels) == null;
        Arrays.fill(pixels, 0xff777777);
        assert Arrays.equals(PortraitPalette.extract(pixels), new int[]{0xff777777,0xff777777});
        Arrays.fill(pixels,0,42,sand);
        Arrays.fill(pixels,42,63,sea);
        pixels[63] = 0xffff0000;
        assert Arrays.equals(PortraitPalette.extract(pixels), new int[]{sand,sea});
        pixels[0] = 0x0011ff00;
        assert Arrays.equals(PortraitPalette.extract(pixels), new int[]{sand,sea});
        System.out.println("Portrait colours, outliers, monochrome and transparent pixels OK");
    }
}
