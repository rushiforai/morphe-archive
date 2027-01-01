/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

import android.content.Intent;
import android.net.Uri;
import android.text.style.URLSpan;
import android.view.View;

import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class SettingsUiBridge {
    public static final String SHORTCUT_PATTERN = "sync-settings://-?[0-9]+-[a-zA-Z0-9_]+";
    private static final Pattern SHORTCUT = Pattern.compile(SHORTCUT_PATTERN);

    public static URLSpan shortcutSpan(String url) {
        if (!SHORTCUT.matcher(url).matches()) return null;
        return new URLSpan(url) {
            @Override public void onClick(View view) {
                var context = view.getContext();
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        .setPackage(context.getPackageName()));
            }
        };
    }

    private SettingsUiBridge() {
    }

    /** Splits a deep link into its mode and key; a negative mode breaks Sync's dash split. */
    public static String[] linkParts(String value) {
        if (!value.startsWith("-")) return value.split("-");
        int dash = value.indexOf('-', 1);
        if (dash < 0) return new String[]{value};
        return new String[]{value.substring(0, dash), value.substring(dash + 1)};
    }

    // Replaced at patch time with Sync's native fragment APIs.
    public static void showNative(Object owner, Object dialog) {
        throw new UnsupportedOperationException();
    }
}
