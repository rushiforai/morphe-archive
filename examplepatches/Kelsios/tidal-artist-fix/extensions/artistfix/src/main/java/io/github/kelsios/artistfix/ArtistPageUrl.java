package io.github.kelsios.artistfix;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * String-only view of the calls behind TIDAL's artist screen:
 * <pre>
 * …/v2/artist/84245778?…                                  the page
 * …/v2/artist/ARTIST_ALBUMS/view-all?artistId=84245778&…  one complete row
 * …/v2/artist/84245778/playable?…                         songs for the Play button
 * </pre>
 * Deliberately avoids OkHttp's URL helpers: TIDAL's build is shrunk, so helpers the app itself
 * never calls may not exist.
 */
public final class ArtistPageUrl {

    private static final String SCHEME = "https://";
    private static final String PATH = "/v2/artist/";
    private static final String VIEW_ALL = "/view-all";
    /** {@link #moduleId} of the songs for the Play button. */
    public static final String PLAYABLE = "playable";
    static final int PART = 50;

    private static final Pattern OFFSET = Pattern.compile("((?:^|&)offset=)([0-9]{1,9})(?=&|$)");

    public final String artistId;
    /** Row ID such as {@code ARTIST_ALBUMS}, {@link #PLAYABLE}, or null for the page itself. */
    public final String moduleId;
    /** False for the second and later parts of a long row. */
    public final boolean firstPart;
    /** For example {@code https://api.tidal.com/v2/}. */
    private final String apiBase;
    /** Parameters that every call shares (country, language, device), never artist or paging. */
    private final String commonQuery;
    /** Paging parameters of this call. */
    private final String pagingQuery;

    private ArtistPageUrl(
            String artistId,
            String moduleId,
            boolean firstPart,
            String apiBase,
            String commonQuery,
            String pagingQuery
    ) {
        this.artistId = artistId;
        this.moduleId = moduleId;
        this.firstPart = firstPart;
        this.apiBase = apiBase;
        this.commonQuery = commonQuery;
        this.pagingQuery = pagingQuery;
    }

    /** @return null for every URL that is not one of these calls. */
    public static ArtistPageUrl parse(String url) {
        if (url == null || !url.startsWith(SCHEME)) {
            return null;
        }
        int pathStart = url.indexOf('/', SCHEME.length());
        int queryStart = url.indexOf('?');
        String address = queryStart < 0 ? url : url.substring(0, queryStart);
        if (pathStart < 0 || pathStart >= address.length()
                || !url.substring(SCHEME.length(), pathStart).toLowerCase(Locale.ROOT).endsWith(".tidal.com")
                || !address.startsWith(PATH, pathStart)) {
            return null;
        }
        String rest = address.substring(pathStart + PATH.length());
        String artistId = isId(rest) ? rest : null;
        String moduleId = null;
        if (artistId == null && rest.endsWith("/" + PLAYABLE)) {
            artistId = rest.substring(0, rest.length() - PLAYABLE.length() - 1);
            moduleId = PLAYABLE;
        } else if (artistId == null && rest.endsWith(VIEW_ALL)) {
            moduleId = rest.substring(0, rest.length() - VIEW_ALL.length());
            if (!moduleId.matches("[A-Z_]+")) {
                return null;
            }
        }

        StringBuilder common = new StringBuilder();
        StringBuilder paging = new StringBuilder();
        boolean firstPart = true;
        if (queryStart >= 0) {
            for (String pair : url.substring(queryStart + 1).split("&")) {
                int eq = pair.indexOf('=');
                String key = eq < 0 ? pair : pair.substring(0, eq);
                String value = eq < 0 ? "" : pair.substring(eq + 1);
                if ("artistId".equals(key) && moduleId != null && !PLAYABLE.equals(moduleId)) {
                    artistId = value;
                } else if ("offset".equals(key) || "cursor".equals(key) || "limit".equals(key)) {
                    append(paging, pair);
                    firstPart &= "limit".equals(key) || value.isEmpty() || "0".equals(value);
                } else {
                    append(common, pair);
                }
            }
        }
        if (!isId(artistId)) {
            return null;
        }
        return new ArtistPageUrl(artistId, moduleId, firstPart,
                url.substring(0, pathStart + "/v2/".length()), common.toString(), paging.toString());
    }

    /** The same call for another artist. */
    public String forArtist(String otherId) {
        if (PLAYABLE.equals(moduleId)) {
            return join(join(apiBase + "artist/" + otherId + "/" + PLAYABLE, commonQuery), pagingQuery);
        }
        return moduleId == null
                ? pageOf(otherId)
                : join(rowOf("artist/" + moduleId + VIEW_ALL + "?artistId=" + otherId), pagingQuery);
    }

    /**
     * The same call, starting earlier. The app continues the play queue at the number of songs it
     * already has, which includes songs that TIDAL does not know of.
     */
    public String forArtist(String otherId, int songsAdded) {
        Matcher offset = OFFSET.matcher(pagingQuery);
        if (songsAdded == 0 || !offset.find()) {
            return forArtist(otherId);
        }
        long shifted = Math.max(0, Long.parseLong(offset.group(2)) - songsAdded);
        return new ArtistPageUrl(artistId, moduleId, firstPart, apiBase, commonQuery,
                offset.replaceFirst("$1" + shifted)).forArtist(otherId);
    }

    /** The artist page of {@code id}, in the same country and language. */
    public String pageOf(String id) {
        return join(apiBase + "artist/" + id, commonQuery);
    }

    /** Turns the {@code viewAll} value of a row into a full URL. */
    public String rowOf(String viewAll) {
        return join(apiBase + viewAll, commonQuery);
    }

    /** A later part of a long row. TIDAL sends {@value #PART} entries at a time. */
    String rowOf(String viewAll, int offset) {
        String url = rowOf(viewAll);
        return offset == 0 ? url : join(url, "limit=" + PART + "&offset=" + offset);
    }

    /** Any part of a list, with the size of the parts spelled out. */
    String partOf(String viewAll, int offset) {
        return join(rowOf(viewAll), "limit=" + PART + "&offset=" + offset);
    }

    /** The older credits screen of {@code id}. */
    String contributor(String id) {
        return join(oldApi() + "pages/contributor?artistId=" + id, commonQuery);
    }

    private String oldApi() {
        return apiBase.substring(0, apiBase.length() - "v2/".length()) + "v1/";
    }

    /** Where this part of a long row begins, or 0 when the call does not say. */
    int offset() {
        Matcher offset = OFFSET.matcher(pagingQuery);
        return offset.find() ? Integer.parseInt(offset.group(2)) : 0;
    }

    /** The same call, beginning somewhere else. */
    String at(int offset) {
        boolean says = OFFSET.matcher(pagingQuery).find();
        String paging = says || offset == 0 ? OFFSET.matcher(pagingQuery).replaceFirst("$1" + offset)
                : "limit=" + PART + "&offset=" + offset;
        return new ArtistPageUrl(artistId, moduleId, firstPart, apiBase, commonQuery, paging).forArtist(artistId);
    }

    /** TIDAL's search for "ALBUMS", "TRACKS" or "ARTISTS". The country is added by the app itself unless this call names one. */
    String search(String type, String text) {
        String country = "";
        for (String pair : commonQuery.split("&")) {
            country = pair.startsWith("countryCode=") ? pair : country;
        }
        try {
            return join(oldApi() + "search?types=" + type + "&limit=" + ("ARTISTS".equals(type) ? 50 : 20) + "&offset=0&query="
                    + java.net.URLEncoder.encode(text, "UTF-8"), country);
        } catch (java.io.UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String join(String url, String query) {
        return query.isEmpty() ? url : url + (url.indexOf('?') < 0 ? '?' : '&') + query;
    }

    private static void append(StringBuilder query, String pair) {
        if (!pair.isEmpty()) {
            query.append(query.length() == 0 ? "" : "&").append(pair);
        }
    }

    private static boolean isId(String s) {
        return s != null && s.matches("[0-9]{1,18}");
    }
}
