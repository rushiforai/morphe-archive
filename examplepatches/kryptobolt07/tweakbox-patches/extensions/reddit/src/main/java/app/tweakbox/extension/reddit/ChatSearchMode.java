package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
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

    enum Tab {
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

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ChatDirectory directory;
    private final Runnable directoryReady = () -> ui.post(this::mergeDirectory);

    private ChatCache observed;
    private final ChatSearchCoverage history;
    private ChatNames currentNames = new ChatNames();
    private boolean typedQuery;
    private boolean userScrolled;
    /** The worker is answering the query on screen. Newly loaded messages wait for it instead of restarting it. */
    private boolean answering;
    private boolean refreshWaiting;
    private long mergeAfter;
    private final Runnable merge = this::mergeDirectory;

    private void mergeDirectory() {
        if (closing || navigating) return;
        if (directory.progress() != history.progress || directory.work != history.work) renderUi(false);
        if (observed == directory.snapshot) {
            if (observed == null && directory.incomplete && notices.loading) queueQuery(0);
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
        else if (directory.incomplete && notices.loading) queueQuery(0);
    }

    /** Reflect current on-demand fetch status in the search field. */
    private void updateProgress() {
        history.refresh();
        boolean listing = history.progress == ChatDirectory.Progress.LISTING;
        boolean messages = selection.tab != Tab.CHATS && selection.tab != Tab.MEMBERS
                && history.progress == ChatDirectory.Progress.LOADING;
        // While a chat opens, the ring shows that instead.
        if (navigating) return;
        header.progressBar.setBusy(draftFilter == null && !notices.readFailed
                && (notices.loading || (isGlobal() && listing) || messages));
    }

    private void updateDemand(long delay) {
        if (closing || navigating || notices.loading || notices.readFailed) return;
        history.update(this, selection.tab, selection.filters, displayedKey, activeMatches(), renderedLimit, delay);
    }

    private void continueSearching() {
        if (closing || navigating) return;
        int total = activeMatches().size();
        history.extend(total);
        if (renderedLimit <= total) renderedLimit = total + PAGE_SIZE;
        directory.further();
        updateDemand(0);
        renderUi(false);
    }

    private boolean showWarmBrowse() {
        if (!isGlobal() || pendingRestore != null || observed == null || observed.browse == null) return false;
        worker.cache = observed;
        notices.loading = false;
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
        history.warm(observed, selection.filters);
        displayedKey = "\0" + selection.filters.signature();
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
    private final ChatSearchGeometry geometry;
    private final ChatSearchMotion motion;
    private final ChatBackGuard backGuard;
    private int headerBackground;

    private Overlay root;
    private ChatSearchHeader header;
    private ChatSearchField pillScroller;
    private final ChatPillAvatars roomAvatars = new ChatPillAvatars();
    private final ChatPillAvatars pillAvatars = new ChatPillAvatars();
    private boolean restoringHeader;
    private int collapsedPillScrollX;
    private EditText input;
    private ChatSearchPanel panel;
    private final ChatSearchStatus notices;
    private final Map<Tab, ChatResultPage> pages = new java.util.EnumMap<>(Tab.class);
    private ChatStickyDate stickyDate;
    private ChatResultPage suggestionsPage;
    private ChatResultPage page;
    private int resultVersion;
    private ListView list;
    private ChatMatchBar bar;
    private ChatSearchRows rows;
    private ChatFilters filters;

    private final Map<View, Integer> hiddenViews = new java.util.IdentityHashMap<>();

    private boolean expanded = true;
    private boolean moving;
    private boolean closing;
    private boolean navigating;
    private ChatSearchDestination destination;
    private boolean editorFocused;
    private ScrollAnchor pendingScrollRestore;
    private int pendingTabScrollX = -1;

    private ChatFilters.DraftFilter draftFilter;
    private ChatQuery.FilterSpec draftSelections;
    private String savedQueryBeforeDraft = "";
    private String draftInputText = "";
    private List<ChatPeople.Member> allRooms = Collections.emptyList();
    private Map<String, ChatPeople.Member> roomById = Collections.emptyMap();
    private String currentUserId;
    private List<ChatSearchIndex.SenderOption> allSenders = Collections.emptyList();
    private Map<String, Integer> roomMatchCounts = Collections.emptyMap();

    private final ChatSearchSelection selection;
    private String displayedKey = "";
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
    private ChatSearchKeyboard keyboard;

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
        history = new ChatSearchCoverage(directory, isGlobal(), roomId());
        notices = new ChatSearchStatus(activity, isGlobal(), roomName(), history, () -> {
            worker.cache = null;
            queueQuery(0);
        }, this::continueSearching, () -> selectTab(Tab.MESSAGES), () -> filters.clearAll());
        directory.prepare(activity, session);
        this.pendingRestore = restore;
        this.recents = recents;
        this.onClosed = onClosed;
        this.roomMessages = roomSnapshot == null ? null : roomSnapshot.messages;
        this.geometry = new ChatSearchGeometry(content, anchor, scopeKind == ChatQuery.ScopeKind.GLOBAL);
        this.motion = new ChatSearchMotion(activity, ui);
        this.backGuard = new ChatBackGuard(activity, this::onBack);
        selection = new ChatSearchSelection(scopeKind);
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
            mode.selection.tab = Tab.valueOf(section);
            mode.selection.explicit = true;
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

    void onDestinationReady(ChatSearch.Snapshot chat, View chatHeader) {
        if (destination != null) destination.onDestinationReady(chat, chatHeader, homeState);
    }

    void completeNavigation() {
        if (!navigating) return;
        navigating = false;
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
            if (isGlobal()) worker.prepareUnread(session, () -> ui.post(() -> {
                if (closing || navigating || restoringHeader) return;
                resultVersion++;
                renderUi(false);
            }));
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
                        panel.tabScroller.scrollTo(pendingRestore.tabScrollX, 0);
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
        selection.filters = pendingRestore.filters == null ? ChatQuery.FilterSpec.EMPTY : pendingRestore.filters;
        filters.restore(selection.filters);
        selection.query = pendingRestore.query == null ? "" : pendingRestore.query;
        selection.explicit = pendingRestore.explicitContentTab;
        renderedLimit = Math.max(PAGE_SIZE, pendingRestore.renderedLimit);
        if (pendingRestore.tabKey != null) {
            try {
                selection.tab = Tab.valueOf(pendingRestore.tabKey);
            } catch (IllegalArgumentException ignored) {}
        }
        displayedKey = selection.query + "\0" + selection.filters.signature();
        pendingScrollRestore = new ScrollAnchor(pendingRestore.scrollIndex, pendingRestore.scrollTop);
        pendingTabScrollX = pendingRestore.tabScrollX;
        if (!selection.query.isEmpty()) {
            input.removeTextChangedListener(this);
            input.setText(selection.query);
            input.setSelection(selection.query.length());
            input.addTextChangedListener(this);
            header.clear.setText(true);
        }
        if (pendingRestore.renderedSnapshot instanceof ChatResultSet) {
            resultVersion++;
            ChatResultSet snap = (ChatResultSet) pendingRestore.renderedSnapshot;
            worker.cache = snap.cache;
            notices.loading = false;
            notices.readFailed = false;
            notices.cacheAvailable = snap.cache.cacheAvailable;
            selection.pinsSupported = false;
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
            selection.ensureTabCompatible();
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
                    panel.tabScroller.scrollTo(tabX, 0);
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
        if (keyboard != null) keyboard.hide();
        if (!animate || root == null || !root.isAttachedToWindow()) {
            finish();
            return;
        }
        animateClose();
    }

    private void finish() {
        closing = true;
        navigating = false;
        if (destination != null) destination.stop();
        ChatSearch.clearNavigatingGlobal(this);
        ui.removeCallbacksAndMessages(null);
        motion.dispose(root, header, panel, bar);
        if (header.progressBar != null) header.progressBar.dispose();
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
        int lineColor = color(ctx, "rdt_line_color");

        root = new Overlay(ctx);
        if (isGlobal()) root.setBackgroundColor(background);
        root.setTranslationZ(dp(ctx, 16));
        if (Build.VERSION.SDK_INT >= 28) {
            root.setAccessibilityPaneTitle(ctx.getString(string(ctx, "title")));
        }

        header = new ChatSearchHeader(ctx, background, baseSearchHint());
        input = header.input;
        pillScroller = header.pillScroller;
        FrameLayout.LayoutParams headerParams = new FrameLayout.LayoutParams(-1, geometry.height);
        headerParams.topMargin = geometry.top;
        root.addView(header, headerParams);
        header.back.setOnClickListener(v -> onBack());
        input.setOnFocusChangeListener((v, hasFocus) -> {
            editorFocused = hasFocus;
            if (!closing && !isGlobal() && !selection.searching()) {
                renderUi(false);
            }
        });
        input.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            if (draftFilter != null) {
                commitInlineFilter(draftSelections);
                return true;
            }
            rememberQuery();
            if (!isGlobal() && selection.tab == Tab.MESSAGES && !messageMatches.isEmpty()) {
                jumpRoomMessage(messageMatches.get(0));
            } else {
                keyboard.hide();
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
                if (!selection.filters.isEmpty()) {
                    filters.removeLastActive();
                    return true;
                }
            }
            return false;
        });
        header.erase.setOnClickListener(v -> {
            // Clearing text leaves active filters intact per spec.
            input.setText("");
            input.requestFocus();
            keyboard.show();
        });
        header.slidersAnchor.setOnClickListener(v -> openFilterMenu());
        header.applySelection.setOnClickListener(v -> commitInlineFilter(draftSelections));

        panel = new ChatSearchPanel(activity, background, lineColor, new SectionTurns());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -1);
        params.topMargin = geometry.top + geometry.height;
        root.addView(panel, params);
        bar = new ChatMatchBar(ctx, background, iconColor, lineColor, this::reopen, this::stepMatch, () -> close(true));
        root.addView(bar, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));

        filters = new ChatFilters(ctx, root, scopeKind, this);

        keyboard = new ChatSearchKeyboard(activity, content, root, input, bar);
        input.addTextChangedListener(this);
        keyboard.followKeyboard();
        renderUi(true);
    }

    private void activatePage() {
        ChatResultPage next = draftFilter == null ? pages.get(selection.tab) : suggestionsPage;
        if (next != null && next == page) return;
        if (page != null) list.fling(0);
        if (next == null) {
            next = createPage(activity);
            if (draftFilter == null) pages.put(selection.tab, next);
            else suggestionsPage = next;
        }
        if (page != null && pendingScrollRestore == null) {
            renderedLimit = next.version == resultVersion ? next.limit : PAGE_SIZE;
        }
        page = next;
        list = page.list;
        rows = page.rows;
        stickyDate = page.stickyDate;
        keyboard.activate(list);
        int step = turnStep;
        turnStep = 0;
        panel.pager.show(page, draftFilter == null ? step : 0);
    }

    /** The side from which the next section slides in. Zero when it just replaces the current one. */
    private int turnStep;
    private Tab turnedFrom;

    private final class SectionTurns implements ChatSectionPager.Host {
        @Override public boolean turn(int step) {
            if (navigating || closing || moving || draftFilter != null || panel.tabScroller.getVisibility() != View.VISIBLE) {
                return false;
            }
            List<Tab> tabs = selection.visibleTabs();
            int next = tabs.indexOf(selection.tab) + step;
            if (next < 0 || next >= tabs.size()) return false;
            if (keyboard.visible()) keyboard.hide();
            turnedFrom = selection.tab;
            turnStep = step;
            selection.tab = tabs.get(next);
            renderUi(false);
            return true;
        }

        @Override public void turned(boolean stayed) {
            if (closing || draftFilter != null) return;
            if (stayed) {
                selection.explicit = true;
                updateDemand(0);
            } else if (turnedFrom != null && selection.visibleTabs().contains(turnedFrom)) {
                selection.tab = turnedFrom;
                renderUi(false);
            }
            turnedFrom = null;
        }

        @Override public void moved(float remaining) {
            panel.move(turnedFrom, remaining);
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
                    if (keyboard.visible()) keyboard.hide();
                    if (view == ChatSearchMode.this.list && draftFilter == null && view.isShown() && !notices.loading) {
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
                if (draftFilter == null && view.isShown() && !notices.loading
                        && totalCount > 1 && firstVisible + visibleCount >= totalCount - 4) {
                    maybeLoadMorePage(userScrolled);
                }
            }
        });
        panel.pager.addView(next, new FrameLayout.LayoutParams(-1, -1));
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
        if (closing || navigating || notices.loading || !list.isShown()) return;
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
        boolean show = draftFilter == null && !notices.loading && !notices.readFailed
                && (selection.tab == Tab.MESSAGES || selection.tab == Tab.ALL || selection.tab == Tab.MEDIA);
        stickyDate.update(list, rows, show);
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
                    keyboard.show();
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
        if (expanded && (keyboard.visible()
                || (!isGlobal() && !selection.searching() && input.hasFocus() && !recents.isEmpty()))) {
            keyboard.hide();
            if (!isGlobal() && !selection.searching()) renderUi(false);
        } else if (!expanded) {
            reopen();
        } else {
            close(true);
        }
    }

    // ---- Filter menu & callbacks --------------------------------------------------------------

    private void openFilterMenu() {
        if (closing || navigating) return;
        if (keyboard.visible()) keyboard.hide();
        filters.showMenu(header.slidersAnchor);
    }

    @Override
    public void onStartInlineFilter(ChatFilters.DraftFilter draft) {
        if (closing || draft == null) return;
        savedQueryBeforeDraft = selection.query;
        draftSelections = selection.filters;
        draftFilter = draft;
        draftInputText = "";

        input.removeTextChangedListener(this);
        input.setText("");
        input.setHint(draftHint(draft));
        input.addTextChangedListener(this);
        header.clear.setText(false);
        updateFilterAffordances();
        renderUi(true);

        input.requestFocus();
        if (draft != ChatFilters.DraftFilter.HAS && draft != ChatFilters.DraftFilter.KIND) {
            keyboard.show();
        } else {
            keyboard.hide();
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
        selection.query = restoredQuery == null ? "" : restoredQuery;
        input.removeTextChangedListener(this);
        input.setText(selection.query);
        input.setSelection(selection.query.length());
        input.addTextChangedListener(this);
        header.clear.setText(!selection.query.isEmpty());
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
        selection.filter(next, messageFilterAdded);
        current = -1;
        currentEventId = null;
        renderedLimit = PAGE_SIZE;
        typedQuery = false;
        history.reset();
        ChatSearchHighlight.clear();
        updateFilterAffordances();
        queueQuery(0);
    }

    @Override
    public void onMenuDismissed() {
        // Leave focus/keyboard unobtrusive after closing menu.
    }

    private void updateFilterAffordances() {
        header.applySelection.setVisibility(draftFilter != null ? View.VISIBLE : View.GONE);
        header.slidersAnchor.setVisibility(draftFilter != null ? View.GONE : View.VISIBLE);
        int activeCount = selection.filters.activeCount();
        int brand = accent(activity);
        header.slidersBadge.setVisibility(activeCount > 0 ? View.VISIBLE : View.GONE);
        if (activeCount > 0) header.slidersBadge.setText(String.valueOf(activeCount));
        if (header.slidersIcon != null) {
            header.slidersIcon.setImageTintList(ColorStateList.valueOf(
                    activeCount > 0 ? brand : color(activity, "rdt_body_text_color")));
        }

        String dateLabel = filters == null ? null : filters.compactDateLabel();
        ChatQuery.FilterSpec displayed = draftFilter == null ? selection.filters : draftSelections;
        roomAvatars.sync(activity, session, null, roomById, displayed.rooms, draftFilter == ChatFilters.DraftFilter.IN_CHAT);
        pillAvatars.sync(activity, session, allSenders, null, displayed.senders, draftFilter == ChatFilters.DraftFilter.FROM);
        int pillCount = ChatFilterPills.render(activity, header.filterChips, displayed, draftFilter, dateLabel,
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
                            if (keyboard.visible()) keyboard.hide();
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

        header.searchGlass.setVisibility(pillCount > 0 ? View.GONE : View.VISIBLE);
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
        header.clear.setText(!raw.isEmpty());
        String next = raw.trim();

        if (draftFilter != null) {
            if (!next.equals(draftInputText)) {
                draftInputText = next;
                renderUi(true);
            }
            return;
        }

        if (next.equals(selection.query)) return;

        selection.type(next);
        current = -1;
        currentEventId = null;
        renderedLimit = PAGE_SIZE;
        typedQuery = true;
        history.reset();
        ChatSearchHighlight.clear();
        queueQuery(QUERY_DELAY_MS);
    }

    private void queueQuery(int delay) {
        revision++;
        answering = refreshWaiting = false;
        ui.removeCallbacks(runSearch);
        worker.cancel(!isGlobal());
        if (worker.cache == null) {
            notices.loading = true;
            notices.readFailed = false;
            renderUi(false);
        }
        if (!isGlobal() || directory.snapshot != null || directory.incomplete) ui.postDelayed(runSearch, delay);
    }

    private void submitQuery() {
        final int submitted = revision;
        answering = true;
        final long started = android.os.SystemClock.uptimeMillis();
        final String words = selection.query;
        final ChatQuery.FilterSpec filterSpec = selection.filters;
        final ChatCache shared = directory.snapshot;
        final List<?> snapshotMessages = roomMessages;
        final Object roomModel = isGlobal() ? null : ChatSearch.model(roomSnapshot);
        final String key = words + "\0" + filterSpec.signature();

        worker.submit(() -> {
            try {
                ChatCache loaded = worker.load(activity, session, isGlobal(), roomId(), roomName(),
                        snapshotMessages, roomModel, shared);
                if (submitted != revision) return;

                ChatSearchBatch batch = new ChatSearchBatch(worker, loaded, scopeKind, roomId(), roomName(),
                        roomModel, words, filterSpec, () -> submitted != revision);
                ui.post(() -> {
                    if (closing || revision != submitted) return;
                    answering = false;
                    // A slow search over a large history must not run back to back while more arrives.
                    long now = android.os.SystemClock.uptimeMillis();
                    mergeAfter = now + Math.min(15_000, Math.max(400, 3 * (now - started)));
                    applyBatch(key, loaded, batch);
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
                    notices.loading = false;
                    notices.readFailed = true;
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

    private void applyBatch(String key, ChatCache loaded, ChatSearchBatch batch) {
        boolean resetScroll = !key.equals(displayedKey);
        if (resetScroll) {
            history.reset();
        }
        displayedKey = key;
        resultVersion++;
        notices.loading = false;
        notices.readFailed = false;
        notices.cacheAvailable = loaded.cacheAvailable;
        selection.pinsSupported = !isGlobal() && loaded.pinsSupported;
        totalAvailableMessages = batch.available;
        eligibleIds = batch.highlighted;
        messageMatches = batch.matches.messages;
        mediaMatches = batch.matches.media;
        pinMatches = batch.matches.pins;
        linkMatches = batch.matches.links;
        unresolvedPins = batch.parsed.hasCriteria ? Collections.emptyList() : loaded.unresolvedPinIds;
        peopleOrChats = batch.directory;
        boolean newPortraits = roomById != loaded.roomById;
        allRooms = loaded.rooms;
        roomById = loaded.roomById;
        currentUserId = loaded.currentUserId;
        currentNames = loaded.names;
        allSenders = batch.senderOptions;
        if (newPortraits && (!selection.filters.isEmpty() || draftFilter != null)) {
            int offset = pillScroller.getScrollX();
            boolean restoring = restoringHeader;
            restoringHeader = true;
            updateFilterAffordances();
            restoringHeader = restoring;
            if (!restoring) pillScroller.post(() -> pillScroller.scrollTo(offset, 0));
        }
        roomMatchCounts = batch.activeRoomCounts;
        highlightTerms = batch.parsed.positiveTerms;
        activeWarningKey = batch.parsed.warningKey;
        activeWarningArg = batch.parsed.warningArg;
        history.accept(batch);

        selection.ensureTabCompatible();

        if (batch.parsed.hasOperators && selection.tab == Tab.MEMBERS) selection.tab = Tab.MESSAGES;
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
    }

    // ---- Tabs & layout state ------------------------------------------------------------------

    private void selectTab(Tab next) {
        if (next == selection.tab || navigating || closing) return;
        panel.pager.settleNow();
        if (next == selection.tab) return;
        List<Tab> tabs = selection.visibleTabs();
        int from = tabs.indexOf(selection.tab);
        turnStep = from < 0 ? 0 : Integer.signum(tabs.indexOf(next) - from);
        turnedFrom = selection.tab;
        selection.tab = next;
        selection.explicit = true;
        updateDemand(0);
        renderUi(false);
    }

    // ---- Render rows, status, coverage & empty states -----------------------------------------

    private void renderUi(boolean resetScroll) {
        activatePage();
        updateProgress();
        if (draftFilter != null) {
            panel.showSuggestions(page);

            List<ChatSearchRows.Item> suggestions = ChatFilterSuggestions.build(activity, draftFilter,
                    draftInputText, draftSelections, allRooms, allSenders, currentNames, worker.unread);
            List<String> needle = draftInputText.isEmpty() ? Collections.emptyList()
                    : Collections.singletonList(ChatSearchIndex.fold(draftInputText));
            rows.setIdentityContext(currentUserId, roomById, worker.cache, worker.unread);
            rows.update(suggestions, needle);

            panel.showSuggestionState(page, draftFilter, suggestions.isEmpty());
            if (resetScroll) list.setSelection(0);
            glanceSoon();
            return;
        }

        panel.rebuildTabs(selection, peopleOrChats.size(), messageMatches.size(), restoringHeader, this::selectTab);
        panel.renderWarning(activeWarningKey, activeWarningArg);

        // A new question gets a new answer from the top. The same question keeps each section where it was.
        String asked = selection.query + "\0" + selection.filters.signature();
        if (!asked.equals(page.question)) {
            if (page.question != null && pendingScrollRestore == null) {
                resetScroll = true;
                if (page.limit > PAGE_SIZE) renderedLimit = PAGE_SIZE;
            }
            page.question = asked;
        }

        // In a room, focusing the empty editor shows room-local recent queries with Clear.
        boolean showRoomRecents = !isGlobal() && !selection.searching() && editorFocused && !recents.isEmpty();
        boolean showSkeletons = notices.shouldShowSkeletons(selection.tab, showRoomRecents);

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
            rows.setIdentityContext(currentUserId, roomById, worker.cache, worker.unread);
            rows.update(notices.readFailed ? Collections.emptyList() : resultSet().buildRows(activity, selection.tab,
                    renderedLimit, recents, history.progress, isGlobal(), selection.searching(), notices.loading,
                    showRoomRecents, showSkeletons), selection.query.isEmpty() ? Collections.emptyList()
                    : Collections.singletonList(ChatSearchIndex.fold(selection.query)));
        }
        notices.render(page, selection, showRoomRecents, activeMatches(), activeCategoryCount(),
                !messageMatches.isEmpty(), totalAvailableMessages);

        boolean emptyVisible = page.emptyState.getVisibility() == View.VISIBLE;
        // Media starts with its day divider, which brings its own space.
        int topPad = 0;
        if (list.getPaddingTop() != topPad) {
            list.setPadding(list.getPaddingLeft(), topPad, list.getPaddingRight(), list.getPaddingBottom());
        }
        page.listStage.setVisibility(emptyVisible ? View.GONE : View.VISIBLE);
        list.setVisibility(emptyVisible ? View.GONE : View.VISIBLE);
        if (pendingScrollRestore != null && !notices.loading && rows.getCount() > 0) {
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

    private ChatResultSet resultSet() {
        return new ChatResultSet(
                    worker.cache, messageMatches, mediaMatches, pinMatches, linkMatches,
                    unresolvedPins, peopleOrChats, roomMatchCounts, allSenders,
                    highlightTerms, activeWarningKey, activeWarningArg);
    }

    private int activeCategoryCount() {
        switch (selection.tab) {
            case MEDIA: return mediaMatches.size();
            case PINS: return pinMatches.size();
            case LINKS: return linkMatches.size();
            case ALL: return peopleOrChats.size() + messageMatches.size();
            case MESSAGES:
            default: return messageMatches.size();
        }
    }

    private void maybeLoadMorePage(boolean fromUserScroll) {
        if (draftFilter != null || selection.tab == Tab.CHATS || selection.tab == Tab.MEMBERS) return;
        int total = activeMatches().size();
        if (renderedLimit < total) {
            renderedLimit += PAGE_SIZE;
            renderUi(false);
        } else if (history.progress == ChatDirectory.Progress.PAUSED) {
            if (fromUserScroll) {
                userScrolled = false;
                continueSearching();
            }
        } else if (fromUserScroll && history.canStart(selection.filters)) {
            history.extend(total);
            updateDemand(0);
            renderUi(false);
        } else if (fromUserScroll && history.advanceIfReached(total)) {
            if (renderedLimit <= total) renderedLimit = total + PAGE_SIZE;
            updateDemand(0);
            renderUi(false);
        }
    }

    // ---- Row clicks & navigation --------------------------------------------------------------

    private void onRowClicked(int position) {
        if ((page == suggestionsPage && draftFilter == null) || panel.pager.moving() || moving || closing || navigating || position < 0 || position >= rows.getCount()) return;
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

    private void saveGlobalReturnAndNavigate(String targetRoomId, String targetEventId) {
        if (navigating || closing) return;
        navigating = true;
        destination = new ChatSearchDestination(root, targetRoomId, targetEventId, worker.cache,
                () -> navigating && !closing, () -> header.progressBar.setBusy(false),
                () -> motion.slideInChat(content, root, header, panel, headerBackground, this::completeNavigation));
        directory.demand(this, null, 0);
        if (filters != null) filters.dismissAll();
        keyboard.hide();

        if (homeState != null) {
            int first = list.getFirstVisiblePosition();
            View topChild = list.getChildAt(0);
            int top = topChild == null ? 0 : topChild.getTop();
            int tabX = panel != null ? panel.tabScroller.getScrollX() : 0;
            ChatResultSet snapshot = worker.cache == null ? null : resultSet();
            homeState.saveReturn(new ChatSearch.GlobalReturnState(
                    session, selection.query, selection.filters, selection.tab.name(), selection.explicit,
                    renderedLimit, first, top, tabX, pillScroller.getScrollX(), snapshot));
        }

        // The results stay on screen while Reddit builds the chat below them. See onDestinationReady.
        ChatSearch.registerNavigatingGlobal(this);
        header.progressBar.setBusy(true);
        destination.open(ui, homeScreen);
    }

    private List<ChatSearchIndex.Match> activeMatches() {
        return selection.tab == Tab.MEDIA ? mediaMatches
                : selection.tab == Tab.PINS ? pinMatches
                : selection.tab == Tab.LINKS ? linkMatches : messageMatches;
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
            keyboard.hide();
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
        bar.update(current, activeMatches().size());
    }

    private void updateHighlights() {
        if (!isGlobal()) {
            ChatSearchHighlight.setQuery(activity, highlightTerms, eligibleIds, currentEventId);
        }
    }

    private void rememberQuery() {
        String q = selection.query;
        if (q.isEmpty() || q.length() > 256) return;
        recents.removeIf(q::equalsIgnoreCase);
        recents.add(0, q);
        if (recents.size() > MAX_RECENTS) recents.remove(recents.size() - 1);
    }

    // ---- Helpers ------------------------------------------------------------------------------

    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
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
