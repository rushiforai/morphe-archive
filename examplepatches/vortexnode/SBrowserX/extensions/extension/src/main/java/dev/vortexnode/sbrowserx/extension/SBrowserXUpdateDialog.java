package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * In-app update prompt shown on cold launch when a newer SBrowserX release is published on GitHub.
 * Styled to match SBrowserXChangelogDialog with One UI frosted glass and FLAG_BLUR_BEHIND.
 */
public final class SBrowserXUpdateDialog {
    private static final String LATEST_RELEASE_API = "https://api.github.com/repos/vortexnode/SBrowserX/releases/latest";
    private static final String RELEASES_FALLBACK_URL = "https://github.com/vortexnode/SBrowserX/releases/latest";
    private static final long CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6 hours
    private static final String KEY_CACHED_TAG = "sbrowserx_update_cached_tag";
    private static final String KEY_CACHED_URL = "sbrowserx_update_cached_url";
    private static final String KEY_CACHED_BODY = "sbrowserx_update_cached_body";

    private static volatile boolean sCheckedThisProcess = false;
    private static volatile boolean sShowing = false;

    private SBrowserXUpdateDialog() {}

    public static void showPreview(Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        String sampleBody = "## Что нового\n"
                + "- Перетаскиваемая плавающая панель Video Assistant и кнопка Mute\n"
                + "- Долгое нажатие «Вкладки» закрывает фоновые вкладки\n"
                + "- Игнорирование потери аудиофокуса в режиме PiP\n"
                + "- Улучшенная отзывчивость клавиатуры и кнопки «Назад»\n"
                + "- Окно уведомления о новых патчах\n\n"
                + "## What's new\n"
                + "- Draggable Video Assistant floating bar and Mute button\n"
                + "- Long-press Tabs closes background tabs\n"
                + "- Allow PiP video to keep playing with other apps\n"
                + "- Improved keyboard and Back-button responsiveness\n"
                + "- In-app update available prompt";
        showDialog(act, "v1.6.1", RELEASES_FALLBACK_URL, sampleBody);
    }

    public static void checkAndShowIfNeeded(Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (sCheckedThisProcess || sShowing) return;
        sCheckedThisProcess = true;

        final WeakReference<Activity> actRef = new WeakReference<>(act);
        final android.content.Context appCtx = act.getApplicationContext();

        // Check cached release info first if within cooldown
        long lastCheck = SBrowserXPrefs.getUpdateCheckLastMs(appCtx);
        long now = System.currentTimeMillis();
        android.content.SharedPreferences sp = appCtx.getSharedPreferences("sbrowserx_prefs", android.content.Context.MODE_PRIVATE);
        if (lastCheck > 0L && (now - lastCheck) < CHECK_INTERVAL_MS) {
            String cachedTag = sp.getString(KEY_CACHED_TAG, "");
            String cachedUrl = sp.getString(KEY_CACHED_URL, RELEASES_FALLBACK_URL);
            String cachedBody = sp.getString(KEY_CACHED_BODY, "");
            if (isRemoteNewer(cachedTag, SBrowserXChangelogDialog.CURRENT_VERSION)) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    Activity a = actRef.get();
                    if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                        showDialog(a, cachedTag, cachedUrl, cachedBody);
                    }
                }, 600L);
            }
            return;
        }

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(LATEST_RELEASE_API);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "SBrowserX-Updater");
                if (conn.getResponseCode() != 200) return;

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line).append('\n');
                    }
                }
                JSONObject json = new JSONObject(sb.toString());
                if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                    return;
                }
                String tag = json.optString("tag_name", "").trim();
                String htmlUrl = json.optString("html_url", RELEASES_FALLBACK_URL).trim();
                String body = json.optString("body", "");
                if (tag.isEmpty()) return;

                SBrowserXPrefs.setUpdateCheckLastMs(appCtx, System.currentTimeMillis());
                sp.edit()
                        .putString(KEY_CACHED_TAG, tag)
                        .putString(KEY_CACHED_URL, htmlUrl)
                        .putString(KEY_CACHED_BODY, body)
                        .apply();

                if (isRemoteNewer(tag, SBrowserXChangelogDialog.CURRENT_VERSION)) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Activity a = actRef.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            showDialog(a, tag, htmlUrl, body);
                        }
                    });
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "sbx-update-check").start();
    }

    private static boolean isRemoteNewer(String remoteTag, String currentVer) {
        int[] r = parseSemver(remoteTag);
        int[] c = parseSemver(currentVer);
        if (r == null || c == null) return false;
        for (int i = 0; i < 3; i++) {
            if (r[i] > c[i]) return true;
            if (r[i] < c[i]) return false;
        }
        return false;
    }

    private static int[] parseSemver(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        int dash = s.indexOf('-');
        if (dash >= 0) s = s.substring(0, dash);
        String[] parts = s.split("\\.");
        if (parts.length < 2) return null;
        try {
            int major = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            int minor = Integer.parseInt(parts[1].replaceAll("[^0-9]", ""));
            int patch = parts.length >= 3 ? Integer.parseInt(parts[2].replaceAll("[^0-9]", "")) : 0;
            return new int[] { major, minor, patch };
        } catch (Throwable t) {
            return null;
        }
    }

    private static void showDialog(final Activity act, final String remoteTag, final String releaseUrl, final String body) {
        if (sShowing || act == null || act.isFinishing() || act.isDestroyed()) return;
        sShowing = true;
        try {
            final boolean night = SBrowserXHooks.isBrowserNightMode(act);
            final float d = act.getResources().getDisplayMetrics().density;
            final int oneUiBlue = night ? 0xFF3E82F7 : 0xFF0381FE;
            final int backdropTint = night ? 0x8C0D0F14 : 0x7AEEF0F5;
            final int sheetBg = night ? 0xE2171A23 : 0xEEFFFFFF;
            final int sheetBorder = night ? 0x26FFFFFF : 0x18000000;
            final int cardBg = night ? 0x382563EB : 0x180381FE;
            final int cardBorder = night ? 0x853E82F7 : 0x600381FE;
            final int cardHeader = night ? 0xFF60A5FA : 0xFF0381FE;
            final int closeBgCol = night ? 0x26FFFFFF : 0x14000000;
            final int textPrimary = night ? 0xFFF8FAFC : 0xFF111827;
            final int textSecondary = night ? 0xFFD8DEE9 : 0xFF374151;

            SBrowserXStrings.updateUiContext(act);
            String lang = SBrowserXStrings.getAppLang(act);
            String[] L = getLocaleStrings(lang);
            String title = L[0];
            String versionFmt = L[1];
            String notesHeader = L[2];
            String moreFmt = L[3];
            String btnCloseTxt = L[4];
            String btnUpdateTxt = L[5];

            String cleanRemote = remoteTag.startsWith("v") || remoteTag.startsWith("V")
                    ? remoteTag.substring(1) : remoteTag;
            String versionLine = String.format(Locale.ROOT, versionFmt, cleanRemote, SBrowserXChangelogDialog.CURRENT_VERSION);

            List<String> allBullets = extractBullets(body, lang);
            int maxBullets = 5;
            StringBuilder bulletsSb = new StringBuilder();
            int shown = Math.min(allBullets.size(), maxBullets);
            for (int i = 0; i < shown; i++) {
                if (i > 0) bulletsSb.append("\n\n");
                bulletsSb.append("• ").append(allBullets.get(i));
            }
            int remaining = allBullets.size() - shown;

            FrameLayout backdrop = new FrameLayout(act);
            backdrop.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            backdrop.setBackgroundColor(backdropTint);
            applyOneUiWindowBlur(backdrop, 220, backdropTint);

            LinearLayout root = new LinearLayout(act);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable rootBg = new GradientDrawable();
            rootBg.setColor(sheetBg);
            rootBg.setCornerRadius(dp(d, 28));
            rootBg.setStroke(Math.max(1, dp(d, 1)), sheetBorder);
            root.setBackground(rootBg);
            root.setPadding(dp(d, 20), dp(d, 22), dp(d, 20), dp(d, 18));

            TextView tvTitle = new TextView(act);
            tvTitle.setText(title);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            tvTitle.setTypeface(Typeface.create("sec-600", Typeface.BOLD));
            tvTitle.setTextColor(textPrimary);
            tvTitle.setGravity(Gravity.CENTER_HORIZONTAL);
            tvTitle.setPadding(dp(d, 4), 0, dp(d, 4), dp(d, 6));
            root.addView(tvTitle);

            TextView tvVer = new TextView(act);
            tvVer.setText(versionLine);
            tvVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tvVer.setTextColor(textSecondary);
            tvVer.setGravity(Gravity.CENTER_HORIZONTAL);
            tvVer.setPadding(dp(d, 4), 0, dp(d, 4), dp(d, 14));
            root.addView(tvVer);

            if (shown > 0) {
                ScrollView sv = new ScrollView(act);
                sv.setVerticalScrollBarEnabled(true);
                LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
                sv.setLayoutParams(svLp);

                LinearLayout card = new LinearLayout(act);
                card.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable cardDrawable = new GradientDrawable();
                cardDrawable.setColor(cardBg);
                cardDrawable.setCornerRadius(dp(d, 18));
                cardDrawable.setStroke(Math.max(1, dp(d, 1)), cardBorder);
                card.setBackground(cardDrawable);
                card.setPadding(dp(d, 14), dp(d, 12), dp(d, 14), dp(d, 12));

                TextView tvHead = new TextView(act);
                tvHead.setText(notesHeader);
                tvHead.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                tvHead.setTypeface(Typeface.create("sec-600", Typeface.BOLD));
                tvHead.setTextColor(cardHeader);
                tvHead.setPadding(0, 0, 0, dp(d, 8));
                card.addView(tvHead);

                TextView tvBody = new TextView(act);
                tvBody.setText(bulletsSb.toString());
                tvBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tvBody.setLineSpacing(dp(d, 2), 1.15f);
                tvBody.setTextColor(textPrimary);
                card.addView(tvBody);

                if (remaining > 0) {
                    TextView tvMore = new TextView(act);
                    tvMore.setText(String.format(Locale.ROOT, moreFmt, remaining));
                    tvMore.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    tvMore.setTypeface(Typeface.DEFAULT, Typeface.ITALIC);
                    tvMore.setTextColor(textSecondary);
                    tvMore.setPadding(0, dp(d, 8), 0, 0);
                    card.addView(tvMore);
                }

                sv.addView(card);
                root.addView(sv);
            }

            LinearLayout btnRow = new LinearLayout(act);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.CENTER_VERTICAL);
            btnRow.setPadding(0, dp(d, 16), 0, 0);

            TextView closeBtn = new TextView(act);
            closeBtn.setText(btnCloseTxt);
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            closeBtn.setTypeface(Typeface.create("sec-600", Typeface.BOLD));
            closeBtn.setTextColor(textPrimary);
            closeBtn.setGravity(Gravity.CENTER);
            GradientDrawable closeBg = new GradientDrawable();
            closeBg.setColor(closeBgCol);
            closeBg.setCornerRadius(dp(d, 22));
            closeBtn.setBackground(closeBg);
            LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(0, dp(d, 44), 1f);
            closeLp.setMarginEnd(dp(d, 8));
            btnRow.addView(closeBtn, closeLp);

            TextView updateBtn = new TextView(act);
            updateBtn.setText(btnUpdateTxt);
            updateBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            updateBtn.setTypeface(Typeface.create("sec-600", Typeface.BOLD));
            updateBtn.setTextColor(0xFFFFFFFF);
            updateBtn.setGravity(Gravity.CENTER);
            GradientDrawable updateBg = new GradientDrawable();
            updateBg.setColor(oneUiBlue);
            updateBg.setCornerRadius(dp(d, 22));
            updateBtn.setBackground(updateBg);
            LinearLayout.LayoutParams updateLp = new LinearLayout.LayoutParams(0, dp(d, 44), 1f);
            updateLp.setMarginStart(dp(d, 8));
            btnRow.addView(updateBtn, updateLp);

            root.addView(btnRow);

            int maxW = Math.min(act.getResources().getDisplayMetrics().widthPixels - dp(d, 32), dp(d, 420));
            int maxH = Math.round(act.getResources().getDisplayMetrics().heightPixels * 0.72f);
            FrameLayout.LayoutParams rootLp = new FrameLayout.LayoutParams(maxW, FrameLayout.LayoutParams.WRAP_CONTENT);
            rootLp.gravity = Gravity.CENTER;
            root.setMinimumWidth(maxW);
            backdrop.addView(root, rootLp);
            root.post(() -> {
                if (root.getHeight() > maxH) {
                    FrameLayout.LayoutParams lp2 = (FrameLayout.LayoutParams) root.getLayoutParams();
                    lp2.height = maxH;
                    root.setLayoutParams(lp2);
                }
            });

            final Dialog dlg = new Dialog(act, android.R.style.Theme_Translucent_NoTitleBar);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dlg.setContentView(backdrop);
            dlg.setCancelable(true);
            dlg.setCanceledOnTouchOutside(true);

            Window win = dlg.getWindow();
            if (win != null) {
                win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                win.setStatusBarColor(0x00000000);
                win.setNavigationBarColor(0x00000000);
                win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                if (Build.VERSION.SDK_INT >= 31) {
                    win.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    try {
                        WindowManager.LayoutParams lp = win.getAttributes();
                        lp.setBlurBehindRadius(90);
                        win.setAttributes(lp);
                    } catch (Throwable ignored) {}
                }
            }

            closeBtn.setOnClickListener(v -> dlg.dismiss());
            updateBtn.setOnClickListener(v -> {
                dlg.dismiss();
                openMorpheOrRelease(act, releaseUrl);
            });
            dlg.setOnDismissListener(di -> sShowing = false);
            dlg.show();
        } catch (Throwable t) {
            sShowing = false;
        }
    }

    private static void openMorpheOrRelease(Activity act, String releaseUrl) {
        try {
            PackageManager pm = act.getPackageManager();
            String[] morphePkgs = {
                    "app.morphe.manager",
                    "app.morphe.manager.debug",
                    "app.revanced.manager.flutter"
            };
            for (String pkg : morphePkgs) {
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    act.startActivity(launch);
                    return;
                }
            }
        } catch (Throwable ignored) {}
        try {
            String target = (releaseUrl != null && !releaseUrl.isEmpty()) ? releaseUrl : RELEASES_FALLBACK_URL;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
            intent.setPackage(act.getPackageName());
            act.startActivity(intent);
        } catch (Throwable ignored) {
            try {
                act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES_FALLBACK_URL)));
            } catch (Throwable ignored2) {}
        }
    }

    private static List<String> extractBullets(String body, String lang) {
        List<String> out = new ArrayList<>();
        if (body == null || body.trim().isEmpty()) return out;
        boolean preferRu = "ru".equals(lang) || "uk".equals(lang);
        String[] lines = body.replace("\r\n", "\n").split("\n");
        boolean inPreferredSection = !preferRu;
        boolean sawRuHeader = false;
        for (String raw : lines) {
            String line = raw.trim();
            String lower = line.toLowerCase(Locale.ROOT);
            if (line.startsWith("#")) {
                if (lower.contains("что нового") || lower.contains("обновлен") || lower.contains("русск") || lower.equals("## ru")) {
                    sawRuHeader = true;
                    inPreferredSection = preferRu;
                } else if (lower.contains("what's new") || lower.contains("english") || lower.equals("## en")) {
                    inPreferredSection = !preferRu;
                }
                continue;
            }
            if (!inPreferredSection && sawRuHeader) continue;
            if (line.startsWith("- ") || line.startsWith("* ")) {
                String item = line.substring(2).replace("**", "").replace("`", "").trim();
                if (!item.isEmpty()) out.add(item);
            }
        }
        if (out.isEmpty() && preferRu) {
            for (String raw : lines) {
                String line = raw.trim();
                if (line.startsWith("- ") || line.startsWith("* ")) {
                    String item = line.substring(2).replace("**", "").replace("`", "").trim();
                    if (!item.isEmpty()) out.add(item);
                }
            }
        }
        return out;
    }

    private static void applyOneUiWindowBlur(View view, int radius, int bgColor) {
        if (Build.VERSION.SDK_INT < 31 || view == null) return;
        try {
            Class<?> builderCls = Class.forName("android.view.SemBlurInfo$Builder");
            Object builder = builderCls.getConstructor(int.class).newInstance(0);
            builderCls.getMethod("setRadius", int.class).invoke(builder, radius);
            builderCls.getMethod("setBackgroundColor", int.class).invoke(builder, bgColor);
            Object blurInfo = builderCls.getMethod("build").invoke(builder);
            Method setBlur = View.class.getMethod("semSetBlurInfo", Class.forName("android.view.SemBlurInfo"));
            setBlur.invoke(view, blurInfo);
        } catch (Throwable ignored) {}
    }

    private static int dp(float d, int v) {
        return Math.round(d * v);
    }

    private static String[] getLocaleStrings(String lang) {
        if ("ru".equals(lang)) {
            return new String[] {
                    "Доступны новые патчи",
                    "SBrowserX %s (текущая: %s)",
                    "Что нового",
                    "...и ещё %d",
                    "Закрыть",
                    "Обновить"
            };
        }
        if ("uk".equals(lang)) {
            return new String[] {
                    "Доступні нові патчі",
                    "SBrowserX %s (поточна: %s)",
                    "Що нового",
                    "...і ще %d",
                    "Закрити",
                    "Оновити"
            };
        }
        if ("de".equals(lang)) {
            return new String[] {
                    "Neue Patches verfügbar",
                    "SBrowserX %s (aktuell: %s)",
                    "Neuerungen",
                    "...und %d weitere",
                    "Schließen",
                    "Aktualisieren"
            };
        }
        if ("fr".equals(lang)) {
            return new String[] {
                    "Nouveaux correctifs disponibles",
                    "SBrowserX %s (actuelle : %s)",
                    "Nouveautés",
                    "...et %d de plus",
                    "Fermer",
                    "Mettre à jour"
            };
        }
        if ("es".equals(lang)) {
            return new String[] {
                    "Nuevos parches disponibles",
                    "SBrowserX %s (actual: %s)",
                    "Novedades",
                    "...y %d más",
                    "Cerrar",
                    "Actualizar"
            };
        }
        if ("it".equals(lang)) {
            return new String[] {
                    "Nuove patch disponibili",
                    "SBrowserX %s (attuale: %s)",
                    "Novità",
                    "...e altri %d",
                    "Chiudi",
                    "Aggiorna"
            };
        }
        if ("pt".equals(lang)) {
            return new String[] {
                    "Novos patches disponíveis",
                    "SBrowserX %s (atual: %s)",
                    "Novidades",
                    "...e mais %d",
                    "Fechar",
                    "Atualizar"
            };
        }
        if ("pl".equals(lang)) {
            return new String[] {
                    "Dostępne nowe łatki",
                    "SBrowserX %s (obecna: %s)",
                    "Co nowego",
                    "...i jeszcze %d",
                    "Zamknij",
                    "Aktualizuj"
            };
        }
        if ("tr".equals(lang)) {
            return new String[] {
                    "Yeni yamalar mevcut",
                    "SBrowserX %s (mevcut: %s)",
                    "Yenilikler",
                    "...ve %d daha fazla",
                    "Kapat",
                    "Güncelle"
            };
        }
        if ("nl".equals(lang)) {
            return new String[] {
                    "Nieuwe patches beschikbaar",
                    "SBrowserX %s (huidig: %s)",
                    "Wat is er nieuw",
                    "...en nog %d",
                    "Sluiten",
                    "Bijwerken"
            };
        }
        if ("ar".equals(lang)) {
            return new String[] {
                    "تتوفر تصحيحات جديدة",
                    "SBrowserX %s (الحالي: %s)",
                    "ما الجديد",
                    "...و %d المزيد",
                    "إغلاق",
                    "تحديث"
            };
        }
        if ("hi".equals(lang)) {
            return new String[] {
                    "नए पैच उपलब्ध हैं",
                    "SBrowserX %s (वर्तमान: %s)",
                    "नया क्या है",
                    "...और %d अधिक",
                    "बंद करें",
                    "अपडेट करें"
            };
        }
        if ("ja".equals(lang)) {
            return new String[] {
                    "新しいパッチが利用可能です",
                    "SBrowserX %s (現在: %s)",
                    "新機能",
                    "...他 %d 件",
                    "閉じる",
                    "更新"
            };
        }
        if ("ko".equals(lang)) {
            return new String[] {
                    "새 패치 사용 가능",
                    "SBrowserX %s (현재: %s)",
                    "새로운 기능",
                    "...외 %d개",
                    "닫기",
                    "업데이트"
            };
        }
        if ("zh".equals(lang)) {
            return new String[] {
                    "有新的补丁可用",
                    "SBrowserX %s (当前: %s)",
                    "更新内容",
                    "...还有 %d 项",
                    "关闭",
                    "更新"
            };
        }
        if ("vi".equals(lang)) {
            return new String[] {
                    "Có bản vá mới",
                    "SBrowserX %s (hiện tại: %s)",
                    "Có gì mới",
                    "...và %d mục nữa",
                    "Đóng",
                    "Cập nhật"
            };
        }
        if ("th".equals(lang)) {
            return new String[] {
                    "มีแพตช์ใหม่พร้อมใช้งาน",
                    "SBrowserX %s (ปัจจุบัน: %s)",
                    "มีอะไรใหม่",
                    "...และอีก %d รายการ",
                    "ปิด",
                    "อัปเดต"
            };
        }
        if ("id".equals(lang)) {
            return new String[] {
                    "Patch baru tersedia",
                    "SBrowserX %s (saat ini: %s)",
                    "Yang baru",
                    "...dan %d lainnya",
                    "Tutup",
                    "Perbarui"
            };
        }
        if ("fa".equals(lang)) {
            return new String[] {
                    "وصله‌های جدید در دسترس است",
                    "SBrowserX %s (فعلی: %s)",
                    "تغییرات جدید",
                    "...و %d مورد دیگر",
                    "بستن",
                    "به‌روزرسانی"
            };
        }
        return new String[] {
                "New patches available",
                "SBrowserX %s (current: %s)",
                "What's new",
                "...and %d more",
                "Close",
                "Update"
        };
    }
}
