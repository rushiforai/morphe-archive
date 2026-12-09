// extensions/subwaysurfers/src/main/java/app/zaxor/extension/subwaysurfers/SubwaySurfersSettingsActivity.java
// Java / Android API 26+ / Host Activity & Aurora X0R v4.0 Control Hub for Subway Surfers X0R

package app.zaxor.extension.subwaysurfers;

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
import android.widget.SeekBar;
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
public final class SubwaySurfersSettingsActivity extends Activity {

    private SubwaySurfersSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SubwaySurfersCore.init(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new SubwaySurfersSettingsDialog(this);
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

    public static final class SubwaySurfersSettingsDialog extends Dialog {
        private final Activity host;
        private LinearLayout root;

        public SubwaySurfersSettingsDialog(Activity host) {
            super(host, android.R.style.Theme_Material_NoActionBar);
            this.host = host;
        }

        private AuroraTokens.BrandSpec brand() {
            return new AuroraTokens.BrandSpec(
                    "Subway Surfers X0R",
                    "Clean Ad-Free, 120Hz & Privacy Suite",
                    BuildConfig.BUNDLE_VERSION,
                    AuroraHubChrome.resolveHostVersion(host),
                    Color.parseColor("#00B0FF"),
                    Color.parseColor("#FFD600"),
                    Color.parseColor("#FF5252"),
                    "https://github.com/k4z3x0r/kazexor-patches",
                    new String[]{
                            "Aurora X0R v4.0 Engine (5-Mode Theme Studio, 96 Global Languages, 9 RTL & Support Center)",
                            "10 clean-room non-root patches for Subway Surfers 3.71–3.72: Multi-SDK Ad Blocker, Telemetry Shield, 120Hz Mode & Android Auto",
                            "100% original KazeXor clean-room implementation (zero cheats, zero NOASSERTION upstream code)"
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
                SubwaySurfersCore.setLanguage(AuroraConfig.getLanguageMode(host));
            }
            AuroraI18n.applyLayoutDirection(root, AuroraI18n.resolveForAurora(host, SubwaySurfersCore.isVi()));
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
                    SubwaySurfersCore.getActiveCount(), SubwaySurfersCore.getAppliedCount(),
                    SubwaySurfersCore.isVi(), this::rebuildUi, this::dismiss);
            body.addView(hero);

            LinearLayout quick = new LinearLayout(host);
            quick.setOrientation(LinearLayout.HORIZONTAL);
            quick.setPadding(0, dp(8), 0, dp(8));
            quick.addView(AuroraComponents.makeChip(host, pal,
                    "Aa " + AuroraI18n.chipLabel(SubwaySurfersCore.getLanguage()), false, pal.accentSecondary, v ->
                            AuroraLanguagePickerDialog.show(host, brand(), SubwaySurfersCore.getLanguage(), ch -> {
                                SubwaySurfersCore.setLanguage(ch);
                                rebuildUi();
                            })));
            quick.addView(AuroraComponents.makeChip(host, pal,
                    SubwaySurfersCore.t("Night Dimmer " + SubwaySurfersCore.getDimmerLevel() + "%", "Dịu mắt " + SubwaySurfersCore.getDimmerLevel() + "%"),
                    false, pal.accent, v -> openDimmerDialog()));
            quick.addView(AuroraComponents.makeChip(host, pal,
                    SubwaySurfersCore.t("Hook Hits", "Thống kê"), false, pal.accentTertiary, v ->
                            new AlertDialog.Builder(host).setTitle("Subway Surfers X0R").setMessage(SubwaySurfersCore.formatHits())
                                    .setPositiveButton("OK", null).show()));
            body.addView(quick);

            for (SubwaySurfersCore.Feature f : SubwaySurfersCore.Feature.values()) {
                if (!SubwaySurfersCore.isApplied(f)) continue;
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
                tv.setText(f.title());
                tv.setTextColor(pal.textPrimary);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                txts.addView(tv);
                TextView dv = new TextView(host);
                dv.setText(f.desc());
                dv.setTextColor(pal.textSecondary);
                dv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                txts.addView(dv);
                card.addView(txts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (f.buildTimeOnly) {
                    TextView tag = new TextView(host);
                    tag.setText(SubwaySurfersCore.t("APPLIED", "ĐÃ VÁ"));
                    tag.setTextColor(pal.success);
                    tag.setTypeface(Typeface.DEFAULT_BOLD);
                    card.addView(tag);
                } else {
                    AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, pal, SubwaySurfersCore.isToggledOn(f));
                    sw.setOnCheckedChangeListener((b, c) -> { SubwaySurfersCore.setEnabled(f, c); rebuildUi(); });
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
            sb.setProgress(SubwaySurfersCore.getDimmerLevel());
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int p, boolean u) { SubwaySurfersCore.setDimmerLevel(p); }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
            new AlertDialog.Builder(host)
                    .setTitle(SubwaySurfersCore.t("OLED Night Dimmer", "Lọc dịu mắt ban đêm"))
                    .setView(sb)
                    .setPositiveButton("OK", (d, w) -> rebuildUi())
                    .show();
        }

        private int dp(int v) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics()));
        }
    }
}
