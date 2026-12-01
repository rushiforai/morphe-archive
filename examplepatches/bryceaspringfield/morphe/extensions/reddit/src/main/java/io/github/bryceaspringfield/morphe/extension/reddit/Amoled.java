package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.AMOLED;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

@SuppressWarnings("unused")
public final class Amoled {

    private Amoled() {
    }

    public static long background(long value) {
        return darken(value);
    }

    public static long surface(long value) {
        return darken(value);
    }

    private static long darken(long value) {
        if (!getBoolean(AMOLED)) return value;
        if ((value & 0x3FL) != 0) return value;
        int red = (int) (value >>> 48 & 0xFFL);
        int green = (int) (value >>> 40 & 0xFFL);
        int blue = (int) (value >>> 32 & 0xFFL);
        return (red + green + blue) / 3 < 128 ? value & 0xFF00000000000000L : value;
    }
}
