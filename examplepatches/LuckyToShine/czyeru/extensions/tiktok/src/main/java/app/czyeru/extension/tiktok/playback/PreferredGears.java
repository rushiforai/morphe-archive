/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.playback;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.tiktok.blockauthor.Reflect;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The one rule Prefer H.264 video and Play SDR instead of HDR narrow a gear list by.
 *
 * <p>A preference never trades a gear the player can open for one it can't. When every preferred
 * gear has a missing, empty or unreadable play address and another gear has a usable one, the
 * list goes back whole, so Playback quality and the player still choose among the gears that
 * play. Whether an address is usable is {@link QualitySelector#hasUsableAddress}, the test the
 * quality picker already applies, which says nothing about the codec. A list where no gear has a
 * usable address tells nothing about which plays, so there the preference stands as it always
 * did. Every outcome is a list the next pass leaves alone, so the setter hooks agree in any order.
 */
final class PreferredGears {
    /** Preferences already described as kept whole, so a feed of such lists costs one line each. */
    private static final Set<String> DESCRIBED = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private PreferredGears() {}

    /** {@code preferred} when it narrows {@code original} and a gear in it can play, else {@code original}. */
    static List<?> narrow(List<?> original, List<?> preferred, String preference) {
        if (preferred.isEmpty() || preferred.size() == original.size()) return original;
        if (anyUsable(preferred) || !anyUsable(original)) return preferred;
        if (DESCRIBED.add(preference)) {
            int skipped = preferred.size();
            Logger.printInfo(() -> preference + " kept all " + original.size() + " gears: none of its "
                    + skipped + " preferred gear(s) had a playable address");
        }
        return original;
    }

    private static boolean anyUsable(List<?> gears) {
        for (Object gear : gears) {
            if (hasUsableAddress(gear)) return true;
        }
        return false;
    }

    /**
     * Whether a gear's play address lists a web URL. shortcut: Hushfeed also checks each URL
     * against its download transport's allowed hosts; a plain http(s) prefix is enough to tell a
     * gear with an address from an empty one, upgrade if gears with odd URLs show up.
     */
    private static boolean hasUsableAddress(Object gear) {
        Object urls = Reflect.property(Reflect.property(gear, "getPlayAddr", "playAddr"), "getUrlList", "urlList");
        if (!(urls instanceof List<?>)) return false;
        for (Object url : (List<?>) urls) {
            if (url instanceof String && ((String) url).startsWith("http")) return true;
        }
        return false;
    }

    static void resetForTests() {
        DESCRIBED.clear();
    }
}
