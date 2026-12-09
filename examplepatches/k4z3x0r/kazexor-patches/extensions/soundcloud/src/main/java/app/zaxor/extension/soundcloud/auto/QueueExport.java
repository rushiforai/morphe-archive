// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/auto/QueueExport.java
// Java / Android API 26+ / Exports SoundCloud's real play queue to platform MediaSession for Android Auto Up Next
// Derived from johninnld/nl-morphe-patches (GPL-3.0).

package app.zaxor.extension.soundcloud.auto;

import android.media.MediaDescription;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.SoundCloudWaveVController;

@SuppressWarnings("unused")
public final class QueueExport {
    private static final int UPCOMING = 24;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, QueueExport> SERVICES = new IdentityHashMap<>();
    private static final Map<MediaSession, QueueExport> SESSIONS = new IdentityHashMap<>();
    private static long nextId = 1;

    private final MediaSession session;
    private final Object provider;
    private final Object metadata;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<Object> subscriptions = new ArrayList<>();
    private final List<Object> metadataSubscriptions = new ArrayList<>();
    private List<Occurrence> occurrences = new ArrayList<>();
    private final List<Occurrence> window = new ArrayList<>();
    private final Map<Long, MediaDescription> descriptions = new HashMap<>();
    private int current = -1;
    private volatile long generation;
    private volatile boolean closed;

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

    private QueueExport(Object service, MediaSession session) {
        this.session = session;
        this.provider = provider(service);
        this.metadata = metadata(provider);
    }

    public static void attach(Object service, Object compat) {
        if (!SoundCloudSettings.isActive("android_auto_home_queue")) return;
        try {
            MediaSession session = frameworkSession(compat, 0);
            if (session == null) return;
            detach(service);
            QueueExport export = new QueueExport(service, session);
            SERVICES.put(service, export);
            SESSIONS.put(session, export);
            Object updates = updates(service);
            Object observable = updates.getClass().getMethod("getPlayQueueObservable").invoke(updates);
            export.subscriptions.add(subscribe(observable,
                    queue -> {
                        if (Looper.myLooper() == Looper.getMainLooper()) export.queueChanged(queue);
                        else MAIN.post(() -> export.queueChanged(queue));
                    },
                    failure -> MAIN.post(() -> export.failed("Queue subscription failed", failure))));
        } catch (Throwable failure) {
            SoundCloudLogger.warn("QueueExport.attach unavailable", failure);
            detach(service);
        }
    }

    public static void detach(Object service) {
        QueueExport export = SERVICES.remove(service);
        if (export == null) return;
        export.closed = true;
        export.generation++;
        SESSIONS.remove(export.session);
        dispose(export.subscriptions);
        dispose(export.metadataSubscriptions);
        export.worker.shutdownNow();
        export.occurrences.clear();
        export.window.clear();
        export.descriptions.clear();
        export.session.setQueue(null);
    }

    public static void stateChanged(Object compat) {
        if (!SoundCloudSettings.isActive("android_auto_home_queue")) return;
        try {
            QueueExport export = SESSIONS.get(frameworkSession(compat, 0));
            if (export != null && !export.closed) export.publishState();
        } catch (Throwable failure) {
            SoundCloudLogger.warn("QueueExport.stateChanged failed", failure);
        }
    }

    public static void select(Object callback, long queueId) {
        if (!SoundCloudSettings.isActive("android_auto_home_queue")) return;
        try {
            MediaSession session = frameworkSession(callbackSession(callback), 0);
            QueueExport export = SESSIONS.get(session);
            if (export == null || export.closed) return;
            for (int i = 0; i < export.occurrences.size(); i++) {
                Occurrence occurrence = export.occurrences.get(i);
                if (occurrence.id == queueId && export.descriptions.containsKey(queueId) && eligible(export.provider, occurrence.item)) {
                    if (i == export.current) return;
                    selectPosition(export.provider, i);
                    return;
                }
            }
        } catch (Throwable failure) {
            SoundCloudLogger.warn("QueueExport.select failed", failure);
        }
    }

    private void queueChanged(Object queue) {
        if (closed) return;
        try {
            Object entries = queue.getClass().getMethod("getEntries").invoke(queue);
            Object position = queue.getClass().getMethod("getCurrentPosition").invoke(queue);
            if (!(entries instanceof List) || !(position instanceof Number)) return;
            List<Occurrence> previous = new ArrayList<>(occurrences);
            List<Occurrence> updated = new ArrayList<>();
            for (Object entry : (List<?>) entries) {
                Object item = entry.getClass().getMethod("getPlayQueueItem").invoke(entry);
                Occurrence match = null;
                for (Occurrence old : previous) if (old.entry == entry) { match = old; break; }
                if (match == null) {
                    for (Occurrence old : previous) if (old.item == item) { match = old; break; }
                }
                if (match != null) previous.remove(match);
                updated.add(new Occurrence(entry, item, match == null ? nextId++ : match.id));
            }
            occurrences = updated;
            current = ((Number) position).intValue();
            window.clear();
            if (current >= 0 && current < occurrences.size()) {
                for (int i = current; i < occurrences.size() && window.size() <= UPCOMING; i++) {
                    Occurrence occurrence = occurrences.get(i);
                    if (i == current || eligible(provider, occurrence.item)) window.add(occurrence);
                }
            }
            generation++;
            dispose(metadataSubscriptions);
            descriptions.keySet().removeIf(id -> {
                for (Occurrence o : updated) if (o.id == id) return false;
                return true;
            });
            publish();
            if (current < 0 || current >= occurrences.size()) return;
            long request = generation;
            for (Occurrence occurrence : window) {
                if (!occurrence.item.getClass().getName().endsWith("PlayQueueItem$Playable$Track") || descriptions.containsKey(occurrence.id)) continue;
                worker.execute(() -> resolve(occurrence, request));
            }
        } catch (Throwable failure) {
            failed("Queue update failed", failure);
        }
    }

    private void resolve(Occurrence occurrence, long request) {
        if (closed || generation != request) return;
        try {
            Object observable = resolveMetadata(metadata, occurrence.item);
            Object disposable = subscribe(observable,
                    value -> MAIN.post(() -> {
                        if (closed || generation != request) return;
                        MediaDescription description = description(value);
                        if (description != null) descriptions.put(occurrence.id, description);
                        publish();
                    }),
                    failure -> {});
            MAIN.post(() -> {
                if (closed || generation != request) disposeOne(disposable);
                else metadataSubscriptions.add(disposable);
            });
        } catch (Throwable ignored) {
        }
    }

    private void publish() {
        if (closed) return;
        List<MediaSession.QueueItem> published = new ArrayList<>();
        List<SoundCloudWaveVController.TrackSnapshot> snapshots = new ArrayList<>();
        if (current >= 0 && current < occurrences.size()) {
            for (Occurrence occurrence : window) {
                MediaDescription description = descriptions.get(occurrence.id);
                if (description != null) {
                    published.add(new MediaSession.QueueItem(description, occurrence.id));
                    snapshots.add(new SoundCloudWaveVController.TrackSnapshot(
                            description.getMediaId() != null ? description.getMediaId() : "",
                            description.getTitle() != null ? description.getTitle().toString() : "",
                            description.getSubtitle() != null ? description.getSubtitle().toString() : "",
                            0L
                    ));
                }
            }
        }
        if (!snapshots.isEmpty()) {
            SoundCloudWaveVController.syncLiveQueue(snapshots);
        }
        session.setQueue(published);
        publishState();
    }

    private void publishState() {
        PlaybackState state = session.getController().getPlaybackState();
        if (state == null) return;
        long active = current >= 0 && current < occurrences.size() ? occurrences.get(current).id : -1;
        long actions = state.getActions() & ~PlaybackState.ACTION_SKIP_TO_QUEUE_ITEM;
        if (!descriptions.isEmpty()) actions |= PlaybackState.ACTION_SKIP_TO_QUEUE_ITEM;
        session.setPlaybackState(new PlaybackState.Builder(state).setActiveQueueItemId(active).setActions(actions).build());
    }

    private void failed(String message, Object failure) {
        if (closed) return;
        SoundCloudLogger.warn(message, failure instanceof Throwable ? (Throwable) failure : null);
        generation++;
        dispose(metadataSubscriptions);
        occurrences.clear();
        window.clear();
        descriptions.clear();
        current = -1;
        publish();
    }

    private interface Receive { void accept(Object value); }

    private static Object subscribe(Object observable, Receive value, Receive error) throws Exception {
        Class<?> consumer = Class.forName("io.reactivex.rxjava3.functions.Consumer");
        Object onValue = consumer(consumer, value);
        Object onError = consumer(consumer, error);
        Method subscribe = Class.forName("io.reactivex.rxjava3.core.Observable").getMethod("subscribe", consumer, consumer);
        return subscribe.invoke(observable, onValue, onError);
    }

    private static Object consumer(Class<?> type, Receive receive) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            if ("accept".equals(method.getName())) { receive.accept(args[0]); return null; }
            if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
            if ("equals".equals(method.getName())) return proxy == args[0];
            return "ZaxorSoundCloudQueueConsumer";
        });
    }

    private static void dispose(List<Object> subscriptions) {
        for (Object d : subscriptions) disposeOne(d);
        subscriptions.clear();
    }

    private static void disposeOne(Object disposable) {
        try {
            Class.forName("io.reactivex.rxjava3.disposables.Disposable").getMethod("dispose").invoke(disposable);
        } catch (Throwable ignored) {
        }
    }

    private static MediaDescription description(Object compat) {
        Bundle bundle = (Bundle) field(compat, Bundle.class);
        if (bundle == null) return null;
        String title = bundle.getString("android.media.metadata.TITLE");
        if (title == null || title.isEmpty()) return null;
        String artwork = SoundCloudWaveVController.rewriteArtworkUrlLive(
                bundle.getString("android.media.metadata.ALBUM_ART_URI"));
        return new MediaDescription.Builder()
                .setMediaId(bundle.getString("android.media.metadata.MEDIA_ID"))
                .setTitle(title)
                .setSubtitle(bundle.getString("android.media.metadata.ARTIST"))
                .setIconUri(artwork == null ? null : Uri.parse(artwork))
                .build();
    }

    private static Object field(Object owner, Class<?> type) {
        if (owner == null) return null;
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != type) continue;
                try { field.setAccessible(true); return field.get(owner); }
                catch (Exception failure) { return null; }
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

    // Rewritten at patch time:
    public static Object provider(Object service) { return null; }
    public static Object updates(Object service) { return null; }
    public static Object metadata(Object provider) { return null; }
    public static Object resolveMetadata(Object source, Object item) { return null; }
    public static Object callbackSession(Object callback) { return null; }
    public static void selectPosition(Object provider, int index) {}
    public static boolean eligible(Object provider, Object item) { return false; }
}
