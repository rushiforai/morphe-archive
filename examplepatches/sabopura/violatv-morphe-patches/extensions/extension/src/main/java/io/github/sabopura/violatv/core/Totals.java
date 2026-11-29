package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Feature A7's counts: what ViolaTV stopped since it was installed, shown on its settings screen so the viewer
 * sees the features at work. Kept in their own preferences file (not the settings'), counted from any thread;
 * a count that can't be written is lost, never in the way of the feature that counts it.
 */
public final class Totals {
    /** Stitched ad breaks the player skipped (A1). */
    public static final int ADS_SKIPPED = 0;
    /** Ad breaks played covered and muted (A2). */
    public static final int ADS_COVERED = 1;
    /** Requests to Twitch's ad server refused (A4). */
    public static final int AD_REQUESTS = 2;
    /** Usage reports not sent (C1). */
    public static final int REPORTS = 3;
    static final String[] KEYS = {"ads_skipped", "ads_covered", "ad_requests", "reports"};
    static final String FILE = "violatv_totals";

    private Totals() {
    }

    public static synchronized void add(int kind) {
        try {
            Context context = App.context();
            if (context == null) return;
            SharedPreferences stored = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            stored.edit().putLong(KEYS[kind], stored.getLong(KEYS[kind], 0) + 1).apply();
        } catch (RuntimeException unwritable) {
            // The count is lost; the feature that counted goes on.
        }
    }

    public static long get(Context context, int kind) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getLong(KEYS[kind], 0);
    }

    /** The counts as one line, such as "Ads skipped 3 · Ad requests stopped 12", or null while all are 0. */
    public static String line(Context context, boolean japanese) {
        String[] english = {"Ad breaks skipped ", "Ad breaks covered ", "Ad requests stopped ", "Usage reports not sent "};
        String[] words = {"飛ばした広告 ", "隠した広告 ", "止めた広告の要求 ", "送らなかった利用状況の報告 "};
        StringBuilder line = new StringBuilder();
        for (int kind = 0; kind < KEYS.length; kind++) {
            long count = get(context, kind);
            if (count == 0) continue;
            if (line.length() > 0) line.append(japanese ? "、" : " · ");
            line.append((japanese ? words : english)[kind]).append(count).append(japanese ? (kind == REPORTS || kind == AD_REQUESTS ? " 件" : " 回") : "");
        }
        return line.length() == 0 ? null : line.toString();
    }
}
