package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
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
 * XChat key backup, Juicebox PIN / recovery-code unlock, and verification overview.
 * Drives the host {@code com.x.dms.mi.v(pin, cont)} recovery flow through {@code HarpyBackend}
 * without ever persisting or logging secrets.
 */
final class XChatKeySecurityPage implements HarpyPage {

    interface Host {
        void onKeySecurityBack();

        void openSafetyNumber(MessagesModel.Conversation conversation);
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private boolean destroyed;
    private boolean loading = true;
    private boolean recovering;
    private boolean recoveryModeText; // false = numeric PIN, true = recovery code text
    private MessagesModel.SecurityStatus status = new MessagesModel.SecurityStatus();
    private MessagesModel.KeyRecoveryResult lastRecovery;

    private LinearLayout rootView;
    private LinearLayout contentContainer;
    private EditText pinInput;

    XChatKeySecurityPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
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

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(dp(16), dp(12), dp(16), dp(32));
        scroll.addView(contentContainer, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        renderBody();
        loadStatus();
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
        if (host != null) host.onKeySecurityBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null || destroyed) return;
        theme = newTheme;
        if (rootView == null) return;
        paintRootBackground();
        renderBody();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        if (pinInput != null) pinInput.setText("");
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
                if (host != null) host.onKeySecurityBack();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("xchat.security_title", "encryption & key backup"));
        title.setTextSize(17 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(theme.text);
        title.setSingleLine(true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(8);
        header.addView(title, tlp);

        ImageView refresh = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH,
                dp(19), theme.text);
        refresh.setPadding(dp(10), dp(10), dp(10), dp(10));
        refresh.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(refresh, HarpyI18n.t("common.refresh", "refresh"));
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadStatus();
            }
        });
        header.addView(refresh, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return header;
    }

    private void loadStatus() {
        loading = true;
        renderBody();
        if (!HarpyBackend.isInstalled()) {
            loading = false;
            renderBody();
            return;
        }
        HarpyBackend.get().dm().fetchSecurityStatus(activity,
                new BackendTypes.Callback<MessagesModel.SecurityStatus>() {
                    @Override
                    public void onSuccess(MessagesModel.SecurityStatus result) {
                        if (destroyed) return;
                        loading = false;
                        status = result != null ? result : new MessagesModel.SecurityStatus();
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

        if (loading) {
            FrameLayout spinWrap = new FrameLayout(activity);
            spinWrap.setPadding(0, dp(36), 0, dp(36));
            spinWrap.addView(new HarpySpinner(activity, theme),
                    new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
            contentContainer.addView(spinWrap, new LinearLayout.LayoutParams(-1, -2));
            return;
        }

        // 1. Key status overview card.
        boolean hasAnyLocalKey = status.hasLocalKeypair || status.hasKeyMaterial;
        boolean needsRecovery = status.blockedConversationCount > 0;
        boolean backupRegistered = "REGISTERED".equals(status.hostBackupState);
        boolean notSetUp = !hasAnyLocalKey && !needsRecovery && !backupRegistered;
        boolean healthy = !needsRecovery && (hasAnyLocalKey || notSetUp);
        int accent = healthy ? 0xFF2ECC71 : 0xFFF39C12;
        LinearLayout statusCard = createCard();
        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout badge = new FrameLayout(activity);
        GradientDrawable bbg = new GradientDrawable();
        bbg.setShape(GradientDrawable.OVAL);
        bbg.setColor(HarpyTheme.withAlpha(accent, 0x22));
        badge.setBackground(bbg);
        badge.addView(HarpyIcons.create(activity,
                healthy ? HarpyIcons.Icon.CHECK : HarpyIcons.Icon.KEY, dp(22), accent),
                new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        topRow.addView(badge, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView stTitle = new TextView(activity);
        if (needsRecovery) {
            stTitle.setText(HarpyI18n.t("xchat.status_blocked", "keys need recovery"));
        } else if (hasAnyLocalKey) {
            stTitle.setText(HarpyI18n.t("xchat.status_healthy", "device keys active"));
        } else if (backupRegistered) {
            stTitle.setText(HarpyI18n.t("xchat.status_backup_only",
                    "key backup registered, no local keys"));
        } else {
            stTitle.setText(HarpyI18n.t("xchat.status_not_set_up",
                    "XChat encryption not set up"));
        }
        stTitle.setTextSize(15.5f + theme.fontDelta);
        stTitle.setTypeface(Fonts.comfortaa(activity, true));
        stTitle.setTextColor(healthy ? 0xFF2ECC71 : theme.text);
        titleCol.addView(stTitle);

        TextView stSub = new TextView(activity);
        stSub.setText(buildBackupSummary());
        stSub.setTextSize(12.5f);
        stSub.setTypeface(Fonts.openSans(activity, false));
        stSub.setTextColor(theme.subtext);
        titleCol.addView(stSub);

        LinearLayout.LayoutParams tcl = new LinearLayout.LayoutParams(0, -2, 1f);
        tcl.leftMargin = dp(12);
        topRow.addView(titleCol, tcl);
        statusCard.addView(topRow);

        // Stat grid.
        LinearLayout statRow = new LinearLayout(activity);
        statRow.setOrientation(LinearLayout.HORIZONTAL);
        statRow.addView(statBox(
                status.latestLocalKeyVersion > 0L ? "v" + status.latestLocalKeyVersion : "—",
                HarpyI18n.t("xchat.stat_latest_key", "latest key")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        statRow.addView(new View(activity), new LinearLayout.LayoutParams(dp(8), 1));
        statRow.addView(statBox(
                String.valueOf(status.blockedConversationCount),
                HarpyI18n.t("xchat.stat_blocked", "locked chats")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        statRow.addView(new View(activity), new LinearLayout.LayoutParams(dp(8), 1));
        statRow.addView(statBox(
                String.valueOf(status.verifiedPeerCount),
                HarpyI18n.t("xchat.stat_verified", "verified")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams srl = new LinearLayout.LayoutParams(-1, -2);
        srl.topMargin = dp(14);
        statusCard.addView(statRow, srl);

        if (!status.blockedByVersions.isEmpty()) {
            TextView blockedTv = new TextView(activity);
            blockedTv.setText(HarpyI18n.tf("xchat.blocked_versions",
                    "missing private key version(s): %s", joinLongs(status.blockedByVersions)));
            blockedTv.setTextSize(12);
            blockedTv.setTypeface(Typeface.MONOSPACE);
            blockedTv.setTextColor(0xFFF39C12);
            LinearLayout.LayoutParams bvl = new LinearLayout.LayoutParams(-1, -2);
            bvl.topMargin = dp(10);
            statusCard.addView(blockedTv, bvl);
        }
        contentContainer.addView(statusCard, cardParams(0));

        // 2. Juicebox PIN / Recovery code unlock card.
        pinInput = null;
        if (needsRecovery || backupRegistered) {
        LinearLayout recoverCard = createCard();
        TextView recTitle = new TextView(activity);
        recTitle.setText(HarpyI18n.t("xchat.recover_title", "unlock key backup (juicebox)"));
        recTitle.setTextSize(14.5f + theme.fontDelta);
        recTitle.setTypeface(Fonts.comfortaa(activity, true));
        recTitle.setTextColor(theme.accent);
        recoverCard.addView(recTitle);

        TextView recDesc = new TextView(activity);
        recDesc.setText(HarpyI18n.t("xchat.recover_desc",
                "enter your X Chat PIN or recovery code to restore your encrypted message keys through the host Juicebox client. secrets are never logged or stored."));
        recDesc.setTextSize(12.5f + theme.fontDelta);
        recDesc.setTypeface(Fonts.openSans(activity, false));
        recDesc.setTextColor(theme.subtext);
        recDesc.setLineSpacing(0f, 1.22f);
        LinearLayout.LayoutParams rdl = new LinearLayout.LayoutParams(-1, -2);
        rdl.topMargin = dp(6);
        recoverCard.addView(recDesc, rdl);

        // Mode toggle pills: Numeric PIN vs Recovery Code.
        LinearLayout modeRow = new LinearLayout(activity);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView pinMode = modePill(HarpyI18n.t("xchat.mode_pin", "PIN"), !recoveryModeText,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!recoveryModeText) return;
                        recoveryModeText = false;
                        renderBody();
                    }
                });
        TextView codeMode = modePill(HarpyI18n.t("xchat.mode_recovery_code", "recovery code"),
                recoveryModeText, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (recoveryModeText) return;
                        recoveryModeText = true;
                        renderBody();
                    }
                });
        modeRow.addView(pinMode, new LinearLayout.LayoutParams(0, dp(32), 1f));
        LinearLayout.LayoutParams cml = new LinearLayout.LayoutParams(0, dp(32), 1f);
        cml.leftMargin = dp(8);
        modeRow.addView(codeMode, cml);
        LinearLayout.LayoutParams mrl = new LinearLayout.LayoutParams(-1, -2);
        mrl.topMargin = dp(12);
        recoverCard.addView(modeRow, mrl);

        pinInput = new EditText(activity);
        pinInput.setHint(recoveryModeText
                ? HarpyI18n.t("xchat.recovery_hint", "enter recovery code")
                : HarpyI18n.t("xchat.pin_hint", "enter passcode / PIN"));
        pinInput.setHintTextColor(HarpyTheme.withAlpha(theme.subtext, 0x88));
        pinInput.setTextColor(theme.text);
        pinInput.setTypeface(Typeface.MONOSPACE);
        pinInput.setTextSize(16);
        pinInput.setSingleLine(true);
        pinInput.setInputType(recoveryModeText
                ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)
                : (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD));
        pinInput.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x12));
        ibg.setCornerRadius(dp(10));
        ibg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
        pinInput.setBackground(ibg);
        LinearLayout.LayoutParams pil = new LinearLayout.LayoutParams(-1, dp(46));
        pil.topMargin = dp(10);
        recoverCard.addView(pinInput, pil);

        TextView unlockBtn = new TextView(activity);
        unlockBtn.setText(recovering
                ? HarpyI18n.t("common.loading", "loading...")
                : HarpyI18n.t("xchat.recover_action", "unlock & restore keys"));
        unlockBtn.setTextSize(14);
        unlockBtn.setTypeface(Fonts.comfortaa(activity, true));
        unlockBtn.setGravity(Gravity.CENTER);
        unlockBtn.setTextColor(theme.onPrimary);
        unlockBtn.setBackground(HarpyButtons.rippleSurface(
                activity, theme, theme.primary, 0, 0, 999,
                HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        HarpyButtons.setEnabled(unlockBtn, !recovering);
        unlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitRecovery();
            }
        });
        LinearLayout.LayoutParams ubl = new LinearLayout.LayoutParams(-1, dp(44));
        ubl.topMargin = dp(12);
        recoverCard.addView(unlockBtn, ubl);

        if (lastRecovery != null) {
            int color = lastRecovery.success ? 0xFF2ECC71 : theme.error;
            TextView resTv = new TextView(activity);
            resTv.setText(formatRecoveryMessage(lastRecovery));
            resTv.setTextSize(13);
            resTv.setTypeface(Fonts.openSans(activity, true));
            resTv.setTextColor(color);
            resTv.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable rbg = new GradientDrawable();
            rbg.setColor(HarpyTheme.withAlpha(color, 0x1E));
            rbg.setCornerRadius(dp(10));
            resTv.setBackground(rbg);
            LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(-1, -2);
            resLp.topMargin = dp(10);
            recoverCard.addView(resTv, resLp);
        }
        contentContainer.addView(recoverCard, cardParams(dp(12)));
        } else if (notSetUp) {
            LinearLayout infoCard = createCard();
            TextView infoTitle = new TextView(activity);
            infoTitle.setText(HarpyI18n.t("xchat.not_set_up_title",
                    "XChat key backup not set up"));
            infoTitle.setTextSize(14.5f + theme.fontDelta);
            infoTitle.setTypeface(Fonts.comfortaa(activity, true));
            infoTitle.setTextColor(theme.text);
            infoCard.addView(infoTitle);
            TextView infoDesc = new TextView(activity);
            infoDesc.setText(HarpyI18n.t("xchat.not_set_up_desc",
                    "this account has no XChat key backup or encrypted chats yet. Nothing to unlock."));
            infoDesc.setTextSize(12.5f + theme.fontDelta);
            infoDesc.setTypeface(Fonts.openSans(activity, false));
            infoDesc.setTextColor(theme.subtext);
            infoDesc.setLineSpacing(0f, 1.22f);
            LinearLayout.LayoutParams idl = new LinearLayout.LayoutParams(-1, -2);
            idl.topMargin = dp(6);
            infoCard.addView(infoDesc, idl);
            contentContainer.addView(infoCard, cardParams(dp(12)));
        }

        // 3. Direct 1:1 Safety Number shortcuts.
        List<MessagesModel.Conversation> directChats = new ArrayList<>();
        if (HarpyBackend.isInstalled()) {
            for (MessagesModel.Conversation c : HarpyBackend.get().dm().getConversations()) {
                if (c != null && !c.isGroup && c.peerUserId != null && !c.peerUserId.isEmpty()) {
                    directChats.add(c);
                    if (directChats.size() >= 8) break;
                }
            }
        }
        if (!directChats.isEmpty()) {
            LinearLayout snCard = createCard();
            TextView snTitle = new TextView(activity);
            snTitle.setText(HarpyI18n.t("xchat.verify_contacts", "verify safety numbers"));
            snTitle.setTextSize(14.5f + theme.fontDelta);
            snTitle.setTypeface(Fonts.comfortaa(activity, true));
            snTitle.setTextColor(theme.accent);
            snCard.addView(snTitle);

            for (int i = 0; i < directChats.size(); i++) {
                final MessagesModel.Conversation conv = directChats.get(i);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(8), dp(10), dp(8), dp(10));
                row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
                row.addView(HarpyIcons.create(activity, HarpyIcons.Icon.SHIELD,
                        dp(18), theme.subtext), new LinearLayout.LayoutParams(dp(18), dp(18)));
                TextView name = new TextView(activity);
                name.setText(!conv.title.isEmpty() ? conv.title
                        : (!conv.handle.isEmpty() ? "@" + conv.handle : conv.peerUserId));
                name.setTextSize(14 + theme.fontDelta);
                name.setTypeface(Fonts.openSans(activity, false));
                name.setTextColor(theme.text);
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, -2, 1f);
                nlp.leftMargin = dp(10);
                row.addView(name, nlp);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.openSafetyNumber(conv);
                    }
                });
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.topMargin = i == 0 ? dp(8) : dp(2);
                snCard.addView(row, rlp);
            }
            contentContainer.addView(snCard, cardParams(dp(12)));
        }
    }

    private void submitRecovery() {
        if (recovering || pinInput == null || !HarpyBackend.isInstalled()) return;
        String secret = pinInput.getText() != null ? pinInput.getText().toString().trim() : "";
        // Immediately wipe input field regardless of outcome.
        pinInput.setText("");
        if (secret.isEmpty()) return;
        recovering = true;
        lastRecovery = null;
        renderBody();
        HarpyBackend.get().dm().recoverKeyWithPin(secret,
                new BackendTypes.Callback<MessagesModel.KeyRecoveryResult>() {
                    @Override
                    public void onSuccess(MessagesModel.KeyRecoveryResult result) {
                        if (destroyed) return;
                        recovering = false;
                        lastRecovery = result;
                        if (result != null && result.success) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("xchat.recover_ok", "keys restored successfully"),
                                    false);
                            loadStatus();
                        } else {
                            renderBody();
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (destroyed) return;
                        recovering = false;
                        MessagesModel.KeyRecoveryResult fail = new MessagesModel.KeyRecoveryResult();
                        fail.success = false;
                        fail.reason = MessagesModel.KeyRecoveryResult.TRANSIENT;
                        lastRecovery = fail;
                        renderBody();
                    }
                });
    }

    private String buildBackupSummary() {
        String state = status.hostBackupState != null ? status.hostBackupState : "";
        if ("REGISTERED".equals(state)) {
            return HarpyI18n.t("xchat.backup_registered", "juicebox key backup registered");
        }
        if ("NOT_REGISTERED".equals(state)) {
            return HarpyI18n.t("xchat.backup_not_registered", "juicebox key backup not registered");
        }
        if (!status.hostBridgeAvailable) {
            return HarpyI18n.t("xchat.bridge_offline", "host keypair bridge unavailable");
        }
        return HarpyI18n.tf("xchat.local_versions_count", "%d local key version(s)",
                status.localKeypairVersions.size());
    }

    private String formatRecoveryMessage(MessagesModel.KeyRecoveryResult res) {
        if (res.success) {
            return HarpyI18n.t("xchat.recover_ok", "keys restored successfully");
        }
        if (MessagesModel.KeyRecoveryResult.INVALID_PIN.equals(res.reason)) {
            if (res.guessesRemaining >= 0) {
                return HarpyI18n.tf("xchat.recover_invalid_pin_left",
                        "incorrect PIN (%d attempts remaining)", res.guessesRemaining);
            }
            return HarpyI18n.t("xchat.recover_invalid_pin", "incorrect PIN or recovery code");
        }
        if (MessagesModel.KeyRecoveryResult.RATE_LIMIT_EXCEEDED.equals(res.reason)) {
            return HarpyI18n.t("xchat.recover_rate_limited", "too many attempts, try again later");
        }
        if (MessagesModel.KeyRecoveryResult.NOT_REGISTERED.equals(res.reason)) {
            return HarpyI18n.t("xchat.backup_not_registered", "juicebox key backup not registered");
        }
        if (MessagesModel.KeyRecoveryResult.NO_JUICEBOX_TOKENS.equals(res.reason)) {
            return HarpyI18n.t("xchat.recover_no_tokens", "no juicebox tokens available");
        }
        if (MessagesModel.KeyRecoveryResult.KEY_RECONSTRUCTION_FAILURE.equals(res.reason)) {
            return HarpyI18n.t("xchat.recover_reconstruct_failed", "key reconstruction failed");
        }
        if (MessagesModel.KeyRecoveryResult.UNAVAILABLE.equals(res.reason)) {
            return HarpyI18n.t("xchat.bridge_offline", "host keypair bridge unavailable");
        }
        return HarpyI18n.tf("xchat.recover_failed", "recovery failed: %s",
                res.reason != null && !res.reason.isEmpty() ? res.reason : "unknown");
    }

    private TextView modePill(String label, boolean active, View.OnClickListener listener) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(12.5f);
        tv.setTypeface(Fonts.comfortaa(activity, active));
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(active ? theme.onPrimary : theme.text);
        tv.setBackground(HarpyButtons.rippleSurface(
                activity, theme,
                active ? theme.primary : Color.TRANSPARENT,
                active ? 0 : HarpyTheme.withAlpha(theme.divider, 0x44),
                active ? 0 : Math.max(1, dp(1)),
                999,
                HarpyTheme.withAlpha(active ? theme.onPrimary : theme.secondary, 0x20)));
        tv.setOnClickListener(listener);
        return tv;
    }

    private LinearLayout statBox(String value, String label) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(8), dp(10), dp(8), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x14));
        bg.setCornerRadius(dp(10));
        box.setBackground(bg);

        TextView v = new TextView(activity);
        v.setText(value);
        v.setTextSize(16);
        v.setTypeface(Fonts.comfortaa(activity, true));
        v.setTextColor(theme.text);
        box.addView(v);

        TextView l = new TextView(activity);
        l.setText(label);
        l.setTextSize(11);
        l.setTypeface(Fonts.openSans(activity, false));
        l.setTextColor(theme.subtext);
        l.setSingleLine(true);
        box.addView(l);
        return box;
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

    private static String joinLongs(List<Long> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append('v').append(values.get(i));
        }
        return sb.toString();
    }

    private int dp(float v) {
        return HarpySpacing.dp(activity, v);
    }
}
