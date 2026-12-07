package io.github.sabopura.violatv.appearance;

import android.app.Application;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Feature interface.nocturne_compose: Nocturne for the parts Twitch draws with Compose (the Follow button, sheets,
 * newer screens). Their colours come not from resources but from Twitch's palettes, objects of colour fields made
 * once from numbers in the code and handed out by Twitch's Compose theme. While Nocturne is on when the app starts,
 * each palette for light or dark mode has its colours changed in place, by value: a Twitch colour that has a
 * Nocturne counterpart (the ones the resources give: surfaces, three texts, the accent, the greys) takes it, every
 * other colour (status, categories, over the video) stays. Nocturne off, nothing is touched.
 */
public final class ComposePalettes {
    /** A Compose colour in sRGB: its ARGB in the high 32 bits, nothing in the low ones (which name another space). */
    private static final long LOW = 0xFFFFFFFFL;

    /** Twitch's dark mode colours and Nocturne's night values (RGB; a colour keeps its own alpha). */
    static final Map<Integer, Integer> NIGHT = new HashMap<>();
    /** Twitch's light mode colours and Nocturne's day values. */
    static final Map<Integer, Integer> DAY = new HashMap<>();

    static {
        // Twitch's hinted greys as the night greys Nocturne gives them in resources.
        int[] greys = {0x0E0E10, 0x18181B, 0x1F1F23, 0x26262C, 0x323239, 0x3B3B44, 0x53535F, 0x848494, 0xADADB8, 0xC8C8D0,
            0xD3D3D9, 0xDEDEE3, 0xE6E6EA, 0xEFEFF1, 0xF7F7F8};
        for (int i = 0; i < greys.length; i++) NIGHT.put(greys[i], (int) Nocturne.NIGHT_GREYS[i][1] & 0xFFFFFF);
        // Then the roles, as the resources give them: the body and base backgrounds, the alt surfaces, three texts.
        night(0x0E0E10, Nocturne.BG);
        night(0x18181B, Nocturne.BG);
        night(0x1F1F23, Nocturne.S1);
        night(0x26262C, Nocturne.S2);
        night(0xEFEFF1, Nocturne.TX1);
        night(0xDEDEE3, Nocturne.TX2);
        night(0xADADB8, Nocturne.TX3);
        // Twitch's purples: the button's, the brand text's and the link's turn the accent, the pressed one its pressed.
        night(0x9147FF, Nocturne.ACC);
        night(0xA970FF, Nocturne.ACC);
        night(0xBF94FF, Nocturne.ACC);
        night(0x5C16C5, Nocturne.ACC_PRESSED);
        night(0x451093, Nocturne.TRACK);

        day(0xF7F7F8, Nocturne.DAY_BG);
        day(0xFFFFFF, Nocturne.DAY_S1);
        day(0xEFEFF1, Nocturne.DAY_S2);
        day(0xE6E6EA, Nocturne.DAY_S2);
        day(0x0E0E10, Nocturne.DAY_TX1);
        day(0x1F1F23, Nocturne.DAY_TX2);
        day(0x3B3B44, Nocturne.DAY_TX3);
        day(0x9147FF, Nocturne.DAY_ACC);
        day(0x772CE8, Nocturne.DAY_ACC);
        day(0x5C16C5, Nocturne.DAY_ACC_PRESSED);
        day(0xE3D1FF, Nocturne.DAY_TRACK);
    }

    private static void night(int twitch, int nocturne) {
        NIGHT.put(twitch, nocturne & 0xFFFFFF);
    }

    private static void day(int twitch, int nocturne) {
        DAY.put(twitch, nocturne & 0xFFFFFF);
    }

    /** Twitch's main palette has this many colours or more; the brand and extended ones fewer. */
    static final int MAIN = 30;

    private ComposePalettes() {
    }

    /** From the app's start (see AppStart): while Nocturne is on, recolours each palette the theme hands out. */
    public static void start(Application app) throws IllegalAccessException {
        if (!Nocturne.on()) return;
        recolor(palette0(), palette1(), palette2(), palette3(), palette4(), palette5(), palette6(), palette7(), palette8());
    }

    /** Recolours each of [palettes] (null where the theme hands out fewer) in place. */
    static void recolor(Object... palettes) throws IllegalAccessException {
        for (Object palette : palettes) {
            if (palette == null) continue;
            List<Field> colours = colours(palette.getClass());
            Boolean dark = dark(palette, colours);
            if (dark == null) continue;
            Map<Integer, Integer> map = dark ? NIGHT : DAY;
            // The main palette's one opaque white at night is the text on the accent: it takes the accent's text.
            Field onAccent = dark && colours.size() >= MAIN ? onlyWhite(palette, colours) : null;
            for (Field field : colours) {
                long value = field.getLong(palette);
                if ((value & LOW) != 0) continue;
                int argb = (int) (value >>> 32);
                Integer rgb = field == onAccent ? (Integer) (Nocturne.ACC_TX & 0xFFFFFF) : map.get(argb & 0xFFFFFF);
                if (rgb == null) continue;
                field.setLong(palette, (long) (argb & 0xFF000000 | rgb) << 32);
            }
        }
    }

    /**
     * Whether [palette] is a dark one (true), a light one (false) or one for over the video (null, left alone). The
     * brand and extended palettes name themselves; the main one is dark when it holds Twitch's dark base grey,
     * light when it holds its light body grey.
     */
    static Boolean dark(Object palette, List<Field> colours) throws IllegalAccessException {
        String name = palette.toString();
        if ("Dark".equals(name)) return true;
        if ("Light".equals(name)) return false;
        if (!name.contains("@")) return null;
        boolean darkBase = false;
        boolean lightBody = false;
        for (Field field : colours) {
            long value = field.getLong(palette);
            darkBase |= value == 0xFF18181BL << 32;
            lightBody |= value == 0xFFF7F7F8L << 32;
        }
        return darkBase ? Boolean.TRUE : lightBody ? Boolean.FALSE : null;
    }

    /** The one colour of [palette] that is opaque white, or null when there is none or more than one. */
    private static Field onlyWhite(Object palette, List<Field> colours) throws IllegalAccessException {
        Field white = null;
        for (Field field : colours) {
            if (field.getLong(palette) != 0xFFFFFFFFL << 32) continue;
            if (white != null) return null;
            white = field;
        }
        return white;
    }

    /** The colour fields of [type] and its superclasses: every instance field of type long. */
    static List<Field> colours(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.getType() != long.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    /** Bridges: the patch fills each with a read of one palette the theme hands out, in the order it reads them. */
    static Object palette0() {
        return null;
    }

    static Object palette1() {
        return null;
    }

    static Object palette2() {
        return null;
    }

    static Object palette3() {
        return null;
    }

    static Object palette4() {
        return null;
    }

    static Object palette5() {
        return null;
    }

    static Object palette6() {
        return null;
    }

    static Object palette7() {
        return null;
    }

    static Object palette8() {
        return null;
    }
}
