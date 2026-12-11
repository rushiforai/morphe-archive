/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsLocalPlacesVault.java
// Java / Android API 26+ / 100% Clean-Room Offline Saved Places, Home/Work 1-Tap, Vietnamese Diacritic Search & Local Visit Timeline

package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 100% clean-room KazeXor on-device Saved Places Vault, Home/Work 1-tap routing shortcuts,
 * Vietnamese diacritic-insensitive instant search, and opt-in Local Visit Timeline.
 *
 * <p>Zero Google account dependency, zero cloud upload, zero external storage permission.
 * Data is isolated inside dedicated {@code MODE_PRIVATE} preferences ({@code zaxor_maps_local_places})
 * and strictly excluded from public {@code .kxprof} / JSON settings exports.
 */
public final class MapsLocalPlacesVault {
    public static final String PREFS_FILE = "zaxor_maps_local_places";
    public static final String KEY_PLACES_JSON = "local_places_vault_json";
    public static final String KEY_TIMELINE_JSON = "local_timeline_visits_json";

    public static final String CAT_HOME = "Home";
    public static final String CAT_WORK = "Work";
    public static final String CAT_FAVORITE = "Favorite";
    public static final String CAT_WANT = "WantToGo";
    public static final String CAT_CUSTOM = "Custom";

    public static final int MAX_PLACES = 500;
    public static final int MAX_TIMELINE_VISITS = 1000;
    public static final int MAX_IMPORT_CHARS = 512_000;
    private static final double MIN_TIMELINE_STEP_METERS = 150.0;
    private static final long MIN_TIMELINE_STEP_MS = 5L * 60_000L;

    private static final Pattern KML_PLACEMARK = Pattern.compile(
            "<Placemark\\b[^>]*>(.*?)</Placemark>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern KML_NAME = Pattern.compile(
            "<name\\b[^>]*>(.*?)</name>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern KML_DESC = Pattern.compile(
            "<description\\b[^>]*>(.*?)</description>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern KML_COORDS = Pattern.compile(
            "<coordinates\\b[^>]*>\\s*([-+]?[0-9]+(?:\\.[0-9]+)?),\\s*([-+]?[0-9]+(?:\\.[0-9]+)?)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern GPX_WPT = Pattern.compile(
            "<wpt\\b[^>]*lat=[\"']([-+]?[0-9]+(?:\\.[0-9]+)?)[\"'][^>]*lon=[\"']([-+]?[0-9]+(?:\\.[0-9]+)?)[\"'][^>]*>(.*?)</wpt>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    public static final class SavedPlace {
        public final long id;
        public final String category;
        public final String name;
        public final String note;
        public final double lat;
        public final double lng;
        public final long updatedAtMs;

        public SavedPlace(long id, String category, String name, String note, double lat, double lng, long updatedAtMs) {
            this.id = id;
            this.category = normalizeCategory(category);
            this.name = sanitize(name, 80);
            this.note = sanitize(note, 180);
            this.lat = lat;
            this.lng = lng;
            this.updatedAtMs = updatedAtMs;
        }
    }

    public static final class VisitEntry {
        public final double lat;
        public final double lng;
        public final long timestampMs;
        public final String label;

        public VisitEntry(double lat, double lng, long timestampMs, String label) {
            this.lat = lat;
            this.lng = lng;
            this.timestampMs = timestampMs;
            this.label = sanitize(label, 80);
        }
    }

    private MapsLocalPlacesVault() {}

    /** Normalizes Vietnamese & Unicode strings for diacritic-insensitive on-device search. */
    public static String normalizeVietnamese(String input) {
        if (input == null || input.isEmpty()) return "";
        String pre = input.replace('\u0111', 'd').replace('\u0110', 'D');
        String nfd = Normalizer.normalize(pre, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(nfd.length());
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                continue;
            }
            sb.append(Character.toLowerCase(c));
        }
        return sb.toString().trim();
    }

    public static String normalizeCategory(String raw) {
        if (raw == null) return CAT_CUSTOM;
        String low = raw.trim().toLowerCase(Locale.ROOT);
        if ("home".equals(low) || "nha".equals(low)) return CAT_HOME;
        if ("work".equals(low) || "coquan".equals(low) || "office".equals(low)) return CAT_WORK;
        if ("favorite".equals(low) || "fav".equals(low) || "star".equals(low)) return CAT_FAVORITE;
        if ("wanttogo".equals(low) || "want".equals(low)) return CAT_WANT;
        return CAT_CUSTOM;
    }

    public static String sanitize(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) return "";
        String stripped = raw.replace("<![CDATA[", "").replace("]]>", "");
        StringBuilder sb = new StringBuilder(Math.min(stripped.length(), maxLen));
        boolean prevSpace = false;
        for (int i = 0; i < stripped.length() && sb.length() < maxLen; i++) {
            char c = stripped.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            if (c == '(' || c == ')') continue;
            if (Character.isHighSurrogate(c)) {
                if (i + 1 < stripped.length() && Character.isLowSurrogate(stripped.charAt(i + 1))
                        && sb.length() + 2 <= maxLen) {
                    sb.append(c).append(stripped.charAt(++i));
                    prevSpace = false;
                }
                continue;
            }
            if (Character.isLowSurrogate(c)) continue;
            if (Character.isWhitespace(c)) {
                if (!prevSpace && sb.length() > 0) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(c);
                prevSpace = false;
            }
        }
        return sb.toString().trim();
    }

    public static boolean isValidCoord(double lat, double lng) {
        return !Double.isNaN(lat) && !Double.isNaN(lng)
                && !Double.isInfinite(lat) && !Double.isInfinite(lng)
                && lat >= -90.0 && lat <= 90.0 && lng >= -180.0 && lng <= 180.0;
    }

    /** Diacritic-insensitive search across name, category, and notes with Home/Work priority. */
    public static List<SavedPlace> searchPlaces(List<SavedPlace> all, String query) {
        if (all == null || all.isEmpty()) return Collections.emptyList();
        String normQ = normalizeVietnamese(query);
        List<SavedPlace> out = new ArrayList<>();
        for (SavedPlace p : all) {
            if (p == null) continue;
            if (normQ.isEmpty()) {
                out.add(p);
                continue;
            }
            String hay = normalizeVietnamese(p.name + " " + p.category + " " + p.note);
            if (hay.contains(normQ)) {
                out.add(p);
            }
        }
        Collections.sort(out, (a, b) -> {
            int pa = categoryRank(a.category);
            int pb = categoryRank(b.category);
            if (pa != pb) return Integer.compare(pa, pb);
            return Long.compare(b.updatedAtMs, a.updatedAtMs);
        });
        return out;
    }

    private static int categoryRank(String cat) {
        if (CAT_HOME.equals(cat)) return 0;
        if (CAT_WORK.equals(cat)) return 1;
        if (CAT_FAVORITE.equals(cat)) return 2;
        if (CAT_WANT.equals(cat)) return 3;
        return 4;
    }

    public static SavedPlace findShortcut(List<SavedPlace> all, String category) {
        if (all == null) return null;
        String target = normalizeCategory(category);
        for (SavedPlace p : all) {
            if (p != null && target.equals(p.category)) return p;
        }
        return null;
    }

    public static String serializePlaces(List<SavedPlace> places) {
        JSONArray arr = new JSONArray();
        if (places != null) {
            int limit = Math.min(places.size(), MAX_PLACES);
            for (int i = 0; i < limit; i++) {
                SavedPlace p = places.get(i);
                if (p == null || p.name.isEmpty() || !isValidCoord(p.lat, p.lng)) continue;
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", p.id);
                    o.put("cat", p.category);
                    o.put("name", p.name);
                    o.put("note", p.note);
                    o.put("lat", p.lat);
                    o.put("lng", p.lng);
                    o.put("ts", p.updatedAtMs);
                    arr.put(o);
                } catch (Throwable ignored) {}
            }
        }
        return arr.toString();
    }

    public static List<SavedPlace> parsePlacesJson(String json) {
        if (json == null || json.isEmpty() || json.length() > MAX_IMPORT_CHARS) return new ArrayList<>();
        List<SavedPlace> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            int n = Math.min(arr.length(), MAX_PLACES);
            for (int i = 0; i < n; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                String name = sanitize(o.optString("name", ""), 80);
                if (name.isEmpty() || !isValidCoord(lat, lng)) continue;
                out.add(new SavedPlace(
                        o.optLong("id", i + 1L),
                        o.optString("cat", CAT_CUSTOM),
                        name,
                        o.optString("note", ""),
                        lat,
                        lng,
                        o.optLong("ts", System.currentTimeMillis())));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    /** XXE-free bounded KML / GPX / GeoJSON / Google Takeout importer. */
    public static List<SavedPlace> importAnyFormat(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > MAX_IMPORT_CHARS) return Collections.emptyList();
        String trimmed = raw.trim();
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            return importFromGeoJsonOrTakeout(trimmed);
        }
        if (trimmed.contains("<Placemark") || trimmed.contains("<placemark")) {
            return importFromKml(trimmed);
        }
        if (trimmed.contains("<wpt")) {
            return importFromGpx(trimmed);
        }
        return Collections.emptyList();
    }

    public static List<SavedPlace> importFromKml(String kml) {
        if (kml == null || kml.length() > MAX_IMPORT_CHARS) return Collections.emptyList();
        List<SavedPlace> out = new ArrayList<>();
        Matcher pm = KML_PLACEMARK.matcher(kml);
        long nextId = System.currentTimeMillis();
        while (pm.find() && out.size() < MAX_PLACES) {
            String block = pm.group(1);
            Matcher cm = KML_COORDS.matcher(block);
            if (!cm.find()) continue;
            try {
                // KML coordinates are lon,lat[,alt]
                double lng = Double.parseDouble(cm.group(1));
                double lat = Double.parseDouble(cm.group(2));
                if (!isValidCoord(lat, lng)) continue;
                Matcher nm = KML_NAME.matcher(block);
                String name = nm.find() ? sanitize(nm.group(1), 80) : "Saved Pin";
                if (name.isEmpty()) name = "Saved Pin";
                Matcher dm = KML_DESC.matcher(block);
                String desc = dm.find() ? sanitize(dm.group(1), 180) : "";
                out.add(new SavedPlace(nextId++, CAT_FAVORITE, name, desc, lat, lng, System.currentTimeMillis()));
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    public static List<SavedPlace> importFromGpx(String gpx) {
        if (gpx == null || gpx.length() > MAX_IMPORT_CHARS) return Collections.emptyList();
        List<SavedPlace> out = new ArrayList<>();
        Matcher wm = GPX_WPT.matcher(gpx);
        long nextId = System.currentTimeMillis();
        while (wm.find() && out.size() < MAX_PLACES) {
            try {
                double lat = Double.parseDouble(wm.group(1));
                double lng = Double.parseDouble(wm.group(2));
                if (!isValidCoord(lat, lng)) continue;
                String body = wm.group(3);
                Matcher nm = KML_NAME.matcher(body);
                String name = nm.find() ? sanitize(nm.group(1), 80) : "GPX Pin";
                if (name.isEmpty()) name = "GPX Pin";
                out.add(new SavedPlace(nextId++, CAT_FAVORITE, name, "", lat, lng, System.currentTimeMillis()));
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    public static List<SavedPlace> importFromGeoJsonOrTakeout(String json) {
        if (json == null || json.length() > MAX_IMPORT_CHARS) return Collections.emptyList();
        if (json.startsWith("[")) {
            return parsePlacesJson(json);
        }
        List<SavedPlace> out = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(json);
            JSONArray features = root.optJSONArray("features");
            if (features == null) return out;
            long nextId = System.currentTimeMillis();
            int n = Math.min(features.length(), MAX_PLACES);
            for (int i = 0; i < n; i++) {
                JSONObject feat = features.optJSONObject(i);
                if (feat == null) continue;
                JSONObject geom = feat.optJSONObject("geometry");
                JSONArray coords = geom != null ? geom.optJSONArray("coordinates") : null;
                if (coords == null || coords.length() < 2) continue;
                double lng = coords.optDouble(0, Double.NaN);
                double lat = coords.optDouble(1, Double.NaN);
                if (!isValidCoord(lat, lng)) continue;
                JSONObject props = feat.optJSONObject("properties");
                String title = "";
                String note = "";
                if (props != null) {
                    JSONObject loc = props.optJSONObject("location");
                    if (loc != null) title = loc.optString("name", "");
                    if (title.isEmpty()) title = props.optString("Title", props.optString("name", ""));
                    note = props.optString("Comment", props.optString("note", ""));
                }
                title = sanitize(title, 80);
                if (title.isEmpty()) title = "Takeout Pin " + (i + 1);
                out.add(new SavedPlace(nextId++, CAT_FAVORITE, title, note, lat, lng, System.currentTimeMillis()));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static String exportToKml(List<SavedPlace> places) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<kml xmlns=\"http://www.opengis.net/kml/2.2\">\n<Document>\n");
        sb.append("  <name>KazeXor Maps Local Saved Places</name>\n");
        if (places != null) {
            for (SavedPlace p : places) {
                if (p == null || !isValidCoord(p.lat, p.lng)) continue;
                sb.append("  <Placemark>\n");
                sb.append("    <name>").append(MapsGpxRecorder.escapeXml(p.name)).append("</name>\n");
                if (!p.note.isEmpty()) {
                    sb.append("    <description>").append(MapsGpxRecorder.escapeXml(p.note)).append("</description>\n");
                }
                sb.append(String.format(Locale.US, "    <Point><coordinates>%.6f,%.6f,0</coordinates></Point>\n", p.lng, p.lat));
                sb.append("  </Placemark>\n");
            }
        }
        sb.append("</Document>\n</kml>\n");
        return sb.toString();
    }

    public static String exportTimelineToGpx(List<VisitEntry> visits) {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        StringBuilder sb = new StringBuilder(512);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<gpx version=\"1.1\" creator=\"KazeXor Maps X0R\">\n  <trk>\n    <name>Local Visit Timeline</name>\n    <trkseg>\n");
        if (visits != null) {
            for (VisitEntry v : visits) {
                if (v == null || !isValidCoord(v.lat, v.lng)) continue;
                sb.append(String.format(Locale.US, "      <trkpt lat=\"%.6f\" lon=\"%.6f\"><time>%s</time></trkpt>\n",
                        v.lat, v.lng, iso.format(new Date(v.timestampMs))));
            }
        }
        sb.append("    </trkseg>\n  </trk>\n</gpx>\n");
        return sb.toString();
    }

    // ---- SharedPreferences persistence ----

    private static SharedPreferences vaultPrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
    }

    public static List<SavedPlace> loadPlaces(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        return parsePlacesJson(vaultPrefs(ctx).getString(KEY_PLACES_JSON, ""));
    }

    public static void savePlaces(Context ctx, List<SavedPlace> places) {
        if (ctx == null) return;
        vaultPrefs(ctx).edit().putString(KEY_PLACES_JSON, serializePlaces(places)).apply();
    }

    public static int countPlaces(Context ctx) {
        return loadPlaces(ctx).size();
    }

    public static void upsertPlace(Context ctx, String category, String name, String note, double lat, double lng) {
        if (ctx == null || !isValidCoord(lat, lng)) return;
        String cleanName = sanitize(name, 80);
        if (cleanName.isEmpty()) return;
        String cat = normalizeCategory(category);
        List<SavedPlace> list = loadPlaces(ctx);
        if (CAT_HOME.equals(cat) || CAT_WORK.equals(cat)) {
            for (int i = list.size() - 1; i >= 0; i--) {
                if (cat.equals(list.get(i).category)) list.remove(i);
            }
        }
        if (list.size() >= MAX_PLACES) {
            list.remove(list.size() - 1);
        }
        list.add(0, new SavedPlace(System.currentTimeMillis(), cat, cleanName, note, lat, lng, System.currentTimeMillis()));
        savePlaces(ctx, list);
        ZaxorMapsPrefs.recordHit("local_places.saved");
    }

    /** Records an opt-in local timeline breadcrumb when LOCAL_TIMELINE_ENABLED is active. */
    public static void onLocationFix(Context ctx, Location loc) {
        if (ctx == null || loc == null || !ZaxorMapsPrefs.localPlacesVaultPatched()) return;
        if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.LOCAL_TIMELINE_ENABLED) return;
        double lat = loc.getLatitude();
        double lng = loc.getLongitude();
        if (!isValidCoord(lat, lng)) return;
        long now = System.currentTimeMillis();
        List<VisitEntry> visits = loadTimeline(ctx);
        if (!visits.isEmpty()) {
            VisitEntry last = visits.get(visits.size() - 1);
            double dist = MapsGpxRecorder.haversineMeters(last.lat, last.lng, lat, lng);
            if (dist < MIN_TIMELINE_STEP_METERS || (now - last.timestampMs) < MIN_TIMELINE_STEP_MS) {
                return;
            }
        }
        if (visits.size() >= MAX_TIMELINE_VISITS) {
            visits.remove(0);
        }
        visits.add(new VisitEntry(lat, lng, now, ""));
        saveTimeline(ctx, visits);
        ZaxorMapsPrefs.recordHit("local_timeline.recorded");
    }

    public static List<VisitEntry> loadTimeline(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        String json = vaultPrefs(ctx).getString(KEY_TIMELINE_JSON, "");
        List<VisitEntry> out = new ArrayList<>();
        if (json == null || json.isEmpty() || json.length() > MAX_IMPORT_CHARS) return out;
        try {
            JSONArray arr = new JSONArray(json);
            int n = Math.min(arr.length(), MAX_TIMELINE_VISITS);
            for (int i = 0; i < n; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                if (!isValidCoord(lat, lng)) continue;
                out.add(new VisitEntry(lat, lng, o.optLong("ts", 0L), o.optString("lbl", "")));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static void saveTimeline(Context ctx, List<VisitEntry> visits) {
        if (ctx == null) return;
        JSONArray arr = new JSONArray();
        if (visits != null) {
            int n = Math.min(visits.size(), MAX_TIMELINE_VISITS);
            for (int i = 0; i < n; i++) {
                VisitEntry v = visits.get(i);
                if (v == null || !isValidCoord(v.lat, v.lng)) continue;
                try {
                    JSONObject o = new JSONObject();
                    o.put("lat", v.lat);
                    o.put("lng", v.lng);
                    o.put("ts", v.timestampMs);
                    o.put("lbl", v.label);
                    arr.put(o);
                } catch (Throwable ignored) {}
            }
        }
        vaultPrefs(ctx).edit().putString(KEY_TIMELINE_JSON, arr.toString()).apply();
    }

    public static void launchRoute(Activity activity, SavedPlace place) {
        if (activity == null || place == null || !isValidCoord(place.lat, place.lng)) return;
        try {
            String uri = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                    place.lat, place.lng, place.lat, place.lng, Uri.encode(place.name));
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
            ZaxorMapsPrefs.recordHit("local_places.routed");
        } catch (Throwable ignored) {}
    }

    /** Opens the offline Saved Places, Home/Work 1-Tap & Vietnamese Diacritic Search dialog. */
    public static void showVaultDialog(final Activity activity, final Location currentLoc) {
        if (activity == null || activity.isFinishing()) return;
        if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        final float d = activity.getResources().getDisplayMetrics().density;
        int pad = Math.round(14 * d);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        final List<SavedPlace> allPlaces = loadPlaces(activity);
        final SavedPlace home = findShortcut(allPlaces, CAT_HOME);
        final SavedPlace work = findShortcut(allPlaces, CAT_WORK);

        LinearLayout shortcutRow = new LinearLayout(activity);
        shortcutRow.setOrientation(LinearLayout.HORIZONTAL);
        Button homeBtn = new Button(activity);
        homeBtn.setText(home != null
                ? (vi ? "\u2302 Về Nhà" : "\u2302 Go Home")
                : (vi ? "+ Lưu Nhà" : "+ Set Home"));
        homeBtn.setOnClickListener(v -> {
            if (home != null) {
                launchRoute(activity, home);
            } else {
                showAddPlaceDialog(activity, CAT_HOME, currentLoc);
            }
        });
        Button workBtn = new Button(activity);
        workBtn.setText(work != null
                ? (vi ? "\u2692 Cơ Quan" : "\u2692 Go Work")
                : (vi ? "+ Lưu Cơ Quan" : "+ Set Work"));
        workBtn.setOnClickListener(v -> {
            if (work != null) {
                launchRoute(activity, work);
            } else {
                showAddPlaceDialog(activity, CAT_WORK, currentLoc);
            }
        });
        shortcutRow.addView(homeBtn, new LinearLayout.LayoutParams(0, -2, 1f));
        shortcutRow.addView(workBtn, new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(shortcutRow);

        EditText searchInput = new EditText(activity);
        searchInput.setHint(vi ? "Tìm không dấu (vd: ho hoan kiem, co quan)..." : "Instant search places & notes...");
        root.addView(searchInput);

        final LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(activity);
        sv.addView(listBox);
        root.addView(sv, new LinearLayout.LayoutParams(-1, Math.round(240 * d)));

        Runnable render = () -> {
            listBox.removeAllViews();
            List<SavedPlace> matches = searchPlaces(loadPlaces(activity), searchInput.getText().toString());
            if (matches.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(vi ? "Chưa có địa điểm nào khớp." : "No saved places match.");
                empty.setPadding(0, Math.round(8 * d), 0, Math.round(8 * d));
                listBox.addView(empty);
                return;
            }
            for (final SavedPlace p : matches) {
                Button row = new Button(activity);
                row.setAllCaps(false);
                row.setText("[" + p.category + "] " + p.name
                        + (p.note.isEmpty() ? "" : " — " + p.note));
                row.setOnClickListener(v -> launchRoute(activity, p));
                listBox.addView(row);
            }
        };
        render.run();
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { render.run(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Địa Điểm Đã Lưu Offline (" + allPlaces.size() + ")"
                        : "Offline Saved Places (" + allPlaces.size() + ")")
                .setView(root)
                .setPositiveButton(vi ? "+ Thêm Mới" : "+ Add Place",
                        (dlg, w) -> showAddPlaceDialog(activity, CAT_FAVORITE, currentLoc))
                .setNeutralButton(vi ? "Nhập/Xuất KML" : "Import/Export", (dlg, w) -> {
                    String kml = exportToKml(loadPlaces(activity));
                    copySensitive(activity, "KazeXor Places KML", kml);
                    Toast.makeText(activity,
                            vi ? "Đã sao chép KML vào bộ nhớ tạm!" : "Exported KML to clipboard!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dialog);
        dialog.show();
    }

    private static void showAddPlaceDialog(final Activity activity, final String defaultCat, final Location loc) {
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(14 * activity.getResources().getDisplayMetrics().density);
        form.setPadding(pad, pad, pad, pad);

        final EditText nameEt = new EditText(activity);
        nameEt.setHint(vi ? "Tên địa điểm (vd: Nhà riêng, Quán phở...)" : "Place name");
        if (CAT_HOME.equals(defaultCat)) nameEt.setText(vi ? "Nhà riêng" : "Home");
        else if (CAT_WORK.equals(defaultCat)) nameEt.setText(vi ? "Cơ quan" : "Work");
        form.addView(nameEt);

        final EditText coordEt = new EditText(activity);
        coordEt.setHint("lat, lng (e.g. 21.028511, 105.854165)");
        if (loc != null) {
            coordEt.setText(String.format(Locale.US, "%.6f, %.6f", loc.getLatitude(), loc.getLongitude()));
        }
        form.addView(coordEt);

        final EditText noteEt = new EditText(activity);
        noteEt.setHint(vi ? "Ghi chú ngắn (tùy chọn)" : "Short note (optional)");
        form.addView(noteEt);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Lưu địa điểm [" + defaultCat + "]" : "Save [" + defaultCat + "] Place")
                .setView(form)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    double[] c = MapsVirtualLocation.parseCoordinates(coordEt.getText().toString());
                    if (c == null) {
                        Toast.makeText(activity, vi ? "Tọa độ không hợp lệ!" : "Invalid coordinates!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    upsertPlace(activity, defaultCat, nameEt.getText().toString(), noteEt.getText().toString(), c[0], c[1]);
                    Toast.makeText(activity, vi ? "Đã lưu offline!" : "Saved offline!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }

    private static void copySensitive(Context ctx, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText(label, text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {}
    }
}
