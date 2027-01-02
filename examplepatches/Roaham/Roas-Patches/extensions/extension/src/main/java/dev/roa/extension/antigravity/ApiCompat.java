package dev.roa.extension.antigravity;

import android.app.ActivityOptions;
import android.app.BroadcastOptions;
import android.app.PendingIntent;
import android.app.UiModeManager;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.text.LineBreakConfig;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcel;
import android.os.StrictMode;
import android.service.quicksettings.TileService;
import android.text.BoringLayout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristic;
import android.text.TextPaint;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.SurfaceView;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.CursorAnchorInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.HandwritingGesture;
import android.view.inputmethod.PreviewableHandwritingGesture;
import android.widget.AbsListView;
import android.widget.TextView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.IntConsumer;

/**
 * Compatibility shims for running Google Antigravity (minSdk 34) on Android 11-13 (API 30-33).
 * Every API 31/33/34 framework reference is isolated in a nested helper class guarded by
 * Build.VERSION.SDK_INT so ART never fails verification when loading ApiCompat on older OS versions.
 */
@SuppressWarnings({"unused", "deprecation", "unchecked", "rawtypes"})
public final class ApiCompat {

    private ApiCompat() {
    }

    // Static field fallbacks for API 31-34 constants (safe on API 30-33).
    public static final AccessibilityNodeInfo.AccessibilityAction ACTION_DRAG_START =
            Build.VERSION.SDK_INT >= 32 ? Api32.ACTION_DRAG_START : null;
    public static final AccessibilityNodeInfo.AccessibilityAction ACTION_DRAG_DROP =
            Build.VERSION.SDK_INT >= 32 ? Api32.ACTION_DRAG_DROP : null;
    public static final AccessibilityNodeInfo.AccessibilityAction ACTION_DRAG_CANCEL =
            Build.VERSION.SDK_INT >= 32 ? Api32.ACTION_DRAG_CANCEL : null;
    public static final AccessibilityNodeInfo.AccessibilityAction ACTION_SHOW_TEXT_SUGGESTIONS =
            Build.VERSION.SDK_INT >= 33 ? Api33.ACTION_SHOW_TEXT_SUGGESTIONS : null;
    public static final AccessibilityNodeInfo.AccessibilityAction ACTION_SCROLL_IN_DIRECTION =
            Build.VERSION.SDK_INT >= 34 ? Api34.ACTION_SCROLL_IN_DIRECTION : null;
    public static final String SOC_MANUFACTURER =
            Build.VERSION.SDK_INT >= 31 ? Api31.SOC_MANUFACTURER : "";
    public static final String SOC_MODEL =
            Build.VERSION.SDK_INT >= 31 ? Api31.SOC_MODEL : "";

    public static int getFontWeightAdjustment(Configuration config) {
        if (Build.VERSION.SDK_INT >= 31 && config != null) {
            return Api31.getFontWeightAdjustment(config);
        }
        return 0;
    }

    public static boolean isAtLeastApi31() {
        return Build.VERSION.SDK_INT >= 31;
    }

    public static boolean isAtLeastApi33() {
        return Build.VERSION.SDK_INT >= 33;
    }

    public static boolean isAtLeastApi34() {
        return Build.VERSION.SDK_INT >= 34;
    }

    public static Bitmap copyHardwareBitmap(Bitmap bitmap) {
        if (bitmap == null) return null;
        return bitmap.copy(Bitmap.Config.HARDWARE, false);
    }

    // -------------------------------------------------------------------------
    // API 34 shims
    // -------------------------------------------------------------------------

    public static ActivityOptions setPendingIntentBackgroundActivityStartMode(ActivityOptions opts, int mode) {
        if (Build.VERSION.SDK_INT >= 34 && opts != null) {
            return Api34.setPendingIntentBackgroundActivityStartMode(opts, mode);
        }
        return opts;
    }

    public static ActivityOptions setShareIdentityEnabled(ActivityOptions opts, boolean enabled) {
        if (Build.VERSION.SDK_INT >= 34 && opts != null) {
            return Api34.setShareIdentityEnabled(opts, enabled);
        }
        return opts;
    }

    public static Object broadcastOptionsMakeBasic() {
        if (Build.VERSION.SDK_INT >= 34) {
            return Api34.broadcastOptionsMakeBasic();
        }
        return null;
    }

    public static Object broadcastOptionsSetShareIdentityEnabled(Object opts, boolean enabled) {
        if (Build.VERSION.SDK_INT >= 34 && opts != null) {
            return Api34.broadcastOptionsSetShareIdentityEnabled(opts, enabled);
        }
        return opts;
    }

    public static Bundle broadcastOptionsToBundle(Object opts) {
        if (Build.VERSION.SDK_INT >= 34 && opts != null) {
            return Api34.broadcastOptionsToBundle(opts);
        }
        return null;
    }

    public static void sendBroadcast(Context ctx, Intent intent, String permission, Bundle options) {
        if (ctx == null) return;
        if (Build.VERSION.SDK_INT >= 34) {
            Api34.sendBroadcast(ctx, intent, permission, options);
        } else {
            ctx.sendBroadcast(intent, permission);
        }
    }

    public static void pendingIntentSend(PendingIntent pi, Bundle options) throws PendingIntent.CanceledException {
        if (pi == null) return;
        if (Build.VERSION.SDK_INT >= 34) {
            Api34.pendingIntentSend(pi, options);
        } else {
            pi.send();
        }
    }

    public static JobScheduler jobSchedulerForNamespace(JobScheduler js, String ns) {
        if (Build.VERSION.SDK_INT >= 34 && js != null) {
            return Api34.jobSchedulerForNamespace(js, ns);
        }
        return js;
    }

    public static Context createDeviceContext(Context ctx, int deviceId) {
        if (Build.VERSION.SDK_INT >= 34 && ctx != null) {
            return Api34.createDeviceContext(ctx, deviceId);
        }
        return ctx;
    }

    public static int getDeviceId(Context ctx) {
        if (Build.VERSION.SDK_INT >= 34 && ctx != null) {
            return Api34.getDeviceId(ctx);
        }
        return 0;
    }

    public static void registerDeviceIdChangeListener(Context ctx, Executor exec, IntConsumer listener) {
        if (Build.VERSION.SDK_INT >= 34 && ctx != null) {
            Api34.registerDeviceIdChangeListener(ctx, exec, listener);
        }
    }

    public static void unregisterDeviceIdChangeListener(Context ctx, IntConsumer listener) {
        if (Build.VERSION.SDK_INT >= 34 && ctx != null) {
            Api34.unregisterDeviceIdChangeListener(ctx, listener);
        }
    }

    public static void startActivityAndCollapse(TileService ts, PendingIntent pi) {
        if (ts == null || pi == null) return;
        if (Build.VERSION.SDK_INT >= 34) {
            Api34.startActivityAndCollapse(ts, pi);
        } else {
            try {
                pi.send();
            } catch (PendingIntent.CanceledException ignored) {
            }
        }
    }

    public static void setSurfaceLifecycle(SurfaceView sv, int lifecycle) {
        if (Build.VERSION.SDK_INT >= 34 && sv != null) {
            Api34.setSurfaceLifecycle(sv, lifecycle);
        }
    }

    public static float getAxisVelocity(VelocityTracker vt, int axis) {
        if (vt == null) return 0f;
        if (Build.VERSION.SDK_INT >= 34) {
            return Api34.getAxisVelocity(vt, axis);
        }
        if (axis == MotionEvent.AXIS_X) return vt.getXVelocity();
        if (axis == MotionEvent.AXIS_Y) return vt.getYVelocity();
        return 0f;
    }

    public static int getScaledMaximumFlingVelocity(ViewConfiguration vc, int inputDeviceId, int axis, int source) {
        if (vc == null) return 0;
        if (Build.VERSION.SDK_INT >= 34) {
            return Api34.getScaledMaximumFlingVelocity(vc, inputDeviceId, axis, source);
        }
        return vc.getScaledMaximumFlingVelocity();
    }

    public static int getScaledMinimumFlingVelocity(ViewConfiguration vc, int inputDeviceId, int axis, int source) {
        if (vc == null) return 0;
        if (Build.VERSION.SDK_INT >= 34) {
            return Api34.getScaledMinimumFlingVelocity(vc, inputDeviceId, axis, source);
        }
        return vc.getScaledMinimumFlingVelocity();
    }

    public static int getScaledHandwritingSlop(ViewConfiguration vc) {
        if (vc == null) return 0;
        if (Build.VERSION.SDK_INT >= 34) {
            return Api34.getScaledHandwritingSlop(vc);
        }
        return vc.getScaledTouchSlop();
    }

    public static int getScaledHandwritingGestureLineMargin(ViewConfiguration vc) {
        if (Build.VERSION.SDK_INT >= 34 && vc != null) {
            return Api34.getScaledHandwritingGestureLineMargin(vc);
        }
        return 0;
    }

    public static int windowInsetsSystemOverlays() {
        if (Build.VERSION.SDK_INT >= 34) {
            return Api34.windowInsetsSystemOverlays();
        }
        return 0;
    }

    public static float windowMetricsGetDensity(WindowMetrics wm) {
        if (Build.VERSION.SDK_INT >= 34 && wm != null) {
            return Api34.windowMetricsGetDensity(wm);
        }
        return Resources.getSystem().getDisplayMetrics().density;
    }

    public static void setAccessibilityDataSensitive(AccessibilityEvent ev, boolean sensitive) {
        if (Build.VERSION.SDK_INT >= 34 && ev != null) {
            Api34.setAccessibilityDataSensitive(ev, sensitive);
        }
    }

    public static void setAccessibilityDataSensitive(AccessibilityNodeInfo info, boolean sensitive) {
        if (Build.VERSION.SDK_INT >= 34 && info != null) {
            Api34.setAccessibilityDataSensitive(info, sensitive);
        }
    }

    public static boolean isAccessibilityDataSensitive(AccessibilityNodeInfo info) {
        if (Build.VERSION.SDK_INT >= 34 && info != null) {
            return Api34.isAccessibilityDataSensitive(info);
        }
        return false;
    }

    public static CharSequence getContainerTitle(AccessibilityNodeInfo info) {
        if (Build.VERSION.SDK_INT >= 34 && info != null) {
            return Api34.getContainerTitle(info);
        }
        return null;
    }

    public static void getBoundsInWindow(AccessibilityNodeInfo info, Rect outBounds) {
        if (info == null || outBounds == null) return;
        if (Build.VERSION.SDK_INT >= 34) {
            Api34.getBoundsInWindow(info, outBounds);
        } else {
            info.getBoundsInScreen(outBounds);
        }
    }

    public static boolean isRequestFromAccessibilityTool(AccessibilityManager am) {
        if (Build.VERSION.SDK_INT >= 34 && am != null) {
            return Api34.isRequestFromAccessibilityTool(am);
        }
        return false;
    }

    public static void setSupportedHandwritingGestures(EditorInfo ei, List gestures) {
        if (Build.VERSION.SDK_INT >= 34 && ei != null) {
            Api34.setSupportedHandwritingGestures(ei, gestures);
        }
    }

    public static void setSupportedHandwritingGesturePreviews(EditorInfo ei, Set previews) {
        if (Build.VERSION.SDK_INT >= 34 && ei != null) {
            Api34.setSupportedHandwritingGesturePreviews(ei, previews);
        }
    }

    public static CursorAnchorInfo.Builder addVisibleLineBounds(
            CursorAnchorInfo.Builder b, float left, float top, float right, float bottom) {
        if (Build.VERSION.SDK_INT >= 34 && b != null) {
            return Api34.addVisibleLineBounds(b, left, top, right, bottom);
        }
        return b;
    }

    public static void setLineHeight(TextView tv, int unit, float lineHeight) {
        if (tv == null) return;
        if (Build.VERSION.SDK_INT >= 34) {
            Api34.setLineHeight(tv, unit, lineHeight);
        } else {
            int px = Math.round(TypedValue.applyDimension(unit, lineHeight, tv.getResources().getDisplayMetrics()));
            tv.setLineHeight(px);
        }
    }

    public static AudioTrack.Builder audioTrackSetContext(AudioTrack.Builder b, Context ctx) {
        if (Build.VERSION.SDK_INT >= 34 && b != null) {
            return Api34.audioTrackSetContext(b, ctx);
        }
        return b;
    }

    public static boolean bitmapHasGainmap(Bitmap bm) {
        if (Build.VERSION.SDK_INT >= 34 && bm != null) {
            return Api34.bitmapHasGainmap(bm);
        }
        return false;
    }

    public static Object bitmapGetGainmap(Bitmap bm) {
        if (Build.VERSION.SDK_INT >= 34 && bm != null) {
            return Api34.bitmapGetGainmap(bm);
        }
        return null;
    }

    public static String getSystemFontFamilyName(Typeface tf) {
        if (Build.VERSION.SDK_INT >= 34 && tf != null) {
            return Api34.getSystemFontFamilyName(tf);
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // API 33 shims
    // -------------------------------------------------------------------------

    public static Object intentGetParcelableExtra(Intent intent, String name, Class<?> clazz) {
        if (intent == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.intentGetParcelableExtra(intent, name, clazz);
        }
        Object extra = intent.getParcelableExtra(name);
        if (extra != null && clazz != null && !clazz.isInstance(extra)) {
            return null;
        }
        return extra;
    }

    public static Serializable intentGetSerializableExtra(Intent intent, String name, Class<?> clazz) {
        if (intent == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.intentGetSerializableExtra(intent, name, clazz);
        }
        Serializable extra = intent.getSerializableExtra(name);
        if (extra != null && clazz != null && !clazz.isInstance(extra)) {
            return null;
        }
        return extra;
    }

    public static ArrayList intentGetParcelableArrayListExtra(Intent intent, String name, Class<?> clazz) {
        if (intent == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.intentGetParcelableArrayListExtra(intent, name, clazz);
        }
        return intent.getParcelableArrayListExtra(name);
    }

    public static Object bundleGetParcelable(Bundle bundle, String key, Class<?> clazz) {
        if (bundle == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.bundleGetParcelable(bundle, key, clazz);
        }
        Object val = bundle.getParcelable(key);
        if (val != null && clazz != null && !clazz.isInstance(val)) {
            return null;
        }
        return val;
    }

    public static Object[] bundleGetParcelableArray(Bundle bundle, String key, Class<?> clazz) {
        if (bundle == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.bundleGetParcelableArray(bundle, key, clazz);
        }
        return bundle.getParcelableArray(key);
    }

    public static ArrayList bundleGetParcelableArrayList(Bundle bundle, String key, Class<?> clazz) {
        if (bundle == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.bundleGetParcelableArrayList(bundle, key, clazz);
        }
        return bundle.getParcelableArrayList(key);
    }

    public static Serializable bundleGetSerializable(Bundle bundle, String key, Class<?> clazz) {
        if (bundle == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.bundleGetSerializable(bundle, key, clazz);
        }
        Serializable val = bundle.getSerializable(key);
        if (val != null && clazz != null && !clazz.isInstance(val)) {
            return null;
        }
        return val;
    }

    public static Object parcelReadParcelable(Parcel parcel, ClassLoader loader, Class<?> clazz) {
        if (parcel == null) return null;
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.parcelReadParcelable(parcel, loader, clazz);
        }
        Object val = parcel.readParcelable(loader);
        if (val != null && clazz != null && !clazz.isInstance(val)) {
            return null;
        }
        return val;
    }

    public static Object packageInfoFlagsOf(long value) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.packageInfoFlagsOf(value);
        }
        return Long.valueOf(value);
    }

    public static PackageInfo getPackageInfo(PackageManager pm, String pkg, Object flags)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.getPackageInfo(pm, pkg, flags);
        }
        int intFlags = flags instanceof Long ? ((Long) flags).intValue() : 0;
        return pm.getPackageInfo(pkg, intFlags);
    }

    public static Object resolveInfoFlagsOf(long value) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.resolveInfoFlagsOf(value);
        }
        return Long.valueOf(value);
    }

    public static List queryIntentActivities(PackageManager pm, Intent intent, Object flags) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.queryIntentActivities(pm, intent, flags);
        }
        int intFlags = flags instanceof Long ? ((Long) flags).intValue() : 0;
        return pm.queryIntentActivities(intent, intFlags);
    }

    public static Object applicationInfoFlagsOf(long value) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.applicationInfoFlagsOf(value);
        }
        return Long.valueOf(value);
    }

    public static ApplicationInfo getApplicationInfo(PackageManager pm, String pkg, Object flags)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.getApplicationInfo(pm, pkg, flags);
        }
        int intFlags = flags instanceof Long ? ((Long) flags).intValue() : 0;
        return pm.getApplicationInfo(pkg, intFlags);
    }

    public static Intent registerReceiver(Context ctx, BroadcastReceiver r, IntentFilter f, int flags) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.registerReceiver(ctx, r, f, flags);
        }
        return ctx.registerReceiver(r, f);
    }

    public static Intent registerReceiver(
            Context ctx, BroadcastReceiver r, IntentFilter f, String perm, Handler h, int flags) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.registerReceiver(ctx, r, f, perm, h, flags);
        }
        return ctx.registerReceiver(r, f, perm, h);
    }

    public static boolean isSelectedChildViewEnabled(AbsListView v) {
        if (Build.VERSION.SDK_INT >= 33 && v != null) {
            return Api33.isSelectedChildViewEnabled(v);
        }
        return false;
    }

    public static void setSelectedChildViewEnabled(AbsListView v, boolean enabled) {
        if (Build.VERSION.SDK_INT >= 33 && v != null) {
            Api33.setSelectedChildViewEnabled(v, enabled);
        }
    }

    public static StaticLayout.Builder setLineBreakConfig(StaticLayout.Builder b, Object config) {
        if (Build.VERSION.SDK_INT >= 33 && b != null && config != null) {
            return Api33.setLineBreakConfig(b, config);
        }
        return b;
    }

    public static BoringLayout.Metrics boringLayoutIsBoring(
            CharSequence t, TextPaint p, TextDirectionHeuristic d, boolean fallback, BoringLayout.Metrics m) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33.boringLayoutIsBoring(t, p, d, fallback, m);
        }
        return BoringLayout.isBoring(t, p, m);
    }

    // -------------------------------------------------------------------------
    // API 31 shims
    // -------------------------------------------------------------------------

    public static JobInfo.Builder setExpedited(JobInfo.Builder b, boolean expedited) {
        if (Build.VERSION.SDK_INT >= 31 && b != null) {
            return Api31.setExpedited(b, expedited);
        }
        return b;
    }

    public static int getStopReason(JobParameters jp) {
        if (Build.VERSION.SDK_INT >= 31 && jp != null) {
            return Api31.getStopReason(jp);
        }
        return 0;
    }

    public static void setApplicationNightMode(UiModeManager um, int mode) {
        if (Build.VERSION.SDK_INT >= 31 && um != null) {
            Api31.setApplicationNightMode(um, mode);
        }
    }

    public static boolean isUiContext(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 31) {
            return Api31.isUiContext(ctx);
        }
        return ctx instanceof android.app.Activity;
    }

    public static StrictMode.VmPolicy.Builder permitUnsafeIntentLaunch(StrictMode.VmPolicy.Builder b) {
        if (Build.VERSION.SDK_INT >= 31 && b != null) {
            return Api31.permitUnsafeIntentLaunch(b);
        }
        return b;
    }

    public static NetworkRequest.Builder setIncludeOtherUidNetworks(NetworkRequest.Builder b, boolean include) {
        if (Build.VERSION.SDK_INT >= 31 && b != null) {
            return Api31.setIncludeOtherUidNetworks(b, include);
        }
        return b;
    }

    public static int[] networkRequestGetCapabilities(NetworkRequest nr) {
        if (Build.VERSION.SDK_INT >= 31 && nr != null) {
            return Api31.getCapabilities(nr);
        }
        return new int[]{NetworkCapabilities.NET_CAPABILITY_INTERNET};
    }

    public static int[] networkRequestGetTransportTypes(NetworkRequest nr) {
        if (Build.VERSION.SDK_INT >= 31 && nr != null) {
            return Api31.getTransportTypes(nr);
        }
        return new int[0];
    }

    public static AudioRecord.Builder audioRecordSetContext(AudioRecord.Builder b, Context ctx) {
        if (Build.VERSION.SDK_INT >= 31 && b != null) {
            return Api31.audioRecordSetContext(b, ctx);
        }
        return b;
    }

    public static int audioTrackSetStartThresholdInFrames(AudioTrack track, int threshold) {
        if (Build.VERSION.SDK_INT >= 31 && track != null) {
            return Api31.audioTrackSetStartThresholdInFrames(track, threshold);
        }
        return 0;
    }

    public static void setBlurBehindRadius(WindowManager.LayoutParams lp, int radius) {
        if (Build.VERSION.SDK_INT >= 31 && lp != null) {
            Api31.setBlurBehindRadius(lp, radius);
        }
    }

    public static void clearViewTranslationCallback(View view) {
        if (Build.VERSION.SDK_INT >= 31 && view != null) {
            Api31.clearViewTranslationCallback(view);
        }
    }

    public static void enableComposeViewTranslation(View view) {
        if (Build.VERSION.SDK_INT >= 31 && view != null) {
            Api31.enableComposeViewTranslation(view);
        }
    }

    public static int getConstantForFocusDirection(int direction, boolean addTouchExplorationDirection) {
        if (Build.VERSION.SDK_INT >= 31) {
            return Api31.getConstantForFocusDirection(direction, addTouchExplorationDirection);
        }
        return SoundEffectConstants.getContantForFocusDirection(direction);
    }

    public static Path getCutoutPath(DisplayCutout cutout) {
        if (Build.VERSION.SDK_INT >= 31 && cutout != null) {
            return Api31.getCutoutPath(cutout);
        }
        return null;
    }

    public static boolean sparseArrayContentEquals(SparseArray a, SparseArray b) {
        if (Build.VERSION.SDK_INT >= 31 && a != null) {
            return Api31.contentEquals(a, b);
        }
        if (a == b) return true;
        if (a == null || b == null || a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            int key = a.keyAt(i);
            if (b.indexOfKey(key) < 0) return false;
            Object va = a.valueAt(i);
            Object vb = b.get(key);
            if (va == null ? vb != null : !va.equals(vb)) return false;
        }
        return true;
    }

    public static int sparseArrayContentHashCode(SparseArray a) {
        if (Build.VERSION.SDK_INT >= 31 && a != null) {
            return Api31.contentHashCode(a);
        }
        if (a == null) return 0;
        int hash = 0;
        for (int i = 0; i < a.size(); i++) {
            Object v = a.valueAt(i);
            hash = 31 * hash + a.keyAt(i) + (v != null ? v.hashCode() : 0);
        }
        return hash;
    }

    public static String getUniqueId(AccessibilityNodeInfo info) {
        if (Build.VERSION.SDK_INT >= 33 && info != null) {
            return Api33.getUniqueId(info);
        }
        return null;
    }

    public static boolean isTextSelectable(AccessibilityNodeInfo info) {
        if (Build.VERSION.SDK_INT >= 33 && info != null) {
            return Api33.isTextSelectable(info);
        }
        return false;
    }

    public static boolean boringLayoutIsFallbackLineSpacingEnabled(BoringLayout layout) {
        if (Build.VERSION.SDK_INT >= 33 && layout != null) {
            return Api33.isFallbackLineSpacingEnabled(layout);
        }
        return false;
    }

    public static boolean staticLayoutIsFallbackLineSpacingEnabled(StaticLayout layout) {
        if (Build.VERSION.SDK_INT >= 33 && layout != null) {
            return Api33.isFallbackLineSpacingEnabled(layout);
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Isolated inner classes for ART verification safety
    // -------------------------------------------------------------------------

    private static final class Api34 {
        static final AccessibilityNodeInfo.AccessibilityAction ACTION_SCROLL_IN_DIRECTION =
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_IN_DIRECTION;

        static ActivityOptions setPendingIntentBackgroundActivityStartMode(ActivityOptions opts, int mode) {
            return opts.setPendingIntentBackgroundActivityStartMode(mode);
        }

        static ActivityOptions setShareIdentityEnabled(ActivityOptions opts, boolean enabled) {
            return opts.setShareIdentityEnabled(enabled);
        }

        static Object broadcastOptionsMakeBasic() {
            return BroadcastOptions.makeBasic();
        }

        static Object broadcastOptionsSetShareIdentityEnabled(Object opts, boolean enabled) {
            return ((BroadcastOptions) opts).setShareIdentityEnabled(enabled);
        }

        static Bundle broadcastOptionsToBundle(Object opts) {
            return ((BroadcastOptions) opts).toBundle();
        }

        static void sendBroadcast(Context ctx, Intent intent, String permission, Bundle options) {
            ctx.sendBroadcast(intent, permission, options);
        }

        static void pendingIntentSend(PendingIntent pi, Bundle options) throws PendingIntent.CanceledException {
            pi.send(options);
        }

        static JobScheduler jobSchedulerForNamespace(JobScheduler js, String ns) {
            return js.forNamespace(ns);
        }

        static Context createDeviceContext(Context ctx, int deviceId) {
            return ctx.createDeviceContext(deviceId);
        }

        static int getDeviceId(Context ctx) {
            return ctx.getDeviceId();
        }

        static void registerDeviceIdChangeListener(Context ctx, Executor exec, IntConsumer listener) {
            ctx.registerDeviceIdChangeListener(exec, listener);
        }

        static void unregisterDeviceIdChangeListener(Context ctx, IntConsumer listener) {
            ctx.unregisterDeviceIdChangeListener(listener);
        }

        static void startActivityAndCollapse(TileService ts, PendingIntent pi) {
            ts.startActivityAndCollapse(pi);
        }

        static void setSurfaceLifecycle(SurfaceView sv, int lifecycle) {
            sv.setSurfaceLifecycle(lifecycle);
        }

        static float getAxisVelocity(VelocityTracker vt, int axis) {
            return vt.getAxisVelocity(axis);
        }

        static int getScaledMaximumFlingVelocity(ViewConfiguration vc, int inputDeviceId, int axis, int source) {
            return vc.getScaledMaximumFlingVelocity(inputDeviceId, axis, source);
        }

        static int getScaledMinimumFlingVelocity(ViewConfiguration vc, int inputDeviceId, int axis, int source) {
            return vc.getScaledMinimumFlingVelocity(inputDeviceId, axis, source);
        }

        static int getScaledHandwritingSlop(ViewConfiguration vc) {
            return vc.getScaledHandwritingSlop();
        }

        static int getScaledHandwritingGestureLineMargin(ViewConfiguration vc) {
            return vc.getScaledHandwritingGestureLineMargin();
        }

        static int windowInsetsSystemOverlays() {
            return WindowInsets.Type.systemOverlays();
        }

        static float windowMetricsGetDensity(WindowMetrics wm) {
            return wm.getDensity();
        }

        static void setAccessibilityDataSensitive(AccessibilityEvent ev, boolean sensitive) {
            ev.setAccessibilityDataSensitive(sensitive);
        }

        static void setAccessibilityDataSensitive(AccessibilityNodeInfo info, boolean sensitive) {
            info.setAccessibilityDataSensitive(sensitive);
        }

        static boolean isAccessibilityDataSensitive(AccessibilityNodeInfo info) {
            return info.isAccessibilityDataSensitive();
        }

        static CharSequence getContainerTitle(AccessibilityNodeInfo info) {
            return info.getContainerTitle();
        }

        static void getBoundsInWindow(AccessibilityNodeInfo info, Rect outBounds) {
            info.getBoundsInWindow(outBounds);
        }

        static boolean isRequestFromAccessibilityTool(AccessibilityManager am) {
            return am.isRequestFromAccessibilityTool();
        }

        static void setSupportedHandwritingGestures(EditorInfo ei, List gestures) {
            ei.setSupportedHandwritingGestures((List<Class<? extends HandwritingGesture>>) gestures);
        }

        static void setSupportedHandwritingGesturePreviews(EditorInfo ei, Set previews) {
            ei.setSupportedHandwritingGesturePreviews((Set<Class<? extends PreviewableHandwritingGesture>>) previews);
        }

        static CursorAnchorInfo.Builder addVisibleLineBounds(
                CursorAnchorInfo.Builder b, float left, float top, float right, float bottom) {
            return b.addVisibleLineBounds(left, top, right, bottom);
        }

        static void setLineHeight(TextView tv, int unit, float lineHeight) {
            tv.setLineHeight(unit, lineHeight);
        }

        static AudioTrack.Builder audioTrackSetContext(AudioTrack.Builder b, Context ctx) {
            return b.setContext(ctx);
        }

        static boolean bitmapHasGainmap(Bitmap bm) {
            return bm.hasGainmap();
        }

        static Object bitmapGetGainmap(Bitmap bm) {
            return bm.getGainmap();
        }

        static String getSystemFontFamilyName(Typeface tf) {
            return tf.getSystemFontFamilyName();
        }
    }

    private static final class Api33 {
        static final AccessibilityNodeInfo.AccessibilityAction ACTION_SHOW_TEXT_SUGGESTIONS =
                AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_TEXT_SUGGESTIONS;

        static Object intentGetParcelableExtra(Intent intent, String name, Class<?> clazz) {
            return intent.getParcelableExtra(name, clazz);
        }

        static Serializable intentGetSerializableExtra(Intent intent, String name, Class<?> clazz) {
            return intent.getSerializableExtra(name, (Class<Serializable>) clazz);
        }

        static ArrayList intentGetParcelableArrayListExtra(Intent intent, String name, Class<?> clazz) {
            return intent.getParcelableArrayListExtra(name, clazz);
        }

        static Object bundleGetParcelable(Bundle bundle, String key, Class<?> clazz) {
            return bundle.getParcelable(key, clazz);
        }

        static Object[] bundleGetParcelableArray(Bundle bundle, String key, Class<?> clazz) {
            return bundle.getParcelableArray(key, clazz);
        }

        static ArrayList bundleGetParcelableArrayList(Bundle bundle, String key, Class<?> clazz) {
            return bundle.getParcelableArrayList(key, clazz);
        }

        static Serializable bundleGetSerializable(Bundle bundle, String key, Class<?> clazz) {
            return bundle.getSerializable(key, (Class<Serializable>) clazz);
        }

        static Object parcelReadParcelable(Parcel parcel, ClassLoader loader, Class<?> clazz) {
            return parcel.readParcelable(loader, clazz);
        }

        static Object packageInfoFlagsOf(long value) {
            return PackageManager.PackageInfoFlags.of(value);
        }

        static PackageInfo getPackageInfo(PackageManager pm, String pkg, Object flags)
                throws PackageManager.NameNotFoundException {
            return pm.getPackageInfo(pkg, (PackageManager.PackageInfoFlags) flags);
        }

        static Object resolveInfoFlagsOf(long value) {
            return PackageManager.ResolveInfoFlags.of(value);
        }

        static List queryIntentActivities(PackageManager pm, Intent intent, Object flags) {
            return pm.queryIntentActivities(intent, (PackageManager.ResolveInfoFlags) flags);
        }

        static Object applicationInfoFlagsOf(long value) {
            return PackageManager.ApplicationInfoFlags.of(value);
        }

        static ApplicationInfo getApplicationInfo(PackageManager pm, String pkg, Object flags)
                throws PackageManager.NameNotFoundException {
            return pm.getApplicationInfo(pkg, (PackageManager.ApplicationInfoFlags) flags);
        }

        static Intent registerReceiver(Context ctx, BroadcastReceiver r, IntentFilter f, int flags) {
            return ctx.registerReceiver(r, f, flags);
        }

        static Intent registerReceiver(
                Context ctx, BroadcastReceiver r, IntentFilter f, String perm, Handler h, int flags) {
            return ctx.registerReceiver(r, f, perm, h, flags);
        }

        static boolean isSelectedChildViewEnabled(AbsListView v) {
            return v.isSelectedChildViewEnabled();
        }

        static void setSelectedChildViewEnabled(AbsListView v, boolean enabled) {
            v.setSelectedChildViewEnabled(enabled);
        }

        static StaticLayout.Builder setLineBreakConfig(StaticLayout.Builder b, Object config) {
            return b.setLineBreakConfig((LineBreakConfig) config);
        }

        static BoringLayout.Metrics boringLayoutIsBoring(
                CharSequence t, TextPaint p, TextDirectionHeuristic d, boolean fallback, BoringLayout.Metrics m) {
            return BoringLayout.isBoring(t, p, d, fallback, m);
        }

        static String getUniqueId(AccessibilityNodeInfo info) {
            return info.getUniqueId();
        }

        static boolean isTextSelectable(AccessibilityNodeInfo info) {
            return info.isTextSelectable();
        }

        static boolean isFallbackLineSpacingEnabled(BoringLayout layout) {
            return layout.isFallbackLineSpacingEnabled();
        }

        static boolean isFallbackLineSpacingEnabled(StaticLayout layout) {
            return layout.isFallbackLineSpacingEnabled();
        }
    }

    private static final class Api32 {
        static final AccessibilityNodeInfo.AccessibilityAction ACTION_DRAG_START =
                AccessibilityNodeInfo.AccessibilityAction.ACTION_DRAG_START;
        static final AccessibilityNodeInfo.AccessibilityAction ACTION_DRAG_DROP =
                AccessibilityNodeInfo.AccessibilityAction.ACTION_DRAG_DROP;
        static final AccessibilityNodeInfo.AccessibilityAction ACTION_DRAG_CANCEL =
                AccessibilityNodeInfo.AccessibilityAction.ACTION_DRAG_CANCEL;
    }

    private static final class Api31 {
        static final String SOC_MANUFACTURER = Build.SOC_MANUFACTURER;
        static final String SOC_MODEL = Build.SOC_MODEL;

        static int getFontWeightAdjustment(Configuration config) {
            return config.fontWeightAdjustment;
        }

        static JobInfo.Builder setExpedited(JobInfo.Builder b, boolean expedited) {
            return b.setExpedited(expedited);
        }

        static int getStopReason(JobParameters jp) {
            return jp.getStopReason();
        }

        static void setApplicationNightMode(UiModeManager um, int mode) {
            um.setApplicationNightMode(mode);
        }

        static boolean isUiContext(Context ctx) {
            return ctx.isUiContext();
        }

        static StrictMode.VmPolicy.Builder permitUnsafeIntentLaunch(StrictMode.VmPolicy.Builder b) {
            return b.permitUnsafeIntentLaunch();
        }

        static NetworkRequest.Builder setIncludeOtherUidNetworks(NetworkRequest.Builder b, boolean include) {
            return b.setIncludeOtherUidNetworks(include);
        }

        static int[] getCapabilities(NetworkRequest nr) {
            return nr.getCapabilities();
        }

        static int[] getTransportTypes(NetworkRequest nr) {
            return nr.getTransportTypes();
        }

        static AudioRecord.Builder audioRecordSetContext(AudioRecord.Builder b, Context ctx) {
            return b.setContext(ctx);
        }

        static int audioTrackSetStartThresholdInFrames(AudioTrack track, int threshold) {
            return track.setStartThresholdInFrames(threshold);
        }

        static void setBlurBehindRadius(WindowManager.LayoutParams lp, int radius) {
            lp.setBlurBehindRadius(radius);
        }

        static void clearViewTranslationCallback(View view) {
            view.clearViewTranslationCallback();
        }

        static void enableComposeViewTranslation(View view) {
            try {
                Class<?> evjClass = Class.forName("evj");
                Object callback = evjClass.getField("a").get(null);
                if (callback instanceof android.view.translation.ViewTranslationCallback) {
                    view.setViewTranslationCallback((android.view.translation.ViewTranslationCallback) callback);
                }
            } catch (Throwable ignored) {
            }
        }

        static int getConstantForFocusDirection(int direction, boolean addTouchExplorationDirection) {
            return SoundEffectConstants.getConstantForFocusDirection(direction, addTouchExplorationDirection);
        }

        static Path getCutoutPath(DisplayCutout cutout) {
            return cutout.getCutoutPath();
        }

        static boolean contentEquals(SparseArray a, SparseArray b) {
            return a.contentEquals(b);
        }

        static int contentHashCode(SparseArray a) {
            return a.contentHashCode();
        }
    }
}
