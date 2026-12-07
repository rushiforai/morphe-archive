package app.zaxor.extension.messenger;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pure-Java 100% non-root runtime bridge for Zaxor Messenger X0R Quicksnap & View Once features:
 * <ul>
 *   <li>Unlimited replay & anti-seen protection for Quicksnap and View Once (Classic, GraphQL, E2EE/MSYS)</li>
 *   <li>1-tap non-root MediaStore gallery saving (JPEG/PNG/WebP/MP4) with optional swipe-aware Auto-Save</li>
 *   <li>1-tap Select All / Clear All with automatic multi-page pagination for Quicksnap audience pickers</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class MessengerQuicksnapHelpers {
    private static final String TAG_SAVE_PILL = "zaxor_messenger_qs_save_pill";
    private static final String TAG_SELECT_ALL_PILL = "zaxor_messenger_qs_select_all_pill";
    private static final long MAX_DOWNLOAD_BYTES = 100L * 1024L * 1024L;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_AUTO_PAGES = 8;
    private static final int MAX_LOADING_POLL_TICKS = 6;
    private static final int MAX_SELECT_ALL_USERS = 800;
    private static final long PAGE_POLL_DELAY_MS = 550L;
    private static final long AUTOSAVE_POLL_DELAY_MS = 850L;
    private static final int MAX_AUTOSAVE_HISTORY = 256;
    private static final int MAX_PICKER_STACK = 4;

    private static volatile Handler mainHandler;
    private static final ExecutorService SAVE_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-QuicksnapSave");
        t.setDaemon(true);
        return t;
    });

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper != null) {
                h = new Handler(looper);
                mainHandler = h;
            }
        }
        return h;
    }

    private static void postMain(Runnable action) {
        Handler h = getMainHandler();
        if (h != null) {
            h.post(action);
        }
    }

    private static void postMainDelayed(Runnable action, long delayMs) {
        Handler h = getMainHandler();
        if (h != null) {
            h.postDelayed(action, delayMs);
        }
    }

    private static void removeMainCallbacks(Runnable action) {
        Handler h = getMainHandler();
        if (h != null && action != null) {
            h.removeCallbacks(action);
        }
    }

    private static final Set<String> AUTO_SAVED_URLS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final AtomicInteger PAGINATION_GEN = new AtomicInteger(0);

    /** Populated structurally at patch time from ListEditor.onCreate & L3i.render (zero hardcoded X.*). */
    private static volatile String audienceRowClassName;
    private static volatile String audienceRowSelectedFieldName;
    private static volatile String audienceSearchModeFieldName;

    /** Small LIFO stack supporting nested AudiencePicker -> ListEditor / HideFrom pickers. */
    private static final Deque<PickerBinding> PICKER_STACK = new ArrayDeque<>(MAX_PICKER_STACK);

    static final class PickerBinding {
        final WeakReference<Object> mainRowsFlow;
        volatile WeakReference<Object> searchRowsFlow;
        volatile WeakReference<Object> uiStateFlow;
        volatile WeakReference<Object> isLoadingMoreFlow;
        volatile WeakReference<Object> onToggleFn3;
        volatile WeakReference<Object> onLoadMoreFn0 = new WeakReference<>(null);

        PickerBinding(Object mainFlow, Object searchFlow, Object uiState, Object isLoadingMore, Object onToggle) {
            this.mainRowsFlow = new WeakReference<>(mainFlow);
            this.searchRowsFlow = new WeakReference<>(searchFlow);
            this.uiStateFlow = new WeakReference<>(uiState);
            this.isLoadingMoreFlow = new WeakReference<>(isLoadingMore);
            this.onToggleFn3 = new WeakReference<>(onToggle);
        }

        void updateInPlace(Object searchFlow, Object uiState, Object isLoadingMore, Object onToggle) {
            this.searchRowsFlow = new WeakReference<>(searchFlow);
            this.uiStateFlow = new WeakReference<>(uiState);
            this.isLoadingMoreFlow = new WeakReference<>(isLoadingMore);
            this.onToggleFn3 = new WeakReference<>(onToggle);
        }
    }

    /** Extracted media descriptor ready for non-root gallery saving. */
    public static final class ResolvedMedia {
        public final String uriOrUrl;
        public final boolean isVideo;
        public final String subfolder;

        public ResolvedMedia(String uriOrUrl, boolean isVideo, String subfolder) {
            this.uriOrUrl = uriOrUrl;
            this.isVideo = isVideo;
            this.subfolder = subfolder;
        }
    }

    private static final class DetectedFormat {
        final boolean isVideo;
        final String ext;
        final String mime;

        DetectedFormat(boolean isVideo, String ext, String mime) {
            this.isVideo = isVideo;
            this.ext = ext;
            this.mime = mime;
        }
    }

    private MessengerQuicksnapHelpers() {}

    // ── Live Feature Gates (Lock-Free O(1)) ─────────────────────────────────

    public static boolean shouldKeepQuicksnapAndViewOnce() {
        return MessengerSettings.isActive(MessengerPatchFeature.QUICKSNAP_VIEWONCE_REPLAY);
    }

    /**
     * Guards ExecuteEphemeralMediaAction (action_type = "SEEN" | "REPLAY" | "SCREENSHOT"):
     * - "SCREENSHOT" is blocked whenever either Allow Screenshots OR Keep Quicksnap/ViewOnce is ON.
     * - "SEEN" / "REPLAY" are blocked whenever Keep Quicksnap/ViewOnce is ON.
     */
    public static boolean shouldBlockEphemeralAction(String actionType) {
        if ("SCREENSHOT".equalsIgnoreCase(actionType)) {
            return MessengerRuntime.shouldBlockScreenshotDetection() || shouldKeepQuicksnapAndViewOnce();
        }
        return shouldKeepQuicksnapAndViewOnce();
    }

    public static boolean shouldSaveQuicksnapAndViewOnce() {
        return MessengerSettings.isActive(MessengerPatchFeature.SAVE_QUICKSNAP_VIEWONCE);
    }

    public static boolean shouldShowQuicksnapSelectAll() {
        return MessengerSettings.isActive(MessengerPatchFeature.QUICKSNAP_SELECT_ALL);
    }

    // ── E2EE MediaViewFragment View Once Unlock & Screenshot Bypass ─────────

    public static void onMediaViewFragmentCreated(Object fragment) {
        if (fragment == null) return;
        try {
            Method getArgs = fragment.getClass().getMethod("getArguments");
            Object argsObj = getArgs.invoke(fragment);
            if (!(argsObj instanceof Bundle)) return;
            sanitizeMediaViewerBundle((Bundle) argsObj);
        } catch (Throwable t) {
            MessengerLogger.w("onMediaViewFragmentCreated skipped: " + t.getMessage());
        }
    }

    public static void sanitizeMediaViewerBundle(Bundle args) {
        if (args == null) return;
        try {
            if (MessengerRuntime.shouldAllowScreenshots()
                    && args.getBoolean("should_block_screenshots", false)) {
                args.putBoolean("should_block_screenshots", false);
            }
            if (shouldSaveQuicksnapAndViewOnce()
                    && args.getBoolean("is_view_once_message", false)) {
                args.putBoolean("should_make_media_viewer_read_only", false);
                args.putBoolean("should_hide_forward_button", false);
                args.putBoolean("is_view_once_message", false);
            }
        } catch (Throwable t) {
            MessengerLogger.w("sanitizeMediaViewerBundle skipped: " + t.getMessage());
        }
    }

    // ── Floating Save Pill: Quicksnap Viewer & Legacy View Once Viewer ──────

    public static void attachQuicksnapSaveOverlay(final Object fragment, final View rootView) {
        if (fragment == null || rootView == null || !shouldSaveQuicksnapAndViewOnce()) return;
        final WeakReference<Object> fragRef = new WeakReference<>(fragment);
        final Runnable[] autoSavePollRef = new Runnable[1];
        rootView.post(() -> {
            try {
                if (!rootView.isAttachedToWindow()) return;
                Object f = fragRef.get();
                if (f == null) return;
                Context ctx = rootView.getContext();
                if (ctx == null) return;

                TextView pill = buildFloatingPill(
                        ctx,
                        TAG_SAVE_PILL,
                        MessengerI18n.t("💾 Lưu", "💾 Save"),
                        0xD9121722,
                        0x88FFFFFF
                );
                installDraggableClick(pill, () -> triggerQuicksnapSave(ctx.getApplicationContext(), fragRef.get(), false));

                attachManagedOverlay(
                        rootView,
                        pill,
                        Gravity.TOP | Gravity.END,
                        0, dp(ctx, 102), dp(ctx, 14), 0,
                        () -> removeMainCallbacks(autoSavePollRef[0])
                );

                // Swipe-aware Auto-Save watcher: reads ViewModel StateFlow directly (zero dependency on Redex-stripped ViewPager2 methods)
                final String[] lastAutoUrl = new String[1];
                final Runnable poll = new Runnable() {
                    @Override
                    public void run() {
                        if (!rootView.isAttachedToWindow()) return;
                        Object cur = fragRef.get();
                        if (cur == null) return;
                        if (shouldSaveQuicksnapAndViewOnce() && MessengerSettings.isQuicksnapAutoSaveEnabled()) {
                            ResolvedMedia media = extractQuicksnapMedia(cur);
                            if (media != null && media.uriOrUrl != null && !media.uriOrUrl.isEmpty()
                                    && !media.uriOrUrl.equals(lastAutoUrl[0])) {
                                lastAutoUrl[0] = media.uriOrUrl;
                                if (AUTO_SAVED_URLS.size() >= MAX_AUTOSAVE_HISTORY) {
                                    AUTO_SAVED_URLS.clear();
                                }
                                if (AUTO_SAVED_URLS.add(media.uriOrUrl)) {
                                    saveMediaAsync(ctx.getApplicationContext(), media, true);
                                }
                            }
                            postMainDelayed(this, AUTOSAVE_POLL_DELAY_MS);
                        }
                    }
                };
                autoSavePollRef[0] = poll;
                if (MessengerSettings.isQuicksnapAutoSaveEnabled()) {
                    postMainDelayed(poll, 900L);
                }
            } catch (Throwable t) {
                MessengerLogger.w("attachQuicksnapSaveOverlay error: " + t.getMessage());
            }
        });
    }

    public static void attachEphemeralSaveOverlay(final Object fragment, final View rootView) {
        if (fragment == null || rootView == null || !shouldSaveQuicksnapAndViewOnce()) return;
        final WeakReference<Object> fragRef = new WeakReference<>(fragment);
        rootView.post(() -> {
            try {
                if (!rootView.isAttachedToWindow()) return;
                Object f = fragRef.get();
                if (f == null) return;
                Context ctx = rootView.getContext();
                if (ctx == null) return;

                TextView pill = buildFloatingPill(
                        ctx,
                        TAG_SAVE_PILL,
                        MessengerI18n.t("💾 Lưu", "💾 Save"),
                        0xD9121722,
                        0x88FFFFFF
                );
                installDraggableClick(pill, () -> triggerEphemeralSave(ctx.getApplicationContext(), fragRef.get()));

                attachManagedOverlay(
                        rootView,
                        pill,
                        Gravity.TOP | Gravity.END,
                        0, dp(ctx, 102), dp(ctx, 14), 0,
                        null
                );
            } catch (Throwable t) {
                MessengerLogger.w("attachEphemeralSaveOverlay error: " + t.getMessage());
            }
        });
    }

    private static void triggerQuicksnapSave(final Context appCtx, final Object fragment, final boolean isAuto) {
        if (appCtx == null || fragment == null) return;
        ResolvedMedia media = extractQuicksnapMedia(fragment);
        if (media == null || media.uriOrUrl == null || media.uriOrUrl.isEmpty()) {
            if (!isAuto) {
                showToast(appCtx, MessengerI18n.t(
                        "Không tìm thấy ảnh/video Quicksnap để lưu.",
                        "Could not locate active Quicksnap media."));
            }
            return;
        }
        if (isAuto) {
            if (AUTO_SAVED_URLS.size() >= MAX_AUTOSAVE_HISTORY) {
                AUTO_SAVED_URLS.clear();
            }
            if (!AUTO_SAVED_URLS.add(media.uriOrUrl)) {
                return;
            }
        }
        saveMediaAsync(appCtx, media, isAuto);
    }

    private static void triggerEphemeralSave(final Context appCtx, final Object fragment) {
        if (appCtx == null || fragment == null) return;
        ResolvedMedia media = extractEphemeralMedia(fragment);
        if (media == null || media.uriOrUrl == null || media.uriOrUrl.isEmpty()) {
            showToast(appCtx, MessengerI18n.t(
                    "Không tìm thấy ảnh/video Xem 1 lần để lưu.",
                    "Could not locate active View Once media."));
            return;
        }
        saveMediaAsync(appCtx, media, false);
    }

    // ── Reflection-Safe Media Extraction (Zero Hardcoded X.* Names) ─────────

    static ResolvedMedia extractQuicksnapMedia(Object fragment) {
        if (fragment == null) return null;
        try {
            Object vm = resolveViewerViewModel(fragment);
            if (vm != null) {
                Object mediaObj = extractMediaFromViewerViewModel(vm);
                if (mediaObj != null) {
                    ResolvedMedia resolved = resolveFromQuicksnapMediaObject(mediaObj);
                    if (resolved != null) return resolved;
                }
            }
            Object mediaObj = findQuicksnapMediaRecursive(fragment, 0, new HashSet<>());
            if (mediaObj != null) {
                return resolveFromQuicksnapMediaObject(mediaObj);
            }
        } catch (Throwable t) {
            MessengerLogger.w("extractQuicksnapMedia error: " + t.getMessage());
        }
        return null;
    }

    private static Object resolveViewerViewModel(Object fragment) {
        try {
            for (Method m : fragment.getClass().getDeclaredMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                if (Modifier.isStatic(m.getModifiers())) continue;
                Class<?> ret = m.getReturnType();
                if (ret == void.class || ret.isPrimitive()) continue;
                if (isViewModelClass(ret)) {
                    m.setAccessible(true);
                    Object vm = m.invoke(fragment);
                    if (vm != null) return vm;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean isViewModelClass(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            if ("androidx.lifecycle.ViewModel".equals(c.getName())) return true;
        }
        return false;
    }

    private static Object extractMediaFromViewerViewModel(Object vm) {
        try {
            for (Class<?> c = vm.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object val = f.get(vm);
                    if (val == null) continue;
                    Object flowVal = readStateFlowValue(val);
                    if (flowVal == null) continue;
                    Object media = extractMediaFromViewerState(flowVal);
                    if (media != null) return media;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object extractMediaFromViewerState(Object stateObj) {
        try {
            List<?> items = null;
            String currentId = null;
            for (Field f : stateObj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(stateObj);
                if (v instanceof List<?> && !((List<?>) v).isEmpty()) {
                    items = (List<?>) v;
                } else if (v instanceof String && !((String) v).isEmpty()) {
                    currentId = (String) v;
                }
            }
            if (items == null || items.isEmpty()) return null;

            if (currentId != null) {
                for (Object item : items) {
                    if (item != null && containsStringId(item, currentId, 0)) {
                        Object media = findQuicksnapMediaRecursive(item, 0, new HashSet<>());
                        if (media != null) return media;
                    }
                }
            }
            for (Object item : items) {
                Object media = findQuicksnapMediaRecursive(item, 0, new HashSet<>());
                if (media != null) return media;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean containsStringId(Object obj, String targetId, int depth) {
        if (obj == null || depth > 2) return false;
        try {
            for (Field f : obj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(obj);
                if (targetId.equals(v)) return true;
                if (v != null && depth < 2 && !isSimpleType(v.getClass())) {
                    if (containsStringId(v, targetId, depth + 1)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static Object findQuicksnapMediaRecursive(Object obj, int depth, Set<Integer> visited) {
        if (obj == null || depth > 3) return null;
        int id = System.identityHashCode(obj);
        if (!visited.add(id)) return null;
        String name = obj.getClass().getName();
        if (name.endsWith(".MsgrQuicksnapMedia")) {
            return obj;
        }
        if (isSimpleType(obj.getClass()) || obj instanceof View || obj instanceof Context) {
            return null;
        }
        try {
            for (Field f : obj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (ft.isPrimitive() || ft == String.class) continue;
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v == null) continue;
                if (v.getClass().getName().endsWith(".MsgrQuicksnapMedia")) {
                    return v;
                }
                if (depth < 2 && !isSimpleType(v.getClass())
                        && !(v instanceof Collection<?>) && !(v instanceof Map<?, ?>)) {
                    Object nested = findQuicksnapMediaRecursive(v, depth + 1, visited);
                    if (nested != null) return nested;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static ResolvedMedia resolveFromQuicksnapMediaObject(Object mediaObj) {
        if (mediaObj == null) return null;
        boolean isVideo = false;
        List<String> allUrls = new ArrayList<>();
        List<String> imageUrls = new ArrayList<>();
        String videoCandidate = null;
        String lastFullImageCandidate = null;
        try {
            for (Field f : mediaObj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(mediaObj);
                if (val == null) continue;
                if (val instanceof Enum<?> && f.getType().getName().endsWith("MediaType")) {
                    isVideo = "VIDEO".equalsIgnoreCase(((Enum<?>) val).name());
                } else if (val instanceof String) {
                    String s = ((String) val).trim();
                    if (isMediaUriOrUrl(s)) {
                        allUrls.add(s);
                        String low = s.toLowerCase(Locale.US);
                        if (low.contains(".mp4") || low.contains("video") || low.contains("mime_type=video")) {
                            videoCandidate = s;
                        } else {
                            imageUrls.add(s);
                            if (!looksLikeThumbnailUrl(low)) {
                                // ART iterates fields alphabetically (A08 preview -> A0A full-res), so prefer the LAST non-thumb URL
                                lastFullImageCandidate = s;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}

        if (allUrls.isEmpty()) return null;
        String chosen;
        if (isVideo) {
            chosen = videoCandidate != null ? videoCandidate : allUrls.get(allUrls.size() - 1);
        } else {
            if (lastFullImageCandidate != null) {
                chosen = lastFullImageCandidate;
            } else if (!imageUrls.isEmpty()) {
                chosen = imageUrls.get(imageUrls.size() - 1);
            } else {
                chosen = allUrls.get(allUrls.size() - 1);
            }
        }
        return new ResolvedMedia(chosen, isVideo, "Quicksnap");
    }

    private static boolean looksLikeThumbnailUrl(String lowerUrl) {
        return lowerUrl.contains("100x100")
                || lowerUrl.contains("240x240")
                || lowerUrl.contains("320x320")
                || lowerUrl.contains("thumb")
                || lowerUrl.contains("preview");
    }

    static ResolvedMedia extractEphemeralMedia(Object fragment) {
        if (fragment == null) return null;
        try {
            List<Object> candidates = new ArrayList<>();
            collectMediaResources(fragment, 0, new HashSet<>(), candidates);
            for (Object mr : candidates) {
                ResolvedMedia resolved = resolveFromMediaResource(mr);
                if (resolved != null) return resolved;
            }
        } catch (Throwable t) {
            MessengerLogger.w("extractEphemeralMedia error: " + t.getMessage());
        }
        return null;
    }

    private static void collectMediaResources(Object obj, int depth, Set<Integer> visited, List<Object> out) {
        if (obj == null || depth > 4 || !out.isEmpty()) return;
        if (!visited.add(System.identityHashCode(obj))) return;
        String clsName = obj.getClass().getName();
        if (clsName.endsWith(".MediaResource")) {
            out.add(obj);
            return;
        }
        if (isSimpleType(obj.getClass()) || obj instanceof View || obj instanceof Context) return;
        try {
            List<?> listField = null;
            int idxField = 0;
            boolean hasIdx = false;
            for (Field f : obj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(obj);
                if (f.getType() == int.class && !hasIdx) {
                    idxField = (Integer) v;
                    hasIdx = true;
                } else if (v instanceof List<?> && listField == null && !((List<?>) v).isEmpty()) {
                    listField = (List<?>) v;
                }
            }
            if (listField != null && hasIdx && idxField >= 0 && idxField < listField.size()) {
                Object activeItem = listField.get(idxField);
                collectMediaResources(activeItem, depth + 1, visited, out);
                if (!out.isEmpty()) return;
            }

            for (Field f : obj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (ft.isPrimitive() || ft == String.class) continue;
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v == null) continue;
                if (v.getClass().getName().endsWith(".MediaResource")) {
                    out.add(v);
                    return;
                }
                if (!(v instanceof Collection<?>) && !(v instanceof Map<?, ?>)) {
                    collectMediaResources(v, depth + 1, visited, out);
                    if (!out.isEmpty()) return;
                }
            }
        } catch (Throwable ignored) {}
    }

    static ResolvedMedia resolveFromMediaResource(Object mr) {
        if (mr == null) return null;
        boolean isVideo = false;
        String bestUri = null;
        int bestScore = -1;
        try {
            for (Class<?> c = mr.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object v = f.get(mr);
                    if (v == null) continue;
                    if (v instanceof Enum<?>) {
                        String n = ((Enum<?>) v).name().toUpperCase(Locale.US);
                        if ("VIDEO".equals(n) || "ENCRYPTED_VIDEO".equals(n)) {
                            isVideo = true;
                        }
                    } else if (v instanceof String) {
                        String s = (String) v;
                        if (s.startsWith("video/")) {
                            isVideo = true;
                        }
                    } else if (v instanceof Uri) {
                        String s = v.toString();
                        int score = uriPriorityScore(s);
                        if (score > bestScore) {
                            bestScore = score;
                            bestUri = s;
                            if (s.toLowerCase(Locale.US).contains(".mp4")) {
                                isVideo = true;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return bestUri != null ? new ResolvedMedia(bestUri, isVideo, "ViewOnce") : null;
    }

    static int uriPriorityScore(String s) {
        if (!isMediaUriOrUrl(s)) return -1;
        if (s.startsWith("file://")) return 3;
        if (s.startsWith("content://") || s.startsWith("/")) return 2;
        if (s.startsWith("https://")) return 1;
        if (s.startsWith("http://")) return 0;
        return -1;
    }

    /** Pure string prefix check — never touches disk on the UI thread. */
    static boolean isMediaUriOrUrl(String s) {
        if (s == null || s.length() < 8) return false;
        if (s.startsWith("https://") || s.startsWith("http://")
                || s.startsWith("file://") || s.startsWith("content://")) {
            return true;
        }
        return s.startsWith("/data/") || s.startsWith("/storage/") || s.startsWith("/sdcard/");
    }

    // ── Non-Root Scoped Storage Gallery Saver (MediaStore API 28-36) ────────

    private static void saveMediaAsync(final Context appCtx, final ResolvedMedia media, final boolean silent) {
        if (!silent) {
            showToast(appCtx, MessengerI18n.t("⏳ Đang lưu...", "⏳ Saving..."));
        }
        SAVE_EXEC.execute(() -> {
            File tempFile = null;
            try {
                tempFile = fetchToTempFile(appCtx, media.uriOrUrl, media.isVideo);
                if (tempFile == null || !tempFile.isFile() || tempFile.length() == 0L) {
                    throw new IOException("Empty media payload");
                }
                DetectedFormat fmt = detectMediaFormat(tempFile, media.isVideo);
                Uri savedUri = writeToMediaStore(appCtx, tempFile, fmt, media.subfolder);
                if (savedUri == null) {
                    throw new IOException("MediaStore insert returned null");
                }
                MessengerLogger.i("Saved " + media.subfolder + " media (" + fmt.mime + ") -> " + savedUri);
                showToast(appCtx, fmt.isVideo
                        ? MessengerI18n.t("✓ Đã lưu video vào thư viện!", "✓ Saved video to gallery!")
                        : MessengerI18n.t("✓ Đã lưu ảnh vào thư viện!", "✓ Saved photo to gallery!"));
            } catch (Throwable t) {
                if (silent) {
                    AUTO_SAVED_URLS.remove(media.uriOrUrl);
                }
                MessengerLogger.e("saveMediaAsync failed", t);
                if (!silent) {
                    showToast(appCtx, MessengerI18n.t(
                            "✕ Lưu thất bại: " + localizeSaveError(t),
                            "✕ Save failed: " + localizeSaveError(t)));
                }
            } finally {
                if (tempFile != null) {
                    //noinspection ResultOfMethodCallIgnored
                    tempFile.delete();
                }
            }
        });
    }

    static String localizeSaveError(Throwable t) {
        String raw = (t == null || t.getMessage() == null) ? "" : t.getMessage();
        if (raw.contains("Empty media payload")) {
            return MessengerI18n.t("Dữ liệu ảnh/video trống.", "Empty media payload.");
        }
        if (raw.contains("100MB safety cap")) {
            return MessengerI18n.t("Tệp vượt quá giới hạn an toàn 100MB.", "File exceeds 100MB safety cap.");
        }
        if (raw.contains("MediaStore") || raw.contains("writable storage")) {
            return MessengerI18n.t("Không thể ghi vào thư viện ảnh.", "Could not write to gallery.");
        }
        if (raw.startsWith("HTTP ")) {
            return MessengerI18n.t("Liên kết đã hết hạn hoặc máy chủ từ chối (" + raw + ").",
                    "Link expired or server rejected (" + raw + ").");
        }
        if (raw.contains("Too many redirects")) {
            return MessengerI18n.t("Chuyển hướng liên kết quá giới hạn.", "Too many redirects.");
        }
        return raw.isEmpty()
                ? MessengerI18n.t("Lỗi kết nối hoặc lưu trữ.", "Network or storage error.")
                : raw;
    }

    private static File fetchToTempFile(Context ctx, String uriOrUrl, boolean isVideo) throws IOException {
        File cacheDir = ctx.getCacheDir();
        File tmp = File.createTempFile("zaxor_qs_", isVideo ? ".mp4" : ".bin", cacheDir);
        try {
            if (uriOrUrl.startsWith("http://") || uriOrUrl.startsWith("https://")) {
                String currentUrl = uriOrUrl;
                HttpURLConnection conn = null;
                try {
                    for (int hop = 0; hop < 5; hop++) {
                        conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                        conn.setReadTimeout(READ_TIMEOUT_MS);
                        conn.setInstanceFollowRedirects(false);
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) MessengerX0R");
                        if (currentUrl.startsWith("https://")) {
                            try {
                                String cookie = CookieManager.getInstance().getCookie(currentUrl);
                                if (cookie != null && !cookie.isEmpty()) {
                                    conn.setRequestProperty("Cookie", cookie);
                                }
                            } catch (Throwable ignored) {}
                        }
                        int code = conn.getResponseCode();
                        if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                            String loc = conn.getHeaderField("Location");
                            conn.disconnect();
                            conn = null;
                            if (loc == null || loc.isEmpty()) {
                                throw new IOException("HTTP " + code);
                            }
                            URL nextUrl = new URL(new URL(currentUrl), loc);
                            String proto = nextUrl.getProtocol();
                            if (!"https".equalsIgnoreCase(proto) && !"http".equalsIgnoreCase(proto)) {
                                throw new IOException("Unsupported redirect scheme");
                            }
                            currentUrl = nextUrl.toString();
                            continue;
                        }
                        if (code < 200 || code >= 300 || code == 204) {
                            throw new IOException("HTTP " + code);
                        }
                        try (InputStream in = new BufferedInputStream(conn.getInputStream());
                             OutputStream out = new FileOutputStream(tmp)) {
                            copyBounded(in, out, MAX_DOWNLOAD_BYTES);
                        }
                        return tmp;
                    }
                    throw new IOException("Too many redirects");
                } finally {
                    if (conn != null) conn.disconnect();
                }
            } else if (uriOrUrl.startsWith("content://")) {
                try (InputStream in = ctx.getContentResolver().openInputStream(Uri.parse(uriOrUrl));
                     OutputStream out = new FileOutputStream(tmp)) {
                    if (in == null) throw new IOException("Cannot open content URI");
                    copyBounded(in, out, MAX_DOWNLOAD_BYTES);
                }
            } else {
                String path = uriOrUrl.startsWith("file://") ? Uri.parse(uriOrUrl).getPath() : uriOrUrl;
                if (path == null) throw new IOException("Invalid local path");
                File local = new File(path);
                if (!local.isFile()) throw new IOException("Local media file missing");
                try (InputStream in = new FileInputStream(local);
                     OutputStream out = new FileOutputStream(tmp)) {
                    copyBounded(in, out, MAX_DOWNLOAD_BYTES);
                }
            }
            return tmp;
        } catch (Throwable err) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            if (err instanceof IOException) throw (IOException) err;
            throw new IOException(err.getMessage(), err);
        }
    }

    static DetectedFormat detectMediaFormat(File file, boolean hintVideo) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] h = new byte[12];
            int n = fis.read(h);
            if (n >= 12 && h[4] == 'f' && h[5] == 't' && h[6] == 'y' && h[7] == 'p') {
                String brand = new String(h, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).toLowerCase(Locale.US);
                if ("heic".equals(brand) || "heix".equals(brand) || "mif1".equals(brand) || "msf1".equals(brand)) {
                    return new DetectedFormat(false, ".heic", "image/heic");
                }
                if ("avif".equals(brand)) {
                    return new DetectedFormat(false, ".avif", "image/avif");
                }
                return new DetectedFormat(true, ".mp4", "video/mp4");
            }
            if (n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                    && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') {
                return new DetectedFormat(false, ".webp", "image/webp");
            }
            if (n >= 4 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') {
                return new DetectedFormat(false, ".png", "image/png");
            }
        } catch (IOException ignored) {}
        return hintVideo
                ? new DetectedFormat(true, ".mp4", "video/mp4")
                : new DetectedFormat(false, ".jpg", "image/jpeg");
    }

    private static Uri writeToMediaStore(Context ctx, File src, DetectedFormat fmt, String subfolder) throws IOException {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
        String fileName = "MessengerX0R_" + subfolder + "_" + stamp + fmt.ext;
        String baseDir = fmt.isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES;
        String relPath = baseDir + "/MessengerX0R/" + subfolder;

        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, fmt.mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);

            Uri collection = fmt.isVideo
                    ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Uri itemUri = resolver.insert(collection, cv);
            if (itemUri == null) return null;
            try (InputStream in = new FileInputStream(src);
                 OutputStream out = resolver.openOutputStream(itemUri)) {
                if (out == null) throw new IOException("Cannot open MediaStore output stream");
                copyBounded(in, out, MAX_DOWNLOAD_BYTES);
            } catch (Throwable err) {
                try { resolver.delete(itemUri, null, null); } catch (Throwable ignored) {}
                if (err instanceof IOException) throw (IOException) err;
                throw new IOException(err.getMessage(), err);
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(itemUri, done, null, null);
            return itemUri;
        }

        // API 28 fallback: try standard public Pictures/Movies folder, fall back cleanly to app-private external/internal storage
        File dst = null;
        File candidate = null;
        try {
            File publicRoot = Environment.getExternalStoragePublicDirectory(baseDir);
            if (publicRoot != null) {
                File pubDir = new File(new File(publicRoot, "MessengerX0R"), subfolder);
                if (pubDir.exists() || pubDir.mkdirs()) {
                    candidate = new File(pubDir, fileName);
                    try (InputStream in = new FileInputStream(src);
                         OutputStream out = new FileOutputStream(candidate)) {
                        copyBounded(in, out, MAX_DOWNLOAD_BYTES);
                    }
                    dst = candidate;
                }
            }
        } catch (SecurityException | IOException ignored) {
            if (candidate != null) {
                //noinspection ResultOfMethodCallIgnored
                candidate.delete();
            }
            dst = null;
        }
        if (dst == null) {
            File extBase = ctx.getExternalFilesDir(baseDir);
            File fallbackRoot = extBase != null ? extBase : ctx.getFilesDir();
            if (fallbackRoot == null) throw new IOException("No writable storage directory");
            File fallbackDir = new File(fallbackRoot, subfolder);
            //noinspection ResultOfMethodCallIgnored
            fallbackDir.mkdirs();
            dst = new File(fallbackDir, fileName);
            try (InputStream in = new FileInputStream(src);
                 OutputStream out = new FileOutputStream(dst)) {
                copyBounded(in, out, MAX_DOWNLOAD_BYTES);
            }
        }
        try {
            MediaScannerConnection.scanFile(ctx, new String[]{dst.getAbsolutePath()}, new String[]{fmt.mime}, null);
        } catch (Throwable ignored) {}
        return Uri.fromFile(dst);
    }

    private static void copyBounded(InputStream in, OutputStream out, long maxBytes) throws IOException {
        byte[] buf = new byte[16_384];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) throw new IOException("Media exceeds 100MB safety cap");
            out.write(buf, 0, n);
        }
        out.flush();
    }

    // ── Quicksnap Select All / Clear All (Both AudiencePicker & ListEditor) ─

    public static void registerAudienceRowMeta(String rowClassFqcn, String selectedFieldName) {
        registerAudienceRowMeta(rowClassFqcn, selectedFieldName, null);
    }

    public static void registerAudienceRowMeta(String rowClassFqcn, String selectedFieldName, String searchModeFieldName) {
        if (rowClassFqcn != null && !rowClassFqcn.isEmpty()) {
            audienceRowClassName = rowClassFqcn;
        }
        if (selectedFieldName != null && !selectedFieldName.isEmpty()) {
            audienceRowSelectedFieldName = selectedFieldName;
        }
        if (searchModeFieldName != null && !searchModeFieldName.isEmpty()) {
            audienceSearchModeFieldName = searchModeFieldName;
        }
    }

    public static void registerAudienceRowMetaPacked(String packed) {
        if (packed == null) return;
        String[] parts = packed.split("\\|", -1);
        if (parts.length >= 2) {
            registerAudienceRowMeta(parts[0], parts[1], parts.length >= 3 ? parts[2] : null);
        }
    }

    /**
     * Hooked at entry of the shared audience picker Litho component constructor (C1919L3i.<init>).
     * Updates any existing binding for the same [mainRowsFlow] in-place (preserving stack order &
     * identity across reactive Litho re-renders) instead of pushing duplicates.
     */
    public static void bindAudiencePicker(
            Object mainRowsFlow,
            Object searchRowsFlow,
            Object uiStateFlow,
            Object isLoadingMoreFlow,
            Object onToggleFn3
    ) {
        if (mainRowsFlow == null || onToggleFn3 == null) return;
        synchronized (PICKER_STACK) {
            for (PickerBinding existing : PICKER_STACK) {
                if (existing.mainRowsFlow.get() == mainRowsFlow) {
                    existing.updateInPlace(searchRowsFlow, uiStateFlow, isLoadingMoreFlow, onToggleFn3);
                    lastBoundPicker = new WeakReference<>(existing);
                    return;
                }
            }
            while (PICKER_STACK.size() >= MAX_PICKER_STACK) {
                PICKER_STACK.removeLast();
            }
            PickerBinding binding = new PickerBinding(mainRowsFlow, searchRowsFlow, uiStateFlow, isLoadingMoreFlow, onToggleFn3);
            PICKER_STACK.addFirst(binding);
            lastBoundPicker = new WeakReference<>(binding);
        }
    }

    private static volatile WeakReference<PickerBinding> lastBoundPicker = new WeakReference<>(null);

    /** Paired with bindAudiencePicker inside C1919L3i.<init> to capture the onLoadMore Function0. */
    public static void bindAudienceLoadMore(Object onLoadMoreFn0) {
        if (onLoadMoreFn0 == null) return;
        synchronized (PICKER_STACK) {
            PickerBinding target = lastBoundPicker.get();
            if (target == null) {
                target = PICKER_STACK.peekFirst();
            }
            if (target != null) {
                target.onLoadMoreFn0 = new WeakReference<>(onLoadMoreFn0);
            }
        }
    }

    static PickerBinding currentPicker() {
        synchronized (PICKER_STACK) {
            while (!PICKER_STACK.isEmpty()) {
                PickerBinding top = PICKER_STACK.peekFirst();
                if (top != null && top.mainRowsFlow.get() != null && top.onToggleFn3.get() != null) {
                    return top;
                }
                PICKER_STACK.removeFirst();
            }
            return null;
        }
    }

    static void popPickerIfMatches(PickerBinding binding, Object ownerMainFlow) {
        if (binding == null && ownerMainFlow == null) return;
        synchronized (PICKER_STACK) {
            java.util.Iterator<PickerBinding> it = PICKER_STACK.iterator();
            while (it.hasNext()) {
                PickerBinding b = it.next();
                Object flow = b.mainRowsFlow.get();
                if (b == binding || (ownerMainFlow != null && flow == ownerMainFlow) || flow == null) {
                    it.remove();
                }
            }
        }
    }

    public static void attachSelectAllOverlay(final Object fragment, final View rootView) {
        if (fragment == null || rootView == null || !shouldShowQuicksnapSelectAll()) return;
        final PickerBinding capturedOnCreate = currentPicker();
        rootView.post(() -> {
            try {
                if (!rootView.isAttachedToWindow()) return;
                Context ctx = rootView.getContext();
                if (ctx == null) return;

                final PickerBinding ownerBinding = currentPicker() != null ? currentPicker() : capturedOnCreate;
                final WeakReference<Object> ownerMainFlowRef =
                        new WeakReference<>(ownerBinding != null ? ownerBinding.mainRowsFlow.get() : null);
                final TextView pill = buildFloatingPill(
                        ctx,
                        TAG_SELECT_ALL_PILL,
                        MessengerI18n.t("✓ Chọn tất cả", "✓ Select All"),
                        0xE60A66FF,
                        0x99FFFFFF
                );
                installDraggableClick(pill, () -> onSelectAllClicked(ctx.getApplicationContext(), pill));

                attachManagedOverlay(
                        rootView,
                        pill,
                        Gravity.BOTTOM | Gravity.END,
                        0, 0, dp(ctx, 14), dp(ctx, 94),
                        () -> {
                            PAGINATION_GEN.incrementAndGet();
                            popPickerIfMatches(ownerBinding, ownerMainFlowRef.get());
                        }
                );
            } catch (Throwable t) {
                MessengerLogger.w("attachSelectAllOverlay error: " + t.getMessage());
            }
        });
    }

    private static void onSelectAllClicked(final Context appCtx, final TextView pill) {
        // Incrementing generation cancels any prior in-flight pagination immediately (prevents Clear vs Poll races)
        final int gen = PAGINATION_GEN.incrementAndGet();
        PickerBinding binding = currentPicker();
        if (binding == null) {
            showToast(appCtx, MessengerI18n.t(
                    "Đang tải danh sách bạn bè, thử lại sau 1 giây.",
                    "Friend list still loading, try again in a second."));
            return;
        }
        Object onToggle = binding.onToggleFn3.get();
        if (onToggle == null) {
            showToast(appCtx, MessengerI18n.t("Danh sách đã đóng.", "Picker session expired."));
            return;
        }

        boolean isSearch = isSearchListActive(binding);
        List<Object> rows = collectActiveFriendRows(binding, isSearch);
        if (rows.isEmpty()) {
            showToast(appCtx, isSearch
                    ? MessengerI18n.t("Không tìm thấy bạn bè nào phù hợp.", "No matching friends found.")
                    : MessengerI18n.t("Chưa có bạn bè nào trong danh sách.", "No friends loaded in list yet."));
            return;
        }

        int alreadySelected = countSelectedRows(rows);
        if (alreadySelected >= rows.size()) {
            int cleared = applyBatchSelection(rows, onToggle, false, isSearch);
            pill.setText(MessengerI18n.t("✓ Chọn tất cả", "✓ Select All"));
            showToast(appCtx, MessengerI18n.t(
                    "✕ Đã bỏ chọn " + cleared + " người nhận.",
                    "✕ Cleared " + cleared + " recipients."));
            return;
        }

        // Select all currently loaded unselected friends, then probe/paginate additional pages cleanly
        applyBatchSelection(rows, onToggle, true, isSearch);
        int selectedNow = rows.size();
        Object loadMore = binding.onLoadMoreFn0.get();
        if (!isSearch && loadMore != null && selectedNow < MAX_SELECT_ALL_USERS) {
            pill.setText(MessengerI18n.t("⏳ Đang chọn... " + selectedNow, "⏳ Picking... " + selectedNow));
            // Always trigger 1 load-more probe (verified safe no-op when hasNextPage == false)
            if (!readIsLoadingMore(binding)) {
                invokeFunction0(loadMore);
            }
            pollNextPage(appCtx, pill, binding, selectedNow, 0, 0, gen);
        } else {
            finishSelectAll(appCtx, pill, selectedNow);
        }
    }

    private static void pollNextPage(
            final Context appCtx,
            final TextView pill,
            final PickerBinding binding,
            final int prevCount,
            final int pageStep,
            final int loadingWaitTicks,
            final int gen
    ) {
        postMainDelayed(() -> {
            try {
                if (gen != PAGINATION_GEN.get() || !pill.isAttachedToWindow()) return;
                Object onToggle = binding.onToggleFn3.get();
                if (onToggle == null) return;

                boolean loading = readIsLoadingMore(binding);
                if (loading && loadingWaitTicks < MAX_LOADING_POLL_TICKS) {
                    pollNextPage(appCtx, pill, binding, prevCount, pageStep, loadingWaitTicks + 1, gen);
                    return;
                }

                List<Object> rows = collectActiveFriendRows(binding, false);
                applyBatchSelection(rows, onToggle, true, false);
                int now = rows.size();

                if (now > prevCount && pageStep + 1 < MAX_AUTO_PAGES && now < MAX_SELECT_ALL_USERS) {
                    pill.setText(MessengerI18n.t("⏳ Đang chọn... " + now, "⏳ Picking... " + now));
                    Object loadMore = binding.onLoadMoreFn0.get();
                    if (loadMore != null) {
                        if (!readIsLoadingMore(binding)) {
                            invokeFunction0(loadMore);
                        }
                        pollNextPage(appCtx, pill, binding, now, pageStep + 1, 0, gen);
                        return;
                    }
                }
                finishSelectAll(appCtx, pill, now);
            } catch (Throwable t) {
                MessengerLogger.w("pollNextPage stopped: " + t.getMessage());
                if (gen == PAGINATION_GEN.get() && pill.isAttachedToWindow()) {
                    finishSelectAll(appCtx, pill, prevCount);
                }
            }
        }, PAGE_POLL_DELAY_MS);
    }

    private static void finishSelectAll(Context appCtx, TextView pill, int totalSelected) {
        pill.setText(MessengerI18n.t(
                "✕ Bỏ chọn (" + totalSelected + ")",
                "✕ Clear (" + totalSelected + ")"));
        showToast(appCtx, MessengerI18n.t(
                "✓ Đã chọn tất cả " + totalSelected + " người nhận!",
                "✓ Selected all " + totalSelected + " recipients!"));
    }

    /**
     * Package-private batch selection core (also directly exercised by JVM unit tests).
     */
    static int applyBatchSelection(List<Object> rows, Object onToggleFn3, boolean targetSelected, boolean fromSearch) {
        if (rows == null || onToggleFn3 == null) return 0;
        Method invoke3 = findFunction3Invoke(onToggleFn3.getClass());
        if (invoke3 == null) return 0;
        int changed = 0;
        int limit = Math.min(rows.size(), MAX_SELECT_ALL_USERS);
        for (int i = 0; i < limit; i++) {
            Object row = rows.get(i);
            if (!isFriendRowObject(row)) continue;
            Boolean cur = readRowSelectedState(row);
            if (cur != null && cur == targetSelected) continue;
            try {
                invoke3.invoke(onToggleFn3, row, Boolean.valueOf(targetSelected), Boolean.valueOf(fromSearch));
                changed++;
            } catch (Throwable ignored) {}
        }
        return changed;
    }

    static List<Object> collectActiveFriendRows(PickerBinding binding, boolean isSearch) {
        List<Object> out = new ArrayList<>();
        if (binding == null) return out;
        Object rawList = isSearch
                ? readStateFlowValue(binding.searchRowsFlow.get())
                : readStateFlowValue(binding.mainRowsFlow.get());
        if (!(rawList instanceof List<?>)) return out;
        for (Object item : (List<?>) rawList) {
            if (isFriendRowObject(item)) {
                out.add(item);
            }
        }
        return out;
    }

    static boolean isSearchListActive(PickerBinding binding) {
        if (binding == null) return false;
        Object uiState = readStateFlowValue(binding.uiStateFlow.get());
        String fieldName = audienceSearchModeFieldName;
        if (uiState != null && fieldName != null && !fieldName.isEmpty()) {
            try {
                Field f = uiState.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                if (f.getType() == boolean.class) {
                    return f.getBoolean(uiState);
                }
            } catch (Throwable ignored) {}
        }
        Object searchVal = readStateFlowValue(binding.searchRowsFlow.get());
        return searchVal instanceof List<?> && !((List<?>) searchVal).isEmpty();
    }

    static boolean readIsLoadingMore(PickerBinding binding) {
        if (binding == null) return false;
        Object val = readStateFlowValue(binding.isLoadingMoreFlow.get());
        return Boolean.TRUE.equals(val);
    }

    static int countSelectedRows(List<Object> rows) {
        int count = 0;
        for (Object row : rows) {
            if (Boolean.TRUE.equals(readRowSelectedState(row))) {
                count++;
            }
        }
        return count;
    }

    static boolean isFriendRowObject(Object item) {
        if (item == null) return false;
        String exactCls = audienceRowClassName;
        if (exactCls != null && !exactCls.isEmpty()) {
            return exactCls.equals(item.getClass().getName());
        }
        int strings = 0;
        int booleans = 0;
        int integers = 0;
        for (Field f : item.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            Class<?> t = f.getType();
            if (t == String.class) strings++;
            else if (t == boolean.class) booleans++;
            else if (t == Integer.class) integers++;
        }
        return strings >= 2 && booleans >= 4 && integers >= 1;
    }

    static Boolean readRowSelectedState(Object row) {
        if (row == null) return null;
        try {
            String knownField = audienceRowSelectedFieldName;
            if (knownField != null && !knownField.isEmpty()) {
                Field f = row.getClass().getDeclaredField(knownField);
                f.setAccessible(true);
                if (f.getType() == boolean.class) {
                    return f.getBoolean(row);
                }
            }
            List<Field> boolFields = new ArrayList<>();
            for (Field f : row.getClass().getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == boolean.class) {
                    boolFields.add(f);
                }
            }
            if (boolFields.size() >= 3) {
                Field f = boolFields.get(2);
                f.setAccessible(true);
                return f.getBoolean(row);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    // ── Reflection Utilities ────────────────────────────────────────────────

    private static Object readStateFlowValue(Object flow) {
        if (flow == null) return null;
        try {
            Method m = flow.getClass().getMethod("getValue");
            return m.invoke(flow);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findFunction3Invoke(Class<?> cls) {
        for (Method m : cls.getMethods()) {
            if ("invoke".equals(m.getName()) && m.getParameterTypes().length == 3) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static void invokeFunction0(Object fn0) {
        if (fn0 == null) return;
        try {
            Method m = fn0.getClass().getMethod("invoke");
            m.setAccessible(true);
            m.invoke(fn0);
        } catch (Throwable ignored) {}
    }

    private static boolean isSimpleType(Class<?> cls) {
        return cls.isPrimitive()
                || cls == String.class
                || Number.class.isAssignableFrom(cls)
                || cls == Boolean.class
                || cls == Character.class
                || cls.isEnum()
                || cls.isArray();
    }

    // ── Overlay UI Helpers (Programmatic, Lifecycle-Bound, Zero XML Resources) ──

    /**
     * Attaches [pill] onto the nearest FrameLayout host (or Dialog/Activity android.R.id.content)
     * and guarantees automatic removal when [rootView] detaches (onDestroyView), preventing leaked pills.
     */
    private static void attachManagedOverlay(
            final View rootView,
            final View pill,
            int gravity,
            int left,
            int top,
            int right,
            int bottom,
            final Runnable onDetach
    ) {
        final ViewGroup host = resolveOverlayHost(rootView);
        if (host == null) return;
        Object tag = pill.getTag();
        if (tag != null) {
            View old = host.findViewWithTag(tag);
            if (old != null) {
                host.removeView(old);
            }
        }
        addPillToHost(host, pill, gravity, left, top, right, bottom);
        rootView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                try {
                    if (pill.getParent() instanceof ViewGroup) {
                        ((ViewGroup) pill.getParent()).removeView(pill);
                    }
                } catch (Throwable ignored) {}
                if (onDetach != null) {
                    try { onDetach.run(); } catch (Throwable ignored) {}
                }
            }
        });
    }

    private static ViewGroup resolveOverlayHost(View rootView) {
        if (rootView instanceof FrameLayout) {
            return (ViewGroup) rootView;
        }
        View current = rootView;
        for (int i = 0; i < 6 && current != null; i++) {
            if (current instanceof FrameLayout) {
                return (ViewGroup) current;
            }
            if (current.getParent() instanceof View) {
                current = (View) current.getParent();
            } else {
                break;
            }
        }
        View top = rootView.getRootView();
        if (top != null) {
            View content = top.findViewById(android.R.id.content);
            if (content instanceof FrameLayout) {
                return (ViewGroup) content;
            }
        }
        return rootView instanceof ViewGroup ? (ViewGroup) rootView : null;
    }

    private static TextView buildFloatingPill(Context ctx, String tag, String text, int bgColor, int strokeColor) {
        TextView pill = new TextView(ctx);
        pill.setTag(tag);
        pill.setText(text);
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(ctx, 13), dp(ctx, 8), dp(ctx, 13), dp(ctx, 8));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(ctx, 20));
        bg.setStroke(Math.max(1, dp(ctx, 1)), strokeColor);
        pill.setBackground(bg);
        pill.setElevation(dp(ctx, 10));
        pill.setClickable(true);
        pill.setFocusable(true);
        return pill;
    }

    private static void addPillToHost(
            ViewGroup host,
            View pill,
            int gravity,
            int left,
            int top,
            int right,
            int bottom
    ) {
        if (host instanceof FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    gravity
            );
            lp.setMargins(left, top, right, bottom);
            host.addView(pill, lp);
        } else {
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(left, top, right, bottom);
            host.addView(pill, lp);
        }
    }

    private static void installDraggableClick(final View pill, final Runnable onClick) {
        final int slop = ViewConfiguration.get(pill.getContext()).getScaledTouchSlop();
        pill.setOnTouchListener(new View.OnTouchListener() {
            private float downRawX;
            private float downRawY;
            private float startTransX;
            private float startTransY;
            private boolean dragged;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = event.getRawX();
                        downRawY = event.getRawY();
                        startTransX = v.getTranslationX();
                        startTransY = v.getTranslationY();
                        dragged = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - downRawX;
                        float dy = event.getRawY() - downRawY;
                        if (!dragged && (Math.abs(dx) > slop || Math.abs(dy) > slop)) {
                            dragged = true;
                        }
                        if (dragged) {
                            v.setTranslationX(startTransX + dx);
                            v.setTranslationY(startTransY + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!dragged) {
                            v.performClick();
                            onClick.run();
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private static void showToast(final Context ctx, final String msg) {
        if (ctx == null || msg == null) return;
        postMain(() -> {
            try {
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}
        });
    }

    private static int dp(Context ctx, int value) {
        float d = ctx.getResources().getDisplayMetrics().density;
        return Math.round(value * d);
    }

    static void clearTestState() {
        synchronized (PICKER_STACK) {
            PICKER_STACK.clear();
        }
        lastBoundPicker = new WeakReference<>(null);
        audienceRowClassName = null;
        audienceRowSelectedFieldName = null;
        audienceSearchModeFieldName = null;
        AUTO_SAVED_URLS.clear();
        PAGINATION_GEN.set(0);
    }
}
