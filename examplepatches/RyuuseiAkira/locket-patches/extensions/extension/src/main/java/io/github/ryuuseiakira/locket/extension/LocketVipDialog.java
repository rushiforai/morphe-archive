// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVipDialog.java
// Java / Android API 26+ / VIP Friends Incoming Auto-Save selector bottom sheet

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Set;

/**
 * Interactive VIP Friends checklist letting users star friends whose incoming Moments are
 * automatically archived in full resolution to {@code DCIM/Locket/VIP}.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
final class LocketVipDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;

    private View backdropView;
    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    private LinearLayout friendsListContainer;
    private TextView summaryView;

    /** Convenience static launcher for callers outside the dialog theme scope. */
    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new LocketVipDialog(activity, new LocketTheme(activity), null).show();
    }

    LocketVipDialog(Activity activity, LocketTheme theme) {
        this(activity, theme, null);
    }

    LocketVipDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme != null ? theme : new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        LocketFriendMuteStore.init(activity);
        LocketVipStore.init(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        populateFriends();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        super.show();
        LocketLifecycle.registerDialog(this);
    }

    @Override
    public void dismiss() {
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow());
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(48), theme.dp(24));
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(48));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(190L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(88);
        sheet.setLayoutParams(sheetLp);
        sheet.setPadding(0, 0, 0, theme.dp(24));
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(10));

        TextView title = new TextView(hostActivity);
        title.setText("VIP Friends Auto-Save");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        dragHandle.addView(header);
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        LinearLayout topCard = ui.buildCard();
        topCard.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        summaryView = new TextView(hostActivity);
        summaryView.setTextColor(LocketTheme.COLOR_GOLD);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        summaryView.setTypeface(theme.fontBold);
        topCard.addView(summaryView);

        TextView desc = new TextView(hostActivity);
        String targetDir = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIP_AUTO_SAVE_SUBFOLDER)
                ? "DCIM/Locket/VIP"
                : "DCIM/Locket";
        desc.setText(
                "New photos & videos from starred VIP friends auto-download to "
                        + targetDir
                        + " with persistent deduplication."
        );
        desc.setTextColor(LocketTheme.COLOR_WHITE_60);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        desc.setTypeface(theme.fontMedium);
        desc.setPadding(0, theme.dp(4), 0, theme.dp(10));
        topCard.addView(desc);

        TextView syncBtn = new TextView(hostActivity);
        syncBtn.setText("Sync & Archive VIP Moments Now");
        syncBtn.setTextColor(0xFF121212);
        syncBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        syncBtn.setTypeface(theme.fontBold);
        syncBtn.setGravity(Gravity.CENTER);
        syncBtn.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(LocketTheme.COLOR_GOLD);
        btnBg.setCornerRadius(theme.dp(12));
        syncBtn.setBackground(btnBg);
        syncBtn.setOnClickListener(v -> {
            if (LocketPatchesSettings.isPaused()) {
                Toast.makeText(
                        hostActivity,
                        "Patches are paused \u2014 unpause first",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            if (LocketVipStore.getVipCount() == 0) {
                Toast.makeText(
                        hostActivity,
                        "Select at least one VIP friend first",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            LocketPatchesSettings.enableVipAutoSaveSilently(hostActivity);
            boolean synced = LocketBulkSaveManager.forceSyncForVip();
            Toast.makeText(
                    hostActivity,
                    synced ? "Scanning feed for VIP moments..." : "Feed bridge unavailable \u2014 open History once to sync",
                    Toast.LENGTH_SHORT
            ).show();
            if (onChanged != null) {
                onChanged.run();
            }
        });
        topCard.addView(syncBtn);
        content.addView(topCard);

        friendsListContainer = ui.buildCard();
        ui.addSection(content, "SELECT VIP FRIENDS", friendsListContainer);

        scroll.addView(content);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void populateFriends() {
        friendsListContainer.removeAllViews();
        Set<String> vipSet = LocketVipStore.getVipUidsSnapshot();
        int savedCount = LocketVipStore.getSavedVipCount();
        int vipCount = vipSet.size();
        summaryView.setText(
                vipCount + (vipCount == 1 ? " VIP friend" : " VIP friends")
                        + "  \u2022  "
                        + savedCount + (savedCount == 1 ? " moment archived" : " moments archived")
        );

        List<LocketFriendMuteStore.FriendEntry> friends = LocketFriendMuteStore.getAllFriends(hostActivity);
        if (friends.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(
                    "No cached friend list yet. Scroll your Locket History once, then reopen this menu!"
            );
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setTypeface(theme.fontMedium);
            empty.setPadding(theme.dp(16), theme.dp(18), theme.dp(16), theme.dp(18));
            friendsListContainer.addView(empty);
            return;
        }

        for (int i = 0; i < friends.size(); i++) {
            final LocketFriendMuteStore.FriendEntry friend = friends.get(i);
            final boolean isVip = vipSet.contains(friend.uid);
            if (i > 0) {
                View div = new View(hostActivity);
                div.setBackgroundColor(LocketTheme.COLOR_WHITE_06);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, theme.dp(1)));
                dlp.leftMargin = theme.dp(16);
                friendsListContainer.addView(div, dlp);
            }
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
            row.setBackground(theme.buildRowRipple());

            LinearLayout textCol = new LinearLayout(hostActivity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            TextView nameView = new TextView(hostActivity);
            nameView.setText(friend.displayLabel());
            nameView.setTextColor(isVip ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            nameView.setTypeface(theme.fontSemibold);
            textCol.addView(nameView);

            String cleanUsername = sanitizeUsername(friend.username);
            if (!cleanUsername.isEmpty()) {
                TextView sub = new TextView(hostActivity);
                sub.setText("@" + cleanUsername);
                sub.setTextColor(LocketTheme.COLOR_WHITE_50);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                sub.setTypeface(theme.fontMedium);
                textCol.addView(sub);
            }
            row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(hostActivity);
            badge.setText(isVip ? "\u2605 VIP" : "Add");
            badge.setTextColor(isVip ? 0xFF121212 : LocketTheme.COLOR_WHITE_60);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            badge.setTypeface(theme.fontBold);
            badge.setPadding(theme.dp(12), theme.dp(6), theme.dp(12), theme.dp(6));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(theme.dp(10));
            badgeBg.setColor(isVip ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_08);
            badge.setBackground(badgeBg);
            row.addView(badge);

            row.setOnClickListener(v -> {
                boolean nextVip = !isVip;
                LocketVipStore.setVip(hostActivity, friend.uid, nextVip);
                if (nextVip) {
                    LocketBulkSaveManager.maybeAutoSyncForVip();
                }
                populateFriends();
                if (onChanged != null) {
                    onChanged.run();
                }
            });
            friendsListContainer.addView(row);
        }
    }

    /** Strips whitespace and rejects literal {@code "null"} placeholder strings from JS caches. */
    static String sanitizeUsername(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return "";
        }
        return trimmed;
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(96);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = true;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    sheetContainer.setTranslationY(dy);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    isDraggingSheet = false;
                    float dragged = sheetContainer.getTranslationY();
                    if (dragged >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .setDuration(160L)
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
