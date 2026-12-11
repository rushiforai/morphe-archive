// Ported from Dutch App Patches' native Android Auto navigation (JohninNL, GPLv3), as fixed for
// Maps 26.44 in shuili1013/Maps-AA-AnyMode-Morphe and shipped in Homie-7/AA_Max (GPLv3).
package app.danielthemaniel.patches.googlemaps.extension.car;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.hardware.display.VirtualDisplay;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Runs the patched app's original Android Auto activity on the host's surface. */
public final class ProjectionRenderer {
    private static final String ORIGINAL = "com.google.android.apps.gmm.car.GmmCarProjectionService";
    private static final String PROJECTION = "com.google.android.gms.car.ICarProjection";
    private static final String CAR = "com.google.android.gms.car.ICar";
    private static final String DISPLAY_MANAGER = "com.google.android.gms.car.display.manager.ICarDisplayManager";
    private static final String DISPLAY = "com.google.android.gms.car.display.manager.ICarDisplay";
    private static final String CALLBACK = "com.google.android.gms.car.ICarProjectionCallback";
    private static final NativeUiStateStore UI_STATES = new NativeUiStateStore(6);
    private final NativeUiStateStore.Lease uiStateLease;
    private Bundle initialUiState;
    private final Service service;
    private final Consumer<Throwable> onFailure;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final HostBinder car = new HostBinder(CAR);
    private final HostBinder callback = new HostBinder(CALLBACK);
    private Object controller;
    private Intent intent;
    private Configuration configuration;
    private Surface surface;
    private int width, height, dpi;
    private final Rect visibleBounds=new Rect(), stableBounds=new Rect();
    private int nativeWidth, nativeHeight, nativeDpi;
    private boolean bound, created, resumed, closed, failed;
    private volatile boolean keyboardRequested;
    private KeyboardListener keyboardListener;
    private NativeControls controls;
    private Runnable controlsChanged = () -> {};
    private java.util.function.BiConsumer<CharSequence,Integer> toast=(text,duration)->{};
    private Rect visibleArea, stableArea, appliedInsets;
    private long downTime;
    private float touchX, touchY;
    private boolean tapPending;
    private int moves, dumps;
    private long lastDump, lastScaleLog;
    private final Runnable endScroll = () -> guard(this::finishTouch);
    /**
     * A two-finger gesture in progress. The host reports a pinch as a stream of small scale steps;
     * the fingers stay down across them (and follow two-finger drags) until the stream stops.
     */
    private boolean pinching;
    private float pinchX, pinchY, pinchRadius;
    private final Runnable bindTimeout = () -> fail(new IllegalStateException("Maps' native car service did not connect"));
    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            if (closed) return;
            main.removeCallbacks(bindTimeout);
            guard(() -> {
                if (!PROJECTION.equals(binder.getInterfaceDescriptor())) throw new IllegalStateException("Maps projection protocol changed");
                Object reference = field(binder, MapsAbi.n("bepc.a"));
                if (!(reference instanceof WeakReference)) throw new IllegalStateException("Maps native service must run in the adapter process");
                controller = ((WeakReference<?>) reference).get();
                if (controller == null) throw new IllegalStateException("Maps native projection controller is unavailable");
                // This private connection is entirely inside Maps. The exported adapter validates
                // the external host first; the original service remains restricted to our own UID.
                controller.getClass().getField(MapsAbi.n("besr.H")).setInt(controller, Process.myUid());
                Parcel request = Parcel.obtain(), reply = Parcel.obtain();
                try {
                    request.writeInterfaceToken(PROJECTION);
                    request.writeStrongBinder(callback);
                    request.writeStrongBinder(car);
                    if (!binder.transact(1, request, reply, 0)) throw new RemoteException("Maps native initialization is unavailable");
                    reply.readException();
                } finally { reply.recycle(); request.recycle(); }
                showSurface();
            });
        }
        @Override public void onServiceDisconnected(ComponentName name) { fail(new IllegalStateException("Maps' native car service disconnected")); }
        @Override public void onBindingDied(ComponentName name) { fail(new IllegalStateException("Maps' native car service died")); }
        @Override public void onNullBinding(ComponentName name) { fail(new IllegalStateException("Maps refused its native car connection")); }
    };

    public ProjectionRenderer(Service service, Consumer<Throwable> onFailure) {
        this(service, Process.myUid(), onFailure);
    }
    public ProjectionRenderer(Service service, int hostUid, Consumer<Throwable> onFailure) {
        this.service = service;
        this.onFailure = onFailure;
        uiStateLease = UI_STATES.acquire(hostUid);
        initialUiState = uiStateLease.restored;
    }

    /** The car host supplies its keyboard; the original Maps editor owns query handling. */
    public interface KeyboardListener {
        void show(IBinder connection, EditorInfo editor);
        void hide();
    }

    public void setKeyboardListener(KeyboardListener listener) { keyboardListener = listener; }
    void setControlsChangedListener(Runnable listener) { controlsChanged = listener; }
    void setToastListener(java.util.function.BiConsumer<CharSequence,Integer> listener){toast=listener;}
    List<NativeControls.Control> controls() throws Exception {
        attachControls();
        return controls == null ? Collections.emptyList() : controls.snapshot();
    }
    String controlsTitle() { return controls == null ? "More controls" : controls.moreTitle(); }
    void performControl(NativeControls.Control control) throws Exception {
        attachControls();
        if (controls == null) throw new SecurityException("Maps controls are unavailable");
        controls.invoke(control);
    }
    private void attachControls() throws Exception {
        View view = decor();
        if (controls != null && !controls.owns(view)) { controls.close(); controls = null; }
        if (controls == null && view instanceof ViewGroup) controls = new NativeControls((ViewGroup) view, () -> controlsChanged.run());
    }

    public void create(Intent value, Configuration config) {
        guard(() -> {
            intent = nativeIntent(value);
            LocalCarUiSession.attach(this,next->main.post(()->newIntent(next)),(text,duration)->main.post(()->{if(!closed&&!failed)toast.accept(text,duration);}));
            configuration = config == null ? new Configuration(service.getResources().getConfiguration()) : new Configuration(config);
            if (!bound) {
                bound = service.bindService(new Intent(Intent.ACTION_MAIN).setComponent(originalComponent()), connection, Context.BIND_AUTO_CREATE);
                if (!bound) throw new IllegalStateException("Cannot bind Maps' original Android Auto service");
                main.postDelayed(bindTimeout, 15000);
            }
        });
    }
    public void start() {}
    public void resume() { DebugLog.log("resume"); resumed = true; guard(() -> { if (created) lifecycle(5); telemetrySession(true); telemetrySurface(decor()); }); }
    public void pause() { DebugLog.log("pause"); resumed = false; guard(() -> { telemetrySession(false); finishTouch(); if (created) lifecycle(3); }); }
    public void stop() { DebugLog.log("stop"); resumed = false; guard(() -> { telemetrySession(false); finishTouch(); if (created) lifecycle(2); }); }
    public void close() {
        if (closed) return;
        closed = true;
        LocalCarUiSession.detach(this);
        telemetrySession(false);
        main.removeCallbacks(bindTimeout);
        main.removeCallbacks(endScroll);
        if (controls != null) { controls.close(); controls = null; }
        try { destroySurface(); } catch (Exception error) { Log.w("MapsNativeCar", "Native car cleanup failed", error); }
        if (bound) {
            try { service.unbindService(connection); } catch (IllegalArgumentException ignored) {}
        }
        bound = false;
        controller = null;
        keyboardListener = null;
        controlsChanged = () -> {};
        visibleArea = stableArea = appliedInsets = null;
    }
    public void newIntent(Intent value) {
        DebugLog.log("new intent action=" + (value == null ? null : value.getAction()) + " scheme=" + (value == null || value.getData() == null ? null : value.getData().getScheme()));
        guard(() -> {
            intent = nativeIntent(value);
            if (created) call(field(controller, MapsAbi.n("besr.J")), MapsAbi.n("beno.C"), new Class<?>[]{Intent.class}, intent);
        });
    }
    public void configurationChanged(Configuration value) {
        if (value == null) return;
        configuration = created ? canvasConfiguration(value,nativeWidth,nativeHeight,nativeDpi) : new Configuration(value);
        guard(() -> {
            if (created) {
                controller.getClass().getField(MapsAbi.n("besr.o")).set(controller, configuration);
                call(controller, MapsAbi.n("besr.v"), new Class<?>[0]);
                call(controller, MapsAbi.n("besr.t"), new Class<?>[]{android.content.res.Resources.class}, service.getResources());
                Object activity = field(controller, MapsAbi.n("besr.J"));
                if (activity != null) call(activity, MapsAbi.n("lus.b"), new Class<?>[]{Configuration.class}, configuration);
                attachControls();
            }
        });
    }
    public void surfaceAvailable(Surface value, int w, int h, int density) {
        guard(() -> {
            if (value == null || !value.isValid() || w <= 0 || h <= 0 || density <= 0) throw new IllegalArgumentException("Invalid car surface");
            // A host can replace/hide its surface just to display its keyboard. The Maps
            // activity and native editor must survive that target change.
            boolean sameCanvas = nativeWidth == w && nativeHeight == h && nativeDpi == density;
            DebugLog.log("surface " + w + "x" + h + "@" + density + " created=" + created + " sameCanvas=" + sameCanvas);
            if (surface != null && surface != value) detachSurface();
            surface = value; width = w; height = h; dpi = density;
            if (created && !sameCanvas) resizeCanvas(w, h, density);
            showSurface();
        });
    }
    public void surfaceDestroyed() { guard(this::detachSurface); }
    public void visibleArea(Rect area) { DebugLog.log("visible area " + area); guard(() -> { visibleArea = area == null ? null : new Rect(area); visibleBounds.set(area == null ? new Rect() : area); applyAreas(); if (resumed) telemetrySurface(decor()); }); }
    public void stableArea(Rect area) { DebugLog.log("stable area " + area); guard(() -> { stableArea = area == null ? null : new Rect(area); stableBounds.set(area == null ? new Rect() : area); applyAreas(); if (resumed) telemetrySurface(decor()); }); }
    private Rect insets(int w, int h) {
        Rect canvas = new Rect(0, 0, w, h), safe = visibleArea == null ? null : new Rect(visibleArea);
        if (safe == null || safe.isEmpty() || !safe.intersect(canvas)) safe = stableArea == null ? null : new Rect(stableArea);
        if (safe == null || safe.isEmpty() || !safe.intersect(canvas)) return new Rect();
        return new Rect(safe.left, safe.top, w - safe.right, h - safe.bottom);
    }
    private void applyAreas() throws Exception {
        if (!created || controller == null) return;
        Rect insets = insets(nativeWidth, nativeHeight);
        if (insets.equals(appliedInsets)) return;
        Object presentation = field(controller, MapsAbi.n("besr.k"));
        if (presentation == null) return;
        ((Rect) controller.getClass().getField(MapsAbi.n("besr.v")).get(controller)).set(insets);
        call(presentation, MapsAbi.n("bete.A"), new Class<?>[]{Rect.class}, insets);
        if (surface != null && surface.isValid()) controller.getClass().getField(MapsAbi.n("besr.C")).set(controller, drawing(nativeWidth, nativeHeight, nativeDpi));
        appliedInsets = new Rect(insets);
        DebugLog.log("insets applied " + insets.toShortString() + " canvas=" + nativeWidth + "x" + nativeHeight);
    }
    static Rect warningViewport(int width,int height,Rect visible,Rect stable){
        Rect result=new Rect(0,0,Math.max(0,width),Math.max(0,height));
        // Empty callbacks mean unknown, not a promise that host chrome leaves the
        // full surface unobscured. Keep drawing the map, but withhold its overlay.
        boolean known=false;
        for(Rect area:new Rect[]{visible,stable}){
            if(area==null||area.isEmpty())continue;
            known=true;
            if(!result.intersect(area)){result.setEmpty();return result;}
        }
        if(!known)result.setEmpty();
        return result;
    }

    private void resizeCanvas(int w,int h,int density) throws Exception {
        finishTouch();
        Object holder=field(field(controller,MapsAbi.n("besr.k")),MapsAbi.n("bete.j"));
        Object target=field(holder,MapsAbi.n("besz.b"));
        if(!(target instanceof VirtualDisplay))throw new IllegalStateException("Maps virtual display ABI changed");
        // Resize the existing display/window, including while a host keyboard is
        // open. Recreating the activity would invalidate its native editor.
        controller.getClass().getField(MapsAbi.n("besr.C")).set(controller,drawing(w,h,density));
        ((VirtualDisplay)target).resize(w,h,density);
        nativeWidth=w;nativeHeight=h;nativeDpi=density;
        Configuration updated=canvasConfiguration(configuration,w,h,density);
        configurationChanged(updated);
        appliedInsets=null;
    }

    static Configuration canvasConfiguration(Configuration previous,int w,int h,int density){
        // CAL hosts may pass their phone Activity configuration. A full copy
        // carries its hidden WindowConfiguration bounds into the car display
        // (for example 1080px inside a 1280px Surface). Carry only public policy
        // and input values; the real car Surface owns all display geometry.
        Configuration value=new Configuration();
        value.setLocales(previous.getLocales());
        value.fontScale=previous.fontScale>0?previous.fontScale:1;
        value.uiMode=previous.uiMode;value.touchscreen=previous.touchscreen;
        value.navigation=previous.navigation;value.navigationHidden=previous.navigationHidden;
        value.keyboard=previous.keyboard;value.keyboardHidden=previous.keyboardHidden;value.hardKeyboardHidden=previous.hardKeyboardHidden;
        value.mcc=previous.mcc;value.mnc=previous.mnc;
        value.densityDpi=density;
        value.screenWidthDp=Math.round(w*160f/density);
        value.screenHeightDp=Math.round(h*160f/density);
        value.smallestScreenWidthDp=Math.min(value.screenWidthDp,value.screenHeightDp);
        value.orientation=w>=h?Configuration.ORIENTATION_LANDSCAPE:Configuration.ORIENTATION_PORTRAIT;
        return value;
    }
    public void back() {
        DebugLog.log("back");
        guard(() -> {
            finishTouch();
            View view = decor();
            if (view != null) {
                view.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
                view.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK));
            }
        });
    }
    public void click(float x, float y) {
        guard(() -> {
            finishTouch();
            View root = decor();
            String target = root == null ? "no window" : hit(root, x, y);
            downTime = SystemClock.uptimeMillis();
            touchX = x; touchY = y;
            boolean handled = touch(MotionEvent.ACTION_DOWN, x, y);
            // A zero-length tap is something no finger produces. Hold it for a moment, as the
            // views were built for, and release through the same path a drag uses.
            tapPending = true;
            main.postDelayed(endScroll, 40);
            DebugLog.log("click " + Math.round(x) + "," + Math.round(y) + " handled=" + handled + " " + target);
            dumpViews("click", false);
            main.postDelayed(() -> guard(() -> dumpViews("after click", true)), 800);
        });
    }
    public void endGesture() { guard(this::finishTouch); }
    public void scroll(float distanceX, float distanceY) {
        guard(() -> {
            if (pinching) { // two-finger drag: move both fingers together
                pinchX = Math.max(pinchRadius + 1, Math.min(width - pinchRadius - 1, pinchX - distanceX));
                pinchY = Math.max(1, Math.min(height - 1, pinchY - distanceY));
                twoPointers(MotionEvent.ACTION_MOVE, pinchX, pinchY, pinchRadius, 2);
                main.removeCallbacks(endScroll);
                main.postDelayed(endScroll, 150);
                return;
            }
            if (tapPending) finishTouch();
            if (downTime == 0) {
                // The host reports how far a drag moved, never where it is. Start it in the part
                // of the surface the host leaves uncovered, or, for an up/down drag while a Maps
                // list is open (settings, results), on that list so it scrolls instead of the map.
                Rect area = usable();
                float startX = area.isEmpty() ? width / 2f : area.exactCenterX(), startY = area.isEmpty() ? height / 2f : area.exactCenterY();
                View root = decor();
                View list = root != null && Math.abs(distanceY) >= Math.abs(distanceX) ? scrollable(root) : null;
                if (list != null) {
                    int[] at = new int[2]; list.getLocationInWindow(at);
                    startX = at[0] + list.getWidth() / 2f; startY = at[1] + list.getHeight() / 2f;
                }
                downTime = SystemClock.uptimeMillis();
                touchX = startX; touchY = startY; moves = 0;
                touch(MotionEvent.ACTION_DOWN, touchX, touchY);
                DebugLog.log("drag start " + Math.round(startX) + "," + Math.round(startY) + " on " + (list == null ? "map" : label(list)) + " usable=" + area.toShortString());
            }
            moves++;
            touchX = Math.max(1, Math.min(width - 1, touchX - distanceX));
            touchY = Math.max(1, Math.min(height - 1, touchY - distanceY));
            touch(MotionEvent.ACTION_MOVE, touchX, touchY);
            main.removeCallbacks(endScroll);
            main.postDelayed(endScroll, 100);
        });
    }
    public void fling(float velocityX, float velocityY) {
        scroll(-velocityX / 15f, -velocityY / 15f);
        guard(this::finishTouch);
    }
    public void scale(float hostFocusX, float hostFocusY, float factor) {
        guard(() -> {
            if (!Float.isFinite(factor) || factor <= 0) return;
            // The host reports a negative focus when it has none (zoom from a button or a knob).
            // Pinching around an off-screen point does nothing, so use the uncovered centre.
            Rect area = usable();
            boolean known = hostFocusX >= 0 && hostFocusY >= 0 && hostFocusX <= width && hostFocusY <= height;
            float focusX = known ? hostFocusX : area.isEmpty() ? width / 2f : area.exactCenterX();
            float focusY = known ? hostFocusY : area.isEmpty() ? height / 2f : area.exactCenterY();
            long logged = SystemClock.uptimeMillis();
            if (logged - lastScaleLog > 500) { lastScaleLog = logged; DebugLog.log("scale " + factor + " at " + Math.round(focusX) + "," + Math.round(focusY)); }
            float smallest = Math.min(width, height) / 16f, largest = Math.min(width, height) / 2f - 2;
            if (!pinching) {
                // Put two fingers down and keep them there for the rest of the gesture. A separate
                // down-spread-up per step reads to Maps as a two-finger tap, which zooms out.
                finishTouch();
                pinching = true;
                pinchX = focusX; pinchY = focusY;
                pinchRadius = Math.min(width, height) / 6f;
                // Zooming far out from the start would collapse the fingers: start them wider.
                if (factor < 1) pinchRadius = Math.min(largest, pinchRadius * 1.5f);
                downTime = SystemClock.uptimeMillis();
                twoPointers(MotionEvent.ACTION_DOWN, pinchX, pinchY, pinchRadius, 1);
                twoPointers(MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT), pinchX, pinchY, pinchRadius, 2);
            }
            if (known) { pinchX = focusX; pinchY = focusY; }
            float next = pinchRadius * factor;
            if (next < smallest || next > largest) {
                // The fingers would meet or leave the screen: lift them (cancelled, so no tap or
                // fling) and put them down again in the middle of the range, then carry on.
                cancelPinch();
                pinching = true;
                pinchRadius = (smallest + largest) / 2f / (factor > 1 ? factor : 1);
                downTime = SystemClock.uptimeMillis();
                twoPointers(MotionEvent.ACTION_DOWN, pinchX, pinchY, pinchRadius, 1);
                twoPointers(MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT), pinchX, pinchY, pinchRadius, 2);
                next = Math.max(smallest, Math.min(largest, pinchRadius * factor));
            }
            pinchRadius = next;
            pinchX = Math.max(pinchRadius + 1, Math.min(width - pinchRadius - 1, pinchX));
            twoPointers(MotionEvent.ACTION_MOVE, pinchX, pinchY, pinchRadius, 2);
            main.removeCallbacks(endScroll);
            main.postDelayed(endScroll, 150); // the host sends no "pinch ended": stop when the steps do
        });
    }

    /** Ends a pinch with ACTION_CANCEL: the zoom it made stays, but Maps sees no tap and no fling. */
    private void cancelPinch() throws Exception {
        if (!pinching) return;
        pinching = false;
        twoPointers(MotionEvent.ACTION_CANCEL, pinchX, pinchY, pinchRadius, 2);
        downTime = 0;
    }

    private ComponentName originalComponent() { return new ComponentName(service.getPackageName(), ORIGINAL); }
    private Intent nativeIntent(Intent value) {
        Intent result = value == null ? new Intent(Intent.ACTION_MAIN) : new Intent(value);
        if ("androidx.car.app.action.NAVIGATE".equals(result.getAction())) result.setAction(Intent.ACTION_VIEW);
        return result.setComponent(originalComponent()).setPackage(service.getPackageName());
    }
    private void showSurface() throws Exception {
        if (controller == null || surface == null || !surface.isValid() || intent == null) return;
        if (created) {
            Object holder = field(field(controller,MapsAbi.n("besr.k")),MapsAbi.n("bete.j"));
            call(holder, MapsAbi.n("besz.f"), new Class<?>[]{Surface.class}, surface);
            controller.getClass().getField(MapsAbi.n("besr.C")).set(controller, drawing(nativeWidth, nativeHeight, nativeDpi));
            applyAreas();
            attachControls();
            if(resumed)telemetrySurface(decor());
            return;
        }
        Object drawing = drawing(width, height, dpi);
        configuration=canvasConfiguration(configuration,width,height,dpi);
        Object display = type("com.google.android.gms.car.display.CarDisplayId").getConstructor(int.class).newInstance(0);
        Object region = type("com.google.android.gms.car.display.CarRegionId").getConstructor(int.class, display.getClass()).newInstance(0, display);
        Bundle state = restoredUiState();
        call(controller, MapsAbi.n("besr.o"), new Class<?>[]{region.getClass(), drawing.getClass(), Intent.class, Configuration.class, Bundle.class}, region, drawing, intent, configuration, state);
        initialUiState = null;
        nativeWidth = width; nativeHeight = height; nativeDpi = dpi;
        created = true;
        DebugLog.log("Maps car UI created " + width + "x" + height + "@" + dpi + " config=" + configuration);
        appliedInsets = null; applyAreas();
        attachControls();
        main.postDelayed(() -> guard(() -> dumpViews("start", true)), 4000);
        if (resumed) { lifecycle(5); telemetrySession(true); telemetrySurface(decor()); }
    }
    Bundle restoredUiState() {
        // Maps' IntentRouter treats every non-null Bundle as restoration and
        // skips initial-intent routing. An empty Bundle is not a fresh session.
        Bundle state = initialUiState == null ? null : initialUiState.deepCopy();
        if (state != null) state.setClassLoader(service.getClassLoader());
        return state;
    }
    private Object drawing(int w, int h, int density) throws Exception {
        return type("com.google.android.gms.car.DrawingSpec").getConstructor(int.class, int.class, int.class, Surface.class, Rect.class, int.class, int.class, Bundle.class)
                .newInstance(w, h, density, surface, insets(w, h), 0, 0, new Bundle());
    }
    private void lifecycle(int state) throws Exception { call(controller, MapsAbi.n("besr.m"), new Class<?>[]{int.class, boolean.class}, state, false); }
    private void detachSurface() throws Exception {
        telemetrySurface(null);
        finishTouch();
        if (controller != null && created) {
            // Maps' original VirtualDisplay holder can change its output without destroying
            // the Presentation/window. Destroying it here invalidates IProxyInputConnection.
            Object holder = field(field(controller,MapsAbi.n("besr.k")),MapsAbi.n("bete.j"));
            call(holder, MapsAbi.n("besz.f"), new Class<?>[]{Surface.class}, new Object[]{null});
        }
        if (surface != null) surface.release();
        surface = null;
    }
    private void destroySurface() throws Exception {
        telemetrySurface(null);
        finishTouch();
        if (controls != null) { controls.close(); controls = null; }
        if (controller != null && created) {
            // The native STOP transition saves J.e(Bundle) into n. Pull it before
            // DESTROY clears native fields; its Binder callback may arrive later.
            lifecycle(2);
            UI_STATES.save(uiStateLease, (Bundle) field(controller, MapsAbi.n("besr.n")));
            lifecycle(0);
            call(controller, MapsAbi.n("besr.k"), new Class<?>[0]);
        }
        created = false;
        nativeWidth = nativeHeight = nativeDpi = 0;
        keyboardRequested = false;
        appliedInsets = null;
        if (surface != null) surface.release();
        surface = null;
    }
    private Class<?> telemetryType() throws ClassNotFoundException {return Class.forName("org.ungoogled.ui.ExternalTelemetry",true,service.getClassLoader());}
    private void telemetrySession(boolean active) {
        try {telemetryType().getMethod("carSession",Context.class,Object.class,boolean.class).invoke(null,service,this,active);}
        catch(ClassNotFoundException absent) { /* The warning patch is optional. */ }
        catch(ReflectiveOperationException|RuntimeException error){Log.w("MapsNativeCar","Warning car lifecycle unavailable",error);}
    }
    private void telemetrySurface(View root) {
        // Pokémon GO auto-catcher box (shows only once the Go Plus stats patch's listener has a session).
        app.danielthemaniel.patches.googlemaps.extension.GoPlusOverlay.carSurface(
            root instanceof android.view.ViewGroup ? (android.view.ViewGroup) root : null,
            warningViewport(width, height, visibleBounds, stableBounds));
        try {telemetryType().getMethod("carSurface",Object.class,android.view.ViewGroup.class,Rect.class).invoke(null,this,root instanceof android.view.ViewGroup?root:null,warningViewport(width,height,visibleBounds,stableBounds));}
        catch(ClassNotFoundException absent) { /* The warning patch is optional. */ }
        catch(ReflectiveOperationException|RuntimeException error){Log.w("MapsNativeCar","Warning car surface unavailable",error);}
    }
    private View decor() throws Exception {
        if (!created || controller == null) return null;
        Object presentation = field(controller, MapsAbi.n("besr.k"));
        if (presentation == null) return null;
        Method method = presentation.getClass().getMethod(MapsAbi.n("bete.f"));
        Window window = (Window) method.invoke(presentation);
        return window == null ? null : window.getDecorView();
    }
    private void finishTouch() throws Exception {
        main.removeCallbacks(endScroll);
        if (pinching) { cancelPinch(); tapPending = false; return; }
        if (downTime != 0) {
            boolean handled = touch(MotionEvent.ACTION_UP, touchX, touchY); downTime = 0;
            DebugLog.log((tapPending ? "tap released handled=" : "drag end moves=" + moves + " handled=") + handled);
        }
        tapPending = false;
    }
    private boolean touch(int action, float x, float y) throws Exception {
        View view = decor();
        if (view == null) return false;
        MotionEvent event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0);
        event.setSource(0x1002);
        try { return view.dispatchTouchEvent(event); } finally { event.recycle(); }
    }
    /** The part of the canvas the host says its own chrome does not cover. */
    private Rect usable() {
        Rect canvas = new Rect(0, 0, width, height);
        for (Rect area : new Rect[]{visibleArea, stableArea}) {
            if (area == null || area.isEmpty()) continue;
            Rect safe = new Rect(area);
            if (safe.intersect(canvas)) return safe;
        }
        return new Rect();
    }
    /** Frontmost Maps list on screen that can scroll up or down. The map itself never reports that. */
    private View scrollable(View view) {
        if (view.getVisibility() != View.VISIBLE || view.getWidth() <= 0 || view.getHeight() <= 0) return null;
        if (view instanceof ViewGroup) for (int i = ((ViewGroup) view).getChildCount() - 1; i >= 0; i--) {
            View found = scrollable(((ViewGroup) view).getChildAt(i));
            if (found != null) return found;
        }
        if (!(view.canScrollVertically(1) || view.canScrollVertically(-1)) || view.getHeight() < 96 * nativeDpi / 160 || view.getAlpha() < 0.5f) return null;
        // Only a list that is really on screen: laid out inside the canvas and not clipped away.
        Rect seen = new Rect();
        return view.getGlobalVisibleRect(seen) && seen.height() >= 96 * nativeDpi / 160 && seen.intersect(0, 0, nativeWidth, nativeHeight) ? view : null;
    }
    private static String label(View view) {
        int[] at = new int[2]; view.getLocationInWindow(at);
        String name = NativeControls.name(view);
        return (name == null ? "?" : name) + ":" + view.getClass().getSimpleName() + "[" + at[0] + "," + at[1] + " " + view.getWidth() + "x" + view.getHeight() + "]"
                + (view.isEnabled() ? "" : " disabled") + (view.isFocusableInTouchMode() ? " focusInTouch" : "") + (view.isFocused() ? " focused" : "");
    }
    /** What a tap at this point lands on: the deepest view, and the nearest one that takes clicks. */
    private static String hit(View root, float x, float y) {
        StringBuilder path = new StringBuilder();
        View node = root, clickable = null;
        int[] at = new int[2];
        while (true) {
            if (node.isClickable() || node.hasOnClickListeners()) clickable = node;
            View next = null;
            if (node instanceof ViewGroup) for (int i = ((ViewGroup) node).getChildCount() - 1; i >= 0; i--) {
                View child = ((ViewGroup) node).getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                child.getLocationInWindow(at);
                if (x >= at[0] && x < at[0] + child.getWidth() && y >= at[1] && y < at[1] + child.getHeight()) { next = child; break; }
            }
            if (next == null) break;
            node = next;
            String name = NativeControls.name(node);
            if (name != null) path.append('/').append(name);
        }
        return "leaf=" + label(node) + " takes clicks=" + (clickable == null ? "nothing" : label(clickable)) + " path=" + path;
    }
    private void dumpViews(String reason, boolean force) throws Exception {
        long now = SystemClock.uptimeMillis();
        if (dumps >= 40 || (!force && lastDump != 0 && now - lastDump < 4000)) return;
        View root = decor();
        if (root == null) return;
        lastDump = now; dumps++;
        StringBuilder text = new StringBuilder("views (" + reason + ") canvas=" + nativeWidth + "x" + nativeHeight + "@" + nativeDpi
                + " surface=" + width + "x" + height + "@" + dpi + " visible=" + visibleBounds.toShortString() + " stable=" + stableBounds.toShortString());
        dump(root, text, new int[1], new int[2]);
        DebugLog.log(text.toString());
    }
    private static void dump(View view, StringBuilder text, int[] count, int[] at) {
        if (count[0] >= 500 || view.getVisibility() == View.GONE) return;
        String name = NativeControls.name(view);
        boolean click = view.isClickable() || view.hasOnClickListeners(), scroll = view.canScrollVertically(1) || view.canScrollVertically(-1);
        if (name != null || click || scroll) {
            view.getLocationInWindow(at); count[0]++;
            text.append("\n  ").append(name == null ? "?" : name).append(' ').append(view.getClass().getSimpleName())
                    .append(" [").append(at[0]).append(',').append(at[1]).append(' ').append(view.getWidth()).append('x').append(view.getHeight()).append(']')
                    .append(view.isShown() ? " shown" : " hidden").append(click ? " click" : "").append(scroll ? " scroll" : "").append(view.isEnabled() ? "" : " disabled");
        }
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) dump(((ViewGroup) view).getChildAt(i), text, count, at);
    }
    private void twoPointers(int action, float x, float y, float radius, int count) throws Exception {
        View view = decor();
        if (view == null) return;
        MotionEvent.PointerProperties[] properties = new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] coordinates = new MotionEvent.PointerCoords[count];
        for (int i = 0; i < count; i++) {
            properties[i] = new MotionEvent.PointerProperties(); properties[i].id = i; properties[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
            coordinates[i] = new MotionEvent.PointerCoords(); coordinates[i].x = x + (i == 0 ? -radius : radius); coordinates[i].y = y; coordinates[i].pressure = 1; coordinates[i].size = 1;
        }
        MotionEvent event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, count, properties, coordinates, 0, 0, 1, 1, 0, 0, 0x1002, 0);
        try { view.dispatchTouchEvent(event); } finally { event.recycle(); }
    }
    private Class<?> type(String name) throws ClassNotFoundException { return service.getClassLoader().loadClass(name); }
    private static Object field(Object target, String name) throws Exception {
        Field member = target.getClass().getDeclaredField(name); member.setAccessible(true); return member.get(target);
    }
    private static Object call(Object target, String name, Class<?>[] parameters, Object... values) throws Exception {
        try { return target.getClass().getMethod(name, parameters).invoke(target, values); }
        catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw error;
        }
    }
    private interface Work { void run() throws Exception; }
    private void guard(Work work) {
        if (closed || failed) return;
        try { work.run(); } catch (Exception error) { fail(error); }
    }
    private void fail(Throwable error) {
        if (closed || failed) return;
        failed = true;
        DebugLog.log("renderer failed", error);
        onFailure.accept(error);
    }
    private Parcelable ui() throws Exception {
        return (Parcelable) type("com.google.android.gms.car.CarUiInfo").getConstructor(boolean.class, boolean.class, boolean.class, boolean.class, int[].class, boolean.class, int.class, boolean.class, int.class, int.class)
                .newInstance(false, true, false, false, null, false, 1, false, 0, 0);
    }

    /** Minimum native host services. No speed, gear, fuel or driving-state samples are invented. */
    private final class HostBinder extends Binder {
        private final String descriptor;
        HostBinder(String descriptor) { this.descriptor = descriptor; attachInterface(null, descriptor); }
        @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == INTERFACE_TRANSACTION) { reply.writeString(descriptor); return true; }
            data.enforceInterface(descriptor);
            if (Binder.getCallingUid() != Process.myUid()) throw new SecurityException("Maps internal projection only");
            try {
                if (CAR.equals(descriptor)) {
                    switch (code) {
                        case 5: case 6: data.readStrongBinder(); reply.writeNoException(); return true;
                        case 55:
                            data.readString(); data.createStringArrayList(); reply.writeNoException(); reply.writeStringList(new ArrayList<String>()); return true;
                        case 19: case 71:
                            data.readString(); int bool = data.readInt(); reply.writeNoException(); reply.writeInt(bool); return true;
                        case 68:
                            data.readString(); int value = data.readInt(); reply.writeNoException(); reply.writeInt(value); return true;
                        case 1:
                            reply.writeNoException(); reply.writeInt(1); ((Parcelable) type("com.google.android.gms.car.CarInfo").getConstructor().newInstance()).writeToParcel(reply, 0); return true;
                        case 2: reply.writeNoException(); reply.writeInt(1); ui().writeToParcel(reply, 0); return true;
                        case 77: reply.writeNoException(); reply.writeStrongBinder(new HostBinder(DISPLAY_MANAGER)); return true;
                    }
                } else if (DISPLAY_MANAGER.equals(descriptor)) {
                    if (code == 3) { reply.writeNoException(); reply.writeStrongBinder(new HostBinder(DISPLAY)); return true; }
                } else if (DISPLAY.equals(descriptor)) {
                    if (code == 3) { reply.writeNoException(); reply.writeInt(1); ui().writeToParcel(reply, 0); return true; }
                    if (Arrays.asList(4, 5, 7, 8, 10, 11, 13, 14).contains(code)) { reply.writeNoException(); return true; }
                } else if (CALLBACK.equals(descriptor)) {
                    if (code == 12) {
                        Bundle state = data.readInt() == 0 ? null : Bundle.CREATOR.createFromParcel(data);
                        if (state != null) state.setClassLoader(service.getClassLoader());
                        UI_STATES.save(uiStateLease, state);
                    } else if (code == 16) {
                        IBinder input = data.readStrongBinder();
                        EditorInfo editor = data.readInt() == 0 ? null : EditorInfo.CREATOR.createFromParcel(data);
                        if (input == null || editor == null) throw new IllegalArgumentException("Maps supplied no native editor");
                        keyboardRequested = true;
                        DebugLog.log("Maps asks for the keyboard");
                        main.post(() -> {
                            if (!closed && !failed && keyboardListener != null) keyboardListener.show(input, editor);
                        });
                    } else if (code == 17) {
                        keyboardRequested = false;
                        DebugLog.log("Maps hides the keyboard");
                        main.post(() -> {
                            if (!closed && keyboardListener != null) keyboardListener.hide();
                        });
                    }
                    if (reply != null) { reply.writeNoException(); if (code == 24) reply.writeInt(0); }
                    return true;
                }
                DebugLog.log("unsupported native host request " + descriptor + " transaction " + code);
                return false;
            } catch (Exception error) {
                if (reply != null) reply.writeException(new IllegalStateException("Native Maps host request failed", error));
                main.post(() -> fail(error));
                return true;
            }
        }
    }
}
