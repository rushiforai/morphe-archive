// extensions/remini/src/main/java/app/zaxor/extension/remini/ReminiSettingsDialog.java
package app.zaxor.extension.remini;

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
public final class ReminiSettingsDialog extends Dialog {
    private static final int ACCENT_1 = Color.parseColor("#E11D48");
    private static final int ACCENT_2 = Color.parseColor("#FB7185");
    private static final int ACCENT_3 = Color.parseColor("#F43F5E");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout heroHolder;

    public ReminiSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec brandSpec() {
        return new AuroraTokens.BrandSpec(
                "Remini X0R",
                "Ad/Mediation Privacy, EXIF Guard & Render Keep-Awake Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_1, ACCENT_2, ACCENT_3,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v4.0 UI Engine (5-Mode Theme Studio, Follow System, 96 Global Languages, 9 RTL & Support Center)",
                        "9 strictly non-entitlement zero-R8 patches for Remini 3.7.1481+: AdMob/AppLovin guard, Adjust/AppsFlyer/Firebase opt-out, Screenshot callback guard, ACCESS_MEDIA_LOCATION EXIF strip, OLED/120Hz+ & Clone",
                        "Strict Policy: Unlock Premium (isFreeUser) and paid AI quota bypasses are strictly EXCLUDED"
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
            if (!gl.equals(ReminiSettings.getLanguage())) ReminiSettings.setLanguage(gl);
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, ReminiI18n.isVietnamese()));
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

        if (ReminiLogger.isSafeModeActive()) {
            LinearLayout card = makeCard(aurora.danger);
            TextView tv = new TextView(host);
            tv.setText(ReminiI18n.t("CrashGuard Safe Mode Active", "Chế độ An toàn CrashGuard đang bật"));
            tv.setTextColor(aurora.textPrimary);
            card.addView(tv);
            card.addView(AuroraComponents.makeButton(host, aurora, ReminiI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
                ReminiLogger.clearSafeMode(); rebuildUi();
            }));
            body.addView(card);
        }

        LinearLayout mp = makeCard(0);
        mp.setOrientation(LinearLayout.HORIZONTAL);
        mp.setGravity(Gravity.CENTER_VERTICAL);
        TextView mpTxt = new TextView(host);
        mpTxt.setText(ReminiI18n.t("Master Pause (Bypass all hooks)", "Tạm dừng toàn bộ hook"));
        mpTxt.setTextColor(aurora.textPrimary);
        mpTxt.setTypeface(Typeface.DEFAULT_BOLD);
        mp.addView(mpTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch mpSw = new AuroraComponents.AuroraSwitch(host, aurora, ReminiSettings.isMasterPaused());
        mpSw.setOnCheckedChangeListener((b, c) -> {
            ReminiSettings.setMasterPaused(c); rebuildHero(); ReminiRuntime.refreshActiveWindow();
        });
        mp.addView(mpSw);
        body.addView(mp);

        LinearLayout tools = new LinearLayout(host);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.addView(AuroraComponents.makeButton(host, aurora, ReminiI18n.t("OLED & 120Hz+", "OLED & 120Hz+"), 1, v -> showDisplayDialog()));
        tools.addView(AuroraComponents.makeButton(host, aurora, ReminiI18n.t("Diagnostics", "Chẩn đoán"), 1, v -> {
            ReminiRuntime.copySensitiveToClipboard(host, "Remini X0R Diagnostics", ReminiLogger.dumpDiagnostics());
            Toast.makeText(host, ReminiI18n.t("Copied redacted diagnostics", "Đã chép nhật ký"), Toast.LENGTH_SHORT).show();
        }));
        tools.addView(AuroraComponents.makeButton(host, aurora, ReminiI18n.t("About", "Thông tin"), 1, v ->
                AuroraAboutDialog.show(host, brandSpec(), ReminiSettings.getActiveFeatureCount(), ReminiSettings.getAppliedCount(), ReminiI18n.isVietnamese())));
        body.addView(tools);

        for (ReminiPatchFeature f : ReminiPatchFeature.values()) {
            boolean applied = ReminiSettings.isApplied(f);
            LinearLayout card = makeCard(0);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout col = new LinearLayout(host);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(host);
            t.setText(ReminiI18n.t(f.titleEn, f.titleVi) + (applied ? "" : " [Not Patched]"));
            t.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            col.addView(t);
            TextView d = new TextView(host);
            d.setText(ReminiI18n.t(f.descEn, f.descVi));
            d.setTextColor(aurora.textSecondary);
            d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            col.addView(d);
            card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (applied && !f.buildTimeOnly) {
                AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, ReminiSettings.isFeatureToggledOn(f));
                sw.setOnCheckedChangeListener((b, c) -> {
                    ReminiSettings.setFeatureEnabled(f, c); rebuildHero(); ReminiRuntime.refreshActiveWindow();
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
                ReminiSettings.getActiveFeatureCount(), ReminiSettings.getAppliedCount(),
                ReminiI18n.isVietnamese(), this::rebuildUi, this::dismiss));
    }

    private void showDisplayDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));
        final TextView lbl = new TextView(host);
        lbl.setText(ReminiI18n.t("OLED Dimmer: ", "Lọc OLED: ") + ReminiSettings.getDimmerLevel() + "%");
        box.addView(lbl);
        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(ReminiSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int p, boolean u) {
                lbl.setText(ReminiI18n.t("OLED Dimmer: ", "Lọc OLED: ") + p + "%");
                if (u) { ReminiSettings.setDimmerLevel(p); ReminiRuntime.refreshActiveWindow(); }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(sb);
        CheckBox awake = new CheckBox(host);
        awake.setText(ReminiI18n.t("Keep screen awake during exports", "Giữ màn hình sáng khi xuất file"));
        awake.setChecked(ReminiSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> { ReminiSettings.setKeepAwakeEnabled(c); ReminiRuntime.refreshActiveWindow(); });
        box.addView(awake);
        new AlertDialog.Builder(host)
                .setTitle(ReminiI18n.t("Display Comfort", "Hiển thị dịu mắt"))
                .setView(box)
                .setPositiveButton(ReminiI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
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
