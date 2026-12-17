package io.github.forsigh.waze.extension.audioapps.drive;

import android.location.Location;
import android.util.JsonReader;
import android.util.JsonToken;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Fuel prices and the stations along the route, the detour counted.
 *
 * <p>Prices come from the official open data of each country, none needing a key or an account:
 * France (economie.gouv.fr), Austria (E-Control), Portugal (DGEG), Italy (MIMIT), Spain (Ministerio),
 * United Kingdom (the retailers' open feeds of the CMA scheme). Elsewhere the price the driver enters
 * is used for the costs (route comparison, long trip) and no station is suggested.
 *
 * <p>A station's cost = price × litres to fill + detour fuel, where the detour is twice its distance
 * from the route times {@link #ROAD_FACTOR}. The stations are searched on demand ({@link FuelSearch});
 * the price around the car is kept fresh for the route costs.
 */
final class Fuel {
    static final double ROAD_FACTOR = 1.4;
    private static final long NATIONAL_TTL_MS = 3 * 3600_000L;
    private static final long PRICE_MAX_AGE_MS = 8L * 24 * 3600_000L;
    static final List<String> COUNTRIES = java.util.Arrays.asList("fr", "at", "pt", "it", "es", "gb");

    static final class Station {
        String id = "";
        double lat, lon, price;
        String name = "";
        String cc = "";
        double along = -1;
        double detourM;
        int detourMin;
        double cost;
        String badge = "";
        int role; // 1 = cheapest, 2 = fastest, 3 = balanced, 0 = other
        int leg;  // refuel leg index (0, 1, 2...)
    }

    private static final HashMap<String, List<Station>> NATIONAL = new HashMap<>();
    private static final HashMap<String, Long> NATIONAL_AT = new HashMap<>();
    private static final HashMap<String, Object> NATIONAL_LOCKS = new HashMap<>();
    private static volatile double medianPrice;
    private static volatile String lastCc = "";

    private Fuel() {
    }

    // region prices for the other features

    /** Price per litre for the costs: the driver's, else the median around the car, else 0. */
    static double pricePerLitre() {
        int manual = DriveConfig.num(DriveConfig.FUEL_PRICE);
        if (manual > 0) return manual / 1000.0;
        return medianPrice;
    }

    /** ISO currency of the prices in use ("" when unknown). */
    static String currency() {
        String cc = lastCc;
        if (cc.isEmpty()) {
            Location f = Drive.fix;
            if (f != null) {
                List<String> at = RadarApi.countryAt(f.getLatitude(), f.getLongitude());
                if (!at.isEmpty()) cc = at.get(0);
            }
        }
        return currencyFor(cc);
    }

    static String currencyFor(String cc) {
        if ("gb".equals(cc)) return "GBP";
        if (COUNTRIES.contains(cc) || "de".equals(cc) || "be".equals(cc) || "nl".equals(cc) || "lu".equals(cc)) return "EUR";
        return "";
    }

    // endregion

    static void configChanged() {
        if (!DriveConfig.on(DriveConfig.FUEL_ON)) {
            Hud.clear("fuel");
            RadarApi.mapLabels("fuel", null);
        }
        lastAroundAt = -1_000_000_000L; // the fuel type may have changed: the price is read again
    }

    static void onRoute(RouteTracker.Route r) {
        if (r == null) {
            Hud.clear("fuel");
            RadarApi.mapLabels("fuel", null);
        }
    }

    static void onFix(RouteTracker.Route r, RouteTracker.Fit at, Location f) {
        Hud.clear("fuel");
        // the "fuel" map labels are the stations the driver picks from (FuelSearch): never cleared per fix
        if (!DriveConfig.on(DriveConfig.FUEL_ON) && !DriveConfig.on(DriveConfig.ROUTES)) return;
        // keep the median price around the car fresh for the route costs, without any box on screen
        if (Drive.now() - lastAroundAt > 20 * 60_000L) around(f);
    }

    static String price(double p) {
        return price(p, "");
    }

    static String price(double p, String cc) {
        String cur = cc != null && !cc.isEmpty() ? currencyFor(cc) : currency();
        if (cur.isEmpty()) cur = currency();
        String symbol = "GBP".equals(cur) ? "£" : "EUR".equals(cur) ? "€" : cur;
        return T.decimal(String.format(Locale.ROOT, "%.3f %s", p, symbol).trim());
    }

    private static long lastAroundAt = -1_000_000_000L;

    private static void around(final Location f) {
        lastAroundAt = Drive.now();
        if (f == null) return;
        final int type = DriveConfig.num(DriveConfig.FUEL_TYPE);
        Drive.io(new Runnable() {
            @Override
            public void run() {
                List<String> ccs = orderCountriesFastFirst(RadarApi.countryAt(f.getLatitude(), f.getLongitude()));
                for (String cc : ccs) {
                    if (!COUNTRIES.contains(cc)) continue;
                    List<Station> list = near(cc, f.getLatitude(), f.getLongitude(), 10_000, type);
                    if (list != null && !list.isEmpty()) {
                        medianPrice = median(list);
                        lastCc = cc;
                        return;
                    }
                }
            }
        });
    }

    private static boolean isFastCountry(String cc) {
        return "fr".equals(cc) || "at".equals(cc);
    }

    private static boolean isNationalCached(String cc, int type) {
        synchronized (NATIONAL) {
            Long at = NATIONAL_AT.get(cc + type);
            return at != null && Drive.now() - at < NATIONAL_TTL_MS && NATIONAL.containsKey(cc + type);
        }
    }

    /** Orders fast point APIs (fr, at) before heavy national feeds (es, it, pt, gb). Pure. */
    static List<String> orderCountriesFastFirst(List<String> ccs) {
        List<String> fast = new ArrayList<>();
        List<String> slow = new ArrayList<>();
        if (ccs != null) {
            for (String cc : ccs) {
                if (isFastCountry(cc)) fast.add(cc);
                else slow.add(cc);
            }
        }
        fast.addAll(slow);
        return fast;
    }

    /** Joins two optional JSON strings, ignoring null, "null", and blank values. Pure. */
    static String joinName(String a, String b) {
        String s1 = a == null || "null".equalsIgnoreCase(a.trim()) ? "" : a.trim();
        String s2 = b == null || "null".equalsIgnoreCase(b.trim()) ? "" : b.trim();
        if (s1.isEmpty()) return s2;
        if (s2.isEmpty()) return s1;
        return s1 + ", " + s2;
    }

    /** Keeps stations in the dominant currency so EUR and GBP raw numbers are never compared. Pure. */
    static List<Station> filterDominantCurrency(List<Station> pool) {
        if (pool == null || pool.size() <= 1) return pool == null ? new ArrayList<Station>() : pool;
        HashMap<String, Integer> counts = new HashMap<>();
        String bestCur = null;
        int bestCount = 0;
        for (Station s : pool) {
            String cur = currencyFor(s.cc);
            int c = (counts.containsKey(cur) ? counts.get(cur) : 0) + 1;
            counts.put(cur, c);
            if (c > bestCount) {
                bestCount = c;
                bestCur = cur;
            }
        }
        if (counts.size() <= 1) return pool;
        List<Station> out = new ArrayList<>(bestCount);
        for (Station s : pool) {
            if (bestCur.equals(currencyFor(s.cc))) out.add(s);
        }
        return out;
    }

    private static int segmentAt(RouteTracker.Route r, double along) {
        int lo = 0, hi = r.size() - 1;
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (r.cum[mid] <= along) lo = mid; else hi = mid;
        }
        return lo;
    }

    static double median(List<Station> list) {
        List<Double> prices = new ArrayList<>();
        for (Station s : list) if (s.price > 0) prices.add(s.price);
        if (prices.isEmpty()) return 0;
        Collections.sort(prices);
        return prices.get(prices.size() / 2);
    }

    // region sources

    /** Stations of {@code cc} within {@code radiusM} of a point with a price for the type; null on failure. */
    static List<Station> near(String cc, double lat, double lon, int radiusM, int type) {
        try {
            switch (cc) {
                case "fr": return within(france(lat, lon, radiusM, type), lat, lon, radiusM);
                case "at": return within(austria(lat, lon, type), lat, lon, radiusM);
                case "pt": return within(national("pt", type), lat, lon, radiusM);
                case "it": return within(national("it", type), lat, lon, radiusM);
                case "es": return within(national("es", type), lat, lon, radiusM);
                case "gb": return within(national("gb", type), lat, lon, radiusM);
                default: return null;
            }
        } catch (Throwable t) {
            Drive.log("fuel " + cc + ": " + t);
            return null;
        }
    }

    private static List<Station> within(List<Station> all, double lat, double lon, int radiusM) {
        if (all == null) return null;
        List<Station> out = new ArrayList<>();
        float[] d = new float[1];
        double dLat = radiusM / 111_000.0;
        for (Station s : all) {
            if (Double.isNaN(s.lat) || Double.isNaN(s.lon)) continue;
            if (Math.abs(s.lat - lat) > dLat) continue;
            Location.distanceBetween(lat, lon, s.lat, s.lon, d);
            if (d[0] > radiusM) continue;
            Station c = new Station();
            c.id = s.id;
            c.lat = s.lat;
            c.lon = s.lon;
            c.price = s.price;
            c.name = s.name;
            c.cc = s.cc;
            out.add(c);
        }
        return out;
    }

    private static List<Station> national(String cc, int type) throws Exception {
        String key = cc + type;
        Object lock;
        synchronized (NATIONAL) {
            Long at = NATIONAL_AT.get(key);
            if (at != null && Drive.now() - at < NATIONAL_TTL_MS) return NATIONAL.get(key);
            lock = NATIONAL_LOCKS.get(key);
            if (lock == null) {
                lock = new Object();
                NATIONAL_LOCKS.put(key, lock);
            }
        }
        synchronized (lock) {
            synchronized (NATIONAL) {
                Long at = NATIONAL_AT.get(key);
                if (at != null && Drive.now() - at < NATIONAL_TTL_MS) return NATIONAL.get(key);
            }
            List<Station> list;
            switch (cc) {
                case "pt": list = portugal(type); break;
                case "it": list = italy(type); break;
                case "es": list = spain(type); break;
                default: list = britain(type); break;
            }
            synchronized (NATIONAL) {
                NATIONAL_AT.put(key, Drive.now() - (list == null ? NATIONAL_TTL_MS - 15 * 60_000L : 0)); // retry a failure in 15 min
                if (list != null) NATIONAL.put(key, list);
                return list != null ? list : NATIONAL.get(key);
            }
        }
    }

    /** France: the instant flow of the Ministry of the Economy (Opendatasoft API, no key). */
    private static List<Station> france(double lat, double lon, int radiusM, int type) throws Exception {
        String field = type == DriveConfig.FUEL_DIESEL ? "gazole" : type == DriveConfig.FUEL_E10 ? "e10"
                : type == DriveConfig.FUEL_E5 ? "sp95" : type == DriveConfig.FUEL_98 ? "sp98" : "gplc";
        String where = String.format(Locale.ROOT, "within_distance(geom, geom'POINT(%.5f %.5f)', %dm) and %s_prix is not null",
                lon, lat, radiusM, field);
        String url = "https://data.economie.gouv.fr/api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records"
                + "?limit=100&select=" + URLEncoder.encode("id,adresse,ville,geom," + field + "_prix," + field + "_maj", "UTF-8")
                + "&where=" + URLEncoder.encode(where, "UTF-8")
                // nearest first: a city holds more than the 100 rows one answer returns
                + "&order_by=" + URLEncoder.encode(String.format(Locale.ROOT, "distance(geom, geom'POINT(%.5f %.5f)')", lon, lat), "UTF-8");
        String body = Net.get(url, 2_000_000);
        if (body == null) return null;
        JSONArray rows = new JSONObject(body).optJSONArray("results");
        List<Station> out = new ArrayList<>();
        long now = System.currentTimeMillis();
        java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT);
        iso.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        for (int i = 0; rows != null && i < rows.length(); i++) {
            JSONObject o = rows.getJSONObject(i);
            JSONObject g = o.optJSONObject("geom");
            double p = o.optDouble(field + "_prix", 0);
            if (g == null || p <= 0) continue;
            String maj = o.optString(field + "_maj", "");
            try {
                if (maj.length() >= 19 && now - iso.parse(maj.substring(0, 19)).getTime() > PRICE_MAX_AGE_MS) continue;
            } catch (Throwable ignored) {
            }
            Station s = new Station();
            s.id = o.optString("id");
            s.lat = g.optDouble("lat");
            s.lon = g.optDouble("lon");
            s.price = p;
            s.name = joinName(o.optString("adresse", ""), o.optString("ville", ""));
            s.cc = "fr";
            out.add(s);
        }
        return out;
    }

    /** Austria: E-Control's fuel price API (the ten nearest open stations, no key). */
    private static List<Station> austria(double lat, double lon, int type) throws Exception {
        if (type == DriveConfig.FUEL_LPG) return new ArrayList<>();
        String ft = type == DriveConfig.FUEL_DIESEL ? "DIE" : "SUP";
        String url = String.format(Locale.ROOT,
                "https://api.e-control.at/sprit/1.0/search/gas-stations/by-address?latitude=%.5f&longitude=%.5f&fuelType=%s&includeClosed=false",
                lat, lon, ft);
        String body = Net.get(url, 1_000_000);
        if (body == null) return null;
        JSONArray rows = new JSONArray(body);
        List<Station> out = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            JSONObject o = rows.getJSONObject(i);
            JSONObject loc = o.optJSONObject("location");
            JSONArray prices = o.optJSONArray("prices");
            if (loc == null || prices == null || prices.length() == 0) continue;
            double p = prices.getJSONObject(0).optDouble("amount", 0);
            if (p <= 0) continue;
            Station s = new Station();
            s.id = o.optString("id");
            s.lat = loc.optDouble("latitude");
            s.lon = loc.optDouble("longitude");
            s.price = p;
            s.name = joinName(o.optString("name", ""), loc.optString("city", ""));
            s.cc = "at";
            out.add(s);
        }
        return out;
    }

    /** Portugal: DGEG's price search (every station of a fuel, no key). */
    private static List<Station> portugal(int type) throws Exception {
        int id = type == DriveConfig.FUEL_DIESEL ? 2101 : type == DriveConfig.FUEL_98 ? 3400
                : type == DriveConfig.FUEL_LPG ? 1120 : 3201;
        String body = Net.get("https://precoscombustiveis.dgeg.gov.pt/api/PrecoComb/PesquisarPostos?idsTiposComb=" + id
                + "&qtdPorPagina=6000&pagina=1", 12_000_000);
        if (body == null) return null;
        JSONArray rows = new JSONObject(body).optJSONArray("resultado");
        List<Station> out = new ArrayList<>();
        for (int i = 0; rows != null && i < rows.length(); i++) {
            JSONObject o = rows.getJSONObject(i);
            double p = parseNumber(o.optString("Preco", ""));
            if (p <= 0) continue;
            Station s = new Station();
            s.id = o.optString("Id");
            s.lat = o.optDouble("Latitude");
            s.lon = o.optDouble("Longitude");
            s.price = p;
            s.name = joinName(o.optString("Nome", ""), o.optString("Localidade", ""));
            s.cc = "pt";
            out.add(s);
        }
        return out;
    }

    /** Italy: MIMIT's daily open data (prices at 8:00 and the station register, CSV, no key). */
    private static List<Station> italy(int type) throws Exception {
        String want = type == DriveConfig.FUEL_DIESEL ? "Gasolio" : type == DriveConfig.FUEL_LPG ? "GPL" : "Benzina";
        HashMap<String, Double> prices = new HashMap<>();
        InputStream in = Net.open("https://www.mimit.gov.it/images/exportCSV/prezzo_alle_8.csv");
        if (in == null) return null;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                String[] f = line.split("[|;]");
                if (f.length < 4 || !want.equalsIgnoreCase(f[1].trim())) continue;
                double p = parseNumber(f[2]);
                if (p <= 0) continue;
                Double old = prices.get(f[0]);
                if (old == null || p < old) prices.put(f[0], p); // self-service is the lower one
            }
        } finally {
            in.close();
        }
        if (prices.isEmpty()) return null;
        List<Station> out = new ArrayList<>();
        in = Net.open("https://www.mimit.gov.it/images/exportCSV/anagrafica_impianti_attivi.csv");
        if (in == null) return null;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                String[] f = line.split("[|;]");
                if (f.length < 10) continue;
                Double p = prices.get(f[0]);
                if (p == null) continue;
                double la = parseNumber(f[f.length - 2]), lo = parseNumber(f[f.length - 1]);
                if (la == 0 || lo == 0) continue;
                Station s = new Station();
                s.id = f[0];
                s.lat = la;
                s.lon = lo;
                s.price = p;
                s.name = joinName(f[2], f[6]);
                s.cc = "it";
                out.add(s);
            }
        } finally {
            in.close();
        }
        return out;
    }

    /** Spain: the Ministry's REST service (every road station, streamed, no key). */
    private static List<Station> spain(int type) throws Exception {
        String field = type == DriveConfig.FUEL_DIESEL ? "Precio Gasoleo A" : type == DriveConfig.FUEL_E10 ? "Precio Gasolina 95 E10"
                : type == DriveConfig.FUEL_98 ? "Precio Gasolina 98 E5" : type == DriveConfig.FUEL_LPG
                ? "Precio Gases licuados del petróleo" : "Precio Gasolina 95 E5";
        InputStream in = Net.open("https://sedeaplicaciones.minetur.gob.es/ServiciosRESTCarburantes/PreciosCarburantes/EstacionesTerrestres/");
        if (in == null) return null;
        List<Station> out = new ArrayList<>();
        try {
            JsonReader r = new JsonReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            r.beginObject();
            while (r.hasNext()) {
                String name = r.nextName();
                if (!"ListaEESSPrecio".equals(name)) {
                    r.skipValue();
                    continue;
                }
                r.beginArray();
                while (r.hasNext()) {
                    r.beginObject();
                    HashMap<String, String> o = new HashMap<>();
                    while (r.hasNext()) {
                        String k = r.nextName();
                        if (r.peek() == JsonToken.STRING) o.put(k, r.nextString());
                        else r.skipValue();
                    }
                    r.endObject();
                    double p = parseNumber(o.get(field));
                    double la = parseNumber(o.get("Latitud")), lo = parseNumber(o.get("Longitud (WGS84)"));
                    if (p <= 0 || la == 0) continue;
                    Station s = new Station();
                    s.id = o.get("IDEESS") == null ? "" : o.get("IDEESS");
                    s.lat = la;
                    s.lon = lo;
                    s.price = p;
                    s.name = joinName(o.get("Rótulo"), o.get("Localidad"));
                    s.cc = "es";
                    out.add(s);
                }
                r.endArray();
            }
            r.endObject();
        } finally {
            in.close();
        }
        return out;
    }

    /** United Kingdom: the retailers' open price feeds of the CMA scheme (pence per litre). */
    static final String[] UK_FEEDS = {
            "https://storelocator.asda.com/fuel_prices_data.json",
            "https://fuelprices.esso.co.uk/latestdata.json",
            "https://www.morrisons.com/fuel-prices/fuel.json",
            "https://moto-way.com/fuel-price/fuel_prices.json",
            "https://www.rontec-servicestations.co.uk/fuel-prices/data/fuel_prices_data.json",
            "https://www.sgnretail.uk/files/data/SGN_daily_fuel_prices.json",
    };

    private static List<Station> britain(int type) throws Exception {
        if (type == DriveConfig.FUEL_LPG) return new ArrayList<>();
        String key = type == DriveConfig.FUEL_DIESEL ? "B7" : type == DriveConfig.FUEL_E10 ? "E10" : "E5";
        List<Station> out = new ArrayList<>();
        boolean any = false;
        for (String url : UK_FEEDS) {
            String body = Net.get(url, 8_000_000);
            if (body == null) continue;
            try {
                JSONArray rows = new JSONObject(body).optJSONArray("stations");
                if (rows == null) continue;
                any = true;
                for (int i = 0; i < rows.length(); i++) {
                    JSONObject o = rows.getJSONObject(i);
                    JSONObject loc = o.optJSONObject("location");
                    JSONObject prices = o.optJSONObject("prices");
                    if (loc == null || prices == null || !prices.has(key)) continue;
                    double p = prices.optDouble(key, 0);
                    if (p > 20) p = p / 100.0; // pence
                    if (p <= 0.3 || p > 5) continue;
                    Station s = new Station();
                    s.id = o.optString("site_id");
                    double la = loc.optDouble("latitude", Double.NaN);
                    double lo = loc.optDouble("longitude", Double.NaN);
                    s.lat = Double.isNaN(la) ? parseNumber(loc.optString("latitude")) : la;
                    s.lon = Double.isNaN(lo) ? parseNumber(loc.optString("longitude")) : lo;
                    s.price = p;
                    s.name = joinName(o.optString("brand", ""), o.optString("address", ""));
                    s.cc = "gb";
                    if (s.lat != 0) out.add(s);
                }
            } catch (Throwable t) {
                Drive.log("fuel gb: bad feed " + url);
            }
        }
        return any ? out : null;
    }

    /** "1,791 €", "1.791", " 1,6 ", "4.2E-4" → number; 0 when none. */
    static double parseNumber(String s) {
        if (s == null) return 0;
        String trimmed = s.trim();
        StringBuilder b = new StringBuilder();
        boolean hasExp = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch >= '0' && ch <= '9') {
                b.append(ch);
            } else if ((ch == '-' || ch == '+') && (b.length() == 0 || (hasExp && (b.charAt(b.length() - 1) == 'E' || b.charAt(b.length() - 1) == 'e')))) {
                b.append(ch);
            } else if ((ch == ',' || ch == '.') && !hasExp) {
                b.append('.');
            } else if ((ch == 'e' || ch == 'E') && b.length() > 0 && !hasExp && i + 1 < trimmed.length()) {
                char next = trimmed.charAt(i + 1);
                if ((next >= '0' && next <= '9') || next == '+' || next == '-') {
                    b.append('E');
                    hasExp = true;
                } else {
                    break;
                }
            } else if (b.length() > 0) {
                break;
            }
        }
        try {
            return b.length() == 0 ? 0 : Double.parseDouble(b.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // endregion

    /** Length of the stretch of route searched for a fill-up, ending at the last safe point. */
    static final double WINDOW_M = 60_000;

    /**
     * How far the car may still go before refuelling, from the range the driver gave: a margin of
     * 15% (at least 30 km) is kept for the detour and the estimate's error, never more than half. Pure.
     */
    static double reachM(double rangeKm) {
        double range = Math.max(0, rangeKm) * 1000.0;
        return Math.max(range * 0.5, range - Math.max(30_000, range * 0.15));
    }

    /**
     * The stretch of route {from, to, arrives (1 or 0)} where to look for fuel, the car being at
     * {@code alongM} of a route of {@code lengthM}: the last {@link #WINDOW_M} before the safe reach,
     * so the tank is used as long as possible and one stop goes as far as it can. When the destination
     * is within reach, the next {@link #WINDOW_M} ahead (the driver asked for fuel all the same). Pure.
     */
    static double[] window(double alongM, double lengthM, double rangeKm) {
        double clampedAlong = Math.max(0, Math.min(alongM, lengthM));
        double last = Math.max(0, lengthM - 2_000);
        double start = Math.min(clampedAlong + 2_000, Math.max(clampedAlong, last));
        if (last < start) last = Math.min(lengthM, Math.max(start, lengthM));
        double reach = clampedAlong + reachM(rangeKm);
        boolean arrives = reach >= last;
        double to = arrives ? Math.min(last, start + WINDOW_M) : Math.min(lengthM, reach);
        double from = arrives ? start : Math.max(start, reach - WINDOW_M);
        if (from > lengthM) from = lengthM;
        if (to < from) to = from;
        if (to > lengthM) to = lengthM;
        return new double[] {from, to, arrives ? 1 : 0};
    }

    /**
     * The stations between {@code fromM} and {@code toM} of the route, up to 4 km off it (IO thread):
     * up to 4 distinct options, the cheapest (fill-up plus detour fuel) first, then the shortest
     * detour and the best price/time compromise; at equal value the one further along wins.
     */
    static List<Station> candidatesBetween(RouteTracker.Route r, double fromM, double toM, int type, double litres, double l100) {
        List<Station> pool = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        double len = r.length();
        double from = Math.max(0, Math.min(len, Math.max(Math.min(1_000, len), fromM)));
        double to = Math.max(from, Math.min(len, Math.min(Math.max(from, len - 1_000), toM)));
        for (double s = from; s <= to + 1; s += 12_000) {
            double clamped = Math.min(s, to);
            double[] p = RouteTracker.pointAt(r, clamped);
            boolean fastHitAtPoint = false;
            for (String cc : orderCountriesFastFirst(RadarApi.countryAt(p[0], p[1]))) {
                if (!COUNTRIES.contains(cc)) continue;
                // Avoid downloading a 15 MB foreign national feed when a fast point API already covered this spot
                if (fastHitAtPoint && !isFastCountry(cc) && !isNationalCached(cc, type)) continue;
                List<Station> near = near(cc, p[0], p[1], 10_000, type);
                if (near == null || near.isEmpty()) continue;
                lastCc = cc;
                int addedHere = 0;
                for (Station st : near) {
                    String key = cc + st.id + "|" + Math.round(st.lat * 1e4) + "," + Math.round(st.lon * 1e4);
                    if (seen.contains(key)) continue;
                    int seg = segmentAt(r, clamped);
                    RouteTracker.Fit fit = RouteTracker.ahead(r, seg, st.lat, st.lon, 15_000, 15_000, -1);
                    if (fit == null || fit.lateral > 4_000 || fit.along < from - 1_000 || fit.along > to + 2_000) continue;
                    seen.add(key);
                    st.along = fit.along;
                    st.detourM = 2 * fit.lateral * ROAD_FACTOR;
                    st.detourMin = st.detourM <= 350 ? 0 : Math.max(1, (int) Math.round(st.detourM / 750.0));
                    st.cost = st.price * litres + st.detourM / 1000.0 * l100 / 100.0 * st.price;
                    pool.add(st);
                    addedHere++;
                }
                if (addedHere > 0 && isFastCountry(cc)) fastHitAtPoint = true;
            }
            if (clamped >= to) break;
        }
        if (pool.isEmpty()) return pool;
        pool = filterDominantCurrency(pool);

        Station cheapest = null, shortest = null, balanced = null;
        double bestBalance = Double.MAX_VALUE;
        for (Station st : pool) {
            if (cheapest == null || st.cost < cheapest.cost - 0.05
                    || (Math.abs(st.cost - cheapest.cost) <= 0.05 && st.detourM < cheapest.detourM)) {
                cheapest = st;
            }
            if (shortest == null || st.detourM < shortest.detourM - 100
                    || (Math.abs(st.detourM - shortest.detourM) <= 100 && st.along > shortest.along)) {
                shortest = st;
            }
            // Value each detour minute at 0.30 of currency (18/h) to pick a smart price/time compromise
            double score = st.cost + st.detourMin * 0.30;
            if (score < bestBalance) {
                bestBalance = score;
                balanced = st;
            }
        }
        List<Station> out = new ArrayList<>();
        if (cheapest != null) {
            cheapest.badge = T.t("Cheapest");
            cheapest.role = 1;
            out.add(cheapest);
        }
        if (shortest != null && !out.contains(shortest)) {
            shortest.badge = shortest.detourMin == 0 ? T.t("On the route") : T.t("Shortest detour");
            shortest.role = 2;
            out.add(shortest);
        }
        if (balanced != null && !out.contains(balanced)) {
            balanced.badge = T.t("Balanced");
            balanced.role = 3;
            out.add(balanced);
        }
        // Fill up to 4 options with next cheapest
        Collections.sort(pool, new java.util.Comparator<Station>() {
            @Override
            public int compare(Station a, Station b) {
                return Double.compare(a.cost, b.cost);
            }
        });
        for (Station st : pool) {
            if (out.size() >= 4) break;
            if (!out.contains(st)) out.add(st);
        }
        return out;
    }

    /** Picks the station matching {@code pickMode}: 1 cheapest, 2 shortest detour, 3 balanced. */
    static Station pickByMode(List<Station> candidates, int pickMode) {
        if (candidates == null || candidates.isEmpty()) return null;
        if (pickMode == 1) return candidates.get(0); // cheapest is always first
        Station best = candidates.get(0);
        if (pickMode == 2) {
            for (Station s : candidates) {
                if (s.detourM < best.detourM - 50
                        || (Math.abs(s.detourM - best.detourM) <= 50 && s.along > best.along)) {
                    best = s;
                }
            }
            return best;
        }
        double bestScore = Double.MAX_VALUE;
        for (Station s : candidates) {
            double sc = s.cost + s.detourMin * 0.30;
            if (sc < bestScore) {
                bestScore = sc;
                best = s;
            }
        }
        return best;
    }

    /** Pill color on the map by role: 1 cheapest (green), 2 fastest (blue), 3 balanced (orange), 0 other. Pure. */
    static int pinColor(int role) {
        if (role == 1) return 0xFF2E7D32;
        if (role == 2) return 0xFF1565C0;
        if (role == 3) return 0xFFEF6C00;
        return 0xFF455A64;
    }

    /** Short map pill label for a station: short name, price, and detour. Pure. */
    static String formatPinText(Station s) {
        String p = price(s.price, s.cc);
        StringBuilder sb = new StringBuilder();
        if (s.name != null && !s.name.isEmpty()) {
            String shortName = s.name;
            int comma = shortName.indexOf(',');
            if (comma > 0) shortName = shortName.substring(0, comma).trim();
            if (shortName.length() > 16) shortName = shortName.substring(0, 15).trim() + "…";
            if (!shortName.isEmpty()) sb.append(shortName).append(" · ");
        }
        sb.append(p);
        if (s.detourMin > 0) sb.append(" · +").append(s.detourMin).append(" min");
        return sb.toString();
    }

    /**
     * Removes {@code picked} and all sibling stations in the same refuel leg (or within 20 km),
     * so choosing one station clears neighboring alternatives without hiding future legs. Pure.
     */
    static List<Station> removeLegStations(List<Station> stations, Station picked) {
        List<Station> out = new ArrayList<>();
        if (stations == null) return out;
        for (Station s : stations) {
            if (s == null || s == picked) continue;
            if (picked != null && (s.leg == picked.leg || Stops.dist(s.lat, s.lon, picked.lat, picked.lon) < 20_000)) {
                continue;
            }
            out.add(s);
        }
        return out;
    }

    /**
     * Computes the refuel search windows along a trip of {@code lengthM} starting at {@code alongM},
     * using {@code firstRangeKm} for the first leg and {@code maxRangeKm} for subsequent legs. Pure.
     */
    static List<double[]> legWindows(double alongM, double lengthM, int firstRangeKm, int maxRangeKm) {
        List<double[]> out = new ArrayList<>();
        double cur = Math.max(0, alongM);
        int rKm = Math.max(10, firstRangeKm);
        int maxKm = Math.max(10, maxRangeKm);
        for (int leg = 0; leg < 6; leg++) {
            double[] w = window(cur, lengthM, rKm);
            if (w[2] > 0) {
                if (leg == 0) out.add(new double[] {w[0], w[1]});
                break;
            }
            out.add(new double[] {w[0], w[1]});
            double next = Math.max(cur + 1000, w[1]);
            if (next >= lengthM - 2_000) break;
            cur = next;
            rKm = maxKm;
        }
        return out;
    }

    /**
     * Collects candidate stations across all refuel legs of a route (using {@code firstRangeKm} for the
     * first leg and {@code maxRangeKm} for subsequent legs). IO thread.
     */
    static List<Station> candidatesForTrip(RouteTracker.Route r, double alongM, int firstRangeKm, int maxRangeKm,
            int mode, int type, double litres, double l100) {
        List<Station> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        double cur = Math.max(0, alongM);
        int rKm = Math.max(10, firstRangeKm);
        int maxKm = Math.max(10, maxRangeKm);
        double len = r.length();
        for (int leg = 0; leg < 6; leg++) {
            double[] w = window(cur, len, rKm);
            boolean arrives = w[2] > 0;
            if (arrives && leg > 0) break;
            List<Station> cands = candidatesBetween(r, w[0], w[1], type, litres, l100);
            if (cands != null) {
                for (Station st : cands) {
                    String k = st.cc + st.id + "|" + Math.round(st.lat * 1e4) + "," + Math.round(st.lon * 1e4);
                    if (seen.add(k)) {
                        st.leg = leg;
                        out.add(st);
                    }
                }
            }
            if (arrives) break;
            Station pick = pickByMode(cands, mode);
            double next = pick != null && pick.along > cur + 1000 ? pick.along : Math.max(cur + 1000, w[1]);
            if (next >= len - 2_000) break;
            cur = next;
            rKm = maxKm;
        }
        return out;
    }
}
