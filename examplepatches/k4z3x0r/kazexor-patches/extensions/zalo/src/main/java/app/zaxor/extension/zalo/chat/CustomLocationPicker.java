/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraI18n;
import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Independent KazeXor Custom Location Picker for Zalo chats.
 *
 * <p>Adds a "Send custom location" row at the top of Zalo's {@code LocationPickerView}
 * and opens an Aurora-styled interactive map &amp; coordinate picker supporting:
 * <ul>
 *   <li>Interactive {@code ZaloMapView} (with MicroG/MapLibre) + center pin</li>
 *   <li>Smart coordinate &amp; Google Maps URL parser ({@code lat, lng}, {@code @lat,lng}, {@code q=lat,lng}, {@code geo:})</li>
 *   <li>Dual address search &amp; reverse geocoding (Android {@link Geocoder} + OSM Nominatim fallback)</li>
 *   <li>Recent pinned locations history</li>
 * </ul>
 */
public final class CustomLocationPicker {
    private static final String TAG = "CustomLocationPicker";
    private static final String ROW_TAG = "zaxor_custom_location_row";
    private static final String PREF_RECENT_PINS = "custom_location_recent_pins";
    private static final int MAX_RECENT_PINS = 5;

    // Default fallback: Ho Chi Minh City center if device has no last-known GPS fix.
    private static final double DEFAULT_LAT = 10.776889;
    private static final double DEFAULT_LNG = 106.700806;

    private static final Pattern COORD_QUERY_PATTERN = Pattern.compile(
        "(?:@|q=|ll=|center=|geo:|^|\\s)(-?\\d{1,2}(?:\\.\\d+)?)\\s*[,;\\s]\\s*(-?\\d{1,3}(?:\\.\\d+)?)"
    );

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "kzx-loc-geo");
        t.setDaemon(true);
        return t;
    });

    private CustomLocationPicker() {}

    /** Immutable search / reverse-geocode place result. */
    public static final class PlaceResult {
        public final double lat;
        public final double lng;
        public final String title;
        public final String address;

        public PlaceResult(double lat, double lng, String title, String address) {
            this.lat = lat;
            this.lng = lng;
            this.title = title == null ? "" : title.trim();
            this.address = address == null ? "" : address.trim();
        }
    }

    /**
     * Hook called from {@code LocationPickerView} right after {@code ListView.setAdapter(...)}.
     * Safe to invoke multiple times; attaches at most one header row.
     */
    public static void attachToPicker(Object picker, ListView listView) {
        if (picker == null || listView == null) return;
        try {
            Context ctx = listView.getContext();
            if (ctx == null || !ZaxorPrefs.bool(ctx, ZaxorPrefs.CUSTOM_LOCATION_PICKER, true)) {
                return;
            }
            if (listView.findViewWithTag(ROW_TAG) != null) {
                return;
            }
            Hits.customLocationPicker();

            boolean dark = isDarkMode(ctx);
            View row = buildEntryRow(ctx, dark, () -> showPickerDialog(ctx, picker));
            row.setTag(ROW_TAG);
            listView.addHeaderView(row, null, true);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_LOCATION_PICKER, TAG, "attachToPicker failed", failure);
        }
    }

    private static View buildEntryRow(Context ctx, boolean dark, Runnable onClick) {
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = dp(ctx, 16);
        int vPad = dp(ctx, 12);
        container.setPadding(hPad, vPad, hPad, vPad);
        container.setClickable(true);
        container.setFocusable(true);

        TypedValue outValue = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)) {
            container.setBackgroundResource(outValue.resourceId);
        }

        // Circular accent badge with custom pin icon
        FrameLayout iconBadge = new FrameLayout(ctx);
        int badgeSize = dp(ctx, 40);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(badgeSize, badgeSize);
        badgeLp.setMarginEnd(dp(ctx, 14));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(dark ? 0xFF1D3557 : 0xFFE6F0FF);
        iconBadge.setBackground(badgeBg);

        PinVectorView pinIcon = new PinVectorView(ctx, dark ? 0xFF5DA9FF : 0xFF0068FF);
        int iconSize = dp(ctx, 22);
        FrameLayout.LayoutParams pinLp = new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER);
        iconBadge.addView(pinIcon, pinLp);
        container.addView(iconBadge, badgeLp);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(ctx);
        title.setText(AuroraI18n.localize("Send custom location", "Gửi vị trí tuỳ chọn"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(dark ? 0xFFF2F5FA : 0xFF14181F);
        textCol.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText(AuroraI18n.localize(
            "Pick any point on map or paste coordinates",
            "Chọn điểm bất kỳ trên bản đồ hoặc dán toạ độ"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTextColor(dark ? 0xFF9AA7B8 : 0xFF667085);
        textCol.addView(sub);

        container.addView(textCol, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        container.setOnClickListener(v -> onClick.run());
        return container;
    }

    /**
     * Parses latitude/longitude from raw coordinates or Google Maps / geo links.
     * Returns {@code double[]{lat, lng}} or {@code null} when invalid.
     */
    public static double[] parseCoordinates(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        Matcher m = COORD_QUERY_PATTERN.matcher(trimmed);
        while (m.find()) {
            try {
                double lat = Double.parseDouble(m.group(1));
                double lng = Double.parseDouble(m.group(2));
                if (isValidLatLng(lat, lng)) {
                    return new double[] { lat, lng };
                }
            } catch (NumberFormatException ignored) {
                // Keep scanning remaining candidates.
            }
        }
        return null;
    }

    public static boolean isValidLatLng(double lat, double lng) {
        return !Double.isNaN(lat) && !Double.isInfinite(lat)
            && !Double.isNaN(lng) && !Double.isInfinite(lng)
            && lat >= -90.0 && lat <= 90.0
            && lng >= -180.0 && lng <= 180.0
            && !(Math.abs(lat) < 1e-6 && Math.abs(lng) < 1e-6);
    }

    public static String formatCoordinates(double lat, double lng) {
        return String.format(Locale.US, "%.6f, %.6f", lat, lng);
    }

    private static double[] resolveInitialCoordinates(Context ctx, Object picker) {
        double[] out = new double[2];
        if (CustomLocationBridge.readInitialCoordinates(picker, out) && isValidLatLng(out[0], out[1])) {
            return out;
        }
        try {
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            if (lm != null) {
                for (String provider : new String[] {
                    LocationManager.GPS_PROVIDER,
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
                }) {
                    try {
                        Location loc = lm.getLastKnownLocation(provider);
                        if (loc != null && isValidLatLng(loc.getLatitude(), loc.getLongitude())) {
                            return new double[] { loc.getLatitude(), loc.getLongitude() };
                        }
                    } catch (SecurityException ignored) {
                        // Missing permission; fall through.
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall through to default coordinates.
        }
        return new double[] { DEFAULT_LAT, DEFAULT_LNG };
    }

    private static void showPickerDialog(Context ctx, Object picker) {
        boolean dark = isDarkMode(ctx);
        double[] initial = resolveInitialCoordinates(ctx, picker);
        final double[] selected = new double[] { initial[0], initial[1] };
        final String[] selectedTitle = new String[] { "" };
        final String[] selectedAddress = new String[] { "" };

        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        int bgCard = dark ? 0xF5131B26 : 0xFAFFFFFF;
        int bgSubtle = dark ? 0xFF1D2838 : 0xFFF2F4F8;
        int borderCol = dark ? 0x33FFFFFF : 0x1A000000;
        int textPrimary = dark ? 0xFFF3F6FB : 0xFF111827;
        int textSecondary = dark ? 0xFF98A6B8 : 0xFF667085;
        int accent = 0xFF0068FF;

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(ctx, 16);
        root.setPadding(pad, dp(ctx, 14), pad, pad);
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setCornerRadius(dp(ctx, 22));
        rootBg.setColor(bgCard);
        rootBg.setStroke(dp(ctx, 1), borderCol);
        root.setBackground(rootBg);

        // Header
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = new TextView(ctx);
        heading.setText(AuroraI18n.localize("Send custom location", "Gửi vị trí tuỳ chọn"));
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setTextColor(textPrimary);
        header.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(ctx);
        closeBtn.setText("✕");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        closeBtn.setTextColor(textSecondary);
        closeBtn.setPadding(dp(ctx, 8), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        // Search + Paste bar
        LinearLayout searchRow = new LinearLayout(ctx);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setCornerRadius(dp(ctx, 14));
        searchBg.setColor(bgSubtle);
        searchBg.setStroke(dp(ctx, 1), borderCol);
        searchRow.setBackground(searchBg);
        searchRow.setPadding(dp(ctx, 12), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = dp(ctx, 10);

        EditText searchInput = new EditText(ctx);
        searchInput.setBackground(null);
        searchInput.setSingleLine(true);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setHint(AuroraI18n.localize(
            "Search address or paste coordinates",
            "Tìm địa chỉ hoặc dán toạ độ"));
        searchInput.setHintTextColor(textSecondary);
        searchInput.setTextColor(textPrimary);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchRow.addView(searchInput, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView actionBtn = new TextView(ctx);
        actionBtn.setText(AuroraI18n.localize("Paste", "Dán"));
        actionBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        actionBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        actionBtn.setTextColor(accent);
        actionBtn.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));
        searchRow.addView(actionBtn);
        root.addView(searchRow, searchLp);

        // Search results container (collapsed unless searching)
        LinearLayout resultsBox = new LinearLayout(ctx);
        resultsBox.setOrientation(LinearLayout.VERTICAL);
        resultsBox.setVisibility(View.GONE);
        LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resLp.topMargin = dp(ctx, 6);
        root.addView(resultsBox, resLp);

        // Recent pins strip
        List<PlaceResult> recentPins = loadRecentPins(ctx);
        HorizontalScrollView recentStrip = new HorizontalScrollView(ctx);
        recentStrip.setHorizontalScrollBarEnabled(false);
        LinearLayout recentRow = new LinearLayout(ctx);
        recentRow.setOrientation(LinearLayout.HORIZONTAL);
        recentStrip.addView(recentRow);
        if (!recentPins.isEmpty()) {
            LinearLayout.LayoutParams stripLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            stripLp.topMargin = dp(ctx, 8);
            root.addView(recentStrip, stripLp);
        }

        // Address + Coordinates display
        TextView addressView = new TextView(ctx);
        addressView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        addressView.setTypeface(null, android.graphics.Typeface.BOLD);
        addressView.setTextColor(textPrimary);
        addressView.setMaxLines(2);
        addressView.setEllipsize(TextUtils.TruncateAt.END);

        TextView coordsView = new TextView(ctx);
        coordsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        coordsView.setTextColor(textSecondary);
        coordsView.setText(formatCoordinates(selected[0], selected[1]));

        // Map frame (intercept parent ScrollView drag + detect finger release reliably)
        final Runnable[] onMapTouchRelease = new Runnable[1];
        FrameLayout mapContainer = new FrameLayout(ctx) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent ev) {
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                int action = ev.getActionMasked();
                if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                        && onMapTouchRelease[0] != null) {
                    onMapTouchRelease[0].run();
                }
                return super.dispatchTouchEvent(ev);
            }
        };
        int mapHeight = dp(ctx, 250);
        LinearLayout.LayoutParams mapLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, mapHeight);
        mapLp.topMargin = dp(ctx, 10);
        GradientDrawable mapBg = new GradientDrawable();
        mapBg.setCornerRadius(dp(ctx, 16));
        mapBg.setColor(bgSubtle);
        mapContainer.setBackground(mapBg);
        mapContainer.setClipToOutline(true);

        final View nativeMap = CustomLocationBridge.createMapView(ctx, selected[0], selected[1]);
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        final AtomicInteger geoToken = new AtomicInteger(0);

        Runnable refreshAddress = () -> {
            coordsView.setText(formatCoordinates(selected[0], selected[1]));
            addressView.setText(AuroraI18n.localize("Resolving address...", "Đang lấy địa chỉ..."));
            int token = geoToken.incrementAndGet();
            double latSnap = selected[0];
            double lngSnap = selected[1];
            IO_EXECUTOR.execute(() -> {
                PlaceResult resolved = reverseGeocode(ctx, latSnap, lngSnap);
                mainHandler.post(() -> {
                    if (geoToken.get() != token || !dialog.isShowing()) return;
                    if (resolved != null && !resolved.address.isEmpty()) {
                        selectedTitle[0] = resolved.title;
                        selectedAddress[0] = resolved.address;
                        addressView.setText(resolved.address);
                    } else {
                        String fallback = formatCoordinates(latSnap, lngSnap);
                        selectedTitle[0] = fallback;
                        selectedAddress[0] = fallback;
                        addressView.setText(fallback);
                    }
                });
            });
        };

        if (nativeMap != null) {
            try {
                CustomLocationBridge.dispatchMapLifecycle(nativeMap, 0, null);
            } catch (Throwable ignored) {
                // Best-effort lifecycle init.
            }
            mapContainer.addView(nativeMap, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            try {
                CustomLocationBridge.dispatchMapLifecycle(nativeMap, 1, null);
                CustomLocationBridge.dispatchMapLifecycle(nativeMap, 2, null);
            } catch (Throwable ignored) {
                // Best-effort lifecycle start/resume.
            }

            // Center Pin Overlay
            PinVectorView centerPin = new PinVectorView(ctx, accent);
            int pinDp = dp(ctx, 36);
            FrameLayout.LayoutParams centerLp = new FrameLayout.LayoutParams(pinDp, pinDp, Gravity.CENTER);
            centerLp.bottomMargin = dp(ctx, 18);
            mapContainer.addView(centerPin, centerLp);

            // Recenter GPS button
            TextView gpsBtn = new TextView(ctx);
            gpsBtn.setText("◎");
            gpsBtn.setGravity(Gravity.CENTER);
            gpsBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            gpsBtn.setTextColor(dark ? 0xFFE6EDF7 : 0xFF1F2937);
            GradientDrawable gpsBg = new GradientDrawable();
            gpsBg.setShape(GradientDrawable.OVAL);
            gpsBg.setColor(dark ? 0xDD1A2433 : 0xEEFFFFFF);
            gpsBg.setStroke(dp(ctx, 1), borderCol);
            gpsBtn.setBackground(gpsBg);
            FrameLayout.LayoutParams gpsLp = new FrameLayout.LayoutParams(
                dp(ctx, 40), dp(ctx, 40), Gravity.BOTTOM | Gravity.END);
            gpsLp.setMargins(0, 0, dp(ctx, 12), dp(ctx, 12));
            gpsBtn.setOnClickListener(v -> {
                double[] gps = resolveInitialCoordinates(ctx, picker);
                selected[0] = gps[0];
                selected[1] = gps[1];
                CustomLocationBridge.moveMapCamera(nativeMap, gps[0], gps[1]);
                refreshAddress.run();
            });
            mapContainer.addView(gpsBtn, gpsLp);

            // Poll center coordinates smoothly after user finishes dragging the map.
            final Runnable readCenterTask = () -> {
                double[] center = new double[2];
                if (CustomLocationBridge.readMapCenter(nativeMap, center) && isValidLatLng(center[0], center[1])) {
                    if (Math.abs(center[0] - selected[0]) > 1e-6 || Math.abs(center[1] - selected[1]) > 1e-6) {
                        selected[0] = center[0];
                        selected[1] = center[1];
                        refreshAddress.run();
                    }
                }
            };
            onMapTouchRelease[0] = () -> {
                mainHandler.removeCallbacks(readCenterTask);
                mainHandler.postDelayed(readCenterTask, 320);
            };
        } else {
            // Fallback coordinate card when ZaloMapView / MicroG is unavailable
            TextView fallbackNote = new TextView(ctx);
            fallbackNote.setGravity(Gravity.CENTER);
            fallbackNote.setPadding(dp(ctx, 20), dp(ctx, 20), dp(ctx, 20), dp(ctx, 20));
            fallbackNote.setText(AuroraI18n.localize(
                "Map preview unavailable without Maps/MicroG.\nSearch an address or paste coordinates above.",
                "Chưa có dịch vụ bản đồ (Maps/MicroG).\nHãy tìm địa chỉ hoặc dán toạ độ vào ô bên trên."));
            fallbackNote.setTextColor(textSecondary);
            fallbackNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            mapContainer.addView(fallbackNote, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        root.addView(mapContainer, mapLp);

        LinearLayout infoBox = new LinearLayout(ctx);
        infoBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        infoLp.topMargin = dp(ctx, 10);
        infoBox.addView(addressView);
        coordsView.setPadding(0, dp(ctx, 2), 0, 0);
        infoBox.addView(coordsView);
        root.addView(infoBox, infoLp);

        // Populate recent pins chips
        for (PlaceResult pin : recentPins) {
            TextView chip = new TextView(ctx);
            String label = !pin.title.isEmpty() ? pin.title : formatCoordinates(pin.lat, pin.lng);
            if (label.length() > 24) label = label.substring(0, 22) + "…";
            chip.setText(label);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            chip.setTextColor(textPrimary);
            chip.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setCornerRadius(dp(ctx, 12));
            chipBg.setColor(bgSubtle);
            chipBg.setStroke(dp(ctx, 1), borderCol);
            chip.setBackground(chipBg);
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.setMarginEnd(dp(ctx, 6));
            chip.setOnClickListener(v -> {
                selected[0] = pin.lat;
                selected[1] = pin.lng;
                selectedTitle[0] = pin.title;
                selectedAddress[0] = pin.address;
                if (nativeMap != null) {
                    CustomLocationBridge.moveMapCamera(nativeMap, pin.lat, pin.lng);
                }
                coordsView.setText(formatCoordinates(pin.lat, pin.lng));
                addressView.setText(!pin.address.isEmpty() ? pin.address : pin.title);
            });
            recentRow.addView(chip, chipLp);
        }

        // Search & Paste wiring
        Runnable runSearch = () -> {
            String q = searchInput.getText().toString().trim();
            if (q.isEmpty()) return;
            double[] parsed = parseCoordinates(q);
            if (parsed != null) {
                resultsBox.setVisibility(View.GONE);
                selected[0] = parsed[0];
                selected[1] = parsed[1];
                if (nativeMap != null) {
                    CustomLocationBridge.moveMapCamera(nativeMap, parsed[0], parsed[1]);
                }
                refreshAddress.run();
                return;
            }
            resultsBox.removeAllViews();
            resultsBox.setVisibility(View.VISIBLE);
            TextView loading = new TextView(ctx);
            loading.setText(AuroraI18n.localize("Searching...", "Đang tìm địa chỉ..."));
            loading.setTextColor(textSecondary);
            loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            loading.setPadding(dp(ctx, 6), dp(ctx, 4), dp(ctx, 6), dp(ctx, 4));
            resultsBox.addView(loading);

            IO_EXECUTOR.execute(() -> {
                List<PlaceResult> hits = searchAddress(ctx, q);
                mainHandler.post(() -> {
                    if (!dialog.isShowing()) return;
                    resultsBox.removeAllViews();
                    if (hits.isEmpty()) {
                        TextView empty = new TextView(ctx);
                        empty.setText(AuroraI18n.localize("No matching places found.", "Không tìm thấy địa điểm phù hợp."));
                        empty.setTextColor(textSecondary);
                        empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                        empty.setPadding(dp(ctx, 6), dp(ctx, 4), dp(ctx, 6), dp(ctx, 4));
                        resultsBox.addView(empty);
                        return;
                    }
                    for (PlaceResult item : hits) {
                        TextView row = new TextView(ctx);
                        String text = item.title.isEmpty() ? item.address : (item.title + " — " + item.address);
                        row.setText(text);
                        row.setMaxLines(2);
                        row.setEllipsize(TextUtils.TruncateAt.END);
                        row.setTextColor(textPrimary);
                        row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                        row.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
                        GradientDrawable itemBg = new GradientDrawable();
                        itemBg.setCornerRadius(dp(ctx, 10));
                        itemBg.setColor(bgSubtle);
                        row.setBackground(itemBg);
                        LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        itemLp.bottomMargin = dp(ctx, 4);
                        row.setOnClickListener(v -> {
                            resultsBox.setVisibility(View.GONE);
                            selected[0] = item.lat;
                            selected[1] = item.lng;
                            selectedTitle[0] = item.title;
                            selectedAddress[0] = item.address;
                            if (nativeMap != null) {
                                CustomLocationBridge.moveMapCamera(nativeMap, item.lat, item.lng);
                            }
                            coordsView.setText(formatCoordinates(item.lat, item.lng));
                            addressView.setText(!item.address.isEmpty() ? item.address : item.title);
                        });
                        resultsBox.addView(row, itemLp);
                    }
                });
            });
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                boolean hasText = s != null && s.toString().trim().length() > 0;
                actionBtn.setText(hasText
                    ? AuroraI18n.localize("Find", "Tìm")
                    : AuroraI18n.localize("Paste", "Dán"));
            }
        });

        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                runSearch.run();
                return true;
            }
            return false;
        });

        actionBtn.setOnClickListener(v -> {
            String current = searchInput.getText().toString().trim();
            if (current.isEmpty()) {
                try {
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                        CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
                        if (clip != null) {
                            searchInput.setText(clip.toString());
                            searchInput.setSelection(searchInput.getText().length());
                            runSearch.run();
                        }
                    }
                } catch (Throwable ignored) {
                    // Clipboard restricted.
                }
            } else {
                runSearch.run();
            }
        });

        // Footer buttons: Cancel & Send this location
        LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = dp(ctx, 14);

        TextView cancelBtn = buildPillButton(ctx,
            AuroraI18n.localize("Cancel", "Huỷ"),
            bgSubtle, textPrimary, dp(ctx, 44));
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(ctx, 44), 1f);
        cancelLp.setMarginEnd(dp(ctx, 8));
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        footer.addView(cancelBtn, cancelLp);

        TextView sendBtn = buildPillButton(ctx,
            AuroraI18n.localize("Send this location", "Gửi vị trí này"),
            accent, Color.WHITE, dp(ctx, 44));
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(0, dp(ctx, 44), 1.3f);
        sendBtn.setOnClickListener(v -> {
            String titleOut = selectedTitle[0].isEmpty()
                ? formatCoordinates(selected[0], selected[1])
                : selectedTitle[0];
            String addrOut = selectedAddress[0].isEmpty()
                ? titleOut
                : selectedAddress[0];
            saveRecentPin(ctx, new PlaceResult(selected[0], selected[1], titleOut, addrOut));
            boolean dispatched = CustomLocationBridge.dispatchLocation(
                picker, selected[0], selected[1], titleOut, addrOut);
            if (!dispatched) {
                Toast.makeText(ctx,
                    AuroraI18n.localize("Location dispatch unavailable on this build.", "Không thể gửi vị trí trên bản dựng này."),
                    Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });
        footer.addView(sendBtn, sendLp);
        root.addView(footer, footerLp);

        dialog.setOnDismissListener(d -> {
            if (nativeMap != null) {
                try {
                    CustomLocationBridge.dispatchMapLifecycle(nativeMap, 3, null);
                    CustomLocationBridge.dispatchMapLifecycle(nativeMap, 4, null);
                    CustomLocationBridge.dispatchMapLifecycle(nativeMap, 5, null);
                } catch (Throwable ignored) {
                    // Best-effort lifecycle teardown.
                }
            }
        });

        ScrollView scrollWrapper = new ScrollView(ctx);
        scrollWrapper.addView(root);
        dialog.setContentView(scrollWrapper);
        if (dialog.getWindow() != null) {
            int maxW = (int) (ctx.getResources().getDisplayMetrics().widthPixels * 0.92f);
            dialog.getWindow().setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        refreshAddress.run();
    }

    private static TextView buildPillButton(Context ctx, String label, int bgColor, int fgColor, int heightPx) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setTextColor(fgColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(heightPx / 2f);
        bg.setColor(bgColor);
        btn.setBackground(bg);
        return btn;
    }

    public static List<PlaceResult> searchAddress(Context ctx, String query) {
        List<PlaceResult> out = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return out;
        try {
            if (Geocoder.isPresent()) {
                Geocoder geocoder = new Geocoder(ctx, Locale.getDefault());
                List<Address> list = geocoder.getFromLocationName(query, 5);
                if (list != null) {
                    for (Address a : list) {
                        if (isValidLatLng(a.getLatitude(), a.getLongitude())) {
                            String line = formatAddressLine(a);
                            String title = a.getFeatureName() != null ? a.getFeatureName() : line;
                            out.add(new PlaceResult(a.getLatitude(), a.getLongitude(), title, line));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall through to Nominatim.
        }
        if (!out.isEmpty()) return out;

        try {
            String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name());
            String urlStr = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=5&q=" + encoded;
            String body = httpGet(urlStr);
            if (body != null && body.startsWith("[")) {
                JSONArray arr = new JSONArray(body);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj == null) continue;
                    double lat = obj.optDouble("lat", Double.NaN);
                    double lng = obj.optDouble("lon", Double.NaN);
                    if (!isValidLatLng(lat, lng)) continue;
                    String display = obj.optString("display_name", "");
                    String name = obj.optString("name", "");
                    if (name.isEmpty() && !display.isEmpty()) {
                        int comma = display.indexOf(',');
                        name = comma > 0 ? display.substring(0, comma).trim() : display;
                    }
                    out.add(new PlaceResult(lat, lng, name, display));
                }
            }
        } catch (Throwable ignored) {
            // Network unavailable.
        }
        return out;
    }

    public static PlaceResult reverseGeocode(Context ctx, double lat, double lng) {
        try {
            if (Geocoder.isPresent()) {
                Geocoder geocoder = new Geocoder(ctx, Locale.getDefault());
                List<Address> list = geocoder.getFromLocation(lat, lng, 1);
                if (list != null && !list.isEmpty()) {
                    Address a = list.get(0);
                    String line = formatAddressLine(a);
                    if (!line.isEmpty()) {
                        String title = a.getFeatureName() != null ? a.getFeatureName() : line;
                        return new PlaceResult(lat, lng, title, line);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall through to Nominatim.
        }
        try {
            String urlStr = String.format(Locale.US,
                "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%.6f&lon=%.6f", lat, lng);
            String body = httpGet(urlStr);
            if (body != null && body.startsWith("{")) {
                JSONObject obj = new JSONObject(body);
                String display = obj.optString("display_name", "");
                String name = obj.optString("name", "");
                if (!display.isEmpty()) {
                    if (name.isEmpty()) {
                        int comma = display.indexOf(',');
                        name = comma > 0 ? display.substring(0, comma).trim() : display;
                    }
                    return new PlaceResult(lat, lng, name, display);
                }
            }
        } catch (Throwable ignored) {
            // Network unavailable.
        }
        return null;
    }

    private static String formatAddressLine(Address a) {
        if (a == null) return "";
        String line = a.getAddressLine(0);
        if (line != null && !line.trim().isEmpty()) return line.trim();
        StringBuilder sb = new StringBuilder();
        for (String part : new String[] { a.getFeatureName(), a.getSubLocality(), a.getLocality(), a.getAdminArea(), a.getCountryName() }) {
            if (part != null && !part.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(part.trim());
            }
        }
        return sb.toString();
    }

    private static String httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(4500);
        conn.setReadTimeout(4500);
        conn.setRequestProperty("User-Agent", "KazeXor-LocationPicker/1.0");
        conn.setRequestProperty("Accept", "application/json");
        try {
            if (conn.getResponseCode() != 200) return null;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            }
        } finally {
            conn.disconnect();
        }
    }

    static List<PlaceResult> loadRecentPins(Context ctx) {
        List<PlaceResult> list = new ArrayList<>();
        if (ctx == null) return list;
        try {
            String raw = ZaxorPrefs.string(ctx, PREF_RECENT_PINS, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                double lat = obj.optDouble("lat", Double.NaN);
                double lng = obj.optDouble("lng", Double.NaN);
                if (!isValidLatLng(lat, lng)) continue;
                list.add(new PlaceResult(lat, lng, obj.optString("title", ""), obj.optString("address", "")));
            }
        } catch (Throwable ignored) {
            // Corrupted pref; return empty.
        }
        return list;
    }

    static void saveRecentPin(Context ctx, PlaceResult pin) {
        if (ctx == null || pin == null || !isValidLatLng(pin.lat, pin.lng)) return;
        try {
            List<PlaceResult> current = loadRecentPins(ctx);
            List<PlaceResult> updated = new ArrayList<>();
            updated.add(pin);
            for (PlaceResult existing : current) {
                if (Math.abs(existing.lat - pin.lat) < 1e-4 && Math.abs(existing.lng - pin.lng) < 1e-4) {
                    continue;
                }
                updated.add(existing);
                if (updated.size() >= MAX_RECENT_PINS) break;
            }
            JSONArray arr = new JSONArray();
            for (PlaceResult p : updated) {
                JSONObject obj = new JSONObject();
                obj.put("lat", p.lat);
                obj.put("lng", p.lng);
                obj.put("title", p.title);
                obj.put("address", p.address);
                arr.put(obj);
            }
            ZaxorPrefs.of(ctx).edit().putString(PREF_RECENT_PINS, arr.toString()).apply();
        } catch (Throwable ignored) {
            // Best-effort history cache.
        }
    }

    private static boolean isDarkMode(Context ctx) {
        if (ctx == null) return false;
        int night = ctx.getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    /** Crisp vector map-pin drawn directly via Canvas (zero external drawable dependency). */
    private static final class PinVectorView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        PinVectorView(Context context, int color) {
            super(context);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(color);
            holePaint.setStyle(Paint.Style.FILL);
            holePaint.setColor(Color.WHITE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float r = Math.min(w, h) * 0.34f;
            float cy = r + h * 0.08f;

            path.reset();
            path.addCircle(cx, cy, r, Path.Direction.CW);
            path.moveTo(cx - r * 0.85f, cy + r * 0.45f);
            path.lineTo(cx, h * 0.94f);
            path.lineTo(cx + r * 0.85f, cy + r * 0.45f);
            path.close();
            canvas.drawPath(path, fillPaint);
            canvas.drawCircle(cx, cy, r * 0.38f, holePaint);
        }
    }
}
