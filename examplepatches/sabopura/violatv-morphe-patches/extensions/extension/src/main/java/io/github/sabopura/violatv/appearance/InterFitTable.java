package io.github.sabopura.violatv.appearance;

/**
 * Written by gates/inter_fit.py from Twitch 32.3.0, 32.2.0, not by hand (gate F1 fails while it differs from what
 * the tool writes for the versions the patches declare).
 */
final class InterFitTable {
    private InterFitTable() {
    }

    /** Twitch's views that cut one of Twitch's own texts in Inter: each one's id, and what fixes its width (NocturneFit.room). */
    static final String[] VIEWS = {
        "follow_text", "maxWidth",
        "pc_cta_button_as_text", "width",
        "sort_and_filter_badge", "width",
        "stream_uptime_label", "ems",
        "subscribe_text", "maxWidth",
    };

    /** The first and last code point of each script whose letters join or that Android won't space apart. */
    static final int[] UNSPACED = {
        0x0600, 0x06FF, 0x0700, 0x074F, 0x0750, 0x077F, 0x0780, 0x07BF,
        0x07C0, 0x07FF, 0x0840, 0x085F, 0x0860, 0x086F, 0x0870, 0x08FF,
        0x0900, 0x097F, 0x0980, 0x09FF, 0x0A00, 0x0A7F, 0x1680, 0x169F,
        0x1800, 0x18AF, 0xA800, 0xA82F, 0xA840, 0xA87F, 0xA8E0, 0xA8FF,
        0xFB50, 0xFDFF, 0xFE70, 0xFEFF, 0x10B80, 0x10BAF, 0x10D00, 0x10D3F,
        0x10EC0, 0x10EFF, 0x11180, 0x111DF, 0x11480, 0x114DF, 0x11600, 0x1165F,
        0x11660, 0x1167F, 0x11B00, 0x11B5F, 0x1E900, 0x1E95F, 0x1EE00, 0x1EEFF,
    };
}
