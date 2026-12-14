package app.patchlab.youtubetv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Native Android TV D-Pad & touch friendly PatchLab Settings Dialog (Experimental).
 * Triggered via TV remote MENU / SETTINGS / INFO / PROG_BLUE / F12 or Long-Press BACK.
 */
public final class PatchLabTvSettingsDialog {
    private static final float[] SPEEDS = { 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f };
    private static final String[] CODEC_MODES = { "auto", "vp9", "h264", "no_hdr" };
    private static final String[] CODEC_LABELS = { "Auto", "VP9 (No AV1)", "H.264 / AVC", "SDR (No HDR)" };
    private static AlertDialog currentDialog;

    private PatchLabTvSettingsDialog() {
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        PatchLabTvPrefs.init(activity);
        if (currentDialog != null && currentDialog.isShowing()) {
            try {
                currentDialog.dismiss();
            } catch (Throwable ignored) {
            }
            currentDialog = null;
            return;
        }

        final float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F0F14"));
        int pad = dp(density, 20);
        root.setPadding(pad, pad, pad, pad);

        // Header with EXPERIMENTAL badge
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(activity);
        title.setText("PatchLab · YouTube TV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        headerRow.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView expBadge = new TextView(activity);
        expBadge.setText("EXPERIMENTAL");
        expBadge.setTextColor(Color.parseColor("#FFB74D"));
        expBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        expBadge.setTypeface(Typeface.DEFAULT_BOLD);
        expBadge.setPadding(dp(density, 10), dp(density, 4), dp(density, 10), dp(density, 4));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Color.parseColor("#332410"));
        badgeBg.setCornerRadius(dp(density, 12));
        badgeBg.setStroke(dp(density, 1), Color.parseColor("#FFB74D"));
        expBadge.setBackground(badgeBg);
        headerRow.addView(expBadge);
        root.addView(headerRow);

        TextView subtitle = new TextView(activity);
        subtitle.setText(
            "v" + PatchLabTvPrefs.getHostVersion()
            + "  ·  Bridge: " + (PatchLabTvJsInterface.jsInjectedCount.get() > 0 ? "Active" : "Ready")
            + "  ·  Ads: " + PatchLabTvJsInterface.adsBlockedCount.get()
            + "  ·  SB: " + PatchLabTvJsInterface.sbSkippedCount.get()
            + "  ·  Tip: MENU or hold BACK"
        );
        subtitle.setTextColor(Color.parseColor("#A0A4B8"));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setPadding(0, dp(density, 4), 0, dp(density, 12));
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);

        addSectionHeader(activity, list, density, "ADS, SPONSORBLOCK & DISLIKES");
        addToggleRow(activity, list, density, "Block video & feed ads",
            "Strip Innertube/XHR ad placements, mastheads, and skip fallback ads",
            PatchLabTvPrefs.KEY_BLOCK_ADS, PatchLabTvPrefs.isBlockAdsEnabled());

        addToggleRow(activity, list, density, "SponsorBlock auto-skip",
            "Automatically skip segments using SponsorBlock API (CORS-free)",
            PatchLabTvPrefs.KEY_SPONSORBLOCK, PatchLabTvPrefs.isSponsorBlockEnabled());

        addToggleRow(activity, list, density, "  ↳ Skip Sponsor & Self-Promo",
            "Skip paid sponsorships and channel self-promotions",
            PatchLabTvPrefs.KEY_SB_SPONSOR, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_SPONSOR, true));

        addToggleRow(activity, list, density, "  ↳ Skip Intro & Outro",
            "Skip intermission intros and endcard outros",
            PatchLabTvPrefs.KEY_SB_INTRO, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_INTRO, true));

        addToggleRow(activity, list, density, "  ↳ Skip Interaction Reminders",
            "Skip 'like, subscribe, hit the bell' reminders",
            PatchLabTvPrefs.KEY_SB_INTERACTION, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_INTERACTION, false));

        addToggleRow(activity, list, density, "  ↳ Skip Preview / Music Off-Topic",
            "Skip recaps/previews and non-music sections in music videos",
            PatchLabTvPrefs.KEY_SB_PREVIEW, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_PREVIEW, false));

        addToggleRow(activity, list, density, "Return YouTube Dislike",
            "Show estimated dislike counts on TV video action buttons",
            PatchLabTvPrefs.KEY_RYD, PatchLabTvPrefs.isRydEnabled());

        addToggleRow(activity, list, density, "DeArrow clean titles",
            "Replace clickbait titles with crowd-sourced DeArrow titles",
            PatchLabTvPrefs.KEY_DEARROW, PatchLabTvPrefs.isDeArrowEnabled());

        addSectionHeader(activity, list, density, "VIDEO, CODECS & PLAYBACK");
        addCodecRow(activity, list, density);
        addSpeedRow(activity, list, density);

        addToggleRow(activity, list, density, "Background audio playback",
            "Keep audio playing when switching apps or turning off TV display",
            PatchLabTvPrefs.KEY_BG_PLAYBACK, PatchLabTvPrefs.isBackgroundPlaybackEnabled());

        addToggleRow(activity, list, density, "Disable autoplay countdown",
            "Stop automatic next-video playback countdown at video end",
            PatchLabTvPrefs.KEY_DISABLE_AUTOPLAY, PatchLabTvPrefs.isDisableAutoplayEnabled());

        addSectionHeader(activity, list, density, "LAYOUT, PERFORMANCE & PRIVACY");
        addToggleRow(activity, list, density, "Hide Shorts shelves & tab",
            "Remove Shorts shelves and Shorts navigation entry from YouTube TV",
            PatchLabTvPrefs.KEY_HIDE_SHORTS, PatchLabTvPrefs.isHideShortsEnabled());

        addToggleRow(activity, list, density, "Hide Premium promos & surveys",
            "Suppress YouTube Premium upsell dialogs, mealbars, and surveys",
            PatchLabTvPrefs.KEY_HIDE_PROMOS, PatchLabTvPrefs.isHidePromosEnabled());

        addToggleRow(activity, list, density, "Skip startup splash screen",
            "Bypass Cobalt splash screen on launch (takes effect next start)",
            PatchLabTvPrefs.KEY_SKIP_SPLASH, PatchLabTvPrefs.isSkipSplashEnabled());

        addToggleRow(activity, list, density, "Performance & QUIC optimization",
            "Tune Chrobalt cache, memory eviction, and QUIC switches (next start)",
            PatchLabTvPrefs.KEY_PERF_OPT, PatchLabTvPrefs.isPerfOptimizeEnabled());

        addToggleRow(activity, list, density, "Disable analytics & telemetry",
            "Block AdvertisingId, crash annotations, and background telemetry",
            PatchLabTvPrefs.KEY_DISABLE_TELEMETRY, PatchLabTvPrefs.isDisableTelemetryEnabled());

        addToggleRow(activity, list, density, "Allow screenshots & recording",
            "Disable secure surface restrictions on non-DRM video surfaces",
            PatchLabTvPrefs.KEY_ALLOW_SCREENSHOTS, PatchLabTvPrefs.isAllowScreenshotsEnabled());

        addToggleRow(activity, list, density, "Show PatchLab HUD toasts",
            "Display non-intrusive corner toast when SponsorBlock skips a segment",
            PatchLabTvPrefs.KEY_SHOW_TOASTS, PatchLabTvPrefs.isShowToastsEnabled());

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f
        );
        root.addView(scroll, scrollLp);

        // Footer buttons (Reset + Done)
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        footLp.topMargin = dp(density, 12);

        TextView resetBtn = new TextView(activity);
        resetBtn.setText("Reset Defaults");
        resetBtn.setTextColor(Color.parseColor("#E0E3F0"));
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setPadding(dp(density, 16), dp(density, 12), dp(density, 16), dp(density, 12));
        resetBtn.setFocusable(true);
        resetBtn.setFocusableInTouchMode(true);
        resetBtn.setClickable(true);
        resetBtn.setBackground(makeRowBackground(density, Color.parseColor("#222534"), Color.parseColor("#353A52")));
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.42f);
        resetLp.rightMargin = dp(density, 10);
        footer.addView(resetBtn, resetLp);

        TextView closeBtn = new TextView(activity);
        closeBtn.setText("Done  (Apply Live)");
        closeBtn.setTextColor(Color.WHITE);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setPadding(dp(density, 18), dp(density, 12), dp(density, 18), dp(density, 12));
        closeBtn.setFocusable(true);
        closeBtn.setFocusableInTouchMode(true);
        closeBtn.setClickable(true);
        closeBtn.setBackground(makeRowBackground(density, Color.parseColor("#D50032"), Color.parseColor("#FF1744")));
        footer.addView(closeBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.58f));
        root.addView(footer, footLp);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        builder.setView(root);
        final AlertDialog dialog = builder.create();
        currentDialog = dialog;

        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvPrefs.resetDefaults();
                PatchLabTvRuntime.pushConfigToJs();
                dialog.dismiss();
                currentDialog = null;
                Toast.makeText(activity, "PatchLab TV defaults restored", Toast.LENGTH_SHORT).show();
            }
        });

        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvRuntime.pushConfigToJs();
                dialog.dismiss();
                currentDialog = null;
                Toast.makeText(activity, "PatchLab TV settings applied", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawableResource(android.R.color.transparent);
            WindowManager.LayoutParams lp = w.getAttributes();
            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            int screenH = activity.getResources().getDisplayMetrics().heightPixels;
            lp.width = Math.min((int) (screenW * 0.76f), dp(density, 680));
            lp.height = Math.min((int) (screenH * 0.86f), dp(density, 580));
            w.setAttributes(lp);
        }
        // Focus first interactive row (index 1, after first section header)
        if (list.getChildCount() > 1) {
            list.getChildAt(1).requestFocus();
        }
    }

    private static void addSectionHeader(Context ctx, LinearLayout parent, float density, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#FF5277"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(density, 4), dp(density, 10), dp(density, 4), dp(density, 6));
        parent.addView(tv);
    }

    private static void addToggleRow(
        final Context ctx,
        LinearLayout parent,
        final float density,
        String label,
        String desc,
        final String key,
        boolean initial
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(density, 14), dp(density, 10), dp(density, 14), dp(density, 10));
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        row.setBackground(makeRowBackground(density, Color.parseColor("#181A24"), Color.parseColor("#2A2E42")));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvLabel = new TextView(ctx);
        tvLabel.setText(label);
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(ctx);
        tvDesc.setText(desc);
        tvDesc.setTextColor(Color.parseColor("#9DA3B8"));
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        textCol.addView(tvDesc);

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView pill = new TextView(ctx);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(density, 12), dp(density, 5), dp(density, 12), dp(density, 5));
        updatePill(pill, density, initial);
        row.addView(pill);

        final boolean[] state = new boolean[]{ initial };
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                state[0] = !state[0];
                PatchLabTvPrefs.setBoolean(key, state[0]);
                // Mirror paired SponsorBlock sub-toggles so both Sponsor+SelfPromo / Intro+Outro / Preview+Music stay synced
                if (PatchLabTvPrefs.KEY_SB_SPONSOR.equals(key)) {
                    PatchLabTvPrefs.setBoolean(PatchLabTvPrefs.KEY_SB_SELFPROMO, state[0]);
                } else if (PatchLabTvPrefs.KEY_SB_INTRO.equals(key)) {
                    PatchLabTvPrefs.setBoolean(PatchLabTvPrefs.KEY_SB_OUTRO, state[0]);
                } else if (PatchLabTvPrefs.KEY_SB_PREVIEW.equals(key)) {
                    PatchLabTvPrefs.setBoolean(PatchLabTvPrefs.KEY_SB_MUSIC_OFFTOPIC, state[0]);
                }
                updatePill(pill, density, state[0]);
                PatchLabTvRuntime.pushConfigToJs();
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(density, 8);
        parent.addView(row, lp);
    }

    private static void addCodecRow(final Context ctx, LinearLayout parent, final float density) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(density, 14), dp(density, 10), dp(density, 14), dp(density, 10));
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        row.setBackground(makeRowBackground(density, Color.parseColor("#181A24"), Color.parseColor("#2A2E42")));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvLabel = new TextView(ctx);
        tvLabel.setText("Video codec & HDR override");
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(ctx);
        tvDesc.setText("Press OK to cycle Auto / VP9 (No AV1) / H.264 / SDR (No HDR)");
        tvDesc.setTextColor(Color.parseColor("#9DA3B8"));
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        textCol.addView(tvDesc);
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView pill = new TextView(ctx);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.WHITE);
        pill.setPadding(dp(density, 12), dp(density, 5), dp(density, 12), dp(density, 5));
        pill.setBackground(makePillBg(density, Color.parseColor("#2E344D")));
        pill.setText(codecLabelFor(PatchLabTvPrefs.getCodecMode()));
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cur = PatchLabTvPrefs.getCodecMode();
                int idx = 0;
                for (int i = 0; i < CODEC_MODES.length; i++) {
                    if (CODEC_MODES[i].equals(cur)) {
                        idx = (i + 1) % CODEC_MODES.length;
                        break;
                    }
                }
                String next = CODEC_MODES[idx];
                PatchLabTvPrefs.setString(PatchLabTvPrefs.KEY_CODEC_MODE, next);
                pill.setText(CODEC_LABELS[idx]);
                PatchLabTvRuntime.pushConfigToJs();
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(density, 8);
        parent.addView(row, lp);
    }

    private static String codecLabelFor(String mode) {
        for (int i = 0; i < CODEC_MODES.length; i++) {
            if (CODEC_MODES[i].equals(mode)) return CODEC_LABELS[i];
        }
        return CODEC_LABELS[0];
    }

    private static void addSpeedRow(final Context ctx, LinearLayout parent, final float density) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(density, 14), dp(density, 10), dp(density, 14), dp(density, 10));
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        row.setBackground(makeRowBackground(density, Color.parseColor("#181A24"), Color.parseColor("#2A2E42")));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvLabel = new TextView(ctx);
        tvLabel.setText("Default playback speed");
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(ctx);
        tvDesc.setText("Press OK / Select to cycle playback speed (0.5x – 2.0x)");
        tvDesc.setTextColor(Color.parseColor("#9DA3B8"));
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        textCol.addView(tvDesc);
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView pill = new TextView(ctx);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.WHITE);
        pill.setPadding(dp(density, 12), dp(density, 5), dp(density, 12), dp(density, 5));
        pill.setBackground(makePillBg(density, Color.parseColor("#2E344D")));
        pill.setText(formatSpeed(PatchLabTvPrefs.getPlaybackSpeed()));
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float now = PatchLabTvPrefs.getPlaybackSpeed();
                int idx = 2;
                for (int i = 0; i < SPEEDS.length; i++) {
                    if (Math.abs(SPEEDS[i] - now) < 0.05f) {
                        idx = (i + 1) % SPEEDS.length;
                        break;
                    }
                }
                float next = SPEEDS[idx];
                PatchLabTvPrefs.setFloat(PatchLabTvPrefs.KEY_PLAYBACK_SPEED, next);
                pill.setText(formatSpeed(next));
                PatchLabTvRuntime.pushConfigToJs();
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(density, 8);
        parent.addView(row, lp);
    }

    private static String formatSpeed(float s) {
        if (Math.abs(s - Math.round(s)) < 0.01f) {
            return ((int) Math.round(s)) + ".0x";
        }
        return s + "x";
    }

    private static void updatePill(TextView pill, float density, boolean on) {
        pill.setText(on ? "ON" : "OFF");
        pill.setTextColor(on ? Color.WHITE : Color.parseColor("#A0A4B8"));
        pill.setBackground(makePillBg(density, on ? Color.parseColor("#FF1744") : Color.parseColor("#262938")));
    }

    private static GradientDrawable makePillBg(float density, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(density, 16));
        return d;
    }

    private static StateListDrawable makeRowBackground(float density, int normalColor, int focusedColor) {
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(focusedColor);
        focused.setCornerRadius(dp(density, 10));
        focused.setStroke(dp(density, 2), Color.parseColor("#FF1744"));

        GradientDrawable normal = new GradientDrawable();
        normal.setColor(normalColor);
        normal.setCornerRadius(dp(density, 10));
        normal.setStroke(dp(density, 1), Color.parseColor("#242736"));

        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{ android.R.attr.state_focused }, focused);
        sld.addState(new int[]{ android.R.attr.state_pressed }, focused);
        sld.addState(new int[]{}, normal);
        return sld;
    }

    private static int dp(float density, int v) {
        return Math.round(v * density);
    }
}
