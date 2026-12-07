package org.ungoogled.wyn;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Base64;
import android.util.LruCache;

import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Reads WYN's existing Flutter messages for its floating window and Android Auto display. */
public final class WynShareAlerts {
    private static final int MAX_ALERTS = 6;
    private static final int MAX_ICON_BYTES = 12_288;
    private static final int SIGN_ICON_SIZE = 96;
    private static final String SIGN_ICON_DIRECTORY = "flutter_assets/assets/images/components/";
    private static final long OVERLAY_FRESH_MS = 2_000;
    private static final int SPEED_CAMERA = 2;
    private static final int ENFORCEMENT_CAMERA = 40;
    // Waze's types 20 and 21 are rest stops. WYN sends its own types and icons for parking restrictions.
    private static final int NO_STOPPING_AND_PARKING = 1001;
    private static final int NO_PARKING = 1002;
    private static final Sign[] SIGNS = {
            new Sign("speedCamera", "speedCameraDistance", SPEED_CAMERA, "settings/speed_camera.png"),
            new Sign("camera", "cameraDistance", ENFORCEMENT_CAMERA, "settings/camera_sign.png"),
            new Sign("P125", "noOvertakingStartDistance", 9),
            new Sign("DP133", "noOvertakingEndDistance", 10),
            new Sign("P130", "noStoppingAndParkingDistance", NO_STOPPING_AND_PARKING),
            new Sign("P131a", "noParkingDistance", NO_PARKING),
            new Sign("P131b", null, NO_PARKING),
            new Sign("P131c", null, NO_PARKING),
            new Sign(null, "endSpeedRestrictionDistance", 22, null),
            new Sign("R420", "residentStartDistance", 23),
            new Sign("R421", "residentEndDistance", 24),
            new Sign("P103a", "nomotorcarsDistance", 26),
            new Sign("P103b", "noCarRightTurnDistance", 73),
            new Sign("P103c", "noCarLeftTurnDistance", 72),
            new Sign("P123a", "noLeftTurnDistance", 28),
            new Sign("P123b", "noRightTurnDistance", 29),
            new Sign("P124a1", "noLeftUTurnOnlyDistance", 30),
            new Sign("P124a2", "noRightUTurnOnlyDistance", 30),
            new Sign("P124b1", "noCarUTurnCanLeftTurnDistance", 74),
            new Sign("P124b2", "noCarUTurnCanRightTurnDistance", 74),
            new Sign("P124c", "noCarLeftTurnAndUTurnDistance", 69),
            new Sign("P124d", "noCarRightTurnAndUTurnDistance", 70),
            new Sign("P124e", "noLeftTurnAndUTurnDistance", 66),
            new Sign("P124f", "noRightTurnAndUTurnDistance", 71),
            new Sign("P136", "noGoStraightDistance", 31),
            new Sign("P137", "noLeftOrRightTurnDistance", 68),
            new Sign("P138", "noGoStraightAndLeftTurnDistance", 67),
            new Sign("P139", "noGoStraightAndRightTurnDistance", 65),
            new Sign("distance", "distanceMeasurementDistance", 43, null),
            new Sign(null, "trafficLightDistance", 75, "horizontal-traffic-light.png"),
    };
    private static final Map<String, Sign> CAR_SIGNS = new HashMap<>();
    static {
        for (Sign sign : SIGNS) {
            if (sign.carCode != null) CAR_SIGNS.put(code(sign.carCode), sign);
        }
    }
    private static final LruCache<String, String> icons = new LruCache<>(48);
    private static volatile Context application;
    private static volatile long overlayUpdatedAt = -OVERLAY_FRESH_MS;

    private static final class Sign {
        final String carCode;
        final String phoneKey;
        final int type;
        final String asset;

        Sign(String carCode, String phoneKey, int type) {
            this(carCode, phoneKey, type, "road_sign_" + carCode + ".svg");
        }

        Sign(String carCode, String phoneKey, int type, String asset) {
            this.carCode = carCode;
            this.phoneKey = phoneKey;
            this.type = type;
            this.asset = asset;
        }
    }

    private WynShareAlerts() {}

    public static void init(Context context) {
        application = context.getApplicationContext();
    }

    public static void onOverlayUpdate(Context context, Object payload) {
        if (context == null || !(payload instanceof JSONObject) || WynShareAlertsActivity.grant(context) == null) return;
        JSONObject message = (JSONObject) payload;
        int speed = number(message.opt("curSpeed"), -1);
        int limit = number(message.opt("maxSpeed"), -1);
        if (speed < 0 || limit < 0) return;

        if (message.optBoolean("noShowData")) {
            if (SystemClock.elapsedRealtime() - overlayUpdatedAt < OVERLAY_FRESH_MS) {
                ShareAlertsService.updateDrivingSnapshot(-1, 0, false, java.util.Collections.emptyList());
                overlayUpdatedAt = -OVERLAY_FRESH_MS;
            }
            return;
        }
        overlayUpdatedAt = SystemClock.elapsedRealtime();
        ShareAlertsService.updateDrivingSnapshot(speed, limit, message.optBoolean("overSpeeding"),
                readPhoneSigns(context.getAssets(), message.optJSONObject("streetSignList")));
    }

    public static void onCarUpdate(String event, Object payload) {
        Context context = application;
        if (context == null || !(payload instanceof Map<?, ?>) || WynShareAlertsActivity.grant(context) == null) return;
        Map<?, ?> message = (Map<?, ?>) payload;
        if (!"signIcon".equals(event) && SystemClock.elapsedRealtime() - overlayUpdatedAt < OVERLAY_FRESH_MS) return;
        if ("state".equals(event)) {
            ShareAlertsService.updateDrivingState(number(message.get("speedKmh"), -1),
                    number(message.get("limitKmh"), 0), Boolean.TRUE.equals(message.get("overSpeeding")));
        } else if ("signs".equals(event)) {
            Object signs = message.get("signs");
            ShareAlertsService.updateUpcoming(signs instanceof List<?>
                    ? readSigns(context.getAssets(), (List<?>) signs)
                    : java.util.Collections.emptyList());
        } else if ("signIcon".equals(event)) {
            Object png = message.get("png");
            String code = code(message.get("code"));
            if (!code.isEmpty() && png instanceof byte[] && ((byte[]) png).length <= MAX_ICON_BYTES) {
                icons.put(code, Base64.encodeToString((byte[]) png, Base64.NO_WRAP));
            }
        }
    }

    private static List<Bundle> readPhoneSigns(AssetManager assets, JSONObject signs) {
        if (signs == null) return java.util.Collections.emptyList();
        List<Bundle> alerts = new ArrayList<>();
        for (Sign sign : SIGNS) {
            if (sign.phoneKey == null) continue;
            int distance = number(signs.opt(sign.phoneKey), -1);
            if (distance < 0) continue;
            Bundle alert = alert(sign.type, distance);
            String icon = signIcon(assets, sign);
            if (icon != null) alert.putString("icon_base64", icon);
            alerts.add(alert);
        }
        alerts.sort(Comparator.comparingInt(alert -> alert.getInt("distance_m")));
        if (alerts.size() > MAX_ALERTS) return new ArrayList<>(alerts.subList(0, MAX_ALERTS));
        return alerts;
    }

    private static List<Bundle> readSigns(AssetManager assets, List<?> signs) {
        List<Bundle> alerts = new ArrayList<>();
        for (Object value : signs) {
            if (!(value instanceof Map<?, ?>)) continue;
            Map<?, ?> sign = (Map<?, ?>) value;
            String code = code(sign.get("code"));
            Object distance = sign.get("distance");
            if (code.isEmpty() || !(distance instanceof Number)) continue;
            double metres = Math.abs(((Number) distance).doubleValue());
            if (!Double.isFinite(metres) || metres > Integer.MAX_VALUE) continue;
            Sign knownSign = CAR_SIGNS.get(code);
            Bundle alert = alert(knownSign != null ? knownSign.type : 4, (int) Math.round(metres));
            String icon = signIcon(assets, knownSign);
            if (icon == null) icon = icons.get(code);
            if (icon != null) alert.putString("icon_base64", icon);
            alerts.add(alert);
            if (alerts.size() == MAX_ALERTS) break;
        }
        return alerts;
    }

    private static String signIcon(AssetManager assets, Sign sign) {
        if (sign == null || sign.asset == null) return null;
        String icon = icons.get(sign.asset);
        if (icon == null) {
            icon = loadSignIcon(assets, SIGN_ICON_DIRECTORY + sign.asset);
            icons.put(sign.asset, icon);
        }
        return icon.isEmpty() ? null : icon;
    }

    private static String loadSignIcon(AssetManager assets, String path) {
        try (InputStream input = assets.open(path)) {
            Bitmap icon;
            if (path.endsWith(".svg")) {
                icon = Bitmap.createBitmap(SIGN_ICON_SIZE, SIGN_ICON_SIZE, Bitmap.Config.ARGB_8888);
                SVG svg = SVG.getFromInputStream(input);
                svg.setDocumentWidth(SIGN_ICON_SIZE);
                svg.setDocumentHeight(SIGN_ICON_SIZE);
                svg.renderToCanvas(new Canvas(icon));
            } else {
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                if (bitmap == null) return "";
                icon = Bitmap.createScaledBitmap(bitmap, SIGN_ICON_SIZE, SIGN_ICON_SIZE, true);
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (icon.compress(Bitmap.CompressFormat.PNG, 100, output) && output.size() <= MAX_ICON_BYTES) {
                return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
            }
        } catch (IOException | SVGParseException ignored) {
            // Maps can still choose an icon from the alert's type.
        }
        return "";
    }

    private static Bundle alert(int type, int distance) {
        Bundle alert = new Bundle();
        alert.putInt("type", type);
        alert.putInt("distance_m", distance);
        return alert;
    }

    private static String code(Object value) {
        if (!(value instanceof String) || ((String) value).length() > 80) return "";
        return ((String) value).trim().toUpperCase(Locale.ROOT).replace(".", "");
    }

    private static int number(Object value, int fallback) {
        if (!(value instanceof Number)) return fallback;
        double number = ((Number) value).doubleValue();
        return Double.isFinite(number) && number >= 0 && number <= Integer.MAX_VALUE ? (int) number : fallback;
    }
}
