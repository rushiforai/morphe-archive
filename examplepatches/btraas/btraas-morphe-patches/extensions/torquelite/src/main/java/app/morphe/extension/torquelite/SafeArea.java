package app.morphe.extension.torquelite;

import android.app.Activity;
import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.RoundedCorner;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

/**
 * Android 15 draws every screen edge to edge, behind the system bars and the camera cutout.
 * <p>
 * The main screen draws its dashboard on a surface that fills the window. Its background and dials
 * use the whole screen. Its top bar reaches the top, left and right edges, with its text and icons
 * clear of the cutout and the rounded corners. The page dots stay in the safe area, and the menu
 * button goes into the nearest bottom corner of the screen.
 * <p>
 * The other screens are moved clear of the system bars, see {@link SettingsInsets}.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class SafeArea {
    private static final String TAG = "morphe: torque lite";

    private static final String MAIN_ACTIVITY = "org.prowl.torquefree.Torque";

    /** Space kept between the screen edges and the page dots and menu button. */
    private static final int MARGIN_DP = 8;
    /** The height of the dashboard's top bar. */
    private static final int BAR_HEIGHT_DP = 24;

    private static boolean callbacksRegistered;

    private SafeArea() {
    }

    // region Startup

    /** Injection point. Called when the main screen and the settings are created. */
    public static void onCreated(Activity activity) {
        try {
            registerCallbacks(activity.getApplication());
        } catch (Exception ex) {
            Log.e(TAG, "Could not register for screens", ex);
        }
    }

    private static synchronized void registerCallbacks(Application application) {
        if (callbacksRegistered || application == null || Build.VERSION.SDK_INT < 35) return;
        callbacksRegistered = true;

        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPostCreated(Activity activity, Bundle state) {
                // The main screen's surface fills its window and draws its own safe area.
                if (MAIN_ACTIVITY.equals(activity.getClass().getName())) {
                    // Without this the window paints a black bar behind the navigation bar, over the dashboard.
                    if (activity.getWindow() != null) {
                        activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
                    }
                    fitAdvert(activity);
                } else {
                    SettingsInsets.apply(activity);
                }
            }

            @Override
            public void onActivityResumed(Activity activity) {
                SettingsInsets.applyToSettingsPages(activity);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    // endregion

    // region Advert

    private static final String ADVERT_PACKAGE = "com.google.android.gms.ads.";
    private static final int ADVERT_FITTED = 0x7e000002;

    /**
     * The advert below the dashboard is at the bottom of the window, behind the navigation bar.
     * Keeps it above the bar and clear of the camera. Torque lays it out again as it resumes and turns.
     */
    private static void fitAdvert(Activity activity) {
        if (activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (decor.getTag(ADVERT_FITTED) != null) return;
        decor.setTag(ADVERT_FITTED, Boolean.TRUE);
        decor.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            try {
                fitAdvert(decor);
            } catch (Exception ex) {
                Log.e(TAG, "Could not fit the advert", ex);
            }
        });
    }

    private static void fitAdvert(View decor) {
        WindowInsets insets = decor.getRootWindowInsets();
        View content = decor.findViewById(android.R.id.content);
        if (insets == null || !(content instanceof ViewGroup) || ((ViewGroup) content).getChildCount() == 0) return;
        View layout = ((ViewGroup) content).getChildAt(0);
        if (!(layout instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) layout;
        // Clear of the navigation bar, and of a camera at either end in landscape.
        Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        for (int i = 0; i < group.getChildCount(); i++) {
            View advert = group.getChildAt(i);
            if (!advert.getClass().getName().startsWith(ADVERT_PACKAGE)) continue;
            // The advert centres itself in its whole size, so it is moved in rather than padded.
            if (!(advert.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) advert.getLayoutParams();
            if (params.leftMargin != bars.left || params.rightMargin != bars.right || params.bottomMargin != bars.bottom) {
                params.setMargins(bars.left, params.topMargin, bars.right, bars.bottom);
                advert.setLayoutParams(params);
            }
        }
    }

    // endregion

    // region Safe area

    /*
     * Read from the surface's window each frame, in the surface's coordinates,
     * as the window turns without being recreated.
     */
    private static volatile boolean active;
    private static volatile int surfaceWidth, surfaceHeight;
    /** The window's long and short side, which reaches under the system bars. */
    private static volatile int windowLong, windowShort;
    private static volatile int safeLeft, safeTop, safeRight, safeBottom, margin;
    private static volatile float density = 1;
    /** Space kept at the ends of the top bar, and where a cutout in its middle starts. */
    private static volatile int barLeft, barRight;
    private static volatile float barTextLimitLeft = Float.MAX_VALUE, barTextLimitRight = -Float.MAX_VALUE;
    /** Space kept between the menu button and the bottom corners. */
    private static volatile int cornerLeft, cornerRight, cornerBottom;

    /** Reads the safe area of the surface's window. */
    private static void readSafeArea(View surface) {
        active = false;
        if (Build.VERSION.SDK_INT < 35 || surface == null) return;
        WindowInsets insets = surface.getRootWindowInsets();
        int width = surface.getWidth(), height = surface.getHeight();
        if (insets == null || width == 0 || height == 0) return;

        density = surface.getResources().getDisplayMetrics().density;
        int minimum = Math.round(MARGIN_DP * density);
        margin = minimum;

        // How far the surface's edges are from the window's.
        int[] location = new int[2];
        surface.getLocationInWindow(location);
        View root = surface.getRootView();
        int offsetLeft = location[0], offsetTop = location[1];
        int offsetRight = Math.max(0, root.getWidth() - offsetLeft - width);
        int offsetBottom = Math.max(0, root.getHeight() - offsetTop - height);

        Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        safeLeft = Math.max(bars.left - offsetLeft, minimum);
        safeTop = Math.max(bars.top - offsetTop, minimum);
        safeRight = Math.max(bars.right - offsetRight, minimum);
        safeBottom = Math.max(bars.bottom - offsetBottom, minimum);

        // The top bar: clear of the rounded corners, side bars and cutouts at either end.
        float barHeight = BAR_HEIGHT_DP * density;
        Insets systemBars = insets.getInsets(WindowInsets.Type.systemBars());
        int left = Math.max(cornerInset(insets.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT), barHeight),
                systemBars.left - offsetLeft);
        int right = Math.max(cornerInset(insets.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT), barHeight),
                systemBars.right - offsetRight);
        float textLimitLeft = Float.MAX_VALUE, textLimitRight = -Float.MAX_VALUE;
        DisplayCutout cutout = insets.getDisplayCutout();
        if (cutout != null && offsetTop == 0) {
            for (Rect rect : cutout.getBoundingRects()) {
                Rect r = new Rect(rect);
                r.offset(-offsetLeft, -offsetTop);
                if (r.isEmpty() || r.top >= barHeight || r.bottom <= 0) continue;
                if (r.centerX() < width / 3) {
                    left = Math.max(left, r.right + minimum);
                } else if (r.centerX() > width * 2 / 3) {
                    right = Math.max(right, width - r.left + minimum);
                } else {
                    // A camera in the middle, as the status bar has: the text stops before it.
                    textLimitLeft = Math.min(textLimitLeft, r.left - minimum);
                    textLimitRight = Math.max(textLimitRight, r.right + minimum);
                }
            }
        }
        barLeft = Math.max(0, left);
        barRight = Math.max(0, right);
        barTextLimitLeft = textLimitLeft;
        barTextLimitRight = textLimitRight;

        // The menu button: clear of the bars and the rounded corners, not the cutout.
        // The surface reaches the rounded corners only when nothing is below it, such as the advert.
        boolean reachesBottom = offsetBottom == 0;
        int bottomLeft = cornerClearance(reachesBottom ? insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT) : null);
        int bottomRight = cornerClearance(reachesBottom ? insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT) : null);
        cornerLeft = Math.max(systemBars.left - offsetLeft, bottomLeft);
        cornerRight = Math.max(systemBars.right - offsetRight, bottomRight);
        cornerBottom = Math.max(systemBars.bottom - offsetBottom, Math.max(bottomLeft, bottomRight));

        surfaceWidth = width;
        surfaceHeight = height;
        windowLong = Math.max(root.getWidth(), root.getHeight());
        windowShort = Math.min(root.getWidth(), root.getHeight());
        active = true;
    }

    /** How far in a rounded screen corner reaches, a quarter of the way down a bar of the given height. */
    private static int cornerInset(RoundedCorner corner, float barHeight) {
        if (corner == null) return 0;
        float radius = corner.getRadius();
        float y = Math.min(radius, barHeight / 4);
        float above = radius - y;
        return Math.round(radius - (float) Math.sqrt(radius * radius - above * above)) + margin;
    }

    /** How far in a square must sit to keep its corner inside a rounded screen corner, plus the margin. */
    private static int cornerClearance(RoundedCorner corner) {
        int radius = corner == null ? 0 : corner.getRadius();
        return Math.round(radius * (1 - (float) Math.sqrt(0.5))) + margin;
    }

    /** Injection point. Called after the dashboard clears the surface, before its background. */
    public static void enterDashboard(Canvas canvas, View surface) {
        try {
            readSafeArea(surface);
        } catch (Exception ex) {
            active = false;
        }
        overlayFit.reset();
        barSaved = false;
    }

    /** Injection point. The width the background is made for, the short side of the window. */
    public static int backgroundWidth(int width) {
        return windowShort > 0 ? Math.max(width, windowShort) : width;
    }

    /** Injection point. The height the background is made for, the long side of the window. */
    public static int backgroundHeight(int height) {
        return windowLong > 0 ? Math.max(height, windowLong) : height;
    }

    // endregion

    // region Top bar

    private static final int[] savedBarWidth = new int[2];
    private static final boolean[] inBar = new boolean[2];
    private static boolean barSaved;
    /** Where the top bar's text may go to, in the bar's coordinates. */
    private static float barTextEnd = Float.MAX_VALUE;

    /**
     * Injection point. The dashboard's top bar goes right to the top, left and right edges of the screen.
     * Its text and icons stay clear of the rounded corners and the cutout.
     *
     * @param width the width the bar lays out in, which is the width of the screen.
     * @param field 0 when the bar is laid out across the width field, 1 across the height field
     *              (when the dashboard turns its layout for landscape).
     * @return the width the top bar lays out in.
     */
    public static int enterTopBar(Canvas canvas, Paint paint, int width, int field) {
        if (!active) return width;
        Matrix matrix = canvas.getMatrix();
        // Where the bar is drawn on screen, upright or mirrored for the head-up display.
        float[] origin = {0, 0, 1, 0};
        matrix.mapPoints(origin, 0, origin, 0, 1);
        matrix.mapVectors(origin, 2, origin, 2, 1);
        if (Math.abs(Math.abs(origin[2]) - 1) > 0.01f || Math.abs(origin[3]) > 0.01f) return width;
        boolean mirrored = origin[2] < 0;

        // The space kept where the bar starts and where it ends, on screen.
        int start = mirrored ? barRight : barLeft, end = mirrored ? barLeft : barRight;
        int barWidth = width - start - end;
        if (barWidth <= 0) return width;

        inBar[field] = true;
        savedBarWidth[field] = width;
        canvas.save();
        barSaved = true;
        float barStart = mirrored ? origin[0] - start : origin[0] + start;
        Matrix bar = new Matrix();
        bar.setScale(mirrored ? -1 : 1, 1);
        bar.postTranslate(barStart, origin[1]);
        canvas.setMatrix(bar);

        float barHeight = BAR_HEIGHT_DP * density;
        // Torque draws the bar from 0 to its width, so fill the space at both ends.
        if (start > 0) canvas.drawRect(-start, 0, 0, barHeight, paint);
        if (end > 0) canvas.drawRect(barWidth, 0, barWidth + end, barHeight, paint);
        if (mirrored) {
            barTextEnd = barTextLimitRight == -Float.MAX_VALUE ? Float.MAX_VALUE : barStart - barTextLimitRight;
        } else {
            barTextEnd = barTextLimitLeft == Float.MAX_VALUE ? Float.MAX_VALUE : barTextLimitLeft - barStart;
        }
        return barWidth;
    }

    /** Injection point. Replaces Canvas.drawText() for the top bar's status text. */
    public static void drawBarText(Canvas canvas, String text, float x, float y, Paint paint) {
        if (text != null && barSaved && barTextEnd != Float.MAX_VALUE && x < barTextEnd) {
            // A camera in the middle of the bar: the text ends before it.
            float available = barTextEnd - x;
            if (paint.measureText(text) > available) {
                text = TextUtils.ellipsize(text, new TextPaint(paint), available, TextUtils.TruncateAt.END).toString();
            }
        }
        canvas.drawText(text, x, y, paint);
    }

    /** Injection point. Called after the top bar is drawn. */
    public static void leaveTopBar(Canvas canvas) {
        if (!barSaved) return;
        barSaved = false;
        canvas.restore();
    }

    /** Injection point. Called after the top bar is drawn. */
    public static int restoreBarWidth(int width, int field) {
        if (!inBar[field]) return width;
        inBar[field] = false;
        return savedBarWidth[field];
    }

    // endregion

    // region Overlay

    /** Maps the whole surface onto the safe area, for the page dots drawn after the top bar. */
    private static final Matrix overlayFit = new Matrix();

    /** Injection point. Called after the top bar is drawn, before the page dots. */
    public static void enterOverlay(Canvas canvas) {
        if (!active) return;
        overlayFit.setRectToRect(
                new RectF(0, 0, surfaceWidth, surfaceHeight),
                new RectF(safeLeft, safeTop, surfaceWidth - safeRight, surfaceHeight - safeBottom),
                Matrix.ScaleToFit.FILL);
        Matrix matrix = canvas.getMatrix();
        matrix.postConcat(overlayFit);
        canvas.setMatrix(matrix);
    }

    /** Where the menu button is drawn, and how far it was moved there, in surface coordinates. */
    private static final RectF buttonOnScreen = new RectF();
    private static volatile float buttonMovedX, buttonMovedY;

    /**
     * Injection point. Replaces Canvas.drawBitmap() for the menu button,
     * which is drawn in the nearest bottom corner of the screen rather than of the safe area.
     */
    public static void drawMenuButton(Canvas canvas, Bitmap button, float x, float y, Paint paint) {
        if (!active) {
            synchronized (buttonOnScreen) {
                buttonOnScreen.setEmpty();
            }
            canvas.drawBitmap(button, x, y, paint);
            return;
        }
        Matrix matrix = canvas.getMatrix();
        float[] center = {x + button.getWidth() / 2f, y + button.getHeight() / 2f};
        matrix.mapPoints(center);
        // The button's size on screen, which may be scaled into the safe area.
        float[] size = {button.getWidth(), button.getHeight()};
        matrix.mapVectors(size);
        float halfWidth = Math.abs(size[0]) / 2f, halfHeight = Math.abs(size[1]) / 2f;
        if (Math.abs(size[0]) < 1 || Math.abs(size[1]) < 1) {
            // Turned a quarter: width and height swap.
            float[] turned = {button.getWidth(), 0, 0, button.getHeight()};
            matrix.mapVectors(turned);
            halfWidth = (Math.abs(turned[0]) + Math.abs(turned[2])) / 2f;
            halfHeight = (Math.abs(turned[1]) + Math.abs(turned[3])) / 2f;
        }
        float targetX = center[0] < surfaceWidth / 2f
                ? cornerLeft + halfWidth
                : surfaceWidth - cornerRight - halfWidth;
        float targetY = surfaceHeight - cornerBottom - halfHeight;
        float movedX = targetX - center[0], movedY = targetY - center[1];
        // Touches are tested where the dashboard has the button, without the safe area's fit.
        float[] laidOut = {center[0], center[1]};
        Matrix unfit = new Matrix();
        if (overlayFit.invert(unfit)) unfit.mapPoints(laidOut);
        synchronized (buttonOnScreen) {
            buttonOnScreen.set(targetX - halfWidth, targetY - halfHeight, targetX + halfWidth, targetY + halfHeight);
            buttonMovedX = targetX - laidOut[0];
            buttonMovedY = targetY - laidOut[1];
        }
        matrix.postTranslate(movedX, movedY);
        canvas.save();
        canvas.setMatrix(matrix);
        canvas.drawBitmap(button, x, y, paint);
        canvas.restore();
    }

    // endregion

    // region Touches

    /** Injection point. Called at the start of the dashboard surface's onTouchEvent(). */
    public static MotionEvent toDashboard(MotionEvent event) {
        if (!active) return event;
        // A touch on the menu button goes where the dashboard would have drawn it.
        boolean onButton;
        synchronized (buttonOnScreen) {
            onButton = buttonOnScreen.contains(event.getX(), event.getY());
            if (onButton) event.offsetLocation(-buttonMovedX, -buttonMovedY);
        }
        // A touch on a page scaled to fit goes where the layout has it.
        if (!onButton) DashboardFit.toLayout(event);
        return event;
    }

    // endregion
}
