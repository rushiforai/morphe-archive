// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteSettingsDialog.java
package app.zaxor.extension.tiktoklite;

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
import android.view.WindowManager;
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
public final class TikTokLiteSettingsDialog extends Dialog {
    private static final int ACCENT_PINK = Color.parseColor("#FE2C55");
    private static final int ACCENT_CYAN = Color.parseColor("#25F4EE");
    private static final int ACCENT_ROSE = Color.parseColor("#FF4F79");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout heroHolder;

    public TikTokLiteSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec brandSpec() {
        return new AuroraTokens.BrandSpec(
                "TikTok Lite X0R",
                "Zero-Ad Feed, Playback & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_PINK, ACCENT_CYAN, ACCENT_ROSE,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v4.0 UI Engine (5-Mode Theme Studio, Follow System, 96 Global Languages, 9 RTL & Support Center)",
                        "14 verified zero-R8 non-root patches for TikTok Lite 48.1+: Ad Filter, Clean Share Links, Stop Looping, Exact Counts, Seekbar, Clean Download & Side-by-Side Clone",
                        "GPL-3.0 credits: KyVexo/tiktok-lite-patches & SysAdminDoc/HushFeed"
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
            if (!gl.equals(TikTokLiteSettings.getLanguage())) TikTokLiteSettings.setLanguage(gl);
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, TikTokLiteI18n.isVietnamese()));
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

        if (TikTokLiteLogger.isSafeModeActive()) {
            LinearLayout card = makeCard(aurora.danger);
            TextView tv = new TextView(host);
            tv.setText(TikTokLiteI18n.t("CrashGuard Safe Mode Active", "Chế độ An toàn CrashGuard đang bật"));
            tv.setTextColor(aurora.textPrimary);
            card.addView(tv);
            card.addView(AuroraComponents.makeButton(host, aurora, TikTokLiteI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
                TikTokLiteLogger.clearSafeMode(); rebuildUi();
            }));
            body.addView(card);
        }

        // Master Pause
        LinearLayout mp = makeCard(0);
        mp.setOrientation(LinearLayout.HORIZONTAL);
        mp.setGravity(Gravity.CENTER_VERTICAL);
        TextView mpTxt = new TextView(host);
        mpTxt.setText(TikTokLiteI18n.t("Master Pause (Bypass all hooks)", "Tạm dừng toàn bộ hook"));
        mpTxt.setTextColor(aurora.textPrimary);
        mpTxt.setTypeface(Typeface.DEFAULT_BOLD);
        mp.addView(mpTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch mpSw = new AuroraComponents.AuroraSwitch(host, aurora, TikTokLiteSettings.isMasterPaused());
        mpSw.setOnCheckedChangeListener((b, c) -> {
            TikTokLiteSettings.setMasterPaused(c); rebuildHero(); TikTokLiteRuntime.refreshActiveWindow();
        });
        mp.addView(mpSw);
        body.addView(mp);

        // Quick tools row
        LinearLayout tools = new LinearLayout(host);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.addView(AuroraComponents.makeButton(host, aurora, TikTokLiteI18n.t("OLED & 120Hz+", "OLED & 120Hz+"), 1, v -> showDisplayDialog()));
        tools.addView(AuroraComponents.makeButton(host, aurora, TikTokLiteI18n.t("Diagnostics", "Chẩn đoán"), 1, v -> {
            String d = TikTokLiteLogger.dumpDiagnostics();
            TikTokLiteRuntime.copySensitiveToClipboard(host, "TikTok Lite X0R Diagnostics", d);
            Toast.makeText(host, TikTokLiteI18n.t("Copied redacted diagnostics", "Đã chép nhật ký"), Toast.LENGTH_SHORT).show();
        }));
        tools.addView(AuroraComponents.makeButton(host, aurora, TikTokLiteI18n.t("About", "Thông tin"), 1, v ->
                AuroraAboutDialog.show(host, brandSpec(), TikTokLiteSettings.getActiveFeatureCount(), TikTokLiteSettings.getAppliedCount(), TikTokLiteI18n.isVietnamese())));
        body.addView(tools);

        for (TikTokLitePatchFeature f : TikTokLitePatchFeature.values()) {
            boolean applied = TikTokLiteSettings.isApplied(f);
            LinearLayout card = makeCard(0);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout col = new LinearLayout(host);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(host);
            t.setText(TikTokLiteI18n.t(f.titleEn, f.titleVi) + (applied ? "" : " [Not Patched]"));
            t.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            col.addView(t);
            TextView d = new TextView(host);
            d.setText(TikTokLiteI18n.t(f.descEn, f.descVi));
            d.setTextColor(aurora.textSecondary);
            d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            col.addView(d);
            card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (applied && !f.buildTimeOnly) {
                AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, TikTokLiteSettings.isFeatureToggledOn(f));
                sw.setOnCheckedChangeListener((b, c) -> {
                    TikTokLiteSettings.setFeatureEnabled(f, c); rebuildHero(); TikTokLiteRuntime.refreshActiveWindow();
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
                TikTokLiteSettings.getActiveFeatureCount(), TikTokLiteSettings.getAppliedCount(),
                TikTokLiteI18n.isVietnamese(), this::rebuildUi, this::dismiss));
    }

    private void showDisplayDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));
        final TextView lbl = new TextView(host);
        lbl.setText(TikTokLiteI18n.t("OLED Dimmer: ", "Lọc OLED: ") + TikTokLiteSettings.getDimmerLevel() + "%");
        box.addView(lbl);
        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(TikTokLiteSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int p, boolean u) {
                lbl.setText(TikTokLiteI18n.t("OLED Dimmer: ", "Lọc OLED: ") + p + "%");
                if (u) { TikTokLiteSettings.setDimmerLevel(p); TikTokLiteRuntime.refreshActiveWindow(); }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(sb);
        CheckBox awake = new CheckBox(host);
        awake.setText(TikTokLiteI18n.t("Keep screen awake", "Giữ màn hình sáng"));
        awake.setChecked(TikTokLiteSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> { TikTokLiteSettings.setKeepAwakeEnabled(c); TikTokLiteRuntime.refreshActiveWindow(); });
        box.addView(awake);
        new AlertDialog.Builder(host)
                .setTitle(TikTokLiteI18n.t("Display Comfort", "Hiển thị dịu mắt"))
                .setView(box)
                .setPositiveButton(TikTokLiteI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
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
