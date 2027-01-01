package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import app.voidhack.extension.applemusic.shared.AmpCatalog;
import app.voidhack.extension.applemusic.shared.PublicCatalogHttp;

public final class AppleMusicSearch {
    static final int CANDIDATE_LIMIT = PublicCatalogHttp.CANDIDATE_LIMIT;
    private static final String ITUNES = "https://itunes.apple.com/";
    private static final Pattern ID = Pattern.compile("[1-9][0-9]{0,17}");
    private static final Pattern EDITION = Pattern.compile(
            "\\s+(?:- (?:single|ep)|[\\[(](?:deluxe(?: edition)?|(?:[0-9]{4} )?remaster(?:ed)?(?: [0-9]{4})?)[\\])])$");
    final String country;
    private final RecommendationEngine.Catalog catalog;

    public static final class Song {
        public final String id, title, artist, genre, album, artwork, url;
        final String artistTitle;
        private final String recording;

        public Song(String id, String title, String artist, String genre, String album, String artwork, String url) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.genre = genre;
            this.album = album;
            this.artwork = artwork;
            this.url = url;
            artistTitle = key(artist) + "\n" + key(title);
            // A single and an album can list the same recording under different catalog IDs.
            recording = UUID.nameUUIDFromBytes(artistTitle.getBytes(StandardCharsets.UTF_8)).toString();
        }

        public void rememberIn(Set<String> recent) {
            recent.add(id);
            recent.add(recording);
        }

        boolean seenIn(Set<String> recent) {
            return recent.contains(id) || recent.contains(recording);
        }
    }

    AppleMusicSearch(String region, RecommendationEngine.Catalog catalog) {
        country = region != null && region.matches("[a-zA-Z]{2}") ? region.toLowerCase(Locale.ROOT) : "us";
        this.catalog = catalog;
    }

    List<Song> find(String artist, String album) throws IOException, JSONException, InterruptedException {
        String artistKey = key(artist);
        if (artistKey.isEmpty()) return Collections.emptyList();
        String albumKey = albumKey(album);
        String term = Normalizer.normalize(artist + (albumKey.isEmpty() ? "" : " " + album),
                Normalizer.Form.NFKC).trim().replaceAll("\\s+", " ");
        String url = ITUNES + "search?country=" + country + "&media=music&entity=song&limit=" + CANDIDATE_LIMIT
                + (albumKey.isEmpty() ? "&attribute=artistTerm" : "") + "&term=" + URLEncoder.encode(term, "UTF-8");
        JSONArray results = catalog.get(url).getJSONArray("results");
        Map<String, Song> matches = new LinkedHashMap<>();
        Set<String> titles = new HashSet<>();
        String artistId = "";
        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.optJSONObject(i);
            Song song = song(item);
            if (song == null || !artistKey.equals(key(song.artist))) continue;
            if (!albumKey.isEmpty() && !albumKey.equals(albumKey(song.album))) continue;
            // An exact name can still identify multiple artists. Never guess between them.
            String id = item.optString("artistId");
            if (ID.matcher(id).matches()) {
                if (!artistId.isEmpty() && !artistId.equals(id)) return Collections.emptyList();
                artistId = id;
            }
            if (matches.size() < CANDIDATE_LIMIT && !matches.containsKey(song.id) && titles.add(key(song.title))) {
                matches.put(song.id, song);
            }
        }
        return new ArrayList<>(matches.values());
    }

    List<Song> chart(String genre) throws IOException, JSONException, InterruptedException {
        int genreId = genreId(genre);
        if (genreId == 0) return Collections.emptyList();
        JSONObject feed = catalog.get(ITUNES + country + "/rss/topsongs/limit=" + CANDIDATE_LIMIT
                + "/genre=" + genreId + "/json").getJSONObject("feed");
        JSONArray entries = feed.optJSONArray("entry");
        if (entries == null) return Collections.emptyList();
        Set<String> ids = new LinkedHashSet<>();
        for (int i = 0; i < entries.length() && ids.size() < CANDIDATE_LIMIT; i++) {
            JSONObject entry = entries.optJSONObject(i);
            JSONObject id = entry == null ? null : entry.optJSONObject("id");
            JSONObject attributes = id == null ? null : id.optJSONObject("attributes");
            if (attributes == null) continue;
            String value = attributes.optString("im:id");
            if (ID.matcher(value).matches()) ids.add(value);
        }
        if (ids.isEmpty()) return Collections.emptyList();

        // The sales chart lacks streaming availability. Check all ranked IDs in one storefront lookup.
        JSONArray results = catalog.get(ITUNES + "lookup?country=" + country + "&id=" + String.join(",", ids))
                .getJSONArray("results");
        Map<String, Song> available = new LinkedHashMap<>();
        for (int i = 0; i < results.length(); i++) {
            Song song = song(results.optJSONObject(i));
            if (song != null) available.put(song.id, song);
        }
        List<Song> ranked = new ArrayList<>();
        for (String id : ids) {
            Song song = available.get(id);
            if (song != null) ranked.add(song);
        }
        return ranked;
    }

    private Song song(JSONObject item) {
        if (item == null || !"track".equals(item.optString("wrapperType"))
                || !"song".equals(item.optString("kind")) || !item.optBoolean("isStreamable")) return null;
        String id = item.optString("trackId");
        String artist = text(item, "artistName");
        String title = text(item, "trackName");
        if (!ID.matcher(id).matches() || artist.isEmpty() || title.isEmpty()) return null;
        String art = AmpCatalog.normalizeArtworkUrl(text(item, "artworkUrl100"), 300);
        return new Song(id, title, artist, text(item, "primaryGenreName"), text(item, "collectionName"),
                art, songUrl(id));
    }

    String songUrl(String id) {
        return "https://music.apple.com/" + country + "/song/" + id;
    }

    static String albumKey(String album) {
        return EDITION.matcher(key(album)).replaceFirst("");
    }

    private static String text(JSONObject item, String field) {
        Object value = item.opt(field);
        return value instanceof String ? ((String) value).trim() : "";
    }

    static String key(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT)
                .replace('’', '\'').replace('‐', '-').replace('–', '-').replace('—', '-')
                .trim().replaceAll("\\s+", " ");
    }

    // Apple genre IDs from the iTunes genres feed (Music, id 34). Unknown tags have no chart.
    static int genreId(String genre) {
        switch (key(genre).replaceAll("[ /&-]", "")) {
            case "blues": case "ブルース": return 2;
            case "classical": case "クラシック": return 5;
            case "country": case "カントリー": return 6;
            case "electronic": case "エレクトロニック": return 7;
            case "holiday": case "ホリデー": return 8;
            case "singersongwriter": case "シンガーソングライター": return 10;
            case "jazz": case "ジャズ": return 11;
            case "latin": case "ラテン": return 12;
            case "newage": case "ニューエイジ": return 13;
            case "pop": case "ポップ": return 14;
            case "rb": case "rbsoul": case "rbソウル": return 15;
            case "soundtrack": case "サウンドトラック": return 16;
            case "dance": case "ダンス": return 17;
            case "hiphop": case "hiphoprap": case "ヒップホップ": case "ヒップホップラップ": return 18;
            case "world": case "worldwide": case "ワールド": return 19;
            case "alternative": case "オルタナティブ": return 20;
            case "rock": case "ロック": return 21;
            case "vocal": case "ヴォーカル": return 23;
            case "reggae": case "レゲエ": return 24;
            case "easylistening": case "イージーリスニング": return 25;
            case "jpop": case "jポップ": return 27;
            case "enka": case "演歌": return 28;
            case "anime": case "アニメ": case "アニソン": return 29;
            case "kayokyoku": case "歌謡曲": return 30;
            case "kpop": case "kポップ": return 51;
            case "instrumental": case "インストゥルメンタル": return 53;
            case "indierock": case "インディーロック": return 1004;
            case "punk": case "パンク": return 1006;
            case "house": case "ハウス": return 1048;
            case "techno": case "テクノ": return 1050;
            case "trance": case "トランス": return 1051;
            case "ambient": case "アンビエント": return 1056;
            case "electronica": case "エレクトロニカ": return 1058;
            case "rap": case "ラップ": return 1076;
            case "soul": case "ソウル": return 1143;
            case "hardrock": case "ハードロック": return 1152;
            case "metal": case "heavymetal": case "メタル": case "ヘヴィメタル": return 1153;
            case "mandopop": case "マンドポップ": return 1253;
            case "folk": case "フォーク": return 1289;
            default: return 0;
        }
    }
}
