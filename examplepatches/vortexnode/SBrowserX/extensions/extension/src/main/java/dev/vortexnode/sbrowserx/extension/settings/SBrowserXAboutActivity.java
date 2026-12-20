package dev.vortexnode.sbrowserx.extension.settings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import dev.vortexnode.sbrowserx.extension.SBrowserXChangelogDialog;
import dev.vortexnode.sbrowserx.extension.SBrowserXHooks;
import dev.vortexnode.sbrowserx.extension.SBrowserXPrefs;
import dev.vortexnode.sbrowserx.extension.SBrowserXStrings;

/**
 * Native One UI 8 "About SBrowserX" screen modeled after Samsung Internet's About screen.
 * Shows current patch version, live GitHub release check status, inline build info card
 * (Samsung Internet base version & package name with tap-to-copy), and branded compact buttons
 * for Update check, GitHub, Telegram, and Morphe patch source.
 */
public final class SBrowserXAboutActivity extends Activity {
    private static final String GITHUB_URL = "https://github.com/vortexnode/SBrowserX";
    private static final String TELEGRAM_URL = "https://t.me/vortex_node";
    private static final String MORPHE_URL = "https://morphe.software/add-source?github=vortexnode/SBrowserX";
    private static final String LATEST_RELEASE_API = "https://api.github.com/repos/vortexnode/SBrowserX/releases/latest";

    private final Handler mMain = new Handler(Looper.getMainLooper());
    private TextView mStatusView;
    private TextView mCheckBtn;
    private String mLatestReleaseUrl = null;
    private boolean mChecking = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SBrowserXPrefs.init(this);

        final boolean night = SBrowserXHooks.isBrowserNightMode(this);
        final boolean amoled = night && SBrowserXPrefs.isAmoledBlackEnabled(this);
        final int bgColor = amoled ? 0xFF000000 : (night ? 0xFF010101 : 0xFFF2F2F7);
        final int btnColor = night ? 0xFF1F1F24 : 0xFFE3E4E9;
        final int textPrimary = night ? 0xFFF5F5F7 : 0xFF141416;
        final int textSecondary = night ? 0xFF9EA2AD : 0xFF6B707C;
        final int accentBlue = SBrowserXHooks.getUiAccentColor(this);

        final String lang = SBrowserXStrings.getAppLang(this);
        final boolean isRu = "ru".equalsIgnoreCase(lang);
        final boolean isUk = "uk".equalsIgnoreCase(lang);

        Window w = getWindow();
        if (w != null) {
            w.setStatusBarColor(bgColor);
            w.setNavigationBarColor(bgColor);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgColor);
        applySystemInsetsPadding(root, dp(16), dp(10), dp(16), dp(24));

        // Top bar: '<' back button only (info card moved cleanly inside screen)
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        android.widget.ImageView backBtn = new android.widget.ImageView(this);
        final float d = getResources().getDisplayMetrics().density;
        backBtn.setImageDrawable(SBrowserXSettingsActivity.createOneUiBackChevron(d, textPrimary));
        backBtn.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        TypedValue backRipple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, backRipple, true);
        if (backRipple.resourceId != 0) backBtn.setBackgroundResource(backRipple.resourceId);
        backBtn.setContentDescription(isRu ? "Назад" : (isUk ? "Назад" : "Back"));
        backBtn.setOnClickListener(v -> finish());
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Center area: Big SBrowserX title + version + update status + subtle inline build info card
        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        TextView tvApp = new TextView(this);
        tvApp.setText("SBrowserX");
        tvApp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34);
        tvApp.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvApp.setTextColor(accentBlue);
        if (Build.VERSION.SDK_INT >= 21) tvApp.setLetterSpacing(-0.02f);
        tvApp.setGravity(Gravity.CENTER);
        center.addView(tvApp);

        TextView tvVer = new TextView(this);
        String verPrefix = isRu ? "Версия " : (isUk ? "Версія " : "Version ");
        tvVer.setText(verPrefix + "v" + SBrowserXChangelogDialog.CURRENT_VERSION);
        tvVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tvVer.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvVer.setTextColor(textPrimary);
        tvVer.setGravity(Gravity.CENTER);
        tvVer.setPadding(0, dp(10), 0, 0);
        center.addView(tvVer);

        mStatusView = new TextView(this);
        mStatusView.setText(isRu ? "Проверяю обновления..." : (isUk ? "Перевіряю оновлення..." : "Checking for updates..."));
        mStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        mStatusView.setTextColor(textSecondary);
        mStatusView.setGravity(Gravity.CENTER);
        mStatusView.setPadding(dp(16), dp(6), dp(16), 0);
        center.addView(mStatusView);

        // Subtle inline build info card (base version & package name, tap to copy)
        String baseVer = "unknown";
        try {
            baseVer = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable ignored) {}
        final String pkgName = getPackageName();
        final String copyText = "SBrowserX v" + SBrowserXChangelogDialog.CURRENT_VERSION
                + "\nSamsung Internet: " + baseVer
                + "\nPackage: " + pkgName;

        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable infoBg = new GradientDrawable();
        infoBg.setColor(night ? 0x14FFFFFF : 0x0A000000);
        infoBg.setCornerRadius(dp(16));
        infoBg.setStroke(Math.max(1, dp(1)), night ? 0x22FFFFFF : 0x14000000);
        infoCard.setBackground(infoBg);
        infoCard.setPadding(dp(18), dp(13), dp(18), dp(13));
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        infoLp.topMargin = dp(22);
        infoLp.leftMargin = dp(24);
        infoLp.rightMargin = dp(24);
        infoCard.setLayoutParams(infoLp);
        infoCard.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("SBrowserX build info", copyText));
                    Toast.makeText(this,
                            isRu ? "Скопировано в буфер обмена"
                                    : (isUk ? "Скопійовано в буфер обміну" : "Copied to clipboard"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable ignored) {}
        });

        infoCard.addView(buildInfoRow(
                isRu ? "База Samsung Internet" : (isUk ? "База Samsung Internet" : "Samsung Internet base"),
                baseVer, night, textSecondary));
        View infoDiv = new View(this);
        infoDiv.setBackgroundColor(night ? 0x18FFFFFF : 0x12000000);
        LinearLayout.LayoutParams idlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        idlp.topMargin = dp(7);
        idlp.bottomMargin = dp(7);
        infoCard.addView(infoDiv, idlp);
        infoCard.addView(buildInfoRow(
                isRu ? "Пакет" : (isUk ? "Пакет" : "Package"),
                pkgName, night, textSecondary));
        center.addView(infoCard);

        LinearLayout.LayoutParams centerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        centerLp.bottomMargin = dp(28);
        root.addView(center, centerLp);

        // Bottom compact rounded buttons
        LinearLayout btnStack = new LinearLayout(this);
        btnStack.setOrientation(LinearLayout.VERTICAL);
        btnStack.setGravity(Gravity.CENTER_HORIZONTAL);
        btnStack.setPadding(dp(24), 0, dp(24), dp(18));

        mCheckBtn = buildRoundedButton(
                isRu ? "Проверить обновления" : (isUk ? "Перевірити оновлення" : "Check for updates"),
                btnColor, 0x00000000, accentBlue, v -> {
                    if (mLatestReleaseUrl != null) {
                        openUrl(mLatestReleaseUrl, bgColor);
                    } else {
                        checkUpdatesAsync(isRu, isUk, accentBlue, textSecondary);
                    }
                });
        LinearLayout.LayoutParams b1lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        b1lp.bottomMargin = dp(12);
        btnStack.addView(mCheckBtn, b1lp);

        // Branded GitHub button (purple)
        TextView ghBtn = buildRoundedButton(
                "GitHub (vortexnode/SBrowserX)",
                night ? 0x308B5CF6 : 0x166D28D9,
                night ? 0x88A78BFA : 0x666D28D9,
                night ? 0xFFA78BFA : 0xFF6D28D9,
                v -> openUrl(GITHUB_URL, bgColor));
        LinearLayout.LayoutParams b2lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        b2lp.bottomMargin = dp(10);
        btnStack.addView(ghBtn, b2lp);

        // Branded Telegram button (blue)
        TextView tgBtn = buildRoundedButton(
                "Telegram (@vortex_node)",
                night ? 0x2E26A5E4 : 0x1626A5E4,
                night ? 0x8838BDF8 : 0x660284C7,
                night ? 0xFF38BDF8 : 0xFF0284C7,
                v -> openUrl(TELEGRAM_URL, bgColor));
        LinearLayout.LayoutParams b3lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        b3lp.bottomMargin = dp(10);
        btnStack.addView(tgBtn, b3lp);

        // Branded Morphe button (emerald/teal)
        TextView morpheBtn = buildRoundedButton(
                isRu ? "Источник патчей для Morphe" : (isUk ? "Джерело патчів для Morphe" : "Morphe patch source"),
                night ? 0x2E10B981 : 0x16059669,
                night ? 0x8834D399 : 0x66059669,
                night ? 0xFF34D399 : 0xFF059669,
                v -> openUrl(MORPHE_URL, bgColor));
        btnStack.addView(morpheBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(btnStack, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
        SBrowserXHooks.applySettingsSystemBars(this, bgColor, night);
        checkUpdatesAsync(isRu, isUk, accentBlue, textSecondary);
    }

    private LinearLayout buildInfoRow(String label, String value, boolean night, int textSecondary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvL = new TextView(this);
        tvL.setText(label);
        tvL.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvL.setTextColor(textSecondary);
        row.addView(tvL, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvV = new TextView(this);
        tvV.setText(value);
        tvV.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvV.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvV.setTextColor(night ? 0xFFF3F4F6 : 0xFF1F2937);
        tvV.setGravity(Gravity.END);
        tvV.setPadding(dp(8), 0, 0, 0);
        row.addView(tvV);
        return row;
    }

    private TextView buildRoundedButton(String text, int bgColor, int strokeColor, int textColor, View.OnClickListener onClick) {
        TextView btn = new TextView(this);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(20), dp(13), dp(20), dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(26));
        if (strokeColor != 0) {
            bg.setStroke(Math.max(1, dp(1)), strokeColor);
        }
        btn.setBackground(bg);
        btn.setOnClickListener(onClick);
        return btn;
    }

    private void checkUpdatesAsync(final boolean isRu, final boolean isUk, final int accentBlue, final int textSecondary) {
        if (mChecking) return;
        mChecking = true;
        mLatestReleaseUrl = null;
        if (mStatusView != null) {
            mStatusView.setTextColor(textSecondary);
            mStatusView.setText(isRu ? "Проверяю обновления..." : (isUk ? "Перевіряю оновлення..." : "Checking for updates..."));
        }
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(LATEST_RELEASE_API).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "SBrowserX-Android");
                int code = conn.getResponseCode();
                if (code == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONObject obj = new JSONObject(sb.toString());
                    final String tag = obj.optString("tag_name", "").trim();
                    final String htmlUrl = obj.optString("html_url", GITHUB_URL + "/releases");
                    final String remoteVer = tag.startsWith("v") ? tag.substring(1) : tag;
                    final boolean newer = isRemoteNewer(remoteVer, SBrowserXChangelogDialog.CURRENT_VERSION);
                    mMain.post(() -> {
                        mChecking = false;
                        if (isFinishing() || isDestroyed()) return;
                        if (newer) {
                            mLatestReleaseUrl = htmlUrl;
                            mStatusView.setTextColor(accentBlue);
                            mStatusView.setText(isRu ? "Доступна новая версия: v" + remoteVer
                                    : (isUk ? "Доступна нова версія: v" + remoteVer
                                    : "New version available: v" + remoteVer));
                            mCheckBtn.setText(isRu ? "Открыть v" + remoteVer
                                    : (isUk ? "Відкрити v" + remoteVer
                                    : "Open v" + remoteVer));
                        } else {
                            mStatusView.setTextColor(textSecondary);
                            mStatusView.setText(isRu ? "Установлена последняя версия."
                                    : (isUk ? "Встановлена остання версія."
                                    : "You're using the latest version."));
                            mCheckBtn.setText(isRu ? "Проверить обновления"
                                    : (isUk ? "Перевірити оновлення"
                                    : "Check for updates"));
                        }
                    });
                    return;
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
            mMain.post(() -> {
                mChecking = false;
                if (isFinishing() || isDestroyed()) return;
                mStatusView.setTextColor(textSecondary);
                mStatusView.setText(isRu ? "Не удалось проверить обновления"
                        : (isUk ? "Не вдалося перевірити оновлення"
                        : "Couldn't check for updates"));
            });
        }).start();
    }

    private static boolean isRemoteNewer(String remote, String current) {
        try {
            String[] rParts = remote.split("[^0-9]+");
            String[] cParts = current.split("[^0-9]+");
            int len = Math.max(rParts.length, cParts.length);
            for (int i = 0; i < len; i++) {
                int r = (i < rParts.length && !rParts[i].isEmpty()) ? Integer.parseInt(rParts[i]) : 0;
                int c = (i < cParts.length && !cParts[i].isEmpty()) ? Integer.parseInt(cParts[i]) : 0;
                if (r != c) return r > c;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private void openUrl(String url, int toolbarColor) {
        if (url != null && url.contains("t.me/")) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return;
            } catch (Throwable ignored) {}
        }
        try {
            Intent it = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            it.setPackage(getPackageName());
            Bundle extras = new Bundle();
            if (Build.VERSION.SDK_INT >= 18) {
                extras.putBinder("android.support.customtabs.extra.SESSION", null);
            }
            extras.putInt("android.support.customtabs.extra.TOOLBAR_COLOR", toolbarColor);
            extras.putInt("android.support.customtabs.extra.TITLE_VISIBILITY", 1);
            it.putExtras(extras);
            startActivity(it);
        } catch (Throwable t) {
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                fallback.setPackage(getPackageName());
                startActivity(fallback);
            } catch (Throwable t2) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Throwable t3) {
                    Toast.makeText(this, url, Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void applySystemInsetsPadding(View target, int left, int top, int right, int bottom) {
        target.setPadding(left, top, right, bottom);
        if (Build.VERSION.SDK_INT >= 20) {
            target.setOnApplyWindowInsetsListener((v, insets) -> {
                int sb = insets.getSystemWindowInsetTop();
                int nb = insets.getSystemWindowInsetBottom();
                v.setPadding(left, top + sb, right, bottom + nb);
                return insets;
            });
            target.requestApplyInsets();
        }
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
