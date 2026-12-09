// extensions/youtubekids/src/main/java/app/zaxor/extension/youtubekids/YouTubeKidsSettingsActivity.java
// Java / Android API 26+ / Host Activity & Aurora X0R v3.5 Control Hub for YouTube Kids X0R

package app.zaxor.extension.youtubekids;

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
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class YouTubeKidsSettingsActivity extends Activity {

    private YouTubeKidsSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        YouTubeKidsCore.init(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new YouTubeKidsSettingsDialog(this);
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

    public static final class YouTubeKidsSettingsDialog extends Dialog {
        private final Activity host;
        private LinearLayout root;

        public YouTubeKidsSettingsDialog(Activity host) {
            super(host, android.R.style.Theme_Material_NoActionBar);
            this.host = host;
        }

        private AuroraTokens.BrandSpec brand() {
            return new AuroraTokens.BrandSpec(
                    "YouTube Kids X0R",
                    "Ad-Free & Parent Safe Suite",
                    BuildConfig.BUNDLE_VERSION,
                    AuroraHubChrome.resolveHostVersion(host),
                    Color.parseColor("#FF0000"),
                    Color.parseColor("#FF6D00"),
                    Color.parseColor("#FFD600"),
                    "https://github.com/k4z3x0r/kazexor-patches",
                    new String[]{
                            "Aurora X0R v3.5 Engine (5-Mode Theme Studio, 53 Global Languages, RTL & Support Center)",
                            "18 non-root patches for YouTube Kids 11.47.542: Ad-Free Video, Privacy Tracking Filter, GMS Resilience, Bedtime Dimmer, Safe Volume & Break Guard",
                            "GPL-3.0 credits: JoFSlash/morphe-patches, titaniumgui/yt-kids-morphe-patches & MorpheApp"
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
                YouTubeKidsCore.setLanguage(AuroraConfig.getLanguageMode(host));
            }
            AuroraI18n.applyLayoutDirection(root, AuroraI18n.resolveForAurora(host, YouTubeKidsCore.isVi()));
            root.setBackground(AuroraGraphics.makeCanvasBackground(pal));
            root.removeAllViews();

            ScrollView sv = new ScrollView(host);
            sv.setFillViewport(true);
            LinearLayout body = new LinearLayout(host);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(14), dp(10), dp(14), dp(28));
            sv.addView(body);

            View hero = AuroraHubChrome.buildHeroDashboard(
                    host, brand(), cfg, pal,
                    YouTubeKidsCore.getActiveCount(), YouTubeKidsCore.getAppliedCount(),
                    YouTubeKidsCore.isVi(), this::rebuildUi, this::dismiss);
            body.addView(hero);

            // Language + Dimmer + Watch Time + Hook Hits Quick Row
            HorizontalScrollView quickScroll = new HorizontalScrollView(host);
            quickScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout quick = new LinearLayout(host);
            quick.setOrientation(LinearLayout.HORIZONTAL);
            quick.setPadding(0, dp(8), 0, dp(8));
            quick.addView(AuroraComponents.makeChip(host, pal,
                    "Aa " + AuroraI18n.chipLabel(YouTubeKidsCore.getLanguage()), false, pal.accentSecondary, v ->
                            AuroraLanguagePickerDialog.show(host, brand(), YouTubeKidsCore.getLanguage(), ch -> {
                                YouTubeKidsCore.setLanguage(ch);
                                rebuildUi();
                            })));
            quick.addView(AuroraComponents.makeChip(host, pal,
                    YouTubeKidsCore.t("Night Dimmer " + YouTubeKidsCore.getDimmerLevel() + "%", "Dịu mắt " + YouTubeKidsCore.getDimmerLevel() + "%"),
                    false, pal.accent, v -> openDimmerDialog()));
            if (YouTubeKidsCore.isApplied(YouTubeKidsCore.Feature.LOCAL_WATCH_TIME_SUMMARY)) {
                int todayMin = YouTubeKidsWaveVHelpers.getDailyWatchMinutes(YouTubeKidsWaveVHelpers.getTodayDateKey());
                quick.addView(AuroraComponents.makeChip(host, pal,
                        YouTubeKidsCore.t("Watch Time " + todayMin + "m", "Thời lượng " + todayMin + "p"),
                        false, pal.accentSecondary, v -> YouTubeKidsCore.openWatchTimeSummaryDialog(host)));
            }
            quick.addView(AuroraComponents.makeChip(host, pal,
                    YouTubeKidsCore.t("Hook Hits", "Thống kê"), false, pal.accentTertiary, v ->
                            new AlertDialog.Builder(host).setTitle("YouTube Kids X0R").setMessage(YouTubeKidsCore.formatHits())
                                    .setPositiveButton("OK", null).show()));
            quickScroll.addView(quick);
            body.addView(quickScroll);

            for (YouTubeKidsCore.Feature f : YouTubeKidsCore.Feature.values()) {
                if (!YouTubeKidsCore.isApplied(f)) continue;
                LinearLayout card = new LinearLayout(host);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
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
                    tag.setText(YouTubeKidsCore.t("APPLIED", "ĐÃ VÁ"));
                    tag.setTextColor(pal.success);
                    tag.setTypeface(Typeface.DEFAULT_BOLD);
                    card.addView(tag);
                } else {
                    AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, pal, YouTubeKidsCore.isToggledOn(f));
                    sw.setOnCheckedChangeListener((b, c) -> { YouTubeKidsCore.setEnabled(f, c); rebuildUi(); });
                    card.setOnClickListener(v -> sw.toggle());
                    card.addView(sw);
                }
                body.addView(card);
            }
            root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        private void openDimmerDialog() {
            SeekBar sb = new SeekBar(host);
            sb.setMax(65);
            sb.setProgress(YouTubeKidsCore.getDimmerLevel());
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int p, boolean u) { YouTubeKidsCore.setDimmerLevel(p); }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
            new AlertDialog.Builder(host)
                    .setTitle(YouTubeKidsCore.t("OLED Night Dimmer", "Lọc dịu mắt ban đêm"))
                    .setView(sb)
                    .setPositiveButton("OK", (d, w) -> rebuildUi())
                    .show();
        }

        private int dp(int v) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics()));
        }
    }
}
