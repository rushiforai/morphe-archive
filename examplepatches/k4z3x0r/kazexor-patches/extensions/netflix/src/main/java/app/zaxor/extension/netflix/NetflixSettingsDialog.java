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
import java.util.List;

/**
 * In-app bilingual Control Hub for Zaxor Netflix patches.
 */
@SuppressWarnings("unused")
public final class NetflixSettingsDialog {

    private static final int BG_DARK = 0xFF141414;
    private static final int BG_CARD = 0xFF1E1E1E;
    private static final int BG_CHIP = 0xFF2B2B2B;
    private static final int ACCENT_RED = 0xFFE50914;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0xFFB3B3B3;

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

    public static void show(final Activity activity, final Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
            return;
        }
        NetflixSettings.init(activity);
        final Context ctx = activity;

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_DARK);
        int pad = dp(ctx, 16);
        root.setPadding(pad, dp(ctx, 14), pad, pad);

        // Header
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleCol = new LinearLayout(ctx);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleTv = new TextView(ctx);
        titleTv.setText("Netflix X0R");
        titleTv.setTextColor(TEXT_PRIMARY);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleCol.addView(titleTv);

        final TextView subTv = new TextView(ctx);
        subTv.setText("v" + BuildConfig.BUNDLE_VERSION + " • "
                + NetflixSettings.getActiveFeatureCount() + " / " + NetflixSettings.getAppliedCount() + " "
                + NetflixI18n.t("đang bật", "active"));
        subTv.setTextColor(TEXT_SECONDARY);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        titleCol.addView(subTv);

        header.addView(titleCol);

        final Button langBtn = makeChipButton(ctx, langLabel());
        header.addView(langBtn);
        root.addView(header);

        // Search row (EditText + 1-tap Clear button)
        LinearLayout searchRow = new LinearLayout(ctx);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setBackground(roundedRect(BG_CARD, dp(ctx, 10)));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = dp(ctx, 10);
        searchRow.setLayoutParams(searchLp);

        final EditText searchEt = new EditText(ctx);
        searchEt.setHint(NetflixI18n.t("Tìm tính năng...", "Search features..."));
        searchEt.setHintTextColor(TEXT_SECONDARY);
        searchEt.setTextColor(TEXT_PRIMARY);
        searchEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchEt.setSingleLine(true);
        searchEt.setBackground(null);
        searchEt.setFocusable(true);
        searchEt.setFocusableInTouchMode(true);
        searchEt.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 6), dp(ctx, 10));
        searchEt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        searchRow.addView(searchEt);

        final Button clearSearchBtn = makeChipButton(ctx, "✕");
        clearSearchBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams clrLp = (LinearLayout.LayoutParams) clearSearchBtn.getLayoutParams();
        clrLp.rightMargin = dp(ctx, 6);
        clearSearchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchEt.setText("");
            }
        });
        searchRow.addView(clearSearchBtn);
        root.addView(searchRow);

        // Scrollable body
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollLp.topMargin = dp(ctx, 10);
        scroll.setLayoutParams(scrollLp);

        final LinearLayout listContainer = new LinearLayout(ctx);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);
        root.addView(scroll);

        final String[] activeFilterRef = {"ALL"};
        final Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = new Runnable() {
            @Override
            public void run() {
                subTv.setText("v" + BuildConfig.BUNDLE_VERSION + " • "
                        + NetflixSettings.getActiveFeatureCount() + " / " + NetflixSettings.getAppliedCount() + " "
                        + NetflixI18n.t("đang bật", "active"));
                buildBody(activity, listContainer, searchEt.getText().toString(), activeFilterRef, rebuildRef[0]);
            }
        };

        langBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cur = NetflixSettings.getLanguage();
                String next = NetflixI18n.LANG_AUTO.equals(cur) ? NetflixI18n.LANG_VI
                        : (NetflixI18n.LANG_VI.equals(cur) ? NetflixI18n.LANG_EN : NetflixI18n.LANG_AUTO);
                NetflixSettings.setLanguage(next);
                langBtn.setText(langLabel());
                searchEt.setHint(NetflixI18n.t("Tìm tính năng...", "Search features..."));
                rebuildRef[0].run();
            }
        });

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearSearchBtn.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                rebuildRef[0].run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        rebuildRef[0].run();

        final AlertDialog dialog = new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar)
                .setView(root)
                .create();
        activeDialog = new WeakReference<>(dialog);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                WeakReference<AlertDialog> cur = activeDialog;
                if (cur != null && cur.get() == dialog) {
                    activeDialog = null;
                }
                if (onDismissCallback != null) {
                    onDismissCallback.run();
                }
            }
        });
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (int) (ctx.getResources().getDisplayMetrics().heightPixels * 0.88f));
            w.setBackgroundDrawable(roundedRect(BG_DARK, dp(ctx, 14)));
        }
    }

    private static String langLabel() {
        String l = NetflixSettings.getLanguage();
        if (NetflixI18n.LANG_VI.equals(l)) {
            return "VI";
        }
        if (NetflixI18n.LANG_EN.equals(l)) {
            return "EN";
        }
        return "AUTO";
    }

    private static void buildBody(final Activity activity, final LinearLayout container, String query, final String[] activeFilterRef, final Runnable rebuild) {
        container.removeAllViews();
        final String q = NetflixI18n.fold(query == null ? "" : query.trim());
        final String filter = activeFilterRef != null && activeFilterRef[0] != null ? activeFilterRef[0] : "ALL";

        // Category & Active Filter Strip
        String[][] filterTabs = {
                {"ALL", NetflixI18n.t("Tất cả", "All")},
                {"ON", NetflixI18n.t("Đang bật", "Active")},
                {NetflixPatchFeature.Section.PLAYBACK.name(), NetflixI18n.t("Phát phim", "Playback")},
                {NetflixPatchFeature.Section.ADS_DECLUTTER.name(), NetflixI18n.t("QC & Gọn", "Ads & UI")},
                {NetflixPatchFeature.Section.APPEARANCE.name(), NetflixI18n.t("Giao diện", "Look")},
                {NetflixPatchFeature.Section.PRIVACY.name(), NetflixI18n.t("Riêng tư", "Privacy")},
        };
        String[] fLabels = new String[filterTabs.length];
        Runnable[] fActions = new Runnable[filterTabs.length];
        for (int i = 0; i < filterTabs.length; i++) {
            final String key = filterTabs[i][0];
            fLabels[i] = (key.equals(filter) ? "● " : "") + filterTabs[i][1];
            fActions[i] = new Runnable() {
                @Override
                public void run() {
                    if (activeFilterRef != null) {
                        activeFilterRef[0] = key;
                    }
                    rebuild.run();
                }
            };
        }
        container.addView(makeChipRow(activity, fLabels, fActions));

        if (q.isEmpty() && "ALL".equals(filter)) {
            // Master Pause card
            container.addView(makeSwitchCard(
                    activity,
                    NetflixI18n.t("Tạm dừng toàn bộ bản vá (Master Pause)", "Master Pause (disable all toggles)"),
                    NetflixI18n.t("Tạm tắt mọi tính năng chạy ngầm để so sánh với bản gốc mà không mất cài đặt.",
                            "Temporarily bypasses all runtime toggles without erasing your preferences."),
                    NetflixSettings.isPaused(),
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            NetflixSettings.setPaused(isChecked);
                            NetflixRuntime.refreshAudioVolumeBoost();
                            NetflixRuntime.refreshActiveKeepScreenAwake();
                            NetflixProxyRouter.applyFromSettings();
                            NetflixPlayerToolbox.refreshActivePlayerUi();
                            NetflixLifecycleController.applyRefreshRate(activity);
                            rebuild.run();
                        }
                    }
            ));

            // Sleep Timer card
            container.addView(makeSleepTimerCard(activity, rebuild));

            // Local Watch Statistics card
            container.addView(makeWatchStatsCard(activity, rebuild));

            // Quick Actions (Hidden Categories, Surprise Me & Profile Languages)
            if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                    || NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)) {
                container.addView(makeQuickActionsCard(activity));
            }
        }

        for (NetflixPatchFeature.Section section : NetflixPatchFeature.Section.values()) {
            if (!"ALL".equals(filter) && !"ON".equals(filter) && !section.name().equals(filter)) {
                continue;
            }
            List<NetflixPatchFeature> matched = new ArrayList<>();
            for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                if (f.section != section) {
                    continue;
                }
                if (!NetflixSettings.isApplied(f)) {
                    continue;
                }
                if ("ON".equals(filter) && !NetflixSettings.isActive(f)) {
                    continue;
                }
                if (!q.isEmpty()) {
                    String hay = NetflixI18n.fold(f.titleVi + " " + f.titleEn + " " + f.descVi + " " + f.descEn);
                    if (!hay.contains(q)) {
                        continue;
                    }
                }
                matched.add(f);
            }
            if (matched.isEmpty()) {
                continue;
            }
            TextView secTv = new TextView(activity);
            secTv.setText(section.title());
            secTv.setTextColor(ACCENT_RED);
            secTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            secTv.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(activity, 12);
            slp.bottomMargin = dp(activity, 6);
            secTv.setLayoutParams(slp);
            container.addView(secTv);

            for (final NetflixPatchFeature f : matched) {
                container.addView(makeFeatureCard(activity, f, rebuild));
            }
        }

        if (q.isEmpty()) {
            container.addView(makeBackupAndLogsCard(activity, rebuild));
        }
    }

    private static View makeFeatureCard(final Activity activity, final NetflixPatchFeature f, final Runnable rebuild) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(BG_CARD, dp(activity, 10)));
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
        titleTv.setTextColor(TEXT_PRIMARY);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(titleTv);

        TextView descTv = new TextView(activity);
        descTv.setText(f.desc());
        descTv.setTextColor(TEXT_SECONDARY);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        descTv.setPadding(0, dp(activity, 2), dp(activity, 8), 0);
        textCol.addView(descTv);
        row.addView(textCol);

        if (f.isToggleable()) {
            Switch sw = makeStyledSwitch(activity);
            final boolean isAppLockFeature = (f == NetflixPatchFeature.APP_LOCK);
            sw.setChecked(isAppLockFeature ? NetflixSettings.isAppLockEnabledIgnorePause() : NetflixSettings.isActive(f));
            sw.setEnabled(isAppLockFeature || !NetflixSettings.isPaused());
            sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isAppLockFeature && !isChecked && NetflixSettings.isAppLockEnabledIgnorePause()) {
                        NetflixAppLock.confirmSensitiveChange(activity, new Runnable() {
                            @Override
                            public void run() {
                                NetflixSettings.setFeatureEnabled(f, false);
                                rebuild.run();
                            }
                        }, rebuild);
                        return;
                    }
                    NetflixSettings.setFeatureEnabled(f, isChecked);
                    if (f == NetflixPatchFeature.AUDIO_VOLUME_BOOST) {
                        NetflixRuntime.refreshAudioVolumeBoost();
                    } else if (f == NetflixPatchFeature.NETWORK_PROXY) {
                        NetflixProxyRouter.applyFromSettings();
                    } else if (f == NetflixPatchFeature.CINEMA_NIGHT_FILTER
                            || f == NetflixPatchFeature.PLAYER_AB_LOOP
                            || f == NetflixPatchFeature.PLAYER_TOUCH_LOCK) {
                        NetflixPlayerToolbox.refreshActivePlayerUi();
                    } else if (f == NetflixPatchFeature.APP_REFRESH_RATE) {
                        NetflixLifecycleController.applyRefreshRate(activity);
                    } else if (f == NetflixPatchFeature.KEEP_SCREEN_AWAKE) {
                        NetflixRuntime.refreshActiveKeepScreenAwake();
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
                }
            });
            row.addView(sw);
        } else {
            TextView badge = new TextView(activity);
            badge.setText(NetflixI18n.t("ĐÃ BẬT", "ON"));
            badge.setTextColor(ACCENT_RED);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(badge);
        }
        card.addView(row);

        // Sub-options when feature is enabled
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
            info.setTextColor(TEXT_SECONDARY);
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
            aLbl.setTextColor(TEXT_SECONDARY);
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
            sLbl.setTextColor(TEXT_SECONDARY);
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
        final EditText et = new EditText(activity);
        et.setSingleLine(true);
        et.setHint(NetflixI18n.t("Để trống để ẩn hoàn toàn (VD: Viettel)", "Leave blank to hide (e.g. T-Mobile)"));
        et.setText(NetflixSettings.getCustomCarrierName());
        new AlertDialog.Builder(activity)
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
                .show();
    }

    private static void promptProxyDialog(final Activity activity, final Runnable rebuild) {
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
        new AlertDialog.Builder(activity)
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
                .show();
    }

    private static View makeWatchStatsCard(final Activity activity, final Runnable rebuild) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(BG_CARD, dp(activity, 10)));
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
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        TextView stats = new TextView(activity);
        stats.setText(NetflixI18n.t(
                "Hôm nay: " + todayMin + " phút  •  Tổng: " + totalMin + " phút  •  Skip Intro/Recap: " + skips + "  •  QC đã chặn: " + ads,
                "Today: " + todayMin + "m  •  Total: " + totalMin + "m  •  Auto-Skips: " + skips + "  •  Ads Skipped: " + ads));
        stats.setTextColor(TEXT_SECONDARY);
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

    private static View makeSleepTimerCard(final Activity activity, final Runnable rebuild) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(BG_CARD, dp(activity, 10)));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        int rem = NetflixRuntime.getSleepTimerRemainingMinutes();
        TextView tv = new TextView(activity);
        tv.setText(NetflixI18n.t("Hẹn giờ ngủ", "Sleep Timer") + (rem > 0
                ? " (" + rem + NetflixI18n.t(" phút còn lại)", "m left)")
                : NetflixI18n.t(" (Đang tắt)", " (Off)")));
        tv.setTextColor(TEXT_PRIMARY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Tắt", "Off"), "15m", "30m", "45m", "60m", "90m"
        }, new Runnable[]{
                new Runnable() { @Override public void run() { NetflixRuntime.cancelSleepTimer(); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(15); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(30); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(45); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(60); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(90); rebuild.run(); } },
        }));
        return card;
    }

    private static View makeQuickActionsCard(final Activity activity) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(BG_CARD, dp(activity, 10)));
        int p = dp(activity, 10);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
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
            ((LinearLayout.LayoutParams) surprise.getLayoutParams()).leftMargin = dp(activity, 8);
            surprise.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openSurpriseMe(activity);
                }
            });
            row.addView(surprise);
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
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(BG_CARD, dp(activity, 10)));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        TextView tv = new TextView(activity);
        tv.setText(NetflixI18n.t("Sao lưu & Nhật ký chẩn đoán", "Backup & Diagnostic Logs"));
        tv.setTextColor(TEXT_PRIMARY);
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
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                            CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(activity);
                            int n = NetflixSettings.importJson(cs == null ? "" : cs.toString());
                            if (n >= 0) {
                                NetflixProxyRouter.applyFromSettings();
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
                },
                new Runnable() {
                    @Override
                    public void run() {
                        String logs = NetflixLogger.dump();
                        new AlertDialog.Builder(activity)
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
                                .show();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        new AlertDialog.Builder(activity)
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
                                .show();
                    }
                }
        }));
        return card;
    }

    private static View makeSwitchCard(
            Context ctx,
            String title,
            String desc,
            boolean checked,
            CompoundButton.OnCheckedChangeListener listener
    ) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundedRect(BG_CARD, dp(ctx, 10)));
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
        t.setTextColor(TEXT_PRIMARY);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView d = new TextView(ctx);
        d.setText(desc);
        d.setTextColor(TEXT_SECONDARY);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textCol.addView(d);
        card.addView(textCol);

        Switch sw = makeStyledSwitch(ctx);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(listener);
        card.addView(sw);
        return card;
    }

    private static Switch makeStyledSwitch(Context ctx) {
        Switch sw = new Switch(ctx);
        sw.setShowText(false);
        sw.setText("");
        sw.setTextOn("");
        sw.setTextOff("");
        int trackW = dp(ctx, 44);
        int trackH = dp(ctx, 24);
        int thumbSize = dp(ctx, 20);

        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setCornerRadius(trackH / 2f);
        trackOn.setColor(ACCENT_RED);
        trackOn.setSize(trackW, trackH);

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setCornerRadius(trackH / 2f);
        trackOff.setColor(0xFF3D3D44);
        trackOff.setStroke(dp(ctx, 1), 0xFF5A5A66);
        trackOff.setSize(trackW, trackH);

        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, trackOn);
        track.addState(new int[]{}, trackOff);
        sw.setTrackDrawable(track);

        GradientDrawable thumbOn = new GradientDrawable();
        thumbOn.setShape(GradientDrawable.OVAL);
        thumbOn.setColor(0xFFFFFFFF);
        thumbOn.setSize(thumbSize, thumbSize);

        GradientDrawable thumbOff = new GradientDrawable();
        thumbOff.setShape(GradientDrawable.OVAL);
        thumbOff.setColor(0xFFDCDCE0);
        thumbOff.setSize(thumbSize, thumbSize);

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, thumbOn);
        thumb.addState(new int[]{}, thumbOff);
        sw.setThumbDrawable(thumb);
        sw.setSwitchMinWidth(trackW);
        return sw;
    }

    private static View makeChipRow(Context ctx, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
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
                blp.leftMargin = dp(ctx, 6);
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
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(TEXT_PRIMARY);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        b.setBackground(roundedRect(BG_CHIP, dp(ctx, 8)));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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
