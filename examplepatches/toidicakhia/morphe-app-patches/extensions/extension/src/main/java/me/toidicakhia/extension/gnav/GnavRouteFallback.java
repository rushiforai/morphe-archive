/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.gnav;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Captures the route request before G Navigation starts talking to its gateway, then
 * produces a route from public OpenStreetMap OSRM servers when the gateway rejects the
 * request with HTTP 401 (for example after a single-device sign-out).
 *
 * <p>The captured request lives in a {@link ThreadLocal} because route providers are
 * invoked from different coroutine dispatcher threads and may be retried concurrently.
 * Route objects produced by a successful fallback are remembered by identity so
 * G Navigation's online traffic-rules validation, which needs a live account session,
 * skips the account-only endpoint for those routes only.
 */
public final class GnavRouteFallback {

    private static final String PRIMARY_OSRM_HOST = "https://routing.openstreetmap.de";
    private static final String SECONDARY_OSRM_HOST = "https://router.project-osrm.org";
    private static final String CAR_PATH = "/routed-car";
    private static final String USER_AGENT = "GNavigation/3.3 (Android)";
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 12000;

    private static final ThreadLocal<Request> CURRENT = new ThreadLocal<>();
    private static final Map<Object, Boolean> FALLBACK_ROUTES =
            Collections.synchronizedMap(new IdentityHashMap<Object, Boolean>());
    private static final int MAX_TRACKED_ROUTES = 64;

    private GnavRouteFallback() {
    }

    /** Stores the parameters of the route request currently being executed on this thread. */
    public static void remember(
            double originLat,
            double originLon,
            double destLat,
            double destLon,
            String profileName,
            int alternatives) {
        CURRENT.set(new Request(originLat, originLon, destLat, destLon, profileName, alternatives));
    }

    /**
     * Fetches an OSRM route for the remembered request. Returns the raw OSRM JSON payload
     * (the same format G Navigation's OSRM parser consumes), or {@code null} when no
     * route could be obtained.
     */
    public static String fetchOsrmRouteJson() {
        Request request = CURRENT.get();
        CURRENT.remove();
        if (request == null || !request.isValid()) {
            return null;
        }

        String primary = buildOsrmUrl(
                PRIMARY_OSRM_HOST,
                request.profileName,
                request.originLat,
                request.originLon,
                request.destLat,
                request.destLon,
                request.alternatives);
        String body = requestJson(primary);
        if (isUsableOsrmPayload(body)) {
            return body;
        }

        // The backup server only routes cars.
        if (!CAR_PATH.equals(profilePath(request.profileName))) {
            return null;
        }
        String secondary = buildOsrmUrl(
                SECONDARY_OSRM_HOST,
                request.profileName,
                request.originLat,
                request.originLon,
                request.destLat,
                request.destLon,
                request.alternatives);
        body = requestJson(secondary);
        if (isUsableOsrmPayload(body)) {
            return body;
        }
        return null;
    }

    /**
     * Fetches and parses a fallback route for the current thread's captured request.
     * Returns the parsed OSRM route list, or {@code null} when unavailable.
     */
    public static Object fallbackOsrmRoute() {
        String body = fetchOsrmRouteJson();
        if (body == null) {
            return null;
        }
        Object parsed = parseOsrmRoute(body);
        if (parsed != null) {
            rememberFallbackRoutes(parsed);
        }
        return parsed;
    }

    static void rememberFallbackRoutes(Object parsed) {
        if (!(parsed instanceof Iterable)) {
            return;
        }
        synchronized (FALLBACK_ROUTES) {
            if (FALLBACK_ROUTES.size() > MAX_TRACKED_ROUTES) {
                FALLBACK_ROUTES.clear();
            }
            for (Object route : (Iterable<?>) parsed) {
                if (route != null) {
                    FALLBACK_ROUTES.put(route, Boolean.TRUE);
                }
            }
        }
    }

    /**
     * Returns true for the exact route objects produced by the OSRM fallback so every
     * traffic-rules validation pass (route filtering, route start and recalculation) skips
     * the account-only validation endpoint for those routes without affecting routes that
     * came from the routing server.
     */
    public static boolean shouldBypassTrafficValidation(Object route) {
        if (route == null) {
            return false;
        }
        return FALLBACK_ROUTES.containsKey(route);
    }

    /**
     * Parses an OSRM payload with G Navigation's own OSRM parser ({@code ty.h0(String, String)}).
     * The second argument is an optional driving-side override; the app itself passes
     * {@code null} when parsing a GNAV response that already carries its own driving side.
     * Returns the parsed route list, or {@code null} if parsing failed.
     */
    private static Object parseOsrmRoute(String body) {
        try {
            Class<?> parser = Reflect.loadClass("ty");
            ReflectMethod method = Reflect.findMethod(parser, "h0", String.class, String.class);
            return method != null ? method.invokeStatic(body, (Object) null) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String buildOsrmUrl(
            String host,
            String profileName,
            double originLat,
            double originLon,
            double destLat,
            double destLon,
            int alternatives) {
        String basePath = SECONDARY_OSRM_HOST.equals(host) ? "" : profilePath(profileName);
        StringBuilder url = new StringBuilder(host)
                .append(basePath)
                .append("/route/v1/driving/")
                .append(formatCoordinate(originLon))
                .append(',')
                .append(formatCoordinate(originLat))
                .append(';')
                .append(formatCoordinate(destLon))
                .append(',')
                .append(formatCoordinate(destLat))
                .append("?overview=full&geometries=geojson&steps=true");
        int requestedAlternatives = Math.max(1, Math.min(3, alternatives));
        if (requestedAlternatives > 1) {
            url.append("&alternatives=").append(requestedAlternatives);
        }
        return url.toString();
    }

    static String profilePath(String profileName) {
        if ("BICYCLE".equalsIgnoreCase(profileName)) {
            return "/routed-bike";
        }
        if ("FOOT".equalsIgnoreCase(profileName)) {
            return "/routed-foot";
        }
        // CAR and MOTORCYCLE use the car profile; public OSRM has no motorcycle profile.
        return CAR_PATH;
    }

    private static String formatCoordinate(double value) {
        return String.format(Locale.US, "%.6f", value);
    }

    private static String requestJson(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", USER_AGENT);

            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                return null;
            }
            InputStream stream = connection.getInputStream();
            if (stream == null) {
                return null;
            }
            return readAll(stream);
        } catch (Exception ignored) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String readAll(InputStream stream) throws IOException {
        try (InputStream input = stream; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }

    static boolean isUsableOsrmPayload(String body) {
        if (body == null || body.isEmpty()) {
            return false;
        }
        try {
            JSONObject root = new JSONObject(body);
            if (!"Ok".equals(root.optString("code"))) {
                return false;
            }
            JSONArray routes = root.optJSONArray("routes");
            return routes != null && routes.length() > 0;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static final class Request {
        final double originLat;
        final double originLon;
        final double destLat;
        final double destLon;
        final String profileName;
        final int alternatives;

        Request(
                double originLat,
                double originLon,
                double destLat,
                double destLon,
                String profileName,
                int alternatives) {
            this.originLat = originLat;
            this.originLon = originLon;
            this.destLat = destLat;
            this.destLon = destLon;
            this.profileName = profileName;
            this.alternatives = alternatives;
        }

        boolean isValid() {
            return isCoordinate(originLat, originLon) && isCoordinate(destLat, destLon);
        }

        private static boolean isCoordinate(double lat, double lon) {
            return Double.isFinite(lat)
                    && Double.isFinite(lon)
                    && lat >= -90.0
                    && lat <= 90.0
                    && lon >= -180.0
                    && lon <= 180.0;
        }
    }
}
