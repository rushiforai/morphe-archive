package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.shared.CatalogRateLimit;
import app.voidhack.extension.applemusic.shared.LibraryEdits;
import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.unavailable.UnavailableModels.PauseReason;
import app.voidhack.extension.applemusic.unavailable.UnavailableModels.ScanCheckpoint;
import app.voidhack.extension.applemusic.unavailable.UnavailableModels.UnavailableTrack;
import app.voidhack.extension.applemusic.unavailable.UnavailableModels.ReplacementOption;
import app.voidhack.extension.applemusic.shared.LibraryDaap;
import app.voidhack.extension.applemusic.library.LibraryBackup;
import app.voidhack.extension.applemusic.metadata.LibraryMetadata;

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

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.shared.MusicReflection.text;

final class UnavailableRepairService {
    interface Progress {
        void update(String stage, int completed, int total);
        default void waiting(long seconds) {}
    }

    private static final int VERIFY_ADD_ATTEMPTS = 20;
    private static final long VERIFY_ADD_DELAY_MS = 350L;

    private final AtomicBoolean cancelled;
    private final UnavailableCatalog catalog;
    private final Map<Long, PartialRepair> partialRepairs = new LinkedHashMap<>();

    private static final class PartialRepair {
        // A rescan can miss failed targets. Only a saved write locks the replacement.
        final Set<Long> targetPlaylists = new LinkedHashSet<>();
        final Set<Long> writtenPlaylists = new LinkedHashSet<>();
        String catalogId;
    }

    private volatile int lastLibrarySongs = -1;
    private volatile int lastUnavailableSongs = -1;

    UnavailableRepairService(AtomicBoolean cancelled) {
        this(cancelled, new UnavailableCatalog(cancelled));
    }

    UnavailableRepairService(AtomicBoolean cancelled, UnavailableCatalog catalog) {
        this.cancelled = cancelled;
        this.catalog = catalog;
    }

    CatalogRateLimit limits() { return catalog.limits; }
    int lastLibrarySongs() { return lastLibrarySongs; }
    int lastUnavailableSongs() { return lastUnavailableSongs; }

    UnavailableModels.ScanResult scan(Progress progress) throws ReflectiveOperationException, IOException {
        catalog.beginScan();
        lastLibrarySongs = lastUnavailableSongs = -1;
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

        checkCancelled();
        return resume(new ScanCheckpoint(librarySongs.size(), playlistsScanned, "", "",
                unavailableTracks, availableLibraryCatalogIds), progress);
    }

    UnavailableModels.ScanResult resume(ScanCheckpoint state, Progress progress) throws IOException {
        lastLibrarySongs = state.rawLibraryTrackCount;
        lastUnavailableSongs = state.unavailableTracks.size();
        PauseReason reason = PauseReason.NONE;
        // Reuse this service's catalog session, including any cooldown left by Stop or a long Retry-After.
        catalog.limits.setCountdown(progress::waiting);
        try {
            if (state.storefront.isEmpty() && !state.unavailableTracks.isEmpty()) {
                progress.update("storefront", 0, 0);
                UnavailableCatalog.StorefrontInfo info = catalog.resolveStorefront();
                state.storefront = info.storefront;
                state.language = info.language;
            }
            fetchBatches(state, false, progress);
            fetchBatches(state, true, progress);
            List<UnavailableTrack> needsSearch = new ArrayList<>();
            for (UnavailableTrack track : state.unavailableTracks) {
                if (equivalents(state, track).isEmpty()) needsSearch.add(track);
            }
            int searched = state.searchByPid.size();
            if (searched < needsSearch.size()) progress.update("search", searched, needsSearch.size());
            for (UnavailableTrack track : needsSearch) {
                if (state.searchByPid.containsKey(track.persistentId)) continue;
                checkCancelled();
                List<ReplacementOption> hits = catalog.searchCatalog(state, track);
                state.searchByPid.put(track.persistentId, hits);
                state.titleOnlyPendingPids.remove(track.persistentId);
                progress.update("search", ++searched, needsSearch.size());
            }
        } catch (CatalogRateLimit.Exhausted limit) {
            reason = PauseReason.RATE_LIMITED;
        } catch (CancellationException stopped) {
            reason = PauseReason.CANCELLED;
        } finally {
            catalog.limits.setCountdown(null);
        }
        return assemble(state, reason);
    }

    private void fetchBatches(ScanCheckpoint state, boolean byIsrc, Progress progress) throws IOException {
        Set<String> songs = new LinkedHashSet<>(), videos = new LinkedHashSet<>();
        for (UnavailableTrack track : state.unavailableTracks) {
            Set<String> keys = track.musicVideo ? videos : songs;
            if (byIsrc) {
                for (ReplacementOption option : equivalents(state, track)) {
                    if (validIsrc(option.isrc)) keys.add(option.isrc);
                }
            } else if (!track.catalogId.isEmpty()) {
                keys.add(track.catalogId);
            }
        }
        Map<String, List<ReplacementOption>> songResults = byIsrc
                ? state.songs.isrcByCode : state.songs.equivalentsByCatalogId;
        Map<String, List<ReplacementOption>> videoResults = byIsrc
                ? state.videos.isrcByCode : state.videos.equivalentsByCatalogId;
        int total = songs.size() + videos.size();
        songs.removeAll(songResults.keySet());
        videos.removeAll(videoResults.keySet());
        if (songs.isEmpty() && videos.isEmpty()) return;
        String stage = byIsrc ? "isrc" : "equivalents";
        int done = total - songs.size() - videos.size();
        progress.update(stage, done, total);
        catalog.fetchBatches(state.storefront, state.language, songs, false, byIsrc, songResults,
                count -> progress.update(stage, done + count, total));
        catalog.fetchBatches(state.storefront, state.language, videos, true, byIsrc, videoResults,
                count -> progress.update(stage, done + songs.size() + count, total));
    }

    private static boolean validIsrc(String value) { return value.matches("[A-Za-z0-9]{8,16}"); }

    private static List<ReplacementOption> equivalents(ScanCheckpoint state, UnavailableTrack track) {
        return state.lookups(track).equivalentsByCatalogId.getOrDefault(track.catalogId, Collections.emptyList());
    }

    UnavailableModels.ScanResult assemble(ScanCheckpoint state, PauseReason reason) {
        List<UnavailableModels.Candidate> candidates = new ArrayList<>(state.unavailableTracks.size());
        for (UnavailableTrack track : state.unavailableTracks) {
            List<ReplacementOption> eq = equivalents(state, track);
            List<ReplacementOption> hits = state.searchByPid.get(track.persistentId);
            boolean pending = eq.isEmpty() && hits == null;
            List<ReplacementOption> isrcAlts = new ArrayList<>();
            for (ReplacementOption opt : eq) {
                if (!validIsrc(opt.isrc)) continue;
                List<ReplacementOption> sameRecording = state.lookups(track).isrcByCode.get(opt.isrc);
                if (sameRecording == null) pending = true;
                else isrcAlts.addAll(sameRecording);
            }
            List<ReplacementOption> options = pending ? Collections.emptyList()
                    : UnavailableMatcher.buildReplacementOptions(track, eq, isrcAlts, hits, state.availableCatalogIds);
            candidates.add(new UnavailableModels.Candidate(track, options, pending));
        }
        candidates.sort(Comparator
                .comparing((UnavailableModels.Candidate c) -> !c.hasOptions())
                .thenComparing(c -> c.pending)
                .thenComparing(c -> c.track.album.toLowerCase(Locale.ROOT))
                .thenComparingInt(c -> c.track.discNumber)
                .thenComparingInt(c -> c.track.trackNumber)
                .thenComparing(c -> c.track.title.toLowerCase(Locale.ROOT)));
        return new UnavailableModels.ScanResult(candidates, state, reason, catalog.limits.remainingMs());
    }

    UnavailableModels.RepairSummary repair(List<UnavailableModels.Selection> selections,
                                           boolean removeOriginals,
                                           Progress progress) throws ReflectiveOperationException, IOException {
        if (selections == null || selections.isEmpty()) {
            return new UnavailableModels.RepairSummary(Collections.emptySet(), Collections.emptySet(),
                    0, 0, 0, 0, 0, 0, "");
        }
        return repair(new MusicLibrary(cancelled), selections, removeOriginals, progress);
    }

    UnavailableModels.RepairSummary repair(LibraryEdits music, List<UnavailableModels.Selection> requested,
                                           boolean removeOriginals, Progress progress)
            throws ReflectiveOperationException, IOException {
        List<UnavailableModels.Selection> selections = new ArrayList<>();
        int failed = 0;
        String lastError = "";
        for (UnavailableModels.Selection sel : requested) {
            long pid = sel.track.persistentId;
            PartialRepair partial = partialRepairs.get(pid);
            if (!sel.track.editablePlaylists.isEmpty()) {
                partial = partialRepairs.computeIfAbsent(pid, k -> new PartialRepair());
                for (UnavailableModels.PlaylistRef pl : sel.track.editablePlaylists) {
                    partial.targetPlaylists.add(pl.persistentId);
                }
            }
            if (partial != null && partial.catalogId != null && !partial.catalogId.equals(sel.replacement.catalogId)) {
                failed++;
                lastError = "stage=playlists | VERIFICATION [partial_repair_requires:" + partial.catalogId + "]";
            } else {
                selections.add(sel);
            }
        }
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
        Set<String> availableReplacementIds = new LinkedHashSet<>();

        for (UnavailableModels.Selection sel : selections) {
            if (sel.track.inLibrary) {
                Object addedObj = availableByCatalogId.get(sel.replacement.catalogId);
                if (addedObj != null && (Long) call(addedObj, "getPersistentId") != 0L) {
                    availableReplacementIds.add(sel.replacement.catalogId);
                    verifiedLibraryRepairs.put(sel.track.persistentId, sel);
                    verifiedReplacementObjects.put(sel.track.persistentId, addedObj);
                } else {
                    failed++;
                    if (lastError.isEmpty()) {
                        lastError = "stage=adding | VERIFICATION [missing_after_add:" + sel.replacement.catalogId + "]";
                    }
                }
            } else {
                if (availableByCatalogId.containsKey(sel.replacement.catalogId)) {
                    availableReplacementIds.add(sel.replacement.catalogId);
                }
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
        Map<Long, Set<Long>> unverified = new LinkedHashMap<>();
        for (UnavailableModels.Selection sel : selections) {
            long pid = sel.track.persistentId;
            if (sel.track.inLibrary && !verifiedLibraryRepairs.containsKey(pid)) continue;
            PartialRepair partial = partialRepairs.get(pid);
            Set<Long> required = partial == null ? new LinkedHashSet<>() : new LinkedHashSet<>(partial.targetPlaylists);
            unverified.put(pid, required);
            for (long playlist : required) {
                selectionsByPlaylist.computeIfAbsent(playlist, k -> new ArrayList<>()).add(sel);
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
                            verifiedReplacementObjects, availableByCatalogId, unverified);
                    boolean verified = true;
                    for (UnavailableModels.Selection sel : plSelections) {
                        long pid = sel.track.persistentId;
                        if (unverified.get(pid).contains(playlistPid)) {
                            verified = false;
                            playlistFailedOriginalPids.add(pid);
                            lastError = "stage=playlists | VERIFICATION [replacement_unconfirmed]";
                        }
                    }
                    if (updated && verified) playlistsUpdated++;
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
        Set<Long> removed = new LinkedHashSet<>();
        Set<Long> removalFailed = new LinkedHashSet<>();
        if (removeOriginals && !verifiedLibraryRepairs.isEmpty() && !cancelled.get()) {
            List<UnavailableModels.Selection> removable = new ArrayList<>();
            for (UnavailableModels.Selection sel : verifiedLibraryRepairs.values()) {
                if (unverified.get(sel.track.persistentId).isEmpty()) {
                    removable.add(sel);
                }
            }
            progress.update("removing", 0, removable.size());
            int removedIdx = 0;
            for (UnavailableModels.Selection sel : removable) {
                if (cancelled.get()) break;
                try {
                    music.deleteTrack(sel.track.persistentId);
                    removed.add(sel.track.persistentId);
                } catch (Exception deleteError) {
                    removalFailed.add(sel.track.persistentId);
                    lastError = LibraryMetadata.diagnostic("removing", removedIdx, removable.size(), deleteError);
                }
                progress.update("removing", ++removedIdx, removable.size());
            }
        }

        Set<Long> repaired = new LinkedHashSet<>();
        for (UnavailableModels.Selection sel : selections) {
            long pid = sel.track.persistentId;
            if (sel.track.inLibrary && !verifiedLibraryRepairs.containsKey(pid)) continue;
            if (playlistFailedOriginalPids.contains(pid) || removalFailed.contains(pid)) {
                failed++;
                continue;
            }
            if (sel.track.inLibrary && removeOriginals && !removed.contains(pid)) continue;
            if (unverified.get(pid).isEmpty()) repaired.add(pid);
        }
        partialRepairs.keySet().removeAll(repaired);
        int notProcessed = Math.max(0, requested.size() - repaired.size() - failed);
        return new UnavailableModels.RepairSummary(repaired, availableReplacementIds, reusedFromLibrary,
                playlistsUpdated, favoritesRestored, removed.size(), failed, notProcessed, lastError);
    }

    private boolean updateSinglePlaylistInPlace(
            LibraryEdits music,
            long playlistPid,
            List<UnavailableModels.Selection> plSelections,
            Map<Long, Object> verifiedReplacementObjects,
            Map<String, Object> availableByCatalogId,
            Map<Long, Set<Long>> unverified) throws ReflectiveOperationException, IOException {
        List<Object> currentItems = music.playlistSongs(playlistPid);
        if (currentItems.isEmpty()) return false;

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
        Set<Long> originalPids = new LinkedHashSet<>(currentPids);
        for (UnavailableModels.Selection sel : plSelections) {
            long oldPid = sel.track.persistentId;
            if (!originalPids.contains(oldPid)) continue;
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
            while (itemByPid.containsKey(nextSynthetic)) nextSynthetic--;
            long synthetic = nextSynthetic--;
            oldToNewPid.put(oldPid, synthetic);
            syntheticCatalogItem.put(synthetic, MusicLibrary.catalogSong(
                    sel.replacement.catalogId, sel.replacement.title, sel.replacement.artist,
                    sel.replacement.album, sel.replacement.musicVideo));
        }

        UnavailableMatcher.PlaylistReplacementPlan plan = UnavailableMatcher.planPlaylistReplacement(currentPids, oldToNewPid);
        if (plan.changed) {
            List<Object> orderedObjects = new ArrayList<>(plan.newOrderedPids.size());
            for (Long pid : plan.newOrderedPids) {
                Object obj = syntheticCatalogItem.containsKey(pid) ? syntheticCatalogItem.get(pid) : itemByPid.get(pid);
                if (obj == null) throw new IOException("Missing playlist item");
                orderedObjects.add(obj);
            }
            music.replacePlaylistTracks(playlistPid, orderedObjects);
            for (UnavailableModels.Selection sel : plSelections) {
                long pid = sel.track.persistentId;
                if (oldToNewPid.containsKey(pid)) {
                    PartialRepair partial = partialRepairs.get(pid);
                    partial.catalogId = sel.replacement.catalogId;
                    partial.writtenPlaylists.add(playlistPid);
                }
            }
            currentItems = music.playlistSongs(playlistPid);
        }

        // A missing original alone proves nothing. Recheck even previously saved playlists.
        Set<Long> presentPids = new LinkedHashSet<>();
        Set<String> presentIds = new LinkedHashSet<>();
        for (Object item : currentItems) {
            presentPids.add((Long) call(item, "getPersistentId"));
            presentIds.add(extractCatalogId(item));
        }
        for (UnavailableModels.Selection sel : plSelections) {
            long pid = sel.track.persistentId;
            PartialRepair partial = partialRepairs.get(pid);
            if (partial.writtenPlaylists.contains(playlistPid)
                    && partial.catalogId.equals(sel.replacement.catalogId)
                    && !presentPids.contains(pid) && presentIds.contains(partial.catalogId)) {
                unverified.get(pid).remove(playlistPid);
            }
        }
        return plan.changed;
    }

    private Map<String, Object> waitForAddedTracks(LibraryEdits music, Set<String> expectedCatalogIds, Progress progress)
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

    private Map<String, Object> indexAvailableLibrarySongs(LibraryEdits music) throws ReflectiveOperationException {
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
