/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira, k4z3x0r
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import static me.toidicakhia.extension.locket.ui.LocketUiKit.dp;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * VIP Friends Auto-Save manager bottom sheet & quick-confirm sheet (launched from the History
 * quick-action pill), including configurable custom base folder & per-person subfolder settings
 * (e.g., {@code Pictures/image/Lmao}).
 */
@SuppressWarnings("unused")
public final class LocketVipDialog {

    private static final int COLOR_SHEET_BG = 0xFF171717;
    private static final int COLOR_CARD_BG = 0xFF242326;
    private static final int COLOR_SUBCARD_BG = 0xFF1B1A1D;
    private static final int COLOR_STROKE = 0x1AFFFFFF;
    private static final int COLOR_GOLD = 0xFFFFB800;
    private static final int COLOR_GOLD_TINT = 0x26FFB800;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_WHITE_88 = 0xE0FFFFFF;
    private static final int COLOR_WHITE_60 = 0x99FFFFFF;
    private static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;
    private static final int COLOR_DANGER = 0xFFFF453A;
    private static final int COLOR_DANGER_TINT = 0x26FF453A;

    private static final String[] FOLDER_PRESETS = {"Pictures/Locket", "DCIM/Locket", "Pictures/image"};

    private LocketVipDialog() {}

    public static Dialog show(Activity activity) {
        return show(activity, null);
    }

    public static Dialog show(Activity activity, Runnable onChanged) {
        if (!isAlive(activity)) {
            return null;
        }
        LocketVipStore.init(activity);
        ManagerSheet dialog = new ManagerSheet(activity, onChanged);
        try {
            dialog.show();
            LocketUiKit.trackDialogForLifecycle(activity, dialog);
            return dialog.isShowing() ? dialog : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /**
     * Compact confirm bottom sheet launched when tapping the VIP icon in the History quick-action
     * pill, displaying the exact resolved destination folder (e.g. {@code Pictures/image/Lmao}).
     */
    public static void showQuickConfirm(Activity activity, String uid, String displayName, Runnable onChanged) {
        if (!isAlive(activity) || uid == null || uid.trim().isEmpty()) {
            return;
        }
        LocketVipStore.init(activity);
        final String cleanUid = uid.trim();
        final String resolvedName = LocketVipStore.resolveFriendDisplayName(cleanUid, displayName);
        final boolean currentlyVip = LocketVipStore.isVipFast(cleanUid);
        final String baseDir = LocketSettings.VIP_SAVE_BASE_DIR.get();
        final boolean perPerson = LocketSettings.VIP_PER_PERSON_SUBFOLDER.get();
        final String exactFolder = LocketVipStore.resolveSaveFolder(baseDir, resolvedName, perPerson);

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final float d = density(activity);
        final Dialog dialog = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setBackgroundColor(0x99000000);
        backdrop.setOnClickListener(v -> dialog.dismiss());

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(d, COLOR_SHEET_BG, COLOR_STROKE));
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheet.setLayoutParams(slp);
        sheet.setPadding(0, dp(d, 12), 0, dp(d, 22));

        sheet.addView(LocketBottomSheetChrome.buildGrabber(activity, d, 0x4DFFFFFF));

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(d, 18), 0, dp(d, 18), 0);

        TextView title = new TextView(activity);
        title.setText(
                currentlyVip
                        ? LocketStrings.t("locket.remove_s_from_vip", resolvedName)
                        : LocketStrings.t("locket.add_s_to_vip_auto_save", resolvedName));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(resolveTypeface(activity, true));
        body.addView(title);

        TextView msg = new TextView(activity);
        msg.setText(
                currentlyVip
                        ? LocketStrings.t("locket.future_lockets_from_s_will_stop_auto_saving_to_s", resolvedName, exactFolder)
                        : LocketStrings.t("locket.save_future_lockets_from_s_to_s", resolvedName, exactFolder));
        msg.setTextColor(COLOR_WHITE_60);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        msg.setTypeface(resolveTypeface(activity, false));
        LinearLayout.LayoutParams mlp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(d, 6);
        mlp.bottomMargin = dp(d, 16);
        msg.setLayoutParams(mlp);
        body.addView(msg);

        // Path preview pill
        TextView pathChip = new TextView(activity);
        pathChip.setText("\uD83D\uDCC1  " + exactFolder);
        pathChip.setTextColor(COLOR_GOLD);
        pathChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        pathChip.setTypeface(resolveTypeface(activity, true));
        pathChip.setPadding(dp(d, 12), dp(d, 8), dp(d, 12), dp(d, 8));
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(COLOR_GOLD_TINT);
        chipBg.setCornerRadius(dp(d, 10));
        chipBg.setStroke(dp(d, 1), 0x4DFFBB00);
        pathChip.setBackground(chipBg);
        LinearLayout.LayoutParams clp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(d, 14);
        pathChip.setLayoutParams(clp);
        body.addView(pathChip);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView manageBtn = buildButton(activity, d, LocketStrings.t("locket.manage_vip"), false, false);
        LinearLayout.LayoutParams mblp = new LinearLayout.LayoutParams(0, dp(d, 46), 1f);
        mblp.rightMargin = dp(d, 8);
        manageBtn.setLayoutParams(mblp);
        manageBtn.setOnClickListener(v -> {
            dialog.dismiss();
            Activity a = actRef.get();
            if (isAlive(a)) {
                show(a, onChanged);
            }
        });
        btnRow.addView(manageBtn);

        TextView confirmBtn =
                buildButton(activity, d, currentlyVip ? "locket.remove_vip" : "locket.add_to_vip", !currentlyVip, currentlyVip);
        confirmBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(d, 46), 1.3f));
        confirmBtn.setOnClickListener(v -> {
            Activity a = actRef.get();
            if (!isAlive(a)) {
                dialog.dismiss();
                return;
            }
            boolean nextVip = !currentlyVip;
            if (nextVip && !LocketSettings.VIP_AUTO_SAVE.get()) {
                LocketSettings.VIP_AUTO_SAVE.set(a, true);
            }
            dialog.dismiss();
            LocketVipStore.setVipAsync(a, cleanUid, resolvedName, nextVip, () -> {
                Activity cur = actRef.get();
                if (nextVip) {
                    LocketVipStore.forceSyncNow();
                    if (isAlive(cur)) {
                        toast(cur, LocketStrings.t("locket.added_s_s", resolvedName, exactFolder));
                    }
                } else if (isAlive(cur)) {
                    toast(cur, LocketStrings.t("locket.removed_s_from_vip", resolvedName));
                }
                if (onChanged != null) {
                    try {
                        onChanged.run();
                    } catch (RuntimeException ignored) {
                    }
                }
            });
        });
        btnRow.addView(confirmBtn);
        body.addView(btnRow);
        sheet.addView(body);

        backdrop.addView(sheet);
        dialog.setContentView(backdrop);
        try {
            dialog.show();
        } catch (RuntimeException ignored) {
            return;
        }
        LocketUiKit.trackDialogForLifecycle(activity, dialog);
        LocketBottomSheetChrome.configureWindow(dialog.getWindow(), backdrop, sheet, dp(d, 48), dp(d, 22), false);
        LocketBottomSheetChrome.animateEntrance(sheet, d);
    }

    private static final class ManagerSheet extends Dialog {

        private static final int PAGE_SIZE = 40;

        private final WeakReference<Activity> hostRef;
        private final Runnable onChanged;
        private final float d;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private int visibleLimit = PAGE_SIZE;

        private FrameLayout backdropView;
        private LinearLayout sheetView;
        private TextView summaryView;
        private TextView folderPreviewView;
        private LinearLayout friendsListContainer;
        private Dialog activeFolderPrompt;
        private volatile boolean dismissed;

        ManagerSheet(Activity activity, Runnable onChanged) {
            super(activity, android.R.style.Theme_Translucent_NoTitleBar);
            this.hostRef = new WeakReference<>(activity);
            this.onChanged = onChanged;
            this.d = density(activity);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            buildUi(activity);
            refreshFolderPreview();
            populateFriendsAsync();
        }

        @Override
        protected void onStart() {
            super.onStart();
            LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, sheetView, dp(d, 48), dp(d, 20), false);
        }

        private void buildUi(Activity activity) {
            FrameLayout backdrop = new FrameLayout(activity);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setBackgroundColor(0x99000000);
            backdrop.setOnClickListener(v -> dismiss());

            LinearLayout sheet = new LinearLayout(activity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(d, COLOR_SHEET_BG, COLOR_STROKE));
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT, Gravity.BOTTOM);
            sheetLp.topMargin = dp(d, 48);
            sheet.setLayoutParams(sheetLp);
            sheet.setPadding(0, dp(d, 10), 0, dp(d, 20));

            sheet.addView(LocketBottomSheetChrome.buildGrabber(activity, d, 0x4DFFFFFF));

            // Header
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(dp(d, 20), dp(d, 4), dp(d, 16), dp(d, 10));

            TextView title = new TextView(activity);
            title.setText(LocketStrings.t("locket.vip_friends_auto_save"));
            title.setTextColor(COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            title.setTypeface(resolveTypeface(activity, true));
            title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            header.addView(title);

            header.addView(LocketBottomSheetChrome.buildCloseButton(activity, d, COLOR_WHITE_88, COLOR_WHITE_08,
                    LocketStrings.t("locket.close_vip_manager"), this::dismiss));
            sheet.addView(header);

            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(d, 16), dp(d, 4), dp(d, 16), dp(d, 24));

            // 1. Save Folder Card
            LinearLayout folderCard = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
            folderCard.setPadding(dp(d, 16), dp(d, 14), dp(d, 16), dp(d, 14));

            TextView folderHeader = new TextView(activity);
            folderHeader.setText(LocketStrings.t("locket.save_folder_2"));
            folderHeader.setTextColor(COLOR_WHITE_60);
            folderHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            folderHeader.setTypeface(resolveTypeface(activity, true));
            folderHeader.setLetterSpacing(0.08f);
            folderCard.addView(folderHeader);

            folderPreviewView = new TextView(activity);
            folderPreviewView.setTextColor(COLOR_GOLD);
            folderPreviewView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            folderPreviewView.setTypeface(resolveTypeface(activity, true));
            folderPreviewView.setPadding(0, dp(d, 4), 0, dp(d, 10));
            folderCard.addView(folderPreviewView);

            // Base folder preset chips
            LinearLayout presetRow = new LinearLayout(activity);
            presetRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < FOLDER_PRESETS.length; i++) {
                final String preset = FOLDER_PRESETS[i];
                TextView chip = new TextView(activity);
                chip.setText(preset);
                chip.setTextColor(COLOR_WHITE_88);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                chip.setTypeface(resolveTypeface(activity, true));
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(d, 8), dp(d, 7), dp(d, 8), dp(d, 7));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(COLOR_SUBCARD_BG);
                cbg.setCornerRadius(dp(d, 10));
                cbg.setStroke(dp(d, 1), COLOR_STROKE);
                chip.setBackground(cbg);
                LinearLayout.LayoutParams clp =
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i < FOLDER_PRESETS.length - 1) {
                    clp.rightMargin = dp(d, 6);
                }
                chip.setLayoutParams(clp);
                chip.setOnClickListener(v -> {
                    Activity a = hostRef.get();
                    if (!isAlive(a)) return;
                    LocketSettings.VIP_SAVE_BASE_DIR.set(a, preset);
                    refreshFolderPreview();
                    populateFriendsAsync();
                    notifyChanged();
                    toast(a, LocketStrings.t("locket.vip_folder_set_to_s", preset));
                });
                presetRow.addView(chip);
            }
            folderCard.addView(presetRow);

            // Custom base folder button
            TextView customFolderBtn = buildButton(activity, d, LocketStrings.t("locket.set_custom_base_folder"), false, false);
            LinearLayout.LayoutParams cfLp =
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(d, 42));
            cfLp.topMargin = dp(d, 8);
            customFolderBtn.setLayoutParams(cfLp);
            customFolderBtn.setOnClickListener(v -> showCustomFolderPrompt());
            folderCard.addView(customFolderBtn);

            // Per-person subfolder toggle row
            LinearLayout perPersonRow = new LinearLayout(activity);
            perPersonRow.setOrientation(LinearLayout.HORIZONTAL);
            perPersonRow.setGravity(Gravity.CENTER_VERTICAL);
            perPersonRow.setPadding(0, dp(d, 12), 0, dp(d, 2));

            LinearLayout ppCol = new LinearLayout(activity);
            ppCol.setOrientation(LinearLayout.VERTICAL);
            ppCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView ppTitle = new TextView(activity);
            ppTitle.setText(LocketStrings.t("locket.per_person_subfolder_name"));
            ppTitle.setTextColor(COLOR_WHITE);
            ppTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            ppTitle.setTypeface(resolveTypeface(activity, true));
            ppCol.addView(ppTitle);

            TextView ppSub = new TextView(activity);
            ppSub.setText(LocketStrings.t("locket.uses_custom_nickname_if_set_else_sender_name"));
            ppSub.setTextColor(COLOR_WHITE_60);
            ppSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            ppSub.setTypeface(resolveTypeface(activity, false));
            ppCol.addView(ppSub);
            perPersonRow.addView(ppCol);

            Switch perPersonSwitch = new Switch(activity);
            perPersonSwitch.setChecked(LocketSettings.VIP_PER_PERSON_SUBFOLDER.get());
            perPersonSwitch.setOnCheckedChangeListener((btn, checked) -> {
                Activity a = hostRef.get();
                if (!isAlive(a)) return;
                LocketSettings.VIP_PER_PERSON_SUBFOLDER.set(a, checked);
                refreshFolderPreview();
                populateFriendsAsync();
                notifyChanged();
            });
            perPersonRow.addView(perPersonSwitch);
            folderCard.addView(perPersonRow);

            content.addView(folderCard);

            // 2. Summary & Actions Card
            LinearLayout summaryCard = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
            LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            scLp.topMargin = dp(d, 12);
            summaryCard.setLayoutParams(scLp);
            summaryCard.setPadding(dp(d, 16), dp(d, 12), dp(d, 16), dp(d, 12));

            summaryView = new TextView(activity);
            summaryView.setTextColor(COLOR_GOLD);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            summaryView.setTypeface(resolveTypeface(activity, true));
            summaryCard.addView(summaryView);

            LinearLayout actionRow = new LinearLayout(activity);
            actionRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            arLp.topMargin = dp(d, 10);
            actionRow.setLayoutParams(arLp);

            TextView syncBtn = buildButton(activity, d, LocketStrings.t("locket.sync_vip_now"), true, false);
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(0, dp(d, 44), 1.3f);
            sbLp.rightMargin = dp(d, 8);
            syncBtn.setLayoutParams(sbLp);
            syncBtn.setOnClickListener(v -> {
                Activity a = hostRef.get();
                if (!isAlive(a)) return;
                if (LocketSettings.isPaused()) {
                    toast(a, LocketStrings.t("locket.hooks_are_paused_unpause_first"));
                    return;
                }
                if (LocketVipStore.getVipCountFast() == 0) {
                    toast(a, LocketStrings.t("locket.select_at_least_one_vip_friend_first"));
                    return;
                }
                if (!LocketSettings.VIP_AUTO_SAVE.get()) {
                    LocketSettings.VIP_AUTO_SAVE.set(a, true);
                }
                boolean ok = LocketVipStore.forceSyncNow();
                toast(a, ok ? "locket.scanning_history_for_vip_moments" : "locket.open_history_once_to_index_moments");
                notifyChanged();
            });
            actionRow.addView(syncBtn);

            TextView clearBtn = buildButton(activity, d, LocketStrings.t("locket.clear_ledger"), false, true);
            clearBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(d, 44), 1f));
            clearBtn.setOnClickListener(v -> {
                Activity a = hostRef.get();
                if (!isAlive(a)) return;
                LocketVipStore.clearVipSavedLedger(a);
                populateFriendsAsync();
                toast(a, LocketStrings.t("locket.cleared_saved_vip_ledger"));
                notifyChanged();
            });
            actionRow.addView(clearBtn);
            summaryCard.addView(actionRow);
            content.addView(summaryCard);

            // 3. Friends List
            TextView secLabel = new TextView(activity);
            secLabel.setText(LocketStrings.t("locket.select_vip_friends"));
            secLabel.setTextColor(COLOR_WHITE_60);
            secLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            secLabel.setTypeface(resolveTypeface(activity, true));
            secLabel.setLetterSpacing(0.08f);
            LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            slLp.topMargin = dp(d, 16);
            slLp.bottomMargin = dp(d, 6);
            slLp.leftMargin = dp(d, 4);
            secLabel.setLayoutParams(slLp);
            content.addView(secLabel);

            friendsListContainer = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
            content.addView(friendsListContainer);

            scroll.addView(content);
            sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            backdrop.addView(sheet);
            this.backdropView = backdrop;
            this.sheetView = sheet;
            setContentView(backdrop);

            setOnShowListener(ignored -> LocketBottomSheetChrome.animateEntrance(sheet, d));
            setOnDismissListener(ignored -> {
                dismissed = true;
                Dialog prompt = activeFolderPrompt;
                activeFolderPrompt = null;
                if (prompt != null) {
                    try {
                        if (prompt.isShowing()) {
                            prompt.dismiss();
                        }
                    } catch (RuntimeException ignoredEx) {
                    }
                }
            });
        }

        private void populateFriendsAsync() {
            LocketVipStore.executeIo(() -> {
                final Set<String> vipSet = LocketVipStore.getVipUidsSnapshot();
                final int savedCount = LocketVipStore.getSavedVipCount();
                final Map<String, String> vipFriends = LocketVipStore.getVipFriendsSnapshot();
                mainHandler.post(() -> {
                    if (!dismissed && isAlive(hostRef.get())) {
                        renderFriends(vipSet, savedCount, vipFriends);
                    }
                });
            });
        }

        private void refreshFolderPreview() {
            String base = LocketGallerySaver.normalizeBaseDir(LocketSettings.VIP_SAVE_BASE_DIR.get());
            boolean perPerson = LocketSettings.VIP_PER_PERSON_SUBFOLDER.get();
            folderPreviewView.setText(perPerson ? (base + "/<PersonName>") : (base + "/VIP"));
        }

        private void showCustomFolderPrompt() {
            Activity activity = hostRef.get();
            if (!isAlive(activity)) {
                return;
            }
            Dialog prompt = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
            prompt.requestWindowFeature(Window.FEATURE_NO_TITLE);

            FrameLayout backdrop = new FrameLayout(activity);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setBackgroundColor(0x99000000);
            backdrop.setOnClickListener(v -> prompt.dismiss());

            LinearLayout sheet = new LinearLayout(activity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(d, COLOR_SHEET_BG, COLOR_STROKE));
            sheet.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
            sheet.setPadding(0, dp(d, 12), 0, dp(d, 22));
            sheet.addView(LocketBottomSheetChrome.buildGrabber(activity, d, 0x4DFFFFFF));

            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(d, 18), 0, dp(d, 18), 0);

            TextView title = new TextView(activity);
            title.setText(LocketStrings.t("locket.vip_base_folder"));
            title.setTextColor(COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            title.setTypeface(resolveTypeface(activity, true));
            body.addView(title);

            TextView hint = new TextView(activity);
            hint.setText(LocketStrings.t("locket.rooted_under_pictures_dcim_or_movies_e_g_pictures_image_dcim"));
            hint.setTextColor(COLOR_WHITE_60);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            hint.setTypeface(resolveTypeface(activity, false));
            hint.setPadding(0, dp(d, 4), 0, dp(d, 10));
            body.addView(hint);

            LinearLayout inputBox = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
            inputBox.setPadding(dp(d, 14), dp(d, 10), dp(d, 14), dp(d, 10));
            EditText input = new EditText(activity);
            input.setText(LocketSettings.VIP_SAVE_BASE_DIR.get());
            input.setSelection(input.getText().length());
            input.setHint(LocketStrings.t("locket.pictures_image"));
            input.setHintTextColor(COLOR_WHITE_60);
            input.setTextColor(COLOR_WHITE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            input.setTypeface(resolveTypeface(activity, false));
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
            input.setBackground(null);
            inputBox.addView(input);
            body.addView(inputBox);

            TextView saveBtn = buildButton(activity, d, LocketStrings.t("locket.save_folder"), true, false);
            LinearLayout.LayoutParams slp =
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(d, 46));
            slp.topMargin = dp(d, 14);
            saveBtn.setLayoutParams(slp);
            saveBtn.setOnClickListener(v -> {
                Activity a = hostRef.get();
                if (!isAlive(a)) {
                    prompt.dismiss();
                    return;
                }
                String raw = input.getText() != null ? input.getText().toString() : "";
                String normalized = LocketGallerySaver.normalizeBaseDir(raw);
                LocketSettings.VIP_SAVE_BASE_DIR.set(a, normalized);
                refreshFolderPreview();
                populateFriendsAsync();
                notifyChanged();
                toast(a, LocketStrings.t("locket.vip_folder_set_to_s", normalized));
                prompt.dismiss();
            });
            body.addView(saveBtn);
            sheet.addView(body);

            backdrop.addView(sheet);
            prompt.setContentView(backdrop);
            if (activeFolderPrompt != null) {
                try {
                    if (activeFolderPrompt.isShowing()) {
                        activeFolderPrompt.dismiss();
                    }
                } catch (RuntimeException ignored) {
                }
            }
            activeFolderPrompt = prompt;
            prompt.setOnDismissListener(ignored -> {
                if (activeFolderPrompt == prompt) {
                    activeFolderPrompt = null;
                }
            });
            try {
                prompt.show();
            } catch (RuntimeException ignored) {
                if (activeFolderPrompt == prompt) {
                    activeFolderPrompt = null;
                }
                return;
            }
            LocketUiKit.trackDialogForLifecycle(activity, prompt);
            LocketBottomSheetChrome.configureWindow(prompt.getWindow(), backdrop, sheet, dp(d, 48), dp(d, 22), true);
            LocketBottomSheetChrome.animateEntrance(sheet, d);
        }

        private void renderFriends(Set<String> vipSet, int savedCount, Map<String, String> vipFriends) {
            Activity activity = hostRef.get();
            if (!isAlive(activity)) {
                return;
            }
            friendsListContainer.removeAllViews();
            int vipCount = vipSet.size();
            summaryView.setText(vipCount == 1
                    ? LocketStrings.t("locket.1_vip_friend_d_moment_archived", savedCount)
                    : LocketStrings.t("locket.d_vip_friends_d_moments_archived", vipCount, savedCount));

            // Merge observed History friends + persisted VIP friends.
            LinkedHashMap<String, String> merged = new LinkedHashMap<>();
            merged.putAll(vipFriends);
            for (Map.Entry<String, String> e :
                    LocketHistoryBridge.getKnownFriendsSnapshot().entrySet()) {
                if (!e.getValue().isEmpty() || !merged.containsKey(e.getKey())) {
                    merged.put(e.getKey(), e.getValue());
                }
            }

            if (merged.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(LocketStrings.t("locket.no_friends_observed_yet_open_locket_history_once_then_reopen"));
                empty.setTextColor(COLOR_WHITE_60);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                empty.setTypeface(resolveTypeface(activity, false));
                empty.setPadding(dp(d, 16), dp(d, 18), dp(d, 16), dp(d, 18));
                friendsListContainer.addView(empty);
                return;
            }

            List<Map.Entry<String, String>> list = new ArrayList<>(merged.entrySet());
            final String baseDir = LocketSettings.VIP_SAVE_BASE_DIR.get();
            final boolean perPerson = LocketSettings.VIP_PER_PERSON_SUBFOLDER.get();

            int renderCount = Math.min(list.size(), visibleLimit);
            for (int i = 0; i < renderCount; i++) {
                final String uid = list.get(i).getKey();
                final String rawName = list.get(i).getValue();
                final String resolvedName = LocketVipStore.resolveFriendDisplayName(uid, rawName);
                final boolean isVip = vipSet.contains(uid);
                final String folderPath = LocketVipStore.resolveSaveFolder(baseDir, resolvedName, perPerson);

                if (i > 0) {
                    View div = new View(activity);
                    div.setBackgroundColor(COLOR_WHITE_08);
                    LinearLayout.LayoutParams dlp =
                            new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1)));
                    dlp.leftMargin = dp(d, 16);
                    friendsListContainer.addView(div, dlp);
                }

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(d, 52));
                row.setPadding(dp(d, 16), dp(d, 10), dp(d, 16), dp(d, 10));

                LinearLayout col = new LinearLayout(activity);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView nameView = new TextView(activity);
                nameView.setText(resolvedName);
                nameView.setTextColor(isVip ? COLOR_GOLD : COLOR_WHITE);
                nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                nameView.setTypeface(resolveTypeface(activity, true));
                col.addView(nameView);

                TextView subView = new TextView(activity);
                subView.setText(folderPath);
                subView.setTextColor(COLOR_WHITE_60);
                subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                subView.setTypeface(resolveTypeface(activity, false));
                col.addView(subView);

                row.addView(col);

                TextView badge = new TextView(activity);
                badge.setText(isVip ? LocketStrings.t("locket.vip_2") : LocketStrings.t("locket.add"));
                badge.setTextColor(isVip ? 0xFF121212 : COLOR_WHITE_60);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                badge.setTypeface(resolveTypeface(activity, true));
                badge.setPadding(dp(d, 12), dp(d, 6), dp(d, 12), dp(d, 6));
                GradientDrawable bbg = new GradientDrawable();
                bbg.setCornerRadius(dp(d, 10));
                bbg.setColor(isVip ? COLOR_GOLD : COLOR_WHITE_12);
                badge.setBackground(bbg);
                row.addView(badge);

                row.setOnClickListener(v -> {
                    Activity a = hostRef.get();
                    if (!isAlive(a)) return;
                    boolean nextVip = !isVip;
                    if (nextVip && !LocketSettings.VIP_AUTO_SAVE.get()) {
                        LocketSettings.VIP_AUTO_SAVE.set(a, true);
                    }
                    LocketVipStore.setVipAsync(a, uid, resolvedName, nextVip, () -> {
                        if (nextVip) {
                            LocketVipStore.forceSyncNow();
                        }
                        if (!dismissed && isAlive(hostRef.get())) {
                            populateFriendsAsync();
                        }
                        notifyChanged();
                    });
                });
                friendsListContainer.addView(row);
            }
            if (list.size() > renderCount) {
                int remaining = list.size() - renderCount;
                View div = new View(activity);
                div.setBackgroundColor(COLOR_WHITE_08);
                friendsListContainer.addView(div,
                        new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1))));
                TextView loadMore = new TextView(activity);
                loadMore.setText(LocketStrings.t("locket.load_more_d_remaining", remaining));
                loadMore.setTextColor(COLOR_GOLD);
                loadMore.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                loadMore.setTypeface(resolveTypeface(activity, true));
                loadMore.setGravity(Gravity.CENTER);
                loadMore.setPadding(dp(d, 16), dp(d, 14), dp(d, 16), dp(d, 14));
                loadMore.setOnClickListener(v -> {
                    visibleLimit += PAGE_SIZE;
                    renderFriends(vipSet, savedCount, vipFriends);
                });
                friendsListContainer.addView(loadMore);
            }
        }

        private void notifyChanged() {
            if (onChanged != null) {
                try {
                    onChanged.run();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private static TextView buildButton(Context ctx, float d, String text, boolean primary, boolean danger) {
        TextView btn = new TextView(ctx);
        btn.setText(LocketStrings.t(text));
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(resolveTypeface(ctx, true));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(d, 12));
        if (primary) {
            bg.setColor(COLOR_GOLD);
            btn.setTextColor(0xFF141414);
        } else if (danger) {
            bg.setColor(COLOR_DANGER_TINT);
            bg.setStroke(dp(d, 1), 0x4DFF453A);
            btn.setTextColor(COLOR_DANGER);
        } else {
            bg.setColor(COLOR_SUBCARD_BG);
            bg.setStroke(dp(d, 1), COLOR_STROKE);
            btn.setTextColor(COLOR_WHITE);
        }
        btn.setBackground(bg);
        return btn;
    }

    static Typeface resolveTypeface(Context context, boolean bold) {
        return LocketFonts.resolveUiTypeface(context, bold ? LocketFonts.WEIGHT_BOLD : LocketFonts.WEIGHT_MEDIUM);
    }

    private static void toast(Context ctx, String msg) {
        try {
            Toast.makeText(ctx, LocketStrings.t(msg), Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
        }
    }

    private static float density(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }


    private static boolean isAlive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }
}
