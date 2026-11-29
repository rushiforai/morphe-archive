package app.kidsfilter.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Channel allow-list for YouTube Kids.
 * <p>
 * - The allow-list (channel id -> display name) is stored in SharedPreferences.
 * An empty list blocks everything.
 * - Filtering is always on unless parent mode is active. Parent mode is unlocked with the
 * app's own parental gate, lasts 15 minutes and is kept in memory only.
 * - Items or videos whose channel id cannot be determined are treated as blocked.
 * <p>
 * All public static methods are called from bytecode injected by the patch and must never throw.
 */
@SuppressWarnings("unused")
public final class KidsFilter {

    static final String TAG = "KidsFilter";

    /** Preference key of the injected "Allowed channels" settings entry. */
    public static final String SETTINGS_KEY = "kidsfilter_allowed_channels";

    /** Video id used to replace blocked player requests, so the app shows its normal error. */
    static final String BLOCKED_VIDEO_ID = "__blocked__";

    private static final String PREFS_NAME = "kidsfilter";
    private static final String PREF_ALLOWED = "allowed_channels";
    private static final String NOT_ALLOWED_MESSAGE = "This channel isn't allowed";

    private static final long PARENT_MODE_DURATION_MS = 15 * 60 * 1000L;

    // Protobuf field numbers (verified in the app's message-info / presenters).
    /** Video tile renderer: field 1 = video id. */
    private static final long VIDEO_TILE_VIDEO_ID = 1;
    /** Video tile renderer: extension 182252850 = owner message. */
    private static final long VIDEO_TILE_OWNER_EXTENSION = 182252850L;
    /** Owner message (inside the video tile extension): field 1 = channel id. */
    private static final long OWNER_CHANNEL_ID = 1;
    /** Channel tile renderer: field 1 = channel id. */
    private static final long CHANNEL_TILE_CHANNEL_ID = 1;
    /** Player response videoDetails: 1 = video id, 19 = channel id, 33 = author. */
    private static final long DETAILS_VIDEO_ID = 1;
    private static final long DETAILS_CHANNEL_ID = 19;
    private static final long DETAILS_AUTHOR = 33;

    private static final int KIND_OTHER = 0;
    private static final int KIND_VIDEO = 1;
    private static final int KIND_CHANNEL = 2;
    private static final int KIND_ELEMENT = 3;

    /** Number of element items dumped to the log (temporary debug aid). */
    private static final int ELEMENT_DEBUG_DUMPS = 4;
    private static int elementDumps;
    /** "source:class" -> number of pass-through items logged. */
    private static final Map<String, Integer> passThroughLogged = new LinkedHashMap<>();

    private static final Object lock = new Object();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile boolean allowedLoaded;
    /** channel id -> display name. Guarded by {@link #lock}. */
    private static final LinkedHashMap<String, String> allowedChannels = new LinkedHashMap<>();
    /** video id -> channel id. Guarded by {@link #lock}. */
    private static final LruMap<String, String> videoToChannel = new LruMap<>(4000);
    /** channel id -> channel name. Guarded by {@link #lock}. */
    private static final LruMap<String, String> channelNames = new LruMap<>(1000);

    private static volatile long parentModeUntil;

    /** Pages in a row with nothing allowed before paging stops (list not empty). */
    private static final int MAX_EMPTY_PAGES = 8;
    /** list controller -> pages in a row that filtering left without content. */
    private static final WeakHashMap<Object, Integer> emptyPages = new WeakHashMap<>();
    /** Number of content items let through; used to tell whether a page had any. */
    private static volatile int allowedContentSeen;
    private static volatile boolean hiddenContent;
    /** The last paging request was refused, so a loading placeholder will never finish. */
    private static volatile boolean pagingStopped;

    private static Runnable pendingGateAction;

    // Current watch screen state (UI thread).
    static volatile String currentVideoId;
    static volatile String currentChannelId;
    static volatile String currentChannelName;

    private static volatile String videoTileClass;
    private static volatile String channelTileClass;

    private KidsFilter() {
    }

    // region Patched by the patch (do not change signatures).

    /**
     * Replaced by the patch with the (obfuscated) class name of the video tile renderer proto.
     */
    private static String videoTileRendererClass() {
        return "";
    }

    /**
     * Replaced by the patch with the (obfuscated) class name of the channel tile renderer proto.
     */
    private static String channelTileRendererClass() {
        return "";
    }

    /**
     * Replaced by the patch with the obfuscated androidx.preference member names:
     * managerClass|managerField|screenClass|screenField|contextField|keyField|titleField|
     * summaryMethod|addMethod.
     */
    private static String settingsMembers() {
        return "";
    }

    /**
     * Replaced by the patch with the obfuscated browse service member names:
     * createRequestMethod|sendMethod|browseIdField.
     */
    static String browseMembers() {
        return "";
    }

    /** Replaced by the patch with the list controller's bulk insert: className|methodName. */
    static String listAddAllMethod() {
        return "";
    }

    /**
     * Replaced by the patch with the field names of the playback start descriptor:
     * descriptorProtoField|videoIdField.
     */
    static String descriptorMembers() {
        return "";
    }

    // endregion

    // region Init

    /**
     * Injection point: MainActivity.onCreate.
     */
    public static void init(Activity activity) {
        try {
            if (activity != null && appContext == null) {
                appContext = activity.getApplicationContext();
            }
            ensureLoaded();
            if (activity != null) UiTweaks.start(activity);
            log("init: " + allowedCount() + " allowed channel(s), video tile class="
                    + getVideoTileClass() + ", channel tile class=" + getChannelTileClass());
        } catch (Throwable t) {
            logError("init failed", t);
        }
    }

    private static Context context() {
        Context context = appContext;
        if (context == null) {
            try {
                // Fallback if a hook runs before MainActivity.onCreate.
                Application app = (Application) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                if (app != null) {
                    appContext = context = app;
                }
            } catch (Throwable t) {
                logError("no context available", t);
            }
        }
        return context;
    }

    private static void ensureLoaded() {
        if (allowedLoaded) return;
        Context context = context();
        if (context == null) return;
        synchronized (lock) {
            if (allowedLoaded) return;
            allowedChannels.clear();
            try {
                String json = prefs(context).getString(PREF_ALLOWED, null);
                if (json != null) {
                    JSONObject object = new JSONObject(json);
                    Iterator<String> keys = object.keys();
                    while (keys.hasNext()) {
                        String id = keys.next();
                        allowedChannels.put(id, object.optString(id, id));
                    }
                }
            } catch (Throwable t) {
                logError("failed to load allow-list", t);
            }
            allowedLoaded = true;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void saveLocked() {
        Context context = context();
        if (context == null) return;
        try {
            JSONObject object = new JSONObject();
            for (Map.Entry<String, String> entry : allowedChannels.entrySet()) {
                object.put(entry.getKey(), entry.getValue());
            }
            prefs(context).edit().putString(PREF_ALLOWED, object.toString()).apply();
        } catch (Throwable t) {
            logError("failed to save allow-list", t);
        }
    }

    // endregion

    // region Allow-list and parent mode

    static boolean isChannelAllowed(String channelId) {
        if (TextUtils.isEmpty(channelId)) return false;
        ensureLoaded();
        synchronized (lock) {
            return allowedChannels.containsKey(channelId);
        }
    }

    static int allowedCount() {
        synchronized (lock) {
            return allowedChannels.size();
        }
    }

    /**
     * @return copy of the allow-list (channel id -> name).
     */
    static LinkedHashMap<String, String> allowedChannelsCopy() {
        ensureLoaded();
        synchronized (lock) {
            return new LinkedHashMap<>(allowedChannels);
        }
    }

    static void allowChannel(String channelId, String name) {
        if (TextUtils.isEmpty(channelId)) return;
        ensureLoaded();
        synchronized (lock) {
            if (TextUtils.isEmpty(name)) {
                name = channelNames.get(channelId);
            }
            allowedChannels.put(channelId, TextUtils.isEmpty(name) ? channelId : name);
            emptyPages.clear();
            saveLocked();
        }
        log("allow-list: added " + channelId + " (" + name + ")");
    }

    static void removeChannel(String channelId) {
        if (channelId == null) return;
        ensureLoaded();
        synchronized (lock) {
            allowedChannels.remove(channelId);
            saveLocked();
        }
        log("allow-list: removed " + channelId);
    }

    /**
     * Adds imported channels to the allow-list.
     *
     * @param replace remove channels that are not in the imported list.
     */
    static void importChannels(Map<String, String> channels, boolean replace) {
        ensureLoaded();
        synchronized (lock) {
            if (replace) allowedChannels.clear();
            allowedChannels.putAll(channels);
            emptyPages.clear();
            saveLocked();
        }
        refreshWatchButton();
    }

    static boolean isParentModeActive() {
        long until = parentModeUntil;
        return until != 0 && SystemClock.elapsedRealtime() < until;
    }

    static long parentModeRemainingMs() {
        long remaining = parentModeUntil - SystemClock.elapsedRealtime();
        return Math.max(0, remaining);
    }

    static void enterParentMode() {
        parentModeUntil = SystemClock.elapsedRealtime() + PARENT_MODE_DURATION_MS;
        log("parent mode: ON for 15 minutes");
        toast("Parent mode is on for 15 minutes");
        refreshWatchButton();
    }

    static void endParentMode() {
        parentModeUntil = 0;
        log("parent mode: OFF");
        toast("Parent mode ended");
        refreshWatchButton();
    }

    /**
     * Runs the action directly in parent mode, otherwise after a successful parental gate.
     */
    static void runGated(Context context, Runnable action) {
        if (isParentModeActive()) {
            action.run();
            return;
        }
        requestGate(context, action);
    }

    /**
     * Opens the app's parental gate (through {@link GateActivity}) and runs the action on success.
     */
    static void requestGate(Context context, Runnable onSuccess) {
        try {
            synchronized (lock) {
                pendingGateAction = onSuccess;
            }
            Intent intent = new Intent(context, GateActivity.class);
            Activity activity = findActivity(context);
            if (activity != null) {
                activity.startActivity(intent);
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
            log("gate: requested");
        } catch (Throwable t) {
            synchronized (lock) {
                pendingGateAction = null;
            }
            logError("gate: request failed", t);
            toast("Could not open the parent check");
        }
    }

    /**
     * Called by {@link GateActivity} with the gate result.
     */
    static void onGateResult(boolean success) {
        final Runnable action;
        synchronized (lock) {
            action = pendingGateAction;
            pendingGateAction = null;
        }
        log("gate: success=" + success + " pendingAction=" + (action != null));
        if (success && action != null) {
            mainHandler.post(() -> {
                try {
                    action.run();
                } catch (Throwable t) {
                    logError("gate action failed", t);
                }
            });
        }
    }

    // endregion

    // region Caches

    static void cacheVideoChannel(String videoId, String channelId) {
        if (TextUtils.isEmpty(videoId) || TextUtils.isEmpty(channelId)) return;
        synchronized (lock) {
            videoToChannel.put(videoId, channelId);
        }
    }

    private static void cacheChannelName(String channelId, String name) {
        if (TextUtils.isEmpty(channelId) || TextUtils.isEmpty(name)) return;
        synchronized (lock) {
            channelNames.put(channelId, name);
        }
    }

    static String cachedChannelForVideo(String videoId) {
        if (videoId == null) return null;
        synchronized (lock) {
            return videoToChannel.get(videoId);
        }
    }

    static String channelIdForName(String name) {
        if (TextUtils.isEmpty(name)) return null;
        synchronized (lock) {
            for (Map.Entry<String, String> entry : allowedChannels.entrySet()) {
                if (name.equals(entry.getValue())) return entry.getKey();
            }
            // Iterate a copy: reading the LRU map reorders it.
            for (Map.Entry<String, String> entry : new ArrayList<>(channelNames.entrySet())) {
                if (name.equals(entry.getValue())) return entry.getKey();
            }
        }
        return null;
    }

    static String cachedChannelName(String channelId) {
        if (channelId == null) return null;
        synchronized (lock) {
            return channelNames.get(channelId);
        }
    }

    // endregion

    // region Playback hooks

    /** A request this soon after another one is the app preparing the next video. */
    private static final long PRELOAD_WINDOW_MS = 5000;
    private static String lastStartVideoId;
    private static long lastStartTime;

    /**
     * Injection point: a player request being built from a playback start descriptor.
     * <p>
     * When autoplay prepares a next video that is not known to be allowed (YouTube's own
     * suggestion), rewrites the descriptor to an allowed channel's video, so the player, the
     * title and "up next" all follow it. Videos the child can pick are always known, so they
     * are never rewritten.
     */
    public static void onPlaybackStart(Object descriptor) {
        try {
            if (descriptor == null) return;
            String[] m = descriptorMembers().split("\\|", -1);
            if (m.length != 2) return;
            Field protoField = field(descriptor.getClass(), m[0]);
            Object proto = protoField.get(descriptor);
            if (proto == null) return;
            Field videoIdField = field(proto.getClass(), m[1]);
            String videoId = (String) videoIdField.get(proto);
            if (TextUtils.isEmpty(videoId)) return;

            String previous = lastStartVideoId;
            long now = SystemClock.elapsedRealtime();
            boolean preload = previous != null && !previous.equals(videoId)
                    && now - lastStartTime < PRELOAD_WINDOW_MS
                    && isChannelAllowed(cachedChannelForVideo(previous));
            if (preload && !isParentModeActive()
                    && !isChannelAllowed(cachedChannelForVideo(videoId))) {
                String replacement = ChannelFeed.replacementFor(previous,
                        cachedChannelForVideo(previous));
                log("autoplay: next video=" + videoId + " is not allowed, using " + replacement);
                if (replacement != null) {
                    videoIdField.set(proto, replacement);
                    return;
                }
            }
            // Only a video that plays starts a new window, not the one prepared after it.
            if (!preload) {
                lastStartVideoId = videoId;
                lastStartTime = now;
            }
        } catch (Throwable t) {
            logError("onPlaybackStart failed", t);
        }
    }

    /**
     * Injection point: player request builder (first parameter = video id).
     * Refuses videos already known to be from another channel. Videos whose channel is not
     * known yet are decided when their response arrives ({@link #onPlayerResponse}).
     *
     * @return the original video id, or an invalid id to refuse playback.
     */
    public static String onPlayerRequest(String videoId) {
        try {
            if (videoId == null) return isParentModeActive() ? null : BLOCKED_VIDEO_ID;
            String channelId = cachedChannelForVideo(videoId);
            setCurrentVideo(videoId, channelId);
            if (isParentModeActive() || channelId == null || isChannelAllowed(channelId)) {
                log("player request: video=" + videoId + " channel=" + channelId + " -> sent");
                return videoId;
            }
            log("player request: video=" + videoId + " channel=" + channelId + " -> BLOCKED");
            toast(NOT_ALLOWED_MESSAGE);
            return BLOCKED_VIDEO_ID;
        } catch (Throwable t) {
            logError("onPlayerRequest failed, blocking " + videoId, t);
            return isParentModeActive() ? videoId : BLOCKED_VIDEO_ID;
        }
    }

    /**
     * Updates the watch screen "Allow this channel" button for the video being loaded.
     * The channel comes from the feed caches or from the player response.
     */
    private static void setCurrentVideo(String videoId, String channelId) {
        if (TextUtils.isEmpty(videoId) || BLOCKED_VIDEO_ID.equals(videoId)) return;
        currentVideoId = videoId;
        currentChannelId = channelId;
        currentChannelName = cachedChannelName(channelId);
        log("watch button: video=" + videoId + " channel=" + channelId + " name=" + currentChannelName);
        refreshWatchButton();
    }

    /**
     * Injection point: network player response callback, before the player receives it.
     * This is where every fetched video's channel is known for certain.
     *
     * @param videoDetails the player response VideoDetails proto (may be null).
     * @return false to replace the response with an empty one, so the video cannot play.
     */
    public static boolean onPlayerResponse(Object videoDetails) {
        try {
            String videoId = null;
            String channelId = null;
            String author = null;
            byte[] bytes = videoDetails == null ? null : ProtoReader.serialize(videoDetails);
            if (bytes != null) {
                videoId = ProtoReader.findString(bytes, DETAILS_VIDEO_ID);
                channelId = ProtoReader.findString(bytes, DETAILS_CHANNEL_ID);
                author = ProtoReader.findString(bytes, DETAILS_AUTHOR);
            }
            if (TextUtils.isEmpty(channelId)) channelId = null;
            cacheVideoChannel(videoId, channelId);
            cacheChannelName(channelId, author);
            if (videoId != null && videoId.equals(currentVideoId)) {
                setCurrentVideo(videoId, channelId);
            }

            boolean allowed = isParentModeActive()
                    || (channelId != null && isChannelAllowed(channelId));
            log("player response: video=" + videoId + " channel=" + channelId + " author=" + author
                    + " -> " + (allowed ? "allowed" : "BLOCKED"));
            // A response without video details is the app's own error; leave its message alone.
            if (!allowed && channelId != null && videoId != null && videoId.equals(currentVideoId)) {
                toast(NOT_ALLOWED_MESSAGE);
            }
            return allowed;
        } catch (Throwable t) {
            logError("onPlayerResponse failed", t);
            return isParentModeActive();
        }
    }

    // endregion

    // region Channel feed hooks

    /**
     * Injection point: the watch screen handing its "up next" items to the tile row.
     */
    public static List<?> extendUpNext(List<?> items) {
        try {
            if (items == null || isParentModeActive()) return items;
            List<?> row = ChannelFeed.extendRow(items, currentVideoId, currentChannelId);
            log("up next: " + items.size() + " item(s) from the app, " + row.size() + " in the row");
            return row;
        } catch (Throwable t) {
            logError("extendUpNext failed", t);
            return items;
        }
    }

    /** Injection point: the app's browse service creating a request. */
    public static void onBrowseRequest(Object service, Object identity) {
        try {
            ChannelFeed.capture(service, identity);
        } catch (Throwable t) {
            logError("onBrowseRequest failed", t);
        }
    }

    // endregion

    // region Feed hooks

    private static String getVideoTileClass() {
        String name = videoTileClass;
        if (name == null) {
            videoTileClass = name = videoTileRendererClass();
        }
        return name;
    }

    private static String getChannelTileClass() {
        String name = channelTileClass;
        if (name == null) {
            channelTileClass = name = channelTileRendererClass();
        }
        return name;
    }

    private static int kindOf(Object item) {
        String name = item.getClass().getName();
        if (name.equals(getVideoTileClass())) return KIND_VIDEO;
        if (name.equals(getChannelTileClass())) return KIND_CHANNEL;
        if (ElementScanner.elementBytes(item) != null) return KIND_ELEMENT;
        return KIND_OTHER;
    }

    /**
     * Injection point: tile adapter item admission check.
     *
     * @return false to drop the item.
     */
    public static boolean isTileAllowed(Object item) {
        return isItemAllowed(item, "tile");
    }

    /**
     * Injection point: section controller single item insert.
     *
     * @return false to drop the item.
     */
    public static boolean isSectionItemAllowed(Object item) {
        return isItemAllowed(item, "section item");
    }

    /**
     * Injection point: section controller bulk insert.
     *
     * @param controller the list controller receiving the items (used to limit paging).
     * @return the collection without non-allowed video/channel items
     * (the original instance if nothing is dropped).
     */
    public static Collection<?> filterSectionItems(Object controller, Collection<?> items) {
        try {
            if (items == null || items.isEmpty()) return items;
            ArrayList<Object> kept = new ArrayList<>(items.size());
            Set<String> types = new LinkedHashSet<>();
            int dropped = 0;
            int contentBefore = allowedContentSeen;
            boolean home = false;
            Set<String> videos = new LinkedHashSet<>();
            for (Object item : items) {
                if (item != null) types.add(item.getClass().getName());
                byte[] element = item == null ? null : ElementScanner.elementBytes(item);
                String videoId = null;
                if (element != null) {
                    ChannelFeed.learnItemType(item);
                    List<String> strings = ElementScanner.strings(element);
                    videoId = ElementScanner.thumbnailVideoId(strings);
                    home |= ChannelFeed.isHomeItem(strings);
                }
                if (isItemAllowed(item, "section")
                        && ChannelFeed.isNewToList(controller, videoId)) {
                    if (videoId != null) videos.add(videoId);
                    kept.add(item);
                } else {
                    dropped++;
                }
            }
            countPage(controller, dropped, allowedContentSeen != contentBefore);
            if (home && controller != null) ChannelFeed.onHomeBatch(controller, videos);
            log("section: " + items.size() + " item(s), dropped " + dropped + ", types=" + types);
            return dropped == 0 ? items : kept;
        } catch (Throwable t) {
            logError("filterSectionItems failed", t);
            return items;
        }
    }

    private static void countPage(Object controller, int dropped, boolean hadAllowedContent) {
        pagingStopped = false;
        if (dropped > 0) hiddenContent = true;
        if (controller == null) return;
        synchronized (lock) {
            if (hadAllowedContent) {
                emptyPages.remove(controller);
            } else if (dropped > 0) {
                Integer count = emptyPages.get(controller);
                emptyPages.put(controller, count == null ? 1 : count + 1);
            }
        }
    }

    /** True once filtering has removed something from a list. */
    static boolean hasHiddenContent() {
        return hiddenContent;
    }

    static boolean isPagingStopped() {
        return pagingStopped;
    }

    /**
     * Injection point: list controller continuation request.
     *
     * @return true to skip loading the next page: with an empty allow-list nothing could be
     * shown, otherwise after several pages in a row with nothing allowed.
     */
    public static boolean shouldStopPaging(Object controller) {
        try {
            if (isParentModeActive()) return false;
            ensureLoaded();
            synchronized (lock) {
                Integer count = emptyPages.get(controller);
                if (count == null) return false;
                boolean stop = count >= (allowedChannels.isEmpty() ? 1 : MAX_EMPTY_PAGES);
                if (stop) pagingStopped = true;
                if (stop) log("paging: stopped after " + count + " page(s) with nothing allowed");
                return stop;
            }
        } catch (Throwable t) {
            logError("shouldStopPaging failed", t);
            return false;
        }
    }

    private static boolean isItemAllowed(Object item, String source) {
        try {
            if (item == null) return true;
            int kind = kindOf(item);
            if (kind == KIND_OTHER) {
                logPassThrough(source, item);
                return true;
            }
            if (kind == KIND_ELEMENT) return isElementAllowed(item, source);

            String channelId = null;
            String videoId = null;
            String failure = null;
            byte[] bytes = ProtoReader.serialize(item);
            if (bytes == null) {
                failure = "serialize";
            } else {
                try {
                    if (kind == KIND_VIDEO) {
                        videoId = ProtoReader.findString(bytes, VIDEO_TILE_VIDEO_ID);
                        int[] owner = ProtoReader.findLengthDelimited(bytes, 0, bytes.length,
                                VIDEO_TILE_OWNER_EXTENSION);
                        if (owner != null) {
                            channelId = ProtoReader.findString(bytes, owner[0], owner[1], OWNER_CHANNEL_ID);
                        }
                    } else {
                        channelId = ProtoReader.findString(bytes, CHANNEL_TILE_CHANNEL_ID);
                    }
                } catch (ProtoReader.MalformedException e) {
                    failure = e.getMessage();
                }
            }
            if (TextUtils.isEmpty(channelId)) channelId = null;
            if (kind == KIND_VIDEO) cacheVideoChannel(videoId, channelId);

            boolean parentMode = isParentModeActive();
            boolean allowed = parentMode || (channelId != null && isChannelAllowed(channelId));
            if (allowed) allowedContentSeen++;
            if (DEBUG) {
                log(source + ": " + (kind == KIND_VIDEO ? "video=" + videoId + " " : "channel tile ")
                        + "channel=" + channelId
                        + (failure != null ? " parse failure (" + failure + ")" : "")
                        + " -> " + (allowed ? (parentMode ? "kept (parent mode)" : "kept") : "DROPPED"));
            }
            return allowed;
        } catch (Throwable t) {
            logError(source + ": check failed", t);
            return isParentModeActive();
        }
    }

    private static void logPassThrough(String source, Object item) {
        String key = source + ":" + item.getClass().getName();
        synchronized (lock) {
            Integer count = passThroughLogged.get(key);
            int n = count == null ? 0 : count;
            if (n >= 3) return;
            passThroughLogged.put(key, n + 1);
        }
        log(source + ": " + item.getClass().getName() + " -> kept (not a video/channel item)");
    }

    /**
     * Elements item (home/browse). An element shows content from a channel if its data
     * contains a channel id. Such elements are kept only if every channel id in them is
     * allowed. Content elements without a channel id (e.g. playlist lockups, which carry no
     * owner channel id) are an unknown channel and are dropped. Elements that are not content
     * (headers, chips, spacers) are kept.
     */
    private static boolean isElementAllowed(Object item, String source) {
        byte[] bytes = ElementScanner.elementBytes(item);
        List<String> strings = ElementScanner.strings(bytes);
        Set<String> channels = ElementScanner.channelIds(strings);
        String videoId = ElementScanner.thumbnailVideoId(strings);
        boolean content = videoId != null || ElementScanner.hasContentLink(strings);
        if (channels.isEmpty() && videoId != null) {
            // Watch-next tiles carry no channel id: use the channel seen for this video in a feed.
            String cached = cachedChannelForVideo(videoId);
            if (cached != null) {
                channels = new LinkedHashSet<>();
                channels.add(cached);
            }
        }
        if (DEBUG && channels.isEmpty()) dumpElement(item, bytes, strings);
        if (channels.size() == 1) {
            String channel = channels.iterator().next();
            cacheVideoChannel(videoId, channel);
            if (cachedChannelName(channel) == null) {
                for (String s : strings) {
                    if (s.startsWith("/@") && s.length() > 2) {
                        cacheChannelName(channel, s.substring(1));
                        break;
                    }
                }
            }
        }

        boolean parentMode = isParentModeActive();
        boolean allowed;
        String reason;
        if (parentMode) {
            allowed = true;
            reason = "kept (parent mode)";
        } else if (channels.isEmpty()) {
            allowed = !content;
            reason = content ? "DROPPED (content, unknown channel)" : "kept (not content)";
        } else {
            allowed = true;
            for (String channel : channels) {
                if (!isChannelAllowed(channel)) {
                    allowed = false;
                    break;
                }
            }
            reason = allowed ? "kept" : "DROPPED";
        }
        if (allowed && content) allowedContentSeen++;
        if (DEBUG) {
            log(source + ": element " + item.getClass().getName()
                    + " bytes=" + (bytes == null ? 0 : bytes.length)
                    + " video=" + videoId + " channels=" + channels + " -> " + reason);
        }
        return allowed;
    }

    /** Temporary debug aid: logs the strings of the first few element items. */
    private static void dumpElement(Object item, byte[] bytes, List<String> strings) {
        synchronized (lock) {
            if (elementDumps >= ELEMENT_DEBUG_DUMPS) return;
            elementDumps++;
        }
        log("element dump: class=" + item.getClass().getName()
                + " bytes=" + (bytes == null ? 0 : bytes.length) + " strings=" + strings.size());
        StringBuilder line = new StringBuilder();
        int part = 0;
        for (String s : strings) {
            String shown = s.length() > 80 ? s.substring(0, 80) + "..." : s;
            if (line.length() + shown.length() > 900) {
                log("element dump [" + (part++) + "]: " + line);
                line.setLength(0);
            }
            line.append('"').append(shown).append("\" ");
        }
        if (line.length() > 0) log("element dump [" + part + "]: " + line);
    }

    // endregion

    // region UI hooks

    /**
     * Injection point: watch-screen binder constructor.
     *
     * @param root          watch screen root view.
     * @param channelButton the app's channel curation button (may be null).
     */
    public static void onWatchViewCreated(View root, View channelButton) {
        try {
            log("watch view created: channelButton=" + (channelButton != null));
            AllowButton.attachToWatchScreen(root, channelButton);
        } catch (Throwable t) {
            logError("onWatchViewCreated failed", t);
        }
    }

    /**
     * Injection point: channel page header bind.
     *
     * @param container   header button row (LinearLayout).
     * @param channelId   channel id of the header.
     * @param channelName channel title (may be null).
     */
    public static void onChannelHeaderBound(View container, String channelId, String channelName) {
        try {
            cacheChannelName(channelId, channelName);
            log("channel header: channel=" + channelId + " name=" + channelName);
            AllowButton.bindChannelHeader(container, channelId,
                    TextUtils.isEmpty(channelName) ? cachedChannelName(channelId) : channelName);
        } catch (Throwable t) {
            logError("onChannelHeaderBound failed", t);
        }
    }

    static void refreshWatchButton() {
        mainHandler.post(() -> {
            try {
                AllowButton.refreshWatchButton();
            } catch (Throwable t) {
                logError("refreshWatchButton failed", t);
            }
        });
    }

    /**
     * Injection point: parent settings preference click.
     *
     * @return true if the click was handled.
     */
    public static boolean onSettingsPreferenceClick(Activity activity, String key) {
        try {
            log("settings click: key=" + key);
            if (!SETTINGS_KEY.equals(key)) return false;
            log("settings: open allowed channels");
            if (activity == null) return false;
            AllowedChannelsDialog.show(activity);
            return true;
        } catch (Throwable t) {
            logError("onSettingsPreferenceClick failed", t);
            return false;
        }
    }

    /**
     * Injection point: end of the parent settings fragment create method.
     * Adds the "Allowed channels" preference to the fragment's preference screen.
     *
     * @param fragment the parent settings PreferenceFragmentCompat.
     */
    public static void onParentSettingsCreated(Object fragment) {
        try {
            if (fragment == null) return;
            String[] m = settingsMembers().split("\\|", -1);
            if (m.length != 9) {
                log("settings: member names missing");
                return;
            }
            ClassLoader loader = fragment.getClass().getClassLoader();
            Object manager = field(Class.forName(m[0], false, loader), m[1]).get(fragment);
            if (manager == null) {
                log("settings: no preference manager");
                return;
            }
            Object screen = field(Class.forName(m[2], false, loader), m[3]).get(manager);
            if (screen == null) {
                log("settings: no preference screen");
                return;
            }
            Class<?> preferenceClass = Class.forName("androidx.preference.Preference", false, loader);
            Class<?> groupClass = Class.forName("androidx.preference.PreferenceGroup", false, loader);
            Context context = (Context) field(preferenceClass, m[4]).get(screen);
            if (context == null) {
                log("settings: no context");
                return;
            }
            Object preference = preferenceClass.getConstructor(Context.class).newInstance(context);
            field(preferenceClass, m[5]).set(preference, SETTINGS_KEY);
            field(preferenceClass, m[6]).set(preference, "Allowed channels");
            if (!m[7].isEmpty()) {
                Method setSummary = preferenceClass.getDeclaredMethod(m[7], CharSequence.class);
                setSummary.setAccessible(true);
                setSummary.invoke(preference, "Channels your child can watch, and parent mode");
            }
            Method add = groupClass.getDeclaredMethod(m[8], preferenceClass);
            add.setAccessible(true);
            add.invoke(screen, preference);
            log("settings: added allowed channels entry");
        } catch (Throwable t) {
            logError("onParentSettingsCreated failed", t);
        }
    }

    private static volatile int gmsRejections;

    /**
     * Injection point: GMS client service-broker SecurityException handler. Google Play
     * services rejects the re-signed app; the client then reports a failed connection
     * instead of crashing.
     */
    public static void onGmsServiceRejected(Throwable error) {
        try {
            int count = ++gmsRejections;
            if (count <= 5 || count % 50 == 0) {
                Log.w(TAG, "GMS service rejected (#" + count + "), failing the connection: " + error);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Field field(Class<?> cls, String name) throws NoSuchFieldException {
        Field field = cls.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    // endregion

    // region Utils

    static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    static void toast(final String message) {
        mainHandler.post(() -> {
            try {
                Context context = context();
                if (context != null) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable t) {
                logError("toast failed", t);
            }
        });
    }

    /** Verbose per-item logging. Set to true when diagnosing filtering on a device. */
    static final boolean DEBUG = false;

    static void log(String message) {
        if (DEBUG) Log.d(TAG, message);
    }

    static void logError(String message, Throwable t) {
        Log.e(TAG, message, t);
    }

    private static final class LruMap<K, V> extends LinkedHashMap<K, V> {
        private final int max;

        LruMap(int max) {
            super(16, 0.75f, true);
            this.max = max;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > max;
        }
    }

    // endregion
}
