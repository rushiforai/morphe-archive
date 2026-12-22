package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kotlin.jvm.functions.Function1;

/**
 * Separated entry points for Chats home (global search) and individual conversations (room search).
 * Each entry captures its own immutable scope, state, and return path.
 */
public final class ChatSearch {
    static final String LOG_TAG = "TweakboxChatSearch";

    private static final Function1<Context, View> CREATE_ROOM_BUTTON = new RoomButtonFactory();
    private static final Function1<Context, View> CREATE_HOME_LAUNCHER = new HomeLauncherFactory();
    private static final RoomModels ROOM_MODELS = new RoomModels();
    private static final HomeBindings HOME_BINDINGS = new HomeBindings();
    static final HomeSessionState HOME_STATE = new HomeSessionState();
    private static ChatSearchMode navigatingGlobal;
    private static volatile ChatJump jump;
    /** The header button of the chat on screen. */
    private static WeakReference<View> conversation = new WeakReference<>(null);

    private ChatSearch() {}

    static void registerNavigatingGlobal(ChatSearchMode mode) {
        if (navigatingGlobal != null && navigatingGlobal != mode) {
            navigatingGlobal.completeNavigation();
        }
        navigatingGlobal = mode;
    }

    static void clearNavigatingGlobal(ChatSearchMode mode) {
        if (navigatingGlobal == mode) {
            navigatingGlobal = null;
        }
    }

    static View roomButton() { return conversation.get(); }

    static boolean inConversation() {
        View chat = conversation.get();
        return chat != null && chat.isAttachedToWindow();
    }

    static ChatJump follow(String roomId, String eventId, int newer) {
        return jump = new ChatJump(roomId, eventId, newer);
    }

    /** The SDK can construct its anchor after the header already observed a full timeline. */
    public static boolean centerAnchor(String event) {
        ChatJump open = jump;
        return open != null && open.centers(event, System.currentTimeMillis())
                && (ExtraFeatures.search() || ExtraFeatures.chatUnread());
    }

    static void notifyConversationReady(Snapshot snapshot, View targetView) {
        ChatJump open = jump;
        ChatReadActions.bind(snapshot, targetView, navigatingGlobal != null);
        ChatReadActions.ready(snapshot);
        if (open != null && open.room.equals(snapshot.roomId)) {
            if (open.offer(snapshot.messages)) targetView.post(() -> {
                if (jump == open && targetView.isAttachedToWindow() && centerAnchor(open.event)) {
                    scrollTo(snapshot, open.event);
                }
            });
        }
        ChatSearchMode pending = navigatingGlobal;
        if (pending != null) {
            pending.onDestinationReady(snapshot, targetView);
        }
    }

    static void notifyConversationDetached() {
        ChatHomeLauncher launcher = ChatHomeLauncher.active.get();
        if (launcher != null && launcher.isAttachedToWindow()) {
            launcher.tryRestoreImmediately();
        }
    }

    // ---- Room entry (header magnifier inside one conversation) --------------------------------

    /** Called from the conversation header composable with its view state and composer. */
    public static void render(Object viewState, Object composer) {
        if (!ExtraFeatures.search()) {
            if (ChatReadActions.anyEnabled()) {
                try {
                    Snapshot snapshot = readSnapshot(viewState);
                    if (snapshot != null && snapshot.ready) {
                        ChatReadActions.bind(snapshot, null, false);
                        ChatReadActions.ready(snapshot);
                    }
                } catch (RuntimeException exception) {
                    logFailure("Could not bind chat read actions", exception);
                }
            }
            return;
        }
        try {
            Snapshot snapshot = readSnapshot(viewState);
            renderAndroidView(CREATE_ROOM_BUTTON, new BindRoomButton(snapshot), composer);
        } catch (RuntimeException exception) {
            logFailure("Could not render room chat search", exception);
        }
    }

    /** Called when ChatViewModel emits a view state to associate the room with its view model. */
    public static void bindViewModel(Object viewState, Object viewModel) {
        try {
            Snapshot snapshot = readSnapshot(viewState);
            if (snapshot != null) ROOM_MODELS.put(snapshot, viewModel);
        } catch (RuntimeException exception) {
            logFailure("Could not bind room chat search", exception);
        }
    }

    static boolean scrollTo(Snapshot snapshot, String eventId) {
        Object viewModel = ROOM_MODELS.get(snapshot);
        if (viewModel == null) return false;
        try {
            dispatch(viewModel, newScrollToMessage(eventId));
            return true;
        } catch (RuntimeException exception) {
            logFailure("Could not scroll to a chat message", exception);
            return false;
        }
    }

    static Object model(Object session, String roomId) {
        return ROOM_MODELS.get(new Snapshot(session, roomId, null, null, false));
    }

    static Object model(Snapshot snapshot) {
        return snapshot == null ? null : ROOM_MODELS.get(snapshot);
    }

    // ---- Home entry (full-width launcher on Chats home V1 & V2) -------------------------------

    /** Called from ChatHomeScreen.d3 and ChatV2HomeScreen.d3 to map ViewState to (ViewModel, Screen). */
    public static void bindHome(Object viewState, Object viewModel, Object screen) {
        try {
            if (viewState != null && viewModel != null && screen != null) {
                HOME_BINDINGS.put(viewState, viewModel, screen);
            }
            if (!ExtraFeatures.search() && ChatReadActions.anyEnabled()) {
                Object s = readHomeSession(viewModel);
                ChatReadActions.account(s, AppContext.get());
                ChatReadActions.leaveRoom();
            }
        } catch (RuntimeException exception) {
            logFailure("Could not bind Chats home search", exception);
        }
    }

    /** Called from the top Column of Chats home V1 and V2 to insert the full-width launcher row. */
    public static void renderHome(Object viewState, Object composer) {
        if (!ExtraFeatures.search()) return;
        try {
            HomeBinding binding = HOME_BINDINGS.get(viewState);
            renderFullWidthAndroidView(CREATE_HOME_LAUNCHER, new BindHomeLauncher(binding), composer);
        } catch (RuntimeException exception) {
            logFailure("Could not render Chats home search launcher", exception);
        }
    }

    static Object readHomeSession(Object viewModel) {
        if (viewModel == null) return null;
        try {
            return homeSession(viewModel);
        } catch (RuntimeException exception) {
            logFailure("Could not read active Matrix session from Chats home", exception);
            return null;
        }
    }

    // ---- Return to results --------------------------------------------------------------------

    /** Called when a swipe back starts. True for a chat opened from results, whose way back is not Chats home. */
    public static boolean returnsToResults(Object screen) {
        try {
            GlobalReturnState state = HOME_STATE.pendingReturn;
            Object model = state == null ? null : state.model.get();
            return model != null && chatModel(screen) == model;
        } catch (RuntimeException exception) {
            logFailure("Could not check the way back", exception);
            return false;
        }
    }

    /** Called right before Reddit removes a screen, while the last frame still shows it. */
    public static void leaving(Object screen) {
        try {
            View chat = conversation.get();
            if (chat != null && returnsToResults(screen)) ChatHomeLauncher.returning(chat);
        } catch (RuntimeException exception) {
            logFailure("Could not return to results", exception);
        }
    }

    // ---- Patch-replaced bridges ---------------------------------------------------------------

    private static Snapshot readSnapshot(Object viewState) { throw new IllegalStateException(); }
    /** The view model of a chat screen, or null for any other screen. */
    private static Object chatModel(Object screen) { throw new IllegalStateException(); }
    private static Object homeSession(Object viewModel) { throw new IllegalStateException(); }

    static void renderAndroidView(Function1<Context, View> factory,
                                          Function1<View, Void> update, Object composer) {
        throw new IllegalStateException();
    }

    static void renderFullWidthAndroidView(Function1<Context, View> factory,
                                                   Function1<View, Void> update, Object composer) {
        throw new IllegalStateException();
    }

    private static Object newScrollToMessage(String eventId) { throw new IllegalStateException(); }
    static void dispatch(Object viewModel, Object event) { throw new IllegalStateException(); }

    static void logFailure(String operation, RuntimeException exception) {
        if (Diagnostics.RECORDING) Diagnostics.event(operation + (exception == null ? "" : " " + exception.getClass().getSimpleName()));
        Log.w(LOG_TAG, exception == null ? operation : operation + " (" + exception.getClass().getSimpleName() + ")");
    }

    /** Totals only. Callers must never pass an identifier, name, cursor or message. */
    static void logCounts(String counts) { Diagnostics.event(counts); }

    // ---- Snapshots & bindings -----------------------------------------------------------------

    /** Called by the patched reader with the parts of Reddit's view state. Null hides search in this chat. */
    static Snapshot snapshot(Object session, String roomId, String roomName, List<?> messages,
                             Object membership, Object roomType) {
        if (session == null || roomId == null || roomId.isEmpty()) return null;
        String access = membership instanceof Enum ? ((Enum<?>) membership).name() : "";
        ChatPeople.Member known = known(session, roomId);
        // Reddit drops chats that were quiet for long. They open as a preview although the account is still in them.
        boolean dropped = access.isEmpty() || access.equals("NONE") || access.equals("PEEK");
        if (!access.equals("JOIN") && !(dropped && known != null && known.readable)) return null;
        String type = roomType instanceof Enum ? ((Enum<?>) roomType).name() : "";
        boolean direct = type.equals("DIRECT") || type.equals("TITLED_DIRECT") || type.equals("SELF")
                || (known != null && known.type == ChatRooms.Type.DIRECT);
        return new Snapshot(session, roomId, roomName, messages, !direct);
    }

    private static ChatPeople.Member known(Object session, String roomId) {
        ChatCache cache = HOME_STATE.owns(session) ? HOME_STATE.directory.snapshot : null;
        return cache == null ? null : cache.roomById.get(roomId);
    }

    /**
     * Called while Reddit builds a chat's header state. Reddit shows a raw ID or a placeholder when it no longer has
     * the name. A usable name always stays.
     */
    public static String roomTitle(String roomId, String name) {
        try {
            if (roomId == null || !ChatNames.weak(name)) return name;
            ChatCache cache = HOME_STATE.directory.snapshot;
            ChatPeople.Member known = cache == null ? null : cache.roomById.get(roomId);
            if (known != null && !known.placeholder) return known.name;
            return name != null && name.startsWith("!") ? known == null ? "Chat" : known.name : name;
        } catch (RuntimeException exception) {
            logFailure("Could not name a chat", exception);
            return name;
        }
    }

    static final class Snapshot {
        final Object session;
        final String roomId;
        final String roomName;
        final List<?> messages;
        final boolean group;
        /** Reddit has shown the conversation. Until then there is only a header. */
        final boolean ready;

        Snapshot(Object session, String roomId, String roomName, List<?> messages, boolean group) {
            this.session = session;
            this.roomId = roomId;
            this.roomName = roomName == null ? "" : roomName;
            this.messages = messages == null ? Collections.emptyList() : messages;
            ready = messages != null;
            this.group = group;
        }
    }

    static final class HomeBinding {
        final WeakReference<Object> viewModel;
        final WeakReference<Object> screen;

        HomeBinding(Object viewModel, Object screen) {
            this.viewModel = new WeakReference<>(viewModel);
            this.screen = new WeakReference<>(screen);
        }

        Object session() {
            return readHomeSession(viewModel.get());
        }
    }

    /** Saved global search state owned exclusively by Chats home for Back return after a jump. */
    static final class GlobalReturnState {
        final WeakReference<Object> session;
        /** The chat that was opened from these results. */
        WeakReference<Object> model = new WeakReference<>(null);
        final String query;
        final ChatQuery.FilterSpec filters;
        final String tabKey;
        final boolean explicitContentTab;
        final int renderedLimit;
        final int scrollIndex;
        final int scrollTop;
        final int tabScrollX;
        final int pillScrollX;
        final Object renderedSnapshot;

        GlobalReturnState(Object session, String query, ChatQuery.FilterSpec filters,
                          String tabKey, boolean explicitContentTab, int renderedLimit,
                          int scrollIndex, int scrollTop, int tabScrollX, int pillScrollX, Object renderedSnapshot) {
            this.session = new WeakReference<>(session);
            this.query = query;
            this.filters = filters;
            this.tabKey = tabKey;
            this.explicitContentTab = explicitContentTab;
            this.renderedLimit = renderedLimit;
            this.scrollIndex = scrollIndex;
            this.scrollTop = scrollTop;
            this.tabScrollX = tabScrollX;
            this.pillScrollX = pillScrollX;
            this.renderedSnapshot = renderedSnapshot;
        }

        boolean matches(Object currentSession) {
            return currentSession != null && session.get() == currentSession;
        }
    }

    /** Session-scoped global recents (queries + chats) and return state; cleared on account swap. */
    static final class HomeSessionState {
        private WeakReference<Object> session = new WeakReference<>(null);
        final List<String> recentQueries = new ArrayList<>();
        final List<ChatPeople.Member> recentChats = new ArrayList<>();
        GlobalReturnState pendingReturn;
        volatile ChatDirectory directory = new ChatDirectory();

        synchronized boolean owns(Object active) { return active != null && session.get() == active; }

        synchronized void syncSession(Object active) {
            if (active == null || session.get() != active) {
                directory.revoke();
                directory = new ChatDirectory();
                session = new WeakReference<>(active);
                recentQueries.clear();
                recentChats.clear();
                pendingReturn = null;
            }
        }

        synchronized void recordRecentChat(Object active, ChatPeople.Member chat) {
            syncSession(active);
            if (chat == null || chat.id == null) return;
            recentChats.removeIf(item -> chat.id.equals(item.id));
            recentChats.add(0, chat);
            if (recentChats.size() > 6) recentChats.remove(recentChats.size() - 1);
        }

        synchronized void saveReturn(GlobalReturnState state) {
            pendingReturn = state;
        }

        synchronized void arrived(Object model) {
            if (pendingReturn != null && model != null && pendingReturn.model.get() == null) {
                pendingReturn.model = new WeakReference<>(model);
            }
        }

        synchronized GlobalReturnState consumeReturn(Object active) {
            if (pendingReturn != null && pendingReturn.matches(active)) {
                GlobalReturnState state = pendingReturn;
                pendingReturn = null;
                return state;
            }
            pendingReturn = null;
            return null;
        }

        synchronized void clearReturn() {
            pendingReturn = null;
        }
    }

    // Explicit Function1 implementors (R8 runs before dex desugaring).
    private static final class RoomButtonFactory implements Function1<Context, View> {
        @Override
        public View invoke(Context context) {
            return new SearchButton(context);
        }
    }

    private static final class BindRoomButton implements Function1<View, Void> {
        private final Snapshot snapshot;

        BindRoomButton(Snapshot snapshot) {
            this.snapshot = snapshot;
        }

        @Override
        public Void invoke(View view) {
            try {
                ((SearchButton) view).bind(snapshot);
            } catch (RuntimeException exception) {
                logFailure("Could not update room chat search", exception);
            }
            return null;
        }
    }

    private static final class HomeLauncherFactory implements Function1<Context, View> {
        @Override
        public View invoke(Context context) {
            return new ChatHomeLauncher(context);
        }
    }

    private static final class BindHomeLauncher implements Function1<View, Void> {
        private final HomeBinding binding;

        BindHomeLauncher(HomeBinding binding) {
            this.binding = binding;
        }

        @Override
        public Void invoke(View view) {
            try {
                ((ChatHomeLauncher) view).bind(binding);
            } catch (RuntimeException exception) {
                logFailure("Could not update Chats home search launcher", exception);
            }
            return null;
        }
    }

    private static final class RoomModels {
        private static final int SIZE = 4;
        private final WeakReference<?>[] sessions = new WeakReference<?>[SIZE];
        private final String[] rooms = new String[SIZE];
        private final WeakReference<?>[] models = new WeakReference<?>[SIZE];
        private int next;

        synchronized void put(Snapshot snapshot, Object viewModel) {
            int slot = find(snapshot);
            if (slot >= 0) {
                if (models[slot].get() != viewModel) models[slot] = new WeakReference<>(viewModel);
                return;
            }
            slot = next;
            next = (next + 1) % SIZE;
            sessions[slot] = new WeakReference<>(snapshot.session);
            rooms[slot] = snapshot.roomId;
            models[slot] = new WeakReference<>(viewModel);
        }

        synchronized Object get(Snapshot snapshot) {
            int slot = find(snapshot);
            return slot < 0 ? null : models[slot].get();
        }

        private int find(Snapshot snapshot) {
            for (int i = 0; i < SIZE; i++) {
                if (sessions[i] != null && sessions[i].get() == snapshot.session
                        && snapshot.roomId.equals(rooms[i])) {
                    return i;
                }
            }
            return -1;
        }
    }

    private static final class HomeBindings {
        private static final int SIZE = 4;
        private final WeakReference<?>[] states = new WeakReference<?>[SIZE];
        private final HomeBinding[] bindings = new HomeBinding[SIZE];
        private int next;
        private HomeBinding latest;

        synchronized void put(Object viewState, Object viewModel, Object screen) {
            HomeBinding binding = new HomeBinding(viewModel, screen);
            latest = binding;
            for (int i = 0; i < SIZE; i++) {
                if (states[i] != null && states[i].get() == viewState) {
                    bindings[i] = binding;
                    return;
                }
            }
            int slot = next;
            next = (next + 1) % SIZE;
            states[slot] = new WeakReference<>(viewState);
            bindings[slot] = binding;
        }

        synchronized HomeBinding get(Object viewState) {
            for (int i = 0; i < SIZE; i++) {
                if (states[i] != null && states[i].get() == viewState) {
                    return bindings[i];
                }
            }
            return latest;
        }

        synchronized HomeBinding getLatest() {
            return latest;
        }
    }

    // ---- Room header magnifier button ---------------------------------------------------------

    private static final class SearchButton extends ImageButton {
        private Snapshot snapshot;
        private ChatSearchMode mode;
        private final List<String> recents = new ArrayList<>();

        SearchButton(Context context) {
            super(context);
            setLayoutParams(new ViewGroup.LayoutParams(dp(context, 48), dp(context, 48)));
            setScaleType(ImageView.ScaleType.CENTER);
            setImageResource(icon(context, "icon_search_24"));
            setImageTintList(ColorStateList.valueOf(color(context, "rdt_nav_icon_color")));
            setBackgroundResource(attribute(context, android.R.attr.selectableItemBackgroundBorderless));
            setContentDescription(context.getText(string(context, "title")));
            setTooltipText(getContentDescription());
            setOnClickListener(view -> open());
        }

        void bind(Snapshot next) {
            if (next == null || snapshot == null || snapshot.session != next.session
                    || !snapshot.roomId.equals(next.roomId)) {
                recents.clear();
            }
            snapshot = next;
            // A GONE AndroidView can stay measured at 0x0 after membership arrives.
            // Keep the touch target measured without exposing it until the room is eligible.
            setVisibility(next == null ? INVISIBLE : VISIBLE);
            setEnabled(next != null);
            if (next != null && !next.roomName.isEmpty()) {
                CharSequence desc = getContext().getString(string(getContext(), "in_room"), next.roomName);
                setContentDescription(desc);
                setTooltipText(desc);
            }
            if (next != null && next.ready && isAttachedToWindow()) {
                notifyConversationReady(next, this);
            }
            if (mode == null) return;
            if (!mode.isForRoom(next)) {
                mode.close(false);
            } else {
                mode.setRoomMessages(next.messages);
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            conversation = new WeakReference<>(this);
            if (Diagnostics.RECORDING) {
                Diagnostics.watch(this, "room.search");
                Diagnostics.event("room button attached");
            }
            if (snapshot != null && snapshot.ready) {
                notifyConversationReady(snapshot, this);
            }
        }

        @Override
        public boolean dispatchTouchEvent(android.view.MotionEvent event) {
            if (Diagnostics.RECORDING && event.getActionMasked() != android.view.MotionEvent.ACTION_MOVE) {
                Diagnostics.event("button " + android.view.MotionEvent.actionToString(event.getActionMasked()));
            }
            return super.dispatchTouchEvent(event);
        }

        @Override
        public boolean performLongClick() {
            boolean handled = super.performLongClick();
            if (Diagnostics.RECORDING) Diagnostics.event("button hold handled=" + handled);
            return handled;
        }

        private void open() {
            if (Diagnostics.RECORDING) Diagnostics.event("button click bound=" + (snapshot != null)
                    + " attached=" + isAttachedToWindow() + " reopen=" + (mode != null));
            if (snapshot == null || !isAttachedToWindow()) return;
            if (mode != null) {
                mode.reopen();
                return;
            }
            // Clear any stale home return state when user manually opens an unrelated room search.
            HOME_STATE.clearReturn();
            try {
                mode = ChatSearchMode.openRoom(this, snapshot, recents, null, () -> mode = null);
                if (Diagnostics.RECORDING) Diagnostics.event("room search opened=" + (mode != null));
            } catch (RuntimeException exception) {
                if (mode != null) mode.close(false);
                mode = null;
                logFailure("Could not open room chat search", exception);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            ChatReadActions.detach(this);
            if (Diagnostics.RECORDING) Diagnostics.event("room button detached");
            if (mode != null) mode.close(false);
            recents.clear();
            super.onDetachedFromWindow();
            notifyConversationDetached();
        }
    }

    static HomeBinding latestHomeBinding() {
        return HOME_BINDINGS.getLatest();
    }
}
