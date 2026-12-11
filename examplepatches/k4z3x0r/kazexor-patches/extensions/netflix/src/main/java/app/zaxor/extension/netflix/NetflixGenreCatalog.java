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

    private NetflixGenreCatalog() {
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
        String foldedQuery = rawQuery == null ? "" : NetflixI18n.fold(rawQuery.trim());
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
        for (String tok : tokens) {
            if (tok != null && !tok.isEmpty() && !haystack.contains(tok)) {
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
