package app.kidsfilter.extension;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Fetches the allowed channels' pages through the app's own browse service and adds their
 * videos to the Home list, as the app's own list items.
 */
final class ChannelFeed {

    private static final String HOME_MARKER = "FEkids_home";
    private static final long CACHE_MS = 30 * 60 * 1000L;
    private static final int MAX_HOME_ITEMS = 60;
    private static final int MAX_ROW_ITEMS = 20;

    private static final ExecutorService network = Executors.newFixedThreadPool(3);
    private static final ExecutorService loader = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static volatile Object service;
    private static volatile Object identity;

    // Learned from the first Elements item the app itself puts in a list.
    private static volatile Class<?> rendererClass;
    private static volatile Constructor<?> itemConstructor;

    private static final class Video {
        final String id;
        final Object renderer;

        Video(String id, Object renderer) {
            this.id = id;
            this.renderer = renderer;
        }
    }

    private static final class Channel {
        final List<Video> videos;
        final long fetched = SystemClock.elapsedRealtime();

        Channel(List<Video> videos) {
            this.videos = videos;
        }
    }

    /** channel id -> its videos. Guarded by itself. */
    private static final Map<String, Channel> cache = new HashMap<>();
    /** Videos already used as an autoplay replacement. Guarded by {@link #cache}. */
    private static final Set<String> offered = new java.util.HashSet<>();
    /** Home list controller -> video ids it already shows. UI thread only. */
    private static final WeakHashMap<Object, Set<String>> homeLists = new WeakHashMap<>();

    private ChannelFeed() {
    }

    static void capture(Object browseService, Object requestIdentity) {
        service = browseService;
        identity = requestIdentity;
    }

    /** Learns how the app wraps an Elements renderer into a list item. */
    static void learnItemType(Object item) {
        if (itemConstructor != null) return;
        try {
            for (Field field : item.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()
                        || field.getType() == byte[].class) {
                    continue;
                }
                for (Constructor<?> constructor : item.getClass().getConstructors()) {
                    Class<?>[] parameters = constructor.getParameterTypes();
                    if (parameters.length == 1 && parameters[0] == field.getType()) {
                        rendererClass = field.getType();
                        itemConstructor = constructor;
                        return;
                    }
                }
            }
        } catch (Throwable t) {
            KidsFilter.logError("feed: item type", t);
        }
    }

    /**
     * Called for every batch a list receives. Marks Home lists and, the first time, adds the
     * allowed channels' videos to them.
     *
     * @return false if the item must be left out because this list already shows its video.
     */
    static boolean isNewToList(Object controller, String videoId) {
        Set<String> shown = homeLists.get(controller);
        return shown == null || videoId == null || shown.add(videoId);
    }

    static boolean isHomeItem(List<String> strings) {
        return strings.contains(HOME_MARKER);
    }

    /** @param serverVideos videos the batch already shows. */
    static void onHomeBatch(Object controller, Set<String> serverVideos) {
        if (homeLists.containsKey(controller)) return;
        Set<String> shown = new LinkedHashSet<>(serverVideos);
        homeLists.put(controller, shown);
        if (KidsFilter.isParentModeActive()) return;
        final java.lang.ref.WeakReference<Object> reference = new java.lang.ref.WeakReference<>(controller);
        loader.execute(() -> {
            try {
                refresh();
                mainHandler.post(() -> addTo(reference.get()));
            } catch (Throwable t) {
                KidsFilter.logError("feed: load", t);
            }
        });
    }

    private static void addTo(Object controller) {
        try {
            if (controller == null || KidsFilter.isParentModeActive()) return;
            Set<String> shown = homeLists.get(controller);
            if (shown == null || itemConstructor == null) return;

            List<List<Video>> channels = new ArrayList<>();
            for (String channelId : KidsFilter.allowedChannelsCopy().keySet()) {
                synchronized (cache) {
                    Channel channel = cache.get(channelId);
                    if (channel != null) channels.add(channel.videos);
                }
            }
            // One video from each channel in turn, so no channel buries the others.
            List<Object> items = new ArrayList<>();
            Set<String> added = new LinkedHashSet<>();
            for (int i = 0; items.size() < MAX_HOME_ITEMS; i++) {
                boolean more = false;
                for (List<Video> videos : channels) {
                    if (i >= videos.size()) continue;
                    more = true;
                    Video video = videos.get(i);
                    if (!shown.contains(video.id) && added.add(video.id)) {
                        items.add(itemConstructor.newInstance(video.renderer));
                    }
                }
                if (!more) break;
            }
            if (items.isEmpty()) return;

            String[] member = KidsFilter.listAddAllMethod().split("\\|", -1);
            Method addAll = Class.forName(member[0], false, controller.getClass().getClassLoader())
                    .getDeclaredMethod(member[1], java.util.Collection.class);
            addAll.setAccessible(true);
            // Passes through the list filter again, which records these ids as shown.
            addAll.invoke(controller, items);
            KidsFilter.log("feed: added " + items.size() + " video(s) to home");
        } catch (Throwable t) {
            KidsFilter.logError("feed: add", t);
        }
    }

    /** Fetches allowed channels that are missing or old. Blocks. */
    private static synchronized void refresh() {
        if (service == null || rendererClass == null) return;
        LinkedHashMap<String, Future<?>> pending = new LinkedHashMap<>();
        for (String channelId : KidsFilter.allowedChannelsCopy().keySet()) {
            Channel channel;
            synchronized (cache) {
                channel = cache.get(channelId);
            }
            if (channel != null && SystemClock.elapsedRealtime() - channel.fetched < CACHE_MS) continue;
            try {
                pending.put(channelId, request(channelId));
            } catch (Throwable t) {
                KidsFilter.logError("feed: request " + channelId, t);
            }
        }
        for (Map.Entry<String, Future<?>> entry : pending.entrySet()) {
            try {
                List<Video> videos = videos(entry.getValue().get(20, TimeUnit.SECONDS));
                for (Video video : videos) {
                    KidsFilter.cacheVideoChannel(video.id, entry.getKey());
                }
                synchronized (cache) {
                    cache.put(entry.getKey(), new Channel(videos));
                }
                KidsFilter.log("feed: " + entry.getKey() + " has " + videos.size() + " video(s)");
            } catch (Throwable t) {
                KidsFilter.logError("feed: fetch " + entry.getKey(), t);
            }
        }
    }

    /** Learns the renderer class from an "up next" item, for screens reached without Home. */
    private static void learnRenderer(Object item) {
        if (rendererClass != null || item == null || ElementScanner.elementBytes(item) == null) return;
        learnItemType(item);
        // Not a wrapper around another object: the item is the renderer itself.
        if (rendererClass == null) rendererClass = item.getClass();
    }

    /**
     * An allowed video to play after the given one: from the same channel if possible, and
     * not one that was offered before.
     *
     * @return null if no channel has been fetched yet.
     */
    static String replacementFor(String currentVideoId, String currentChannelId) {
        List<String> order = new ArrayList<>(KidsFilter.allowedChannelsCopy().keySet());
        if (currentChannelId != null && order.remove(currentChannelId)) {
            order.add(0, currentChannelId);
        }
        synchronized (cache) {
            offered.add(currentVideoId);
            for (int pass = 0; pass < 2; pass++) {
                for (String channelId : order) {
                    Channel channel = cache.get(channelId);
                    if (channel == null) continue;
                    for (Video video : channel.videos) {
                        if (offered.add(video.id)) return video.id;
                    }
                }
                // Everything was offered: start over.
                offered.clear();
                offered.add(currentVideoId);
            }
        }
        loader.execute(ChannelFeed::refresh);
        return null;
    }

    /**
     * The watch screen's "up next" row: the given items followed by videos from allowed
     * channels, starting with the current video's channel. Gives the same result for the same
     * input, because the app compares successive lists.
     */
    static List<Object> extendRow(List<?> items, String currentVideoId, String currentChannelId) {
        List<Object> row = new ArrayList<>(items);
        Set<String> present = new LinkedHashSet<>();
        if (currentVideoId != null) present.add(currentVideoId);
        for (Object item : items) {
            learnRenderer(item);
            if (item == null || item.getClass() != rendererClass) continue;
            String id = ElementScanner.thumbnailVideoId(
                    ElementScanner.strings(ElementScanner.elementBytes(item)));
            if (id != null) present.add(id);
        }

        List<String> order = new ArrayList<>(KidsFilter.allowedChannelsCopy().keySet());
        if (currentChannelId != null && order.remove(currentChannelId)) {
            order.add(0, currentChannelId);
        }
        List<List<Video>> channels = new ArrayList<>();
        synchronized (cache) {
            for (String channelId : order) {
                Channel channel = cache.get(channelId);
                if (channel != null) channels.add(channel.videos);
            }
        }
        if (channels.size() < order.size()) {
            loader.execute(ChannelFeed::refresh);
        }
        int added = 0;
        for (int i = 0; added < MAX_ROW_ITEMS; i++) {
            boolean more = false;
            for (List<Video> videos : channels) {
                if (i >= videos.size()) continue;
                more = true;
                Video video = videos.get(i);
                if (added < MAX_ROW_ITEMS && present.add(video.id)) {
                    row.add(video.renderer);
                    added++;
                }
            }
            if (!more) break;
        }
        return row;
    }

    /** Sends the app's browse request for a channel page. */
    private static Future<?> request(String channelId) throws Exception {
        String[] m = KidsFilter.browseMembers().split("\\|", -1);
        Object currentService = service;
        Method create = null;
        Method send = null;
        for (Method method : currentService.getClass().getDeclaredMethods()) {
            if (method.getName().equals(m[0]) && method.getParameterTypes().length == 1) create = method;
            if (method.getName().equals(m[1]) && method.getParameterTypes().length == 2) send = method;
        }
        if (create == null || send == null) throw new IllegalStateException("browse methods missing");
        create.setAccessible(true);
        send.setAccessible(true);
        Object request = create.invoke(currentService, identity);
        Field browseId = request.getClass().getDeclaredField(m[2]);
        browseId.setAccessible(true);
        browseId.set(request, channelId);
        // The request must carry click tracking data; the only public byte[] field holds it.
        for (Field field : request.getClass().getFields()) {
            if (field.getType() == byte[].class && field.get(request) == null) {
                field.set(request, new byte[0]);
            }
        }
        return (Future<?>) send.invoke(currentService, request, network);
    }

    /** The video tiles of a channel page response, in page order. */
    private static List<Video> videos(Object response) {
        List<Video> videos = new ArrayList<>();
        Set<String> ids = new LinkedHashSet<>();
        for (Object renderer : renderers(response)) {
            List<String> strings = ElementScanner.strings(ElementScanner.elementBytes(renderer));
            String videoId = ElementScanner.thumbnailVideoId(strings);
            // Playlists also have a thumbnail; their element names a playlist link.
            if (videoId == null || strings.isEmpty() || !strings.get(0).startsWith("video_")
                    || isPlaylist(strings) || !ids.add(videoId)) {
                continue;
            }
            videos.add(new Video(videoId, renderer));
        }
        return videos;
    }

    private static boolean isPlaylist(List<String> strings) {
        for (String s : strings) {
            if (s.contains("/playlist?list=")) return true;
        }
        return false;
    }

    /** All Elements renderers reachable from a response, in page order as far as possible. */
    private static List<Object> renderers(Object root) {
        List<Object> found = new ArrayList<>();
        if (root == null) return found;
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        ArrayDeque<Object> stack = new ArrayDeque<>();
        stack.push(root);
        int visited = 0;
        while (!stack.isEmpty() && visited++ < 100000) {
            Object value = stack.pop();
            if (seen.put(value, Boolean.TRUE) != null) continue;
            if (value.getClass() == rendererClass) {
                found.add(value);
                continue;
            }
            List<Object> children = children(value);
            for (int i = children.size() - 1; i >= 0; i--) {
                stack.push(children.get(i));
            }
        }
        return found;
    }

    private static List<Object> children(Object value) {
        List<Object> children = new ArrayList<>();
        try {
            if (value instanceof Iterable) {
                for (Object child : (Iterable<?>) value) add(children, child);
            } else if (value instanceof Map) {
                for (Object child : ((Map<?, ?>) value).values()) add(children, child);
            } else if (value instanceof Map.Entry) {
                add(children, ((Map.Entry<?, ?>) value).getValue());
            } else if (value instanceof Object[]) {
                for (int i = 0; i < Array.getLength(value); i++) add(children, Array.get(value, i));
            } else {
                String name = value.getClass().getName();
                if (name.startsWith("java.") || name.startsWith("android.")) return children;
                for (Class<?> c = value.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field field : c.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
                            continue;
                        }
                        field.setAccessible(true);
                        add(children, field.get(value));
                    }
                }
            }
        } catch (Throwable ignored) {
            // Unreadable members are skipped.
        }
        return children;
    }

    private static void add(List<Object> list, Object child) {
        if (child == null || child instanceof String || child instanceof Number
                || child instanceof Boolean || child instanceof byte[] || child instanceof Class) {
            return;
        }
        list.add(child);
    }
}
