package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime helpers for System, GmsCore, OwnVersion self-read spoofing, Install Source spoofing,
 * Android Auto CarMessages, Quiet Mode, Call Recording (non-root MediaStore), and Live Call Captions (API 33+).
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerSystemAndCallsHelpers {
    private static final String QUIET_CHANNEL_ID = "zaxor_messenger_quiet_mode";
    private static final String TAG_CALL_REC_PILL = "zaxor_call_record_pill";
    private static final String TAG_CAPTIONS_VIEW = "zaxor_live_captions_overlay";

    /** Rewritten at patch time by SpoofPackageVersionPatch when spoofing versionCode. */
    private static volatile int originalVersionCode = 0;
    /** Rewritten at patch time by SpoofInstallSourcePatch. */
    private static volatile String spoofedInstallerPackage = "com.android.vending";
    /** Rewritten at patch time by GmsCoreSupportPatch. */
    private static volatile boolean gmscoreBundled = false;
    private static volatile String gmscoreVendor = "app.revanced";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-calls-io");
        t.setDaemon(true);
        return t;
    });

    // Call recording state (temp-file streamed: zero heap OOM!)
    private static final AtomicBoolean RECORDING_ACTIVE = new AtomicBoolean(false);
    private static final Object AUDIO_LOCK = new Object();
    private static File farPcmFile;
    private static File nearPcmFile;
    private static OutputStream farPcmOut;
    private static OutputStream nearPcmOut;
    private static long farPcmBytes;
    private static long nearPcmBytes;
    private static volatile int detectedSampleRate = 48000;
    private static volatile long callStartMs;
    private static volatile boolean callInProgress;
    private static final java.util.Map<View, Boolean> ATTACHED_OVERLAYS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static volatile WeakReference<TextView> activeCaptionView = new WeakReference<>(null);
    private static volatile Object activeApi33Captions;

    private MessengerSystemAndCallsHelpers() {}

    // ── Patch-time setter helpers ───────────────────────────────────────────

    public static void setOriginalVersionCode(int code) {
        if (code > 0) originalVersionCode = code;
    }

    public static void setSpoofedInstallerPackage(String pkg) {
        if (pkg != null && !pkg.isEmpty()) spoofedInstallerPackage = pkg;
    }

    public static void setGmscoreBundled(boolean bundled) {
        gmscoreBundled = bundled;
    }

    // ── Spoof Self Version-Code Reads (companion to SpoofPackageVersion) ────

    @SuppressWarnings("deprecation")
    public static int readVersionCode(PackageInfo info) {
        if (info == null) return 0;
        try {
            int orig = originalVersionCode;
            Context ctx = MessengerSettings.getAppContext();
            if (orig > 0 && ctx != null && ctx.getPackageName().equals(info.packageName)) {
                return orig;
            }
        } catch (Throwable ignored) {}
        return info.versionCode;
    }

    public static long readLongVersionCode(PackageInfo info) {
        if (info == null) return 0L;
        try {
            int orig = originalVersionCode;
            Context ctx = MessengerSettings.getAppContext();
            if (orig > 0 && ctx != null && ctx.getPackageName().equals(info.packageName)) {
                return orig;
            }
        } catch (Throwable ignored) {}
        if (Build.VERSION.SDK_INT >= 28) {
            return Api28Helper.getLongVersionCode(info);
        }
        return readVersionCode(info);
    }

    @TargetApi(28)
    private static final class Api28Helper {
        static long getLongVersionCode(PackageInfo info) {
            return info.getLongVersionCode();
        }

        static String extractPersonName(Bundle msgBundle) {
            try {
                Parcelable p = msgBundle.getParcelable("sender_person");
                if (p instanceof android.app.Person) {
                    CharSequence name = ((android.app.Person) p).getName();
                    return name != null ? name.toString() : null;
                }
            } catch (Throwable ignored) {}
            return null;
        }
    }

    // ── Spoof Install Source ────────────────────────────────────────────────

    public static String getSpoofedInstaller() {
        return spoofedInstallerPackage != null ? spoofedInstallerPackage : "com.android.vending";
    }

    public static String getSpoofedInstallerForPackage(String targetPkg, String stockResult) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.SPOOF_INSTALL_SOURCE)) {
            return stockResult;
        }
        Context ctx = MessengerSettings.getAppContext();
        String selfPkg = ctx != null ? ctx.getPackageName() : "com.facebook.orca";
        if (targetPkg != null && targetPkg.equals(selfPkg)) {
            return getSpoofedInstaller();
        }
        return stockResult;
    }

    public static int getSpoofedPackageSource() {
        return 2; // PackageInstaller.PACKAGE_SOURCE_STORE
    }

    // ── GmsCore Support ─────────────────────────────────────────────────────

    public static void setGmscoreVendor(String vendor) {
        if (vendor != null && !vendor.trim().isEmpty()) {
            gmscoreVendor = vendor.trim();
        }
    }

    public static boolean isGmscoreBundled() {
        return gmscoreBundled;
    }

    public static int gmsAvailability(int stockResult) {
        if (!gmscoreBundled) return stockResult;
        try {
            Context c = MessengerSettings.getAppContext();
            if (c != null && isPackageInstalled(c, gmscoreVendor + ".android.gms")) {
                return 0; // ConnectionResult.SUCCESS
            }
        } catch (Throwable ignored) {}
        return stockResult;
    }

    public static boolean shouldBypassPlatformCredentialManager(boolean stockAvailable) {
        if (!gmscoreBundled) return stockAvailable;
        try {
            Context c = MessengerSettings.getAppContext();
            if (c != null && isPackageInstalled(c, gmscoreVendor + ".android.gms")) {
                return false;
            }
        } catch (Throwable ignored) {}
        return stockAvailable;
    }

    private static boolean isPackageInstalled(Context ctx, String pkg) {
        try {
            ctx.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── Android Auto Messages (CarExtender + Invisible Mark-As-Read) ────────

    public static boolean allowCarExtension(boolean stock) {
        if (stock) return true;
        return MessengerSettings.isActive(MessengerPatchFeature.ANDROID_AUTO_MESSAGES);
    }

    public static void enrichCarExtensionBundle(Bundle notifExtras) {
        if (notifExtras == null || !MessengerSettings.isActive(MessengerPatchFeature.ANDROID_AUTO_MESSAGES)) {
            return;
        }
        try {
            Bundle car = notifExtras.getBundle("android.car.EXTENSIONS");
            if (car == null) return;
            Bundle conv = car.getBundle("car_conversation");
            if (conv == null) return;
            Parcelable onRead = conv.getParcelable("on_read");
            if (!(onRead instanceof PendingIntent)) return;

            Bundle invisible = car.getBundle("invisible_actions");
            if (invisible == null) {
                invisible = new Bundle();
                car.putBundle("invisible_actions", invisible);
            }
            if (invisible.containsKey("0")) return;

            Bundle actionBundle = new Bundle();
            actionBundle.putInt("icon", 0);
            actionBundle.putCharSequence("title", MessengerI18n.t("Đánh dấu đã đọc", "Mark as read"));
            actionBundle.putParcelable("actionIntent", onRead);
            actionBundle.putInt("semanticAction", 2); // SEMANTIC_ACTION_MARK_AS_READ
            actionBundle.putBoolean("showsUserInterface", false);
            Bundle extras = new Bundle();
            extras.putBoolean("android.support.allowGeneratedReplies", false);
            actionBundle.putBundle("extras", extras);
            invisible.putBundle("0", actionBundle);
            notifExtras.putBundle("android.car.EXTENSIONS", car);
        } catch (Throwable t) {
            MessengerLogger.w("enrichCarExtensionBundle skipped: " + t.getMessage());
        }
    }

    // ── Quiet Mode (Timed Break + Recurring Nightly Schedule) ───────────────

    public static boolean isQuietModeSilencingNow() {
        if (!MessengerSettings.isActive(MessengerPatchFeature.QUIET_MODE)) return false;
        long now = System.currentTimeMillis();
        long until = MessengerSettings.getQuietModeUntilMs();
        if (until == Long.MAX_VALUE || (until > 0 && now < until)) {
            return true;
        }
        if (MessengerSettings.isQuietModeDaily()) {
            Calendar cal = Calendar.getInstance();
            int curMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
            int from = MessengerSettings.getQuietModeFromMin();
            int to = MessengerSettings.getQuietModeToMin();
            if (from == to) return false;
            if (from < to) {
                return curMin >= from && curMin < to;
            }
            return curMin >= from || curMin < to;
        }
        return false;
    }

    public static boolean shouldQuietIncomingCallViaQuietMode() {
        if (!isQuietModeSilencingNow()) return false;
        return !MessengerPrivacyAndContactsHelpers.isLastIncomingCallerSpecial();
    }

    public static Notification filterMessageNotificationForQuietMode(Notification notif) {
        if (notif == null || !isQuietModeSilencingNow()) return notif;
        try {
            String sender = extractSenderFromNotification(notif);
            if (sender != null && MessengerPrivacyAndContactsHelpers.isSpecialContactName(sender)) {
                return notif;
            }
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return notif;
            ensureQuietNotificationChannel(ctx);
            Notification cloned = notif.clone();
            Notification.Builder builder = Notification.Builder.recoverBuilder(ctx, cloned);
            builder.setChannelId(QUIET_CHANNEL_ID);
            return builder.build();
        } catch (Throwable t) {
            MessengerLogger.w("QuietMode notification silence fallback: " + t.getMessage());
            return notif;
        }
    }

    private static void ensureQuietNotificationChannel(Context ctx) {
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (nm.getNotificationChannel(QUIET_CHANNEL_ID) != null) return;
            NotificationChannel ch = new NotificationChannel(
                    QUIET_CHANNEL_ID,
                    MessengerI18n.t("Chế độ Yên lặng Messenger X0R", "Messenger X0R Quiet Mode"),
                    NotificationManager.IMPORTANCE_LOW
            );
            ch.setSound(null, null);
            ch.enableVibration(false);
            ch.enableLights(false);
            nm.createNotificationChannel(ch);
        } catch (Throwable ignored) {}
    }

    private static String extractSenderFromNotification(Notification notif) {
        try {
            Bundle extras = notif.extras;
            if (extras == null) return null;
            Parcelable[] msgs = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
            if (msgs != null && msgs.length > 0 && msgs[msgs.length - 1] instanceof Bundle) {
                Bundle last = (Bundle) msgs[msgs.length - 1];
                if (Build.VERSION.SDK_INT >= 28) {
                    String personName = Api28Helper.extractPersonName(last);
                    if (personName != null && !personName.isEmpty()) return personName;
                }
                CharSequence s = last.getCharSequence("sender");
                if (s != null && s.length() > 0) return s.toString();
            }
            CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
            return title != null ? title.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── Call Recording & Live Call Captions (Shared WebRTC Java Audio Seam) ─

    public static boolean isCallAudioPipelineNeeded() {
        return MessengerSettings.isActive(MessengerPatchFeature.RECORD_CALLS)
                || (Build.VERSION.SDK_INT >= 33
                && MessengerSettings.isActive(MessengerPatchFeature.LIVE_CAPTIONS_ON_CALLS));
    }

    /**
     * Appends a lightweight dynamic-proxy OverlayConfigLayerInterface forcing WebRTC Java audio
     * when either Call Recording or Live Call Captions is enabled.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void appendJavaAudioOverlayLayer(ArrayList layers) {
        if (layers == null || !isCallAudioPipelineNeeded()) return;
        try {
            Class<?> iface = Class.forName("com.facebook.rsys.overlayconfigmanager.OverlayConfigLayerInterface");
            int expectedSchemaLen = 0x194e;
            int observedLen = -1;
            for (Object existing : layers) {
                if (existing != null && iface.isInstance(existing)) {
                    try {
                        Method gv = iface.getMethod("getValues");
                        Object vals = gv.invoke(existing);
                        if (vals instanceof int[] && ((int[]) vals).length > observedLen) {
                            observedLen = ((int[]) vals).length;
                        }
                    } catch (Throwable ignored) {}
                }
            }
            if (observedLen > 0 && observedLen != expectedSchemaLen) {
                MessengerLogger.w("OverlayConfig schema length changed (" + observedLen + " != " + expectedSchemaLen + "); skipping index override safely.");
                return;
            }
            int tableLen = observedLen > 0 ? observedLen : expectedSchemaLen;
            final int[] values = new int[tableLen];
            for (int i = 0; i < values.length; i++) values[i] = -1;
            // Override Oboe hardware bypass flags so WebRtcAudioTrack/Record Java hooks receive PCM.
            if (values.length > 0xb1d) {
                values[0xb1c] = 0;
                values[0xb1d] = 0;
            }
            Object proxy = Proxy.newProxyInstance(
                    iface.getClassLoader(),
                    new Class<?>[]{iface},
                    (p, method, args) -> {
                        String n = method.getName();
                        if ("getLayerSource".equals(n)) return 6;
                        if ("getValues".equals(n)) return values;
                        if ("logExposure".equals(n)) return null;
                        if ("toString".equals(n)) return "ZaxorJavaAudioOverlayLayer";
                        if ("hashCode".equals(n)) return System.identityHashCode(p);
                        if ("equals".equals(n)) return p == (args != null && args.length > 0 ? args[0] : null);
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) return Boolean.FALSE;
                        if (rt == int.class) return 0;
                        if (rt == long.class) return 0L;
                        if (rt == float.class) return 0f;
                        if (rt == double.class) return 0d;
                        if (rt == short.class) return (short) 0;
                        if (rt == byte.class) return (byte) 0;
                        if (rt == char.class) return '\0';
                        return null;
                    }
            );
            layers.add(proxy);
        } catch (Throwable t) {
            MessengerLogger.w("appendJavaAudioOverlayLayer skipped: " + t.getMessage());
        }
    }

    public static void onCallPlayoutStarted() {
        callInProgress = true;
        callStartMs = System.currentTimeMillis();
        if (MessengerSettings.isActive(MessengerPatchFeature.RECORD_CALLS)) {
            MAIN.post(MessengerSystemAndCallsHelpers::attachCallRecordPillToCurrent);
        }
        if (Build.VERSION.SDK_INT >= 33
                && MessengerSettings.isActive(MessengerPatchFeature.LIVE_CAPTIONS_ON_CALLS)) {
            MAIN.post(MessengerSystemAndCallsHelpers::startLiveCaptionsIfSupported);
        }
    }

    public static void onCallPlayoutStopped() {
        callInProgress = false;
        if (RECORDING_ACTIVE.compareAndSet(true, false)) {
            flushAndSaveCallRecording();
        }
        MAIN.post(() -> {
            detachCallOverlays();
            stopLiveCaptionsIfRunning();
        });
    }

    public static void onFarEndPcm(ByteBuffer buf, int bytes) {
        if (buf == null || bytes <= 0) return;
        // Infer real WebRTC 10ms mono PCM16 frame rate (320=16kHz, 640=32kHz, 960=48kHz)
        if (bytes == 960 || bytes == 1920) detectedSampleRate = 48000;
        else if (bytes == 640 || bytes == 1280) detectedSampleRate = 32000;
        else if (bytes == 320) detectedSampleRate = 16000;

        byte[] copy = null;
        if (RECORDING_ACTIVE.get()) {
            copy = copyBuffer(buf, bytes);
            synchronized (AUDIO_LOCK) {
                if (farPcmOut != null && farPcmBytes < 96L * 1024L * 1024L) {
                    try {
                        farPcmOut.write(copy, 0, copy.length);
                        farPcmBytes += copy.length;
                    } catch (Throwable ignored) {}
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 33 && activeApi33Captions != null) {
            try {
                if (copy == null) copy = copyBuffer(buf, bytes);
                Api33CaptionsHelper.feedPcm(activeApi33Captions, copy);
            } catch (Throwable ignored) {}
        }
    }

    public static void onNearEndPcm(ByteBuffer buf, int bytes) {
        if (buf == null || bytes <= 0 || !RECORDING_ACTIVE.get()) return;
        byte[] copy = copyBuffer(buf, bytes);
        synchronized (AUDIO_LOCK) {
            if (nearPcmOut != null && nearPcmBytes < 96L * 1024L * 1024L) {
                try {
                    nearPcmOut.write(copy, 0, copy.length);
                    nearPcmBytes += copy.length;
                } catch (Throwable ignored) {}
            }
        }
    }

    public static void onActivityResumedForCalls(Activity activity) {
        if (!callInProgress || activity == null) return;
        if (MessengerSettings.isActive(MessengerPatchFeature.RECORD_CALLS)) {
            attachCallRecordPill(activity);
        }
    }

    private static void attachCallRecordPillToCurrent() {
        Activity a = MessengerRuntime.getCurrentActivity();
        if (a != null) attachCallRecordPill(a);
    }

    private static void attachCallRecordPill(final Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            View existing = content.findViewWithTag(TAG_CALL_REC_PILL);
            if (existing != null) return;

            final TextView pill = new TextView(activity);
            pill.setTag(TAG_CALL_REC_PILL);
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            int px = dp(activity, 12);
            int py = dp(activity, 7);
            pill.setPadding(px, py, px, py);
            updateRecordPillStyle(activity, pill, RECORDING_ACTIVE.get());

            pill.setOnClickListener(v -> {
                if (!callInProgress) {
                    detachCallOverlays();
                    return;
                }
                if (RECORDING_ACTIVE.compareAndSet(false, true)) {
                    boolean opened;
                    synchronized (AUDIO_LOCK) {
                        opened = openTempPcmStreamsLocked(activity.getApplicationContext());
                    }
                    if (!opened) {
                        RECORDING_ACTIVE.set(false);
                        updateRecordPillStyle(activity, pill, false);
                        Toast.makeText(activity, MessengerI18n.t(
                                "Không thể tạo tệp tạm ghi âm cuộc gọi.",
                                "Failed to open temporary call recording stream."), Toast.LENGTH_SHORT).show();
                    } else {
                        updateRecordPillStyle(activity, pill, true);
                        Toast.makeText(activity, MessengerI18n.t("Đang ghi âm cuộc gọi...", "Recording call..."), Toast.LENGTH_SHORT).show();
                    }
                } else if (RECORDING_ACTIVE.compareAndSet(true, false)) {
                    updateRecordPillStyle(activity, pill, false);
                    flushAndSaveCallRecording();
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            lp.topMargin = dp(activity, 72);
            lp.rightMargin = dp(activity, 14);
            content.addView(pill, lp);
            ATTACHED_OVERLAYS.put(pill, Boolean.TRUE);
        } catch (Throwable ignored) {}
    }

    private static boolean openTempPcmStreamsLocked(Context ctx) {
        closeTempPcmStreamsLocked(true);
        if (ctx == null) return false;
        try {
            File dir = ctx.getCacheDir();
            long stamp = System.currentTimeMillis();
            farPcmFile = new File(dir, "zaxor_call_far_" + stamp + ".pcm");
            nearPcmFile = new File(dir, "zaxor_call_near_" + stamp + ".pcm");
            farPcmOut = new java.io.BufferedOutputStream(new FileOutputStream(farPcmFile), 32768);
            nearPcmOut = new java.io.BufferedOutputStream(new FileOutputStream(nearPcmFile), 32768);
            farPcmBytes = 0L;
            nearPcmBytes = 0L;
            return true;
        } catch (Throwable t) {
            closeTempPcmStreamsLocked(true);
            MessengerLogger.w("openTempPcmStreamsLocked failed: " + t.getMessage());
            return false;
        }
    }

    private static void closeTempPcmStreamsLocked(boolean deleteFiles) {
        try { if (farPcmOut != null) farPcmOut.close(); } catch (Throwable ignored) {}
        try { if (nearPcmOut != null) nearPcmOut.close(); } catch (Throwable ignored) {}
        farPcmOut = null;
        nearPcmOut = null;
        if (deleteFiles) {
            if (farPcmFile != null) {
                //noinspection ResultOfMethodCallIgnored
                farPcmFile.delete();
                farPcmFile = null;
            }
            if (nearPcmFile != null) {
                //noinspection ResultOfMethodCallIgnored
                nearPcmFile.delete();
                nearPcmFile = null;
            }
        }
    }

    private static void updateRecordPillStyle(Context ctx, TextView pill, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(ctx, 20));
        bg.setColor(active ? 0xE6D93025 : 0xCC131B2E);
        bg.setStroke(dp(ctx, 1), active ? 0xFFFF8A80 : 0x66FFFFFF);
        pill.setBackground(bg);
        pill.setText(active
                ? MessengerI18n.t("⏹ Dừng ghi âm", "⏹ Stop Rec")
                : MessengerI18n.t("⏺ Ghi âm", "⏺ Record"));
    }

    private static void detachCallOverlays() {
        List<View> views;
        synchronized (ATTACHED_OVERLAYS) {
            views = new ArrayList<>(ATTACHED_OVERLAYS.keySet());
            ATTACHED_OVERLAYS.clear();
        }
        for (View v : views) {
            if (v == null) continue;
            try {
                if (v.getParent() instanceof ViewGroup) {
                    ((ViewGroup) v.getParent()).removeView(v);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void flushAndSaveCallRecording() {
        final File farFile;
        final File nearFile;
        final int rate = detectedSampleRate;
        synchronized (AUDIO_LOCK) {
            farFile = farPcmFile;
            nearFile = nearPcmFile;
            farPcmFile = null;
            nearPcmFile = null;
            closeTempPcmStreamsLocked(false);
        }
        if ((farFile == null || !farFile.isFile() || farFile.length() == 0)
                && (nearFile == null || !nearFile.isFile() || nearFile.length() == 0)) {
            if (farFile != null) { //noinspection ResultOfMethodCallIgnored
                farFile.delete();
            }
            if (nearFile != null) { //noinspection ResultOfMethodCallIgnored
                nearFile.delete();
            }
            return;
        }
        final boolean stereo = MessengerSettings.isCallRecordingStereo();
        IO_EXEC.execute(() -> {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return;
            try {
                String name = "MessengerCall_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".wav";
                boolean saved = saveStreamedWavNonRoot(ctx, name, farFile, nearFile, rate, stereo);
                MAIN.post(() -> Toast.makeText(ctx, saved
                        ? MessengerI18n.t("Đã lưu ghi âm cuộc gọi: " + name, "Saved call recording: " + name)
                        : MessengerI18n.t("Không thể lưu tệp ghi âm cuộc gọi.", "Failed to save call recording."),
                        Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                MessengerLogger.e("flushAndSaveCallRecording error", t);
            } finally {
                if (farFile != null) { //noinspection ResultOfMethodCallIgnored
                    farFile.delete();
                }
                if (nearFile != null) { //noinspection ResultOfMethodCallIgnored
                    nearFile.delete();
                }
            }
        });
    }

    private static void streamWavToOutput(OutputStream os, File farFile, File nearFile, int sampleRate, boolean stereo) throws Exception {
        long farLen = (farFile != null && farFile.isFile()) ? farFile.length() : 0L;
        long nearLen = (nearFile != null && nearFile.isFile()) ? nearFile.length() : 0L;
        long farSamples = farLen / 2L;
        long nearSamples = nearLen / 2L;
        long frames = Math.max(farSamples, nearSamples);
        int channels = stereo ? 2 : 1;
        int dataSize = (int) Math.min(Integer.MAX_VALUE - 44L, frames * channels * 2L);

        ByteBuffer hdr = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        hdr.put(new byte[]{'R', 'I', 'F', 'F'});
        hdr.putInt(36 + dataSize);
        hdr.put(new byte[]{'W', 'A', 'V', 'E', 'f', 'm', 't', ' '});
        hdr.putInt(16);
        hdr.putShort((short) 1);
        hdr.putShort((short) channels);
        hdr.putInt(sampleRate);
        hdr.putInt(sampleRate * channels * 2);
        hdr.putShort((short) (channels * 2));
        hdr.putShort((short) 16);
        hdr.put(new byte[]{'d', 'a', 't', 'a'});
        hdr.putInt(dataSize);
        os.write(hdr.array());

        java.io.InputStream farIn = farLen > 0 ? new java.io.BufferedInputStream(new java.io.FileInputStream(farFile), 32768) : null;
        java.io.InputStream nearIn = nearLen > 0 ? new java.io.BufferedInputStream(new java.io.FileInputStream(nearFile), 32768) : null;
        try {
            byte[] fBuf = new byte[8192];
            byte[] nBuf = new byte[8192];
            byte[] outBuf = new byte[stereo ? 16384 : 8192];
            long remainingFrames = frames;
            while (remainingFrames > 0) {
                int chunkFrames = (int) Math.min(4096L, remainingFrames);
                int wantBytes = chunkFrames * 2;
                int fRead = readFullyOrZero(farIn, fBuf, wantBytes);
                int nRead = readFullyOrZero(nearIn, nBuf, wantBytes);
                int outPos = 0;
                for (int i = 0; i < chunkFrames; i++) {
                    short fs = (i * 2 + 1 < fRead) ? (short) ((fBuf[i * 2] & 0xFF) | (fBuf[i * 2 + 1] << 8)) : 0;
                    short ns = (i * 2 + 1 < nRead) ? (short) ((nBuf[i * 2] & 0xFF) | (nBuf[i * 2 + 1] << 8)) : 0;
                    if (stereo) {
                        outBuf[outPos++] = (byte) (fs & 0xFF);
                        outBuf[outPos++] = (byte) ((fs >>> 8) & 0xFF);
                        outBuf[outPos++] = (byte) (ns & 0xFF);
                        outBuf[outPos++] = (byte) ((ns >>> 8) & 0xFF);
                    } else {
                        int mixed = Math.max(-32768, Math.min(32767, (int) fs + (int) ns));
                        outBuf[outPos++] = (byte) (mixed & 0xFF);
                        outBuf[outPos++] = (byte) ((mixed >>> 8) & 0xFF);
                    }
                }
                os.write(outBuf, 0, outPos);
                remainingFrames -= chunkFrames;
            }
        } finally {
            try { if (farIn != null) farIn.close(); } catch (Throwable ignored) {}
            try { if (nearIn != null) nearIn.close(); } catch (Throwable ignored) {}
        }
    }

    private static int readFullyOrZero(java.io.InputStream is, byte[] buf, int want) throws Exception {
        if (is == null) return 0;
        int total = 0;
        while (total < want) {
            int n = is.read(buf, total, want - total);
            if (n == -1) break;
            total += n;
        }
        return total;
    }

    @SuppressLint("InlinedApi")
    private static boolean saveStreamedWavNonRoot(Context ctx, String fileName, File farFile, File nearFile, int sampleRate, boolean stereo) {
        Uri insertedUri = null;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav");
                String rel = Build.VERSION.SDK_INT >= 31
                        ? Environment.DIRECTORY_RECORDINGS + "/Messenger Calls"
                        : Environment.DIRECTORY_MUSIC + "/Messenger Calls";
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, rel);
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                insertedUri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
                if (insertedUri == null) return false;
                try (OutputStream os = cr.openOutputStream(insertedUri)) {
                    if (os == null) {
                        cr.delete(insertedUri, null, null);
                        return false;
                    }
                    streamWavToOutput(os, farFile, nearFile, sampleRate, stereo);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(insertedUri, done, null, null);
                return true;
            }
            File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Messenger Calls");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            File f = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                streamWavToOutput(fos, farFile, nearFile, sampleRate, stereo);
            }
            return true;
        } catch (Throwable t) {
            if (insertedUri != null && Build.VERSION.SDK_INT >= 29) {
                try { ctx.getContentResolver().delete(insertedUri, null, null); } catch (Throwable ignored) {}
            }
            MessengerLogger.e("saveStreamedWavNonRoot failed", t);
            return false;
        }
    }

    static byte[] buildWav(byte[] far, byte[] near, int sampleRate, boolean stereo) {
        int farSamples = far.length / 2;
        int nearSamples = near.length / 2;
        int frames = Math.max(farSamples, nearSamples);
        int channels = stereo ? 2 : 1;
        int dataSize = frames * channels * 2;
        ByteBuffer out = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN);
        out.put(new byte[]{'R', 'I', 'F', 'F'});
        out.putInt(36 + dataSize);
        out.put(new byte[]{'W', 'A', 'V', 'E', 'f', 'm', 't', ' '});
        out.putInt(16);
        out.putShort((short) 1); // PCM
        out.putShort((short) channels);
        out.putInt(sampleRate);
        out.putInt(sampleRate * channels * 2);
        out.putShort((short) (channels * 2));
        out.putShort((short) 16);
        out.put(new byte[]{'d', 'a', 't', 'a'});
        out.putInt(dataSize);
        for (int i = 0; i < frames; i++) {
            short fs = i < farSamples ? (short) ((far[i * 2] & 0xFF) | (far[i * 2 + 1] << 8)) : 0;
            short ns = i < nearSamples ? (short) ((near[i * 2] & 0xFF) | (near[i * 2 + 1] << 8)) : 0;
            if (stereo) {
                out.putShort(fs);
                out.putShort(ns);
            } else {
                int mixed = Math.max(-32768, Math.min(32767, (int) fs + (int) ns));
                out.putShort((short) mixed);
            }
        }
        return out.array();
    }

    @SuppressLint("InlinedApi")
    private static boolean saveWavNonRoot(Context ctx, String fileName, byte[] bytes) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav");
                String rel = Build.VERSION.SDK_INT >= 31
                        ? Environment.DIRECTORY_RECORDINGS + "/Messenger Calls"
                        : Environment.DIRECTORY_MUSIC + "/Messenger Calls";
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, rel);
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return false;
                try (OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) return false;
                    os.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                return true;
            }
            File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Messenger Calls");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(bytes);
            }
            return true;
        } catch (Throwable t) {
            MessengerLogger.e("saveWavNonRoot failed", t);
            return false;
        }
    }

    private static byte[] copyBuffer(ByteBuffer buf, int len) {
        int avail = Math.min(len, buf.remaining());
        byte[] out = new byte[Math.max(0, avail)];
        if (avail > 0) {
            int pos = buf.position();
            buf.get(out, 0, avail);
            buf.position(pos);
        }
        return out;
    }

    // ── Live Call Captions (Isolated @TargetApi(33)) ────────────────────────

    private static void startLiveCaptionsIfSupported() {
        if (Build.VERSION.SDK_INT < 33) return;
        Activity a = MessengerRuntime.getCurrentActivity();
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        try {
            stopLiveCaptionsIfRunning();
            ViewGroup content = a.findViewById(android.R.id.content);
            if (content == null) return;
            TextView tv = new TextView(a);
            tv.setTag(TAG_CAPTIONS_VIEW);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setPadding(dp(a, 14), dp(a, 8), dp(a, 14), dp(a, 8));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC0A0F1E);
            bg.setCornerRadius(dp(a, 12));
            tv.setBackground(bg);
            tv.setVisibility(View.GONE);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            lp.leftMargin = dp(a, 16);
            lp.rightMargin = dp(a, 16);
            lp.bottomMargin = dp(a, 120);
            content.addView(tv, lp);
            ATTACHED_OVERLAYS.put(tv, Boolean.TRUE);
            activeCaptionView = new WeakReference<>(tv);
            activeApi33Captions = Api33CaptionsHelper.start(
                    a.getApplicationContext(),
                    detectedSampleRate,
                    text -> MAIN.post(() -> {
                        TextView v = activeCaptionView.get();
                        if (v == null) return;
                        if (text == null || text.trim().isEmpty()) {
                            v.setVisibility(View.GONE);
                        } else {
                            v.setText(text.trim());
                            v.setVisibility(View.VISIBLE);
                        }
                    }),
                    () -> MAIN.post(MessengerSystemAndCallsHelpers::stopLiveCaptionsIfRunning));
        } catch (Throwable t) {
            MessengerLogger.w("LiveCaptions start skipped: " + t.getMessage());
        }
    }

    private static void stopLiveCaptionsIfRunning() {
        Object cap = activeApi33Captions;
        activeApi33Captions = null;
        if (Build.VERSION.SDK_INT >= 33 && cap != null) {
            Api33CaptionsHelper.stop(cap);
        }
    }

    @TargetApi(33)
    private static final class Api33CaptionsHelper {
        interface CaptionSink {
            void onCaption(String text);
        }

        final SpeechRecognizer recognizer;
        final ParcelFileDescriptor writeEnd;
        final FileOutputStream outStream;
        final java.util.concurrent.ArrayBlockingQueue<byte[]> pcmQueue =
                new java.util.concurrent.ArrayBlockingQueue<>(32);
        final AtomicBoolean closed = new AtomicBoolean(false);
        final Thread writerThread;

        private Api33CaptionsHelper(SpeechRecognizer r, ParcelFileDescriptor we) {
            this.recognizer = r;
            this.writeEnd = we;
            this.outStream = new FileOutputStream(we.getFileDescriptor());
            this.writerThread = new Thread(() -> {
                try {
                    while (!closed.get()) {
                        byte[] frame = pcmQueue.take();
                        if (closed.get() || frame.length == 0) break;
                        outStream.write(frame);
                    }
                } catch (Throwable ignored) {
                } finally {
                    closed.set(true);
                }
            }, "zaxor-captions-pipe");
            this.writerThread.setDaemon(true);
            this.writerThread.start();
        }

        static Object start(Context appCtx, int sampleRate, final CaptionSink sink, final Runnable onFatalError) {
            ParcelFileDescriptor[] pipe = null;
            SpeechRecognizer sr = null;
            try {
                if (appCtx == null || !SpeechRecognizer.isOnDeviceRecognitionAvailable(appCtx)) return null;
                pipe = ParcelFileDescriptor.createPipe();
                sr = SpeechRecognizer.createOnDeviceSpeechRecognizer(appCtx);
                sr.setRecognitionListener(new RecognitionListener() {
                    @Override public void onReadyForSpeech(Bundle params) {}
                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float rmsdB) {}
                    @Override public void onBufferReceived(byte[] buffer) {}
                    @Override public void onEndOfSpeech() {}
                    @Override public void onError(int error) {
                        if (onFatalError != null) onFatalError.run();
                    }
                    @Override public void onResults(Bundle results) { emit(results); }
                    @Override public void onPartialResults(Bundle partialResults) { emit(partialResults); }
                    @Override public void onSegmentResults(Bundle segmentResults) { emit(segmentResults); }
                    @Override public void onEvent(int eventType, Bundle params) {}
                    private void emit(Bundle b) {
                        if (b == null) return;
                        List<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                        if (list != null && !list.isEmpty()) sink.onCaption(list.get(0));
                    }
                });
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, pipe[0]);
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1);
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, android.media.AudioFormat.ENCODING_PCM_16BIT);
                intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, sampleRate > 0 ? sampleRate : 16000);
                intent.putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_AUDIO_SOURCE);
                sr.startListening(intent);
                // Close local read end after handing duped FD to SpeechRecognizer over Binder so EPIPE works cleanly
                try { pipe[0].close(); } catch (Throwable ignored) {}
                return new Api33CaptionsHelper(sr, pipe[1]);
            } catch (Throwable ignored) {
                if (sr != null) { try { sr.destroy(); } catch (Throwable ignored2) {} }
                if (pipe != null) {
                    try { pipe[0].close(); } catch (Throwable ignored2) {}
                    try { pipe[1].close(); } catch (Throwable ignored2) {}
                }
                return null;
            }
        }

        static void feedPcm(Object obj, byte[] pcm) {
            if (!(obj instanceof Api33CaptionsHelper) || pcm == null || pcm.length == 0) return;
            Api33CaptionsHelper h = (Api33CaptionsHelper) obj;
            if (h.closed.get()) return;
            // Non-blocking offer on WebRTC real-time audio thread: drop frame if recognizer lags
            h.pcmQueue.offer(pcm);
        }

        static void stop(Object obj) {
            if (!(obj instanceof Api33CaptionsHelper)) return;
            Api33CaptionsHelper h = (Api33CaptionsHelper) obj;
            h.closed.set(true);
            h.pcmQueue.clear();
            h.pcmQueue.offer(new byte[0]);
            h.writerThread.interrupt();
            try { h.recognizer.stopListening(); } catch (Throwable ignored) {}
            try { h.recognizer.destroy(); } catch (Throwable ignored) {}
            try { h.outStream.close(); } catch (Throwable ignored) {}
            try { h.writeEnd.close(); } catch (Throwable ignored) {}
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }
}
