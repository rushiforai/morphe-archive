package nl.johninnl.soundcloud;

import android.media.MediaDescription;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Exports the actual player queue to the same platform session used by Android Auto. */
public final class QueueExport {
    private static final String TAG = "MorpheSoundCloudQueue";
    private static final int UPCOMING = 24;
    private static final long BATCH_WAIT_MS = 85L;
    private static final long BATCH_COALESCE_MS = 120L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Object LOCK = new Object();
    private static final Map<Object, QueueExport> SERVICES = new IdentityHashMap<>();
    private static final Map<MediaSession, QueueExport> SESSIONS = new IdentityHashMap<>();
    private static final Map<Object, QueueExport> COMPAT_SESSIONS = new WeakHashMap<>();
    private static final Map<Object, QueueExport> IMPL_SESSIONS = new WeakHashMap<>();
    private static long nextId = 1;

    private static volatile boolean rxReflectionReady;
    private static Class<?> cConsumer;
    private static Method mObservableSubscribe;
    private static Method mDisposableDispose;
    private static Method mQueueGetEntries;
    private static Method mQueueGetCurrentPos;
    private static Method mEntryGetItem;
    private static Field fMetadataBundle;
    private static Class<?> fMetadataBundleOwner;

    private final MediaSession session;
    private final MediaController controller;
    private final Object compatRef;
    private final Object implRef;
    private final Object provider;
    private final Object metadata;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final ExecutorService stateWorker = Executors.newSingleThreadExecutor();
    private final Object subLock = new Object();
    private final List<Object> subscriptions = new ArrayList<>();
    private final List<Object> metadataSubscriptions = new ArrayList<>();

    private List<Occurrence> occurrences = new ArrayList<>();
    private final List<Occurrence> window = new ArrayList<>();
    private final Map<Long, MediaDescription> descriptions = new HashMap<>();
    private final Set<Long> resolvingIds = new HashSet<>();
    private final List<Long> lastPublishedIds = new ArrayList<>();
    private int current = -1;
    private volatile long generation;
    private volatile boolean closed;
    private volatile boolean hasQueueContent;
    private volatile boolean lastStateHadQueue;
    private volatile long lastRequestedActiveId = -1L;
    private boolean publishScheduled;

    private final Runnable publishRunnable = () -> {
        publishScheduled = false;
        publishNow();
    };

    private final Runnable stateSyncTask = this::syncStateOnWorker;

    private static final class Occurrence {
        final Object entry;
        final Object item;
        final long id;
        Occurrence(Object entry, Object item, long id) {
            this.entry = entry;
            this.item = item;
            this.id = id;
        }
    }

    private QueueExport(Object service, MediaSession session, Object compat, Object impl) {
        this.session = session;
        this.controller = session.getController();
        this.compatRef = compat;
        this.implRef = impl;
        this.provider = provider(service);
        this.metadata = metadata(provider);
    }

    /** Runs after MediaService has created its session and injected PlayQueueUpdates. */
    public static void attach(Object service, Object compat) {
        try {
            MediaSession session = frameworkSession(compat, 0);
            if (session == null) throw new IllegalStateException("Platform media session missing");
            Object impl = sessionImpl(compat);
            detach(service);
            QueueExport export = new QueueExport(service, session, compat, impl);
            synchronized (LOCK) {
                SERVICES.put(service, export);
                SESSIONS.put(session, export);
                if (compat != null) COMPAT_SESSIONS.put(compat, export);
                if (impl != null) IMPL_SESSIONS.put(impl, export);
            }
            Object updates = updates(service);
            Object observable = updates.getClass().getMethod("getPlayQueueObservable").invoke(updates);
            Object sub = subscribe(observable,
                    queue -> {
                        if (Looper.myLooper() == Looper.getMainLooper()) {
                            export.queueChanged(queue);
                        } else {
                            MAIN.post(() -> export.queueChanged(queue));
                        }
                    },
                    failure -> MAIN.post(() -> export.failed("Queue subscription failed", failure)));
            synchronized (export.subLock) {
                export.subscriptions.add(sub);
            }
        } catch (Exception failure) {
            Log.w(TAG, "Queue export unavailable", failure);
            detach(service);
        }
    }

    public static void detach(Object service) {
        QueueExport export;
        synchronized (LOCK) {
            export = SERVICES.remove(service);
            if (export != null) {
                SESSIONS.remove(export.session);
                if (export.compatRef != null) COMPAT_SESSIONS.remove(export.compatRef);
                if (export.implRef != null) IMPL_SESSIONS.remove(export.implRef);
            }
        }
        if (export == null) return;
        export.closed = true;
        export.generation++;
        MAIN.removeCallbacks(export.publishRunnable);
        synchronized (export.subLock) {
            disposeLocked(export.subscriptions);
            disposeLocked(export.metadataSubscriptions);
        }
        export.worker.shutdownNow();
        export.stateWorker.shutdownNow();
        export.occurrences.clear();
        export.window.clear();
        export.descriptions.clear();
        export.resolvingIds.clear();
        export.lastPublishedIds.clear();
        try {
            export.session.setQueue(null);
        } catch (Throwable ignored) {
        }
    }

    /** Called after the app publishes playback state so its actions/timing/error fields survive. */
    public static void stateChanged(Object compat) {
        if (compat == null) return;
        try {
            QueueExport export;
            synchronized (LOCK) {
                export = COMPAT_SESSIONS.get(compat);
            }
            if (export == null) {
                MediaSession session = frameworkSession(compat, 0);
                if (session != null) {
                    synchronized (LOCK) {
                        export = SESSIONS.get(session);
                        if (export != null) COMPAT_SESSIONS.put(compat, export);
                    }
                }
            }
            if (export == null || export.closed) return;
            // Fast path: when no queue items are active and none were previously written,
            // avoid all Binder IPC calls on MediaSession state updates.
            if (!export.hasQueueContent && !export.lastStateHadQueue) {
                return;
            }
            export.stateWorker.execute(export.stateSyncTask);
        } catch (Exception failure) {
            Log.w(TAG, "Queue state update unavailable", failure);
        }
    }

    public static void select(Object callback, long queueId) {
        try {
            Object impl = callbackSession(callback);
            QueueExport export;
            synchronized (LOCK) {
                export = impl != null ? IMPL_SESSIONS.get(impl) : null;
            }
            if (export == null && impl != null) {
                MediaSession session = frameworkSession(impl, 0);
                if (session != null) {
                    synchronized (LOCK) {
                        export = SESSIONS.get(session);
                        if (export != null) IMPL_SESSIONS.put(impl, export);
                    }
                }
            }
            if (export == null || export.closed) return;
            for (int i = 0; i < export.occurrences.size(); i++) {
                Occurrence occurrence = export.occurrences.get(i);
                if (occurrence.id == queueId
                        && export.descriptions.containsKey(queueId)
                        && eligible(export.provider, occurrence.item)) {
                    if (i == export.current) return;
                    selectPosition(export.provider, i);
                    return;
                }
            }
        } catch (Exception failure) {
            Log.w(TAG, "Queue selection unavailable", failure);
        }
    }

    private void queueChanged(Object queue) {
        if (closed || queue == null) return;
        try {
            Method mEntries = mQueueGetEntries;
            Method mPos = mQueueGetCurrentPos;
            if (mEntries == null || mPos == null) {
                Class<?> qc = queue.getClass();
                mEntries = qc.getMethod("getEntries");
                mPos = qc.getMethod("getCurrentPosition");
                mQueueGetEntries = mEntries;
                mQueueGetCurrentPos = mPos;
            }
            Object entries = mEntries.invoke(queue);
            Object position = mPos.invoke(queue);
            if (!(entries instanceof List) || !(position instanceof Number)) {
                throw new IllegalStateException("Player queue model changed");
            }

            List<?> entryList = (List<?>) entries;
            IdentityHashMap<Object, Occurrence> byEntry = new IdentityHashMap<>(occurrences.size());
            IdentityHashMap<Object, List<Occurrence>> byItem = new IdentityHashMap<>(occurrences.size());
            for (Occurrence old : occurrences) {
                byEntry.put(old.entry, old);
                List<Occurrence> list = byItem.get(old.item);
                if (list == null) {
                    list = new ArrayList<>(1);
                    byItem.put(old.item, list);
                }
                list.add(old);
            }

            List<Occurrence> updated = new ArrayList<>(entryList.size());
            Set<Long> retainedIds = new HashSet<>(entryList.size() * 2);
            Method mGetItem = mEntryGetItem;

            for (Object entry : entryList) {
                if (mGetItem == null) {
                    mGetItem = entry.getClass().getMethod("getPlayQueueItem");
                    mEntryGetItem = mGetItem;
                }
                Object item = mGetItem.invoke(entry);
                Occurrence match = byEntry.remove(entry);
                if (match != null) {
                    List<Occurrence> list = byItem.get(match.item);
                    if (list != null) list.remove(match);
                } else {
                    List<Occurrence> list = byItem.get(item);
                    if (list != null && !list.isEmpty()) {
                        match = list.remove(0);
                        byEntry.remove(match.entry);
                    }
                }
                long id = match == null ? nextId++ : match.id;
                retainedIds.add(id);
                updated.add(new Occurrence(entry, item, id));
            }

            occurrences = updated;
            current = ((Number) position).intValue();
            window.clear();
            if (current >= 0 && current < occurrences.size()) {
                for (int i = current; i < occurrences.size() && window.size() <= UPCOMING; i++) {
                    Occurrence occurrence = occurrences.get(i);
                    if (i == current || eligible(provider, occurrence.item)) {
                        window.add(occurrence);
                    }
                }
            }

            long request = ++generation;
            synchronized (subLock) {
                disposeLocked(metadataSubscriptions);
            }
            descriptions.keySet().retainAll(retainedIds);

            MAIN.removeCallbacks(publishRunnable);
            publishScheduled = false;
            resolvingIds.clear();

            if (current < 0 || current >= occurrences.size()) {
                publishNow();
                return;
            }

            List<Occurrence> toResolve = new ArrayList<>();
            for (Occurrence occurrence : window) {
                if (!occurrence.item.getClass().getName().endsWith("PlayQueueItem$Playable$Track")
                        || descriptions.containsKey(occurrence.id)) {
                    continue;
                }
                resolvingIds.add(occurrence.id);
                toResolve.add(occurrence);
            }

            if (toResolve.isEmpty()) {
                publishNow();
                return;
            }

            // Coalesce metadata resolutions into a single setQueue IPC instead of 25+ rapid Main-Thread IPCs.
            publishScheduled = true;
            MAIN.postDelayed(publishRunnable, BATCH_WAIT_MS);
            for (Occurrence occurrence : toResolve) {
                worker.execute(() -> resolve(occurrence, request));
            }
        } catch (Exception failure) {
            failed("Queue update failed", failure);
        }
    }

    private void resolve(Occurrence occurrence, long request) {
        if (closed || generation != request) return;
        try {
            Object observable = resolveMetadata(metadata, occurrence.item);
            Object disposable = subscribe(observable,
                    value -> {
                        if (closed || generation != request) return;
                        MediaDescription description = description(value);
                        MAIN.post(() -> onItemResolved(request, occurrence.id, description));
                    },
                    failure -> {
                        if (!closed && generation == request) {
                            Log.w(TAG, "Queued metadata unavailable");
                            MAIN.post(() -> onItemResolved(request, occurrence.id, null));
                        }
                    });
            synchronized (subLock) {
                if (closed || generation != request) {
                    disposeOne(disposable);
                } else {
                    metadataSubscriptions.add(disposable);
                }
            }
        } catch (Exception failure) {
            if (!closed && generation == request) {
                Log.w(TAG, "Queued metadata resolution failed", failure);
                MAIN.post(() -> onItemResolved(request, occurrence.id, null));
            }
        }
    }

    private void onItemResolved(long request, long id, MediaDescription description) {
        if (closed || generation != request) return;
        if (description != null) {
            descriptions.put(id, description);
        }
        resolvingIds.remove(id);
        if (resolvingIds.isEmpty()) {
            MAIN.removeCallbacks(publishRunnable);
            publishScheduled = false;
            publishNow();
        } else if (!publishScheduled) {
            publishScheduled = true;
            MAIN.postDelayed(publishRunnable, BATCH_COALESCE_MS);
        }
    }

    private void publishNow() {
        if (closed) return;
        List<MediaSession.QueueItem> published = new ArrayList<>(window.size());
        List<Long> newIds = new ArrayList<>(window.size());
        if (current >= 0 && current < occurrences.size()) {
            for (Occurrence occurrence : window) {
                MediaDescription description = descriptions.get(occurrence.id);
                if (description != null) {
                    published.add(new MediaSession.QueueItem(description, occurrence.id));
                    newIds.add(occurrence.id);
                }
            }
        }

        boolean queueChanged = !newIds.equals(lastPublishedIds);
        if (queueChanged) {
            lastPublishedIds.clear();
            lastPublishedIds.addAll(newIds);
            session.setQueue(published);
        }

        long active = current >= 0 && current < occurrences.size() ? occurrences.get(current).id : -1L;
        boolean hasItems = !published.isEmpty();
        boolean needStateSync = (active != lastRequestedActiveId) || (hasItems != hasQueueContent);
        lastRequestedActiveId = active;
        hasQueueContent = hasItems;

        if (needStateSync || (queueChanged && hasItems)) {
            stateWorker.execute(stateSyncTask);
        }
    }

    private void syncStateOnWorker() {
        if (closed) return;
        try {
            PlaybackState state = controller.getPlaybackState();
            if (state == null) return;
            long active = hasQueueContent ? lastRequestedActiveId : -1L;
            long oldActions = state.getActions();
            long newActions = hasQueueContent
                    ? (oldActions | PlaybackState.ACTION_SKIP_TO_QUEUE_ITEM)
                    : (oldActions & ~PlaybackState.ACTION_SKIP_TO_QUEUE_ITEM);

            lastStateHadQueue = hasQueueContent;
            if (state.getActiveQueueItemId() == active && oldActions == newActions) {
                return;
            }
            session.setPlaybackState(
                    new PlaybackState.Builder(state)
                            .setActiveQueueItemId(active)
                            .setActions(newActions)
                            .build()
            );
        } catch (Throwable ignored) {
        }
    }

    private void failed(String message, Object failure) {
        if (closed) return;
        Log.w(TAG, message, failure instanceof Throwable ? (Throwable) failure : null);
        generation++;
        MAIN.removeCallbacks(publishRunnable);
        publishScheduled = false;
        resolvingIds.clear();
        synchronized (subLock) {
            disposeLocked(metadataSubscriptions);
        }
        occurrences.clear();
        window.clear();
        descriptions.clear();
        current = -1;
        publishNow();
    }

    private interface Receive { void accept(Object value); }

    private static void ensureRxReflection() throws Exception {
        if (rxReflectionReady) return;
        synchronized (LOCK) {
            if (rxReflectionReady) return;
            cConsumer = Class.forName("io.reactivex.rxjava3.functions.Consumer");
            Class<?> cObservable = Class.forName("io.reactivex.rxjava3.core.Observable");
            mObservableSubscribe = cObservable.getMethod("subscribe", cConsumer, cConsumer);
            Class<?> cDisposable = Class.forName("io.reactivex.rxjava3.disposables.Disposable");
            mDisposableDispose = cDisposable.getMethod("dispose");
            rxReflectionReady = true;
        }
    }

    private static Object subscribe(Object observable, Receive value, Receive error) throws Exception {
        ensureRxReflection();
        Object onValue = consumer(cConsumer, value);
        Object onError = consumer(cConsumer, error);
        return mObservableSubscribe.invoke(observable, onValue, onError);
    }

    private static Object consumer(Class<?> type, Receive receive) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            String name = method.getName();
            if ("accept".equals(name)) { receive.accept(args[0]); return null; }
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return proxy == args[0];
            return "SoundCloud queue consumer";
        });
    }

    private static void disposeLocked(List<Object> subscriptions) {
        for (int i = 0; i < subscriptions.size(); i++) {
            disposeOne(subscriptions.get(i));
        }
        subscriptions.clear();
    }

    private static void disposeOne(Object disposable) {
        if (disposable == null) return;
        try {
            ensureRxReflection();
            mDisposableDispose.invoke(disposable);
        } catch (Exception failure) {
            Log.w(TAG, "Queue subscription disposal failed", failure);
        }
    }

    private static MediaDescription description(Object compat) {
        Bundle bundle = extractBundle(compat);
        if (bundle == null) return null;
        String title = bundle.getString("android.media.metadata.TITLE");
        if (title == null || title.isEmpty()) return null;
        String artwork = bundle.getString("android.media.metadata.ALBUM_ART_URI");
        return new MediaDescription.Builder()
                .setMediaId(bundle.getString("android.media.metadata.MEDIA_ID"))
                .setTitle(title)
                .setSubtitle(bundle.getString("android.media.metadata.ARTIST"))
                .setIconUri(artwork == null ? null : Uri.parse(artwork))
                .build();
    }

    private static Bundle extractBundle(Object compat) {
        if (compat == null) return null;
        Field f = fMetadataBundle;
        Class<?> cls = compat.getClass();
        if (f == null || fMetadataBundleOwner != cls) {
            for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType() != Bundle.class) continue;
                    field.setAccessible(true);
                    f = field;
                    fMetadataBundle = field;
                    fMetadataBundleOwner = cls;
                    break;
                }
                if (f != null && fMetadataBundleOwner == cls) break;
            }
        }
        if (f == null) return null;
        try {
            return (Bundle) f.get(compat);
        } catch (Exception failure) {
            return null;
        }
    }

    private static Object sessionImpl(Object compat) {
        if (compat == null) return null;
        for (Class<?> c = compat.getClass(); c != null; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (!field.getType().getName().contains("MediaSessionImpl")) continue;
                try {
                    field.setAccessible(true);
                    Object impl = field.get(compat);
                    if (impl != null) return impl;
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private static MediaSession frameworkSession(Object owner, int depth) throws IllegalAccessException {
        if (owner == null || depth > 2) return null;
        if (owner instanceof MediaSession) return (MediaSession) owner;
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (field.getType() != MediaSession.class && !field.getType().getName().contains("MediaSessionImpl")) continue;
                field.setAccessible(true);
                MediaSession result = frameworkSession(field.get(owner), depth + 1);
                if (result != null) return result;
            }
        }
        return null;
    }

    // Bound to the exact producer types/methods by the patch.
    static Object provider(Object service) { return null; }
    static Object updates(Object service) { return null; }
    static Object metadata(Object provider) { return null; }
    static Object resolveMetadata(Object source, Object item) { return null; }
    static Object callbackSession(Object callback) { return null; }
    static void selectPosition(Object provider, int index) {}
    static boolean eligible(Object provider, Object item) { return false; }
}