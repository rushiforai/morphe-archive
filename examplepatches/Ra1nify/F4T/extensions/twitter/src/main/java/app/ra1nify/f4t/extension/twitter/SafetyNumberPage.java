package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * 1:1 Harpy port of X 12.53.0 {@code com.x.dms.components.safetynumber}:
 * displays the 12x5-digit safety number grid (exact {@code cg.d} computation / host {@code v2.a}),
 * lets users verify a pasted code (space-stripped exact match), and persists/syncs the peer's
 * verified flag via host {@code v2.b}.
 */
final class SafetyNumberPage implements HarpyPage {

    interface Host {
        void onSafetyNumberBack();
    }

    private static final int TAB_MY_CODE = 0;
    private static final int TAB_VERIFY_CODE = 1;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String peerUserId;
    private final String peerName;
    private final String peerHandle;

    private boolean destroyed;
    private boolean loading = true;
    private boolean savingVerify;
    private int selectedTab = TAB_MY_CODE;
    private MessagesModel.SafetyNumberResult data = new MessagesModel.SafetyNumberResult();
    private String enteredCode = "";
    private int matchState; // 0 = idle, 1 = match, -1 = mismatch

    private LinearLayout rootView;
    private LinearLayout contentContainer;
    private final LinearLayout[] tabCells = new LinearLayout[2];
    private final ImageView[] tabIcons = new ImageView[2];
    private final TextView[] tabLabels = new TextView[2];

    SafetyNumberPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                     String peerUserId, String peerName, String peerHandle) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.peerUserId = peerUserId != null ? peerUserId.trim() : "";
        this.peerName = peerName != null ? peerName : "";
        this.peerHandle = peerHandle != null ? peerHandle : "";
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        paintRootBackground();

        View spacer = new View(activity);
        rootView.addView(spacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(56)));
        rootView.addView(buildTabsBar(), new LinearLayout.LayoutParams(-1, dp(48)));

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(dp(16), dp(12), dp(16), dp(32));
        scroll.addView(contentContainer, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        renderBody();
        loadSafetyNumber();
        return rootView;
    }

    @Override
    public void onShow() {
    }

    @Override
    public void onHide() {
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) host.onSafetyNumberBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null || destroyed) return;
        theme = newTheme;
        if (rootView == null) return;
        paintRootBackground();
        paintTabs();
        renderBody();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(6), dp(12), dp(6));

        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.accent);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.onSafetyNumberBack();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("xchat.safety_title", "safety number"));
        title.setTextSize(17 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(theme.text);
        title.setSingleLine(true);
        titles.addView(title);

        String sub = !peerName.isEmpty() ? peerName
                : (!peerHandle.isEmpty() ? "@" + peerHandle : peerUserId);
        if (!sub.isEmpty()) {
            TextView subTv = new TextView(activity);
            subTv.setText(sub);
            subTv.setTextSize(12);
            subTv.setTypeface(Fonts.openSans(activity, false));
            subTv.setTextColor(theme.subtext);
            subTv.setSingleLine(true);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            titles.addView(subTv);
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(8);
        header.addView(titles, tlp);

        ImageView refresh = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH,
                dp(19), theme.text);
        refresh.setPadding(dp(10), dp(10), dp(10), dp(10));
        refresh.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(refresh, HarpyI18n.t("common.refresh", "refresh"));
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadSafetyNumber();
            }
        });
        header.addView(refresh, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return header;
    }

    private View buildTabsBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), dp(4), dp(16), dp(6));

        String[] labels = {
                HarpyI18n.t("xchat.safety_tab_code", "safety code"),
                HarpyI18n.t("xchat.safety_tab_verify", "verify code")
        };
        HarpyIcons.Icon[] icons = {
                HarpyIcons.Icon.KEY,
                HarpyIcons.Icon.SHIELD
        };
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            LinearLayout cell = new LinearLayout(activity);
            cell.setOrientation(LinearLayout.HORIZONTAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(12), 0, dp(12), 0);

            ImageView icon = HarpyIcons.create(activity, icons[i], dp(15), theme.text);
            HarpyA11y.decorative(icon);
            cell.addView(icon, new LinearLayout.LayoutParams(dp(15), dp(15)));

            TextView label = new TextView(activity);
            label.setText(labels[i]);
            label.setTextSize(13.5f);
            label.setSingleLine(true);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
            llp.leftMargin = dp(6);
            cell.addView(label, llp);

            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selectedTab == idx) return;
                    selectedTab = idx;
                    paintTabs();
                    renderBody();
                }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (i > 0) clp.leftMargin = dp(8);
            bar.addView(cell, clp);
            tabCells[i] = cell;
            tabIcons[i] = icon;
            tabLabels[i] = label;
        }
        paintTabs();
        return bar;
    }

    private void paintTabs() {
        for (int i = 0; i < 2; i++) {
            LinearLayout cell = tabCells[i];
            ImageView icon = tabIcons[i];
            TextView label = tabLabels[i];
            if (cell == null || label == null) continue;
            boolean active = i == selectedTab;
            int fg = active ? theme.onPrimary : theme.text;
            label.setTypeface(Fonts.comfortaa(activity, active));
            label.setTextColor(fg);
            if (icon != null) {
                HarpyIcons.setColor(icon, active ? theme.onPrimary
                        : HarpyTheme.withAlpha(theme.text, 0xCC));
            }
            cell.setBackground(HarpyButtons.rippleSurface(
                    activity, theme,
                    active ? theme.primary : theme.card,
                    active ? 0 : HarpyTheme.withAlpha(theme.divider, 0x2A),
                    active ? 0 : Math.max(1, dp(1)),
                    999,
                    HarpyTheme.withAlpha(active ? theme.onPrimary : theme.secondary, 0x22)));
            HarpyA11y.tab(cell, label.getText(), active);
        }
    }

    private void loadSafetyNumber() {
        loading = true;
        renderBody();
        if (!HarpyBackend.isInstalled()) {
            loading = false;
            renderBody();
            return;
        }
        HarpyBackend.get().dm().fetchSafetyNumber(activity, peerUserId,
                new BackendTypes.Callback<MessagesModel.SafetyNumberResult>() {
                    @Override
                    public void onSuccess(MessagesModel.SafetyNumberResult result) {
                        if (destroyed) return;
                        loading = false;
                        data = result != null ? result : new MessagesModel.SafetyNumberResult();
                        renderBody();
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (destroyed) return;
                        loading = false;
                        renderBody();
                    }
                });
    }

    private void renderBody() {
        if (contentContainer == null) return;
        contentContainer.removeAllViews();

        // Status banner card.
        LinearLayout statusCard = createCard();
        LinearLayout statusRow = new LinearLayout(activity);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);

        int badgeColor = data.verified ? 0xFF2ECC71 : theme.accent;
        ImageView shield = HarpyIcons.create(activity,
                data.verified ? HarpyIcons.Icon.CHECK : HarpyIcons.Icon.SHIELD,
                dp(22), badgeColor);
        FrameLayout badgeSlot = new FrameLayout(activity);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(HarpyTheme.withAlpha(badgeColor, 0x22));
        badgeSlot.setBackground(badgeBg);
        badgeSlot.addView(shield, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        statusRow.addView(badgeSlot, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout statusTexts = new LinearLayout(activity);
        statusTexts.setOrientation(LinearLayout.VERTICAL);
        TextView statusTitle = new TextView(activity);
        statusTitle.setText(data.verified
                ? HarpyI18n.t("xchat.safety_verified", "verified")
                : HarpyI18n.t("xchat.safety_unverified", "not verified"));
        statusTitle.setTextSize(15 + theme.fontDelta);
        statusTitle.setTypeface(Fonts.comfortaa(activity, true));
        statusTitle.setTextColor(data.verified ? 0xFF2ECC71 : theme.text);
        statusTexts.addView(statusTitle);

        TextView statusDesc = new TextView(activity);
        statusDesc.setText(data.verified
                ? HarpyI18n.t("xchat.safety_verified_desc",
                "you have verified this contact's end-to-end encryption keys.")
                : HarpyI18n.t("xchat.safety_unverified_desc",
                "compare these 60 digits with your contact to confirm end-to-end encryption."));
        statusDesc.setTextSize(12.5f + theme.fontDelta);
        statusDesc.setTypeface(Fonts.openSans(activity, false));
        statusDesc.setTextColor(theme.subtext);
        statusDesc.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams sdl = new LinearLayout.LayoutParams(-1, -2);
        sdl.topMargin = dp(2);
        statusTexts.addView(statusDesc, sdl);

        LinearLayout.LayoutParams stl = new LinearLayout.LayoutParams(0, -2, 1f);
        stl.leftMargin = dp(12);
        statusRow.addView(statusTexts, stl);
        statusCard.addView(statusRow);
        contentContainer.addView(statusCard, cardParams(0));

        if (loading) {
            FrameLayout spinWrap = new FrameLayout(activity);
            spinWrap.setPadding(0, dp(36), 0, dp(36));
            spinWrap.addView(new HarpySpinner(activity, theme),
                    new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
            contentContainer.addView(spinWrap, new LinearLayout.LayoutParams(-1, -2));
            return;
        }

        if (data.blocks.isEmpty()) {
            LinearLayout emptyCard = createCard();
            TextView tv = new TextView(activity);
            tv.setText(HarpyI18n.t("xchat.safety_unavailable",
                    "safety number unavailable. make sure both devices have published XChat keys."));
            tv.setTextSize(13.5f + theme.fontDelta);
            tv.setTypeface(Fonts.openSans(activity, false));
            tv.setTextColor(theme.subtext);
            tv.setGravity(Gravity.CENTER);
            tv.setLineSpacing(0f, 1.25f);
            emptyCard.addView(tv);
            contentContainer.addView(emptyCard, cardParams(dp(12)));
            return;
        }

        if (selectedTab == TAB_MY_CODE) {
            renderMyCodeTab();
        } else {
            renderVerifyCodeTab();
        }
    }

    private void renderMyCodeTab() {
        LinearLayout gridCard = createCard();
        // 4 rows x 3 columns = 12 blocks of 5 digits.
        for (int r = 0; r < 4; r++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                int idx = r * 3 + c;
                String block = idx < data.blocks.size() ? data.blocks.get(idx) : "-----";
                TextView cell = new TextView(activity);
                cell.setText(block);
                cell.setTextSize(17);
                cell.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                cell.setTextColor(theme.text);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(4), dp(12), dp(4), dp(12));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x16));
                bg.setCornerRadius(dp(10));
                cell.setBackground(bg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
                if (c > 0) clp.leftMargin = dp(8);
                row.addView(cell, clp);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            if (r > 0) rlp.topMargin = dp(8);
            gridCard.addView(row, rlp);
        }

        if (data.myKeyVersion > 0L || data.peerKeyVersion > 0L || !data.source.isEmpty()) {
            TextView meta = new TextView(activity);
            StringBuilder sb = new StringBuilder();
            if (data.myKeyVersion > 0L) sb.append("my key v").append(data.myKeyVersion);
            if (data.peerKeyVersion > 0L) {
                if (sb.length() > 0) sb.append("  ·  ");
                sb.append("peer key v").append(data.peerKeyVersion);
            }
            if (!data.source.isEmpty()) {
                if (sb.length() > 0) sb.append("  ·  ");
                sb.append(data.source);
            }
            meta.setText(sb.toString());
            meta.setTextSize(11.5f);
            meta.setTypeface(Fonts.openSans(activity, false));
            meta.setTextColor(theme.subtext);
            meta.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-1, -2);
            mlp.topMargin = dp(12);
            gridCard.addView(meta, mlp);
        }
        contentContainer.addView(gridCard, cardParams(dp(12)));

        // Copy button.
        TextView copyBtn = actionButton(
                HarpyI18n.t("xchat.safety_copy", "copy safety number"),
                false, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        copySafetyNumber();
                    }
                });
        contentContainer.addView(copyBtn, cardParams(dp(12)));

        // Mark verified / unverified button.
        TextView verifyBtn = actionButton(
                savingVerify
                        ? HarpyI18n.t("common.loading", "loading...")
                        : (data.verified
                        ? HarpyI18n.t("xchat.safety_unmark_verified", "remove verification")
                        : HarpyI18n.t("xchat.safety_mark_verified", "mark as verified")),
                !data.verified,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!savingVerify) toggleVerified(!data.verified);
                    }
                });
        HarpyButtons.setEnabled(verifyBtn, !savingVerify);
        contentContainer.addView(verifyBtn, cardParams(dp(10)));
    }

    private void renderVerifyCodeTab() {
        LinearLayout card = createCard();
        TextView hint = new TextView(activity);
        hint.setText(HarpyI18n.t("xchat.safety_enter_hint",
                "paste or enter the 60-digit safety number shared by your contact. spaces are ignored."));
        hint.setTextSize(13 + theme.fontDelta);
        hint.setTypeface(Fonts.openSans(activity, false));
        hint.setTextColor(theme.subtext);
        hint.setLineSpacing(0f, 1.2f);
        card.addView(hint);

        final EditText input = new EditText(activity);
        input.setHint("12345 67890 ...");
        input.setHintTextColor(HarpyTheme.withAlpha(theme.subtext, 0x88));
        input.setTextColor(theme.text);
        input.setTypeface(Typeface.MONOSPACE);
        input.setTextSize(15);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x12));
        ibg.setCornerRadius(dp(10));
        ibg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
        input.setBackground(ibg);
        input.setText(enteredCode);
        input.setSelection(enteredCode.length());
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                enteredCode = s != null ? s.toString() : "";
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
        ilp.topMargin = dp(12);
        card.addView(input, ilp);

        TextView checkBtn = actionButton(
                HarpyI18n.t("xchat.safety_compare", "compare code"),
                true, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        compareEnteredCode();
                    }
                });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, dp(44));
        clp.topMargin = dp(12);
        card.addView(checkBtn, clp);

        if (matchState != 0) {
            boolean matched = matchState > 0;
            int color = matched ? 0xFF2ECC71 : theme.error;
            TextView resultTv = new TextView(activity);
            resultTv.setText(matched
                    ? HarpyI18n.t("xchat.safety_match", "safety number matches — verified!")
                    : HarpyI18n.t("xchat.safety_mismatch", "safety number does not match."));
            resultTv.setTextSize(13.5f);
            resultTv.setTypeface(Fonts.comfortaa(activity, true));
            resultTv.setTextColor(color);
            resultTv.setGravity(Gravity.CENTER);
            resultTv.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable rbg = new GradientDrawable();
            rbg.setColor(HarpyTheme.withAlpha(color, 0x1E));
            rbg.setCornerRadius(dp(10));
            resultTv.setBackground(rbg);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.topMargin = dp(12);
            card.addView(resultTv, rlp);
        }

        contentContainer.addView(card, cardParams(dp(12)));
    }

    private void compareEnteredCode() {
        String expected = joinedDigits(data.blocks);
        String actual = stripWhitespace(enteredCode);
        if (actual.isEmpty()) return;
        if (expected.equals(actual)) {
            matchState = 1;
            toggleVerified(true);
        } else {
            matchState = -1;
            renderBody();
        }
    }

    private void toggleVerified(final boolean next) {
        if (savingVerify || !HarpyBackend.isInstalled()) return;
        savingVerify = true;
        renderBody();
        HarpyBackend.get().dm().setPeerVerified(peerUserId, next,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean value) {
                        if (destroyed) return;
                        savingVerify = false;
                        data.verified = next;
                        HarpyToast.show(activity, theme,
                                next ? HarpyI18n.t("xchat.safety_verified", "verified")
                                        : HarpyI18n.t("xchat.safety_unverified", "not verified"),
                                false);
                        renderBody();
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (destroyed) return;
                        savingVerify = false;
                        String msg = error != null && error.message != null && !error.message.isEmpty()
                                ? error.message
                                : HarpyI18n.t("common.load_failed", "something went wrong");
                        HarpyToast.show(activity, theme, msg, true);
                        renderBody();
                    }
                });
    }

    private void copySafetyNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.blocks.size(); i++) {
            if (i > 0) sb.append(i % 3 == 0 ? '\n' : ' ');
            sb.append(data.blocks.get(i));
        }
        try {
            ClipboardManager cb = (ClipboardManager) activity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("safety_number", sb.toString()));
            }
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.link_copied", "copied"), false);
        } catch (Throwable ignored) {
        }
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(14));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x26));
        card.setBackground(bg);
        return card;
    }

    private TextView actionButton(String label, boolean primary, View.OnClickListener listener) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(14);
        btn.setTypeface(Fonts.comfortaa(activity, true));
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(dp(44));
        btn.setPadding(dp(16), dp(10), dp(16), dp(10));
        btn.setTextColor(primary ? theme.onPrimary : theme.text);
        btn.setBackground(HarpyButtons.rippleSurface(
                activity, theme,
                primary ? theme.primary : Color.TRANSPARENT,
                primary ? 0 : HarpyTheme.withAlpha(theme.divider, 0x66),
                primary ? 0 : Math.max(1, dp(1)),
                999,
                HarpyTheme.withAlpha(primary ? theme.onPrimary : theme.secondary, 0x26)));
        btn.setOnClickListener(listener);
        HarpyA11y.button(btn, label);
        return btn;
    }

    private LinearLayout.LayoutParams cardParams(int topMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = topMarginPx;
        return lp;
    }

    private void paintRootBackground() {
        if (rootView == null) return;
        if (theme.backgroundColors != null && theme.backgroundColors.length >= 2) {
            rootView.setBackground(new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, theme.backgroundColors));
        } else {
            rootView.setBackgroundColor(theme.background);
        }
    }

    private static String joinedDigits(List<String> blocks) {
        StringBuilder sb = new StringBuilder();
        for (String b : blocks) {
            if (b != null) sb.append(stripWhitespace(b));
        }
        return sb.toString();
    }

    private static String stripWhitespace(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isWhitespace(c)) sb.append(c);
        }
        return sb.toString();
    }

    private int dp(float v) {
        return HarpySpacing.dp(activity, v);
    }
}
