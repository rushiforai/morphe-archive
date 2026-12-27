package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.List;
import java.util.Locale;

/**
 * Offline Center: network status, cached timeline reader, downloaded media cache
 * manager, and durable offline actions queue (retry / clear).
 */
final class OfflineCenterPage implements HarpyPage {

    interface Host {
        void onOfflineCenterBack();

        void onOpenCachedTimeline();
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private boolean destroyed;

    private ScrollView rootView;
    private LinearLayout content;

    OfflineCenterPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(28));
        rootView.addView(content, new ScrollView.LayoutParams(-1, -2));
        render();
        return rootView;
    }

    @Override
    public void onShow() {
        render();
    }

    private void render() {
        if (content == null || destroyed) return;
        content.removeAllViews();

        View spacer = new View(activity);
        content.addView(spacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(buildHeader(), topMargin(8));
        content.addView(buildStatusCard(), topMargin(14));
        content.addView(buildCachedTimelineCard(), topMargin(12));
        content.addView(buildMediaCacheCard(), topMargin(12));
        content.addView(buildDurableQueueCard(), topMargin(12));
        content.addView(buildLocalStateCard(), topMargin(12));
    }

    private View buildHeader() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(22), theme.text);
        back.setPadding(dp(8), dp(8), dp(8), dp(8));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onOfflineCenterBack();
            }
        });
        row.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("offline.title", "offline center"));
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        row.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        View bal = new View(activity);
        row.addView(bal, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return row;
    }

    private View buildStatusCard() {
        String netLabel = resolveNetworkLabel();
        boolean online = !HarpyI18n.t("offline.status_offline", "offline").equals(netLabel);
        LinearLayout card = makeCard();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(activity);
        GradientDrawable dbg = new GradientDrawable();
        dbg.setShape(GradientDrawable.OVAL);
        dbg.setColor(online ? theme.retweet : theme.error);
        dot.setBackground(dbg);
        row.addView(dot, new LinearLayout.LayoutParams(dp(10), dp(10)));

        TextView lbl = new TextView(activity);
        lbl.setText(HarpyI18n.tf("offline.network_status", "network: %s", netLabel));
        lbl.setTextSize(15);
        lbl.setTypeface(Fonts.comfortaa(activity, true));
        lbl.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(10);
        row.addView(lbl, lp);
        card.addView(row);
        return card;
    }

    private View buildCachedTimelineCard() {
        LinearLayout card = makeCard();
        List<TweetModel> cached = TweetCache.load(activity);
        card.addView(cardTitle(HarpyI18n.t("offline.cached_timeline", "cached timeline")));
        TextView desc = cardSub(HarpyI18n.tf("offline.cached_count",
                "%d posts saved locally for offline reading",
                Integer.valueOf(cached.size())));
        card.addView(desc, topMargin(4));

        if (!cached.isEmpty()) {
            TextView openBtn = makePillButton(
                    HarpyI18n.t("offline.read_cached", "read offline"),
                    theme.primary, theme.onPrimary,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.onOpenCachedTimeline();
                        }
                    });
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
            bp.topMargin = dp(10);
            card.addView(openBtn, bp);
        }
        return card;
    }

    private View buildMediaCacheCard() {
        LinearLayout card = makeCard();
        long bytes = HarpyCache.totalBytes(activity);
        card.addView(cardTitle(HarpyI18n.t("offline.media_cache", "downloaded media cache")));
        card.addView(cardSub(HarpyI18n.tf("offline.total_cache_desc",
                "%s across images, timeline & media playback", formatBytes(bytes))),
                topMargin(4));

        TextView clearBtn = makePillButton(
                HarpyI18n.t("offline.clear_cache", "clear media cache"),
                HarpyTheme.withAlpha(theme.error, 0x1A), theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        HarpyCache.clearAll(activity);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("offline.cache_cleared", "media cache cleared"), false);
                        render();
                    }
                });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
        bp.topMargin = dp(10);
        card.addView(clearBtn, bp);
        return card;
    }

    private View buildDurableQueueCard() {
        LinearLayout card = makeCard();
        List<DurableActionsQueue.Entry> queue = DurableActionsQueue.list(activity);
        card.addView(cardTitle(HarpyI18n.t("offline.durable_queue", "pending offline actions")));
        card.addView(cardSub(queue.isEmpty()
                ? HarpyI18n.t("offline.queue_empty", "all actions synced")
                : HarpyI18n.tf("offline.queue_count",
                        "%d action(s) waiting to sync", Integer.valueOf(queue.size()))),
                topMargin(4));
        long dropped = DurableActionsQueue.droppedCount(activity);
        long deadLetters = DurableActionsQueue.deadLetterCount(activity);
        card.addView(cardSub(HarpyI18n.tf("offline.dropped_count",
                "%d dropped action(s)", Long.valueOf(dropped))), topMargin(4));
        card.addView(cardSub(HarpyI18n.tf("offline.dead_letter_count",
                "%d dead-letter action(s)", Long.valueOf(deadLetters))), topMargin(4));

        int preview = Math.min(5, queue.size());
        for (int i = 0; i < preview; i++) {
            DurableActionsQueue.Entry e = queue.get(i);
            TextView line = new TextView(activity);
            line.setText("• " + e.action + " #" + e.targetId
                    + (e.desiredState ? " (on)" : " (off)")
                    + " · retry " + e.attempts);
            line.setTextSize(12);
            line.setTextColor(theme.subtext);
            card.addView(line, topMargin(4));
        }

        if (!queue.isEmpty()) {
            LinearLayout btns = new LinearLayout(activity);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            btns.addView(makePillButton(
                    HarpyI18n.t("offline.retry_all", "retry now"),
                    theme.primary, theme.onPrimary,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("offline.retrying", "retrying queued actions..."),
                                    false);
                            DurableActionsQueue.flush(activity, new Runnable() {
                                @Override
                                public void run() {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (!destroyed) render();
                                        }
                                    });
                                }
                            });
                        }
                    }));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
            clp.leftMargin = dp(8);
            btns.addView(makePillButton(
                    HarpyI18n.t("offline.clear_queue", "clear"),
                    HarpyTheme.withAlpha(theme.error, 0x1A), theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            DurableActionsQueue.clear(activity);
                            render();
                        }
                    }), clp);
            card.addView(btns, topMargin(10));
        }
        return card;
    }

    private View buildLocalStateCard() {
        LinearLayout card = makeCard();
        card.addView(cardTitle(HarpyI18n.t("offline.local_data", "local-only data")));
        card.addView(cardSub(HarpyI18n.t("offline.local_data_desc",
                "stored on this device only; never synced to X")), topMargin(4));

        final int drafts = DraftStore.list(activity).size();
        addLocalDataRow(card, HarpyI18n.t("offline.local_drafts", "local drafts"),
                drafts, new Runnable() {
                    @Override
                    public void run() {
                        DraftStore.clearAll(activity);
                    }
                });

        final int folders = BookmarkFoldersStore.list(activity).size();
        addLocalDataRow(card, HarpyI18n.t("offline.local_bookmark_folders",
                        "bookmark folders"), folders, new Runnable() {
                    @Override
                    public void run() {
                        BookmarkFoldersStore.clearAll(activity);
                    }
                });

        final int dmPrefs = DmLocalPrefs.countActiveScopeEntries(activity);
        addLocalDataRow(card, HarpyI18n.t("offline.local_dm_prefs",
                        "DM local preferences"), dmPrefs, new Runnable() {
                    @Override
                    public void run() {
                        DmLocalPrefs.clearActiveScope(activity);
                    }
                });

        final int history = SearchHistory.load(activity, SearchHistory.KIND_TWEETS).size()
                + SearchHistory.load(activity, SearchHistory.KIND_USERS).size();
        addLocalDataRow(card, HarpyI18n.t("offline.local_search_history",
                        "search history"), history, new Runnable() {
                    @Override
                    public void run() {
                        SearchHistory.clear(activity, SearchHistory.KIND_TWEETS);
                        SearchHistory.clear(activity, SearchHistory.KIND_USERS);
                    }
                });

        final int queued = DurableActionsQueue.count(activity);
        addLocalDataRow(card, HarpyI18n.t("offline.local_pending_actions",
                        "pending offline actions"), queued, new Runnable() {
                    @Override
                    public void run() {
                        DurableActionsQueue.clear(activity);
                    }
                });

        return card;
    }

    private void addLocalDataRow(LinearLayout card, String label, int count,
                                 final Runnable clearAction) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, 0);

        TextView name = new TextView(activity);
        name.setText(label + " · " + count);
        name.setTextSize(13);
        name.setTypeface(Fonts.openSans(activity, false));
        name.setTextColor(theme.text);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        if (count > 0) {
            TextView clear = makePillButton(
                    HarpyI18n.t("offline.clear", "clear"),
                    HarpyTheme.withAlpha(theme.error, 0x1A), theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            clearAction.run();
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("offline.local_data_cleared",
                                            "local data cleared"), false);
                            render();
                        }
                    });
            row.addView(clear);
        }
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        return card;
    }

    private TextView cardTitle(String s) {
        TextView tv = new TextView(activity);
        tv.setText(s);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.comfortaa(activity, true));
        tv.setTextColor(theme.text);
        return tv;
    }

    private TextView cardSub(String s) {
        TextView tv = new TextView(activity);
        tv.setText(s);
        tv.setTextSize(13);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.subtext);
        return tv;
    }

    private TextView makePillButton(String text, int bgColor, int fgColor,
                                    View.OnClickListener click) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(13);
        tv.setTypeface(Fonts.openSans(activity, true));
        tv.setTextColor(fgColor);
        tv.setPadding(dp(14), dp(8), dp(14), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(10));
        tv.setBackground(bg);
        tv.setOnClickListener(click);
        return tv;
    }

    private String resolveNetworkLabel() {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return HarpyI18n.t("offline.status_unknown", "unknown");
            if (Build.VERSION.SDK_INT >= 23) {
                Network n = cm.getActiveNetwork();
                if (n == null) return HarpyI18n.t("offline.status_offline", "offline");
                NetworkCapabilities caps = cm.getNetworkCapabilities(n);
                if (caps == null) return HarpyI18n.t("offline.status_offline", "offline");
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "Wi-Fi";
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                    return HarpyI18n.t("offline.status_cellular", "cellular");
                }
                if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    return HarpyI18n.t("offline.status_online", "online");
                }
                return HarpyI18n.t("offline.status_offline", "offline");
            }
        } catch (Throwable ignored) {
        }
        return HarpyI18n.t("offline.status_online", "online");
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private LinearLayout.LayoutParams topMargin(float dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(dpVal);
        return lp;
    }

    @Override
    public boolean onBackPressed() {
        host.onOfflineCenterBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        render();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
    }

    private int dp(float val) {
        return HarpySpacing.dp(activity, val);
    }
}
