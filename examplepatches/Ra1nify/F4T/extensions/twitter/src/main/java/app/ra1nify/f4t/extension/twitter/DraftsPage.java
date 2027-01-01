package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Drafts hub with local drafts, server drafts, and scheduled posts. */
final class DraftsPage implements HarpyPage {

    interface Host {
        void onDraftsBack();

        void openComposeFromLocalDraft(String draftId);

        void openComposeWithText(String text, long replyToId, String quoteUrl,
                                 String serverDraftId);

        void openComposeForScheduled(String scheduledId, String text, long executeAtMs,
                                     java.util.List<String> mediaIds,
                                     long replyToTweetId, String quoteUrl);
    }

    private static final int TAB_LOCAL = 0;
    private static final int TAB_SERVER = 1;
    private static final int TAB_SCHEDULED = 2;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private LinearLayout rootView;
    private ImageView backView;
    private TextView titleView;
    private TextView localTab;
    private TextView serverTab;
    private TextView scheduledTab;
    private ListView listView;
    private DraftAdapter adapter;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private TextView emptyText;
    private TextView emptyHint;
    private ErrorRetryView errorView;

    private final List<DraftStore.LocalDraft> localDrafts = new ArrayList<>();
    private final List<BackendTypes.DraftPostItem> serverDrafts = new ArrayList<>();
    private final List<BackendTypes.ScheduledPostItem> scheduledPosts = new ArrayList<>();
    private final Set<String> savingLocalDrafts = new HashSet<>();
    private String deletingServerId = "";
    private String deletingScheduledId = "";
    private int activeTab = TAB_LOCAL;
    private boolean loading;
    private boolean loadError;
    private String lastErrorDetail = "";
    private int generation;
    private boolean destroyed;
    private boolean shownOnce;

    DraftsPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;
        shownOnce = false;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        root.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));
        root.addView(buildTabs(), new LinearLayout.LayoutParams(-1, -2));
        root.addView(buildBody(), new LinearLayout.LayoutParams(-1, 0, 1f));

        rootView = root;
        loadActive(false);
        return rootView;
    }

    private View buildHeader() {
        HarpyPageHeader.Parts parts = HarpyPageHeader.build(
                activity, theme,
                HarpyI18n.t("drawer.drafts_scheduled", "Drafts & scheduled"),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onDraftsBack();
                    }
                });
        backView = parts.backView;
        titleView = parts.titleView;
        titleView.setTextSize(20 + theme.fontDelta);
        return parts.root;
    }

    private View buildTabs() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(4), dp(16), dp(8));

        localTab = createTab(HarpyI18n.t("drafts.tab_local", "Local"), TAB_LOCAL);
        serverTab = createTab(HarpyI18n.t("drafts.tab_server", "Drafts"), TAB_SERVER);
        scheduledTab = createTab(HarpyI18n.t("drafts.tab_scheduled", "Scheduled"),
                TAB_SCHEDULED);

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(36), 1f);
        row.addView(localTab, lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp(36), 1f);
        lp2.leftMargin = dp(8);
        row.addView(serverTab, lp2);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, dp(36), 1f);
        lp3.leftMargin = dp(8);
        row.addView(scheduledTab, lp3);

        restyleTabs();
        return row;
    }

    private TextView createTab(String label, final int tab) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(14 + theme.fontDelta);
        view.setTypeface(Fonts.comfortaa(activity, false));
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(tab);
            }
        });
        return view;
    }

    private void restyleTabs() {
        styleTab(localTab, TAB_LOCAL);
        styleTab(serverTab, TAB_SERVER);
        styleTab(scheduledTab, TAB_SCHEDULED);
    }

    private void styleTab(TextView tab, int tabIndex) {
        if (tab == null) return;
        boolean selected = activeTab == tabIndex;
        String label = tab.getText() != null ? tab.getText().toString() : "";
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? theme.alternateCard : theme.card);
        bg.setCornerRadius(dp(16));
        tab.setBackground(bg);
        tab.setTextColor(selected ? theme.primary : theme.text);
        tab.setTextSize(14 + theme.fontDelta);
        HarpyA11y.tab(tab, label, selected);
    }

    private void selectTab(int tab) {
        if (tab == activeTab || destroyed) return;
        activeTab = tab;
        restyleTabs();
        loadError = false;
        loading = false;
        if (tab == TAB_SERVER) {
            serverDrafts.clear();
        } else if (tab == TAB_SCHEDULED) {
            scheduledPosts.clear();
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        loadActive(false);
    }

    private View buildBody() {
        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(dp(10));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setPadding(dp(16), dp(8), dp(16), dp(24));
        listView.setClipToPadding(false);
        adapter = new DraftAdapter();
        listView.setAdapter(adapter);
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(8), dp(16), dp(24));
        populateLoadingBox();
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(24), dp(24), dp(24), dp(24));
        emptyText = new TextView(activity);
        emptyText.setTextSize(18 + theme.fontDelta);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyText, new LinearLayout.LayoutParams(-1, -2));
        emptyHint = new TextView(activity);
        emptyHint.setTextSize(13 + theme.fontDelta);
        emptyHint.setTypeface(Fonts.openSans(activity, false));
        emptyHint.setTextColor(theme.subtext);
        emptyHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = dp(8);
        emptyBox.addView(emptyHint, hintParams);
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                if (destroyed) return;
                loadError = false;
                loadActive(false);
            }
        });
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));
        return body;
    }

    private void populateLoadingBox() {
        if (loadingBox == null) return;
        loadingBox.removeAllViews();
        for (int i = 0; i < 5; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
    }

    // ---- loading ----

    @Override
    public void onShow() {
        if (rootView == null) return;
        if (!shownOnce) {
            shownOnce = true;
            return;
        }
        loadActive(false);
    }

    private void loadActive(boolean clearList) {
        if (destroyed) return;
        if (activeTab == TAB_LOCAL) {
            loadLocal();
        } else if (activeTab == TAB_SERVER) {
            loadServer(clearList);
        } else {
            loadScheduled(clearList);
        }
    }

    private void loadLocal() {
        generation++;
        loading = false;
        loadError = false;
        localDrafts.clear();
        List<DraftStore.LocalDraft> loaded = DraftStore.list(activity);
        if (loaded != null) {
            for (DraftStore.LocalDraft draft : loaded) {
                if (draft != null) localDrafts.add(draft);
            }
        }
        rendering();
    }

    private void loadServer(final boolean clearList) {
        if (destroyed) return;
        final int gen = ++generation;
        if (clearList) serverDrafts.clear();
        loading = true;
        loadError = false;
        if (adapter != null) adapter.notifyDataSetChanged();
        rendering();
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            loading = false;
            loadError = true;
            rendering();
            return;
        }
        try {
            HarpyBackend.get().compose().fetchDraftPosts(
                    new BackendTypes.Callback<List<BackendTypes.DraftPostItem>>() {
                        @Override
                        public void onSuccess(final List<BackendTypes.DraftPostItem> items) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (gen != generation) return;
                                    loadError = false;
                                    serverDrafts.clear();
                                    if (items != null) {
                                        for (BackendTypes.DraftPostItem item : items) {
                                            if (item != null) serverDrafts.add(item);
                                        }
                                    }
                                    // Merge drafts created on other devices.
                                    try {
                                        HarpyBackend.get().compose().fetchUnsyncedDrafts(
                                                new BackendTypes.Callback<List<BackendTypes.DraftPostItem>>() {
                                                    @Override
                                                    public void onSuccess(
                                                            final List<BackendTypes.DraftPostItem> unsynced) {
                                                        postUi(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (gen != generation) return;
                                                                loading = false;
                                                                mergeUnsyncedDrafts(unsynced);
                                                                rendering();
                                                            }
                                                        });
                                                    }

                                                    @Override
                                                    public void onError(
                                                            BackendTypes.Error error) {
                                                        postUi(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (gen != generation) return;
                                                                loading = false;
                                                                rendering();
                                                            }
                                                        });
                                                    }
                                                });
                                    } catch (Throwable ignored) {
                                        loading = false;
                                        rendering();
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (gen != generation) return;
                                    loading = false;
                                    loadError = true;
                                    lastErrorDetail = ErrorRetryView.formatError("DraftsPage", error);
                                    rendering();
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            loading = false;
            loadError = true;
            rendering();
        }
    }

    private void mergeUnsyncedDrafts(List<BackendTypes.DraftPostItem> unsynced) {
        if (unsynced == null || unsynced.isEmpty()) return;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (BackendTypes.DraftPostItem item : serverDrafts) {
            seen.add(draftKey(item));
        }
        for (BackendTypes.DraftPostItem item : unsynced) {
            if (item != null && seen.add(draftKey(item))) {
                serverDrafts.add(item);
            }
        }
    }

    private String draftKey(BackendTypes.DraftPostItem item) {
        if (item == null) return "";
        if (item.restId != null && !item.restId.isEmpty()) return "r:" + item.restId;
        if (item.id != null && !item.id.isEmpty()) return "i:" + item.id;
        return "t:" + (item.text != null ? item.text : "") + "@" + item.createdAtMs;
    }

    private void loadScheduled(final boolean clearList) {
        if (destroyed) return;
        final int gen = ++generation;
        if (clearList) scheduledPosts.clear();
        loading = true;
        loadError = false;
        if (adapter != null) adapter.notifyDataSetChanged();
        rendering();
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            loading = false;
            loadError = true;
            rendering();
            return;
        }
        try {
            HarpyBackend.get().compose().fetchScheduledPosts(
                    new BackendTypes.Callback<List<BackendTypes.ScheduledPostItem>>() {
                        @Override
                        public void onSuccess(final List<BackendTypes.ScheduledPostItem> items) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (gen != generation) return;
                                    loading = false;
                                    loadError = false;
                                    scheduledPosts.clear();
                                    if (items != null) {
                                        for (BackendTypes.ScheduledPostItem item : items) {
                                            if (item != null) scheduledPosts.add(item);
                                        }
                                    }
                                    rendering();
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (gen != generation) return;
                                    loading = false;
                                    loadError = true;
                                    lastErrorDetail = ErrorRetryView.formatError("DraftsPage", error);
                                    rendering();
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            loading = false;
            loadError = true;
            rendering();
        }
    }

    private void rendering() {
        int count = activeCount();
        boolean hasItems = count > 0;
        boolean showLoading = !hasItems && loading && activeTab != TAB_LOCAL;
        boolean showError = !hasItems && !loading && loadError;
        boolean showEmpty = !hasItems && !loading && !loadError;

        if (emptyText != null) {
            if (activeTab == TAB_LOCAL) {
                emptyText.setText(HarpyI18n.t("drafts.no_local", "no local drafts"));
            } else if (activeTab == TAB_SERVER) {
                emptyText.setText(HarpyI18n.t("drafts.no_server", "no drafts on server"));
            } else {
                emptyText.setText(HarpyI18n.t("drafts.no_scheduled", "no scheduled posts"));
            }
        }
        if (emptyHint != null) {
            if (activeTab == TAB_LOCAL) {
                emptyHint.setText(HarpyI18n.t("drafts.no_local_hint",
                        "save a draft from the composer to see it here"));
            } else if (activeTab == TAB_SERVER) {
                emptyHint.setText(HarpyI18n.t("drafts.no_server_hint",
                        "drafts saved to your X account appear here"));
            } else {
                emptyHint.setText(HarpyI18n.t("drafts.no_scheduled_hint",
                        "scheduled posts from the composer appear here"));
            }
        }
        if (listView != null) {
            listView.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        }
        if (loadingBox != null) {
            loadingBox.setVisibility(showLoading ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) {
            emptyBox.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        }
        if (errorView != null) {
            if (showError) errorView.setDetail(lastErrorDetail);
            errorView.setVisibility(showError ? View.VISIBLE : View.GONE);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private int activeCount() {
        if (activeTab == TAB_SERVER) return serverDrafts.size();
        if (activeTab == TAB_SCHEDULED) return scheduledPosts.size();
        return localDrafts.size();
    }

    // ---- row builders ----

    private View buildLocalRow(final DraftStore.LocalDraft draft) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(10));
        card.setBackground(HarpyButtons.cardRipple(activity, theme));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (draft == null || draft.id == null || draft.id.isEmpty()) return;
                host.openComposeFromLocalDraft(draft.id);
            }
        });

        addPreview(card, draft != null ? draft.text : "");
        String time = draft != null ? formatTime(draft.updatedAtMs) : "";
        int mediaCount = draft != null && draft.mediaUris != null
                ? draft.mediaUris.size() : 0;
        String meta = joinMeta(time, mediaLabel(mediaCount), "");
        if (!meta.isEmpty()) addMeta(card, meta, dp(6));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        final boolean savingThis = draft != null && draft.id != null
                && savingLocalDrafts.contains(draft.id);
        TextView deleteBtn = HarpyButtons.text(activity, theme,
                HarpyI18n.t("common.delete", "delete"), theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (draft == null || draft.id == null || draft.id.isEmpty()) return;
                        if (savingLocalDrafts.contains(draft.id)) return;
                        DraftStore.delete(activity, draft.id);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("drafts.deleted", "draft deleted"), false);
                        if (activeTab == TAB_LOCAL) {
                            loadLocal();
                        } else {
                            removeLocalDraftFromList(draft.id);
                            if (adapter != null) adapter.notifyDataSetChanged();
                            rendering();
                        }
                    }
                });
        deleteBtn.setTextSize(14);
        actions.addView(deleteBtn, new LinearLayout.LayoutParams(-2, -2));

        TextView saveBtn = HarpyButtons.outlined(activity, theme,
                savingThis ? HarpyI18n.t("drafts.saving", "Saving...")
                        : HarpyI18n.t("drafts.save_to_server", "Save to server"),
                theme.primary, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        saveLocalDraftToServer(draft);
                    }
                });
        saveBtn.setTextSize(14);
        if (savingThis) HarpyButtons.setEnabled(saveBtn, false);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(-2, -2);
        saveParams.leftMargin = dp(4);
        actions.addView(saveBtn, saveParams);

        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
        actionsParams.topMargin = dp(6);
        card.addView(actions, actionsParams);
        return card;
    }

    private View buildServerRow(final BackendTypes.DraftPostItem item) {
        final String draftId = draftIdOf(item);
        final String text = item != null && item.text != null ? item.text : "";

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(10));
        card.setBackground(HarpyButtons.cardRipple(activity, theme));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.openComposeWithText(text, 0L, "", draftId);
            }
        });

        addPreview(card, text);
        String idLabel = draftId.isEmpty() ? ""
                : HarpyI18n.tf("drafts.id_label", "id: %s", draftId);
        String created = item != null ? formatTime(item.createdAtMs) : "";
        int mediaCount = item != null && item.mediaUrls != null
                ? item.mediaUrls.size() : 0;
        String meta = joinMeta(idLabel, created, mediaLabel(mediaCount));
        if (!meta.isEmpty()) addMeta(card, meta, dp(6));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        final boolean deletingThis = !draftId.isEmpty() && draftId.equals(deletingServerId);
        TextView deleteBtn = HarpyButtons.text(activity, theme,
                deletingThis ? HarpyI18n.t("drafts.deleting", "Deleting...")
                        : HarpyI18n.t("common.delete", "delete"),
                theme.error, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        deleteServerDraft(item);
                    }
                });
        deleteBtn.setTextSize(14);
        if (deletingThis) HarpyButtons.setEnabled(deleteBtn, false);
        actions.addView(deleteBtn, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
        actionsParams.topMargin = dp(6);
        card.addView(actions, actionsParams);
        return card;
    }

    private View buildScheduledRow(final BackendTypes.ScheduledPostItem item) {
        final String scheduledId = scheduledIdOf(item);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        addPreview(card, item != null ? item.text : "");
        long executeAt = item != null ? normalizeMillis(item.executeAtMs) : 0L;
        String time = formatTime(executeAt);
        String timeLabel = time.isEmpty() ? ""
                : HarpyI18n.tf("drafts.scheduled_for", "scheduled for %s", time);
        String state = item != null && item.state != null ? item.state.trim() : "";
        String stateLabel = state.isEmpty() ? ""
                : HarpyI18n.tf("drafts.state_label", "state: %s", state);
        String meta = joinMeta(timeLabel, stateLabel, "");
        if (!meta.isEmpty()) addMeta(card, meta, dp(6));
        int mediaCount = item != null && item.mediaUrls != null
                ? item.mediaUrls.size() : 0;
        String media = mediaLabel(mediaCount);
        if (!media.isEmpty()) addMeta(card, media, dp(2));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        if (!scheduledId.isEmpty()) {
            TextView editBtn = HarpyButtons.text(activity, theme,
                    HarpyI18n.t("common.edit", "edit"), theme.primary,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.openComposeForScheduled(scheduledId,
                                    item != null ? item.text : "",
                                    item != null ? normalizeMillis(item.executeAtMs) : 0L,
                                    item != null ? item.mediaIds : null,
                                    item != null ? item.replyToTweetId : 0L,
                                    item != null && item.quoteUrl != null
                                            ? item.quoteUrl : "");
                        }
                    });
            editBtn.setTextSize(14);
            LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-2, -2);
            ep.rightMargin = dp(12);
            actions.addView(editBtn, ep);
        }
        final boolean deletingThis = !scheduledId.isEmpty()
                && scheduledId.equals(deletingScheduledId);
        TextView deleteBtn = HarpyButtons.text(activity, theme,
                deletingThis ? HarpyI18n.t("drafts.deleting", "Deleting...")
                        : HarpyI18n.t("common.delete", "delete"),
                theme.error, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        deleteScheduledPost(item);
                    }
                });
        deleteBtn.setTextSize(14);
        if (deletingThis) HarpyButtons.setEnabled(deleteBtn, false);
        actions.addView(deleteBtn, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
        actionsParams.topMargin = dp(6);
        card.addView(actions, actionsParams);
        return card;
    }

    private void addPreview(LinearLayout parent, String text) {
        String raw = text != null ? text.trim() : "";
        boolean empty = raw.isEmpty();
        TextView preview = new TextView(activity);
        preview.setText(empty ? HarpyI18n.t("drafts.no_text", "(no text)") : raw);
        preview.setTextSize(15 + theme.fontDelta);
        preview.setTypeface(Fonts.openSans(activity, false));
        preview.setTextColor(empty ? theme.subtext : theme.text);
        preview.setMaxLines(4);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        preview.setLineSpacing(0f, 1.15f);
        parent.addView(preview, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addMeta(LinearLayout parent, String text, int topMarginPx) {
        if (text == null || text.isEmpty()) return;
        TextView meta = new TextView(activity);
        meta.setText(text);
        meta.setTextSize(12 + theme.fontDelta);
        meta.setTypeface(Fonts.openSans(activity, false));
        meta.setTextColor(theme.subtext);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = topMarginPx;
        parent.addView(meta, lp);
    }

    // ---- actions ----

    private void saveLocalDraftToServer(final DraftStore.LocalDraft draft) {
        if (destroyed || draft == null || draft.id == null || draft.id.isEmpty()) return;
        if (savingLocalDrafts.contains(draft.id)) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("drafts.backend_unavailable", "backend not available"), false);
            return;
        }
        savingLocalDrafts.add(draft.id);
        if (adapter != null) adapter.notifyDataSetChanged();
        try {
            HarpyBackend.get().compose().createDraftPost(
                    draft.text != null ? draft.text : "",
                    draft.replyToId,
                    draft.quoteUrl != null ? draft.quoteUrl : "",
                    null,
                    new BackendTypes.Callback<String>() {
                        @Override
                        public void onSuccess(final String serverDraftId) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    savingLocalDrafts.remove(draft.id);
                                    DraftStore.delete(activity, draft.id);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("drafts.saved_to_server",
                                                    "saved to server drafts"), false);
                                    if (activeTab == TAB_LOCAL) {
                                        loadLocal();
                                    } else {
                                        removeLocalDraftFromList(draft.id);
                                        if (adapter != null) adapter.notifyDataSetChanged();
                                        rendering();
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    savingLocalDrafts.remove(draft.id);
                                    if (adapter != null) adapter.notifyDataSetChanged();
                                    HarpyToast.show(activity, theme, errorText(error), true);
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            savingLocalDrafts.remove(draft.id);
            if (adapter != null) adapter.notifyDataSetChanged();
            HarpyToast.show(activity, theme, errorText(t), true);
        }
    }

    private void deleteServerDraft(final BackendTypes.DraftPostItem item) {
        final String id = draftIdOf(item);
        if (destroyed || id.isEmpty() || id.equals(deletingServerId)) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("drafts.backend_unavailable", "backend not available"), false);
            return;
        }
        deletingServerId = id;
        if (adapter != null) adapter.notifyDataSetChanged();
        try {
            HarpyBackend.get().compose().deleteDraftPosts(Collections.singletonList(id),
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(final Boolean result) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (Boolean.FALSE.equals(result)) {
                                        deletingServerId = "";
                                        if (adapter != null) adapter.notifyDataSetChanged();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("action.failed", "action failed"),
                                                true);
                                        return;
                                    }
                                    deletingServerId = "";
                                    removeServerDraftFromList(id);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("drafts.deleted", "draft deleted"),
                                            false);
                                    if (activeTab == TAB_SERVER) {
                                        loadServer(false);
                                    } else {
                                        if (adapter != null) adapter.notifyDataSetChanged();
                                        rendering();
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    deletingServerId = "";
                                    if (adapter != null) adapter.notifyDataSetChanged();
                                    HarpyToast.show(activity, theme, errorText(error), true);
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            deletingServerId = "";
            if (adapter != null) adapter.notifyDataSetChanged();
            HarpyToast.show(activity, theme, errorText(t), true);
        }
    }

    private void deleteScheduledPost(final BackendTypes.ScheduledPostItem item) {
        final String id = scheduledIdOf(item);
        if (destroyed || id.isEmpty() || id.equals(deletingScheduledId)) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("drafts.backend_unavailable", "backend not available"), false);
            return;
        }
        deletingScheduledId = id;
        if (adapter != null) adapter.notifyDataSetChanged();
        try {
            HarpyBackend.get().compose().deleteScheduledPost(id,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(final Boolean result) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (Boolean.FALSE.equals(result)) {
                                        deletingScheduledId = "";
                                        if (adapter != null) adapter.notifyDataSetChanged();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("action.failed", "action failed"),
                                                true);
                                        return;
                                    }
                                    deletingScheduledId = "";
                                    removeScheduledFromList(id);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("drafts.deleted", "draft deleted"),
                                            false);
                                    if (activeTab == TAB_SCHEDULED) {
                                        loadScheduled(false);
                                    } else {
                                        if (adapter != null) adapter.notifyDataSetChanged();
                                        rendering();
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    deletingScheduledId = "";
                                    if (adapter != null) adapter.notifyDataSetChanged();
                                    HarpyToast.show(activity, theme, errorText(error), true);
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            deletingScheduledId = "";
            if (adapter != null) adapter.notifyDataSetChanged();
            HarpyToast.show(activity, theme, errorText(t), true);
        }
    }

    private void removeLocalDraftFromList(String id) {
        if (id == null || id.isEmpty()) return;
        for (int i = localDrafts.size() - 1; i >= 0; i--) {
            DraftStore.LocalDraft existing = localDrafts.get(i);
            if (existing != null && id.equals(existing.id)) localDrafts.remove(i);
        }
    }

    private void removeServerDraftFromList(String id) {
        if (id == null || id.isEmpty()) return;
        for (int i = serverDrafts.size() - 1; i >= 0; i--) {
            if (id.equals(draftIdOf(serverDrafts.get(i)))) serverDrafts.remove(i);
        }
    }

    private void removeScheduledFromList(String id) {
        if (id == null || id.isEmpty()) return;
        for (int i = scheduledPosts.size() - 1; i >= 0; i--) {
            if (id.equals(scheduledIdOf(scheduledPosts.get(i)))) scheduledPosts.remove(i);
        }
    }

    // ---- helpers ----

    private static String draftIdOf(BackendTypes.DraftPostItem item) {
        if (item == null) return "";
        if (item.restId != null && !item.restId.trim().isEmpty()) return item.restId.trim();
        return item.id != null ? item.id.trim() : "";
    }

    private static String scheduledIdOf(BackendTypes.ScheduledPostItem item) {
        if (item == null) return "";
        if (item.restId != null && !item.restId.trim().isEmpty()) return item.restId.trim();
        return item.id != null ? item.id.trim() : "";
    }

    private String formatTime(long timestampMs) {
        if (timestampMs <= 0L) return "";
        try {
            String pattern = theme.use24Hour
                    ? "MMM d, yyyy HH:mm" : "MMM d, yyyy h:mm a";
            return new SimpleDateFormat(pattern, Locale.US).format(new Date(timestampMs));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static long normalizeMillis(long value) {
        if (value <= 0L) return 0L;
        if (value < 100000000000L) return value * 1000L;
        return value;
    }

    private String mediaLabel(int count) {
        if (count <= 0) return "";
        if (count == 1) return HarpyI18n.t("drafts.media_one", "1 media");
        return HarpyI18n.tf("drafts.media_many", "%d media", count);
    }

    private static String joinMeta(String first, String second, String third) {
        StringBuilder sb = new StringBuilder();
        appendMetaPart(sb, first);
        appendMetaPart(sb, second);
        appendMetaPart(sb, third);
        return sb.toString();
    }

    private static void appendMetaPart(StringBuilder sb, String part) {
        if (part == null || part.isEmpty()) return;
        if (sb.length() > 0) sb.append(" \u00B7 ");
        sb.append(part);
    }

    private String errorText(BackendTypes.Error error) {
        String detail = error != null && error.message != null ? error.message.trim() : "";
        if (detail.isEmpty()) return HarpyI18n.t("action.failed", "action failed");
        return HarpyI18n.tf("drafts.action_failed_detail", "action failed: %s", detail);
    }

    private String errorText(Throwable t) {
        String detail = t != null && t.getMessage() != null ? t.getMessage().trim() : "";
        if (detail.isEmpty()) return HarpyI18n.t("action.failed", "action failed");
        return HarpyI18n.tf("drafts.action_failed_detail", "action failed: %s", detail);
    }

    private void postUi(final Runnable action) {
        if (action == null || destroyed) return;
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!destroyed) action.run();
            }
        });
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    // ---- adapter ----

    private final class DraftAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            if (activeTab == TAB_SERVER) return serverDrafts.size();
            if (activeTab == TAB_SCHEDULED) return scheduledPosts.size();
            return localDrafts.size();
        }

        @Override
        public Object getItem(int position) {
            if (activeTab == TAB_SERVER) return serverDrafts.get(position);
            if (activeTab == TAB_SCHEDULED) return scheduledPosts.get(position);
            return localDrafts.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (activeTab == TAB_SERVER) {
                if (position < 0 || position >= serverDrafts.size()) return new View(activity);
                return buildServerRow(serverDrafts.get(position));
            }
            if (activeTab == TAB_SCHEDULED) {
                if (position < 0 || position >= scheduledPosts.size()) return new View(activity);
                return buildScheduledRow(scheduledPosts.get(position));
            }
            if (position < 0 || position >= localDrafts.size()) return new View(activity);
            return buildLocalRow(localDrafts.get(position));
        }
    }

    // ---- lifecycle ----

    @Override
    public boolean onBackPressed() {
        host.onDraftsBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (rootView == null) return;
        if (backView != null) HarpyIcons.setColor(backView, theme.text);
        if (titleView != null) {
            titleView.setTextColor(theme.text);
            titleView.setTextSize(20 + theme.fontDelta);
        }
        restyleTabs();
        if (emptyText != null) {
            emptyText.setTextColor(theme.subtext);
            emptyText.setTextSize(18 + theme.fontDelta);
        }
        if (emptyHint != null) {
            emptyHint.setTextColor(theme.subtext);
            emptyHint.setTextSize(13 + theme.fontDelta);
        }
        if (errorView != null) errorView.applyTheme(theme);
        populateLoadingBox();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        generation++;
        savingLocalDrafts.clear();
        deletingServerId = "";
        deletingScheduledId = "";
    }
}
