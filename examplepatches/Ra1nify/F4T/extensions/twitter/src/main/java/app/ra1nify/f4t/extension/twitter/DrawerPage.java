package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/**
 * Full-screen drawer page (Harpy tab 0): grouped account, create/library, social/safety,
 * settings and about destinations driven by typed routes. Cards stagger in on show.
 */
final class DrawerPage implements HarpyPage {

    enum Destination {
        PROFILE,
        FOLLOWING,
        FOLLOWERS,
        COMPOSE,
        DRAFTS,
        ARTICLES,
        LISTS,
        BOOKMARKS,
        OFFLINE_CENTER,
        FOLLOW_REQUESTS,
        MUTE_BLOCK,
        PRIVACY_CENTER,
        SETTINGS,
        ABOUT
    }

    interface Host {
        void onLogout();

        void onAddAccount();

        void onSwitchAccount(long userId);

        void navigate(Destination destination);
    }

    private static final String LOGOUT_DIALOG_TAG = "f4t_logout_dialog";
    private static final String ACCOUNT_SWITCHER_TAG = "f4t_account_switcher";

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private View rootView;
    private LinearLayout column;
    private GradientDrawable userCardBg;
    private GradientDrawable avatarBg;
    private FrameLayout avatarSlot;
    private ImageView avatarImageView;
    private TextView avatarView;
    private TextView userNameView;
    private TextView userSubView;
    private TextView followingView;
    private TextView followersView;
    private final List<LinearLayout> navCards = new ArrayList<>();
    private final List<android.widget.ImageView> navIcons = new ArrayList<>();
    private final List<TextView> navLabels = new ArrayList<>();
    private final List<TextView> sectionLabels = new ArrayList<>();
    private ImageView switchIconView;
    private boolean destroyed;
    private volatile boolean hydratingProfile;
    private String lastHydratedHandle = "";

    private final HarpyAccount.CurrentUserListener currentUserListener =
            new HarpyAccount.CurrentUserListener() {
                @Override
                public void onCurrentUser(final UserModel user) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!destroyed) applyCurrentUser(user);
                        }
                    });
                }
            };

    DrawerPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(column, new ScrollView.LayoutParams(-1, -2));

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        column.addView(topSpacer);

        addSectionHeader(HarpyI18n.t("drawer.section_account", "account"));
        column.addView(buildUserCard(), topMarginParams(12));
        column.addView(buildConnectionsRow(), topMarginParams(12));

        addSectionHeader(HarpyI18n.t("drawer.section_create", "create & library"));
        addNavRow(HarpyIcons.Icon.FEATHER,
                HarpyI18n.t("drawer.compose", "compose"), Destination.COMPOSE);
        addNavRow(HarpyIcons.Icon.EDIT,
                HarpyI18n.t("drawer.drafts_scheduled", "Drafts & scheduled"),
                Destination.DRAFTS);
        addNavRow(HarpyIcons.Icon.TEXTFORMAT,
                HarpyI18n.t("drawer.articles", "articles"), Destination.ARTICLES);
        addNavRow(HarpyIcons.Icon.LIST_BULLET,
                HarpyI18n.t("drawer.lists", "lists"), Destination.LISTS);
        addNavRow(HarpyIcons.Icon.BOOKMARK,
                HarpyI18n.t("drawer.bookmarks", "bookmarks & likes"), Destination.BOOKMARKS);
        addNavRow(HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("offline.title", "offline center"), Destination.OFFLINE_CENTER);

        addSectionHeader(HarpyI18n.t("drawer.section_social", "social & safety"));
        addNavRow(HarpyIcons.Icon.PERSON,
                HarpyI18n.t("drawer.follow_requests", "Follow requests"),
                Destination.FOLLOW_REQUESTS);
        addNavRow(HarpyIcons.Icon.SHIELD,
                HarpyI18n.t("settings.mute_block", "blocked, muted & keywords"),
                Destination.MUTE_BLOCK);
        addNavRow(HarpyIcons.Icon.LOCK,
                HarpyI18n.t("drawer.privacy_safety", "privacy & safety"),
                Destination.PRIVACY_CENTER);

        addSectionHeader(HarpyI18n.t("drawer.section_settings", "settings"));
        addNavRow(HarpyIcons.Icon.SETTINGS,
                HarpyI18n.t("drawer.settings", "settings"), Destination.SETTINGS);
        addNavRow(HarpyIcons.Icon.INFO,
                HarpyI18n.t("drawer.about", "about"), Destination.ABOUT);
        column.addView(spacer(16));

        HarpyAccount.addCurrentUserListener(currentUserListener);
        applyCurrentUser(HarpyAccount.getCurrentUser());
        hydrateCurrentUserIfNeeded();

        rootView = scroll;
        return rootView;
    }

    private void addSectionHeader(String title) {
        TextView label = sectionLabel(title);
        label.setPadding(dp(8), 0, dp(8), 0);
        sectionLabels.add(label);
        column.addView(label, topMarginParams(20));
    }

    private View buildUserCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        userCardBg = new GradientDrawable();
        userCardBg.setColor(theme.card);
        userCardBg.setCornerRadius(dp(12));
        card.setBackground(userCardBg);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.navigate(Destination.PROFILE);
            }
        });

        avatarSlot = new FrameLayout(activity);
        avatarSlot.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));

        avatarView = new TextView(activity);
        avatarView.setText("H");
        avatarView.setTextSize(24);
        avatarView.setTypeface(Fonts.comfortaa(activity, false));
        avatarView.setGravity(Gravity.CENTER);
        avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(theme.accent);
        avatarView.setBackground(avatarBg);
        avatarView.setTextColor(theme.onPrimary);
        avatarSlot.addView(avatarView, new FrameLayout.LayoutParams(-1, -1));

        avatarImageView = new ImageView(activity);
        avatarImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (Build.VERSION.SDK_INT >= 21) {
            avatarImageView.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View target, android.graphics.Outline outline) {
                    outline.setOval(0, 0, target.getWidth(), target.getHeight());
                }
            });
            avatarImageView.setClipToOutline(true);
        }
        avatarImageView.setVisibility(View.GONE);
        avatarSlot.addView(avatarImageView, new FrameLayout.LayoutParams(-1, -1));
        card.addView(avatarSlot);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        userNameView = new TextView(activity);
        userNameView.setText(HarpyI18n.t("drawer.account_fallback", "your account"));
        userNameView.setTextSize(20);
        userNameView.setTypeface(Fonts.comfortaaLight(activity));
        userNameView.setTextColor(theme.text);
        texts.addView(userNameView);
        userSubView = new TextView(activity);
        userSubView.setText(HarpyI18n.t("drawer.account_tap_profile", "tap to open profile"));
        userSubView.setTextSize(16);
        userSubView.setTypeface(Fonts.openSans(activity, false));
        userSubView.setTextColor(theme.subtext);
        LinearLayout.LayoutParams subParams =
                new LinearLayout.LayoutParams(-2, -2);
        subParams.topMargin = dp(6);
        texts.addView(userSubView, subParams);
        LinearLayout.LayoutParams textsParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        textsParams.leftMargin = dp(16);
        texts.setLayoutParams(textsParams);
        card.addView(texts);

        FrameLayout switchBtn = new FrameLayout(activity);
        int switchSize = dp(36);
        switchBtn.setLayoutParams(new LinearLayout.LayoutParams(switchSize, switchSize));
        switchIconView = HarpyIcons.create(
                activity, HarpyIcons.Icon.REPEAT, dp(20), theme.subtext);
        FrameLayout.LayoutParams sParams = new FrameLayout.LayoutParams(dp(20), dp(20));
        sParams.gravity = Gravity.CENTER;
        switchBtn.addView(switchIconView, sParams);
        switchBtn.setContentDescription(
                HarpyI18n.t("drawer.switch_account", "manage accounts"));
        switchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAccountSwitcherOverlay();
            }
        });
        card.addView(switchBtn);
        return card;
    }

    private void applyCurrentUser(UserModel user) {
        if (userNameView == null || userSubView == null) return;
        String name = user != null && user.name != null ? user.name.trim() : "";
        String handle = user != null && user.screenName != null ? user.screenName.trim() : "";
        String avatarUrl = user != null && user.avatarUrl != null ? user.avatarUrl.trim() : "";

        String titleText;
        if (!name.isEmpty()) {
            titleText = name;
        } else if (!handle.isEmpty()) {
            titleText = "@" + handle;
        } else {
            titleText = HarpyI18n.t("drawer.account_fallback", "your account");
        }
        userNameView.setText(titleText);

        String subText = !handle.isEmpty()
                ? "@" + handle
                : HarpyI18n.t("drawer.account_tap_profile", "tap to open profile");
        userSubView.setText(subText);

        String initialSource = !name.isEmpty() ? name : (!handle.isEmpty() ? handle : "H");
        String initial = initialSource.substring(0, 1).toUpperCase(java.util.Locale.US);
        if (avatarView != null) avatarView.setText(initial);

        if (!avatarUrl.isEmpty() && avatarImageView != null) {
            if (avatarView != null) avatarView.setVisibility(View.VISIBLE);
            avatarImageView.setVisibility(View.VISIBLE);
            ImageLoader.load(avatarUrl, avatarImageView);
        } else {
            if (avatarImageView != null) {
                avatarImageView.setImageDrawable(null);
                avatarImageView.setVisibility(View.GONE);
            }
            if (avatarView != null) avatarView.setVisibility(View.VISIBLE);
        }

        if (followingView != null) {
            String followingLabel = HarpyI18n.t("drawer.following", "following");
            followingView.setText(formatConnectionLabel(
                    followingLabel, user != null ? user.followingCount : -1));
        }
        if (followersView != null) {
            String followersLabel = HarpyI18n.t("drawer.followers", "followers");
            followersView.setText(formatConnectionLabel(
                    followersLabel, user != null ? user.followersCount : -1));
        }
    }

    private static CharSequence formatConnectionLabel(String label, long count) {
        if (count < 0) return label;
        String num = compactCount(count);
        String full = label + " " + num;
        SpannableString span = new SpannableString(full);
        int start = full.length() - num.length();
        span.setSpan(new StyleSpan(Typeface.BOLD), start, full.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return span;
    }

    private void hydrateCurrentUserIfNeeded() {
        UserModel current = HarpyAccount.getCurrentUser();
        if (current == null || current.screenName == null || current.screenName.isEmpty()) {
            return;
        }
        String handle = current.screenName.trim();
        UserModel cached = HarpyAccount.getProfileForHandle(handle);
        if (cached != null && (!cached.avatarUrl.isEmpty() || cached.followersCount >= 0)) {
            if (current.avatarUrl.isEmpty() || current.followersCount < 0) {
                HarpyAccount.cacheProfile(cached);
                current = HarpyAccount.getCurrentUser();
            }
        }
        if (current != null && !current.avatarUrl.isEmpty()
                && current.followingCount >= 0 && current.followersCount >= 0) {
            return;
        }
        if (hydratingProfile && handle.equalsIgnoreCase(lastHydratedHandle)) return;
        if (!HarpyBackend.isReady()) return;
        hydratingProfile = true;
        lastHydratedHandle = handle;
        HarpyBackend.get().users().fetchByScreenName(handle, new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(UserModel user) {
                        hydratingProfile = false;
                        if (user != null) {
                            HarpyAccount.cacheProfile(user);
                        }
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final UserModel user = null;

                        hydratingProfile = false;
                        if (user != null) {
                            HarpyAccount.cacheProfile(user);
                        }
                    
                    }
                });
    }

    private static String compactCount(long count) {
        if (count < 1000) return Long.toString(count);
        if (count < 100000) {
            return String.format(java.util.Locale.US, "%.1fK", count / 1000.0);
        }
        if (count < 10000000) return (count / 1000) + "K";
        return String.format(java.util.Locale.US, "%.1fM", count / 1000000.0);
    }

    private View buildConnectionsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        followingView = connectionCard(
                HarpyI18n.t("drawer.following", "following"), Destination.FOLLOWING);
        row.addView(followingView, new LinearLayout.LayoutParams(0, -2, 1f));
        followersView = connectionCard(
                HarpyI18n.t("drawer.followers", "followers"), Destination.FOLLOWERS);
        LinearLayout.LayoutParams right =
                new LinearLayout.LayoutParams(0, -2, 1f);
        right.leftMargin = dp(16);
        row.addView(followersView, right);
        return row;
    }

    private TextView connectionCard(String label, final Destination destination) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(16);
        view.setTypeface(Fonts.comfortaa(activity, false));
        view.setTextColor(theme.text);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), dp(16), dp(16), dp(16));
        view.setBackground(HarpyButtons.cardRipple(activity, theme));
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.navigate(destination);
            }
        });
        return view;
    }

    private void addNavRow(HarpyIcons.Icon iconKind, String label,
                           final Destination destination) {
        addNavActionRow(iconKind, label, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.navigate(destination);
            }
        });
    }

    private void addNavActionRow(HarpyIcons.Icon iconKind, String label,
                                 final View.OnClickListener click) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(16), dp(16), dp(16));
        row.setBackground(HarpyButtons.cardRipple(activity, theme));
        row.setOnClickListener(click);
        android.widget.ImageView icon = HarpyIcons.create(
                activity, iconKind, dp(20), theme.text);
        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(20), dp(20));
        iconParams.leftMargin = dp(10);
        iconParams.rightMargin = dp(10);
        icon.setLayoutParams(iconParams);
        row.addView(icon);
        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(16);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.text);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(-2, -2);
        textParams.leftMargin = dp(16);
        text.setLayoutParams(textParams);
        row.addView(text);
        HarpyA11y.decorative(icon);
        HarpyA11y.button(row, label);
        navCards.add(row);
        navIcons.add(icon);
        navLabels.add(text);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
        rowParams.topMargin = dp(16);
        column.addView(row, rowParams);
    }

    @Override
    public void onShow() {
        applyCurrentUser(HarpyAccount.getCurrentUser());
        hydrateCurrentUserIfNeeded();
        if (column == null) return;
        if (theme.performanceMode) {
            resetStaggerState();
            return;
        }
        column.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed || column == null || !column.isAttachedToWindow()) return;
                int count = column.getChildCount();
                int width = Math.max(1, column.getWidth());
                for (int i = 0; i < count; i++) {
                    View child = column.getChildAt(i);
                    child.animate().cancel();
                    float fraction = count > 1 ? (float) i / (float) count : 0f;
                    float startX = (-0.3f + (-2.0f + 0.3f) * fraction) * width;
                    child.setTranslationX(startX);
                    child.setAlpha(0f);
                    child.animate().translationX(0f).alpha(1f)
                            .setDuration(250).setStartDelay(i * 30L).start();
                }
            }
        });
    }

    @Override
    public void onHide() {
        resetStaggerState();
        dismissVisibleLogoutDialog();
        dismissVisibleAccountSwitcher();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        HarpyAccount.removeCurrentUserListener(currentUserListener);
        resetStaggerState();
        dismissVisibleLogoutDialog();
        dismissVisibleAccountSwitcher();
    }

    @Override
    public boolean onBackPressed() {
        if (dismissVisibleLogoutDialog()) return true;
        return dismissVisibleAccountSwitcher();
    }

    private void resetStaggerState() {
        if (column == null) return;
        for (int i = 0; i < column.getChildCount(); i++) {
            View child = column.getChildAt(i);
            child.animate().cancel();
            child.setTranslationX(0f);
            child.setAlpha(1f);
        }
    }

    private boolean dismissVisibleLogoutDialog() {
        return dismissOverlayByTag(LOGOUT_DIALOG_TAG);
    }

    private boolean dismissVisibleAccountSwitcher() {
        return dismissOverlayByTag(ACCOUNT_SWITCHER_TAG);
    }

    private boolean dismissOverlayByTag(String tag) {
        if (activity.getWindow() == null) return false;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return false;
        View overlay = decorView.findViewWithTag(tag);
        if (overlay == null) return false;
        removeOverlay(overlay);
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (userCardBg != null) userCardBg.setColor(theme.card);
        if (avatarBg != null) avatarBg.setColor(theme.accent);
        if (avatarView != null) avatarView.setTextColor(theme.onPrimary);
        if (userNameView != null) userNameView.setTextColor(theme.text);
        if (userSubView != null) userSubView.setTextColor(theme.subtext);
        if (theme.card != 0) {
            if (followingView != null) {
                followingView.setBackground(HarpyButtons.cardRipple(activity, theme));
            }
            if (followersView != null) {
                followersView.setBackground(HarpyButtons.cardRipple(activity, theme));
            }
        }
        if (followingView != null) followingView.setTextColor(theme.text);
        if (followersView != null) followersView.setTextColor(theme.text);
        for (LinearLayout card : navCards) {
            card.setBackground(HarpyButtons.cardRipple(activity, theme));
        }
        for (android.widget.ImageView icon : navIcons) {
            HarpyIcons.setColor(icon, theme.text);
        }
        for (TextView label : navLabels) label.setTextColor(theme.text);
        for (TextView label : sectionLabels) label.setTextColor(theme.subtext);
        if (switchIconView != null) HarpyIcons.setColor(switchIconView, theme.subtext);
    }

    private TextView sectionLabel(String value) {
        TextView label = new TextView(activity);
        label.setText(value);
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        return label;
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private void showAccountSwitcherOverlay() {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(ACCOUNT_SWITCHER_TAG) != null) return;

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(ACCOUNT_SWITCHER_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeOverlay(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(12), dp(16), dp(24));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        View handle = new View(activity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(HarpyTheme.withAlpha(theme.subtext, 0x66));
        handleBg.setCornerRadius(dp(2));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(50), dp(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(12);
        panel.addView(handle, handleParams);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("drawer.accounts_title", "accounts & login"));
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.primary);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(4));
        panel.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setText(HarpyI18n.t("drawer.accounts_manage_desc",
                "switch, add or log out"));
        subtitle.setTextSize(12);
        subtitle.setTypeface(Fonts.openSans(activity, false));
        subtitle.setTextColor(theme.subtext);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(12));
        panel.addView(subtitle);

        List<UserModel> accounts = HarpyAccount.listAccounts(activity);
        UserModel active = HarpyAccount.getCurrentUser();
        String activeId = active != null && active.id != null ? active.id : "";
        if (activeId.isEmpty()) {
            long uid = HarpyAccount.readActiveUserId(activity);
            if (uid > 0L) activeId = String.valueOf(uid);
        }

        ScrollView listScroll = new ScrollView(activity);
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        listScroll.addView(rows, new ScrollView.LayoutParams(-1, -2));

        for (int i = 0; i < accounts.size(); i++) {
            final UserModel acc = accounts.get(i);
            final boolean isCurrent = !activeId.isEmpty() && activeId.equals(acc.id);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(theme.card);
            rowBg.setCornerRadius(dp(12));
            if (isCurrent) {
                rowBg.setStroke(Math.max(1, dp(1)), theme.accent);
            }
            row.setBackground(rowBg);

            String display = acc.name != null && !acc.name.isEmpty() ? acc.name : acc.screenName;
            String initial = display != null && !display.isEmpty()
                    ? display.substring(0, 1).toUpperCase(java.util.Locale.US) : "@";
            FrameLayout avatarWrap = new FrameLayout(activity);
            final TextView badge = new TextView(activity);
            badge.setText(initial);
            badge.setTextSize(16);
            badge.setTypeface(Fonts.comfortaa(activity, false));
            badge.setGravity(Gravity.CENTER);
            badge.setTextColor(theme.onPrimary);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.OVAL);
            badgeBg.setColor(isCurrent ? theme.accent : theme.primary);
            badge.setBackground(badgeBg);
            avatarWrap.addView(badge, new FrameLayout.LayoutParams(-1, -1));

            final ImageView accAvatar = new ImageView(activity);
            accAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            accAvatar.setVisibility(View.GONE);
            if (Build.VERSION.SDK_INT >= 21) {
                accAvatar.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, android.graphics.Outline outline) {
                        outline.setOval(0, 0, view.getWidth(), view.getHeight());
                    }
                });
                accAvatar.setClipToOutline(true);
            }
            avatarWrap.addView(accAvatar, new FrameLayout.LayoutParams(-1, -1));
            row.addView(avatarWrap, new LinearLayout.LayoutParams(dp(40), dp(40)));

            String resolvedAvatar = acc.avatarUrl != null ? acc.avatarUrl.trim() : "";
            if (resolvedAvatar.isEmpty() && isCurrent && active != null
                    && active.avatarUrl != null && !active.avatarUrl.isEmpty()) {
                resolvedAvatar = active.avatarUrl.trim();
            }
            if (resolvedAvatar.isEmpty() && acc.id != null && !acc.id.isEmpty()) {
                resolvedAvatar = HarpyAccount.getCachedAccountAvatar(activity, acc.id);
            }
            if (resolvedAvatar.isEmpty() && acc.screenName != null && !acc.screenName.isEmpty()) {
                UserModel prof = HarpyAccount.getProfileForHandle(acc.screenName);
                if (prof != null && prof.avatarUrl != null && !prof.avatarUrl.isEmpty()) {
                    resolvedAvatar = prof.avatarUrl.trim();
                }
            }
            if (!resolvedAvatar.isEmpty()) {
                badge.setVisibility(View.GONE);
                accAvatar.setVisibility(View.VISIBLE);
                ImageLoader.load(resolvedAvatar, accAvatar);
                if (acc.id != null && !acc.id.isEmpty()) {
                    HarpyAccount.cacheAccountAvatar(activity, acc.id, resolvedAvatar);
                }
            } else if (acc.screenName != null && !acc.screenName.isEmpty()
                    && HarpyBackend.isReady()) {
                final String targetUid = acc.id != null ? acc.id : "";
                HarpyBackend.get().users().fetchByScreenName(acc.screenName, new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(final UserModel fetched) {
                                if (destroyed || fetched == null
                                        || fetched.avatarUrl == null
                                        || fetched.avatarUrl.isEmpty()) {
                                    return;
                                }
                                final String url = fetched.avatarUrl.trim();
                                String uidToSave = !targetUid.isEmpty() ? targetUid : fetched.id;
                                HarpyAccount.cacheAccountAvatar(activity, uidToSave, url);
                                HarpyAccount.cacheProfile(fetched);
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed || !accAvatar.isAttachedToWindow()) return;
                                        badge.setVisibility(View.GONE);
                                        accAvatar.setVisibility(View.VISIBLE);
                                        ImageLoader.load(url, accAvatar);
                                    }
                                });
                            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final UserModel fetched = null;

                                if (destroyed || fetched == null
                                        || fetched.avatarUrl == null
                                        || fetched.avatarUrl.isEmpty()) {
                                    return;
                                }
                                final String url = fetched.avatarUrl.trim();
                                String uidToSave = !targetUid.isEmpty() ? targetUid : fetched.id;
                                HarpyAccount.cacheAccountAvatar(activity, uidToSave, url);
                                HarpyAccount.cacheProfile(fetched);
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed || !accAvatar.isAttachedToWindow()) return;
                                        badge.setVisibility(View.GONE);
                                        accAvatar.setVisibility(View.VISIBLE);
                                        ImageLoader.load(url, accAvatar);
                                    }
                                });
                            
                    }
                });
            }

            LinearLayout info = new LinearLayout(activity);
            info.setOrientation(LinearLayout.VERTICAL);
            TextView nameView = new TextView(activity);
            nameView.setText(display != null && !display.isEmpty() ? display : acc.id);
            nameView.setTextSize(15);
            nameView.setTypeface(Fonts.comfortaa(activity, false));
            nameView.setTextColor(theme.text);
            nameView.setSingleLine(true);
            info.addView(nameView);
            if (acc.screenName != null && !acc.screenName.isEmpty()) {
                TextView handleView = new TextView(activity);
                handleView.setText("@" + acc.screenName);
                handleView.setTextSize(13);
                handleView.setTypeface(Fonts.openSans(activity, false));
                handleView.setTextColor(theme.subtext);
                handleView.setSingleLine(true);
                info.addView(handleView);
            }
            LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, -2, 1f);
            infoParams.leftMargin = dp(12);
            row.addView(info, infoParams);

            if (isCurrent) {
                ImageView check = HarpyIcons.create(
                        activity, HarpyIcons.Icon.CHECK, dp(18), theme.accent);
                row.addView(check, new LinearLayout.LayoutParams(dp(18), dp(18)));
            }

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    removeOverlay(overlay);
                    if (isCurrent) return;
                    try {
                        long targetUid = Long.parseLong(acc.id);
                        if (targetUid > 0L) host.onSwitchAccount(targetUid);
                    } catch (Throwable ignored) {
                    }
                }
            });
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) rowParams.topMargin = dp(8);
            rows.addView(row, rowParams);
        }

        int maxHeight = activity.getResources().getDisplayMetrics().heightPixels / 2;
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, -2);
        if (accounts.size() > 5) scrollParams.height = maxHeight;
        panel.addView(listScroll, scrollParams);

        TextView addAccountButton = new TextView(activity);
        addAccountButton.setText(HarpyI18n.t("drawer.add_account", "add account"));
        addAccountButton.setTextSize(15);
        addAccountButton.setTypeface(Fonts.comfortaa(activity, false));
        addAccountButton.setTextColor(theme.accent);
        addAccountButton.setGravity(Gravity.CENTER);
        addAccountButton.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable addBg = new GradientDrawable();
        addBg.setColor(theme.card);
        addBg.setCornerRadius(dp(12));
        addBg.setStroke(Math.max(1, dp(1)), theme.divider);
        addAccountButton.setBackground(addBg);
        HarpyA11y.button(addAccountButton,
                HarpyI18n.t("drawer.add_account", "add account"));
        addAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeOverlay(overlay);
                host.onAddAccount();
            }
        });
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(-1, -2);
        addParams.topMargin = dp(12);
        panel.addView(addAccountButton, addParams);

        if (!activeId.isEmpty()) {
            TextView logoutButton = new TextView(activity);
            logoutButton.setText(HarpyI18n.t("drawer.logout", "logout"));
            logoutButton.setTextSize(15);
            logoutButton.setTypeface(Fonts.comfortaa(activity, false));
            logoutButton.setTextColor(theme.error);
            logoutButton.setGravity(Gravity.CENTER);
            logoutButton.setPadding(dp(12), dp(12), dp(12), dp(12));
            GradientDrawable logoutBg = new GradientDrawable();
            logoutBg.setColor(HarpyTheme.withAlpha(theme.error, 0x14));
            logoutBg.setCornerRadius(dp(12));
            logoutBg.setStroke(Math.max(1, dp(1)),
                    HarpyTheme.withAlpha(theme.error, 0x66));
            logoutButton.setBackground(logoutBg);
            HarpyA11y.button(logoutButton, HarpyI18n.t("drawer.logout", "logout"));
            logoutButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showLogoutDialog(overlay);
                }
            });
            LinearLayout.LayoutParams logoutParams = new LinearLayout.LayoutParams(-1, -2);
            logoutParams.topMargin = dp(8);
            panel.addView(logoutButton, logoutParams);
        }

        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        decor.addView(overlay);
        panel.setAlpha(0f);
        panel.animate().alpha(1f).setDuration(150).start();
    }

    private void showLogoutDialog(final View accountOverlay) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        new HarpyDialog.Builder(activity, theme)
                .tag(LOGOUT_DIALOG_TAG)
                .title(HarpyI18n.t("drawer.logout_title", "really logout?"))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("drawer.logout", "logout"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                removeOverlay(accountOverlay);
                                host.onLogout();
                            }
                        })
                .show();
    }

    private void removeOverlay(View overlay) {
        if (overlay == null) return;
        if (overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
