// extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvSettingsActivity.java
// Java / Android API 26+ / Host Activity & Aurora X0R v3.5 Control Hub for YouTube for Android TV X0R

package app.zaxor.extension.youtubetv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class YouTubeTvSettingsActivity extends Activity {

    private YouTubeTvSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        YouTubeTvCore.init(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new YouTubeTvSettingsDialog(this);
            dialog.setOnDismissListener(d -> { if (!isFinishing()) finish(); });
        }
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            try { dialog.setOnDismissListener(null); if (dialog.isShowing()) dialog.dismiss(); } catch (Throwable ignored) {}
            dialog = null;
        }
        super.onDestroy();
    }

    public static final class YouTubeTvSettingsDialog extends Dialog {
        private final Activity host;
        private LinearLayout root;

        public YouTubeTvSettingsDialog(Activity host) {
            super(host, android.R.style.Theme_Material_NoActionBar);
            this.host = host;
        }

        private AuroraTokens.BrandSpec brand() {
            return new AuroraTokens.BrandSpec(
                    "YouTube TV X0R",
                    "Android TV Cobalt Ultimate Suite",
                    BuildConfig.BUNDLE_VERSION,
                    AuroraHubChrome.resolveHostVersion(host),
                    Color.parseColor("#FF0033"),
                    Color.parseColor("#FF5252"),
                    Color.parseColor("#FFAB40"),
                    "https://github.com/k4z3x0r/kazexor-patches",
                    new String[]{
                            "Aurora X0R v3.5 Engine (5-Mode Theme Studio, 53 Global Languages, RTL & Support Center)",
                            "18 non-root patches for YouTube for Android TV 8.03.x: Cobalt JS AdBlock, SponsorBlock, Shorts Filter, PiP, OLED Pixel Shift, Night Audio & Sleep Timer",
                            "GPL-3.0 credits: BIRDY141/Birdy-Patches, KyVexo/farotv-patches, ajstrick81/morphe-androidtv-patches, ysamjo/morphe-patches & semicoloncolonel/tv-morphe-patches"
                    }
            );
        }

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            root = new LinearLayout(host);
            root.setOrientation(LinearLayout.VERTICAL);
            AuroraMotion.applySafeSystemBarInsets(root, 0, 0, 0, 680);
            setContentView(root);
            rebuildUi();
        }

        public void rebuildUi() {
            AuroraConfig cfg = AuroraConfig.load(host);
            AuroraTokens.AuroraPalette pal = AuroraTokens.resolve(host, cfg, brand());
            Window w = getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(pal.bgTop));
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                AuroraMotion.applyWindowChrome(w, pal, cfg);
            }
            if (AuroraConfig.hasLanguageModeStored(host)) {
                YouTubeTvCore.setLanguage(AuroraConfig.getLanguageMode(host));
            }
            AuroraI18n.applyLayoutDirection(root, AuroraI18n.resolveForAurora(host, YouTubeTvCore.isVi()));
            root.setBackground(AuroraGraphics.makeCanvasBackground(pal));
            root.removeAllViews();

            ScrollView sv = new ScrollView(host);
            sv.setFillViewport(true);
            LinearLayout body = new LinearLayout(host);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(18), dp(12), dp(18), dp(28));
            sv.addView(body);

            View hero = AuroraHubChrome.buildHeroDashboard(
                    host, brand(), cfg, pal,
                    YouTubeTvCore.getActiveCount(), YouTubeTvCore.getAppliedCount(),
                    YouTubeTvCore.isVi(), this::rebuildUi, this::dismiss);
            body.addView(hero);

            LinearLayout quick = new LinearLayout(host);
            quick.setOrientation(LinearLayout.HORIZONTAL);
            quick.setPadding(0, dp(8), 0, dp(8));
            quick.addView(AuroraComponents.makeChip(host, pal,
                    "Aa " + AuroraI18n.chipLabel(YouTubeTvCore.getLanguage()), false, pal.accentSecondary, v ->
                            AuroraLanguagePickerDialog.show(host, brand(), YouTubeTvCore.getLanguage(), ch -> {
                                YouTubeTvCore.setLanguage(ch);
                                rebuildUi();
                            })));
            long sleepRemSec = YouTubeTvWaveVHelpers.getSleepRemainingSeconds(System.currentTimeMillis());
            String sleepChipLabel = sleepRemSec > 0L
                    ? YouTubeTvCore.t("Sleep " + ((sleepRemSec + 59) / 60) + "m", "Ngủ " + ((sleepRemSec + 59) / 60) + "p")
                    : YouTubeTvCore.t("Sleep Timer", "Hẹn giờ ngủ");
            if (YouTubeTvCore.isApplied(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT)) {
                quick.addView(AuroraComponents.makeChip(host, pal, sleepChipLabel, sleepRemSec > 0L, pal.accent, v ->
                        YouTubeTvCore.showSleepTimerDialog(host, this::rebuildUi)));
            }
            quick.addView(AuroraComponents.makeChip(host, pal,
                    YouTubeTvCore.t("Hook Hits", "Thống kê"), false, pal.accentTertiary, v ->
                            new AlertDialog.Builder(host).setTitle("YouTube TV X0R").setMessage(YouTubeTvCore.formatHits())
                                    .setPositiveButton("OK", null).show()));
            body.addView(quick);

            for (YouTubeTvCore.Feature f : YouTubeTvCore.Feature.values()) {
                if (!YouTubeTvCore.isApplied(f)) continue;
                LinearLayout card = new LinearLayout(host);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setFocusable(true);
                card.setBackground(AuroraGraphics.makeGlassCard(host, pal, false, false, 0));
                card.setPadding(dp(14), dp(12), dp(14), dp(12));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(8);
                card.setLayoutParams(clp);

                LinearLayout txts = new LinearLayout(host);
                txts.setOrientation(LinearLayout.VERTICAL);
                TextView tv = new TextView(host);
                tv.setText(f.title()); tv.setTextColor(pal.textPrimary); tv.setTypeface(Typeface.DEFAULT_BOLD); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                txts.addView(tv);
                TextView dv = new TextView(host);
                dv.setText(f.desc()); dv.setTextColor(pal.textSecondary); dv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                txts.addView(dv);
                card.addView(txts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (f.buildTimeOnly) {
                    TextView tag = new TextView(host);
                    tag.setText(YouTubeTvCore.t("APPLIED", "ĐÃ VÁ"));
                    tag.setTextColor(pal.success);
                    tag.setTypeface(Typeface.DEFAULT_BOLD);
                    card.addView(tag);
                } else {
                    AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, pal, YouTubeTvCore.isToggledOn(f));
                    sw.setOnCheckedChangeListener((b, c) -> { YouTubeTvCore.setEnabled(f, c); rebuildUi(); });
                    card.setOnClickListener(v -> sw.toggle());
                    card.addView(sw);
                }
                body.addView(card);
            }
            root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        private int dp(int v) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics()));
        }
    }
}
