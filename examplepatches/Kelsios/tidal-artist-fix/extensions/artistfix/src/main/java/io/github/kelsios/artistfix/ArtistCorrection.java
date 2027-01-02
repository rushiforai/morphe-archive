package io.github.kelsios.artistfix;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** What an artist's page has to show, ready to be applied while the page loads. */
public final class ArtistCorrection {

    /** Releases of this artist from all profiles, exactly as TIDAL sent them. */
    public final List<Map<String, Object>> albums;
    /** Releases on those profiles that belong to somebody else. */
    public final Set<String> foreignIds;
    /** This artist's popular tracks from all profiles, each recording once. */
    public final List<Map<String, Object>> tracks;
    /** Those of {@link #tracks} that the main profile does not have. */
    public final Set<String> otherTrackIds;
    /**
     * True when the opened profile itself holds releases by others. TIDAL's own lists for that
     * profile are then only used as far as every entry is accounted for.
     */
    public final boolean shared;
    /**
     * True when no artist clearly owns the profile. Whatever is not known to be the shown artist's is
     * most likely somebody else's then, for example a release that is newer than the last check.
     */
    public final boolean strict;
    /**
     * Songs on which the artist is credited: on a mixed profile all that are known, and otherwise those
     * that only other profiles have. Exactly as TIDAL sent them.
     */
    public final List<Map<String, Object>> credits;
    /** The same songs by the profile whose credits list has them, as IDs. */
    public final Map<String, Set<String>> creditIds;
    /** Where a song comes in the complete list of credits, by track ID. Empty when that is not known. */
    final Map<String, Integer> creditRanks;
    /** Albums by others with the artist on them, chosen the same way. */
    public final List<Map<String, Object>> appearsOn;
    /** False when nobody has looked at the credits yet, or they could not be read. */
    public final boolean creditsKnown;
    /** Rows that this page does not have although there is something to show, without entries. */
    final Map<String, Map<String, Object>> emptyRows;
    /** False when a list could not be loaded, so releases may be missing. */
    final boolean complete;
    final long atMs;

    ArtistCorrection(
            List<Map<String, Object>> albums,
            Set<String> foreignIds,
            List<Map<String, Object>> tracks,
            Set<String> otherTrackIds,
            boolean shared,
            boolean strict,
            List<Map<String, Object>> credits,
            Map<String, Set<String>> creditIds,
            Map<String, Integer> creditRanks,
            List<Map<String, Object>> appearsOn,
            boolean creditsKnown,
            Map<String, Map<String, Object>> emptyRows,
            boolean complete,
            long atMs
    ) {
        this.albums = albums;
        this.foreignIds = foreignIds;
        this.tracks = tracks;
        this.otherTrackIds = otherTrackIds;
        this.shared = shared;
        this.strict = strict;
        this.credits = credits;
        this.creditIds = creditIds;
        this.creditRanks = creditRanks;
        this.appearsOn = appearsOn;
        this.creditsKnown = creditsKnown;
        this.emptyRows = emptyRows;
        this.complete = complete;
        this.atMs = atMs;
    }
}
