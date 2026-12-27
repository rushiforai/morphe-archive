package app.morphe.extension.shared.patches.map;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import android.widget.ImageView;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.patches.GmsCoreSupportPatch;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;

/** Maps, MicroG location-source bridge, and CurrentLocationMixin runtime support. */
@SuppressLint({"MissingPermission", "NewApi"})
@SuppressWarnings("unused")
public class PhotosMapHelper {
    private static final String TAG = "MorpheLocation",
            IFACE_MAP_DELEGATE = "com.google.android.gms.maps.internal.IGoogleMapDelegate",
            IFACE_LOC_SRC = "com.google.android.gms.maps.internal.ILocationSourceDelegate",
            IFACE_LOC_LISTENER = "com.google.android.gms.maps.internal.IOnLocationChangeListener";

    private static volatile Boolean sMapStyleAvailable;
    private static volatile Object sAttachedMapObj, sGoogleMapDelegate;
    private static volatile LocationSourceBinder sLocationSource;
    private static volatile Location sLastLocation;
    private static LocationListener sContinuousListener;
    private static volatile WeakReference<Object> sCurrentMixinRef;
    private static final AtomicBoolean sIsLocatingAnimation = new AtomicBoolean(false);
    private static final Set<Object> sWrappedMapObjects = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Class<?> sCachedCameraUpdateFactoryClass, sCachedMixinClass;
    private static volatile Method sCachedCameraUpdateZoomMethod, sMixinTintMethod;
    private static volatile Field sMixinContextField, sMixinFabField, sMixinFocusedField, sMixinPendingField, sMixinMapField;

    // Bound at patch time by GmsCoreMaps.kt via returnEarly(...); keep names & signatures exact.
    private static String getBoundMixinContextField() { return ""; }
    private static String getBoundMixinFabField() { return "m"; }
    private static String getBoundMixinFocusedField() { return "h"; }
    private static String getBoundMixinPendingField() { return "j"; }
    private static String getBoundMixinMapField() { return ""; }
    private static String getBoundMixinTintMethod() { return "b"; }
    private static String getBoundMapSetMyLocationMethod() { return "f"; }
    private static String getBoundMapExploreCameraIdleMethod() { return "ba"; }
    private static String getBoundCameraUpdateFactoryClass() { return ""; }
    private static String getBoundCameraUpdateZoomMethod() { return ""; }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable sCameraIdleRunnable = PhotosMapHelper::doTriggerGmsCameraIdle;

    private interface LocationApplier { void onLocation(Location loc); }

    private static Field optField(Class<?> cls, String name) {
        if (name == null || name.isEmpty()) return null;
        try { Field f = cls.getDeclaredField(name); f.setAccessible(true); return f; }
        catch (Throwable ignored) { return null; }
    }

    private static Object getFieldSafe(Field f, Object target) {
        if (f == null || target == null) return null;
        try { f.setAccessible(true); return f.get(target); } catch (Throwable ignored) { return null; }
    }

    private static void ensureMixinReflection(Class<?> clazz) {
        if (sCachedMixinClass == clazz) return;
        Field ctxF = optField(clazz, getBoundMixinContextField());
        if (ctxF == null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Context.class.isAssignableFrom(f.getType())) { f.setAccessible(true); ctxF = f; break; }
            }
        }
        sMixinContextField = ctxF;
        sMixinFabField = optField(clazz, getBoundMixinFabField());
        sMixinFocusedField = optField(clazz, getBoundMixinFocusedField());
        sMixinPendingField = optField(clazz, getBoundMixinPendingField());
        sMixinMapField = optField(clazz, getBoundMixinMapField());
        Method tintM = null;
        String tn = getBoundMixinTintMethod();
        if (tn != null && !tn.isEmpty()) {
            try { tintM = clazz.getDeclaredMethod(tn, boolean.class); tintM.setAccessible(true); } catch (Throwable ignored) {}
        }
        sMixinTintMethod = tintM;
        sCachedMixinClass = clazz;
    }

    public static class LocationSourceBinder extends Binder implements IInterface {
        private volatile IBinder listenerBinder;
        public LocationSourceBinder() { attachInterface(this, IFACE_LOC_SRC); }
        @Override public IBinder asBinder() { return this; }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == INTERFACE_TRANSACTION) { reply.writeString(IFACE_LOC_SRC); return true; }
            if (code == 0 || code == 1 || code == 2) {
                data.enforceInterface(IFACE_LOC_SRC);
                if (code == 2) listenerBinder = null;
                else {
                    listenerBinder = data.readStrongBinder();
                    Location loc = sLastLocation != null ? sLastLocation : getSafeLastKnownLocation(Utils.getContext());
                    if (loc != null) { sLastLocation = loc; pushLocation(loc); }
                }
                if (reply != null) reply.writeNoException();
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }

        public void pushLocation(Location loc) {
            IBinder b = listenerBinder;
            if (b == null || loc == null) return;
            if (!b.isBinderAlive() || !b.pingBinder()) { listenerBinder = null; return; }
            Location pushLoc = new Location(loc);
            if (pushLoc.getProvider() == null || pushLoc.getProvider().isEmpty()) pushLoc.setProvider("fused");
            if (pushLoc.getTime() == 0) pushLoc.setTime(System.currentTimeMillis());
            if (Build.VERSION.SDK_INT >= 17 && pushLoc.getElapsedRealtimeNanos() == 0) pushLoc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
            if (!pushLoc.hasAccuracy() || pushLoc.getAccuracy() <= 0.0f) pushLoc.setAccuracy(15.0f);

            for (int code : new int[]{1, 2}) {
                if (!b.isBinderAlive()) { listenerBinder = null; break; }
                Parcel p = Parcel.obtain(), reply = Parcel.obtain();
                try {
                    p.writeInterfaceToken(IFACE_LOC_LISTENER);
                    p.writeInt(1);
                    pushLoc.writeToParcel(p, 0);
                    if (b.transact(code, p, reply, 0)) { reply.readException(); break; }
                } catch (Throwable t) {
                    if (t instanceof DeadObjectException || !b.isBinderAlive()) { listenerBinder = null; break; }
                } finally { p.recycle(); reply.recycle(); }
            }
        }
    }

    public static boolean isMapStyleAvailable(Context context) {
        if (sMapStyleAvailable != null) return sMapStyleAvailable;
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return false;
        try {
            Context gmsCtx = ctx.createPackageContext(GmsCoreSupportPatch.getGmsCorePackageName(), Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
            if (gmsCtx != null) {
                for (String asset : new String[]{"style-microg-normal-mapbox.json", "style-microg-normal-openfreemap.json", "style-microg-normal-stadia.json"}) {
                    try (InputStream ignored = gmsCtx.getAssets().open(asset)) { return sMapStyleAvailable = true; }
                    catch (Throwable ignored) {}
                }
            }
        } catch (Throwable t) { Logger.printException(() -> "isMapStyleAvailable check failed", t); }
        return sMapStyleAvailable = false;
    }

    public static boolean isInfoPanelMapKillswitched(boolean originalValue) {
        if (originalValue) return true;
        if (!isMapStyleAvailable(Utils.getContext())) {
            Logger.printInfo(() -> "MicroG GmsCore lacks Mapbox style assets: killswitching Info Panel map (#67)");
            return true;
        }
        return false;
    }

    public static int adjustScrollPosition(int pos) { return pos <= 1 ? 0 : pos; }
    public static int adjustScrollOffset(int pos, int offset) { return pos <= 1 ? 0 : offset; }
    public static int adjustScrollTargetPosition(int pos) { return adjustScrollPosition(pos); }
    public static void clearMarkerSelection() {}

    public static Location getSafeLastKnownLocation(Context context) {
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return sLastLocation;
        try {
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            if (lm != null) {
                String[] providers = Build.VERSION.SDK_INT >= 31
                        ? new String[]{LocationManager.FUSED_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}
                        : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER};
                for (String p : providers) {
                    try {
                        if (LocationManager.PASSIVE_PROVIDER.equals(p) || lm.isProviderEnabled(p)) {
                            Location l = lm.getLastKnownLocation(p);
                            if (l != null) return l;
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return sLastLocation;
    }

    public static void onCurrentLocationMixinTintUpdated(Object mixinObj, boolean active) {
        if (!active) {
            for (StackTraceElement elem : Thread.currentThread().getStackTrace()) {
                if ("onClick".equals(elem.getMethodName())) { handleCurrentLocation(mixinObj); return; }
            }
        }
    }

    private static void clearListener(LocationManager lm) {
        LocationListener ll = sContinuousListener;
        sContinuousListener = null;
        if (ll == null) return;
        try {
            if (lm == null) {
                Context ctx = Utils.getContext();
                lm = ctx != null ? (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE) : null;
            }
            if (lm != null) lm.removeUpdates(ll);
        } catch (Throwable ignored) {}
    }

    public static void initMapLocation(Object mixinObj) {
        if (mixinObj == null) return;
        try {
            clearListener(null);
            sAttachedMapObj = null; sLocationSource = null; sGoogleMapDelegate = null;
            MAIN.removeCallbacks(sCameraIdleRunnable);
            sIsLocatingAnimation.set(false);
            sCurrentMixinRef = new WeakReference<>(mixinObj);
            Location initLoc = getSafeLastKnownLocation(Utils.getContext());
            if (initLoc != null) sLastLocation = initLoc;

            new Runnable() {
                int attempts = 0;
                @Override public void run() {
                    try {
                        Object mapObj = findMapObject(mixinObj);
                        if (mapObj != null) {
                            wrapGoogleMapIfNeeded(mapObj);
                            attachLocationSourceIfReady(mapObj);
                        } else if (attempts++ < 8) MAIN.postDelayed(this, 300);
                    } catch (Throwable t) { SafeLog.e(TAG, "initMapLocation poll error", t); }
                }
            }.run();
        } catch (Throwable t) { SafeLog.e(TAG, "initMapLocation exception", t); }
    }

    private static IBinder attachLocationSourceIfReady(Object mapObj) {
        IBinder mapBinder = extractMapBinder(mapObj);
        if (mapBinder == null) return null;
        if (sLocationSource == null) sLocationSource = new LocationSourceBinder();
        if (sAttachedMapObj != mapObj || sLocationSource.listenerBinder == null) {
            sAttachedMapObj = mapObj;
            setLocationSource(mapBinder, sLocationSource);
        }
        return mapBinder;
    }

    private static Activity unwrapActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    public static void handleCurrentLocation(Object currentLocMixinObj) {
        if (currentLocMixinObj == null) return;
        try {
            Class<?> clazz = currentLocMixinObj.getClass();
            ensureMixinReflection(clazz);
            Context context = (Context) getFieldSafe(sMixinContextField, currentLocMixinObj);
            if (context == null) return;

            if (context.checkCallingOrSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    && context.checkCallingOrSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                Activity act = unwrapActivity(context);
                if (act != null) MAIN.post(() -> {
                    MorpheUiPrimitives.toast(act, "Location permission required for map");
                    if (Build.VERSION.SDK_INT >= 23) {
                        act.requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1001);
                    }
                });
                return;
            }
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return;
            boolean gps = safeProviderEnabled(lm, LocationManager.GPS_PROVIDER);
            boolean net = safeProviderEnabled(lm, LocationManager.NETWORK_PROVIDER);
            boolean fused = Build.VERSION.SDK_INT >= 31 && safeProviderEnabled(lm, LocationManager.FUSED_PROVIDER);
            if (!gps && !net && !fused) {
                MAIN.post(() -> MorpheUiPrimitives.toast(context, "Please enable Location in device settings"));
                return;
            }
            clearListener(lm);
            sCurrentMixinRef = new WeakReference<>(currentLocMixinObj);
            sIsLocatingAnimation.set(true);
            for (Field bf : new Field[]{sMixinPendingField, sMixinFocusedField}) {
                if (bf != null) try { bf.setBoolean(currentLocMixinObj, false); } catch (Throwable ignored) {}
            }

            final AtomicBoolean cameraAnimated = new AtomicBoolean(false);
            LocationApplier applyLocation = loc -> {
                if (loc == null) return;
                sLastLocation = loc;
                MAIN.post(() -> applyLocationOnUi(clazz, currentLocMixinObj, lm, loc, cameraAnimated));
            };
            Location lastLoc = getSafeLastKnownLocation(context);
            if (lastLoc != null) applyLocation.onLocation(lastLoc);

            MAIN.post(() -> {
                try {
                    if (sContinuousListener != null || cameraAnimated.get()) return;
                    sContinuousListener = new LocationListener() {
                        @Override public void onLocationChanged(Location l) {
                            if (l == null) return;
                            sLastLocation = l;
                            if (sLocationSource != null) sLocationSource.pushLocation(l);
                            applyLocation.onLocation(l);
                            try { lm.removeUpdates(this); } catch (Throwable ignored) {}
                            if (sContinuousListener == this) sContinuousListener = null;
                        }
                        @Override public void onStatusChanged(String p, int s, Bundle e) {}
                        @Override public void onProviderEnabled(String p) {}
                        @Override public void onProviderDisabled(String p) {}
                    };
                    if (fused) requestUpdatesSafe(lm, LocationManager.FUSED_PROVIDER, sContinuousListener);
                    if (gps) requestUpdatesSafe(lm, LocationManager.GPS_PROVIDER, sContinuousListener);
                    if (net) requestUpdatesSafe(lm, LocationManager.NETWORK_PROVIDER, sContinuousListener);
                    MAIN.postDelayed(() -> { clearListener(lm); sIsLocatingAnimation.set(false); }, 10000);
                } catch (Throwable t) { SafeLog.w(TAG, "Failed registering location updates", t); }
            });
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (fused) getCurLocSafe(lm, LocationManager.FUSED_PROVIDER, context, applyLocation);
                if (gps) getCurLocSafe(lm, LocationManager.GPS_PROVIDER, context, applyLocation);
                if (net) getCurLocSafe(lm, LocationManager.NETWORK_PROVIDER, context, applyLocation);
            }
        } catch (Throwable t) { SafeLog.e(TAG, "handleCurrentLocation exception", t); }
    }

    private static boolean safeProviderEnabled(LocationManager lm, String p) {
        try { return lm.isProviderEnabled(p); } catch (Throwable ignored) { return false; }
    }

    private static void requestUpdatesSafe(LocationManager lm, String p, LocationListener ll) {
        try { lm.requestLocationUpdates(p, 1000L, 1.0f, ll, Looper.getMainLooper()); } catch (Throwable ignored) {}
    }

    private static void getCurLocSafe(LocationManager lm, String p, Context ctx, LocationApplier applier) {
        try { lm.getCurrentLocation(p, null, ctx.getMainExecutor(), applier::onLocation); } catch (Throwable ignored) {}
    }

    private static void applyLocationOnUi(Class<?> clazz, Object mixinObj, LocationManager lm,
                                          Location loc, AtomicBoolean cameraAnimated) {
        try {
            Object mapObj = findMapObject(mixinObj);
            if (mapObj == null) return;
            wrapGoogleMapIfNeeded(mapObj);
            IBinder mapBinder = attachLocationSourceIfReady(mapObj);
            if (mapBinder != null) transactMapFlag(mapBinder, 22, null, 1, false);
            String mName = getBoundMapSetMyLocationMethod();
            if (mName != null && !mName.isEmpty()) {
                try { mapObj.getClass().getMethod(mName, boolean.class).invoke(mapObj, true); } catch (Throwable ignored) {}
            }
            if (sLocationSource != null) sLocationSource.pushLocation(loc);

            if (cameraAnimated.compareAndSet(false, true)) {
                clearListener(lm);
                try {
                    Object latLng = Class.forName("com.google.android.gms.maps.model.LatLng", true, clazz.getClassLoader())
                            .getConstructor(double.class, double.class).newInstance(loc.getLatitude(), loc.getLongitude());
                    Object camUpdate = createCameraUpdate(clazz.getClassLoader(), latLng, 15.0f);
                    if (camUpdate != null) invokeCameraMove(mapObj, camUpdate);
                } catch (Throwable t) { SafeLog.w(TAG, "Camera animation failed", t); }

                MAIN.removeCallbacks(sCameraIdleRunnable);
                MAIN.postDelayed(sCameraIdleRunnable, 600);
                if (sMixinFocusedField != null) try { sMixinFocusedField.setBoolean(mixinObj, true); } catch (Throwable ignored) {}
                if (sMixinTintMethod != null) try { sMixinTintMethod.invoke(mixinObj, true); } catch (Throwable ignored) {}
                Object fab = getFieldSafe(sMixinFabField, mixinObj);
                if (fab instanceof ImageView && ((ImageView) fab).getDrawable() != null) {
                    ((ImageView) fab).getDrawable().mutate().setTint(0xFF1A73E8);
                }
                MAIN.postDelayed(() -> sIsLocatingAnimation.set(false), 600);
            }
        } catch (Throwable t) { SafeLog.e(TAG, "Error applying location to map", t); }
    }

    private static void invokeCameraMove(Object mapObj, Object camUpdate) {
        Class<?> cuClass = camUpdate.getClass();
        for (int pass = 0; pass < 2; pass++) {
            for (Method m : mapObj.getClass().getMethods()) {
                Class<?>[] pts = m.getParameterTypes();
                if (pts.length == (pass == 0 ? 2 : 1) && (pts[0].isAssignableFrom(cuClass) || cuClass.isAssignableFrom(pts[0]))
                        && (pass == 1 || pts[1] == int.class || pts[1] == Integer.class)) {
                    try {
                        m.setAccessible(true);
                        if (pass == 0) m.invoke(mapObj, camUpdate, 500);
                        else m.invoke(mapObj, camUpdate);
                        return;
                    } catch (Throwable ignored) {}
                }
            }
        }
    }

    private static IBinder asBinder(Object val) {
        return val instanceof IInterface ? ((IInterface) val).asBinder() : (val instanceof IBinder ? (IBinder) val : null);
    }

    private static String descriptorOf(IBinder b) {
        if (b == null) return null;
        try { return b.getInterfaceDescriptor(); } catch (Throwable ignored) { return null; }
    }

    private static boolean isGoogleMapDelegateBinder(IBinder b) {
        String d = descriptorOf(b);
        return d != null && (IFACE_MAP_DELEGATE.equals(d) || d.endsWith("IGoogleMapDelegate"));
    }

    private static IBinder pickBinder(IBinder b, IBinder[] fallback) {
        if (b == null) return null;
        if (isGoogleMapDelegateBinder(b)) return b;
        if (fallback[0] == null) {
            String d = descriptorOf(b);
            if (d == null || (!d.contains("UiSettings") && !d.contains("Projection") && !d.contains("Panorama") && !d.contains("LocationSource"))) {
                fallback[0] = b;
            }
        }
        return null;
    }

    private static IBinder extractMapBinder(Object mapObj) {
        if (mapObj == null) return null;
        try {
            IBinder[] fallback = new IBinder[1];
            for (Class<?> c = mapObj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    Object val = getFieldSafe(f, mapObj);
                    if (val == null) continue;
                    IBinder hit = pickBinder(asBinder(val), fallback);
                    if (hit != null) return hit;
                    hit = pickBinder(asBinder(getFieldSafe(optField(val.getClass(), "mRemote"), val)), fallback);
                    if (hit != null) return hit;
                    for (Field sf : val.getClass().getDeclaredFields()) {
                        hit = pickBinder(asBinder(getFieldSafe(sf, val)), fallback);
                        if (hit != null) return hit;
                    }
                }
            }
            return fallback[0];
        } catch (Throwable t) { SafeLog.e(TAG, "Error extracting map binder", t); return null; }
    }

    private static void wrapGoogleMapIfNeeded(Object mapObj) {
        if (mapObj == null || !sWrappedMapObjects.add(mapObj)) return;
        for (Class<?> c = mapObj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                Object val = getFieldSafe(f, mapObj);
                if (val instanceof IInterface && isGoogleMapDelegateBinder(((IInterface) val).asBinder())) {
                    sGoogleMapDelegate = val;
                    return;
                }
            }
        }
    }

    private static void transactMapFlag(IBinder mapBinder, int code, IBinder binderArg, int intArg, boolean hasBinder) {
        if (mapBinder == null) return;
        Parcel data = Parcel.obtain(), reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(IFACE_MAP_DELEGATE);
            if (hasBinder) data.writeStrongBinder(binderArg); else data.writeInt(intArg);
            if (mapBinder.transact(code, data, reply, 0)) reply.readException();
        } catch (Throwable ignored) {} finally { data.recycle(); reply.recycle(); }
    }

    private static void setLocationSource(IBinder mapBinder, IBinder locationSource) {
        if (mapBinder == null || locationSource == null) return;
        transactMapFlag(mapBinder, 24, locationSource, 0, true);
        try {
            Class<?> clazz = mapBinder.getClass();
            for (Method m : clazz.getMethods()) {
                if ("setLocationSource".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    m.setAccessible(true); m.invoke(mapBinder, locationSource); break;
                }
            }
            Field fDefault = null, fCurrent = null;
            for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if ("defaultLocationEngine".equals(f.getName())) fDefault = f;
                    else if ("locationEngine".equals(f.getName())) fCurrent = f;
                }
            }
            Object cur = getFieldSafe(fCurrent, mapBinder);
            if (fDefault != null && cur != null) { fDefault.setAccessible(true); fDefault.set(mapBinder, cur); }
        } catch (Throwable ignored) {}
    }

    private static boolean isMapObject(Object obj) {
        if (obj == null) return false;
        boolean hasLoc = false;
        for (Method m : obj.getClass().getMethods()) {
            if (m.getReturnType() != null && m.getReturnType().getName().contains("CameraPosition")) return true;
            String n = m.getName();
            Class<?>[] pts = m.getParameterTypes();
            if ("f".equals(n) && pts.length == 1 && pts[0] == boolean.class) hasLoc = true;
            if (hasLoc && ("t".equals(n) || "s".equals(n) || "r".equals(n) || "v".equals(n) || "u".equals(n))
                    && (pts.length == 1 || pts.length == 2)) return true;
        }
        return hasLoc;
    }

    private static Object findMapObject(Object mixin) {
        if (mixin == null) return null;
        ensureMixinReflection(mixin.getClass());
        Object direct = getFieldSafe(sMixinMapField, mixin);
        if (direct != null) return direct;
        for (Field f : mixin.getClass().getDeclaredFields()) {
            Object val = getFieldSafe(f, mixin);
            if (val == null) continue;
            if (isMapObject(val)) return val;
            for (Method m : val.getClass().getDeclaredMethods()) {
                if (("a".equals(m.getName()) || "get".equals(m.getName())) && m.getParameterTypes().length == 0) {
                    try {
                        m.setAccessible(true);
                        Object inner = m.invoke(val);
                        if (isMapObject(inner)) return inner;
                    } catch (Throwable ignored) {}
                }
            }
        }
        return null;
    }

    private static Object createCameraUpdate(ClassLoader cl, Object latLng, float zoom) {
        if (latLng == null) return null;
        Class<?> latLngClass = latLng.getClass();
        if (sCachedCameraUpdateZoomMethod != null) {
            try { Object cu = sCachedCameraUpdateZoomMethod.invoke(null, latLng, zoom); if (cu != null) return cu; }
            catch (Throwable ignored) {}
        }
        String bc = getBoundCameraUpdateFactoryClass(), bm = getBoundCameraUpdateZoomMethod();
        if (bc != null && !bc.isEmpty() && bm != null && !bm.isEmpty()) {
            try {
                Class<?> c = cl != null ? cl.loadClass(bc) : Class.forName(bc);
                Method m = c.getMethod(bm, latLngClass, float.class); m.setAccessible(true);
                Object cu = m.invoke(null, latLng, zoom);
                if (cu != null) { sCachedCameraUpdateFactoryClass = c; sCachedCameraUpdateZoomMethod = m; return cu; }
            } catch (Throwable ignored) {}
        }
        if (sCachedCameraUpdateFactoryClass != null) {
            Object cu = invokeCameraUpdateFactory(sCachedCameraUpdateFactoryClass, latLng, zoom, latLngClass);
            if (cu != null) return cu;
        }
        for (String name : new String[]{"bqyk", "defpackage.bqyk", "bqll", "defpackage.bqll", "bqbb", "defpackage.bqbb",
                "bprq", "defpackage.bprq", "brwd", "defpackage.brwd", "com.google.android.gms.maps.CameraUpdateFactory"}) {
            try {
                Class<?> c = null;
                try { c = Class.forName(name); } catch (Throwable ignored) {}
                if (c == null && cl != null) c = cl.loadClass(name);
                if (c != null) {
                    Object cu = invokeCameraUpdateFactory(c, latLng, zoom, latLngClass);
                    if (cu != null) { sCachedCameraUpdateFactoryClass = c; return cu; }
                }
            } catch (Throwable ignored) {}
        }
        if (cl != null) {
            try {
                Field plf = null;
                for (Class<?> cur = cl.getClass(); cur != null && cur != Object.class && plf == null; cur = cur.getSuperclass()) {
                    plf = optField(cur, "pathList");
                }
                Object pl = getFieldSafe(plf, cl);
                Object[] elements = pl != null ? (Object[]) getFieldSafe(optField(pl.getClass(), "dexElements"), pl) : null;
                if (elements != null) {
                    for (Object el : elements) {
                        dalvik.system.DexFile dex = (dalvik.system.DexFile) getFieldSafe(optField(el.getClass(), "dexFile"), el);
                        if (dex == null) continue;
                        for (Enumeration<String> entries = dex.entries(); entries.hasMoreElements(); ) {
                            String cn = entries.nextElement();
                            int dot = cn.lastIndexOf('.');
                            String sn = dot >= 0 ? cn.substring(dot + 1) : cn;
                            if (sn.length() <= 4 || sn.endsWith("CameraUpdateFactory")) {
                                try {
                                    Class<?> cand = cl.loadClass(cn);
                                    Object cu = invokeCameraUpdateFactory(cand, latLng, zoom, latLngClass);
                                    if (cu != null) { sCachedCameraUpdateFactoryClass = cand; return cu; }
                                } catch (Throwable ignored) {}
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object invokeCameraUpdateFactory(Class<?> c, Object latLng, float zoom, Class<?> latLngClass) {
        try {
            for (int twoArgs = 1; twoArgs >= 0; twoArgs--) {
                for (Method m : c.getMethods()) {
                    if (!Modifier.isStatic(m.getModifiers())) continue;
                    Class<?>[] pts = m.getParameterTypes();
                    if ((twoArgs == 1 && pts.length == 2 && pts[0] == latLngClass && (pts[1] == float.class || pts[1] == Float.class))
                            || (twoArgs == 0 && pts.length == 1 && pts[0] == latLngClass)) {
                        m.setAccessible(true);
                        Object cu = twoArgs == 1 ? m.invoke(null, latLng, zoom) : m.invoke(null, latLng);
                        if (cu != null) return cu;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void doTriggerGmsCameraIdle() {
        Object delegate = sGoogleMapDelegate;
        if (delegate == null) return;
        try {
            IBinder serverBinder = asBinder(delegate);
            if ((serverBinder != null && searchAndFireCameraIdleListener(serverBinder))
                    || (delegate != serverBinder && searchAndFireCameraIdleListener(delegate))) return;
            if (serverBinder != null) {
                for (Class<?> c = serverBinder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        if ("onCameraIdle".equals(m.getName()) && m.getParameterTypes().length == 0) {
                            m.setAccessible(true); m.invoke(serverBinder); return;
                        }
                    }
                }
            }
        } catch (Throwable t) { SafeLog.e(TAG, "triggerGmsCameraIdle failed", t); }
    }

    private static boolean searchAndFireCameraIdleListener(Object obj) {
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                Object val = getFieldSafe(f, obj);
                String desc = descriptorOf(asBinder(val));
                if (desc != null && desc.toLowerCase(Locale.ROOT).contains("cameraidle")) {
                    try { val.getClass().getMethod("onCameraIdle").invoke(val); return true; } catch (Throwable ignored) {}
                    IBinder binder = asBinder(val);
                    Parcel data = Parcel.obtain(), reply = Parcel.obtain();
                    try { data.writeInterfaceToken(desc); binder.transact(1, data, reply, 0); reply.readException(); return true; }
                    catch (Throwable ignored) {} finally { data.recycle(); reply.recycle(); }
                }
            }
        }
        return false;
    }
}
