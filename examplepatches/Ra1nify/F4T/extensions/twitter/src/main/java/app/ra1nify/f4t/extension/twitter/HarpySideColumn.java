package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Right-hand info column for wide tablet layouts. */
final class HarpySideColumn {

    interface Host {
        void onOpenTweetSearch(String query);

        void onOpenExplore();

        void openUserProfile(UserModel user);
    }

    private static final String PREFS = "f4t_harpy";
    private static final String KEY_WOEID = "search_trends_woeid";
    private static final String KEY_LOC_NAME = "search_trends_location";

    private final Activity activity;
    private final Host host;
    private final ScrollView scrollView;
    private final LinearLayout content;

    private HarpyTheme theme;
    private LinearLayout trendsBox;
    private LinearLayout whoBox;
    private TextView locationLabel;
    private FrameLayout refreshCard;
    private ImageView refreshIcon;

    private int selectedWoeid = TrendsLocationSheet.WOEID_WORLDWIDE;
    private String selectedLocationName = "worldwide";
    private final List<String[]> trendRows = new ArrayList<>();
    private boolean active;
    private boolean loaded;
    private boolean loading;
    private boolean error;
    private String trendsErrorDetail = "";
    private int generation;
    private final List<UserModel> suggestedUsers = new ArrayList<>();
    private final Set<String> followPending = new HashSet<>();
    private boolean whoLoaded;
    private boolean whoLoading;
    private boolean whoError;
    private String whoErrorDetail = "";
    private int whoGeneration;
    private boolean destroyed;
    private int topInsetPx;
    private int bottomInsetPx;

    HarpySideColumn(Activity activity, Host host, HarpyTheme theme) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(16));
        this.scrollView = new ScrollView(activity);
        scrollView.setFillViewport(false);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(content, new ScrollView.LayoutParams(-1, -2));
        syncLocationFromPrefs();
        buildContent();
    }

    View getView() {
        return scrollView;
    }

    void setInsets(int topInsetPx, int bottomInsetPx) {
        this.topInsetPx = Math.max(0, topInsetPx);
        this.bottomInsetPx = Math.max(0, bottomInsetPx);
        content.setPadding(dp(16), this.topInsetPx + dp(12), dp(16),
                this.bottomInsetPx + dp(16));
    }

    void onLayoutChanged(HarpyLayout layout, boolean enabled) {
        active = layout != null && layout.canUseSideColumn() && enabled;
        if (!active || destroyed) return;
        syncLocationFromPrefs();
        if (!loaded && !loading) refreshTrends(false);
        if (!whoLoaded && !whoLoading) refreshWhoToFollow(false);
    }

    void onResume() {
        if (destroyed) return;
        syncLocationFromPrefs();
        if (active && !loaded && !loading) refreshTrends(false);
        if (active && !whoLoaded && !whoLoading) refreshWhoToFollow(false);
    }

    void setTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        buildContent();
    }

    void resetForAccountSwitch() {
        generation++;
        trendRows.clear();
        loaded = false;
        loading = false;
        error = false;
        whoGeneration++;
        suggestedUsers.clear();
        followPending.clear();
        whoLoaded = false;
        whoLoading = false;
        whoError = false;
        syncLocationFromPrefs();
        buildContent();
        if (active && !loading) refreshTrends(false);
        if (active && !whoLoading) refreshWhoToFollow(false);
    }

    void destroy() {
        destroyed = true;
        generation++;
        whoGeneration++;
    }

    private void syncLocationFromPrefs() {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int woeid = prefs.getInt(KEY_WOEID, TrendsLocationSheet.WOEID_WORLDWIDE);
        String name = prefs.getString(KEY_LOC_NAME, "worldwide");
        if (name == null || name.trim().isEmpty()) name = "worldwide";
        if (woeid != selectedWoeid || !name.equals(selectedLocationName)) {
            selectedWoeid = woeid;
            selectedLocationName = name;
            loaded = false;
            loading = false;
            error = false;
            trendRows.clear();
            if (locationLabel != null) locationLabel.setText(formatLocationLabel());
            if (trendsBox != null) renderTrendsState();
        }
    }

    private void buildContent() {
        content.removeAllViews();
        refreshCard = null;
        refreshIcon = null;
        locationLabel = null;
        trendsBox = null;
        whoBox = null;

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout locationRow = new LinearLayout(activity);
        locationRow.setOrientation(LinearLayout.HORIZONTAL);
        locationRow.setGravity(Gravity.CENTER_VERTICAL);
        locationRow.setPadding(0, dp(6), dp(6), dp(6));
        locationRow.setClickable(true);
        ImageView pin = HarpyIcons.create(activity, HarpyIcons.Icon.MAP_PIN,
                dp(18), theme.primary);
        locationRow.addView(pin, new LinearLayout.LayoutParams(dp(18), dp(18)));
        locationLabel = new TextView(activity);
        locationLabel.setText(formatLocationLabel());
        locationLabel.setTextSize(15 + theme.fontDelta);
        locationLabel.setTypeface(Fonts.comfortaaLight(activity));
        locationLabel.setTextColor(theme.text);
        locationLabel.setSingleLine(true);
        locationLabel.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.leftMargin = dp(10);
        locationRow.addView(locationLabel, labelParams);
        locationRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLocationPicker();
            }
        });
        HarpyA11y.button(locationRow, HarpyI18n.t("trends.location_title",
                "change the trends location"));
        header.addView(locationRow, new LinearLayout.LayoutParams(0, -2, 1f));

        refreshCard = new FrameLayout(activity);
        refreshCard.setPadding(dp(9), dp(9), dp(9), dp(9));
        GradientDrawable refreshBg = new GradientDrawable();
        refreshBg.setColor(theme.card);
        refreshBg.setCornerRadius(dp(10));
        refreshCard.setBackground(refreshBg);
        refreshIcon = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH,
                dp(18), theme.text);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(dp(18), dp(18));
        iconParams.gravity = Gravity.CENTER;
        refreshCard.addView(refreshIcon, iconParams);
        refreshCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshTrends(true);
            }
        });
        HarpyA11y.button(refreshCard, HarpyI18n.t("common.refresh", "refresh"));
        LinearLayout.LayoutParams refreshParams = new LinearLayout.LayoutParams(
                dp(36), dp(36));
        refreshParams.leftMargin = dp(8);
        header.addView(refreshCard, refreshParams);
        content.addView(header, new LinearLayout.LayoutParams(-1, -2));

        trendsBox = new LinearLayout(activity);
        trendsBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams trendsParams = new LinearLayout.LayoutParams(-1, -2);
        trendsParams.topMargin = dp(12);
        content.addView(trendsBox, trendsParams);

        View whoDivider = new View(activity);
        whoDivider.setBackgroundColor(theme.divider);
        LinearLayout.LayoutParams whoDividerParams = new LinearLayout.LayoutParams(
                -1, Math.max(1, dp(1)));
        whoDividerParams.topMargin = dp(20);
        content.addView(whoDivider, whoDividerParams);

        TextView whoTitle = new TextView(activity);
        whoTitle.setText(HarpyI18n.t("side_column.who_to_follow", "who to follow"));
        whoTitle.setTextSize(13);
        whoTitle.setTypeface(Fonts.comfortaa(activity, true));
        whoTitle.setTextColor(theme.subtext);
        LinearLayout.LayoutParams whoTitleParams = new LinearLayout.LayoutParams(-1, -2);
        whoTitleParams.topMargin = dp(16);
        content.addView(whoTitle, whoTitleParams);

        whoBox = new LinearLayout(activity);
        whoBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(whoBox, topMargin(10));

        View divider = new View(activity);
        divider.setBackgroundColor(theme.divider);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                -1, Math.max(1, dp(1)));
        dividerParams.topMargin = dp(20);
        content.addView(divider, dividerParams);

        TextView shortcutsTitle = new TextView(activity);
        shortcutsTitle.setText(HarpyI18n.t("side_column.shortcuts", "shortcuts"));
        shortcutsTitle.setTextSize(13);
        shortcutsTitle.setTypeface(Fonts.comfortaa(activity, true));
        shortcutsTitle.setTextColor(theme.subtext);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(16);
        content.addView(shortcutsTitle, titleParams);

        content.addView(buildExploreCard(), topMargin(10));
        updateRefreshState();
        renderTrendsState();
        renderWhoToFollow();
    }

    private View buildExploreCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onOpenExplore();
            }
        });
        HarpyA11y.button(card, HarpyI18n.t("search.explore_title", "explore"));
        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.TRENDING_UP,
                dp(20), theme.primary);
        card.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("search.explore_title", "explore"));
        title.setTextSize(15 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);
        TextView sub = new TextView(activity);
        sub.setText(HarpyI18n.t("search.explore_desc", "trending, news, sports & more"));
        sub.setTextSize(12 + theme.fontDelta);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(2);
        texts.addView(sub, subParams);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textParams.leftMargin = dp(12);
        card.addView(texts, textParams);

        ImageView chevron = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(16), theme.subtext);
        chevron.setScaleX(-1f);
        card.addView(chevron, new LinearLayout.LayoutParams(dp(16), dp(16)));
        return card;
    }

    private void updateRefreshState() {
        if (refreshCard == null) return;
        boolean enabled = !loading;
        refreshCard.setEnabled(enabled);
        refreshCard.setAlpha(enabled ? 1f : 0.4f);
    }

    private void renderTrendsState() {
        if (trendsBox == null) return;
        trendsBox.removeAllViews();
        if (loading && trendRows.isEmpty()) {
            for (int i = 0; i < 4; i++) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(12), dp(12), dp(12), dp(12));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(theme.card);
                bg.setCornerRadius(dp(12));
                card.setBackground(bg);
                View line1 = new View(activity);
                line1.setBackground(Shimmer.create(theme, dp(8)));
                card.addView(line1, new LinearLayout.LayoutParams(dp(150), dp(13)));
                View line2 = new View(activity);
                line2.setBackground(Shimmer.create(theme, dp(8)));
                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(dp(88), dp(10));
                lp2.topMargin = dp(8);
                card.addView(line2, lp2);
                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
                if (i > 0) cardLp.topMargin = dp(10);
                trendsBox.addView(card, cardLp);
            }
            return;
        }
        if (trendRows.isEmpty()) {
            if (error) {
                trendsBox.addView(new ErrorRetryView(activity, theme,
                        HarpyI18n.t("search.error_trends", "error requesting trends"),
                        trendsErrorDetail,
                        new Runnable() {
                            @Override
                            public void run() {
                                refreshTrends(true);
                            }
                        }));
                return;
            }
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("search.no_trends", "no trends"));
            empty.setTextSize(14 + theme.fontDelta);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(16), 0, dp(16));
            trendsBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        int limit = Math.min(5, trendRows.size());
        for (int i = 0; i < limit; i++) {
            final String[] row = trendRows.get(i);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openTrend(row);
                }
            });
            HarpyA11y.button(card, row[0]);
            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.TRENDING_UP,
                    dp(18), theme.primary);
            card.addView(icon, new LinearLayout.LayoutParams(dp(18), dp(18)));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = new TextView(activity);
            name.setText(row[0]);
            name.setTextSize(14 + theme.fontDelta);
            name.setTypeface(Fonts.comfortaaLight(activity));
            name.setTextColor(theme.text);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setTextDirection(View.TEXT_DIRECTION_LTR);
            texts.addView(name);
            if (row.length > 1 && row[1] != null && !row[1].isEmpty()) {
                TextView meta = new TextView(activity);
                meta.setText(row[1]);
                meta.setTextSize(12 + theme.fontDelta);
                meta.setTypeface(Fonts.openSans(activity, false));
                meta.setTextColor(theme.subtext);
                meta.setSingleLine(true);
                meta.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(-1, -2);
                metaParams.topMargin = dp(3);
                texts.addView(meta, metaParams);
            }
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
            textParams.leftMargin = dp(12);
            card.addView(texts, textParams);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) cardLp.topMargin = dp(10);
            trendsBox.addView(card, cardLp);
        }
    }

    private void renderWhoToFollow() {
        if (whoBox == null) return;
        whoBox.removeAllViews();
        if (whoLoading && suggestedUsers.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(dp(10), dp(10), dp(10), dp(10));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(theme.card);
                bg.setCornerRadius(dp(12));
                card.setBackground(bg);
                View avatar = new View(activity);
                avatar.setBackground(Shimmer.create(theme, dp(18)));
                card.addView(avatar, new LinearLayout.LayoutParams(dp(36), dp(36)));
                LinearLayout lines = new LinearLayout(activity);
                lines.setOrientation(LinearLayout.VERTICAL);
                View line1 = new View(activity);
                line1.setBackground(Shimmer.create(theme, dp(6)));
                lines.addView(line1, new LinearLayout.LayoutParams(dp(104), dp(12)));
                View line2 = new View(activity);
                line2.setBackground(Shimmer.create(theme, dp(6)));
                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(dp(72), dp(10));
                lp2.topMargin = dp(6);
                lines.addView(line2, lp2);
                LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(0, -2, 1f);
                lineParams.leftMargin = dp(10);
                card.addView(lines, lineParams);
                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
                if (i > 0) cardLp.topMargin = dp(10);
                whoBox.addView(card, cardLp);
            }
            return;
        }
        if (suggestedUsers.isEmpty()) {
            if (whoError) {
                whoBox.addView(new ErrorRetryView(activity, theme,
                        HarpyI18n.t("side_column.error_suggestions",
                                "could not load suggestions"),
                        whoErrorDetail,
                        new Runnable() {
                            @Override
                            public void run() {
                                refreshWhoToFollow(true);
                            }
                        }));
                return;
            }
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("side_column.no_suggestions", "no suggestions"));
            empty.setTextSize(14 + theme.fontDelta);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(12), 0, dp(12));
            whoBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        int limit = Math.min(3, suggestedUsers.size());
        for (int i = 0; i < limit; i++) {
            View card = buildWhoCard(suggestedUsers.get(i));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) cardLp.topMargin = dp(10);
            whoBox.addView(card, cardLp);
        }
    }

    private View buildWhoCard(final UserModel user) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.openUserProfile(user);
            }
        });
        String displayName = user.name != null && !user.name.isEmpty()
                ? user.name : user.screenName;
        HarpyA11y.button(card, displayName);

        ImageView avatar = new ImageView(activity);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatar.setBackground(avatarBg);
        avatar.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        avatar.setClipToOutline(true);
        card.addView(avatar, new LinearLayout.LayoutParams(dp(36), dp(36)));
        if (user.avatarUrl != null && !user.avatarUrl.isEmpty()) {
            ImageLoader.load(user.avatarUrl, avatar);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(activity);
        name.setText(displayName != null ? displayName : "");
        name.setTextSize(14 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaaLight(activity));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(name);
        TextView handle = new TextView(activity);
        handle.setText(user.screenName != null && !user.screenName.isEmpty()
                ? "@" + user.screenName : "");
        handle.setTextSize(12 + theme.fontDelta);
        handle.setTypeface(Fonts.openSans(activity, false));
        handle.setTextColor(theme.subtext);
        handle.setSingleLine(true);
        handle.setEllipsize(TextUtils.TruncateAt.END);
        handle.setTextDirection(View.TEXT_DIRECTION_LTR);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(-1, -2);
        handleParams.topMargin = dp(2);
        texts.addView(handle, handleParams);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textParams.leftMargin = dp(10);
        card.addView(texts, textParams);

        final String userId = user.id != null ? user.id : "";
        final boolean pending = followPending.contains(userId);
        final boolean following = user.following;
        TextView followBtn = new TextView(activity);
        followBtn.setText(following
                ? HarpyI18n.t("profile.following_btn", "following")
                : HarpyI18n.t("profile.follow_btn", "follow"));
        followBtn.setTextSize(12 + theme.fontDelta);
        followBtn.setTypeface(Fonts.comfortaa(activity, false));
        followBtn.setGravity(Gravity.CENTER);
        followBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        followBtn.setSingleLine(true);
        GradientDrawable followBg = new GradientDrawable();
        followBg.setCornerRadius(dp(16));
        if (following) {
            followBg.setColor(0x00000000);
            followBg.setStroke(Math.max(1, dp(1)), theme.divider);
            followBtn.setTextColor(theme.text);
        } else {
            followBg.setColor(theme.accent);
            followBtn.setTextColor(theme.onPrimary);
        }
        followBtn.setBackground(followBg);
        followBtn.setAlpha(pending ? 0.5f : 1f);
        followBtn.setEnabled(!pending && !userId.isEmpty());
        followBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleFollow(user);
            }
        });
        HarpyA11y.button(followBtn, followBtn.getText().toString());
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-2, -2);
        btnParams.leftMargin = dp(8);
        card.addView(followBtn, btnParams);
        return card;
    }

    private void toggleFollow(final UserModel user) {
        if (user == null) return;
        final String userId = user.id != null ? user.id : "";
        if (userId.isEmpty() || followPending.contains(userId)) return;
        final boolean next = !user.following;
        followPending.add(userId);
        renderWhoToFollow();
        if (!HarpyBackend.isReady()) {
            followPending.remove(userId);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.follow_failed", "failed to update follow state"),
                    false);
            renderWhoToFollow();
            return;
        }
        try {
            HarpyBackend.get().users().setFollowing(userId, next,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    followPending.remove(userId);
                                    user.following = next;
                                    user.followingRequested = false;
                                    renderWhoToFollow();
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    followPending.remove(userId);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("profile.follow_failed",
                                                    "failed to update follow state"),
                                            false);
                                    renderWhoToFollow();
                                }
                            });
                        }
                    });
        } catch (Throwable ignored) {
            followPending.remove(userId);
            renderWhoToFollow();
        }
    }

    private void refreshWhoToFollow(boolean force) {
        if (destroyed || whoLoading) return;
        if (!force && whoLoaded) return;
        whoLoaded = true;
        whoError = false;
        whoLoading = true;
        renderWhoToFollow();
        if (!HarpyBackend.isReady()) {
            whoLoading = false;
            whoLoaded = false;
            renderWhoToFollow();
            return;
        }
        UserModel me = HarpyAccount.getCurrentUser();
        final String selfHandle = me != null && me.screenName != null
                ? me.screenName.trim() : "";
        if (selfHandle.isEmpty()) {
            whoLoading = false;
            whoLoaded = false;
            suggestedUsers.clear();
            renderWhoToFollow();
            return;
        }
        final String selfId = me != null && me.id != null ? me.id : "";
        final int requestGeneration = ++whoGeneration;
        try {
            HarpyBackend.get().users().fetchConnections(selfHandle,
                    BackendServices.ConnectionKind.FOLLOWERS, null,
                    new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    if (requestGeneration != whoGeneration) return;
                                    whoLoading = false;
                                    whoLoaded = true;
                                    whoError = false;
                                    suggestedUsers.clear();
                                    if (page != null && page.items != null) {
                                        for (UserModel user : page.items) {
                                            if (user == null || user.screenName == null
                                                    || user.screenName.isEmpty()) {
                                                continue;
                                            }
                                            if (!selfId.isEmpty()
                                                    && selfId.equals(user.id)) {
                                                continue;
                                            }
                                            if (selfHandle.equalsIgnoreCase(user.screenName)) {
                                                continue;
                                            }
                                            if (user.following || user.followingRequested
                                                    || user.muting || user.blocking
                                                    || user.blockedBy) {
                                                continue;
                                            }
                                            suggestedUsers.add(user);
                                            if (suggestedUsers.size() >= 3) break;
                                        }
                                    }
                                    renderWhoToFollow();
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    if (requestGeneration != whoGeneration) return;
                                    whoLoading = false;
                                    whoLoaded = true;
                                    whoError = true;
                                    whoErrorDetail = ErrorRetryView.formatError(
                                            "HarpySideColumn", err);
                                    suggestedUsers.clear();
                                    renderWhoToFollow();
                                }
                            });
                        }
                    });
        } catch (Throwable ignored) {
            whoLoading = false;
            whoLoaded = true;
            whoError = true;
            suggestedUsers.clear();
            renderWhoToFollow();
        }
    }

    private void refreshTrends(boolean force) {
        if (destroyed || loading) return;
        if (!force && loaded) return;
        loaded = true;
        error = false;
        loading = true;
        updateRefreshState();
        renderTrendsState();
        if (!HarpyBackend.isReady()) {
            loading = false;
            loaded = false;
            updateRefreshState();
            renderTrendsState();
            return;
        }
        final int requestedWoeid = selectedWoeid;
        final int requestGeneration = ++generation;
        try {
            HarpyBackend.get().search().fetchTrendsByWoeid(requestedWoeid,
                    new BackendTypes.Callback<List<BackendTypes.TrendItem>>() {
                        @Override
                        public void onSuccess(final List<BackendTypes.TrendItem> items) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    if (requestGeneration != generation
                                            || requestedWoeid != selectedWoeid) {
                                        loading = false;
                                        updateRefreshState();
                                        renderTrendsState();
                                        return;
                                    }
                                    loading = false;
                                    loaded = true;
                                    error = false;
                                    trendRows.clear();
                                    if (items != null) {
                                        for (BackendTypes.TrendItem item : items) {
                                            if (item == null || item.name == null
                                                    || item.name.trim().isEmpty()) {
                                                continue;
                                            }
                                            trendRows.add(new String[]{
                                                    item.name,
                                                    item.metaDescription != null
                                                            ? item.metaDescription : "",
                                                    item.query != null ? item.query : ""
                                            });
                                        }
                                    }
                                    updateRefreshState();
                                    renderTrendsState();
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    if (requestGeneration != generation
                                            || requestedWoeid != selectedWoeid) {
                                        loading = false;
                                        updateRefreshState();
                                        renderTrendsState();
                                        return;
                                    }
                                    loading = false;
                                    loaded = true;
                                    error = true;
                                    trendsErrorDetail = ErrorRetryView.formatError(
                                            "HarpySideColumn", err);
                                    updateRefreshState();
                                    renderTrendsState();
                                }
                            });
                        }
                    });
        } catch (Throwable ignored) {
            loading = false;
            loaded = true;
            error = true;
            updateRefreshState();
            renderTrendsState();
        }
    }

    private void openLocationPicker() {
        TrendsLocationSheet.show(activity, theme, selectedWoeid,
                new TrendsLocationSheet.Listener() {
                    @Override
                    public void onLocationSelected(int woeid, String name) {
                        selectedWoeid = woeid;
                        selectedLocationName = (name != null && !name.trim().isEmpty())
                                ? name.trim() : "worldwide";
                        try {
                            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                                    .edit()
                                    .putInt(KEY_WOEID, selectedWoeid)
                                    .putString(KEY_LOC_NAME, selectedLocationName)
                                    .apply();
                        } catch (Throwable ignored) {
                        }
                        if (locationLabel != null) {
                            locationLabel.setText(formatLocationLabel());
                        }
                        generation++;
                        loading = false;
                        loaded = false;
                        error = false;
                        trendRows.clear();
                        refreshTrends(true);
                    }

                    @Override
                    public void onOpenExplore() {
                        if (host != null) host.onOpenExplore();
                    }
                });
    }

    private void openTrend(String[] row) {
        if (row == null || row.length == 0 || row[0] == null) return;
        String query = row[0];
        String clickUrl = row.length > 2 && row[2] != null ? row[2] : "";
        int qIdx = clickUrl.indexOf("query=");
        if (qIdx >= 0) {
            String rest = clickUrl.substring(qIdx + "query=".length());
            int amp = rest.indexOf('&');
            if (amp >= 0) rest = rest.substring(0, amp);
            try {
                query = Uri.decode(rest.replace('+', ' '));
            } catch (Throwable ignored) {
            }
        }
        host.onOpenTweetSearch(query);
    }

    private String formatLocationLabel() {
        if (selectedWoeid == TrendsLocationSheet.WOEID_WORLDWIDE
                || selectedLocationName == null
                || selectedLocationName.trim().isEmpty()
                || "worldwide".equalsIgnoreCase(selectedLocationName.trim())) {
            return HarpyI18n.t("search.worldwide_trends", "worldwide trends");
        }
        return HarpyI18n.tf("search.trends_in", "trends in %s",
                selectedLocationName.trim());
    }

    private LinearLayout.LayoutParams topMargin(int dpValue) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(dpValue);
        return lp;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
