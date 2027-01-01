package app.voidhack.extension.applemusic.predictiveback;


import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.ToIntFunction;

/** Android-independent policy for fragment, dialog and player gestures. */
final class BackPolicy {
    private BackPolicy() {}

    private static final String MUSIC = "com.apple.android.music.";
    static final String PLAYLIST = MUSIC + "collection.mediaapi.fragment.PlaylistFragment";
    private static final List<String> PAGES = Arrays.asList(
            MUSIC + "collection2.fragment.AlbumPageFragment",
            MUSIC + "collection.mediaapi.fragment.AlbumFragment",
            PLAYLIST,
            MUSIC + "profiles2.ArtistFragment",
            MUSIC + "profiles2.ArtistInfoFragment",
            MUSIC + "profiles.CuratorLabelFragment",
            MUSIC + "songcredits2.SongCreditsFragment",
            MUSIC + "concerts.ConcertDetailsFragment",
            MUSIC + "social.fragments.SocialProfileFragment",
            MUSIC + "browse.TopChartsFragment",
            MUSIC + "browse.TopChartRoomFragment",
            MUSIC + "groupings.EditorialGroupingViewFragment",
            MUSIC + "room.RoomFragment",
            MUSIC + "room.IdRoomFragment",
            MUSIC + "room.PathRoomFragment",
            MUSIC + "room.PaginatedPathRoomFragment",
            MUSIC + "room.MultiRoomFragment",
            MUSIC + "room2.PathRoomFragment",
            MUSIC + "listennow.ListenNowRoomFragment",
            MUSIC + "social.fragments.SocialProfileRoomFragment",
            MUSIC + "social.fragments.SocialProfileFollowRequestsFragment",
            MUSIC + "replayinapp.ReplayRoomFragment",
            MUSIC + "concerts.ArtistConcertRoomFragment",
            MUSIC + "concerts.ConcertHubFragment",
            MUSIC + "concerts.ConcertHubRoomFragment",
            MUSIC + "concerts.ConcertHubLocationPickerFragment",
            MUSIC + "library.fragments.LibraryDetailsFragment",
            MUSIC + "library.fragments.LibraryRecentlyAddedFragment",
            MUSIC + "library.fragments.LibraryShowsDetailBaseFragment",
            MUSIC + "library.fragments.LibraryShowsDetailFragment",
            MUSIC + "library3.LibraryDownloadsComposeContentFragment",
            MUSIC + "shows.ShowsFragment",
            MUSIC + "radio3.RadioScheduleFragment",
            MUSIC + "video.VideoDetailFragment",
            MUSIC + "lyrics.StaticLyricsFragment",
            MUSIC + "profiles.GenericProfileFragment",
            MUSIC + "collection.mediaapi.fragment.CollaboratorsFragment",
            MUSIC + "collection.mediaapi.fragment.SelectPlaylistFragment",
            MUSIC + "download.fragment.DownloadingFragment",
            MUSIC + "settings2.fragment.SettingsFragment",
            MUSIC + "settings2.fragment.AccountSettingsFragment",
            MUSIC + "settings2.fragment.AudioQualitySettingsFragment",
            MUSIC + "settings2.fragment.CellularDataSettingsFragment",
            MUSIC + "settings2.fragment.AudioQualityOptionsSettingsFragment",
            MUSIC + "settings2.fragment.CrossfadeSettingsFragment",
            MUSIC + "settings2.fragment.MotionSettingsFragment",
            MUSIC + "settings2.fragment.NotificationsSettingsFragment",
            MUSIC + "settings2.fragment.SDKLinkedAppsSettingsFragment",
            MUSIC + "settings2.fragment.ListPreferenceFragment",
            MUSIC + "settings2.fragment.DiagnosticsFragment",
            MUSIC + "settings2.fragment.InternalDebugSettingsFragment",
            MUSIC + "settings2.fragment.AccountSettingsSubscriptionFragment",
            MUSIC + "settings.fragment.DolbyAtmosSettingsFragment",
            MUSIC + "settings.fragment.KaraokeSettingsFragment",
            MUSIC + "settings.fragment.UserDebugSettingsFragment");

    // The shared base hook also sees editors and settings pages that consume Back.
    static boolean supportsPage(String type) {
        return supportsPage(type, false);
    }

    static boolean supportsPage(String type, boolean searchOpen) {
        return !searchOpen && PAGES.contains(type);
    }

    static boolean enabled(boolean initialized, int sdk) {
        return initialized && sdk >= 34;
    }

    static float progress(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    // android.window.BackEvent constants, also available to the JVM tests.
    static final int EDGE_LEFT = 0;
    static final int EDGE_RIGHT = 1;
    static final int EDGE_NONE = 2;

    static int direction(int edge, boolean rtl) {
        if (edge == EDGE_LEFT) return 1;
        if (edge == EDGE_RIGHT) return -1;
        return rtl ? -1 : 1;
    }

    static float slide(int width, int direction, float progress) {
        return direction * width * progress;
    }

    static float parallax(int width, int direction, float progress) {
        return -slide(width, direction, 1f - progress) * 0.25f;
    }

    static boolean canSlide(int frameWidth, int frameHeight, int width, int height, boolean live) {
        return width > 0 && height > 0 && (live || (frameWidth > 0 && frameHeight > 0
                && Math.abs(frameWidth * (float) height / frameHeight - width) < 5f));
    }

    static boolean matchesHost(int hostWidth, int hostHeight, int width, int height) {
        return width > 0 && height > 0 && hostWidth == width && hostHeight == height;
    }

    static boolean coversHost(int visibleWidth, int visibleHeight, int hostWidth, int hostHeight) {
        return visibleWidth > 0 && visibleHeight > 0 && hostWidth > 0 && hostHeight > 0
                && (long) visibleWidth * visibleHeight * 10L >= 7L * hostWidth * hostHeight;
    }

    /** Sample once per pre-draw. A fragment transaction may finish on the next frame. */
    static final class PageHandoff {
        enum Action { WAIT, RESTORE, FADE }
        private boolean wasOnTop;
        private Object readyPage;

        Action step(boolean outgoingOnTop, Object laidOutPage, boolean timedOut) {
            if (outgoingOnTop) {
                if (wasOnTop || timedOut) return Action.RESTORE;
                wasOnTop = true;
                readyPage = null;
            } else {
                if (timedOut || (laidOutPage != null && laidOutPage == readyPage)) return Action.FADE;
                wasOnTop = false;
                readyPage = laidOutPage;
            }
            return Action.WAIT;
        }
    }

    /** One capture at a time per window. Eviction only releases our reference. */
    static final class Previews<T> {
        private static final int MAX_BYTES = 8 * 1024 * 1024;
        private static final int MAX_ENTRIES = 3;
        private final LinkedHashMap<Object, T> frames = new LinkedHashMap<>();
        private final ToIntFunction<T> sizeOf;
        private int bytes;
        private boolean pending;

        Previews(ToIntFunction<T> sizeOf) {
            this.sizeOf = sizeOf;
        }

        T get(Object key) {
            return frames.get(key);
        }

        boolean beginCapture() {
            if (pending) return false;
            pending = true;
            return true;
        }

        void finishCapture(Object key, T frame) {
            pending = false;
            if (frame == null) return;
            int size = sizeOf.applyAsInt(frame);
            if (size <= 0 || size > MAX_BYTES) return;
            T old = frames.remove(key);
            if (old != null) bytes -= sizeOf.applyAsInt(old);
            while (frames.size() >= MAX_ENTRIES || bytes + size > MAX_BYTES) {
                Object oldest = frames.keySet().iterator().next();
                bytes -= sizeOf.applyAsInt(frames.remove(oldest));
            }
            frames.put(key, frame);
            bytes += size;
        }

        void allocationFailed() {
            pending = false;
            frames.clear();
            bytes = 0;
        }
    }

    /** A cancelled target must consume its pending invocation without popping a new page. */
    static final class Gesture {
        private enum State { IDLE, TRACKING, INVALID, CLOSING, DISPATCHED, HANDOFF }
        private State state = State.IDLE;
        private int generation;

        boolean closing() {
            return state == State.CLOSING || state == State.DISPATCHED || state == State.HANDOFF;
        }

        boolean idle() {
            return state == State.IDLE;
        }

        boolean start(int current) {
            if (closing()) return false;
            generation = current;
            state = State.TRACKING;
            return true;
        }

        boolean tracking() {
            return state == State.TRACKING;
        }

        void invalidate() {
            state = state == State.TRACKING ? State.INVALID : State.IDLE;
        }

        boolean beginButton(int current, boolean backdropReady) {
            return idle() && backdropReady && beginClose(current);
        }

        boolean beginClose(int current) {
            if (state == State.IDLE) generation = current; // Invocation without progress.
            else if (!tracking() || generation != current) return false;
            state = State.CLOSING;
            return true;
        }

        boolean claimDispatch(int current, boolean validTarget) {
            if (state != State.CLOSING || generation != current || !validTarget) return false;
            state = State.DISPATCHED;
            return true;
        }

        void beginHandoff() {
            state = State.HANDOFF;
        }

        void endHandoff() {
            if (state == State.HANDOFF) state = State.IDLE;
        }

        void reset() {
            state = State.IDLE;
        }
    }

    static int scrim(float progress) {
        return Math.round(51f * (1f - progress));
    }

    static boolean previewPlayer(int state, int width, int height) {
        // Wide layouts may show lyrics and playback controls side by side.
        return state == 3 && width > 0 && width <= height;
    }

    static float playerOffset(int height, float progress) {
        return height * 0.12f * progress * (2f - progress);
    }

    static final class PlayerHandoff {
        private final float offset;
        private final int startTop;
        private float remaining;
        private int lastTop;
        private int stalledFrames;

        PlayerHandoff(float offset, int startTop) {
            this.offset = remaining = offset;
            this.startTop = lastTop = startTop;
        }

        float step(int state, int top, long elapsedMs) {
            // Only settling or half-expanded sheets can still be catching up.
            if ((state != 2 && state != 6) || top < lastTop || elapsedMs >= 250) return remaining = 0f;
            stalledFrames = top == lastTop ? stalledFrames + 1 : 0;
            lastTop = top;
            remaining = Math.min(remaining, Math.max(0f, offset - (top - startTop)));
            if (remaining <= 0.5f || stalledFrames >= 3) remaining = 0f;
            return remaining;
        }
    }
}
