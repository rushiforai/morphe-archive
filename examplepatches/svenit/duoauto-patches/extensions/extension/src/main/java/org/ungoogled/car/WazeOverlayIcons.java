package org.ungoogled.car;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.LruCache;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Bitmap cache and icon mapping for Waze Mod's Data API alerts. */
final class WazeOverlayIcons {
    private static final String DIRECTORY = "ungoogled/waze/";
    private final AssetManager assets;
    private final Map<String, Bitmap> icons = new HashMap<>();
    private final LruCache<String, Bitmap> sourceIcons = new LruCache<>(12);

    WazeOverlayIcons(AssetManager assets) {
        this.assets = assets;
    }

    private Bitmap limitIcon(int limit) {
        if (limit < 10 || limit > 120 || limit % 10 != 0) return null;
        return icon("speedLimit/speed_limit_" + limit + ".png");
    }

    Bitmap alert(WazeData.Alert alert) {
        if (alert.icon != null) {
            Bitmap bitmap = sourceIcon(alert.icon);
            if (bitmap != null) return bitmap;
        }
        if (alert.type == 8 && alert.value > 0) {
            Bitmap limit = limitIcon(alert.value);
            if (limit != null) return limit;
        }
        String file = alertFile(alert);
        Bitmap icon = file == null ? null : icon("alerts/" + file);
        return icon != null ? icon : icon("alerts/bigpin_hazard.png");
    }

    private Bitmap sourceIcon(String encoded) {
        Bitmap cached = sourceIcons.get(encoded);
        if (cached != null) return cached;
        try {
            byte[] image = Base64.decode(encoded, Base64.DEFAULT);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(image, 0, image.length, options);
            if (options.outWidth < 1 || options.outHeight < 1
                    || options.outWidth > 256 || options.outHeight > 256) return null;
            Bitmap bitmap = BitmapFactory.decodeByteArray(image, 0, image.length);
            if (bitmap != null) sourceIcons.put(encoded, bitmap);
            return bitmap;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    Bitmap icon(String path) {
        if (icons.containsKey(path)) return icons.get(path);
        Bitmap bitmap = null;
        try (InputStream in = assets.open(DIRECTORY + path)) {
            bitmap = BitmapFactory.decodeStream(in);
        } catch (Exception ignored) {
        }
        icons.put(path, bitmap);
        return bitmap;
    }

    /** WazeHUD's icon for each alert type of the Data API (bubble/Signs.kt). */
    private static String alertFile(WazeData.Alert alert) {
        switch (alert.type) {
            case 1: return "bigpin_police.png";
            case 2: return "bigpin_speed_camera.png";
            case 3: return "bigpin_red_light_camera.png";
            case 4: return "bigpin_hazard.png";
            case 5: return "bigpin_accident.png";
            case 6: return "bigpin_traffic_" + Math.max(1, Math.min(4, alert.severity > 0 ? alert.severity : 1)) + ".png";
            case 7: case 38: return "bigpin_closure.png";
            case 9: return "no_passing_in.png";
            case 10: return "no_passing_out.png";
            case 11: return "bigpin_railroad.png";
            case 12: return "bigpin_permanent_hazard_toll_booth.png";
            case 13: return "bigpin_hazard_stopped.png";
            case 14: return "bigpin_hazard_construction.png";
            case 15: return "bigpin_hazard_pothole.png";
            case 16: return "bigpin_bad_weather.png";
            case 17: return "bigpin_blocked_lane.png";
            case 18: return "bigpin_permanent_hazard_intersection.png";
            case 19: return "loi_ra.png";
            case 20: case 21: return "bigpin_parking.png";
            case 22: case 25: return "end_of_previous_prohibitions.png";
            case 23: return "residential_area_start.png";
            case 24: return "residential_area_end.png";
            case 26: case 35: return "cam_oto.png";
            case 27: case 36: return "cam_xe_may.png";
            case 28: case 67: case 68: case 72: return "no_left_turn.png";
            case 29: case 65: case 73: return "no_right_turn.png";
            case 30: case 74: return "no_u_turn.png";
            case 31: case 32: return "only_go_straight.png";
            case 33: return "only_turn_right.png";
            case 34: return "only_turn_left.png";
            case 37: case 60: return "bigpin_permanent_hazard_fork.png";
            case 39: case 66: case 69: return "no_left_and_u_turn.png";
            case 40: return "bigpin_phone_camera.png";
            case 41: return "bigpin_dummy_camera.png";
            case 42: return "bigpin_seatbelt_camera.png";
            case 43: return "bigpin_distance_between_vehicles_camera.png";
            case 44: return "bigpin_bus_lane_cam.png";
            case 45: return "bigpin_noise_camera.png";
            case 46: return "bigpin_stop_sign_camera.png";
            case 47: return "bigpin_animal.png";
            case 48: return "bigpin_hazard_object_on_road.png";
            case 49: return "bigpin_hazard_roadkill.png";
            case 50: return "bigpin_hazard_weather_flood.png";
            case 51: return "bigpin_hazard_weather_fog.png";
            case 52: return "bigpin_hazard_weather_hail.png";
            case 53: return "bigpin_hazard_weather_snow.png";
            case 54: return "bigpin_hazard_weather_ice.png";
            case 55: return "bigpin_slippery_road.png";
            case 56: return "bigpin_permanent_hazard_speed_bumps.png";
            case 57: return "bigpin_permanent_hazard_school_zone.png";
            case 58: return "bigpin_permanent_hazard_lanes_merging.png";
            case 59: return "bigpin_permanent_hazard_dangerous_curves.png";
            case 61: return "bigpin_hazard_broken_light.png";
            case 62: return "bigpin_cyclist.png";
            case 63: return "bigpin_emergency_vehicle.png";
            case 64: return "bigpin_personal_safety_a.png";
            case 70: case 71: return "no_right_and_u_turn.png";
            case 75: return "bigpin_traffic_light.png";
            case 1001: return "no_stopping_and_parking.png";
            case 1002: return "no_parking.png";
            default: return null;
        }
    }
}
