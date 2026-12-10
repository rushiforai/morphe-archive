// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketRecipientPresetsDialog.java
// Java / Android API 26+ / Locket-styled bottom-sheet manager for composer recipient presets

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Native bottom-sheet manager for {@link LocketPatchFeature#REMEMBER_RECIPIENTS}, allowing users
 * to create, edit, delete, and activate named recipient presets (including Everyone
 * {@code __ALL_FRIENDS__} or selected friends from {@link LocketFriendMuteStore}).
 */
@SuppressWarnings("unused")
public final class LocketRecipientPresetsDialog extends LocketBaseSheetDialog {

    private final Runnable onChanged;

    private TextView headerSummary;
    private LinearLayout lastCard;
    private TextView lastHeader;
    private LinearLayout presetsCard;

    public static void show(Activity hostActivity, Runnable onChanged) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new LocketRecipientPresetsDialog(hostActivity, new LocketTheme(hostActivity), onChanged).show();
    }

    public LocketRecipientPresetsDialog(Activity hostActivity, LocketTheme theme, Runnable onChanged) {
        super(hostActivity, theme);
        this.onChanged = onChanged;
        LocketRecipientStore.init(hostActivity);
        LocketFriendMuteStore.init(hostActivity);
        buildUi();
        renderContent();
    }

    @Override
    protected float getEntranceOffsetPx() {
        return theme.dp(56);
    }

    @Override
    protected long getEntranceDurationMs() {
        return 200L;
    }

    @Override
    protected int getSwipeDismissThresholdPx() {
        return theme.dp(110);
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
        sheetLp.topMargin = theme.dp(48);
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

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        LinearLayout actionsCard = ui.buildCard();
        actionsCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ui.addActionRow(
                actionsCard,
                "ic_add",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "New recipient preset",
                "Pick Everyone or specific friends to save as a reusable preset",
                LocketTheme.COLOR_WHITE,
                () -> openPresetEditor(null, null)
        );
        content.addView(actionsCard);

        lastHeader = buildSectionHeader("LAST SENT SELECTION");
        content.addView(lastHeader);

        lastCard = ui.buildCard();
        lastCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(lastCard);

        content.addView(buildSectionHeader("SAVED PRESETS"));

        presetsCard = ui.buildCard();
        presetsCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(presetsCard);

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
        title.setText("Recipient Presets");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        col.addView(title);

        headerSummary = new TextView(hostActivity);
        headerSummary.setTextColor(LocketTheme.COLOR_WHITE_60);
        headerSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerSummary.setTypeface(theme.fontMedium);
        headerSummary.setPadding(0, theme.dp(2), theme.dp(6), 0);
        col.addView(headerSummary);
        header.addView(col);

        header.addView(ui.buildCloseButton("Close recipient presets", this::dismiss));
        return header;
    }

    private TextView buildSectionHeader(String text) {
        TextView hdr = new TextView(hostActivity);
        hdr.setText(text);
        hdr.setTextColor(LocketTheme.COLOR_WHITE_50);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hdr.setTypeface(theme.fontBold);
        hdr.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        lp.bottomMargin = theme.dp(8);
        lp.leftMargin = theme.dp(8);
        hdr.setLayoutParams(lp);
        return hdr;
    }

    private void renderContent() {
        List<LocketRecipientStore.Preset> presets = LocketRecipientStore.listPresets(hostActivity);
        String activeName = LocketRecipientStore.getActivePresetName(hostActivity);
        LocketRecipientStore.Selection last = LocketRecipientStore.getLastSelection(hostActivity);

        String activeLabel = activeName.isEmpty() ? "No active preset" : ("Active: " + activeName);
        headerSummary.setText(presets.size() + (presets.size() == 1 ? " preset" : " presets")
                + "  \u2022  " + activeLabel);

        lastCard.removeAllViews();
        if (last == null || last.isEmpty()) {
            lastHeader.setVisibility(View.GONE);
            lastCard.setVisibility(View.GONE);
        } else {
            lastHeader.setVisibility(View.VISIBLE);
            lastCard.setVisibility(View.VISIBLE);
            ui.addActionRow(
                    lastCard,
                    "ic_save",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Save last sent as preset",
                    formatSelectionSummary(last.friends, last.groupId),
                    LocketTheme.COLOR_WHITE,
                    () -> openPresetEditor(null, last)
            );
        }

        presetsCard.removeAllViews();
        if (presets.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            empty.setText("No saved recipient presets yet. Tap \"New recipient preset\" above to create one.");
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setTypeface(theme.fontMedium);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(theme.dp(20), theme.dp(24), theme.dp(20), theme.dp(24));
            presetsCard.addView(empty);
            return;
        }

        for (int i = 0; i < presets.size(); i++) {
            if (i > 0) {
                View divider = new View(hostActivity);
                divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);
                dlp.leftMargin = theme.dp(14);
                dlp.rightMargin = theme.dp(14);
                divider.setLayoutParams(dlp);
                presetsCard.addView(divider);
            }
            LocketRecipientStore.Preset preset = presets.get(i);
            boolean isActive = !activeName.isEmpty() && preset.name.equalsIgnoreCase(activeName);
            presetsCard.addView(buildPresetRow(preset, isActive));
        }
    }

    private View buildPresetRow(final LocketRecipientStore.Preset preset, final boolean isActive) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(10), theme.dp(12));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> {
            LocketRecipientStore.setActivePreset(hostActivity, preset.name);
            renderContent();
            notifyChanged();
            Toast.makeText(hostActivity, "Active preset: " + preset.name, Toast.LENGTH_SHORT).show();
        });

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(8), 0);

        LinearLayout titleRow = new LinearLayout(hostActivity);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameView = new TextView(hostActivity);
        nameView.setText(preset.name);
        nameView.setTextColor(isActive ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        nameView.setTypeface(theme.fontSemibold);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(nameView);

        if (isActive) {
            TextView pill = ui.buildPill("ACTIVE", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.leftMargin = theme.dp(8);
            pill.setLayoutParams(pillLp);
            titleRow.addView(pill);
        }
        textCol.addView(titleRow);

        TextView subView = new TextView(hostActivity);
        subView.setText(formatSelectionSummary(preset.friends, preset.groupId));
        subView.setTextColor(LocketTheme.COLOR_WHITE_60);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setTypeface(theme.fontMedium);
        subView.setSingleLine(true);
        subView.setEllipsize(TextUtils.TruncateAt.END);
        subView.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subView);
        row.addView(textCol);

        TextView editBtn = buildPillAction("Edit", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE);
        editBtn.setOnClickListener(v -> openPresetEditor(preset, null));
        row.addView(editBtn);

        TextView delBtn = buildPillAction("Delete", LocketTheme.COLOR_DANGER_TINT, LocketTheme.COLOR_DANGER);
        LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        delLp.leftMargin = theme.dp(6);
        delBtn.setLayoutParams(delLp);
        delBtn.setOnClickListener(v -> ui.showConfirmSheet(
                hostActivity,
                "Delete preset?",
                "Remove \"" + preset.name + "\" from your saved recipient presets?",
                "Delete",
                true,
                "Cancel",
                () -> {
                    LocketRecipientStore.deletePreset(hostActivity, preset.name);
                    renderContent();
                    notifyChanged();
                }
        ));
        row.addView(delBtn);

        return row;
    }

    private TextView buildPillAction(String text, int bgColor, int textColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(36));
        btn.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(10));
        btn.setBackground(bg);
        return btn;
    }

    private String formatSelectionSummary(List<String> friends, String groupId) {
        if (groupId != null && !groupId.isEmpty()) {
            return "Group (" + shortenId(groupId) + ")";
        }
        if (friends == null || friends.isEmpty() || friends.contains(LocketRecipientStore.ALL_FRIENDS_SENTINEL)) {
            return "Everyone (All Friends)";
        }
        StringBuilder sb = new StringBuilder();
        int shown = Math.min(3, friends.size());
        for (int i = 0; i < shown; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            String uid = friends.get(i);
            String name = LocketFriendMuteStore.resolveDisplayName(hostActivity, uid);
            sb.append(name != null && !name.isEmpty() ? name : shortenId(uid));
        }
        if (friends.size() > shown) {
            sb.append(" +").append(friends.size() - shown);
        }
        return friends.size() + (friends.size() == 1 ? " friend: " : " friends: ") + sb;
    }

    private static String shortenId(String id) {
        if (id == null || id.length() <= 12) {
            return id != null ? id : "";
        }
        return id.substring(0, 6) + "\u2026" + id.substring(id.length() - 4);
    }

    private void openPresetEditor(
            final LocketRecipientStore.Preset editing,
            final LocketRecipientStore.Selection seedSelection
    ) {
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
        card.setPadding(theme.dp(18), theme.dp(12), theme.dp(18), theme.dp(20));
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        cardLp.topMargin = theme.dp(64);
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
                    LocketPatchesLogger.warn("Dialog", "LocketRecipientPresetsDialog editor modal show failed: " + t.getClass().getSimpleName());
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
                        backdrop, card, theme.dp(48), theme.dp(20), true);
                LocketSheetComponents.animateSheetEntrance(card, theme.dp(48), 180L);
            }
        };
        modal.requestWindowFeature(Window.FEATURE_NO_TITLE);
        modal.setCanceledOnTouchOutside(true);
        backdrop.setOnClickListener(v -> modal.dismiss());

        card.addView(ui.buildGrabber());

        TextView title = new TextView(hostActivity);
        title.setText(editing != null ? "Edit recipient preset" : "New recipient preset");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(theme.fontBold);
        title.setPadding(0, theme.dp(6), 0, theme.dp(10));
        card.addView(title);

        final EditText nameInput = buildInputField("Preset name (e.g. Close Friends)", LocketRecipientStore.MAX_PRESET_NAME_LEN);
        if (editing != null) {
            nameInput.setText(editing.name);
        }
        card.addView(nameInput);

        final String preservedGroupId = editing != null
                ? editing.groupId
                : (seedSelection != null ? seedSelection.groupId : null);
        final boolean[] selectEveryone = new boolean[]{false};
        final Set<String> selectedUids = new LinkedHashSet<>();

        List<String> initialFriends = editing != null
                ? editing.friends
                : (seedSelection != null ? seedSelection.friends : Collections.<String>emptyList());
        if (preservedGroupId == null) {
            if (initialFriends.contains(LocketRecipientStore.ALL_FRIENDS_SENTINEL)) {
                selectEveryone[0] = true;
            } else {
                selectedUids.addAll(initialFriends);
            }
        }

        final EditText searchInput = buildInputField("Filter friends...", 64);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = theme.dp(8);
        searchLp.bottomMargin = theme.dp(8);
        searchInput.setLayoutParams(searchLp);
        card.addView(searchInput);

        final List<LocketFriendMuteStore.FriendEntry> friends = LocketFriendMuteStore.getAllFriends(hostActivity);
        final LinearLayout pickerList = ui.buildCard();
        pickerList.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(pickerList);
        card.addView(scroll);

        final String[] filterHolder = new String[]{""};
        final boolean[] useGroup = new boolean[]{preservedGroupId != null && !preservedGroupId.isEmpty()};

        final Runnable[] renderPickerRef = new Runnable[1];
        renderPickerRef[0] = () -> {
            pickerList.removeAllViews();
            String q = filterHolder[0];

            if (preservedGroupId != null && !preservedGroupId.isEmpty()) {
                pickerList.addView(buildCheckRow(
                        "Keep Group (" + shortenId(preservedGroupId) + ")",
                        "Send to this group",
                        useGroup[0],
                        checked -> {
                            useGroup[0] = checked;
                            if (checked) {
                                selectEveryone[0] = false;
                                selectedUids.clear();
                            }
                            renderPickerRef[0].run();
                        }
                ));
                addDivider(pickerList);
            }

            if (q.isEmpty() || "everyone all friends".contains(q)) {
                pickerList.addView(buildCheckRow(
                        "Everyone (All Friends)",
                        LocketRecipientStore.ALL_FRIENDS_SENTINEL,
                        selectEveryone[0],
                        checked -> {
                            selectEveryone[0] = checked;
                            if (checked) {
                                useGroup[0] = false;
                                selectedUids.clear();
                            }
                            renderPickerRef[0].run();
                        }
                ));
            }

            if (friends.isEmpty()) {
                addDivider(pickerList);
                TextView empty = new TextView(hostActivity);
                empty.setText("Open Locket's main screen once to sync your friends directory.");
                empty.setTextColor(LocketTheme.COLOR_WHITE_50);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                empty.setTypeface(theme.fontMedium);
                empty.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));
                pickerList.addView(empty);
                return;
            }

            for (final LocketFriendMuteStore.FriendEntry friend : friends) {
                if (!q.isEmpty()) {
                    String n = friend.name.toLowerCase(Locale.US);
                    String u = friend.username.toLowerCase(Locale.US);
                    String id = friend.uid.toLowerCase(Locale.US);
                    if (!n.contains(q) && !u.contains(q) && !id.contains(q)) {
                        continue;
                    }
                }
                addDivider(pickerList);
                boolean isChecked = !selectEveryone[0] && !useGroup[0] && selectedUids.contains(friend.uid);
                String sub = !friend.username.isEmpty() ? ("@" + friend.username) : shortenId(friend.uid);
                pickerList.addView(buildCheckRow(
                        friend.displayLabel(),
                        sub,
                        isChecked,
                        checked -> {
                            if (checked) {
                                selectEveryone[0] = false;
                                useGroup[0] = false;
                                selectedUids.add(friend.uid);
                            } else {
                                selectedUids.remove(friend.uid);
                            }
                            renderPickerRef[0].run();
                        }
                ));
            }
        };
        renderPickerRef[0].run();

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filterHolder[0] = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                renderPickerRef[0].run();
            }
        });

        final TextView errLabel = new TextView(hostActivity);
        errLabel.setTextColor(LocketTheme.COLOR_DANGER);
        errLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        errLabel.setTypeface(theme.fontMedium);
        errLabel.setPadding(0, theme.dp(8), 0, 0);
        errLabel.setVisibility(View.GONE);
        card.addView(errLabel);

        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.topMargin = theme.dp(12);
        btnRow.setLayoutParams(btnRowLp);

        TextView cancelBtn = buildModalButton("Cancel", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE);
        cancelBtn.setOnClickListener(v -> modal.dismiss());
        btnRow.addView(cancelBtn);

        TextView saveBtn = buildModalButton("Save preset", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_SHEET_BG);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.leftMargin = theme.dp(8);
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setOnClickListener(v -> {
            String rawName = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            if (rawName.isEmpty()) {
                errLabel.setText("Enter a preset name.");
                errLabel.setVisibility(View.VISIBLE);
                return;
            }
            List<String> finalFriends = new ArrayList<>();
            String finalGroupId = null;
            if (useGroup[0] && preservedGroupId != null && !preservedGroupId.isEmpty()) {
                finalGroupId = preservedGroupId;
            } else if (selectEveryone[0]) {
                finalFriends.add(LocketRecipientStore.ALL_FRIENDS_SENTINEL);
            } else {
                finalFriends.addAll(selectedUids);
            }
            if (finalGroupId == null && finalFriends.isEmpty()) {
                errLabel.setText("Select Everyone or at least one friend.");
                errLabel.setVisibility(View.VISIBLE);
                return;
            }
            boolean isRename = editing != null && !editing.name.equalsIgnoreCase(rawName);
            if (editing == null || isRename) {
                List<LocketRecipientStore.Preset> existingPresets = LocketRecipientStore.listPresets(hostActivity);
                for (LocketRecipientStore.Preset p : existingPresets) {
                    if (p.name.equalsIgnoreCase(rawName)) {
                        errLabel.setText("A preset named \"" + p.name + "\" already exists.");
                        errLabel.setVisibility(View.VISIBLE);
                        return;
                    }
                }
            }
            String prevActive = LocketRecipientStore.getActivePresetName(hostActivity);
            boolean wasEditingActive = editing != null && !prevActive.isEmpty() && editing.name.equalsIgnoreCase(prevActive);
            boolean hadNoActive = prevActive.isEmpty();
            if (isRename) {
                LocketRecipientStore.deletePreset(hostActivity, editing.name);
            }
            boolean saved = LocketRecipientStore.savePreset(hostActivity, rawName, finalFriends, finalGroupId);
            if (!saved) {
                errLabel.setText("Could not save preset (max " + LocketRecipientStore.MAX_PRESETS + " presets).");
                errLabel.setVisibility(View.VISIBLE);
                return;
            }
            if (wasEditingActive || (editing == null && hadNoActive)) {
                LocketRecipientStore.setActivePreset(hostActivity, rawName);
            } else if (isRename && !prevActive.isEmpty()) {
                LocketRecipientStore.setActivePreset(hostActivity, prevActive);
            }
            modal.dismiss();
            renderContent();
            notifyChanged();
            Toast.makeText(hostActivity, "Saved preset: " + rawName, Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(saveBtn);
        card.addView(btnRow);

        backdrop.addView(card);
        modal.setContentView(backdrop);
        modal.show();
    }

    private View buildCheckRow(
            String title,
            String subtitle,
            boolean checked,
            final LocketToggleView.OnToggleListener onToggle
    ) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        row.setBackground(theme.buildRowRipple());

        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.setPadding(0, 0, theme.dp(10), 0);

        TextView t = new TextView(hostActivity);
        t.setText(title);
        t.setTextColor(checked ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(theme.fontSemibold);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(hostActivity);
            s.setText(subtitle);
            s.setTextColor(LocketTheme.COLOR_WHITE_50);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            s.setTypeface(theme.fontMedium);
            s.setSingleLine(true);
            s.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(s);
        }
        row.addView(col);

        final LocketToggleView toggle = new LocketToggleView(hostActivity, checked, true);
        toggle.setOnToggleListener(onToggle);
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    private void addDivider(LinearLayout parent) {
        if (parent.getChildCount() == 0) {
            return;
        }
        View div = new View(hostActivity);
        div.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        dlp.leftMargin = theme.dp(14);
        dlp.rightMargin = theme.dp(14);
        div.setLayoutParams(dlp);
        parent.addView(div);
    }

    private EditText buildInputField(String hint, int maxLen) {
        EditText input = new EditText(hostActivity);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        input.setHint(hint);
        input.setMinimumHeight(theme.dp(44));
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(theme.fontMedium);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLen)});
        input.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(14));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        input.setBackground(bg);
        return input;
    }

    private TextView buildModalButton(String text, int bgColor, int textColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(44));
        btn.setPadding(theme.dp(18), theme.dp(10), theme.dp(18), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(14));
        btn.setBackground(bg);
        return btn;
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}
