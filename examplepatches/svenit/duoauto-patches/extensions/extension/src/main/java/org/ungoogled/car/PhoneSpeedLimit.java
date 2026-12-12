package org.ungoogled.car;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.View;
import android.view.WindowInsets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shows Waze Mod's speedometer and upcoming alerts in Maps' foreground window. */
public final class PhoneSpeedLimit implements Application.ActivityLifecycleCallbacks {
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final String ENABLED = "phone_speed_limit";
    private static final String POSITION = "phone_speed_limit_position";
    private static final String STYLE = "phone_speed_limit_style";
    private static final String SIZE = "phone_speed_limit_size";
    private static final String ALERT_RAIL = "phone_alert_rail";
    private static final String ALERT_SCALE = "phone_alert_scale";
    public static final String[] POSITION_LABELS = {"Top left", "Top right", "Bottom left", "Bottom right"};
    /** Where the speed sign is drawn now (decor coordinates), empty when hidden: the mute button keeps clear of it. */
    public static final Rect SIGN = new Rect();
    private static boolean installed;
    private Activity maps;
    private Session session;

    private PhoneSpeedLimit() { }

    public static boolean enabled(Context context) {
        return WazeModSource.preferences(context).getBoolean(ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        WazeModSource.preferences(context).edit().putBoolean(ENABLED, enabled).apply();
    }

    public static int position(Context context) {
        int value = WazeModSource.preferences(context).getInt(POSITION, 0);
        return value >= 0 && value < POSITION_LABELS.length ? value : 0;
    }

    public static void setPosition(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(POSITION, value).apply();
    }

    public static int style(Context context) {
        int value = WazeModSource.preferences(context).getInt(STYLE, OverlaySettings.STYLE_SIGNS);
        return OverlaySettings.known(value) ? value : OverlaySettings.STYLE_SIGNS;
    }

    public static void setStyle(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(STYLE, value).apply();
    }

    public static int size(Context context) {
        int[] sizes = OverlaySettings.SCALES;
        int value = WazeModSource.preferences(context).getInt(SIZE, 100);
        return Math.max(sizes[0], Math.min(sizes[sizes.length - 1], value));
    }

    public static void setSize(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(SIZE, value).apply();
    }

    public static boolean alertRail(Context context) {
        return WazeModSource.preferences(context).getBoolean(ALERT_RAIL, true);
    }

    public static void setAlertRail(Context context, boolean enabled) {
        WazeModSource.preferences(context).edit().putBoolean(ALERT_RAIL, enabled).apply();
    }

    public static int alertScale(Context context) {
        return OverlaySettings.clampAlertScale(WazeModSource.preferences(context)
                .getInt(ALERT_SCALE, OverlaySettings.DEFAULT_ALERT_SCALE));
    }

    public static void setAlertScale(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(ALERT_SCALE, OverlaySettings.clampAlertScale(value)).apply();
    }

    public static void install(Context context) {
        if (installed) return;
        if (context.getApplicationContext() instanceof Application) {
            Application app = (Application) context.getApplicationContext();
            app.registerActivityLifecycleCallbacks(new PhoneSpeedLimit());
            installed = true;
        }
    }

    @Override public void onActivityResumed(Activity activity) {
        if (MAPS_ACTIVITY.equals(activity.getClass().getName())) org.ungoogled.ui.VoiceMute.attach(activity);
        if (!MAPS_ACTIVITY.equals(activity.getClass().getName()) || !enabled(activity)
                || !shownToUser(activity.getWindowManager().getDefaultDisplay())) return;
        if (maps == activity) return;
        if (session != null) session.close();
        maps = activity;
        session = new Session(activity.getWindow().getDecorView());
    }

    /**
     * The phone's screen, or a public screen that mirrors the app elsewhere (a virtual display
     * an app such as DuoAuto shows in the car). Private displays (Android Auto's own surfaces)
     * draw their own overlays.
     */
    private static boolean shownToUser(Display display) {
        if (display == null) return false;
        if (display.getDisplayId() == Display.DEFAULT_DISPLAY) return true;
        return (display.getFlags() & Display.FLAG_PRIVATE) == 0;
    }

    @Override public void onActivityPaused(Activity activity) {
        if (MAPS_ACTIVITY.equals(activity.getClass().getName())) org.ungoogled.ui.VoiceMute.detach(activity);
        if (activity != maps) return;
        session.close();
        session = null;
        maps = null;
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) { }
    @Override public void onActivityStarted(Activity activity) { CarHubForeground.started(activity); }
    @Override public void onActivityStopped(Activity activity) { CarHubForeground.stopped(); }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    @Override public void onActivityDestroyed(Activity activity) { onActivityPaused(activity); }

    private static final class Session extends Drawable implements WazeModClient.Listener {
        private final View decor;
        private final Handler main = new Handler(Looper.getMainLooper());
        private final WazeModClient client;
        private final WazeSpeedometer speedometer;
        private final Alerts alertsOverlay;
        private final boolean railStyle;
        private final int alertScale;
        private final int style, position, sizePercent;
        private final OverlayPlacement placement = new OverlayPlacement();
        private final Runnable reposition = this::layout;
        private boolean closed, showing;
        private int limit, speed = -1;
        private boolean overspeed;
        private float drawDiameter, drawScale;
        // the red edge that pulses while speeding, as on the car screen ("Flash red border when speeding")
        private final boolean borderOn;
        private final BorderLayer borderLayer = new BorderLayer();
        private final OverspeedBorder border = new OverspeedBorder(borderLayer::invalidateSelf);
        private List<Rect> cards = Collections.emptyList();
        private List<WazeData.Alert> alerts = Collections.emptyList();

        Session(View decor) {
            this.decor = decor;
            Context context = decor.getContext();
            speedometer = new WazeSpeedometer(context.getAssets());
            alertsOverlay = new Alerts(new WazeOverlayIcons(context.getAssets()));
            railStyle = alertRail(context);
            alertScale = alertScale(context);
            style = style(context);
            position = position(context);
            sizePercent = size(context);
            borderOn = OverlaySettings.overspeedBorder(context);
            if (borderOn) decor.getOverlay().add(borderLayer);   // first: under the sign and the alerts
            client = new WazeModClient(context, this);
            client.connect();
            // Show the sign right away, "--" until a source reads a limit
            main.post(reposition);
        }

        @Override public void onData(WazeData data) {
            main.post(() -> {
                if (closed) return;
                int nextLimit = data == null ? 0 : data.limit;
                int nextSpeed = data == null ? -1 : data.speed;
                boolean nextOverspeed = data != null && data.overspeed;
                List<WazeData.Alert> nextAlerts = data == null ? Collections.emptyList()
                        : railStyle ? data.upcoming : data.upcomingList;
                boolean speedChanged = nextLimit != limit || nextSpeed != speed || nextOverspeed != overspeed;
                boolean alertsChanged = !alerts.equals(nextAlerts);
                if (!speedChanged && !alertsChanged) return;
                boolean layoutChanged = alerts.size() != nextAlerts.size();
                limit = nextLimit;
                speed = nextSpeed;
                overspeed = nextOverspeed;
                if (alertsChanged) alerts = nextAlerts;
                if (layoutChanged) layout();
                if (speedChanged) {
                    invalidateSelf();
                    border.setFlashing(borderOn && (limit >= 10 && speed > limit || overspeed));
                }
                if (alertsChanged) alertsOverlay.invalidateSelf();
            });
        }

        @Override public void onAccessNeeded(Intent request) {
            // Use the permission row in Customization, without interrupting the map.
        }

        private void layout() {
            main.removeCallbacks(reposition);
            float density = decor.getResources().getDisplayMetrics().density;
            WindowInsets insets = decor.getRootWindowInsets();
            Rect viewport = new Rect(0, 0, decor.getWidth(), decor.getHeight());
            if (insets != null) {
                viewport.left += insets.getSystemWindowInsetLeft();
                viewport.top += insets.getSystemWindowInsetTop();
                viewport.right -= insets.getSystemWindowInsetRight();
                viewport.bottom -= insets.getSystemWindowInsetBottom();
            }
            borderLayer.setBounds(0, 0, decor.getWidth(), decor.getHeight());
            int margin = Math.round(12 * density);
            boolean right = position == 1 || position == 3;
            boolean bottom = position >= 2;
            List<Rect> visibleCards = MapsViews.cards(decor);
            if (!cards.equals(visibleCards)) cards = visibleCards;
            Rect speedBounds = layoutSpeedometer(viewport, margin, density, right, bottom);
            alertsOverlay.layout(viewport, margin, density, !right, bottom, speedBounds);
            main.postDelayed(reposition, 250);
        }

        private Rect layoutSpeedometer(Rect viewport, int margin, float density, boolean right, boolean bottom) {
            int diameter = Math.round(54 * density * sizePercent / 100f);
            int width = (int) Math.ceil(WazeSpeedometer.width(style, diameter));
            int height = (int) Math.ceil(WazeSpeedometer.height(style, diameter));
            float minimum = Math.min(1, 32 * density / diameter);
            OverlayPlacement.Result result = placement.fit(viewport, anchor(viewport, margin, width, height, right, bottom),
                    right, minimum, Math.round(6 * density), cards);
            if (result == null) {
                hideSpeedometer();
                return null;
            }
            drawDiameter = diameter;
            drawScale = result.scale;
            setBounds(result.bounds);
            SIGN.set(result.bounds);
            if (!showing) decor.getOverlay().add(this);
            showing = true;
            return result.bounds;
        }

        private static Rect anchor(Rect viewport, int margin, int width, int height, boolean right, boolean bottom) {
            int x = right ? viewport.right - margin - width : viewport.left + margin;
            int y = bottom ? viewport.bottom - margin - height : viewport.top + margin;
            return new Rect(x, y, x + width, y + height);
        }

        private void hideSpeedometer() {
            SIGN.setEmpty();
            if (showing) decor.getOverlay().remove(this);
            showing = false;
        }

        void close() {
            closed = true;
            main.removeCallbacksAndMessages(null);
            client.close();
            border.clear();
            if (borderOn) decor.getOverlay().remove(borderLayer);
            hideSpeedometer();
            alertsOverlay.hide();
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            int saved = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(drawScale, drawScale);
            speedometer.draw(canvas, 0, 0, drawDiameter, style, limit, speed, overspeed);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

        /** The whole map's edges, red while speeding (OverspeedBorder pulses it). */
        private final class BorderLayer extends Drawable {
            @Override public void draw(Canvas canvas) { border.draw(canvas, getBounds()); }
            @Override public void setAlpha(int alpha) { }
            @Override public void setColorFilter(ColorFilter filter) { }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        }

        private final class Alerts extends Drawable {
            private final WazeAlertRail renderer;
            private final OverlayPlacement placement = new OverlayPlacement();
            private List<Rect> obstacles = Collections.emptyList();
            private boolean attached;
            private float drawUnit;

            Alerts(WazeOverlayIcons icons) {
                renderer = new WazeAlertRail(icons::alert);
            }

            void layout(Rect viewport, int margin, float density, boolean right, boolean bottom, Rect speedBounds) {
                if (alerts.isEmpty() || viewport.isEmpty()) {
                    hide();
                    return;
                }
                float railHeight = railStyle ? WazeAlertRail.HEIGHT : WazeAlertRail.listHeight(alerts.size());
                float unit = Math.min(density * alertScale / 100f, viewport.height() * 0.65f / railHeight);
                int width = (int) Math.ceil(WazeAlertRail.WIDTH * unit);
                int height = (int) Math.ceil(railHeight * unit);
                List<Rect> occupied = new ArrayList<>(cards);
                if (speedBounds != null) occupied.add(speedBounds);
                if (!obstacles.equals(occupied)) obstacles = occupied;
                float minimum = Math.min(1, 0.6f * density / unit);
                OverlayPlacement.Result result = placement.fit(viewport,
                        anchor(viewport, margin, width, height, right, bottom), right, minimum, Math.round(6 * density), obstacles);
                if (result == null) {
                    hide();
                    return;
                }
                drawUnit = unit * result.scale;
                setBounds(result.bounds);
                if (!attached) decor.getOverlay().add(this);
                attached = true;
            }

            void hide() {
                if (attached) decor.getOverlay().remove(this);
                attached = false;
            }

            @Override public void draw(Canvas canvas) {
                if (alerts.isEmpty()) return;
                Rect bounds = getBounds();
                if (railStyle) renderer.draw(canvas, alerts, bounds.left, bounds.top, drawUnit);
                else renderer.drawList(canvas, alerts, bounds.left, bounds.top, drawUnit);
            }

            @Override public void setAlpha(int alpha) { }
            @Override public void setColorFilter(ColorFilter filter) { }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        }
    }
}
