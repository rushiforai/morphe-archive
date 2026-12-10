/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettingsDialog.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

/**
 * In-app bilingual Control Hub for Zaxor Netflix patches.
 */
@SuppressWarnings("unused")
public final class NetflixSettingsDialog {

    private static volatile WeakReference<AlertDialog> activeDialog;

    private NetflixSettingsDialog() {
    }

    public static void dismissActive() {
        WeakReference<AlertDialog> ref = activeDialog;
        activeDialog = null;
        AlertDialog d = ref != null ? ref.get() : null;
        if (d != null) {
            try {
                if (d.isShowing()) {
                    d.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void show(final Activity activity) {
        show(activity, null);
    }

    private static AuroraTokens.BrandSpec brandSpec(Context ctx) {
        boolean vi = NetflixI18n.LANG_VI.equals(NetflixSettings.getLanguage())
                || (NetflixI18n.LANG_AUTO.equals(NetflixSettings.getLanguage())
                && Locale.getDefault().getLanguage().startsWith("vi"));
        String hostVer = AuroraHubChrome.resolveHostVersion(ctx);
        String[] changelog = vi
                ? new String[]{
                        "Hệ giao diện tương lai Aurora X0R: 14 chủ đề, 0.25× AGSL Aurora, Vòng Bento & 5 chế độ hiệu năng",
                        "Ghim thanh tìm kiếm & bộ lọc thông minh Tất cả / Đang bật / Đang tắt / ★ Yêu thích / ◷ Gần đây",
                        "Thêm nút đóng ✕, nút gạt lò xo phát sáng Aurora & kiểm chuẩn tương phản WCAG 2.1 AA",
                        "Hệ sinh thái Netflix X0R: Tự động bỏ qua Intro/Recap, Chặn QC, HDR/Codec, Hẹn giờ ngủ & Khóa ứng dụng"
                }
                : new String[]{
                        "Aurora X0R futuristic UI: 14 themes, 0.25× AGSL Aurora, Bento Ring Gauge & 5 Adaptive Perf Modes",
                        "Pinned frosted Search + Smart Filter strip: All / Active / Inactive / ★ Favorites / ◷ Recent",
                        "Added close ✕ button, luminous spring Aurora switches & automatic WCAG 2.1 AA contrast",
                        "Full Netflix X0R suite: Auto-Skip, Ad Blocker, HDR/Codecs, Sleep Timer, Watch Stats & App Lock"
                };
        return new AuroraTokens.BrandSpec(
                "Netflix X0R",
                vi ? "Aurora X0R • Điện ảnh & Riêng tư • 100% Non-Root" : "Aurora X0R • Cinema & Privacy • 100% Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFE50914,
                0xFFF43F5E,
                0xFFF59E0B,
                "https://github.com/K4Z3X0R/kazexor-patches",
                changelog
        );
    }

    private static AuroraTokens.AuroraPalette activePalette(Context ctx) {
        return AuroraTokens.resolve(ctx, true, AuroraConfig.load(ctx), brandSpec(ctx));
    }

    private static boolean isViUi() {
        String l = NetflixSettings.getLanguage();
        if (NetflixI18n.LANG_VI.equals(l)) return true;
        if (NetflixI18n.LANG_EN.equals(l)) return false;
        return Locale.getDefault().getLanguage().startsWith("vi");
    }

    public static void show(final Activity activity, final Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
            return;
        }
        dismissActive();
        NetflixSettings.init(activity);
        final Context ctx = activity;

        final AuroraConfig initCfg = AuroraConfig.load(ctx);
        final AuroraTokens.AuroraPalette initPal = AuroraTokens.resolve(ctx, true, initCfg, brandSpec(ctx));
        final android.widget.FrameLayout hostFrame = new android.widget.FrameLayout(ctx);

        final AlertDialog dialog = new AlertDialog.Builder(ctx,
                initPal.dark ? android.R.style.Theme_DeviceDefault_Dialog_NoActionBar
                        : android.R.style.Theme_DeviceDefault_Light_Dialog_NoActionBar)
                .setView(hostFrame)
                .create();

        final String[] activeFilterRef = {"ALL"};
        final String[] queryRef = {""};
        final Runnable[] renderAllRef = new Runnable[1];

        renderAllRef[0] = () -> {
            AuroraConfig cfg = AuroraConfig.load(ctx);
            AuroraTokens.BrandSpec brand = brandSpec(ctx);
            AuroraTokens.AuroraPalette p = AuroraTokens.resolve(ctx, true, cfg, brand);
            hostFrame.removeAllViews();

            Window w = dialog.getWindow();
            if (w != null) {
                AuroraMotion.applyWindowChrome(w, p, cfg);
                w.setBackgroundDrawable(AuroraGraphics.makeCanvasBackground(p));
            }

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            if (AuroraConfig.hasLanguageModeStored(activity)) {
                String globalLang = AuroraConfig.getLanguageMode(activity);
                if (!globalLang.equals(NetflixSettings.getLanguage())) {
                    NetflixSettings.setLanguage(globalLang);
                }
            }
            app.zaxor.aurora.AuroraI18n.applyLayoutDirection(root,
                    app.zaxor.aurora.AuroraI18n.resolveForAurora(activity, isViUi()));
            root.setBackground(AuroraGraphics.makeCanvasBackground(p));
            AuroraMotion.applySafeSystemBarInsets(root, 14, 12, 12, 680);

            // 1. Living Aurora Hero Control Dashboard (with Close button, Surface Cycle, Studio & About)
            View hero = AuroraHubChrome.buildHeroDashboard(
                    activity, brand, cfg, p,
                    NetflixSettings.getActiveFeatureCount(),
                    NetflixSettings.getAppliedCount(),
                    isViUi(),
                    () -> renderAllRef[0].run(),
                    dialog::dismiss);
            root.addView(hero);

            // 2. Pinned Frosted Aurora Search Row + 3-Way Language Switch
            LinearLayout searchRow = new LinearLayout(ctx);
            searchRow.setOrientation(LinearLayout.HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            searchLp.topMargin = dp(ctx, 10);
            searchRow.setLayoutParams(searchLp);

            final LinearLayout listContainer = new LinearLayout(ctx);
            listContainer.setOrientation(LinearLayout.VERTICAL);
            final android.widget.FrameLayout chipStripHost = new android.widget.FrameLayout(ctx);

            final Runnable[] rebuildListRef = new Runnable[1];
            final Runnable[] rebuildChipsRef = new Runnable[1];

            final String effUiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(ctx, NetflixI18n.isVietnamese());
            LinearLayout searchBar = AuroraComponents.makeSearchBar(ctx, p,
                    app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_SEARCH) + "...",
                    queryRef[0],
                    new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                            queryRef[0] = s == null ? "" : s.toString();
                            if (rebuildListRef[0] != null) rebuildListRef[0].run();
                        }
                        @Override public void afterTextChanged(Editable s) {}
                    });
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            sbLp.setMarginEnd(dp(ctx, 8));
            searchRow.addView(searchBar, sbLp);

            TextView langBtn = AuroraComponents.makeChip(ctx, p, langLabel(), false, p.accent, v ->
                    app.zaxor.aurora.AuroraLanguagePickerDialog.show(activity, brand, NetflixSettings.getLanguage(), chosen -> {
                        NetflixSettings.setLanguage(chosen);
                        renderAllRef[0].run();
                    }));
            searchRow.addView(langBtn);
            root.addView(searchRow);

            // 3. Pinned Smart & Category Filter Strip (stays visible while scrolling!)
            LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chLp.topMargin = dp(ctx, 8);
            chLp.bottomMargin = dp(ctx, 6);
            root.addView(chipStripHost, chLp);

            // 4. Scrollable body
            ScrollView scroll = new ScrollView(ctx);
            scroll.setVerticalScrollBarEnabled(false);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            scroll.setLayoutParams(scrollLp);
            scroll.addView(listContainer);
            root.addView(scroll);

            rebuildChipsRef[0] = () -> {
                chipStripHost.removeAllViews();
                HorizontalScrollView hsv = new HorizontalScrollView(ctx);
                hsv.setHorizontalScrollBarEnabled(false);
                hsv.setHorizontalFadingEdgeEnabled(true);
                hsv.setFadingEdgeLength(dp(ctx, 20));
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                String[][] filterTabs = {
                        {"ALL", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_ALL)},
                        {"ON", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_ACTIVE)},
                        {"OFF", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_INACTIVE)},
                        {"FAV", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_FILTER_FAVORITES)},
                        {"RECENT", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_FILTER_RECENT)},
                        {NetflixPatchFeature.Section.PLAYBACK.name(), NetflixI18n.t("Phát phim", "Playback")},
                        {NetflixPatchFeature.Section.ADS_DECLUTTER.name(), NetflixI18n.t("QC & Gọn", "Ads & UI")},
                        {NetflixPatchFeature.Section.APPEARANCE.name(), NetflixI18n.t("Giao diện", "Look")},
                        {NetflixPatchFeature.Section.PRIVACY.name(), NetflixI18n.t("Riêng tư", "Privacy")},
                };
                for (int i = 0; i < filterTabs.length; i++) {
                    final String key = filterTabs[i][0];
                    boolean sel = key.equals(activeFilterRef[0]);
                    int acc = "FAV".equals(key) ? 0xFFF59E0B : ("ON".equals(key) ? p.success : p.accent);
                    TextView chip = AuroraComponents.makeChip(ctx, p, filterTabs[i][1], sel, acc, v -> {
                        if (!key.equals(activeFilterRef[0])) {
                            activeFilterRef[0] = key;
                            rebuildChipsRef[0].run();
                            rebuildListRef[0].run();
                        }
                    });
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i > 0) clp.setMarginStart(dp(ctx, 6));
                    row.addView(chip, clp);
                }
                hsv.addView(row);
                chipStripHost.addView(hsv);
            };

            rebuildListRef[0] = () -> buildBody(activity, p, listContainer, queryRef[0], activeFilterRef, rebuildListRef[0]);

            rebuildChipsRef[0].run();
            rebuildListRef[0].run();
            hostFrame.addView(root, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        };

        renderAllRef[0].run();

        activeDialog = new WeakReference<>(dialog);
        AuroraComponents.registerSecureHost(activity, NetflixAppLock.isLockEnabled());
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.setOnDismissListener(d -> {
            WeakReference<AlertDialog> cur = activeDialog;
            if (cur != null && cur.get() == dialog) {
                activeDialog = null;
            }
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
        });
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            AuroraMotion.applyWindowChrome(w, initPal, initCfg);
        }
    }

    private static String langLabel() {
        return app.zaxor.aurora.AuroraI18n.chipLabel(NetflixSettings.getLanguage());
    }

    private static void buildBody(final Activity activity, final AuroraTokens.AuroraPalette p,
            final LinearLayout container, String query, final String[] activeFilterRef, final Runnable rebuild) {
        container.removeAllViews();
        final String q = NetflixI18n.fold(query == null ? "" : query.trim());
        final String filter = activeFilterRef != null && activeFilterRef[0] != null ? activeFilterRef[0] : "ALL";
        Set<String> favs = "FAV".equals(filter) ? AuroraConfig.getFavorites(activity) : null;
        List<String> recents = "RECENT".equals(filter) ? AuroraConfig.getRecents(activity) : null;

        if (q.isEmpty() && "ALL".equals(filter)) {
            // Master Pause card (AppLock-protected against unauthorized flip)
            container.addView(makeSwitchCard(
                    activity, p,
                    NetflixI18n.t("Tạm dừng toàn bộ bản vá (Master Pause)", "Master Pause (disable all toggles)"),
                    NetflixI18n.t("Tạm tắt mọi tính năng chạy ngầm để so sánh với bản gốc mà không mất cài đặt.",
                            "Temporarily bypasses all runtime toggles without erasing your preferences."),
                    NetflixSettings.isPaused(),
                    (swView, isChecked) -> {
                        if (NetflixSettings.isAppLockEnabledIgnorePause()) {
                            swView.setCheckedImmediate(!isChecked);
                            NetflixAppLock.confirmSensitiveChange(activity, () -> {
                                swView.setCheckedImmediate(isChecked);
                                NetflixSettings.setPaused(isChecked);
                                NetflixRuntime.refreshAudioVolumeBoost();
                                NetflixRuntime.refreshActiveKeepScreenAwake();
                                NetflixProxyRouter.applyFromSettings();
                                NetflixPlayerToolbox.refreshActivePlayerUi();
                                NetflixLifecycleController.applyRefreshRate(activity);
                                rebuild.run();
                            }, rebuild);
                            return;
                        }
                        NetflixSettings.setPaused(isChecked);
                        NetflixRuntime.refreshAudioVolumeBoost();
                        NetflixRuntime.refreshActiveKeepScreenAwake();
                        NetflixProxyRouter.applyFromSettings();
                        NetflixPlayerToolbox.refreshActivePlayerUi();
                        NetflixLifecycleController.applyRefreshRate(activity);
                        rebuild.run();
                    }
            ));

            // 1-Tap Quick Profiles card
            container.addView(makeQuickProfilesCard(activity, rebuild));

            // Sleep Timer card
            container.addView(makeSleepTimerCard(activity, rebuild));

            // Local Watch Statistics card
            container.addView(makeWatchStatsCard(activity, rebuild));

            // Quick Actions (Hidden Categories, Surprise Me, Profile Languages, Wave B & Wave V Studios)
            if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                    || NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)
                    || NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)
                    || NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)
                    || NetflixSettings.isApplied(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT)) {
                container.addView(makeQuickActionsCard(activity, rebuild));
            }
        }

        int shown = 0;
        for (NetflixPatchFeature.Section section : NetflixPatchFeature.Section.values()) {
            boolean isSmart = "ALL".equals(filter) || "ON".equals(filter) || "OFF".equals(filter)
                    || "FAV".equals(filter) || "RECENT".equals(filter);
            if (!isSmart && !section.name().equals(filter)) {
                continue;
            }
            List<NetflixPatchFeature> matched = new ArrayList<>();
            for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                if (f.section != section) continue;
                if (!NetflixSettings.isApplied(f)) continue;
                boolean active = NetflixSettings.isActive(f);
                String fid = "nf_" + f.name().toLowerCase(Locale.ROOT);
                if ("ON".equals(filter) && !active) continue;
                if ("OFF".equals(filter) && active) continue;
                if ("FAV".equals(filter) && (favs == null || !favs.contains(fid))) continue;
                if ("RECENT".equals(filter) && (recents == null || !recents.contains(fid))) continue;
                if (!q.isEmpty()) {
                    String trT = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.titleEn);
                    String trD = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.descEn);
                    String hay = NetflixI18n.fold(f.titleVi + " " + f.titleEn + " " + trT
                            + " " + f.descVi + " " + f.descEn + " " + trD);
                    if (!hay.contains(q)) continue;
                }
                matched.add(f);
            }
            if (matched.isEmpty()) continue;
            shown += matched.size();
            TextView secTv = new TextView(activity);
            secTv.setText(section.title() + " (" + matched.size() + ")");
            secTv.setTextColor(p.accentInk);
            secTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            secTv.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(activity, 12);
            slp.bottomMargin = dp(activity, 6);
            secTv.setLayoutParams(slp);
            container.addView(secTv);

            for (final NetflixPatchFeature f : matched) {
                container.addView(makeFeatureCard(activity, p, f, rebuild));
            }
        }

        if (shown == 0 && (!q.isEmpty() || !"ALL".equals(filter))) {
            TextView empty = new TextView(activity);
            empty.setText(NetflixI18n.t("Không tìm thấy tính năng phù hợp.", "No matching features found."));
            empty.setTextColor(p.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(activity, 16), dp(activity, 28), dp(activity, 16), dp(activity, 28));
            container.addView(empty);
        }

        if (q.isEmpty() && "ALL".equals(filter)) {
            container.addView(makeBackupAndLogsCard(activity, rebuild));
        }
    }

    private static View makeFeatureCard(final Activity activity, final AuroraTokens.AuroraPalette pal,
            final NetflixPatchFeature f, final Runnable rebuild) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String titleText = f.title();
        if (f.restartRequired) {
            titleText += NetflixI18n.t(" [Khởi động lại]", " [Restart]");
        }
        TextView titleTv = new TextView(activity);
        titleTv.setText(titleText);
        titleTv.setTextColor(pal.textPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(titleTv);

        TextView descTv = new TextView(activity);
        descTv.setText(f.desc());
        descTv.setTextColor(pal.textSecondary);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        descTv.setPadding(0, dp(activity, 2), dp(activity, 8), 0);
        textCol.addView(descTv);
        row.addView(textCol);

        final String fid = "nf_" + f.name().toLowerCase(Locale.ROOT);
        View star = AuroraHubChrome.makeFavoriteStarButton(activity, pal, fid, rebuild);
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44));
        starLp.rightMargin = dp(activity, 2);
        row.addView(star, starLp);

        if (f.isToggleable()) {
            final boolean isAppLockFeature = (f == NetflixPatchFeature.APP_LOCK);
            boolean checkedNow = isAppLockFeature ? NetflixSettings.isAppLockEnabledIgnorePause() : NetflixSettings.isActive(f);
            final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(activity, pal, checkedNow);
            sw.setEnabled(isAppLockFeature || !NetflixSettings.isPaused());
            sw.setOnCheckedChangeListener((swView, isChecked) -> {
                AuroraConfig.recordRecent(activity, fid);
                if (isAppLockFeature && isChecked && !NetflixAppLock.canAuthenticate(activity)) {
                    sw.setCheckedImmediate(false);
                    Toast.makeText(activity, NetflixI18n.t(
                            "Thiết bị cần có Vân tay (Android 9) hoặc Khóa màn hình PIN/Sinh trắc học (Android 10+) trước khi bật Khóa ứng dụng.",
                            "Enroll fingerprint (Android 9) or device screen lock (Android 10+) before enabling App Lock."),
                            Toast.LENGTH_LONG).show();
                    rebuild.run();
                    return;
                }
                if (isAppLockFeature && !isChecked && NetflixSettings.isAppLockEnabledIgnorePause()) {
                    sw.setCheckedImmediate(true);
                    NetflixAppLock.confirmSensitiveChange(activity, () -> {
                        sw.setCheckedImmediate(false);
                        NetflixSettings.setFeatureEnabled(f, false);
                        rebuild.run();
                    }, rebuild);
                    return;
                }
                NetflixSettings.setFeatureEnabled(f, isChecked);
                if (isAppLockFeature && isChecked) {
                    NetflixAppLock.applySecureFlagToTrackedDialogs();
                }
                if (f == NetflixPatchFeature.AUDIO_VOLUME_BOOST
                        || f == NetflixPatchFeature.AUDIO_CHANNEL_BALANCE) {
                    NetflixRuntime.refreshAudioVolumeBoost();
                } else if (f == NetflixPatchFeature.NETWORK_PROXY) {
                    NetflixProxyRouter.applyFromSettings();
                } else if (f == NetflixPatchFeature.CINEMA_NIGHT_FILTER
                        || f == NetflixPatchFeature.PLAYER_AB_LOOP
                        || f == NetflixPatchFeature.PLAYER_TOUCH_LOCK) {
                    NetflixPlayerToolbox.refreshActivePlayerUi();
                } else if (f == NetflixPatchFeature.APP_REFRESH_RATE) {
                    NetflixLifecycleController.applyRefreshRate(activity);
                } else if (f == NetflixPatchFeature.GRAYSCALE_BROWSE_MODE
                        || f == NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE) {
                    NetflixWaveRStudio.applyBrowseWindowTweaks(activity);
                } else if (f == NetflixPatchFeature.DOUBLE_BACK_EXIT) {
                    NetflixLifecycleController.syncPredictiveDoubleBack(activity);
                } else if (f == NetflixPatchFeature.KEEP_SCREEN_AWAKE) {
                    NetflixRuntime.refreshActiveKeepScreenAwake();
                } else if (f == NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES) {
                    if (isChecked) {
                        NetflixDeviceAudioProfile.applyCurrentRouteNow(activity);
                    } else {
                        NetflixRuntime.refreshAudioVolumeBoost();
                    }
                } else if (f == NetflixPatchFeature.EAR_HEALTH_GUARD && !isChecked) {
                    NetflixEarHealthGuard.resetTimer();
                }
                if (f == NetflixPatchFeature.AMOLED_DARK_THEME
                        || f == NetflixPatchFeature.BACKGROUND_PLAYBACK
                        || f == NetflixPatchFeature.REMOVE_NAV_TABS
                        || f == NetflixPatchFeature.UNLOCK_CODECS_HDR
                        || f == NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS
                        || f == NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES) {
                    Toast.makeText(activity, NetflixI18n.t("Khởi động lại Netflix để áp dụng đầy đủ.", "Restart Netflix to apply."), Toast.LENGTH_SHORT).show();
                }
                rebuild.run();
            });
            row.setOnClickListener(v -> { if (sw.isEnabled()) sw.toggle(); });
            row.addView(sw);
        } else {
            TextView badge = new TextView(activity);
            badge.setText(NetflixI18n.t("ĐÃ BẬT", "ON"));
            badge.setTextColor(AuroraTokens.ensureReadableInk(pal.success, pal.cardBase, 4.8));
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(AuroraTokens.withAlpha(pal.success, pal.dark ? 40 : 28));
            badgeBg.setCornerRadius(dp(activity, 10));
            badgeBg.setStroke(dp(activity, 1), AuroraTokens.withAlpha(pal.success, 110));
            badge.setBackground(badgeBg);
            row.addView(badge);
        }
        card.addView(row);

        boolean showSub = (f == NetflixPatchFeature.APP_LOCK)
                ? NetflixSettings.isAppLockEnabledIgnorePause()
                : NetflixSettings.isActive(f);
        if (showSub) {
            View sub = buildSubOptions(activity, f, rebuild);
            if (sub != null) {
                card.addView(sub);
            }
        }
        return card;
    }

    private static View buildSubOptions(final Activity activity, NetflixPatchFeature f, final Runnable rebuild) {
        if (f == NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT) {
            int count = NetflixWaveVController.loadWatchNotes().size();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Mở sổ ghi chú timecode (" + count + ")", "Open Timecode Notes Vault (" + count + ")"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixWaveVController.openWatchNotesVaultDialog(activity, rebuild);
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.AUTO_SKIP) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isSkipIntros() ? "✓ " : "") + NetflixI18n.t("Intro", "Intros"),
                    (NetflixSettings.isSkipRecaps() ? "✓ " : "") + NetflixI18n.t("Tóm tắt", "Recaps"),
                    (NetflixSettings.isSkipCustom() ? "✓ " : "") + NetflixI18n.t("Khác", "Other"),
                    (NetflixSettings.isAutoNextEpisode() ? "✓ " : "") + NetflixI18n.t("Tự bấm Tập tiếp", "Auto Next Ep"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setSkipIntros(!NetflixSettings.isSkipIntros());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setSkipRecaps(!NetflixSettings.isSkipRecaps());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setSkipCustom(!NetflixSettings.isSkipCustom());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setAutoNextEpisode(!NetflixSettings.isAutoNextEpisode());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.DISABLE_AUTOPLAY) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isDisablePreviews() ? "✓ " : "") + NetflixI18n.t("Chặn trailer", "Stop previews"),
                    (NetflixSettings.isDisableNextEpisode() ? "✓ " : "") + NetflixI18n.t("Chặn tập tiếp", "Stop next ep"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setDisablePreviews(!NetflixSettings.isDisablePreviews());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setDisableNextEpisode(!NetflixSettings.isDisableNextEpisode());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.CUSTOM_HOLD_SPEED) {
            final int cur = NetflixSettings.getHoldSpeedX10();
            return makeChipRow(activity, new String[]{
                    (cur == 15 ? "● " : "") + "1.5x",
                    (cur == 20 ? "● " : "") + "2.0x",
                    (cur == 25 ? "● " : "") + "2.5x",
                    (cur == 30 ? "● " : "") + "3.0x",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(15); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(20); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(25); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(30); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.CUSTOM_SEEK_STEP) {
            final int cur = NetflixSettings.getSeekStepSeconds();
            return makeChipRow(activity, new String[]{
                    (cur == 5 ? "● " : "") + "5s",
                    (cur == 10 ? "● " : "") + "10s",
                    (cur == 15 ? "● " : "") + "15s",
                    (cur == 20 ? "● " : "") + "20s",
                    (cur == 30 ? "● " : "") + "30s",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(5); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(10); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(15); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(20); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(30); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.REMOVE_NAV_TABS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideTabClips() ? "✓ " : "") + "Clips",
                    (NetflixSettings.isHideTabUpNext() ? "✓ " : "") + "New & Hot",
                    (NetflixSettings.isHideTabSearch() ? "✓ " : "") + "Search",
                    (NetflixSettings.isHideTabMyNetflix() ? "✓ " : "") + "My Netflix",
                    (NetflixSettings.isHideTabGames() ? "✓ " : "") + "Games",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabClips(!NetflixSettings.isHideTabClips()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabUpNext(!NetflixSettings.isHideTabUpNext()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabSearch(!NetflixSettings.isHideTabSearch()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabMyNetflix(!NetflixSettings.isHideTabMyNetflix()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabGames(!NetflixSettings.isHideTabGames()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.AMOLED_DARK_THEME) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isAmoledElevated() ? "✓ " : "") + NetflixI18n.t("Giữ thẻ nổi #0E0E0E", "Elevated cards #0E0E0E"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAmoledElevated(!NetflixSettings.isAmoledElevated()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.WATCH_TIME_GUARD) {
            final int curMin = NetflixSettings.getWatchGuardMinutes();
            return makeChipRow(activity, new String[]{
                    (curMin == 30 ? "● " : "") + "30m",
                    (curMin == 45 ? "● " : "") + "45m",
                    (curMin == 60 ? "● " : "") + "60m",
                    (curMin == 90 ? "● " : "") + "90m",
                    (curMin == 120 ? "● " : "") + "120m",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(30); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(45); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(60); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(90); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(120); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.APP_LOCK) {
            final int curSec = NetflixSettings.getAppLockTimeoutSec();
            final int[] targets = {0, 60, 300, 900};
            Runnable[] actions = new Runnable[targets.length];
            for (int i = 0; i < targets.length; i++) {
                final int nextSec = targets[i];
                actions[i] = new Runnable() {
                    @Override
                    public void run() {
                        if (nextSec > curSec && NetflixSettings.isAppLockEnabledIgnorePause()) {
                            NetflixAppLock.confirmSensitiveChange(activity, new Runnable() {
                                @Override
                                public void run() {
                                    NetflixSettings.setAppLockTimeoutSec(nextSec);
                                    rebuild.run();
                                }
                            }, rebuild);
                        } else {
                            NetflixSettings.setAppLockTimeoutSec(nextSec);
                            rebuild.run();
                        }
                    }
                };
            }
            return makeChipRow(activity, new String[]{
                    (curSec == 0 ? "● " : "") + NetflixI18n.t("Ngay lập tức", "Immediate"),
                    (curSec == 60 ? "● " : "") + "1m",
                    (curSec == 300 ? "● " : "") + "5m",
                    (curSec == 900 ? "● " : "") + "15m",
            }, actions);
        }
        if (f == NetflixPatchFeature.HIDE_DEVICE_IDS) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isSpoofAndroidId() ? "✓ " : "") + "ANDROID_ID",
                    (NetflixSettings.isZeroAdId() ? "✓ " : "") + NetflixI18n.t("Xóa GAID", "Zero GAID"),
                    (NetflixSettings.isMinimizeNetFp() ? "✓ " : "") + NetflixI18n.t("Ẩn IP/SSID LAN", "Hide LAN/SSID"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSpoofAndroidId(!NetflixSettings.isSpoofAndroidId()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setZeroAdId(!NetflixSettings.isZeroAdId()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setMinimizeNetFp(!NetflixSettings.isMinimizeNetFp()); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isSpoofWifi() ? "✓ " : "") + NetflixI18n.t("Giả lập Wi-Fi", "Report Wi-Fi"),
                    (NetflixSettings.isHideVpn() ? "✓ " : "") + NetflixI18n.t("Ẩn VPN", "Hide VPN"),
                    (NetflixSettings.isHideCarrier() ? "✓ " : "") + NetflixI18n.t("Ẩn nhà mạng", "Hide Carrier"),
                    NetflixI18n.t("Tên nhà mạng", "Carrier Name")
                            + (NetflixSettings.getCustomCarrierName().isEmpty() ? "" : ": " + NetflixSettings.getCustomCarrierName()),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSpoofWifi(!NetflixSettings.isSpoofWifi()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideVpn(!NetflixSettings.isHideVpn()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideCarrier(!NetflixSettings.isHideCarrier()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { promptCustomCarrierDialog(activity, rebuild); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.UNLOCK_CODECS_HDR) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isForceAv1() ? "✓ " : "") + "AV1",
                    (NetflixSettings.isForceHdr10() ? "✓ " : "") + "HDR10",
                    (NetflixSettings.isForceDolbyVision() ? "✓ " : "") + "Dolby Vision",
                    (NetflixSettings.isForceAv1Hdr10Plus() ? "✓ " : "") + "AV1 HDR10+",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setForceAv1(!NetflixSettings.isForceAv1()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setForceHdr10(!NetflixSettings.isForceHdr10()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setForceDolbyVision(!NetflixSettings.isForceDolbyVision()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setForceAv1Hdr10Plus(!NetflixSettings.isForceAv1Hdr10Plus()); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isForceSdr() ? "✓ " : "") + NetflixI18n.t("Ép SDR (Tắt HDR cho màn tối)", "Force SDR (Disable HDR)"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setForceSdr(!NetflixSettings.isForceSdr()); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.DECLUTTER_HOME_FEED) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideBillboard() ? "✓ " : "") + "Billboard",
                    (NetflixSettings.isHideComingSoon() ? "✓ " : "") + NetflixI18n.t("Sắp ra mắt", "Coming Soon"),
                    (NetflixSettings.isHideTopTen() ? "✓ " : "") + "Top 10",
                    (NetflixSettings.isHideTrendingClips() ? "✓ " : "") + NetflixI18n.t("Clips / Xu hướng", "Clips / Trending"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBillboard(!NetflixSettings.isHideBillboard()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideComingSoon(!NetflixSettings.isHideComingSoon()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTopTen(!NetflixSettings.isHideTopTen()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTrendingClips(!NetflixSettings.isHideTrendingClips()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isOfflineMultiChannel() ? "✓ " : "") + NetflixI18n.t("Âm thanh đa kênh", "Multi-channel audio"),
                    (NetflixSettings.isOfflineForceEnable() ? "✓ " : "") + NetflixI18n.t("Ép bật tải về", "Force enable downloads"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setOfflineMultiChannel(!NetflixSettings.isOfflineMultiChannel()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setOfflineForceEnable(!NetflixSettings.isOfflineForceEnable()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PLAYER_SWIPE_GESTURES) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isSwipeBrightness() ? "✓ " : "") + NetflixI18n.t("Trái: Độ sáng", "Left: Brightness"),
                    (NetflixSettings.isSwipeVolume() ? "✓ " : "") + NetflixI18n.t("Phải: Âm lượng", "Right: Volume"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeBrightness(!NetflixSettings.isSwipeBrightness()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeVolume(!NetflixSettings.isSwipeVolume()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);

            final String cur = NetflixSettings.getCatalogLocale();
            final String[] locales = new String[]{"en-US", "en-GB", "ja", "ko", "zh-Hant", "fr", "es", "de"};
            final String[] labels = new String[]{
                    "English (US)", "English (UK)", "日本語 (JP)", "한국어 (KR)", "中文 (TW)", "Français", "Español", "Deutsch"
            };
            String[] chipTexts = new String[locales.length];
            Runnable[] chipActions = new Runnable[locales.length];
            for (int i = 0; i < locales.length; i++) {
                final String tag = locales[i];
                chipTexts[i] = (tag.equalsIgnoreCase(cur) ? "● " : "") + labels[i];
                chipActions[i] = new Runnable() {
                    @Override
                    public void run() {
                        NetflixSettings.setCatalogLocale(tag);
                        Toast.makeText(
                                activity,
                                NetflixI18n.t(
                                        "Đã chọn kho " + tag + ". Khởi động lại Netflix để nạp lại toàn bộ danh sách.",
                                        "Catalog locale set to " + tag + ". Restart Netflix to reload browse rows."
                                ),
                                Toast.LENGTH_SHORT
                        ).show();
                        rebuild.run();
                    }
                };
            }
            box.addView(makeChipRow(activity, chipTexts, chipActions));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isCatalogMergeTracks() ? "✓ " : "")
                            + NetflixI18n.t("Giữ phụ đề gốc", "Keep original subs"),
                    NetflixI18n.t("Mở Ngôn ngữ Profile", "Profile Languages"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setCatalogMergeTracks(!NetflixSettings.isCatalogMergeTracks());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixRuntime.openProfileLanguages(activity);
                        }
                    }
            }));
            return box;
        }
        if (f == NetflixPatchFeature.AUTO_SELECT_PROFILE) {
            String savedName = NetflixSettings.getDefaultProfileName();
            String savedGuid = NetflixSettings.getDefaultProfileGuid();
            String savedLabel = !savedName.isEmpty()
                    ? savedName
                    : (!savedGuid.isEmpty() ? savedGuid.substring(0, Math.min(8, savedGuid.length())) : NetflixI18n.t("Chưa lưu (tự nhớ lần tới)", "Not saved yet"));
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            TextView info = new TextView(activity);
            info.setText(NetflixI18n.t("Hồ sơ mặc định: ", "Default profile: ") + savedLabel);
            info.setTextColor(activePalette(activity).textSecondary);
            info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            info.setPadding(0, dp(activity, 4), 0, dp(activity, 2));
            box.addView(info);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isAutoProfileColdOnly() ? "✓ " : "") + NetflixI18n.t("Chỉ lần mở app", "Cold launch only"),
                    NetflixI18n.t("Đặt lại hồ sơ", "Reset profile"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setAutoProfileColdOnly(!NetflixSettings.isAutoProfileColdOnly());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setDefaultProfileGuid("");
                            NetflixSettings.setDefaultProfileName("");
                            rebuild.run();
                        }
                    }
            }));
            return box;
        }
        if (f == NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final String curColor = NetflixSettings.getSubtitleColor();
            box.addView(makeChipRow(activity, new String[]{
                    ("white".equals(curColor) ? "● " : "") + NetflixI18n.t("Trắng", "White"),
                    ("yellow".equals(curColor) ? "● " : "") + NetflixI18n.t("Vàng", "Yellow"),
                    ("cyan".equals(curColor) ? "● " : "") + NetflixI18n.t("Xanh ngọc", "Cyan"),
                    ("lime".equals(curColor) ? "● " : "") + NetflixI18n.t("Xanh lá", "Lime"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("white"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("yellow"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("cyan"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("lime"); rebuild.run(); } },
            }));
            final int curSize = NetflixSettings.getSubtitleSizePercent();
            box.addView(makeChipRow(activity, new String[]{
                    (curSize == 75 ? "● " : "") + "75%",
                    (curSize == 100 ? "● " : "") + "100%",
                    (curSize == 125 ? "● " : "") + "125%",
                    (curSize == 150 ? "● " : "") + "150%",
                    (curSize == 175 ? "● " : "") + "175%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(75); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(100); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(125); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(150); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(175); rebuild.run(); } },
            }));
            final String curBg = NetflixSettings.getSubtitleBgOpacity();
            final String curEdge = NetflixSettings.getSubtitleEdgeStyle();
            box.addView(makeChipRow(activity, new String[]{
                    ("NONE".equals(curBg) ? "● " : "") + NetflixI18n.t("Không nền", "No BG"),
                    ("SEMI_TRANSPARENT".equals(curBg) ? "● " : "") + NetflixI18n.t("Nền mờ", "Semi BG"),
                    ("DROP_SHADOW".equals(curEdge) ? "● " : "") + NetflixI18n.t("Bóng đổ", "Shadow"),
                    ("UNIFORM".equals(curEdge) ? "● " : "") + NetflixI18n.t("Viền đen", "Outline"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBgOpacity("NONE"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBgOpacity("SEMI_TRANSPARENT"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleEdgeStyle("DROP_SHADOW"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleEdgeStyle("UNIFORM"); rebuild.run(); } },
            }));
            final int curMargin = NetflixSettings.getSubtitleBottomMarginPct();
            box.addView(makeChipRow(activity, new String[]{
                    (curMargin == 2 ? "● " : "") + NetflixI18n.t("Đáy 2%", "Margin 2%"),
                    (curMargin == 5 ? "● " : "") + "5%",
                    (curMargin == 8 ? "● " : "") + "8%",
                    (curMargin == 14 ? "● " : "") + "14%",
                    (curMargin == 22 ? "● " : "") + "22%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(2); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(5); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(8); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(14); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(22); rebuild.run(); } },
            }));
            final String curFont = NetflixSettings.getSubtitleFontFamily();
            box.addView(makeChipRow(activity, new String[]{
                    ("default".equals(curFont) ? "● " : "") + NetflixI18n.t("Font gốc", "Default"),
                    ("bold".equals(curFont) ? "● " : "") + NetflixI18n.t("Đậm Bold", "Bold"),
                    ("serif".equals(curFont) ? "● " : "") + "Serif",
                    ("mono".equals(curFont) ? "● " : "") + "Mono",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("default"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("bold"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("serif"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("mono"); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int cur = NetflixSettings.getPersistentSpeedX100();
            box.addView(makeChipRow(activity, new String[]{
                    (cur == 100 ? "● " : "") + "1.0x",
                    (cur == 125 ? "● " : "") + "1.25x",
                    (cur == 150 ? "● " : "") + "1.5x",
                    (cur == 175 ? "● " : "") + "1.75x",
                    (cur == 200 ? "● " : "") + "2.0x",
                    (cur == 250 ? "● " : "") + "2.5x",
                    (cur == 300 ? "● " : "") + "3.0x",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(100); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(125); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(150); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(175); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(200); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(250); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(300); rebuild.run(); } },
            }));
            final int maxX10 = NetflixSettings.getSpeedSliderMaxX10();
            box.addView(makeChipRow(activity, new String[]{
                    (maxX10 == 20 ? "● " : "") + NetflixI18n.t("Trần 2.0x", "Max 2.0x"),
                    (maxX10 == 25 ? "● " : "") + NetflixI18n.t("Trần 2.5x", "Max 2.5x"),
                    (maxX10 == 30 ? "● " : "") + NetflixI18n.t("Trần 3.0x", "Max 3.0x"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSpeedSliderMaxX10(20); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSpeedSliderMaxX10(25); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSpeedSliderMaxX10(30); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.BLOCK_UMA_POPUPS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isBlockHardUma() ? "✓ " : "") + NetflixI18n.t("Chặn cả hộp thoại bắt buộc", "Block critical/blocking UMAs"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setBlockHardUma(!NetflixSettings.isBlockHardUma());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.SANITIZE_SHARE_LINKS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isStripShareLocale() ? "✓ " : "") + NetflixI18n.t("Gỡ mã vùng (/vn/) khỏi link", "Strip locale prefix (/vn/)"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setStripShareLocale(!NetflixSettings.isStripShareLocale());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.AUDIO_VOLUME_BOOST) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int curDb = NetflixSettings.getAudioBoostDb();
            box.addView(makeChipRow(activity, new String[]{
                    (curDb == 0 ? "● " : "") + "0 dB",
                    (curDb == 3 ? "● " : "") + "+3 dB",
                    (curDb == 6 ? "● " : "") + "+6 dB",
                    (curDb == 9 ? "● " : "") + "+9 dB",
                    (curDb == 12 ? "● " : "") + "+12 dB",
                    (curDb == 15 ? "● " : "") + "+15 dB",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(0); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(3); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(6); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(9); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(12); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(15); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
            }));
            final String curPreset = NetflixSettings.getAudioDspPreset();
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixAudioDsp.PRESET_OFF.equals(curPreset) ? "● " : "") + NetflixI18n.t("DSP: Tắt", "DSP: Off"),
                    (NetflixAudioDsp.PRESET_NIGHT_DRC.equals(curPreset) ? "● " : "") + NetflixI18n.t("Đêm (DRC)", "Night DRC"),
                    (NetflixAudioDsp.PRESET_DIALOGUE.equals(curPreset) ? "● " : "") + NetflixI18n.t("Thoại rõ", "Dialogue"),
                    (NetflixAudioDsp.PRESET_CINEMA_BASS.equals(curPreset) ? "● " : "") + NetflixI18n.t("Cinema Bass", "Cinema Bass"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_OFF); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_NIGHT_DRC); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_DIALOGUE); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CINEMA_BASS); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.HIDE_PLAYER_BUTTONS) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideBtnMoments() ? "✓ " : "") + "Moments",
                    (NetflixSettings.isHideBtnCast() ? "✓ " : "") + "Cast",
                    (NetflixSettings.isHideBtnLock() ? "✓ " : "") + NetflixI18n.t("Khóa", "Lock"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnMoments(!NetflixSettings.isHideBtnMoments()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnCast(!NetflixSettings.isHideBtnCast()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnLock(!NetflixSettings.isHideBtnLock()); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideBtnReport() ? "✓ " : "") + NetflixI18n.t("Báo lỗi", "Report"),
                    (NetflixSettings.isHideBtnNext() ? "✓ " : "") + NetflixI18n.t("Tập tiếp", "Next Ep"),
                    (NetflixSettings.isHideBtnKeyPlays() ? "✓ " : "") + "Key Plays",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnReport(!NetflixSettings.isHideBtnReport()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnNext(!NetflixSettings.isHideBtnNext()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnKeyPlays(!NetflixSettings.isHideBtnKeyPlays()); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.PREFERRED_LANGUAGE) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final String curAudio = NetflixSettings.getPrefAudioLang();
            TextView aLbl = new TextView(activity);
            aLbl.setText(NetflixI18n.t("Âm thanh ưu tiên:", "Preferred Audio:"));
            aLbl.setTextColor(activePalette(activity).textSecondary);
            aLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            aLbl.setPadding(0, dp(activity, 4), 0, dp(activity, 2));
            box.addView(aLbl);
            box.addView(makeChipRow(activity, new String[]{
                    ("default".equals(curAudio) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                    ("original".equals(curAudio) ? "● " : "") + NetflixI18n.t("Bản gốc", "Original"),
                    ("en".equals(curAudio) ? "● " : "") + "EN",
                    ("ja".equals(curAudio) ? "● " : "") + "JA",
                    ("ko".equals(curAudio) ? "● " : "") + "KO",
                    ("vi".equals(curAudio) ? "● " : "") + "VI",
                    ("zh".equals(curAudio) ? "● " : "") + "ZH",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("default"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("original"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("en"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("ja"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("ko"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("vi"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("zh"); rebuild.run(); } },
            }));
            final String curSub = NetflixSettings.getPrefSubLang();
            TextView sLbl = new TextView(activity);
            sLbl.setText(NetflixI18n.t("Phụ đề ưu tiên:", "Preferred Subtitle:"));
            sLbl.setTextColor(activePalette(activity).textSecondary);
            sLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            sLbl.setPadding(0, dp(activity, 4), 0, dp(activity, 2));
            box.addView(sLbl);
            box.addView(makeChipRow(activity, new String[]{
                    ("default".equals(curSub) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                    ("vi".equals(curSub) ? "● " : "") + "VI",
                    ("en".equals(curSub) ? "● " : "") + "EN",
                    ("ja".equals(curSub) ? "● " : "") + "JA",
                    ("ko".equals(curSub) ? "● " : "") + "KO",
                    ("zh".equals(curSub) ? "● " : "") + "ZH",
                    ("off".equals(curSub) ? "● " : "") + NetflixI18n.t("Tắt", "Off"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("default"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("vi"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("en"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("ja"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("ko"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("zh"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("off"); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.CUSTOM_CONTROLS_TIMEOUT) {
            final int curMs = NetflixSettings.getControlsTimeoutMs();
            return makeChipRow(activity, new String[]{
                    (curMs == 1500 ? "● " : "") + "1.5s",
                    (curMs == 3000 ? "● " : "") + "3s",
                    (curMs == 5000 ? "● " : "") + "5s",
                    (curMs == 10000 ? "● " : "") + "10s",
                    (curMs == 0 ? "● " : "") + NetflixI18n.t("Không tự ẩn", "Never"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(1500); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(3000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(5000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(10000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(0); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PLAYER_ORIENTATION) {
            final String cur = NetflixSettings.getPlayerOrientationMode();
            return makeChipRow(activity, new String[]{
                    (NetflixRotationLock.ORIENT_DEFAULT.equals(cur) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                    (NetflixRotationLock.ORIENT_AUTO_SENSOR.equals(cur) ? "● " : "") + NetflixI18n.t("Tự xoay", "Auto"),
                    (NetflixRotationLock.ORIENT_LANDSCAPE.equals(cur) ? "● " : "") + NetflixI18n.t("Ngang", "Land"),
                    (NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE.equals(cur) ? "● " : "") + NetflixI18n.t("Ngang ngược", "Rev Land"),
                    (NetflixRotationLock.ORIENT_SENSOR_LANDSCAPE.equals(cur) ? "● " : "") + NetflixI18n.t("Ngang 2 chiều", "Sensor Land"),
                    (NetflixRotationLock.ORIENT_PORTRAIT.equals(cur) ? "● " : "") + NetflixI18n.t("Dọc", "Portrait"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_DEFAULT); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_AUTO_SENSOR); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_LANDSCAPE); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_SENSOR_LANDSCAPE); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_PORTRAIT); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.CINEMA_NIGHT_FILTER) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int dim = NetflixSettings.getNightDimPercent();
            box.addView(makeChipRow(activity, new String[]{
                    (dim == 0 ? "● " : "") + "Dim 0%",
                    (dim == 20 ? "● " : "") + "20%",
                    (dim == 40 ? "● " : "") + "40%",
                    (dim == 60 ? "● " : "") + "60%",
                    (dim == 75 ? "● " : "") + "75%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(0); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(20); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(40); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(60); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(75); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
            }));
            final String tint = NetflixSettings.getNightTintMode();
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixPlayerToolbox.TINT_OFF.equals(tint) ? "● " : "") + NetflixI18n.t("Không màu", "No Tint"),
                    (NetflixPlayerToolbox.TINT_WARM.equals(tint) ? "● " : "") + NetflixI18n.t("Ấm 3400K", "Warm"),
                    (NetflixPlayerToolbox.TINT_CANDLE.equals(tint) ? "● " : "") + NetflixI18n.t("Nến 2700K", "Candle"),
                    (NetflixPlayerToolbox.TINT_AMBER.equals(tint) ? "● " : "") + NetflixI18n.t("Hổ phách", "Amber"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_OFF); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_WARM); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_CANDLE); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_AMBER); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.PLAYER_AB_LOOP) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isShowPlayerToolboxPill() ? "✓ " : "") + NetflixI18n.t("Hiện nút nổi X0R trong trình phát", "Show floating X0R pill in player"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setShowPlayerToolboxPill(!NetflixSettings.isShowPlayerToolboxPill());
                            NetflixPlayerToolbox.refreshActivePlayerUi();
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.APP_REFRESH_RATE) {
            final String cur = NetflixSettings.getRefreshRateMode();
            return makeChipRow(activity, new String[]{
                    (NetflixLifecycleController.HZ_AUTO.equals(cur) ? "● " : "") + "Auto",
                    (NetflixLifecycleController.HZ_SMART.equals(cur) ? "● " : "") + NetflixI18n.t("Thông minh 120/60Hz", "Smart 120/60Hz"),
                    (NetflixLifecycleController.HZ_120.equals(cur) ? "● " : "") + "120Hz",
                    (NetflixLifecycleController.HZ_90.equals(cur) ? "● " : "") + "90Hz",
                    (NetflixLifecycleController.HZ_60.equals(cur) ? "● " : "") + "60Hz",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_AUTO); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_SMART); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_120); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_90); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_60); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.EAR_HEALTH_GUARD) {
            final int curMin = NetflixSettings.getEarHealthThresholdMin();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Mở bảng Bảo vệ thính giác", "Open Ear Health Studio"),
                    (curMin == 30 ? "● " : "") + "30m",
                    (curMin == 45 ? "● " : "") + "45m",
                    (curMin == 60 ? "● " : "") + "60m",
                    (curMin == 90 ? "● " : "") + "90m",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixEarHealthGuard.showDialog(activity, rebuild); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(30); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(45); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(60); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(90); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES) {
            final String route = NetflixDeviceAudioProfile.detectCurrentRoute(activity);
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Tùy chỉnh Hồ sơ Thiết bị", "Configure Device Profiles")
                            + " (" + NetflixDeviceAudioProfile.routeLabel(route) + ")",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixDeviceAudioProfile.showDialog(activity, rebuild); } },
            });
        }
        if (f == NetflixPatchFeature.VOLUME_KEY_SEEK) {
            final int curHold = NetflixSettings.getVolumeKeyHoldMs();
            final int step = NetflixSettings.getSeekStepSeconds();
            return makeChipRow(activity, new String[]{
                    (curHold == 350 ? "● " : "") + "350ms",
                    (curHold == 450 ? "● " : "") + "450ms",
                    (curHold == 600 ? "● " : "") + "600ms",
                    NetflixI18n.t("Bước tua: ±" + step + "s", "Seek step: ±" + step + "s"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setVolumeKeyHoldMs(350); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVolumeKeyHoldMs(450); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVolumeKeyHoldMs(600); rebuild.run(); } },
                    new Runnable() {
                        @Override
                        public void run() {
                            int next = step == 10 ? 15 : (step == 15 ? 20 : (step == 20 ? 30 : 10));
                            NetflixSettings.setSeekStepSeconds(next);
                            rebuild.run();
                        }
                    },
            });
        }
        if (f == NetflixPatchFeature.AUDIO_CHANNEL_BALANCE) {
            final int bal = NetflixSettings.getAudioBalancePct();
            return makeChipRow(activity, new String[]{
                    (bal == -100 ? "● " : "") + "100% L",
                    (bal == -50 ? "● " : "") + "50% L",
                    (bal == 0 ? "● " : "") + NetflixI18n.t("Giữa", "Center"),
                    (bal == 50 ? "● " : "") + "50% R",
                    (bal == 100 ? "● " : "") + "100% R",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(-100); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(-50); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(0); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(50); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(100); NetflixAudioDsp.refresh(); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.WATCHLIST_NOTES) {
            int count = NetflixWatchlistNotes.list().size();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Mở Sổ tay phim", "Open Watchlist Notes") + " (" + count + ")",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixWatchlistNotes.showDialog(activity, rebuild); } },
            });
        }
        if (f == NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE) {
            final int pct = NetflixSettings.getBrowseFontScalePct();
            return makeChipRow(activity, new String[]{
                    (pct == 85 ? "● " : "") + "85%",
                    (pct == 95 ? "● " : "") + "95%",
                    (pct == 100 ? "● " : "") + "100%",
                    (pct == 115 ? "● " : "") + "115%",
                    (pct == 125 ? "● " : "") + "125%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(85); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(95); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(100); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(115); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(125); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.STORAGE_ARTWORK_CLEANER) {
            long bytes = NetflixWaveRStudio.measureCleanableCacheBytes(activity);
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Dọn cache ngay", "Clean Cache Now") + " (" + NetflixWaveRStudio.formatBytes(bytes) + ")",
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            long freed = NetflixWaveRStudio.cleanSafeCache(activity);
                            Toast.makeText(activity,
                                    NetflixI18n.t("Đã giải phóng: ", "Reclaimed: ") + NetflixWaveRStudio.formatBytes(freed),
                                    Toast.LENGTH_SHORT).show();
                            rebuild.run();
                        }
                    },
            });
        }
        if (f == NetflixPatchFeature.NETWORK_PROXY) {
            String summary = NetflixSettings.getProxySummary();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Cấu hình Proxy", "Configure Proxy") + (summary.isEmpty() ? "" : ": " + summary),
                    NetflixI18n.t("Xóa Proxy", "Clear Proxy"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { promptProxyDialog(activity, rebuild); } },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixProxyRouter.parseAndSaveProxyUri("");
                            rebuild.run();
                        }
                    }
            });
        }
        return null;
    }

    private static void promptCustomCarrierDialog(final Activity activity, final Runnable rebuild) {
        if (NetflixAppLock.isLocked()) {
            return;
        }
        final EditText et = new EditText(activity);
        et.setSingleLine(true);
        et.setHint(NetflixI18n.t("Để trống để ẩn hoàn toàn (VD: Viettel)", "Leave blank to hide (e.g. T-Mobile)"));
        et.setText(NetflixSettings.getCustomCarrierName());
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Tên nhà mạng giả lập", "Custom Carrier Name"))
                .setView(et)
                .setPositiveButton(NetflixI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        NetflixSettings.setCustomCarrierName(et.getText().toString());
                        rebuild.run();
                    }
                })
                .setNegativeButton(NetflixI18n.t("Hủy", "Cancel"), null)
                .create();
        NetflixAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static void promptProxyDialog(final Activity activity, final Runnable rebuild) {
        if (NetflixAppLock.isLocked()) {
            return;
        }
        final EditText et = new EditText(activity);
        et.setSingleLine(true);
        et.setHint("socks5://127.0.0.1:9050  or  http://user:pass@host:port");
        String curHost = NetflixSettings.getProxyHost();
        int curPort = NetflixSettings.getProxyPort();
        if (!curHost.isEmpty() && curPort > 0) {
            String curUser = NetflixSettings.getProxyUser();
            String curPass = NetflixSettings.getProxyPass();
            String auth = (!curUser.isEmpty()) ? (curUser + (!curPass.isEmpty() ? ":" + curPass : "") + "@") : "";
            et.setText(NetflixSettings.getProxyType() + "://" + auth + curHost + ":" + curPort);
        }
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Cấu hình Proxy riêng cho Netflix", "Configure Netflix Proxy"))
                .setView(et)
                .setPositiveButton(NetflixI18n.t("Áp dụng", "Apply"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        boolean ok = NetflixProxyRouter.parseAndSaveProxyUri(et.getText().toString());
                        Toast.makeText(activity, ok
                                ? NetflixI18n.t("Đã cập nhật Proxy.", "Proxy updated.")
                                : NetflixI18n.t("Định dạng không hợp lệ (host:port).", "Invalid proxy format (host:port)."),
                                Toast.LENGTH_SHORT).show();
                        rebuild.run();
                    }
                })
                .setNegativeButton(NetflixI18n.t("Hủy", "Cancel"), null)
                .create();
        NetflixAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static View makeWatchStatsCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        int todayMin = NetflixSettings.getWatchSecondsToday() / 60;
        int totalMin = NetflixSettings.getWatchSecondsTotal() / 60;
        int skips = NetflixSettings.getAutoSkipsCount();
        int ads = NetflixSettings.getAdsSkippedCount();

        TextView title = new TextView(activity);
        title.setText(NetflixI18n.t("Thống kê xem phim cục bộ (100% offline)", "Local Watch Stats (100% on-device)"));
        title.setTextColor(pal.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        TextView stats = new TextView(activity);
        stats.setText(NetflixI18n.t(
                "Hôm nay: " + todayMin + " phút  •  Tổng: " + totalMin + " phút  •  Skip Intro/Recap: " + skips + "  •  QC đã chặn: " + ads,
                "Today: " + todayMin + "m  •  Total: " + totalMin + "m  •  Auto-Skips: " + skips + "  •  Ads Skipped: " + ads));
        stats.setTextColor(pal.textSecondary);
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        stats.setPadding(0, dp(activity, 4), 0, 0);
        card.addView(stats);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Đặt lại thống kê", "Reset Stats"),
        }, new Runnable[]{
                new Runnable() {
                    @Override
                    public void run() {
                        NetflixSettings.resetWatchStats();
                        rebuild.run();
                    }
                }
        }));
        return card;
    }

    private static View makeQuickProfilesCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        TextView tv = new TextView(activity);
        tv.setText(NetflixI18n.t("Hồ sơ nhanh 1 chạm (Quick Profiles)", "1-Tap Quick Profiles"));
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("🌙 Rạp đêm", "🌙 Cinema Night"),
                NetflixI18n.t("📚 Học ngoại ngữ", "📚 Language Study"),
                NetflixI18n.t("🍿 Cày phim", "🍿 Binge Auto"),
                NetflixI18n.t("🛡 Riêng tư Max", "🛡 Privacy Max"),
                NetflixI18n.t("↺ Gốc (Stock)", "↺ Pure Stock"),
        }, new Runnable[]{
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "cinema_night", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "language_study", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "binge_auto", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "privacy_max", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "pure_stock", rebuild); } },
        }));
        return card;
    }

    private static void applyQuickProfile(final Activity activity, final String profile, final Runnable rebuild) {
        Runnable apply = new Runnable() {
            @Override
            public void run() {
                if ("pure_stock".equals(profile)) {
                    NetflixSettings.setPaused(true);
                } else {
                    NetflixSettings.setPaused(false);
                    if ("cinema_night".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true);
                        NetflixSettings.setNightDimPercent(30);
                        NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_WARM);
                        enableIfApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
                        NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_NIGHT_DRC);
                        enableIfApplied(NetflixPatchFeature.AMOLED_DARK_THEME, true);
                    } else if ("language_study".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.PLAYER_AB_LOOP, true);
                        enableIfApplied(NetflixPatchFeature.SCENE_BOOKMARKS, true);
                        enableIfApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED, true);
                        enableIfApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
                        enableIfApplied(NetflixPatchFeature.PREFERRED_LANGUAGE, true);
                        enableIfApplied(NetflixPatchFeature.DISABLE_PAUSE_TIMEOUT, true);
                    } else if ("binge_auto".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.AUTO_SKIP, true);
                        enableIfApplied(NetflixPatchFeature.SKIP_STILL_WATCHING, true);
                        enableIfApplied(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK, true);
                        enableIfApplied(NetflixPatchFeature.KEEP_SCREEN_AWAKE, true);
                        enableIfApplied(NetflixPatchFeature.SKIP_ADS, true);
                        enableIfApplied(NetflixPatchFeature.HIDE_PAUSE_ADS, true);
                    } else if ("privacy_max".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.BLOCK_TELEMETRY, true);
                        enableIfApplied(NetflixPatchFeature.HIDE_DEVICE_IDS, true);
                        enableIfApplied(NetflixPatchFeature.SANITIZE_SHARE_LINKS, true);
                        enableIfApplied(NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS, true);
                        enableIfApplied(NetflixPatchFeature.BLOCK_UMA_POPUPS, true);
                    }
                }
                NetflixRuntime.refreshAudioVolumeBoost();
                NetflixRuntime.refreshActiveKeepScreenAwake();
                NetflixPlayerToolbox.refreshActivePlayerUi();
                NetflixLifecycleController.applyRefreshRate(activity);
                Toast.makeText(activity,
                        NetflixI18n.t("Đã áp dụng hồ sơ: ", "Applied profile: ") + profile,
                        Toast.LENGTH_SHORT).show();
                rebuild.run();
            }
        };
        if ("pure_stock".equals(profile)) {
            NetflixAppLock.confirmSensitiveChange(activity, apply, rebuild);
        } else {
            apply.run();
        }
    }

    private static void enableIfApplied(NetflixPatchFeature f, boolean enabled) {
        if (NetflixSettings.isApplied(f) && f.isToggleable()) {
            NetflixSettings.setFeatureEnabled(f, enabled);
        }
    }

    private static View makeSleepTimerCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        int rem = NetflixRuntime.getSleepTimerRemainingMinutes();
        boolean endEp = NetflixRuntime.isSleepAtEndOfEpisode();
        TextView tv = new TextView(activity);
        String status = endEp
                ? NetflixI18n.t(" (Dừng hết tập)", " (End of Episode)")
                : (rem > 0
                ? " (" + rem + NetflixI18n.t(" phút còn lại)", "m left)")
                : NetflixI18n.t(" (Đang tắt)", " (Off)"));
        tv.setText(NetflixI18n.t("Hẹn giờ ngủ", "Sleep Timer") + status);
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Tắt", "Off"), "15m", "30m", "45m", "60m", "+10m",
                NetflixI18n.t("Hết tập", "End of Ep"),
        }, new Runnable[]{
                new Runnable() { @Override public void run() { NetflixRuntime.cancelSleepTimer(); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(15); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(30); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(45); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(60); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.extendSleepTimer(10); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepAtEndOfEpisode(); rebuild.run(); } },
        }));
        return card;
    }

    private static View makeQuickActionsCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 10);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(activity, 20));
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        boolean first = true;
        if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                && NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
            Button cats = makeChipButton(activity, NetflixI18n.t("Thể loại ẩn (4799)", "Hidden Categories (4799)"));
            cats.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openHiddenCategories(activity);
                }
            });
            row.addView(cats);
            first = false;

            Button surprise = makeChipButton(activity, NetflixI18n.t("Ngẫu nhiên", "Surprise Me"));
            ((LinearLayout.LayoutParams) surprise.getLayoutParams()).setMarginStart(dp(activity, 8));
            surprise.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openSurpriseMe(activity);
                }
            });
            row.addView(surprise);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)) {
            Button earBtn = makeChipButton(activity, NetflixI18n.t("Bảo vệ thính giác", "Ear Health"));
            if (!first) {
                ((LinearLayout.LayoutParams) earBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            earBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixEarHealthGuard.showDialog(activity, rebuild);
                }
            });
            row.addView(earBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            Button profBtn = makeChipButton(activity, NetflixI18n.t("Hồ sơ Âm thanh", "Device Audio"));
            if (!first) {
                ((LinearLayout.LayoutParams) profBtn.getLayoutParams()).leftMargin = dp(activity, 8);
            }
            first = false;
            profBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixDeviceAudioProfile.showDialog(activity, rebuild);
                }
            });
            row.addView(profBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES)) {
            Button notesBtn = makeChipButton(activity, NetflixI18n.t("Sổ tay phim", "Watchlist Notes")
                    + " (" + NetflixWatchlistNotes.list().size() + ")");
            if (!first) {
                ((LinearLayout.LayoutParams) notesBtn.getLayoutParams()).leftMargin = dp(activity, 8);
            }
            first = false;
            notesBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixWatchlistNotes.showDialog(activity, rebuild);
                }
            });
            row.addView(notesBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.NF_LOCAL_WATCH_NOTES_VAULT)) {
            Button tcNotesBtn = makeChipButton(activity, NetflixI18n.t("Ghi chú Timecode", "Timecode Notes")
                    + " (" + NetflixWaveVController.loadWatchNotes().size() + ")");
            if (!first) {
                ((LinearLayout.LayoutParams) tcNotesBtn.getLayoutParams()).leftMargin = dp(activity, 8);
            }
            first = false;
            tcNotesBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixWaveVController.openWatchNotesVaultDialog(activity, rebuild);
                }
            });
            row.addView(tcNotesBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)) {
            Button profLang = makeChipButton(activity, NetflixI18n.t("Ngôn ngữ Profile", "Profile Languages"));
            if (!first) {
                ((LinearLayout.LayoutParams) profLang.getLayoutParams()).leftMargin = dp(activity, 8);
            }
            profLang.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openProfileLanguages(activity);
                }
            });
            row.addView(profLang);
        }

        hsv.addView(row);
        card.addView(hsv);
        return card;
    }

    private static View makeBackupAndLogsCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        TextView tv = new TextView(activity);
        tv.setText(NetflixI18n.t("Sao lưu & Nhật ký chẩn đoán", "Backup & Diagnostic Logs"));
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Sao chép JSON", "Copy JSON"),
                NetflixI18n.t("Nhập JSON", "Import JSON"),
                NetflixI18n.t("Xem Log", "View Logs"),
                NetflixI18n.t("Đặt lại", "Reset"),
        }, new Runnable[]{
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                ClipData clip = ClipData.newPlainText("zaxor_netflix_settings", NetflixSettings.exportJson());
                                if (android.os.Build.VERSION.SDK_INT >= 24) {
                                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                                    clip.getDescription().setExtras(extras);
                                }
                                cm.setPrimaryClip(clip);
                                Toast.makeText(activity, NetflixI18n.t("Đã sao chép JSON cài đặt.", "Copied settings JSON."), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable ignored) {}
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        Runnable doImport = new Runnable() {
                            @Override
                            public void run() {
                                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                                    CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(activity);
                                    int n = NetflixSettings.importJson(cs == null ? "" : cs.toString());
                                    if (n >= 0) {
                                        NetflixRuntime.refreshAudioVolumeBoost();
                                        NetflixRuntime.refreshActiveKeepScreenAwake();
                                        NetflixPlayerToolbox.refreshActivePlayerUi();
                                        NetflixLifecycleController.applyRefreshRate(activity);
                                        Toast.makeText(activity, NetflixI18n.t("Đã nhập " + n + " mục.", "Imported " + n + " keys."), Toast.LENGTH_SHORT).show();
                                        rebuild.run();
                                    } else {
                                        Toast.makeText(activity, NetflixI18n.t("JSON không hợp lệ.", "Invalid JSON."), Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        };
                        NetflixAppLock.confirmSensitiveChange(activity, doImport, null);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        String logs = NetflixLogger.dump();
                        AlertDialog logDlg = new AlertDialog.Builder(activity)
                                .setTitle(NetflixI18n.t("Nhật ký chẩn đoán Netflix X0R", "Netflix X0R Diagnostic Logs"))
                                .setMessage(logs)
                                .setPositiveButton(NetflixI18n.t("Sao chép", "Copy"), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface d, int w) {
                                        try {
                                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                                            if (cm != null) {
                                                ClipData clip = ClipData.newPlainText("zaxor_netflix_logs", NetflixLogger.dump());
                                                if (android.os.Build.VERSION.SDK_INT >= 24) {
                                                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                                                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                                                    clip.getDescription().setExtras(extras);
                                                }
                                                cm.setPrimaryClip(clip);
                                            }
                                        } catch (Throwable ignored) {}
                                    }
                                })
                                .setNegativeButton(NetflixI18n.t("Đóng", "Close"), null)
                                .create();
                        NetflixAppLock.secureAndTrackDialog(logDlg);
                        logDlg.show();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        AlertDialog resetDlg = new AlertDialog.Builder(activity)
                                .setTitle(NetflixI18n.t("Đặt lại mặc định?", "Reset all settings?"))
                                .setMessage(NetflixI18n.t("Toàn bộ tùy chỉnh Netflix X0R sẽ về mặc định ban đầu.",
                                        "All Netflix X0R preferences will be restored to defaults."))
                                .setPositiveButton(NetflixI18n.t("Đặt lại", "Reset"), new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface d, int w) {
                                        final Runnable doReset = new Runnable() {
                                            @Override
                                            public void run() {
                                                NetflixSettings.resetAllToDefaults();
                                                NetflixProxyRouter.applyFromSettings();
                                                NetflixRuntime.refreshAudioVolumeBoost();
                                                NetflixRuntime.refreshActiveKeepScreenAwake();
                                                NetflixPlayerToolbox.refreshActivePlayerUi();
                                                NetflixLifecycleController.applyRefreshRate(activity);
                                                rebuild.run();
                                                Toast.makeText(activity, NetflixI18n.t("Đã đặt lại mặc định.", "Reset to defaults."), Toast.LENGTH_SHORT).show();
                                            }
                                        };
                                        if (NetflixSettings.isAppLockEnabledIgnorePause()) {
                                            NetflixAppLock.confirmSensitiveChange(activity, doReset, rebuild);
                                        } else {
                                            doReset.run();
                                        }
                                    }
                                })
                                .setNegativeButton(NetflixI18n.t("Hủy", "Cancel"), null)
                                .create();
                        NetflixAppLock.secureAndTrackDialog(resetDlg);
                        resetDlg.show();
                    }
                }
        }));
        return card;
    }

    private static View makeSwitchCard(
            Context ctx,
            AuroraTokens.AuroraPalette pal,
            String title,
            String desc,
            boolean checked,
            AuroraComponents.OnCheckedChangeListener listener
    ) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(ctx, pal, false, false, 0));
        int p = dp(ctx, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 8);
        card.setLayoutParams(lp);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(pal.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView d = new TextView(ctx);
        d.setText(desc);
        d.setTextColor(pal.textSecondary);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textCol.addView(d);
        card.addView(textCol);

        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(ctx, pal, checked);
        sw.setOnCheckedChangeListener(listener);
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private static View makeChipRow(Context ctx, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(ctx, 20));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(ctx, 8);
        hsv.setLayoutParams(hlp);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button btn = makeChipButton(ctx, labels[i]);
            LinearLayout.LayoutParams blp = (LinearLayout.LayoutParams) btn.getLayoutParams();
            if (i > 0) {
                blp.setMarginStart(dp(ctx, 6));
            }
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions[idx].run();
                }
            });
            row.addView(btn);
        }
        hsv.addView(row);
        return hsv;
    }

    private static Button makeChipButton(Context ctx, String label) {
        AuroraTokens.AuroraPalette pal = activePalette(ctx);
        boolean active = label != null && (label.startsWith("✓ ") || label.startsWith("● "));
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(active ? pal.onAccent : pal.textPrimary);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(AuroraGraphics.makePill(ctx, pal, active, false, pal.accent));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(ctx, 11), dp(ctx, 6), dp(ctx, 11), dp(ctx, 6));
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AuroraMotion.attachSpringPress(b, pal);
        return b;
    }

    private static GradientDrawable roundedRect(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
