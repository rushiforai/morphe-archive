package dev.ytmruskippper.skipper;

/** What MusicBrainz knows about where an artist is from. */
final class ArtistOrigin {
    static final ArtistOrigin NOT_FOUND = new ArtistOrigin(false, "");

    /** Whether MusicBrainz has an artist with this name. */
    final boolean found;
    /** An ISO code, or an area name when the artist has no country. Empty when unknown. */
    final String country;

    ArtistOrigin(boolean found, String country) {
        this.found = found;
        this.country = country;
    }

    boolean hasCountry() {
        return !country.isEmpty();
    }
}
