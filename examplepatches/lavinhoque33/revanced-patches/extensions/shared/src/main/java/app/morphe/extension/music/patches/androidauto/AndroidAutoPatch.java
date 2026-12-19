/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3341
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-12-03: playlist songs come from the track shelf and its own continuations only.
 * Modified by lavinhoque33, 2026-12-02: For You while projecting, Settings tab, startup Home and tab detection.
 * Modified by lavinhoque33, 2026-11-27
 * Modified by lavinhoque33, 2026-11-26
 * Modified by lavinhoque33, 2026-11-14: browse playlist songs before selecting Play all or a track.
 * Modified by lavinhoque33, 2026-11-13: merge stream copies into account-scoped Android Auto Playlists.
 *
 * Modified by lavinhoque33, 2026-10-24: ported to the RVX fork (fork extension, version check and utility
 * packages; skipped with a warning before YouTube Music 9.15, where the Android Auto classes differ).
 * Modified by lavinhoque33, 2026-11-10: resolve local playback off-main before the native session callback.
 */

package app.morphe.extension.music.patches.androidauto;

import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.BROWSE;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.BROWSE_ID;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.BrowseItem;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.HomePage;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.PLAYLIST_ID;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.WATCH_PLAYLIST;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.homePage;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.isPlayable;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.isUploadedCollection;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoBrowseResponseParser.libraryItems;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoSettingsTab.SETTINGS_MEDIA_ID;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoSettingsTab.isSettingsMediaId;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoTabType.containerType;
import static app.morphe.extension.music.patches.androidauto.ProtoMessage.WIRE_LENGTH_DELIMITED;

import android.content.Context;
import android.content.res.Configuration;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.ByteArrayOutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import app.morphe.extension.music.patches.androidauto.AndroidAutoSearchResponseParser.ResultCategory;
import app.morphe.extension.music.patches.androidauto.AndroidAutoSearchResponseParser.SearchResult;
import app.morphe.extension.music.patches.downloads.AudioFirst;
import app.morphe.extension.music.patches.downloads.AndroidAutoQueue;
import app.morphe.extension.music.patches.downloads.OfflineStreamBrowse;
import app.morphe.extension.music.patches.downloads.PlaybackConnectivity;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Uses YTM's phone browse responses for music recommendations and Library content.
 * Reuses podcast folders from YTM's Android Auto Home response in Home and the Podcasts tab.
 * Phone browse IDs identify server pages; Auto media IDs identify folders or carry playback commands.
 */
@SuppressWarnings("unused")
public final class AndroidAutoPatch {

    public interface PhoneBrowseClient {
        ListenableFuture<PhoneBrowseResponse> patch_requestBrowse(
                String browseId, Executor executor);
        ListenableFuture<PhoneBrowseResponse> patch_requestBrowseContinuation(
                String continuation, Executor executor);
        ListenableFuture<PhoneBrowseResponse> patch_requestLibraryPagination(
                Object paginationCommand, Executor executor);
    }

    /** Re-enters the original callback with an already resolved stock media ID, on the session thread. */
    public interface PlaybackCallback {
        void rvxPlayFromMediaId(String mediaId, @Nullable Bundle extras);
    }

    /**
     * Library's first page contains phone TabRenderer wrappers and their section lists;
     * later pages use {@link #patch_getPaginatedLibraryGrid}.
     */
    public interface PhoneBrowseResponse {
        byte[] patch_responseBytes();
        Iterable<PhoneBrowseTab> patch_getTabs();
        @Nullable GridRenderer patch_getPaginatedLibraryGrid();
    }

    public interface PhoneBrowseTab {
        @Nullable Iterable<?> patch_getSectionContents();
    }

    /** Bridge to YTM's phone Library grid, exposing its items and pagination commands. */
    public interface GridRenderer {
        /**
         * Includes artists and podcasts as well as playlists; filter before returning playlists to Android Auto.
         */
        Iterable<?> patch_getItems();
        /**
         * YTM's pagination commands: NEXT requests the next Library page; RELOAD refreshes the list.
         */
        Iterable<?> patch_getPaginationCommands();
    }

    /** Android Auto's request for the children of a folder media ID. */
    public interface BrowseRequest {
        @Nullable String patch_getRequestedMediaId();

        /**
         * The Android Auto connection for this request, or null if unknown.
         */
        @Nullable Object patch_getBrowserConnection();

        /**
         * Sends items through YTM and {@link AndroidAutoPatch#handleBrowseResult}.
         * YTM may remove items to keep the returned list within its byte limit.
         */
        void patch_deliverBrowseItems(List<MediaBrowserCompat.MediaItem> items);
    }

    /** Calls YTM's browser service to reload an Auto page, such as Albums. */
    public interface FolderReload {
        void patch_reloadFolder(String parentMediaId, Object connection, @Nullable Bundle options);
    }

    /** YTM's browse request handler, which can answer a root request without fetching it again. */
    public interface BrowseCache {
        /** Returns true if YTM sent the cached root tabs or scheduled delivery from the local library. */
        boolean patch_sendCachedRoot(BrowseRequest request);
    }

    /** Added to MediaBrowserCompat.MediaItem to read the extras of its description. */
    public interface MediaItemExtras {
        @Nullable Bundle patch_getExtras();
    }

    public interface PhoneBrowseItem {
        /**
         * Returns a playlist page ID, or null for missing or conflicting IDs.
         * YTM throws for non-page commands; {@link AndroidAutoPatch#collectPlaylistsFromGrid} skips those items.
         */
        @Nullable String patch_getPlaylistBrowseId();
        @Nullable Uri patch_getArtworkUri();
        @Nullable CharSequence patch_getTitle();
        @Nullable CharSequence patch_getSubtitle();
    }

    private static final class PlaylistsFolderLoad {
        // Use the same YTM object throughout pagination, even if MusicBrowserService restarts.
        @Nullable
        private final PhoneBrowseClient phoneBrowseClient;
        private final long loadNumber = browseLoadCounter.incrementAndGet();
        private final FolderDelivery folderDelivery;
        @GuardedBy("this")
        private final List<AndroidAutoPlaylistCatalog.Entry> libraryPlaylists = new ArrayList<>();
        @GuardedBy("this")
        private final Set<String> seenPlaylistBrowseIds = new HashSet<>();
        @GuardedBy("this")
        private boolean deliveryPreparationStarted;
        private final AndroidAutoPlaylistCatalog.Load catalogLoad = AndroidAutoPlaylistFolder.begin();
        private final AndroidAutoDeadline deadline;
        @Nullable
        private volatile ListenableFuture<?> pending;

        private PlaylistsFolderLoad(BrowseRequest request, @Nullable PhoneBrowseClient browseClient) {
            phoneBrowseClient = browseClient;
            folderDelivery = getFolderDelivery(request);
            deadline = AndroidAutoRequestWait.create(true, () -> deliverPlaylists(request, this, "timed out"));
        }

        private synchronized boolean isDeliveryPreparationStarted() {
            return deliveryPreparationStarted;
        }

        private synchronized void addPlaylistIfNew(String browseId, AndroidAutoPlaylistCatalog.Entry playlist) {
            if (deliveryPreparationStarted || !seenPlaylistBrowseIds.add(browseId)) {
                return;
            }
            libraryPlaylists.add(playlist);
        }

        private synchronized int getPlaylistCount() {
            return libraryPlaylists.size();
        }

        /**
         * Allows only one delivery attempt, whether pagination finishes, fails, or times out.
         * @return a copy of the collected playlists, possibly empty; null if delivery preparation already started
         */
        @Nullable
        private synchronized List<AndroidAutoPlaylistCatalog.Entry> takePlaylistsForDelivery() {
            if (deliveryPreparationStarted) return null;
            deliveryPreparationStarted = true;
            return new ArrayList<>(libraryPlaylists);
        }
    }

    /** Prevents older results from replacing newer results for the same folder and Android Auto connection. */
    private static final class FolderDelivery {
        @GuardedBy("this")
        private long lastDeliveredLoadNumber;

        // Keep the check, send, and update together so another load cannot send between them.
        private synchronized void deliver(long loadNumber, Runnable send) {
            // Skip this load only if a newer load has already delivered results.
            if (loadNumber < lastDeliveredLoadNumber) return;
            try {
                send.run();
                // A failed send must not prevent an older load from returning its results.
                lastDeliveredLoadNumber = loadNumber;
            } catch (RuntimeException ex) {
                // Do not retry: YTM may already consider this request answered.
                // Reopening the page starts a new request.
                Logger.printException(() -> "Could not deliver Android Auto results", ex);
            }
        }
    }

    private static FolderDelivery getFolderDelivery(BrowseRequest request) {
        Object connection = request.patch_getBrowserConnection();
        // Without the connection, we cannot identify other loads updating the same Auto page.
        if (connection == null) return new FolderDelivery();
        synchronized (folderDeliveries) {
            return folderDeliveries.computeIfAbsent(connection, ignored -> new HashMap<>())
                    .computeIfAbsent(request.patch_getRequestedMediaId(), ignored -> new FolderDelivery());
        }
    }

    /** Remembers which Auto page (such as Albums) to reload on a connection after Library changes. */
    private record FolderSubscription(WeakReference<FolderReload> browserService,
                                           String parentMediaId, WeakReference<Object> connection) {
        private FolderSubscription(FolderReload browserService,
                                        String parentMediaId, Object connection) {
            this(new WeakReference<>(browserService), parentMediaId, new WeakReference<>(connection));
        }

        private void reload(boolean forceRefresh) {
            FolderReload service = browserService.get();
            Object connectedBrowser = connection.get();
            // Weak references allow the browser service and connection to be released after disconnection.
            if (service == null || connectedBrowser == null) return;
            try {
                Bundle options = null;
                if (forceRefresh) {
                    options = new Bundle();
                    options.putBoolean(FORCE_REFRESH, true);
                }
                service.patch_reloadFolder(parentMediaId, connectedBrowser, options);
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Could not refresh Android Auto folder: " + parentMediaId, ex);
            }
        }
    }

    private static final String PHONE_LIBRARY_BROWSE_ID = "FEmusic_library_landing";
    private static final String EPISODES_FOR_LATER_BROWSE_ID = "VLSE";
    private static final String SPEED_DIAL_BROWSE_ID = "FEmusic_listen_again";

    private static final String ROOT_MEDIA_ID = "com.google.android.projection.gearhead";
    private static final String UPGRADE_PROMPT_MEDIA_ID = "promotion_version_1";
    private static final String DEFAULT_PROMOTION_MEDIA_ID = "__DEFAULT_PROMOTION_ITEM_ID__";
    private static final String IS_PROMOTION = "com.google.android.apps.youtube.music.mediabrowser.IS_PROMOTION";
    private static final Uri CAR_CONNECTION_URI = Uri.parse("content://androidx.car.app.connection");
    private static final String[] CAR_CONNECTION_COLUMNS = { "CarConnectionState" };
    private static final int CONNECTION_TYPE_PROJECTION = 2;
    private static final String PODCASTS_MEDIA_ID = "morphe:aa:podcasts";
    private static final String SPEED_DIAL_MEDIA_ID = "morphe:aa:speed-dial";

    private static final String HOME_SHELF_PREFIX = "morphe-aa-home://section/";
    private static final String PODCAST_COLLECTION_PREFIX = "morphe-aa-podcast://collection/";
    private static final String LIBRARY_PREFIX = "morphe-aa-library://collection/";
    private static final String FORCE_REFRESH = "com.google.android.apps.youtube.music.mediabrowser.force_refresh";

    public static final String PLAYLISTS_TITLE_RESOURCE_STRING
            = ResourceUtils.getString("library_playlists_shelf_title");
    private static final String PODCASTS_TITLE_RESOURCE_NAME = "offline_podcasts_shelf_title";

    private static final int LIBRARY_REFRESH_DELAY_MS = 5_000;
    private static final long ALBUM_LOOKUP_MS = 8_000;
    private static final long SAVED_ALBUM_LOOKUP_MS = 1_100;

    private static final int MAX_COMMAND_BYTES = 16 * 1024;
    static final int MAX_MEDIA_ID_LENGTH = 24 * 1024;
    // Android Auto content style hints.
    private static final String CONTENT_STYLE_SINGLE_ITEM_HINT = "android.media.browse.CONTENT_STYLE_SINGLE_ITEM_HINT";
    private static final String CONTENT_STYLE_BROWSABLE_HINT = "android.media.browse.CONTENT_STYLE_BROWSABLE_HINT";
    private static final String CONTENT_STYLE_PLAYABLE_HINT = "android.media.browse.CONTENT_STYLE_PLAYABLE_HINT";
    private static final String CONTENT_STYLE_GROUP_TITLE_HINT = "android.media.browse.CONTENT_STYLE_GROUP_TITLE_HINT";
    private static final int CONTENT_STYLE_LIST = 1;
    private static final int CONTENT_STYLE_GRID = 2;
    private static final int CONTENT_STYLE_CATEGORY_LIST = 3;

    private enum LibraryFolder {
        LAST_PLAYED("FEmusic_history", "morphe_music_android_auto_last_played", "history"),
        PLAYLISTS(PHONE_LIBRARY_BROWSE_ID, "library_playlists_shelf_title", "playlist"),
        ALBUMS("FEmusic_liked_albums", "library_albums_shelf_title", "album"),
        SONGS("FEmusic_liked_videos", "library_songs_shelf_title", "audio"),
        ARTISTS("FEmusic_library_corpus_track_artists", "library_artists_shelf_title", "person_audio"),
        SUBSCRIPTIONS("FEmusic_library_corpus_artists", "morphe_music_android_auto_subscriptions", "subscriptions"),
        PODCASTS("FEmusic_library_non_music_audio_list", "offline_podcasts_shelf_title", "podcast"),
        UPLOADED_ALBUMS("FEmusic_library_privately_owned_releases", "library_uploads_title", "upload"),
        UPLOADED_SONGS("FEmusic_library_privately_owned_tracks", "library_uploads_title", "upload"),
        UPLOADED_ARTISTS("FEmusic_library_privately_owned_artists", "library_uploads_title", "upload");

        final String browseId;
        final String titleResource;
        final String iconName;

        LibraryFolder(String browseId, String titleResource, String iconName) {
            this.browseId = browseId;
            this.titleResource = titleResource;
            this.iconName = iconName;
        }

        String mediaId() { return LIBRARY_PREFIX + name(); }

        String artworkUri() {
            return outlineIconUri(iconName);
        }

        MediaBrowserCompat.MediaItem mediaItem() {
            Bundle extras = new Bundle();
            boolean uploads = this == UPLOADED_ALBUMS || this == UPLOADED_SONGS || this == UPLOADED_ARTISTS;
            // Show the category itself as a row; the child hints apply after opening it.
            extras.putInt(CONTENT_STYLE_SINGLE_ITEM_HINT, CONTENT_STYLE_LIST);
            extras.putInt(CONTENT_STYLE_BROWSABLE_HINT,
                    this == LAST_PLAYED || uploads ? CONTENT_STYLE_LIST : CONTENT_STYLE_CATEGORY_LIST);
            extras.putInt(CONTENT_STYLE_PLAYABLE_HINT,
                    this == LAST_PLAYED || this == PODCASTS ? CONTENT_STYLE_LIST : CONTENT_STYLE_GRID);
            if (this == LAST_PLAYED) extras.putBoolean("com.google.android.apps.youtube.music.mediabrowser.IS_LAST_PLAYED", true);
            return new MediaBrowserCompat.MediaItem(new MediaDescriptionCompat(
                    mediaId(), ResourceUtils.getString(titleResource), null, null, null,
                    Uri.parse(artworkUri()), extras, null), MediaBrowserCompat.MediaItem.FLAG_BROWSABLE);
        }
    }

    static final Executor BACKGROUND_EXECUTOR = Utils::runOnBackgroundThread;
    static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final AndroidAutoStreamPlayback streamPlayback = new AndroidAutoStreamPlayback(
            BACKGROUND_EXECUTOR, task -> mainHandler.post(task),
            failure -> Logger.printException(() -> "Could not resolve Android Auto downloaded playback", failure));
    // Settings lists by the connections that loaded Android Auto's root folder. Android Auto's media suggestions
    // load the same root on their own connection, so a single slot would lose the connection that browses Settings.
    private static final Map<Object, FolderSubscription> settingsSubscriptions =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Runnable REFRESH_LIBRARY = AndroidAutoPatch::refreshLibrary;

    // A user's playlist can also be named "Playlists"; do not use these title matches for playback.
    private static final Set<String> playlistsTitleMatchMediaIds = ConcurrentHashMap.newKeySet();
    // Give each browse load a number to distinguish earlier requests from later requests.
    private static final AtomicLong browseLoadCounter = new AtomicLong();
    // Remember which load last updated each folder on each Android Auto connection.
    @GuardedBy("itself")
    private static final WeakHashMap<Object, Map<String, FolderDelivery>> folderDeliveries = new WeakHashMap<>();
    // Most recently opened Library folder, podcast show, or Home shelf to refresh after Library changes.
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription librarySubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription playlistsSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription playlistChildrenSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription podcastsSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription homeSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription downloadsSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription downloadsFolderSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription libraryRootSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static FolderSubscription rootSubscription;
    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static String homeMediaId;
    @Nullable
    private static volatile String libraryMediaId;
    @GuardedBy("AndroidAutoPatch.class")
    private static List<MediaBrowserCompat.MediaItem> cachedPodcastFolders = Collections.emptyList();

    @Nullable
    private static volatile PhoneBrowseClient phoneBrowseClient;

    private AndroidAutoPatch() {
    }

    // Phone browse client and Playlists folder identification

    /**
     * Injection point. Save the phone browse client obtained during MusicBrowserService initialization.
     * Clear saved requests and pending refreshes so they cannot use the previous service's connection.
     */
    public static synchronized void setPhoneBrowseClient(PhoneBrowseClient client) {
        streamPlayback.begin();
        OfflineStreamBrowse.onPlaybackRequested();
        phoneBrowseClient = client;
        AndroidAutoPlaylistFolder.monitorConnectivity();
        settingsSubscriptions.clear();
        homeMediaId = null;
        libraryMediaId = null;
        cachedPodcastFolders = Collections.emptyList();
        librarySubscription = null;
        playlistsSubscription = null;
        playlistChildrenSubscription = null;
        podcastsSubscription = null;
        homeSubscription = null;
        downloadsSubscription = null;
        downloadsFolderSubscription = null;
        libraryRootSubscription = null;
        rootSubscription = null;
        mainHandler.removeCallbacks(REFRESH_LIBRARY);
        Logger.printDebug(() -> "Ready to request phone Library contents: " +
                client.getClass().getName());
    }

    /** Injection point. Identify the Playlists folder by its translated title; its ID varies. */
    public static void rememberPlaylistsTitleMatch(@Nullable String mediaId,
                                                   @Nullable CharSequence title) {
        if (title == null || (PLAYLISTS_TITLE_RESOURCE_STRING != null
                && !PLAYLISTS_TITLE_RESOURCE_STRING.contentEquals(title))) return;
        if (mediaId != null) playlistsTitleMatchMediaIds.add(mediaId);
    }

    // Route expanded Home groups and Library requests

    /**
     * Injection point after YTM detaches the result for asynchronous delivery.
     * @return true if the patch will answer the request; false to leave it to YTM.
     */
    public static boolean handleBrowseRequest(BrowseRequest request) {
        try {
            String requestedMediaId = request.patch_getRequestedMediaId();
            if (requestedMediaId == null) return false;
            if (isSettingsMediaId(requestedMediaId)) {
                deliverSettings(request, requestedMediaId);
                return true;
            }
            PlaybackConnectivity.probeUnlessFresh("aa-browse");
            if (requestedMediaId.startsWith(AndroidAutoPlaylistChildren.LIST_PREFIX)) {
                new PlaylistChildrenLoad(request, requestedMediaId).start();
                return true;
            }
            if (ROOT_MEDIA_ID.equals(requestedMediaId) && !PlaybackConnectivity.reachable()) {
                return loadOfflineRoot(request, null);
            }
            if (requestedMediaId.startsWith(AndroidAutoDownloadsData.PREFIX)
                    || requestedMediaId.equals(libraryMediaId)) {
                deliverLocalBrowse(request, requestedMediaId);
                return true;
            }
            if (requestedMediaId.equals(LibraryFolder.PLAYLISTS.mediaId())
                    || playlistsTitleMatchMediaIds.contains(requestedMediaId)) {
                startPlaylists(request);
                return true;
            }
            PhoneBrowseClient browseClient = phoneBrowseClient;
            if (browseClient == null) return false;
            if (requestedMediaId.equals(SPEED_DIAL_MEDIA_ID)) {
                HomeLoad.forSpeedDial(request).start();
                return true;
            }
            if (requestedMediaId.startsWith(HOME_SHELF_PREFIX)) {
                HomeLoad.forShelf(request, requestedMediaId).start();
                return true;
            }
            if (requestedMediaId.startsWith(PODCAST_COLLECTION_PREFIX)
                    || (requestedMediaId.startsWith(LIBRARY_PREFIX)
                            && !requestedMediaId.equals(LibraryFolder.PLAYLISTS.mediaId()))) {
                new LibraryLoad(request, requestedMediaId).start();
                return true;
            }
            return false;
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not handle Android Auto browse request", ex);
            return false;
        }
    }

    private static void startPlaylists(BrowseRequest request) {
        PhoneBrowseClient client = phoneBrowseClient;
        PlaylistsFolderLoad load = new PlaylistsFolderLoad(request, client);
        if (!PlaybackConnectivity.reachable() || client == null) {
            deliverPlaylists(request, load, "offline");
            return;
        }
        try {
            if (load.deadline.start()) requestLibraryPage(request, load, null);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not request YTM Library", ex);
            deliverPlaylists(request, load, "failed");
        }
    }

    static MediaBrowserCompat.MediaItem playlistsFolder() {
        return LibraryFolder.PLAYLISTS.mediaItem();
    }

    private static void deliverLocalBrowse(BrowseRequest request, String requestedId) {
        long loadNumber = browseLoadCounter.incrementAndGet();
        FolderDelivery delivery = getFolderDelivery(request);
        boolean libraryRoot = requestedId.equals(libraryMediaId);
        BACKGROUND_EXECUTOR.execute(() -> {
            List<MediaBrowserCompat.MediaItem> items = new ArrayList<>();
            try {
                if (libraryRoot) {
                    boolean showDownloads = false;
                    try {
                        showDownloads = AndroidAutoDownloadsFolder.enabled()
                                && AndroidAutoDownloadsFolder.hasEntries();
                    } catch (RuntimeException ex) {
                        Logger.printException(() -> "Could not read downloaded playlists for Android Auto Library", ex);
                    }
                    for (LibraryFolder folder : LibraryFolder.values()) {
                        if (folder == LibraryFolder.UPLOADED_ALBUMS || folder == LibraryFolder.UPLOADED_SONGS
                                || folder == LibraryFolder.UPLOADED_ARTISTS) continue;
                        items.add(folder.mediaItem());
                        if (folder == LibraryFolder.PLAYLISTS && showDownloads) {
                            items.add(AndroidAutoDownloadsFolder.folder());
                        }
                    }
                } else {
                    items.addAll(AndroidAutoDownloadsFolder.load(requestedId));
                }
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Could not browse Android Auto downloads: " + requestedId, ex);
            }
            Logger.printDebug(() -> "AA downloads browse id=" + requestedId + " count=" + items.size()
                    + " route=local-database");
            mainHandler.post(() -> delivery.deliver(loadNumber,
                    () -> request.patch_deliverBrowseItems(limitBrowseItems(items))));
        });
    }

    /** The stock signed-out branch otherwise answers every request with an empty list. */
    public static boolean handleSignedOutBrowse(BrowseRequest request) {
        String mediaId = request.patch_getRequestedMediaId();
        if (mediaId == null) return false;
        if (isSettingsMediaId(mediaId)) {
            deliverSettings(request, mediaId);
            return true;
        }
        if (mediaId.startsWith(AndroidAutoPlaylistChildren.LIST_PREFIX)) {
            new PlaylistChildrenLoad(request, mediaId).start();
            return true;
        }
        if (mediaId.equals(LibraryFolder.PLAYLISTS.mediaId())
                || playlistsTitleMatchMediaIds.contains(mediaId)) {
            startPlaylists(request);
            return true;
        }
        if (mediaId.startsWith(AndroidAutoDownloadsData.PREFIX)) {
            deliverLocalBrowse(request, mediaId);
            return true;
        }
        return loadOfflineRoot(request, null);
    }

    /**
     * Injection point before YTM sends an empty or failed root result.
     * The prepared marker prevents another fallback when an empty local snapshot is delivered.
     */
    public static boolean loadOfflineRoot(BrowseRequest request,
            @Nullable List<MediaBrowserCompat.MediaItem> stockItems) {
        String mediaId = request.patch_getRequestedMediaId();
        if (!AndroidAutoDownloadsData.needsRootFallback(ROOT_MEDIA_ID.equals(mediaId),
                stockItems == null ? 0 : stockItems.size(), stockItems instanceof PreparedItems)) return false;

        long loadNumber = browseLoadCounter.incrementAndGet();
        FolderDelivery delivery = getFolderDelivery(request);
        BACKGROUND_EXECUTOR.execute(() -> {
            PreparedItems items = new PreparedItems();
            try {
                if (AndroidAutoPlaylistFolder.hasSnapshot() || !AndroidAutoPlaylistFolder.sources().isEmpty()
                        || AndroidAutoDownloadsFolder.hasEntries()) {
                    items.add(AndroidAutoDownloadsFolder.library());
                }
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Could not read Android Auto offline root", ex);
            }
            Logger.printDebug(() -> "AA downloads browse id=" + mediaId + " count=" + items.size()
                    + " route=offline-root");
            mainHandler.post(() -> delivery.deliver(loadNumber, () -> request.patch_deliverBrowseItems(items)));
        });
        return true;
    }

    // Library > Playlists: native grid loading and pagination

    /**
     * Reads Library responses on background threads and follows pagination until no command remains.
     * The first page and later pages have different response formats and need separate parsers.
     */
    private static void requestLibraryPage(BrowseRequest request,
                                           PlaylistsFolderLoad load,
                                           @Nullable Object paginationCommand) {
        if (load.isDeliveryPreparationStarted()) return;
        PhoneBrowseClient client = load.phoneBrowseClient;
        if (client == null || client != phoneBrowseClient) {
            deliverPlaylists(request, load, "service changed");
            return;
        }

        boolean firstPage = paginationCommand == null;
        var libraryResponseFuture = firstPage
                ? client.patch_requestBrowse(PHONE_LIBRARY_BROWSE_ID, BACKGROUND_EXECUTOR)
                : client.patch_requestLibraryPagination(paginationCommand, BACKGROUND_EXECUTOR);
        load.pending = libraryResponseFuture;
        if (load.isDeliveryPreparationStarted()) {
            libraryResponseFuture.cancel(true);
            return;
        }

        libraryResponseFuture.addListener(() -> {
            if (load.isDeliveryPreparationStarted()) return;

            try {
                PhoneBrowseResponse libraryResponse = libraryResponseFuture.get();
                Object nextPaginationCommand = firstPage
                        ? appendInitialLibraryPlaylists(libraryResponse, load)
                        : appendPaginatedLibraryPlaylists(libraryResponse, load);

                // The timeout may have started returning playlists while this Library response was being read.
                if (load.isDeliveryPreparationStarted()) return;

                if (nextPaginationCommand != null) {
                    load.deadline.answerArrived();
                    requestLibraryPage(request, load, nextPaginationCommand);
                    return;
                }
                deliverPlaylists(request, load, "completed");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                Logger.printException(() -> "YTM Library request interrupted", ex);
                deliverPlaylists(request, load, "interrupted");
            } catch (ExecutionException | RuntimeException ex) {
                Logger.printException(() -> "YTM Library request failed", ex);
                deliverPlaylists(request, load, "failed");
            }
        }, BACKGROUND_EXECUTOR);
    }

    @Nullable
    private static Object appendInitialLibraryPlaylists(PhoneBrowseResponse libraryResponse,
                                                        PlaylistsFolderLoad load) {
        Object paginationCommand = null;
        boolean foundGrid = false;
        for (PhoneBrowseTab tab : libraryResponse.patch_getTabs()) {
            Iterable<?> sectionRenderers = tab.patch_getSectionContents();
            if (sectionRenderers == null) continue;
            for (Object sectionRenderer : sectionRenderers) {
                if (!(sectionRenderer instanceof GridRenderer gridRenderer)) continue;
                foundGrid = true;
                collectPlaylistsFromGrid(gridRenderer, load);
                if (paginationCommand == null) {
                    paginationCommand = firstPaginationCommand(gridRenderer);
                }
            }
        }
        if (!foundGrid) throw new IllegalStateException("Unrecognized initial Library response");

        Logger.printDebug(() -> "Found playlists in phone Library: " + load.getPlaylistCount());
        return paginationCommand;
    }

    @Nullable
    private static Object appendPaginatedLibraryPlaylists(PhoneBrowseResponse libraryResponse,
                                                          PlaylistsFolderLoad load) {
        GridRenderer gridRenderer = libraryResponse.patch_getPaginatedLibraryGrid();
        if (gridRenderer == null) throw new IllegalStateException("Unrecognized Library pagination response");
        collectPlaylistsFromGrid(gridRenderer, load);
        Logger.printDebug(() -> "Found playlists in phone Library: " + load.getPlaylistCount());
        return firstPaginationCommand(gridRenderer);
    }

    /** Unknown metadata aborts publication rather than replacing the last complete catalog with a partial one. */
    private static void collectPlaylistsFromGrid(GridRenderer gridRenderer,
                                                 PlaylistsFolderLoad load) {
        for (Object libraryItem : gridRenderer.patch_getItems()) {
            if (!(libraryItem instanceof PhoneBrowseItem)) continue;
            addLibraryPlaylist((PhoneBrowseItem) libraryItem, load);
        }
    }

    @Nullable
    private static Object firstPaginationCommand(GridRenderer gridRenderer) {
        // TODO: Check whether pagination needs every command when YTM returns more than one.
        Iterator<?> commands = gridRenderer.patch_getPaginationCommands().iterator();
        return commands.hasNext() ? commands.next() : null;
    }

    // Playlist titles and artwork

    /** Injection point. Exclude artists and shows; skip commands that identify different playlists. */
    @Nullable
    public static String resolvePlaylistBrowseId(@Nullable String firstBrowseId,
                                                 @Nullable String secondBrowseId) {
        if (firstBrowseId != null && !firstBrowseId.startsWith("VL")) firstBrowseId = null;
        if (secondBrowseId != null && !secondBrowseId.startsWith("VL")) secondBrowseId = null;
        if (firstBrowseId == null) return secondBrowseId;
        if (secondBrowseId == null || firstBrowseId.equals(secondBrowseId)) return firstBrowseId;
        return null;
    }

    /**
     * Builds playable cards from Library items. YTM's playback command accepts a playlist ID without
     * a song ID, so building a card does not require fetching the playlist's songs.
     */
    private static void addLibraryPlaylist(PhoneBrowseItem libraryItem,
                                           PlaylistsFolderLoad load) {
        String playlistBrowseId;
        try {
            playlistBrowseId = libraryItem.patch_getPlaylistBrowseId();
        } catch (RuntimeException ex) {
            // Native page-command accessors throw for artists, podcasts and other non-page commands.
            return;
        }
        if (playlistBrowseId == null) return;
        // TODO: Verify playlist-ID playback for Episodes for Later (VLSE).
        if (EPISODES_FOR_LATER_BROWSE_ID.equals(playlistBrowseId)) return;

        CharSequence titleText = libraryItem.patch_getTitle();
        String title = titleText == null ? "" : titleText.toString();
        if (title.isEmpty()) throw new IllegalStateException("Playlist title missing from Library");
        Uri artwork = artworkUriOrNull(libraryItem);
        load.addPlaylistIfNew(playlistBrowseId, new AndroidAutoPlaylistCatalog.Entry(
                AndroidAutoPlaylists.canonical(playlistBrowseId), title, subtitleOrEmpty(libraryItem),
                artwork == null ? "" : artwork.toString()));
    }

    private static String subtitleOrEmpty(PhoneBrowseItem libraryItem) {
        try {
            CharSequence subtitle = libraryItem.patch_getSubtitle();
            return subtitle == null ? "" : subtitle.toString();
        } catch (RuntimeException ex) {
            Logger.printInfo(() -> "Could not read playlist subtitle; leaving it blank", ex);
            return "";
        }
    }

    @Nullable
    private static Uri artworkUriOrNull(PhoneBrowseItem libraryItem) {
        try {
            return libraryItem.patch_getArtworkUri();
        } catch (RuntimeException ex) {
            Logger.printInfo(() -> "Could not read playlist artwork; leaving it unset", ex);
            return null;
        }
    }

    // Return playlists to Android Auto

    /** Takes ownership once; only complete pagination publishes, and all failure paths use the previous catalog. */
    private static void deliverPlaylists(BrowseRequest request, PlaylistsFolderLoad load, String logReason) {
        List<AndroidAutoPlaylistCatalog.Entry> collected = load.takePlaylistsForDelivery();
        if (collected == null) return;
        load.deadline.cancel();
        var future = load.pending;
        if (future != null) future.cancel(true);

        BACKGROUND_EXECUTOR.execute(() -> {
            boolean complete = "completed".equals(logReason) && current(load.phoneBrowseClient)
                    && AndroidAutoPlaylistFolder.owns(load.catalogLoad);
            if (complete) AndroidAutoPlaylistFolder.publish(load.catalogLoad, collected);
            List<AndroidAutoPlaylistCatalog.Entry> catalog = complete ? collected : AndroidAutoPlaylistFolder.snapshot();
            List<MediaBrowserCompat.MediaItem> items = playlistItems(catalog);
            mainHandler.post(() -> load.folderDelivery.deliver(load.loadNumber, () -> {
                Logger.printDebug(() -> "YTM Library: " + logReason + "; returning: " + items.size() + " playlists");
                request.patch_deliverBrowseItems(load.phoneBrowseClient == phoneBrowseClient
                        && AndroidAutoPlaylistFolder.owns(load.catalogLoad) ? limitBrowseItems(items) : List.of());
            }));
        });
    }

    private static List<MediaBrowserCompat.MediaItem> playlistItems(List<AndroidAutoPlaylistCatalog.Entry> catalog) {
        try {
            return AndroidAutoPlaylistFolder.items(catalog);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not prepare Android Auto Playlists", ex);
            return List.of();
        }
    }

    /** Complete downloaded pages bypass the phone request; other pages retain the bounded native browse. */
    private static final class PlaylistChildrenLoad extends Load {
        private final String scope = AndroidAutoPlaylistFolder.account();
        private final AndroidAutoPlaylistCatalog.Load owner = AndroidAutoPlaylistFolder.begin();
        private final String sourceId;
        private final AndroidAutoTrackPages pages;
        private volatile LocalPage local;

        private record LocalPage(AndroidAutoPlaylistFolder.LocalTracks snapshot,
                                 AndroidAutoPlaylistChildren.Page page, Set<String> ready,
                                 boolean fullyDownloaded) {
        }

        PlaylistChildrenLoad(BrowseRequest request, String mediaId) {
            super(request, true);
            sourceId = AndroidAutoPlaylistChildren.parseList(mediaId, scope);
            pages = new AndroidAutoTrackPages(sourceId == null ? "" : AndroidAutoPlaylistFolder.nativeId(sourceId));
        }

        @Override void load() {
            if (sourceId == null) {
                finish(List.of());
                return;
            }

            LocalPage saved = loadLocalPage();
            local = saved;
            if (saved.fullyDownloaded() || !PlaybackConnectivity.reachable() || client == null
                    || OfflineStreamBrowse.SONGS.equals(sourceId)) {
                if (takeDelivery()) present(saved.page(), saved, true);
                return;
            }
            loadTracks("");
        }

        private LocalPage loadLocalPage() {
            var snapshot = AndroidAutoPlaylistFolder.localTracks(sourceId);
            var page = AndroidAutoPlaylistFolder.localPage(sourceId, snapshot);
            Set<String> ready = Set.copyOf(snapshot.ready());
            boolean fullyDownloaded = AndroidAutoPlaylistChildren.fullyDownloaded(
                    page.tracks(), ready, snapshot.aliases());
            return new LocalPage(snapshot, page, ready, fullyDownloaded);
        }

        private void loadTracks(String continuation) {
            String browseId = sourceId.startsWith("MPREb_") ? sourceId : "VL" + sourceId;
            requestPage(browseId, continuation, response -> {
                String next = pages.add(response.patch_responseBytes(), !continuation.isEmpty());
                if (next.isEmpty()) {
                    finishTracks(pages.page(), true);
                } else {
                    deadline.answerArrived();
                    loadTracks(next);
                }
            });
        }

        private void finishTracks(@Nullable AndroidAutoPlaylistChildren.Page fetched, boolean complete) {
            if (!takeDelivery()) return;
            BACKGROUND_EXECUTOR.execute(() -> {
                try {
                    LocalPage saved = local;
                    if (saved == null) saved = loadLocalPage();
                    var page = AndroidAutoPlaylistChildren.choose(fetched, complete, saved.page());
                    if (complete && canDeliver()) AndroidAutoPlaylistFolder.publishTracks(owner, scope, sourceId, page);
                    present(page, saved, true);
                } catch (RuntimeException ex) {
                    Logger.printException(() -> "Could not prepare Android Auto playlist songs", ex);
                    deliverFinished(List.of());
                }
            });
        }

        private void present(AndroidAutoPlaylistChildren.Page page, LocalPage saved, boolean allowRebuild) {
            boolean online = PlaybackConnectivity.reachable();
            List<MediaBrowserCompat.MediaItem> items;
            try {
                items = limitBrowseItems(AndroidAutoPlaylistFolder.children(
                        sourceId, page, saved.snapshot(), saved.ready(), online));
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Could not prepare Android Auto playlist songs", ex);
                deliverFinished(List.of());
                return;
            }
            mainHandler.post(() -> {
                if (allowRebuild && canDeliver() && online != PlaybackConnectivity.reachable()) {
                    // Recheck only once: an unstable network must not keep the detached result pending.
                    BACKGROUND_EXECUTOR.execute(() -> present(page, saved, false));
                    return;
                }

                folderDelivery.deliver(loadNumber, () -> deliver(canDeliver() ? items : List.of()));
            });
        }

        @Override void timedOut() { finishTracks(null, false); }

        @Override boolean canDeliver() {
            return client == phoneBrowseClient && scope.equals(AndroidAutoPlaylistFolder.account())
                    && AndroidAutoPlaylistFolder.owns(owner);
        }
    }

    /** Replaced during patching with calls to YTM's playlist command builder and Android Auto media ID encoder. */
    @Nullable
    static String createPlaylistMediaId(String playlistId) {
        return null;
    }

    /** Injection point before stock decodes the media ID. Local queue reads never run on this session callback. */
    @Nullable
    public static String onPlayFromMediaId(PlaybackCallback callback, String mediaId, @Nullable Bundle extras) {
        long request = streamPlayback.begin();
        OfflineStreamBrowse.onPlaybackRequested();
        if (mediaId != null && (mediaId.startsWith(AndroidAutoPlaylists.PREFIX)
                || mediaId.startsWith(AndroidAutoPlaylistChildren.TRACK_PREFIX))) {
            return onPlayPlaylist(callback, mediaId, extras, request);
        }
        AudioFirst.onAndroidAutoStart();
        if (mediaId == null || !mediaId.startsWith(AndroidAutoDownloadsData.PREFIX)) return mediaId;

        var play = AndroidAutoDownloadsData.parsePlayId(mediaId);
        if (play == null || !AndroidAutoDownloadsFolder.deviceFilesEnabled()) {
            Logger.printDebug(() -> "AA downloads play id=" + mediaId + " count=0 route=rejected");
            return mediaId;
        }
        boolean stockBuilder = useStockDownloadedPlaylistBuilder();
        Logger.printDebug(() -> "AA downloads play id=" + mediaId + " count=" + play.count()
                + " index=" + play.index() + " route=" + (stockBuilder ? "stock-builder" : "sideloaded-watch-command"));
        return stockBuilder
                ? createDownloadedPlaylistMediaId(AndroidAutoDownloadsData.playlistUri(play.playlistId()), play.index())
                : encodeCommand(AndroidAutoDownloadsData.playCommand(play));
    }

    @Nullable
    private static String onPlayPlaylist(PlaybackCallback callback, String mediaId, @Nullable Bundle extras,
                                         long request) {
        String scope = AndroidAutoPlaylistFolder.account();
        var selection = AndroidAutoPlaylistChildren.parsePlayback(mediaId, scope);
        if (selection == null) {
            unavailablePlaylist();
            return null;
        }

        streamPlayback.resolve(request, () -> resolvePlaylistPlayback(selection), target -> {
            if (!scope.equals(AndroidAutoPlaylistFolder.account())) return;

            boolean deadForTarget = PlaybackConnectivity.upstreamDead() && target.offlineId() != null;
            boolean online = PlaybackConnectivity.osReachable() && !deadForTarget;
            String targetId = target.atDelivery(online);
            if (targetId == null) {
                unavailablePlaylist();
                return;
            }

            AudioFirst.onAndroidAutoStart();
            var loose = target.loose();
            Bundle playExtras = online && loose != null
                    ? AndroidAutoQueue.prepare(loose.song(), loose.following(), extras, request) : extras;
            callback.rvxPlayFromMediaId(targetId, playExtras);
            if (online && target.offlineId() != null) watchPlaylistStart(callback, target, extras, request, scope);
        });
        return null;
    }

    /**
     * The car's selection went the online way, because nothing says yet that YouTube is unreachable. If that turns
     * out in the next seconds and the selection is still the latest one, the saved queue of the same song or list
     * starts instead. Watched after the start is dispatched, so the navigation it moved on to identifies it; this
     * replaces the watcher the in-app start may have set for the same command.
     */
    private static void watchPlaylistStart(PlaybackCallback callback, AndroidAutoPlaylistChildren.Playback target,
                                           @Nullable Bundle extras, long request, String scope) {
        PlaybackConnectivity.watchStart("aa-play", List.of(),
                () -> streamPlayback.current(request) && scope.equals(AndroidAutoPlaylistFolder.account()),
                () -> {
                    AudioFirst.onAndroidAutoStart();
                    callback.rvxPlayFromMediaId(target.offlineId(), extras);
                });
    }

    private static AndroidAutoPlaylistChildren.Playback resolvePlaylistPlayback(
            AndroidAutoPlaylistChildren.PlaybackSelection selection) {
        String sourceId = selection.row().sourceId();
        String videoId = selection.row().videoId();
        int index = selection.row().index();
        boolean playAll = selection.playAll();
        if (!playAll && AndroidAutoPlaylistChildren.unavailableId(videoId)) {
            return new AndroidAutoPlaylistChildren.Playback(null, null, null);
        }

        var local = AndroidAutoPlaylistFolder.localTracks(sourceId);
        List<String> ready = local.ready();
        int readyIndex = playAll ? (ready.isEmpty() ? -1 : 0) : localReadyIndex(local, videoId, index);
        var offlineRoute = AndroidAutoPlaylistChildren.route(false, playAll, videoId, readyIndex);
        String offlineId = offlineRoute == AndroidAutoPlaylistChildren.Route.LOCAL_QUEUE ? encodeCommand(
                OfflineStreamBrowse.offlineCommand(local.sourceId(), ready.get(readyIndex), readyIndex)) : null;
        if (OfflineStreamBrowse.SONGS.equals(sourceId)) {
            var loose = AndroidAutoPlaylistChildren.looseQueue(ready, readyIndex);
            String onlineId = loose == null ? null
                    : encodeCommand(OfflineStreamBrowse.onlineCommand(loose.song(), "", 0));
            return new AndroidAutoPlaylistChildren.Playback(onlineId, offlineId, loose);
        }

        String playlistId = selection.albumPlaylistId();
        if (playlistId.isEmpty()) playlistId = AndroidAutoPlaylistFolder.nativeId(sourceId);
        if (playlistId.isEmpty()) playlistId = AndroidAutoPlaylistFolder.nativeId(local.sourceId());
        var saved = !playAll || playlistId.isEmpty() ? AndroidAutoPlaylistFolder.savedTrackPage(sourceId) : null;
        if (playlistId.isEmpty() && saved != null) playlistId = saved.playlistId();
        if (playlistId.isEmpty() && sourceId.startsWith("MPREb_") && PlaybackConnectivity.reachable()) {
            // An earlier song-list timeout can leave Play all visible without a resolved native playlist ID.
            playlistId = lookupAlbumPlaylistId(sourceId, offlineId != null);
        }

        String onlineId = playlistId.isEmpty() ? null : onlinePlaylistMediaId(local, saved, playlistId, videoId, index,
                playAll);
        return new AndroidAutoPlaylistChildren.Playback(onlineId, offlineId, null);
    }

    private static String lookupAlbumPlaylistId(String sourceId, boolean hasLocalQueue) {
        PhoneBrowseClient client = phoneBrowseClient;
        if (client == null) return "";

        ListenableFuture<PhoneBrowseResponse> future = null;
        try {
            future = client.patch_requestBrowse(sourceId, BACKGROUND_EXECUTOR);
            // Give the connected route a chance without imposing the full browse deadline on a saved queue.
            long timeout = hasLocalQueue ? SAVED_ALBUM_LOOKUP_MS : ALBUM_LOOKUP_MS;
            var response = future.get(timeout, TimeUnit.MILLISECONDS);
            return AndroidAutoBrowseResponseParser.playlistPage(response.patch_responseBytes()).playlistId();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (TimeoutException ex) {
            Logger.printDebug(() -> "Android Auto album playlist lookup timed out");
        } catch (ExecutionException | RuntimeException ex) {
            Logger.printException(() -> "Could not resolve the Android Auto album playlist", ex);
        } finally {
            if (future != null) future.cancel(true);
        }
        return "";
    }

    private static int localReadyIndex(AndroidAutoPlaylistFolder.LocalTracks local, String videoId, int index) {
        if (local.ready().isEmpty()) return -1;

        Map<String, String> aliases = local.aliases();
        List<String> full = local.tracks().stream().map(OfflineStreamBrowse.Track::videoId)
                .map(id -> aliases.getOrDefault(id, id)).collect(Collectors.toList());
        String songId = aliases.getOrDefault(videoId, videoId);
        return AndroidAutoPlaylistChildren.readyIndex(full, local.ready(), songId, index);
    }

    private static String onlinePlaylistMediaId(AndroidAutoPlaylistFolder.LocalTracks local,
            @Nullable AndroidAutoPlaylistChildren.Page saved, String playlistId, String videoId, int index,
            boolean playAll) {
        if (!playAll) return encodeCommand(onlineTrackCommand(saved, playlistId, videoId, index));
        if (!local.ready().isEmpty()) {
            for (int position = 0; position < local.tracks().size(); position++) {
                String first = local.tracks().get(position).videoId();
                if (AndroidAutoPlaylistChildren.unavailableId(first)) continue;
                if (local.ready().get(0).equals(local.aliases().getOrDefault(first, first))) {
                    // Keep the saved seed and its native index, so this start can recover locally.
                    return encodeCommand(OfflineStreamBrowse.onlineCommand(first, playlistId, position));
                }
                break;
            }
        }
        return createPlaylistMediaId(playlistId);
    }

    private static byte[] onlineTrackCommand(@Nullable AndroidAutoPlaylistChildren.Page saved, String playlistId,
            String videoId, int index) {
        var track = saved == null ? null
                : AndroidAutoPlaylistChildren.selectedTrack(saved.tracks(), videoId, index);
        if (track != null) {
            var watch = new ProtoMessage(track.command()).messageField(AndroidAutoBrowseResponseParser.WATCH);
            if (videoId.equals(watch.stringField(1)) && playlistId.equals(watch.stringField(2))
                    && index == watch.varintField(3)) {
                return track.command();
            }
        }
        return OfflineStreamBrowse.onlineCommand(videoId, playlistId, index);
    }

    /** A toast plus the browse subtitle never sets STATE_ERROR or replaces an unrelated playing session. */
    private static void unavailablePlaylist() {
        Utils.showToastShort(AndroidAutoPlaylistFolder.text("unavailable_offline"));
        onPlaylistsChanged();
    }


    /** Enabled only after the media-session callback fingerprint matches on this app version. */
    static boolean downloadedPlaylistsSupported() {
        return false;
    }

    /** Patch-time diagnostic route; no separate player or URI-only single-track queue. */
    private static boolean useStockDownloadedPlaylistBuilder() {
        return false;
    }

    private static String createDownloadedPlaylistMediaId(String containerUri, int index) {
        throw new UnsupportedOperationException("Android Auto local command builder was not installed");
    }

    private static final int PLAYLIST_SUPPORTED_CONFIG = 96_593_618;
    private static final int PLAYLIST_MUSIC_CONFIG = 96_593_634;
    private static final int PLAYLIST_OPTIONS = 7;
    private static final int PLAYLIST_COLLECTION_OPTIONS = 2;
    // Both option messages encode their value as a field-2 varint.
    private static final byte OPTION_VALUE_TAG = 0x10;
    private static final byte ORDERED_PLAYBACK = 0x02;
    private static final int UPLOADED_COLLECTION = 1;
    private static final int CATALOG_COLLECTION = 2;

    /** Ordered playlist commands for podcasts and uploaded music. */
    static byte[] orderedPlaylistCommand(String playlistId, boolean uploaded) {
        if (playlistId.isEmpty()) return new byte[0];
        // Auto's ordered WatchPlaylist action distinguishes catalog playlists from uploads.
        byte[] playbackOptions = {OPTION_VALUE_TAG, ORDERED_PLAYBACK};
        byte[] collectionOptions = {OPTION_VALUE_TAG, (byte) (uploaded ? UPLOADED_COLLECTION : CATALOG_COLLECTION)};
        byte[] collectionConfig = message(PLAYLIST_COLLECTION_OPTIONS, collectionOptions);
        byte[] musicConfig = message(PLAYLIST_MUSIC_CONFIG, collectionConfig);
        byte[] supportedConfig = message(PLAYLIST_SUPPORTED_CONFIG, musicConfig);
        return message(WATCH_PLAYLIST,
                message(PLAYLIST_ID, playlistId.getBytes(StandardCharsets.UTF_8)),
                message(PLAYLIST_OPTIONS, playbackOptions),
                supportedConfig);
    }

    private static byte[] message(int field, byte[]... values) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int size = 0;
        for (byte[] value : values) size += value.length;
        writeVarint(output, (field << 3) | WIRE_LENGTH_DELIMITED);
        writeVarint(output, size);
        for (byte[] value : values) output.write(value, 0, value.length);
        return output.toByteArray();
    }

    private static void writeVarint(ByteArrayOutputStream output, int value) {
        while ((value & ~0x7F) != 0) {
            output.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        output.write(value);
    }

    /** Injection point. Android Auto can project while the phone remains in its normal UI mode. */
    public static int getAssistantBrowseUiMode(int uiMode) {
        if (uiMode == Configuration.UI_MODE_TYPE_CAR) return uiMode;
        try (Cursor cursor = Utils.getContext().getContentResolver().query(
                CAR_CONNECTION_URI, CAR_CONNECTION_COLUMNS, null, null, null)) {
            if (cursor != null && cursor.moveToFirst() && cursor.getInt(0) == CONNECTION_TYPE_PROJECTION) {
                return Configuration.UI_MODE_TYPE_CAR;
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not read Android Auto connection state", ex);
        }
        return uiMode;
    }

    // Refresh after Library changes

    /** Injection point. Remembers the folder subscriptions that Library changes can refresh. */
    public static synchronized void rememberSubscription(FolderReload browserService,
            @Nullable String parentMediaId, Object connection) {
        if (parentMediaId == null) return;
        if (parentMediaId.equals(LibraryFolder.PLAYLISTS.mediaId())
                || playlistsTitleMatchMediaIds.contains(parentMediaId)) {
            playlistsSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        }
        if (parentMediaId.startsWith(AndroidAutoPlaylistChildren.LIST_PREFIX)) {
            playlistChildrenSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        }
        if (ROOT_MEDIA_ID.equals(parentMediaId)) {
            rootSubscription = new FolderSubscription(browserService, parentMediaId, connection);
            // Android Auto can reopen Settings before the root loads, so remember it when the root starts loading.
            settingsSubscriptions.put(connection,
                    new FolderSubscription(browserService, SETTINGS_MEDIA_ID, connection));
        }
        if (parentMediaId.equals(libraryMediaId) || AndroidAutoDownloadsData.LIBRARY_ID.equals(parentMediaId)) {
            libraryRootSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        } else if (AndroidAutoDownloadsData.ROOT_ID.equals(parentMediaId)) {
            downloadsFolderSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        } else if (parentMediaId.startsWith(AndroidAutoDownloadsData.PREFIX)) {
            downloadsSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        }
        if (parentMediaId.startsWith(LIBRARY_PREFIX)
                || parentMediaId.startsWith(AndroidAutoPlaylistChildren.LIST_PREFIX)
                || parentMediaId.startsWith(PODCAST_COLLECTION_PREFIX)
                || parentMediaId.startsWith(HOME_SHELF_PREFIX)
                || SPEED_DIAL_MEDIA_ID.equals(parentMediaId)
                || playlistsTitleMatchMediaIds.contains(parentMediaId)) {
            librarySubscription = new FolderSubscription(browserService, parentMediaId, connection);
        } else if (PODCASTS_MEDIA_ID.equals(parentMediaId)) {
            podcastsSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        } else if (parentMediaId.equals(homeMediaId)) {
            homeSubscription = new FolderSubscription(browserService, parentMediaId, connection);
        }
    }

    /** Called only after native playlist transactions have completed, including the derived singles playlist. */
    public static void onNativeDownloadsChanged() {
        mainHandler.post(() -> {
            FolderSubscription downloads;
            FolderSubscription downloadsFolder;
            FolderSubscription libraryRoot;
            FolderSubscription root;
            synchronized (AndroidAutoPatch.class) {
                downloads = downloadsSubscription;
                downloadsFolder = downloadsFolderSubscription;
                libraryRoot = libraryRootSubscription;
                root = rootSubscription;
            }
            if (downloads != null) downloads.reload(true);
            if (downloadsFolder != null) downloadsFolder.reload(true);
            if (libraryRoot != null) libraryRoot.reload(true);
            // An initially empty signed-out root has no Library or downloads subscription yet.
            if (downloads == null && downloadsFolder == null && libraryRoot == null && root != null) root.reload(true);
        });
    }

    private static final Runnable REFRESH_PLAYLISTS = () -> {
        FolderSubscription playlists;
        FolderSubscription children;
        synchronized (AndroidAutoPatch.class) {
            playlists = playlistsSubscription;
            children = playlistChildrenSubscription;
        }
        if (playlists != null) playlists.reload(true);
        if (children != null) children.reload(true);
        onNativeDownloadsChanged();
    };

    /** Copy/catalog/connectivity updates are coalesced, without relying on a native device-file transaction. */
    public static void onPlaylistsChanged() {
        mainHandler.removeCallbacks(REFRESH_PLAYLISTS);
        mainHandler.postDelayed(REFRESH_PLAYLISTS, 500);
    }

    /** Injection point. Refresh Android Auto after a successful request changes the Library. */
    public static void onRequestSucceeded(@Nullable String endpoint) {
        if (endpoint == null) return;
        try {
            switch (endpoint) {
                case "browse/edit_playlist":
                case "like/like":
                case "like/removelike":
                case "playlist/create":
                case "playlist/delete":
                case "subscription/subscribe":
                case "subscription/unsubscribe":
                    scheduleLibraryRefresh();
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not schedule Android Auto Library refresh", ex);
        }
    }

    /** Combines completed Library changes into one delayed refresh. */
    private static synchronized void scheduleLibraryRefresh() {
        if (librarySubscription == null && homeSubscription == null) return;
        // Delay the refresh to give updated playlist artwork time to appear.
        mainHandler.removeCallbacks(REFRESH_LIBRARY);
        mainHandler.postDelayed(REFRESH_LIBRARY, LIBRARY_REFRESH_DELAY_MS);
    }

    private static void refreshLibrary() {
        FolderSubscription library;
        FolderSubscription home;
        // Refresh the current connection if Android Auto reconnected during the delay.
        synchronized (AndroidAutoPatch.class) {
            library = librarySubscription;
            home = homeSubscription;
        }
        // Reloading needs YTM's lock; YTM's result delivery needs this class's lock.
        // Reload outside synchronized to avoid the two threads waiting for each other.
        if (library != null) library.reload(false);
        // Force an Android Auto Home refresh to update the Podcasts tab's cached folders.
        if (home != null) home.reload(true);
    }

    // Browse delivery, root tabs, and the Podcasts tab

    private static final int ROOT_FETCH_NOT_STARTED = 0;
    private static final int ROOT_FETCH_IN_PROGRESS = 1;
    private static final int ROOT_REQUEST_QUEUED = -1;

    // Root requests that wait for a root fetch YTM started for an earlier request, keyed by that fetch.
    @GuardedBy("AndroidAutoPatch.class")
    private static final Map<Object, List<Runnable>> waitingForRoot = new WeakHashMap<>();

    /**
     * Injection point. Replaces YTM's check for a root fetch that is already loading for the same client.
     * At startup, Android Auto can open two connections that both request the root tabs.
     * YTM answers the later request with an empty list, so queue it until the fetch finishes.
     *
     * @return {@link #ROOT_REQUEST_QUEUED} if YTM's handler must return,
     *         otherwise whether a root fetch is in progress, like YTM's original check.
     */
    public static synchronized int checkRootFetch(Map<?, ?> fetches, Object client,
            BrowseRequest request, BrowseCache cache) {
        Object fetch = fetches.get(client);
        if (fetch == null) return ROOT_FETCH_NOT_STARTED;
        try {
            if (ROOT_MEDIA_ID.equals(request.patch_getRequestedMediaId())) {
                waitingForRoot.computeIfAbsent(fetch, ignored -> new ArrayList<>()).add(() -> {
                    if (!cache.patch_sendCachedRoot(request)) {
                        request.patch_deliverBrowseItems(Collections.emptyList());
                    }
                });
                return ROOT_REQUEST_QUEUED;
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "checkRootFetch failure", ex);
        }
        return ROOT_FETCH_IN_PROGRESS;
    }

    /**
     * Injection point at the end of YTM's root fetch delivery, which runs after the fetch succeeds or fails.
     * Answers the root requests queued by {@link #checkRootFetch} from YTM's cache.
     */
    public static void finishRootFetch(Object fetch) {
        List<Runnable> waiting;
        synchronized (AndroidAutoPatch.class) {
            waiting = waitingForRoot.remove(fetch);
        }
        if (waiting == null) return;
        // Run outside the lock, because YTM can deliver cached results synchronously.
        for (Runnable sendRoot : waiting) {
            try {
                sendRoot.run();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "finishRootFetch failure", ex);
            }
        }
    }

    /** Injection point. Recognizes media IDs handled by the patch instead of YTM's decoder. */
    public static boolean isCustomMediaId(@Nullable String mediaId) {
        if (mediaId == null) return false;
        return mediaId.equals(PODCASTS_MEDIA_ID)
                || isSettingsMediaId(mediaId)
                || mediaId.equals(SPEED_DIAL_MEDIA_ID)
                || mediaId.startsWith(AndroidAutoDownloadsData.PREFIX)
                || mediaId.startsWith(AndroidAutoPlaylists.PREFIX)
                || mediaId.startsWith(AndroidAutoPlaylistChildren.LIST_PREFIX)
                || mediaId.startsWith(AndroidAutoPlaylistChildren.TRACK_PREFIX)
                || mediaId.startsWith(LIBRARY_PREFIX)
                || mediaId.startsWith(HOME_SHELF_PREFIX)
                || mediaId.startsWith(PODCAST_COLLECTION_PREFIX);
    }

    /**
     * Backports the missing 9.15 size guard to avoid Binder failures that leave Auto loading.
     * Estimates an item limit from newer YTM's 410 KiB budget and the first ten items' average parcel size.
     */
    @Nullable
    public static List<MediaBrowserCompat.MediaItem> limitBrowseItems(
            @Nullable List<MediaBrowserCompat.MediaItem> items) {
        if (items == null || items.size() <= 10) return items;

        int sampleBytes = 0;
        for (int i = 0; i < 10; i++) {
            Parcel parcel = Parcel.obtain();
            try {
                items.get(i).writeToParcel(parcel, 0);
                sampleBytes += parcel.dataSize();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Could not measure Android Auto item", ex);
                sampleBytes += 10;
            } finally {
                parcel.recycle();
            }
        }
        int itemLimit = (410 * 1024) / Math.max(1, sampleBytes / 10);
        return itemLimit < items.size() ? new ArrayList<>(items.subList(0, itemLimit)) : items;
    }

    /**
     * Injection point for Android Auto browse results, including the root tabs and the Podcasts tab.
     * For Home, the injected code passes this method's podcast folders to {@link #loadHome}.
     * {@link HomeLoad} sends its combined {@link PreparedItems} through {@link BrowseRequest#patch_deliverBrowseItems}.
     * On reentry, that marker skips podcast caching and another Home load; size checks and YTM's delivery still run.
     */
    @Nullable
    public static synchronized List<MediaBrowserCompat.MediaItem> handleBrowseResult(
            BrowseRequest request, @Nullable List<MediaBrowserCompat.MediaItem> ytmItems) {
        try {
            String parentMediaId = request.patch_getRequestedMediaId();
            if (ROOT_MEDIA_ID.equals(parentMediaId)) {
                return updateTabs(ytmItems);
            }
            if (PODCASTS_MEDIA_ID.equals(parentMediaId)) {
                return new ArrayList<>(cachedPodcastFolders);
            }
            if (parentMediaId != null && parentMediaId.equals(homeMediaId)
                    && ytmItems != null && !(ytmItems instanceof PreparedItems)) {
                cachePodcastFolders(ytmItems);
                refreshPodcastsAfterHomeLoad();
                // Pass the podcast folders to loadHome(), which starts the phone recommendations request.
                return new ArrayList<>(cachedPodcastFolders);
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "handleBrowseResult failure", ex);
        }
        return ytmItems;
    }

    /**
     * Injection point before YTM delivers Home results to Android Auto.
     * Starts {@link HomeLoad} to combine phone recommendations with YTM's podcast folders.
     *
     * @return true if HomeLoad takes over delivery; false to continue YTM's delivery.
     */
    public static synchronized boolean loadHome(BrowseRequest request,
            @Nullable List<MediaBrowserCompat.MediaItem> nativeItems) {
        try {
            if (phoneBrowseClient == null || homeMediaId == null || nativeItems == null
                    || nativeItems instanceof PreparedItems
                    || !homeMediaId.equals(request.patch_getRequestedMediaId())) return false;
            HomeLoad.forHome(request, nativeItems).start();
            return true;
        } catch (RuntimeException ex) {
            Logger.printException(() -> "loadHome failure", ex);
            return false;
        }
    }

    @Nullable
    @GuardedBy("AndroidAutoPatch.class")
    private static List<MediaBrowserCompat.MediaItem> updateTabs(
            @Nullable List<MediaBrowserCompat.MediaItem> rootTabs) {
        // YTM returns no tabs if the root fetch failed or is still loading.
        // Another connection can still be using the tabs that loaded earlier.
        if (rootTabs == null || rootTabs.isEmpty()) return rootTabs;

        List<MediaBrowserCompat.MediaItem> tabs = new ArrayList<>(rootTabs.size() + 2);
        String homeId = null;
        String libraryId = null;
        int podcastsIndex = -1;
        boolean hasNativePodcasts = false;
        boolean hasContent = false;
        for (MediaBrowserCompat.MediaItem tab : rootTabs) {
            // The tabs were already updated.
            if (SETTINGS_MEDIA_ID.equals(tab.a())) return rootTabs;

            tabs.add(tab);
            if (!isContentFolder(tab)) continue;
            hasContent = true;
            String id = tab.a();
            // Offline, YTM can put Last played between Home and Library, or Podcasts in 9.46.51,
            // so identify the tabs by their type instead of their position.
            switch (containerType(id)) {
                case HOME -> {
                    homeId = id;
                    podcastsIndex = tabs.size();
                }
                case LIBRARY -> libraryId = id;
                case PODCASTS -> hasNativePodcasts = true;
                default -> { }
            }
        }

        // Android Auto can request the same tabs again, such as from a second connection at startup.
        // Keep the folder subscriptions and the cached podcast folders. The offline root has no YTM tabs.
        boolean offlineRoot = rootTabs instanceof PreparedItems;
        if (!offlineRoot && (!Objects.equals(homeId, homeMediaId) || !Objects.equals(libraryId, libraryMediaId))) {
            resetBrowseTabs(homeId, libraryId);
        }
        // Add Podcasts only when YTM supplies Home without a Podcasts tab.
        if (podcastsIndex >= 0 && !hasNativePodcasts) tabs.add(podcastsIndex, podcastsTab());
        if (hasContent) tabs.add(AndroidAutoSettingsTab.settingsTab());
        return tabs;
    }

    @GuardedBy("AndroidAutoPatch.class")
    private static void resetBrowseTabs(@Nullable String homeId, @Nullable String libraryId) {
        Logger.printDebug(() -> "Android Auto Home: " + homeId + " Library: " + libraryId);
        // Do not reuse saved requests or podcast content after the main tabs change.
        homeMediaId = homeId;
        libraryMediaId = libraryId;
        librarySubscription = null;
        playlistsSubscription = null;
        playlistChildrenSubscription = null;
        podcastsSubscription = null;
        homeSubscription = null;
        downloadsSubscription = null;
        downloadsFolderSubscription = null;
        libraryRootSubscription = null;
        cachedPodcastFolders = Collections.emptyList();
        mainHandler.removeCallbacks(REFRESH_LIBRARY);
    }

    private static boolean isContentFolder(MediaBrowserCompat.MediaItem item) {
        if (!item.b()) return false;
        // YTM also marks its upgrade prompt and other promotions as browsable.
        String id = item.a();
        Bundle extras = ((MediaItemExtras) item).patch_getExtras();
        return !UPGRADE_PROMPT_MEDIA_ID.equals(id) && !DEFAULT_PROMOTION_MEDIA_ID.equals(id)
                && (extras == null || !extras.getBoolean(IS_PROMOTION));
    }

    private static MediaBrowserCompat.MediaItem podcastsTab() {
        Bundle podcastsExtras = new Bundle();
        podcastsExtras.putInt(CONTENT_STYLE_BROWSABLE_HINT, CONTENT_STYLE_LIST);
        podcastsExtras.putInt(CONTENT_STYLE_PLAYABLE_HINT, CONTENT_STYLE_LIST);
        podcastsExtras.putBoolean("com.google.android.apps.youtube.music.mediabrowser.IS_RECOMMENDED_PODCASTS", true);
        MediaDescriptionCompat podcastsDescription = new MediaDescriptionCompat(
                PODCASTS_MEDIA_ID,
                ResourceUtils.getString(PODCASTS_TITLE_RESOURCE_NAME),
                null, null, null, Uri.parse(LibraryFolder.PODCASTS.artworkUri()), podcastsExtras, null);
        return new MediaBrowserCompat.MediaItem(podcastsDescription, MediaBrowserCompat.MediaItem.FLAG_BROWSABLE);
    }

    /** Uses this install's package name, so the icons still load when GmsCore support renames the app. */
    static String outlineIconUri(String iconName) {
        return "android.resource://" + Utils.getContext().getPackageName()
                + "/drawable/yt_outline_experimental_" + iconName + "_vd_theme_24";
    }

    /** Settings toggles run on the main thread, like the stock Settings screen. */
    private static void deliverSettings(BrowseRequest request, String mediaId) {
        Utils.runOnMainThread(() -> request.patch_deliverBrowseItems(settingsItems(request, mediaId)));
    }

    private static List<MediaBrowserCompat.MediaItem> settingsItems(BrowseRequest request, String mediaId) {
        try {
            Object connection = request.patch_getBrowserConnection();
            // Settings change the app on the phone, so only a connection that loaded the root can open them.
            FolderSubscription subscription = connection == null ? null : settingsSubscriptions.get(connection);
            if (subscription == null || !(subscription.browserService.get() instanceof Context context)) {
                Logger.printDebug(() -> "AA settings refused: connection has not loaded the root folder");
                return Collections.emptyList();
            }
            return AndroidAutoSettingsTab.open(context, mediaId, connection, () -> subscription.reload(false));
        } catch (RuntimeException | RemoteException ex) {
            Logger.printException(() -> "Could not open Android Auto settings", ex);
        }
        return Collections.emptyList();
    }

    @GuardedBy("AndroidAutoPatch.class")
    private static void refreshPodcastsAfterHomeLoad() {
        FolderSubscription subscription = podcastsSubscription;
        if (subscription == null) return;
        // New Home results can change the podcast folder IDs.
        // Always queue the reload so handleBrowseResult releases its lock first.
        mainHandler.post(() -> {
            synchronized (AndroidAutoPatch.class) {
                // Reloading the main tabs or reconnecting replaces the saved Podcasts request.
                if (podcastsSubscription != subscription) return;
            }
            subscription.reload(false);
        });
    }

    @GuardedBy("AndroidAutoPatch.class")
    private static void cachePodcastFolders(List<MediaBrowserCompat.MediaItem> homeItems) {
        List<MediaBrowserCompat.MediaItem> folders = new ArrayList<>();
        // Some podcast folders have no layout hint; include them if they are browsable.
        for (MediaBrowserCompat.MediaItem item : homeItems) {
            if (isContentFolder(item)) folders.add(item);
        }
        cachedPodcastFolders = folders;
    }

    // Home: recommendations, Speed dial, and expanded groups

    /** Home spans multiple phone responses; both its previews and expanded shelves need pagination. */
    private static final class HomeLoad extends Load {
        private enum Mode { HOME, SHELF, SPEED_DIAL }

        private final Mode mode;
        private final String browseId;
        private final String shelfTitle;
        private final List<MediaBrowserCompat.MediaItem> podcastFolders;
        @GuardedBy("this")
        private final List<BrowseItem> collected = new ArrayList<>();
        private final Set<String> continuations = new HashSet<>();

        private HomeLoad(BrowseRequest request, Mode mode, String shelfTitle,
                         List<MediaBrowserCompat.MediaItem> podcastFolders) {
            // YTM may still answer from its own cache.
            super(request, false);
            this.mode = mode;
            browseId = mode == Mode.SPEED_DIAL ? SPEED_DIAL_BROWSE_ID : "FEmusic_home";
            this.shelfTitle = shelfTitle;
            this.podcastFolders = podcastFolders;
        }

        static HomeLoad forHome(BrowseRequest request, List<MediaBrowserCompat.MediaItem> podcastFolders) {
            return new HomeLoad(request, Mode.HOME, "", new ArrayList<>(podcastFolders));
        }

        static HomeLoad forShelf(BrowseRequest request, String mediaId) {
            // An expanded shelf's media ID contains its title. Fetch phone Home again and select that shelf.
            String shelfTitle = Uri.decode(mediaId.substring(HOME_SHELF_PREFIX.length()));
            return new HomeLoad(request, Mode.SHELF, shelfTitle, Collections.emptyList());
        }

        static HomeLoad forSpeedDial(BrowseRequest request) {
            return new HomeLoad(request, Mode.SPEED_DIAL, "", Collections.emptyList());
        }

        @Override void load() { requestPage(""); }

        private void requestPage(String continuation) {
            requestPage(browseId, continuation, response -> {
                HomePage page = homePage(response.patch_responseBytes());
                synchronized (this) {
                    if (finished.get()) return;
                    collected.addAll(page.items());
                }
                if (page.continuation().isEmpty() || !continuations.add(page.continuation())) {
                    finishCollected();
                } else {
                    deadline.answerArrived();
                    requestPage(page.continuation());
                }
            });
        }

        private void finishCollected() {
            if (!takeDelivery()) return;

            List<BrowseItem> snapshot;
            synchronized (this) {
                snapshot = new ArrayList<>(collected);
            }

            if (mainHandler.getLooper().isCurrentThread()) {
                BACKGROUND_EXECUTOR.execute(() -> deliverCollected(snapshot));
            } else {
                deliverCollected(snapshot);
            }
        }

        private void deliverCollected(List<BrowseItem> snapshot) {
            try {
                deliverFinished(convert(snapshot));
            } catch (Exception ex) {
                Logger.printException(() -> "Could not convert Android Auto Home items", ex);
                deliverFinished(Collections.emptyList());
            }
        }

        // If a later page fails or times out, return the shelves collected so far.
        @Override void timedOut() { finishCollected(); }

        private List<MediaBrowserCompat.MediaItem> convert(List<BrowseItem> items) {
            return switch (mode) {
                case HOME -> homeMediaItems(items);
                case SHELF -> {
                    items.removeIf(item -> !shelfTitle.equals(item.shelfTitle()));
                    yield homePlayableItems(items, CONTENT_STYLE_GRID);
                }
                case SPEED_DIAL -> homePlayableItems(items, CONTENT_STYLE_LIST);
            };
        }

        @Override void deliver(List<MediaBrowserCompat.MediaItem> items) {
            if (mode != Mode.HOME) {
                super.deliver(items);
                return;
            }
            PreparedItems home = new PreparedItems();
            if (current(client)) {
                home.addAll(items);
                // Phone music recommendations and Auto podcast folders have no shared ranking; keep each source's order.
                home.addAll(podcastFolders);
            }
            request.patch_deliverBrowseItems(home);
        }
    }

    private static PreparedItems homeMediaItems(List<BrowseItem> phoneItems) {
        PreparedItems homeItems = new PreparedItems(CONTENT_STYLE_GRID);
        Map<String, List<BrowseItem>> shelves = new LinkedHashMap<>();
        for (var item : phoneItems) shelves.computeIfAbsent(item.shelfTitle(), ignored -> new ArrayList<>()).add(item);
        for (var shelf : shelves.entrySet()) {
            String shelfTitle = shelf.getKey();
            List<BrowseItem> shelfItems = shelf.getValue();
            if (shelfTitle.isEmpty()) {
                homeItems.addAll(homePlayableItems(shelfItems, CONTENT_STYLE_GRID));
                continue;
            }
            boolean speedDial = SPEED_DIAL_BROWSE_ID.equals(shelfItems.get(0).shelfBrowseId());
            String shelfMediaId = speedDial ? SPEED_DIAL_MEDIA_ID : HOME_SHELF_PREFIX + Uri.encode(shelfTitle);
            Bundle extras = new Bundle();
            extras.putInt(CONTENT_STYLE_SINGLE_ITEM_HINT, CONTENT_STYLE_LIST);
            extras.putInt(CONTENT_STYLE_BROWSABLE_HINT, CONTENT_STYLE_LIST);
            extras.putInt(CONTENT_STYLE_PLAYABLE_HINT, speedDial ? CONTENT_STYLE_LIST : CONTENT_STYLE_GRID);
            homeItems.add(new MediaBrowserCompat.MediaItem(new MediaDescriptionCompat(
                    shelfMediaId, shelfTitle, null, null, null, null, extras, null),
                    MediaBrowserCompat.MediaItem.FLAG_BROWSABLE));
            // Keep recommendations playable from Android Auto Home without opening each shelf.
            var preview = homePlayableItems(shelfItems, CONTENT_STYLE_GRID);
            homeItems.addAll(preview.subList(0, Math.min(3, preview.size())));
        }
        return homeItems;
    }

    private static PreparedItems homePlayableItems(List<BrowseItem> phoneItems, int playableStyle) {
        return playableItems(phoneItems, playableStyle, false);
    }

    // Library: categories (including Last played), uploads, and episodes from saved podcast shows

    private static final class LibraryLoad extends Load {
        final String mediaId;

        LibraryLoad(BrowseRequest request, String mediaId) {
            super(request, false);
            this.mediaId = mediaId;
        }

        @Override void load() {
            boolean podcastPage = mediaId.startsWith(PODCAST_COLLECTION_PREFIX);
            LibraryFolder folder = podcastPage ? null : LibraryFolder.valueOf(mediaId.substring(LIBRARY_PREFIX.length()));
            String browseId = podcastPage ? Uri.decode(mediaId.substring(PODCAST_COLLECTION_PREFIX.length())) : folder.browseId;
            requestPage(browseId, "", response -> {
                var phoneItems = libraryItems(response.patch_responseBytes());
                finish(podcastPage ? playableItems(phoneItems, CONTENT_STYLE_LIST) : libraryMediaItems(folder, phoneItems));
            });
        }
    }

    private static PreparedItems libraryMediaItems(LibraryFolder folder,
                                                   List<BrowseItem> phoneItems) {
        if (folder == LibraryFolder.PODCASTS) return podcastFolders(phoneItems);
        PreparedItems items = new PreparedItems(folder == LibraryFolder.LAST_PLAYED ? CONTENT_STYLE_LIST : CONTENT_STYLE_GRID);
        LibraryFolder uploads = switch (folder) {
            case ALBUMS -> LibraryFolder.UPLOADED_ALBUMS;
            case SONGS -> LibraryFolder.UPLOADED_SONGS;
            case ARTISTS -> LibraryFolder.UPLOADED_ARTISTS;
            default -> null;
        };
        if (uploads != null) items.add(uploads.mediaItem());
        items.addAll(playableItems(phoneItems, items.playableStyle));
        return items;
    }

    private static PreparedItems podcastFolders(List<BrowseItem> phoneItems) {
        PreparedItems folders = new PreparedItems(CONTENT_STYLE_LIST);
        Set<String> seenBrowseIds = new HashSet<>();
        for (var item : phoneItems) {
            String browseId = new ProtoMessage(item.tapCommandBytes())
                    .messageField(BROWSE).stringField(BROWSE_ID);
            if (browseId.isEmpty() || !seenBrowseIds.add(browseId)) continue;
            // Phone show IDs return empty pages through Auto's loader. Request their phone episode lists instead.
            folders.add(PODCAST_COLLECTION_PREFIX + Uri.encode(browseId),
                    item.title(), item.subtitle(), item.artworkUrl(), false);
        }
        return folders;
    }

    // Shared media items and playback commands

    /** Converted Auto results; delivery hooks recognize this type to avoid starting another load. */
    static final class PreparedItems extends ArrayList<MediaBrowserCompat.MediaItem> {
        final int playableStyle;

        PreparedItems() { this(CONTENT_STYLE_LIST); }
        PreparedItems(int playableStyle) { this.playableStyle = playableStyle; }

        void add(String mediaId, String title, String subtitle, String artworkUrl, boolean playable) {
            add(mediaId, title, subtitle, artworkUrl, playable, "");
        }

        void add(String mediaId, String title, String subtitle, String artworkUrl, boolean playable, String groupTitle) {
            if (mediaId.length() > MAX_MEDIA_ID_LENGTH) return;
            add(new MediaDescriptionCompat(mediaId, title, subtitle, null, null,
                    artworkUrl.isEmpty() ? null : Uri.parse(artworkUrl), extras(playable, groupTitle), null), playable);
        }

        Bundle extras(boolean playable, String groupTitle) {
            Bundle extras = new Bundle();
            extras.putInt(CONTENT_STYLE_SINGLE_ITEM_HINT, playable ? playableStyle : CONTENT_STYLE_LIST);
            if (!groupTitle.isEmpty()) extras.putString(CONTENT_STYLE_GROUP_TITLE_HINT, groupTitle);
            return extras;
        }

        void add(MediaDescriptionCompat description, boolean playable) {
            int flags = playable ? MediaBrowserCompat.MediaItem.FLAG_PLAYABLE
                    : MediaBrowserCompat.MediaItem.FLAG_BROWSABLE;
            add(new MediaBrowserCompat.MediaItem(description, flags));
        }
    }

    private static PreparedItems playableItems(List<BrowseItem> phoneItems,
                                              int playableStyle) {
        return playableItems(phoneItems, playableStyle, true);
    }

    private static PreparedItems playableItems(List<BrowseItem> phoneItems,
                                              int playableStyle, boolean showShelfTitles) {
        PreparedItems items = new PreparedItems(playableStyle);
        Set<String> seenMediaIds = new HashSet<>();
        for (BrowseItem item : phoneItems) {
            byte[] playCommandBytes = item.tapStartsPlayback() ? item.tapCommandBytes() : item.playCommandBytes();
            boolean preserveCommand = item.tapStartsPlayback();
            String browseId = new ProtoMessage(item.tapCommandBytes())
                    .messageField(BROWSE).stringField(BROWSE_ID);
            if (isUploadedCollection(browseId) && playCommandBytes.length <= MAX_COMMAND_BYTES) {
                String playlistId = new ProtoMessage(playCommandBytes).messageField(WATCH_PLAYLIST).stringField(PLAYLIST_ID);
                if (!playlistId.isEmpty()) {
                    playCommandBytes = orderedPlaylistCommand(playlistId, true);
                    preserveCommand = true;
                }
            }
            String mediaId = playbackMediaId(playCommandBytes, preserveCommand);
            if (mediaId == null || !seenMediaIds.add(mediaId)) continue;
            items.add(mediaId, item.title(), item.subtitle(), item.artworkUrl(), true, showShelfTitles ? item.shelfTitle() : "");
        }
        return items;
    }

    /** @return the Auto media ID that plays this command, or null if the command cannot be played. */
    @Nullable
    private static String playbackMediaId(byte[] playCommandBytes, boolean preserveCommand) {
        if (playCommandBytes.length > MAX_COMMAND_BYTES) return null;
        var playCommand = new ProtoMessage(playCommandBytes);
        if (!isPlayable(playCommand)) return null;
        String playlistId = playCommand.messageField(WATCH_PLAYLIST).stringField(PLAYLIST_ID);
        // A menu's playlist action may shuffle; use ordered playback for albums and playlists.
        // Preserve YTM's "Start radio" action, which plays a generated mix.
        if (!preserveCommand && !playlistId.isEmpty() && !playlistId.startsWith("RD")) {
            return createPlaylistMediaId(playlistId);
        }
        return encodeCommand(playCommandBytes);
    }

    /** Replaced during patching with YTM's command parser and Android Auto media ID encoder. */
    private static String encodeCommand(byte[] command) {
        throw new UnsupportedOperationException("Android Auto command bridge was not installed");
    }

    // Request timeouts and cancellation

    private static boolean current(@Nullable PhoneBrowseClient client) {
        return client != null && client == phoneBrowseClient;
    }

    /** Each load owns its pending request and completes once, including when it times out. */
    abstract static class Load {
        final BrowseRequest request;
        @Nullable
        final PhoneBrowseClient client;
        final long loadNumber = browseLoadCounter.incrementAndGet();
        final FolderDelivery folderDelivery;
        final AtomicBoolean finished = new AtomicBoolean();
        @Nullable
        volatile ListenableFuture<?> pending;
        final AndroidAutoDeadline deadline;

        Load(BrowseRequest request, boolean needsNetwork) {
            this.request = request;
            client = phoneBrowseClient;
            folderDelivery = getFolderDelivery(request);
            deadline = AndroidAutoRequestWait.create(needsNetwork, this::timedOut);
        }

        final void start() {
            BACKGROUND_EXECUTOR.execute(() -> {
                try { load(); }
                catch (Exception ex) {
                    Logger.printException(() -> "Could not load Android Auto content", ex);
                    timedOut();
                }
            });
        }

        abstract void load();

        final void requestPage(String browseId, String continuation, Consumer<PhoneBrowseResponse> receive) {
            if (finished.get()) return;
            try {
                if (!current(client)) {
                    timedOut();
                    return;
                }
                // Local playlist pages never enter this path and do not start a timer or watch the network.
                if (continuation.isEmpty() && !deadline.start()) return;

                var future = continuation.isEmpty()
                        ? client.patch_requestBrowse(browseId, BACKGROUND_EXECUTOR)
                        : client.patch_requestBrowseContinuation(continuation, BACKGROUND_EXECUTOR);
                pending = future;
                if (finished.get()) {
                    future.cancel(true);
                    return;
                }

                future.addListener(() -> {
                    if (finished.get()) return;
                    try {
                        PhoneBrowseResponse response = future.get();
                        receive.accept(response);
                    } catch (Exception ex) {
                        Logger.printException(() -> "Could not read Android Auto page", ex);
                        timedOut();
                    }
                }, BACKGROUND_EXECUTOR);
            } catch (Exception ex) {
                Logger.printException(() -> "Could not request Android Auto page", ex);
                timedOut();
            }
        }

        void finish(List<MediaBrowserCompat.MediaItem> items) {
            if (takeDelivery()) deliverFinished(items);
        }

        final boolean takeDelivery() {
            if (!finished.compareAndSet(false, true)) return false;
            deadline.cancel();
            var future = pending;
            if (future != null) future.cancel(true);
            return true;
        }

        final void deliverFinished(List<MediaBrowserCompat.MediaItem> items) {
            mainHandler.post(() -> folderDelivery.deliver(loadNumber,
                    () -> deliver(canDeliver() ? items : Collections.emptyList())));
        }

        boolean canDeliver() { return current(client); }
        void timedOut() { finish(Collections.emptyList()); }
        void deliver(List<MediaBrowserCompat.MediaItem> items) {
            request.patch_deliverBrowseItems(items);
        }
    }

    // Search results

    static List<MediaBrowserCompat.MediaItem> createPlayableSearchResults(List<SearchResult> results) {
        PreparedItems playableResults = new PreparedItems(CONTENT_STYLE_LIST);
        Map<ResultCategory, List<SearchResult>> resultsByCategory = new LinkedHashMap<>();
        // Order categories by their first result; keep each category together so Auto shows one heading.
        for (var result : results) {
            resultsByCategory
                    .computeIfAbsent(result.category(), ignored -> new ArrayList<>())
                    .add(result);
        }
        Set<String> seenMediaIds = new HashSet<>();
        for (var categoryResults : resultsByCategory.values()) {
            for (var searchResult : categoryResults) {
                String mediaId = playbackMediaId(searchResult.playCommandBytes(),
                        searchResult.preservePlaybackCommand());
                if (mediaId == null || !seenMediaIds.add(mediaId)) continue;
                playableResults.add(mediaId, searchResult.title(), searchResult.subtitle(), searchResult.artworkUrl(),
                        true, ResourceUtils.getString(searchResult.category().titleResource));
            }
        }
        return playableResults;
    }

}
