/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adds the list's releases to the app's API responses, like {@code processApi} of the desktop
 * addon: removed tracks and the list's albums appear on their artists' pages.
 *
 * <p>Called by the app's backend adapter after it converts a response. Its inner Retrofit call
 * holds the request factory, which knows the endpoint template ({@code artists/{artistId}/tracks}),
 * and the call arguments, the first of which is the artist id. Field and method names of Retrofit and the
 * DTOs are obfuscated, so everything is found by type or by {@code @SerializedName}.
 */
@SuppressWarnings("unused")
public final class FcensorApi {
    private static final String ARTIST_TRACKS = "artists/{artistId}/tracks";
    private static final String SEARCH = "search/instant/mixed";
    /** The artist profile loads its blocks by URL: {@code /artists/{id}/tracks}, {@code /artists/{id}/blocks/...}. */
    private static final String ARTIST_URL = "/artists/";
    private static final String ALBUMS_BLOCK = "blocks/artist-albums";
    /**
     * The albums block added to a profile loads the artist's similar-artists carousel, which the
     * server always answers (the albums block of an artist without catalog albums is an error),
     * marked so the hook swaps its items for the list's albums.
     */
    private static final String SIMILAR_BLOCK = "blocks/similar-artists";
    private static final String LIST_ALBUMS_MARKER = "fckcensor-albums";
    private static final String ARTIST_SKELETON = "artists/{artistId}/skeletons/";
    private static final String TRACKS_BLOCK_TYPE = "ARTIST_POPULAR_TRACKS";
    private static final String ALBUMS_BLOCK_TYPE = "ARTIST_ALBUMS";
    private static final String ALBUM_ENTITY_TYPE = "album_item";

    /**
     * The app's own Gson, which has the adapters of its polymorphic DTOs (skeleton blocks,
     * carousel entities); found once in the Retrofit call wrappers.
     */
    private static volatile Object appGson;
    private static int gsonSearches;
    private static final int SEARCH_TRACKS = 10;
    private static final int SEARCH_ALBUMS = 5;
    private static final String ARTIST_PREFIX = "artists/{artistId}/";
    private static final String TRACKS_URL = "https://api.music.yandex.net/tracks?track-ids=";
    private static final String ARTISTS_URL = "https://api.music.yandex.net/artists?artist-ids=";

    private static final String[] HTTP_METHODS = {"GET", "POST", "PUT", "DELETE", "PATCH", "HEAD", "OPTIONS"};

    /** Tracks of the catalog fetched for artist pages, by id; the API object as JSON. */
    private static final Map<String, String> FETCHED = new ConcurrentHashMap<>();
    /** Artists of the list fetched for search results, by id; the API object as JSON. */
    private static final Map<String, String> FETCHED_ARTISTS = new ConcurrentHashMap<>();

    private static volatile Class<?> serializedName;
    private static volatile Method serializedNameValue;

    private FcensorApi() {
    }

    /**
     * Called by the patched Retrofit call before it builds the HTTP request from its arguments.
     *
     * <p>A removed track gets a made-up album, and the app sends track ids as {@code track:album}
     * (likes, history, queues). Yandex rejects the made-up album id, so it is cut from every
     * track id in the arguments, including those inside request bodies.
     */
    public static void request(Object call) {
        if (call == null || !Fcensor.enabled()) {
            return;
        }
        try {
            for (Field field : call.getClass().getDeclaredFields()) {
                if (field.getType() != Object[].class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object[] arguments = (Object[]) field.get(call);
                if (arguments == null) continue;
                for (int i = 0; i < arguments.length; i++) {
                    arguments[i] = withoutSyntheticAlbums(arguments[i], 0);
                }
            }
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot clean a request", t);
        }
    }

    /** The value with made-up album ids cut from its track ids; objects are fixed in place. */
    @SuppressWarnings("unchecked")
    private static Object withoutSyntheticAlbums(Object value, int depth) throws Exception {
        if (value == null || depth > 3) return value;
        if (value instanceof String) return cleanTrackId((String) value);
        if (value instanceof List) {
            List<Object> list = (List<Object>) value;
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                Object fixed = withoutSyntheticAlbums(item, depth + 1);
                if (fixed != item) {
                    try {
                        list.set(i, fixed);
                    } catch (UnsupportedOperationException ignored) {
                    }
                }
            }
            return value;
        }
        if (value instanceof java.util.Collection) {
            for (Object item : (java.util.Collection<Object>) value) withoutSyntheticAlbums(item, depth + 1);
            return value;
        }
        String name = value.getClass().getName();
        if (name.startsWith("java.") || name.startsWith("android.") || value.getClass().isEnum()
                || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        for (Class<?> type = value.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object current = field.get(value);
                Object fixed = withoutSyntheticAlbums(current, depth + 1);
                if (fixed != current) field.set(value, fixed);
            }
        }
        return value;
    }

    /** {@code 123:3000000000000123} becomes {@code 123}; other strings stay the same object. */
    private static String cleanTrackId(String value) {
        int colon = value.indexOf(':');
        if (colon <= 0 || value.length() - colon < 17) return value;
        String album = value.substring(colon + 1);
        try {
            if (Long.parseLong(album) >= FcensorCatalog.ALBUM_ID) return value.substring(0, colon);
        } catch (NumberFormatException ignored) {
        }
        return value;
    }

    /** The patched Retrofit call passes itself and the parsed {@code retrofit2.Response}. */
    public static void response(Object call, Object response) {
        if (call == null || response == null || !Fcensor.enabled()) {
            return;
        }
        try {
            if (appGson == null && gsonSearches++ < 20) findAppGson(call);
            // The adapter keeps Retrofit's call, which has the arguments and the request factory.
            Object inner = call;
            for (Field field : call.getClass().getDeclaredFields()) {
                if (field.getType().getName().equals("retrofit2.Call") && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    Object value = field.get(call);
                    if (value != null) inner = value;
                }
            }
            Object[] arguments = null;
            String template = null;
            Object factory = null;
            for (Field field : inner.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(inner);
                if (value instanceof Object[]) {
                    arguments = (Object[]) value;
                } else if (value != null && template == null) {
                    template = relativeUrl(value);
                    if (template != null) factory = value;
                }
            }
            if (template == null && arguments != null && arguments.length > 0
                    && arguments[0] instanceof String && ((String) arguments[0]).startsWith(ARTIST_URL)) {
                artistBlock((String) arguments[0], response);
                return;
            }
            if (template == null || arguments == null || arguments.length == 0
                    || !(arguments[0] instanceof String)) {
                return;
            }
            if (template.startsWith(SEARCH)) {
                Object searchBody = objectField(response);
                Object searchResult = searchBody != null ? objectField(searchBody) : null;
                if (searchResult != null) addSearchResults(searchResult, queryParameters(factory, arguments));
                return;
            }
            if (!template.startsWith(ARTIST_PREFIX)) {
                return;
            }
            if (template.startsWith(ARTIST_SKELETON)) {
                Object skeletonBody = objectField(response);
                Object skeleton = skeletonBody != null ? objectField(skeletonBody) : null;
                String artistId = null;
                for (Object argument : arguments) {
                    if (argument instanceof String && ((String) argument).matches("\\d+")) {
                        artistId = (String) argument;
                        break;
                    }
                }
                if (skeleton != null && artistId != null) addProfileBlocks(call, skeleton, artistId);
                return;
            }
            String artistId = (String) arguments[0];
            Object body = objectField(response);
            // The backend wrapper is read by its own adapter: its result is its only Object field.
            Object result = body != null ? objectField(body) : null;
            if (result == null) {
                return;
            }
            JSONObject inserts = releases(artistId);
            if (inserts == null) {
                return;
            }
            if (template.startsWith(ARTIST_TRACKS)) {
                addTracks(result, inserts.optJSONArray("tracks"));
            } else if (template.contains("albums")) {
                addAlbums(result, inserts.optJSONArray("albums"));
            }
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot add the list's releases to a response", t);
        }
    }

    /**
     * The request factory's endpoint template: the factory is the object that holds the service
     * method, and the template is its String field that is not the HTTP method.
     */
    private static String relativeUrl(Object factory) throws Exception {
        if (factory instanceof String || factory.getClass().getName().startsWith("java.")) {
            return null;
        }
        boolean holdsMethod = false;
        for (Field field : factory.getClass().getDeclaredFields()) {
            holdsMethod |= field.getType() == Method.class;
        }
        if (!holdsMethod) {
            return null;
        }
        for (Field field : factory.getClass().getDeclaredFields()) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            String value = (String) field.get(factory);
            if (value == null || value.contains("://")) continue;
            boolean method = false;
            for (String name : HTTP_METHODS) method |= name.equals(value);
            if (!method) return value;
        }
        return null;
    }

    /**
     * The request's query parameters by name. The factory holds the API method, whose parameters
     * have Retrofit's {@code @Query("name")}; the annotation class is renamed, but Retrofit itself
     * needs it at run time, so it is found by its {@code value()}.
     */
    private static Map<String, String> queryParameters(Object factory, Object[] arguments) throws Exception {
        Map<String, String> result = new HashMap<>();
        Method api = null;
        for (Field field : factory.getClass().getDeclaredFields()) {
            if (field.getType() != Method.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            api = (Method) field.get(factory);
        }
        if (api == null) return result;
        Annotation[][] parameters = api.getParameterAnnotations();
        for (int i = 0; i < parameters.length && i < arguments.length; i++) {
            if (arguments[i] == null) continue;
            for (Annotation annotation : parameters[i]) {
                try {
                    Object name = annotation.annotationType().getMethod("value").invoke(annotation);
                    if (name instanceof String) result.put((String) name, String.valueOf(arguments[i]));
                } catch (NoSuchMethodException ignored) {
                    // Not a Retrofit annotation.
                }
            }
        }
        return result;
    }

    /** The one instance field typed Object: the body of a response, the result of the wrapper. */
    private static Object objectField(Object response) throws Exception {
        for (Field field : response.getClass().getDeclaredFields()) {
            if (field.getType() == Object.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field.get(response);
            }
        }
        return null;
    }

    private static void addTracks(Object page, JSONArray inserts) throws Exception {
        Field listField = jsonFieldOf(page.getClass(), "tracks");
        if (listField == null || inserts == null || inserts.length() == 0 || !firstPage(page)) {
            return;
        }
        Type itemType = itemType(listField);
        List<Object> list = mutableList(page, listField);

        Set<String> present = new HashSet<>();
        for (Object item : list) present.add(item != null ? Fcensor.dtoId(item) : null);
        List<JSONObject> missing = new ArrayList<>();
        List<String> fetch = new ArrayList<>();
        for (int i = 0; i < inserts.length(); i++) {
            JSONObject insert = inserts.getJSONObject(i);
            String id = insert.getString("id");
            if (present.contains(id)) continue;
            missing.add(insert);
            if (!isListOnly(id) && !FETCHED.containsKey(id)) fetch.add(id);
        }
        if (missing.isEmpty()) return;
        fetchTracks(fetch);

        int added = 0;
        for (JSONObject insert : missing) {
            String id = insert.getString("id");
            String json = isListOnly(id) ? Fcensor.listTrack(id, null, null).toString() : FETCHED.get(id);
            if (json == null) continue;
            Object dto = Fcensor.gsonFromJson(json, itemType);
            if (dto == null) continue;
            insertAt(list, dto, insert.has("index") ? insert.getInt("index") : -1);
            added++;
        }
        if (added > 0) {
            adjustPager(page, added);
            Log.d(Fcensor.TAG, "Added " + added + " track(s) to an artist page");
        }
    }

    private static void addAlbums(Object page, JSONArray inserts) throws Exception {
        Field listField = jsonFieldOf(page.getClass(), "albums");
        if (listField == null || inserts == null || inserts.length() == 0 || !firstPage(page)) {
            return;
        }
        Type itemType = itemType(listField);
        List<Object> list = mutableList(page, listField);
        Set<String> present = new HashSet<>();
        for (Object item : list) present.add(item != null ? Fcensor.dtoId(item) : null);

        int added = 0;
        for (int i = 0; i < inserts.length(); i++) {
            JSONObject insert = inserts.getJSONObject(i);
            String id = insert.getString("id");
            if (present.contains(id)) continue;
            JSONObject album = Fcensor.albumJson(id);
            if (album == null) continue;
            album.remove("volumes");
            Object dto = Fcensor.gsonFromJson(album.toString(), itemType);
            if (dto == null) continue;
            insertAt(list, dto, insert.has("index") ? insert.getInt("index") : 0);
            added++;
        }
        if (added > 0) {
            adjustPager(page, added);
            Log.d(Fcensor.TAG, "Added " + added + " album(s) to an artist page");
        }
    }

    /**
     * Search: the list's artists, its removed and renamed tracks and its own albums, which the
     * catalog search cannot find, like the desktop addon's search merge. Every word of the query
     * must occur in the title or artists; exact titles come first, then titles that start with the
     * query. An artist must be named exactly like the query. Only the kinds of items the request
     * asks for are added, after the first result and on the first page only.
     */
    private static void addSearchResults(Object page, Map<String, String> query) throws Exception {
        Field listField = jsonFieldOf(page.getClass(), "results");
        if (listField == null) return;
        String pageNumber = FcensorSearch.value(query, "page");
        if (!pageNumber.isEmpty() && !pageNumber.equals("0")) return;
        Set<String> kinds = FcensorSearch.kinds(query);
        String text = FcensorSearch.normalize(query.get("text"));
        if (kinds.isEmpty() || text.isEmpty()) return;
        String artistId = FcensorSearch.value(query, "artistId");

        SearchIndex index = searchIndex();
        Map<String, String> artists = kinds.contains(FcensorSearch.ARTIST) ? index.artists.get(text) : null;
        List<SearchEntry> tracks = new ArrayList<>();
        List<SearchEntry> albums = new ArrayList<>();
        for (SearchEntry entry : index.entries) {
            if (!kinds.contains(entry.album ? FcensorSearch.ALBUM : FcensorSearch.TRACK)) continue;
            if (!artistId.isEmpty() && !entry.artistIds.contains(artistId)) continue;
            if (FcensorSearch.matches(entry.key, text)) (entry.album ? albums : tracks).add(entry);
        }
        if (artists == null && tracks.isEmpty() && albums.isEmpty()) return;
        Comparator<SearchEntry> byScore = (a, b) -> Integer.compare(a.score(text), b.score(text));
        Collections.sort(tracks, byScore);
        Collections.sort(albums, byScore);

        Type itemType = itemType(listField);
        Set<String> present = presentIds(page);
        List<String> fetch = new ArrayList<>();
        for (int i = 0; i < tracks.size() && i < SEARCH_TRACKS; i++) {
            SearchEntry entry = tracks.get(i);
            if (!entry.details && !isListOnly(entry.id) && !FETCHED.containsKey(entry.id)) fetch.add(entry.id);
        }
        fetchTracks(fetch);

        List<Object> add = new ArrayList<>();
        if (artists != null) {
            for (Map.Entry<String, String> artist : artists.entrySet()) {
                if (present.contains(FcensorSearch.ARTIST + ":" + artist.getKey())) continue;
                addResult(add, FcensorSearch.ARTIST, artistJson(artist.getKey(), artist.getValue()), itemType);
            }
        }
        for (int i = 0; i < tracks.size() && i < SEARCH_TRACKS; i++) {
            SearchEntry entry = tracks.get(i);
            if (present.contains(FcensorSearch.TRACK + ":" + entry.id)) continue;
            JSONObject track = entry.details ? FcensorCatalog.track(entry.id)
                    : FETCHED.containsKey(entry.id) ? new JSONObject(FETCHED.get(entry.id))
                    : Fcensor.listTrack(entry.id, null, null);
            addResult(add, FcensorSearch.TRACK, track, itemType);
        }
        for (int i = 0; i < albums.size() && i < SEARCH_ALBUMS; i++) {
            String id = albums.get(i).id;
            if (present.contains(FcensorSearch.ALBUM + ":" + id)) continue;
            JSONObject album = Fcensor.albumJson(id);
            if (album != null) album.remove("volumes");
            addResult(add, FcensorSearch.ALBUM, album, itemType);
        }
        if (add.isEmpty()) return;
        List<Object> list = mutableList(page, listField);
        list.addAll(Math.min(1, list.size()), add);
    }

    private static void addResult(List<Object> add, String kind, JSONObject value, Type itemType) throws Exception {
        if (value == null) return;
        Object dto = Fcensor.gsonFromJson(new JSONObject().put("type", kind).put(kind, value).toString(), itemType);
        if (dto != null) add.add(dto);
    }

    /**
     * The service's own results as {@code kind:id}. The best result is in a list of its own, as
     * {@code best_result_track} (the track itself) or {@code best_result_artist} (an object with
     * the artist in it).
     */
    private static Set<String> presentIds(Object page) throws Exception {
        Set<String> present = new HashSet<>();
        for (String name : new String[]{"results", "bestResults"}) {
            Object items = jsonField(page, name);
            if (!(items instanceof List)) continue;
            for (Object item : (List<?>) items) {
                if (item == null) continue;
                for (String kind : new String[]{FcensorSearch.ARTIST, FcensorSearch.TRACK, FcensorSearch.ALBUM}) {
                    Object value = jsonField(item, kind);
                    if (value == null) value = jsonField(item, "best_result_" + kind);
                    if (value == null) continue;
                    Object nested = jsonField(value, kind);
                    String id = nested != null ? Fcensor.dtoId(nested) : null;
                    if (id == null) id = Fcensor.dtoId(value);
                    if (id != null) present.add(kind + ":" + id);
                }
            }
        }
        return present;
    }

    /** The API's artist object, with the cover; only the list's id and name when it cannot be loaded. */
    private static JSONObject artistJson(String id, String name) throws Exception {
        String known = FETCHED_ARTISTS.get(id);
        if (known != null) return new JSONObject(known);
        try {
            String body = Fcensor.httpGet(ARTISTS_URL + id);
            JSONArray result = body != null ? new JSONObject(body).optJSONArray("result") : null;
            JSONObject artist = result != null ? result.optJSONObject(0) : null;
            if (artist != null && id.equals(artist.optString("id"))) {
                FETCHED_ARTISTS.put(id, artist.toString());
                return artist;
            }
        } catch (org.json.JSONException e) {
            Log.w(Fcensor.TAG, "Cannot read artist " + id, e);
        }
        return new JSONObject().put("id", id).put("name", name).put("available", true);
    }

    private static final class SearchEntry {
        final String id;
        final boolean album;
        /** Known only from {@link FcensorCatalog}: a removed track the list gives no title. */
        final boolean details;
        final String title;
        final String key;
        final Set<String> artistIds = new HashSet<>();

        SearchEntry(String id, boolean album, boolean details, JSONObject source) {
            this.id = id;
            this.album = album;
            this.details = details;
            this.title = FcensorSearch.normalize(source.optString("title", ""));
            StringBuilder text = new StringBuilder(source.optString("title", ""))
                    .append(' ').append(source.optString("version", ""));
            JSONArray artists = source.optJSONArray("artists");
            for (int i = 0; artists != null && i < artists.length(); i++) {
                JSONObject artist = artists.optJSONObject(i);
                if (artist == null) continue;
                text.append(' ').append(artist.optString("name", ""));
                artistIds.add(artist.optString("id", ""));
            }
            this.key = FcensorSearch.normalize(text.toString());
        }

        int score(String query) {
            return title.equals(query) ? 0 : title.startsWith(query) ? 1 : 2;
        }
    }

    private static final class SearchIndex {
        final Map<String, String> metadata;
        final int details;
        final List<SearchEntry> entries = new ArrayList<>();
        /** Normalized name to the artists with that name, id to name. */
        final Map<String, Map<String, String>> artists = new HashMap<>();

        SearchIndex(Map<String, String> metadata, int details) {
            this.metadata = metadata;
            this.details = details;
        }

        void addArtists(JSONArray source) {
            for (int i = 0; source != null && i < source.length(); i++) {
                JSONObject artist = source.optJSONObject(i);
                if (artist == null || artist.optBoolean("various")) continue;
                String id = artist.optString("id", "");
                String name = artist.optString("name", "");
                String key = FcensorSearch.normalize(name);
                if (key.isEmpty() || !FcensorSearch.isCatalogId(id)) continue;
                Map<String, String> same = artists.get(key);
                if (same == null) artists.put(key, same = new LinkedHashMap<>());
                if (!same.containsKey(id)) same.put(id, name);
            }
        }
    }

    private static volatile SearchIndex searchIndex;

    /**
     * The searchable entries: list tracks the list gives a title (removed or renamed tracks and
     * the list's own tracks), the list's own albums, and the removed tracks only the saved track
     * details have a title for. Artists come from all of them and from the details of every track.
     * Rebuilt when the list or the details are reloaded; without details it has the list's part.
     */
    private static SearchIndex searchIndex() throws Exception {
        FcensorCatalog.ready();
        Map<String, String> metadata = Fcensor.metadata;
        int details = FcensorCatalog.revision();
        SearchIndex index = searchIndex;
        if (index != null && index.metadata == metadata && index.details == details) return index;
        index = new SearchIndex(metadata, details);
        Set<String> titled = new HashSet<>();
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            JSONObject meta = new JSONObject(entry.getValue());
            index.addArtists(meta.optJSONArray("artists"));
            if (meta.optString("title", "").isEmpty()) continue;
            titled.add(entry.getKey());
            index.entries.add(new SearchEntry(entry.getKey(), false, false, meta));
        }
        for (Map.Entry<String, String> entry : Fcensor.albums.entrySet()) {
            JSONObject album = new JSONObject(entry.getValue());
            index.addArtists(album.optJSONArray("artists"));
            if (album.optString("title", "").isEmpty()) continue;
            index.entries.add(new SearchEntry(entry.getKey(), true, false, album));
        }
        for (String id : Fcensor.replacedTracks()) {
            JSONObject track = FcensorCatalog.details(id);
            if (track == null) continue;
            index.addArtists(track.optJSONArray("artists"));
            if (titled.contains(id) || !track.optBoolean("removed")
                    || track.optString("title", "").isEmpty()) continue;
            index.entries.add(new SearchEntry(id, false, true, track));
        }
        searchIndex = index;
        return index;
    }

    /**
     * What is added to an artist's pages: the list's releases and, at the end, the removed tracks
     * only the saved details know. Null when there is nothing to add.
     */
    private static JSONObject releases(String artistId) throws Exception {
        String own = Fcensor.artists.get(artistId);
        JSONObject result = own != null ? new JSONObject(own) : new JSONObject();
        JSONArray tracks = result.optJSONArray("tracks");
        Set<String> known = new HashSet<>();
        for (int i = 0; tracks != null && i < tracks.length(); i++) {
            known.add(tracks.getJSONObject(i).getString("id"));
        }
        for (SearchEntry entry : searchIndex().entries) {
            if (!entry.details || !entry.artistIds.contains(artistId) || !known.add(entry.id)) continue;
            if (tracks == null) result.put("tracks", tracks = new JSONArray());
            tracks.put(new JSONObject().put("id", entry.id));
        }
        return result.length() > 0 ? result : null;
    }

    /**
     * A block of the artist profile, loaded by URL: the popular tracks block gets the list's
     * tracks like the artist's track list, the albums carousel gets the list's own albums.
     */
    private static void artistBlock(String url, Object response) throws Exception {
        String path = url.substring(ARTIST_URL.length()).split("\\?")[0];
        int slash = path.indexOf('/');
        if (slash <= 0) return;
        String artistId = path.substring(0, slash);
        String block = path.substring(slash + 1);
        JSONObject inserts = releases(artistId);
        if (inserts == null) return;
        Object body = objectField(response);
        Object result = body != null ? objectField(body) : null;
        if (result == null) return;
        if (block.equals("tracks")) {
            addTracks(result, inserts.optJSONArray("tracks"));
        } else if (block.equals(ALBUMS_BLOCK)) {
            addCarouselAlbums(result, inserts.optJSONArray("albums"));
        } else if (block.equals(SIMILAR_BLOCK) && url.contains(LIST_ALBUMS_MARKER)) {
            Field items = jsonFieldOf(result.getClass(), "items");
            if (items != null) mutableList(result, items).clear();
            addCarouselAlbums(result, inserts.optJSONArray("albums"));
        }
    }

    /** Find the app's Gson: the instance with the most adapter factories reachable from a call. */
    private static void findAppGson(Object root) {
        try {
            Class<?> gsonClass = Class.forName("com.google.gson.Gson");
            Object[] best = {null};
            int[] bestFactories = {-1};
            java.util.IdentityHashMap<Object, Boolean> seen = new java.util.IdentityHashMap<>();
            walkForGson(root, gsonClass, 0, seen, best, bestFactories);
            if (best[0] != null) appGson = best[0];
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot find the app's Gson", t);
        }
    }

    private static void walkForGson(Object value, Class<?> gsonClass, int depth,
                                    java.util.IdentityHashMap<Object, Boolean> seen,
                                    Object[] best, int[] bestFactories) throws Exception {
        if (value == null || depth > 4 || seen.put(value, Boolean.TRUE) != null) return;
        Class<?> type = value.getClass();
        if (gsonClass.isInstance(value)) {
            int factories = 0;
            for (Field field : gsonClass.getDeclaredFields()) {
                if (field.getType() == List.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    Object list = field.get(value);
                    if (list instanceof List) factories = Math.max(factories, ((List<?>) list).size());
                }
            }
            if (factories > bestFactories[0]) {
                bestFactories[0] = factories;
                best[0] = value;
            }
            return;
        }
        if (type.isPrimitive() || type.isEnum() || value instanceof String || value instanceof Number) return;
        if (value instanceof List) {
            for (Object item : (List<?>) value) walkForGson(item, gsonClass, depth + 1, seen, best, bestFactories);
            return;
        }
        if (type.getName().startsWith("java.") || type.getName().startsWith("android.")) return;
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                walkForGson(field.get(value), gsonClass, depth + 1, seen, best, bestFactories);
            }
        }
    }

    /**
     * The profile of an artist whose catalog releases are all removed has no tracks and no
     * albums block: the server leaves empty blocks out. For an artist the list adds releases to,
     * the missing blocks are added to the profile's artist tab, shaped like the server's; they
     * then load {@code /artists/{id}/tracks} and the albums block, which get the list's releases.
     */
    private static void addProfileBlocks(Object call, Object skeleton, String artistId) throws Exception {
        JSONObject inserts = releases(artistId);
        Object gson = appGson;
        if (inserts == null || gson == null) return;
        boolean wantTracks = inserts.optJSONArray("tracks") != null;
        boolean wantAlbums = inserts.optJSONArray("albums") != null;
        if (!wantTracks && !wantAlbums) return;

        // The blocks list to extend: the first tab's blocks, or the skeleton's own blocks.
        Field topField = jsonFieldOf(skeleton.getClass(), "blocks");
        if (topField == null) return;
        Object top = topField.get(skeleton);
        Object owner = skeleton;
        Field blocksField = topField;
        if (top instanceof List) {
            for (Object block : (List<?>) top) {
                Object data = block != null ? jsonField(block, "data") : null;
                Object tabs = data != null ? jsonField(data, "tabs") : null;
                if (tabs instanceof List && !((List<?>) tabs).isEmpty() && ((List<?>) tabs).get(0) != null) {
                    Object tab = ((List<?>) tabs).get(0);
                    Field tabBlocks = jsonFieldOf(tab.getClass(), "blocks");
                    if (tabBlocks != null) {
                        owner = tab;
                        blocksField = tabBlocks;
                    }
                    break;
                }
            }
        }
        List<Object> blocks = mutableList(owner, blocksField);
        Set<String> types = new HashSet<>();
        for (Object block : blocks) {
            if (block == null) continue;
            JSONObject json = new JSONObject(Fcensor.gsonToJson(block));
            types.add(json.optString("type"));
        }
        Type blockType = itemType(blocksField);
        int position = 0;
        if (wantTracks && !types.contains(TRACKS_BLOCK_TYPE)) {
            Object block = parseBlock(call, profileBlock(artistId, TRACKS_BLOCK_TYPE,
                    "artist_popular_tracks", "Популярные треки", "/artists/" + artistId + "/tracks", "tracks").toString(), blockType);
            if (block != null) blocks.add(position++, block);
        }
        if (wantAlbums && !types.contains(ALBUMS_BLOCK_TYPE)) {
            Object block = parseBlock(call, profileBlock(artistId, ALBUMS_BLOCK_TYPE,
                    "artist_albums", "Альбомы", "/artists/" + artistId + "/" + SIMILAR_BLOCK + "?" + LIST_ALBUMS_MARKER + "=1", "albums").toString(), blockType);
            if (block != null) blocks.add(position, block);
        }
    }

    /**
     * Skeleton blocks are an interface the app parses with its skeleton Gson, a separate instance
     * with the skeleton adapter registered. Every Gson reachable from the call is tried once; the
     * one that parses a block is kept.
     */
    private static volatile Object skeletonGson;

    private static Object parseBlock(Object call, String json, Type type) throws Exception {
        Object known = skeletonGson;
        if (known != null) return Fcensor.gsonFromJson(known, json, type);
        Class<?> gsonClass = Class.forName("com.google.gson.Gson");
        List<Object> found = new ArrayList<>();
        collectGsons(call, gsonClass, 0, new java.util.IdentityHashMap<>(), found);
        for (Object candidate : found) {
            try {
                Object block = Fcensor.gsonFromJson(candidate, json, type);
                if (block != null) {
                    skeletonGson = candidate;
                    return block;
                }
            } catch (Exception ignored) {
                // Not the skeleton Gson.
            }
        }
        Log.w(Fcensor.TAG, "No Gson can parse a profile block");
        return null;
    }

    private static void collectGsons(Object value, Class<?> gsonClass, int depth,
                                     java.util.IdentityHashMap<Object, Boolean> seen, List<Object> found) {
        if (value == null || depth > 7 || seen.put(value, Boolean.TRUE) != null) return;
        if (gsonClass.isInstance(value)) {
            found.add(value);
            return;
        }
        Class<?> type = value.getClass();
        if (type.isPrimitive() || type.isEnum() || value instanceof CharSequence || value instanceof Number) return;
        if (value instanceof Iterable) {
            for (Object item : (Iterable<?>) value) collectGsons(item, gsonClass, depth + 1, seen, found);
            return;
        }
        if (value instanceof java.util.Map) {
            for (Object item : ((java.util.Map<?, ?>) value).values()) collectGsons(item, gsonClass, depth + 1, seen, found);
            return;
        }
        if (type.isArray()) {
            if (!type.getComponentType().isPrimitive()) {
                for (Object item : (Object[]) value) collectGsons(item, gsonClass, depth + 1, seen, found);
            }
            return;
        }
        String name = type.getName();
        if (name.startsWith("java.") || name.startsWith("android.") || name.startsWith("kotlin.")) return;
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    collectGsons(field.get(value), gsonClass, depth + 1, seen, found);
                } catch (Throwable ignored) {
                    // Inaccessible field.
                }
            }
        }
    }

    /** A profile block in the server's shape: loads {@code uri}, "view all" opens the artist's list. */
    private static JSONObject profileBlock(String artistId, String type, String id, String title,
                                           String uri, String all) throws Exception {
        JSONObject data = new JSONObject()
                .put("showPolicy", "SHOW_AND_LOAD")
                .put("source", new JSONObject().put("count", 0).put("uri", uri))
                .put("title", title)
                .put("viewAllAction", new JSONObject()
                        .put("deeplink", "yandexmusic://artist/" + artistId + "/all/" + all)
                        .put("weblink", "/artist/" + artistId + "/" + all));
        return new JSONObject().put("data", data).put("id", id).put("type", type);
    }

    /**
     * The albums carousel holds polymorphic entities, so a list album is made from an album
     * entity already in it: same class and shape, with the album's id, title, cover and artists
     * replaced and the other album's extras (trailer, restrictions) dropped.
     */
    private static void addCarouselAlbums(Object carousel, JSONArray inserts) throws Exception {
        Field listField = jsonFieldOf(carousel.getClass(), "items");
        if (listField == null || inserts == null || inserts.length() == 0) return;
        List<Object> list = mutableList(carousel, listField);
        Object template = null;
        JSONObject templateJson = null;
        Set<String> present = new HashSet<>();
        for (Object item : list) {
            if (item == null) continue;
            JSONObject json = new JSONObject(Fcensor.gsonToJson(item));
            JSONObject data = json.optJSONObject("data");
            JSONObject album = data != null ? data.optJSONObject("album") : null;
            if (album == null) continue;
            present.add(album.optString("id"));
            if (template == null) {
                template = item;
                templateJson = json;
            }
        }
        Object gson = appGson;
        if (template == null && gson == null) return;

        int added = 0;
        for (int i = 0; i < inserts.length(); i++) {
            JSONObject insert = inserts.getJSONObject(i);
            String id = insert.getString("id");
            if (present.contains(id)) continue;
            JSONObject source = Fcensor.albumJson(id);
            if (source == null) continue;
            JSONObject json = templateJson != null ? new JSONObject(templateJson.toString()) : new JSONObject()
                    .put("type", ALBUM_ENTITY_TYPE)
                    .put("data", new JSONObject()
                            .put("album", new JSONObject().put("albumType", "album").put("cover", new JSONObject()))
                            .put("artists", new JSONArray().put(new JSONObject())));
            JSONObject data = json.getJSONObject("data");
            data.remove("trailer");
            JSONObject album = data.getJSONObject("album");
            album.remove("contentRestrictions");
            album.put("id", id);
            album.put("title", source.optString("title", ""));
            JSONObject cover = album.optJSONObject("cover");
            if (cover != null) {
                for (java.util.Iterator<String> keys = cover.keys(); keys.hasNext(); ) {
                    String key = keys.next();
                    if (key.toLowerCase(Locale.ROOT).contains("uri")) cover.put(key, source.optString("coverUri", ""));
                }
                if (!cover.has("uri") && source.has("coverUri")) cover.put("uri", source.optString("coverUri"));
            }
            JSONArray artists = source.optJSONArray("artists");
            JSONArray templateArtists = data.optJSONArray("artists");
            if (artists != null && templateArtists != null && templateArtists.length() > 0) {
                JSONArray replaced = new JSONArray();
                for (int a = 0; a < artists.length(); a++) {
                    JSONObject artist = artists.optJSONObject(a);
                    if (artist == null) continue;
                    JSONObject copy = new JSONObject(templateArtists.getJSONObject(0).toString());
                    copy.remove("contentRestrictions");
                    copy.put("id", artist.optString("id"));
                    copy.put("name", artist.optString("name"));
                    replaced.put(copy);
                }
                data.put("artists", replaced);
            }
            Object dto = template != null
                    ? Fcensor.gsonFromJson(json.toString(), template.getClass())
                    : Fcensor.gsonFromJson(gson, json.toString(), itemType(listField));
            if (dto == null) continue;
            insertAt(list, dto, insert.has("index") ? insert.getInt("index") : -1);
            added++;
        }
    }

    /** Ids from the list's own ranges, which the catalog does not have. */
    private static boolean isListOnly(String id) {
        try {
            return Long.parseLong(id) >= 600_000_000_000_000L;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    /** The API's track objects of catalog tracks, fetched once per id, like the desktop addon. */
    private static void fetchTracks(List<String> ids) throws Exception {
        for (int start = 0; start < ids.size(); start += 50) {
            List<String> chunk = ids.subList(start, Math.min(ids.size(), start + 50));
            String body = Fcensor.httpGet(TRACKS_URL + URLEncoder.encode(TextUtils.join(",", chunk), "UTF-8"));
            if (body == null) return;
            JSONArray result = new JSONObject(body).optJSONArray("result");
            for (int i = 0; result != null && i < result.length(); i++) {
                JSONObject track = result.optJSONObject(i);
                if (track != null && track.has("id")) FETCHED.put(track.getString("id"), track.toString());
            }
        }
    }

    /** Like the desktop addon: a negative index counts from the end, -1 appends. */
    private static void insertAt(List<Object> list, Object item, int index) {
        int i = index < 0 ? list.size() + index + 1 : index;
        list.add(Math.max(0, Math.min(list.size(), i)), item);
    }

    /** Only the first page gets the inserts; a page without a pager is the whole list. */
    private static boolean firstPage(Object page) throws Exception {
        Object pager = jsonField(page, "pager");
        if (pager == null) return true;
        Object number = jsonField(pager, "page");
        return !(number instanceof Number) || ((Number) number).intValue() == 0;
    }

    /**
     * Counts the inserts in the total, so the app still loads every page of the server's list.
     * The page size stays: the app computes the next page from it, and a changed size makes it
     * request pages that never line up, without end.
     */
    private static void adjustPager(Object page, int added) throws Exception {
        Object pager = jsonField(page, "pager");
        if (pager == null) return;
        Field total = jsonFieldOf(pager.getClass(), "total");
        if (total != null) {
            Object value = total.get(pager);
            if (value instanceof Number) total.set(pager, box(total.getType(), ((Number) value).intValue() + added));
        }
    }

    private static Object box(Class<?> type, int value) {
        return type == Long.class || type == long.class ? (Object) (long) value : (Object) value;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> mutableList(Object owner, Field field) throws Exception {
        Object value = field.get(owner);
        List<Object> list = value instanceof List ? new ArrayList<>((List<Object>) value) : new ArrayList<>();
        field.set(owner, list);
        return list;
    }

    private static Type itemType(Field field) {
        Type type = field.getGenericType();
        if (type instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
            if (arguments.length == 1) return arguments[0];
        }
        throw new IllegalStateException("No item type for " + field);
    }

    private static Object jsonField(Object owner, String name) throws Exception {
        Field field = jsonFieldOf(owner.getClass(), name);
        return field != null ? field.get(owner) : null;
    }

    private static final Map<String, Field> FIELDS = new ConcurrentHashMap<>();
    private static final Field NONE;

    static {
        try {
            NONE = FcensorApi.class.getDeclaredField("FETCHED");
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The field of a class with the given JSON name, cached per class and name. */
    @SuppressWarnings("unchecked")
    static Field jsonFieldOf(Class<?> type, String name) throws Exception {
        String key = type.getName() + '#' + name;
        Field cached = FIELDS.get(key);
        if (cached != null) return cached == NONE ? null : cached;
        if (serializedName == null) {
            serializedName = Class.forName("com.google.gson.annotations.SerializedName");
            serializedNameValue = serializedName.getMethod("value");
        }
        Field found = null;
        for (Class<?> current = type; current != null && found == null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                Annotation annotation = field.getAnnotation((Class<? extends Annotation>) serializedName);
                if (annotation != null && name.equals(serializedNameValue.invoke(annotation))) {
                    field.setAccessible(true);
                    found = field;
                    break;
                }
            }
        }
        // Builds that keep the DTO field names have no annotations: Gson uses the names.
        for (Class<?> current = type; current != null && found == null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.getName().equals(name) && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    found = field;
                    break;
                }
            }
        }
        FIELDS.put(key, found != null ? found : NONE);
        return found;
    }
}
