package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.content.res.Configuration;

import io.github.sabopura.violatv.core.Features;

/**
 * The settings screen's colours. The neutrals are measured from Twitch 32.2.0's own settings screen
 * (dark: background #0e0e10, text #efeff1, dividers #2f2f35, secondary text #adadb8, fields #34343b,
 * switch #bb91fa on #443758, drop-down boxes #34343b), so the screen reads as part of Twitch. ViolaTV's own colour appears in
 * the masthead and on changed rows only; each group's icon carries a muted hue (design "G+F").
 */
final class Palette {
    final boolean dark;
    final int background, text, secondary, faint, line, field, choiceBox, accent, switchOn, switchTrack, switchOff, switchOffKnob;
    final int mastTop, mastBottom, mastEdge, mastText, alertTop, alertBottom, alertEdge, alertText, alertAction;
    final int stage, stageEdge, header, snackBackground, snackText, snackAction;
    /** The dot of each feature health state, in Health's order: red (an error), yellow (left out), green (working), grey (off). */
    final int[] health;

    private Palette(boolean dark) {
        this.dark = dark;
        health = dark ? new int[] {0xffff6b6b, 0xfff2c46d, 0xff5fd38d, 0xff7c7c87} : new int[] {0xffd42a2a, 0xffb27600, 0xff1f8a47, 0xff8a8a94};
        background = dark ? 0xff0e0e10 : 0xfff7f7f8;
        text = dark ? 0xffefeff1 : 0xff0e0e10;
        secondary = dark ? 0xffadadb8 : 0xff53535f;
        faint = dark ? 0xff7c7c87 : 0xff6e6e78;
        line = dark ? 0xff26262c : 0xffdedee3;
        field = dark ? 0xff2b2b31 : 0xffe6e6ea;
        choiceBox = dark ? 0xff34343b : 0xffe6e6ea;
        accent = dark ? 0xffc3a6ff : 0xff6c2bd9;
        switchOn = dark ? 0xffbb91fa : 0xff772ce8;
        switchTrack = dark ? 0xff443758 : 0xffd9c8ff;
        switchOff = dark ? 0xff53535f : 0xffb3b3bd;
        switchOffKnob = dark ? 0xffc8c8cf : 0xffffffff;
        mastTop = dark ? 0xff211a31 : 0xffefe8fb;
        mastBottom = dark ? 0xff151319 : 0xfff7f5fb;
        mastEdge = dark ? 0xff2e2640 : 0xffe0d5f5;
        mastText = dark ? 0xffcfc6e6 : 0xff4b3f66;
        alertTop = dark ? 0xff2c2111 : 0xfffbf0dc;
        alertBottom = dark ? 0xff16130f : 0xfffdf8ef;
        alertEdge = dark ? 0xff4a3816 : 0xfff0dcb0;
        alertText = dark ? 0xfff0d9ad : 0xff6b4d12;
        alertAction = dark ? 0xfff2c46d : 0xff9a6400;
        stage = dark ? 0xff18181b : 0xffffffff;
        stageEdge = dark ? 0xff2a2a30 : 0xffdedee3;
        header = dark ? 0xffb9a8dc : 0xff6c4bb0;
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
