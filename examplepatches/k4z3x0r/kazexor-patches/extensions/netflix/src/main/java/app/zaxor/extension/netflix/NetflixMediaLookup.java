/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixMediaLookup.java
// Java / Android API 26+ / Zero-tracking 1-Tap IMDb, TMDB, Rotten Tomatoes, SubDL & OpenSubtitles Lookup Studio

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;
import java.util.List;

/**
 * 100% offline-first, zero-tracking 1-tap lookup bridge for checking IMDb, TMDB, and Rotten Tomatoes
 * ratings or finding external {@code .srt}/{@code .vtt} subtitles on SubDL and OpenSubtitles.
 */
@SuppressWarnings("unused")
public final class NetflixMediaLookup {

    public static final String PROVIDER_IMDB = "imdb";
    public static final String PROVIDER_TMDB = "tmdb";
    public static final String PROVIDER_RT = "rt";
    public static final String PROVIDER_SUBDL = "subdl";
    public static final String PROVIDER_OPENSUB = "opensub";

    private NetflixMediaLookup() {
    }

    public static String sanitizeQuery(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < 120; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 || c == 0x7F || (c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)) {
                continue;
            }
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static String buildLookupUrl(String provider, String rawTitle) {
        String clean = sanitizeQuery(rawTitle);
        if (clean.isEmpty()) return "";
        String encoded;
        try {
            encoded = URLEncoder.encode(clean, "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
        if (PROVIDER_IMDB.equals(provider)) {
            return "https://www.imdb.com/find/?q=" + encoded;
        }
        if (PROVIDER_TMDB.equals(provider)) {
            return "https://www.themoviedb.org/search?query=" + encoded;
        }
        if (PROVIDER_RT.equals(provider)) {
            return "https://www.rottentomatoes.com/search?search=" + encoded;
        }
        if (PROVIDER_SUBDL.equals(provider)) {
            return "https://subdl.com/search?query=" + encoded;
        }
        if (PROVIDER_OPENSUB.equals(provider)) {
            return "https://www.opensubtitles.com/en/search-all/q-" + encoded;
        }
        return "";
    }

    public static boolean launchLookup(Context context, String provider, String title) {
        if (context == null) return false;
        String url = buildLookupUrl(provider, title);
        if (url.isEmpty()) {
            try {
                Toast.makeText(context,
                        NetflixI18n.t("Hãy nhập tên phim trước khi tra cứu.", "Enter a movie or show title first."),
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
            return false;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            NetflixLogger.error("launchLookup failed (" + provider + ")", t);
            return false;
        }
    }

    public static void openLookupDialog(final Activity activity, String prefillTitle) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        ScrollView scroll = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView desc = new TextView(activity);
        desc.setText(NetflixI18n.t(
                "Tra nhanh điểm đánh giá IMDb / TMDB / Rotten Tomatoes hoặc tải phụ đề Việt (.srt) từ SubDL để nạp trực tiếp vào trình phát.",
                "Instantly check IMDb / TMDB / Rotten Tomatoes ratings or fetch .srt subtitles from SubDL for External Dual Subtitles."));
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        desc.setTextColor(0xFFCCCCCC);
        root.addView(desc);

        final EditText input = new EditText(activity);
        input.setHint(NetflixI18n.t("Nhập tên phim / series (vd: Dark, Squid Game...)", "Enter movie or series title (e.g. Dark)..."));
        input.setSingleLine(true);
        if (prefillTitle != null && !prefillTitle.trim().isEmpty()) {
            input.setText(sanitizeQuery(prefillTitle));
        }
        root.addView(input);

        // Quick-fill chips from local Watchlist Notes (zero external calls)
        List<NetflixWatchlistNotes.NoteEntry> notes = NetflixWatchlistNotes.list();
        if (!notes.isEmpty()) {
            TextView recentLbl = new TextView(activity);
            recentLbl.setText(NetflixI18n.t("Gợi ý từ Sổ tay phim của bạn:", "From your local Watchlist Notes:"));
            recentLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            recentLbl.setTypeface(Typeface.DEFAULT_BOLD);
            recentLbl.setTextColor(0xFFAAAAAA);
            recentLbl.setPadding(0, dp(activity, 8), 0, dp(activity, 4));
            root.addView(recentLbl);

            int count = Math.min(notes.size(), 6);
            String[] labels = new String[count];
            Runnable[] actions = new Runnable[count];
            for (int i = 0; i < count; i++) {
                final String t = notes.get(i).title;
                labels[i] = t;
                actions[i] = new Runnable() {
                    @Override public void run() { input.setText(t); }
                };
            }
            root.addView(makeChipRow(activity, labels, actions));
        }

        TextView ratingHdr = new TextView(activity);
        ratingHdr.setText(NetflixI18n.t("Tra điểm đánh giá", "Ratings & Info"));
        ratingHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        ratingHdr.setTypeface(Typeface.DEFAULT_BOLD);
        ratingHdr.setTextColor(0xFFAAAAAA);
        ratingHdr.setPadding(0, dp(activity, 10), 0, dp(activity, 4));
        root.addView(ratingHdr);

        root.addView(makeChipRow(activity, new String[]{
                "⭐ IMDb",
                "🎬 TMDB",
                "🍅 Rotten Tomatoes",
        }, new Runnable[]{
                new Runnable() { @Override public void run() { launchLookup(activity, PROVIDER_IMDB, input.getText().toString()); } },
                new Runnable() { @Override public void run() { launchLookup(activity, PROVIDER_TMDB, input.getText().toString()); } },
                new Runnable() { @Override public void run() { launchLookup(activity, PROVIDER_RT, input.getText().toString()); } },
        }));

        TextView subHdr = new TextView(activity);
        subHdr.setText(NetflixI18n.t("Tìm phụ đề ngoài (.srt / .vtt)", "Find External Subtitles (.srt / .vtt)"));
        subHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subHdr.setTypeface(Typeface.DEFAULT_BOLD);
        subHdr.setTextColor(0xFFAAAAAA);
        subHdr.setPadding(0, dp(activity, 10), 0, dp(activity, 4));
        root.addView(subHdr);

        root.addView(makeChipRow(activity, new String[]{
                "💬 SubDL",
                "🌐 OpenSubtitles",
        }, new Runnable[]{
                new Runnable() { @Override public void run() { launchLookup(activity, PROVIDER_SUBDL, input.getText().toString()); } },
                new Runnable() { @Override public void run() { launchLookup(activity, PROVIDER_OPENSUB, input.getText().toString()); } },
        }));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Tra điểm IMDb / TMDB & Tìm phụ đề", "IMDb / TMDB & Subtitle Lookup"))
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Đóng", "Close"), null)
                .create();
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
    }

    private static HorizontalScrollView makeChipRow(Context ctx, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(ctx);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF282834);
            bg.setCornerRadius(dp(ctx, 8));
            b.setBackground(bg);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = dp(ctx, 6);
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { actions[idx].run(); }
            });
            row.addView(b);
        }
        hsv.addView(row);
        return hsv;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
