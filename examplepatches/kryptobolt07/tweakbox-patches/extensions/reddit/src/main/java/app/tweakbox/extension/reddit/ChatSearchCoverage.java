package app.tweakbox.extension.reddit;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import app.tweakbox.extension.reddit.ChatSearchMode.Tab;

/** Tracks backfill demand and progress for one search. The viewer identity stays with the directory subscriber. */
final class ChatSearchCoverage {
    private static final int INITIAL_FETCH_TARGET = 20;
    private static final int FETCH_STEP = 25;

    private final ChatDirectory directory;
    private final boolean global;
    private final String roomId;
    ChatDirectory.Progress progress = ChatDirectory.Progress.IDLE;
    ChatDirectory.Work work = ChatDirectory.Work.NONE;
    private Set<String> demandCandidates = Collections.emptySet();
    private ChatHistoryCursor.Window demandWindow = ChatHistoryCursor.Window.ALL;
    /** Null while nothing is being searched for. */
    private ChatQuery demandQuery;
    private boolean demandSingleAscii;
    private boolean demandHasUnread;
    private boolean fetchMore;
    private int fetchTarget = INITIAL_FETCH_TARGET;

    ChatSearchCoverage(ChatDirectory directory, boolean global, String roomId) {
        this.directory = directory;
        this.global = global;
        this.roomId = roomId;
    }

    void refresh() {
        progress = directory.progress();
        work = directory.work;
    }

    void warm(ChatCache observed, ChatQuery.FilterSpec activeFilters) {
        demandCandidates = ChatSearchBatch.candidates(observed, activeFilters, null, global, roomId);
        demandWindow = ChatHistoryCursor.Window.ALL;
        demandQuery = null;
        demandSingleAscii = false;
        demandHasUnread = observed.hasUnread(demandCandidates, demandWindow);
    }

    void accept(ChatSearchBatch batch) {
        demandCandidates = batch.candidates;
        demandWindow = batch.window;
        demandQuery = batch.asked;
        demandSingleAscii = batch.singleAscii;
        demandHasUnread = batch.unread;
    }

    void reset() {
        fetchMore = false;
        fetchTarget = INITIAL_FETCH_TARGET;
    }

    void extend(int total) {
        fetchMore = true;
        fetchTarget = Math.max(fetchTarget, total + FETCH_STEP);
    }

    boolean advanceIfReached(int total) {
        if (!work.more || total < fetchTarget) return false;
        fetchTarget = total + FETCH_STEP;
        return true;
    }

    boolean canStart(ChatQuery.FilterSpec filters) {
        return global && filters.inRoomId == null && !fetchMore && demandHasUnread && directory.canFetch();
    }

    void update(Object viewer, Tab activeTab, ChatQuery.FilterSpec activeFilters, String displayedKey,
                List<ChatSearchIndex.Match> active, int renderedLimit, long delay) {
        if (!global) {
            String id = roomId;
            if (id == null) return;
            String key = "room:" + id + "\0" + demandWindow.from + ":" + demandWindow.until;
            directory.demand(viewer, ChatDemand.chats(key, Collections.singleton(id), demandWindow), 0);
            return;
        }
        if (activeFilters.inRoomId != null) {
            directory.demand(viewer, ChatDemand.chats("in:" + displayedKey, demandCandidates, demandWindow), 0);
            return;
        }
        if (activeTab == Tab.CHATS) {
            directory.demand(viewer, null, 0);
            return;
        }
        String tabGroup = activeTab == Tab.ALL ? Tab.MESSAGES.name() : activeTab.name();
        if (demandQuery != null) {
            if (demandSingleAscii) {
                directory.demand(viewer, null, 0);
                return;
            }
            // Do not fetch older chats while local matches already answer the query; wait for scroll or tap.
            if (!fetchMore && !active.isEmpty()) {
                directory.demand(viewer, null, 0);
                return;
            }
            // Nothing unread in this date/room scope means no network call is needed.
            if (active.isEmpty() && !demandHasUnread) {
                directory.demand(viewer, null, 0);
                return;
            }
            directory.demand(viewer, ChatDemand.results(displayedKey + "\0" + tabGroup,
                    demandCandidates, demandWindow, settledTime(active, renderedLimit), demandQuery), delay);
            return;
        }
        if (!fetchMore) {
            directory.demand(viewer, null, 0);
            return;
        }
        directory.demand(viewer, ChatDemand.results("browse\0" + tabGroup,
                demandCandidates, demandWindow, settledTime(active, renderedLimit), null), 0);
    }

    private long settledTime(List<ChatSearchIndex.Match> active, int renderedLimit) {
        int target = Math.min(renderedLimit, fetchTarget);
        return active.size() >= target && target > 0 ? active.get(target - 1).message.timestamp : 0;
    }

    boolean hasMoreHistoryAvailable(Tab activeTab) {
        if (activeTab == Tab.CHATS || activeTab == Tab.MEMBERS || activeTab == Tab.PINS) return false;
        return work.more || (demandHasUnread && directory.canFetch());
    }

    long reached(List<ChatSearchIndex.Match> active) {
        long reached = work.reached;
        if (!work.more || reached <= 0 || reached >= demandWindow.until) return 0;
        if (!active.isEmpty() && reached > active.get(active.size() - 1).message.timestamp) return 0;
        return reached;
    }
}
