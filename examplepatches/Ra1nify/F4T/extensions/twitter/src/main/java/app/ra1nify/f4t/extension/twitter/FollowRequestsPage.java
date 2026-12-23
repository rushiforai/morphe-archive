package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Pending follow requests list with per-row Accept / Deny actions and cursor paging.
 */
final class FollowRequestsPage implements HarpyPage {

    interface Host {
        void onFollowRequestsBack();

        void openAuthor(TweetModel seed);
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private LinearLayout rootView;
    private ListView listView;
    private UserAdapter adapter;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private TextView emptyText;
    private ErrorRetryView errorView;

    private final List<UserModel> users = new ArrayList<>();
    private boolean loading = true;
    private boolean loadError;
    private boolean loadingMore;
    private int generation;
    private String nextCursor = "";
    private volatile boolean destroyed;

    FollowRequestsPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildContent();
        rendering();
        load(false);
        return rootView;
    }

    private void buildContent() {
        rootView.removeAllViews();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(0);
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setPadding(dp(16), dp(8), dp(16), dp(24));
        listView.setClipToPadding(false);
        adapter = new UserAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
                    loadMore();
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(8), dp(16), dp(24));
        for (int i = 0; i < 8; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(Shimmer.userPlaceholder(activity, theme), lp);
        }
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(24), dp(24), dp(24), dp(24));
        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("settings.no_follow_requests", "no follow requests"));
        emptyText.setTextSize(18 + theme.fontDelta);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyText);
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                load(false);
            }
        });
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        rootView.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(16), 0);

        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onFollowRequestsBack();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("settings.follow_requests", "Follow requests"));
        title.setTextSize(19 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(8);
        header.addView(title, tp);
        return header;
    }

    private void load(final boolean loadMore) {
        if (destroyed) return;
        if (!HarpyBackend.isReady()) {
            loadingMore = false;
            if (!loadMore) {
                loading = false;
                loadError = true;
            }
            rendering();
            return;
        }
        if (loadMore) {
            if (loadingMore || nextCursor == null || nextCursor.isEmpty()) return;
            loadingMore = true;
        } else {
            generation++;
            loading = true;
            loadError = false;
            nextCursor = "";
        }
        final int gen = generation;
        rendering();
        HarpyBackend.get().users().fetchFollowRequests(loadMore ? nextCursor : null,
                new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != generation) return;
                                loadingMore = false;
                                loading = false;
                                loadError = false;
                                nextCursor = page != null ? page.bottomCursor : "";
                                if (!loadMore) users.clear();
                                if (page != null) {
                                    for (UserModel user : page.items) {
                                        if (user != null) users.add(user);
                                    }
                                }
                                rendering();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != generation) return;
                                loadingMore = false;
                                loading = false;
                                if (!loadMore) {
                                    users.clear();
                                    loadError = true;
                                } else {
                                    nextCursor = "";
                                }
                                rendering();
                            }
                        });
                    }
                });
    }

    private void loadMore() {
        if (destroyed || loadingMore || loading || loadError) return;
        if (nextCursor == null || nextCursor.isEmpty()) return;
        load(true);
    }

    private void rendering() {
        if (listView == null) return;
        boolean hasUsers = !users.isEmpty();
        listView.setVisibility(hasUsers ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
        loadingBox.setVisibility(!hasUsers && loading ? View.VISIBLE : View.GONE);
        emptyBox.setVisibility(!hasUsers && !loading && !loadError
                ? View.VISIBLE : View.GONE);
        errorView.setVisibility(!hasUsers && !loading && loadError
                ? View.VISIBLE : View.GONE);
    }

    private void acceptRequest(final UserModel user, final TextView acceptBtn,
                               final TextView denyBtn) {
        if (user.id == null || user.id.isEmpty() || destroyed) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("action.failed", "action failed"), false);
            return;
        }
        acceptBtn.setEnabled(false);
        denyBtn.setEnabled(false);
        acceptBtn.setAlpha(0.5f);
        denyBtn.setAlpha(0.5f);
        HarpyBackend.get().users().acceptFollowRequest(user.id,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && !ok.booleanValue()) {
                                    restoreButtons(acceptBtn, denyBtn);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"),
                                            false);
                                    return;
                                }
                                users.remove(user);
                                rendering();
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("follow_requests.accepted",
                                                "follow request accepted"),
                                        false);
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
                                restoreButtons(acceptBtn, denyBtn);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("action.failed", "action failed"), false);
                            }
                        });
                    }
                });
    }

    private void denyRequest(final UserModel user, final TextView acceptBtn,
                             final TextView denyBtn) {
        if (user.id == null || user.id.isEmpty() || destroyed) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("action.failed", "action failed"), false);
            return;
        }
        acceptBtn.setEnabled(false);
        denyBtn.setEnabled(false);
        acceptBtn.setAlpha(0.5f);
        denyBtn.setAlpha(0.5f);
        HarpyBackend.get().users().denyFollowRequest(user.id,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && !ok.booleanValue()) {
                                    restoreButtons(acceptBtn, denyBtn);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"),
                                            false);
                                    return;
                                }
                                users.remove(user);
                                rendering();
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("follow_requests.denied",
                                                "follow request denied"),
                                        false);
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
                                restoreButtons(acceptBtn, denyBtn);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("action.failed", "action failed"), false);
                            }
                        });
                    }
                });
    }

    private void restoreButtons(TextView acceptBtn, TextView denyBtn) {
        if (acceptBtn != null) {
            acceptBtn.setEnabled(true);
            acceptBtn.setAlpha(1f);
        }
        if (denyBtn != null) {
            denyBtn.setEnabled(true);
            denyBtn.setAlpha(1f);
        }
    }

    private final class UserAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return users.size();
        }

        @Override
        public UserModel getItem(int position) {
            return users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final UserModel user = users.get(position);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(10);
            card.setLayoutParams(cp);

            LinearLayout topRow = new LinearLayout(activity);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            ImageView avatar = new ImageView(activity);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable avBg = new GradientDrawable();
            avBg.setShape(GradientDrawable.OVAL);
            avBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
            avatar.setBackground(avBg);
            topRow.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
            if (user.avatarUrl != null && !user.avatarUrl.isEmpty()) {
                ImageLoader.load(user.avatarUrl, avatar);
            }

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = new TextView(activity);
            name.setText(user.name != null && !user.name.isEmpty()
                    ? user.name : user.screenName);
            name.setTextSize(16 + theme.fontDelta);
            name.setTypeface(Fonts.comfortaaLight(activity));
            name.setTextColor(theme.text);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(name);
            TextView handle = new TextView(activity);
            handle.setText("@" + (user.screenName != null ? user.screenName : ""));
            handle.setTextSize(13 + theme.fontDelta);
            handle.setTypeface(Fonts.openSans(activity, false));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            handle.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(handle);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
            tp.leftMargin = dp(12);
            topRow.addView(texts, tp);
            card.addView(topRow, new LinearLayout.LayoutParams(-1, -2));

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
            actionsParams.topMargin = dp(10);
            card.addView(actions, actionsParams);

            final TextView acceptBtn = new TextView(activity);
            acceptBtn.setText(HarpyI18n.t("follow_requests.accept", "Accept"));
            acceptBtn.setTextSize(14);
            acceptBtn.setTypeface(Fonts.comfortaa(activity, false));
            acceptBtn.setTextColor(theme.onPrimary);
            acceptBtn.setGravity(Gravity.CENTER);
            acceptBtn.setPadding(dp(16), dp(8), dp(16), dp(8));
            GradientDrawable acceptBg = new GradientDrawable();
            acceptBg.setColor(theme.primary);
            acceptBg.setCornerRadius(dp(16));
            acceptBtn.setBackground(acceptBg);
            HarpyA11y.button(acceptBtn, null);

            final TextView denyBtn = new TextView(activity);
            denyBtn.setText(HarpyI18n.t("follow_requests.deny", "Deny"));
            denyBtn.setTextSize(14);
            denyBtn.setTypeface(Fonts.comfortaa(activity, false));
            denyBtn.setTextColor(theme.text);
            denyBtn.setGravity(Gravity.CENTER);
            denyBtn.setPadding(dp(16), dp(8), dp(16), dp(8));
            GradientDrawable denyBg = new GradientDrawable();
            denyBg.setColor(theme.alternateCard);
            denyBg.setCornerRadius(dp(16));
            denyBtn.setBackground(denyBg);
            HarpyA11y.button(denyBtn, null);

            acceptBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    acceptRequest(user, acceptBtn, denyBtn);
                }
            });
            denyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    denyRequest(user, acceptBtn, denyBtn);
                }
            });

            LinearLayout.LayoutParams denyParams = new LinearLayout.LayoutParams(-2, -2);
            denyParams.leftMargin = dp(8);
            actions.addView(denyBtn, denyParams);
            actions.addView(acceptBtn, new LinearLayout.LayoutParams(-2, -2));

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openAuthor(user.toSeedTweet());
                }
            });
            return card;
        }
    }

    @Override
    public boolean onBackPressed() {
        host.onFollowRequestsBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView == null) return;
        buildContent();
        rendering();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        generation++;
        if (rootView != null) rootView.removeAllViews();
        rootView = null;
        listView = null;
        adapter = null;
        loadingBox = null;
        emptyBox = null;
        emptyText = null;
        errorView = null;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
