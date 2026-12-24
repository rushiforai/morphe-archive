/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5082
 * https://github.com/MorpheApp/morphe-patches/pull/5858
 * https://github.com/MorpheApp/morphe-patches/pull/6001
 * https://github.com/MorpheApp/morphe-patches/pull/6024
 * https://github.com/MorpheApp/morphe-patches/pull/6651
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.animatedartwork;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.music.patches.downloads.StreamSwap;
import app.morphe.extension.music.patches.lyrics.requests.SpotifyProvider;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Shows Spotify Canvas or a Yandex Music video shot as the background of the player,
 * or the animated album artwork of Apple Music over the player artwork.
 */
@SuppressWarnings("unused")
public final class AnimatedArtworkPatch {

    /**
     * After the preferred source, the others are tried in this order.
     * Yandex Music is last, as it blocks the search in some countries.
     */
    public enum ArtworkSource {
        SPOTIFY_CANVAS("_spotify"),
        APPLE_MUSIC(""),
        YANDEX_MUSIC("_yandex");

        /**
         * Added to the song id for the cached file and the variant preference.
         * Empty for Apple Music, which was the only source in earlier versions.
         */
        final String songIdSuffix;

        ArtworkSource(String songIdSuffix) {
            this.songIdSuffix = songIdSuffix;
        }

        boolean isEnabled() {
            return switch (this) {
                case SPOTIFY_CANVAS -> Settings.SPOTIFY_CANVAS.get();
                case APPLE_MUSIC -> Settings.APPLE_MUSIC_ARTWORK.get();
                case YANDEX_MUSIC -> Settings.YANDEX_MUSIC_VIDEO_SHOT.get();
            };
        }

        /**
         * If the artwork is a portrait video shown as the background of the player,
         * instead of a square artwork over the player artwork.
         */
        boolean isPlayerBackground() {
            return this != APPLE_MUSIC;
        }
    }

    private static final boolean ENABLED = Settings.SPOTIFY_CANVAS.get()
            || Settings.APPLE_MUSIC_ARTWORK.get()
            || Settings.YANDEX_MUSIC_VIDEO_SHOT.get();

    /**
     * Shows all artwork as the player background, and hides the player controls while it plays.
     */
    static final boolean FULLSCREEN_PLAYER = ENABLED && Settings.FULLSCREEN_ANIMATED_PLAYER.get();

    /**
     * Apple Music artwork is square, and mostly cut off when it is shown as the player background.
     */
    private static final boolean FULLSCREEN_EXCLUDE_APPLE_ARTWORK =
            FULLSCREEN_PLAYER && Settings.FULLSCREEN_EXCLUDE_APPLE_ARTWORK.get();

    /**
     * @return If the artwork of the source is shown as the background of the full-screen player.
     */
    private static boolean isFullscreenPlayer(ArtworkSource source) {
        return FULLSCREEN_PLAYER && !(FULLSCREEN_EXCLUDE_APPLE_ARTWORK && source == ArtworkSource.APPLE_MUSIC);
    }

    private static final boolean GLASS_ACTION_BUTTONS = Settings.GLASS_ACTION_BUTTONS.get();

    private static final String CACHE_FOLDER_NAME = "apple_music_artwork";
    private static final int MAX_CACHED_ARTWORKS = 40;

    /**
     * Index of the stream variant used for each song and source, after a variant failed to play.
     */
    private static final String VARIANT_PREFERENCES_NAME = "apple_music_artwork";

    /**
     * Searches and downloads one artwork at a time.
     */
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    private record Song(ArtworkTrackIdentity identity, long durationMs) {
        @NonNull
        @Override
        public String toString() {
            return identity.title() + " | " + identity.artist();
        }
    }

    private record PendingMetadata(String videoId, MediaMetadata metadata) {}

    static {
        if (ENABLED) VideoInformation.addVideoIdListener(AnimatedArtworkPatch::onVideoIdChanged);
    }

    /**
     * Song that is played. Set on the main thread.
     */
    @Nullable
    private static volatile Song currentSong;

    /**
     * If no music is loaded, such as after the player is closed. The artwork keeps playing
     * while the music is paused.
     */
    private static volatile boolean musicStopped;

    // Full-screen player only.

    /**
     * Cover of the current song, or null if the metadata has none.
     */
    @Nullable
    private static volatile Bitmap currentCover;
    private static volatile long currentDurationMs;
    @Nullable
    private static volatile PlaybackState currentPlaybackState;

    // Main thread only.

    @Nullable
    private static ArtworkTrackIdentity lastTrack;
    @Nullable
    private static PendingMetadata pendingMetadata;

    /**
     * Downloaded artwork of the current song, or null if it has none or it is still searched.
     */
    @Nullable
    private static File artworkFile;

    /**
     * Source of the artwork file.
     */
    private static ArtworkSource artworkSource = ArtworkSource.APPLE_MUSIC;

    /**
     * If the artwork of the current song already failed to play once.
     */
    private static boolean artworkRetried;

    private static WeakReference<ImageView> thumbnailRef = new WeakReference<>(null);

    private static WeakReference<AnimatedArtworkView> artworkViewRef = new WeakReference<>(null);
    private static final List<WeakReference<AnimatedArtworkView>> embeddedViews = new ArrayList<>();


    /**
     * @return The file of the current artwork if it is a square artwork shown over the
     * player artwork, and not a video shown as the player background.
     */
    @Nullable
    public static File currentSquareArtworkFile() {
        return ENABLED && !isFullscreenPlayer(artworkSource) && !artworkSource.isPlayerBackground()
                ? artworkFile : null;
    }

    /**
     * @return If the player background video is on screen. False while it is still loading.
     */
    public static boolean isPlayerBackgroundShown() {
        AnimatedArtworkView view = artworkViewRef.get();
        return view != null && view.isShownAsPlayerBackground();
    }

    /**
     * Plays a square artwork inside a container, which sets its size.
     */
    public static View attachSquareArtwork(ImageView thumbnail, ViewGroup container, File file,
                                           int width, int height) {
        AnimatedArtworkView view = AnimatedArtworkView.addInto(thumbnail, container, file, width, height);
        embeddedViews.add(new WeakReference<>(view));
        return view;
    }

    public static void detachAnimatedArtwork(@Nullable View view) {
        if (!(view instanceof AnimatedArtworkView animated)) return;
        Utils.verifyOnMainThread();
        embeddedViews.removeIf(ref -> ref.get() == animated);
        animated.remove();
    }

    /**
     * Injection point.
     *
     * @param thumbnail Artwork of the player.
     */
    public static void setPlayerThumbnail(ImageView thumbnail) {
        if (GLASS_ACTION_BUTTONS) GlassActionButtons.setPlayerThumbnail(thumbnail);
        if (!ENABLED) return;

        try {
            thumbnailRef = new WeakReference<>(thumbnail);
            updateArtworkView();
        } catch (Exception ex) {
            Logger.printException(() -> "setPlayerThumbnail failure", ex);
        }
    }

    /**
     * Injection point.
     */
    public static void onSetMetadata(@Nullable MediaMetadata metadata) {
        if (!ENABLED || metadata == null) return;

        String observedVideoId = VideoInformation.getVideoId();
        Utils.runOnMainThreadNowOrLater(() -> {
            try {
                acceptMetadata(metadata, observedVideoId);
            } catch (Exception ex) {
                Logger.printException(() -> "onSetMetadata failure", ex);
            }
        });
    }

    private static void onVideoIdChanged(String videoId) {
        Utils.runOnMainThreadNowOrLater(() -> {
            if (!videoId.equals(VideoInformation.getVideoId())) return;
            Song song = currentSong;
            if (song != null && !song.identity.videoId().equals(videoId)) {
                currentCover = null;
                currentDurationMs = 0;
                setCurrentSong(null);
            }

            PendingMetadata pending = pendingMetadata;
            pendingMetadata = null;
            if (pending != null && pending.videoId.equals(videoId)) acceptMetadata(pending.metadata, videoId);
        });
    }

    private static void acceptMetadata(MediaMetadata metadata, String observedVideoId) {
        String title = getMetadataString(metadata, MediaMetadata.METADATA_KEY_TITLE);
        String artist = getMetadataString(metadata, MediaMetadata.METADATA_KEY_ARTIST);
        if (title == null || artist == null) return;

        String videoId = VideoInformation.getVideoId();
        String mediaId = getMetadataString(metadata, MediaMetadata.METADATA_KEY_MEDIA_ID);
        String metadataVideoId = ArtworkTrackIdentity.videoIdFromMediaId(mediaId);
        ArtworkTrackIdentity identity = new ArtworkTrackIdentity(videoId, title, artist);
        String songTitle = metadataVideoId == null ? StreamSwap.selectedSongTitle(videoId) : null;
        if (!identity.matchesMetadata(metadataVideoId, observedVideoId, lastTrack, songTitle)) {
            if (metadataVideoId != null) pendingMetadata = new PendingMetadata(metadataVideoId, metadata);
            return;
        }

        long durationMs = Math.max(0, metadata.getLong(MediaMetadata.METADATA_KEY_DURATION));
        Song previous = currentSong;
        boolean sameTrack = previous != null && identity.equals(previous.identity);
        if (FULLSCREEN_PLAYER) {
            if (durationMs > 0 || !sameTrack) currentDurationMs = durationMs;
            Bitmap cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (cover == null) cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (cover != null || !sameTrack) currentCover = cover;
        }

        if (sameTrack && (durationMs == 0 || previous.durationMs > 0
                && ArtworkDuration.matches(previous.durationMs, durationMs))) return;
        lastTrack = identity;
        setCurrentSong(new Song(identity, durationMs));
    }

    /**
     * Injection point.
     */
    public static void onSetPlaybackState(@Nullable PlaybackState state) {
        if (!ENABLED || state == null) return;

        try {
            if (FULLSCREEN_PLAYER) {
                currentPlaybackState = state;
            }

            final int playbackState = state.getState();
            final boolean stopped = playbackState == PlaybackState.STATE_NONE
                    || playbackState == PlaybackState.STATE_STOPPED;
            if (musicStopped == stopped) return;
            musicStopped = stopped;

            Utils.runOnMainThreadNowOrLater(() -> {
                AnimatedArtworkView artworkView = artworkViewRef.get();
                if (artworkView != null) artworkView.updatePlayback();
                for (int i = embeddedViews.size() - 1; i >= 0; i--) {
                    AnimatedArtworkView embedded = embeddedViews.get(i).get();
                    if (embedded == null) embeddedViews.remove(i);
                    else embedded.updatePlayback();
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onSetPlaybackState failure", ex);
        }
    }

    static boolean isMusicStopped() {
        return musicStopped;
    }

    @Nullable
    static String getCurrentTitle() {
        Song song = currentSong;
        return song != null ? song.identity.title() : null;
    }

    @Nullable
    static String getCurrentArtist() {
        Song song = currentSong;
        return song != null ? song.identity.artist() : null;
    }

    @Nullable
    static Bitmap getCurrentCover() {
        return currentCover;
    }

    static long getCurrentDurationMs() {
        return currentDurationMs;
    }

    static long getCurrentPositionMs() {
        PlaybackState state = currentPlaybackState;
        if (state == null) return 0;

        long position = state.getPosition();
        final long lastUpdate = state.getLastPositionUpdateTime();
        if (state.getState() == PlaybackState.STATE_PLAYING && lastUpdate > 0) {
            position += (long) ((SystemClock.elapsedRealtime() - lastUpdate) * state.getPlaybackSpeed());
        }
        final long duration = currentDurationMs;
        if (duration > 0) position = Math.min(position, duration);
        return Math.max(0, position);
    }

    @Nullable
    private static String getMetadataString(MediaMetadata metadata, String key) {
        String value = metadata.getString(key);
        if (value == null) return null;
        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    private static void setCurrentSong(@Nullable Song song) {
        currentSong = song;
        artworkFile = null;
        artworkRetried = false;
        updateArtworkView();
        if (song != null) {
            Logger.printDebug(() -> "Song changed: " + song);
            executor.execute(() -> findArtwork(song));
        }
    }

    private static boolean isCurrentSong(Song song) {
        return song == currentSong && song.identity.videoId().equals(VideoInformation.getVideoId());
    }

    /**
     * Adds, replaces or removes the artwork view to match the current artwork and player.
     */
    private static void updateArtworkView() {
        Utils.verifyOnMainThread();
        ImageView thumbnail = thumbnailRef.get();
        File file = artworkFile;
        final boolean playerBackground = isFullscreenPlayer(artworkSource) || artworkSource.isPlayerBackground();

        AnimatedArtworkView artworkView = artworkViewRef.get();
        if (artworkView != null && !artworkView.shows(thumbnail, file, playerBackground)) {
            artworkView.remove();
            artworkView = null;
        }

        if (artworkView == null && thumbnail != null && file != null
                && thumbnail.getParent() instanceof ViewGroup) {
            artworkView = playerBackground
                    ? AnimatedArtworkView.addPlayerBackground(thumbnail, file)
                    : AnimatedArtworkView.addAbove(thumbnail, file);
        }

        artworkViewRef = new WeakReference<>(artworkView);
    }

    /**
     * Called when the artwork view could not play its file.
     */
    static void onArtworkPlaybackError(AnimatedArtworkView artworkView) {
        AnimatedArtworkView mainView = artworkViewRef.get();
        if (artworkView != mainView && !(artworkView.embedded && artworkView.playsFile(artworkFile))) return;

        artworkView.remove();
        if (mainView != null && mainView != artworkView) mainView.remove();
        artworkViewRef = new WeakReference<>(null);

        File missingFile = artworkFile;
        if (missingFile != null && !missingFile.exists()) {
            // The system or the app cleared the cache. The file is downloaded again.
            Logger.printDebug(() -> "Artwork file was deleted, downloading again: " + missingFile);
            artworkFile = null;

            Song song = currentSong;
            if (song != null) {
                executor.execute(() -> findArtwork(song));
            }
            return;
        }

        if (!artworkRetried) {
            Logger.printDebug(() -> "Artwork failed to play, trying again");
            artworkRetried = true;
            updateArtworkView();
            return;
        }

        Song song = currentSong;
        File file = artworkFile;
        ArtworkSource source = artworkSource;
        artworkFile = null;

        if (song == null || file == null) return;

        executor.execute(() -> {
            try {
                Logger.printDebug(() -> "Artwork failed to play, using the next variant");
                SharedPreferences preferences = getVariantPreferences();
                String variantKey = getSongId(song) + source.songIdSuffix;
                preferences.edit().putInt(variantKey, preferences.getInt(variantKey, 0) + 1).apply();
                deleteCachedFile(file);

                findArtwork(song);
            } catch (Exception ex) {
                Logger.printException(() -> "onArtworkPlaybackError failure", ex);
            }
        });
    }

    private static void findArtwork(Song song) {
        if (!isCurrentSong(song)) return;
        try {
            String songId = getSongId(song);
            File folder = new File(Utils.getContext().getCacheDir(), CACHE_FOLDER_NAME);

            for (ArtworkSource source : getEnabledSources()) {
                if (!isCurrentSong(song)) return;

                File file;
                try {
                    file = findArtwork(song, songId, source, folder);
                } catch (IOException | JSONException ex) {
                    Logger.printInfo(() -> "Could not load " + source + " artwork ("
                            + ex.getClass().getSimpleName() + ")");
                    continue;
                }
                if (file == null) continue;

                Utils.runOnMainThreadNowOrLater(() -> {
                    if (!isCurrentSong(song)) return;
                    artworkFile = file;
                    artworkSource = source;
                    updateArtworkView();
                });
                return;
            }

            if (isCurrentSong(song)) Logger.printDebug(() -> "No animated artwork for: " + song);
        } catch (Exception ex) {
            Logger.printException(() -> "findArtwork failure", ex);
        }
    }

    /**
     * @return The preferred source first.
     */
    private static List<ArtworkSource> getEnabledSources() {
        ArtworkSource preferred = Settings.ANIMATED_ARTWORK_PRIORITY.get();
        List<ArtworkSource> sources = new ArrayList<>();
        if (preferred.isEnabled()) sources.add(preferred);
        for (ArtworkSource source : ArtworkSource.values()) {
            if (source != preferred && source.isEnabled()) sources.add(source);
        }
        return sources;
    }

    /**
     * @return The cached or downloaded artwork of the source, or null if it has none.
     */
    @Nullable
    private static File findArtwork(Song song, String songId, ArtworkSource source, File folder)
            throws Exception {
        String variantKey = songId + source.songIdSuffix;
        final int variant = getVariantPreferences().getInt(variantKey, 0);
        File file = new File(folder, variantKey + "_" + variant + ".mp4");
        if (file.exists()) {
            // Keeps the artworks that are played again when the oldest ones are deleted.
            if (!file.setLastModified(System.currentTimeMillis())) {
                Logger.printDebug(() -> "Could not update the modified time of: " + file);
            }
            return file;
        }

        // MediaSession can combine the new title with the previous album. Use the album of the
        // catalog's matched track instead of a field that has no independent playback identity.
        String title = song.identity.title();
        String artist = song.identity.artist();
        List<String> variantUrls;
        if (source.isPlayerBackground()) {
            String url = source == ArtworkSource.SPOTIFY_CANVAS
                    ? new SpotifyProvider().findCanvasUrl(title, artist, song.durationMs)
                    : YandexMusicCatalog.findVideoShot(title, artist, song.durationMs);
            variantUrls = url == null ? List.of() : List.of(url);
        } else {
            String playlist = AppleMusicCatalog.findMotionArtwork(title, artist, song.durationMs);
            if (playlist == null || !isCurrentSong(song)) return null;
            variantUrls = HlsDownloader.getVariantUrls(playlist);
        }
        if (variant >= variantUrls.size() || !isCurrentSong(song)) return null;

        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Could not create folder: " + folder);
        }
        String url = variantUrls.get(variant);
        File incoming = new File(folder, file.getName() + ".incoming");
        try {
            if (source.isPlayerBackground()) {
                HlsDownloader.downloadVideo(url, incoming);
            } else {
                HlsDownloader.download(url, incoming);
            }
            if (!isCurrentSong(song)) return null;
            if (!incoming.renameTo(file)) throw new IOException("Could not publish cached artwork");
        } finally {
            deleteCachedFile(incoming);
        }
        Logger.printDebug(() -> "Downloaded " + source + " artwork variant " + variant + " of "
                + variantUrls.size() + " (" + file.length() + " bytes) for: " + song);

        trimCache(folder);
        return file;
    }

    static void deleteCachedFile(File file) {
        if (!file.delete() && file.exists()) {
            Logger.printDebug(() -> "Could not delete cached artwork file");
        }
    }

    /** Injection point: player interaction postpones auto-hide without consuming the event. */
    public static void onUserInteraction() {
        if (!FULLSCREEN_PLAYER) return;
        AnimatedArtworkView artworkView = artworkViewRef.get();
        if (artworkView != null) artworkView.onUserInteraction();
    }

    private static SharedPreferences getVariantPreferences() {
        return Utils.getContext().getSharedPreferences(VARIANT_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static String getSongId(Song song) throws NoSuchAlgorithmException {
        // The duration is part of the id, so the artwork cached for a song is never
        // served for a podcast episode with the same title and artist.
        ArtworkTrackIdentity identity = song.identity;
        String idInput = identity.videoId() + '\0' + identity.title() + '\0' + identity.artist()
                + '\0' + song.durationMs / 1000;
        byte[] digest = MessageDigest.getInstance("MD5").digest(idInput.getBytes(StandardCharsets.UTF_8));
        StringBuilder builder = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            builder.append(Character.forDigit((b >> 4) & 0xF, 16));
            builder.append(Character.forDigit(b & 0xF, 16));
        }
        return builder.toString();
    }

    /**
     * Deletes the oldest artworks.
     */
    private static void trimCache(File folder) {
        File[] files = folder.listFiles();
        if (files == null || files.length <= MAX_CACHED_ARTWORKS) return;

        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        for (int i = 0, count = files.length - MAX_CACHED_ARTWORKS; i < count; i++) {
            deleteCachedFile(files[i]);
        }
    }

    /**
     * Corner radius dimensions of the full size player. Medium is only in older app versions.
     */
    private static final String[] MAXIMIZED_RADIUS_NAMES = {
            "watch_fragment_corner_radius_maximized_large",
            "watch_fragment_corner_radius_maximized_medium"
    };

    /**
     * Ids of {@link #MAXIMIZED_RADIUS_NAMES}, looked up once the setting is first used.
     */
    @Nullable
    private static int[] maximizedRadiusIds;

    /**
     * Ids of {@link #MAXIMIZED_RADIUS_NAMES} with references resolved. A layout attribute gives
     * the id of the last resource of a reference chain, and in newer app versions the large
     * radius refers to a shared radius.
     */
    @Nullable
    private static int[] resolvedMaximizedRadiusIds;

    private static void loadCornerRadiusIds(Resources resources) {
        if (maximizedRadiusIds != null) return;

        final int count = MAXIMIZED_RADIUS_NAMES.length;
        int[] ids = new int[count];
        int[] resolvedIds = new int[count];
        TypedValue value = new TypedValue();
        for (int i = 0; i < count; i++) {
            final int id = ResourceUtils.getIdentifier(ResourceType.DIMEN, MAXIMIZED_RADIUS_NAMES[i]);
            if (id == 0) continue;

            ids[i] = id;
            resources.getValue(id, value, true);
            resolvedIds[i] = value.resourceId;
        }

        maximizedRadiusIds = ids;
        resolvedMaximizedRadiusIds = resolvedIds;
    }

    private static boolean containsCornerRadiusId(@Nullable int[] ids, int id) {
        if (ids == null || id == 0) return false;

        for (int candidate : ids) {
            if (candidate == id) return true;
        }
        return false;
    }

    /**
     * Injection point. Replaces the layout attribute reads of the player layout.
     */
    public static int getDimensionPixelSize(TypedArray array, int index, int defaultValue) {
        if (Settings.SHARP_ALBUM_ART_CORNERS.get()) {
            try {
                loadCornerRadiusIds(array.getResources());
                if (containsCornerRadiusId(resolvedMaximizedRadiusIds, array.getResourceId(index, 0))) {
                    return 0;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "getDimensionPixelSize failure", ex);
            }
        }

        return array.getDimensionPixelSize(index, defaultValue);
    }

    /**
     * Injection point. Replaces the dimension reads of the swiped artwork pages.
     */
    public static int getDimensionPixelSize(Resources resources, int id) {
        if (Settings.SHARP_ALBUM_ART_CORNERS.get()) {
            try {
                loadCornerRadiusIds(resources);
                if (containsCornerRadiusId(maximizedRadiusIds, id)) {
                    return 0;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "getDimensionPixelSize failure", ex);
            }
        }

        return resources.getDimensionPixelSize(id);
    }
}
