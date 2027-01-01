package app.voidhack.extension.applemusic.metadata;

import app.voidhack.extension.applemusic.shared.MetadataField;
import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.shared.LibraryDaap;
import app.voidhack.extension.applemusic.shared.LibraryDiagnostics;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

public final class LibraryMetadata {
    public interface Progress { void update(String stage, int completed, int total); }
    public final AtomicBoolean cancelled;
    public final LibraryDaap cloud;

    public LibraryMetadata(AtomicBoolean cancelled) throws IOException { this.cancelled = cancelled; cloud = new LibraryDaap(cancelled); }

    public Scan scan(Progress progress) throws IOException {
        progress.update("reading", 0, 0);
        List<LibraryDaap.Track> tracks = cloud.tracks((loaded, total) -> progress.update("reading", loaded, total));
        Set<String> ids = new LinkedHashSet<>();
        for (LibraryDaap.Track track : tracks) if (!track.catalogId.isEmpty()) ids.add(track.catalogId);
        MetadataCatalog catalog = new MetadataCatalog(cancelled);
        progress.update("catalog", 0, ids.size());
        catalog.load("catalog", ids, count -> progress.update("catalog", count, ids.size()));
        Set<String> related = catalog.related(ids);
        progress.update("related", 0, related.size());
        catalog.load("related", related, count -> progress.update("related", count, related.size()));
        Set<String> albumArtists = catalog.related(related);
        catalog.load("album_artists", albumArtists, count -> progress.update("related", count, albumArtists.size()));
        Set<String> japaneseIds = new LinkedHashSet<>(ids);
        japaneseIds.addAll(catalog.albums(ids));
        progress.update("japanese", 0, japaneseIds.size());
        catalog.loadJapanese(japaneseIds, cloud, count -> progress.update("japanese", count, japaneseIds.size()));
        List<Candidate> candidates = new ArrayList<>();
        int unresolved = 0;
        for (LibraryDaap.Track track : tracks) {
            checkCancelled();
            Map<String, String> target = catalog.metadata(track.catalogId);
            if (target.isEmpty()) { unresolved++; continue; }
            Map<String, String> changes = differences(track.values, target);
            if (!changes.isEmpty()) candidates.add(new Candidate(track, changes));
        }
        return new Scan(candidates, tracks.size(), unresolved);
    }

    public static Map<String, String> differences(Map<String, String> stored, Map<String, String> catalog) {
        boolean suspected = false;
        for (MetadataField field : MetadataField.values()) {
            String before = stored.getOrDefault(field.tag, "");
            String after = catalog.getOrDefault(field.tag, "");
            if (!field.integer && !before.isEmpty() && !same(before, after) && hasJapanese(after) && !hasJapanese(before)
                    && before.codePoints().anyMatch(Character::isLetter)) suspected = true;
        }
        if (!suspected) return Collections.emptyMap();
        Map<String, String> changes = new LinkedHashMap<>();
        for (MetadataField field : MetadataField.values()) {
            String value = catalog.get(field.tag);
            if (value != null && !value.isEmpty() && !same(stored.getOrDefault(field.tag, ""), value)) changes.put(field.tag, value);
        }
        return Collections.unmodifiableMap(changes);
    }

    public static boolean romanized(Map<String, String> stored, Map<String, String> catalog) {
        for (String tag : new String[]{"minm", "asar", "asal"}) {
            String before = stored.getOrDefault(tag, ""), after = catalog.getOrDefault(tag, "");
            if (romanizedField(before, after)) return true;
        }
        return false;
    }

    public static boolean romanizedField(String before, String after) {
        return hasJapanese(after) && !hasJapanese(before) && before.codePoints().anyMatch(
                code -> Character.UnicodeScript.of(code) == Character.UnicodeScript.LATIN);
    }

    private static boolean same(String a, String b) {
        return Normalizer.normalize(a, Normalizer.Form.NFC).equals(Normalizer.normalize(b, Normalizer.Form.NFC));
    }

    private static boolean hasJapanese(String text) {
        return text.codePoints().anyMatch(code -> Character.UnicodeScript.of(code) == Character.UnicodeScript.HIRAGANA
                || Character.UnicodeScript.of(code) == Character.UnicodeScript.KATAKANA || Character.UnicodeScript.of(code) == Character.UnicodeScript.HAN);
    }

    public boolean repair(Candidate candidate) throws IOException {
        checkCancelled();
        cloud.repair(candidate.track, candidate.changes);
        try {
            cloud.verifyAccountForLocalRefresh();
            new MusicLibrary(new AtomicBoolean()).refreshCatalogItem(candidate.track.catalogId);
            return true;
        } catch (ReflectiveOperationException | IOException exception) {
            return false;
        }
    }
    private void checkCancelled() { if (cancelled.get()) throw new CancellationException(); }

    public static String diagnostic(String stage, int completed, int total, Throwable error) {
        return LibraryDiagnostics.diagnostic(stage, completed, total, error);
    }

    public static String causeName(Throwable error) {
        return LibraryDiagnostics.causeName(error);
    }

    public static String stackSummary(Throwable error) {
        return LibraryDiagnostics.stackSummary(error);
    }

    public int lastRawTrackCount() { return cloud.lastRawTrackCount(); }
    public int lastLibraryTrackCount() { return cloud.lastLibraryTrackCount(); }

    public static String formatLogReport(String timestampUtc, String appInfo, String androidInfo, String locale,
                                         String action, int rawTracks, int libraryTracks, List<String> events,
                                         String diagnostic, Throwable error) {
        StringBuilder out = new StringBuilder();
        out.append("Nich87 Patches - Metadata Repair Diagnostic Log\n");
        out.append("timestamp=").append(safeField(timestampUtc)).append('\n');
        out.append("app=").append(safeField(appInfo)).append('\n');
        out.append("android=").append(safeField(androidInfo)).append('\n');
        out.append("locale=").append(safeField(locale)).append('\n');
        out.append("action=").append(safeField(action)).append('\n');
        if (rawTracks >= 0) out.append("tracks_raw=").append(rawTracks).append('\n');
        if (libraryTracks >= 0) out.append("tracks_library=").append(libraryTracks).append('\n');
        out.append("diagnostic=").append(safeField(diagnostic)).append('\n');
        if (events != null && !events.isEmpty()) {
            out.append("\n[timeline]\n");
            for (String event : events) out.append(event).append('\n');
        }
        String stack = stackSummary(error);
        if (!stack.isEmpty()) out.append("\n[stack]\n").append(stack).append('\n');
        return out.toString();
    }

    private static String safeField(String value) {
        return value == null || value.isEmpty() ? "unknown" : value.replace('\r', ' ').replace('\n', ' ');
    }

    public static final class Candidate {
        public final LibraryDaap.Track track;
        public final Map<String, String> changes;
        public final boolean romanized;
        public Candidate(LibraryDaap.Track track, Map<String, String> changes) {
            this.track = track;
            this.changes = changes;
            this.romanized = romanized(track.values, changes);
        }
    }

    public static final class Scan {
        public final List<Candidate> candidates;
        public final int total, unresolved;
        public Scan(List<Candidate> candidates, int total, int unresolved) {
            this.candidates = Collections.unmodifiableList(candidates);
            this.total = total;
            this.unresolved = unresolved;
        }
    }
}
