package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputFilter;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Conversation info page: preferences, participants, and moderation actions. */
final class ConversationInfoPage implements HarpyPage {

    interface Host {
        void onConversationInfoBack();

        void onSearchMessagesRequested();

        void onJumpToMessage(String messageId);

        void openSafetyNumber(MessagesModel.Conversation conversation);

        void openAuthor(TweetModel seed);

        void onConversationBlocked();
    }

    private static final class Participant {
        final long userId;
        final String name;
        final String handle;
        final boolean isSelf;

        Participant(long userId, String name, String handle, boolean isSelf) {
            this.userId = userId;
            this.name = name != null ? name : "";
            this.handle = handle != null ? handle : "";
            this.isSelf = isSelf;
        }
    }

    private static final String REPORT_BASE_URL =
            "https://x.com/i/safety/report_story?source=dm&conversation_id=";
    private static final int REQ_PICK_GROUP_AVATAR = 4921;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final MessagesModel.Conversation conversation;
    private final String convId;

    private boolean destroyed;
    private boolean blocking;

    private final List<BackendTypes.ChatThemeItem> serverThemes =
            new ArrayList<BackendTypes.ChatThemeItem>();
    private boolean serverThemesLoaded;
    private boolean serverThemesLoading;
    private String selectedServerThemeId = "";

    private LinearLayout rootView;
    private LinearLayout contentContainer;
    private ImageView backIcon;
    private TextView headerTitle;

    ConversationInfoPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                         MessagesModel.Conversation conversation) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.conversation = conversation != null
                ? conversation : new MessagesModel.Conversation();
        this.convId = this.conversation.conversationId != null
                ? this.conversation.conversationId.trim() : "";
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
        contentContainer.setPadding(dp(16), dp(8), dp(16), dp(32));
        scroll.addView(contentContainer, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        renderBody();
        return rootView;
    }

    @Override
    public void onShow() {
        if (!destroyed && rootView != null) {
            renderBody();
        }
    }

    @Override
    public void onHide() {
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) host.onConversationInfoBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null || destroyed) return;
        theme = newTheme;
        if (rootView == null) return;
        paintRootBackground();
        if (backIcon != null) {
            HarpyIcons.setColor(backIcon, theme.accent);
            backIcon.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        }
        if (headerTitle != null) {
            headerTitle.setTextColor(theme.text);
        }
        renderBody();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        if (requestCode != REQ_PICK_GROUP_AVATAR
                || resultCode != Activity.RESULT_OK
                || data == null || data.getData() == null || destroyed) {
            return;
        }
        final Uri uri = data.getData();
        try {
            int flags = data.getFlags() & android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
            if (flags != 0) {
                activity.getContentResolver().takePersistableUriPermission(uri, flags);
            }
        } catch (Throwable ignored) {
        }
        HarpyToast.show(activity, theme,
                HarpyI18n.t("dm.group_avatar_updating", "updating group photo..."), false);
        HarpyBackend.get().dm().updateGroupAvatar(activity, convId, uri, false,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.group_avatar_updated",
                                                "group photo updated"), false);
                                HarpyBackend.get().dm().refresh(activity);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.group_avatar_failed",
                                                "failed to update group photo"), true);
                            }
                        });
                    }
                });
    }

    @Override
    public void onDestroy() {
        destroyed = true;
    }

    private View buildHeader() {
        HarpyPageHeader.Parts parts = HarpyPageHeader.build(
                activity, theme,
                HarpyI18n.t("dm.conversation_info", "conversation info"),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.onConversationInfoBack();
                    }
                });
        backIcon = parts.backView;
        headerTitle = parts.titleView;
        return parts.root;
    }

    private void renderBody() {
        if (contentContainer == null || destroyed) return;
        contentContainer.removeAllViews();

        contentContainer.addView(buildProfileHeaderCard(), cardParams(0));
        contentContainer.addView(buildQuickActionsRow(), cardParams(dp(12)));
        contentContainer.addView(buildAppearanceCard(), cardParams(dp(14)));
        contentContainer.addView(buildPinnedMessagesCard(), cardParams(dp(14)));

        if (conversation.isGroup) {
            contentContainer.addView(buildGroupManagementCard(), cardParams(dp(14)));
        }

        contentContainer.addView(buildSecurityCard(), cardParams(dp(14)));
    }

    private View buildProfileHeaderCard() {
        LinearLayout card = createCard();
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        int avatarSize = dp(56);
        FrameLayout avatarSlot = new FrameLayout(activity);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x2E));
        avatarSlot.setBackground(avatarBg);

        String avatarUrl = safe(conversation.avatarUrl);
        if (!avatarUrl.isEmpty()) {
            ImageView avatar = new ImageView(activity);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            avatar.setClipToOutline(true);
            avatarSlot.addView(avatar, new FrameLayout.LayoutParams(avatarSize, avatarSize));
            ImageLoader.load(avatarUrl, avatar);
        } else {
            TextView initial = new TextView(activity);
            initial.setText(resolveInitial(conversation.title, conversation.handle,
                    conversation.isGroup ? "G" : "M"));
            initial.setTextSize(22);
            initial.setTypeface(Fonts.comfortaa(activity, true));
            initial.setTextColor(theme.accent);
            initial.setGravity(Gravity.CENTER);
            avatarSlot.addView(initial, new FrameLayout.LayoutParams(avatarSize, avatarSize));
        }
        card.addView(avatarSlot, new LinearLayout.LayoutParams(avatarSize, avatarSize));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        String titleStr = safe(conversation.title);
        String handleStr = safe(conversation.handle);
        if (titleStr.isEmpty()) {
            titleStr = !handleStr.isEmpty() ? "@" + handleStr
                    : HarpyI18n.t("dm.conversation", "conversation");
        }

        TextView titleTv = new TextView(activity);
        titleTv.setText(titleStr);
        titleTv.setTextSize(17 + theme.fontDelta);
        titleTv.setTypeface(Fonts.comfortaa(activity, true));
        titleTv.setTextColor(theme.text);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(titleTv);

        if (conversation.isGroup) {
            LinearLayout badge = new LinearLayout(activity);
            badge.setOrientation(LinearLayout.HORIZONTAL);
            badge.setGravity(Gravity.CENTER_VERTICAL);
            badge.setPadding(dp(8), dp(3), dp(8), dp(3));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x22));
            badgeBg.setCornerRadius(dp(999));
            badge.setBackground(badgeBg);

            ImageView groupIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON_2,
                    dp(13), theme.secondary);
            HarpyA11y.decorative(groupIcon);
            badge.addView(groupIcon, new LinearLayout.LayoutParams(dp(13), dp(13)));

            TextView badgeTv = new TextView(activity);
            badgeTv.setText(HarpyI18n.t("dm.group_chat", "group chat"));
            badgeTv.setTextSize(11.5f);
            badgeTv.setTypeface(Fonts.comfortaa(activity, true));
            badgeTv.setTextColor(theme.secondary);
            LinearLayout.LayoutParams btlp = new LinearLayout.LayoutParams(-2, -2);
            btlp.leftMargin = dp(5);
            badge.addView(badgeTv, btlp);

            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
            blp.topMargin = dp(5);
            texts.addView(badge, blp);
        } else if (!handleStr.isEmpty()) {
            TextView handleTv = new TextView(activity);
            handleTv.setText("@" + handleStr);
            handleTv.setTextSize(13.5f + theme.fontDelta);
            handleTv.setTypeface(Fonts.openSans(activity, false));
            handleTv.setTextColor(theme.subtext);
            handleTv.setSingleLine(true);
            handleTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
            hlp.topMargin = dp(2);
            texts.addView(handleTv, hlp);
        }

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(14);
        card.addView(texts, tlp);

        if (!conversation.isGroup) {
            card.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, theme.card,
                    HarpyTheme.withAlpha(theme.divider, 0x26),
                    Math.max(1, dp(1)), 14,
                    HarpyTheme.withAlpha(theme.secondary, 0x1E)));
            card.setClickable(true);
            card.setFocusable(true);
            HarpyA11y.button(card, titleStr);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (host != null) host.openAuthor(conversation.toSeedTweet());
                }
            });
        }
        return card;
    }

    private View buildQuickActionsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        boolean pinned = DmLocalPrefs.isConversationPinned(activity, convId);
        boolean muted = DmLocalPrefs.isConversationMuted(activity, convId);

        addQuickActionPill(row, 0, HarpyIcons.Icon.SEARCH,
                HarpyI18n.t("dm.action_search", "search"), false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.onSearchMessagesRequested();
                    }
                });

        addQuickActionPill(row, 1, HarpyIcons.Icon.PIN,
                pinned ? HarpyI18n.t("dm.unpin", "unpin") : HarpyI18n.t("dm.pin", "pin"),
                pinned,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean next = DmLocalPrefs.toggleConversationPinned(activity, convId);
                        HarpyBackend.get().dm().setConversationPinned(convId, next, null);
                        HarpyToast.show(activity, theme,
                                next ? HarpyI18n.t("dm.conv_pinned", "conversation pinned")
                                        : HarpyI18n.t("dm.conv_unpinned", "conversation unpinned"),
                                false);
                        renderBody();
                    }
                });

        addQuickActionPill(row, 2,
                muted ? HarpyIcons.Icon.VOLUME_OFF : HarpyIcons.Icon.VOLUME_ON,
                muted ? HarpyI18n.t("dm.unmute", "unmute") : HarpyI18n.t("dm.mute", "mute"),
                muted,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean next = DmLocalPrefs.toggleConversationMuted(activity, convId);
                        HarpyBackend.get().dm().setConversationMuted(convId, next, null);
                        HarpyToast.show(activity, theme,
                                next ? HarpyI18n.t("dm.conv_muted", "notifications muted")
                                        : HarpyI18n.t("dm.conv_unmuted", "notifications unmuted"),
                                false);
                        renderBody();
                    }
                });

        if (!conversation.isGroup) {
            addQuickActionPill(row, 3, HarpyIcons.Icon.SHIELD,
                    HarpyI18n.t("dm.action_safety", "safety"), false,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (host != null) host.openSafetyNumber(conversation);
                        }
                    });
        }

        return row;
    }

    private void addQuickActionPill(LinearLayout parent, int index, HarpyIcons.Icon iconKind,
                                    String label, boolean active, View.OnClickListener listener) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.VERTICAL);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(6), dp(12), dp(6), dp(12));

        int fg = active ? theme.primary : theme.text;
        int bg = active ? HarpyTheme.withAlpha(theme.primary, 0x22) : theme.card;
        int stroke = active ? HarpyTheme.withAlpha(theme.primary, 0x77)
                : HarpyTheme.withAlpha(theme.divider, 0x26);
        pill.setBackground(HarpyButtons.rippleSurface(
                activity, theme, bg, stroke, Math.max(1, dp(1)), 12,
                HarpyTheme.withAlpha(active ? theme.primary : theme.secondary, 0x22)));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setOnClickListener(listener);
        HarpyA11y.button(pill, label);

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), fg);
        HarpyA11y.decorative(icon);
        pill.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(11.5f);
        tv.setTypeface(Fonts.comfortaa(activity, active));
        tv.setTextColor(fg);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = dp(6);
        pill.addView(tv, tlp);

        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (index > 0) plp.leftMargin = dp(8);
        parent.addView(pill, plp);
    }

    private View buildAppearanceCard() {
        LinearLayout card = createCard();
        card.addView(sectionHeader(HarpyI18n.t("dm.chat_settings", "chat settings")));

        final String peerUid = safe(conversation.peerUserId);
        if (!conversation.isGroup && !peerUid.isEmpty()) {
            card.addView(buildActionRow(HarpyIcons.Icon.EDIT,
                    HarpyI18n.t("dm.edit_nickname", "edit nickname"),
                    null,
                    theme.text,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            promptEditNickname(peerUid);
                        }
                    }), topMargin(dp(4)));
            addDivider(card, dp(6));
        }

        // Accent color swatch header.
        LinearLayout themeHeader = new LinearLayout(activity);
        themeHeader.setOrientation(LinearLayout.HORIZONTAL);
        themeHeader.setGravity(Gravity.CENTER_VERTICAL);
        ImageView paletteIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PALETTE,
                dp(18), theme.accent);
        HarpyA11y.decorative(paletteIcon);
        themeHeader.addView(paletteIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));

        TextView themeLabel = new TextView(activity);
        themeLabel.setText(HarpyI18n.t("dm.chat_theme", "chat accent color"));
        themeLabel.setTextSize(14 + theme.fontDelta);
        themeLabel.setTypeface(Fonts.comfortaa(activity, false));
        themeLabel.setTextColor(theme.text);
        LinearLayout.LayoutParams tllp = new LinearLayout.LayoutParams(0, -2, 1f);
        tllp.leftMargin = dp(10);
        themeHeader.addView(themeLabel, tllp);
        card.addView(themeHeader, topMargin(dp(10)));

        // 6 swatches.
        int selectedThemeIdx = DmLocalPrefs.getChatThemeIndex(activity, convId);
        LinearLayout swatches = new LinearLayout(activity);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        swatches.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < DmLocalPrefs.THEME_COLORS.length; i++) {
            final int idx = i;
            int raw = DmLocalPrefs.THEME_COLORS[i];
            int color = raw != 0 ? raw : theme.primary;
            boolean selected = i == selectedThemeIdx;

            FrameLayout slot = new FrameLayout(activity);
            int slotSize = dp(38);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(color);
            if (selected) {
                circle.setStroke(dp(2.5f), theme.text);
            } else {
                circle.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
            }
            slot.setBackground(circle);
            if (selected) {
                int checkColor = HarpyTheme.luminanceOf(color) > 0.45 ? 0xFF000000 : 0xFFFFFFFF;
                ImageView check = HarpyIcons.create(activity, HarpyIcons.Icon.CHECK,
                        dp(18), checkColor);
                HarpyA11y.decorative(check);
                slot.addView(check, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
            }
            slot.setClickable(true);
            slot.setFocusable(true);
            HarpyA11y.button(slot, HarpyI18n.t("dm.chat_theme", "chat accent color") + " " + (i + 1));
            slot.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DmLocalPrefs.setChatThemeIndex(activity, convId, idx);
                    HarpyBackend.get().dm().setChatTheme(convId, String.valueOf(idx), null);
                    renderBody();
                }
            });

            FrameLayout wrap = new FrameLayout(activity);
            wrap.addView(slot, new FrameLayout.LayoutParams(slotSize, slotSize, Gravity.CENTER));
            swatches.addView(wrap, new LinearLayout.LayoutParams(0, dp(42), 1f));
        }
        card.addView(swatches, topMargin(dp(10)));

        loadServerThemesIfNeeded();
        if (!serverThemes.isEmpty()) {
            card.addView(buildServerThemesRow(), topMargin(dp(10)));
        }

        addDivider(card, dp(14));

        // Vanishing messages selector.
        int currentVanish = DmLocalPrefs.getVanishSeconds(activity, convId);
        LinearLayout vanishHeader = new LinearLayout(activity);
        vanishHeader.setOrientation(LinearLayout.HORIZONTAL);
        vanishHeader.setGravity(Gravity.CENTER_VERTICAL);
        ImageView clockIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CLOCK,
                dp(18), theme.accent);
        HarpyA11y.decorative(clockIcon);
        vanishHeader.addView(clockIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));

        TextView vanishTitle = new TextView(activity);
        vanishTitle.setText(HarpyI18n.t("dm.vanish_title", "vanishing messages"));
        vanishTitle.setTextSize(14 + theme.fontDelta);
        vanishTitle.setTypeface(Fonts.comfortaa(activity, false));
        vanishTitle.setTextColor(theme.text);
        LinearLayout.LayoutParams vtlp = new LinearLayout.LayoutParams(0, -2, 1f);
        vtlp.leftMargin = dp(10);
        vanishHeader.addView(vanishTitle, vtlp);

        TextView vanishValue = new TextView(activity);
        vanishValue.setText(DmLocalPrefs.formatVanishLabel(currentVanish));
        vanishValue.setTextSize(12.5f);
        vanishValue.setTypeface(Fonts.comfortaa(activity, true));
        vanishValue.setTextColor(currentVanish > 0 ? theme.primary : theme.subtext);
        vanishHeader.addView(vanishValue, new LinearLayout.LayoutParams(-2, -2));
        card.addView(vanishHeader, topMargin(dp(12)));

        TextView vanishNote = new TextView(activity);
        vanishNote.setText(HarpyI18n.t("dm.vanish_local_note",
                "syncs disappearing message timer with XChat server."));
        vanishNote.setTextSize(12 + theme.fontDelta);
        vanishNote.setTypeface(Fonts.openSans(activity, false));
        vanishNote.setTextColor(theme.subtext);
        vanishNote.setLineSpacing(0f, 1.18f);
        card.addView(vanishNote, topMargin(dp(4)));

        LinearLayout vanishChips = new LinearLayout(activity);
        vanishChips.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < DmLocalPrefs.VANISH_OPTIONS_SEC.length; i++) {
            final int seconds = DmLocalPrefs.VANISH_OPTIONS_SEC[i];
            boolean selected = seconds == currentVanish;
            TextView chip = new TextView(activity);
            String label = DmLocalPrefs.formatVanishLabel(seconds);
            chip.setText(label);
            chip.setTextSize(12);
            chip.setTypeface(Fonts.comfortaa(activity, selected));
            chip.setTextColor(selected ? theme.onPrimary : theme.text);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(dp(4), dp(8), dp(4), dp(8));
            chip.setBackground(HarpyButtons.rippleSurface(
                    activity, theme,
                    selected ? theme.primary : Color.TRANSPARENT,
                    selected ? 0 : HarpyTheme.withAlpha(theme.divider, 0x44),
                    selected ? 0 : Math.max(1, dp(1)),
                    999,
                    HarpyTheme.withAlpha(selected ? theme.onPrimary : theme.secondary, 0x24)));
            chip.setClickable(true);
            chip.setFocusable(true);
            HarpyA11y.tab(chip, label, selected);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DmLocalPrefs.setVanishSeconds(activity, convId, seconds);
                    HarpyBackend.get().dm().setDisappearingTimer(convId, seconds, null);
                    renderBody();
                }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
            if (i > 0) clp.leftMargin = dp(6);
            vanishChips.addView(chip, clp);
        }
        card.addView(vanishChips, topMargin(dp(10)));
        return card;
    }

    private void promptEditNickname(final String peerUid) {
        HarpyBackend.get().dm().getUserNickname(peerUid, new BackendTypes.Callback<String>() {
            @Override
            public void onSuccess(final String current) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        showEditNicknameDialog(peerUid, current != null ? current : "");
                    }
                });
            }

            @Override
            public void onError(BackendTypes.Error err) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        showEditNicknameDialog(peerUid, "");
                    }
                });
            }
        });
    }

    private void showEditNicknameDialog(final String peerUid, final String origNick) {
        final EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setHint(HarpyI18n.t("dm.nickname_hint", "nickname (blank to clear)"));
        input.setHintTextColor(theme.subtext);
        input.setTextColor(theme.text);
        input.setTextSize(15);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
        input.setText(origNick);
        input.setSelection(origNick.length());

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.edit_nickname", "edit nickname"))
                .view(input)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                final String nextNick = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                HarpyBackend.get().dm().setUserNickname(
                                        peerUid, nextNick, origNick,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(final Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        boolean saved = Boolean.TRUE.equals(ok);
                                                        HarpyToast.show(activity, theme,
                                                                saved
                                                                        ? HarpyI18n.t("dm.nickname_saved",
                                                                                "nickname updated")
                                                                        : HarpyI18n.t("dm.nickname_failed",
                                                                                "failed to update nickname"),
                                                                !saved);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.nickname_failed",
                                                                        "failed to update nickname"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void loadServerThemesIfNeeded() {
        if (serverThemesLoaded || serverThemesLoading || destroyed) return;
        serverThemesLoading = true;
        HarpyBackend.get().dm().fetchChatThemes(
                new BackendTypes.Callback<List<BackendTypes.ChatThemeItem>>() {
                    @Override
                    public void onSuccess(final List<BackendTypes.ChatThemeItem> result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                serverThemesLoading = false;
                                serverThemesLoaded = true;
                                if (destroyed) return;
                                serverThemes.clear();
                                if (result != null) {
                                    for (int i = 0; i < result.size(); i++) {
                                        BackendTypes.ChatThemeItem item = result.get(i);
                                        if (item != null && item.id != null
                                                && !item.id.isEmpty() && item.selectable) {
                                            serverThemes.add(item);
                                        }
                                    }
                                }
                                if (!serverThemes.isEmpty()) {
                                    renderBody();
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                serverThemesLoading = false;
                                serverThemesLoaded = true;
                            }
                        });
                    }
                });
    }

    private View buildServerThemesRow() {
        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        for (int i = 0; i < serverThemes.size(); i++) {
            final BackendTypes.ChatThemeItem item = serverThemes.get(i);
            final String themeId = item.id;
            final String label = (item.name != null && !item.name.isEmpty())
                    ? item.name : item.id;
            final boolean selected = themeId.equals(selectedServerThemeId);

            int dotColor = parseHexColor(item.tintColor,
                    parseHexColor(item.sentBubbleColor, theme.primary));

            LinearLayout chip = new LinearLayout(activity);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(dp(10), dp(6), dp(12), dp(6));
            chip.setBackground(HarpyButtons.rippleSurface(
                    activity, theme,
                    selected ? HarpyTheme.withAlpha(dotColor, 0x28) : Color.TRANSPARENT,
                    selected ? dotColor : HarpyTheme.withAlpha(theme.divider, 0x44),
                    Math.max(1, dp(selected ? 1.5f : 1)),
                    999,
                    HarpyTheme.withAlpha(dotColor, 0x24)));
            chip.setClickable(true);
            chip.setFocusable(true);
            HarpyA11y.tab(chip, label, selected);

            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(dotColor);
            dot.setBackground(dotBg);
            chip.addView(dot, new LinearLayout.LayoutParams(dp(12), dp(12)));

            TextView tv = new TextView(activity);
            tv.setText(label);
            tv.setTextSize(12);
            tv.setTypeface(Fonts.comfortaa(activity, selected));
            tv.setTextColor(selected ? theme.text : theme.subtext);
            tv.setSingleLine(true);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
            tlp.leftMargin = dp(6);
            chip.addView(tv, tlp);

            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HarpyBackend.get().dm().setChatTheme(convId, themeId,
                            new BackendTypes.Callback<Boolean>() {
                                @Override
                                public void onSuccess(Boolean ok) {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (destroyed) return;
                                            selectedServerThemeId = themeId;
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.tf("dm.theme_applied",
                                                            "theme set to %s", label),
                                                    false);
                                            renderBody();
                                        }
                                    });
                                }

                                @Override
                                public void onError(BackendTypes.Error err) {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (destroyed) return;
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.t("common.failed",
                                                            "action failed"),
                                                    true);
                                        }
                                    });
                                }
                            });
                }
            });

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) clp.leftMargin = dp(8);
            row.addView(chip, clp);
        }

        hsv.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
        return hsv;
    }

    private static int parseHexColor(String hex, int fallback) {
        if (hex == null) return fallback;
        String trimmed = hex.trim();
        if (trimmed.isEmpty()) return fallback;
        if (!trimmed.startsWith("#")) {
            trimmed = "#" + trimmed;
        }
        try {
            return Color.parseColor(trimmed);
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    private View buildPinnedMessagesCard() {
        LinearLayout card = createCard();
        List<MessagesModel.Message> pinned = resolvePinnedMessages();

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = sectionHeader(HarpyI18n.t("dm.pinned_messages", "pinned messages"));
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        if (!pinned.isEmpty()) {
            TextView count = new TextView(activity);
            count.setText(String.valueOf(pinned.size()));
            count.setTextSize(12);
            count.setTypeface(Fonts.comfortaa(activity, true));
            count.setTextColor(theme.primary);
            header.addView(count, new LinearLayout.LayoutParams(-2, -2));
        }
        card.addView(header);

        if (pinned.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("dm.no_pinned_messages", "no pinned messages"));
            empty.setTextSize(13 + theme.fontDelta);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            card.addView(empty, topMargin(dp(8)));
            return card;
        }

        for (int i = 0; i < pinned.size(); i++) {
            final MessagesModel.Message msg = pinned.get(i);
            if (i > 0) {
                addDivider(card, dp(8));
            }

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8), dp(8), dp(4), dp(8));
            row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (host != null && msg.id != null && !msg.id.isEmpty()) {
                        host.onJumpToMessage(msg.id);
                    }
                }
            });

            ImageView pinIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PIN,
                    dp(16), theme.accent);
            HarpyA11y.decorative(pinIcon);
            row.addView(pinIcon, new LinearLayout.LayoutParams(dp(16), dp(16)));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);

            String sender = msg.outgoing
                    ? HarpyI18n.t("dm.you", "you")
                    : (!safe(msg.senderName).isEmpty() ? msg.senderName
                    : (!safe(msg.senderHandle).isEmpty() ? "@" + msg.senderHandle
                    : HarpyI18n.t("dm.member", "member")));
            TextView senderTv = new TextView(activity);
            senderTv.setText(sender);
            senderTv.setTextSize(12);
            senderTv.setTypeface(Fonts.comfortaa(activity, true));
            senderTv.setTextColor(theme.accent);
            senderTv.setSingleLine(true);
            senderTv.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(senderTv);

            String preview = resolveMessagePreview(msg);
            TextView previewTv = new TextView(activity);
            previewTv.setText(preview);
            previewTv.setTextSize(13.5f + theme.fontDelta);
            previewTv.setTypeface(Fonts.openSans(activity, false));
            previewTv.setTextColor(theme.text);
            previewTv.setMaxLines(2);
            previewTv.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(previewTv, topMargin(dp(2)));

            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
            tlp.leftMargin = dp(10);
            tlp.rightMargin = dp(6);
            row.addView(texts, tlp);

            ImageView unpinBtn = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE,
                    dp(16), theme.subtext);
            unpinBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            unpinBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 16));
            HarpyA11y.button(unpinBtn, HarpyI18n.t("dm.unpin_message", "unpin message"));
            unpinBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DmLocalPrefs.toggleMessagePinned(activity, convId, msg.id);
                    renderBody();
                }
            });
            row.addView(unpinBtn, new LinearLayout.LayoutParams(dp(32), dp(32)));

            card.addView(row, topMargin(dp(6)));
        }
        return card;
    }

    private View buildGroupManagementCard() {
        LinearLayout card = createCard();
        List<Participant> participants = extractParticipants();

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(sectionHeader(HarpyI18n.t("dm.group_management", "group management")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        if (!participants.isEmpty()) {
            TextView count = new TextView(activity);
            count.setText(String.valueOf(participants.size()));
            count.setTextSize(12);
            count.setTypeface(Fonts.comfortaa(activity, true));
            count.setTextColor(theme.subtext);
            header.addView(count, new LinearLayout.LayoutParams(-2, -2));
        }
        card.addView(header);

        if (participants.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("dm.no_participants",
                    "participants will appear once messages load."));
            empty.setTextSize(13 + theme.fontDelta);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            card.addView(empty, topMargin(dp(8)));
        } else {
            for (int i = 0; i < participants.size(); i++) {
                Participant p = participants.get(i);
                LinearLayout pRow = new LinearLayout(activity);
                pRow.setOrientation(LinearLayout.HORIZONTAL);
                pRow.setGravity(Gravity.CENTER_VERTICAL);
                pRow.setPadding(0, dp(6), 0, dp(6));

                FrameLayout badge = new FrameLayout(activity);
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x24));
                badge.setBackground(bg);
                TextView init = new TextView(activity);
                init.setText(resolveInitial(p.name, p.handle, "U"));
                init.setTextSize(13);
                init.setTypeface(Fonts.comfortaa(activity, true));
                init.setTextColor(theme.secondary);
                init.setGravity(Gravity.CENTER);
                badge.addView(init, new FrameLayout.LayoutParams(dp(32), dp(32)));
                pRow.addView(badge, new LinearLayout.LayoutParams(dp(32), dp(32)));

                LinearLayout pTexts = new LinearLayout(activity);
                pTexts.setOrientation(LinearLayout.VERTICAL);
                TextView nameTv = new TextView(activity);
                nameTv.setText(!p.name.isEmpty() ? p.name : "@" + p.handle);
                nameTv.setTextSize(14 + theme.fontDelta);
                nameTv.setTypeface(Fonts.openSans(activity, true));
                nameTv.setTextColor(theme.text);
                nameTv.setSingleLine(true);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                pTexts.addView(nameTv);

                if (!p.handle.isEmpty() && !p.name.isEmpty()) {
                    TextView handleTv = new TextView(activity);
                    handleTv.setText("@" + p.handle);
                    handleTv.setTextSize(12);
                    handleTv.setTypeface(Fonts.openSans(activity, false));
                    handleTv.setTextColor(theme.subtext);
                    handleTv.setSingleLine(true);
                    handleTv.setEllipsize(TextUtils.TruncateAt.END);
                    pTexts.addView(handleTv);
                }
                LinearLayout.LayoutParams ptlp = new LinearLayout.LayoutParams(0, -2, 1f);
                ptlp.leftMargin = dp(10);
                pRow.addView(pTexts, ptlp);
                if (p.userId > 0L && !p.isSelf) {
                    final Participant target = p;
                    ImageView adminBtn = HarpyIcons.create(activity, HarpyIcons.Icon.SHIELD,
                            dp(16), theme.subtext);
                    adminBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
                    adminBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 16));
                    HarpyA11y.button(adminBtn,
                            HarpyI18n.t("dm.admin_role_action", "admin role"));
                    adminBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showMemberAdminDialog(target);
                        }
                    });
                    pRow.addView(adminBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));

                    ImageView removeBtn = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE,
                            dp(18), theme.subtext);
                    removeBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
                    removeBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 16));
                    HarpyA11y.button(removeBtn,
                            HarpyI18n.t("dm.remove_member", "remove from group"));
                    removeBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            confirmRemoveMember(target);
                        }
                    });
                    pRow.addView(removeBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));
                }
                card.addView(pRow, topMargin(i == 0 ? dp(8) : dp(2)));
            }
        }

        addDivider(card, dp(10));

        card.addView(buildActionRow(HarpyIcons.Icon.EDIT,
                HarpyI18n.t("dm.edit_group_info", "edit group info"),
                null,
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showEditGroupInfoDialog();
                    }
                }), topMargin(dp(4)));

        card.addView(buildActionRow(HarpyIcons.Icon.PHOTO,
                HarpyI18n.t("dm.group_avatar_title", "group photo"),
                HarpyI18n.t("dm.group_avatar_desc", "change or remove group photo"),
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showGroupAvatarDialog();
                    }
                }));

        card.addView(buildActionRow(HarpyIcons.Icon.LOCK,
                HarpyI18n.t("dm.admin_settings", "admin permissions"),
                HarpyI18n.t("dm.admin_settings_desc", "control member permissions"),
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showGroupAdminSettingsDialog();
                    }
                }));

        card.addView(buildActionRow(HarpyIcons.Icon.PLUS,
                HarpyI18n.t("dm.add_participants", "add participants"),
                null,
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showAddParticipantsDialog();
                    }
                }));

        card.addView(buildActionRow(HarpyIcons.Icon.LINK,
                HarpyI18n.t("dm.group_invite_link", "group invite link"),
                HarpyI18n.t("dm.create_or_disable_invite", "create or disable invite link"),
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        new HarpyDialog.Builder(activity, theme)
                                .title(HarpyI18n.t("dm.group_invite_link", "group invite link"))
                                .negativeButton(HarpyI18n.t("dm.disable_invite", "disable"),
                                        new View.OnClickListener() {
                                            @Override
                                            public void onClick(View dv) {
                                                HarpyBackend.get().dm().disableGroupInvite(convId,
                                                        new BackendTypes.Callback<Boolean>() {
                                                            @Override
                                                            public void onSuccess(Boolean ok) {
                                                                HarpyToast.show(activity, theme,
                                                                        HarpyI18n.t("dm.invite_disabled",
                                                                                "invite link disabled"),
                                                                        false);
                                                            }

                                                            @Override
                                                            public void onError(BackendTypes.Error err) {
                                                                HarpyToast.show(activity, theme,
                                                                        HarpyI18n.t("common.failed",
                                                                                "action failed"),
                                                                        false);
                                                            }
                                                        });
                                            }
                                        })
                                .positiveButton(HarpyI18n.t("dm.create_invite", "create link"), false,
                                        new View.OnClickListener() {
                                            @Override
                                            public void onClick(View cv) {
                                                HarpyBackend.get().dm().createInviteLink(
                                                        new BackendTypes.Callback<String>() {
                                                            @Override
                                                            public void onSuccess(String url) {
                                                                android.content.ClipboardManager cm =
                                                                        (android.content.ClipboardManager)
                                                                                activity.getSystemService(
                                                                                        android.content.Context.CLIPBOARD_SERVICE);
                                                                if (cm != null) {
                                                                    cm.setPrimaryClip(
                                                                            android.content.ClipData
                                                                                    .newPlainText("invite", url));
                                                                }
                                                                HarpyToast.show(activity, theme,
                                                                        HarpyI18n.t("dm.invite_copied",
                                                                                "invite link copied"),
                                                                        false);
                                                            }

                                                            @Override
                                                            public void onError(BackendTypes.Error err) {
                                                                if (destroyed) return;
                                                                HarpyToast.show(activity, theme,
                                                                        ErrorRetryView.formatError(
                                                                                "ConversationInfo", err),
                                                                        true);
                                                            }
                                                        });
                                            }
                                        })
                                .show();
                    }
                }));

        card.addView(buildActionRow(HarpyIcons.Icon.LOGOUT,
                HarpyI18n.t("dm.leave_group", "leave group"),
                null,
                theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        confirmLeaveGroup();
                    }
                }));

        return card;
    }

    private View buildSecurityCard() {
        LinearLayout card = createCard();
        card.addView(sectionHeader(
                HarpyI18n.t("dm.security_moderation", "security & moderation")));

        if (!conversation.isGroup && !safe(conversation.peerUserId).isEmpty()) {
            View blockRow = buildActionRow(HarpyIcons.Icon.EYE_SLASH,
                    blocking
                            ? HarpyI18n.t("common.loading", "loading...")
                            : HarpyI18n.t("dm.block_user", "block user"),
                    null,
                    theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (!blocking) confirmBlockUser();
                        }
                    });
            HarpyButtons.setEnabled(blockRow, !blocking);
            card.addView(blockRow, topMargin(dp(6)));
        }

        card.addView(buildActionRow(HarpyIcons.Icon.INFO,
                HarpyI18n.t("dm.report_conversation", "report conversation"),
                null,
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        NavIntents.openLink(activity, REPORT_BASE_URL + Uri.encode(convId));
                    }
                }), topMargin(conversation.isGroup || safe(conversation.peerUserId).isEmpty()
                ? dp(6) : 0));

        if (!convId.isEmpty()) {
            final boolean isArchived = conversation.archived;
            card.addView(buildActionRow(HarpyIcons.Icon.FOLDER,
                    isArchived
                            ? HarpyI18n.t("dm.unarchive_conversation", "unarchive conversation")
                            : HarpyI18n.t("dm.archive_conversation", "archive conversation"),
                    null,
                    theme.text,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            toggleConversationArchived(isArchived);
                        }
                    }), topMargin(dp(6)));
        }

        card.addView(buildActionRow(HarpyIcons.Icon.DELETE,
                HarpyI18n.t("dm.delete_conversation", "delete conversation"),
                null,
                theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        confirmDeleteConversation();
                    }
                }), topMargin(dp(6)));

        return card;
    }

    private View buildActionRow(HarpyIcons.Icon iconKind, String label, String subtitle,
                                int fgColor, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(12), dp(8), dp(12));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);
        HarpyA11y.button(row, label);

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), fgColor);
        HarpyA11y.decorative(icon);
        row.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(14.5f + theme.fontDelta);
        tv.setTypeface(Fonts.comfortaa(activity, false));
        tv.setTextColor(fgColor);
        texts.addView(tv);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(12);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            texts.addView(sub, topMargin(dp(2)));
        }

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(12);
        row.addView(texts, tlp);
        return row;
    }

    private void showGroupAvatarDialog() {
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.group_avatar_title", "group photo"))
                .negativeButton(HarpyI18n.t("dm.group_avatar_remove", "remove photo"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                HarpyBackend.get().dm().updateGroupAvatar(
                                        activity, convId, null, true,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.group_avatar_removed",
                                                                        "group photo removed"),
                                                                false);
                                                        HarpyBackend.get().dm().refresh(activity);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.group_avatar_failed",
                                                                        "failed to update group photo"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .positiveButton(HarpyI18n.t("dm.group_avatar_pick", "choose photo"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    android.content.Intent intent = new android.content.Intent(
                                            android.content.Intent.ACTION_OPEN_DOCUMENT);
                                    intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                                    intent.setType("image/*");
                                    intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    activity.startActivityForResult(intent, REQ_PICK_GROUP_AVATAR);
                                } catch (Throwable t) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("dm.group_avatar_failed",
                                                    "failed to update group photo"), true);
                                }
                            }
                        })
                .show();
    }

    private void showGroupAdminSettingsDialog() {
        final int mask = DmLocalPrefs.getAdminPermMask(activity, convId);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        String[] labels = new String[]{
                HarpyI18n.t("dm.admin_perm_add_members", "only admins can add members"),
                HarpyI18n.t("dm.admin_perm_edit_info", "only admins can edit group info"),
                HarpyI18n.t("dm.admin_perm_send_messages", "only admins can send messages"),
                HarpyI18n.t("dm.admin_perm_start_call", "only admins can start group calls"),
                HarpyI18n.t("dm.admin_perm_disappearing", "only admins can change disappearing timer"),
                HarpyI18n.t("dm.admin_perm_block_screenshots", "block screenshots")
        };
        final android.widget.CheckBox[] boxes = new android.widget.CheckBox[labels.length];
        for (int i = 0; i < labels.length; i++) {
            android.widget.CheckBox cb = new android.widget.CheckBox(activity);
            cb.setText(labels[i]);
            cb.setTextColor(theme.text);
            cb.setTextSize(14);
            cb.setTypeface(Fonts.openSans(activity, false));
            cb.setChecked((mask & (1 << i)) != 0);
            cb.setPadding(dp(4), dp(6), dp(4), dp(6));
            boxes[i] = cb;
            box.addView(cb, new LinearLayout.LayoutParams(-1, -2));
        }
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.admin_settings", "admin permissions"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                final boolean addMembers = boxes[0].isChecked();
                                final boolean editInfo = boxes[1].isChecked();
                                final boolean sendMsgs = boxes[2].isChecked();
                                final boolean startCall = boxes[3].isChecked();
                                final boolean disappearing = boxes[4].isChecked();
                                final boolean blockShots = boxes[5].isChecked();
                                final int newMask = (addMembers ? 1 : 0)
                                        | (editInfo ? 2 : 0)
                                        | (sendMsgs ? 4 : 0)
                                        | (startCall ? 8 : 0)
                                        | (disappearing ? 16 : 0)
                                        | (blockShots ? 32 : 0);
                                HarpyBackend.get().dm().updateGroupAdminSettings(
                                        convId, addMembers, editInfo, sendMsgs,
                                        startCall, disappearing, blockShots,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                DmLocalPrefs.setAdminPermMask(
                                                        activity, convId, newMask);
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.admin_settings_saved",
                                                                        "admin permissions saved"),
                                                                false);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.admin_settings_failed",
                                                                        "failed to save admin permissions"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void showMemberAdminDialog(final Participant target) {
        String display = !target.handle.isEmpty() ? "@" + target.handle
                : (!target.name.isEmpty() ? target.name : String.valueOf(target.userId));
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.admin_role_action", "admin role"))
                .message(display)
                .negativeButton(HarpyI18n.t("dm.admin_remove", "remove admin"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                applyMemberAdmin(target, false);
                            }
                        })
                .positiveButton(HarpyI18n.t("dm.admin_grant", "make admin"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                applyMemberAdmin(target, true);
                            }
                        })
                .show();
    }

    private void applyMemberAdmin(Participant target, final boolean grant) {
        HarpyBackend.get().dm().setGroupMemberAdmin(
                convId, String.valueOf(target.userId), grant,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyToast.show(activity, theme,
                                        grant
                                                ? HarpyI18n.t("dm.admin_granted", "promoted to admin")
                                                : HarpyI18n.t("dm.admin_removed", "admin removed"),
                                        false);
                                HarpyBackend.get().dm().refresh(activity);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.admin_role_failed",
                                                "failed to update admin role"), true);
                            }
                        });
                    }
                });
    }

    private void showEditGroupInfoDialog() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final String oldTitle = safe(conversation.title);

        final EditText titleInput = new EditText(activity);
        titleInput.setHint(HarpyI18n.t("dm.group_name_hint", "group name (optional)"));
        titleInput.setText(oldTitle);
        titleInput.setSelection(oldTitle.length());
        titleInput.setSingleLine(true);
        titleInput.setTextColor(theme.text);
        titleInput.setHintTextColor(theme.subtext);
        titleInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.addView(titleInput, new LinearLayout.LayoutParams(-1, -2));

        final EditText descInput = new EditText(activity);
        descInput.setHint(HarpyI18n.t("dm.group_desc_hint", "group description (optional)"));
        descInput.setTextColor(theme.text);
        descInput.setHintTextColor(theme.subtext);
        descInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.addView(descInput, topMargin(dp(8)));

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.edit_group_info", "edit group info"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                final String t = titleInput.getText() != null
                                        ? titleInput.getText().toString().trim() : "";
                                String d = descInput.getText() != null
                                        ? descInput.getText().toString().trim() : "";
                                final String nextTitle = t.equals(oldTitle) ? null : t;
                                final String nextDesc = d.isEmpty() ? null : d;
                                if (nextTitle == null && nextDesc == null) return;
                                HarpyBackend.get().dm().updateGroupInfo(
                                        convId, nextTitle, nextDesc,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        if (nextTitle != null
                                                                && !nextTitle.isEmpty()) {
                                                            conversation.title = nextTitle;
                                                        }
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.group_info_saved",
                                                                        "group info updated"),
                                                                false);
                                                        renderBody();
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.group_info_failed",
                                                                        "failed to update group info"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void showAddParticipantsDialog() {
        final Map<String, String> selected = new LinkedHashMap<String, String>();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        final TextView selectedLabel = new TextView(activity);
        selectedLabel.setTextSize(12);
        selectedLabel.setTypeface(Fonts.comfortaa(activity, true));
        selectedLabel.setTextColor(theme.accent);
        selectedLabel.setPadding(dp(4), dp(2), dp(4), dp(6));
        selectedLabel.setText(String.format(Locale.US,
                HarpyI18n.t("dm.selected_count", "%d selected"), 0));
        box.addView(selectedLabel);

        final EditText searchBox = new EditText(activity);
        searchBox.setHint(HarpyI18n.t("dm.select_people_hint", "search @handle to add"));
        searchBox.setTextSize(14);
        searchBox.setTypeface(Fonts.openSans(activity, false));
        searchBox.setSingleLine(true);
        box.addView(HarpyInputs.wrapClearable(activity, searchBox, theme, null),
                new LinearLayout.LayoutParams(-1, -2));

        final LinearLayout resultsList = new LinearLayout(activity);
        resultsList.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroller = new ScrollView(activity);
        scroller.addView(resultsList, new ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(220));
        sp.topMargin = dp(8);
        box.addView(scroller, sp);

        final HarpyDialog dialog = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.add_participants", "add participants"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.add_btn", "add"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (selected.isEmpty()) return;
                                List<String> ids = new ArrayList<String>(selected.keySet());
                                HarpyBackend.get().dm().addGroupMembers(convId, ids,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.members_added",
                                                                        "members added"), false);
                                                        HarpyBackend.get().dm().refresh(activity);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.members_add_failed",
                                                                        "failed to add members"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();

        final android.os.Handler searchHandler = new android.os.Handler(
                android.os.Looper.getMainLooper());
        final Runnable[] pending = new Runnable[1];
        final int[] gen = new int[1];
        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                gen[0]++;
                final int myGen = gen[0];
                if (pending[0] != null) searchHandler.removeCallbacks(pending[0]);
                final String q = s != null ? s.toString().trim() : "";
                if (q.length() < 2) {
                    resultsList.removeAllViews();
                    return;
                }
                pending[0] = new Runnable() {
                    @Override
                    public void run() {
                        if (myGen != gen[0]) return;
                        HarpyBackend.get().search().searchUsers(q, null,
                                new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                                    @Override
                                    public void onSuccess(
                                            final BackendTypes.PageResult<UserModel> res) {
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (destroyed || !dialog.isShowing()
                                                        || myGen != gen[0]) return;
                                                resultsList.removeAllViews();
                                                if (res == null || res.items == null) return;
                                                for (int i = 0; i < res.items.size() && i < 12; i++) {
                                                    final UserModel u = res.items.get(i);
                                                    if (u == null || u.id == null
                                                            || u.id.isEmpty()) continue;
                                                    final TextView row = new TextView(activity);
                                                    final boolean isSel = selected.containsKey(u.id);
                                                    final String label = (!u.name.isEmpty()
                                                            ? u.name : u.screenName)
                                                            + " (@" + u.screenName + ")";
                                                    row.setText((isSel ? "[x] " : "[ ] ") + label);
                                                    row.setTextSize(14);
                                                    row.setTypeface(Fonts.openSans(activity, isSel));
                                                    row.setTextColor(isSel
                                                            ? theme.accent : theme.text);
                                                    row.setPadding(dp(8), dp(10), dp(8), dp(10));
                                                    row.setBackground(HarpyButtons.transparentRipple(
                                                            activity, theme, 10));
                                                    row.setOnClickListener(new View.OnClickListener() {
                                                        @Override
                                                        public void onClick(View v) {
                                                            boolean nowSel;
                                                            if (selected.containsKey(u.id)) {
                                                                selected.remove(u.id);
                                                                nowSel = false;
                                                            } else {
                                                                selected.put(u.id, u.screenName);
                                                                nowSel = true;
                                                            }
                                                            row.setText((nowSel ? "[x] " : "[ ] ")
                                                                    + label);
                                                            row.setTextColor(nowSel
                                                                    ? theme.accent : theme.text);
                                                            row.setTypeface(Fonts.openSans(
                                                                    activity, nowSel));
                                                            selectedLabel.setText(String.format(
                                                                    Locale.US,
                                                                    HarpyI18n.t("dm.selected_count",
                                                                            "%d selected"),
                                                                    selected.size()));
                                                        }
                                                    });
                                                    resultsList.addView(row);
                                                }
                                            }
                                        });
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                    }
                                });
                    }
                };
                searchHandler.postDelayed(pending[0], 300L);
            }
        });
    }

    private void confirmRemoveMember(final Participant target) {
        String display = !target.handle.isEmpty() ? "@" + target.handle
                : (!target.name.isEmpty() ? target.name : String.valueOf(target.userId));
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.remove_member", "remove from group"))
                .message(String.format(Locale.US,
                        HarpyI18n.t("dm.remove_member_confirm",
                                "remove %s from this group?"), display))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.remove_member", "remove from group"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                List<String> ids = java.util.Collections.singletonList(
                                        String.valueOf(target.userId));
                                HarpyBackend.get().dm().removeGroupMembers(convId, ids,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.member_removed",
                                                                        "member removed"), false);
                                                        HarpyBackend.get().dm().refresh(activity);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.member_remove_failed",
                                                                        "failed to remove member"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void confirmLeaveGroup() {
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.leave_group", "leave group"))
                .message(HarpyI18n.t("dm.leave_group_confirm",
                        "leave this group? you will stop receiving new messages."))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.leave_group", "leave group"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                HarpyBackend.get().dm().leaveGroup(convId,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.left_group",
                                                                        "left group"), false);
                                                        if (host != null) {
                                                            host.onConversationBlocked();
                                                        }
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(final BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        String msg = err != null && err.message != null
                                                                && !err.message.isEmpty()
                                                                ? err.message
                                                                : HarpyI18n.t("common.failed",
                                                                        "action failed");
                                                        HarpyToast.show(activity, theme, msg, true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void confirmDeleteConversation() {
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.delete_conversation", "delete conversation"))
                .message(HarpyI18n.t("dm.delete_conversation_confirm",
                        "delete this conversation for your account?"))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.delete", "delete"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                HarpyBackend.get().dm().deleteConversation(convId,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.conversation_deleted",
                                                                        "conversation deleted"), false);
                                                        if (host != null) {
                                                            host.onConversationBlocked();
                                                        }
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(final BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        String msg = err != null && err.message != null
                                                                && !err.message.isEmpty()
                                                                ? err.message
                                                                : HarpyI18n.t("common.failed",
                                                                        "action failed");
                                                        HarpyToast.show(activity, theme, msg, true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void toggleConversationArchived(final boolean currentlyArchived) {
        if (destroyed || convId.isEmpty() || !HarpyBackend.isInstalled()) return;
        HarpyBackend.get().dm().setConversationArchived(convId, !currentlyArchived,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                conversation.archived = !currentlyArchived;
                                HarpyToast.show(activity, theme,
                                        currentlyArchived
                                                ? HarpyI18n.t("dm.conversation_unarchived",
                                                        "conversation unarchived")
                                                : HarpyI18n.t("dm.conversation_archived",
                                                        "conversation archived"),
                                        false);
                                // Close page after conversation leaves inbox.
                                if (host != null) host.onConversationBlocked();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                String msg = err != null && err.message != null
                                        && !err.message.isEmpty()
                                        ? err.message
                                        : HarpyI18n.t("common.failed", "action failed");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void confirmBlockUser() {
        final String peerUserId = safe(conversation.peerUserId);
        if (peerUserId.isEmpty()) return;
        String display = !safe(conversation.handle).isEmpty()
                ? "@" + conversation.handle : safe(conversation.title);
        String msg = !display.isEmpty()
                ? HarpyI18n.tf("dm.block_confirm_named", "block %s?", display)
                : HarpyI18n.t("dm.block_confirm", "block this user?");
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.block_user", "block user"))
                .message(msg)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.block", "block"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                executeBlockUser(peerUserId);
                            }
                        })
                .show();
    }

    private void executeBlockUser(String peerUserId) {
        if (blocking || !HarpyBackend.isInstalled()) return;
        blocking = true;
        renderBody();
        HarpyBackend.get().users().setBlocking(peerUserId, true,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                blocking = false;
                                DmLocalPrefs.markRequestBlocked(activity, convId);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.user_blocked", "user blocked"), false);
                                if (host != null) host.onConversationBlocked();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                blocking = false;
                                String msg = error != null && error.message != null
                                        && !error.message.isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("common.load_failed", "something went wrong");
                                HarpyToast.show(activity, theme, msg, true);
                                renderBody();
                            }
                        });
                    }
                });
    }

    private List<MessagesModel.Message> resolvePinnedMessages() {
        List<String> pinnedIds = DmLocalPrefs.getPinnedMessageIds(activity, convId);
        List<MessagesModel.Message> out = new ArrayList<MessagesModel.Message>();
        if (pinnedIds.isEmpty() || conversation.messages.isEmpty()) return out;

        Map<String, MessagesModel.Message> byId = new HashMap<String, MessagesModel.Message>();
        for (MessagesModel.Message m : conversation.messages) {
            if (m != null && m.id != null && !m.id.isEmpty()) {
                byId.put(m.id, m);
            }
        }
        for (String id : pinnedIds) {
            MessagesModel.Message match = byId.get(id);
            if (match != null) {
                out.add(match);
            }
        }
        return out;
    }

    private String resolveMessagePreview(MessagesModel.Message msg) {
        String edited = DmLocalPrefs.getEditedText(activity, convId, msg.id);
        if (edited != null && !edited.isEmpty()) return edited;
        if (msg.text != null && !msg.text.isEmpty()) return msg.text;
        if (!msg.attachments.isEmpty()) return HarpyI18n.t("dm.media_label", "[media]");
        return HarpyI18n.t("dm.message_empty", "[message]");
    }

    private List<Participant> extractParticipants() {
        Map<String, Participant> unique = new LinkedHashMap<String, Participant>();
        for (MessagesModel.Message m : conversation.messages) {
            if (m == null) continue;
            String name = safe(m.senderName);
            String handle = safe(m.senderHandle);
            if (m.senderId <= 0L && name.isEmpty() && handle.isEmpty()) continue;
            String key;
            if (m.senderId > 0L) {
                key = "id:" + m.senderId;
            } else if (!handle.isEmpty()) {
                key = "h:" + handle.toLowerCase(Locale.ROOT);
            } else {
                key = "n:" + name.toLowerCase(Locale.ROOT);
            }
            Participant existing = unique.get(key);
            if (existing == null) {
                unique.put(key, new Participant(m.senderId, name, handle, m.outgoing));
            } else if ((existing.name.isEmpty() && !name.isEmpty())
                    || (existing.handle.isEmpty() && !handle.isEmpty())
                    || (existing.userId <= 0L && m.senderId > 0L)) {
                unique.put(key, new Participant(
                        existing.userId > 0L ? existing.userId : m.senderId,
                        existing.name.isEmpty() ? name : existing.name,
                        existing.handle.isEmpty() ? handle : existing.handle,
                        existing.isSelf || m.outgoing));
            }
        }
        return new ArrayList<Participant>(unique.values());
    }

    private TextView sectionHeader(String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(12.5f);
        tv.setTypeface(Fonts.comfortaa(activity, true));
        tv.setTextColor(theme.subtext);
        return tv;
    }

    private void addDivider(LinearLayout parent, int topMarginPx) {
        View line = new View(activity);
        line.setBackgroundColor(HarpyTheme.withAlpha(theme.divider, 0x26));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
        lp.topMargin = topMarginPx;
        parent.addView(line, lp);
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

    private LinearLayout.LayoutParams topMargin(int topMarginPx) {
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

    private static String resolveInitial(String name, String handle, String fallback) {
        String n = safe(name);
        if (!n.isEmpty()) return n.substring(0, 1).toUpperCase(Locale.ROOT);
        String h = safe(handle);
        if (!h.isEmpty()) return h.substring(0, 1).toUpperCase(Locale.ROOT);
        return fallback;
    }

    private static String safe(String s) {
        return s != null ? s.trim() : "";
    }

    private int dp(float v) {
        return HarpySpacing.dp(activity, v);
    }
}
