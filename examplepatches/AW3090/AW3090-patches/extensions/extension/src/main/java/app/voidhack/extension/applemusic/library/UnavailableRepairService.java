package app.voidhack.extension.applemusic.library;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

import static app.voidhack.extension.applemusic.library.MusicReflection.call;
import static app.voidhack.extension.applemusic.library.MusicReflection.text;

final class UnavailableRepairService {
    interface Progress {
        void update(String stage, int completed, int total);
    }

    private static final int VERIFY_ADD_ATTEMPTS = 20;
    private static final long VERIFY_ADD_DELAY_MS = 350L;

    private final AtomicBoolean cancelled;
    private final UnavailableCatalog catalog;
    private volatile int lastLibrarySongs = -1;
    private volatile int lastUnavailableSongs = -1;

    UnavailableRepairService(AtomicBoolean cancelled) {
        this.cancelled = cancelled;
        this.catalog = new UnavailableCatalog(cancelled);
    }

    int lastLibrarySongs() { return lastLibrarySongs; }
    int lastUnavailableSongs() { return lastUnavailableSongs; }

    UnavailableModels.ScanResult scan(Progress progress) throws ReflectiveOperationException, IOException {
        progress.update("library", 0, 0);
        MusicLibrary music = new MusicLibrary(cancelled);
        List<Object> librarySongs = music.songs();
        lastLibrarySongs = librarySongs.size();

        Set<String> availableLibraryCatalogIds = new LinkedHashSet<>();
        Map<Long, RawTrack> unavailableByPid = new LinkedHashMap<>();

        for (Object item : librarySongs) {
            checkCancelled();
            String catalogId = extractCatalogId(item);
            if (isTrackAvailable(item)) {
                if (!catalogId.isEmpty()) availableLibraryCatalogIds.add(catalogId);
            } else {
                long pid = (Long) call(item, "getPersistentId");
                if (pid != 0L) {
                    unavailableByPid.put(pid, extractRawTrack(item, true));
                }
            }
        }

        // Scan playlists to map unavailable library tracks to their playlists AND catch playlist-only unavailable tracks.
        List<Object> playlists = music.playlists();
        int playlistsScanned = 0;
        for (Object playlist : playlists) {
            checkCancelled();
            if (Boolean.TRUE.equals(call(playlist, "isFolder"))
                    || Boolean.TRUE.equals(call(playlist, "isSmart"))
                    || Boolean.TRUE.equals(call(playlist, "isFavoritesPlaylist"))) {
                continue;
            }
            playlistsScanned++;
            long playlistPid = (Long) call(playlist, "getPersistentId");
            String playlistTitle = text(playlist, "getTitle");
            boolean editable = MusicLibrary.isEditableUserPlaylist(playlist);
            List<Object> items;
            try {
                items = music.playlistSongs(playlistPid);
            } catch (ReflectiveOperationException ignored) {
                continue;
            }
            Map<Long, Integer> countsInPlaylist = new LinkedHashMap<>();
            for (Object item : items) {
                checkCancelled();
                if (isTrackAvailable(item)) continue;
                long pid = (Long) call(item, "getPersistentId");
                if (pid == 0L) continue;
                RawTrack raw = unavailableByPid.get(pid);
                if (raw == null) {
                    if (!editable) continue; // Ignore playlist-only items in read-only/subscribed playlists
                    raw = extractRawTrack(item, false);
                    unavailableByPid.put(pid, raw);
                }
                countsInPlaylist.put(pid, countsInPlaylist.getOrDefault(pid, 0) + 1);
            }
            for (Map.Entry<Long, Integer> entry : countsInPlaylist.entrySet()) {
                RawTrack raw = unavailableByPid.get(entry.getKey());
                if (raw == null) continue;
                if (editable) {
                    raw.editablePlaylists.add(new UnavailableModels.PlaylistRef(playlistPid, playlistTitle, entry.getValue()));
                } else if (!playlistTitle.isEmpty()) {
                    raw.nonEditablePlaylists.add(playlistTitle);
                }
            }
        }

        Map<Long, String> artworkUrls = music.queryArtworkUrls(new ArrayList<>(unavailableByPid.keySet()));
        List<UnavailableModels.UnavailableTrack> unavailableTracks = new ArrayList<>(unavailableByPid.size());
        for (RawTrack raw : unavailableByPid.values()) {
            raw.artworkUrl = artworkUrls.getOrDefault(raw.pid, "");
            unavailableTracks.add(raw.build());
        }
        lastUnavailableSongs = unavailableTracks.size();

        if (unavailableTracks.isEmpty()) {
            return new UnavailableModels.ScanResult(Collections.emptyList(), librarySongs.size(),
                    playlistsScanned, "", "");
        }

        progress.update("storefront", 0, 0);
        UnavailableCatalog.StorefrontInfo storefrontInfo = catalog.resolveStorefront();

        // Tier 1: Apple Music official equivalents (songs & music videos separately)
        Set<String> songCatalogIds = new LinkedHashSet<>();
        Set<String> videoCatalogIds = new LinkedHashSet<>();
        for (UnavailableModels.UnavailableTrack track : unavailableTracks) {
            if (!track.catalogId.isEmpty()) {
                if (track.musicVideo) videoCatalogIds.add(track.catalogId);
                else songCatalogIds.add(track.catalogId);
            }
        }
        int totalEquiv = songCatalogIds.size() + videoCatalogIds.size();
        progress.update("equivalents", 0, totalEquiv);
        Map<String, List<UnavailableModels.ReplacementOption>> songEquiv = catalog.fetchEquivalents(
                storefrontInfo.storefront, storefrontInfo.language, songCatalogIds, false,
                done -> progress.update("equivalents", done, totalEquiv));
        Map<String, List<UnavailableModels.ReplacementOption>> videoEquiv = catalog.fetchEquivalents(
                storefrontInfo.storefront, storefrontInfo.language, videoCatalogIds, true,
                done -> progress.update("equivalents", songCatalogIds.size() + done, totalEquiv));

        // Tier 2: Same-recording alternative albums via ISRC
        Set<String> songIsrcs = new LinkedHashSet<>();
        Set<String> videoIsrcs = new LinkedHashSet<>();
        collectIsrcs(songEquiv, songIsrcs);
        collectIsrcs(videoEquiv, videoIsrcs);
        int totalIsrcs = songIsrcs.size() + videoIsrcs.size();
        Map<String, List<UnavailableModels.ReplacementOption>> songByIsrc = Collections.emptyMap();
        Map<String, List<UnavailableModels.ReplacementOption>> videoByIsrc = Collections.emptyMap();
        if (totalIsrcs > 0) {
            progress.update("isrc", 0, totalIsrcs);
            songByIsrc = catalog.fetchByIsrc(storefrontInfo.storefront, storefrontInfo.language, songIsrcs, false,
                    done -> progress.update("isrc", done, totalIsrcs));
            videoByIsrc = catalog.fetchByIsrc(storefrontInfo.storefront, storefrontInfo.language, videoIsrcs, true,
                    done -> progress.update("isrc", songIsrcs.size() + done, totalIsrcs));
        }

        // Tier 3: Catalog search fallback ONLY for tracks without an Apple equivalent
        List<UnavailableModels.UnavailableTrack> needsSearch = new ArrayList<>();
        for (UnavailableModels.UnavailableTrack track : unavailableTracks) {
            Map<String, List<UnavailableModels.ReplacementOption>> eqMap = track.musicVideo ? videoEquiv : songEquiv;
            List<UnavailableModels.ReplacementOption> eq = eqMap.get(track.catalogId);
            if (eq == null || eq.isEmpty()) {
                needsSearch.add(track);
            }
        }
        Map<Long, List<UnavailableModels.ReplacementOption>> searchByPid = new LinkedHashMap<>();
        if (!needsSearch.isEmpty()) {
            progress.update("search", 0, needsSearch.size());
            int searched = 0;
            for (UnavailableModels.UnavailableTrack track : needsSearch) {
                checkCancelled();
                List<UnavailableModels.ReplacementOption> hits = catalog.searchCatalog(
                        storefrontInfo.storefront, storefrontInfo.language, track);
                searchByPid.put(track.persistentId, hits);
                progress.update("search", ++searched, needsSearch.size());
            }
        }

        // Assemble candidates
        List<UnavailableModels.Candidate> candidates = new ArrayList<>(unavailableTracks.size());
        for (UnavailableModels.UnavailableTrack track : unavailableTracks) {
            Map<String, List<UnavailableModels.ReplacementOption>> eqMap = track.musicVideo ? videoEquiv : songEquiv;
            Map<String, List<UnavailableModels.ReplacementOption>> isrcMap = track.musicVideo ? videoByIsrc : songByIsrc;
            List<UnavailableModels.ReplacementOption> eq = eqMap.get(track.catalogId);
            List<UnavailableModels.ReplacementOption> isrcAlts = new ArrayList<>();
            if (eq != null) {
                for (UnavailableModels.ReplacementOption opt : eq) {
                    if (!opt.isrc.isEmpty()) {
                        List<UnavailableModels.ReplacementOption> sameRecording = isrcMap.get(opt.isrc);
                        if (sameRecording != null) isrcAlts.addAll(sameRecording);
                    }
                }
            }
            List<UnavailableModels.ReplacementOption> options = UnavailableMatcher.buildReplacementOptions(
                    track, eq, isrcAlts, searchByPid.get(track.persistentId), availableLibraryCatalogIds);
            candidates.add(new UnavailableModels.Candidate(track, options));
        }

        // Sort: matched first, then album, disc, track number, title
        candidates.sort(Comparator
                .comparing((UnavailableModels.Candidate c) -> !c.hasOptions())
                .thenComparing(c -> c.track.album.toLowerCase(Locale.ROOT))
                .thenComparingInt(c -> c.track.discNumber)
                .thenComparingInt(c -> c.track.trackNumber)
                .thenComparing(c -> c.track.title.toLowerCase(Locale.ROOT)));

        return new UnavailableModels.ScanResult(candidates, librarySongs.size(), playlistsScanned,
                storefrontInfo.storefront, storefrontInfo.language);
    }

    UnavailableModels.RepairSummary repair(List<UnavailableModels.Selection> selections,
                                           boolean removeOriginals,
                                           Progress progress) throws ReflectiveOperationException, IOException {
        if (selections == null || selections.isEmpty()) {
            return new UnavailableModels.RepairSummary(0, 0, 0, 0, 0, 0, 0, "");
        }
        MusicLibrary music = new MusicLibrary(cancelled);
        progress.update("adding", 0, selections.size());

        // Snapshot currently available library tracks by catalogId -> Song object (with persistentId)
        Map<String, Object> availableByCatalogId = indexAvailableLibrarySongs(music);

        // Step 1: Add replacement tracks to Library for inLibrary selections not already in Library
        Map<String, UnavailableModels.ReplacementOption> toAddById = new LinkedHashMap<>();
        int reusedFromLibrary = 0;
        for (UnavailableModels.Selection sel : selections) {
            checkCancelled();
            if (!sel.track.inLibrary) continue;
            if (availableByCatalogId.containsKey(sel.replacement.catalogId)) {
                reusedFromLibrary++;
            } else {
                toAddById.putIfAbsent(sel.replacement.catalogId, sel.replacement);
            }
        }

        int failed = 0;
        String lastError = "";
        int processedSteps = 0;
        if (!toAddById.isEmpty()) {
            List<LibraryBackup.Track> batch = new ArrayList<>(toAddById.size());
            for (UnavailableModels.ReplacementOption opt : toAddById.values()) {
                batch.add(new LibraryBackup.Track(opt.catalogId, opt.title, opt.artist, opt.album, opt.musicVideo));
            }
            try {
                music.addLibraryTracks(batch);
                progress.update("adding", selections.size(), selections.size());
            } catch (Exception batchError) {
                // Fall back to one-by-one add so one bad item never blocks the rest
                lastError = LibraryMetadata.diagnostic("adding", processedSteps, selections.size(), batchError);
                for (LibraryBackup.Track one : batch) {
                    if (cancelled.get()) break;
                    try {
                        music.addLibraryTracks(Collections.singletonList(one));
                    } catch (Exception singleError) {
                        lastError = LibraryMetadata.diagnostic("adding", processedSteps, selections.size(), singleError);
                    }
                    progress.update("adding", ++processedSteps, selections.size());
                }
            }
            // Wait & verify replacement tracks appeared in native local library with valid PIDs
            availableByCatalogId = waitForAddedTracks(music, toAddById.keySet(), progress);
        }

        // Identify which selections are verified ready in Library (or playlist-only)
        Map<Long, UnavailableModels.Selection> verifiedLibraryRepairs = new LinkedHashMap<>();
        Map<Long, Object> verifiedReplacementObjects = new LinkedHashMap<>();
        List<UnavailableModels.Selection> playlistOnlyRepairs = new ArrayList<>();
        Set<Long> failedTrackPids = new LinkedHashSet<>();

        for (UnavailableModels.Selection sel : selections) {
            if (sel.track.inLibrary) {
                Object addedObj = availableByCatalogId.get(sel.replacement.catalogId);
                if (addedObj != null && (Long) call(addedObj, "getPersistentId") != 0L) {
                    verifiedLibraryRepairs.put(sel.track.persistentId, sel);
                    verifiedReplacementObjects.put(sel.track.persistentId, addedObj);
                } else {
                    failed++;
                    failedTrackPids.add(sel.track.persistentId);
                    if (lastError.isEmpty()) {
                        lastError = "stage=adding | VERIFICATION [missing_after_add:" + sel.replacement.catalogId + "]";
                    }
                }
            } else {
                playlistOnlyRepairs.add(sel);
            }
        }

        // Step 2: Preserve Favorite / Like state on verified newly added tracks
        int favoritesRestored = 0;
        for (Map.Entry<Long, UnavailableModels.Selection> entry : verifiedLibraryRepairs.entrySet()) {
            if (cancelled.get()) break;
            UnavailableModels.Selection sel = entry.getValue();
            if (sel.track.likeState != 2 && sel.track.likeState != 3) continue;
            Object newObj = verifiedReplacementObjects.get(entry.getKey());
            if (newObj == null) continue;
            try {
                int currentLike = (Integer) call(newObj, "getLikeState");
                if (currentLike != sel.track.likeState) {
                    long newPid = (Long) call(newObj, "getPersistentId");
                    music.setTrackLikeState(newPid, newObj, sel.track.likeState);
                    favoritesRestored++;
                }
            } catch (Exception likeError) {
                // Non-fatal: track is still repaired even if favorite sync fails
                if (lastError.isEmpty()) {
                    lastError = LibraryMetadata.diagnostic("favorites", favoritesRestored, verifiedLibraryRepairs.size(), likeError);
                }
            }
        }

        // Step 3: Update affected editable playlists IN-PLACE (before deleting original tracks!)
        Map<Long, List<UnavailableModels.Selection>> selectionsByPlaylist = new LinkedHashMap<>();
        for (UnavailableModels.Selection sel : verifiedLibraryRepairs.values()) {
            for (UnavailableModels.PlaylistRef pl : sel.track.editablePlaylists) {
                selectionsByPlaylist.computeIfAbsent(pl.persistentId, k -> new ArrayList<>()).add(sel);
            }
        }
        for (UnavailableModels.Selection sel : playlistOnlyRepairs) {
            for (UnavailableModels.PlaylistRef pl : sel.track.editablePlaylists) {
                selectionsByPlaylist.computeIfAbsent(pl.persistentId, k -> new ArrayList<>()).add(sel);
            }
        }

        int playlistsUpdated = 0;
        Set<Long> playlistFailedOriginalPids = new LinkedHashSet<>();
        if (!selectionsByPlaylist.isEmpty() && !cancelled.get()) {
            progress.update("playlists", 0, selectionsByPlaylist.size());
            int plIndex = 0;
            for (Map.Entry<Long, List<UnavailableModels.Selection>> entry : selectionsByPlaylist.entrySet()) {
                if (cancelled.get()) break;
                long playlistPid = entry.getKey();
                List<UnavailableModels.Selection> plSelections = entry.getValue();
                try {
                    boolean updated = updateSinglePlaylistInPlace(music, playlistPid, plSelections,
                            verifiedReplacementObjects, availableByCatalogId);
                    if (updated) playlistsUpdated++;
                } catch (Exception plError) {
                    lastError = LibraryMetadata.diagnostic("playlists", plIndex, selectionsByPlaylist.size(), plError);
                    for (UnavailableModels.Selection sel : plSelections) {
                        playlistFailedOriginalPids.add(sel.track.persistentId);
                    }
                }
                progress.update("playlists", ++plIndex, selectionsByPlaylist.size());
            }
        }

        // Step 4: Remove original unavailable library items (ONLY when verified added AND all its playlists succeeded!)
        int originalsRemoved = 0;
        if (removeOriginals && !verifiedLibraryRepairs.isEmpty() && !cancelled.get()) {
            List<UnavailableModels.Selection> removable = new ArrayList<>();
            for (UnavailableModels.Selection sel : verifiedLibraryRepairs.values()) {
                if (!playlistFailedOriginalPids.contains(sel.track.persistentId)) {
                    removable.add(sel);
                }
            }
            progress.update("removing", 0, removable.size());
            int removedIdx = 0;
            for (UnavailableModels.Selection sel : removable) {
                if (cancelled.get()) break;
                try {
                    music.deleteTrack(sel.track.persistentId);
                    originalsRemoved++;
                } catch (Exception deleteError) {
                    lastError = LibraryMetadata.diagnostic("removing", removedIdx, removable.size(), deleteError);
                }
                progress.update("removing", ++removedIdx, removable.size());
            }
        }

        int repaired = verifiedLibraryRepairs.size();
        for (UnavailableModels.Selection sel : playlistOnlyRepairs) {
            if (!playlistFailedOriginalPids.contains(sel.track.persistentId)) {
                repaired++;
            } else {
                failed++;
            }
        }
        int notProcessed = Math.max(0, selections.size() - repaired - failed);
        return new UnavailableModels.RepairSummary(repaired, reusedFromLibrary, playlistsUpdated,
                favoritesRestored, originalsRemoved, failed, notProcessed, lastError);
    }

    private boolean updateSinglePlaylistInPlace(
            MusicLibrary music,
            long playlistPid,
            List<UnavailableModels.Selection> plSelections,
            Map<Long, Object> verifiedReplacementObjects,
            Map<String, Object> availableByCatalogId) throws ReflectiveOperationException, IOException {
        List<Object> currentItems = music.playlistSongs(playlistPid);
        if (currentItems.isEmpty()) return false;

        Map<Long, UnavailableModels.Selection> byOldPid = new LinkedHashMap<>();
        for (UnavailableModels.Selection sel : plSelections) {
            byOldPid.put(sel.track.persistentId, sel);
        }

        // Build current PID list + target replacement objects (some may have pid == 0 for playlist-only items)
        List<Long> currentPids = new ArrayList<>(currentItems.size());
        Map<Long, Object> itemByPid = new LinkedHashMap<>();
        for (Object item : currentItems) {
            long pid = (Long) call(item, "getPersistentId");
            currentPids.add(pid);
            itemByPid.put(pid, item);
        }

        // Assign synthetic negative placeholder PIDs for playlist-only replacements not yet imported
        Map<Long, Long> oldToNewPid = new LinkedHashMap<>();
        Map<Long, Object> syntheticCatalogItem = new LinkedHashMap<>();
        long nextSynthetic = -1L;
        for (Map.Entry<Long, UnavailableModels.Selection> entry : byOldPid.entrySet()) {
            long oldPid = entry.getKey();
            UnavailableModels.Selection sel = entry.getValue();
            Object libObj = verifiedReplacementObjects.get(oldPid);
            if (libObj == null) libObj = availableByCatalogId.get(sel.replacement.catalogId);
            if (libObj != null) {
                long newPid = (Long) call(libObj, "getPersistentId");
                if (newPid != 0L) {
                    oldToNewPid.put(oldPid, newPid);
                    itemByPid.put(newPid, libObj);
                    continue;
                }
            }
            long synthetic = nextSynthetic--;
            oldToNewPid.put(oldPid, synthetic);
            syntheticCatalogItem.put(synthetic, MusicLibrary.catalogSong(
                    sel.replacement.catalogId, sel.replacement.title, sel.replacement.artist,
                    sel.replacement.album, sel.replacement.musicVideo));
        }

        UnavailableMatcher.PlaylistReplacementPlan plan = UnavailableMatcher.planPlaylistReplacement(currentPids, oldToNewPid);
        if (!plan.changed) return false;

        List<Object> orderedObjects = new ArrayList<>(plan.newOrderedPids.size());
        for (Long pid : plan.newOrderedPids) {
            Object obj = pid < 0L ? syntheticCatalogItem.get(pid) : itemByPid.get(pid);
            if (obj != null) orderedObjects.add(obj);
        }
        music.replacePlaylistTracks(playlistPid, orderedObjects);
        return true;
    }

    private Map<String, Object> waitForAddedTracks(MusicLibrary music, Set<String> expectedCatalogIds, Progress progress)
            throws ReflectiveOperationException {
        Map<String, Object> indexed = indexAvailableLibrarySongs(music);
        for (int attempt = 0; attempt < VERIFY_ADD_ATTEMPTS; attempt++) {
            int found = 0;
            for (String id : expectedCatalogIds) {
                if (indexed.containsKey(id)) found++;
            }
            progress.update("verifying", found, expectedCatalogIds.size());
            if (found >= expectedCatalogIds.size()) return indexed;
            LibraryDaap.pause(cancelled, VERIFY_ADD_DELAY_MS, true);
            indexed = indexAvailableLibrarySongs(music);
        }
        return indexed;
    }

    private Map<String, Object> indexAvailableLibrarySongs(MusicLibrary music) throws ReflectiveOperationException {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Object item : music.songs()) {
            checkCancelled();
            if (!isTrackAvailable(item)) continue;
            String id = extractCatalogId(item);
            if (!id.isEmpty()) map.putIfAbsent(id, item);
        }
        return map;
    }

    private static boolean isTrackAvailable(Object item) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(call(item, "isAvailable"))
                && Boolean.TRUE.equals(call(item, "isPlayableContent"));
    }

    private static String extractCatalogId(Object item) throws ReflectiveOperationException {
        String subId = text(item, "getSubscriptionStoreId").trim();
        if (subId.matches("[1-9][0-9]{0,18}")) return subId;
        String id = text(item, "getId").trim();
        if (id.matches("[1-9][0-9]{0,18}")) return id;
        return "";
    }

    private static RawTrack extractRawTrack(Object item, boolean inLibrary) throws ReflectiveOperationException {
        long pid = (Long) call(item, "getPersistentId");
        long cloudId = (Long) call(item, "getCloudId");
        String catalogId = extractCatalogId(item);
        String title = text(item, "getTitle");
        String artist = text(item, "getArtistName");
        String album = text(item, "getCollectionName");
        long duration = (Long) call(item, "getPlaybackDuration");
        int trackNumber = (Integer) call(item, "getTrackNumber");
        int discNumber = (Integer) call(item, "getAlbumDiscNumber");
        int likeState = (Integer) call(item, "getLikeState");
        boolean musicVideo = (Integer) call(item, "getContentType") == 2;
        long albumPid = 0L;
        try {
            Object v = call(item, "getCollectionPersistentId");
            if (v instanceof Long) albumPid = (Long) v;
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
        String artworkToken = "";
        try {
            artworkToken = text(item, "getArtworkToken").trim();
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
        return new RawTrack(pid, cloudId, catalogId, title, artist, album, duration,
                trackNumber, discNumber, likeState, musicVideo, inLibrary, albumPid, artworkToken);
    }

    private static void collectIsrcs(Map<String, List<UnavailableModels.ReplacementOption>> map, Set<String> out) {
        if (map == null) return;
        for (List<UnavailableModels.ReplacementOption> options : map.values()) {
            for (UnavailableModels.ReplacementOption option : options) {
                if (!option.isrc.isEmpty()) out.add(option.isrc);
            }
        }
    }

    private void checkCancelled() {
        if ((cancelled != null && cancelled.get()) || Thread.currentThread().isInterrupted()) {
            throw new CancellationException();
        }
    }

    private static final class RawTrack {
        final long pid;
        final long cloudId;
        final String catalogId;
        final String title;
        final String artist;
        final String album;
        final long duration;
        final int trackNumber;
        final int discNumber;
        final int likeState;
        final boolean musicVideo;
        final boolean inLibrary;
        final long albumPid;
        final String artworkToken;
        String artworkUrl = "";
        final List<UnavailableModels.PlaylistRef> editablePlaylists = new ArrayList<>();
        final List<String> nonEditablePlaylists = new ArrayList<>();

        RawTrack(long pid, long cloudId, String catalogId, String title, String artist, String album,
                 long duration, int trackNumber, int discNumber, int likeState, boolean musicVideo,
                 boolean inLibrary, long albumPid, String artworkToken) {
            this.pid = pid;
            this.cloudId = cloudId;
            this.catalogId = catalogId;
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.duration = duration;
            this.trackNumber = trackNumber;
            this.discNumber = discNumber;
            this.likeState = likeState;
            this.musicVideo = musicVideo;
            this.inLibrary = inLibrary;
            this.albumPid = albumPid;
            this.artworkToken = artworkToken;
        }

        UnavailableModels.UnavailableTrack build() {
            return new UnavailableModels.UnavailableTrack(pid, cloudId, catalogId, title, artist, album,
                    duration, trackNumber, discNumber, likeState, musicVideo, inLibrary,
                    albumPid, artworkToken, artworkUrl, editablePlaylists, nonEditablePlaylists);
        }
    }
}
