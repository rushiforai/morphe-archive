package app.template.extension.runna;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keyless OpenStreetMap rendering overlay for Runna's react-native-maps view.
 *
 * <p>Runna re-signing invalidates its Google Maps Android API key: GMS rejects the token
 * out-of-process, so the Google renderer draws only a watermark. Instead of trying to
 * forge a token, this hook keeps Runna's existing GoogleMap wrapper for camera state and
 * RN event callbacks and adds a WebView overlay above the Google map surface. The overlay
 * renders keyless raster map tiles (OpenStreetMap roads, Esri satellite, Esri terrain and
 * a filtered dark OSM style), owns pan/pinch/double-tap gestures, draws a directional
 * heading arrow with an accuracy ring, mirrors the route polyline, and provides native
 * map-style and recenter controls. The overlay owns its camera and follows accepted
 * location fixes immediately in one JS bridge call; a lightweight route poller mirrors
 * only changed route geometry from the host feature list.</p>
 *
 * <p>Fail-open by contract: any reflection/WebView/location failure is caught and logged
 * once; the host app keeps running with whatever the stock map shows.</p>
 */
public final class RunnaOsmMap {
    private static final String TAG = "MorpheRunnaOsm";
    private static final String TILE_URL = "https://tile.openstreetmap.org/";
    private static final String PREFS_NAME = "morphe_runna_osm";
    private static final String PREF_STYLE = "map_style";
    private static final String STYLE_ROADS = "roads";
    private static final String STYLE_SATELLITE = "satellite";
    private static final String STYLE_TERRAIN = "terrain";
    private static final String STYLE_DARK = "dark";
    private static final long ROUTE_POLL_MS = 500L;
    private static final Map<View, Overlay> OVERLAYS = new WeakHashMap<>();
    private static boolean failureLogged = false;

    private RunnaOsmMap() {
    }

    /**
     * Called from the patched {@code com.rnmaps.maps.c0.c(rd.c)} on-map-ready callback.
     *
     * @param mapHolder the c0 FrameLayout view
     * @param googleMap the rd.c GoogleMap wrapper
     */
    public static void onMapReady(Object mapHolder, Object googleMap) {
        try {
            if (!(mapHolder instanceof ViewGroup)) return;
            ViewGroup host = (ViewGroup) mapHolder;
            if (host.getContext() == null) return;
            Overlay overlay = OVERLAYS.get(host);
            if (overlay == null) {
                overlay = new Overlay(host);
                OVERLAYS.put(host, overlay);
            }
            overlay.start(googleMap);
        } catch (Throwable t) {
            logFailure("attach", t);
        }
    }

    private static void logFailure(String where, Throwable t) {
        if (failureLogged) return;
        failureLogged = true;
        try {
            Log.w(TAG, "OSM map overlay disabled after " + where + " failure: " + t, t);
        } catch (Throwable ignored) {
            // Logging must never escape an extension hook.
        }
    }

    private static final class Overlay extends FrameLayout {
        final WebView webView;
        final ViewGroup hostView;
        final Handler handler = new Handler(Looper.getMainLooper());
        Object googleMap;
        boolean pageLoaded = false;
        boolean attached = false;
        boolean locationStarted = false;
        LocationManager locationManager;
        LocationListener locationListener;
        Location lastLocation;
        Location lastAcceptedLocation;
        double lastSentLat = Double.NaN;
        double lastSentLng = Double.NaN;
        double lastSentZoom = Double.NaN;
        double lastSentBearing = Double.NaN;
        double lastSentTilt = Double.NaN;
        double lastSentAccuracy = Double.NaN;
        double lastSentHeading = Double.NaN;
        int locationUpdatesSeen = 0;
        int forwardedLocationEvents = 0;
        int cameraReadsLogged = 0;
        int hostCameraCalls = 0;
        String lastRoutesJson = "";
        String lastRouteSignature = "";
        int lastRouteLineCount = -1;
        int[] lastRouteCounts = new int[0];
        double[] lastRouteFirstLat = new double[0];
        double[] lastRouteFirstLng = new double[0];
        Method routeCountMethod;
        Method routeChildMethod;
        Class<?> routeCoordsOwner;
        Field routeCoordsField;
        Class<?> routeLatLngOwner;
        Method routeGetLatitude;
        Method routeGetLongitude;
        Field routeLatitudeField;
        Field routeLongitudeField;
        long lastFeaturePoll = 0L;
        long lastMockLocationTime = 0L;
        boolean followUser = true;
        boolean userInteracted = false;
        float downX;
        float downY;
        float lastX;
        float lastY;
        long downTime;
        long lastTapTime;
        float lastDist;
        float lastMidX;
        float lastMidY;
        boolean gestureMoved;
        boolean hostCameraControlFailed = false;
        boolean directCamera = false;
        Object locationEventForwarder;
        Method locationEventMethod;
        TextView styleButton;
        TextView recenterButton;
        boolean controlsTouch = false;
        String mapStyle = STYLE_ROADS;
        double lastHeading = 0.0;

        final Runnable routePoll = new Runnable() {
            @Override
            public void run() {
                if (!hostView.isAttachedToWindow()) {
                    return;
                }
                try {
                    ensureAttached();
                    if (webView != null && getWindowVisibility() == View.VISIBLE) {
                        mirrorRouteFeatures();
                    }
                } catch (Throwable t) {
                    // Stop polling once the optional feature shape is unavailable; the
                    // base map stays usable and the app stays alive.
                    Log.w(TAG, "route poll stopped: " + t);
                    return;
                }
                handler.postDelayed(this, ROUTE_POLL_MS);
            }
        };

        Overlay(ViewGroup host) {
            super(host.getContext());
            hostView = host;
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String savedStyle = prefs == null ? null : prefs.getString(PREF_STYLE, STYLE_ROADS);
            if (savedStyle != null && isKnownStyle(savedStyle)) {
                mapStyle = savedStyle;
            }
            initLocationEventForwarder();
            setClickable(false);
            setFocusable(false);
            setFocusableInTouchMode(false);
            setBackgroundColor(Color.rgb(232, 230, 225));
            webView = new WebView(host.getContext());
            webView.setClickable(true);
            webView.setFocusable(true);
            webView.setFocusableInTouchMode(true);
            webView.setBackgroundColor(Color.rgb(232, 230, 225));
            WebSettings settings = webView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setBuiltInZoomControls(false);
            settings.setDisplayZoomControls(false);
            settings.setSupportZoom(false);
            settings.setLoadWithOverviewMode(false);
            settings.setUseWideViewPort(false);
            settings.setUserAgentString(settings.getUserAgentString() + " MorpheRunnaOSM/1.0");
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    pageLoaded = true;
                    evalJs("window.osmSetStyle&&window.osmSetStyle('" + mapStyle + "')");
                    if (lastLocation != null) {
                        if (directCamera && followUser) {
                            pushDirectCameraAndLocation(lastLocation);
                        } else {
                            pushLocationDot(lastLocation);
                        }
                    }
                }
            });
            addView(webView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            createControls(mapStyle);
            webView.loadDataWithBaseURL(TILE_URL, OSM_HTML, "text/html", "utf-8", null);

            attachToHostContainer();
        }

        /**
         * Choose the inner ViewGroup that holds the Google Maps view (c0 is managed by
         * React Native, which can drop unknown direct children when its feature views
         * change, e.g. when the recording screen starts). Keeping the overlay inside the
         * Google container — or re-adding it if anything removes it — survives navigation.
         */
        ViewGroup resolveContainer() {
            ViewGroup host = hostView;
            for (int i = 0; i < host.getChildCount(); i++) {
                View child = host.getChildAt(i);
                if (child == this) continue;
                String name = child.getClass().getName();
                if (name.endsWith(".j0")) continue;
                if (child instanceof ViewGroup) {
                    return (ViewGroup) child;
                }
            }
            return host;
        }

        void attachToHostContainer() {
            ViewGroup container = resolveContainer();
            ViewGroup.LayoutParams lp = container instanceof FrameLayout
                    ? new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT)
                    : new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
            if (getParent() == container) {
                bringToFront();
                return;
            }
            if (getParent() instanceof ViewGroup) {
                ((ViewGroup) getParent()).removeView(this);
            }
            container.addView(this, lp);
            attached = true;
        }

        void ensureAttached() {
            if (!hostView.isAttachedToWindow()) return;
            if (getParent() == null) {
                attachToHostContainer();
            }
        }

        boolean isKnownStyle(String style) {
            return STYLE_ROADS.equals(style) || STYLE_SATELLITE.equals(style)
                    || STYLE_TERRAIN.equals(style) || STYLE_DARK.equals(style);
        }

        String shortStyleLabel(String style) {
            if (STYLE_SATELLITE.equals(style)) return "Sat";
            if (STYLE_TERRAIN.equals(style)) return "Topo";
            if (STYLE_DARK.equals(style)) return "Dark";
            return "Map";
        }

        void createControls(String style) {
            float density = getResources().getDisplayMetrics().density;
            int stroke = Math.max(1, Math.round(density));

            styleButton = new TextView(getContext());
            styleButton.setText(shortStyleLabel(style));
            styleButton.setTextColor(Color.WHITE);
            styleButton.setTextSize(13f);
            styleButton.setTypeface(Typeface.DEFAULT_BOLD);
            styleButton.setGravity(Gravity.CENTER);
            styleButton.setPadding(Math.round(14 * density), 0, Math.round(14 * density), 0);
            GradientDrawable styleBg = new GradientDrawable();
            styleBg.setShape(GradientDrawable.RECTANGLE);
            styleBg.setCornerRadius(20 * density);
            styleBg.setColor(0xCC1E1E1E);
            styleBg.setStroke(stroke, 0x40FFFFFF);
            styleButton.setBackground(styleBg);
            styleButton.setElevation(4 * density);
            styleButton.setContentDescription("Change map style");
            styleButton.setClickable(true);
            styleButton.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    showStyleMenu();
                }
            });
            FrameLayout.LayoutParams styleLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Math.round(40 * density));
            styleLp.gravity = Gravity.TOP | Gravity.START;
            styleLp.leftMargin = Math.round(12 * density);
            styleLp.topMargin = Math.round(92 * density);
            addView(styleButton, styleLp);

            recenterButton = new TextView(getContext());
            recenterButton.setText("\u25CE");
            recenterButton.setTextColor(Color.WHITE);
            recenterButton.setTextSize(22f);
            recenterButton.setGravity(Gravity.CENTER);
            GradientDrawable recenterBg = new GradientDrawable();
            recenterBg.setShape(GradientDrawable.OVAL);
            recenterBg.setColor(0xCC1E1E1E);
            recenterBg.setStroke(stroke, 0x40FFFFFF);
            recenterButton.setBackground(recenterBg);
            recenterButton.setElevation(4 * density);
            recenterButton.setContentDescription("Recenter map on current location");
            recenterButton.setClickable(true);
            recenterButton.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    recenterOnUser();
                }
            });
            FrameLayout.LayoutParams recenterLp = new FrameLayout.LayoutParams(
                    Math.round(44 * density), Math.round(44 * density));
            recenterLp.gravity = Gravity.TOP | Gravity.START;
            recenterLp.leftMargin = Math.round(12 * density);
            recenterLp.topMargin = Math.round(140 * density);
            addView(recenterButton, recenterLp);
        }

        void showStyleMenu() {
            try {
                PopupMenu popup = new PopupMenu(getContext(), styleButton);
                popup.getMenu().add(0, 0, 0, "Roads (OpenStreetMap)");
                popup.getMenu().add(0, 1, 1, "Satellite (Esri)");
                popup.getMenu().add(0, 2, 2, "Terrain (Esri Topo)");
                popup.getMenu().add(0, 3, 3, "Dark (OSM style)");
                popup.setOnMenuItemClickListener(item -> {
                    switch (item.getItemId()) {
                        case 0:
                            applyMapStyle(STYLE_ROADS);
                            break;
                        case 1:
                            applyMapStyle(STYLE_SATELLITE);
                            break;
                        case 2:
                            applyMapStyle(STYLE_TERRAIN);
                            break;
                        case 3:
                            applyMapStyle(STYLE_DARK);
                            break;
                        default:
                            break;
                    }
                    return true;
                });
                popup.show();
            } catch (Throwable t) {
                // Fall back to cycling styles if a popup window cannot be created.
                if (STYLE_ROADS.equals(mapStyle)) applyMapStyle(STYLE_SATELLITE);
                else if (STYLE_SATELLITE.equals(mapStyle)) applyMapStyle(STYLE_TERRAIN);
                else if (STYLE_TERRAIN.equals(mapStyle)) applyMapStyle(STYLE_DARK);
                else applyMapStyle(STYLE_ROADS);
            }
        }

        void applyMapStyle(String style) {
            mapStyle = style;
            if (styleButton != null) styleButton.setText(shortStyleLabel(style));
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs != null) prefs.edit().putString(PREF_STYLE, style).apply();
            evalJs("window.osmSetStyle&&window.osmSetStyle('" + style + "')");
        }

        void recenterOnUser() {
            followUser = true;
            userInteracted = false;
            if (lastAcceptedLocation == null && lastLocation != null) {
                lastAcceptedLocation = lastLocation;
            }
            Location target = lastLocation;
            if (target == null) {
                startLocation();
                return;
            }
            lastSentLat = Double.NaN;
            lastSentLng = Double.NaN;
            lastSentZoom = Double.NaN;
            lastSentBearing = Double.NaN;
            lastSentTilt = Double.NaN;
            lastSentAccuracy = Double.NaN;
            lastSentHeading = Double.NaN;
            if (!directCamera) {
                try {
                    setHostCamera(target, 15.5f);
                } catch (Throwable t) {
                    hostCameraControlFailed = true;
                    directCamera = true;
                }
            }
            if (directCamera) {
                pushDirectCameraAndLocation(target);
            } else {
                pushCamera(new CameraSnapshot(target.getLatitude(), target.getLongitude(),
                        15.5, 0.0, 0.0));
            }
        }

        void updateHeading(Location location, Location previous) {
            if (location == null) return;
            if (location.hasBearing() && location.hasSpeed() && location.getSpeed() > 0.5f) {
                double bearing = location.getBearing();
                if (isFinite(bearing)) {
                    lastHeading = ((bearing % 360.0) + 360.0) % 360.0;
                }
                return;
            }
            if (previous == null) return;
            float[] results = new float[3];
            Location.distanceBetween(previous.getLatitude(), previous.getLongitude(),
                    location.getLatitude(), location.getLongitude(), results);
            if (results[0] >= 1.5f && results[0] <= 200f && isFinite(results[1])) {
                lastHeading = ((results[1] % 360.0) + 360.0) % 360.0;
            }
        }

        boolean isPointInView(View v, float x, float y) {
            return v != null && v.getVisibility() == VISIBLE
                    && x >= v.getLeft() && x < v.getRight()
                    && y >= v.getTop() && y < v.getBottom();
        }

        void start(Object map) {
            googleMap = map;
            followUser = true;
            userInteracted = false;
            // The OSM overlay is the visible map; keep its camera local instead of
            // polling Runna's unauthorized GoogleMap wrapper on the main thread.
            directCamera = true;
            ensureAttached();
            startLocation();
            handler.removeCallbacks(routePoll);
            handler.postDelayed(routePoll, ROUTE_POLL_MS);
        }

        void pushCamera(CameraSnapshot c) {
            if (Math.abs(c.lat - lastSentLat) < 1e-7
                    && Math.abs(c.lng - lastSentLng) < 1e-7
                    && Math.abs(c.zoom - lastSentZoom) < 1e-4
                    && Math.abs(c.bearing - lastSentBearing) < 1e-3
                    && Math.abs(c.tilt - lastSentTilt) < 1e-3) {
                return;
            }
            lastSentLat = c.lat;
            lastSentLng = c.lng;
            lastSentZoom = c.zoom;
            lastSentBearing = c.bearing;
            lastSentTilt = c.tilt;
            String js = "window.osmSetCamera&&window.osmSetCamera("
                    + c.lat + "," + c.lng + "," + c.zoom + ","
                    + c.bearing + "," + c.tilt + ")";
            webView.evaluateJavascript(js, null);
        }

        /**
         * Finds react-native-maps' inner GoogleMap location callback that builds
         * topUserLocationChange events (c0$e: void a(Location), constructed with the c0
         * outer view) without hard-coding its obfuscated name. If Runna's map never
         * receives MyLocation callbacks (the unauthorized Google map does not emit them),
         * forwarding Android LocationManager fixes here restores Runna's own JS location
         * handling, camera follow/recenter and route drawing.
         */
        void initLocationEventForwarder() {
            try {
                Class<?> outer = hostView.getClass();
                Class<?>[] candidates = new Class<?>[0];
                try {
                    candidates = outer.getDeclaredClasses();
                } catch (Throwable ignored) {
                }
                for (Class<?> inner : candidates) {
                    Constructor<?> ctor;
                    try {
                        ctor = inner.getDeclaredConstructor(outer);
                        ctor.setAccessible(true);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    for (Method method : inner.getDeclaredMethods()) {
                        Class<?>[] params = method.getParameterTypes();
                        if (method.getReturnType() == void.class
                                && params.length == 1
                                && params[0] == Location.class) {
                            method.setAccessible(true);
                            locationEventForwarder = ctor.newInstance(hostView);
                            locationEventMethod = method;
                            return;
                        }
                    }
                }
                // Fallback for R8 layouts where the inner class is not listed as declared.
                Class<?> inner = Class.forName(outer.getName() + "$e");
                Constructor<?> ctor = inner.getDeclaredConstructor(outer);
                ctor.setAccessible(true);
                Method method = inner.getDeclaredMethod("a", Location.class);
                method.setAccessible(true);
                locationEventForwarder = ctor.newInstance(hostView);
                locationEventMethod = method;
            } catch (Throwable t) {
                Log.w(TAG, "no map location event forwarder: " + t);
            }
        }

        void forwardLocationToHost(Location location) {
            if (location == null || locationEventForwarder == null || locationEventMethod == null) return;
            try {
                locationEventMethod.invoke(locationEventForwarder, location);
                forwardedLocationEvents++;
            } catch (Throwable t) {
                // Stop trying after the first failure; this is an optional bridge.
                locationEventForwarder = null;
                locationEventMethod = null;
                Log.w(TAG, "location event forwarder failed: " + t);
            }
        }

        /**
         * Prefers newer and more accurate fixes. A mock/GPS fix is not overwritten
         * by a stale or coarser network/fused fix, so the map does not jump between
         * providers. On a real device this still lets GPS take over from network once
         * it has a better or fresher fix.
         */
        boolean shouldAcceptLocation(Location candidate, Location current) {
            if (candidate == null) return false;
            if (current == null) return true;
            if (candidate.isFromMockProvider()) {
                // An active mock provider should drive the route (and make simulated
                // routes reproducible); a fresh mock wins over a non-mock fix.
                if (!current.isFromMockProvider()) return true;
            } else if (current.isFromMockProvider()) {
                // Once the mock provider stops updating, let real fixes take over again
                // after a short grace window instead of rejecting them forever.
                long mockAge = candidate.getTime() - lastMockLocationTime;
                if (lastMockLocationTime > 0L && mockAge >= 0L && mockAge < 5000L) return false;
            }
            long timeDelta = candidate.getTime() - current.getTime();
            if (timeDelta > 10000L) return true;
            if (timeDelta < -3000L) return false;
            float accuracyDelta = candidate.getAccuracy() - current.getAccuracy();
            if (accuracyDelta < -15f) return true;
            if (accuracyDelta > 15f) return false;
            boolean currentGps = "gps".equals(current.getProvider());
            boolean candidateGps = "gps".equals(candidate.getProvider());
            if (currentGps && !candidateGps && timeDelta < 5000L && accuracyDelta > -5f) {
                return false;
            }
            return timeDelta > 0L;
        }

        void startLocation() {
            if (locationStarted) return;
            try {
                Context context = getContext();
                if (context == null) return;
                if (context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED
                        && context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
                if (locationManager == null) return;
                locationListener = new LocationListener() {
                    @Override
                    public void onLocationChanged(Location location) {
                        if (!shouldAcceptLocation(location, lastAcceptedLocation)) {
                            return;
                        }
                        updateHeading(location, lastAcceptedLocation);
                        if (location.isFromMockProvider()) {
                            lastMockLocationTime = location.getTime();
                        }
                        lastAcceptedLocation = location;
                        locationUpdatesSeen++;
                        pushLocation(location);
                    }

                    @Override
                    public void onStatusChanged(String provider, int status, Bundle extras) {
                    }

                    @Override
                    public void onProviderEnabled(String provider) {
                    }

                    @Override
                    public void onProviderDisabled(String provider) {
                    }
                };
                boolean registered = false;
                String[] providers = new String[]{
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                };
                Location last = null;
                for (String provider : providers) {
                    try {
                        if (!locationManager.isProviderEnabled(provider)) continue;
                        locationManager.requestLocationUpdates(
                                provider, 1000L, 0f, locationListener, Looper.getMainLooper());
                        registered = true;
                        if (last == null) {
                            last = locationManager.getLastKnownLocation(provider);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "provider " + provider + " request failed: " + t);
                    }
                }
                locationStarted = registered;
                final Location initialLocation = last;
                if (initialLocation != null) {
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (lastAcceptedLocation == null) {
                                lastAcceptedLocation = initialLocation;
                            }
                            pushLocation(initialLocation);
                        }
                    });
                }
            } catch (Throwable t) {
                // Location permission may be revoked or provider absent; the map is still useful.
            }
        }

        /**
         * Runna's route is a react-native-maps Polyline feature child of the map view
         * (com.rnmaps.maps.u). The Google renderer that would draw it is covered by the
         * OSM overlay, so read the feature's LatLng list and mirror it into the OSM
         * canvas. This keeps the recorded route visible on the keyless map without
         * depending on pixel-level access to the Google map surface.
         */
        void mirrorRouteFeatures() {
            if (!pageLoaded || webView == null) return;
            try {
                if (routeCountMethod == null) {
                    routeCountMethod = hostView.getClass().getMethod("getFeatureCount");
                    routeChildMethod = hostView.getClass().getMethod("e0", int.class);
                }
                Object countValue = routeCountMethod.invoke(hostView);
                if (!(countValue instanceof Integer)) return;
                int count = (Integer) countValue;
                java.util.ArrayList<List<?>> lines = new java.util.ArrayList<>();
                StringBuilder sig = new StringBuilder().append(count);
                for (int i = 0; i < count; i++) {
                    Object child = routeChildMethod.invoke(hostView, i);
                    if (child == null) continue;
                    if (!child.getClass().getName().equals("com.rnmaps.maps.u")) continue;
                    List<?> coords = findLatLngList(child);
                    if (coords == null || coords.size() < 2) continue;
                    Object first = coords.get(0);
                    Object last = coords.get(coords.size() - 1);
                    if (first == null || last == null) continue;
                    double fLat = routeLat(first);
                    double fLng = routeLng(first);
                    double lLat = routeLat(last);
                    double lLng = routeLng(last);
                    if (!isFinite(fLat) || !isFinite(fLng) || !isFinite(lLat) || !isFinite(lLng)) continue;
                    sig.append('|').append(coords.size())
                            .append(':').append(System.identityHashCode(coords))
                            .append(':').append(System.identityHashCode(first))
                            .append(':').append(System.identityHashCode(last))
                            .append(':').append(fLat).append(',').append(fLng);
                    lines.add(coords);
                }
                String signature = sig.toString();
                if (signature.equals(lastRouteSignature)) return;
                if (tryAppendRoutes(lines)) {
                    lastRouteSignature = signature;
                    return;
                }
                StringBuilder sb = new StringBuilder("[");
                boolean firstLine = true;
                for (List<?> coords : lines) {
                    StringBuilder line = new StringBuilder("[");
                    int points = 0;
                    for (int j = 0; j < coords.size(); j++) {
                        Object latLng = coords.get(j);
                        if (latLng == null) continue;
                        double lat = routeLat(latLng);
                        double lng = routeLng(latLng);
                        if (!isFinite(lat) || !isFinite(lng)) continue;
                        if (points > 0) line.append(',');
                        line.append(lat).append(',').append(lng);
                        points++;
                    }
                    if (points < 2) continue;
                    line.append(']');
                    if (!firstLine) sb.append(',');
                    firstLine = false;
                    sb.append(line);
                }
                sb.append(']');
                String json = sb.toString();
                if (!json.equals(lastRoutesJson)) {
                    lastRoutesJson = json;
                    evalJs("window.osmSetRoutes&&window.osmSetRoutes(" + json + ")");
                }
                updateRouteBaseline(lines);
                lastRouteSignature = signature;
            } catch (Throwable ignored) {
                // Host feature shape is optional; the base map stays usable without route mirroring.
            }
        }

        boolean tryAppendRoutes(java.util.List<List<?>> lines) {
            int n = lines.size();
            if (n == 0 || n != lastRouteLineCount || n != lastRouteCounts.length) return false;
            for (int i = 0; i < n; i++) {
                List<?> coords = lines.get(i);
                int oldSize = lastRouteCounts[i];
                if (coords.size() < oldSize) return false;
                if (i < n - 1 && coords.size() != oldSize) return false;
                Object first = coords.get(0);
                if (first == null) return false;
                double fLat = routeLat(first);
                double fLng = routeLng(first);
                if (!isFinite(fLat) || !isFinite(fLng)
                        || fLat != lastRouteFirstLat[i] || fLng != lastRouteFirstLng[i]) return false;
            }
            boolean anyGrowth = false;
            StringBuilder updates = new StringBuilder("[");
            int updateCount = 0;
            for (int i = 0; i < n; i++) {
                List<?> coords = lines.get(i);
                int oldSize = lastRouteCounts[i];
                if (coords.size() == oldSize) continue;
                anyGrowth = true;
                StringBuilder pts = new StringBuilder("[");
                int p = 0;
                for (int j = oldSize; j < coords.size(); j++) {
                    Object latLng = coords.get(j);
                    if (latLng == null) continue;
                    double lat = routeLat(latLng);
                    double lng = routeLng(latLng);
                    if (!isFinite(lat) || !isFinite(lng)) continue;
                    if (p > 0) pts.append(',');
                    pts.append(lat).append(',').append(lng);
                    p++;
                }
                if (p == 0) return false;
                pts.append(']');
                if (updateCount > 0) updates.append(',');
                updates.append("{\"index\":").append(i)
                        .append(",\"points\":").append(pts).append('}');
                updateCount++;
            }
            if (!anyGrowth) return false;
            updates.append(']');
            evalJs("window.osmAppendRoutes&&window.osmAppendRoutes(" + updates + ")");
            updateRouteBaseline(lines);
            return true;
        }

        void updateRouteBaseline(java.util.List<List<?>> lines) {
            lastRouteLineCount = lines.size();
            lastRouteCounts = new int[lines.size()];
            lastRouteFirstLat = new double[lines.size()];
            lastRouteFirstLng = new double[lines.size()];
            for (int i = 0; i < lines.size(); i++) {
                List<?> coords = lines.get(i);
                lastRouteCounts[i] = coords.size();
                Object first = coords.get(0);
                lastRouteFirstLat[i] = first == null ? Double.NaN : routeLat(first);
                lastRouteFirstLng[i] = first == null ? Double.NaN : routeLng(first);
            }
        }

        List<?> findLatLngList(Object feature) {
            try {
                Class<?> cls = feature.getClass();
                if (cls != routeCoordsOwner || routeCoordsField == null) {
                    Field found = null;
                    for (Field field : cls.getDeclaredFields()) {
                        if (!List.class.isAssignableFrom(field.getType())) continue;
                        field.setAccessible(true);
                        Object value = field.get(feature);
                        if (!(value instanceof List)) continue;
                        List<?> list = (List<?>) value;
                        if (!list.isEmpty() && list.get(0) != null
                                && list.get(0).getClass().getSimpleName().equals("LatLng")) {
                            found = field;
                            break;
                        }
                    }
                    routeCoordsOwner = cls;
                    routeCoordsField = found;
                    if (found == null) return null;
                }
                routeCoordsField.setAccessible(true);
                Object value = routeCoordsField.get(feature);
                return value instanceof List ? (List<?>) value : null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        void ensureRouteLatLngHandles(Object latLng) {
            Class<?> cls = latLng.getClass();
            if (cls == routeLatLngOwner && (routeGetLatitude != null || routeLatitudeField != null)) {
                return;
            }
            Method latMethod = null;
            Method lngMethod = null;
            try {
                latMethod = cls.getMethod("getLatitude");
                latMethod.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                lngMethod = cls.getMethod("getLongitude");
                lngMethod.setAccessible(true);
            } catch (Throwable ignored) {
            }
            Field latField = null;
            Field lngField = null;
            if (latMethod == null) latField = declaredField(cls, "a");
            if (lngMethod == null) lngField = declaredField(cls, "b");
            routeLatLngOwner = cls;
            routeGetLatitude = latMethod;
            routeGetLongitude = lngMethod;
            routeLatitudeField = latField;
            routeLongitudeField = lngField;
        }

        Field declaredField(Class<?> cls, String name) {
            try {
                Field field = cls.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (Throwable ignored) {
                return null;
            }
        }

        double routeLat(Object latLng) {
            try {
                ensureRouteLatLngHandles(latLng);
                if (routeGetLatitude != null) {
                    Object value = routeGetLatitude.invoke(latLng);
                    if (value instanceof Number) return ((Number) value).doubleValue();
                }
                if (routeLatitudeField != null) {
                    Object value = routeLatitudeField.get(latLng);
                    if (value instanceof Number) return ((Number) value).doubleValue();
                }
            } catch (Throwable ignored) {
            }
            return numberField(latLng, "a", 0);
        }

        double routeLng(Object latLng) {
            try {
                ensureRouteLatLngHandles(latLng);
                if (routeGetLongitude != null) {
                    Object value = routeGetLongitude.invoke(latLng);
                    if (value instanceof Number) return ((Number) value).doubleValue();
                }
                if (routeLongitudeField != null) {
                    Object value = routeLongitudeField.get(latLng);
                    if (value instanceof Number) return ((Number) value).doubleValue();
                }
            } catch (Throwable ignored) {
            }
            return numberField(latLng, "b", 1);
        }

        /**
         * Moves Runna's GoogleMap wrapper to the user's fix using the same public
         * setCamera path runna's JS uses (c0.t0(CameraPosition)), so the native camera
         * state stays in sync with the OSM overlay and region events keep working.
         */
        void setHostCamera(Location location, float zoom) throws Exception {
            Class<?> latLngClass = Class.forName("com.google.android.gms.maps.model.LatLng");
            Class<?> cameraClass = Class.forName(
                    "com.google.android.gms.maps.model.CameraPosition");
            Object latLng = latLngClass
                    .getConstructor(double.class, double.class)
                    .newInstance(location.getLatitude(), location.getLongitude());
            Object camera = cameraClass
                    .getConstructor(latLngClass, float.class, float.class, float.class)
                    .newInstance(latLng, zoom, 0f, 0f);
            Method setter = hostView.getClass().getMethod("t0", cameraClass);
            setter.invoke(hostView, camera);
        }

        void pushDirectCamera(Location location) {
            if (!pageLoaded || webView == null || location == null) return;
            double lat = location.getLatitude();
            double lng = location.getLongitude();
            if (Math.abs(lat - lastSentLat) < 1e-7 && Math.abs(lng - lastSentLng) < 1e-7) {
                return;
            }
            lastSentLat = lat;
            lastSentLng = lng;
            lastSentZoom = 15.5;
            lastSentBearing = 0.0;
            lastSentTilt = 0.0;
            String js = "window.osmSetCamera&&window.osmSetCamera("
                    + lat + "," + lng + ",15.5,0,0)";
            webView.evaluateJavascript(js, null);
        }

        void pushDirectCameraAndLocation(Location location) {
            if (!pageLoaded || webView == null || location == null) return;
            try {
                double lat = location.getLatitude();
                double lng = location.getLongitude();
                double accuracy = location.getAccuracy();
                double heading = isFinite(lastHeading) ? lastHeading : 0.0;
                if (Math.abs(lat - lastSentLat) < 1e-7
                        && Math.abs(lng - lastSentLng) < 1e-7
                        && Math.abs(accuracy - lastSentAccuracy) < 1e-2
                        && Math.abs(heading - lastSentHeading) < 1e-2) {
                    return;
                }
                lastSentLat = lat;
                lastSentLng = lng;
                lastSentZoom = 15.5;
                lastSentBearing = 0.0;
                lastSentTilt = 0.0;
                lastSentAccuracy = accuracy;
                lastSentHeading = heading;
                String js = "window.osmSetCameraAndLocation&&window.osmSetCameraAndLocation("
                        + lat + "," + lng + ",15.5," + accuracy + "," + heading + ")";
                webView.evaluateJavascript(js, null);
            } catch (Throwable ignored) {
            }
        }

        void pushLocationDot(Location location) {
            if (!pageLoaded || webView == null || location == null) return;
            try {
                double heading = isFinite(lastHeading) ? lastHeading : 0.0;
                String js = "window.osmSetLocation&&window.osmSetLocation("
                        + location.getLatitude() + "," + location.getLongitude() + ","
                        + location.getAccuracy() + "," + heading + ")";
                webView.evaluateJavascript(js, null);
            } catch (Throwable ignored) {
            }
        }

        void maybeFollowUser(Location location) {
            if (!followUser || location == null || googleMap == null) return;
            if (directCamera) {
                pushDirectCameraAndLocation(location);
                return;
            }
            if (!hostCameraControlFailed && hostView.isAttachedToWindow()) {
                try {
                    setHostCamera(location, 15.5f);
                    hostCameraCalls++;
                    return;
                } catch (Throwable t) {
                    hostCameraControlFailed = true;
                    directCamera = true;
                    Log.w(TAG, "host camera control failed (using direct OSM camera): cause="
                            + t.getCause());
                }
            }
        }

        void pushLocation(Location location) {
            if (location == null) return;
            lastLocation = location;
            forwardLocationToHost(location);
            if (directCamera) {
                if (followUser) {
                    pushDirectCameraAndLocation(location);
                } else {
                    pushLocationDot(location);
                }
            } else {
                maybeFollowUser(location);
                pushLocationDot(location);
            }
        }

        void cleanup() {
            attached = false;
            handler.removeCallbacks(routePoll);
            if (locationManager != null && locationListener != null) {
                try {
                    locationManager.removeUpdates(locationListener);
                } catch (Throwable ignored) {
                }
            }
            locationManager = null;
            locationListener = null;
            locationStarted = false;
        }

        @Override
        protected void onDetachedFromWindow() {
            if (hostView.isAttachedToWindow()) {
                // React Native (or Fabric mounting) dropped our child while the map host
                // is still live: re-add it shortly on the UI thread.
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        ensureAttached();
                    }
                }, 50);
            } else {
                cleanup();
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ensureAttached();
            if (googleMap != null) {
                handler.removeCallbacks(routePoll);
                handler.postDelayed(routePoll, ROUTE_POLL_MS);
            }
        }

        /**
         * Never consume touches: the parent ViewGroup continues dispatching to the Google
         * MapView sibling underneath, which owns all gestures and RN callbacks.
         */
        void evalJs(String js) {
            if (webView == null || !pageLoaded) return;
            try {
                webView.evaluateJavascript(js, null);
            } catch (Throwable t) {
                Log.w(TAG, "evalJs failed: " + t);
            }
        }

        float pointerDist(MotionEvent ev) {
            float dx = ev.getX(0) - ev.getX(1);
            float dy = ev.getY(0) - ev.getY(1);
            return (float) Math.hypot(dx, dy);
        }

        /**
         * Handles map pan/pinch/double-tap here and forwards the resulting deltas to the
         * OSM WebView. The unauthorized Google map does not process camera gestures on a
         * re-signed build, so the overlay owns map interaction directly.
         */
        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (ev == null) return false;
            int action = ev.getActionMasked();
            if (controlsTouch) {
                boolean handled = super.dispatchTouchEvent(ev);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    controlsTouch = false;
                }
                return handled || true;
            }
            if (action == MotionEvent.ACTION_DOWN
                    && (isPointInView(styleButton, ev.getX(), ev.getY())
                    || isPointInView(recenterButton, ev.getX(), ev.getY()))) {
                controlsTouch = true;
                super.dispatchTouchEvent(ev);
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN) {
                downX = ev.getX();
                downY = ev.getY();
                lastX = downX;
                lastY = downY;
                downTime = System.currentTimeMillis();
                gestureMoved = false;
                return true;
            }
            if (action == MotionEvent.ACTION_POINTER_DOWN) {
                if (ev.getPointerCount() >= 2) {
                    lastDist = pointerDist(ev);
                    lastMidX = (ev.getX(0) + ev.getX(1)) / 2f;
                    lastMidY = (ev.getY(0) + ev.getY(1)) / 2f;
                }
                return true;
            }
            if (action == MotionEvent.ACTION_POINTER_UP) {
                int keep = ev.getActionIndex() == 0 ? 1 : 0;
                if (ev.getPointerCount() > keep) {
                    lastX = ev.getX(keep);
                    lastY = ev.getY(keep);
                }
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (ev.getPointerCount() >= 2) {
                    float dist = pointerDist(ev);
                    float midX = (ev.getX(0) + ev.getX(1)) / 2f;
                    float midY = (ev.getY(0) + ev.getY(1)) / 2f;
                    if (lastDist > 0f && dist > 0f) {
                        double dz = Math.log(dist / lastDist) / Math.log(2);
                        if (Math.abs(dz) > 0.01) {
                            evalJs("window.osmZoomBy&&window.osmZoomBy(" + dz + ")");
                        }
                    }
                    float dx = midX - lastMidX;
                    float dy = midY - lastMidY;
                    if (dx != 0f || dy != 0f) {
                        evalJs("window.osmPanByPixels&&window.osmPanByPixels(" + dx + "," + dy + ")");
                    }
                    lastDist = dist;
                    lastMidX = midX;
                    lastMidY = midY;
                    if (!gestureMoved) {
                        gestureMoved = true;
                        followUser = false;
                        userInteracted = true;
                    }
                } else {
                    float x = ev.getX();
                    float y = ev.getY();
                    float totalDx = x - downX;
                    float totalDy = y - downY;
                    if (!gestureMoved) {
                        if (totalDx * totalDx + totalDy * totalDy > 16f * 16f) {
                            gestureMoved = true;
                            followUser = false;
                            userInteracted = true;
                                evalJs("window.osmPanByPixels&&window.osmPanByPixels("
                                    + totalDx + "," + totalDy + ")");
                        }
                    } else {
                        float dx = x - lastX;
                        float dy = y - lastY;
                        if (dx != 0f || dy != 0f) {
                            evalJs("window.osmPanByPixels&&window.osmPanByPixels(" + dx + "," + dy + ")");
                        }
                    }
                    lastX = x;
                    lastY = y;
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP) {
                if (!gestureMoved && System.currentTimeMillis() - downTime < 300L) {
                    long now = System.currentTimeMillis();
                    if (now - lastTapTime < 320L) {
                        evalJs("window.osmZoomIn&&window.osmZoomIn()");
                        lastTapTime = 0L;
                    } else {
                        lastTapTime = now;
                    }
                }
                gestureMoved = false;
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                gestureMoved = false;
                return true;
            }
            return true;
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            return false;
        }
    }

    private static final class CameraSnapshot {
        final double lat;
        final double lng;
        final double zoom;
        final double bearing;
        final double tilt;

        CameraSnapshot(double lat, double lng, double zoom, double bearing, double tilt) {
            this.lat = lat;
            this.lng = lng;
            this.zoom = zoom;
            this.bearing = bearing;
            this.tilt = tilt;
        }
    }

    /**
     * Reads the obfuscated CameraPosition returned by rd.c.i() without linking against
     * Play Services Maps classes (the extension has no maps dependency). Falls back to
     * type-based field discovery if a future R8 mapping renames fields.
     */
    static CameraSnapshot readCamera(Object googleMap) {
        try {
            Object camera = invokeNoArg(googleMap, "i");
            if (camera == null) return null;
            Object latLng = fieldByName(camera, "a");
            if (latLng == null || !latLng.getClass().getSimpleName().equals("LatLng")) {
                latLng = findFieldByTypeName(camera, "LatLng");
            }
            if (latLng == null) return null;
            double lat = numberField(latLng, "a", 0);
            double lng = numberField(latLng, "b", 1);
            double zoom = numberField(camera, "b", 0);
            double tilt = numberField(camera, "c", 1);
            double bearing = numberField(camera, "d", 2);
            if (!isFinite(lat) || !isFinite(lng) || !isFinite(zoom)
                    || !isFinite(bearing) || !isFinite(tilt)) return null;
            return new CameraSnapshot(lat, lng, zoom, bearing, tilt);
        } catch (Throwable t) {
            if (!failureLogged) {
                failureLogged = true;
                try {
                    Log.w(TAG, "readCamera failed: " + t, t);
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static Object invokeNoArg(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static Object fieldByName(Object target, String name) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findFieldByTypeName(Object target, String suffix) {
        try {
            for (Field field : target.getClass().getDeclaredFields()) {
                if (field.getType().getName().endsWith(suffix)) {
                    field.setAccessible(true);
                    return field.get(target);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static double numberField(Object target, String name, int fallbackDoubleIndex) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(target);
            if (value instanceof Number) return ((Number) value).doubleValue();
        } catch (Throwable ignored) {
        }
        try {
            int index = 0;
            for (Field field : target.getClass().getDeclaredFields()) {
                if (field.getType() == double.class || field.getType() == float.class) {
                    if (index == fallbackDoubleIndex) {
                        field.setAccessible(true);
                        Object value = field.get(target);
                        if (value instanceof Number) return ((Number) value).doubleValue();
                    }
                    index++;
                }
            }
        } catch (Throwable ignored) {
        }
        return Double.NaN;
    }

    private static final String OSM_HTML = String.join("\n",
            "<!doctype html><html><head><meta charset=\"utf-8\">",
            "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no\">",
            "<style>html,body{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:#e8e6e1;touch-action:none}",
            "#map{display:block;width:100%;height:100%;background:#e8e6e1;touch-action:none}",
            "#attrib{position:absolute;right:2px;bottom:2px;font:10px sans-serif;color:#222;background:rgba(255,255,255,.8);padding:1px 4px;border-radius:3px;pointer-events:none}</style></head>",
            "<body><canvas id=\"map\"></canvas><div id=\"attrib\">&copy; OpenStreetMap contributors</div>",
            "<script>",
            "var canvas=document.getElementById('map'),ctx=canvas.getContext('2d'),attrib=document.getElementById('attrib');",
            "var dpr=window.devicePixelRatio||1;",
            "var STYLES={",
            "roads:{url:'https://tile.openstreetmap.org/{z}/{x}/{y}.png',attribution:'&copy; OpenStreetMap contributors',maxZoom:19,bg:'#e8e6e1',placeholder:'#dcd8d1'},",
            "satellite:{url:'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}',attribution:'Imagery &copy; Esri, Maxar, Earthstar Geographics',maxZoom:19,bg:'#1b1b1b',placeholder:'#2a2a2a'},",
            "terrain:{url:'https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/{z}/{y}/{x}',attribution:'Tiles &copy; Esri - DeLorme, NAVTEQ, USGS, NPS, OpenStreetMap contributors',maxZoom:19,bg:'#e8e6e1',placeholder:'#dcd8d1'},",
            "dark:{url:'https://tile.openstreetmap.org/{z}/{x}/{y}.png',attribution:'&copy; OpenStreetMap contributors (dark style)',maxZoom:19,bg:'#121212',placeholder:'#1e1e1e',filter:'grayscale(1) invert(0.92) contrast(1.08) brightness(0.88)'}",
            "};",
            "var mapStyle='roads';",
            "var view={lat:0,lng:0,zoom:2,bearing:0,tilt:0};",
            "var tiles={}; var tileKeys=[]; var TILE_LIMIT=192; var scheduled=false; var routes=[]; var markers=[]; var userLoc=null;",
            "function clampZoom(z){var m=STYLES[mapStyle]&&STYLES[mapStyle].maxZoom?STYLES[mapStyle].maxZoom:19; return Math.max(1,Math.min(m,z));}",
            "function resize(){var w=window.innerWidth||document.documentElement.clientWidth||1;",
            "var h=window.innerHeight||document.documentElement.clientHeight||1;",
            "canvas.width=Math.max(1,Math.round(w*dpr)); canvas.height=Math.max(1,Math.round(h*dpr));",
            "canvas.style.width=w+'px'; canvas.style.height=h+'px'; scheduleDraw();}",
            "function scheduleDraw(){if(scheduled)return; scheduled=true;",
            "requestAnimationFrame(function(){scheduled=false; draw();});}",
            "function tilePos(lat,lng,z){var n=Math.pow(2,z); var x=(lng+180)/360*n;",
            "var rad=lat*Math.PI/180; var y=(1-Math.log(Math.tan(rad)+1/Math.cos(rad))/Math.PI)/2*n;",
            "return {x:x,y:y};}",
            "function lonFromTileX(x,z){return x/Math.pow(2,z)*360-180;}",
            "function latFromTileY(y,z){var n=Math.PI-2*Math.PI*y/Math.pow(2,z);",
            "return 180/Math.PI*Math.atan(0.5*(Math.exp(n)-Math.exp(-n)));}",
            "function tileUrl(z,x,y){return STYLES[mapStyle].url.replace('{z}',z).replace('{x}',x).replace('{y}',y);}",
            "function getTile(z,x,y){var key=mapStyle+'/'+z+'/'+x+'/'+y; var rec=tiles[key];",
            "if(rec)return rec; if(tileKeys.length>=TILE_LIMIT){var old=tileKeys.shift(); delete tiles[old];}",
            "rec={img:new Image(),ok:false}; tiles[key]=rec; tileKeys.push(key);",
            "rec.img.onload=function(){rec.ok=true;scheduleDraw();};",
            "rec.img.onerror=function(){rec.ok=false;};",
            "rec.img.src=tileUrl(z,x,y); return rec;}",
            "function unprojectXY(lat,lng,z,centerX,centerY){var n=Math.pow(2,z);",
            "var p=tilePos(lat,lng,z); var dx=p.x-centerX; dx-=Math.round(dx/n)*n;",
            "return {x:centerX+dx,y:p.y};}",
            "function draw(){",
            "var w=canvas.width/dpr,h=canvas.height/dpr;",
            "var s=STYLES[mapStyle]||STYLES.roads;",
            "ctx.setTransform(dpr,0,0,dpr,0,0); ctx.clearRect(0,0,w,h);",
            "ctx.fillStyle=s.bg; ctx.fillRect(0,0,w,h);",
            "var z=clampZoom(view.zoom); var zi=Math.floor(z); var scale=Math.pow(2,z-zi);",
            "var c=tilePos(view.lat,view.lng,zi); var n=Math.pow(2,zi);",
            "ctx.save(); ctx.translate(w/2,h/2); ctx.rotate(-view.bearing*Math.PI/180);",
            "ctx.scale(scale,scale); ctx.translate(-c.x*256,-c.y*256);",
            "var radius=Math.ceil(Math.hypot(w,h)/(2*256*scale))+1;",
            "var minX=Math.floor(c.x)-radius,maxX=Math.floor(c.x)+radius;",
            "var minY=Math.floor(c.y)-radius,maxY=Math.floor(c.y)+radius;",
            "if(s.filter)ctx.filter=s.filter;",
            "for(var tx=minX;tx<=maxX;tx++){var wx=((tx%n)+n)%n;",
            "for(var ty=minY;ty<=maxY;ty++){if(ty<0||ty>=n)continue;",
            "var rec=getTile(zi,wx,ty);",
            "if(rec.ok){ctx.drawImage(rec.img,tx*256,ty*256,256,256);}",
            "else{ctx.fillStyle=s.placeholder;ctx.fillRect(tx*256,ty*256,256,256);}}}",
            "ctx.filter='none';",
            "if(routes&&routes.length){for(var r=0;r<routes.length;r++){var line=routes[r];",
            "if(!line||line.length<2)continue; ctx.beginPath();",
            "for(var i=0;i<line.length;i+=2){var p=unprojectXY(line[i],line[i+1],zi,c.x,c.y);",
            "if(i===0)ctx.moveTo(p.x*256,p.y*256); else ctx.lineTo(p.x*256,p.y*256);}",
            "ctx.strokeStyle='#ff5a1f'; ctx.lineWidth=5/scale; ctx.lineJoin='round'; ctx.lineCap='round'; ctx.stroke();}}",
            "if(markers){for(var m=0;m<markers.length;m++){var mp=unprojectXY(markers[m].lat,markers[m].lng,zi,c.x,c.y);",
            "ctx.beginPath(); ctx.arc(mp.x*256,mp.y*256,7/scale,0,Math.PI*2);",
            "ctx.fillStyle='#ffffff'; ctx.fill(); ctx.lineWidth=2/scale; ctx.strokeStyle='#222'; ctx.stroke();}}",
            "if(userLoc){var up=unprojectXY(userLoc.lat,userLoc.lng,zi,c.x,c.y);",
            "var mpp=156543.03392*Math.max(0.2,Math.cos(userLoc.lat*Math.PI/180))/Math.pow(2,z);",
            "var accPx=Math.max(10,Math.min(140,(userLoc.accuracy||0)/mpp));",
            "ctx.save(); ctx.translate(up.x*256,up.y*256); ctx.scale(1/scale,1/scale);",
            "ctx.beginPath(); ctx.arc(0,0,accPx,0,Math.PI*2);",
            "ctx.fillStyle='rgba(66,133,244,0.16)'; ctx.fill(); ctx.lineWidth=1; ctx.strokeStyle='rgba(66,133,244,0.28)'; ctx.stroke();",
            "ctx.save(); ctx.rotate((userLoc.heading||0)*Math.PI/180);",
            "ctx.beginPath(); ctx.moveTo(0,-15); ctx.lineTo(10,11); ctx.lineTo(0,6); ctx.lineTo(-10,11); ctx.closePath();",
            "ctx.fillStyle='#4285f4'; ctx.fill(); ctx.lineWidth=3; ctx.lineJoin='round'; ctx.strokeStyle='#ffffff'; ctx.stroke();",
            "ctx.restore(); ctx.restore();}",
            "ctx.restore();}",
            "window.osmSetStyle=function(name){if(!STYLES[name])return; mapStyle=name; var s=STYLES[name];",
            "document.body.style.background=s.bg; canvas.style.background=s.bg; attrib.innerHTML=s.attribution;",
            "view.zoom=clampZoom(view.zoom); scheduleDraw();};",
            "window.osmSetCamera=function(lat,lng,zoom,bearing,tilt){",
            "if(!isFinite(lat)||!isFinite(lng)||!isFinite(zoom))return;",
            "view.lat=lat; view.lng=lng; view.zoom=clampZoom(zoom); view.bearing=bearing||0; view.tilt=tilt||0;",
            "scheduleDraw();};",
            "window.osmSetRoute=function(points){routes=points?[points]:[]; scheduleDraw();};",
            "window.osmSetRoutes=function(lines){routes=lines||[]; scheduleDraw();};",
            "window.osmAppendRoutes=function(updates){if(!updates)return; for(var u=0;u<updates.length;u++){var item=updates[u]; if(!item||!item.points)continue; var idx=item.index||0; if(!routes[idx])routes[idx]=[]; for(var j=0;j<item.points.length;j++){routes[idx].push(item.points[j]);}} scheduleDraw();};",
            "window.osmSetMarkers=function(items){markers=items||[]; scheduleDraw();};",
            "window.osmSetLocation=function(lat,lng,accuracy,heading){userLoc={lat:lat,lng:lng,accuracy:accuracy||0,heading:heading||0}; scheduleDraw();};",
            "window.osmSetCameraAndLocation=function(lat,lng,zoom,accuracy,heading){if(!isFinite(lat)||!isFinite(lng)||!isFinite(zoom))return; view.lat=lat; view.lng=lng; view.zoom=clampZoom(zoom); view.bearing=0; view.tilt=0; userLoc={lat:lat,lng:lng,accuracy:accuracy||0,heading:heading||0}; scheduleDraw();};",
            "window.osmPanByPixels=function(dx,dy){panByPixels(dx,dy);};",
            "window.osmZoomBy=function(dz){view.zoom=clampZoom(view.zoom+dz);scheduleDraw();};",
            "window.osmZoomIn=function(){view.zoom=clampZoom(view.zoom+1);scheduleDraw();};",
            "function panByPixels(dx,dy){var z=clampZoom(view.zoom);",
            "var c=tilePos(view.lat,view.lng,z);",
            "var nx=c.x-dx/256.0; var ny=c.y-dy/256.0;",
            "var n=Math.pow(2,z); nx=((nx%n)+n)%n; ny=Math.max(0.0001,Math.min(n-0.0001,ny));",
            "view.lng=lonFromTileX(nx,z); view.lat=latFromTileY(ny,z);",
            "scheduleDraw();}",
            "window.addEventListener('resize',resize); resize();",
            "</script></body></html>");
}
