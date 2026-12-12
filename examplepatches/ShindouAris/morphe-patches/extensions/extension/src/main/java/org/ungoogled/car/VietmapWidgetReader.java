package org.ungoogled.car;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the views rendered by VIETMAP LIVE's combined 3.4.3 home-screen widget. */
final class VietmapWidgetReader {
    private static final Pattern SPEED = Pattern.compile("[0-9]{1,3}");
    private static final Pattern DISTANCE = Pattern.compile("([0-9]{1,5})(?:[.,]([0-9]{1,3}))?\\s*(km|m)?",
            Pattern.CASE_INSENSITIVE);
    private static final int ICON_SIZE = 48;

    private final int speed, limit, distance, warningLimit, warningIcon;
    private final int secondDistance, secondWarningLimit, secondWarningIcon;
    private final int[] firstAlert, secondAlert;
    private final LruCache<Bitmap, String> icons = new LruCache<>(12);

    VietmapWidgetReader(Resources resources) {
        speed = id(resources, "current_speed_textview");
        limit = id(resources, "speed_limit_widget_text_view");
        distance = id(resources, "warning_speed_distance_text_view");
        warningLimit = id(resources, "warning_speed_limit_widget_text_view");
        warningIcon = id(resources, "warning_alert_image");
        secondDistance = id(resources, "second_warning_speed_distance_text_view");
        secondWarningLimit = id(resources, "second_speed_limit_widget_text_view");
        secondWarningIcon = id(resources, "second_warning_alert_image");
        firstAlert = ids(resources, "al_upcoming_alert_left", "h_upcoming_alert_left", "u_upcoming_alert_left",
                "sq_upcoming_alert_left", "v_upcoming_alert_left");
        secondAlert = ids(resources, "al_upcoming_alert_right", "h_upcoming_alert_right", "u_upcoming_alert_right",
                "sq_upcoming_alert_right", "v_upcoming_alert_right");
    }

    WazeData read(View root) {
        int current = speed(text(root, speed), 0, 250);
        int maximum = speed(text(root, limit), 10, 160);
        List<Bundle> alerts = new ArrayList<>(2);
        View first = find(root, firstAlert);
        View second = find(root, secondAlert);
        if (first != null) readAlert(first, alerts);
        if (second != null) readAlert(second, alerts);
        if (first == null && second == null) readAlert(root, alerts);
        if (current < 0 && maximum < 0 && alerts.isEmpty()) return null;

        Bundle snapshot = new Bundle();
        if (current >= 0) snapshot.putInt("speed", current);
        if (maximum >= 0) snapshot.putInt("speed_limit", maximum);
        snapshot.putBoolean("overspeed", maximum > 0 && current > maximum);
        snapshot.putParcelableArray("alerts", alerts.toArray(new Bundle[0]));
        return WazeData.fromWidget(snapshot);
    }

    private void readAlert(View root, List<Bundle> alerts) {
        // The combined widget's right slot has its own IDs. Other layouts reuse the left slot's IDs.
        boolean secondSlot = secondDistance != 0 && root.findViewById(secondDistance) != null;
        int meters = meters(text(root, secondSlot ? secondDistance : distance));
        if (meters < 0) return;
        int upcomingLimit = speed(text(root, secondSlot ? secondWarningLimit : warningLimit), 10, 160);
        Bundle alert = new Bundle();
        alert.putInt("distance_m", meters);
        if (upcomingLimit > 0) {
            alert.putInt("type", 8);
            alert.putInt("value", upcomingLimit);
        } else {
            View image = visible(root, secondSlot ? secondWarningIcon : warningIcon);
            if (!(image instanceof ImageView)) return;
            String icon = icon(((ImageView) image).getDrawable());
            if (icon == null) return;
            alert.putInt("type", 4);
            alert.putString("icon_base64", icon);
        }
        alerts.add(alert);
    }

    private String icon(Drawable drawable) {
        if (drawable == null) return null;
        Bitmap key = drawable instanceof BitmapDrawable ? ((BitmapDrawable) drawable).getBitmap() : null;
        String cached = key == null ? null : icons.get(key);
        if (cached != null) return cached;

        Bitmap bitmap = Bitmap.createBitmap(ICON_SIZE, ICON_SIZE, Bitmap.Config.ARGB_8888);
        Rect original = drawable.copyBounds();
        String encoded;
        try {
            int width = Math.max(1, drawable.getIntrinsicWidth());
            int height = Math.max(1, drawable.getIntrinsicHeight());
            float scale = (float) ICON_SIZE / Math.max(width, height);
            int w = Math.max(1, Math.round(width * scale));
            int h = Math.max(1, Math.round(height * scale));
            int x = (ICON_SIZE - w) / 2;
            int y = (ICON_SIZE - h) / 2;
            drawable.setBounds(x, y, x + w, y + h);
            drawable.draw(new Canvas(bitmap));
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes)) return null;
            encoded = Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP);
        } finally {
            drawable.setBounds(original);
            bitmap.recycle();
        }
        if (key != null) icons.put(key, encoded);
        return encoded;
    }

    private static String text(View root, int id) {
        View view = visible(root, id);
        return view instanceof TextView ? ((TextView) view).getText().toString().trim() : "";
    }

    private static View visible(View root, int id) {
        View view = id == 0 ? null : root.findViewById(id);
        for (View parent = view; parent != null;) {
            if (parent.getVisibility() != View.VISIBLE) return null;
            parent = parent.getParent() instanceof View ? (View) parent.getParent() : null;
        }
        return view;
    }

    private static View find(View root, int[] ids) {
        for (int id : ids) {
            View match = id == 0 ? null : root.findViewById(id);
            if (match != null) return match;
        }
        return null;
    }

    private static int[] ids(Resources resources, String... names) {
        int[] ids = new int[names.length];
        for (int i = 0; i < names.length; i++) ids[i] = id(resources, names[i]);
        return ids;
    }

    private static int id(Resources resources, String name) {
        return resources.getIdentifier(name, "id", WazeModSource.VIETMAP);
    }

    static int speed(String text, int min, int max) {
        if (!SPEED.matcher(text).matches()) return -1;
        int speed = Integer.parseInt(text);
        return speed >= min && speed <= max ? speed : -1;
    }

    static int meters(String text) {
        Matcher match = DISTANCE.matcher(text.replace('\u00a0', ' '));
        if (!match.matches()) return -1;
        String fraction = match.group(2);
        int whole = Integer.parseInt(match.group(1));
        if ("km".equalsIgnoreCase(match.group(3))) {
            return whole * 1000 + (fraction == null ? 0 : Integer.parseInt((fraction + "000").substring(0, 3)));
        }
        if (fraction == null) return whole;
        return fraction.length() == 3 ? whole * 1000 + Integer.parseInt(fraction) : -1;
    }
}
