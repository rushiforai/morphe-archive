// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketFriendMuteDialog.java
// Java / Android API 26+ / Locket-styled bottom-sheet manager for per-friend feed & notification mutes

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Native bottom-sheet manager for {@link LocketPatchFeature#LOCAL_FRIEND_MUTE} and
 * {@link LocketPatchFeature#FRIEND_NOTIF_MUTE}, providing live search, filter chips, independent
 * per-friend <b>Feed</b> and <b>Notifs</b> toggles, manual UID/name pre-muting, and one-tap
 * <i>Unmute all</i>.
 */
@SuppressWarnings("unused")
public final class LocketFriendMuteDialog extends Dialog {

    private enum FilterMode {
        ALL("All"),
        MUTED("Muted"),
        FEED("Feed muted"),
        NOTIFS("Notifs muted");

        final String label;

        FilterMode(String label) {
            this.label = label;
        }
    }

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;

    private View backdropView;
    private View sheetContainer;
    private LinearLayout listCard;
    private LinearLayout chipsRow;
    private TextView countSummary;
    private TextView unmuteAllBtn;
    private FilterMode activeFilter = FilterMode.ALL;
    private String searchQuery = "";
    private List<LocketFriendMuteStore.FriendEntry> allFriends = new ArrayList<>();
    private float dragStartRawY;
    private boolean isDraggingSheet;

    public static void show(Activity hostActivity, Runnable onChanged) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new LocketFriendMuteDialog(hostActivity, new LocketTheme(hostActivity), onChanged).show();
    }

    public LocketFriendMuteDialog(Activity hostActivity, LocketTheme theme, Runnable onChanged) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = hostActivity;
        this.theme = theme != null ? theme : new LocketTheme(hostActivity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        LocketFriendMuteStore.init(hostActivity);
        buildUi();
        reloadEntries();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Dialog", "LocketFriendMuteDialog show failed: " + t.getClass().getSimpleName());
        }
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
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(24), 0, true);
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(56), 200L);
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
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(44);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        sheet.addView(buildSearchAndControls());

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        LinearLayout toolsCard = ui.buildCard();
        toolsCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ui.addActionRow(
                toolsCard,
                "ic_add",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Add by UID / name",
                "Pre-mute a friend manually by Firebase UID, display name, or @username",
                LocketTheme.COLOR_WHITE,
                this::openAddManualDialog
        );
        content.addView(toolsCard);

        TextView listHeader = new TextView(hostActivity);
        listHeader.setText("FRIENDS DIRECTORY");
        listHeader.setTextColor(LocketTheme.COLOR_WHITE_50);
        listHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        listHeader.setTypeface(theme.fontBold);
        listHeader.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams hdrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hdrLp.topMargin = theme.dp(14);
        hdrLp.bottomMargin = theme.dp(8);
        hdrLp.leftMargin = theme.dp(8);
        listHeader.setLayoutParams(hdrLp);
        content.addView(listHeader);

        listCard = ui.buildCard();
        listCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(listCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText("Muted Friends");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        col.addView(title);

        countSummary = new TextView(hostActivity);
        countSummary.setTextColor(LocketTheme.COLOR_WHITE_60);
        countSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        countSummary.setTypeface(theme.fontMedium);
        countSummary.setPadding(0, theme.dp(2), theme.dp(6), 0);
        col.addView(countSummary);
        header.addView(col);

        unmuteAllBtn = new TextView(hostActivity);
        unmuteAllBtn.setText("Unmute all");
        unmuteAllBtn.setContentDescription("Unmute all friends");
        unmuteAllBtn.setGravity(Gravity.CENTER);
        unmuteAllBtn.setMinimumHeight(theme.dp(44));
        unmuteAllBtn.setTextColor(LocketTheme.COLOR_DANGER);
        unmuteAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        unmuteAllBtn.setTypeface(theme.fontBold);
        unmuteAllBtn.setPadding(theme.dp(11), theme.dp(8), theme.dp(11), theme.dp(8));
        GradientDrawable resetBg = new GradientDrawable();
        resetBg.setColor(LocketTheme.COLOR_DANGER_TINT);
        resetBg.setCornerRadius(theme.dp(10));
        unmuteAllBtn.setBackground(resetBg);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resetLp.rightMargin = theme.dp(4);
        unmuteAllBtn.setLayoutParams(resetLp);
        unmuteAllBtn.setOnClickListener(v -> ui.showConfirmSheet(
                hostActivity,
                "Unmute all friends?",
                "This removes all feed and notification mutes across your friends list.",
                "Unmute all",
                true,
                "Cancel",
                () -> {
                    int prevFeed = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
                    LocketFriendMuteStore.clearAllMutes(hostActivity);
                    if (prevFeed > 0
                            && LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                            && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE)) {
                        LocketPatchesSettings.markPendingRestart();
                    }
                    notifyChanged();
                    reloadEntries();
                    Toast.makeText(hostActivity, "Unmuted all friends", Toast.LENGTH_SHORT).show();
                }
        ));
        header.addView(unmuteAllBtn);

        View closeBtn = ui.buildCloseButton("Close muted friends", this::dismiss);
        header.addView(closeBtn);
        return header;
    }

    private View buildSearchAndControls() {
        LinearLayout container = new LinearLayout(hostActivity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        container.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(8));

        EditText search = new EditText(hostActivity);
        search.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        search.setHint("Search friends by name, @username, or UID...");
        search.setContentDescription("Search friends by name, username, or UID");
        search.setMinimumHeight(theme.dp(44));
        search.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        search.setTextColor(LocketTheme.COLOR_WHITE);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setTypeface(theme.fontMedium);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(14));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        search.setBackground(bg);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                renderFilteredList();
            }
        });
        container.addView(search);

        HorizontalScrollView chipScroll = new HorizontalScrollView(hostActivity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = theme.dp(10);
        chipScroll.setLayoutParams(scrollLp);

        chipsRow = new LinearLayout(hostActivity);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        chipScroll.addView(chipsRow);
        container.addView(chipScroll);
        renderFilterChips();

        return container;
    }

    private void renderFilterChips() {
        chipsRow.removeAllViews();
        for (final FilterMode mode : FilterMode.values()) {
            boolean selected = mode == activeFilter;
            TextView chip = new TextView(hostActivity);
            chip.setText(mode.label);
            chip.setTextColor(selected ? LocketTheme.COLOR_SHEET_BG : LocketTheme.COLOR_WHITE);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
            chip.setPadding(theme.dp(14), theme.dp(6), theme.dp(14), theme.dp(6));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_CARD_BG);
            chipBg.setCornerRadius(theme.dp(16));
            if (!selected) {
                chipBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            }
            chip.setBackground(chipBg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = theme.dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                activeFilter = mode;
                renderFilterChips();
                reloadEntries();
            });
            chipsRow.addView(chip);
        }
    }

    private void reloadEntries() {
        allFriends = LocketFriendMuteStore.getAllFriends(hostActivity);
        refreshHeaderSummary();
        renderFilteredList();
    }

    private void refreshHeaderSummary() {
        int totalCount = LocketFriendMuteStore.getAllFriends(hostActivity).size();
        int feedMuted = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
        int notifMuted = LocketFriendMuteStore.getNotifMutedCount(hostActivity);
        countSummary.setText(totalCount + " friends  •  "
                + feedMuted + " feed muted  •  "
                + notifMuted + " notif muted");
        unmuteAllBtn.setVisibility((feedMuted > 0 || notifMuted > 0) ? View.VISIBLE : View.GONE);
    }

    private void renderFilteredList() {
        listCard.removeAllViews();
        List<LocketFriendMuteStore.FriendEntry> visible = new ArrayList<>();
        for (LocketFriendMuteStore.FriendEntry entry : allFriends) {
            if (!matchesFilter(entry)) {
                continue;
            }
            if (!searchQuery.isEmpty()) {
                String n = entry.name.toLowerCase(Locale.US);
                String u = entry.username.toLowerCase(Locale.US);
                String id = entry.uid.toLowerCase(Locale.US);
                if (!n.contains(searchQuery) && !u.contains(searchQuery)
                        && !("@" + u).contains(searchQuery) && !id.contains(searchQuery)) {
                    continue;
                }
            }
            visible.add(entry);
        }

        if (visible.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            empty.setText(allFriends.isEmpty()
                    ? "No synced friends yet. Open Locket's main screen once to sync your friend list, or tap \"Add by UID / name\" above."
                    : "No friends match the current filter.");
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setTypeface(theme.fontMedium);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(theme.dp(20), theme.dp(26), theme.dp(20), theme.dp(26));
            listCard.addView(empty);
            return;
        }

        for (int i = 0; i < visible.size(); i++) {
            if (i > 0) {
                View divider = new View(hostActivity);
                divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);
                dlp.leftMargin = theme.dp(14);
                dlp.rightMargin = theme.dp(14);
                divider.setLayoutParams(dlp);
                listCard.addView(divider);
            }
            listCard.addView(buildFriendRow(visible.get(i)));
        }
    }

    private boolean matchesFilter(LocketFriendMuteStore.FriendEntry entry) {
        switch (activeFilter) {
            case MUTED:
                return entry.isMuted();
            case FEED:
                return entry.muteFeed;
            case NOTIFS:
                return entry.muteNotif;
            case ALL:
            default:
                return true;
        }
    }

    private View buildFriendRow(final LocketFriendMuteStore.FriendEntry initialEntry) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
        row.setBackground(theme.buildRowRipple());

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        final TextView nameText = new TextView(hostActivity);
        nameText.setText(initialEntry.displayLabel());
        nameText.setTextColor(initialEntry.isMuted() ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
        nameText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        nameText.setTypeface(theme.fontSemibold);
        nameText.setSingleLine(true);
        nameText.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(nameText);

        TextView subText = new TextView(hostActivity);
        subText.setText(formatSecondaryMeta(initialEntry));
        subText.setTextColor(LocketTheme.COLOR_WHITE_50);
        subText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        subText.setTypeface(theme.fontMedium);
        subText.setSingleLine(true);
        subText.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        subText.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subText);
        row.addView(textCol);

        row.setOnLongClickListener(v -> {
            copyToClipboard("Locket Friend UID", initialEntry.uid);
            Toast.makeText(hostActivity, "Copied UID: " + initialEntry.uid, Toast.LENGTH_SHORT).show();
            return true;
        });

        LinearLayout togglesRow = new LinearLayout(hostActivity);
        togglesRow.setOrientation(LinearLayout.HORIZONTAL);
        togglesRow.setGravity(Gravity.CENTER_VERTICAL);
        togglesRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final boolean[] state = new boolean[]{initialEntry.muteFeed, initialEntry.muteNotif};

        final TextView feedLabel = buildToggleColumnLabel("FEED", state[0]);
        final LocketToggleView feedToggle = new LocketToggleView(hostActivity, state[0], true);
        LinearLayout feedCol = wrapToggleColumn(
                feedLabel, feedToggle, 0, "Mute feed for " + initialEntry.displayLabel());

        final TextView notifLabel = buildToggleColumnLabel("NOTIFS", state[1]);
        final LocketToggleView notifToggle = new LocketToggleView(hostActivity, state[1], true);
        LinearLayout notifCol = wrapToggleColumn(
                notifLabel, notifToggle, theme.dp(8), "Mute notifications for " + initialEntry.displayLabel());

        feedToggle.setOnToggleListener(checked -> {
            state[0] = checked;
            feedLabel.setTextColor(checked ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_50);
            nameText.setTextColor((state[0] || state[1]) ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
            LocketFriendMuteStore.setMuteFlags(
                    hostActivity,
                    initialEntry.uid,
                    initialEntry.name,
                    initialEntry.username,
                    state[0],
                    state[1]
            );
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE)) {
                LocketPatchesSettings.markPendingRestart();
            }
            refreshHeaderSummary();
            notifyChanged();
            if (activeFilter != FilterMode.ALL && !matchesCurrentState(state[0], state[1])) {
                reloadEntries();
            }
        });

        notifToggle.setOnToggleListener(checked -> {
            state[1] = checked;
            notifLabel.setTextColor(checked ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_50);
            nameText.setTextColor((state[0] || state[1]) ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
            LocketFriendMuteStore.setMuteFlags(
                    hostActivity,
                    initialEntry.uid,
                    initialEntry.name,
                    initialEntry.username,
                    state[0],
                    state[1]
            );
            refreshHeaderSummary();
            notifyChanged();
            if (activeFilter != FilterMode.ALL && !matchesCurrentState(state[0], state[1])) {
                reloadEntries();
            }
        });

        togglesRow.addView(feedCol);
        togglesRow.addView(notifCol);
        row.addView(togglesRow);
        return row;
    }

    private boolean matchesCurrentState(boolean muteFeed, boolean muteNotif) {
        switch (activeFilter) {
            case MUTED:
                return muteFeed || muteNotif;
            case FEED:
                return muteFeed;
            case NOTIFS:
                return muteNotif;
            case ALL:
            default:
                return true;
        }
    }

    private TextView buildToggleColumnLabel(String text, boolean active) {
        TextView label = new TextView(hostActivity);
        label.setText(text);
        label.setTextColor(active ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_50);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        label.setTypeface(theme.fontBold);
        label.setLetterSpacing(0.05f);
        label.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(3);
        label.setLayoutParams(lp);
        return label;
    }

    private LinearLayout wrapToggleColumn(
            TextView label,
            final LocketToggleView toggle,
            int leftMarginPx,
            String contentDescription
    ) {
        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setMinimumWidth(theme.dp(48));
        col.setMinimumHeight(theme.dp(48));
        col.setPadding(theme.dp(4), theme.dp(4), theme.dp(4), theme.dp(4));
        col.setBackground(theme.buildRowRipple());
        col.setClickable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = leftMarginPx;
        col.setLayoutParams(lp);
        col.addView(label);
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.gravity = Gravity.CENTER_HORIZONTAL;
        toggle.setLayoutParams(toggleLp);
        col.addView(toggle);
        LocketSheetComponents.bindSwitchAccessibility(col, toggle, contentDescription);
        col.setOnClickListener(v -> toggle.toggle());
        return col;
    }

    private static String formatSecondaryMeta(LocketFriendMuteStore.FriendEntry entry) {
        String shortUid = shortenUid(entry.uid);
        if (!entry.username.isEmpty() && !entry.name.isEmpty()) {
            return "@" + entry.username + "  •  " + shortUid;
        }
        if (entry.name.isEmpty() && entry.username.isEmpty()) {
            return "Manual UID  •  hold to copy";
        }
        return shortUid;
    }

    private static String shortenUid(String uid) {
        if (uid == null || uid.length() <= 14) {
            return uid != null ? uid : "";
        }
        return uid.substring(0, 6) + "…" + uid.substring(uid.length() - 4);
    }

    private void openAddManualDialog() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        final FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(theme.buildSheetBackground());
        card.setPadding(theme.dp(18), theme.dp(12), theme.dp(18), theme.dp(22));
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.BOTTOM;
        card.setLayoutParams(cardLp);

        final Dialog modal = new Dialog(hostActivity, android.R.style.Theme_Translucent_NoTitleBar) {
            @Override
            public void show() {
                if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                    return;
                }
                try {
                    super.show();
                    LocketLifecycle.registerDialog(this);
                } catch (RuntimeException t) {
                    LocketLifecycle.unregisterDialog(this);
                    LocketPatchesLogger.warn("Dialog", "LocketFriendMuteDialog add-friend modal show failed: " + t.getClass().getSimpleName());
                }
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
                LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
                LocketSheetComponents.applyBottomSheetWindowInsets(
                        backdrop, card, theme.dp(48), theme.dp(22), true);
                LocketSheetComponents.animateSheetEntrance(card, theme.dp(48), 180L);
            }
        };
        modal.requestWindowFeature(Window.FEATURE_NO_TITLE);
        modal.setCanceledOnTouchOutside(true);
        backdrop.setOnClickListener(v -> modal.dismiss());

        card.addView(ui.buildGrabber());

        ScrollView formScroll = new ScrollView(hostActivity);
        formScroll.setVerticalScrollBarEnabled(false);
        formScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout formBody = new LinearLayout(hostActivity);
        formBody.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(hostActivity);
        title.setText("Add friend by UID / name");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(theme.fontBold);
        title.setPadding(0, theme.dp(6), 0, theme.dp(2));
        formBody.addView(title);

        TextView sub = new TextView(hostActivity);
        sub.setText("Enter a Firebase UID (for feed + notification mute) and/or exact display name.");
        sub.setTextColor(LocketTheme.COLOR_WHITE_60);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTypeface(theme.fontMedium);
        sub.setPadding(0, 0, 0, theme.dp(12));
        formBody.addView(sub);

        final EditText uidInput = buildModalInput("Firebase UID (recommended for Feed mute)", true, 0);
        formBody.addView(uidInput);

        final EditText nameInput = buildModalInput("Display name (e.g. Alice Smith)", false, theme.dp(8));
        formBody.addView(nameInput);

        final EditText userInput = buildModalInput("@username (optional)", false, theme.dp(8));
        formBody.addView(userInput);

        final boolean[] flags = new boolean[]{true, true};
        LinearLayout flagsCard = ui.buildCard();
        LinearLayout.LayoutParams fcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fcLp.topMargin = theme.dp(12);
        flagsCard.setLayoutParams(fcLp);

        flagsCard.addView(buildModalToggleRow("Mute moments in History & Catch Up", true, checked -> flags[0] = checked));
        View div = new View(hostActivity);
        div.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        dlp.leftMargin = theme.dp(14);
        dlp.rightMargin = theme.dp(14);
        div.setLayoutParams(dlp);
        flagsCard.addView(div);
        flagsCard.addView(buildModalToggleRow("Silence push notifications", true, checked -> flags[1] = checked));
        formBody.addView(flagsCard);

        final TextView errLabel = new TextView(hostActivity);
        errLabel.setTextColor(LocketTheme.COLOR_DANGER);
        errLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        errLabel.setTypeface(theme.fontMedium);
        errLabel.setPadding(0, theme.dp(8), 0, 0);
        errLabel.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        errLabel.setVisibility(View.GONE);
        formBody.addView(errLabel);

        formScroll.addView(formBody);
        card.addView(formScroll);

        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.topMargin = theme.dp(14);
        btnRow.setLayoutParams(btnRowLp);

        TextView cancelBtn = buildSmallButton("Cancel", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE);
        cancelBtn.setOnClickListener(v -> modal.dismiss());
        btnRow.addView(cancelBtn);

        TextView saveBtn = buildSmallButton("Save mute", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_SHEET_BG);
        saveBtn.setOnClickListener(v -> {
            String rawUid = uidInput.getText() == null ? "" : uidInput.getText().toString().trim();
            String rawName = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            String rawUser = userInput.getText() == null ? "" : userInput.getText().toString().trim();
            while (rawUser.startsWith("@")) {
                rawUser = rawUser.substring(1).trim();
            }

            if (rawUid.isEmpty() && rawName.length() < 2 && rawUser.isEmpty()) {
                errLabel.setText("Enter at least a Firebase UID or display name (2+ characters).");
                errLabel.setVisibility(View.VISIBLE);
                return;
            }
            if (!flags[0] && !flags[1]) {
                errLabel.setText("Enable at least Feed mute or Notification mute.");
                errLabel.setVisibility(View.VISIBLE);
                return;
            }

            String resolvedUid = resolveOrCreateUid(rawUid, rawName, rawUser);
            LocketFriendMuteStore.setMuteFlags(
                    hostActivity,
                    resolvedUid,
                    rawName,
                    rawUser,
                    flags[0],
                    flags[1]
            );
            if (flags[0]
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE)) {
                LocketPatchesSettings.markPendingRestart();
            }
            notifyChanged();
            reloadEntries();
            modal.dismiss();
        });
        btnRow.addView(saveBtn);

        card.addView(btnRow);
        backdrop.addView(card);
        modal.setContentView(backdrop);
        modal.show();
    }

    private String resolveOrCreateUid(String rawUid, String rawName, String rawUser) {
        if (!rawUid.isEmpty()) {
            return rawUid;
        }
        for (LocketFriendMuteStore.FriendEntry existing : allFriends) {
            if (!rawUser.isEmpty() && rawUser.equalsIgnoreCase(existing.username)) {
                return existing.uid;
            }
            if (!rawName.isEmpty() && rawName.equalsIgnoreCase(existing.name)) {
                return existing.uid;
            }
        }
        String basis = !rawUser.isEmpty() ? rawUser : rawName;
        String slug = basis.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]+", "_");
        if (slug.isEmpty()) {
            slug = Long.toHexString(System.currentTimeMillis());
        }
        return "manual_" + slug;
    }

    private EditText buildModalInput(String hint, boolean monospace, int topMarginPx) {
        EditText input = new EditText(hostActivity);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMarginPx;
        input.setLayoutParams(lp);
        input.setHint(hint);
        input.setContentDescription(hint);
        input.setMinimumHeight(theme.dp(44));
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        input.setTypeface(monospace ? Typeface.MONOSPACE : theme.fontMedium);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(128)});
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        input.setBackground(bg);
        return input;
    }

    private View buildModalToggleRow(
            String titleText,
            boolean initialChecked,
            final LocketToggleView.OnToggleListener listener
    ) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));

        TextView label = new TextView(hostActivity);
        label.setText(titleText);
        label.setTextColor(LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        label.setPadding(0, 0, theme.dp(10), 0);
        row.addView(label);

        final LocketToggleView toggle = new LocketToggleView(hostActivity, initialChecked, true);
        toggle.setOnToggleListener(listener);
        row.setOnClickListener(v -> toggle.toggle());
        row.addView(toggle);
        LocketSheetComponents.bindSwitchAccessibility(row, toggle, null);
        return row;
    }

    private TextView buildSmallButton(String label, int bgColor, int textColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(48));
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(8);
        btn.setLayoutParams(lp);
        return btn;
    }

    private void copyToClipboard(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable.
        }
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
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
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
