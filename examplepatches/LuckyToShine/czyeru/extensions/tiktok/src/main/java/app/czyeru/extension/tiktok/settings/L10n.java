/*
 * Adapted from Hushfeed (https://github.com/SysAdminDoc/hushfeed), GPL-3.0.
 */
package app.czyeru.extension.tiktok.settings;

import android.content.Context;

import java.util.Locale;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.shared.settings.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * English-only stand-in for Hushfeed's translation table, so code ported from Hushfeed keeps its
 * {@code L10n.t(...)} calls. The English text is shown as is.
 */
public final class L10n {
    private L10n() {
    }

    public static String t(String english) {
        return english;
    }

    public static CharSequence t(Context context, CharSequence text) {
        return text;
    }

    public static String t(Context context, String english) {
        return english;
    }

    public static String f(String english, Object... args) {
        return format(english, args);
    }

    public static String f(Context context, String english, Object... args) {
        return format(english, args);
    }

    public static String quantity(Context context, long count, String one, String other) {
        return quantity(context, count, one, other, count);
    }

    public static String quantity(Context context, long count, String one, String other, Object... args) {
        return format(count == 1 ? one : other, args);
    }

    private static String format(String text, Object... args) {
        try {
            return String.format(Locale.getDefault(), text, args);
        } catch (Throwable ignored) {
            return String.format(Locale.ROOT, text, args);
        }
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * Text the reader wrote (a handle, a name, a caption word) set inside a sentence of ours.
     *
     * <p>Wrapped in Unicode's first-strong isolate so that a right-to-left name does not bend
     * the words around it, and so that a sentence in a right-to-left language keeps a Latin
     * handle where it was put. The same pair {@code VideoAuthor.label()} uses; a screen reader
     * does not voice the marks.
     */
    public static String isolate(CharSequence text) {
        if (text == null || text.length() == 0) return "";
        return "\u2068" + text + "\u2069";
    }
}
