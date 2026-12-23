package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Settings page listing the active account's blocked accounts, muted accounts
 * or muted keywords. Tabs: Blocked / Muted / Keywords.
 */
final class MuteBlockPage implements HarpyPage {

    interface Host {
        void onMuteBlockBack();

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
    private TextView blockedTab;
    private TextView mutedTab;
    private TextView keywordTab;
    private ImageView addKeywordBtn;
    private KeywordAdapter keywordAdapter;

    private static final String DEFAULT_MUTE_SURFACES =
            "home_timeline,notifications,tweet_replies";
    private static final String DEFAULT_MUTE_OPTIONS = "none";
    private static final String DEFAULT_DURATION = "";

    // Wire values mirror com.x.models.p5 (surfaces), n5 (options) and
    // com.x.settings.privacy.muteandblock.mutedwords.b0 (duration millis).
    private static final String SURFACE_HOME = "home_timeline";
    private static final String SURFACE_NOTIFICATIONS = "notifications";
    private static final String SURFACE_REPLIES = "tweet_replies";
    private static final String SURFACE_NONE = "none";
    private static final String OPTION_NONE = "none";
    private static final String OPTION_EXCLUDE_FOLLOWING = "exclude_following_accounts";
    private static final String OPTION_BASED_ON_PROFILE = "mute_based_on_profile";
    private static final String DURATION_24H = "86400000";
    private static final String DURATION_7D = "604800000";
    private static final String DURATION_30D = "2592000000";

    private final List<UserModel> users = new ArrayList<>();
    private final List<BackendTypes.MutedKeyword> keywords = new ArrayList<>();
    private int activeTab = 0;
    private boolean loading = true;
    private boolean loadError;
    private boolean loadingMore;
    private int generation;
    private String nextCursor = "";
    private volatile boolean destroyed;

    MuteBlockPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));
        rootView.addView(buildTabs(), new LinearLayout.LayoutParams(-1, dp(48)));

        FrameLayout body = new FrameLayout(activity);
        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(0);
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setPadding(dp(16), dp(8), dp(16), dp(24));
        listView.setClipToPadding(false);
        adapter = new UserAdapter();
        keywordAdapter = new KeywordAdapter();
        listView.setAdapter(activeTab == 2 ? keywordAdapter : adapter);
        listView.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisible,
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
        emptyText.setTextSize(18);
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
        rendering();
        load(false);
        return rootView;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(16), 0);
        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onMuteBlockBack();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("settings.mute_block", "blocked & muted accounts"));
        title.setTextSize(19 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(8);
        header.addView(title, tp);

        addKeywordBtn = HarpyIcons.create(activity, HarpyIcons.Icon.PLUS,
                dp(20), theme.primary);
        addKeywordBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        addKeywordBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(addKeywordBtn,
                HarpyI18n.t("settings.add_muted_keyword", "add muted keyword"));
        addKeywordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activeTab == 2) showCreateKeywordDialog();
            }
        });
        header.addView(addKeywordBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return header;
    }

    private View buildTabs() {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(4), dp(16), dp(8));
        blockedTab = tabText(HarpyI18n.t("settings.blocked_accounts", "blocked"), 0);
        mutedTab = tabText(HarpyI18n.t("settings.muted_accounts", "muted"), 1);
        keywordTab = tabText(HarpyI18n.t("settings.muted_keywords", "muted keywords"), 2);
        row.addView(blockedTab, tabParams(0));
        row.addView(mutedTab, tabParams(8));
        row.addView(keywordTab, tabParams(8));
        restyleTabs();
        scroll.addView(row, new FrameLayout.LayoutParams(-2, -1));
        return scroll;
    }

    private LinearLayout.LayoutParams tabParams(int leftMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(36));
        if (leftMarginDp > 0) lp.leftMargin = dp(leftMarginDp);
        return lp;
    }

    private TextView tabText(String label, final int tab) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(15 + theme.fontDelta);
        view.setTypeface(Fonts.comfortaa(activity, false));
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setPadding(dp(14), 0, dp(14), 0);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activeTab == tab) return;
                activeTab = tab;
                restyleTabs();
                users.clear();
                keywords.clear();
                nextCursor = "";
                loadError = false;
                loading = true;
                loadingMore = false;
                generation++;
                if (listView != null) {
                    listView.setAdapter(activeTab == 2 ? keywordAdapter : adapter);
                }
                if (adapter != null) adapter.notifyDataSetChanged();
                if (keywordAdapter != null) keywordAdapter.notifyDataSetChanged();
                rendering();
                load(false);
            }
        });
        return view;
    }

    private void restyleTabs() {
        if (blockedTab == null || mutedTab == null) return;
        styleTab(blockedTab, activeTab == 0);
        styleTab(mutedTab, activeTab == 1);
        if (keywordTab != null) styleTab(keywordTab, activeTab == 2);
        if (addKeywordBtn != null) {
            addKeywordBtn.setVisibility(activeTab == 2 ? View.VISIBLE : View.GONE);
            HarpyIcons.setColor(addKeywordBtn, theme.primary);
        }
    }

    private void styleTab(TextView tab, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? theme.alternateCard : theme.card);
        bg.setCornerRadius(dp(12));
        tab.setBackground(bg);
        tab.setTextColor(selected ? theme.primary : theme.text);
    }

    private void load(final boolean loadMore) {
        if (activeTab == 2) {
            if (!loadMore) loadKeywords();
            return;
        }
        if (destroyed || !HarpyBackend.isReady()) {
            loading = false;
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
        final boolean muted = activeTab == 1;
        rendering();
        BackendTypes.Callback<BackendTypes.PageResult<UserModel>> cb =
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
                                nextCursor = page.bottomCursor;
                                if (!loadMore) users.clear();
                                for (UserModel user : page.items) {
                                    if (user != null) users.add(user);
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
                                }
                                rendering();
                            }
                        });
                    }
                };
        if (muted) {
            HarpyBackend.get().users().fetchMutedUsers(loadMore ? nextCursor : null, cb);
        } else {
            HarpyBackend.get().users().fetchBlockedUsers(loadMore ? nextCursor : null, cb);
        }
    }

    private void loadKeywords() {
        if (destroyed) return;
        if (!HarpyBackend.isReady()) {
            loading = false;
            loadingMore = false;
            loadError = true;
            rendering();
            return;
        }
        generation++;
        loading = true;
        loadError = false;
        loadingMore = false;
        nextCursor = "";
        final int gen = generation;
        rendering();
        HarpyBackend.get().users().fetchMutedKeywords(
                new BackendTypes.Callback<List<BackendTypes.MutedKeyword>>() {
                    @Override
                    public void onSuccess(final List<BackendTypes.MutedKeyword> result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != generation) return;
                                loading = false;
                                loadError = false;
                                keywords.clear();
                                if (result != null) {
                                    for (BackendTypes.MutedKeyword item : result) {
                                        if (item != null) keywords.add(item);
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
                                loading = false;
                                keywords.clear();
                                loadError = true;
                                rendering();
                            }
                        });
                    }
                });
    }

    private void loadMore() {
        if (activeTab == 2) return;
        load(true);
    }

    private void rendering() {
        boolean isKeywords = activeTab == 2;
        int count = isKeywords ? keywords.size() : users.size();
        if (listView != null) {
            listView.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        }
        if (isKeywords) {
            if (keywordAdapter != null) keywordAdapter.notifyDataSetChanged();
        } else {
            if (adapter != null) adapter.notifyDataSetChanged();
        }
        if (loadingBox != null) {
            loadingBox.setVisibility(count == 0 && loading ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) {
            boolean empty = count == 0 && !loading && !loadError;
            emptyBox.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (emptyText != null) {
                String label;
                if (activeTab == 2) {
                    label = HarpyI18n.t("settings.no_muted_keywords", "no muted keywords");
                } else if (activeTab == 1) {
                    label = HarpyI18n.t("settings.no_muted_accounts", "no muted accounts");
                } else {
                    label = HarpyI18n.t("settings.no_blocked_accounts", "no blocked accounts");
                }
                emptyText.setText(label);
            }
        }
        if (errorView != null) {
            errorView.setVisibility(count == 0 && !loading && loadError
                    ? View.VISIBLE : View.GONE);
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
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(14), dp(12), dp(10), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(10);
            card.setLayoutParams(cp);

            ImageView avatar = new ImageView(activity);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable avBg = new GradientDrawable();
            avBg.setShape(GradientDrawable.OVAL);
            avBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
            avatar.setBackground(avBg);
            card.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
            if (user.avatarUrl != null && !user.avatarUrl.isEmpty()) {
                ImageLoader.load(user.avatarUrl, avatar);
            }

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
            tp.leftMargin = dp(12);
            card.addView(texts, tp);
            TextView name = new TextView(activity);
            name.setText(user.name != null && !user.name.isEmpty() ? user.name : user.screenName);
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
            texts.addView(handle);

            final TextView action = new TextView(activity);
            action.setText(activeTab == 1
                    ? HarpyI18n.t("profile.unmute", "unmute")
                    : HarpyI18n.t("profile.unblock", "unblock"));
            action.setTextSize(14);
            action.setTypeface(Fonts.comfortaa(activity, false));
            action.setTextColor(theme.primary);
            action.setPadding(dp(12), dp(8), dp(12), dp(8));
            GradientDrawable abg = new GradientDrawable();
            abg.setColor(theme.alternateCard);
            abg.setCornerRadius(dp(16));
            action.setBackground(abg);
            action.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (user.id == null || user.id.isEmpty()) return;
                    action.setEnabled(false);
                    action.setAlpha(0.5f);
                    final boolean unmute = activeTab == 1;
                    BackendTypes.Callback<Boolean> cb = new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean ok) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    users.remove(user);
                                    rendering();
                                    HarpyToast.show(activity, theme,
                                            unmute ? HarpyI18n.t("profile.unmuted", "unmuted")
                                                    : HarpyI18n.t("profile.unblocked", "unblocked"),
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
                                    action.setEnabled(true);
                                    action.setAlpha(1f);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                }
                            });
                        }
                    };
                    if (unmute) {
                        HarpyBackend.get().users().setMuting(user.id, false, cb);
                    } else {
                        HarpyBackend.get().users().setBlocking(user.id, false, cb);
                    }
                }
            });
            card.addView(action);

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TweetModel seed = new TweetModel();
                    seed.authorHandle = user.screenName != null ? user.screenName : "";
                    seed.authorName = user.name != null ? user.name : "";
                    seed.authorId = user.id != null ? user.id : "";
                    seed.avatarUrl = user.avatarUrl != null ? user.avatarUrl : "";
                    host.openAuthor(seed);
                }
            });
            return card;
        }
    }

    // ---- Muted keywords ----

    private final class KeywordAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return keywords.size();
        }

        @Override
        public BackendTypes.MutedKeyword getItem(int position) {
            return keywords.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final BackendTypes.MutedKeyword keyword = keywords.get(position);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(14), dp(12), dp(8), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(10);
            card.setLayoutParams(cp);

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView word = new TextView(activity);
            word.setText(keyword.keyword != null ? keyword.keyword : "");
            word.setTextSize(16 + theme.fontDelta);
            word.setTypeface(Fonts.comfortaaLight(activity));
            word.setTextColor(theme.text);
            word.setSingleLine(true);
            word.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(word);

            String sub = str(keyword.timeLeftDescription);
            if (sub.isEmpty()) {
                String duration = str(keyword.duration);
                if (!duration.isEmpty()) {
                    sub = HarpyI18n.tf("settings.muted_keyword_duration",
                            "duration: %s", durationLabel(duration));
                } else {
                    sub = HarpyI18n.t("settings.muted_keyword_forever", "forever");
                }
            }
            TextView subtitle = new TextView(activity);
            subtitle.setText(sub);
            subtitle.setTextSize(13 + theme.fontDelta);
            subtitle.setTypeface(Fonts.openSans(activity, false));
            subtitle.setTextColor(theme.subtext);
            subtitle.setSingleLine(true);
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(subtitle);

            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
            tp.leftMargin = dp(4);
            card.addView(texts, tp);

            ImageView delete = HarpyIcons.create(activity, HarpyIcons.Icon.DELETE,
                    dp(18), theme.error);
            delete.setPadding(dp(10), dp(10), dp(10), dp(10));
            delete.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
            HarpyA11y.button(delete, HarpyI18n.t("settings.delete_muted_keyword",
                    "delete muted keyword"));
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteKeyword(keyword);
                }
            });
            card.addView(delete, new LinearLayout.LayoutParams(dp(40), dp(40)));

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showEditKeywordDialog(keyword);
                }
            });
            return card;
        }
    }

    private void showCreateKeywordDialog() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        final EditText keywordInput = addKeywordFormField(form,
                HarpyI18n.t("settings.muted_keyword", "keyword"), "",
                HarpyI18n.t("settings.muted_keyword_hint", "word or phrase to mute"));
        final SurfaceChoices surfaces = new SurfaceChoices(DEFAULT_MUTE_SURFACES);
        surfaces.addTo(form);
        addFormLabel(form, HarpyI18n.t("settings.mute_options", "mute options"));
        final ChoiceGroup options = buildOptionsGroup(DEFAULT_MUTE_OPTIONS);
        options.addTo(form);
        addFormLabel(form, HarpyI18n.t("settings.mute_duration", "duration"));
        final ChoiceGroup duration = buildDurationGroup(DEFAULT_DURATION);
        duration.addTo(form);

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_muted_keyword_create")
                .title(HarpyI18n.t("settings.add_muted_keyword", "add muted keyword"))
                .view(form)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String keyword = keywordInput.getText().toString().trim();
                                if (keyword.isEmpty()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("settings.muted_keyword_required",
                                                    "keyword is required"), false);
                                    return;
                                }
                                createKeyword(keyword, surfaces.value(),
                                        options.value(), duration.value());
                            }
                        })
                .show();
    }

    private void showEditKeywordDialog(final BackendTypes.MutedKeyword keyword) {
        if (keyword == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        final SurfaceChoices surfaces = new SurfaceChoices(str(keyword.muteSurfaces));
        surfaces.addTo(form);
        addFormLabel(form, HarpyI18n.t("settings.mute_options", "mute options"));
        final ChoiceGroup options = buildOptionsGroup(str(keyword.muteOptions));
        options.addTo(form);
        addFormLabel(form, HarpyI18n.t("settings.mute_duration", "duration"));
        final ChoiceGroup duration = buildDurationGroup(str(keyword.duration));
        duration.addTo(form);

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_muted_keyword_edit")
                .title(HarpyI18n.t("settings.edit_muted_keyword", "edit muted keyword"))
                .message(keyword.keyword != null ? keyword.keyword : "")
                .view(form)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                updateKeyword(keyword.id, surfaces.value(),
                                        options.value(), "0", duration.value());
                            }
                        })
                .show();
    }

    private void addFormLabel(LinearLayout form, String labelText) {
        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextSize(12 + theme.fontDelta);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        if (form.getChildCount() > 0) lp.topMargin = dp(10);
        form.addView(label, lp);
    }

    private EditText addKeywordFormField(LinearLayout form, String labelText,
                                         String value, String hint) {
        addFormLabel(form, labelText);
        EditText edit = new EditText(activity);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT);
        edit.setTextSize(14);
        edit.setTypeface(Fonts.openSans(activity, false));
        edit.setHint(hint != null ? hint : "");
        if (value != null) edit.setText(value);
        edit.setSelection(edit.getText().length());
        HarpyInputs.styleField(activity, edit, theme, 12, true);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, -2);
        ep.topMargin = dp(4);
        form.addView(edit, ep);
        return edit;
    }

    private HarpySwitch buildChoiceSwitch(boolean checked) {
        HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(checked);
        toggle.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        return toggle;
    }

    private void addSwitchChoice(LinearLayout form, String labelText,
                                 final HarpySwitch toggle) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(10), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(10));
        row.setBackground(bg);
        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextSize(14 + theme.fontDelta);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.text);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(toggle, new LinearLayout.LayoutParams(-2, -2));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle.toggle();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(4);
        form.addView(row, lp);
    }

    private FrameLayout buildChoiceIndicator(boolean selected) {
        FrameLayout indicator = new FrameLayout(activity);
        indicator.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        paintChoiceIndicator(indicator, selected);
        return indicator;
    }

    private void paintChoiceIndicator(FrameLayout indicator, boolean selected) {
        indicator.removeAllViews();
        GradientDrawable outer = new GradientDrawable();
        outer.setShape(GradientDrawable.OVAL);
        outer.setColor(Color.TRANSPARENT);
        outer.setStroke(Math.max(1, dp(2)), selected ? theme.accent : theme.subtext);
        indicator.setBackground(outer);
        if (selected) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.accent);
            dot.setBackground(dotBg);
            indicator.addView(dot,
                    new FrameLayout.LayoutParams(dp(8), dp(8), Gravity.CENTER));
        }
    }

    private final class SurfaceChoices {
        final HarpySwitch homeSwitch;
        final HarpySwitch notificationsSwitch;
        final HarpySwitch repliesSwitch;
        final List<String> extras = new ArrayList<>();

        SurfaceChoices(String initial) {
            String raw = str(initial);
            boolean defaultAll = raw.isEmpty();
            boolean home = defaultAll;
            boolean notifications = defaultAll;
            boolean replies = defaultAll;
            if (!defaultAll) {
                String[] tokens = raw.split(",");
                for (int i = 0; i < tokens.length; i++) {
                    String token = tokens[i] != null ? tokens[i].trim() : "";
                    if (token.isEmpty()) continue;
                    if (SURFACE_HOME.equals(token)) {
                        home = true;
                    } else if (SURFACE_NOTIFICATIONS.equals(token)) {
                        notifications = true;
                    } else if (SURFACE_REPLIES.equals(token)) {
                        replies = true;
                    } else if (!SURFACE_NONE.equals(token) && !extras.contains(token)) {
                        extras.add(token);
                    }
                }
            }
            homeSwitch = buildChoiceSwitch(home);
            notificationsSwitch = buildChoiceSwitch(notifications);
            repliesSwitch = buildChoiceSwitch(replies);
        }

        void addTo(LinearLayout form) {
            addFormLabel(form, HarpyI18n.t("settings.mute_surfaces", "mute surfaces"));
            addSwitchChoice(form,
                    HarpyI18n.t("settings.mute_surface_home", "home timeline"),
                    homeSwitch);
            addSwitchChoice(form,
                    HarpyI18n.t("settings.mute_surface_notifications", "notifications"),
                    notificationsSwitch);
            addSwitchChoice(form,
                    HarpyI18n.t("settings.mute_surface_replies", "tweet replies"),
                    repliesSwitch);
        }

        String value() {
            StringBuilder out = new StringBuilder();
            if (homeSwitch.isChecked()) appendToken(out, SURFACE_HOME);
            if (notificationsSwitch.isChecked()) appendToken(out, SURFACE_NOTIFICATIONS);
            if (repliesSwitch.isChecked()) appendToken(out, SURFACE_REPLIES);
            for (int i = 0; i < extras.size(); i++) appendToken(out, extras.get(i));
            return out.length() > 0 ? out.toString() : SURFACE_NONE;
        }
    }

    private final class ChoiceGroup {
        final String[] values;
        final String[] labels;
        final List<FrameLayout> indicators = new ArrayList<>();
        final List<TextView> rowLabels = new ArrayList<>();
        String selected;

        ChoiceGroup(String[] values, String[] labels, String initial) {
            this.values = values;
            this.labels = labels;
            String current = initial != null ? initial : "";
            boolean found = false;
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(current)) {
                    found = true;
                    break;
                }
            }
            selected = found ? current : (values.length > 0 ? values[0] : "");
        }

        void addTo(LinearLayout form) {
            for (int i = 0; i < values.length; i++) {
                final int index = i;
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(10), dp(9), dp(10), dp(9));
                row.setMinimumHeight(dp(40));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(theme.alternateCard);
                bg.setCornerRadius(dp(10));
                row.setBackground(bg);
                boolean isSelected = values[i].equals(selected);
                FrameLayout indicator = buildChoiceIndicator(isSelected);
                row.addView(indicator, new LinearLayout.LayoutParams(dp(18), dp(18)));
                TextView label = new TextView(activity);
                label.setText(labels[i]);
                label.setTextSize(14 + theme.fontDelta);
                label.setTypeface(Fonts.openSans(activity, isSelected));
                label.setTextColor(isSelected ? theme.primary : theme.text);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
                tlp.leftMargin = dp(10);
                row.addView(label, tlp);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        selected = values[index];
                        restyle();
                    }
                });
                indicators.add(indicator);
                rowLabels.add(label);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.topMargin = dp(4);
                form.addView(row, rlp);
            }
        }

        void restyle() {
            for (int i = 0; i < values.length && i < indicators.size(); i++) {
                boolean active = values[i].equals(selected);
                paintChoiceIndicator(indicators.get(i), active);
                TextView label = rowLabels.get(i);
                label.setTextColor(active ? theme.primary : theme.text);
                label.setTypeface(Fonts.openSans(activity, active));
            }
        }

        String value() {
            return selected;
        }
    }

    private ChoiceGroup buildOptionsGroup(String initial) {
        List<String> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        values.add(OPTION_NONE);
        labels.add(HarpyI18n.t("settings.mute_option_none", "none"));
        values.add(OPTION_EXCLUDE_FOLLOWING);
        labels.add(HarpyI18n.t("settings.mute_option_exclude_following",
                "exclude accounts you follow"));
        values.add(OPTION_BASED_ON_PROFILE);
        labels.add(HarpyI18n.t("settings.mute_option_based_on_profile",
                "based on profile"));
        String current = str(initial);
        if (current.isEmpty()) current = OPTION_NONE;
        if (!values.contains(current)) {
            values.add(current);
            labels.add(current);
        }
        return new ChoiceGroup(values.toArray(new String[0]),
                labels.toArray(new String[0]), current);
    }

    private ChoiceGroup buildDurationGroup(String initial) {
        List<String> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        values.add("");
        labels.add(HarpyI18n.t("settings.mute_duration_forever", "forever"));
        values.add(DURATION_24H);
        labels.add(HarpyI18n.t("settings.mute_duration_24h", "24 hours"));
        values.add(DURATION_7D);
        labels.add(HarpyI18n.t("settings.mute_duration_7d", "7 days"));
        values.add(DURATION_30D);
        labels.add(HarpyI18n.t("settings.mute_duration_30d", "30 days"));
        String current = str(initial);
        if (!values.contains(current)) {
            values.add(current);
            labels.add(durationLabel(current));
        }
        return new ChoiceGroup(values.toArray(new String[0]),
                labels.toArray(new String[0]), current);
    }

    private String durationLabel(String value) {
        String v = str(value);
        if (v.isEmpty()) {
            return HarpyI18n.t("settings.mute_duration_forever", "forever");
        }
        if (DURATION_24H.equals(v)) {
            return HarpyI18n.t("settings.mute_duration_24h", "24 hours");
        }
        if (DURATION_7D.equals(v)) {
            return HarpyI18n.t("settings.mute_duration_7d", "7 days");
        }
        if (DURATION_30D.equals(v)) {
            return HarpyI18n.t("settings.mute_duration_30d", "30 days");
        }
        return v;
    }

    private static void appendToken(StringBuilder out, String token) {
        if (token == null || token.isEmpty()) return;
        if (out.length() > 0) out.append(',');
        out.append(token);
    }

    private void createKeyword(String keyword, String surfaces, String options,
                               String duration) {
        if (!HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("action.failed", "action failed"), false);
            return;
        }
        HarpyBackend.get().users().createMutedKeyword(keyword, surfaces, options, duration,
                keywordMutationCallback(HarpyI18n.t("settings.muted_keyword_created",
                        "muted keyword added")));
    }

    private void updateKeyword(String id, String surfaces, String options,
                               String validFrom, String duration) {
        if (id == null || id.isEmpty() || !HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("action.failed", "action failed"), false);
            return;
        }
        HarpyBackend.get().users().updateMutedKeyword(id, surfaces, options,
                validFrom, duration,
                keywordMutationCallback(HarpyI18n.t("settings.muted_keyword_updated",
                        "muted keyword updated")));
    }

    private void deleteKeyword(final BackendTypes.MutedKeyword keyword) {
        if (keyword == null || keyword.id == null || keyword.id.isEmpty()
                || !HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("action.failed", "action failed"), false);
            return;
        }
        HarpyBackend.get().users().deleteMutedKeyword(keyword.id,
                keywordMutationCallback(HarpyI18n.t("settings.muted_keyword_deleted",
                        "muted keyword deleted")));
    }

    private BackendTypes.Callback<Boolean> keywordMutationCallback(
            final String successMessage) {
        return new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(final Boolean ok) {
                if (destroyed) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        if (ok != null && !ok.booleanValue()) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("action.failed", "action failed"), false);
                            return;
                        }
                        HarpyToast.show(activity, theme, successMessage, false);
                        if (activeTab == 2) loadKeywords();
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
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("action.failed", "action failed"), false);
                    }
                });
            }
        };
    }

    private String str(String value) {
        return value != null ? value.trim() : "";
    }

    @Override
    public boolean onBackPressed() {
        host.onMuteBlockBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        restyleTabs();
        if (rootView == null) return;
        rectheme();
    }

    private void rectheme() {
        if (emptyText != null) emptyText.setTextColor(theme.subtext);
        if (errorView != null) errorView.applyTheme(theme);
        if (adapter != null) adapter.notifyDataSetChanged();
        if (keywordAdapter != null) keywordAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
