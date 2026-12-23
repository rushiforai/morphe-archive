/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.util.SparseArray;
import android.util.SparseIntArray;

/** Stands in for a phone with a purple wallpaper and for Telegram's own color list. */
public final class DynamicColorsForTests {
    private DynamicColorsForTests() {}

    /** Material's own purple, the palette a phone falls back to, from lightest to darkest. */
    static final int[] PURPLE = {0xFFFFFFFF, 0xFFFFFBFE, 0xFFF6EDFF, 0xFFEADDFF, 0xFFD0BCFF, 0xFFB69DF8, 0xFF9A82DB,
            0xFF7F67BE, 0xFF6750A4, 0xFF4F378B, 0xFF381E72, 0xFF21005D, 0xFF000000};
    static final int[] PURPLE_GRAY = {0xFFFFFFFF, 0xFFFFFBFE, 0xFFF4EFF4, 0xFFE6E1E5, 0xFFC9C5CA, 0xFFAEAAAE, 0xFF939094,
            0xFF787579, 0xFF605D62, 0xFF484649, 0xFF313033, 0xFF1C1B1F, 0xFF000000};
    static final int[] GREEN = {0xFFFFFFFF, 0xFFF6FFF2, 0xFFEAFFE4, 0xFFB8F5B0, 0xFF9DD896, 0xFF82BC7D, 0xFF68A064,
            0xFF4F864D, 0xFF376C37, 0xFF1F5122, 0xFF00390E, 0xFF002106, 0xFF000000};

    /** Telegram's ids for the keys the tests look at, then enough others to make a believable list. */
    static final int BUTTON = 1, WINDOW = 2, TEXT = 3, RED = 4, OWN_BUBBLE = 5, BUBBLE = 6, AVATAR = 7, LEFT_OUT = 8;
    private static final String[] KEYS = {null, PaletteColors.ACCENT, "windowBackgroundWhite", "windowBackgroundWhiteGrayText",
            "text_RedBold", "chat_outBubble", "chat_inBubble", "avatar_backgroundBlue", "switchTrackChecked"};
    /** What Telegram answers for the key a theme leaves out. */
    static final int LEFT_OUT_COLOR = 0xFF52ADE9;

    static class Phone extends DynamicColors.Source {
        int[] accent = PURPLE;
        int refreshed;
        @Override boolean supported() { return true; }
        @Override int[][] palette(Context context) { return new int[][]{accent.clone(), PURPLE_GRAY.clone()}; }
        @Override SparseArray<?> names() {
            SparseArray<String> names = new SparseArray<>();
            for (int id = 1; id < 400; id++) names.put(id, id < KEYS.length ? KEYS[id] : "filler_" + id);
            return names;
        }
        @Override int telegram(SparseIntArray set, int key) { return set.get(key, key == LEFT_OUT ? LEFT_OUT_COLOR : 0); }
        @Override void workOutAgain() { refreshed++; }
    }

    static Phone usePhone() {
        Phone phone = new Phone();
        DynamicColors.forget();
        DynamicColors.source = phone;
        return phone;
    }

    static void forget() {
        DynamicColors.forget();
        DynamicColors.source = new DynamicColors.Source();
    }

    /** A few of Day's own colors, without the switch track, which Day leaves out. */
    static SparseIntArray day() {
        SparseIntArray colors = new SparseIntArray();
        colors.put(BUTTON, 0xFF229AF0);
        colors.put(WINDOW, 0xFFFFFFFF);
        colors.put(TEXT, 0xFF8A8D92);
        colors.put(RED, 0xFFE05356);
        colors.put(OWN_BUBBLE, 0xFFE0F2FF);
        colors.put(BUBBLE, 0xFFFFFFFF);
        colors.put(AVATAR, 0xFF5BB3EE);
        return colors;
    }

    /** Whether a finished set comes out in the phone's colors. */
    public static boolean recolors() {
        usePhone();
        try {
            SparseIntArray set = day();
            DynamicColors.recolor(set, "day.attheme");
            return set.get(BUTTON) != day().get(BUTTON) && DynamicColors.color(set, LEFT_OUT) != 0
                    && DynamicColors.wallpaper(0xFF6BA587) != 0xFF6BA587;
        } finally {
            forget();
        }
    }
}
