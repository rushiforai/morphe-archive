package app.morphe.extension.music.patches.miniplayer;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.io.ByteArrayOutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime extension for the "Playlist song like button" patch.
 *
 * Design:
 * 1. Inspects Litho Element protobufs (via ElementProtoParser hook) to catalog playlist song rows
 *    (videoId, playlistId, title, subtitle) and detect active playlist page headers.
 * 2. Observes EntityMutationPayload updates and live like/dislike/removelike endpoints to maintain
 *    authoritative per-videoId like state.
 * 3. Renders a native Material thumbs-up Drawable directly inside each playlist song row's own
 *    ComponentHost ViewOverlay (hardware-locked to scrolling, clipping, fading, and transitions)
 *    and handles taps in ComponentHost.dispatchTouchEvent.
 * 4. Dispatches real LikeEndpoint commands directly through YouTube Music's own CommandResolver.
 */
@SuppressWarnings("unused")
public final class PlaylistLikeButtonFilter {

    private static final String TAG = "MorphePlaylistLike";

    /**
     * Patch interface implemented on YouTube Music's CommandResolver class.
     */
    public interface CommandExecutor {
        void patch_playlistLikeExecuteCommand(byte[] commandBytes);

        byte[] patch_playlistLikeSerializeCommand(Object command);
    }

    // Verified YouTube / YouTube Music InnerTube protobuf field numbers.
    private static final int COMMAND_BROWSE_ENDPOINT_FIELD = 48687626;
    private static final int COMMAND_SEARCH_ENDPOINT_FIELD = 48687709;
    private static final int COMMAND_WATCH_ENDPOINT_FIELD = 48687757;
    private static final int COMMAND_LIKE_ENDPOINT_FIELD = 63158558;
    private static final int ELEMENTS_INNERTUBE_COMMAND_FIELD = 169495254;
    private static final int BROWSE_ENDPOINT_BROWSE_ID_FIELD = 2;

    private static final int WATCH_ENDPOINT_VIDEO_ID_FIELD = 1;
    private static final int WATCH_ENDPOINT_PLAYLIST_ID_FIELD = 2;
    private static final int WATCH_ENDPOINT_PARAMS_FIELD = 5;
    private static final int WATCH_ENDPOINT_PLAYLIST_SET_VIDEO_ID_FIELD = 13;

    private static final int LIKE_ENDPOINT_STATUS_FIELD = 1;
    private static final int LIKE_ENDPOINT_TARGET_FIELD = 2;
    private static final int LIKE_ENDPOINT_LIKE_PARAMS_FIELD = 5;
    private static final int LIKE_ENDPOINT_REMOVE_LIKE_PARAMS_FIELD = 7;
    private static final int RATING_TARGET_VIDEO_ID_FIELD = 1;

    private static final int LIKE_STATUS_ENTITY_KEY_FIELD = 1;
    private static final int LIKE_STATUS_ENTITY_STATUS_FIELD = 2;

    private static final int LIKE_STATUS_LIKE = 0;
    private static final int LIKE_STATUS_DISLIKE = 1;
    private static final int LIKE_STATUS_INDIFFERENT = 2;

    private static final int STATE_UNKNOWN = -1;
    private static final int STATE_UNLIKED = 0;
    private static final int STATE_LIKED = 1;

    private static final int WIRETYPE_VARINT = 0;
    private static final int WIRETYPE_FIXED64 = 1;
    private static final int WIRETYPE_LENGTH_DELIMITED = 2;
    private static final int WIRETYPE_FIXED32 = 5;
    private static final int MAX_PROTO_FIELD_NUMBER = 536_870_911;

    // Fast pre-scan wire tag bytes for WatchEndpoint (field 48687757, wire type 2).
    private static final byte[] WATCH_ENDPOINT_TAG_BYTES = {
            (byte) 0xEA, (byte) 0xA8, (byte) 0xDD, (byte) 0xB9, 0x01
    };
    private static final byte[] PAGE_HEADER_MARKER =
            "music_page_header.".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] BLURRED_HEADER_MARKER =
            "music_blurred_background_header.".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] RESPONSIVE_HEADER_MARKER =
            "music_responsive_header.".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] DETAIL_HEADER_MARKER =
            "music_detail_header.".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] LIST_ITEM_MARKER =
            "music_list_item".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TWO_COLUMN_ITEM_MARKER =
            "music_two_column_item".getBytes(StandardCharsets.US_ASCII);

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final Pattern YTIMG_VIDEO_ID_PATTERN =
            Pattern.compile("ytimg\\.com/vi(?:_webp)?/([A-Za-z0-9_-]{11})/");
    private static final Pattern DURATION_PATTERN = Pattern.compile("^\\d{1,2}:\\d{2}(?::\\d{2})?$");
    private static final Pattern NON_ALNUM_PATTERN = Pattern.compile("[^\\p{L}\\p{N}]+");

    private static final int MAX_PROTO_DEPTH = 24;
    private static final int MAX_ELEMENT_BYTES = 196_608;
    private static final int MAX_TRACK_CATALOG_SIZE = 1600;
    private static final int MAX_LIKE_STATE_CACHE_SIZE = 4000;
    private static final int MAX_ROW_TEXT_DEPTH = 6;
    private static final int MAX_PARENT_WALK = 12;

    private static final float MIN_ROW_HEIGHT_DP = 44f;
    private static final float MAX_ROW_HEIGHT_DP = 116f;
    private static final float MIN_ROW_WIDTH_RATIO = 0.65f;
    private static final float BUTTON_HIT_SIZE_DP = 40f;
    private static final float BUTTON_ICON_SIZE_DP = 20f;
    private static final float DEFAULT_MENU_RESERVE_DP = 48f;
    private static final float MAX_MENU_BUTTON_SIZE_DP = 64f;
    private static final float MIN_MENU_BUTTON_SIZE_DP = 24f;
    private static final float MIN_BUTTON_START_OFFSET_DP = 88f;
    private static final long REFRESH_DEBOUNCE_MS = 32L;
    private static final long ANIMATION_DURATION_MS = 230L;

    // Key used with View.setTag(int, Object); chosen from app resource ID range to avoid collisions.
    private static final int TAG_ROW_HOLDER = 0x7F0A5E11;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    @Nullable
    private static volatile CommandExecutor commandExecutor;

    private static volatile String activePlaylistId = "";
    private static volatile boolean activePageIsPlaylist = false;
    private static volatile boolean activePlaylistIsLikedMusic = false;

    private static final Object CATALOG_LOCK = new Object();
    private static final Map<String, TrackEntry> tracksByVideoId = new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, TrackEntry> eldest) {
            return size() > MAX_TRACK_CATALOG_SIZE;
        }
    };
    private static final Map<String, List<TrackEntry>> tracksByNormTitle = new LinkedHashMap<>(256);

    private static final Map<String, Integer> likeStateByVideoId = new ConcurrentHashMap<>(256);

    // Main-thread only weak registry of row-sized ComponentHosts so state changes refresh visible rows.
    private static final Map<ComponentHost, RowHolder> trackedHosts = new WeakHashMap<>(64);
    private static boolean refreshScheduled = false;

    private static final Runnable REFRESH_VISIBLE_ROWS_RUNNABLE = () -> {
        refreshScheduled = false;
        refreshAllTrackedHosts();
    };

    private PlaylistLikeButtonFilter() {
    }

    // =========================================================================
    // Injection Points
    // =========================================================================

    /**
     * Injection point. Called when YouTube Music's CommandResolver executes any Command.
     */
    public static void onCommandResolved(
            @Nullable CommandExecutor executor,
            @Nullable Object command
    ) {
        try {
            if (executor != null) {
                commandExecutor = executor;
            }
            if (executor == null || command == null) {
                return;
            }
            byte[] bytes = executor.patch_playlistLikeSerializeCommand(command);
            if (bytes == null || bytes.length == 0) {
                return;
            }
            inspectCommandBytes(bytes, 0);
        } catch (Exception ex) {
            Log.e(TAG, "onCommandResolved failure", ex);
        }
    }

    /**
     * Injection point. Called with raw Element protobuf bytes before Litho builds a component.
     */
    public static void onElementParsed(@Nullable byte[] bytes) {
        try {
            if (bytes == null || bytes.length < 16 || bytes.length > MAX_ELEMENT_BYTES) {
                return;
            }
            final boolean isHeader = containsBytes(bytes, PAGE_HEADER_MARKER)
                    || containsBytes(bytes, BLURRED_HEADER_MARKER)
                    || containsBytes(bytes, RESPONSIVE_HEADER_MARKER)
                    || containsBytes(bytes, DETAIL_HEADER_MARKER);
            final boolean hasWatchEndpoint = containsBytes(bytes, WATCH_ENDPOINT_TAG_BYTES);
            final boolean isListItem = hasWatchEndpoint
                    || containsBytes(bytes, LIST_ITEM_MARKER)
                    || containsBytes(bytes, TWO_COLUMN_ITEM_MARKER);

            if (!isHeader && !isListItem) {
                return;
            }

            if (isHeader) {
                parsePlaylistHeaderElement(bytes);
            }
            if (isListItem) {
                parseTrackRowElement(bytes);
            }
        } catch (Exception ex) {
            Log.e(TAG, "onElementParsed failure", ex);
        }
    }

    /**
     * Injection point. Called with the payload bytes of each server EntityMutationPayload.
     */
    public static void onEntityMutationPayload(@Nullable byte[] bytes) {
        try {
            if (bytes == null || bytes.length < 6 || bytes.length > 4096) {
                return;
            }
            parseEntityMutationBytes(bytes, 0);
        } catch (Exception ex) {
            Log.e(TAG, "onEntityMutationPayload failure", ex);
        }
    }

    /**
     * Injection point. Called when YouTube Music sends like/like, like/dislike, or like/removelike.
     */
    public static void onLikeEndpointSent(
            @Nullable String serviceName,
            @Nullable String videoId
    ) {
        try {
            if (serviceName == null || videoId == null || !isValidVideoId(videoId)) {
                return;
            }
            final int newState;
            if ("like/like".equals(serviceName)) {
                newState = STATE_LIKED;
            } else if ("like/removelike".equals(serviceName) || "like/dislike".equals(serviceName)) {
                newState = STATE_UNLIKED;
            } else {
                return;
            }
            putLikeState(videoId, newState);
            scheduleVisibleRowRefresh();
        } catch (Exception ex) {
            Log.e(TAG, "onLikeEndpointSent failure", ex);
        }
    }

    /**
     * Injection point. Called at the end of ComponentHost.onLayout(ZIIII)V.
     */
    public static void onComponentHostLayout(@Nullable ComponentHost host) {
        try {
            if (host == null) {
                return;
            }
            if (!isRowSizedCandidate(host)) {
                detachIfAttached(host);
                return;
            }

            RowHolder existing = getHolder(host);
            if (!isEligiblePlaylistRowContainer(host)) {
                if (existing != null) {
                    detachHolder(host, existing);
                }
                return;
            }

            if (existing == null) {
                existing = new RowHolder(host);
                trackedHosts.put(host, existing);
            }

            final boolean bound = bindRowHost(host, existing);
            if (!bound && !existing.deferredRetryPosted) {
                // Litho may finish mounting text drawables immediately after onLayout.
                existing.deferredRetryPosted = true;
                RowHolder holderRef = existing;
                host.post(() -> {
                    holderRef.deferredRetryPosted = false;
                    if (host.isAttachedToWindow()) {
                        bindRowHost(host, holderRef);
                    }
                });
            }
        } catch (Exception ex) {
            Log.e(TAG, "onComponentHostLayout failure", ex);
        }
    }

    /**
     * Injection point. Called at the start of ComponentHost.dispatchTouchEvent(MotionEvent)Z.
     * Consumes ONLY taps within our like button rect; all other touches pass through untouched.
     */
    public static boolean onComponentHostTouch(
            @Nullable ComponentHost host,
            @Nullable MotionEvent event
    ) {
        try {
            if (host == null || event == null) {
                return false;
            }
            RowHolder holder = getHolder(host);
            if (holder == null || !holder.active || holder.drawable == null || holder.boundTrack == null) {
                return false;
            }
            return holder.handleTouchEvent(host, event);
        } catch (Exception ex) {
            Log.e(TAG, "onComponentHostTouch failure", ex);
            return false;
        }
    }

    // =========================================================================
    // Command, Element & Entity Protobuf Parsing
    // =========================================================================

    private static void inspectCommandBytes(byte[] bytes, int depth) {
        if (depth > 4 || bytes.length == 0) {
            return;
        }
        ProtoReader reader = new ProtoReader(bytes, 0, bytes.length);
        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int fieldNumber = tag >>> 3;
            final int wireType = tag & 7;
            if (fieldNumber == COMMAND_BROWSE_ENDPOINT_FIELD
                    && wireType == WIRETYPE_LENGTH_DELIMITED) {
                byte[] browseBytes = reader.readBytes();
                if (browseBytes == null) {
                    return;
                }
                String browseId = readStringField(browseBytes, BROWSE_ENDPOINT_BROWSE_ID_FIELD);
                if (browseId != null && !browseId.isEmpty()) {
                    onBrowseIdChanged(browseId);
                }
            } else if (fieldNumber == COMMAND_SEARCH_ENDPOINT_FIELD
                    && wireType == WIRETYPE_LENGTH_DELIMITED) {
                if (!reader.skipField(wireType)) {
                    return;
                }
                activePageIsPlaylist = false;
                activePlaylistIsLikedMusic = false;
                activePlaylistId = "";
                scheduleVisibleRowRefresh();
            } else if (fieldNumber == COMMAND_LIKE_ENDPOINT_FIELD
                    && wireType == WIRETYPE_LENGTH_DELIMITED) {
                byte[] likeBytes = reader.readBytes();
                if (likeBytes == null) {
                    return;
                }
                applyLikeEndpointBytes(likeBytes);
            } else if (fieldNumber == ELEMENTS_INNERTUBE_COMMAND_FIELD
                    && wireType == WIRETYPE_LENGTH_DELIMITED) {
                byte[] nested = reader.readBytes();
                if (nested == null) {
                    return;
                }
                inspectCommandBytes(nested, depth + 1);
            } else if (!reader.skipField(wireType)) {
                return;
            }
        }
    }

    private static void onBrowseIdChanged(String browseId) {
        if (isPlaylistOrAlbumBrowseId(browseId)) {
            String normalizedId = normalizePlaylistId(browseId);
            activePlaylistId = normalizedId;
            activePageIsPlaylist = true;
            activePlaylistIsLikedMusic = isLikedMusicPlaylistId(browseId)
                    || isLikedMusicPlaylistId(normalizedId);
            scheduleVisibleRowRefresh();
        } else if (isNonPlaylistTabBrowseId(browseId)) {
            activePageIsPlaylist = false;
            activePlaylistIsLikedMusic = false;
            activePlaylistId = "";
            scheduleVisibleRowRefresh();
        }
    }

    private static void applyLikeEndpointBytes(byte[] likeBytes) {
        ProtoReader reader = new ProtoReader(likeBytes, 0, likeBytes.length);
        int status = -1;
        String videoId = null;
        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int field = tag >>> 3;
            final int wireType = tag & 7;
            if (field == LIKE_ENDPOINT_STATUS_FIELD && wireType == WIRETYPE_VARINT) {
                status = (int) reader.readVarint64();
            } else if (field == LIKE_ENDPOINT_TARGET_FIELD
                    && wireType == WIRETYPE_LENGTH_DELIMITED) {
                byte[] targetBytes = reader.readBytes();
                if (targetBytes == null) {
                    return;
                }
                videoId = readStringField(targetBytes, RATING_TARGET_VIDEO_ID_FIELD);
            } else if (!reader.skipField(wireType)) {
                return;
            }
        }
        if (reader.malformed) {
            return;
        }
        if (videoId != null && isValidVideoId(videoId) && status >= LIKE_STATUS_LIKE && status <= LIKE_STATUS_INDIFFERENT) {
            putLikeState(videoId, status == LIKE_STATUS_LIKE ? STATE_LIKED : STATE_UNLIKED);
            scheduleVisibleRowRefresh();
        }
    }

    private static void parsePlaylistHeaderElement(byte[] bytes) {
        List<String> strings = new ArrayList<>(12);
        collectShortUtf8Strings(bytes, 0, bytes.length, 0, strings, 32);

        String foundPlaylistId = null;
        boolean foundLikedMarker = false;
        for (String s : strings) {
            if ("FEmusic_liked_videos".equals(s) || "VLLM".equals(s) || "LM".equals(s)
                    || "Liked music".equalsIgnoreCase(s) || "Liked songs".equalsIgnoreCase(s)) {
                foundLikedMarker = true;
            }
            if (foundPlaylistId == null && isLikelyPlaylistId(s)) {
                foundPlaylistId = normalizePlaylistId(s);
            }
        }
        if (foundPlaylistId != null || foundLikedMarker) {
            activePageIsPlaylist = true;
            if (foundPlaylistId != null && !foundPlaylistId.isEmpty()) {
                activePlaylistId = foundPlaylistId;
            } else if (foundLikedMarker) {
                activePlaylistId = "LM";
            }
            activePlaylistIsLikedMusic = foundLikedMarker || isLikedMusicPlaylistId(activePlaylistId);
            scheduleVisibleRowRefresh();
        }
    }

    private static void parseTrackRowElement(byte[] bytes) {
        ElementTrackScan scan = new ElementTrackScan();
        scanElementProto(bytes, 0, bytes.length, 0, scan);

        String resolvedVideoId = scan.videoId;
        if ((resolvedVideoId == null || resolvedVideoId.isEmpty())
                && activePageIsPlaylist
                && scan.thumbnailVideoId != null
                && isValidVideoId(scan.thumbnailVideoId)) {
            resolvedVideoId = scan.thumbnailVideoId;
        }
        if (resolvedVideoId == null || resolvedVideoId.isEmpty()) {
            return;
        }

        // Only register genuine playlist / album song rows, never random Home/Explore cards.
        final boolean hasPlaylistSetId = scan.playlistSetVideoId != null && !scan.playlistSetVideoId.isEmpty();
        final boolean hasPlaylistId = scan.playlistId != null && !scan.playlistId.isEmpty();
        final boolean hasNoWatchParams = scan.watchParams == null || scan.watchParams.isEmpty();
        final boolean matchesActivePlaylist = hasPlaylistId
                && !activePlaylistId.isEmpty()
                && normalizePlaylistId(scan.playlistId).equals(activePlaylistId);

        // Per Morphe's PlaylistTrackTapPatch, a track listed on a playlist/album page carries
        // playlistId + playlistSetVideoId with empty params.
        if (hasPlaylistSetId && hasPlaylistId && hasNoWatchParams) {
            activePageIsPlaylist = true;
            String normalized = normalizePlaylistId(scan.playlistId);
            if (!normalized.isEmpty()) {
                activePlaylistId = normalized;
                if (isLikedMusicPlaylistId(normalized)) {
                    activePlaylistIsLikedMusic = true;
                }
            }
        }

        final boolean isPlaylistRow = (hasPlaylistSetId && hasPlaylistId)
                || matchesActivePlaylist
                || (activePageIsPlaylist && (hasPlaylistId || scan.thumbnailVideoId != null));

        if (!isPlaylistRow) {
            return;
        }

        // Extract clean song title & subtitle from the element's text strings.
        String title = null;
        List<String> subtitles = new ArrayList<>(3);
        for (String raw : scan.displayStrings) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String lower = trimmed.toLowerCase(Locale.US);
            if (lower.equals("remove from liked music") || lower.equals("remove from liked songs")) {
                if (scan.inlineLikeState == STATE_UNKNOWN) {
                    scan.inlineLikeState = STATE_LIKED;
                }
                continue;
            }
            if (lower.equals("add to liked music") || lower.equals("add to liked songs")) {
                if (scan.inlineLikeState == STATE_UNKNOWN) {
                    scan.inlineLikeState = STATE_UNLIKED;
                }
                continue;
            }
            if (isNonTitleUiString(trimmed, lower)) {
                continue;
            }
            if (title == null) {
                title = trimmed;
            } else if (!trimmed.equalsIgnoreCase(title) && subtitles.size() < 3) {
                subtitles.add(trimmed);
            }
        }

        if (title == null) {
            return;
        }

        String normTitle = normalizeForMatch(title);
        if (normTitle.isEmpty()) {
            return;
        }
        String subtitleJoined = TextUtils.join(" ", subtitles);
        String normSubtitle = normalizeForMatch(subtitleJoined);
        String playlistId = hasPlaylistId ? normalizePlaylistId(scan.playlistId) : activePlaylistId;

        TrackEntry entry = new TrackEntry(
                resolvedVideoId,
                playlistId,
                title,
                normTitle,
                normSubtitle,
                scan.likeParams,
                scan.removeLikeParams
        );

        synchronized (CATALOG_LOCK) {
            tracksByVideoId.put(entry.videoId, entry);
            List<TrackEntry> bucket = tracksByNormTitle.get(normTitle);
            if (bucket == null) {
                bucket = new ArrayList<>(2);
                tracksByNormTitle.put(normTitle, bucket);
            }
            boolean replaced = false;
            for (int i = 0; i < bucket.size(); i++) {
                if (bucket.get(i).videoId.equals(entry.videoId)) {
                    bucket.set(i, entry);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                bucket.add(entry);
            }
        }

        if (scan.inlineLikeState != STATE_UNKNOWN) {
            likeStateByVideoId.putIfAbsent(entry.videoId, scan.inlineLikeState);
        } else if (isLikedMusicPlaylistId(playlistId) || activePlaylistIsLikedMusic) {
            likeStateByVideoId.putIfAbsent(entry.videoId, STATE_LIKED);
        }

        scheduleVisibleRowRefresh();
    }

    private static void scanElementProto(
            byte[] data,
            int offset,
            int length,
            int depth,
            ElementTrackScan out
    ) {
        if (depth > MAX_PROTO_DEPTH || length <= 0) {
            return;
        }
        ProtoReader reader = new ProtoReader(data, offset, length);
        String field1Str = null;
        int field2Varint = -1;
        int fieldCount = 0;

        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int fieldNumber = tag >>> 3;
            final int wireType = tag & 7;
            fieldCount++;

            if (wireType == WIRETYPE_VARINT) {
                long val = reader.readVarint64();
                if (reader.malformed) {
                    return;
                }
                if (fieldNumber == LIKE_STATUS_ENTITY_STATUS_FIELD && val >= 0 && val <= 2) {
                    field2Varint = (int) val;
                }
            } else if (wireType == WIRETYPE_LENGTH_DELIMITED) {
                int subLen = reader.readLength();
                if (subLen < 0) {
                    return;
                }
                int subOffset = reader.pos;
                reader.pos += subLen;
                if (subLen == 0) {
                    continue;
                }

                if (fieldNumber == COMMAND_WATCH_ENDPOINT_FIELD) {
                    parseWatchEndpointSlice(data, subOffset, subLen, out);
                    continue;
                }
                if (fieldNumber == COMMAND_LIKE_ENDPOINT_FIELD) {
                    parseLikeEndpointSlice(data, subOffset, subLen, out);
                    continue;
                }

                final boolean looksLikeText = isLikelyUtf8Text(data, subOffset, subLen);
                final boolean nestedProto = subLen >= 2
                        && (!looksLikeText || isValidProtobufSlice(data, subOffset, subLen, true));
                if (nestedProto) {
                    scanElementProto(data, subOffset, subLen, depth + 1, out);
                } else if (looksLikeText) {
                    String text = new String(data, subOffset, subLen, StandardCharsets.UTF_8);
                    if (fieldNumber == LIKE_STATUS_ENTITY_KEY_FIELD && field1Str == null) {
                        field1Str = text;
                    }
                    if (out.thumbnailVideoId == null && text.contains("ytimg.com/vi")) {
                        Matcher m = YTIMG_VIDEO_ID_PATTERN.matcher(text);
                        if (m.find()) {
                            out.thumbnailVideoId = m.group(1);
                        }
                    }
                    if (out.displayStrings.size() < 28 && subLen <= 180) {
                        out.displayStrings.add(text);
                    }
                }
            } else if (!reader.skipField(wireType)) {
                return;
            }
        }

        if (reader.malformed) {
            return;
        }

        if (fieldCount >= 2 && fieldCount <= 4 && field1Str != null && field2Varint >= 0) {
            String entityVideoId = extractVideoIdFromLikeEntityKey(field1Str);
            if (entityVideoId != null) {
                final int state = (field2Varint == LIKE_STATUS_LIKE) ? STATE_LIKED : STATE_UNLIKED;
                putLikeState(entityVideoId, state);
                if (entityVideoId.equals(out.videoId)) {
                    out.inlineLikeState = state;
                }
            }
        }
    }

    private static void parseWatchEndpointSlice(
            byte[] data,
            int offset,
            int length,
            ElementTrackScan out
    ) {
        ProtoReader reader = new ProtoReader(data, offset, length);
        String vid = null;
        String plId = null;
        String setVidId = null;
        String params = null;
        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int field = tag >>> 3;
            final int wireType = tag & 7;
            if (wireType == WIRETYPE_LENGTH_DELIMITED) {
                switch (field) {
                    case WATCH_ENDPOINT_VIDEO_ID_FIELD -> vid = reader.readString();
                    case WATCH_ENDPOINT_PLAYLIST_ID_FIELD -> plId = reader.readString();
                    case WATCH_ENDPOINT_PARAMS_FIELD -> params = reader.readString();
                    case WATCH_ENDPOINT_PLAYLIST_SET_VIDEO_ID_FIELD -> setVidId = reader.readString();
                    default -> {
                        if (!reader.skipField(wireType)) {
                            return;
                        }
                    }
                }
                if (reader.malformed) {
                    return;
                }
            } else if (!reader.skipField(wireType)) {
                return;
            }
        }
        if (reader.malformed) {
            return;
        }

        if (vid != null && isValidVideoId(vid)) {
            // Prefer the primary WatchEndpoint that carries a playlistId or playlistSetVideoId.
            if (out.videoId == null || (plId != null && !plId.isEmpty() && (out.playlistId == null || out.playlistId.isEmpty()))) {
                out.videoId = vid;
                out.playlistId = plId;
                out.playlistSetVideoId = setVidId;
                out.watchParams = params;
            }
        }
    }

    private static void parseLikeEndpointSlice(
            byte[] data,
            int offset,
            int length,
            ElementTrackScan out
    ) {
        ProtoReader reader = new ProtoReader(data, offset, length);
        int status = -1;
        String targetVid = null;
        String likeParams = null;
        String removeParams = null;
        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int field = tag >>> 3;
            final int wireType = tag & 7;
            if (field == LIKE_ENDPOINT_STATUS_FIELD && wireType == WIRETYPE_VARINT) {
                status = (int) reader.readVarint64();
            } else if (field == LIKE_ENDPOINT_TARGET_FIELD && wireType == WIRETYPE_LENGTH_DELIMITED) {
                byte[] targetBytes = reader.readBytes();
                if (targetBytes == null) {
                    return;
                }
                targetVid = readStringField(targetBytes, RATING_TARGET_VIDEO_ID_FIELD);
            } else if (field == LIKE_ENDPOINT_LIKE_PARAMS_FIELD && wireType == WIRETYPE_LENGTH_DELIMITED) {
                likeParams = reader.readString();
            } else if (field == LIKE_ENDPOINT_REMOVE_LIKE_PARAMS_FIELD && wireType == WIRETYPE_LENGTH_DELIMITED) {
                removeParams = reader.readString();
            } else if (!reader.skipField(wireType)) {
                return;
            }
            if (reader.malformed) {
                return;
            }
        }
        if (reader.malformed) {
            return;
        }

        if (targetVid != null && isValidVideoId(targetVid)) {
            if (status == LIKE_STATUS_LIKE && likeParams != null && !likeParams.isEmpty()) {
                out.likeParams = likeParams;
            } else if (status == LIKE_STATUS_INDIFFERENT && removeParams != null && !removeParams.isEmpty()) {
                out.removeLikeParams = removeParams;
            }
        }
    }

    private static void parseEntityMutationBytes(byte[] data, int depth) {
        if (depth > 2 || data.length < 4) {
            return;
        }
        ProtoReader reader = new ProtoReader(data, 0, data.length);
        String keyStr = null;
        int statusVal = -1;
        int fieldCount = 0;
        byte[] nestedCandidate = null;

        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int field = tag >>> 3;
            final int wireType = tag & 7;
            fieldCount++;
            if (field == LIKE_STATUS_ENTITY_KEY_FIELD && wireType == WIRETYPE_LENGTH_DELIMITED) {
                byte[] raw = reader.readBytes();
                if (raw == null) {
                    return;
                }
                if (isLikelyUtf8Text(raw, 0, raw.length) && !isValidProtobufSlice(raw, 0, raw.length, true)) {
                    keyStr = new String(raw, StandardCharsets.UTF_8);
                } else if (nestedCandidate == null && raw.length >= 4) {
                    nestedCandidate = raw;
                }
            } else if (field == LIKE_STATUS_ENTITY_STATUS_FIELD && wireType == WIRETYPE_VARINT) {
                long v = reader.readVarint64();
                if (reader.malformed) {
                    return;
                }
                if (v >= LIKE_STATUS_LIKE && v <= LIKE_STATUS_INDIFFERENT) {
                    statusVal = (int) v;
                }
            } else if (wireType == WIRETYPE_LENGTH_DELIMITED && fieldCount == 1 && depth == 0) {
                nestedCandidate = reader.readBytes();
                if (nestedCandidate == null) {
                    return;
                }
            } else if (!reader.skipField(wireType)) {
                return;
            }
        }
        if (reader.malformed) {
            return;
        }

        if (keyStr != null && statusVal >= 0 && fieldCount <= 5) {
            String videoId = extractVideoIdFromLikeEntityKey(keyStr);
            if (videoId != null) {
                putLikeState(videoId, statusVal == LIKE_STATUS_LIKE ? STATE_LIKED : STATE_UNLIKED);
                scheduleVisibleRowRefresh();
                return;
            }
        }
        if (nestedCandidate != null && fieldCount == 1) {
            parseEntityMutationBytes(nestedCandidate, depth + 1);
        }
    }

    /**
     * Builds a serialized YouTube Music Command protobuf containing a LikeEndpoint extension
     * (field 63158558) with explicit proto2 status (LIKE=0 or INDIFFERENT=2) and video target.
     */
    static byte[] buildLikeCommandBytes(
            String videoId,
            boolean like,
            @Nullable String likeParams,
            @Nullable String removeLikeParams
    ) {
        ByteArrayOutputStream target = new ByteArrayOutputStream(16);
        writeLengthDelimited(target, RATING_TARGET_VIDEO_ID_FIELD, videoId.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream likeEndpoint = new ByteArrayOutputStream(48);
        // Always write status explicitly (even LIKE = 0) so proto2 hasStatus() is true.
        writeVarintField(likeEndpoint, LIKE_ENDPOINT_STATUS_FIELD, like ? LIKE_STATUS_LIKE : LIKE_STATUS_INDIFFERENT);
        writeLengthDelimited(likeEndpoint, LIKE_ENDPOINT_TARGET_FIELD, target.toByteArray());

        if (like && likeParams != null && !likeParams.isEmpty()) {
            writeLengthDelimited(likeEndpoint, LIKE_ENDPOINT_LIKE_PARAMS_FIELD, likeParams.getBytes(StandardCharsets.UTF_8));
        } else if (!like && removeLikeParams != null && !removeLikeParams.isEmpty()) {
            writeLengthDelimited(likeEndpoint, LIKE_ENDPOINT_REMOVE_LIKE_PARAMS_FIELD, removeLikeParams.getBytes(StandardCharsets.UTF_8));
        }

        ByteArrayOutputStream command = new ByteArrayOutputStream(64);
        writeLengthDelimited(command, COMMAND_LIKE_ENDPOINT_FIELD, likeEndpoint.toByteArray());
        return command.toByteArray();
    }

    private static void writeVarintField(ByteArrayOutputStream out, int fieldNumber, int value) {
        writeRawVarint(out, ((long) fieldNumber << 3) | WIRETYPE_VARINT);
        writeRawVarint(out, value & 0xFFFFFFFFL);
    }

    private static void writeLengthDelimited(ByteArrayOutputStream out, int fieldNumber, byte[] value) {
        writeRawVarint(out, ((long) fieldNumber << 3) | WIRETYPE_LENGTH_DELIMITED);
        writeRawVarint(out, value.length);
        out.write(value, 0, value.length);
    }

    private static void writeRawVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while ((v & ~0x7FL) != 0L) {
            out.write((int) ((v & 0x7FL) | 0x80L));
            v >>>= 7;
        }
        out.write((int) v);
    }

    @Nullable
    private static String readStringField(byte[] bytes, int targetFieldNumber) {
        ProtoReader reader = new ProtoReader(bytes, 0, bytes.length);
        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int field = tag >>> 3;
            final int wireType = tag & 7;
            if (field == targetFieldNumber && wireType == WIRETYPE_LENGTH_DELIMITED) {
                return reader.readString();
            }
            if (!reader.skipField(wireType)) {
                return null;
            }
        }
        return null;
    }

    /**
     * Extracts an 11-character videoId from a URL-encoded Base64 LikeStatusEntity key.
     * YouTube's entity keys encode a tiny protobuf whose field 1 is the videoId.
     */
    @Nullable
    static String extractVideoIdFromLikeEntityKey(@Nullable String rawKey) {
        if (rawKey == null || rawKey.length() < 16 || rawKey.length() > 96) {
            return null;
        }
        try {
            String decodedStr = rawKey.indexOf('%') >= 0
                    ? URLDecoder.decode(rawKey, "UTF-8")
                    : rawKey;
            byte[] decoded;
            try {
                decoded = Base64.decode(decodedStr, Base64.URL_SAFE | Base64.NO_WRAP);
            } catch (IllegalArgumentException ex) {
                decoded = Base64.decode(decodedStr, Base64.DEFAULT);
            }
            if (decoded == null || decoded.length < 13 || decoded.length > 48) {
                return null;
            }
            String videoId = readStringField(decoded, 1);
            if (videoId != null && isValidVideoId(videoId)) {
                return videoId;
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }

    // =========================================================================
    // Native ComponentHost Binding & Lifecycle
    // =========================================================================

    private static boolean bindRowHost(ComponentHost host, RowHolder holder) {
        if (!host.isAttachedToWindow() || !host.isShown() || !isRowSizedCandidate(host)) {
            holder.deactivate(host);
            return false;
        }

        // Never attach duplicate buttons on nested ComponentHosts within the same song row.
        if (hasAncestorOrDescendantHolder(host)) {
            holder.deactivate(host);
            return false;
        }

        List<String> rowTexts = collectRowTexts(host);
        if (rowTexts.isEmpty()) {
            holder.deactivate(host);
            return false;
        }

        TrackEntry matched = matchTrackForRow(rowTexts);
        if (matched == null) {
            holder.deactivate(host);
            return false;
        }

        final float density = host.getResources().getDisplayMetrics().density;
        final int hostW = host.getWidth();
        final int hostH = host.getHeight();
        final boolean isRtl = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

        final int hitSize = Math.round(BUTTON_HIT_SIZE_DP * density);
        final int iconSize = Math.round(BUTTON_ICON_SIZE_DP * density);
        final int minStartOffset = Math.round(MIN_BUTTON_START_OFFSET_DP * density);

        Rect menuRect = findTrailingMenuRect(host, hostW, hostH, isRtl, density);

        final int left;
        final int centerY;
        if (menuRect != null) {
            centerY = menuRect.centerY();
            left = isRtl ? menuRect.right : (menuRect.left - hitSize);
        } else {
            final int menuReserve = Math.round(DEFAULT_MENU_RESERVE_DP * density);
            centerY = hostH / 2;
            left = isRtl ? menuReserve : (hostW - menuReserve - hitSize);
        }

        if ((!isRtl && left < minStartOffset) || (isRtl && (left + hitSize) > (hostW - minStartOffset))) {
            holder.deactivate(host);
            return false;
        }

        final int top = Math.max(0, Math.min(hostH - hitSize, centerY - (hitSize / 2)));
        final boolean liked = isVideoLiked(matched);

        holder.bind(host, matched, liked, left, top, left + hitSize, top + hitSize, iconSize, density);
        return true;
    }

    private static void refreshAllTrackedHosts() {
        if (trackedHosts.isEmpty()) {
            return;
        }
        List<ComponentHost> hosts = new ArrayList<>(trackedHosts.keySet());
        for (ComponentHost host : hosts) {
            RowHolder holder = trackedHosts.get(host);
            if (holder == null) {
                continue;
            }
            if (!host.isAttachedToWindow()) {
                holder.deactivate(host);
                continue;
            }
            if (holder.active && holder.boundTrack != null) {
                // Fast-path refresh if still the same bound row and page is still a playlist.
                if (isEligiblePlaylistRowContainer(host)) {
                    final boolean liked = isVideoLiked(holder.boundTrack);
                    holder.updateLikedState(liked, false);
                } else {
                    holder.deactivate(host);
                }
            } else if (isEligiblePlaylistRowContainer(host) && isRowSizedCandidate(host)) {
                bindRowHost(host, holder);
            }
        }
    }

    private static void scheduleVisibleRowRefresh() {
        MAIN_HANDLER.post(() -> {
            if (!refreshScheduled) {
                refreshScheduled = true;
                MAIN_HANDLER.postDelayed(REFRESH_VISIBLE_ROWS_RUNNABLE, REFRESH_DEBOUNCE_MS);
            }
        });
    }

    private static boolean isRowSizedCandidate(ComponentHost host) {
        final int w = host.getWidth();
        final int h = host.getHeight();
        if (w <= 0 || h <= 0) {
            return false;
        }
        final float density = host.getResources().getDisplayMetrics().density;
        final int screenW = host.getResources().getDisplayMetrics().widthPixels;
        final int minH = Math.round(MIN_ROW_HEIGHT_DP * density);
        final int maxH = Math.round(MAX_ROW_HEIGHT_DP * density);
        final int minW = Math.round(screenW * MIN_ROW_WIDTH_RATIO);
        return w >= minW && h >= minH && h <= maxH;
    }

    /**
     * Checks that this ComponentHost is an outermost song row inside a vertical list on a playlist
     * screen, and NOT inside the Now Playing player sheet, horizontal carousel, or dialog.
     */
    private static boolean isEligiblePlaylistRowContainer(ComponentHost host) {
        if (!activePageIsPlaylist) {
            return false;
        }
        ViewParent parent = host.getParent();
        boolean insideVerticalList = false;
        int depth = 0;

        while (parent instanceof View parentView && depth < MAX_PARENT_WALK) {
            // If an immediate parent is also a row-sized ComponentHost, let the outer host own it.
            if (parentView instanceof ComponentHost parentHost && isRowSizedCandidate(parentHost)) {
                return false;
            }

            String className = parentView.getClass().getName();
            if (className.contains("RecyclerView")) {
                // Reject horizontal carousels (e.g. "You might also like" horizontal shelves).
                if (parentView.canScrollHorizontally(1) || parentView.canScrollHorizontally(-1)) {
                    return false;
                }
                insideVerticalList = true;
            }

            final int id = parentView.getId();
            if (id != View.NO_ID && (id & 0xFF000000) != 0) {
                try {
                    String entry = parentView.getResources().getResourceEntryName(id);
                    if ("player_page".equals(entry)
                            || "queue_container".equals(entry)
                            || "mini_player".equals(entry)
                            || "design_bottom_sheet".equals(entry)
                            || entry.contains("bottom_sheet")
                            || entry.contains("menu_sheet")
                            || entry.contains("player_overlay")) {
                        return false;
                    }
                } catch (Exception ignored) {
                    // Unresolvable dynamic view ID; continue walking.
                }
            }

            parent = parentView.getParent();
            depth++;
        }

        return insideVerticalList;
    }

    private static boolean hasAncestorOrDescendantHolder(ComponentHost host) {
        ViewParent p = host.getParent();
        int depth = 0;
        while (p instanceof View pv && depth < 4) {
            if (pv instanceof ComponentHost ch) {
                RowHolder h = getHolder(ch);
                if (h != null && h.active) {
                    return true;
                }
            }
            p = pv.getParent();
            depth++;
        }
        return hasActiveDescendantHolder(host, 0);
    }

    private static boolean hasActiveDescendantHolder(ViewGroup group, int depth) {
        if (depth > 3) {
            return false;
        }
        final int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child instanceof ComponentHost ch) {
                RowHolder h = getHolder(ch);
                if (h != null && h.active) {
                    return true;
                }
            }
            if (child instanceof ViewGroup vg && hasActiveDescendantHolder(vg, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> collectRowTexts(ComponentHost host) {
        List<String> out = new ArrayList<>(6);
        collectViewTextsRecursive(host, 0, out);
        if (out.isEmpty()) {
            CharSequence cd = host.getContentDescription();
            if (cd != null && cd.length() > 0) {
                out.add(cd.toString());
            }
        }
        return out;
    }

    private static void collectViewTextsRecursive(View view, int depth, List<String> out) {
        if (depth > MAX_ROW_TEXT_DEPTH || out.size() >= 12) {
            return;
        }
        if (view instanceof ComponentHost ch) {
            TextContent tc = ch.getTextContent();
            if (tc != null) {
                List<CharSequence> items = tc.getTextItems();
                if (items != null) {
                    for (CharSequence cs : items) {
                        if (cs != null) {
                            String s = cs.toString().trim();
                            if (!s.isEmpty()) {
                                out.add(s);
                            }
                        }
                    }
                }
            }
        } else if (view instanceof TextView tv) {
            CharSequence text = tv.getText();
            if (text != null) {
                String s = text.toString().trim();
                if (!s.isEmpty()) {
                    out.add(s);
                }
            }
        }

        if (view instanceof ViewGroup vg) {
            final int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = vg.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE) {
                    collectViewTextsRecursive(child, depth + 1, out);
                }
            }
        }
    }

    @Nullable
    private static Rect findTrailingMenuRect(
            ComponentHost rowHost,
            int rowW,
            int rowH,
            boolean isRtl,
            float density
    ) {
        final int minSize = Math.round(MIN_MENU_BUTTON_SIZE_DP * density);
        final int maxSize = Math.round(MAX_MENU_BUTTON_SIZE_DP * density);
        final int edgeTolerance = Math.round(14f * density);
        return searchMenuChild(rowHost, 0, 0, rowW, rowH, isRtl, minSize, maxSize, edgeTolerance, 0);
    }

    @Nullable
    private static Rect searchMenuChild(
            ViewGroup parent,
            int offsetX,
            int offsetY,
            int rowW,
            int rowH,
            boolean isRtl,
            int minSize,
            int maxSize,
            int edgeTolerance,
            int depth
    ) {
        if (depth > 4) {
            return null;
        }
        Rect best = null;
        final int count = parent.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = parent.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            final int w = child.getWidth();
            final int h = child.getHeight();
            if (w <= 0 || h <= 0) {
                continue;
            }
            final int relL = offsetX + child.getLeft();
            final int relT = offsetY + child.getTop();
            final int relR = relL + w;
            final int relB = relT + h;

            final boolean atTrailingEdge = isRtl
                    ? (relL <= edgeTolerance)
                    : (relR >= rowW - edgeTolerance);

            if (atTrailingEdge && w >= minSize && w <= maxSize && h >= minSize && h <= maxSize) {
                CharSequence cd = child.getContentDescription();
                String cdLower = (cd != null) ? cd.toString().toLowerCase(Locale.US) : "";
                final boolean looksLikeMenu = cdLower.contains("action") || cdLower.contains("menu")
                        || cdLower.contains("more") || cdLower.contains("option")
                        || child.isClickable() || child instanceof ImageView;
                if (looksLikeMenu) {
                    best = new Rect(relL, relT, relR, relB);
                    if (!cdLower.isEmpty()) {
                        return best;
                    }
                }
            }

            if (child instanceof ViewGroup vg) {
                Rect nested = searchMenuChild(
                        vg, relL, relT, rowW, rowH, isRtl, minSize, maxSize, edgeTolerance, depth + 1
                );
                if (nested != null) {
                    return nested;
                }
            }
        }
        return best;
    }

    @Nullable
    private static TrackEntry matchTrackForRow(List<String> rowTexts) {
        String primaryTitle = null;
        StringBuilder subtitleBuilder = new StringBuilder();

        for (String raw : rowTexts) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String lower = trimmed.toLowerCase(Locale.US);
            if (isNonTitleUiString(trimmed, lower)) {
                continue;
            }
            if (primaryTitle == null) {
                primaryTitle = trimmed;
            } else {
                if (subtitleBuilder.length() > 0) {
                    subtitleBuilder.append(' ');
                }
                subtitleBuilder.append(trimmed);
            }
        }

        if (primaryTitle == null) {
            return null;
        }
        String normTitle = normalizeForMatch(primaryTitle);
        if (normTitle.isEmpty()) {
            return null;
        }
        String normSubtitle = normalizeForMatch(subtitleBuilder.toString());

        synchronized (CATALOG_LOCK) {
            List<TrackEntry> candidates = tracksByNormTitle.get(normTitle);
            if (candidates == null || candidates.isEmpty()) {
                return null;
            }
            if (candidates.size() == 1) {
                TrackEntry single = candidates.get(0);
                if (!activePlaylistId.isEmpty() && !single.playlistId.isEmpty()
                        && !single.playlistId.equals(activePlaylistId)) {
                    // Reject stale entries from a different playlist if titles only collide by coincidence.
                    return null;
                }
                return single;
            }

            // Disambiguate duplicate song titles using active playlistId and artist/subtitle overlap.
            TrackEntry best = null;
            int bestScore = -1;
            for (TrackEntry candidate : candidates) {
                int score = 0;
                if (!activePlaylistId.isEmpty() && activePlaylistId.equals(candidate.playlistId)) {
                    score += 100;
                }
                if (!normSubtitle.isEmpty() && !candidate.normSubtitle.isEmpty()) {
                    if (normSubtitle.equals(candidate.normSubtitle)) {
                        score += 50;
                    } else if (normSubtitle.contains(candidate.normSubtitle)
                            || candidate.normSubtitle.contains(normSubtitle)) {
                        score += 25;
                    }
                }
                if (score > bestScore) {
                    bestScore = score;
                    best = candidate;
                }
            }
            return best;
        }
    }

    private static boolean isVideoLiked(TrackEntry track) {
        Integer state = likeStateByVideoId.get(track.videoId);
        if (state != null) {
            return state == STATE_LIKED;
        }
        return activePlaylistIsLikedMusic || isLikedMusicPlaylistId(track.playlistId);
    }

    private static void putLikeState(String videoId, int state) {
        if (likeStateByVideoId.size() > MAX_LIKE_STATE_CACHE_SIZE) {
            likeStateByVideoId.clear();
        }
        likeStateByVideoId.put(videoId, state);
    }

    private static void onLikeButtonTapped(ComponentHost host, RowHolder holder) {
        TrackEntry track = holder.boundTrack;
        if (track == null) {
            return;
        }

        final boolean targetLiked = !isVideoLiked(track);
        putLikeState(track.videoId, targetLiked ? STATE_LIKED : STATE_UNLIKED);

        host.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        holder.updateLikedState(targetLiked, true);
        scheduleVisibleRowRefresh();

        CommandExecutor executor = commandExecutor;
        if (executor == null) {
            Log.w(TAG, "CommandExecutor not captured yet; unable to dispatch LikeEndpoint for " + track.videoId);
            return;
        }

        byte[] commandBytes = buildLikeCommandBytes(
                track.videoId,
                targetLiked,
                track.likeParams,
                track.removeLikeParams
        );
        try {
            executor.patch_playlistLikeExecuteCommand(commandBytes);
        } catch (Exception ex) {
            // Revert optimistic state if CommandResolver throws.
            putLikeState(track.videoId, targetLiked ? STATE_UNLIKED : STATE_LIKED);
            holder.updateLikedState(!targetLiked, false);
            Log.e(TAG, "Failed to dispatch LikeEndpoint command for " + track.videoId, ex);
        }
    }

    @Nullable
    private static RowHolder getHolder(ComponentHost host) {
        Object tag = host.getTag(TAG_ROW_HOLDER);
        return (tag instanceof RowHolder rh) ? rh : null;
    }

    private static void detachIfAttached(ComponentHost host) {
        RowHolder holder = getHolder(host);
        if (holder != null) {
            detachHolder(host, holder);
        }
    }

    private static void detachHolder(ComponentHost host, RowHolder holder) {
        holder.deactivate(host);
        host.setTag(TAG_ROW_HOLDER, null);
        trackedHosts.remove(host);
    }

    // =========================================================================
    // String & Protobuf Utilities
    // =========================================================================

    private static void collectShortUtf8Strings(
            byte[] data,
            int offset,
            int length,
            int depth,
            List<String> out,
            int limit
    ) {
        if (depth > 14 || length <= 0 || out.size() >= limit) {
            return;
        }
        ProtoReader reader = new ProtoReader(data, offset, length);
        int tag;
        while ((tag = reader.readTag()) != 0 && out.size() < limit) {
            final int wireType = tag & 7;
            if (wireType == WIRETYPE_LENGTH_DELIMITED) {
                int subLen = reader.readLength();
                if (subLen < 0) {
                    return;
                }
                int subOffset = reader.pos;
                reader.pos += subLen;
                if (subLen == 0) {
                    continue;
                }
                final boolean looksLikeText = isLikelyUtf8Text(data, subOffset, subLen);
                final boolean nestedProto = subLen >= 2
                        && (!looksLikeText || isValidProtobufSlice(data, subOffset, subLen, true));
                if (nestedProto) {
                    collectShortUtf8Strings(data, subOffset, subLen, depth + 1, out, limit);
                } else if (looksLikeText && subLen <= 120) {
                    out.add(new String(data, subOffset, subLen, StandardCharsets.UTF_8));
                }
            } else if (!reader.skipField(wireType)) {
                return;
            }
        }
    }

    /**
     * Checks whether a byte slice is a structurally valid protobuf message consuming all bytes.
     * When {@code requireControlOrMultiField} is true (for slices that also pass UTF-8 validation),
     * requires a length-delimited field plus either a control byte (such as field-1 tag 0x0A) or
     * multiple fields so plain song titles like "Haha" or "Bo..." are never misclassified as proto.
     */
    static boolean isValidProtobufSlice(
            byte[] data,
            int offset,
            int length,
            boolean requireControlOrMultiField
    ) {
        if (length < 2) {
            return false;
        }
        ProtoReader reader = new ProtoReader(data, offset, length);
        int fieldCount = 0;
        boolean hasLengthDelimited = false;

        int tag;
        while ((tag = reader.readTag()) != 0) {
            final int wireType = tag & 7;
            fieldCount++;
            if (wireType == WIRETYPE_LENGTH_DELIMITED) {
                int subLen = reader.readLength();
                if (subLen < 0) {
                    return false;
                }
                reader.pos += subLen;
                hasLengthDelimited = true;
            } else if (!reader.skipField(wireType)) {
                return false;
            }
        }

        if (reader.malformed || reader.pos != reader.end || fieldCount == 0) {
            return false;
        }

        if (!requireControlOrMultiField) {
            return true;
        }
        if (!hasLengthDelimited) {
            return false;
        }
        if (fieldCount >= 2) {
            return true;
        }
        final int end = offset + length;
        for (int i = offset; i < end; i++) {
            if ((data[i] & 0xFF) < 0x20) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsBytes(byte[] haystack, byte[] needle) {
        final int nLen = needle.length;
        final int max = haystack.length - nLen;
        if (max < 0) {
            return false;
        }
        final byte first = needle[0];
        for (int i = 0; i <= max; i++) {
            if (haystack[i] != first) {
                continue;
            }
            int j = 1;
            while (j < nLen && haystack[i + j] == needle[j]) {
                j++;
            }
            if (j == nLen) {
                return true;
            }
        }
        return false;
    }

    static boolean isLikelyUtf8Text(byte[] data, int offset, int length) {
        if (length <= 0) {
            return false;
        }
        final int end = offset + length;
        int i = offset;
        while (i < end) {
            final int b = data[i] & 0xFF;
            if (b < 0x80) {
                if ((b < 0x20 && b != '\t' && b != '\n' && b != '\r') || b == 0x7F) {
                    return false;
                }
                i++;
            } else if (b >= 0xC2 && b <= 0xDF) {
                if (i + 1 >= end || (data[i + 1] & 0xC0) != 0x80) {
                    return false;
                }
                i += 2;
            } else if (b >= 0xE0 && b <= 0xEF) {
                if (i + 2 >= end) {
                    return false;
                }
                final int b1 = data[i + 1] & 0xFF;
                final int b2 = data[i + 2] & 0xFF;
                if ((b1 & 0xC0) != 0x80 || (b2 & 0xC0) != 0x80) {
                    return false;
                }
                if (b == 0xE0 && b1 < 0xA0) {
                    return false;
                }
                if (b == 0xED && b1 >= 0xA0) {
                    return false;
                }
                i += 3;
            } else if (b >= 0xF0 && b <= 0xF4) {
                if (i + 3 >= end) {
                    return false;
                }
                final int b1 = data[i + 1] & 0xFF;
                final int b2 = data[i + 2] & 0xFF;
                final int b3 = data[i + 3] & 0xFF;
                if ((b1 & 0xC0) != 0x80 || (b2 & 0xC0) != 0x80 || (b3 & 0xC0) != 0x80) {
                    return false;
                }
                if (b == 0xF0 && b1 < 0x90) {
                    return false;
                }
                if (b == 0xF4 && b1 >= 0x90) {
                    return false;
                }
                i += 4;
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * Zero-dependency protobuf wire-format reader operating directly on a byte slice.
     * Avoids relying on obfuscated com.google.protobuf.CodedInputStream in the target APK.
     */
    private static final class ProtoReader {
        final byte[] data;
        int pos;
        final int end;
        boolean malformed;

        ProtoReader(byte[] data, int offset, int length) {
            this.data = data;
            this.pos = Math.max(0, offset);
            this.end = Math.min(data.length, this.pos + Math.max(0, length));
        }

        int readTag() {
            if (malformed || pos >= end) {
                return 0;
            }
            long raw = readVarint64();
            if (malformed || raw <= 0L || raw > 0xFFFFFFFFL) {
                malformed = true;
                return 0;
            }
            int tag = (int) raw;
            int fieldNumber = tag >>> 3;
            int wireType = tag & 7;
            if (fieldNumber < 1 || fieldNumber > MAX_PROTO_FIELD_NUMBER) {
                malformed = true;
                return 0;
            }
            if (wireType != WIRETYPE_VARINT
                    && wireType != WIRETYPE_FIXED64
                    && wireType != WIRETYPE_LENGTH_DELIMITED
                    && wireType != WIRETYPE_FIXED32) {
                malformed = true;
                return 0;
            }
            return tag;
        }

        long readVarint64() {
            long result = 0L;
            int shift = 0;
            while (shift < 64) {
                if (pos >= end) {
                    malformed = true;
                    return 0L;
                }
                int b = data[pos++] & 0xFF;
                result |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) {
                    return result;
                }
                shift += 7;
            }
            malformed = true;
            return 0L;
        }

        int readLength() {
            long len = readVarint64();
            if (malformed || len < 0L || len > (end - pos)) {
                malformed = true;
                return -1;
            }
            return (int) len;
        }

        @Nullable
        byte[] readBytes() {
            int len = readLength();
            if (len < 0) {
                return null;
            }
            byte[] out = new byte[len];
            System.arraycopy(data, pos, out, 0, len);
            pos += len;
            return out;
        }

        @Nullable
        String readString() {
            int len = readLength();
            if (len < 0) {
                return null;
            }
            String out = new String(data, pos, len, StandardCharsets.UTF_8);
            pos += len;
            return out;
        }

        boolean skipField(int wireType) {
            if (malformed) {
                return false;
            }
            switch (wireType) {
                case WIRETYPE_VARINT -> {
                    readVarint64();
                    return !malformed;
                }
                case WIRETYPE_FIXED64 -> {
                    if (end - pos < 8) {
                        malformed = true;
                        return false;
                    }
                    pos += 8;
                    return true;
                }
                case WIRETYPE_LENGTH_DELIMITED -> {
                    int len = readLength();
                    if (len < 0) {
                        return false;
                    }
                    pos += len;
                    return true;
                }
                case WIRETYPE_FIXED32 -> {
                    if (end - pos < 4) {
                        malformed = true;
                        return false;
                    }
                    pos += 4;
                    return true;
                }
                default -> {
                    malformed = true;
                    return false;
                }
            }
        }
    }

    private static boolean isValidVideoId(String value) {
        return value.length() == 11 && VIDEO_ID_PATTERN.matcher(value).matches();
    }

    private static boolean isPlaylistOrAlbumBrowseId(String browseId) {
        return browseId.startsWith("VL")
                || browseId.startsWith("PL")
                || browseId.startsWith("OLAK")
                || browseId.startsWith("RDCLAK")
                || browseId.startsWith("MPRE")
                || "FEmusic_liked_videos".equals(browseId)
                || "LM".equals(browseId);
    }

    private static boolean isNonPlaylistTabBrowseId(String browseId) {
        return "FEmusic_home".equals(browseId)
                || "FEmusic_explore".equals(browseId)
                || "FEmusic_library_landing".equals(browseId)
                || "FEmusic_samples".equals(browseId)
                || "FEmusic_history".equals(browseId);
    }

    private static boolean isLikelyPlaylistId(String value) {
        if (value.length() < 2 || value.length() > 64) {
            return false;
        }
        return "LM".equals(value) || "VLLM".equals(value)
                || value.startsWith("VLPL") || value.startsWith("VLOLAK") || value.startsWith("VLRDCLAK")
                || value.startsWith("PL") || value.startsWith("OLAK") || value.startsWith("RDCLAK");
    }

    private static boolean isLikedMusicPlaylistId(@Nullable String playlistId) {
        return "LM".equals(playlistId) || "VLLM".equals(playlistId)
                || "FEmusic_liked_videos".equals(playlistId) || "LL".equals(playlistId);
    }

    private static String normalizePlaylistId(String id) {
        if (id.startsWith("VL") && id.length() > 2) {
            return id.substring(2);
        }
        if ("FEmusic_liked_videos".equals(id)) {
            return "LM";
        }
        return id;
    }

    private static String normalizeForMatch(String input) {
        return NON_ALNUM_PATTERN.matcher(input.toLowerCase(Locale.ROOT)).replaceAll("");
    }

    private static boolean isNonTitleUiString(String raw, String lower) {
        if (raw.length() == 1 && !Character.isLetterOrDigit(raw.charAt(0))) {
            return true;
        }
        if (DURATION_PATTERN.matcher(raw).matches()) {
            return true;
        }
        if (raw.startsWith("http://") || raw.startsWith("https://") || raw.contains(".e|")
                || raw.endsWith(".eml") || raw.startsWith("music_") || raw.contains("ytimg.com")) {
            return true;
        }
        return lower.equals("e") || lower.equals("explicit") || lower.equals("song")
                || lower.equals("video") || lower.equals("more actions") || lower.equals("action menu")
                || lower.equals("menu") || lower.equals("play") || lower.equals("shuffle")
                || lower.equals("download") || lower.equals("downloaded") || lower.equals("share");
    }

    // =========================================================================
    // Data Models & Per-Row Overlay Drawable
    // =========================================================================

    private static final class ElementTrackScan {
        @Nullable
        String videoId;
        @Nullable
        String thumbnailVideoId;
        @Nullable
        String playlistId;
        @Nullable
        String playlistSetVideoId;
        @Nullable
        String watchParams;
        @Nullable
        String likeParams;
        @Nullable
        String removeLikeParams;
        int inlineLikeState = STATE_UNKNOWN;
        final List<String> displayStrings = new ArrayList<>(12);
    }

    private static final class TrackEntry {
        final String videoId;
        final String playlistId;
        final String title;
        final String normTitle;
        final String normSubtitle;
        @Nullable
        final String likeParams;
        @Nullable
        final String removeLikeParams;

        TrackEntry(
                String videoId,
                String playlistId,
                String title,
                String normTitle,
                String normSubtitle,
                @Nullable String likeParams,
                @Nullable String removeLikeParams
        ) {
            this.videoId = videoId;
            this.playlistId = playlistId;
            this.title = title;
            this.normTitle = normTitle;
            this.normSubtitle = normSubtitle;
            this.likeParams = likeParams;
            this.removeLikeParams = removeLikeParams;
        }
    }

    /**
     * Per-row controller attached via View tag to a playlist song's ComponentHost.
     */
    private static final class RowHolder {
        final int touchSlop;
        @Nullable
        LikeButtonDrawable drawable;
        @Nullable
        TrackEntry boundTrack;
        boolean active;
        boolean deferredRetryPosted;

        private final Rect hitRect = new Rect();
        private boolean trackingPress;
        private float downX;
        private float downY;

        RowHolder(ComponentHost host) {
            Context ctx = host.getContext();
            this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
            host.setTag(TAG_ROW_HOLDER, this);
        }

        void bind(
                ComponentHost host,
                TrackEntry track,
                boolean liked,
                int left,
                int top,
                int right,
                int bottom,
                int iconSize,
                float density
        ) {
            final boolean trackChanged = boundTrack == null || !boundTrack.videoId.equals(track.videoId);
            boundTrack = track;
            hitRect.set(left, top, right, bottom);

            if (drawable == null) {
                drawable = new LikeButtonDrawable(density, iconSize);
            }
            if (!active) {
                host.getOverlay().add(drawable);
                active = true;
            }

            drawable.setBounds(left, top, right, bottom);
            if (trackChanged) {
                drawable.setLikedImmediate(liked);
                trackingPress = false;
                drawable.setPressed(false);
            } else {
                drawable.setLiked(liked, false);
            }
        }

        void updateLikedState(boolean liked, boolean animate) {
            if (drawable != null && active) {
                drawable.setLiked(liked, animate);
            }
        }

        void deactivate(ComponentHost host) {
            trackingPress = false;
            boundTrack = null;
            if (active && drawable != null) {
                drawable.cancelAnimation();
                drawable.setPressed(false);
                host.getOverlay().remove(drawable);
            }
            active = false;
        }

        boolean handleTouchEvent(ComponentHost host, MotionEvent event) {
            final float x = event.getX();
            final float y = event.getY();
            final int action = event.getActionMasked();

            switch (action) {
                case MotionEvent.ACTION_DOWN -> {
                    if (!hitRect.contains(Math.round(x), Math.round(y))) {
                        trackingPress = false;
                        return false;
                    }
                    trackingPress = true;
                    downX = x;
                    downY = y;
                    if (drawable != null) {
                        drawable.setPressed(true);
                    }
                    return true;
                }
                case MotionEvent.ACTION_MOVE -> {
                    if (!trackingPress) {
                        return false;
                    }
                    final float dx = Math.abs(x - downX);
                    final float dy = Math.abs(y - downY);
                    if (dx > touchSlop || dy > touchSlop
                            || !hitRect.contains(Math.round(x), Math.round(y))) {
                        trackingPress = false;
                        if (drawable != null) {
                            drawable.setPressed(false);
                        }
                        return false;
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP -> {
                    if (!trackingPress) {
                        return false;
                    }
                    trackingPress = false;
                    if (drawable != null) {
                        drawable.setPressed(false);
                    }
                    if (hitRect.contains(Math.round(x), Math.round(y))) {
                        onLikeButtonTapped(host, this);
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL -> {
                    if (trackingPress) {
                        trackingPress = false;
                        if (drawable != null) {
                            drawable.setPressed(false);
                        }
                    }
                    return false;
                }
                default -> {
                    return trackingPress;
                }
            }
        }
    }

    /**
     * Lightweight Material thumbs-up Drawable drawn inside the row's own ViewOverlay.
     * Invalidation repaints only this single row, preserving native scroll and transition animations.
     */
    private static final class LikeButtonDrawable extends Drawable {

        private static final int COLOR_LIKED = 0xFFFFFFFF;
        private static final int COLOR_UNLIKED = 0xBFFFFFFF;
        private static final int COLOR_RIPPLE = 0x2EFFFFFF;

        private final float density;
        private final int iconSize;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ripplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path thumbPath = new Path();
        private final Path cuffPath = new Path();
        private final Path scaledThumbPath = new Path();
        private final Path scaledCuffPath = new Path();
        private final Matrix pathMatrix = new Matrix();

        private boolean liked;
        private boolean pressed;
        private int alpha = 255;
        private float animScale = 1f;
        private float animRotationDeg = 0f;
        @Nullable
        private ValueAnimator animator;

        LikeButtonDrawable(float density, int iconSize) {
            this.density = density;
            this.iconSize = iconSize;

            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(COLOR_LIKED);

            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.55f * density);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            strokePaint.setColor(COLOR_UNLIKED);

            ripplePaint.setStyle(Paint.Style.FILL);
            ripplePaint.setColor(COLOR_RIPPLE);

            buildMaterialThumbPaths();
        }

        private void buildMaterialThumbPaths() {
            // 24x24 Material YouTube Music thumbs-up vector geometry.
            // Cuff (left vertical bar): (2, 10) -> (6, 21)
            cuffPath.reset();
            cuffPath.addRoundRect(2.2f, 10.2f, 5.8f, 20.6f, 0.9f, 0.9f, Path.Direction.CW);

            // Hand / thumb body: clean Material thumbs-up silhouette
            thumbPath.reset();
            thumbPath.moveTo(8.2f, 10.0f);
            thumbPath.lineTo(13.2f, 3.6f);
            thumbPath.cubicTo(13.8f, 2.9f, 14.9f, 2.8f, 15.5f, 3.4f);
            thumbPath.cubicTo(16.0f, 3.9f, 16.1f, 4.7f, 15.8f, 5.4f);
            thumbPath.lineTo(14.7f, 9.2f);
            thumbPath.lineTo(19.6f, 9.2f);
            thumbPath.cubicTo(20.9f, 9.2f, 21.8f, 10.3f, 21.5f, 11.6f);
            thumbPath.lineTo(20.0f, 18.6f);
            thumbPath.cubicTo(19.7f, 19.8f, 18.7f, 20.6f, 17.5f, 20.6f);
            thumbPath.lineTo(9.2f, 20.6f);
            thumbPath.cubicTo(8.6f, 20.6f, 8.2f, 20.1f, 8.2f, 19.5f);
            thumbPath.close();
        }

        void setLikedImmediate(boolean newLiked) {
            cancelAnimation();
            liked = newLiked;
            animScale = 1f;
            animRotationDeg = 0f;
            invalidateSelf();
        }

        void setLiked(boolean newLiked, boolean animate) {
            if (liked == newLiked && !animate) {
                return;
            }
            liked = newLiked;
            if (!animate) {
                cancelAnimation();
                animScale = 1f;
                animRotationDeg = 0f;
                invalidateSelf();
                return;
            }
            startBounceAnimation(newLiked);
        }

        void setPressed(boolean newPressed) {
            if (pressed != newPressed) {
                pressed = newPressed;
                invalidateSelf();
            }
        }

        void cancelAnimation() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
        }

        private void startBounceAnimation(boolean liking) {
            cancelAnimation();
            ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(ANIMATION_DURATION_MS);
            va.setInterpolator(new DecelerateInterpolator());
            va.addUpdateListener(a -> {
                final float t = (float) a.getAnimatedValue();
                if (liking) {
                    if (t < 0.35f) {
                        final float p = t / 0.35f;
                        animScale = 1f - 0.16f * p;
                        animRotationDeg = -8f * p;
                    } else if (t < 0.72f) {
                        final float p = (t - 0.35f) / 0.37f;
                        animScale = 0.84f + 0.32f * p;
                        animRotationDeg = -8f + 10f * p;
                    } else {
                        final float p = (t - 0.72f) / 0.28f;
                        animScale = 1.16f - 0.16f * p;
                        animRotationDeg = 2f - 2f * p;
                    }
                } else {
                    final float wave = (float) Math.sin(t * Math.PI);
                    animScale = 1f - 0.14f * wave;
                    animRotationDeg = 0f;
                }
                invalidateSelf();
            });
            animator = va;
            va.start();
        }

        @Override
        protected void onBoundsChange(@NonNull Rect bounds) {
            super.onBoundsChange(bounds);
            final float scale = iconSize / 24f;
            final float dx = bounds.exactCenterX() - (iconSize * 0.5f);
            final float dy = bounds.exactCenterY() - (iconSize * 0.5f);
            pathMatrix.reset();
            pathMatrix.setScale(scale, scale);
            pathMatrix.postTranslate(dx, dy);
            thumbPath.transform(pathMatrix, scaledThumbPath);
            cuffPath.transform(pathMatrix, scaledCuffPath);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            final float cx = bounds.exactCenterX();
            final float cy = bounds.exactCenterY();

            if (pressed) {
                final float radius = Math.min(bounds.width(), bounds.height()) * 0.45f;
                ripplePaint.setAlpha((Color.alpha(COLOR_RIPPLE) * alpha) / 255);
                canvas.drawCircle(cx, cy, radius, ripplePaint);
            }

            canvas.save();
            if (animScale != 1f || animRotationDeg != 0f) {
                canvas.scale(animScale, animScale, cx, cy);
                canvas.rotate(animRotationDeg, cx, cy);
            }

            if (liked) {
                fillPaint.setAlpha((Color.alpha(COLOR_LIKED) * alpha) / 255);
                canvas.drawPath(scaledCuffPath, fillPaint);
                canvas.drawPath(scaledThumbPath, fillPaint);
            } else {
                strokePaint.setAlpha((Color.alpha(COLOR_UNLIKED) * alpha) / 255);
                canvas.drawPath(scaledCuffPath, strokePaint);
                canvas.drawPath(scaledThumbPath, strokePaint);
            }
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Deprecated
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
