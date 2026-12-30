package app.template.extension.fotmob;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.Log;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What "Hidden countries" needs besides the picks: which country a league id belongs to, and the
 * user's favourite leagues and teams (always shown).
 *
 * <p>League countries: match lists and search name only a league id (search) or the raw "INT"
 * code, which FotMob uses for national-team and club competitions alike; only its leagues list
 * tells them apart ("INT-2" for clubs). The map is filled, lowest priority first, from the app's
 * bundled file of big leagues (res/raw/leagues_with_transfers; the full available_leagues file it
 * had before is gone), the copy saved from the last leagues list, and every leagues list the app loads.
 *
 * <p>Favourites come from FotMob itself (since 2026-12-24): the patch hands over the id sets its two
 * favourites repositories build on every change, the ones its own "is this a favourite" check reads.
 * FotMob keeps them in a Room database since 2026; the FAVORITE_*_JSON files read before are only
 * its import source and do not exist on a new install, so every followed league counted as hidden.
 *
 * <p>"Hidden competitions" seeds: the same bundled file names each league, so it also gives the
 * picker's starting list of competitions (key and "country · name" label, CompetitionFilter); the
 * match lists and the leagues list add the rest.
 */
final class CountryData {
    private static final String TAG = "Morphe-FotMob";
    private static final String PREFS = "heval_fotmob_countries";
    private static final String KEY_CODES = "league_codes";
    private static final String KEY_HASH = "league_codes_hash";
    private static final String KEY_FOLLOWED_LEAGUES = "followed_leagues";
    private static final String KEY_FOLLOWED_TEAMS = "followed_teams";

    /** League id -> country code ("INT" / "INT-2" for the International groups). */
    private static final ConcurrentHashMap<Integer, String> codes = new ConcurrentHashMap<>();
    private static volatile boolean loaded;
    private static volatile int savedHash;
    /** Competition key -> picker label of every league in the bundled leagues file. */
    private static volatile Map<String, String> bundledCompetitions = Collections.emptyMap();

    private static final FollowedIds followedLeagues = new FollowedIds();
    private static final FollowedIds followedTeams = new FollowedIds();
    private static volatile boolean followedRestored;

    static final class Favourites {
        static final Favourites NONE = new Favourites(Collections.<Integer>emptySet(), Collections.<Integer>emptySet());

        final Set<Integer> leagues;
        final Set<Integer> teams;

        Favourites(Set<Integer> leagues, Set<Integer> teams) {
            this.leagues = leagues;
            this.teams = teams;
        }

        boolean league(int id, int parentId) {
            return leagues == null || (id > 0 && leagues.contains(id)) || (parentId > 0 && leagues.contains(parentId));
        }

        boolean team(int id) {
            return teams == null || (id > 0 && teams.contains(id));
        }
    }

    private CountryData() {
    }

    // ---------------------------------------------------------------------------------------
    // League countries
    // ---------------------------------------------------------------------------------------

    /** The country code of league {@code id}, or null when unknown. */
    static String code(Context context, int id) {
        if (id <= 0) return null;
        ensureLoaded(context);
        return codes.get(id);
    }

    /** Remembers a country learnt outside the leagues list; never overrides, never a raw "INT". */
    static void learn(int id, String code) {
        if (id <= 0 || code == null || code.isEmpty() || CountrySeeds.INTERNATIONAL.equalsIgnoreCase(code)) return;
        codes.putIfAbsent(id, code);
    }

    /** A fresh leagues list (id -> code, INT-2 already applied): wins, and is saved when it changed. */
    static void remember(Context context, Map<Integer, String> fresh) {
        if (fresh == null || fresh.isEmpty()) return;
        ensureLoaded(context);
        codes.putAll(fresh);
        int hash = fresh.hashCode();
        if (hash == savedHash || context == null) return;
        savedHash = hash;
        try {
            StringBuilder text = new StringBuilder(fresh.size() * 10);
            for (Map.Entry<Integer, String> entry : fresh.entrySet()) {
                if (text.length() > 0) text.append(',');
                text.append(entry.getKey()).append('=').append(entry.getValue());
            }
            prefs(context).edit().putString(KEY_CODES, text.toString()).putInt(KEY_HASH, hash).apply();
        } catch (Throwable failure) {
            Log.w(TAG, "League countries not saved: " + failure.getClass().getName());
        }
    }

    /** The bundled leagues as "Hidden competitions" options (key -> label); empty without a context. */
    static Map<String, String> competitionSeeds(Context context) {
        ensureLoaded(context);
        return bundledCompetitions;
    }

    static void ensureLoaded(Context context) {
        if (loaded || context == null) return;
        synchronized (CountryData.class) {
            if (loaded) return;
            loadBundled(context);
            loadSaved(context);
            // Only after parsing: the unlocked fast path above must never see half-filled maps.
            loaded = true;
        }
    }

    private static void loadSaved(Context context) {
        try {
            SharedPreferences prefs = prefs(context);
            String text = prefs.getString(KEY_CODES, null);
            if (text == null || text.isEmpty()) return;
            savedHash = prefs.getInt(KEY_HASH, 0);
            for (String pair : text.split(",")) {
                int equals = pair.indexOf('=');
                if (equals <= 0 || equals == pair.length() - 1) continue;
                int id = parseInt(pair.substring(0, equals));
                if (id > 0) codes.put(id, pair.substring(equals + 1));
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Saved league countries not read: " + failure.getClass().getName());
        }
    }

    /** The big leagues of the app's bundled file: [{"Name", "Id", "CountryCode"}]. */
    private static void loadBundled(Context context) {
        InputStream in = null;
        try {
            Resources resources = context.getResources();
            int id = resources.getIdentifier("leagues_with_transfers", "raw", context.getPackageName());
            if (id == 0) return;
            in = resources.openRawResource(id);
            ByteArrayOutputStream text = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int read = in.read(buffer); read > 0; read = in.read(buffer)) text.write(buffer, 0, read);
            bundledCompetitions = parseBundled(text.toString("UTF-8"));
        } catch (Throwable failure) {
            Log.w(TAG, "Bundled leagues not read: " + failure.getClass().getName());
        } finally {
            closeQuietly(in);
        }
    }

    /** Learns the country and kind of every league of {@code text}; key -> picker label. */
    static Map<String, String> parseBundled(String text) throws JSONException {
        JSONArray leagues = new JSONArray(text.substring(text.indexOf('[')));
        Map<String, String> competitions = new HashMap<>(leagues.length() * 2);
        for (int i = 0; i < leagues.length(); i++) {
            JSONObject league = leagues.getJSONObject(i);
            int id = league.optInt("Id");
            String code = league.optString("CountryCode"), name = league.optString("Name");
            // A raw "INT" can be national teams or clubs, so it is left to the leagues list.
            if (id <= 0 || code.isEmpty() || CountryFilter.isPseudoCode(code) || CountrySeeds.INTERNATIONAL.equalsIgnoreCase(code)) continue;
            codes.putIfAbsent(id, code);
            CompetitionFilter.GROUPS.learn(Integer.toString(id), null, FotMobKinds.kind(code, true, false, name));
            String label = CompetitionFilter.label(CompetitionFilter.countryLabel(code, null), name);
            if (label != null) competitions.put(Integer.toString(id), label);
        }
        return Collections.unmodifiableMap(competitions);
    }

    // ---------------------------------------------------------------------------------------
    // Favourites
    // ---------------------------------------------------------------------------------------

    /** The league and team ids the user follows: FotMob's own sets, or the last known ones at start-up. */
    static Favourites favourites(Context context) {
        if (!followedRestored && context != null) {
            try {
                SharedPreferences prefs = prefs(context);
                followedLeagues.restore(prefs.getString(KEY_FOLLOWED_LEAGUES, null));
                followedTeams.restore(prefs.getString(KEY_FOLLOWED_TEAMS, null));
            } catch (Throwable failure) {
                Log.w(TAG, "Saved favourites not read: " + failure.getClass().getName());
            }
            followedRestored = true;
        }
        return new Favourites(followedLeagues.get(), followedTeams.get());
    }

    /** FotMob built its set of favourite league ids (at start-up and after every change). */
    static void followedLeagues(Context context, Set<?> ids) {
        followed(context, followedLeagues, KEY_FOLLOWED_LEAGUES, ids);
    }

    /** FotMob built its set of favourite team ids. */
    static void followedTeams(Context context, Set<?> ids) {
        followed(context, followedTeams, KEY_FOLLOWED_TEAMS, ids);
    }

    private static void followed(Context context, FollowedIds known, String key, Set<?> ids) {
        String changed = known.update(ids);
        if (changed != null && context != null) prefs(context).edit().putString(key, changed).apply();
    }

    // ---------------------------------------------------------------------------------------

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int parseInt(String text) {
        if (text == null) return 0;
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void closeQuietly(java.io.Closeable closeable) {
        if (closeable == null) return;
        try {
            closeable.close();
        } catch (Throwable ignored) {
            // Nothing to do.
        }
    }
}
