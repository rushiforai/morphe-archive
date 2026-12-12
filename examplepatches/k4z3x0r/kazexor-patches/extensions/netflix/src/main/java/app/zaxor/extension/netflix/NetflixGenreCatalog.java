/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixGenreCatalog.java
// Java / Android API 26+ / Clean-room KazeXor JSON genre catalog loader, multi-token indexer & matcher

package app.zaxor.extension.netflix;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Clean-room structured catalog engine for KazeXor's curated Netflix genre explorer.
 * Loads {@code assets/kazexor_genre_catalog.json}, indexes entries by group and folded tokens,
 * and supports multi-token relevance-ranked search, group filtering, and favorite filtering.
 */
@SuppressWarnings("unused")
public final class NetflixGenreCatalog {

    public static final String ASSET_NAME = "kazexor_genre_catalog.json";
    public static final String EXPECTED_SCHEMA = "kazexor-netflix-genres-v1";
    public static final String GENRE_BASE_URL = "https://www.netflix.com/browse/genre/";
    public static final String GROUP_ALL = "ALL";

    public static final class GenreEntry {
        public final String id;
        public final String name;
        public final String group;
        final String searchIndex;

        public GenreEntry(String id, String name, String group) {
            this.id = id;
            this.name = name;
            this.group = group;
            this.searchIndex = NetflixI18n.fold(name + " " + group + " " + id);
        }
    }

    public static final class CatalogData {
        public final List<String> groups;
        public final List<GenreEntry> entries;

        public CatalogData(List<String> groups, List<GenreEntry> entries) {
            this.groups = Collections.unmodifiableList(groups);
            this.entries = Collections.unmodifiableList(entries);
        }
    }

    private static final String[][] VI_ALIAS_MAP = {
            {"kinh di", "horror"},
            {"hanh dong", "action"},
            {"phieu luu", "adventure"},
            {"hoat hinh", "animation|anime"},
            {"han quoc", "korean|k-drama"},
            {"nhat ban", "japanese|j-drama"},
            {"trung quoc", "chinese"},
            {"viet nam", "vietnamese"},
            {"thai lan", "thai"},
            {"dai loan", "taiwanese"},
            {"tinh cam", "romantic|romance"},
            {"lang man", "romantic|romance"},
            {"hai huoc", "comedy|comedies|sitcom"},
            {"hai", "comedy|comedies|sitcom"},
            {"tai lieu", "documentary|documentaries|docuseries"},
            {"trinh tham", "mystery|mysteries|detective"},
            {"toi pham", "crime"},
            {"tam ly", "psychological|drama"},
            {"giat gan", "thriller|thrillers"},
            {"vien tuong", "sci-fi"},
            {"khoa hoc", "sci-fi|science"},
            {"gia tuong", "fantasy"},
            {"vo thuat", "martial|kung|wuxia"},
            {"kiem hiep", "wuxia|martial"},
            {"chien tranh", "war|military"},
            {"gia dinh", "family|kids"},
            {"tre em", "kids|children"},
            {"am nhac", "music|musical"},
            {"the thao", "sports"},
            {"ma ca rong", "vampire"},
            {"xac song", "zombie"},
            {"sieu anh hung", "superhero"},
            {"co dien", "classic"},
            {"phim bo", "tv|series"},
            {"hinh su", "crime"},
            {"lich su", "historical|period"},
    };

    private NetflixGenreCatalog() {
    }

    /** Translates common Vietnamese genre queries (diacritic-folded) into matching English catalog terms. */
    public static String expandQueryAliases(String rawQuery) {
        if (rawQuery == null) return "";
        String folded = NetflixI18n.fold(rawQuery.trim());
        if (folded.isEmpty()) return "";
        for (String[] pair : VI_ALIAS_MAP) {
            if (folded.equals(pair[0])) {
                return pair[1];
            }
            if (folded.contains(pair[0])) {
                folded = folded.replace(pair[0], pair[1]);
            }
        }
        return folded;
    }

    public static CatalogData loadFromAssets(Context context) {
        if (context == null) {
            return new CatalogData(Collections.<String>emptyList(), Collections.<GenreEntry>emptyList());
        }
        try (InputStream is = context.getAssets().open(ASSET_NAME)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(8192);
            byte[] buf = new byte[4096];
            int read;
            while ((read = is.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return parseCatalogJson(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } catch (Throwable t) {
            NetflixLogger.error("Failed loading " + ASSET_NAME, t);
            return new CatalogData(Collections.<String>emptyList(), Collections.<GenreEntry>emptyList());
        }
    }

    public static CatalogData parseCatalogJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new CatalogData(Collections.<String>emptyList(), Collections.<GenreEntry>emptyList());
        }
        List<GenreEntry> entries = new ArrayList<>();
        LinkedHashSet<String> groupSet = new LinkedHashSet<>();
        LinkedHashSet<String> seenIds = new LinkedHashSet<>();
        try {
            JSONObject root = new JSONObject(json);
            if (!EXPECTED_SCHEMA.equals(root.optString("schema", ""))) {
                return new CatalogData(Collections.<String>emptyList(), Collections.<GenreEntry>emptyList());
            }
            JSONArray declaredGroups = root.optJSONArray("groups");
            if (declaredGroups != null) {
                for (int i = 0; i < declaredGroups.length(); i++) {
                    String g = declaredGroups.optString(i, "").trim();
                    if (!g.isEmpty()) {
                        groupSet.add(g);
                    }
                }
            }
            JSONArray arr = root.optJSONArray("genres");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj == null) continue;
                    String id = obj.optString("id", "").trim();
                    String name = obj.optString("name", "").trim();
                    String group = obj.optString("group", "General").trim();
                    if (id.isEmpty() || name.isEmpty() || !isNumericId(id)) continue;
                    if (!seenIds.add(id)) continue;
                    if (!group.isEmpty()) {
                        groupSet.add(group);
                    }
                    entries.add(new GenreEntry(id, name, group));
                }
            }
        } catch (Throwable t) {
            NetflixLogger.error("Failed parsing Netflix genre catalog JSON", t);
        }
        return new CatalogData(new ArrayList<>(groupSet), entries);
    }

    public static List<GenreEntry> filter(
            List<GenreEntry> source,
            String activeGroup,
            String rawQuery,
            Set<String> favorites,
            boolean favoritesOnly
    ) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        String foldedQuery = expandQueryAliases(rawQuery);
        String[] tokens = foldedQuery.isEmpty() ? new String[0] : foldedQuery.split("\\s+");
        boolean filterGroup = activeGroup != null && !activeGroup.isEmpty() && !GROUP_ALL.equals(activeGroup);

        List<GenreEntry> prefixHits = new ArrayList<>();
        List<GenreEntry> substringHits = new ArrayList<>();

        for (GenreEntry entry : source) {
            if (favoritesOnly && (favorites == null || !favorites.contains(entry.id))) {
                continue;
            }
            if (filterGroup && !activeGroup.equals(entry.group)) {
                continue;
            }
            if (!matchesAllTokens(entry.searchIndex, tokens)) {
                continue;
            }
            if (tokens.length > 0 && entry.searchIndex.startsWith(tokens[0])) {
                prefixHits.add(entry);
            } else {
                substringHits.add(entry);
            }
        }
        if (substringHits.isEmpty()) {
            return prefixHits;
        }
        prefixHits.addAll(substringHits);
        return prefixHits;
    }

    public static GenreEntry pickRandom(List<GenreEntry> pool, Random rng) {
        if (pool == null || pool.isEmpty()) {
            return null;
        }
        Random r = rng != null ? rng : new Random();
        return pool.get(r.nextInt(pool.size()));
    }

    public static String buildGenreUrl(String genreId) {
        if (genreId == null) return GENRE_BASE_URL;
        String clean = genreId.trim();
        return GENRE_BASE_URL + clean;
    }

    private static boolean matchesAllTokens(String haystack, String[] tokens) {
        if (tokens.length == 0) return true;
        for (String tok : tokens) {
            if (tok == null || tok.isEmpty()) continue;
            if (tok.indexOf('|') >= 0) {
                String[] alts = tok.split("\\|");
                boolean any = false;
                for (String alt : alts) {
                    if (!alt.isEmpty() && haystack.contains(alt)) {
                        any = true;
                        break;
                    }
                }
                if (!any) return false;
            } else if (!haystack.contains(tok)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isNumericId(String id) {
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return id.length() > 0 && id.length() <= 12;
    }

    public static String formatRowSubtitle(GenreEntry entry) {
        if (entry == null) return "";
        return String.format(Locale.ROOT, "%s  ·  #%s", entry.group, entry.id);
    }
}
