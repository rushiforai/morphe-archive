/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.Locale;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Open links without asking (#154). Telegram asks "Open this link?" before it opens a link whose
 * address a message hides behind other text, a bot's link button, or an address that mixes
 * alphabets. With the switch on, a plain web address opens on the first tap, the way Telegram
 * opens a link it doesn't ask about, so Open links externally still decides where it goes.
 *
 * <p>The question stays for an address that could pass for another site: one whose host mixes
 * alphabets or is written in punycode, the way lookalike sites hide, one that names a user before
 * its host, and anything that isn't an http or https link.
 */
public final class LinkConfirm {
    private LinkConfirm() {}

    private static final String FAMILY = FamilyNames.OPEN_EXTERNAL_LINKS;

    /**
     * Injected at the start of Telegram's Open this link? question, with the link, the two flags
     * before its own ask flag, and that flag, each non-zero for yes.
     *
     * @param ask non-zero when Telegram means to ask
     * @return whether it still asks
     */
    public static boolean ask(@Nullable String url, int punycode, int telegraph, int ask) {
        if (ask == 0) return false;
        HookStatus.invoked(FAMILY);
        try {
            if (!Utils.settingsReady() || !Settings.SKIP_LINK_CONFIRM.get()) return true;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "link question switch", failure);
            return true;
        }
        if (!plain(url)) return true;
        HookStatus.counted(FAMILY, "link opened without asking");
        return false;
    }

    /** Whether [url] is an http or https address whose host reads as itself: ASCII, no punycode, no user before it. */
    static boolean plain(@Nullable String url) {
        if (url == null) return false;
        try {
            Uri uri = Uri.parse(url.trim());
            String scheme = uri.getScheme();
            if (scheme == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) return false;
            if (uri.getEncodedUserInfo() != null) return false;
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return false;
            for (int at = 0; at < host.length(); at++) {
                char c = host.charAt(at);
                if (c <= ' ' || c >= 0x7f) return false;
            }
            for (String label : host.toLowerCase(Locale.ROOT).split("\\.")) {
                if (label.startsWith("xn--")) return false;
            }
            return true;
        } catch (RuntimeException failure) {
            return false;
        }
    }
}
