package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.resource;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.WindowInsetsAnimation;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Redesigned scoped search surface for Chats home (GLOBAL) and single conversations (DIRECT / GROUP).
 * Pairs one horizontally scrollable category strip with a trailing circular sliders menu,
 * preserves content tabs and scroll anchors across typing/filtering, and uses the unified local reader.
 */
final class ChatSearchMode implements TextWatcher, ChatFilters.Listener, ChatSearchRows.Callback {
    private static final int QUERY_DELAY_MS = 120;
    private static final int FETCH_DELAY_MS = 400;
    private static final int MAX_RECENTS = 6;
    private static final int PAGE_SIZE = 50;
    private static final int INITIAL_FETCH_TARGET = 20;
    private static final int FETCH_STEP = 25;

    private enum Tab {
        ALL, CHATS, MEMBERS, MESSAGES, MEDIA, PINS, LINKS;

        boolean isContentTab() {
            return this == MEDIA || this == PINS || this == LINKS;
        }

    }

    private static final class ScrollAnchor {
        final int index;
        final int top;

        ScrollAnchor(int index, int top) {
            this.index = index;
            this.top = top;
        }
    }

    /** In-memory snapshot of rendered global results so Back return paints frame 0 with zero flash. */
    private static final class RenderedSnapshot {
        final ChatCache cache;
        final List<ChatSearchIndex.Match> messageMatches;
        final List<ChatSearchIndex.Match> mediaMatches;
        final List<ChatSearchIndex.Match> pinMatches;
        final List<ChatSearchIndex.Match> linkMatches;
        final List<String> unresolvedPins;
        final List<ChatPeople.Member> peopleOrChats;
        final Map<String, Integer> roomMatchCounts;
        final List<ChatSearchIndex.SenderOption> allSenders;
        final List<String> highlightTerms;
        final String warningKey;
        final String warningArg;

        RenderedSnapshot(ChatCache cache, List<ChatSearchIndex.Match> messageMatches,
                         List<ChatSearchIndex.Match> mediaMatches, List<ChatSearchIndex.Match> pinMatches,
                         List<ChatSearchIndex.Match> linkMatches, List<String> unresolvedPins,
                         List<ChatPeople.Member> peopleOrChats, Map<String, Integer> roomMatchCounts,
                         List<ChatSearchIndex.SenderOption> allSenders, List<String> highlightTerms,
                         String warningKey, String warningArg) {
            this.cache = cache;
            this.messageMatches = messageMatches;
            this.mediaMatches = mediaMatches;
            this.pinMatches = pinMatches;
            this.linkMatches = linkMatches;
            this.unresolvedPins = unresolvedPins;
            this.peopleOrChats = peopleOrChats;
            this.roomMatchCounts = roomMatchCounts;
            this.allSenders = allSenders;
            this.highlightTerms = highlightTerms;
            this.warningKey = warningKey;
            this.warningArg = warningArg;
        }
    }

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ChatDirectory directory;
    private final Runnable directoryReady = () -> ui.post(this::mergeDirectory);

    private ChatCache observed;
    private ChatDirectory.Progress progress = ChatDirectory.Progress.IDLE;
    private ChatDirectory.Work work = ChatDirectory.Work.NONE;
    private ChatNames currentNames = new ChatNames();
    private Set<String> demandCandidates = Collections.emptySet();
    private ChatHistoryCursor.Window demandWindow = ChatHistoryCursor.Window.ALL;
    /** Null while nothing is being searched for. */
    private ChatQuery demandQuery;
    private boolean demandSingleAscii;
    private boolean demandHasUnread;
    private boolean typedQuery;
    private boolean fetchMore;
    private int fetchTarget = INITIAL_FETCH_TARGET;
    private boolean userScrolled;
    /** The worker is answering the query on screen. Newly loaded messages wait for it instead of restarting it. */
    private boolean answering;
    private boolean refreshWaiting;
    private long mergeAfter;
    private final Runnable merge = this::mergeDirectory;

    private void mergeDirectory() {
        if (closing || navigating) return;
        if (directory.progress() != progress || directory.work != work) renderUi(false);
        if (observed == directory.snapshot) {
            if (observed == null && directory.incomplete && loading) queueQuery(0);
            return;
        }
        if (answering) {
            refreshWaiting = true;
            return;
        }
        long wait = mergeAfter - android.os.SystemClock.uptimeMillis();
        if (wait > 0) {
            ui.removeCallbacks(merge);
            ui.postDelayed(merge, wait);
            return;
        }
        observed = directory.snapshot;
        if (observed != null) queueQuery(0);
        else if (directory.incomplete && loading) queueQuery(0);
    }

    /** Reflect current on-demand fetch status in the search field. */
    private void updateProgress() {
        progress = directory.progress();
        work = directory.work;
        boolean listing = progress == ChatDirectory.Progress.LISTING;
        boolean messages = activeTab != Tab.CHATS && activeTab != Tab.MEMBERS
                && progress == ChatDirectory.Progress.LOADING;
        // While a chat opens, the ring shows that instead.
        if (navigating) return;
        progressBar.setBusy(draftFilter == null && !readFailed
                && (loading || (isGlobal() && listing) || messages));
    }

    /** Null when everything in scope has been searched or settled. */
    private String progressText() {
        switch (progress) {
            case LISTING: return isGlobal() ? activity.getString(string(activity, "progress_chats")) : null;
            case LOADING: return activity.getString(string(activity,
                    hasActiveSearch() ? "progress_searching" : "progress_loading"));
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
    private String reachedText() {
        long reached = work.reached;
        if (!work.more || reached <= 0 || reached >= demandWindow.until) return null;
        List<ChatSearchIndex.Match> active = activeMatches();
        if (!active.isEmpty() && reached > active.get(active.size() - 1).message.timestamp) return null;
        return activity.getString(string(activity, "searched_to"),
                DateFormat.getMediumDateFormat(activity).format(new Date(reached)));
    }

    private Set<String> computeCandidates(ChatCache cache, ChatQuery.FilterSpec spec, ChatQuery parsed) {
        if (!isGlobal()) {
            String id = roomId();
            return id == null ? Collections.emptySet() : Collections.singleton(id);
        }
        Set<String> out = new LinkedHashSet<>();
        boolean communities = spec.inRoomId != null || spec.kinds.contains("type.COMMUNITY");
        for (ChatPeople.Member r : cache.rooms) {
            if (!(r.readable || (r.status == ChatRooms.Status.UNKNOWN && !r.denied))) continue;
            if (r.type == ChatRooms.Type.COMMUNITY && !communities) continue;
            if (parsed == null || parsed.reaches(r, cache.currentUserId, cache.names)) out.add(r.id);
        }
        return out;
    }

    private void updateDemand(long delay) {
        if (closing || navigating || loading || readFailed) return;
        if (!isGlobal()) {
            String id = roomId();
            if (id == null) return;
            String key = "room:" + id + "\0" + demandWindow.from + ":" + demandWindow.until;
            directory.demand(this, ChatDemand.chats(key, Collections.singleton(id), demandWindow), 0);
            return;
        }
        if (activeFilters.inRoomId != null) {
            directory.demand(this, ChatDemand.chats("in:" + displayedKey, demandCandidates, demandWindow), 0);
            return;
        }
        if (activeTab == Tab.CHATS) {
            directory.demand(this, null, 0);
            return;
        }
        String tabGroup = activeTab == Tab.ALL ? Tab.MESSAGES.name() : activeTab.name();
        if (demandQuery != null) {
            if (demandSingleAscii) {
                directory.demand(this, null, 0);
                return;
            }
            List<ChatSearchIndex.Match> active = activeMatches();
            // Do not fetch older chats while local matches already answer the query; wait for scroll or tap.
            if (!fetchMore && !active.isEmpty()) {
                directory.demand(this, null, 0);
                return;
            }
            // Nothing unread in this date/room scope means no network call is needed.
            if (active.isEmpty() && !demandHasUnread) {
                directory.demand(this, null, 0);
                return;
            }
            directory.demand(this, ChatDemand.results(displayedKey + "\0" + tabGroup,
                    demandCandidates, demandWindow, settledTime(), demandQuery), delay);
            return;
        }
        if (!fetchMore) {
            directory.demand(this, null, 0);
            return;
        }
        directory.demand(this, ChatDemand.results("browse\0" + tabGroup,
                demandCandidates, demandWindow, settledTime(), null), 0);
    }

    private long settledTime() {
        List<ChatSearchIndex.Match> active = activeMatches();
        int target = Math.min(renderedLimit, fetchTarget);
        return active.size() >= target && target > 0 ? active.get(target - 1).message.timestamp : 0;
    }

    private boolean hasMoreHistoryAvailable() {
        if (activeTab == Tab.CHATS || activeTab == Tab.MEMBERS || activeTab == Tab.PINS) return false;
        return work.more || (demandHasUnread && directory.canFetch());
    }

    private void continueSearching() {
        if (closing || navigating) return;
        fetchMore = true;
        int total = activeMatches().size();
        fetchTarget = Math.max(fetchTarget, total + FETCH_STEP);
        if (renderedLimit <= total) renderedLimit = total + PAGE_SIZE;
        directory.further();
        updateDemand(0);
        renderUi(false);
    }

    private boolean showWarmBrowse() {
        if (!isGlobal() || pendingRestore != null || observed == null || observed.browse == null) return false;
        worker.cache = observed;
        loading = false;
        resultVersion++;
        totalAvailableMessages = observed.index.totalMessages();
        eligibleIds = observed.index.ids;
        messageMatches = observed.browse.messages;
        mediaMatches = observed.browse.media;
        linkMatches = observed.browse.links;
        pinMatches = observed.browse.pins;
        peopleOrChats = allRooms = observed.rooms;
        roomById = observed.roomById;
        allSenders = observed.index.senders;
        currentUserId = observed.currentUserId;
        currentNames = observed.names;
        demandCandidates = computeCandidates(observed, activeFilters, null);
        demandWindow = ChatHistoryCursor.Window.ALL;
        demandQuery = null;
        demandSingleAscii = false;
        demandHasUnread = observed.hasUnread(demandCandidates, demandWindow);
        displayedKey = "\0" + activeFilters.signature();
        return true;
    }

    private final Runnable runSearch = this::submitQuery;
    private final ChatSearchWorker worker = new ChatSearchWorker();
    private final Activity activity;
    private final ViewGroup content;
    private final ChatQuery.ScopeKind scopeKind;
    private final Object session;
    private final ChatSearch.Snapshot roomSnapshot;
    private final Object homeScreen;
    private final ChatSearch.HomeSessionState homeState;
    private final ChatSearch.GlobalReturnState pendingRestore;
    private final List<String> recents;
    private final Runnable onClosed;
    private final Geometry geometry;
    private final ChatSearchMotion motion;
    private final ChatBackGuard backGuard;
    private int headerBackground;

    private Overlay root;
    private LinearLayout header;
    private View back;
    private LinearLayout pill;
    private ImageView searchGlass;
    private ChatSearchField pillScroller;
    private final ChatPillAvatars roomAvatars = new ChatPillAvatars();
    private LinearLayout filterChips;
    private final ChatPillAvatars pillAvatars = new ChatPillAvatars();
    private boolean restoringHeader;
    private int collapsedPillScrollX;
    private Tab lastRevealedTab;
    private EditText input;
    private ChatClearButton clear;
    private ChatLoadingBar progressBar;
    private FrameLayout slidersAnchor;
    private ImageView slidersIcon;
    private TextView slidersBadge;
    private LinearLayout panel;
    private HorizontalScrollView tabScroller;
    private LinearLayout tabStrip;
    private TextView singleTabHeading;
    private TextView warningBanner;
    private ChatSectionPager pager;
    // The views of the section on screen. Each section has its own. See activatePage.
    private TextView status;
    private LinearLayout emptyState;
    private ImageView emptyIcon;
    private TextView emptyTitle;
    private TextView emptyBody;
    private TextView emptyAction;
    private final Map<Tab, ChatResultPage> pages = new java.util.EnumMap<>(Tab.class);
    private FrameLayout listStage;
    private ChatStickyDate stickyDate;
    private ChatResultPage suggestionsPage;
    private ChatResultPage page;
    private int resultVersion;
    private ListView list;
    private TextView coverage;
    private TextView keepSearching;
    private LinearLayout bar;
    private TextView count;
    private View listButton, older, newer;
    private ChatSearchRows rows;
    private ChatFilters filters;

    private final Map<View, Integer> hiddenViews = new java.util.IdentityHashMap<>();
    private int browseStripScrollX;
    private int resultStripScrollX;

    private boolean expanded = true;
    private boolean moving;
    private boolean closing;
    private boolean navigating;
    private String navigatingRoomId;
    private String navigatingEventId;
    private ChatJump jump;
    private boolean destinationFilled;
    private boolean revealing;
    private DestinationWatch destinationWatch;
    private boolean editorFocused;
    private boolean loading = true;
    private boolean readFailed;
    private boolean cacheAvailable = true;
    private boolean pinsSupported;
    private ScrollAnchor pendingScrollRestore;
    private int pendingTabScrollX = -1;

    private ChatFilters.DraftFilter draftFilter;
    private ChatQuery.FilterSpec draftSelections;
    private TextView applySelection;
    private String savedQueryBeforeDraft = "";
    private String draftInputText = "";
    private List<ChatPeople.Member> allRooms = Collections.emptyList();
    private Map<String, ChatPeople.Member> roomById = Collections.emptyMap();
    private String currentUserId;
    private List<ChatSearchIndex.SenderOption> allSenders = Collections.emptyList();
    private Map<String, Integer> roomMatchCounts = Collections.emptyMap();

    private String queryText = "";
    private String displayedKey = "";
    private ChatQuery.FilterSpec activeFilters = ChatQuery.FilterSpec.EMPTY;
    private Tab activeTab;
    private Tab priorBrowseTab;
    private boolean explicitContentTab;
    private int renderedLimit = PAGE_SIZE;

    private List<?> roomMessages;
    private List<ChatSearchIndex.Match> messageMatches = Collections.emptyList();
    private List<ChatSearchIndex.Match> mediaMatches = Collections.emptyList();
    private List<ChatSearchIndex.Match> pinMatches = Collections.emptyList();
    private List<ChatSearchIndex.Match> linkMatches = Collections.emptyList();
    private List<String> unresolvedPins = Collections.emptyList();
    private List<ChatPeople.Member> peopleOrChats = Collections.emptyList();
    private List<String> highlightTerms = Collections.emptyList();
    private java.util.Set<String> eligibleIds = Collections.emptySet();
    private int totalAvailableMessages;
    private String activeWarningKey;
    private String activeWarningArg;

    private volatile int revision;
    private int current = -1;
    private String currentEventId;
    private int bottomOffset;

    private ChatSearchMode(Activity activity, ViewGroup content, View anchor,
                           ChatQuery.ScopeKind scopeKind, Object session,
                           ChatSearch.Snapshot roomSnapshot, Object homeScreen,
                           ChatSearch.HomeSessionState homeState,
                           ChatSearch.GlobalReturnState restore,
                           List<String> recents, Runnable onClosed) {
        this.activity = activity;
        this.content = content;
        this.scopeKind = scopeKind;
        this.session = session;
        this.roomSnapshot = roomSnapshot;
        this.homeScreen = homeScreen;
        this.homeState = homeState;
        ChatSearch.HOME_STATE.syncSession(session);
        this.directory = ChatSearch.HOME_STATE.directory;
        directory.prepare(activity, session);
        this.pendingRestore = restore;
        this.recents = recents;
        this.onClosed = onClosed;
        this.roomMessages = roomSnapshot == null ? null : roomSnapshot.messages;
        this.geometry = new Geometry(content, anchor, scopeKind == ChatQuery.ScopeKind.GLOBAL);
        this.motion = new ChatSearchMotion(activity, ui);
        this.backGuard = new ChatBackGuard(activity, this::onBack);
        this.activeTab = defaultBrowseTab();
        this.priorBrowseTab = this.activeTab;
    }

    static ChatSearchMode openRoom(View anchor, ChatSearch.Snapshot snapshot,
                                   List<String> recents, String section, Runnable onClosed) {
        Activity activity = activity(anchor.getContext());
        if (activity == null) return null;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return null;
        ChatQuery.ScopeKind kind = snapshot.group ? ChatQuery.ScopeKind.GROUP : ChatQuery.ScopeKind.DIRECT;
        ChatSearchMode mode = new ChatSearchMode(activity, (ViewGroup) content, anchor, kind,
                snapshot.session, snapshot, null, null, null, recents, onClosed);
        if (section != null) {
            mode.activeTab = Tab.valueOf(section);
            mode.explicitContentTab = true;
        }
        mode.sampleHeaderColor();
        return mode.closing ? null : mode;
    }

    static ChatSearchMode openGlobal(View anchor, Object session, Object homeScreen,
                                     ChatSearch.HomeSessionState homeState,
                                     ChatSearch.GlobalReturnState restore, Runnable onClosed) {
        Activity activity = activity(anchor.getContext());
        if (activity == null) return null;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return null;
        ChatSearchMode mode = new ChatSearchMode(activity, (ViewGroup) content, anchor,
                ChatQuery.ScopeKind.GLOBAL, session, null, homeScreen, homeState, restore,
                homeState.recentQueries, onClosed);
        mode.sampleHeaderColor();
        return mode.closing ? null : mode;
    }

    // ---- Scope helpers ------------------------------------------------------------------------

    private boolean isGlobal() {
        return scopeKind == ChatQuery.ScopeKind.GLOBAL;
    }

    private String roomId() {
        return roomSnapshot == null ? null : roomSnapshot.roomId;
    }

    private String roomName() {
        return roomSnapshot == null ? "" : roomSnapshot.roomName;
    }

    private Tab defaultBrowseTab() {
        if (scopeKind == ChatQuery.ScopeKind.GLOBAL) return Tab.ALL;
        if (scopeKind == ChatQuery.ScopeKind.GROUP) return Tab.MEMBERS;
        return Tab.MESSAGES;
    }

    private Tab defaultResultTab() {
        if (scopeKind == ChatQuery.ScopeKind.GLOBAL && activeFilters.inRoomId == null) return Tab.ALL;
        return Tab.MESSAGES;
    }

    private boolean hasActiveSearch() {
        return !queryText.isEmpty() || !activeFilters.isEmpty();
    }

    boolean isForRoom(ChatSearch.Snapshot next) {
        return !isGlobal() && next != null && next.session == session
                && roomSnapshot != null && roomSnapshot.roomId.equals(next.roomId);
    }

    boolean isForSession(Object activeSession) {
        return activeSession != null && activeSession == session;
    }

    boolean isNavigating() {
        return navigating;
    }

    /**
     * Called whenever Reddit's chat below the results has something new to show. The results stay until the messages
     * are there and have stopped moving. Showing the chat earlier means an empty page that then jumps.
     */
    void onDestinationReady(ChatSearch.Snapshot chat, View chatHeader) {
        if (!navigating || closing || revealing || chat == null) return;
        if (navigatingRoomId != null && !navigatingRoomId.equals(chat.roomId)) return;
        destinationFilled |= !chat.messages.isEmpty();
        // Its movement would look like the chat still changing.
        if (destinationLoaded()) progressBar.setBusy(false);
        if (homeState != null) homeState.arrived(ChatSearch.model(chat));
        if (destinationWatch != null) return;
        destinationWatch = new DestinationWatch(chatHeader);
        destinationWatch.start();
    }

    private boolean destinationLoaded() { return jump == null ? destinationFilled : jump.loaded(); }

    /** Follows the covered chat frame by frame until it has come to rest. */
    private final class DestinationWatch implements Runnable, android.view.ViewTreeObserver.OnDrawListener {
        private static final long QUIET_MS = 48, SETTLE_MS = 240, WITHOUT_TARGET_MS = 700, HOME_MS = 650;
        private final View chatHeader;
        private final int[] place = new int[2];
        private final long started = android.os.SystemClock.uptimeMillis();
        private long moved = started, loaded;
        private int x = Integer.MIN_VALUE;

        DestinationWatch(View chatHeader) { this.chatHeader = chatHeader; }

        void start() {
            root.getViewTreeObserver().addOnDrawListener(this);
            root.postOnAnimation(this);
        }

        void stop() {
            root.removeCallbacks(this);
            if (root.getViewTreeObserver().isAlive()) root.getViewTreeObserver().removeOnDrawListener(this);
        }

        @Override public void onDraw() { moved = android.os.SystemClock.uptimeMillis(); }

        @Override public void run() {
            if (!navigating || closing || revealing) return;
            long now = android.os.SystemClock.uptimeMillis();
            chatHeader.getLocationOnScreen(place);
            if (place[0] != x) {
                x = place[0];
                moved = now;
            }
            // A reply lives in its thread, so the list never holds it. An empty chat never holds anything.
            boolean there = (destinationLoaded() && (jump == null || jump.settled()))
                    || (now - started >= WITHOUT_TARGET_MS && (destinationFilled || navigatingEventId == null));
            // Reddit drops Chats home once its own transition has ended. Before that it can still be seen.
            there &= !ChatHomeLauncher.shown() || now - started >= HOME_MS;
            if (there && loaded == 0) loaded = now;
            if (there && (now - Math.max(moved, loaded) >= QUIET_MS || now - loaded >= SETTLE_MS)) {
                revealDestination();
            } else {
                root.postOnAnimation(this);
            }
        }
    }

    private void stopDestinationWatch() {
        if (destinationWatch != null) destinationWatch.stop();
        destinationWatch = null;
    }

    private void revealDestination() {
        if (!navigating || closing || revealing) return;
        revealing = true;
        stopDestinationWatch();
        progressBar.setBusy(false);
        motion.slideInChat(content, root, header, panel, headerBackground, this::completeNavigation);
    }

    void completeNavigation() {
        if (!navigating) return;
        navigating = false;
        navigatingRoomId = null;
        ChatSearch.clearNavigatingGlobal(this);
        close(false);
    }

    void setRoomMessages(List<?> next) {
        if (closing || isGlobal() || next == roomMessages) return;
        roomMessages = next;
        queueQuery(0);
    }

    /** Reopens the full search screen when collapsed to the match bar (e.g. tapping header search icon). */
    void reopen() {
        if (moving || closing || expanded || bar == null || header == null || panel == null) return;
        expanded = true;
        header.setVisibility(View.VISIBLE);
        panel.setVisibility(View.VISIBLE);
        restoringHeader = true;
        root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                pillScroller.scrollTo(collapsedPillScrollX, 0);
                restoringHeader = false;
                return true;
            }
        });
        hideUnderlying();
        motion.reopenRoom(root, header, panel, bar, geometry.iconX, geometry.height, null);
    }

    // ---- Lifecycle ----------------------------------------------------------------------------

    private void sampleHeaderColor() {
        int fallback = color(activity, "rdt_toolbar_color");
        if (isGlobal()) {
            show(fallback);
            return;
        }
        int[] window = new int[2];
        content.getLocationInWindow(window);
        int x = window[0] + Math.max(0, content.getWidth() - dp(activity, 3));
        int y = window[1] + Math.max(0, geometry.top + dp(activity, 3));
        // A lost PixelCopy callback must not leave an invisible owner blocking future taps.
        Runnable timeout = () -> { if (!closing && root == null) show(fallback); };
        ui.postDelayed(timeout, 120);
        Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(activity.getWindow(), new Rect(x, y, x + 1, y + 1), pixel, result -> {
                ui.removeCallbacks(timeout);
                int sampled = result == PixelCopy.SUCCESS ? pixel.getPixel(0, 0) : fallback;
                pixel.recycle();
                if (!closing && root == null) show(Color.alpha(sampled) == 255 ? sampled : fallback);
            }, ui);
        } catch (RuntimeException exception) {
            ui.removeCallbacks(timeout);
            pixel.recycle();
            show(fallback);
        }
    }

    private void show(int background) {
        if (!content.isAttachedToWindow()) {
            finish();
            return;
        }
        try {
            headerBackground = background;
            restoringHeader = pendingRestore != null;
            if (isGlobal() && pendingRestore != null) motion.captureChat(content);
            build(background);
            directory.watch(directoryReady);
            observed = directory.snapshot;
            boolean hydrated = applyRestoreIfPresent() || showWarmBrowse();
            if (hydrated) {
                renderUi(false);
            }
            content.addView(root, new FrameLayout.LayoutParams(-1, -1));
            if (Diagnostics.RECORDING) Diagnostics.event("search surface attached");
            registerBack();

            if (hydrated) {
                scheduleScrollRestoreOnLayout();
            }
            if (isGlobal() && pendingRestore != null) {
                hideUnderlying();
                motion.popBackToResults(content, root, header, panel, () -> {
                    if (restoringHeader) {
                        pillScroller.scrollTo(pendingRestore.pillScrollX, 0);
                        tabScroller.scrollTo(pendingRestore.tabScrollX, 0);
                        restoringHeader = false;
                    }
                }, () -> {
                    // A restored screen sets no demand until a fresh query runs.
                    if (!closing && !navigating) queueQuery(0);
                });
            } else {
                root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        root.getViewTreeObserver().removeOnPreDrawListener(this);
                        animateOpen();
                        if (!hydrated || (isGlobal() && worker.cache != observed)) {
                            if (isGlobal() && observed == null && !directory.incomplete) renderUi(false);
                            else queueQuery(0);
                        }
                        return true;
                    }
                });
            }
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not open chat search", exception);
            finish();
        }
    }

    private boolean applyRestoreIfPresent() {
        if (pendingRestore == null || !isGlobal()) return false;
        activeFilters = pendingRestore.filters == null ? ChatQuery.FilterSpec.EMPTY : pendingRestore.filters;
        filters.restore(activeFilters);
        queryText = pendingRestore.query == null ? "" : pendingRestore.query;
        explicitContentTab = pendingRestore.explicitContentTab;
        renderedLimit = Math.max(PAGE_SIZE, pendingRestore.renderedLimit);
        if (pendingRestore.tabKey != null) {
            try {
                activeTab = Tab.valueOf(pendingRestore.tabKey);
            } catch (IllegalArgumentException ignored) {}
        }
        displayedKey = queryText + "\0" + activeFilters.signature();
        pendingScrollRestore = new ScrollAnchor(pendingRestore.scrollIndex, pendingRestore.scrollTop);
        pendingTabScrollX = pendingRestore.tabScrollX;
        if (!queryText.isEmpty()) {
            input.removeTextChangedListener(this);
            input.setText(queryText);
            input.setSelection(queryText.length());
            input.addTextChangedListener(this);
            clear.setText(true);
        }
        if (pendingRestore.renderedSnapshot instanceof RenderedSnapshot) {
            resultVersion++;
            RenderedSnapshot snap = (RenderedSnapshot) pendingRestore.renderedSnapshot;
            worker.cache = snap.cache;
            loading = false;
            readFailed = false;
            cacheAvailable = snap.cache.cacheAvailable;
            pinsSupported = false;
            totalAvailableMessages = snap.cache.index.totalMessages();
            eligibleIds = snap.cache.index.ids;
            messageMatches = snap.messageMatches;
            mediaMatches = snap.mediaMatches;
            pinMatches = snap.pinMatches;
            linkMatches = snap.linkMatches;
            unresolvedPins = snap.unresolvedPins;
            peopleOrChats = snap.peopleOrChats;
            allRooms = snap.cache.rooms;
            roomById = snap.cache.roomById;
            currentUserId = snap.cache.currentUserId;
            currentNames = snap.cache.names;
            allSenders = snap.allSenders;
            updateFilterAffordances();
            roomMatchCounts = snap.roomMatchCounts;
            highlightTerms = snap.highlightTerms;
            activeWarningKey = snap.warningKey;
            activeWarningArg = snap.warningArg;
            ensureTabCompatible();
            return true;
        }
        updateFilterAffordances();
        return false;
    }

    private void scheduleScrollRestoreOnLayout() {
        final ScrollAnchor anchor = pendingScrollRestore;
        final int tabX = pendingTabScrollX;
        if (anchor == null && tabX < 0) return;
        list.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (closing || list.getHeight() <= 0) return;
                list.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                if (anchor != null && pendingScrollRestore == anchor && rows.getCount() > 0) {
                    int clamped = Math.min(Math.max(0, anchor.index), rows.getCount() - 1);
                    list.setSelectionFromTop(clamped, anchor.top);
                    pendingScrollRestore = null;
                    // This runs after layout and before the first frame is drawn. Lay the list out at the restored
                    // place now, so its rows and the date above them are right in that frame (search contract I05).
                    layoutNow(list);
                    updateStickyDate();
                    if (stickyDate != null) stickyDate.settle();
                }
                if (tabX >= 0 && pendingTabScrollX == tabX) {
                    tabScroller.scrollTo(tabX, 0);
                    pendingTabScrollX = -1;
                }
            }
        });
    }

    void close(boolean animate) {
        if (closing) return;
        if (animate) rememberQuery();
        closing = true;
        revision++;
        ui.removeCallbacks(runSearch);
        if (filters != null) filters.dismissAll();
        ChatSearchHighlight.clear();
        hideKeyboard();
        if (!animate || root == null || !root.isAttachedToWindow()) {
            finish();
            return;
        }
        animateClose();
    }

    private void finish() {
        closing = true;
        navigating = false;
        navigatingRoomId = null;
        stopDestinationWatch();
        ChatSearch.clearNavigatingGlobal(this);
        ui.removeCallbacksAndMessages(null);
        motion.dispose(root, header, panel, bar);
        if (progressBar != null) progressBar.dispose();
        directory.unwatch(directoryReady);
        directory.attend(this, false, true);
        directory.demand(this, null, 0);
        roomAvatars.clear();
        worker.close();
        pillAvatars.clear();
        if (filters != null) filters.dismissAll();
        exposeUnderlying();
        ChatSearchHighlight.clear();
        unregisterBack();
        if (root != null && root.getParent() == content) content.removeView(root);
        roomMessages = null;
        onClosed.run();
    }

    // ---- Views --------------------------------------------------------------------------------

    private void build(int background) {
        Context ctx = activity;
        int iconColor = color(ctx, "rdt_nav_icon_color");
        int hintColor = color(ctx, "rdt_hint_text_color");
        int fieldColor = color(ctx, "rdt_field_color");
        int lineColor = color(ctx, "rdt_line_color");
        int primaryColor = accent(ctx);
        int bodyColor = color(ctx, "rdt_body_text_color");

        root = new Overlay(ctx);
        if (isGlobal()) root.setBackgroundColor(background);
        root.setTranslationZ(dp(ctx, 16));
        if (Build.VERSION.SDK_INT >= 28) {
            root.setAccessibilityPaneTitle(ctx.getString(string(ctx, "title")));
        }

        // Top search bar: Back | Pill (Glass + Scrollable[FilterPills + EditText] + Clear) | Circular Sliders
        header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(background);
        header.setClickable(true);
        header.setPaddingRelative(dp(ctx, 4), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        FrameLayout.LayoutParams headerParams = new FrameLayout.LayoutParams(-1, geometry.height);
        headerParams.topMargin = geometry.top;
        root.addView(header, headerParams);
        progressBar = new ChatLoadingBar(header, accent(ctx), dp(ctx, 2));

        back = iconButton(ctx, "icon_arrow_back_24", iconColor, "close");
        if (Diagnostics.RECORDING) Diagnostics.watch(back, "search.back");
        back.setOnClickListener(v -> onBack());
        header.addView(back, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));

        pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(dp(ctx, 40));
        GradientDrawable pillShape = new GradientDrawable();
        pillShape.setCornerRadius(dp(ctx, 20));
        pillShape.setColor(fieldColor);
        pill.setBackground(pillShape);
        // Chips scroll under the rounded ends instead of over them.
        pill.setClipToOutline(true);

        searchGlass = new ImageView(ctx);
        searchGlass.setImageResource(icon(ctx, "icon_search_24"));
        searchGlass.setImageTintList(ColorStateList.valueOf(hintColor));
        searchGlass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams glassParams = new LinearLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18));
        glassParams.setMarginStart(dp(ctx, 12));
        glassParams.setMarginEnd(dp(ctx, 6));
        pill.addView(searchGlass, glassParams);

        pillScroller = new ChatSearchField(ctx);
        filterChips = pillScroller.chips;
        input = pillScroller.editor;
        input.setBackground(null);
        input.setPadding(dp(ctx, 2), 0, dp(ctx, 4), 0);
        input.setMinWidth(0);
        input.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        input.setIncludeFontPadding(false);
        input.setTextAppearance(resource(ctx, "style", "TextAppearance.RedditBase.Body"));
        input.setTextColor(bodyColor);
        input.setHintTextColor(hintColor);
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(primaryColor);
            cursor.setSize(dp(ctx, 2), dp(ctx, 20));
            input.setTextCursorDrawable(cursor);
        }
        String hint = baseSearchHint();
        input.setHint(hint);
        input.setContentDescription(hint);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        input.setOnFocusChangeListener((v, hasFocus) -> {
            editorFocused = hasFocus;
            if (!closing && !isGlobal() && !hasActiveSearch()) {
                renderUi(false);
            }
        });
        if (Diagnostics.RECORDING) Diagnostics.watch(input, "search.editor");
        input.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            if (draftFilter != null) {
                commitInlineFilter(draftSelections);
                return true;
            }
            rememberQuery();
            if (!isGlobal() && activeTab == Tab.MESSAGES && !messageMatches.isEmpty()) {
                jumpRoomMessage(messageMatches.get(0));
            } else {
                hideKeyboard();
            }
            return true;
        });
        input.setOnKeyListener((v, key, event) -> {
            if (key == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN
                    && input.getText().length() == 0) {
                if (draftFilter != null) {
                    String last = draftFilter == ChatFilters.DraftFilter.FROM ? draftSelections.fromSenderId
                            : draftFilter == ChatFilters.DraftFilter.IN_CHAT ? draftSelections.inRoomId
                            : draftFilter == ChatFilters.DraftFilter.KIND ? draftSelections.kinds.latest()
                            : draftSelections.hasType;
                    if (last == null) cancelInlineFilter();
                    else toggleDraft(last, null);
                    return true;
                }
                if (!activeFilters.isEmpty()) {
                    filters.removeLastActive();
                    return true;
                }
            }
            return false;
        });

        pill.addView(pillScroller, new LinearLayout.LayoutParams(0, -1, 1f));

        View erase = iconButton(ctx, "icon_close_24", hintColor, "clear");
        if (Diagnostics.RECORDING) Diagnostics.watch(erase, "search.erase");
        erase.setOnClickListener(v -> {
            // Clearing text leaves active filters intact per spec.
            input.setText("");
            input.requestFocus();
            showKeyboard();
        });
        clear = new ChatClearButton(ctx, erase);
        pill.addView(clear, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

        LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(0, dp(ctx, 40), 1);
        pillParams.setMarginEnd(dp(ctx, 6));
        header.addView(pill, pillParams);

        // Separate trailing circular sliders button (>= 48dp touch target) with badge
        slidersAnchor = new FrameLayout(ctx);
        slidersAnchor.setClickable(true);
        slidersAnchor.setFocusable(true);
        CharSequence filterDesc = ctx.getText(string(ctx, "action_filters"));
        slidersAnchor.setContentDescription(filterDesc);
        slidersAnchor.setTooltipText(filterDesc);
        if (Diagnostics.RECORDING) Diagnostics.watch(slidersAnchor, "search.filters");
        slidersAnchor.setOnClickListener(v -> openFilterMenu());

        slidersIcon = new ImageView(ctx);
        slidersIcon.setScaleType(ImageView.ScaleType.CENTER);
        slidersIcon.setImageResource(icon(ctx, "icon_filter_24"));
        slidersIcon.setImageTintList(ColorStateList.valueOf(bodyColor));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(fieldColor);
        slidersIcon.setBackground(circle);
        slidersIcon.setForeground(ctx.getDrawable(attribute(ctx, android.R.attr.selectableItemBackgroundBorderless)));
        slidersAnchor.addView(slidersIcon, new FrameLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40), Gravity.CENTER));

        slidersBadge = text(ctx, "Meta");
        slidersBadge.setTextColor(Color.WHITE);
        slidersBadge.setTypeface(slidersBadge.getTypeface(), Typeface.BOLD);
        slidersBadge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(primaryColor);
        slidersBadge.setBackground(badgeBg);
        slidersBadge.setVisibility(View.GONE);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18), Gravity.TOP | Gravity.END);
        bp.topMargin = dp(ctx, 2);
        bp.setMarginEnd(dp(ctx, 2));
        slidersAnchor.addView(slidersBadge, bp);
        header.addView(slidersAnchor, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));
        applySelection = text(ctx, "Body.Small");
        applySelection.setText(string(ctx, "apply"));
        applySelection.setTypeface(applySelection.getTypeface(), Typeface.BOLD);
        applySelection.setGravity(Gravity.CENTER);
        applySelection.setTextColor(accent(ctx));
        applySelection.setMinWidth(dp(ctx, 48));
        applySelection.setVisibility(View.GONE);
        if (Diagnostics.RECORDING) Diagnostics.watch(applySelection, "search.apply");
        applySelection.setOnClickListener(v -> commitInlineFilter(draftSelections));
        header.addView(applySelection, new LinearLayout.LayoutParams(-2, dp(ctx, 48)));

        buildPanel(ctx, background, lineColor);
        buildMatchBar(ctx, background, iconColor, lineColor);

        filters = new ChatFilters(ctx, root, scopeKind, this);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            applyBottomInset(obscuredBottom(insets));
            return insets;
        });
        input.addTextChangedListener(this);
        followKeyboard();
        renderUi(true);
    }

    private void buildPanel(Context ctx, int background, int lineColor) {
        int foreground = color(ctx, "rdt_body_text_color");

        panel = new LinearLayout(ctx);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(background);
        panel.setClickable(true);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -1);
        params.topMargin = geometry.top + geometry.height;
        root.addView(panel, params);

        // Single horizontally scrollable category tab strip
        tabScroller = new HorizontalScrollView(ctx);
        tabScroller.setHorizontalScrollBarEnabled(false);
        tabScroller.setFillViewport(false);
        tabScroller.setFocusable(false);
        // A tab shows its state with the underline alone.
        tabScroller.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        tabStrip = new ChatSearchTabs.Strip(ctx);
        tabStrip.setPaddingRelative(dp(ctx, 8), 0, dp(ctx, 24), 0);
        tabScroller.addView(tabStrip, new ViewGroup.LayoutParams(-2, -2));
        panel.addView(tabScroller, new LinearLayout.LayoutParams(-1, -2));

        // Heading shown when active filters narrow down to a single category
        singleTabHeading = text(ctx, "Body.Small");
        singleTabHeading.setTypeface(singleTabHeading.getTypeface(), Typeface.BOLD);
        singleTabHeading.setTextColor(foreground);
        singleTabHeading.setGravity(Gravity.CENTER_VERTICAL);
        singleTabHeading.setMinHeight(dp(ctx, 44));
        singleTabHeading.setPaddingRelative(dp(ctx, 16), dp(ctx, 6), dp(ctx, 16), dp(ctx, 6));
        singleTabHeading.setVisibility(View.GONE);
        panel.addView(singleTabHeading);

        View divider = new View(ctx);
        divider.setBackgroundColor(lineColor);
        panel.addView(divider, new LinearLayout.LayoutParams(-1, Math.max(1, dp(ctx, 1) / 2)));

        // Inline warning banner for scope conflict / unsupported operator / invalid date
        warningBanner = text(ctx, "Body.Small");
        warningBanner.setTextColor(color(ctx, "rdt_ds_color_caution"));
        warningBanner.setPaddingRelative(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), dp(ctx, 8));
        warningBanner.setVisibility(View.GONE);
        panel.addView(warningBanner);

        pager = new ChatSectionPager(ctx, new SectionTurns());
        panel.addView(pager, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private void activatePage() {
        ChatResultPage next = draftFilter == null ? pages.get(activeTab) : suggestionsPage;
        if (next != null && next == page) return;
        if (page != null) list.fling(0);
        if (next == null) {
            next = createPage(activity);
            if (draftFilter == null) pages.put(activeTab, next);
            else suggestionsPage = next;
        }
        if (page != null && pendingScrollRestore == null) {
            renderedLimit = next.version == resultVersion ? next.limit : PAGE_SIZE;
        }
        page = next;
        list = page.list;
        rows = page.rows;
        coverage = page.coverage;
        keepSearching = page.keepSearching;
        status = page.status;
        emptyState = page.emptyState;
        emptyIcon = page.emptyIcon;
        emptyTitle = page.emptyTitle;
        emptyBody = page.emptyBody;
        emptyAction = page.emptyAction;
        listStage = page.listStage;
        stickyDate = page.stickyDate;
        list.setPadding(0, 0, 0, bottomOffset);
        int step = turnStep;
        turnStep = 0;
        pager.show(page, draftFilter == null ? step : 0);
    }

    /** The side from which the next section slides in. Zero when it just replaces the current one. */
    private int turnStep;
    private Tab turnedFrom;

    private final class SectionTurns implements ChatSectionPager.Host {
        @Override public boolean turn(int step) {
            if (navigating || closing || moving || draftFilter != null || tabScroller.getVisibility() != View.VISIBLE) {
                return false;
            }
            List<Tab> tabs = visibleTabs();
            int next = tabs.indexOf(activeTab) + step;
            if (next < 0 || next >= tabs.size()) return false;
            if (keyboardVisible()) hideKeyboard();
            turnedFrom = activeTab;
            turnStep = step;
            activeTab = tabs.get(next);
            renderUi(false);
            return true;
        }

        @Override public void turned(boolean stayed) {
            if (closing || draftFilter != null) return;
            if (stayed) {
                explicitContentTab = true;
                updateDemand(0);
            } else if (turnedFrom != null && visibleTabs().contains(turnedFrom)) {
                activeTab = turnedFrom;
                renderUi(false);
            }
            turnedFrom = null;
        }

        @Override public void moved(float remaining) {
            ChatSearchTabs.move(tabStrip, turnedFrom, remaining);
        }
    }

    private ChatResultPage createPage(Context ctx) {
        ChatResultPage next = new ChatResultPage(ctx, headerBackground, PAGE_SIZE,
                new ChatSearchRows(ctx, session, this), this::continueSearching);
        ListView list = next.list;
        if (Diagnostics.RECORDING) Diagnostics.delegated(list, "search.results");
        list.setOnItemClickListener((parent, view, position, id) -> onRowClicked(position));
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override public void onScrollStateChanged(AbsListView view, int scrollState) {
                if (scrollState == SCROLL_STATE_TOUCH_SCROLL) {
                    if (keyboardVisible()) hideKeyboard();
                    if (view == ChatSearchMode.this.list && draftFilter == null && view.isShown() && !loading) {
                        userScrolled = true;
                        if (view.getCount() > 1 && view.getLastVisiblePosition() >= view.getCount() - 2) {
                            maybeLoadMorePage(true);
                        }
                    }
                } else if (scrollState == SCROLL_STATE_IDLE) {
                    userScrolled = false;
                    glanceSoon();
                }
            }

            @Override public void onScroll(AbsListView view, int firstVisible, int visibleCount, int totalCount) {
                if (view != ChatSearchMode.this.list) return;
                updateStickyDate();
                if (draftFilter == null && view.isShown() && !loading
                        && totalCount > 1 && firstVisible + visibleCount >= totalCount - 4) {
                    maybeLoadMorePage(userScrolled);
                }
            }
        });
        pager.addView(next, new FrameLayout.LayoutParams(-1, -1));
        return next;
    }

    private static final long GLANCE_MS = 250;
    private final Runnable glance = this::glance;

    private void glanceSoon() {
        if (!isGlobal()) return;
        ui.removeCallbacks(glance);
        ui.postDelayed(glance, GLANCE_MS);
    }

    /** Chats that rest on screen show their last message. Chats that only scroll past ask for nothing. */
    private void glance() {
        if (closing || navigating || loading || !list.isShown()) return;
        List<String> visible = new ArrayList<>();
        int last = Math.min(list.getLastVisiblePosition(), rows.getCount() - 1);
        for (int i = Math.max(0, list.getFirstVisiblePosition()); i <= last; i++) {
            ChatSearchRows.Item item = rows.getItem(i);
            if (item.type == ChatSearchRows.TYPE_PERSON && item.person.readable) visible.add(item.person.id);
        }
        directory.glance(visible);
    }

    private void updateStickyDate() {
        if (stickyDate == null) return;
        boolean show = draftFilter == null && !loading && !readFailed
                && (activeTab == Tab.MESSAGES || activeTab == Tab.ALL);
        stickyDate.update(list, rows, show);
    }

    private void buildMatchBar(Context ctx, int background, int iconColor, int lineColor) {
        bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setBackgroundColor(background);
        bar.setClickable(true);
        View rule = new View(ctx);
        rule.setBackgroundColor(lineColor);
        bar.addView(rule, new LinearLayout.LayoutParams(-1, Math.max(1, dp(ctx, 1) / 2)));

        LinearLayout controls = new LinearLayout(ctx);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        count = text(ctx, "Body");
        count.setTextColor(color(ctx, "rdt_meta_text_color"));
        count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        count.setSingleLine(true);
        count.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(0, -2, 1);
        countParams.setMarginStart(dp(ctx, 16));
        controls.addView(count, countParams);

        listButton = iconButton(ctx, "icon_list_bulleted", iconColor, "results");
        if (Diagnostics.RECORDING) Diagnostics.watch(listButton, "matches.list");
        listButton.setOnClickListener(v -> reopen());
        older = iconButton(ctx, "icon_chevron_up", iconColor, "older");
        if (Diagnostics.RECORDING) Diagnostics.watch(older, "matches.older");
        older.setOnClickListener(v -> stepMatch(1));
        newer = iconButton(ctx, "icon_chevron_down", iconColor, "newer");
        if (Diagnostics.RECORDING) Diagnostics.watch(newer, "matches.newer");
        newer.setOnClickListener(v -> stepMatch(-1));
        View exit = iconButton(ctx, "icon_close_24", iconColor, "close");
        if (Diagnostics.RECORDING) Diagnostics.watch(exit, "matches.exit");
        exit.setOnClickListener(v -> close(true));
        bar.setVisibility(View.GONE);
        for (View button : new View[]{listButton, older, newer, exit}) {
            controls.addView(button, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));
        }
        controls.setPadding(0, dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        bar.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        root.addView(bar, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
    }

    private View iconButton(Context ctx, String drawable, int tint, String description) {
        ImageButton button = new ImageButton(ctx);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setImageResource(icon(ctx, drawable));
        button.setImageTintList(ColorStateList.valueOf(tint));
        button.setBackgroundResource(attribute(ctx, android.R.attr.selectableItemBackgroundBorderless));
        CharSequence label = ctx.getText(string(ctx, "action_" + description));
        button.setContentDescription(label);
        button.setTooltipText(label);
        return button;
    }

    // ---- Motion -------------------------------------------------------------------------------

    private void hideUnderlying() {
        for (int i = 0; i < content.getChildCount(); i++) {
            View sibling = content.getChildAt(i);
            if (sibling == root || hiddenViews.containsKey(sibling)) continue;
            hiddenViews.put(sibling, sibling.getImportantForAccessibility());
            sibling.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
    }

    private void exposeUnderlying() {
        for (Map.Entry<View, Integer> entry : hiddenViews.entrySet()) {
            entry.getKey().setImportantForAccessibility(entry.getValue());
        }
        hiddenViews.clear();
    }

    private void animateOpen() {
        hideUnderlying();
        if (isGlobal()) {
            motion.openGlobal(root, header, panel, null);
        } else {
            motion.openRoom(root, header, panel, geometry.iconX, geometry.height, null);
        }

        // Global focuses the field immediately; room opens with keyboard down for browsing.
        if (isGlobal() && pendingRestore == null) {
            ui.postDelayed(() -> {
                if (expanded && !closing) {
                    input.requestFocus();
                    showKeyboard();
                }
            }, ChatSearchMotion.enabled() ? 60 : 0);
        }
    }

    private void cancelMotion() {
        motion.cancel(root, header, panel, bar);
    }

    private void animateClose() {
        moving = true;
        if (isGlobal()) {
            motion.closeGlobal(root, header, panel, () -> {
                moving = false;
                finish();
            });
            return;
        }
        if (closing) {
            motion.closeRoom(root, header, panel, bar, expanded, geometry.iconX, geometry.height, () -> {
                moving = false;
                finish();
            });
        } else {
            motion.collapseToBar(root, header, panel, bar, geometry.iconX, geometry.height, () -> {
                moving = false;
                exposeUnderlying();
            });
        }
    }

    // ---- Keyboard, insets & Back --------------------------------------------------------------

    private int obscuredBottom(WindowInsets insets) {
        int obscured = Build.VERSION.SDK_INT >= 30
                ? insets.getInsets(WindowInsets.Type.ime() | WindowInsets.Type.navigationBars()).bottom
                : insets.getSystemWindowInsetBottom();
        int[] window = new int[2];
        content.getLocationInWindow(window);
        int below = root.getRootView().getHeight() - (window[1] + content.getHeight());
        return Math.max(0, obscured - below);
    }

    private void applyBottomInset(int offset) {
        if (offset == bottomOffset && bar.getLayoutParams() != null
                && ((FrameLayout.LayoutParams) bar.getLayoutParams()).bottomMargin == offset) return;
        bottomOffset = offset;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) bar.getLayoutParams();
        params.bottomMargin = offset;
        bar.setLayoutParams(params);
        list.setPadding(0, 0, 0, offset);
    }

    private void followKeyboard() {
        if (Build.VERSION.SDK_INT < 30) return;
        root.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(
                WindowInsetsAnimation.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
            @Override
            public WindowInsets onProgress(WindowInsets insets, List<WindowInsetsAnimation> running) {
                applyBottomInset(obscuredBottom(insets));
                return insets;
            }
        });
    }

    private void showKeyboard() {
        InputMethodManager imm = activity.getSystemService(InputMethodManager.class);
        if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
    }

    private void hideKeyboard() {
        if (input == null) return;
        InputMethodManager imm = activity.getSystemService(InputMethodManager.class);
        if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        // Enter ends touch mode. Without a place for the focus Android would light up the first button it finds.
        root.requestFocus();
    }

    private void registerBack() {
        backGuard.register(root);
    }

    private void unregisterBack() {
        backGuard.unregister();
    }

    private void onBack() {
        if (closing || moving || navigating) return;
        if (filters != null && filters.handleBack()) return;
        if (draftFilter != null) {
            cancelInlineFilter();
            return;
        }
        if (expanded && (keyboardVisible()
                || (!isGlobal() && !hasActiveSearch() && input.hasFocus() && !recents.isEmpty()))) {
            hideKeyboard();
            if (!isGlobal() && !hasActiveSearch()) renderUi(false);
        } else if (!expanded) {
            reopen();
        } else {
            close(true);
        }
    }

    private boolean keyboardVisible() {
        WindowInsets insets = root.getRootWindowInsets();
        if (Build.VERSION.SDK_INT >= 30 && insets != null) return insets.isVisible(WindowInsets.Type.ime());
        return bottomOffset > dp(activity, 100);
    }

    // ---- Filter menu & callbacks --------------------------------------------------------------

    private void openFilterMenu() {
        if (closing || navigating) return;
        if (keyboardVisible()) hideKeyboard();
        filters.showMenu(slidersAnchor);
    }

    @Override
    public void onStartInlineFilter(ChatFilters.DraftFilter draft) {
        if (closing || draft == null) return;
        savedQueryBeforeDraft = queryText;
        draftSelections = activeFilters;
        draftFilter = draft;
        draftInputText = "";

        input.removeTextChangedListener(this);
        input.setText("");
        input.setHint(draftHint(draft));
        input.addTextChangedListener(this);
        clear.setText(false);
        updateFilterAffordances();
        renderUi(true);

        input.requestFocus();
        if (draft != ChatFilters.DraftFilter.HAS && draft != ChatFilters.DraftFilter.KIND) {
            showKeyboard();
        } else {
            hideKeyboard();
        }
    }

    private void toggleDraft(String id, String name) {
        if (draftFilter == null) return;
        switch (draftFilter) {
            case FROM: draftSelections = draftSelections.withFrom(id, name); break;
            case IN_CHAT: draftSelections = draftSelections.withInRoom(id, name); break;
            case HAS: draftSelections = draftSelections.withHas(id); break;
            case KIND: draftSelections = draftSelections.withKind(id); break;
        }
        updateFilterAffordances();
        renderUi(false);
    }

    private void cancelInlineFilter() {
        if (draftFilter == null) return;
        draftFilter = null;
        draftInputText = "";
        restoreMainSearchBar(savedQueryBeforeDraft);
        renderUi(false);
    }

    private void commitInlineFilter(ChatQuery.FilterSpec next) {
        draftFilter = null;
        draftInputText = "";
        restoreMainSearchBar(savedQueryBeforeDraft);
        filters.apply(next, true);
    }

    private String baseSearchHint() {
        return isGlobal() ? activity.getString(string(activity, "home_placeholder"))
                : (roomName().isEmpty() ? activity.getString(string(activity, "hint"))
                : activity.getString(string(activity, "in_room"), roomName()));
    }

    private void restoreMainSearchBar(String restoredQuery) {
        queryText = restoredQuery == null ? "" : restoredQuery;
        input.removeTextChangedListener(this);
        input.setText(queryText);
        input.setSelection(queryText.length());
        input.addTextChangedListener(this);
        clear.setText(!queryText.isEmpty());
        updateFilterAffordances();
    }

    private String draftHint(ChatFilters.DraftFilter draft) {
        switch (draft) {
            case FROM: return activity.getString(string(activity, "hint_from"));
            case IN_CHAT: return activity.getString(string(activity, "hint_in"));
            case KIND: return activity.getString(string(activity, "hint_kind"));
            case HAS:
            default: return activity.getString(string(activity, "hint_has"));
        }
    }

    @Override
    public void onFiltersChanged(ChatQuery.FilterSpec next, boolean messageFilterAdded) {
        boolean wasSearching = hasActiveSearch();
        activeFilters = next;
        boolean nowSearching = hasActiveSearch();
        if (!wasSearching && nowSearching) {
            browseStripScrollX = tabScroller.getScrollX();
            priorBrowseTab = activeTab;
        }
        // Choosing only types or statuses asks for a list of chats.
        if (messageFilterAdded && isGlobal() && !next.kinds.ids().isEmpty() && !next.hasMessageConstraint()) {
            activeTab = Tab.CHATS;
        }
        // A newly applied constraint must show all matching kinds, even from a narrower tab.
        if (messageFilterAdded && (activeTab == Tab.MEMBERS || next.hasType != null
                || (next.inRoomId != null && (activeTab == Tab.ALL || activeTab == Tab.CHATS)))) {
            activeTab = Tab.MESSAGES;
            explicitContentTab = true;
        }
        if (nowSearching) {
            ensureTabCompatible();
        } else {
            resultStripScrollX = tabScroller.getScrollX();
            if (!explicitContentTab) {
                activeTab = priorBrowseTab;
            }
            ensureTabCompatible();
        }
        current = -1;
        currentEventId = null;
        renderedLimit = PAGE_SIZE;
        typedQuery = false;
        fetchMore = false;
        fetchTarget = INITIAL_FETCH_TARGET;
        ChatSearchHighlight.clear();
        updateFilterAffordances();
        queueQuery(0);
    }

    @Override
    public void onMenuDismissed() {
        // Leave focus/keyboard unobtrusive after closing menu.
    }

    private void updateFilterAffordances() {
        applySelection.setVisibility(draftFilter != null ? View.VISIBLE : View.GONE);
        slidersAnchor.setVisibility(draftFilter != null ? View.GONE : View.VISIBLE);
        int activeCount = activeFilters.activeCount();
        int brand = accent(activity);
        slidersBadge.setVisibility(activeCount > 0 ? View.VISIBLE : View.GONE);
        if (activeCount > 0) slidersBadge.setText(String.valueOf(activeCount));
        if (slidersIcon != null) {
            slidersIcon.setImageTintList(ColorStateList.valueOf(
                    activeCount > 0 ? brand : color(activity, "rdt_body_text_color")));
        }

        String dateLabel = filters == null ? null : filters.compactDateLabel();
        ChatQuery.FilterSpec displayed = draftFilter == null ? activeFilters : draftSelections;
        roomAvatars.sync(activity, session, null, roomById, displayed.rooms, draftFilter == ChatFilters.DraftFilter.IN_CHAT);
        pillAvatars.sync(activity, session, allSenders, null, displayed.senders, draftFilter == ChatFilters.DraftFilter.FROM);
        int pillCount = ChatFilterPills.render(activity, filterChips, displayed, draftFilter, dateLabel,
                new ChatFilterPills.Callback() {
                    @Override public View avatar(ChatFilterPills.Kind kind, String individual) {
                        if (kind == ChatFilterPills.Kind.IN_CHAT) return roomAvatars.take(activity, displayed.rooms, individual);
                        return pillAvatars.take(activity, displayed.senders, individual);
                    }

                    @Override public String name(ChatFilterPills.Kind kind, String id, String saved) {
                        // A name can be recovered after the filter was chosen.
                        ChatPeople.Member room = kind == ChatFilterPills.Kind.IN_CHAT ? roomById.get(id) : null;
                        return room == null ? saved : room.name;
                    }

                    @Override public void onRemoveSelection(String id) {
                        toggleDraft(id, null);
                    }

                    @Override public void onEditPill(ChatFilterPills.Kind kind) {
                        if (closing || navigating) return;
                        if (draftFilter != null) cancelInlineFilter();
                        if (kind == ChatFilterPills.Kind.IN_CHAT) onStartInlineFilter(ChatFilters.DraftFilter.IN_CHAT);
                        else if (kind == ChatFilterPills.Kind.FROM) onStartInlineFilter(ChatFilters.DraftFilter.FROM);
                        else if (kind == ChatFilterPills.Kind.HAS) onStartInlineFilter(ChatFilters.DraftFilter.HAS);
                        else if (kind == ChatFilterPills.Kind.KIND) onStartInlineFilter(ChatFilters.DraftFilter.KIND);
                        else if (kind == ChatFilterPills.Kind.DATE) {
                            if (keyboardVisible()) hideKeyboard();
                            filters.openDatePicker();
                        }
                    }

                    @Override public void onRemovePill(ChatFilterPills.Kind kind) {
                        if (closing || navigating) return;
                        filters.removeKind(kind);
                    }

                    @Override public void onCancelDraft() {
                        cancelInlineFilter();
                    }
                });

        searchGlass.setVisibility(pillCount > 0 ? View.GONE : View.VISIBLE);
        pillScroller.setHorizontalFadingEdgeEnabled(pillCount > 0);
        if (draftFilter != null) {
            input.setHint(draftHint(draftFilter));
        } else if (pillCount > 0) {
            input.setHint(string(activity, "hint_more"));
        } else {
            input.setHint(baseSearchHint());
        }
        if (!restoringHeader) pillScroller.revealEditor();
    }

    // ---- Typing & querying --------------------------------------------------------------------

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable value) {
        if (!restoringHeader) pillScroller.revealEditor();
        String raw = value.toString();
        clear.setText(!raw.isEmpty());
        String next = raw.trim();

        if (draftFilter != null) {
            if (!next.equals(draftInputText)) {
                draftInputText = next;
                renderUi(true);
            }
            return;
        }

        if (next.equals(queryText)) return;

        boolean wasSearching = hasActiveSearch();
        queryText = next;
        boolean nowSearching = hasActiveSearch();

        if (!wasSearching && nowSearching) {
            browseStripScrollX = tabScroller.getScrollX();
            priorBrowseTab = activeTab;
            // Respect any tab the user explicitly picked; only auto-switch untouched default browse tabs.
            if (!explicitContentTab) {
                activeTab = defaultResultTab();
            }
        } else if (wasSearching && !nowSearching) {
            resultStripScrollX = tabScroller.getScrollX();
            if (!explicitContentTab) {
                activeTab = priorBrowseTab;
            }
        }
        ensureTabCompatible();
        current = -1;
        currentEventId = null;
        renderedLimit = PAGE_SIZE;
        typedQuery = true;
        fetchMore = false;
        fetchTarget = INITIAL_FETCH_TARGET;
        ChatSearchHighlight.clear();
        queueQuery(QUERY_DELAY_MS);
    }

    private void queueQuery(int delay) {
        revision++;
        answering = refreshWaiting = false;
        ui.removeCallbacks(runSearch);
        worker.cancel(!isGlobal());
        if (worker.cache == null) {
            loading = true;
            readFailed = false;
            renderUi(false);
        }
        if (!isGlobal() || directory.snapshot != null || directory.incomplete) ui.postDelayed(runSearch, delay);
    }

    private void submitQuery() {
        final int submitted = revision;
        answering = true;
        final long started = android.os.SystemClock.uptimeMillis();
        final String words = queryText;
        final ChatQuery.FilterSpec filterSpec = activeFilters;
        final ChatCache shared = directory.snapshot;
        final List<?> snapshotMessages = roomMessages;
        final Object roomModel = isGlobal() ? null : ChatSearch.model(roomSnapshot);
        final String key = words + "\0" + filterSpec.signature();

        worker.submit(() -> {
            try {
                ChatCache loaded = worker.load(activity, session, isGlobal(), roomId(), roomName(),
                        snapshotMessages, roomModel, shared);
                if (submitted != revision) return;

                ChatSelections rooms = isGlobal() ? ChatRoomFilter.scope(loaded.rooms, filterSpec) : ChatSelections.EMPTY;
                ChatQuery parsed = new ChatQuery(words, isGlobal() ? filterSpec.withRooms(rooms) : filterSpec,
                        scopeKind, roomId(), roomName());
                ChatBrowse matches = !parsed.hasCriteria && loaded.browse != null ? loaded.browse
                        : new ChatBrowse(loaded.search(parsed, isGlobal() ? null : roomId(), () -> submitted != revision));
                if (submitted != revision) return;
                int available = loaded.totalMessages(isGlobal() ? null : roomId());
                List<ChatSearchIndex.Match> msgs = matches.messages;
                List<ChatSearchIndex.Match> media = matches.media;
                List<ChatSearchIndex.Match> pins = matches.pins;
                List<ChatSearchIndex.Match> links = matches.links;

                List<ChatPeople.Member> directory;
                Map<String, Integer> activeRoomCounts = new HashMap<>();
                if (isGlobal()) {
                    if (filterSpec.hasMessageConstraint() || parsed.hasOperators) {
                        for (ChatSearchIndex.Match m : msgs) {
                            if (m.message.roomId != null) {
                                activeRoomCounts.put(m.message.roomId,
                                        activeRoomCounts.getOrDefault(m.message.roomId, 0) + 1);
                            }
                        }
                        List<ChatPeople.Member> activeChats = new ArrayList<>();
                        for (ChatPeople.Member r : loaded.rooms) {
                            if (activeRoomCounts.containsKey(r.id)) {
                                activeChats.add(r);
                            }
                        }
                        directory = activeChats;
                    } else {
                        directory = ChatSearchWorker.filterDirectory(
                                ChatRoomFilter.filter(loaded.rooms, filterSpec.kinds), words);
                    }
                } else if (scopeKind == ChatQuery.ScopeKind.GROUP) {
                    directory = worker.findRoomMembers(roomModel, loaded, words);
                } else {
                    directory = Collections.emptyList();
                }

                List<ChatSearchIndex.SenderOption> senderOptions = loaded.index.sendersForRooms(rooms, filterSpec.senders);
                final Set<String> candidates = computeCandidates(loaded, filterSpec, parsed);
                final ChatHistoryCursor.Window window = parsed.window();
                final ChatQuery asked = parsed.hasCriteria ? parsed : null;
                final boolean singleAscii = filterSpec.isEmpty() && !parsed.hasOperators
                        && words.length() == 1 && words.charAt(0) < 128 && Character.isLetter(words.charAt(0));
                final boolean unread = loaded.hasUnread(candidates, window);

                java.util.Set<String> eligible = loaded.index.ids;
                if (!isGlobal() && loaded.stored != null) {
                    eligible = new java.util.HashSet<>(eligible);
                    for (ChatSearchIndex.Match match : msgs) eligible.add(match.message.id);
                }
                final java.util.Set<String> highlighted = eligible;

                ui.post(() -> {
                    if (closing || revision != submitted) return;
                    answering = false;
                    // A slow search over a large history must not run back to back while more arrives.
                    long now = android.os.SystemClock.uptimeMillis();
                    mergeAfter = now + Math.min(15_000, Math.max(400, 3 * (now - started)));
                    boolean resetScroll = !key.equals(displayedKey);
                    if (resetScroll) {
                        fetchMore = false;
                        fetchTarget = INITIAL_FETCH_TARGET;
                    }
                    displayedKey = key;
                    resultVersion++;
                    loading = false;
                    readFailed = false;
                    cacheAvailable = loaded.cacheAvailable;
                    pinsSupported = !isGlobal() && loaded.pinsSupported;
                    totalAvailableMessages = available;
                    eligibleIds = highlighted;
                    messageMatches = msgs;
                    mediaMatches = media;
                    pinMatches = pins;
                    linkMatches = links;
                    unresolvedPins = parsed.hasCriteria ? Collections.emptyList() : loaded.unresolvedPinIds;
                    peopleOrChats = directory;
                    boolean newPortraits = roomById != loaded.roomById;
                    allRooms = loaded.rooms;
                    roomById = loaded.roomById;
                    currentUserId = loaded.currentUserId;
                    currentNames = loaded.names;
                    allSenders = senderOptions;
                    if (newPortraits && (!activeFilters.isEmpty() || draftFilter != null)) {
                        int offset = pillScroller.getScrollX();
                        boolean restoring = restoringHeader;
                        restoringHeader = true;
                        updateFilterAffordances();
                        restoringHeader = restoring;
                        if (!restoring) pillScroller.post(() -> pillScroller.scrollTo(offset, 0));
                    }
                    roomMatchCounts = activeRoomCounts;
                    highlightTerms = parsed.positiveTerms;
                    activeWarningKey = parsed.warningKey;
                    activeWarningArg = parsed.warningArg;
                    demandCandidates = candidates;
                    demandWindow = window;
                    demandQuery = asked;
                    demandSingleAscii = singleAscii;
                    demandHasUnread = unread;

                    ensureTabCompatible();

                    if (parsed.hasOperators && activeTab == Tab.MEMBERS) activeTab = Tab.MESSAGES;
                    if (currentEventId != null) {
                        List<ChatSearchIndex.Match> active = activeMatches();
                        current = -1;
                        for (int i = 0; i < active.size(); i++) {
                            if (currentEventId.equals(active.get(i).message.id)) {
                                current = i;
                                break;
                            }
                        }
                        if (current < 0) currentEventId = null;
                    }
                    long fetchDelay = typedQuery ? FETCH_DELAY_MS : 0;
                    typedQuery = false;
                    updateDemand(fetchDelay);
                    if (!expanded) updateHighlights();
                    renderUi(resetScroll);
                    if (refreshWaiting) {
                        refreshWaiting = false;
                        mergeDirectory();
                    }
                });
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException exception) {
                ChatSearch.logFailure("Could not search chat messages", exception);
                ui.post(() -> {
                    if (closing || revision != submitted) return;
                    answering = refreshWaiting = false;
                    resultVersion++;
                    loading = false;
                    readFailed = true;
                    messageMatches = Collections.emptyList();
                    mediaMatches = Collections.emptyList();
                    pinMatches = Collections.emptyList();
                    linkMatches = Collections.emptyList();
                    peopleOrChats = Collections.emptyList();
                    current = -1;
                    ChatSearchHighlight.clear();
                    renderUi(true);
                });
            }
        });
    }

    // ---- Tabs & layout state ------------------------------------------------------------------

    private List<Tab> visibleTabs() {
        List<Tab> result = new ArrayList<>();
        boolean messageFilter = activeFilters.hasMessageConstraint();
        ChatSelections types = activeFilters.types;
        boolean showMedia = activeFilters.hasType == null || types.contains("image")
                || types.contains("gif") || types.contains("sticker");
        boolean showLinks = activeFilters.hasType == null || types.contains("link");

        if (isGlobal()) {
            // Global has no Recent tab; keep All & Chats reachable even with date/sender/has filters!
            if (activeFilters.inRoomId == null) {
                result.add(Tab.ALL);
                result.add(Tab.CHATS);
            }
            result.add(Tab.MESSAGES);
            if (showMedia) {
                result.add(Tab.MEDIA);
            }
            if (showLinks) {
                result.add(Tab.LINKS);
            }
        } else if (scopeKind == ChatQuery.ScopeKind.GROUP) {
            if (!messageFilter) {
                result.add(Tab.MEMBERS);
            }
            result.add(Tab.MESSAGES);
            if (showMedia) {
                result.add(Tab.MEDIA);
            }
            if (pinsSupported) {
                result.add(Tab.PINS);
            }
            if (showLinks) {
                result.add(Tab.LINKS);
            }
        } else {
            result.add(Tab.MESSAGES);
            if (showMedia) {
                result.add(Tab.MEDIA);
            }
            if (pinsSupported) {
                result.add(Tab.PINS);
            }
            if (showLinks) {
                result.add(Tab.LINKS);
            }
        }
        return result;
    }

    private void ensureTabCompatible() {
        List<Tab> tabs = visibleTabs();
        if (tabs.isEmpty()) {
            activeTab = Tab.MESSAGES;
            return;
        }
        if (!tabs.contains(activeTab)) {
            activeTab = hasActiveSearch() ? defaultResultTab() : defaultBrowseTab();
            if (!tabs.contains(activeTab)) activeTab = tabs.get(0);
        }
    }

    private void selectTab(Tab next) {
        if (next == activeTab || navigating || closing) return;
        pager.settleNow();
        if (next == activeTab) return;
        List<Tab> tabs = visibleTabs();
        int from = tabs.indexOf(activeTab);
        turnStep = from < 0 ? 0 : Integer.signum(tabs.indexOf(next) - from);
        turnedFrom = activeTab;
        activeTab = next;
        explicitContentTab = true;
        updateDemand(0);
        renderUi(false);
    }

    private String tabLabel(Tab tab) {
        boolean typed = hasActiveSearch();
        switch (tab) {
            case ALL: return activity.getString(string(activity, "tab_all"));
            case CHATS: return typed || !peopleOrChats.isEmpty()
                    ? activity.getString(string(activity, "tab_chats_count"), peopleOrChats.size())
                    : activity.getString(string(activity, "tab_chats"));
            case MEMBERS: return typed
                    ? activity.getString(string(activity, "tab_members_count"), peopleOrChats.size())
                    : activity.getString(string(activity, "tab_members"));
            case MESSAGES: return typed
                    ? activity.getString(string(activity, "tab_messages_count"), messageMatches.size())
                    : activity.getString(string(activity, "tab_messages"));
            case MEDIA: return activity.getString(string(activity, "tab_media"));
            case PINS: return activity.getString(string(activity, "tab_pins"));
            case LINKS: return activity.getString(string(activity, "tab_links"));
            default: return "";
        }
    }

    private void rebuildTabs() {
        ChatSearchTabs.render(activity, tabScroller, tabStrip, singleTabHeading, visibleTabs(), activeTab,
                lastRevealedTab != activeTab && !restoringHeader, this::tabLabel, this::selectTab);
        lastRevealedTab = activeTab;
    }

    // ---- Render rows, status, coverage & empty states -----------------------------------------

    private void renderUi(boolean resetScroll) {
        activatePage();
        updateProgress();
        if (draftFilter != null) {
            tabScroller.setVisibility(View.GONE);
            singleTabHeading.setVisibility(View.GONE);
            warningBanner.setVisibility(View.GONE);
            status.setVisibility(View.GONE);
            coverage.setVisibility(View.GONE);
            keepSearching.setVisibility(View.GONE);
            if (stickyDate != null) stickyDate.setVisibility(View.INVISIBLE);

            List<ChatSearchRows.Item> suggestions = ChatFilterSuggestions.build(activity, draftFilter,
                    draftInputText, draftSelections, allRooms, allSenders, currentNames);
            List<String> needle = draftInputText.isEmpty() ? Collections.emptyList()
                    : Collections.singletonList(ChatSearchIndex.fold(draftInputText));
            rows.setIdentityContext(currentUserId, roomById, worker.cache);
            rows.update(suggestions, needle);

            if (suggestions.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                emptyIcon.setImageResource(icon(activity, "icon_search_24"));
                emptyTitle.setText(string(activity, draftFilter == ChatFilters.DraftFilter.IN_CHAT
                        || draftFilter == ChatFilters.DraftFilter.KIND
                        ? "no_chats" : "no_senders"));
                emptyBody.setText(string(activity, draftFilter == ChatFilters.DraftFilter.IN_CHAT
                        || draftFilter == ChatFilters.DraftFilter.KIND
                        ? "empty_chats_hint" : "empty_members_hint"));
                emptyBody.setVisibility(View.VISIBLE);
                emptyAction.setVisibility(View.GONE);
                listStage.setVisibility(View.GONE);
                list.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                listStage.setVisibility(View.VISIBLE);
                list.setVisibility(View.VISIBLE);
            }
            if (resetScroll) list.setSelection(0);
            glanceSoon();
            return;
        }

        rebuildTabs();
        renderWarning();

        // A new question gets a new answer from the top. The same question keeps each section where it was.
        String asked = queryText + "\0" + activeFilters.signature();
        if (!asked.equals(page.question)) {
            if (page.question != null && pendingScrollRestore == null) {
                resetScroll = true;
                if (page.limit > PAGE_SIZE) renderedLimit = PAGE_SIZE;
            }
            page.question = asked;
        }

        // In a room, focusing the empty editor shows room-local recent queries with Clear.
        boolean showRoomRecents = !isGlobal() && !hasActiveSearch() && editorFocused && !recents.isEmpty();
        boolean showSkeletons = shouldShowSkeletons(showRoomRecents);

        if (page.version != resultVersion || page.recents != showRoomRecents
                || page.limit != renderedLimit || page.skeletons != showSkeletons) {
            if (page.version != resultVersion && page.version >= 0 && pendingScrollRestore == null
                    && !java.util.Objects.equals(page.key, displayedKey)) {
                resetScroll = true;
                renderedLimit = PAGE_SIZE;
            }
            page.key = displayedKey;
            page.version = resultVersion;
            page.recents = showRoomRecents;
            page.limit = renderedLimit;
            page.skeletons = showSkeletons;
            rows.setIdentityContext(currentUserId, roomById, worker.cache);
            rows.update(buildRows(showRoomRecents, showSkeletons), queryText.isEmpty() ? Collections.emptyList()
                    : Collections.singletonList(ChatSearchIndex.fold(queryText)));
        }
        updateStatusLine(showRoomRecents, rows.getCount());
        updateEmptyState(showRoomRecents, rows.getCount() == 0);
        updateCoverageFooter(showRoomRecents, rows.getCount() == 0);

        boolean emptyVisible = emptyState.getVisibility() == View.VISIBLE;
        listStage.setVisibility(emptyVisible ? View.GONE : View.VISIBLE);
        list.setVisibility(emptyVisible ? View.GONE : View.VISIBLE);
        if (pendingScrollRestore != null && !loading && rows.getCount() > 0) {
            if (list.getHeight() > 0) {
                int clamped = Math.min(Math.max(0, pendingScrollRestore.index), rows.getCount() - 1);
                list.setSelectionFromTop(clamped, pendingScrollRestore.top);
                pendingScrollRestore = null;
            } else {
                scheduleScrollRestoreOnLayout();
            }
        } else if (resetScroll) {
            toTop(list);
        }
        updateStickyDate();
        updateMatchBarCount();
        glanceSoon();
    }

    /** Lays a view out again within its current bounds, in this pass. */
    private static void layoutNow(View view) {
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return;
        view.measure(View.MeasureSpec.makeMeasureSpec(view.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(view.getHeight(), View.MeasureSpec.EXACTLY));
        view.layout(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
    }

    /** Stops a fling that is still running, which would otherwise carry on from the old position. */
    private static void toTop(ListView list) {
        list.smoothScrollBy(0, 0);
        list.setSelection(0);
    }

    private boolean shouldShowSkeletons(boolean showRoomRecents) {
        if (readFailed || showRoomRecents) return false;
        if (loading) return true;
        if (activeTab == Tab.CHATS) return isGlobal() && progress == ChatDirectory.Progress.LISTING;
        if (activeTab == Tab.ALL) {
            return progress == ChatDirectory.Progress.LISTING || progress == ChatDirectory.Progress.LOADING;
        }
        if (activeTab == Tab.MESSAGES || activeTab == Tab.MEDIA || activeTab == Tab.LINKS) {
            return progress == ChatDirectory.Progress.LOADING;
        }
        return false;
    }

    private void renderWarning() {
        if (activeWarningKey == null) {
            warningBanner.setVisibility(View.GONE);
            return;
        }
        String arg = activeWarningArg == null ? "" : activeWarningArg;
        warningBanner.setText(activity.getString(string(activity, activeWarningKey), arg));
        warningBanner.setVisibility(View.VISIBLE);
    }

    private static void appendSkeletons(List<ChatSearchRows.Item> out, ChatSearchRows.Item sample, int count) {
        for (int i = 0; i < count; i++) out.add(sample);
    }

    private List<ChatSearchRows.Item> buildRows(boolean showRoomRecents, boolean showSkeletons) {
        if (readFailed) return Collections.emptyList();
        List<ChatSearchRows.Item> out = new ArrayList<>();
        if (loading) {
            if (activeTab == Tab.CHATS || activeTab == Tab.MEMBERS) {
                appendSkeletons(out, ChatSearchRows.Item.skeletonChat(), 6);
            } else if (activeTab == Tab.MEDIA) {
                appendSkeletons(out, ChatSearchRows.Item.skeletonMedia(), 3);
            } else {
                appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), 6);
            }
            return out;
        }

        if (showRoomRecents) {
            out.add(ChatSearchRows.Item.section(
                    activity.getString(string(activity, "recent")),
                    activity.getString(string(activity, "clear_recent")),
                    "clear_recents"));
            out.add(ChatSearchRows.Item.recentStrip(new ArrayList<>(recents)));
            return out;
        }

        switch (activeTab) {
            case ALL: {
                if (!hasActiveSearch() && !recents.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "recent")),
                            activity.getString(string(activity, "clear_recent")),
                            "clear_recents"));
                    out.add(ChatSearchRows.Item.recentStrip(new ArrayList<>(recents)));
                }
                if (!peopleOrChats.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_chats")), null, null));
                    int shown = Math.min(3, peopleOrChats.size());
                    for (int i = 0; i < shown; i++) {
                        out.add(chatRowItem(peopleOrChats.get(i)));
                    }
                    if (peopleOrChats.size() > 3) {
                        out.add(ChatSearchRows.Item.action(
                                activity.getString(string(activity, "see_all"), peopleOrChats.size()),
                                "see_all_chats"));
                    }
                } else if (showSkeletons && progress == ChatDirectory.Progress.LISTING) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_chats")), null, null));
                    appendSkeletons(out, ChatSearchRows.Item.skeletonChat(), 3);
                }
                if (!messageMatches.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_messages")), null, null));
                    appendMessageRows(out, messageMatches, true, true);
                    if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                        appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), 2);
                    }
                } else if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "tab_messages")), null, null));
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), 5);
                }
                break;
            }
            case CHATS: {
                int pinned = 0;
                while (pinned < peopleOrChats.size() && peopleOrChats.get(pinned).pinned) pinned++;
                if (pinned > 0) out.add(ChatSearchRows.Item.section(
                        activity.getString(string(activity, "pinned_header"), pinned), null, null));
                for (int i = 0; i < peopleOrChats.size(); i++) {
                    if (pinned > 0 && i == pinned) out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "other_chats")), null, null));
                    out.add(chatRowItem(peopleOrChats.get(i)));
                }
                if (showSkeletons && progress == ChatDirectory.Progress.LISTING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonChat(), peopleOrChats.isEmpty() ? 6 : 3);
                }
                break;
            }
            case MEMBERS: {
                List<ChatPeople.Member> hosts = new ArrayList<>();
                List<ChatPeople.Member> regular = new ArrayList<>();
                for (ChatPeople.Member m : peopleOrChats) {
                    if (m.host) hosts.add(m);
                    else regular.add(m);
                }
                if (!hosts.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "hosts_header"), hosts.size()), null, null));
                    for (ChatPeople.Member m : hosts) out.add(ChatSearchRows.Item.person(m));
                }
                if (!regular.isEmpty()) {
                    out.add(ChatSearchRows.Item.section(
                            activity.getString(string(activity, "members_header"), regular.size()), null, null));
                    for (ChatPeople.Member m : regular) out.add(ChatSearchRows.Item.person(m));
                }
                break;
            }
            case MESSAGES: {
                appendMessageRows(out, messageMatches, true, isGlobal());
                if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), messageMatches.isEmpty() ? 6 : 2);
                }
                break;
            }
            case MEDIA: {
                int cap = Math.min(mediaMatches.size(), renderedLimit);
                out.addAll(ChatSearchRows.Item.media(mediaMatches.subList(0, cap)));
                if (cap < mediaMatches.size()) {
                    out.add(ChatSearchRows.Item.action(
                            activity.getString(string(activity, "load_more")), "load_more"));
                }
                if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMedia(), mediaMatches.isEmpty() ? 3 : 1);
                }
                break;
            }
            case PINS: {
                int cap = Math.min(pinMatches.size(), renderedLimit);
                for (int i = 0; i < cap; i++) {
                    out.add(ChatSearchRows.Item.pin(pinMatches.get(i)));
                }
                for (String eventId : unresolvedPins) {
                    out.add(ChatSearchRows.Item.unresolvedPin(eventId));
                }
                break;
            }
            case LINKS: {
                int cap = Math.min(linkMatches.size(), renderedLimit);
                for (int i = 0; i < cap; i++) {
                    ChatSearchIndex.Match match = linkMatches.get(i);
                    for (ChatQuery.LinkHit link : match.message.links) {
                        out.add(ChatSearchRows.Item.link(match, link, isGlobal()));
                    }
                }
                if (cap < linkMatches.size()) {
                    out.add(ChatSearchRows.Item.action(
                            activity.getString(string(activity, "load_more")), "load_more"));
                }
                if (showSkeletons && progress == ChatDirectory.Progress.LOADING) {
                    appendSkeletons(out, ChatSearchRows.Item.skeletonMessage(), linkMatches.isEmpty() ? 6 : 2);
                }
                break;
            }
        }
        return out;
    }

    private ChatSearchRows.Item chatRowItem(ChatPeople.Member chat) {
        Integer hitCount = roomMatchCounts.get(chat.id);
        if (hitCount != null && hitCount > 0) {
            return ChatSearchRows.Item.person(chat, plural("count", hitCount), false);
        }
        return ChatSearchRows.Item.person(chat);
    }

    private void appendMessageRows(List<ChatSearchRows.Item> out, List<ChatSearchIndex.Match> matches,
                                   boolean dayHeadings, boolean roomLabels) {
        int cap = Math.min(matches.size(), renderedLimit);
        Calendar cal = Calendar.getInstance();
        int prevYear = -1;
        int prevDay = -1;
        for (int i = 0; i < cap; i++) {
            ChatSearchIndex.Match m = matches.get(i);
            boolean showDay = false;
            if (dayHeadings) {
                cal.setTimeInMillis(m.message.timestamp);
                int y = cal.get(Calendar.YEAR);
                int d = cal.get(Calendar.DAY_OF_YEAR);
                showDay = (i == 0 || y != prevYear || d != prevDay);
                prevYear = y;
                prevDay = d;
            }
            out.add(ChatSearchRows.Item.message(m, showDay, roomLabels, dayHeadings));
        }
        if (cap < matches.size()) {
            out.add(ChatSearchRows.Item.action(
                    activity.getString(string(activity, "load_more")), "load_more"));
        }
    }

    private void updateStatusLine(boolean showRoomRecents, int rowCount) {
        if (loading) {
            status.setVisibility(isGlobal() && !hasActiveSearch() ? View.GONE : View.VISIBLE);
            status.setText(string(activity, "looking"));
            return;
        }
        if (readFailed) {
            status.setVisibility(View.GONE);
            return;
        }
        if (showRoomRecents || activeTab == Tab.MEMBERS || activeTab == Tab.CHATS) {
            if (!isGlobal() && !roomName().isEmpty() && hasActiveSearch()) {
                status.setVisibility(View.VISIBLE);
                status.setText(activity.getString(string(activity, "scope_room"), roomName()));
            } else {
                status.setVisibility(View.GONE);
            }
            return;
        }
        String scopeLabel;
        if (hasActiveSearch() && !isGlobal()) {
            // The search field already says that this is one chat.
            scopeLabel = null;
        } else if (isGlobal()) {
            // Never prefix Messages/Media/Links/All with a stray "Chats" heading; only show an explicit chat filter.
            scopeLabel = activeFilters.inRoomLabel;
        } else {
            scopeLabel = roomName().isEmpty()
                    ? activity.getString(string(activity, "scope_available"))
                    : activity.getString(string(activity, "scope_room"), roomName());
        }
        StringBuilder line = new StringBuilder();
        if (scopeLabel != null && !scopeLabel.isEmpty()) line.append(scopeLabel);
        if (hasActiveSearch()) {
            int n = activeCategoryCount();
            boolean more = hasMoreHistoryAvailable();
            String matches = more && n > 0
                    ? activity.getString(string(activity, "count_more"), n)
                    : plural("count", n);
            if (line.length() > 0) line.append(" · ");
            line.append(matches);
        }
        // The ring in the search field already shows loading, and the end of the list offers to continue.
        String progressLabel = progressText();
        boolean notice = progress == ChatDirectory.Progress.WAITING || progress == ChatDirectory.Progress.FULL;
        if (notice) {
            if (line.length() > 0) line.append(" · ");
            line.append(progressLabel);
        }
        if (line.length() == 0) {
            status.setVisibility(View.GONE);
            return;
        }
        status.setVisibility(View.VISIBLE);
        String text = line.toString();
        // A screen reader cannot see the ring.
        status.setContentDescription(progressLabel == null || notice ? null : text + " · " + progressLabel);
        // Repeating an unchanged line would make a screen reader repeat it too.
        if (!text.contentEquals(status.getText())) status.setText(text);
    }

    private int activeCategoryCount() {
        switch (activeTab) {
            case MEDIA: return mediaMatches.size();
            case PINS: return pinMatches.size();
            case LINKS: return linkMatches.size();
            case ALL: return peopleOrChats.size() + messageMatches.size();
            case MESSAGES:
            default: return messageMatches.size();
        }
    }

    private void updateEmptyState(boolean showRoomRecents, boolean isEmpty) {
        if (loading) {
            emptyState.setVisibility(View.GONE);
            return;
        }
        if (readFailed) {
            emptyState.setVisibility(View.VISIBLE);
            emptyIcon.setImageResource(icon(activity, "icon_search_24"));
            emptyTitle.setText(string(activity, cacheAvailable ? "failed" : "cache_unavailable"));
            emptyBody.setText(string(activity, isGlobal() ? "cached_retry" : "retry"));
            emptyBody.setVisibility(View.VISIBLE);
            emptyAction.setVisibility(View.VISIBLE);
            emptyAction.setText(string(activity, "retry_action"));
            if (Diagnostics.RECORDING) Diagnostics.watch(emptyAction, "results.emptyAction");
            emptyAction.setOnClickListener(v -> {
                worker.cache = null;
                queueQuery(0);
            });
            return;
        }
        if (!isEmpty || showRoomRecents) {
            emptyState.setVisibility(View.GONE);
            return;
        }

        emptyState.setVisibility(View.VISIBLE);
        emptyAction.setVisibility(View.GONE);
        emptyAction.setOnClickListener(null);

        String iconName = "icon_search_24";
        if (activeTab == Tab.MEMBERS) {
            iconName = "icon_users";
            emptyTitle.setText(string(activity, "no_members"));
            emptyBody.setText(string(activity, "empty_members_hint"));
        } else if (activeTab == Tab.CHATS) {
            emptyTitle.setText(string(activity, "no_chats"));
            emptyBody.setText(string(activity, "empty_chats_hint"));
        } else if (activeTab == Tab.MEDIA) {
            iconName = "icon_image";
            emptyTitle.setText(string(activity, "empty_media"));
            emptyBody.setText(string(activity, isGlobal() ? "cached_retry" : "retry"));
        } else if (activeTab == Tab.PINS) {
            iconName = "icon_pin";
            emptyTitle.setText(string(activity, "empty_pins"));
            emptyBody.setText(string(activity, "empty_pins_hint"));
        } else if (activeTab == Tab.LINKS) {
            iconName = "icon_link";
            emptyTitle.setText(string(activity, "empty_links"));
            emptyBody.setText(string(activity, isGlobal() ? "cached_retry" : "retry"));
        } else {
            emptyTitle.setText(string(activity, "empty"));
            emptyBody.setText(string(activity, isGlobal() ? "cached_retry" : "retry"));
        }
        emptyIcon.setImageResource(icon(activity, iconName));
        // Nothing yet is not the same as nothing. Say so while older messages are still on the way.
        boolean showWork = activeTab != Tab.MEMBERS && activeTab != Tab.PINS
                && (activeTab != Tab.CHATS || progress == ChatDirectory.Progress.LISTING);
        String reached = reachedText();
        if (showWork && progress == ChatDirectory.Progress.PAUSED) {
            if (hasActiveSearch()) emptyTitle.setText(string(activity, "empty_so_far"));
            emptyBody.setText(reached != null ? reached : progressText());
            emptyAction.setVisibility(View.VISIBLE);
            emptyAction.setText(string(activity, "keep_searching"));
            if (Diagnostics.RECORDING) Diagnostics.watch(emptyAction, "results.emptyAction");
            emptyAction.setOnClickListener(v -> continueSearching());
        } else if (showWork) {
            String progressLabel = progressText();
            if (progressLabel != null) {
                if (hasActiveSearch() && (progress == ChatDirectory.Progress.LOADING
                        || progress == ChatDirectory.Progress.LISTING)) {
                    emptyTitle.setText(string(activity, "empty_so_far"));
                }
                emptyBody.setText(reached != null ? reached + " · " + progressLabel : progressLabel);
            } else if (reached != null) {
                emptyBody.setText(reached);
            }
        }
        emptyBody.setVisibility(emptyBody.getText().length() == 0 ? View.GONE : View.VISIBLE);

        // Actionable recovery: "Search messages" on empty content tab, or "Clear filters" when filters eliminated hits.
        if (emptyAction.getVisibility() != View.VISIBLE) {
            if (activeTab.isContentTab() && hasActiveSearch() && !messageMatches.isEmpty()) {
                emptyAction.setVisibility(View.VISIBLE);
                emptyAction.setText(string(activity, "search_messages"));
                if (Diagnostics.RECORDING) Diagnostics.watch(emptyAction, "results.emptyAction");
                emptyAction.setOnClickListener(v -> selectTab(Tab.MESSAGES));
            } else if (!activeFilters.isEmpty()) {
                emptyAction.setVisibility(View.VISIBLE);
                emptyAction.setText(string(activity, "clear_filters"));
                if (Diagnostics.RECORDING) Diagnostics.watch(emptyAction, "results.emptyAction");
                emptyAction.setOnClickListener(v -> filters.clearAll());
            }
        }
    }

    private void updateCoverageFooter(boolean showRoomRecents, boolean isEmpty) {
        if (loading || readFailed || isEmpty || showRoomRecents
                || activeTab == Tab.MEMBERS || activeTab == Tab.CHATS) {
            coverage.setVisibility(View.GONE);
            keepSearching.setVisibility(View.GONE);
            return;
        }
        int action = 0;
        if (progress == ChatDirectory.Progress.PAUSED) {
            action = string(activity, "keep_searching");
        } else if (isGlobal() && activeFilters.inRoomId == null && !fetchMore
                && demandHasUnread && directory.canFetch() && progress == ChatDirectory.Progress.IDLE) {
            action = string(activity, "search_older");
        }
        keepSearching.setVisibility(action == 0 ? View.GONE : View.VISIBLE);
        if (action != 0) keepSearching.setText(action);

        // One line: how far back, and the way to go further. The total only matters once there is nothing more to do.
        String text = reachedText();
        if (text == null && action == 0 && progress == ChatDirectory.Progress.IDLE) {
            text = plural(isGlobal() ? "cached_coverage" : hasActiveSearch() ? "coverage" : "browse_coverage",
                    totalAvailableMessages);
        }
        coverage.setVisibility(text == null ? View.GONE : View.VISIBLE);
        if (text != null) coverage.setText(text);
    }

    private void maybeLoadMorePage(boolean fromUserScroll) {
        if (draftFilter != null || activeTab == Tab.CHATS || activeTab == Tab.MEMBERS) return;
        int total = activeMatches().size();
        if (renderedLimit < total) {
            renderedLimit += PAGE_SIZE;
            renderUi(false);
        } else if (progress == ChatDirectory.Progress.PAUSED) {
            if (fromUserScroll) {
                userScrolled = false;
                continueSearching();
            }
        } else if (fromUserScroll && isGlobal() && activeFilters.inRoomId == null && !fetchMore
                && demandHasUnread && directory.canFetch()) {
            fetchMore = true;
            fetchTarget = Math.max(fetchTarget, total + FETCH_STEP);
            updateDemand(0);
            renderUi(false);
        } else if (fromUserScroll && work.more && total >= fetchTarget) {
            fetchTarget = total + FETCH_STEP;
            if (renderedLimit <= total) renderedLimit = total + PAGE_SIZE;
            updateDemand(0);
            renderUi(false);
        }
    }

    // ---- Row clicks & navigation --------------------------------------------------------------

    private void onRowClicked(int position) {
        if ((page == suggestionsPage && draftFilter == null) || pager.moving() || moving || closing || navigating || position < 0 || position >= rows.getCount()) return;
        ChatSearchRows.Item item = rows.getItem(position);
        if (draftFilter != null) {
            if (item.type == ChatSearchRows.TYPE_FILTER_OPTION) toggleDraft(item.actionId, null);
            else if (item.type == ChatSearchRows.TYPE_PERSON) toggleDraft(item.person.id, item.person.name);
            return;
        }
        switch (item.type) {
            case ChatSearchRows.TYPE_RECENT_QUERY:
                input.setText(item.text);
                input.setSelection(input.length());
                break;
            case ChatSearchRows.TYPE_PERSON:
                if (item.person.room && !item.person.openable()) {
                    Toast.makeText(activity, string(activity, "chat_unavailable"), Toast.LENGTH_SHORT).show();
                    break;
                }
                rememberQuery();
                if (item.person.room) {
                    if (homeState != null) homeState.recordRecentChat(session, item.person);
                    saveGlobalReturnAndNavigate(item.person.id, null);
                } else {
                    close(false);
                    ChatPeople.openProfile(ChatSearch.model(roomSnapshot), roomId(), item.person);
                }
                break;
            case ChatSearchRows.TYPE_MESSAGE:
            case ChatSearchRows.TYPE_PIN:
            case ChatSearchRows.TYPE_LINK:
                if (item.match != null) selectHit(item.match);
                break;
            case ChatSearchRows.TYPE_ACTION:
                onActionClick(item.actionId);
                break;
            default:
                break;
        }
    }

    @Override
    public void onClearRecents() {
        resultVersion++;
        recents.clear();
        renderUi(false);
    }

    @Override
    public void onRecentClick(String query) {
        if (moving || closing || navigating || query == null) return;
        input.setText(query);
        input.setSelection(input.length());
    }

    @Override
    public void onMediaClick(ChatSearchIndex.Match match) {
        if (moving || closing || navigating || match == null) return;
        selectHit(match);
    }

    @Override
    public void onActionClick(String actionId) {
        if ("see_all_chats".equals(actionId)) {
            selectTab(Tab.CHATS);
        } else if ("load_more".equals(actionId)) {
            maybeLoadMorePage(true);
        }
    }

    private void selectHit(ChatSearchIndex.Match match) {
        rememberQuery();
        ChatSearchIndex.Message target = match.message;
        if (isGlobal()) {
            saveGlobalReturnAndNavigate(target.roomId, target.id);
        } else {
            jumpRoomMessage(match);
        }
    }

    private static final long OPEN_LIMIT_MS = 1500;

    private void saveGlobalReturnAndNavigate(String targetRoomId, String targetEventId) {
        if (navigating || closing) return;
        navigating = true;
        navigatingRoomId = targetRoomId;
        navigatingEventId = targetEventId;
        destinationFilled = false;
        jump = targetEventId == null ? null : ChatSearch.follow(targetRoomId, targetEventId,
                ChatJump.later(worker.cache, targetRoomId, targetEventId));
        directory.demand(this, null, 0);
        if (filters != null) filters.dismissAll();
        hideKeyboard();

        if (homeState != null) {
            int first = list.getFirstVisiblePosition();
            View topChild = list.getChildAt(0);
            int top = topChild == null ? 0 : topChild.getTop();
            int tabX = tabScroller != null ? tabScroller.getScrollX() : 0;
            RenderedSnapshot snapshot = worker.cache == null ? null : new RenderedSnapshot(
                    worker.cache, messageMatches, mediaMatches, pinMatches, linkMatches,
                    unresolvedPins, peopleOrChats, roomMatchCounts, allSenders,
                    highlightTerms, activeWarningKey, activeWarningArg);
            homeState.saveReturn(new ChatSearch.GlobalReturnState(
                    session, queryText, activeFilters, activeTab.name(), explicitContentTab,
                    renderedLimit, first, top, tabX, pillScroller.getScrollX(), snapshot));
        }

        // The results stay on screen while Reddit builds the chat below them. See onDestinationReady.
        ChatSearch.registerNavigatingGlobal(this);
        progressBar.setBusy(true);
        root.postOnAnimation(() -> {
            if (!closing && navigating) ChatPeople.openFromHome(homeScreen, targetRoomId, targetEventId);
        });
        // On a slow connection Reddit's own loading page is better than a screen that does not react.
        ui.postDelayed(this::revealDestination, OPEN_LIMIT_MS);
    }

    private List<ChatSearchIndex.Match> activeMatches() {
        return activeTab == Tab.MEDIA ? mediaMatches
                : activeTab == Tab.PINS ? pinMatches
                : activeTab == Tab.LINKS ? linkMatches : messageMatches;
    }

    private void jumpRoomMessage(ChatSearchIndex.Match target) {
        List<ChatSearchIndex.Match> activeList = activeMatches();
        int pos = -1;
        for (int i = 0; i < activeList.size(); i++) {
            if (target.message.id.equals(activeList.get(i).message.id)) {
                pos = i;
                break;
            }
        }
        current = pos;
        currentEventId = target.message.id;
        if (expanded) {
            collapsedPillScrollX = pillScroller.getScrollX();
            expanded = false;
            hideKeyboard();
            animateClose();
        }
        updateMatchBarCount();
        updateHighlights();
        ChatSearch.follow(roomSnapshot.roomId, currentEventId, ChatJump.later(worker.cache, roomSnapshot.roomId, currentEventId))
                .offer(roomMessages == null ? Collections.emptyList() : roomMessages);
        if (!ChatSearch.scrollTo(roomSnapshot, currentEventId)) {
            cancelMotion();
            moving = false;
            reopen();
            ChatSearch.logFailure("Could not jump to chat message", null);
        }
    }

    private void stepMatch(int direction) {
        List<ChatSearchIndex.Match> activeList = activeMatches();
        if (activeList.isEmpty()) return;
        int next = current < 0 ? 0 : current + direction;
        if (next < 0 || next >= activeList.size()) return;
        jumpRoomMessage(activeList.get(next));
    }

    private void updateMatchBarCount() {
        List<ChatSearchIndex.Match> activeList = activeMatches();
        int total = activeList.size();
        if (current >= 0 && current < total) {
            count.setText(activity.getString(string(activity, "position"), current + 1, total));
        } else {
            count.setText(total == 0 ? activity.getString(string(activity, "none")) : plural("count", total));
        }
        setEnabled(older, current < total - 1);
        setEnabled(newer, current > 0);
    }

    private static void setEnabled(View button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.38f);
    }

    private void updateHighlights() {
        if (!isGlobal()) {
            ChatSearchHighlight.setQuery(activity, highlightTerms, eligibleIds, currentEventId);
        }
    }

    private void rememberQuery() {
        String q = queryText;
        if (q.isEmpty() || q.length() > 256) return;
        recents.removeIf(q::equalsIgnoreCase);
        recents.add(0, q);
        if (recents.size() > MAX_RECENTS) recents.remove(recents.size() - 1);
    }

    private String plural(String key, int value) {
        return activity.getResources().getQuantityString(
                resource(activity, "plurals", ChatSearchUi.PREFIX + key), value, value);
    }

    // ---- Helpers ------------------------------------------------------------------------------

    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static final class Geometry {
        final int top;
        final int height;
        final int iconX;

        Geometry(ViewGroup content, View anchor, boolean fullWidthAnchor) {
            int[] origin = new int[2];
            int[] location = new int[2];
            content.getLocationInWindow(origin);
            anchor.getLocationInWindow(location);
            iconX = location[0] - origin[0] + anchor.getWidth() / 2;
            int iconY = location[1] - origin[1] + anchor.getHeight() / 2;
            int statusBar = 0;
            WindowInsets insets = content.getRootWindowInsets();
            if (insets != null) {
                statusBar = Build.VERSION.SDK_INT >= 30
                        ? insets.getInsets(WindowInsets.Type.statusBars()).top
                        : insets.getSystemWindowInsetTop();
                statusBar = Math.max(0, statusBar - origin[1]);
            }
            float density = content.getResources().getDisplayMetrics().density;
            if (fullWidthAnchor) {
                top = statusBar;
                height = Math.round(56 * density);
                return;
            }
            int composeTop = 0;
            for (ViewParent parent = anchor.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent.getClass().getName().endsWith("AndroidComposeView")) {
                    ((View) parent).getLocationInWindow(location);
                    composeTop = location[1] - origin[1];
                    break;
                }
            }
            int headerTop = Math.max(Math.max(0, composeTop), statusBar);
            int headerHeight = 2 * (iconY - headerTop);
            if (headerHeight < 48 * density || headerHeight > 96 * density) {
                headerHeight = Math.round(56 * density);
                headerTop = Math.max(statusBar, iconY - headerHeight / 2);
            }
            top = headerTop;
            height = headerHeight;
        }
    }

    private final class Overlay extends FrameLayout {
        Overlay(Context context) {
            super(context);
            setFocusable(true);
            setFocusableInTouchMode(true);
            setDefaultFocusHighlightEnabled(false);
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            // Older messages load only while someone is looking at this screen.
            if (!closing) directory.attend(ChatSearchMode.this, visibility == VISIBLE, true);
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (!closing) finish();
        }
    }
}
