package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.app.Activity;
import android.text.format.DateFormat;
import android.view.View;

import java.util.Date;
import java.util.List;

import app.tweakbox.extension.reddit.ChatSearchMode.Tab;

/** Renders result counts, progress, empty states and recovery actions on the selected page. */
final class ChatSearchStatus {
    boolean loading = true;
    boolean readFailed;
    boolean cacheAvailable = true;

    private final Activity activity;
    private final boolean global;
    private final String roomName;
    private final ChatSearchCoverage history;
    private final Runnable retry, continueSearching, showMessages, clearFilters;

    ChatSearchStatus(Activity activity, boolean global, String roomName, ChatSearchCoverage history,
                     Runnable retry, Runnable continueSearching, Runnable showMessages, Runnable clearFilters) {
        this.activity = activity;
        this.global = global;
        this.roomName = roomName;
        this.history = history;
        this.retry = retry;
        this.continueSearching = continueSearching;
        this.showMessages = showMessages;
        this.clearFilters = clearFilters;
    }

    /** Null when everything in scope has been searched or settled. */
    private String progressText(boolean searching) {
        switch (history.progress) {
            case LISTING: return global ? activity.getString(string(activity, "progress_chats")) : null;
            case LOADING: return activity.getString(string(activity,
                    searching ? "progress_searching" : "progress_loading"));
            case WAITING: return activity.getString(string(activity, "progress_waiting"));
            case PAUSED: return activity.getString(string(activity, "progress_paused"));
            case FULL: return activity.getString(string(activity, "progress_recent"));
            default: return null;
        }
    }

    /**
     * How far back the search is, or null. No date appears when it would contradict the screen: newer than a result
     * that is already there, or later than the dates that were asked for.
     */
    private String reachedText(List<ChatSearchIndex.Match> active) {
        long reached = history.reached(active);
        if (reached == 0) return null;
        return activity.getString(string(activity, "searched_to"),
                DateFormat.getMediumDateFormat(activity).format(new Date(reached)));
    }

    boolean shouldShowSkeletons(Tab activeTab, boolean showRoomRecents) {
        if (readFailed || showRoomRecents) return false;
        if (loading) return true;
        if (activeTab == Tab.CHATS) return global && history.progress == ChatDirectory.Progress.LISTING;
        if (activeTab == Tab.ALL) {
            return history.progress == ChatDirectory.Progress.LISTING || history.progress == ChatDirectory.Progress.LOADING;
        }
        if (activeTab == Tab.MESSAGES || activeTab == Tab.MEDIA || activeTab == Tab.LINKS) {
            return history.progress == ChatDirectory.Progress.LOADING;
        }
        return false;
    }

    void render(ChatResultPage page, ChatSearchSelection selection, boolean showRoomRecents,
                List<ChatSearchIndex.Match> active, int matchCount, boolean hasMessages, int totalAvailableMessages) {
        boolean searching = selection.searching();
        updateStatusLine(page, selection.tab, showRoomRecents, searching, selection.filters.inRoomLabel, matchCount);
        updateEmptyState(page, selection.tab, showRoomRecents, searching, hasMessages, selection.filters, active);
        updateCoverageFooter(page, selection.tab, showRoomRecents, searching, selection.filters, active, totalAvailableMessages);
    }

    private void updateStatusLine(ChatResultPage page, Tab activeTab, boolean showRoomRecents,
                                  boolean searching, String roomLabel, int matchCount) {
        if (loading) {
            page.status.setVisibility(global && !searching ? View.GONE : View.VISIBLE);
            page.status.setText(string(activity, "looking"));
            return;
        }
        if (readFailed) {
            page.status.setVisibility(View.GONE);
            return;
        }
        if (showRoomRecents || activeTab == Tab.MEMBERS || activeTab == Tab.CHATS) {
            if (!global && !roomName.isEmpty() && searching) {
                page.status.setVisibility(View.VISIBLE);
                page.status.setText(activity.getString(string(activity, "scope_room"), roomName));
            } else {
                page.status.setVisibility(View.GONE);
            }
            return;
        }
        String scopeLabel;
        if (searching && !global) {
            // The search field already says that this is one chat.
            scopeLabel = null;
        } else if (global) {
            // Never prefix Messages/Media/Links/All with a stray "Chats" heading; only show an explicit chat filter.
            scopeLabel = roomLabel;
        } else {
            scopeLabel = roomName.isEmpty()
                    ? activity.getString(string(activity, "scope_available"))
                    : activity.getString(string(activity, "scope_room"), roomName);
        }
        StringBuilder line = new StringBuilder();
        if (scopeLabel != null && !scopeLabel.isEmpty()) line.append(scopeLabel);
        if (searching) {
            int n = matchCount;
            boolean more = history.hasMoreHistoryAvailable(activeTab);
            String matches = more && n > 0
                    ? activity.getString(string(activity, "count_more"), n)
                    : ChatSearchUi.plural(activity, "count", n);
            if (line.length() > 0) line.append(" · ");
            line.append(matches);
        }
        // The ring in the search field already shows loading, and the end of the list offers to continue.
        String progressLabel = progressText(searching);
        boolean notice = history.progress == ChatDirectory.Progress.WAITING || history.progress == ChatDirectory.Progress.FULL;
        if (notice) {
            if (line.length() > 0) line.append(" · ");
            line.append(progressLabel);
        }
        if (line.length() == 0) {
            page.status.setVisibility(View.GONE);
            return;
        }
        page.status.setVisibility(View.VISIBLE);
        String text = line.toString();
        // A screen reader cannot see the ring.
        page.status.setContentDescription(progressLabel == null || notice ? null : text + " · " + progressLabel);
        // Repeating an unchanged line would make a screen reader repeat it too.
        if (!text.contentEquals(page.status.getText())) page.status.setText(text);
    }

    private void updateEmptyState(ChatResultPage page, Tab activeTab, boolean showRoomRecents,
                                  boolean searching, boolean hasMessages,
                          ChatQuery.FilterSpec activeFilters, List<ChatSearchIndex.Match> active) {
        boolean isEmpty = page.rows.getCount() == 0;
        if (loading) {
            page.emptyState.setVisibility(View.GONE);
            return;
        }
        if (readFailed) {
            page.emptyState.setVisibility(View.VISIBLE);
            page.emptyIcon.setImageResource(icon(activity, "icon_search_24"));
            page.emptyTitle.setText(string(activity, cacheAvailable ? "failed" : "cache_unavailable"));
            page.emptyBody.setText(string(activity, global ? "cached_retry" : "retry"));
            page.emptyBody.setVisibility(View.VISIBLE);
            page.emptyAction.setVisibility(View.VISIBLE);
            page.emptyAction.setText(string(activity, "retry_action"));
            if (Diagnostics.RECORDING) Diagnostics.watch(page.emptyAction, "results.emptyAction");
            page.emptyAction.setOnClickListener(v -> retry.run());
            return;
        }
        if (!isEmpty || showRoomRecents) {
            page.emptyState.setVisibility(View.GONE);
            return;
        }

        page.emptyState.setVisibility(View.VISIBLE);
        page.emptyAction.setVisibility(View.GONE);
        page.emptyAction.setOnClickListener(null);

        String iconName = "icon_search_24";
        if (activeTab == Tab.MEMBERS) {
            iconName = "icon_users";
            page.emptyTitle.setText(string(activity, "no_members"));
            page.emptyBody.setText(string(activity, "empty_members_hint"));
        } else if (activeTab == Tab.CHATS) {
            page.emptyTitle.setText(string(activity, "no_chats"));
            page.emptyBody.setText(string(activity, "empty_chats_hint"));
        } else if (activeTab == Tab.MEDIA) {
            iconName = "icon_image";
            page.emptyTitle.setText(string(activity, "empty_media"));
            page.emptyBody.setText(string(activity, global ? "cached_retry" : "retry"));
        } else if (activeTab == Tab.PINS) {
            iconName = "icon_pin";
            page.emptyTitle.setText(string(activity, "empty_pins"));
            page.emptyBody.setText(string(activity, "empty_pins_hint"));
        } else if (activeTab == Tab.LINKS) {
            iconName = "icon_link";
            page.emptyTitle.setText(string(activity, "empty_links"));
            page.emptyBody.setText(string(activity, global ? "cached_retry" : "retry"));
        } else {
            page.emptyTitle.setText(string(activity, "empty"));
            page.emptyBody.setText(string(activity, global ? "cached_retry" : "retry"));
        }
        page.emptyIcon.setImageResource(icon(activity, iconName));
        // Nothing yet is not the same as nothing. Say so while older messages are still on the way.
        boolean showWork = activeTab != Tab.MEMBERS && activeTab != Tab.PINS
                && (activeTab != Tab.CHATS || history.progress == ChatDirectory.Progress.LISTING);
        String reached = reachedText(active);
        if (showWork && history.progress == ChatDirectory.Progress.PAUSED) {
            if (searching) page.emptyTitle.setText(string(activity, "empty_so_far"));
            page.emptyBody.setText(reached != null ? reached : progressText(searching));
            page.emptyAction.setVisibility(View.VISIBLE);
            page.emptyAction.setText(string(activity, "keep_searching"));
            if (Diagnostics.RECORDING) Diagnostics.watch(page.emptyAction, "results.emptyAction");
            page.emptyAction.setOnClickListener(v -> continueSearching.run());
        } else if (showWork) {
            String progressLabel = progressText(searching);
            if (progressLabel != null) {
                if (searching && (history.progress == ChatDirectory.Progress.LOADING
                        || history.progress == ChatDirectory.Progress.LISTING)) {
                    page.emptyTitle.setText(string(activity, "empty_so_far"));
                }
                page.emptyBody.setText(reached != null ? reached + " · " + progressLabel : progressLabel);
            } else if (reached != null) {
                page.emptyBody.setText(reached);
            }
        }
        page.emptyBody.setVisibility(page.emptyBody.getText().length() == 0 ? View.GONE : View.VISIBLE);

        // Actionable recovery: "Search messages" on empty content tab, or "Clear filters" when filters eliminated hits.
        if (page.emptyAction.getVisibility() != View.VISIBLE) {
            if (activeTab.isContentTab() && searching && hasMessages) {
                page.emptyAction.setVisibility(View.VISIBLE);
                page.emptyAction.setText(string(activity, "search_messages"));
                if (Diagnostics.RECORDING) Diagnostics.watch(page.emptyAction, "results.emptyAction");
                page.emptyAction.setOnClickListener(v -> showMessages.run());
            } else if (!activeFilters.isEmpty()) {
                page.emptyAction.setVisibility(View.VISIBLE);
                page.emptyAction.setText(string(activity, "clear_filters"));
                if (Diagnostics.RECORDING) Diagnostics.watch(page.emptyAction, "results.emptyAction");
                page.emptyAction.setOnClickListener(v -> clearFilters.run());
            }
        }
    }

    private void updateCoverageFooter(ChatResultPage page, Tab activeTab, boolean showRoomRecents,
                                      boolean searching, ChatQuery.FilterSpec activeFilters,
                                      List<ChatSearchIndex.Match> active, int totalAvailableMessages) {
        boolean isEmpty = page.rows.getCount() == 0;
        if (loading || readFailed || isEmpty || showRoomRecents
                || activeTab == Tab.MEMBERS || activeTab == Tab.CHATS) {
            page.coverage.setVisibility(View.GONE);
            page.keepSearching.setVisibility(View.GONE);
            return;
        }
        int action = 0;
        if (history.progress == ChatDirectory.Progress.PAUSED) {
            action = string(activity, "keep_searching");
        } else if (history.canStart(activeFilters) && history.progress == ChatDirectory.Progress.IDLE) {
            action = string(activity, "search_older");
        }
        page.keepSearching.setVisibility(action == 0 ? View.GONE : View.VISIBLE);
        if (action != 0) page.keepSearching.setText(action);

        // One line: how far back, and the way to go further. The total only matters once there is nothing more to do.
        String text = reachedText(active);
        if (text == null && action == 0 && history.progress == ChatDirectory.Progress.IDLE) {
            text = ChatSearchUi.plural(activity, global ? "cached_coverage" : searching ? "coverage" : "browse_coverage",
                    totalAvailableMessages);
        }
        page.coverage.setVisibility(text == null ? View.GONE : View.VISIBLE);
        if (text != null) page.coverage.setText(text);
    }
}
