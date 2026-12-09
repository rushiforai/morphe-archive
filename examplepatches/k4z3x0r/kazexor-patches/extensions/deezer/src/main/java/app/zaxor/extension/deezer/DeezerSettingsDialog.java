// extensions/deezer/src/main/java/app/zaxor/extension/deezer/DeezerSettingsDialog.java
package app.zaxor.extension.deezer;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class DeezerSettingsDialog extends Dialog {
    private static final int ACCENT_1 = Color.parseColor("#A238FF");
    private static final int ACCENT_2 = Color.parseColor("#FF2E93");
    private static final int ACCENT_3 = Color.parseColor("#00E5FF");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout heroHolder;

    public DeezerSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec brandSpec() {
        return new AuroraTokens.BrandSpec(
                "Deezer X0R",
                "Zero-Tracking, Clean Privacy & Comfort Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_1, ACCENT_2, ACCENT_3,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v4.0 UI Engine (5-Mode Theme Studio, Follow System, 96 Global Languages, 9 RTL & Support Center)",
                        "9 strictly non-entitlement non-root patches for Deezer: Adjust/Braze/Firebase/AdMob/AdServices/Facebook AutoLog tracking block, opt-in Unison session bridge, Screenshot flag strip, Display Comfort & Clone",
                        "Strict Policy: Paid streaming, paywall removal, and offline download entitlement bypasses are strictly EXCLUDED",
                        "GPL-3.0 credits: johninnld/nl-morphe-patches & LuckyTheCookie/unison-morphe-patches"
                }
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, brandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        }
        rootContainer = new LinearLayout(host);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        AuroraMotion.applySafeSystemBarInsets(rootContainer, 0, 0, 0, 680);
        setContentView(rootContainer);
        rebuildUi();
    }

    public void rebuildUi() {
        if (rootContainer == null) return;
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, brandSpec());
        Window w = getWindow();
        if (w != null) AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String gl = AuroraConfig.getLanguageMode(host);
            if (!gl.equals(DeezerSettings.getLanguage())) DeezerSettings.setLanguage(gl);
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, DeezerI18n.isVietnamese()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(10), dp(14), dp(28));
        scroll.addView(body);

        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHero();
        body.addView(heroHolder);

        if (DeezerLogger.isSafeModeActive()) {
            LinearLayout card = makeCard(aurora.danger);
            TextView tv = new TextView(host);
            tv.setText(DeezerI18n.t("CrashGuard Safe Mode Active", "Chế độ An toàn CrashGuard đang bật"));
            tv.setTextColor(aurora.textPrimary);
            card.addView(tv);
            card.addView(AuroraComponents.makeButton(host, aurora, DeezerI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
                DeezerLogger.clearSafeMode(); rebuildUi();
            }));
            body.addView(card);
        }

        LinearLayout mp = makeCard(0);
        mp.setOrientation(LinearLayout.HORIZONTAL);
        mp.setGravity(Gravity.CENTER_VERTICAL);
        TextView mpTxt = new TextView(host);
        mpTxt.setText(DeezerI18n.t("Master Pause (Bypass all hooks)", "Tạm dừng toàn bộ hook"));
        mpTxt.setTextColor(aurora.textPrimary);
        mpTxt.setTypeface(Typeface.DEFAULT_BOLD);
        mp.addView(mpTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch mpSw = new AuroraComponents.AuroraSwitch(host, aurora, DeezerSettings.isMasterPaused());
        mpSw.setOnCheckedChangeListener((b, c) -> {
            DeezerSettings.setMasterPaused(c); rebuildHero(); DeezerRuntime.refreshActiveWindow();
        });
        mp.addView(mpSw);
        body.addView(mp);

        LinearLayout tools = new LinearLayout(host);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.addView(AuroraComponents.makeButton(host, aurora, DeezerI18n.t("OLED & 120Hz+", "OLED & 120Hz+"), 1, v -> showDisplayDialog()));
        tools.addView(AuroraComponents.makeButton(host, aurora, DeezerI18n.t("Diagnostics", "Chẩn đoán"), 1, v -> {
            DeezerRuntime.copySensitiveToClipboard(host, "Deezer X0R Diagnostics", DeezerLogger.dumpDiagnostics());
            Toast.makeText(host, DeezerI18n.t("Copied redacted diagnostics", "Đã chép nhật ký"), Toast.LENGTH_SHORT).show();
        }));
        tools.addView(AuroraComponents.makeButton(host, aurora, DeezerI18n.t("About", "Thông tin"), 1, v ->
                AuroraAboutDialog.show(host, brandSpec(), DeezerSettings.getActiveFeatureCount(), DeezerSettings.getAppliedCount(), DeezerI18n.isVietnamese())));
        body.addView(tools);

        for (DeezerPatchFeature f : DeezerPatchFeature.values()) {
            boolean applied = DeezerSettings.isApplied(f);
            LinearLayout card = makeCard(0);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout col = new LinearLayout(host);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(host);
            t.setText(DeezerI18n.t(f.titleEn, f.titleVi) + (applied ? "" : " [Not Patched]"));
            t.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            col.addView(t);
            TextView d = new TextView(host);
            d.setText(DeezerI18n.t(f.descEn, f.descVi));
            d.setTextColor(aurora.textSecondary);
            d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            col.addView(d);
            card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (applied && !f.buildTimeOnly) {
                AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, DeezerSettings.isFeatureToggledOn(f));
                sw.setOnCheckedChangeListener((b, c) -> {
                    DeezerSettings.setFeatureEnabled(f, c); rebuildHero(); DeezerRuntime.refreshActiveWindow();
                });
                card.setOnClickListener(v -> sw.toggle());
                card.addView(sw);
            }
            body.addView(card);
        }

        rootContainer.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void rebuildHero() {
        heroHolder.removeAllViews();
        heroHolder.addView(AuroraHubChrome.buildHeroDashboard(
                host, brandSpec(), auroraConfig, aurora,
                DeezerSettings.getActiveFeatureCount(), DeezerSettings.getAppliedCount(),
                DeezerI18n.isVietnamese(), this::rebuildUi, this::dismiss));
    }

    private void showDisplayDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));
        final TextView lbl = new TextView(host);
        lbl.setText(DeezerI18n.t("OLED Dimmer: ", "Lọc OLED: ") + DeezerSettings.getDimmerLevel() + "%");
        box.addView(lbl);
        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(DeezerSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int p, boolean u) {
                lbl.setText(DeezerI18n.t("OLED Dimmer: ", "Lọc OLED: ") + p + "%");
                if (u) { DeezerSettings.setDimmerLevel(p); DeezerRuntime.refreshActiveWindow(); }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(sb);
        CheckBox awake = new CheckBox(host);
        awake.setText(DeezerI18n.t("Keep screen awake", "Giữ màn hình sáng"));
        awake.setChecked(DeezerSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> { DeezerSettings.setKeepAwakeEnabled(c); DeezerRuntime.refreshActiveWindow(); });
        box.addView(awake);
        new AlertDialog.Builder(host)
                .setTitle(DeezerI18n.t("Display Comfort", "Hiển thị dịu mắt"))
                .setView(box)
                .setPositiveButton(DeezerI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
                .show();
    }

    private LinearLayout makeCard(int borderOverride) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, borderOverride != 0, false, borderOverride));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4); lp.bottomMargin = dp(4);
        card.setLayoutParams(lp);
        return card;
    }

    private int dp(int v) { return Math.round(v * host.getResources().getDisplayMetrics().density); }
}
