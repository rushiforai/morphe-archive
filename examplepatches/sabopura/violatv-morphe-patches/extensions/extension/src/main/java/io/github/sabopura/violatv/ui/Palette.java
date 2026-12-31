package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.content.res.Configuration;

import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.core.Features;

/** Settings share the player surfaces. Each category keeps its original glyph and hue. */
final class Palette {
    final boolean dark;
    final int background, text, secondary, faint, line, field, choiceBox, accent, switchOn, switchTrack, switchOff, switchOffKnob;
    final int selected, alertTop, alertEdge, alertText, alertAction;
    final int stage, stageEdge, header, snackBackground, snackText, snackAction;
    /** The dot of each feature health state, in Health's order: red (an error), yellow (left out), green (working), grey (off). */
    final int[] health;

    private Palette(boolean dark) {
        this.dark = dark;
        health = dark ? new int[] {0xffff6b6b, 0xfff2c46d, 0xff5fd38d, 0xff7c7c87} : new int[] {0xffd42a2a, 0xffb27600, 0xff1f8a47, 0xff8a8a94};
        background = dark ? Nocturne.BG : Nocturne.DAY_BG;
        text = dark ? Nocturne.TX1 : Nocturne.DAY_TX1;
        secondary = dark ? Nocturne.TX2 : Nocturne.DAY_TX2;
        faint = dark ? Nocturne.TX3 : Nocturne.DAY_TX3;
        line = dark ? Nocturne.LINE : Nocturne.DAY_LINE;
        field = dark ? Nocturne.S1 : Nocturne.DAY_S2;
        choiceBox = field;
        accent = dark ? Nocturne.ACC : Nocturne.DAY_ACC;
        switchOn = accent;
        switchTrack = dark ? Nocturne.TAB_EDGE : Nocturne.DAY_TAB_EDGE;
        switchOff = dark ? 0xff45444f : 0xffb9b8c2;
        switchOffKnob = dark ? 0xffc7c6cd : 0xffffffff;
        selected = dark ? Nocturne.TAB : Nocturne.DAY_TAB;
        alertTop = dark ? 0xff2c2111 : 0xfffbf0dc;
        alertEdge = dark ? 0xff4a3816 : 0xfff0dcb0;
        alertText = dark ? 0xfff0d9ad : 0xff6b4d12;
        alertAction = dark ? 0xfff2c46d : 0xff9a6400;
        stage = dark ? Nocturne.S1 : Nocturne.DAY_S1;
        stageEdge = dark ? 0xff39383f : 0xffc7c7cc;
        header = accent;
        snackBackground = dark ? 0xffefeff1 : 0xff1f1f23;
        snackText = dark ? 0xff0e0e10 : 0xffefeff1;
        snackAction = dark ? 0xff772ce8 : 0xffbb91fa;
    }

    static Palette of(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return new Palette(night != Configuration.UI_MODE_NIGHT_NO);
    }

    /** The icon colour of a group's hue: light on dark backgrounds, deep on light ones. */
    int hueInk(int hue) {
        int[] onDark = {0xffff98a8, 0xffa3bbff, 0xffffb98a, 0xffc9a9ff, 0xffff9fd6, 0xff79dcc8, 0xfff2d27a, 0xff8fdca5, 0xff8fd8ee, 0xffcfcfd6};
        int[] onLight = {0xffc42a45, 0xff2f55c4, 0xffb5530f, 0xff6c2bd9, 0xffb0287c, 0xff127a68, 0xff8a6400, 0xff1d7a3a, 0xff137a96, 0xff53535f};
        return (dark ? onDark : onLight)[hue];
    }

    /** The tile behind a group's icon: its hue at low opacity. */
    int hueTile(int hue) {
        int[] base = {0xe5455f, 0x4a74e8, 0xf07a2c, 0x9f64ff, 0xd94fa8, 0x1fa890, 0xd4a017, 0x2e9e4f, 0x2aa6c9, 0xffffff};
        int alpha = hue == Features.HUE_GREY ? (dark ? 0x14 : 0x12) : (dark ? 0x24 : 0x1f);
        int rgb = hue == Features.HUE_GREY && !dark ? 0x0e0e10 : base[hue];
        return (alpha << 24) | rgb;
    }
}
