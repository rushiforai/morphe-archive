package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.app.Application;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/** Nocturne in Compose: Twitch's palettes change by value, by their mode, and only while Nocturne is on. */
public class ComposePalettesTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private static long color(long argb) {
        return argb << 32;
    }

    /** Twitch's main palette as 32.2.0 makes it: final colour fields set once, 30 or more of them. */
    static class Main {
        final long body;
        final long base;
        final long alt;
        final long text;
        final long button;
        final long pressed;
        final long onButton;
        final long hover;
        final long live;
        final long unspecified;
        final long pad0, pad1, pad2, pad3, pad4, pad5, pad6, pad7, pad8, pad9, pad10, pad11, pad12, pad13, pad14, pad15, pad16, pad17, pad18, pad19, pad20;

        Main(long body, long base, long alt, long text, long button, long pressed, long onButton, long hover, long live) {
            this.body = color(body);
            this.base = color(base);
            this.alt = color(alt);
            this.text = color(text);
            this.button = color(button);
            this.pressed = color(pressed);
            this.onButton = color(onButton);
            this.hover = color(hover);
            this.live = color(live);
            this.unspecified = 16;
            long black = color(0xFF000000L);
            pad0 = pad1 = pad2 = pad3 = pad4 = pad5 = pad6 = pad7 = pad8 = pad9 = pad10 = black;
            pad11 = pad12 = pad13 = pad14 = pad15 = pad16 = pad17 = pad18 = pad19 = pad20 = black;
        }
    }

    /** A brand palette: a superclass of colours, a subclass naming its mode. */
    abstract static class Brand {
        final long accent;
        final long chip;

        Brand(long accent, long chip) {
            this.accent = color(accent);
            this.chip = color(chip);
        }
    }

    static final class DarkBrand extends Brand {
        static long shared = color(0xFF9147FFL);

        DarkBrand() {
            super(0xFF9147FFL, 0xFFFFFFFFL);
        }

        @Override
        public String toString() {
            return "Dark";
        }
    }

    static final class LightBrand extends Brand {
        LightBrand() {
            super(0xFF9147FFL, 0xFFFFFFFFL);
        }

        @Override
        public String toString() {
            return "Light";
        }
    }

    static final class OverlayBrand extends Brand {
        OverlayBrand() {
            super(0xFF9147FFL, 0xFFFFFFFFL);
        }

        @Override
        public String toString() {
            return "Overlay";
        }
    }

    private static Main dark() {
        return new Main(0xFF0E0E10L, 0xFF18181BL, 0xFF1F1F23L, 0xFFEFEFF1L, 0xFF9147FFL, 0xFF5C16C5L, 0xFFFFFFFFL, 0x7A53535FL, 0xFFEB0400L);
    }

    private static Main light() {
        return new Main(0xFFF7F7F8L, 0xFFFFFFFFL, 0xFFEFEFF1L, 0xFF0E0E10L, 0xFF9147FFL, 0xFF5C16C5L, 0xFFFFFFFFL, 0x59ADADB8L, 0xFFEB0400L);
    }

    private static long argb(long value) {
        return value >>> 32;
    }

    @Test
    public void aDarkPaletteTakesNocturnesNightValues() throws Exception {
        Main palette = dark();
        ComposePalettes.recolor(palette);
        assertEquals(Nocturne.BG & 0xFFFFFFFFL, argb(palette.body));
        assertEquals(Nocturne.BG & 0xFFFFFFFFL, argb(palette.base));
        assertEquals(Nocturne.S1 & 0xFFFFFFFFL, argb(palette.alt));
        assertEquals(Nocturne.TX1 & 0xFFFFFFFFL, argb(palette.text));
        assertEquals(Nocturne.ACC & 0xFFFFFFFFL, argb(palette.button));
        assertEquals(Nocturne.ACC_PRESSED & 0xFFFFFFFFL, argb(palette.pressed));
        assertEquals("the one white is the accent's text", Nocturne.ACC_TX & 0xFFFFFFFFL, argb(palette.onButton));
        assertEquals("a grey keeps its alpha and takes the ink", 0x7A000000L | (int) Nocturne.NIGHT_GREYS[6][1] & 0xFFFFFF, argb(palette.hover));
        assertEquals("status colours stay", 0xFFEB0400L, argb(palette.live));
        assertEquals("a colour of another space stays", 16, palette.unspecified);
    }

    @Test
    public void aLightPaletteTakesItsDayValues() throws Exception {
        Main palette = light();
        ComposePalettes.recolor(palette);
        assertEquals(Nocturne.DAY_BG & 0xFFFFFFFFL, argb(palette.body));
        assertEquals(Nocturne.DAY_S1 & 0xFFFFFFFFL, argb(palette.base));
        assertEquals(Nocturne.DAY_S2 & 0xFFFFFFFFL, argb(palette.alt));
        assertEquals(Nocturne.DAY_TX1 & 0xFFFFFFFFL, argb(palette.text));
        assertEquals(Nocturne.DAY_ACC & 0xFFFFFFFFL, argb(palette.button));
        assertEquals(Nocturne.DAY_ACC_PRESSED & 0xFFFFFFFFL, argb(palette.pressed));
        assertEquals("white turns the day surface, which the accent's text reads like", Nocturne.DAY_S1 & 0xFFFFFFFFL, argb(palette.onButton));
        assertEquals("light greys are Twitch's in light mode", 0x59ADADB8L, argb(palette.hover));
    }

    @Test
    public void namedPalettesFollowTheirNameAndTheOverlayStays() throws Exception {
        DarkBrand dark = new DarkBrand();
        LightBrand light = new LightBrand();
        OverlayBrand overlay = new OverlayBrand();
        ComposePalettes.recolor(dark, light, overlay, null);
        assertEquals(Nocturne.ACC & 0xFFFFFFFFL, argb(dark.accent));
        assertEquals("a small palette's white is not the accent's text", 0xFFFFFFFFL, argb(dark.chip));
        assertEquals("static fields are not colours", 0xFF9147FFL, argb(DarkBrand.shared));
        assertEquals(Nocturne.DAY_ACC & 0xFFFFFFFFL, argb(light.accent));
        assertEquals(0xFF9147FFL, argb(overlay.accent));
    }

    @Test
    public void aPaletteOfNeitherModeStays() throws Exception {
        Main overlay = new Main(0x47000000L, 0xD9000000L, 0xBF000000L, 0xFFFFFFFFL, 0xFFFFFFFFL, 0xFF5C16C5L, 0xFF000000L, 0x38FFFFFFL, 0xFFEB0400L);
        assertNull(ComposePalettes.dark(overlay, ComposePalettes.colours(Main.class)));
        ComposePalettes.recolor(overlay);
        assertEquals(0xFF5C16C5L, argb(overlay.pressed));
    }

    @Test
    public void twoWhitesLeaveTheMainPalettesWhiteAlone() throws Exception {
        Main palette = new Main(0xFF0E0E10L, 0xFF18181BL, 0xFFFFFFFFL, 0xFFEFEFF1L, 0xFF9147FFL, 0xFF5C16C5L, 0xFFFFFFFFL, 0x7A53535FL, 0xFFEB0400L);
        ComposePalettes.recolor(palette);
        assertEquals(0xFFFFFFFFL, argb(palette.onButton));
        assertEquals(0xFFFFFFFFL, argb(palette.alt));
    }

    @Test
    public void theStartTouchesNothingWhileNocturneIsOffAndReadsTheBridgesWhileOn() throws Exception {
        Application app = null;
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        ComposePalettes.start(app);
        // Unpatched, every bridge hands out nothing, so the start recolours nothing.
        Switches.set(Features.INTERFACE_NOCTURNE, true);
        ComposePalettes.start(app);
        assertNull(ComposePalettes.palette0());
    }
}
