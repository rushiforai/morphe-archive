package org.ungoogled.car;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.view.inputmethod.InputConnection;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.SurfaceContainer;

import java.lang.reflect.Constructor;

/**
 * Plays Android Auto's part in Maps' own car projection (the "projected" UI of Maps, in
 * com.google.android.apps.gmm.car.*). Maps bundles Google's car client: Android Auto binds to
 * GmmCarProjectionService, hands it a callback, and starts the car activity with a DrawingSpec (size, dpi and a
 * Surface). Maps then makes a virtual display on that Surface and shows its car UI there on a Presentation.
 *
 * Here the Surface comes from the Car App Library host, and the service is bound in this process. The
 * transaction codes and parcel layouts are those of com.google.android.gms.car.ICarProjection, as read from
 * Maps 26.44.06 (they are the AIDL of Google's protocol, not renamed by the obfuscation).
 */
final class ProjectionHost implements ServiceConnection {
    private static final String TAG = "UA-CAR";
    private static final String SEARCH_EDITOR = "destination_input_keyboard_search_edit_text";
    private static final String SERVICE = "com.google.android.apps.gmm.car.GmmCarProjectionService";
    private static final String DRAWING_SPEC = "com.google.android.gms.car.DrawingSpec";
    private static final String PROJECTION = "com.google.android.gms.car.ICarProjection";

    private static final int SET_HOST = 1;
    private static final int NEW_INTENT = 3;
    private static final int RESUME_ACTIVITY = 4;
    private static final int MOTION = 7;
    private static final int KEY = 8;
    private static final int INPUT_FOCUS = 10;
    private static final int INPUT_FINISHED = 12;
    private static final long SPEC_DELAY_MS = 100;
    private static final int CONFIGURATION_CHANGED = 6;
    /** ICarProjectionCallback: a text field wants a keyboard (IProxyInputConnection, EditorInfo). */
    private static final int START_INPUT = 16;
    private static final int STOP_INPUT = 17;
    private static final String CALLBACK = "com.google.android.gms.car.ICarProjectionCallback";
    private static final int START_ACTIVITY = 26;

    private final Context app;
    private final CarContext carContext;
    private volatile IBinder projection;
    private View carMicrophone;
    private boolean binding;
    private boolean started;
    private Runnable whenConnected;
    private Intent pendingNavigation;

    private final FrameRelay relay = new FrameRelay();
    private final Rect visible = new Rect();
    private int width, height, dpi;
    private int specWidth, specHeight;   // of Maps' car display
    private boolean projectedDark;
    private boolean panMode;
    private boolean moveSelected;
    private long focusSearchUntil;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final HandlerThread inputThread = new HandlerThread("UA-touch");
    private final Handler input;
    private final MapsTouch touch = new MapsTouch(this::sendMotion, this::dragArea);

    /** Shows the host's keyboard for a text field of Maps' car UI. */
    interface Keyboard {
        boolean show(InputConnection connection, EditorInfo info, Runnable onClosed);
        void hide();
    }

    private Keyboard keyboard;
    private IBinder inputProjection;
    private int pendingInputs;

    // The host side of the protocol: Maps calls these back. Their answers are empty, but for text input.
    private final Binder callback = new Stub("ICarProjectionCallback")
            .on(START_INPUT, this::startInput)
            .on(STOP_INPUT, this::stopInput);
    private final Binder display = new Stub("ICarDisplay")
            .answer(3, reply -> writeParcelable(reply, carUiInfo()));
    private final Binder displayManager = new Stub("ICarDisplayManager").answer(3, display);
    private final Binder car = new Stub("ICar")
            .answer(77, displayManager)
            .answer(2, reply -> writeParcelable(reply, carUiInfo()))
            .answer(1, reply -> writeParcelable(reply, carInfo()));

    private final boolean nativeRotary;

    ProjectionHost(CarContext context, boolean nativeRotary) {
        this.nativeRotary = nativeRotary;
        carContext = context;
        this.app = context.getApplicationContext();
        inputThread.start();
        input = new Handler(inputThread.getLooper());
    }

    /** The car Maps is told it is shown on. */
    private Parcelable carInfo() {
        try {
            return (Parcelable) Class.forName("com.google.android.gms.car.CarInfo", true, app.getClassLoader())
                    .getConstructor(String.class, String.class, String.class, String.class, int.class, int.class,
                            boolean.class, int.class, String.class, String.class, String.class, String.class,
                            boolean.class, boolean.class, boolean.class, String.class, String.class, int.class)
                    .newInstance("Ungoogled", "Maps", "2024", "ungoogled-maps", 0, 0, false, 0,
                            "", "", "", "", false, false, false, "", "", 0);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "cannot build a CarInfo", e);
            return null;
        }
    }

    /** Maps chooses its focus and zoom widgets when the projection starts. */
    private Parcelable carUiInfo() {
        try {
            // hasRotaryController, b, hasSearchButton, hasTouchpadForUiNavigation, touchpad size (none), hasDpad,
            // touchscreenType, isTouchpadUiAbsolute, touchpadMoveThresholdPx, touchpadMultimoveThresholdPx
            return (Parcelable) Class.forName("com.google.android.gms.car.CarUiInfo", true, app.getClassLoader())
                    .getConstructor(boolean.class, boolean.class, boolean.class, boolean.class, int[].class,
                            boolean.class, int.class, boolean.class, int.class, int.class)
                    .newInstance(nativeRotary, !nativeRotary, false, false, (int[]) null,
                            nativeRotary, nativeRotary ? 0 : 1, false, 0, 0);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "cannot build a CarUiInfo", e);
            return null;
        }
    }

    /** The Surface is there (again), or its size changed. */
    void attach(SurfaceContainer container) {
        Surface surface = container.getSurface();
        if (surface == null || !surface.isValid()) {
            Log.w(TAG, "surface not valid");
            return;
        }
        width = container.getWidth();
        height = container.getHeight();
        dpi = container.getDpi();
        relay.density(dpi > 0 ? dpi / 160f : 1f);
        relay.output(surface);
        scheduleDrawingSpec();
    }

    /**
     * The part of the Surface the host leaves uncovered (its own widgets sit on the rest). Maps' car display is
     * made that size, and drawn there: Maps lays its UI out for what is seen. (Maps leaves the insets of a
     * DrawingSpec to the window, and its car UI does not follow them.)
     */
    void visibleArea(Rect area) {
        visible.set(area);
        if (width > 0) scheduleDrawingSpec();
    }

    void carConfigurationChanged() {
        if (width > 0) scheduleDrawingSpec();
    }

    /** The host reports the Surface, then its visible area, at once: answer both with one spec. */
    private void scheduleDrawingSpec() {
        main.removeCallbacks(sendSpec);
        main.postDelayed(sendSpec, SPEC_DELAY_MS);
    }

    private final Runnable sendSpec = this::sendDrawingSpec;
    private final Runnable focusSearch = this::focusSearchField;

    /** Where Maps' car display sits on the host's Surface: all of it, as on a car (the map goes under the host's cards). */
    private Rect area() {
        return new Rect(0, 0, width, height);
    }

    /** The part of the Surface the host leaves uncovered. */
    private Rect safe() {
        Rect safe = new Rect(0, 0, width, height);
        if (!visible.isEmpty() && !safe.intersect(visible)) safe.set(0, 0, width, height);
        return safe;
    }

    /** ICarProjection: the window's system insets (a Rect of left, top, right, bottom), which Maps lays its UI out in. */
    private static final int SYSTEM_INSETS = 22;
    private final Rect sentInsets = new Rect(-1, -1, -1, -1);

    /** Tells Maps where the host's cards and bars are: it moves its UI out of them, as on a car, without relaunching. */
    private void sendInsets() {
        if (!started || projection == null) return;
        Rect safe = safe();
        Rect insets = new Rect(safe.left, safe.top, width - safe.right, height - safe.bottom);
        if (insets.equals(sentInsets)) return;
        sentInsets.set(insets);
        Log.i(TAG, "insets " + insets);
        transact(SYSTEM_INSETS, data -> writeParcelable(data, insets));
    }

    // Gestures from the host, in Surface coordinates.
    void click(float x, float y) {
        Rect area = area();
        touch.click(x - area.left, y - area.top);
    }

    void scroll(float dx, float dy) {
        if (nativeRotary) {
            if (!Float.isFinite(dx) || !Float.isFinite(dy) || (dx == 0 && dy == 0)) return;
            boolean horizontal = Math.abs(dx) > Math.abs(dy);
            boolean zoom = zoomOpen();
            if (zoom) {
                // The host chooses the pixel distance of a nudge. Send one detent, not one per pixel.
                rotate(horizontal ? (dx > 0 ? 1 : -1) : (dy < 0 ? 1 : -1));
                return;
            }
            if (moveOpen()) {
                moveMap(horizontal ? (dx > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT)
                        : (dy > 0 ? KeyEvent.KEYCODE_DPAD_DOWN : KeyEvent.KEYCODE_DPAD_UP));
                return;
            }
        }
        // A direction press can arrive as a single scroll. Maps needs more than one move to start a drag.
        int steps = panMode ? 3 : 1;
        for (int i = 0; i < steps; i++) touch.scroll(dx / steps, dy / steps);
    }

    // Raw direction keys can focus the zoom slider. Drag inside the map pane instead.
    void moveMap(int direction) {
        if (!moveOpen()) return;
        Rect pane = safe();
        float step = Math.min(pane.width(), pane.height()) / 6f;
        float dx = 0, dy = 0;
        switch (direction) {
            case KeyEvent.KEYCODE_DPAD_LEFT: dx = -step; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: dx = step; break;
            case KeyEvent.KEYCODE_DPAD_UP: dy = -step; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: dy = step; break;
            default: return;
        }
        touch.nudge(pane, dx, dy);
    }

    void panModeChanged(boolean inPanMode) {
        panMode = inPanMode;
        touch.end();
    }

    @SuppressWarnings("deprecation")
    void openNativeControl(boolean move) {
        if (!nativeRotary) return;
        if (zoomOpen() || moveOpen()) {
            key(KeyEvent.KEYCODE_BACK);
            return;
        }
        String id = move ? "map_buttons_view_map_interaction" : "zoom_widget_view";
        View target = control(id);
        if (target == null) return;
        // Leaving touch mode can asynchronously restore Maps' previous selection.
        // Wait for that change before focusing and activating the actual widget.
        target.requestFocusFromTouch();
        target.postDelayed(() -> {
            if (target != control(id) || !target.hasWindowFocus() || zoomOpen() || moveOpen()) return;
            if (target.isInTouchMode()) target.setFocusableInTouchMode(true);
            if (target.requestFocus() && target.getRootView().findFocus() == target) {
                key(KeyEvent.KEYCODE_DPAD_CENTER);
            }
        }, 180);
    }

    void zoom(boolean in) {
        String name = in ? "map_buttons_view_zoom_in" : "map_buttons_view_zoom_out";
        View root = projection == null ? null : MapsViews.root(projection);
        // Maps can hide its zoom controls in split screen while keeping their click handlers.
        View button = MapsViews.findControl(root, name);
        if (button != null && button.isEnabled() && button.performClick()) return;
        activateControl(MapsViews.visibleControl(root, name));
    }

    private boolean sidebarOpen() {
        View zoom = nativeRotary ? control("zoom_widget_view") : null;
        return zoom != null && zoom.getHeight() > zoom.getWidth();
    }

    boolean zoomOpen() {
        return !moveSelected && sidebarOpen();
    }

    boolean moveOpen() {
        return moveSelected && sidebarOpen();
    }

    void scale(float x, float y, float factor) {
        if (nativeRotary && (x < 0 || y < 0) && Float.isFinite(factor) && factor > 0 && factor != 1 && (zoomOpen() || moveOpen())) {
            rotate(factor > 1 ? 1 : -1);
            return;
        }
        Rect area = area();
        if (!Float.isFinite(x) || !Float.isFinite(y) || x < 0 || y < 0) {
            Rect visibleArea = safe();
            x = visibleArea.exactCenterX();
            y = visibleArea.exactCenterY();
        }
        touch.scale(x - area.left, y - area.top, factor);
    }

    private View control(String name) {
        return projection == null ? null : MapsViews.visibleControl(MapsViews.root(projection), name);
    }

    boolean hasControl(String name) {
        return control(name) != null;
    }

    boolean activateControl(String name) {
        return activateControl(control(name));
    }

    private boolean activateControl(View view) {
        if (view == null) return false;
        if (view.performClick()) return true;
        Rect bounds = new Rect();
        if (!view.getGlobalVisibleRect(bounds) || !bounds.intersect(0, 0, specWidth, specHeight)) return false;
        touch.click(bounds.exactCenterX(), bounds.exactCenterY());
        return true;
    }

    void openSearch() {
        main.removeCallbacks(focusSearch);
        if (hasControl(SEARCH_EDITOR) || openSearchPanel()) {
            focusSearchUntil = SystemClock.uptimeMillis() + 1200;
            main.post(focusSearch);
        }
    }

    private boolean openSearchPanel() {
        View root = projection == null ? null : MapsViews.root(projection);
        return activateControl("main_suggested_destinations_search_box")
                || activateControl(MapsViews.compactSearchButton(root))
                || activateControl("nav_search_fab_button")
                || activateControl("car_search_box_contents");
    }

    private void focusSearchField() {
        View field = control(SEARCH_EDITOR);
        if (field != null && keyboard != null) {
            // The controller opens the Android Auto keyboard without tapping the projected field.
            EditorInfo info = new EditorInfo();
            InputConnection connection = field.onCreateInputConnection(info);
            if (connection != null) {
                if (keyboard.show(connection, info, connection::closeConnection)) return;
                connection.closeConnection();
            }
        }
        if (SystemClock.uptimeMillis() < focusSearchUntil) {
            main.postDelayed(focusSearch, 100);
        }
    }

    /** [overlay] is drawn over Maps' car UI; [redraw] shows a change of it. */
    void overlay(FrameRelay.Overlay overlay) {
        relay.overlay(overlay);
    }

    void redraw() {
        relay.redraw();
    }

    private View preview;
    private FrameLayout.LayoutParams originalPreview, splitPreview;
    private int originalLimit, appliedLimit;
    private View previewTitle;
    private LinearLayout.LayoutParams originalTitle, splitTitle;

    private void layoutTitle(View title) {
        if (previewTitle != null && (title != previewTitle || previewTitle.getLayoutParams() != splitTitle)) {
            if (previewTitle.getLayoutParams() == splitTitle) previewTitle.setLayoutParams(originalTitle);
            previewTitle = null;
            originalTitle = splitTitle = null;
        }
        if (title == null || title == previewTitle || !(title.getParent() instanceof LinearLayout)
                || !(title.getLayoutParams() instanceof LinearLayout.LayoutParams)
                || ((LinearLayout) title.getParent()).getOrientation() != LinearLayout.HORIZONTAL) return;
        previewTitle = title;
        originalTitle = (LinearLayout.LayoutParams) title.getLayoutParams();
        splitTitle = new LinearLayout.LayoutParams(originalTitle);
        // Use the remaining row width after Maps measures the disclosure arrow.
        splitTitle.width = 0;
        splitTitle.weight = 1;
        title.setLayoutParams(splitTitle);
    }

    // Maps 26.44 caps menu_frame_view even for an EXACTLY width. Only change
    // that cap while it still belongs to this sheet, never a replacement scene.
    private void previewLimit(int target) {
        try {
            Class<?> type = preview.getClass();
            if (!type.getName().endsWith(".MaxSizeLayout")) return;
            java.lang.reflect.Field limit = type.getDeclaredField("b");
            limit.setAccessible(true);
            int current = limit.getInt(preview);
            if (appliedLimit == 0) {
                if (current <= 0 || current >= target || current != preview.getWidth()) return;
                originalLimit = current;
            } else if (current != appliedLimit) {
                appliedLimit = 0;
                return;
            }
            type.getMethod("setMaxWidth", int.class).invoke(preview, target);
            appliedLimit = target;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Other versions can still use the native width with the new gravity.
        }
    }

    // The compact place sheet is bottom-centred. Its parent already excludes the
    // host's action strips, so lay it out in that frame without adding insets again.
    private void layoutPreview(View root) {
        View menu = nativeRotary && !visible.isEmpty() && visible.width() < width * 0.8f
                ? MapsViews.findControl(root, "menu_frame_view") : null;
        if (menu == null || !menu.isShown() || !(menu.getParent() instanceof FrameLayout)
                || MapsViews.findControl(menu, "place_details_card_scrollable") == null) menu = null;
        if (preview != null && (preview != menu || preview.getLayoutParams() != splitPreview)) {
            if (appliedLimit != 0) previewLimit(originalLimit);
            appliedLimit = 0;
            if (preview.getLayoutParams() == splitPreview) preview.setLayoutParams(originalPreview);
            preview = null;
            originalPreview = splitPreview = null;
        }
        layoutTitle(menu == null ? null : MapsViews.findControl(menu, "place_details_title"));
        if (menu == null || !(menu.getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
        FrameLayout parent = (FrameLayout) menu.getParent();
        if (parent.getWidth() <= 0 || parent.getHeight() <= 0) return;
        if (preview == null) {
            preview = menu;
            originalPreview = (FrameLayout.LayoutParams) menu.getLayoutParams();
            splitPreview = new FrameLayout.LayoutParams(originalPreview);
        }
        float density = dpi > 0 ? dpi / 160f : 1f;
        int gap = Math.round(10 * density);
        int target = Math.min(Math.round(480 * density), Math.round(parent.getWidth() * 0.72f));
        if (menu.getLayoutParams() == splitPreview && splitPreview.width == target) return;
        if (menu.getWidth() > 0 && menu.getWidth() < target && appliedLimit != target) previewLimit(target);
        splitPreview.gravity = Gravity.TOP | Gravity.START;
        splitPreview.setMargins(gap, gap, gap, gap);
        splitPreview.width = target;
        splitPreview.height = FrameLayout.LayoutParams.WRAP_CONTENT;
        menu.setLayoutParams(splitPreview);
    }

    /** Snapshot of the cards in Maps' display coordinates. Main thread. */
    java.util.List<Rect> overlayCards() {
        if (projection == null) return java.util.Collections.emptyList();
        try {
            View root = MapsViews.root(projection);
            layoutPreview(root);
            if (carMicrophone == null || !carMicrophone.isAttachedToWindow() || carMicrophone.getRootView() != root) {
                carMicrophone = MapsViews.carMicrophone(root);
            }
            if (carMicrophone != null && carMicrophone.getVisibility() == View.VISIBLE) {
                carMicrophone.setVisibility(View.GONE);
            }
            return MapsViews.cards(root);
        } catch (RuntimeException e) {
            return java.util.Collections.emptyList();
        }
    }

    void setKeyboard(Keyboard keyboard) {
        this.keyboard = keyboard;
    }

    java.util.List<MapsViews.SearchResult> searchResults(int limit) {
        return MapsViews.searchResults(projection == null ? null : MapsViews.root(projection), limit);
    }

    /** The host can supply the destination before the projection gets its first Surface. */
    void navigate(Intent destination) {
        String scheme = destination.getScheme();
        pendingNavigation = "geo".equals(scheme) || "google.navigation".equals(scheme)
                ? CarVehicle.applyTo(destination) : destination;
        sendPendingNavigation();
    }

    void stopNavigation() {
        // Maps' projected UI handles its usual voice action and clears the active route.
        pendingNavigation = new Intent(Intent.ACTION_VIEW, Uri.parse("geo.action:?act=exit_navigation&notts=1"));
        sendPendingNavigation();
    }

    private void sendPendingNavigation() {
        if (!started || projection == null || pendingNavigation == null) return;
        Intent intent = pendingNavigation;
        pendingNavigation = null;
        transact(NEW_INTENT, data -> writeParcelable(data, intent));
    }

    /**
     * Maps asks for a keyboard with the proxy of a text field's InputConnection. The proxy lives in this process:
     * the InputConnection it wraps is used as it is.
     */
    private void startInput(Parcel data) {
        data.enforceInterface(CALLBACK);
        IBinder proxy = data.readStrongBinder();
        EditorInfo info = data.readInt() != 0 ? EditorInfo.CREATOR.createFromParcel(data) : new EditorInfo();
        InputConnection connection = proxy == null ? null : MapsViews.field(proxy, InputConnection.class);
        IBinder owner = projection;
        main.post(() -> {
            if (owner == null || projection != owner || !started) return;
            inputProjection = owner;
            if (++pendingInputs != 1) return;
            Log.d(TAG, "Maps requested the search keyboard");
            if (connection == null || keyboard == null || !keyboard.show(connection, info, () -> finishInput(owner))) {
                finishInput(owner);
            }
        });
    }

    private void stopInput(Parcel data) {
        data.enforceInterface(CALLBACK);
        IBinder owner = projection;
        main.post(() -> {
            if (owner != null && projection == owner && inputProjection == owner && keyboard != null) keyboard.hide();
        });
    }

    /** Acknowledge the queued requests in Maps so tapping the same editor can start input again. */
    private void finishInput(IBinder owner) {
        if (owner == null || inputProjection != owner) return;
        int count = pendingInputs;
        pendingInputs = 0;
        inputProjection = null;
        if (projection != owner) return;
        for (int i = 0; i < count; i++) transact(INPUT_FINISHED, data -> { });
    }

    /** Where a scroll most likely happens: in a list of Maps' car UI that can scroll, if it is a vertical one. */
    private Rect dragArea(float dx, float dy) {
        if (Math.abs(dy) < Math.abs(dx) || projection == null) return null;
        Rect list = MapsViews.verticalList(MapsViews.root(projection));
        Log.i(TAG, "scroll in " + (list == null ? "the map" : "a list at " + list));
        return list;
    }

    /** Maps waits for touch handling. Keep motion and keys ordered on the input thread. */
    private void sendMotion(MotionEvent event) {
        if (projection == null || !started) return;
        IBinder owner = projection;
        MotionEvent copy = MotionEvent.obtain(event);
        input.post(() -> {
            try {
                if (projection != owner) return;
                transact(MOTION, data -> {
                    data.writeInt(0);
                    writeParcelable(data, copy);
                });
            } finally {
                copy.recycle();
            }
        });
    }

    // The virtual display can still be in touch mode even after INPUT_FOCUS.
    // Do not steal focus from an active editor or a destination list.
    @SuppressWarnings("deprecation")
    boolean focusNativeControl() {
        if (!nativeRotary || !started || projection == null) return false;
        View root = MapsViews.root(projection);
        if (root == null || !root.hasWindowFocus()) return false;
        if (root.findFocus() != null) return true;
        View first = MapsViews.visibleControl(root, "main_suggested_destinations_search_box");
        if (first == null) {
            first = MapsViews.visibleControl(root, "zoom_widget_view");
            // In move mode Maps handles directions itself; focusing the sidebar steals them.
            if (first != null && first.getHeight() > first.getWidth()) return true;
        }
        return first != null && first.requestFocusFromTouch();
    }

    void key(int keyCode) {
        if (!nativeRotary || !started || projection == null) return;
        if (keyCode != KeyEvent.KEYCODE_BACK && !focusNativeControl()) return;
        // Both modes expand the same sidebar. Maps can focus it while moving too.
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER && !sidebarOpen()) {
            View move = control("map_buttons_view_map_interaction");
            moveSelected = move != null && move.hasFocus();
        }
        long time = SystemClock.uptimeMillis();
        IBinder owner = projection;
        input.post(() -> {
            if (projection != owner) return;
            sendKey(time, KeyEvent.ACTION_DOWN, keyCode);
            sendKey(time, KeyEvent.ACTION_UP, keyCode);
        });
    }

    private void sendKey(long time, int action, int keyCode) {
        KeyEvent event = new KeyEvent(time, time, action, keyCode, 0, 0, -1, 0, 0, InputDevice.SOURCE_DPAD);
        transact(KEY, data -> {
            data.writeInt(0);
            writeParcelable(data, event);
        });
    }

    // Maps 26.44 converts mouse VSCROLL to AXIS_SCROLL for its focused rotary widget.
    void rotate(int steps) {
        if (!focusNativeControl()) return;
        MotionEvent.PointerProperties pointer = new MotionEvent.PointerProperties();
        pointer.id = 0;
        MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
        coords.setAxisValue(MotionEvent.AXIS_VSCROLL, steps);
        long time = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(time, time, MotionEvent.ACTION_SCROLL, 1,
                new MotionEvent.PointerProperties[] {pointer}, new MotionEvent.PointerCoords[] {coords},
                0, 0, 1, 1, -1, 0, InputDevice.SOURCE_MOUSE, 0);
        sendMotion(event);
        event.recycle();
    }

    private void sendDrawingSpec() {
        Rect area = area();
        relay.destination(area);
        relay.safe(safe());
        touch.size(area.width(), area.height());
        boolean resized = area.width() != specWidth || area.height() != specHeight;
        // Only the host's Surface or its cards changed: Maps keeps drawing, and moves its UI to the new insets.
        if (started && !resized && projectedDark == carContext.isDarkMode()) {
            sendInsets();
            return;
        }
        specWidth = area.width();
        specHeight = area.height();
        Object spec = drawingSpec(area.width(), area.height(), dpi, relay.input(area.width(), area.height()), new Rect());
        if (spec == null) return;
        run(() -> {
            projectedDark = carContext.isDarkMode();
            Configuration configuration = new Configuration(app.getResources().getConfiguration());
            configuration.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                    | (projectedDark ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
            if (!started) {
                started = true;
                transact(SET_HOST, data -> {
                    data.writeStrongBinder(callback);
                    data.writeStrongBinder(car);
                });
                transact(START_ACTIVITY, data -> {
                    data.writeInt(0);   // display
                    data.writeInt(0);   // region
                    writeParcelable(data, (Parcelable) spec);
                    writeParcelable(data, startIntent());
                    writeParcelable(data, configuration);
                    writeParcelable(data, new Bundle());
                });
                // Started is not shown: the car UI's presentation is shown when the activity resumes.
                transact(RESUME_ACTIVITY, data -> { });
                if (nativeRotary) transact(INPUT_FOCUS, data -> data.writeInt(1));
                sendPendingNavigation();
            } else {
                // When resizing, UPDATE_DRAWING_SPEC moves the car activity's views to a new presentation, where
                // Maps' Compose views find no lifecycle owner (a crash). A configuration change the activity does
                // not handle (every bit set) has Maps relaunch it on a new presentation, as Android does.
                transact(CONFIGURATION_CHANGED, data -> {
                    data.writeInt(0);    // display
                    data.writeInt(resized ? -1 : ActivityInfo.CONFIG_UI_MODE);
                    writeParcelable(data, (Parcelable) spec);
                    writeParcelable(data, configuration);
                });
            }
            // A new window: give it the insets, now and once its views are up.
            sentInsets.set(-1, -1, -1, -1);
            sendInsets();
            main.postDelayed(() -> {
                sentInsets.set(-1, -1, -1, -1);
                sendInsets();
            }, 1000);
        });
    }

    /**
     * The Surface is going away. Maps keeps drawing into the relay, which keeps taking its frames: only the copy to
     * the host stops.
     */
    void detach() {
        relay.output(null);
    }

    void close() {
        layoutPreview(null);
        main.removeCallbacks(sendSpec);
        main.removeCallbacks(focusSearch);
        finishInput(projection);
        touch.end();
        inputThread.quitSafely();
        relay.release();
        if (binding || projection != null) {
            try {
                app.unbindService(this);
            } catch (RuntimeException e) {
                Log.w(TAG, "unbinding the projection service", e);
            }
        }
        binding = false;
        projection = null;
        carMicrophone = null;
        started = false;
        whenConnected = null;
        pendingNavigation = null;
    }

    private void run(Runnable action) {
        if (projection != null) {
            action.run();
            return;
        }
        whenConnected = action;
        if (!binding) {
            binding = true;
            Intent intent = new Intent().setComponent(new ComponentName(app.getPackageName(), SERVICE));
            if (!app.bindService(intent, this, Context.BIND_AUTO_CREATE)) {
                binding = false;
                Log.e(TAG, "cannot bind " + SERVICE);
            }
        }
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        Log.i(TAG, "projection service connected: " + service.getClass().getName());
        projection = service;
        binding = false;
        Runnable action = whenConnected;
        whenConnected = null;
        if (action != null) action.run();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        Log.w(TAG, "projection service disconnected");
        projection = null;
        carMicrophone = null;
        started = false;
        if (inputProjection != null) {
            finishInput(inputProjection);
            if (keyboard != null) keyboard.hide();
        }
    }

    /** What Android Auto starts a projected navigation activity with. */
    private Intent startIntent() {
        return new Intent(Intent.ACTION_MAIN)
                .addCategory("com.google.android.gms.car.category.CATEGORY_PROJECTION")
                .addCategory("com.google.android.gms.car.category.CATEGORY_PROJECTION_NAVIGATION")
                .setComponent(new ComponentName(app.getPackageName(), SERVICE));
    }

    private Object drawingSpec(int width, int height, int dpi, Surface surface, Rect insets) {
        try {
            Constructor<?> constructor = Class.forName(DRAWING_SPEC, true, app.getClassLoader())
                    .getConstructor(int.class, int.class, int.class, Surface.class, Rect.class,
                            int.class, int.class, Bundle.class);
            return constructor.newInstance(width, height, dpi, surface, insets, 0, 0, new Bundle());
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "cannot build a DrawingSpec", e);
            return null;
        }
    }

    private interface Writer {
        void write(Parcel data);
    }

    private void transact(int code, Writer writer) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(PROJECTION);
            writer.write(data);
            boolean handled = projection.transact(code, data, reply, 0);
            Log.i(TAG, "ICarProjection transaction " + code + " handled=" + handled);
        } catch (RemoteException | RuntimeException e) {
            Log.e(TAG, "ICarProjection transaction " + code, e);
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    private static void writeParcelable(Parcel data, Parcelable value) {
        if (value == null) {
            data.writeInt(0);
            return;
        }
        data.writeInt(1);
        value.writeToParcel(data, 0);
    }

    private interface Reader {
        void read(Parcel data);
    }

    /** A binder that logs what Maps asks of the host and answers with nothing. */
    private static final class Stub extends Binder {
        private final String name;
        private final SparseArray<Writer> answers = new SparseArray<>();
        private final SparseArray<Reader> readers = new SparseArray<>();

        Stub(String name) {
            this.name = name;
        }

        /** Transaction [code] is read by [reader] (from the interface token on). */
        Stub on(int code, Reader reader) {
            readers.put(code, reader);
            return this;
        }

        /** Transaction [code] is answered with [binder] (an interface the host hands out). */
        Stub answer(int code, IBinder binder) {
            return answer(code, reply -> reply.writeStrongBinder(binder));
        }

        /** Transaction [code] is answered with what [writer] puts in the reply. */
        Stub answer(int code, Writer writer) {
            answers.put(code, writer);
            return this;
        }

        @Override
        protected boolean onTransact(int code, @NonNull Parcel data, Parcel reply, int flags) {
            Reader reader = readers.get(code);
            if (reader != null) {
                try {
                    reader.read(data);
                } catch (RuntimeException e) {
                    Log.e(TAG, name + " transaction " + code, e);
                }
            }
            if (reply != null) {
                reply.writeNoException();
                Writer writer = answers.get(code);
                if (writer != null) writer.write(reply);
            }
            return true;
        }
    }
}
