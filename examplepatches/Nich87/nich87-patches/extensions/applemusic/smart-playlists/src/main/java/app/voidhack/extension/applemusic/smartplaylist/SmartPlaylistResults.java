package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.shared.LibraryFailure;
import app.voidhack.extension.applemusic.shared.LibraryQueuePlayer;
import app.voidhack.extension.applemusic.shared.DownloadStatePolicy;


import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.shared.DownloadStatePolicy.State;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;

/** Bridges only local rules to PlaylistFragment. Apple owns the screen and the entire player. */
public final class SmartPlaylistResults {
    static final String ARGUMENT = "app.voidhack.smartPlaylistId";
    private static final String TAG = "SmartPlaylists";
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Object, SmartPlaylistResults> sessions = new WeakHashMap<>();
    private static final Map<Object, SmartPlaylistResults> fragments = new WeakHashMap<>();
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();

    private final WeakReference<Activity> owner;
    private final WeakReference<Object> model;
    // A page and its playback queue must use the same random selection.
    private final long seed = System.nanoTime();
    private SmartPlaylist rule;
    private final WeakReference<Object> fragment;
    private WeakReference<Object> controller = new WeakReference<>(null);
    private AtomicBoolean loadToken = new AtomicBoolean();
    private AtomicBoolean playToken = new AtomicBoolean();
    private long loadGeneration;
    private Dialog recovery;
    private SmartPlaylistMedia media;
    private Object sortItem;
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private DownloadStatePolicy.Batch batch;
    private final Runnable nextBatch = this::enqueue;
    private final Runnable rebuild = this::rebuildHeader;

    private SmartPlaylistResults(Activity activity, Object fragment, Object model, SmartPlaylist rule) {
        this.fragment = new WeakReference<>(fragment);
        owner = new WeakReference<>(activity);
        this.model = new WeakReference<>(model);
        this.rule = rule;
    }

    // Called when Apple's fragment reconnects to its view model, including after rotation.
    public static void bind(Object fragment, Object model, Bundle arguments) {
        clear(model);
        if (arguments == null) return;
        try {
            String id = arguments.getString(ARGUMENT);
            if (id == null) id = prefixedArgument(arguments, "cloudUId");
            if (id == null) id = prefixedArgument(arguments, "adamId");
            if (id == null) return;
            Activity activity = (Activity) call(fragment, "requireActivity");
            SmartPlaylistPins.capture(activity);
            for (SmartPlaylist rule : SmartPlaylistStore.saved(activity)) {
                if (!rule.id.equals(id)) continue;
                SmartPlaylistResults session = new SmartPlaylistResults(activity, fragment, model, rule);
                sessions.put(model, session);
                fragments.put(fragment, session);
                return;
            }
            fail(activity, "missing");
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot restore local playlist", error);
        }
    }

    private static String prefixedArgument(Bundle arguments, String key) {
        Object value = arguments.get(key);
        return value instanceof String ? SmartPlaylistPinPolicy.ruleIdFromPrefixed((String) value) : null;
    }

    public static void clear(Object model) {
        SmartPlaylistResults session = sessions.remove(model);
        if (session == null) return;
        fragments.remove(session.fragment.get(), session);
        session.cancelled.set(true);
        main.removeCallbacks(session.nextBatch);
        main.removeCallbacks(session.rebuild);
        session.batch = null;
        session.loadToken.set(true);
        session.playToken.set(true);
        if (session.recovery != null) session.recovery.dismiss();
    }

    private boolean active(Activity activity) {
        Object page = fragment.get();
        if (sessions.get(model.get()) != this || page == null || activity.isFinishing()
                || activity.isDestroyed() || activity.isChangingConfigurations()) return false;
        try {
            return call(page, "getActivity") == activity && call(page, "getView") != null;
        } catch (ReflectiveOperationException | RuntimeException error) {
            return false;
        }
    }

    public static List<?> toolbar(Object fragment, List<?> original, Class<?> optionType) {
        SmartPlaylistResults session = fragments.get(fragment);
        if (session == null) return original;
        Activity activity = session.owner.get();
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) return original;
        try {
            if (session.sortItem == null) {
                String label;
                try {
                    label = LibraryStrings.text(activity, "smart_sort_title");
                } catch (IllegalStateException | Resources.NotFoundException missingLabel) {
                    label = "Sort";
                }
                session.sortItem = MusicReflection.create(optionType.getName(), label,
                        LibraryStrings.id(activity, "drawable", "ic_actionsheet_sort"),
                        null, null, MusicReflection.action(session::sort));
            }
            List<Object> items = new ArrayList<>();
            if (original != null) items.addAll(original);
            items.add(session.sortItem);
            return items;
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot add playlist sort action", error);
            return original;
        }
    }

    private void sort() {
        Activity activity = owner.get();
        if (activity != null && active(activity)) {
            SmartPlaylistMenu.showSort(activity, rule, updated -> reload(activity));
        }
    }

    public static boolean hideActionButton(Object model) {
        SmartPlaylistResults session = sessions.get(model);
        if (session == null) return false;
        try {
            return session.media == null || session.media.downloads.state(false) == State.HIDDEN
                    || !DownloadStatePolicy.ready();
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot check library readiness", error);
            return true;
        }
    }

    public static void attachController(Object controller, Object playlist) {
        if (playlist == null) return;
        for (SmartPlaylistResults session : sessions.values()) {
            if (session.media != null && session.media.playlist == playlist) {
                session.controller = new WeakReference<>(controller);
                return;
            }
        }
    }

    public static void downloadChanged(Object model, Object entity) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            main.post(() -> downloadChanged(model, entity));
            return;
        }
        SmartPlaylistResults session = sessions.get(model);
        if (session == null || session.media == null || entity == null) return;
        try {
            Object attributes = call(entity, "getLibraryAttributes");
            if (attributes == null) return;
            DownloadStatePolicy policy = session.media.downloads;
            State before = policy.state(session.batch != null);
            policy.update((Long) call(attributes, "getPersistentId"), (Boolean) call(attributes, "isDownloaded"),
                    (Integer) call(attributes, "getActionButtonState") == 2);
            if (before != policy.state(session.batch != null)) session.refreshHeader();
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot update playlist download state", error);
        }
    }

    public static boolean download(Object controller) {
        SmartPlaylistResults session = find(controller);
        if (session == null) return false;
        Activity activity = session.owner.get();
        if (activity == null || !session.active(activity)) return true;
        session.controller = new WeakReference<>(controller);
        DownloadStatePolicy policy = session.media.downloads;
        if (session.batch != null) {
            announce(activity, "smart_download_queueing");
        } else if (policy.state(false) == State.DOWNLOADED) {
            announce(activity, "smart_download_already");
        } else {
            List<Object> pending = policy.pending();
            if (pending.isEmpty()) {
                announce(activity, "smart_download_queueing");
                return true;
            }
            try {
                DownloadStatePolicy.checkPolicy(activity);
                session.batch = new DownloadStatePolicy.Batch(pending);
                session.refreshHeader();
                main.post(session.nextBatch);
                announce(activity, pending.size() == 1 ? "smart_download_one" : "smart_download_started", pending.size());
            } catch (ReflectiveOperationException | IOException | RuntimeException error) {
                session.downloadFailed(activity, error);
            }
        }
        return true;
    }

    private void enqueue() {
        Activity activity = owner.get();
        if (batch == null) return;
        try {
            if (activity != null && active(activity) && batch.step(activity, cancelled)) {
                main.post(nextBatch);
                return;
            }
        } catch (ReflectiveOperationException | IOException | RuntimeException error) {
            downloadFailed(activity, error);
        }
        batch = null;
        refreshHeader();
    }

    private void downloadFailed(Activity activity, Exception error) {
        if (error instanceof LibraryFailure) {
            announce(activity, "smart_" + ((LibraryFailure) error).resource);
        } else {
            PatchLog.w(TAG, "Cannot queue playlist downloads", error);
            announce(activity, "smart_download_failed");
        }
    }

    private void refreshHeader() {
        main.removeCallbacks(rebuild);
        main.post(rebuild);
    }

    private void rebuildHeader() {
        Activity activity = owner.get();
        Object page = controller.get();
        if (activity == null || media == null || !active(activity)) return;
        try {
            media.setDownloadState(media.downloads.state(batch != null));
            if (page == null || call(page, "getPlaylist") != media.playlist) return;
            call(page, "clearCachedHeader");
            call(page, "requestModelBuild");
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot refresh playlist header", error);
        }
    }

    public static boolean load(Object model) {
        SmartPlaylistResults session = sessions.get(model);
        if (session == null) return false;
        session.read(model, null, false, null);
        return true;
    }

    private static SmartPlaylistResults find(Object controller) {
        if (sessions.isEmpty()) return null;
        try {
            Object current = call(controller, "getPlaylist");
            if (current != null) {
                for (SmartPlaylistResults session : sessions.values()) {
                    if (session.media != null && session.media.playlist == current) return session;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot identify playlist", error);
        }
        return null;
    }

    public static boolean play(Object controller, boolean unused, View button) {
        SmartPlaylistResults session = find(controller);
        if (session == null) return false;
        String name = button.getResources().getResourceEntryName(button.getId());
        session.playFromPage(controller, null, name.startsWith("button_shuffle"));
        return true;
    }

    public static boolean select(Object controller, Object song) {
        SmartPlaylistResults session = find(controller);
        if (session == null) return false;
        session.playFromPage(controller, song, false);
        return true;
    }

    private void playFromPage(Object controller, Object song, boolean shuffle) {
        playToken.set(true);
        try {
            List<String> search = null;
            if ((Boolean) call(controller, "isInSearchMode")) {
                Object current = model.get();
                if (current == null || (Boolean) call(controller, "getHasNoSearchResults")) return;
                List<?> items = (List<?>) call(current, "getSearchResultItems");
                if (items == null || items.isEmpty()) return;
                search = new ArrayList<>(items.size());
                for (Object item : items) {
                    search.add((String) item.getClass().getMethod("getId").invoke(item));
                }
            }
            read(null, song == null ? null : MusicReflection.text(song, "getId"), shuffle, search);
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot identify playlist selection", error);
        }
    }

    public static boolean manage(Object controller) {
        SmartPlaylistResults session = find(controller);
        if (session == null) return false;
        Activity activity = session.owner.get();
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) return true;
        SmartPlaylist rule = session.rule;
        session.controller = new WeakReference<>(controller);
        SmartPlaylistMenu.show(activity, rule, shuffle -> session.playFromPage(controller, null, shuffle),
                () -> session.edit(activity, null), () -> session.reload(activity), activity::onBackPressed);
        return true;
    }

    // Store mutations already advance the list revision. Keep this session and its random seed.
    private void reload(Activity activity) {
        Object current = model.get();
        if (current == null || !active(activity)) return;
        loadToken.set(true);
        playToken.set(true);
        for (SmartPlaylist saved : SmartPlaylistStore.saved(activity)) {
            if (!saved.id.equals(rule.id)) continue;
            rule = saved;
            load(current);
            return;
        }
        fail(activity, "missing");
    }

    private void refreshSearchWhenCommitted(Object current, Object expected, long generation) {
        Object page = controller.get();
        if (page == null) return;
        class Retry implements Runnable {
            int attempts;
            @Override public void run() {
                if (generation != loadGeneration) return;
                try {
                    if (!(Boolean) call(page, "isInSearchMode")) return;
                    Object live = call(current, "getPlaylistLoadLiveData");
                    Object committed = call(live, "getValue");
                    if (committed != expected && attempts++ < 30) { main.postDelayed(this, 50); return; }
                    String term = (String) call(current, "getPlaylistSearchTerm");
                    if (term != null && !term.isEmpty()) call(current, "getPlaylistWithSearchTermData", term);
                } catch (ReflectiveOperationException | RuntimeException error) {
                    PatchLog.w(TAG, "Cannot refresh playlist search", error);
                }
            }
        }
        main.post(new Retry());
    }

    private void edit(Activity activity, Runnable onAbandon) {
        if (!active(activity)) return;
        new SmartPlaylistEditor(activity, rule, updated -> {
            if (!active(activity)) return;
            if (!SmartPlaylistStore.update(activity, rule, updated)) {
                if (onAbandon != null) onAbandon.run();
                return;
            }
            reload(activity);
        }, onAbandon);
    }

    private void missingSource(Activity activity) {
        if (!active(activity) || (recovery != null && recovery.isShowing())) return;
        recovery = SmartPlaylistSheet.showConfirm(activity, rule.name,
                LibraryStrings.text(activity, "smart_missing"), false,
                () -> edit(activity, () -> missingSource(activity)),
                () -> { if (active(activity)) activity.onBackPressed(); },
                shown -> { if (recovery == shown) recovery = null; });
    }

    static void play(Activity activity, SmartPlaylist rule, boolean shuffle) {
        new SmartPlaylistResults(activity, null, null, rule).read(null, null, shuffle, null);
    }

    // A native playlist ID normally resolves the playback queue. This playlist has no
    // cloud or library ID, so give Apple the matching library items in display order.
    private void read(Object model, String selected, boolean shuffle, List<String> search) {
        Activity activity = owner.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AtomicBoolean cancel = new AtomicBoolean();
        if (model != null) {
            loadToken.set(true);
            loadToken = cancel;
            ++loadGeneration;
        } else {
            playToken = cancel;
        }
        final long generation = loadGeneration;
        SmartPlaylist rule = this.rule;
        worker.execute(() -> {
            try {
                List<SmartPlaylistLibrary.Track> tracks = SmartPlaylistLibrary.read(rule, cancel, seed);
                if (cancel.get()) return;
                if (model != null) {
                    SmartPlaylistMedia page = createPage(activity, rule, tracks, cancel);
                    if (cancel.get()) return;
                    post(activity, cancel, () -> {
                        try {
                            if (recovery != null) recovery.dismiss();
                            media = page;
                            if (batch != null) page.setDownloadState(page.downloads.state(true));
                            page.submit(model);
                            refreshSearchWhenCommitted(model, page.response(), generation);
                            if (tracks.isEmpty()) announce(activity, "smart_empty");
                        } catch (ReflectiveOperationException | RuntimeException error) {
                            PatchLog.w(TAG, "Cannot display local playlist", error);
                            fail(activity, "failed");
                        }
                    });
                    return;
                }

                SmartPlaylistQueue queue = new SmartPlaylistQueue(tracks, search, selected);
                if (queue.start < 0) {
                    post(activity, cancel, () -> announce(activity,
                            tracks.isEmpty() ? "smart_empty" : "smart_unavailable"));
                    return;
                }
                Object provider = SmartPlaylistQueue.prepare(queue.songs, queue.start, shuffle);
                activity.runOnUiThread(() -> {
                    if (cancel.get() || activity.isFinishing() || activity.isDestroyed()) {
                        SmartPlaylistQueue.release(provider);
                    } else if (!LibraryQueuePlayer.playLibrary(activity, provider)) {
                        announce(activity, "playback_play_failed");
                    }
                });
            } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError error) {
                if (cancel.get()) return;
                PatchLog.w(TAG, "Cannot read local playlist", error);
                String code = error instanceof LibraryFailure ? ((LibraryFailure) error).resource : "";
                String key = "missing".equals(code) || "changed".equals(code) ? code : "failed";
                post(activity, cancel, () -> {
                    if (model != null && "missing".equals(key)) missingSource(activity);
                    else if (model != null) fail(activity, key);
                    else announce(activity, "smart_" + key);
                });
            }
        });
    }

    // Only display requests need the playlist artwork. Run on the results worker.
    static SmartPlaylistMedia createPage(Context context, SmartPlaylist rule, List<SmartPlaylistLibrary.Track> tracks,
                                         AtomicBoolean cancel) throws ReflectiveOperationException {
        String cover = SmartPlaylistStore.artworkUrl(context, rule);
        String accent = null, portrait = null;
        if (cover != null && rule.cover != null) {
            accent = SmartPlaylistCoverPalette.expressionAccent(rule.cover.colors);
            var image = SmartPlaylistArtwork.ensurePortrait(context, rule);
            if (image != null) portrait = Uri.fromFile(image).toString();
        } else if (cover != null) {
            accent = SmartPlaylistArtwork.accentColor(context, rule.id);
        }
        return new SmartPlaylistMedia(rule, tracks, cancel, cover, portrait, accent);
    }

    private static void post(Activity activity, AtomicBoolean cancel, Runnable task) {
        activity.runOnUiThread(() -> {
            if (!cancel.get() && !activity.isFinishing() && !activity.isDestroyed()) task.run();
        });
    }

    private static void fail(Activity activity, String key) {
        announce(activity, "smart_" + key);
        activity.getWindow().getDecorView().post(activity::onBackPressed);
    }

    private static void announce(Activity activity, String message, Object... arguments) {
        Toast.makeText(activity, LibraryStrings.text(activity, message, arguments), Toast.LENGTH_LONG).show();
    }
}
