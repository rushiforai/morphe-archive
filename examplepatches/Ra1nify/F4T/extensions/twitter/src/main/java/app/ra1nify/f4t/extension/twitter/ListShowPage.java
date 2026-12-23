package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/**
 * Twitter Lists overview page (Harpy ListShowPage): owned & subscribed groups,
 * TwitterListCard rendering (no cover collage, no member count, no create button),
 * and honest empty state with Open in X fallback when no list stream is captured yet.
 */
final class ListShowPage implements HarpyPage {

    interface Host {
        void onListShowBack();

        void onListClick(String listId, String listName);

        void onListMembersFor(String listId, String listName);

        void onListSubscribersFor(String listId, String listName);

        void openListCreate();

        void openListEdit(String listId, String listName, String description, boolean isPrivate);
    }

    private static final String LISTS_URL = "https://twitter.com/i/lists";
    private static final long SKELETON_DELAY_MS = 1200L;
    private static final int TAB_YOURS = 0;
    private static final int TAB_SUGGESTED = 1;
    private static final int TAB_MEMBERSHIPS = 2;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String ownerHandle;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private View rootView;
    private LinearLayout headerHost;
    private LinearLayout column;
    private ScrollView stateScroll;
    private ListView listView;
    private ListsAdapter listsAdapter;
    private final List<Object> flatRows = new ArrayList<>();
    private final List<ListModel> ownedLists = new ArrayList<>();
    private final List<ListModel> subscribedLists = new ArrayList<>();
    private final List<ListModel> suggestedLists = new ArrayList<>();
    private final List<ListModel> membershipLists = new ArrayList<>();
    private String targetUserId = "";
    private final java.util.Map<String, Boolean> followingOverrides =
            new java.util.HashMap<>();
    private final java.util.Map<String, Boolean> muteOverrides =
            new java.util.HashMap<>();
    private boolean emptyState;
    private boolean loadError;
    private boolean loadingLists;
    private boolean transitionPosted;
    private boolean destroyed;
    private int activeTab = TAB_YOURS;
    private boolean suggestedLoaded;
    private boolean suggestedLoading;
    private boolean suggestedLoadingMore;
    private boolean suggestedError;
    private String suggestedCursor = "";
    private boolean membershipsLoaded;
    private boolean membershipsLoading;
    private boolean membershipsLoadingMore;
    private boolean membershipsError;
    private String membershipsCursor = "";

    private final Runnable transitionRunnable = new Runnable() {
        @Override
        public void run() {
            transitionPosted = false;
            if (destroyed) return;
            emptyState = true;
            if (column != null) buildContent();
        }
    };

    ListShowPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this(activity, host, theme, topInsetPx, null);
    }

    ListShowPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 String ownerHandle) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.ownerHandle = ownerHandle != null ? ownerHandle.trim() : "";
    }

    void setLists(List<ListModel> owned, List<ListModel> subscribed) {
        ownedLists.clear();
        subscribedLists.clear();
        if (owned != null) ownedLists.addAll(owned);
        if (subscribed != null) subscribedLists.addAll(subscribed);
        if (!ownedLists.isEmpty() || !subscribedLists.isEmpty()) {
            emptyState = true;
            handler.removeCallbacks(transitionRunnable);
        }
        if (column != null) buildContent();
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(topSpacer);

        headerHost = new LinearLayout(activity);
        headerHost.setOrientation(LinearLayout.VERTICAL);
        headerHost.setPadding(dp(16), 0, dp(16), dp(8));
        root.addView(headerHost, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout body = new FrameLayout(activity);
        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(dp(12));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setPadding(dp(16), 0, dp(16), dp(24));
        listView.setClipToPadding(false);
        listsAdapter = new ListsAdapter();
        listView.setAdapter(listsAdapter);
        listView.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                if (destroyed) return;
                if (activeTab == TAB_MEMBERSHIPS) {
                    if (membershipsLoading || membershipsLoadingMore) return;
                    if (membershipsCursor == null || membershipsCursor.isEmpty()) return;
                    if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
                        loadMemberships(membershipsCursor, true);
                    }
                    return;
                }
                if (activeTab != TAB_SUGGESTED || !ownerHandle.isEmpty()) return;
                if (suggestedLoading || suggestedLoadingMore) return;
                if (suggestedCursor == null || suggestedCursor.isEmpty()) return;
                if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
                    loadSuggestedLists(suggestedCursor, true);
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        stateScroll = new ScrollView(activity);
        column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), 0, dp(16), dp(24));
        stateScroll.addView(column, new ScrollView.LayoutParams(-1, -2));
        body.addView(stateScroll, new FrameLayout.LayoutParams(-1, -1));
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));

        buildContent();
        if (ownedLists.isEmpty() && subscribedLists.isEmpty()) {
            if (!fetchListsViaGraphql()) {
                scheduleTransition();
            }
        }
        rootView = root;
        return rootView;
    }

    private boolean fetchListsViaGraphql() {
        if (!HarpyBackend.isReady()) return false;
        loadingLists = true;
        UserModel target = !ownerHandle.isEmpty()
                ? HarpyAccount.getProfileForHandle(ownerHandle)
                : HarpyAccount.getCurrentUser();
        if (target != null && target.id != null && !target.id.isEmpty()) {
            targetUserId = target.id;
            fetchSubscribedListsForId(target.id,
                    !ownerHandle.isEmpty() ? ownerHandle : target.screenName);
            maybeLoadMemberships();
            return true;
        }
        String screenName = !ownerHandle.isEmpty()
                ? ownerHandle
                : (target != null ? target.screenName : "");
        if (screenName == null || screenName.isEmpty()) {
            loadingLists = false;
            if (activeTab == TAB_MEMBERSHIPS && membershipLists.isEmpty()) {
                membershipsError = true;
                membershipsLoaded = true;
                if (column != null) buildContent();
            }
            return false;
        }
        HarpyBackend.get().users().fetchByScreenName(screenName,
                new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(final UserModel resolved) {
                        if (destroyed) return;
                        if (resolved == null || resolved.id == null || resolved.id.isEmpty()) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loadingLists = false;
                                    loadError = true;
                                    emptyState = true;
                                    if (activeTab == TAB_MEMBERSHIPS) membershipsError = true;
                                    if (column != null) buildContent();
                                }
                            });
                            return;
                        }
                        HarpyAccount.cacheProfile(resolved);
                        String name = resolved.screenName != null ? resolved.screenName : "";
                        targetUserId = resolved.id;
                        fetchSubscribedListsForId(resolved.id, name);
                        maybeLoadMemberships();
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                loadingLists = false;
                                loadError = true;
                                emptyState = true;
                                if (activeTab == TAB_MEMBERSHIPS) membershipsError = true;
                                if (column != null) buildContent();
                            }
                        });
                    }
                });
        return true;
    }

    private void maybeLoadMemberships() {
        if (activeTab != TAB_MEMBERSHIPS || membershipsLoaded || membershipsLoading) return;
        if (targetUserId == null || targetUserId.isEmpty()) return;
        loadMemberships(null, false);
    }

    private void fetchSubscribedListsForId(String userId, final String ownerName) {
        if (HarpyBackend.get() == null) {
            loadingLists = false;
            return;
        }
        HarpyBackend.get().lists().fetchSubscribedListsForUser(userId, null,
                new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                loadingLists = false;
                                loadError = false;
                                List<ListModel> owned = new ArrayList<>();
                                List<ListModel> subscribed = new ArrayList<>();
                                if (page != null && page.items != null) {
                                    for (ListModel m : page.items) {
                                        if (m == null) continue;
                                        applyOverrides(m);
                                        boolean matchOwner = ownerName != null
                                                && !ownerName.isEmpty()
                                                && ownerName.equalsIgnoreCase(m.ownerHandle);
                                        if (m.isOwned || matchOwner) {
                                            owned.add(m);
                                        } else {
                                            Boolean override = m.id != null
                                                    ? followingOverrides.get(m.id) : null;
                                            if (override == null) m.following = true;
                                            subscribed.add(m);
                                        }
                                    }
                                }
                                emptyState = true;
                                setLists(owned, subscribed);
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
                                loadingLists = false;
                                loadError = true;
                                emptyState = true;
                                if (column != null) buildContent();
                            }
                        });
                    }
                });
    }

    private void buildContent() {
        if (headerHost != null) {
            headerHost.removeAllViews();
            headerHost.addView(buildHeader());
            headerHost.addView(buildTabsRow());
        }
        if (activeTab == TAB_SUGGESTED && ownerHandle.isEmpty()) {
            buildSuggestedContent();
            return;
        }
        if (activeTab == TAB_MEMBERSHIPS) {
            buildMembershipsContent();
            return;
        }

        if (ownedLists.isEmpty() && subscribedLists.isEmpty() && (loadError || !emptyState)) {
            if (listView != null) listView.setVisibility(View.GONE);
            if (stateScroll != null) stateScroll.setVisibility(View.VISIBLE);
            column.removeAllViews();
            if (loadError) {
                ErrorRetryView retry = new ErrorRetryView(activity, theme, null, new Runnable() {
                    @Override
                    public void run() {
                        loadError = false;
                        emptyState = false;
                        if (column != null) buildContent();
                        if (!fetchListsViaGraphql()) {
                            emptyState = true;
                            if (column != null) buildContent();
                        }
                    }
                });
                column.addView(retry, topMarginParams(24));
            } else {
                HarpySpinner spinner = new HarpySpinner(activity, theme);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(32), dp(32));
                sp.topMargin = dp(48);
                sp.gravity = Gravity.CENTER_HORIZONTAL;
                column.addView(spinner, sp);
            }
            return;
        }

        flatRows.clear();
        flatRows.add(HarpyI18n.t("lists.owned", "owned"));
        if (!ownedLists.isEmpty()) {
            flatRows.addAll(ownedLists);
        } else {
            flatRows.add(new EmptyHint(HarpyI18n.t("lists.no_owned", "no owned lists")));
        }
        flatRows.add(HarpyI18n.t("lists.subscribed", "subscribed"));
        if (!subscribedLists.isEmpty()) {
            flatRows.addAll(subscribedLists);
        } else {
            flatRows.add(new EmptyHint(HarpyI18n.t("lists.no_subscribed", "no subscribed lists")));
        }
        if (stateScroll != null) stateScroll.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.VISIBLE);
        if (listsAdapter != null) listsAdapter.notifyDataSetChanged();
    }

    private void buildMembershipsContent() {
        if (membershipLists.isEmpty() && (membershipsLoading || loadingLists)) {
            if (listView != null) listView.setVisibility(View.GONE);
            if (stateScroll != null) stateScroll.setVisibility(View.VISIBLE);
            if (column != null) {
                column.removeAllViews();
                HarpySpinner spinner = new HarpySpinner(activity, theme);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(32), dp(32));
                sp.topMargin = dp(48);
                sp.gravity = Gravity.CENTER_HORIZONTAL;
                column.addView(spinner, sp);
            }
            return;
        }
        if (membershipLists.isEmpty() && membershipsError) {
            if (listView != null) listView.setVisibility(View.GONE);
            if (stateScroll != null) stateScroll.setVisibility(View.VISIBLE);
            if (column != null) {
                column.removeAllViews();
                ErrorRetryView retry = new ErrorRetryView(activity, theme, null, new Runnable() {
                    @Override
                    public void run() {
                        membershipsError = false;
                        membershipsLoaded = false;
                        if (activeTab == TAB_MEMBERSHIPS) buildContent();
                        if (targetUserId != null && !targetUserId.isEmpty()) {
                            loadMemberships(null, false);
                        } else if (HarpyBackend.isReady() && !loadingLists) {
                            fetchListsViaGraphql();
                        }
                    }
                });
                column.addView(retry, topMarginParams(24));
            }
            return;
        }
        flatRows.clear();
        flatRows.add(HarpyI18n.t("lists.memberships", "memberships"));
        if (membershipLists.isEmpty()) {
            flatRows.add(new EmptyHint(HarpyI18n.t("lists.no_memberships",
                    "no list memberships")));
        } else {
            flatRows.addAll(membershipLists);
            if (membershipsLoadingMore) {
                flatRows.add(new EmptyHint(HarpyI18n.t("common.loading", "loading...")));
            }
        }
        if (stateScroll != null) stateScroll.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.VISIBLE);
        if (listsAdapter != null) listsAdapter.notifyDataSetChanged();
    }

    private void loadMemberships(final String cursor, final boolean append) {
        if (destroyed) return;
        final boolean isAppend = append && cursor != null && !cursor.isEmpty();
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null
                || targetUserId == null || targetUserId.isEmpty()) {
            membershipsLoading = false;
            membershipsLoadingMore = false;
            if (!isAppend) {
                membershipsError = true;
                membershipLists.clear();
                membershipsCursor = "";
                membershipsLoaded = true;
            }
            if (activeTab == TAB_MEMBERSHIPS) buildContent();
            return;
        }
        if (isAppend) {
            if (membershipsLoading || membershipsLoadingMore) return;
            membershipsLoadingMore = true;
        } else {
            if (membershipsLoading) return;
            membershipsLoading = true;
            membershipsError = false;
        }
        if (activeTab == TAB_MEMBERSHIPS) buildContent();
        HarpyBackend.get().lists().fetchListMemberships(targetUserId,
                isAppend ? cursor : null,
                new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                membershipsLoading = false;
                                membershipsLoadingMore = false;
                                membershipsError = false;
                                if (!isAppend) membershipLists.clear();
                                if (page != null && page.items != null) {
                                    for (ListModel m : page.items) {
                                        if (m == null || m.id == null || m.id.isEmpty()) continue;
                                        applyOverrides(m);
                                        boolean exists = false;
                                        for (ListModel existing : membershipLists) {
                                            if (existing != null && m.id.equals(existing.id)) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) membershipLists.add(m);
                                    }
                                    membershipsCursor = page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                } else {
                                    membershipsCursor = "";
                                }
                                membershipsLoaded = true;
                                if (activeTab == TAB_MEMBERSHIPS) buildContent();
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
                                membershipsLoading = false;
                                membershipsLoadingMore = false;
                                if (!isAppend) {
                                    membershipsError = true;
                                    membershipLists.clear();
                                    membershipsCursor = "";
                                    membershipsLoaded = true;
                                } else {
                                    membershipsCursor = "";
                                }
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("common.load_failed",
                                                "something went wrong")), false);
                                if (activeTab == TAB_MEMBERSHIPS) buildContent();
                            }
                        });
                    }
                });
    }

    private void buildSuggestedContent() {
        if (suggestedLoading && suggestedLists.isEmpty()) {
            if (listView != null) listView.setVisibility(View.GONE);
            if (stateScroll != null) stateScroll.setVisibility(View.VISIBLE);
            if (column != null) {
                column.removeAllViews();
                HarpySpinner spinner = new HarpySpinner(activity, theme);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(32), dp(32));
                sp.topMargin = dp(48);
                sp.gravity = Gravity.CENTER_HORIZONTAL;
                column.addView(spinner, sp);
            }
            return;
        }
        if (suggestedError && suggestedLists.isEmpty()) {
            if (listView != null) listView.setVisibility(View.GONE);
            if (stateScroll != null) stateScroll.setVisibility(View.VISIBLE);
            if (column != null) {
                column.removeAllViews();
                ErrorRetryView retry = new ErrorRetryView(activity, theme, null, new Runnable() {
                    @Override
                    public void run() {
                        suggestedError = false;
                        loadSuggestedLists(null, false);
                    }
                });
                column.addView(retry, topMarginParams(24));
            }
            return;
        }
        flatRows.clear();
        if (suggestedLists.isEmpty()) {
            flatRows.add(new EmptyHint(HarpyI18n.t("lists.no_suggested", "no suggested lists")));
        } else {
            flatRows.addAll(suggestedLists);
            if (suggestedLoadingMore) {
                flatRows.add(new EmptyHint(HarpyI18n.t("common.loading", "loading...")));
            }
        }
        if (stateScroll != null) stateScroll.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.VISIBLE);
        if (listsAdapter != null) listsAdapter.notifyDataSetChanged();
    }

    private void loadSuggestedLists(final String cursor, final boolean append) {
        if (destroyed) return;
        final boolean isAppend = append && cursor != null && !cursor.isEmpty();
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            suggestedLoading = false;
            suggestedLoadingMore = false;
            if (!isAppend) {
                suggestedError = true;
                suggestedLists.clear();
                suggestedCursor = "";
                suggestedLoaded = true;
            }
            if (activeTab == TAB_SUGGESTED && ownerHandle.isEmpty()) buildContent();
            return;
        }
        if (isAppend) {
            if (suggestedLoadingMore || suggestedLoading) return;
            suggestedLoadingMore = true;
        } else {
            if (suggestedLoading) return;
            suggestedLoading = true;
            suggestedError = false;
        }
        if (activeTab == TAB_SUGGESTED && ownerHandle.isEmpty()) buildContent();
        HarpyBackend.get().lists().fetchSuggestedLists(isAppend ? cursor : null,
                new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                suggestedLoading = false;
                                suggestedLoadingMore = false;
                                suggestedError = false;
                                if (!isAppend) suggestedLists.clear();
                                if (page != null && page.items != null) {
                                    for (ListModel m : page.items) {
                                        if (m == null || m.id == null || m.id.isEmpty()) continue;
                                        applyOverrides(m);
                                        boolean exists = false;
                                        for (ListModel existing : suggestedLists) {
                                            if (existing != null && m.id.equals(existing.id)) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) suggestedLists.add(m);
                                    }
                                    suggestedCursor = page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                } else {
                                    suggestedCursor = "";
                                }
                                suggestedLoaded = true;
                                if (activeTab == TAB_SUGGESTED && ownerHandle.isEmpty()) {
                                    buildContent();
                                }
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
                                suggestedLoading = false;
                                suggestedLoadingMore = false;
                                if (!isAppend) {
                                    suggestedError = true;
                                    suggestedLists.clear();
                                    suggestedCursor = "";
                                    suggestedLoaded = true;
                                } else {
                                    suggestedCursor = "";
                                }
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("common.load_failed",
                                                "something went wrong")), false);
                                if (activeTab == TAB_SUGGESTED && ownerHandle.isEmpty()) {
                                    buildContent();
                                }
                            }
                        });
                    }
                });
    }

    private void applyOverrides(ListModel list) {
        if (list == null || list.id == null) return;
        Boolean following = followingOverrides.get(list.id);
        if (following != null) list.following = following.booleanValue();
        Boolean muted = muteOverrides.get(list.id);
        if (muted != null) list.muted = muted.booleanValue();
    }

    private View buildTabsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
        rowLp.topMargin = dp(8);
        row.setLayoutParams(rowLp);
        TextView yours = buildTabButton(ownerHandle.isEmpty()
                ? HarpyI18n.t("lists.your_lists", "your lists")
                : HarpyI18n.t("lists.title", "lists"), TAB_YOURS);
        TextView memberships = buildTabButton(
                HarpyI18n.t("lists.memberships", "memberships"), TAB_MEMBERSHIPS);
        row.addView(yours, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams membershipsLp = new LinearLayout.LayoutParams(0, -2, 1f);
        membershipsLp.leftMargin = dp(8);
        row.addView(memberships, membershipsLp);
        if (ownerHandle.isEmpty()) {
            TextView suggested = buildTabButton(HarpyI18n.t("lists.suggested", "suggested"),
                    TAB_SUGGESTED);
            LinearLayout.LayoutParams suggestedLp = new LinearLayout.LayoutParams(0, -2, 1f);
            suggestedLp.leftMargin = dp(8);
            row.addView(suggested, suggestedLp);
        }
        return row;
    }

    private TextView buildTabButton(String label, final int tab) {
        final boolean selected = activeTab == tab;
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(15);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(Fonts.comfortaa(activity, selected));
        button.setTextColor(selected ? theme.primary : theme.subtext);
        button.setPadding(dp(12), dp(10), dp(12), dp(10));
        int bg = selected ? HarpyTheme.withAlpha(theme.primary, 0x22) : Color.TRANSPARENT;
        int stroke = selected ? theme.primary : theme.divider;
        button.setBackground(HarpyButtons.rippleSurface(activity, theme, bg, stroke,
                dp(1), 12, HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        HarpyA11y.tab(button, label, selected);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(tab);
            }
        });
        return button;
    }

    private void selectTab(int tab) {
        if (activeTab == tab) return;
        activeTab = tab;
        if (activeTab == TAB_SUGGESTED && ownerHandle.isEmpty()
                && !suggestedLoaded && !suggestedLoading) {
            loadSuggestedLists(null, false);
        } else if (activeTab == TAB_MEMBERSHIPS && !membershipsLoaded
                && !membershipsLoading) {
            if (targetUserId != null && !targetUserId.isEmpty()) {
                loadMemberships(null, false);
                return;
            }
            if (HarpyBackend.isReady() && !loadingLists) {
                fetchListsViaGraphql();
            } else if (!loadingLists) {
                membershipsError = true;
                membershipsLoaded = true;
            }
            buildContent();
        } else {
            buildContent();
        }
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);

        ImageView back = HarpyIcons.create(
                activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onListShowBack();
            }
        });
        header.addView(back, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        TextView title = new TextView(activity);
        title.setText(ownerHandle.isEmpty()
                ? HarpyI18n.t("lists.title", "lists")
                : HarpyI18n.tf("lists.user_lists", "@%s's lists", ownerHandle));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        tp.leftMargin = dp(48);
        tp.rightMargin = dp(48);
        header.addView(title, tp);

        if (ownerHandle.isEmpty()) {
            ImageView add = HarpyIcons.create(
                    activity, HarpyIcons.Icon.PLUS, dp(20), theme.text);
            add.setPadding(dp(10), dp(10), dp(10), dp(10));
            add.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
            HarpyA11y.button(add, HarpyI18n.t("lists.new", "new list"));
            add.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openListCreate();
                }
            });
            header.addView(add, new FrameLayout.LayoutParams(dp(40), dp(40),
                    Gravity.CENTER_VERTICAL | Gravity.END));
        }
        return header;
    }

    private TextView buildGroupHeader(String label) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(20 + theme.fontDelta);
        view.setTypeface(Fonts.comfortaaLight(activity));
        view.setTextColor(theme.text);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), dp(16), dp(16), dp(8));
        return view;
    }

    private void addListCards(List<ListModel> lists, boolean suggested) {
        for (int i = 0; i < lists.size(); i++) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) params.topMargin = dp(16);
            ListModel list = lists.get(i);
            column.addView(buildListCard(list, suggested, isCurrentUserOwned(list)), params);
        }
    }

    private View buildListCard(final ListModel list, final boolean suggested,
                               final boolean selfOwned) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        // Layout A: 48dp rounded square cover thumbnail (custom banner -> default banner -> icon).
        int thumbSize = dp(48);
        FrameLayout thumbWrap = new FrameLayout(activity);
        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x26));
        thumbBg.setCornerRadius(dp(10));
        thumbWrap.setBackground(thumbBg);
        if (Build.VERSION.SDK_INT >= 21) {
            thumbWrap.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(10));
                }
            });
            thumbWrap.setClipToOutline(true);
        }
        if (list.bannerUrl != null && !list.bannerUrl.isEmpty()) {
            ImageView banner = new ImageView(activity);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumbWrap.addView(banner, new FrameLayout.LayoutParams(-1, -1));
            ImageLoader.load(list.bannerUrl, banner);
        } else {
            ImageView icon = HarpyIcons.create(
                    activity, HarpyIcons.Icon.LIST_BULLET, dp(22), theme.accent);
            FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(22), dp(22));
            ip.gravity = Gravity.CENTER;
            thumbWrap.addView(icon, ip);
        }
        card.addView(thumbWrap, new LinearLayout.LayoutParams(thumbSize, thumbSize));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);

        LinearLayout titleRow = new LinearLayout(activity);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        if (list.isPrivate) {
            ImageView priv = HarpyIcons.create(
                    activity, HarpyIcons.Icon.LOCK, dp(15), theme.accent);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(dp(15), dp(15));
            pp.rightMargin = dp(6);
            titleRow.addView(priv, pp);
        }

        TextView name = new TextView(activity);
        name.setText(list.name != null ? list.name : "");
        name.setTextSize(16 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaaLight(activity));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));
        info.addView(titleRow, new LinearLayout.LayoutParams(-1, -2));

        if (list.description != null && !list.description.isEmpty()) {
            TextView desc = new TextView(activity);
            desc.setText(list.description);
            desc.setTextSize(14 + theme.fontDelta);
            desc.setTypeface(Fonts.openSans(activity, false));
            desc.setTextColor(theme.subtext);
            desc.setMaxLines(1);
            desc.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(-1, -2);
            dpParams.topMargin = dp(4);
            info.addView(desc, dpParams);
        }

        StringBuilder meta = new StringBuilder();
        if (list.ownerHandle != null && !list.ownerHandle.isEmpty()) {
            meta.append("@").append(list.ownerHandle);
        }
        if (list.memberCount >= 0) {
            if (meta.length() > 0) meta.append(" \u00B7 ");
            meta.append(HarpyI18n.tf("lists.members_count", "%d members",
                    Integer.valueOf(list.memberCount)));
        }
        if (meta.length() > 0) {
            TextView owner = new TextView(activity);
            owner.setText(meta.toString());
            owner.setTextSize(13);
            owner.setTypeface(Fonts.openSans(activity, false));
            owner.setTextColor(theme.accent);
            owner.setSingleLine(true);
            owner.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1, -2);
            op.topMargin = dp(4);
            info.addView(owner, op);
        }

        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, -2, 1f);
        infoLp.leftMargin = dp(12);
        card.addView(info, infoLp);

        if (suggested) {
            final TextView actionBtn = new TextView(activity);
            final boolean following = list.following;
            actionBtn.setText(following
                    ? HarpyI18n.t("lists.unsubscribe", "unsubscribe")
                    : HarpyI18n.t("lists.subscribe", "subscribe"));
            actionBtn.setTextSize(13);
            actionBtn.setTypeface(Fonts.comfortaa(activity, false));
            actionBtn.setTextColor(following ? theme.subtext : theme.onPrimary);
            actionBtn.setGravity(Gravity.CENTER);
            actionBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
            actionBtn.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    following ? Color.TRANSPARENT : theme.accent,
                    following ? theme.divider : 0,
                    following ? dp(1) : 0, 12,
                    HarpyTheme.withAlpha(following ? theme.secondary : theme.onPrimary, 0x24)));
            actionBtn.setClickable(true);
            HarpyA11y.button(actionBtn, actionBtn.getText());
            actionBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("common.load_failed", "something went wrong"), false);
                        return;
                    }
                    if (list.id == null || list.id.isEmpty()) return;
                    final boolean target = !list.following;
                    actionBtn.setEnabled(false);
                    actionBtn.setAlpha(0.6f);
                    HarpyBackend.get().lists().setListSubscribed(list.id, target,
                            new BackendTypes.Callback<Boolean>() {
                                @Override
                                public void onSuccess(final Boolean ok) {
                                    if (destroyed) return;
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (destroyed) return;
                                            if (ok != null && !ok.booleanValue()) {
                                                actionBtn.setEnabled(true);
                                                actionBtn.setAlpha(1f);
                                                HarpyToast.show(activity, theme,
                                                        HarpyI18n.t("action.failed",
                                                                "action failed"), false);
                                                return;
                                            }
                                            list.following = target;
                                            if (list.id != null) {
                                                followingOverrides.put(list.id,
                                                        Boolean.valueOf(target));
                                            }
                                            HarpyToast.show(activity, theme, target
                                                    ? HarpyI18n.t("lists.subscribed_toast",
                                                            "subscribed")
                                                    : HarpyI18n.t("lists.unsubscribed_toast",
                                                            "unsubscribed"), false);
                                            loadSuggestedLists(null, false);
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
                                            actionBtn.setEnabled(true);
                                            actionBtn.setAlpha(1f);
                                            HarpyToast.show(activity, theme,
                                                    errorText(err, HarpyI18n.t("action.failed",
                                                            "action failed")), false);
                                        }
                                    });
                                }
                            });
                }
            });
            LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-2, -2);
            al.leftMargin = dp(8);
            card.addView(actionBtn, al);
        } else {
            ImageView more = HarpyIcons.create(
                    activity, HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(18), theme.subtext);
            more.setPadding(dp(8), dp(8), dp(8), dp(8));
            more.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
            HarpyA11y.button(more, HarpyI18n.t("action.more", "more actions"));
            LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(34), dp(34));
            mp.leftMargin = dp(4);
            more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showRowMenu(v, list, selfOwned);
                }
            });
            card.addView(more, mp);
        }

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onListClick(list.id, list.name);
            }
        });
        if (!suggested) {
            card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showRowMenu(v, list, selfOwned);
                    return true;
                }
            });
        }
        return card;
    }

    private boolean isCurrentUserOwned(ListModel list) {
        if (list == null) return false;
        if (ownerHandle.isEmpty()) {
            return list.isOwned || ownedLists.contains(list);
        }
        UserModel current = HarpyAccount.getCurrentUser();
        boolean viewingSelf = current != null && current.screenName != null
                && !current.screenName.isEmpty()
                && ownerHandle.equalsIgnoreCase(current.screenName);
        return viewingSelf && (list.isOwned || ownedLists.contains(list));
    }

    private void showRowMenu(View anchor, final ListModel list, final boolean selfOwned) {
        if (anchor == null || list == null) return;
        List<HarpyMenu.Item> items = new ArrayList<>();
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.LIST_BULLET,
                HarpyI18n.t("lists.open", "open"), false, false, new Runnable() {
            @Override
            public void run() {
                host.onListClick(list.id, list.name);
            }
        }));
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("lists.members", "members"), false, false, new Runnable() {
            @Override
            public void run() {
                host.onListMembersFor(list.id, list.name);
            }
        }));
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("lists.subscribers", "subscribers"), false, false, new Runnable() {
            @Override
            public void run() {
                host.onListSubscribersFor(list.id, list.name);
            }
        }));
        if (selfOwned) {
            items.add(new HarpyMenu.Item(HarpyIcons.Icon.EDIT,
                    HarpyI18n.t("common.edit", "edit"), false, false, new Runnable() {
                @Override
                public void run() {
                    host.openListEdit(list.id, list.name, list.description, list.isPrivate);
                }
            }));
        }
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.SLIDERS,
                list.muted
                        ? HarpyI18n.t("lists.unmute", "unmute notifications")
                        : HarpyI18n.t("lists.mute", "mute notifications"),
                false, false, new Runnable() {
            @Override
            public void run() {
                toggleMute(list);
            }
        }));
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.CHECK,
                list.following
                        ? HarpyI18n.t("lists.unsubscribe", "unsubscribe")
                        : HarpyI18n.t("lists.subscribe", "subscribe"),
                false, false, new Runnable() {
            @Override
            public void run() {
                toggleSubscribed(list);
            }
        }));
        if (selfOwned) {
            items.add(new HarpyMenu.Item(HarpyIcons.Icon.DELETE,
                    HarpyI18n.t("common.delete", "delete"), false, true, new Runnable() {
                @Override
                public void run() {
                    confirmDelete(list);
                }
            }));
        }
        HarpyMenu.show(anchor, theme, items);
    }

    private void toggleMute(final ListModel list) {
        if (list == null || list.id == null || list.id.isEmpty()) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        final boolean target = !list.muted;
        HarpyBackend.get().lists().setListMuted(list.id, target,
                new BackendTypes.Callback<Boolean>() {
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
                                list.muted = target;
                                if (list.id != null) {
                                    muteOverrides.put(list.id, Boolean.valueOf(target));
                                }
                                HarpyToast.show(activity, theme, target
                                        ? HarpyI18n.t("lists.muted_toast",
                                                "notifications muted")
                                        : HarpyI18n.t("lists.unmuted_toast",
                                                "notifications unmuted"), false);
                                if (column != null) buildContent();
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
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("action.failed",
                                                "action failed")), false);
                            }
                        });
                    }
                });
    }

    private void toggleSubscribed(final ListModel list) {
        if (list == null || list.id == null || list.id.isEmpty()) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        final boolean target = !list.following;
        HarpyBackend.get().lists().setListSubscribed(list.id, target,
                new BackendTypes.Callback<Boolean>() {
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
                                list.following = target;
                                if (list.id != null) {
                                    followingOverrides.put(list.id, Boolean.valueOf(target));
                                }
                                HarpyToast.show(activity, theme, target
                                        ? HarpyI18n.t("lists.subscribed_toast", "subscribed")
                                        : HarpyI18n.t("lists.unsubscribed_toast",
                                                "unsubscribed"), false);
                                if (column != null) buildContent();
                                if (HarpyBackend.isReady() && !loadingLists) {
                                    fetchListsViaGraphql();
                                }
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
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("action.failed",
                                                "action failed")), false);
                            }
                        });
                    }
                });
    }

    private void confirmDelete(final ListModel list) {
        if (list == null || list.id == null || list.id.isEmpty()) return;
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("lists.delete_title", "delete list?"))
                .message(HarpyI18n.tf("lists.delete_message_named",
                        "delete \"%s\"? this cannot be undone",
                        list.name != null ? list.name : ""))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.delete", "delete"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                deleteList(list);
                            }
                        })
                .show();
    }

    private void deleteList(final ListModel list) {
        if (list == null || list.id == null || list.id.isEmpty()) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        HarpyBackend.get().lists().deleteList(list.id,
                new BackendTypes.Callback<Boolean>() {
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
                                ownedLists.remove(list);
                                subscribedLists.remove(list);
                                suggestedLists.remove(list);
                                membershipLists.remove(list);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("lists.deleted", "list deleted"), false);
                                if (column != null) buildContent();
                                if (HarpyBackend.isReady() && !loadingLists) {
                                    fetchListsViaGraphql();
                                }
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
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("action.failed",
                                                "action failed")), false);
                            }
                        });
                    }
                });
    }

    private String errorText(BackendTypes.Error err, String fallback) {
        if (err != null && err.message != null && !err.message.trim().isEmpty()) {
            return err.message;
        }
        return fallback;
    }

    private void addSkeletonCards() {
        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) params.topMargin = dp(16);
            column.addView(buildSkeletonCard(), params);
        }
    }

    private View buildSkeletonCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        View square = new View(activity);
        square.setBackground(Shimmer.create(theme, dp(8)));
        card.addView(square, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout bars = new LinearLayout(activity);
        bars.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams barsParams = new LinearLayout.LayoutParams(0, -2, 1f);
        barsParams.leftMargin = dp(8);
        card.addView(bars, barsParams);

        bars.addView(buildShimmerBar(0.6f), new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(-1, -2);
        secondParams.topMargin = dp(8);
        bars.addView(buildShimmerBar(0.4f), secondParams);
        return card;
    }

    private View buildShimmerBar(float fraction) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int barHeight = dp(15);

        View fill = new View(activity);
        fill.setBackground(Shimmer.create(theme, dp(7)));
        row.addView(fill, new LinearLayout.LayoutParams(0, barHeight, fraction));

        View filler = new View(activity);
        row.addView(filler, new LinearLayout.LayoutParams(0, barHeight, 1f - fraction));
        return row;
    }

    private TextView buildEmptyMessage() {
        TextView view = new TextView(activity);
        view.setText(HarpyI18n.t("lists.empty", "no lists exist"));
        view.setTextSize(16);
        view.setTypeface(Fonts.openSans(activity, false));
        view.setTextColor(theme.subtext);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), 0, dp(16), dp(8));
        return view;
    }

    private View buildOpenButton() {
        TextView button = new TextView(activity);
        button.setText(HarpyI18n.t("common.open_in_x", "open in X"));
        button.setTextSize(14);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.onPrimary);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(18), dp(10), dp(18), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(16));
        button.setBackground(bg);
        final String targetUrl = ownerHandle.isEmpty()
                ? LISTS_URL : "https://twitter.com/" + ownerHandle + "/lists";
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openUrl(activity, targetUrl);
            }
        });
        return button;
    }

    private LinearLayout.LayoutParams openButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.topMargin = dp(16);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        return params;
    }

    private void scheduleTransition() {
        if (transitionPosted) return;
        transitionPosted = true;
        handler.postDelayed(transitionRunnable, SKELETON_DELAY_MS);
    }

    @Override
    public void onShow() {
        if (destroyed || rootView == null) return;
        if (HarpyBackend.isReady() && !loadingLists) {
            fetchListsViaGraphql();
        }
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (column == null) return;
        buildContent();
    }

    @Override
    public boolean onBackPressed() {
        host.onListShowBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        handler.removeCallbacks(transitionRunnable);
        transitionPosted = false;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private static final class EmptyHint {
        final String text;

        EmptyHint(String text) {
            this.text = text;
        }
    }

    private final class ListsAdapter extends BaseAdapter {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_CARD = 1;
        private static final int TYPE_EMPTY = 2;

        @Override
        public int getViewTypeCount() {
            return 3;
        }

        @Override
        public int getItemViewType(int position) {
            Object item = flatRows.get(position);
            if (item instanceof String) return TYPE_HEADER;
            if (item instanceof EmptyHint) return TYPE_EMPTY;
            return TYPE_CARD;
        }

        @Override
        public int getCount() {
            return flatRows.size();
        }

        @Override
        public Object getItem(int position) {
            return flatRows.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Object item = flatRows.get(position);
            if (item instanceof String) {
                TextView header = convertView instanceof TextView
                        ? (TextView) convertView : buildGroupHeader((String) item);
                header.setText((String) item);
                header.setTextColor(theme.text);
                return header;
            }
            if (item instanceof EmptyHint) {
                TextView hint;
                if (convertView instanceof TextView) {
                    hint = (TextView) convertView;
                } else {
                    hint = new TextView(activity);
                    hint.setTextSize(14 + theme.fontDelta);
                    hint.setTypeface(Fonts.openSans(activity, false));
                    hint.setGravity(Gravity.CENTER);
                    hint.setPadding(dp(16), dp(12), dp(16), dp(20));
                }
                hint.setText(((EmptyHint) item).text);
                hint.setTextColor(theme.subtext);
                return hint;
            }
            ListModel list = (ListModel) item;
            boolean suggested = activeTab == TAB_SUGGESTED && ownerHandle.isEmpty();
            return buildListCard(list, suggested, isCurrentUserOwned(list));
        }
    }
}
