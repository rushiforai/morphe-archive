package app.tweakbox.extension.reddit;

import android.os.Handler;
import android.view.View;

import java.util.function.BooleanSupplier;

/** Keeps global results visible until the requested conversation settles or the timeout expires. */
final class ChatSearchDestination {
    private static final long OPEN_LIMIT_MS = 1500;

    private final View root;
    private final String navigatingRoomId;
    private final String navigatingEventId;
    private final ChatJump jump;
    private final BooleanSupplier active;
    private final Runnable ready;
    private final Runnable reveal;
    private boolean destinationFilled;
    private boolean revealing;
    private DestinationWatch destinationWatch;

    ChatSearchDestination(View root, String targetRoomId, String targetEventId, ChatCache cache,
                          BooleanSupplier active, Runnable ready, Runnable reveal) {
        this.root = root;
        this.active = active;
        this.ready = ready;
        this.reveal = reveal;
        navigatingRoomId = targetRoomId;
        navigatingEventId = targetEventId;
        jump = targetEventId == null ? null : ChatSearch.follow(targetRoomId, targetEventId,
                ChatJump.later(cache, targetRoomId, targetEventId));
    }

    void open(Handler ui, Object homeScreen) {
        root.postOnAnimation(() -> {
            if (active.getAsBoolean()) ChatPeople.openFromHome(homeScreen, navigatingRoomId, navigatingEventId);
        });
        ui.postDelayed(this::revealDestination, OPEN_LIMIT_MS);
    }

    /**
     * Called whenever Reddit's chat below the results has something new to show. The results stay until the messages
     * are there and have stopped moving. Showing the chat earlier means an empty page that then jumps.
     */
    void onDestinationReady(ChatSearch.Snapshot chat, View chatHeader, ChatSearch.HomeSessionState homeState) {
        if (!active.getAsBoolean() || revealing || chat == null) return;
        if (navigatingRoomId != null && !navigatingRoomId.equals(chat.roomId)) return;
        destinationFilled |= !chat.messages.isEmpty();
        // Its movement would look like the chat still changing.
        if (destinationLoaded()) ready.run();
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
            if (!active.getAsBoolean() || revealing) return;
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

    void stop() {
        if (destinationWatch != null) destinationWatch.stop();
        destinationWatch = null;
    }

    private void revealDestination() {
        if (!active.getAsBoolean() || revealing) return;
        revealing = true;
        stop();
        ready.run();
        reveal.run();
    }
}
