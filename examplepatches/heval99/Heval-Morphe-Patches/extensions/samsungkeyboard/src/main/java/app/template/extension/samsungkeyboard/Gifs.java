// Based on bearinmindcat/morphe-patches (GPL-3.0) @ 5f79152, extensions/samsungkeyboard/src/main/java/org/ungoogled/samsungkeyboard/Gifs.java.
// Modified for Heval's Morphe Patches on 2026-11-13: package renamed to app.template.extension.samsungkeyboard.
// 2026-11-14: each answer follows its Patch settings switch.

package app.template.extension.samsungkeyboard;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Show GIFs in every region. The answer below is the patched one only while its Patch settings switch is on; otherwise it
 * hands back what the keyboard computed.
 */
public final class Gifs {
    static final String GIFS_EVERY_REGION = "samsungkeyboard.gifs_every_region";

    private Gifs() {
    }

    /** The phone's CSC answer for the GIF board ("enable" or "disable"): "enable" while the switch is on. */
    public static String gifRegion(String answer) {
        return on(GIFS_EVERY_REGION) ? "enable" : answer;
    }

    private static boolean on(String id) {
        try {
            return HevalSettings.isEnabled(id);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
