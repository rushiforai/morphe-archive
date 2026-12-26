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
    private static final String[] CODEC_LABELS_EN = { "Auto", "VP9 (No AV1)", "H.264 / AVC", "SDR (No HDR)" };
    private static final String[] CODEC_LABELS_ES = { "Auto", "VP9 (Sin AV1)", "H.264 / AVC", "SDR (Sin HDR)" };
    private static AlertDialog currentDialog;

    private PatchLabTvSettingsDialog() {
    }

    private static String t(String en, String es) {
        return PatchLabTvPrefs.t(en, es);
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
        boolean safeMode = PatchLabTvPrefs.isBridgeAutoDisabled() || PatchLabTvPrefs.isEvalAutoDisabled();
        String bridgeText = safeMode
            ? t("Safe Mode", "Modo seguro")
            : (PatchLabTvJsInterface.jsInjectedCount.get() > 0 ? t("Active", "Activo") : t("Ready", "Listo"));
        subtitle.setText(
            "v" + PatchLabTvPrefs.getHostVersion()
            + "  ·  " + t("Bridge: ", "Puente: ") + bridgeText
            + "  ·  " + (PatchLabTvPrefs.isEffectiveLowRam(activity) ? t("Low-RAM", "Bajo RAM") : t("Std RAM", "RAM std"))
            + "  ·  " + t("Ads: ", "Anuncios: ") + PatchLabTvJsInterface.adsBlockedCount.get()
            + "  ·  SB: " + PatchLabTvJsInterface.sbSkippedCount.get()
            + "  ·  " + t("Tip: MENU or hold BACK", "Tip: MENÚ o mantén ATRÁS")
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

        final AlertDialog[] dialogHolder = new AlertDialog[1];

        addSectionHeader(activity, list, density, t("LANGUAGE / IDIOMA", "IDIOMA / LANGUAGE"));
        addLanguageRow(activity, list, density, dialogHolder);

        addSectionHeader(activity, list, density, t("ADS, SPONSORBLOCK & DISLIKES", "ANUNCIOS, SPONSORBLOCK Y DISLIKES"));
        addToggleRow(activity, list, density,
            t("Block video & feed ads", "Bloquear anuncios de video y feed"),
            t("Strip Innertube/XHR ad placements, mastheads, and skip fallback ads",
              "Elimina anuncios Innertube/XHR, banners y salta anuncios de respaldo"),
            PatchLabTvPrefs.KEY_BLOCK_ADS, PatchLabTvPrefs.isBlockAdsEnabled());

        addToggleRow(activity, list, density,
            t("SponsorBlock auto-skip", "Omitir automáticamente con SponsorBlock"),
            t("Automatically skip segments using SponsorBlock API (CORS-free)",
              "Omite segmentos automáticamente usando la API de SponsorBlock (sin CORS)"),
            PatchLabTvPrefs.KEY_SPONSORBLOCK, PatchLabTvPrefs.isSponsorBlockEnabled());

        addToggleRow(activity, list, density,
            t("  ↳ Skip Sponsor & Self-Promo", "  ↳ Omitir patrocinios y autopromoción"),
            t("Skip paid sponsorships and channel self-promotions",
              "Omite menciones pagadas y autopromoción del canal"),
            PatchLabTvPrefs.KEY_SB_SPONSOR, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_SPONSOR, true));

        addToggleRow(activity, list, density,
            t("  ↳ Skip Intro & Outro", "  ↳ Omitir intro y cierre"),
            t("Skip intermission intros and endcard outros",
              "Omite intros de pausa y pantallas finales"),
            PatchLabTvPrefs.KEY_SB_INTRO, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_INTRO, true));

        addToggleRow(activity, list, density,
            t("  ↳ Skip Interaction Reminders", "  ↳ Omitir recordatorios de interacción"),
            t("Skip 'like, subscribe, hit the bell' reminders",
              "Omite recordatorios de «dale like, suscríbete y activa la campana»"),
            PatchLabTvPrefs.KEY_SB_INTERACTION, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_INTERACTION, false));

        addToggleRow(activity, list, density,
            t("  ↳ Skip Preview / Music Off-Topic", "  ↳ Omitir avances / sección no musical"),
            t("Skip recaps/previews and non-music sections in music videos",
              "Omite resúmenes/avances y secciones sin música en videoclips"),
            PatchLabTvPrefs.KEY_SB_PREVIEW, PatchLabTvPrefs.getBoolean(PatchLabTvPrefs.KEY_SB_PREVIEW, false));

        addToggleRow(activity, list, density,
            "Return YouTube Dislike",
            t("Show estimated dislike counts on TV video action buttons",
              "Muestra el conteo estimado de «No me gusta» en los botones de TV"),
            PatchLabTvPrefs.KEY_RYD, PatchLabTvPrefs.isRydEnabled());

        addToggleRow(activity, list, density,
            t("DeArrow clean titles", "Títulos limpios con DeArrow"),
            t("Replace clickbait titles with crowd-sourced DeArrow titles",
              "Reemplaza títulos clickbait por títulos comunitarios de DeArrow"),
            PatchLabTvPrefs.KEY_DEARROW, PatchLabTvPrefs.isDeArrowEnabled());

        addSectionHeader(activity, list, density, t("VIDEO, CODECS & PLAYBACK", "VIDEO, CÓDECS Y REPRODUCCIÓN"));
        addCodecRow(activity, list, density);
        addSpeedRow(activity, list, density);

        addToggleRow(activity, list, density,
            t("Background audio playback", "Reproducción de audio en segundo plano"),
            t("Keep audio playing when switching apps or turning off TV display",
              "Mantiene el audio sonando al cambiar de app o apagar la pantalla"),
            PatchLabTvPrefs.KEY_BG_PLAYBACK, PatchLabTvPrefs.isBackgroundPlaybackEnabled());

        addToggleRow(activity, list, density,
            t("Disable autoplay countdown", "Desactivar cuenta regresiva de reproducción automática"),
            t("Stop automatic next-video playback countdown at video end",
              "Detiene la cuenta regresiva del siguiente video al terminar"),
            PatchLabTvPrefs.KEY_DISABLE_AUTOPLAY, PatchLabTvPrefs.isDisableAutoplayEnabled());

        addSectionHeader(activity, list, density, t("LAYOUT, PERFORMANCE & PRIVACY", "INTERFAZ, RENDIMIENTO Y PRIVACIDAD"));
        addToggleRow(activity, list, density,
            t("Hide Shorts shelves & tab", "Ocultar estantes y pestaña de Shorts"),
            t("Remove Shorts shelves and Shorts navigation entry from YouTube TV",
              "Elimina estantes de Shorts y el acceso a Shorts en YouTube TV"),
            PatchLabTvPrefs.KEY_HIDE_SHORTS, PatchLabTvPrefs.isHideShortsEnabled());

        addToggleRow(activity, list, density,
            t("Hide Premium promos & surveys", "Ocultar promociones Premium y encuestas"),
            t("Suppress YouTube Premium upsell dialogs, mealbars, and surveys",
              "Bloquea diálogos de YouTube Premium, banners y encuestas"),
            PatchLabTvPrefs.KEY_HIDE_PROMOS, PatchLabTvPrefs.isHidePromosEnabled());

        addToggleRow(activity, list, density,
            t("Skip startup splash screen", "Omitir pantalla de inicio (splash)"),
            t("Bypass Cobalt splash screen on launch (takes effect next start)",
              "Omite la pantalla inicial de Cobalt al abrir (aplica al reiniciar)"),
            PatchLabTvPrefs.KEY_SKIP_SPLASH, PatchLabTvPrefs.isSkipSplashEnabled());

        addToggleRow(activity, list, density,
            t("Performance & QUIC optimization", "Optimización de rendimiento y QUIC"),
            t("Tune Chrobalt cache, memory eviction, and QUIC switches (next start)",
              "Ajusta caché de Chrobalt, liberación de memoria y QUIC (al reiniciar)"),
            PatchLabTvPrefs.KEY_PERF_OPT, PatchLabTvPrefs.isPerfOptimizeEnabled());

        addLowRamRow(activity, list, density);

        if (PatchLabTvPrefs.isBridgeAutoDisabled() || PatchLabTvPrefs.isEvalAutoDisabled()) {
            addRetryBridgeRow(activity, list, density, dialogHolder);
        }

        addToggleRow(activity, list, density,
            t("Disable analytics & telemetry", "Desactivar analítica y telemetría"),
            t("Block AdvertisingId, crash annotations, and background telemetry",
              "Bloquea AdvertisingId, anotaciones de fallos y telemetría en segundo plano"),
            PatchLabTvPrefs.KEY_DISABLE_TELEMETRY, PatchLabTvPrefs.isDisableTelemetryEnabled());

        addToggleRow(activity, list, density,
            t("Allow screenshots & recording", "Permitir capturas y grabación de pantalla"),
            t("Disable secure surface restrictions on non-DRM video surfaces",
              "Desactiva restricciones de superficie segura en video sin DRM"),
            PatchLabTvPrefs.KEY_ALLOW_SCREENSHOTS, PatchLabTvPrefs.isAllowScreenshotsEnabled());

        addToggleRow(activity, list, density,
            t("Show PatchLab HUD toasts", "Mostrar avisos HUD de PatchLab"),
            t("Display non-intrusive corner toast when SponsorBlock skips a segment",
              "Muestra un aviso discreto en esquina cuando SponsorBlock omite un segmento"),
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
        resetBtn.setText(t("Reset Defaults", "Restaurar valores"));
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
        closeBtn.setText(t("Done  (Apply Live)", "Listo  (Aplicar en vivo)"));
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
        dialogHolder[0] = dialog;
        currentDialog = dialog;
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface d) {
                if (currentDialog == dialog) {
                    currentDialog = null;
                }
            }
        });

        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvPrefs.resetDefaults();
                PatchLabTvRuntime.pushConfigToJs();
                dialog.dismiss();
                currentDialog = null;
                Toast.makeText(activity, t("PatchLab TV defaults restored", "Valores por defecto de PatchLab TV restaurados"), Toast.LENGTH_SHORT).show();
            }
        });

        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvRuntime.pushConfigToJs();
                dialog.dismiss();
                currentDialog = null;
                Toast.makeText(activity, t("PatchLab TV settings applied", "Ajustes de PatchLab TV aplicados"), Toast.LENGTH_SHORT).show();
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

    private static void addLowRamRow(final Activity activity, LinearLayout parent, final float density) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(density, 14), dp(density, 10), dp(density, 14), dp(density, 10));
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        row.setBackground(makeRowBackground(density, Color.parseColor("#181A24"), Color.parseColor("#2A2E42")));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvLabel = new TextView(activity);
        tvLabel.setText(t("Low-RAM TV turbo mode", "Modo turbo bajo RAM (TV)"));
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(activity);
        tvDesc.setText(t("Tighter image/HTTP caches and faster GC for 1–1.5 GB TV boxes (next start)",
            "Cachés más ligeros y limpieza de memoria rápida para TV de 1–1.5 GB (al reiniciar)"));
        tvDesc.setTextColor(Color.parseColor("#9DA3B8"));
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        textCol.addView(tvDesc);
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView pill = new TextView(activity);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.WHITE);
        pill.setPadding(dp(density, 12), dp(density, 5), dp(density, 12), dp(density, 5));
        pill.setBackground(makePillBg(density, Color.parseColor("#2E344D")));
        pill.setText(PatchLabTvPrefs.lowRamLabel(activity));
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvPrefs.cycleLowRamMode();
                pill.setText(PatchLabTvPrefs.lowRamLabel(activity));
                PatchLabTvRuntime.pushConfigToJs();
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(density, 8);
        parent.addView(row, lp);
    }

    private static void addRetryBridgeRow(
        final Activity activity,
        LinearLayout parent,
        final float density,
        final AlertDialog[] dialogHolder
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(density, 14), dp(density, 10), dp(density, 14), dp(density, 10));
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        row.setBackground(makeRowBackground(density, Color.parseColor("#2D1A1E"), Color.parseColor("#47262C")));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvLabel = new TextView(activity);
        tvLabel.setText(t("Retry JS bridge (auto-paused)", "Reintentar puente JS (en pausa segura)"));
        tvLabel.setTextColor(Color.parseColor("#FFB74D"));
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(activity);
        tvDesc.setText(t("A previous launch stopped inside native WebContents. Press OK to retry next start.",
            "Un inicio previo se detuvo en WebContents nativo. Pulsa OK para reintentar al reiniciar."));
        tvDesc.setTextColor(Color.parseColor("#E0C3C8"));
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        textCol.addView(tvDesc);
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView pill = new TextView(activity);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.WHITE);
        pill.setPadding(dp(density, 12), dp(density, 5), dp(density, 12), dp(density, 5));
        pill.setBackground(makePillBg(density, Color.parseColor("#B71C1C")));
        pill.setText(t("Reset", "Reintentar"));
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvPrefs.resetBridgeSafetyGuards();
                Toast.makeText(activity,
                    t("Safety guard reset — restart YouTube TV to retry bridge",
                      "Guardia reiniciada — reinicia YouTube TV para probar el puente"),
                    Toast.LENGTH_SHORT).show();
                AlertDialog dlg = dialogHolder[0];
                if (dlg != null) {
                    try { dlg.dismiss(); } catch (Throwable ignored) {}
                }
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(density, 8);
        parent.addView(row, lp);
    }

    private static void addLanguageRow(
        final Activity activity,
        LinearLayout parent,
        final float density,
        final AlertDialog[] dialogHolder
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(density, 14), dp(density, 10), dp(density, 14), dp(density, 10));
        row.setFocusable(true);
        row.setFocusableInTouchMode(true);
        row.setClickable(true);
        row.setBackground(makeRowBackground(density, Color.parseColor("#181A24"), Color.parseColor("#2A2E42")));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvLabel = new TextView(activity);
        tvLabel.setText(t("Menu language / Idioma", "Idioma del menú / Language"));
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(activity);
        tvDesc.setText(t("Press OK to switch between Auto, English and Español",
            "Pulsa OK para cambiar entre Auto, English y Español"));
        tvDesc.setTextColor(Color.parseColor("#9DA3B8"));
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        textCol.addView(tvDesc);
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView pill = new TextView(activity);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.WHITE);
        pill.setPadding(dp(density, 12), dp(density, 5), dp(density, 12), dp(density, 5));
        pill.setBackground(makePillBg(density, Color.parseColor("#2E344D")));
        pill.setText(PatchLabTvPrefs.uiLanguageLabel());
        row.addView(pill);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PatchLabTvPrefs.cycleUiLanguage();
                PatchLabTvRuntime.pushConfigToJs();
                AlertDialog dlg = dialogHolder[0];
                currentDialog = null;
                if (dlg != null) {
                    try { dlg.dismiss(); } catch (Throwable ignored) {}
                }
                show(activity);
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
        tvLabel.setText(t("Video codec & HDR override", "Códec de video y anulación HDR"));
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(ctx);
        tvDesc.setText(t("Press OK to cycle Auto / VP9 (No AV1) / H.264 / SDR (No HDR)",
            "Pulsa OK para alternar Auto / VP9 (Sin AV1) / H.264 / SDR (Sin HDR)"));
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
                pill.setText(codecLabelFor(next));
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
        String[] labels = PatchLabTvPrefs.isSpanishUi() ? CODEC_LABELS_ES : CODEC_LABELS_EN;
        for (int i = 0; i < CODEC_MODES.length; i++) {
            if (CODEC_MODES[i].equals(mode)) return labels[i];
        }
        return labels[0];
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
        tvLabel.setText(t("Default playback speed", "Velocidad de reproducción por defecto"));
        tvLabel.setTextColor(Color.WHITE);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(tvLabel);

        TextView tvDesc = new TextView(ctx);
        tvDesc.setText(t("Press OK / Select to cycle playback speed (0.5x – 2.0x)",
            "Pulsa OK / Seleccionar para cambiar la velocidad (0.5x – 2.0x)"));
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
        pill.setText(on ? t("ON", "SÍ") : t("OFF", "NO"));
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
