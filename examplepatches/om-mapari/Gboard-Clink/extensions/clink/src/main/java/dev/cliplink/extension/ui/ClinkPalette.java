package dev.cliplink.extension.ui;

import android.content.Context;
import android.content.res.Configuration;

/** Colors shared by the settings screen and the QR scanner. */
public final class ClinkPalette {
    public enum StatusTone {
        NEUTRAL, INFO, WARNING
    }

    final boolean dark;
    final int background;
    final int surface;
    final int header;
    final int highlight;
    final int chip;
    final int iconBackground;
    final int iconColor;
    final int primaryTrack;
    final int primaryThumb;
    final int switchThumb;
    final int border;
    final int text;
    final int secondary;
    final int warning;
    final int ripple;
    public final int accent;

    private ClinkPalette(boolean dark) {
        this.dark = dark;
        background = dark ? 0xff0f1217 : 0xfff9f9ff;
        surface = dark ? 0xff1d2025 : 0xffedf1f9;
        header = dark ? 0xff171e26 : 0xfff0f4fc;
        highlight = dark ? 0xff435174 : 0xffdce8ff;
        chip = dark ? 0xff556285 : 0xffc5d7f4;
        iconBackground = dark ? 0xff0742a0 : 0xffd8e6ff;
        iconColor = dark ? 0xffd3e3fd : 0xff26599e;
        primaryTrack = dark ? 0xffb7c6ef : 0xff405c90;
        primaryThumb = dark ? 0xff304061 : 0xffe5edff;
        switchThumb = dark ? 0xff062d6e : 0xfff4f8ff;
        border = dark ? 0xff858d9d : 0xff737d8f;
        text = dark ? 0xffe6e9f2 : 0xff1a202b;
        secondary = dark ? 0xffbec7d9 : 0xff49566a;
        accent = dark ? 0xffa8c8fb : 0xff26599e;
        warning = dark ? 0xffffc795 : 0xff964212;
        ripple = dark ? 0x29adcaff : 0x2426599e;
    }

    public static ClinkPalette from(Context context) {
        int mode = context.getResources().getConfiguration().uiMode;
        return new ClinkPalette((mode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES);
    }

    int theme() {
        return dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar;
    }

    int statusColor(StatusTone tone) {
        switch (tone) {
            case INFO:
                return accent;
            case WARNING:
                return warning;
            default:
                return text;
        }
    }
}
