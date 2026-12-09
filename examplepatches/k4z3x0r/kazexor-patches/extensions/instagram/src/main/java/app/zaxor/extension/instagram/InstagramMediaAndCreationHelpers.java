package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Media HD Downloads, Profile Picture Saver, Instants Vault, Full-Resolution Upload Quality Boost,
 * Passive Follower Diff, Cache Cleaner (async IO_POOL), and MobileConfig Override Engine.
 *
 * Security & correctness hardening:
 * - Android 10–16 Scoped Storage MediaStore uses IS_PENDING = 1 -> 0 and deletes orphan rows on failure.
 * - API 28 legacy storage strictly sanitizes filenames and validates canonical directory confinement.
 * - Strictly enforces HTTPS + Meta CDN host allowlist across manual redirects (<= 3 hops), HTTP 2xx status,
 *   and 250 MB stream cap; zero toString() URL scraping fallback.
 * - Symlink-safe cache clearing executed on background IO_POOL.
 * - Atomic volatile map swap for MobileConfig overrides.
 */
public final class InstagramMediaAndCreationHelpers {
    private static final ExecutorService IO_POOL = new ThreadPoolExecutor(
            2, 2, 30L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(16),
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "ig-x0r-io");
                    t.setDaemon(true);
                    return t;
                }
            },
            new ThreadPoolExecutor.AbortPolicy()
    );
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long MAX_DOWNLOAD_BYTES = 250L * 1024L * 1024L;
    private static final long MAX_AUDIO_DOWNLOAD_BYTES = 32L * 1024L * 1024L;
    private static final int MAX_AVATAR_PREVIEW_BYTES = 10 * 1024 * 1024;
    private static final int MAX_AVATAR_DECODE_EDGE = 2048;
    private static final int MAX_AVATAR_RAW_EDGE = 16384;
    private static final long MAX_AVATAR_RAW_PIXELS = 64_000_000L;
    private static final int MAX_PERSISTED_FOLLOWERS = 5000;
    private static final int MAX_FOLLOWER_HANDLE_LEN = 64;
    private static final int MAX_REDIRECTS = 3;

    private static final WeakHashMap<Activity, AlertDialog> ACTIVE_MEDIA_DIALOGS = new WeakHashMap<>();
    private static final Map<String, Object> PROFILE_USERS_BY_ID =
            Collections.synchronizedMap(new LinkedHashMap<String, Object>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > 32;
                }
            });
    private static final Set<String> RESERVED_IG_ROUTES = new HashSet<>();
    static {
        Collections.addAll(RESERVED_IG_ROUTES,
                "accounts", "challenge", "oauth", "consent", "session", "login", "logout",
                "direct", "explore", "reels", "stories", "p", "reel", "tv", "api");
    }

    public static void dismissForActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        AlertDialog dlg;
        synchronized (ACTIVE_MEDIA_DIALOGS) {
            dlg = ACTIVE_MEDIA_DIALOGS.remove(activity);
        }
        if (dlg != null) {
            try {
                if (dlg.isShowing()) {
                    dlg.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void trackAndShowMediaDialog(final Activity activity, final AlertDialog dlg) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || dlg == null) {
            return;
        }
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            InstagramRuntime.enforceAppLockOverlay(activity);
            return;
        }
        dismissForActivity(activity);
        synchronized (ACTIVE_MEDIA_DIALOGS) {
            ACTIVE_MEDIA_DIALOGS.put(activity, dlg);
        }
        if (dlg.getWindow() != null) {
            InstagramRuntime.applySecureFlagPolicy(dlg.getWindow());
        }
        dlg.show();
    }

    private static final Set<String> SENSITIVE_EXIF_TAGS = new HashSet<>();
    static {
        SENSITIVE_EXIF_TAGS.add("Make");
        SENSITIVE_EXIF_TAGS.add("Model");
        SENSITIVE_EXIF_TAGS.add("Software");
        SENSITIVE_EXIF_TAGS.add("Artist");
        SENSITIVE_EXIF_TAGS.add("Copyright");
        SENSITIVE_EXIF_TAGS.add("UserComment");
        SENSITIVE_EXIF_TAGS.add("MakerNote");
        SENSITIVE_EXIF_TAGS.add("BodySerialNumber");
        SENSITIVE_EXIF_TAGS.add("LensMake");
        SENSITIVE_EXIF_TAGS.add("LensModel");
        SENSITIVE_EXIF_TAGS.add("LensSerialNumber");
        SENSITIVE_EXIF_TAGS.add("CameraOwnerName");
        SENSITIVE_EXIF_TAGS.add("ImageUniqueID");
        SENSITIVE_EXIF_TAGS.add("DateTime");
        SENSITIVE_EXIF_TAGS.add("DateTimeOriginal");
        SENSITIVE_EXIF_TAGS.add("DateTimeDigitized");
        SENSITIVE_EXIF_TAGS.add("SubSecTime");
        SENSITIVE_EXIF_TAGS.add("SubSecTimeOriginal");
        SENSITIVE_EXIF_TAGS.add("SubSecTimeDigitized");
        SENSITIVE_EXIF_TAGS.add("OffsetTime");
        SENSITIVE_EXIF_TAGS.add("OffsetTimeOriginal");
        SENSITIVE_EXIF_TAGS.add("OffsetTimeDigitized");
    }

    public static boolean isSensitiveExifTag(String tag) {
        if (tag == null || tag.isEmpty()) {
            return false;
        }
        return tag.startsWith("GPS") || SENSITIVE_EXIF_TAGS.contains(tag);
    }

    public static boolean shouldStripExifTag(String tag) {
        return InstagramSettings.isActive(InstagramPatchFeature.STRIP_UPLOAD_EXIF_GPS) && isSensitiveExifTag(tag);
    }

    public static String filterExifValue(String tag, String value) {
        return shouldStripExifTag(tag) ? null : value;
    }

    public static void setPlatformExifAttribute(android.media.ExifInterface exif, String tag, String value) {
        if (exif == null) {
            return;
        }
        exif.setAttribute(tag, filterExifValue(tag, value));
    }

    private static volatile Object lastProfileUser;
    private static final LinkedList<String> INSTANTS_VAULT = new LinkedList<>();
    private static final LinkedList<String> STORY_MENTIONS_LOG = new LinkedList<>();

    private static final Set<String> BASELINE_FOLLOWERS = Collections.synchronizedSet(new HashSet<String>());
    private static final Set<String> CURRENT_FOLLOWER_SCAN = Collections.synchronizedSet(new HashSet<String>());
    private static final List<String> LAST_UNFOLLOWERS = Collections.synchronizedList(new ArrayList<String>());
    private static volatile boolean followersHydrated = false;

    private static volatile Map<String, Object> mcOverrides = Collections.emptyMap();

    private InstagramMediaAndCreationHelpers() {
    }

    // ── 1. Patch-Rewritten Pando Bridges & Power Tool Gates ────────────────────

    public static List mediaVideoVersions(Object media) {
        return null;
    }

    public static String videoVersionUrl(Object videoVersion) {
        return null;
    }

    public static Integer videoVersionWidth(Object videoVersion) {
        return null;
    }

    public static Object mediaImageInfo(Object media) {
        return null;
    }

    public static List imageCandidates(Object imageInfo) {
        return null;
    }

    public static String imageUrlString(Object imageUrl) {
        return null;
    }

    public static int imageUrlWidth(Object imageUrl) {
        return 0;
    }

    public static List mediaCarouselList(Object media) {
        return null;
    }

    public static Object userProfilePic(Object user) {
        return null;
    }

    public static Object userHdProfilePic(Object user) {
        return null;
    }

    public static String profilePicInfoUrl(Object info) {
        return null;
    }

    public static String userUsername(Object user) {
        return null;
    }

    /** Extracts a creator handle from a Media or User object safely without crashing on unknown types. */
    public static String extractAuthorHandle(Object obj) {
        return extractUsername(obj);
    }

    public static String userFullName(Object user) {
        return null;
    }

    public static Object storyHelperMedia(Object helper) {
        return null;
    }

    public static Object storyItemMedia(Object reelItem) {
        return null;
    }

    public static Object feedMenuMedia(Object helper) {
        return null;
    }

    public static Object feedMenuItemState(Object helper) {
        return null;
    }

    public static int carouselIndexOfState(Object feedItemState) {
        return -1;
    }

    public static void addFeedDownloadRow(Object helper, ArrayList rows) {
    }

    public static View storyPageView(Object page) {
        return null;
    }

    public static List mediaReelMentions(Object media) {
        return null;
    }

    public static Object storyMentionUser(Object mention) {
        return null;
    }

    public static boolean isDeveloperOptionsUnlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.UNLOCK_DEVELOPER_OPTIONS);
    }

    public static boolean shouldForceHighQualityUpload() {
        return InstagramSettings.isActive(InstagramPatchFeature.FULL_RESOLUTION_UPLOADS);
    }

    // Patch-filled bridges for Direct Voice Messages & Plain DM Media
    public static String extractVoiceAudioUrl(Object message) {
        return null;
    }

    public static String extractVoiceViewMode(Object message) {
        return null;
    }

    public static boolean hasPlainDirectMedia(Object message) {
        return false;
    }

    public static Object extractDirectVisualMedia(Object message) {
        return null;
    }

    // ── 2. Feed, Story & Reels Download Handlers ───────────────────────────────

    public static boolean isDownloadFeatureEnabled() {
        return InstagramSettings.isActive(InstagramPatchFeature.DOWNLOAD_MEDIA_HD);
    }

    public static boolean isOurs(Object mediaOption) {
        if (mediaOption == null || !isDownloadFeatureEnabled()) {
            return false;
        }
        String name = mediaOption.toString();
        return "DOWNLOAD".equals(name) || "SAVE_TO_CAMERA_ROLL".equals(name);
    }

    @SuppressWarnings("unchecked")
    public static List allowInMenu(List original) {
        if (original == null) {
            return null;
        }
        boolean dlEnabled = isDownloadFeatureEnabled();
        boolean keepSaveInMenu = InstagramWaveTSupersetHelpers.shouldShowSaveInPostMenu();
        boolean customizeMenu = InstagramSettings.isActive(InstagramPatchFeature.CUSTOMIZE_THREE_DOT_MENU);
        if (!dlEnabled && !keepSaveInMenu && !customizeMenu) {
            return original;
        }
        try {
            ArrayList<Object> copy = new ArrayList<>(original);
            boolean modified = false;
            if (customizeMenu) {
                Iterator<Object> it = copy.iterator();
                while (it.hasNext()) {
                    Object opt = it.next();
                    if (opt != null && !InstagramWaveTSupersetHelpers.shouldKeepOverflowMenuOption(opt.toString())) {
                        it.remove();
                        modified = true;
                    }
                }
                Collections.sort(copy, (a, b) -> Integer.compare(
                        InstagramWaveTSupersetHelpers.getOverflowOptionPriority(a != null ? a.toString() : ""),
                        InstagramWaveTSupersetHelpers.getOverflowOptionPriority(b != null ? b.toString() : "")));
                modified = true;
            }
            if (dlEnabled || keepSaveInMenu) {
                Class<?> optCls = Class.forName("com.instagram.feed.media.mediaoption.MediaOption$Option");
                if (dlEnabled) {
                    Object dlConst = Enum.valueOf((Class<Enum>) optCls, "DOWNLOAD");
                    if (!copy.contains(dlConst)) {
                        copy.add(0, dlConst);
                        modified = true;
                    }
                }
                if (keepSaveInMenu) {
                    try {
                        Object saveConst = Enum.valueOf((Class<Enum>) optCls, "SAVE");
                        if (!copy.contains(saveConst)) {
                            copy.add(0, saveConst);
                            modified = true;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            return modified ? copy : original;
        } catch (Throwable ignored) {
        }
        return original;
    }

    @SuppressWarnings("unchecked")
    public static void addDownloadToList(List list, Object downloadOption) {
        if (list == null || downloadOption == null || !isDownloadFeatureEnabled()) {
            return;
        }
        try {
            if (!list.contains(downloadOption)) {
                list.add(downloadOption);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean shouldAllowClipsDownload(boolean eligible) {
        if (isDownloadFeatureEnabled()) {
            return true;
        }
        return eligible;
    }

    public static boolean offerClipsDownload(int eligible) {
        if (isDownloadFeatureEnabled()) {
            return true;
        }
        return eligible != 0;
    }

    public static boolean withholdClipsDownload(int withheld) {
        if (isDownloadFeatureEnabled()) {
            return false;
        }
        return withheld != 0;
    }

    public static void offerFeedDownloadRow(Object helper, ArrayList rows) {
        if (helper == null || rows == null || !isDownloadFeatureEnabled()) {
            return;
        }
        try {
            Object media = feedMenuMedia(helper);
            if (media == null) {
                return;
            }
            Object state = feedMenuItemState(helper);
            int idx = state != null ? carouselIndexOfState(state) : -1;
            Object target = resolveCarouselItem(media, idx);
            if (extractCdnMediaUrl(target) != null) {
                addFeedDownloadRow(helper, rows);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean ownPostDownloadAllowed(boolean eligible, Object helper) {
        if (!isDownloadFeatureEnabled()) {
            return eligible;
        }
        try {
            Object media = feedMenuMedia(helper);
            Object state = feedMenuItemState(helper);
            Object target = resolveCarouselItem(media, state != null ? carouselIndexOfState(state) : -1);
            if (extractCdnMediaUrl(target) != null) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return eligible;
    }

    public static boolean ownPostKeepDownloadRow(boolean moveToShareSheet, Object helper) {
        if (!isDownloadFeatureEnabled()) {
            return moveToShareSheet;
        }
        try {
            Object media = feedMenuMedia(helper);
            Object state = feedMenuItemState(helper);
            Object target = resolveCarouselItem(media, state != null ? carouselIndexOfState(state) : -1);
            if (extractCdnMediaUrl(target) != null) {
                return false; // Keep Download row directly inside the 3-dot overflow menu
            }
        } catch (Throwable ignored) {
        }
        return moveToShareSheet;
    }

    public static boolean offerDirectSave(boolean originalAnswer, Object message) {
        if (originalAnswer) {
            return true;
        }
        boolean dlVoiceAndMedia = InstagramSettings.isActive(InstagramPatchFeature.DOWNLOAD_DM_VOICE_AND_MEDIA);
        boolean saveChatMediaGuard = InstagramSettings.isActive(InstagramPatchFeature.SAVE_DM_CHAT_MEDIA_GUARD);
        if (message == null || (!dlVoiceAndMedia && !saveChatMediaGuard)) {
            return false;
        }
        try {
            Object visual = extractDirectVisualMedia(message);
            if (visual != null && InstagramPrivacyAndDmHelpers.isVisualMediaKept(visual)) {
                return false;
            }
            if (hasPlainDirectMedia(message) && visual == null) {
                String activeTid = InstagramWaveODmProfileHelpers.getActiveThreadKey();
                if (activeTid != null && InstagramSettings.isActive(InstagramPatchFeature.CHAT_MEDIA_WALK)) {
                    Object itemMediaObj = InstagramPrivacyAndDmHelpers.itemMedia(message);
                    String cdnUrl = itemMediaObj != null ? extractCdnMediaUrl(itemMediaObj) : null;
                    if (cdnUrl != null) {
                        InstagramWaveTSupersetHelpers.recordChatMediaItem(activeTid, cdnUrl, false, false, false, 0L);
                    }
                }
                return true;
            }
            if (dlVoiceAndMedia) {
                String audioUrl = extractVoiceAudioUrl(message);
                if (audioUrl != null && isAllowedMetaCdnUrl(audioUrl)) {
                    String vm = extractVoiceViewMode(message);
                    return vm == null || "permanent".equals(vm);
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean saveDirectVoice(Activity activity, Object message) {
        if (message == null || !InstagramSettings.isActive(InstagramPatchFeature.DOWNLOAD_DM_VOICE_AND_MEDIA)) {
            return false;
        }
        try {
            String audioUrl = extractVoiceAudioUrl(message);
            if (audioUrl == null || audioUrl.isEmpty()) {
                return false;
            }
            String vm = extractVoiceViewMode(message);
            if (vm != null && !"permanent".equals(vm)) {
                return false; // Defense in depth: never save ephemeral voice messages
            }
            Context ctx = activity != null ? activity : InstagramRuntime.getAppContext();
            if (ctx == null) {
                return true;
            }
            if (!isAllowedMetaCdnUrl(audioUrl)) {
                toast(ctx, InstagramI18n.t("Từ chối tải âm thanh từ nguồn không hợp lệ.", "Blocked untrusted audio host."));
                return true;
            }
            if (InstagramSettings.isActive(InstagramPatchFeature.EXTERNAL_DOWNLOADER_HANDOFF)) {
                sendToExternalDownloader(ctx, audioUrl);
                return true;
            }
            downloadAudioToMusic(ctx, audioUrl, "IG_Voice_" + timestampName());
            return true;
        } catch (Throwable t) {
            InstagramLogger.error("saveDirectVoice failed", t);
            return false;
        }
    }

    public static void feedClickWithState(Object option, Context ctx, Object media, Object feedItemState) {
        int idx = feedItemState != null ? carouselIndexOfState(feedItemState) : -1;
        feedClick(option, ctx, media, idx);
    }

    public static void feedClick(Object option, Context ctx, Object media, int carouselIndex) {
        if (ctx == null || media == null || !isDownloadFeatureEnabled()) {
            return;
        }
        Object targetMedia = resolveCarouselItem(media, carouselIndex);
        String url = extractCdnMediaUrl(targetMedia);
        if (url == null) {
            toast(ctx, InstagramI18n.t("Không tìm thấy liên kết tải phương tiện.", "No downloadable media URL found."));
            return;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.EXTERNAL_DOWNLOADER_HANDOFF)) {
            sendToExternalDownloader(ctx, url);
            return;
        }
        boolean isVideo = looksLikeVideo(url);
        downloadUrlToGallery(ctx, url, "IG_Post_" + timestampName(), isVideo);
    }

    public static CharSequence[] addStoryItem(CharSequence[] items) {
        if (items == null || !isDownloadFeatureEnabled()) {
            return items;
        }
        String label = InstagramI18n.t("Tải xuống HD (X0R)", "Download HD (X0R)");
        for (CharSequence cs : items) {
            if (cs != null && label.contentEquals(cs)) {
                return items;
            }
        }
        CharSequence[] out = new CharSequence[items.length + 1];
        out[0] = label;
        System.arraycopy(items, 0, out, 1, items.length);
        return out;
    }

    @SuppressWarnings("unchecked")
    public static void addStoryListItem(List items) {
        if (items == null || items.isEmpty() || !isDownloadFeatureEnabled()) {
            return;
        }
        String label = InstagramI18n.t("Tải xuống HD (X0R)", "Download HD (X0R)");
        boolean sawCharSeq = false;
        for (Object item : items) {
            if (item == null) {
                continue;
            }
            if (!(item instanceof CharSequence)) {
                // Never insert a raw String into a non-CharSequence model ArrayList!
                return;
            }
            sawCharSeq = true;
            if (label.contentEquals((CharSequence) item)) {
                return;
            }
        }
        if (!sawCharSeq) {
            return;
        }
        try {
            items.add(0, label);
        } catch (Throwable ignored) {
        }
    }

    public static void onStoryMenuDismissed(Object dismissListener) {
        if (dismissListener instanceof DialogInterface.OnDismissListener) {
            try {
                ((DialogInterface.OnDismissListener) dismissListener).onDismiss(null);
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean storyClick(Object helper, CharSequence label) {
        if (label == null || !isDownloadFeatureEnabled()) {
            return false;
        }
        String s = label.toString();
        if (!s.contains("(X0R)")) {
            return false;
        }
        Context ctx = extractFieldOfType(helper, Context.class);
        if (ctx == null) {
            ctx = InstagramRuntime.getAppContext();
        }
        Object media = storyHelperMedia(helper);
        if (media == null) {
            media = extractMediaFromHelper(helper);
        }
        String url = extractCdnMediaUrl(media);
        if (ctx != null && url != null) {
            if (InstagramSettings.isActive(InstagramPatchFeature.EXTERNAL_DOWNLOADER_HANDOFF)) {
                sendToExternalDownloader(ctx, url);
                return true;
            }
            downloadUrlToGallery(ctx, url, "IG_Story_" + timestampName(), looksLikeVideo(url));
            return true;
        }
        if (ctx != null) {
            toast(ctx, InstagramI18n.t("Không trích xuất được liên kết Tin.", "Could not extract Story media URL."));
        }
        return true;
    }

    public static boolean clipsOption(Context ctx, Object media, Object option) {
        if (!isOurs(option) || ctx == null || media == null) {
            return false;
        }
        String url = extractCdnMediaUrl(media);
        if (url != null) {
            if (InstagramSettings.isActive(InstagramPatchFeature.EXTERNAL_DOWNLOADER_HANDOFF)) {
                sendToExternalDownloader(ctx, url);
                return true;
            }
            downloadUrlToGallery(ctx, url, "IG_Reel_" + timestampName(), looksLikeVideo(url));
            return true;
        }
        toast(ctx, InstagramI18n.t("Không tìm thấy luồng tải Thước phim.", "Could not locate Reel media URL."));
        return true;
    }

    public static void sendToExternalDownloader(Context ctx, String url) {
        if (ctx == null || url == null || !isAllowedMetaCdnUrl(url)) {
            return;
        }
        try {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, url);
            Intent chooser = Intent.createChooser(share, InstagramI18n.t("Gửi tới trình tải ngoài", "Send to external downloader"));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(chooser);
        } catch (Throwable t) {
            InstagramLogger.error("External downloader handoff failed", t);
        }
    }

    // ── 3. HD Profile Picture Saver ────────────────────────────────────────────

    public static void onProfileUserLoaded(Object fragment, Object user) {
        if (user != null) {
            lastProfileUser = user;
            try {
                String uid = InstagramAppearanceAndSystemHelpers.profileUserId(user);
                if (uid != null && !uid.isEmpty()) {
                    PROFILE_USERS_BY_ID.put(uid, user);
                }
                String handle = userUsername(user);
                if (handle != null && !handle.isEmpty()) {
                    String originReel = InstagramWaveTSupersetHelpers.consumePendingOriginReel(handle);
                    if (originReel != null && !originReel.isEmpty()) {
                        Context ctx = InstagramRuntime.getAppContext();
                        if (ctx != null) {
                            toast(ctx, InstagramI18n.t("Thước phim gốc: ", "Origin Reel: ") + originReel);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean profileAvatarLongPress(Object userSession, String userId) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.SAVE_PROFILE_PICTURE)) {
            return false;
        }
        final Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) {
            return false;
        }
        Object user = (userId != null && !userId.isEmpty()) ? PROFILE_USERS_BY_ID.get(userId) : null;
        if (user == null) {
            Object candidate = lastProfileUser;
            if (candidate != null) {
                String candId = null;
                try {
                    candId = InstagramAppearanceAndSystemHelpers.profileUserId(candidate);
                } catch (Throwable ignored) {
                }
                if (userId == null || userId.isEmpty() || candId == null || candId.isEmpty() || userId.equals(candId)) {
                    user = candidate;
                }
            }
        }
        final String url = extractProfilePicUrl(user);
        if (url == null) {
            toast(ctx, InstagramI18n.t("Không tìm thấy ảnh đại diện độ phân giải cao.", "HD profile picture URL unavailable."));
            return false;
        }
        String handle = user != null ? userUsername(user) : null;
        if (handle == null || handle.isEmpty()) {
            handle = userId != null && !userId.isEmpty() ? userId : "user";
        }
        final String displayHandle = handle;
        String rawSafe = sanitizeFileToken(handle);
        final String safeUser = rawSafe.length() > 40 ? rawSafe.substring(0, 40) : rawSafe;
        final Activity act = InstagramRuntime.getCurrentResumedActivity();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
                InstagramRuntime.enforceAppLockOverlay(act);
                return true;
            }
            showHdAvatarPreviewDialog(act, url, displayHandle, safeUser);
            return true;
        }
        downloadUrlToGallery(ctx, url, "IG_Avatar_" + safeUser + "_" + timestampName(), false);
        return true;
    }

    private static void showHdAvatarPreviewDialog(
            final Activity activity, final String url, final String displayHandle, final String safeUser
    ) {
        if (!isAllowedMetaCdnUrl(url)) {
            toast(activity, InstagramI18n.t("Từ chối tải từ nguồn không hợp lệ.", "Blocked untrusted download host."));
            return;
        }
        toast(activity, InstagramI18n.t("Đang tải xem trước ảnh đại diện HD...", "Loading HD profile picture..."));
        try {
            IO_POOL.execute(new Runnable() {
                @Override
                public void run() {
                    HttpURLConnection conn = null;
                    Bitmap decoded = null;
                    try {
                        conn = openAllowedCdnConnection(url);
                        String ct = conn.getContentType();
                        if (ct != null && !ct.isEmpty() && !ct.toLowerCase(Locale.US).startsWith("image/")) {
                            throw new IOException("Non-image Content-Type for avatar preview");
                        }
                        long contentLen = conn.getContentLengthLong();
                        if (contentLen > MAX_AVATAR_PREVIEW_BYTES) {
                            throw new IOException("Avatar exceeds 10 MB cap");
                        }
                        ByteArrayOutputStream baos = new ByteArrayOutputStream(65536);
                        InputStream in = conn.getInputStream();
                        try {
                            copyStreamCapped(in, baos, MAX_AVATAR_PREVIEW_BYTES);
                        } finally {
                            in.close();
                        }
                        byte[] bytes = baos.toByteArray();
                        baos = null;
                        // Two-pass bounded decode prevents decompression bombs & >100MB Canvas crash
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
                        if (opts.outWidth <= 0 || opts.outHeight <= 0
                                || opts.outWidth > MAX_AVATAR_RAW_EDGE || opts.outHeight > MAX_AVATAR_RAW_EDGE
                                || (long) opts.outWidth * (long) opts.outHeight > MAX_AVATAR_RAW_PIXELS) {
                            throw new IOException("Unsafe avatar image dimensions");
                        }
                        int sample = 1;
                        while ((opts.outWidth / sample) > MAX_AVATAR_DECODE_EDGE
                                || (opts.outHeight / sample) > MAX_AVATAR_DECODE_EDGE) {
                            sample <<= 1;
                        }
                        opts.inJustDecodeBounds = false;
                        opts.inSampleSize = sample;
                        decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
                    } catch (Throwable t) {
                        InstagramLogger.error("HD avatar preview fetch failed", t);
                    } finally {
                        if (conn != null) {
                            conn.disconnect();
                        }
                    }
                    final Bitmap previewBmp = decoded;
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            if (activity.isFinishing() || activity.isDestroyed()
                                    || (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked())) {
                                return;
                            }
                            if (previewBmp == null) {
                                toast(activity, InstagramI18n.t(
                                        "Không thể tải xem trước ảnh đại diện hợp lệ.",
                                        "Could not load a valid HD profile image preview."
                                ));
                                return;
                            }
                            try {
                                LinearLayout box = new LinearLayout(activity);
                                box.setOrientation(LinearLayout.VERTICAL);
                                box.setGravity(Gravity.CENTER);
                                box.setBackgroundColor(Color.BLACK);
                                int pad = Math.round(12 * activity.getResources().getDisplayMetrics().density);
                                box.setPadding(pad, pad, pad, pad);

                                final ImageView iv = new ImageView(activity);
                                iv.setAdjustViewBounds(true);
                                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                iv.setImageBitmap(previewBmp);
                                int maxH = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.58f);
                                iv.setMaxHeight(maxH);
                                box.addView(iv, new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                                final AlertDialog dlg = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                                        .setTitle("@" + displayHandle)
                                        .setView(box)
                                        .setPositiveButton(InstagramI18n.t("Lưu ảnh HD", "Save HD"), new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface d, int w) {
                                                if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
                                                    return;
                                                }
                                                downloadUrlToGallery(activity, url, "IG_Avatar_" + safeUser + "_" + timestampName(), false);
                                            }
                                        })
                                        .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                                        .create();
                                dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
                                    @Override
                                    public void onDismiss(DialogInterface d) {
                                        iv.setImageDrawable(null);
                                        synchronized (ACTIVE_MEDIA_DIALOGS) {
                                            if (ACTIVE_MEDIA_DIALOGS.get(activity) == dlg) {
                                                ACTIVE_MEDIA_DIALOGS.remove(activity);
                                            }
                                        }
                                    }
                                });
                                trackAndShowMediaDialog(activity, dlg);
                            } catch (Throwable t) {
                                InstagramLogger.error("HD avatar preview dialog failed", t);
                                toast(activity, InstagramI18n.t("Không mở được khung xem ảnh đại diện.", "Could not open avatar preview."));
                            }
                        }
                    });
                }
            });
        } catch (Throwable rejected) {
            toast(activity, InstagramI18n.t("Hàng đợi tải đang bận, thử lại sau.", "Download queue busy, try again shortly."));
        }
    }

    // ── 4. Instants Vault & Media Preservation ─────────────────────────────────

    public static void noteInstantMedia(Object media) {
        if (media == null || !InstagramSettings.isActive(InstagramPatchFeature.SAVE_INSTANTS_MEDIA)) {
            return;
        }
        if (media instanceof List) {
            List<?> items = (List<?>) media;
            int limit = Math.min(items.size(), 15);
            for (int i = 0; i < limit; i++) {
                noteInstantMedia(items.get(i));
            }
            return;
        }
        String url = extractCdnMediaUrl(media);
        if (url == null) {
            return;
        }
        synchronized (INSTANTS_VAULT) {
            for (String existing : INSTANTS_VAULT) {
                if (existing.endsWith(" | " + url)) {
                    return;
                }
            }
            INSTANTS_VAULT.addFirst(timestampName() + " | " + url);
            while (INSTANTS_VAULT.size() > 60) {
                INSTANTS_VAULT.removeLast();
            }
        }
    }

    public static List<String> getInstantsVaultSnapshot() {
        synchronized (INSTANTS_VAULT) {
            return new ArrayList<>(INSTANTS_VAULT);
        }
    }

    public static File substituteRecordedVideo(File recorded) {
        return recorded;
    }

    // ── 5. Full-Resolution Upload Quality Boost & EXIF/GPS Scrubber Bridge ────

    public static boolean compressBitmap(
            Bitmap bmp,
            Bitmap.CompressFormat fmt,
            int quality,
            OutputStream out
    ) {
        if (bmp == null || out == null) {
            return false;
        }
        int q = InstagramSettings.isActive(InstagramPatchFeature.FULL_RESOLUTION_UPLOADS) ? 100 : quality;
        if (fmt == Bitmap.CompressFormat.JPEG
                && InstagramSettings.isActive(InstagramPatchFeature.STRIP_UPLOAD_EXIF_GPS)) {
            byte[] clean = null;
            try {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream(65536);
                boolean ok = bmp.compress(fmt, q, buffer);
                if (!ok) {
                    return false;
                }
                clean = scrubJpegExifGps(buffer.toByteArray());
            } catch (Throwable ignored) {
                // Buffering/scrubbing failed before touching `out` — fall through to direct write
            }
            if (clean != null) {
                try {
                    out.write(clean);
                    out.flush();
                    return true;
                } catch (IOException io) {
                    InstagramLogger.error("compressBitmap scrubbed write failed", io);
                    return false; // Never double-write onto a partially written OutputStream
                }
            }
        }
        return bmp.compress(fmt, q, out);
    }

    // ── 6. Story Mention Inspection (Real reel_mentions Extraction & Header Pill) ──

    private static final int STORY_MENTION_PILL_TAG = 0x5A58534D; // "ZXSM"
    private static volatile int cachedHeaderId = -1;
    private static volatile int cachedTopBarId = -1;

    static boolean isSafeInstagramUsername(String username) {
        if (username == null || username.isEmpty() || username.length() > 30) {
            return false;
        }
        if (".".equals(username) || "..".equals(username) || username.contains("..")) {
            return false;
        }
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '_';
            if (!ok) {
                return false;
            }
        }
        return !RESERVED_IG_ROUTES.contains(username.toLowerCase(Locale.US));
    }

    private static void extractStoryMentionPairs(Object reelItem, List<String> rawUsernames, List<String> displayLabels) {
        if (reelItem == null) {
            return;
        }
        try {
            Object media = storyItemMedia(reelItem);
            if (media == null) {
                media = reelItem;
            }
            List<?> mentions = mediaReelMentions(media);
            if (mentions == null || mentions.isEmpty()) {
                return;
            }
            Set<String> seen = new HashSet<>();
            for (Object m : mentions) {
                if (m == null) {
                    continue;
                }
                Object u = storyMentionUser(m);
                if (u == null) {
                    continue;
                }
                String username = userUsername(u);
                if (username == null) {
                    continue;
                }
                String cleanUser = username.trim();
                if (cleanUser.isEmpty() || !seen.add(cleanUser)) {
                    continue;
                }
                rawUsernames.add(cleanUser);
                String full = userFullName(u);
                if (full != null && !full.trim().isEmpty() && !full.trim().equalsIgnoreCase(cleanUser)) {
                    displayLabels.add("@" + cleanUser + " (" + full.trim() + ")");
                } else {
                    displayLabels.add("@" + cleanUser);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onStoryPageBound(Object page, Object reelItem) {
        if (page == null) {
            return;
        }
        try {
            final View pageView = storyPageView(page);
            if (!InstagramSettings.isActive(InstagramPatchFeature.STORY_MENTION_INDICATOR)) {
                // Hide any stale pill on recycled ReelViewGroup when toggled OFF live
                if (pageView != null) {
                    pageView.post(new Runnable() {
                        @Override
                        public void run() {
                            attachStoryMentionPill(pageView, Collections.<String>emptyList(), Collections.<String>emptyList());
                        }
                    });
                }
                return;
            }
            if (reelItem == null) {
                return;
            }
            final List<String> rawUsers = new ArrayList<>();
            final List<String> labels = new ArrayList<>();
            extractStoryMentionPairs(reelItem, rawUsers, labels);
            if (!labels.isEmpty()) {
                recordStoryMentions(labels);
            }
            if (pageView != null) {
                pageView.post(new Runnable() {
                    @Override
                    public void run() {
                        attachStoryMentionPill(pageView, rawUsers, labels);
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachStoryMentionPill(
            View pageView, final List<String> rawUsers, final List<String> labels
    ) {
        try {
            Context ctx = pageView.getContext();
            if (ctx == null) {
                return;
            }
            LinearLayout container = findStoryMentionContainer(pageView, ctx);
            if (container == null) {
                return;
            }
            TextView existing = null;
            for (int i = 0; i < container.getChildCount(); i++) {
                View c = container.getChildAt(i);
                if (c instanceof TextView && Integer.valueOf(STORY_MENTION_PILL_TAG).equals(c.getTag())) {
                    existing = (TextView) c;
                    break;
                }
            }
            if (labels == null || labels.isEmpty()) {
                if (existing != null) {
                    existing.setVisibility(View.GONE);
                    existing.setOnClickListener(null);
                }
                return;
            }
            float dp = ctx.getResources().getDisplayMetrics().density;
            if (existing == null) {
                existing = new TextView(ctx);
                existing.setTag(STORY_MENTION_PILL_TAG);
                existing.setTextColor(Color.WHITE);
                existing.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                existing.setTypeface(Typeface.DEFAULT_BOLD);
                int padH = Math.round(7 * dp);
                int padV = Math.round(2 * dp);
                existing.setPadding(padH, padV, padH, padV);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0x99000000);
                bg.setCornerRadius(12 * dp);
                bg.setStroke(Math.max(1, Math.round(dp)), 0x66FFFFFF);
                existing.setBackground(bg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.CENTER_VERTICAL;
                lp.setMarginEnd(Math.round(6 * dp));
                existing.setLayoutParams(lp);
                container.addView(existing, 0);
            }
            existing.setText("@" + labels.size());
            existing.setVisibility(View.VISIBLE);
            applyStoryHeaderNameRoom(container, existing, dp);
            existing.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showStoryMentionsDialog(v.getContext(), rawUsers, labels);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /** HushGram StoryNameRoom parity: compacts our Story header pill when reel_viewer_text_container < 200dp. */
    static boolean shouldCompactStoryHeaderPill(int textContainerWidthPx, float density) {
        if (textContainerWidthPx <= 0 || density <= 0f) {
            return false;
        }
        return textContainerWidthPx < Math.round(200f * density);
    }

    private static void applyStoryHeaderNameRoom(final LinearLayout container, final TextView pill, final float dp) {
        try {
            ViewParent parent = container.getParent();
            if (!(parent instanceof ViewGroup) || cachedHeaderId <= 0) {
                return;
            }
            final View textBox = ((ViewGroup) parent).findViewById(cachedHeaderId);
            if (textBox == null) {
                return;
            }
            Runnable fit = new Runnable() {
                @Override
                public void run() {
                    boolean compact = shouldCompactStoryHeaderPill(textBox.getWidth(), dp);
                    int padH = Math.round((compact ? 4f : 7f) * dp);
                    int padV = Math.round(2f * dp);
                    pill.setPadding(padH, padV, padH, padV);
                    ViewGroup.LayoutParams lp = pill.getLayoutParams();
                    if (lp instanceof LinearLayout.LayoutParams) {
                        ((LinearLayout.LayoutParams) lp).setMarginEnd(Math.round((compact ? 3f : 6f) * dp));
                        pill.setLayoutParams(lp);
                    }
                }
            };
            if (textBox.getWidth() > 0) {
                fit.run();
            } else {
                textBox.post(fit);
            }
        } catch (Throwable ignored) {
        }
    }

    private static LinearLayout findStoryMentionContainer(View pageView, Context ctx) {
        if (cachedTopBarId < 0) {
            cachedTopBarId = ctx.getResources().getIdentifier("reel_header_extras_container", "id", ctx.getPackageName());
        }
        if (cachedHeaderId < 0) {
            cachedHeaderId = ctx.getResources().getIdentifier("reel_viewer_text_container", "id", ctx.getPackageName());
        }
        View cur = pageView;
        for (int depth = 0; depth < 8 && cur != null; depth++) {
            if (cachedTopBarId != 0) {
                View bar = cur.findViewById(cachedTopBarId);
                if (bar instanceof LinearLayout) {
                    return (LinearLayout) bar;
                }
            }
            if (cachedHeaderId != 0) {
                View hdr = cur.findViewById(cachedHeaderId);
                if (hdr instanceof LinearLayout) {
                    return (LinearLayout) hdr;
                }
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return null;
    }

    private static void showStoryMentionsDialog(
            Context ctx, final List<String> rawUsers, final List<String> labels
    ) {
        final Activity act = InstagramRuntime.getCurrentResumedActivity();
        if (act == null || act.isFinishing() || act.isDestroyed() || labels == null || labels.isEmpty()) {
            return;
        }
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            InstagramRuntime.enforceAppLockOverlay(act);
            return;
        }
        try {
            final String[] items = labels.toArray(new String[0]);
            final AlertDialog dlg = new AlertDialog.Builder(act, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(InstagramI18n.t("Tài khoản được nhắc trên Tin (" + items.length + ")",
                            "Accounts mentioned in Story (" + items.length + ")"))
                    .setItems(items, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            if (which < 0 || rawUsers == null || which >= rawUsers.size()) {
                                return;
                            }
                            if (act.isFinishing() || act.isDestroyed()
                                    || (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked())) {
                                return;
                            }
                            String username = rawUsers.get(which);
                            if (!isSafeInstagramUsername(username)) {
                                return;
                            }
                            try {
                                Uri profileUri = new Uri.Builder()
                                        .scheme("https")
                                        .authority("www.instagram.com")
                                        .appendPath(username)
                                        .appendPath("")
                                        .build();
                                Intent open = new Intent(Intent.ACTION_VIEW, profileUri);
                                open.setPackage(act.getPackageName());
                                act.startActivity(open);
                            } catch (Throwable ignored) {
                            }
                        }
                    })
                    .setPositiveButton(InstagramI18n.t("Đóng", "Close"), null)
                    .create();
            dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    synchronized (ACTIVE_MEDIA_DIALOGS) {
                        if (ACTIVE_MEDIA_DIALOGS.get(act) == dlg) {
                            ACTIVE_MEDIA_DIALOGS.remove(act);
                        }
                    }
                }
            });
            trackAndShowMediaDialog(act, dlg);
        } catch (Throwable ignored) {
        }
    }

    public static void recordStoryMentions(List<String> handles) {
        if (handles == null || handles.isEmpty() || !InstagramSettings.isActive(InstagramPatchFeature.STORY_MENTION_INDICATOR)) {
            return;
        }
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < handles.size(); i++) {
            String h = handles.get(i);
            if (h == null || h.isEmpty()) {
                continue;
            }
            if (joined.length() > 0) {
                joined.append(", ");
            }
            joined.append(h);
        }
        if (joined.length() == 0) {
            return;
        }
        String entryPayload = joined.toString();
        synchronized (STORY_MENTIONS_LOG) {
            if (!STORY_MENTIONS_LOG.isEmpty() && STORY_MENTIONS_LOG.getFirst().endsWith(" | " + entryPayload)) {
                return;
            }
            STORY_MENTIONS_LOG.addFirst(timestampName() + " | " + entryPayload);
            while (STORY_MENTIONS_LOG.size() > 40) {
                STORY_MENTIONS_LOG.removeLast();
            }
        }
    }

    public static void onStoryBound(Object reelItem) {
        if (reelItem == null || !InstagramSettings.isActive(InstagramPatchFeature.STORY_MENTION_INDICATOR)) {
            return;
        }
        try {
            List<String> rawUsers = new ArrayList<>();
            List<String> handles = new ArrayList<>();
            extractStoryMentionPairs(reelItem, rawUsers, handles);
            if (!handles.isEmpty()) {
                recordStoryMentions(handles);
                return;
            }
            String summary = reelItem.toString();
            if (summary.contains("mention") || summary.contains("reel_mentions")) {
                synchronized (STORY_MENTIONS_LOG) {
                    STORY_MENTIONS_LOG.addFirst(timestampName() + " | " + InstagramI18n.t("Phát hiện thẻ nhắc trên Tin", "Story mention detected"));
                    while (STORY_MENTIONS_LOG.size() > 40) {
                        STORY_MENTIONS_LOG.removeLast();
                    }
                }
                InstagramLogger.localNote("Hidden/tagged Story mention inspected");
            }
        } catch (Throwable ignored) {
        }
    }

    public static List<String> getStoryMentionsSnapshot() {
        synchronized (STORY_MENTIONS_LOG) {
            return new ArrayList<>(STORY_MENTIONS_LOG);
        }
    }

    // ── 7. Passive Follower Tracker (Persisted Baseline + Explicit Diff) ───────

    private static void hydrateFollowersIfNeeded() {
        if (followersHydrated) {
            return;
        }
        synchronized (BASELINE_FOLLOWERS) {
            if (followersHydrated) {
                return;
            }
            try {
                JSONArray baseArr = new JSONArray(InstagramSettings.getFollowerBaselineJson());
                int n = Math.min(baseArr.length(), MAX_PERSISTED_FOLLOWERS);
                for (int i = 0; i < n; i++) {
                    String h = baseArr.optString(i, "");
                    if (!h.isEmpty()) {
                        BASELINE_FOLLOWERS.add(h);
                    }
                }
            } catch (Throwable ignored) {
            }
            try {
                JSONArray unfArr = new JSONArray(InstagramSettings.getFollowerUnfollowersJson());
                int n = Math.min(unfArr.length(), MAX_PERSISTED_FOLLOWERS);
                for (int i = 0; i < n; i++) {
                    String h = unfArr.optString(i, "");
                    if (!h.isEmpty()) {
                        LAST_UNFOLLOWERS.add(h);
                    }
                }
            } catch (Throwable ignored) {
            }
            followersHydrated = true;
        }
    }

    private static String encodeHandleArray(Iterable<String> handles) {
        JSONArray arr = new JSONArray();
        int count = 0;
        for (String h : handles) {
            if (h != null && !h.isEmpty()) {
                arr.put(h);
                count++;
                if (count >= MAX_PERSISTED_FOLLOWERS) {
                    break;
                }
            }
        }
        return arr.toString();
    }

    public static void onFollowRowBound(Object rowState) {
        if (rowState == null || !InstagramSettings.isActive(InstagramPatchFeature.PASSIVE_FOLLOWER_TRACKER)) {
            return;
        }
        hydrateFollowersIfNeeded();
        String handle = extractUsername(rowState);
        if (handle != null && !handle.isEmpty()
                && handle.length() <= MAX_FOLLOWER_HANDLE_LEN
                && CURRENT_FOLLOWER_SCAN.size() < MAX_PERSISTED_FOLLOWERS) {
            CURRENT_FOLLOWER_SCAN.add(handle);
        }
    }

    public static String getFollowerStatusSummary() {
        hydrateFollowersIfNeeded();
        return InstagramI18n.t(
                "Đã quét phiên này: " + CURRENT_FOLLOWER_SCAN.size()
                        + " | Mốc so sánh: " + BASELINE_FOLLOWERS.size()
                        + " | Hủy theo dõi gần nhất: " + LAST_UNFOLLOWERS.size(),
                "Scanned this session: " + CURRENT_FOLLOWER_SCAN.size()
                        + " | Baseline: " + BASELINE_FOLLOWERS.size()
                        + " | Last unfollowers: " + LAST_UNFOLLOWERS.size()
        );
    }

    public static List<String> getLastUnfollowersSnapshot() {
        hydrateFollowersIfNeeded();
        synchronized (LAST_UNFOLLOWERS) {
            return new ArrayList<>(LAST_UNFOLLOWERS);
        }
    }

    public static List<String> commitFollowerSnapshotAndDiff() {
        hydrateFollowersIfNeeded();
        List<String> unfollowed = new ArrayList<>();
        String baselineJson = null;
        boolean computedDiff = false;
        synchronized (BASELINE_FOLLOWERS) {
            Set<String> scanCopy;
            synchronized (CURRENT_FOLLOWER_SCAN) {
                scanCopy = new HashSet<>(CURRENT_FOLLOWER_SCAN);
            }
            if (!BASELINE_FOLLOWERS.isEmpty() && !scanCopy.isEmpty()) {
                computedDiff = true;
                for (String prev : BASELINE_FOLLOWERS) {
                    if (!scanCopy.contains(prev)) {
                        unfollowed.add(prev);
                    }
                }
                Collections.sort(unfollowed);
            }
            if (!scanCopy.isEmpty()) {
                BASELINE_FOLLOWERS.clear();
                BASELINE_FOLLOWERS.addAll(scanCopy);
                baselineJson = encodeHandleArray(BASELINE_FOLLOWERS);
                synchronized (CURRENT_FOLLOWER_SCAN) {
                    CURRENT_FOLLOWER_SCAN.clear();
                }
            }
        }
        if (baselineJson != null) {
            InstagramSettings.setFollowerBaselineJson(baselineJson);
        }
        if (computedDiff) {
            synchronized (LAST_UNFOLLOWERS) {
                LAST_UNFOLLOWERS.clear();
                LAST_UNFOLLOWERS.addAll(unfollowed);
                InstagramSettings.setFollowerUnfollowersJson(encodeHandleArray(LAST_UNFOLLOWERS));
            }
        }
        synchronized (LAST_UNFOLLOWERS) {
            return new ArrayList<>(LAST_UNFOLLOWERS);
        }
    }

    public static void clearLocalVaults() {
        synchronized (INSTANTS_VAULT) {
            INSTANTS_VAULT.clear();
        }
        synchronized (STORY_MENTIONS_LOG) {
            STORY_MENTIONS_LOG.clear();
        }
        synchronized (BASELINE_FOLLOWERS) {
            BASELINE_FOLLOWERS.clear();
            synchronized (CURRENT_FOLLOWER_SCAN) {
                CURRENT_FOLLOWER_SCAN.clear();
            }
            synchronized (LAST_UNFOLLOWERS) {
                LAST_UNFOLLOWERS.clear();
            }
            followersHydrated = true;
        }
        InstagramSettings.setFollowerBaselineJson("[]");
        InstagramSettings.setFollowerUnfollowersJson("[]");
    }

    static void resetFollowersForTests() {
        synchronized (BASELINE_FOLLOWERS) {
            BASELINE_FOLLOWERS.clear();
            CURRENT_FOLLOWER_SCAN.clear();
            synchronized (LAST_UNFOLLOWERS) {
                LAST_UNFOLLOWERS.clear();
            }
            followersHydrated = false;
        }
    }

    // ── 8. Strict Allowlist JPEG EXIF/GPS Scrubber (ITU-T T.81 + Post-EOI Trim) ─

    private static final byte[] ICC_PROFILE_MAGIC = new byte[] {
            'I', 'C', 'C', '_', 'P', 'R', 'O', 'F', 'I', 'L', 'E', 0
    };

    private static boolean isIccProfileSegment(byte[] data, int payloadStart, int payloadLen) {
        if (payloadLen < ICC_PROFILE_MAGIC.length) {
            return false;
        }
        for (int k = 0; k < ICC_PROFILE_MAGIC.length; k++) {
            if (data[payloadStart + k] != ICC_PROFILE_MAGIC[k]) {
                return false;
            }
        }
        return true;
    }

    public static byte[] scrubJpegExifGps(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 4
                || (jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return jpegBytes;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpegBytes.length);
        out.write(0xFF);
        out.write(0xD8);
        int i = 2;
        int n = jpegBytes.length;
        while (i < n) {
            if ((jpegBytes[i] & 0xFF) != 0xFF) {
                // Unexpected non-marker before SOS: fail closed (never dump raw unparsed APP1/GPS)
                break;
            }
            // Skip ITU-T T.81 repeated 0xFF fill bytes
            while (i < n && (jpegBytes[i] & 0xFF) == 0xFF) {
                i++;
            }
            if (i >= n) {
                break;
            }
            int marker = jpegBytes[i] & 0xFF;
            i++;
            // Standalone / stuffed markers with no length field (0x00, TEM 0x01, RST0..7 0xD0..0xD7, SOI 0xD8)
            if (marker == 0x00 || marker == 0x01 || marker == 0xD8 || (marker >= 0xD0 && marker <= 0xD7)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                break;
            }
            if (marker == 0xDA) {
                // Start of Scan: copy entropy-coded scan up through primary EOI (0xFF 0xD9),
                // trimming any appended post-EOI Motion Photo / Ultra HDR secondary JPEG trailers
                out.write(0xFF);
                out.write(0xDA);
                if (i + 2 > n) {
                    break;
                }
                int sosLen = ((jpegBytes[i] & 0xFF) << 8) | (jpegBytes[i + 1] & 0xFF);
                if (sosLen < 2 || i + sosLen > n) {
                    break;
                }
                out.write(jpegBytes, i, sosLen);
                int scanStart = i + sosLen;
                int scanEnd = n;
                for (int p = scanStart; p + 1 < n; p++) {
                    if ((jpegBytes[p] & 0xFF) == 0xFF) {
                        int next = jpegBytes[p + 1] & 0xFF;
                        if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                            p++;
                            continue;
                        }
                        if (next == 0xD9) {
                            scanEnd = p + 2;
                            break;
                        }
                    }
                }
                out.write(jpegBytes, scanStart, scanEnd - scanStart);
                break;
            }
            if (i + 2 > n) {
                break;
            }
            int segLen = ((jpegBytes[i] & 0xFF) << 8) | (jpegBytes[i + 1] & 0xFF);
            if (segLen < 2 || i + segLen > n) {
                // Malformed length: fail closed instead of leaking raw APP1/EXIF/GPS bytes
                break;
            }
            // Strict APPn allowlist: keep only APP0 (JFIF), APP2 iff ICC_PROFILE, and APP14 (Adobe); strip COM (0xFE) and all other APPn
            boolean strip = (marker == 0xFE)
                    || (marker >= 0xE0 && marker <= 0xEF
                        && marker != 0xE0
                        && marker != 0xEE
                        && !(marker == 0xE2 && isIccProfileSegment(jpegBytes, i + 2, segLen - 2)));
            if (!strip) {
                out.write(0xFF);
                out.write(marker);
                out.write(jpegBytes, i, segLen);
            }
            i += segLen;
        }
        return out.toByteArray();
    }

    // ── 9. Runtime MobileConfig Override Engine (Atomic Volatile Map Swap) ────

    public static void reloadMobileConfigOverrides() {
        Map<String, Object> next = new HashMap<>();
        try {
            String raw = InstagramSettings.getMobileConfigOverridesJson();
            if (raw != null && !raw.isEmpty() && !"{}".equals(raw.trim())) {
                JSONObject obj = new JSONObject(raw);
                Iterator<String> it = obj.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    Object v = obj.opt(k);
                    if (k != null && v != null && v != JSONObject.NULL) {
                        next.put(k.trim(), v);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        mcOverrides = Collections.unmodifiableMap(next);
    }

    public static boolean overrideBoolean(long specifier, boolean original) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.MOBILECONFIG_OVERRIDE_ENGINE)) {
            return original;
        }
        Object v = lookupOverride(specifier);
        return v instanceof Boolean ? (Boolean) v : original;
    }

    public static long overrideLong(long specifier, long original) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.MOBILECONFIG_OVERRIDE_ENGINE)) {
            return original;
        }
        Object v = lookupOverride(specifier);
        return v instanceof Number ? ((Number) v).longValue() : original;
    }

    public static double overrideDouble(long specifier, double original) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.MOBILECONFIG_OVERRIDE_ENGINE)) {
            return original;
        }
        Object v = lookupOverride(specifier);
        return v instanceof Number ? ((Number) v).doubleValue() : original;
    }

    public static String overrideString(long specifier, String original) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.MOBILECONFIG_OVERRIDE_ENGINE)) {
            return original;
        }
        Object v = lookupOverride(specifier);
        return v instanceof String ? (String) v : original;
    }

    private static Object lookupOverride(long specifier) {
        Map<String, Object> map = mcOverrides;
        if (map.isEmpty()) {
            return null;
        }
        Object direct = map.get(Long.toString(specifier));
        if (direct != null) {
            return direct;
        }
        return map.get("0x" + Long.toHexString(specifier));
    }

    // ── 10. Async Symlink-Safe Media Cache Cleaner ─────────────────────────────

    public static void clearMediaCachesAsync(final Context ctx, final Runnable onDoneUi) {
        if (ctx == null || !InstagramSettings.isActive(InstagramPatchFeature.CLEAR_MEDIA_CACHE_TOOL)) {
            return;
        }
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        IO_POOL.execute(new Runnable() {
            @Override
            public void run() {
                long before = measureCacheBytes(appCtx);
                deleteChildrenSafe(appCtx.getCacheDir());
                deleteChildrenSafe(appCtx.getExternalCacheDir());
                long after = measureCacheBytes(appCtx);
                final long freed = Math.max(0L, before - after);
                final String msg = InstagramI18n.t(
                        "Đã giải phóng " + String.format(Locale.US, "%.1f MB", freed / (1024.0 * 1024.0)),
                        "Freed " + String.format(Locale.US, "%.1f MB", freed / (1024.0 * 1024.0))
                );
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        toast(appCtx, msg);
                        if (onDoneUi != null) {
                            onDoneUi.run();
                        }
                    }
                });
            }
        });
    }

    public static long measureCacheBytes(Context ctx) {
        if (ctx == null) {
            return 0L;
        }
        return dirSize(ctx.getCacheDir(), 0) + dirSize(ctx.getExternalCacheDir(), 0);
    }

    private static long dirSize(File f, int depth) {
        if (f == null || !f.exists() || depth > 8 || isSymlink(f)) {
            return 0L;
        }
        if (f.isFile()) {
            return f.length();
        }
        long sum = 0L;
        File[] kids = f.listFiles();
        if (kids != null) {
            for (File k : kids) {
                sum += dirSize(k, depth + 1);
            }
        }
        return sum;
    }

    private static void deleteChildrenSafe(File dir) {
        if (dir == null || !dir.isDirectory() || isSymlink(dir)) {
            return;
        }
        File[] kids = dir.listFiles();
        if (kids == null) {
            return;
        }
        for (File k : kids) {
            if (isSymlink(k)) {
                continue;
            }
            if (k.isDirectory()) {
                deleteChildrenSafe(k);
            }
            try {
                k.delete();
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isSymlink(File file) {
        try {
            File parent = file.getParentFile();
            if (parent == null) {
                return false;
            }
            File canonParent = parent.getCanonicalFile();
            File expected = new File(canonParent, file.getName());
            return !expected.getCanonicalFile().equals(expected.getAbsoluteFile());
        } catch (Throwable ignored) {
            return true;
        }
    }

    // ── 11. Hardened Scoped Storage Downloader (IS_PENDING + Meta CDN Allowlist) ─

    public static String sanitizeFileToken(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "media";
        }
        String clean = raw.replaceAll("[^A-Za-z0-9._-]", "_");
        while (clean.contains("..")) {
            clean = clean.replace("..", "_");
        }
        while (clean.startsWith(".")) {
            clean = clean.substring(1);
        }
        if (clean.isEmpty()) {
            return "media";
        }
        return clean.length() > 80 ? clean.substring(0, 80) : clean;
    }

    public static boolean isAllowedMetaCdnUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        try {
            URI u = new URI(url.trim());
            if (!"https".equalsIgnoreCase(u.getScheme())) {
                return false;
            }
            if (u.getRawUserInfo() != null) {
                return false;
            }
            int port = u.getPort();
            if (port != -1 && port != 443) {
                return false;
            }
            String host = u.getHost();
            if (host == null || host.isEmpty()) {
                return false;
            }
            String h = host.toLowerCase(Locale.US);
            while (h.endsWith(".")) {
                h = h.substring(0, h.length() - 1);
            }
            // Strict Meta media CDN allowlist only (excludes *.instagram.com / l.instagram.com open redirectors)
            return h.endsWith(".cdninstagram.com")
                    || h.equals("cdninstagram.com")
                    || h.endsWith(".fbcdn.net")
                    || h.equals("fbcdn.net")
                    || h.endsWith(".fbsbx.com");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRejectedDownloadContentType(String ct) {
        if (ct == null || ct.isEmpty()) {
            return false;
        }
        String low = ct.toLowerCase(Locale.US);
        return low.startsWith("text/") || low.contains("json") || low.contains("xml") || low.contains("html");
    }

    private static HttpURLConnection openAllowedCdnConnection(String url) throws IOException {
        HttpURLConnection conn = null;
        String currentUrl = url != null ? url.trim() : "";
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (!isAllowedMetaCdnUrl(currentUrl)) {
                throw new IOException("Disallowed redirect host");
            }
            conn = (HttpURLConnection) new URL(currentUrl).openConnection();
            try {
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setInstanceFollowRedirects(false);
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (loc == null || loc.isEmpty()) {
                        throw new IOException("Empty redirect");
                    }
                    try {
                        currentUrl = new URI(currentUrl).resolve(loc.trim()).toString();
                    } catch (Throwable e) {
                        throw new IOException("Invalid redirect URI");
                    }
                    continue;
                }
                if (code < 200 || code >= 300) {
                    conn.disconnect();
                    conn = null;
                    throw new IOException("HTTP " + code);
                }
                return conn;
            } catch (IOException io) {
                if (conn != null) {
                    conn.disconnect();
                }
                throw io;
            } catch (Throwable t) {
                if (conn != null) {
                    conn.disconnect();
                }
                throw new IOException("Connection failed", t);
            }
        }
        throw new IOException("Redirect limit exceeded");
    }

    private static String[] resolveMediaMimeAndExt(String contentType, boolean isVideo) {
        String low = contentType != null ? contentType.toLowerCase(Locale.US) : "";
        if (isVideo) {
            return new String[]{"video/mp4", ".mp4"};
        }
        if (low.startsWith("image/webp")) {
            return new String[]{"image/webp", ".webp"};
        }
        if (low.startsWith("image/png")) {
            return new String[]{"image/png", ".png"};
        }
        return new String[]{"image/jpeg", ".jpg"};
    }

    private static void downloadUrlToGallery(final Context ctx, final String url, final String baseName, final boolean isVideoHint) {
        if (!isAllowedMetaCdnUrl(url)) {
            toast(ctx, InstagramI18n.t("Từ chối tải từ nguồn không hợp lệ.", "Blocked untrusted download host."));
            return;
        }
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        toast(appCtx, InstagramI18n.t("Đang tải xuống chất lượng cao...", "Downloading HD media..."));
        try {
            IO_POOL.execute(new Runnable() {
                @Override
                public void run() {
                    HttpURLConnection conn = null;
                    try {
                        conn = openAllowedCdnConnection(url);
                        String ct = conn.getContentType();
                        if (isRejectedDownloadContentType(ct)) {
                            throw new IOException("Unexpected non-media Content-Type");
                        }
                        long contentLen = conn.getContentLengthLong();
                        if (contentLen > MAX_DOWNLOAD_BYTES) {
                            throw new IOException("Media Content-Length exceeds cap");
                        }
                        boolean isVideo = isVideoHint;
                        if (ct != null) {
                            String lowerCt = ct.toLowerCase(Locale.US);
                            if (lowerCt.startsWith("video/")) {
                                isVideo = true;
                            } else if (lowerCt.startsWith("image/")) {
                                isVideo = false;
                            }
                        }
                        String[] mimeExt = resolveMediaMimeAndExt(ct, isVideo);
                        InputStream in = conn.getInputStream();
                        try {
                            writeToMediaStore(appCtx, in, sanitizeFileToken(baseName), isVideo, mimeExt[0], mimeExt[1]);
                        } finally {
                            in.close();
                        }
                        InstagramSettings.recordMediaSaved();
                        toast(appCtx, InstagramI18n.t("Đã lưu vào thư viện (Instagram X0R).", "Saved to gallery (Instagram X0R)."));
                    } catch (Throwable t) {
                        InstagramLogger.error("Media download failed", t);
                        toast(appCtx, InstagramI18n.t("Tải xuống thất bại.", "Download failed."));
                    } finally {
                        if (conn != null) {
                            conn.disconnect();
                        }
                    }
                }
            });
        } catch (Throwable rejected) {
            toast(appCtx, InstagramI18n.t("Hàng đợi tải đang bận, thử lại sau.", "Download queue busy, try again shortly."));
        }
    }

    private static void writeToMediaStore(
            Context ctx, InputStream in, String safeBaseName, boolean isVideo, String mime, String ext
    ) throws IOException {
        String fileName = sanitizeFileToken(safeBaseName) + ext;

        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/Instagram X0R");
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri collection = isVideo ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Uri uri = cr.insert(collection, cv);
            if (uri == null) {
                throw new IOException("MediaStore insert returned null");
            }
            boolean ok = false;
            try {
                OutputStream out = cr.openOutputStream(uri);
                if (out == null) {
                    throw new IOException("MediaStore openOutputStream returned null");
                }
                try {
                    copyStreamCapped(in, out, MAX_DOWNLOAD_BYTES);
                } finally {
                    out.close();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                ok = true;
            } finally {
                if (!ok) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
            }
            return;
        }

        // Legacy API 26-28 with strict canonical confinement & partial-file cleanup
        File root = Environment.getExternalStoragePublicDirectory(
                isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES);
        File outDir = new File(root, "Instagram X0R");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }
        File outFile = new File(outDir, fileName);
        String canonDir = outDir.getCanonicalPath() + File.separator;
        if (!outFile.getCanonicalPath().startsWith(canonDir)) {
            throw new IOException("Path traversal blocked");
        }
        boolean ok = false;
        try {
            FileOutputStream fos = new FileOutputStream(outFile);
            try {
                copyStreamCapped(in, fos, MAX_DOWNLOAD_BYTES);
            } finally {
                fos.close();
            }
            ok = true;
        } finally {
            if (!ok) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void downloadAudioToMusic(final Context ctx, final String url, final String baseName) {
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        toast(appCtx, InstagramI18n.t("Đang tải tin nhắn thoại...", "Downloading voice message..."));
        try {
            IO_POOL.execute(new Runnable() {
                @Override
                public void run() {
                    HttpURLConnection conn = null;
                    try {
                        conn = openAllowedCdnConnection(url);
                        String ct = conn.getContentType();
                        if (isRejectedDownloadContentType(ct)) {
                            throw new IOException("Unexpected non-audio Content-Type");
                        }
                        long contentLen = conn.getContentLengthLong();
                        if (contentLen > MAX_AUDIO_DOWNLOAD_BYTES) {
                            throw new IOException("Audio Content-Length exceeds 32 MB cap");
                        }
                        String lowCt = ct != null ? ct.toLowerCase(Locale.US) : "";
                        String ext = lowCt.contains("mpeg") ? ".mp3" : (lowCt.contains("ogg") ? ".ogg" : ".m4a");
                        String mime = ".mp3".equals(ext) ? "audio/mpeg" : (".ogg".equals(ext) ? "audio/ogg" : "audio/mp4");
                        InputStream in = conn.getInputStream();
                        try {
                            writeAudioToMediaStore(appCtx, in, sanitizeFileToken(baseName), ext, mime);
                        } finally {
                            in.close();
                        }
                        InstagramSettings.recordMediaSaved();
                        toast(appCtx, InstagramI18n.t("Đã lưu ghi âm vào Nhạc (Instagram X0R).", "Saved voice note to Music (Instagram X0R)."));
                    } catch (Throwable t) {
                        InstagramLogger.error("Voice download failed", t);
                        toast(appCtx, InstagramI18n.t("Tải tin nhắn thoại thất bại.", "Voice download failed."));
                    } finally {
                        if (conn != null) {
                            conn.disconnect();
                        }
                    }
                }
            });
        } catch (Throwable rejected) {
            toast(appCtx, InstagramI18n.t("Hàng đợi tải đang bận, thử lại sau.", "Download queue busy, try again shortly."));
        }
    }

    private static void writeAudioToMediaStore(
            Context ctx, InputStream in, String safeBaseName, String ext, String mime
    ) throws IOException {
        String fileName = sanitizeFileToken(safeBaseName) + ext;
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/Instagram X0R");
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                throw new IOException("Audio MediaStore insert returned null");
            }
            boolean ok = false;
            try {
                OutputStream out = cr.openOutputStream(uri);
                if (out == null) {
                    throw new IOException("Audio MediaStore openOutputStream returned null");
                }
                try {
                    copyStreamCapped(in, out, MAX_AUDIO_DOWNLOAD_BYTES);
                } finally {
                    out.close();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                ok = true;
            } finally {
                if (!ok) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
            }
            return;
        }

        File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC);
        File outDir = new File(root, "Instagram X0R");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }
        File outFile = new File(outDir, fileName);
        String canonDir = outDir.getCanonicalPath() + File.separator;
        if (!outFile.getCanonicalPath().startsWith(canonDir)) {
            throw new IOException("Path traversal blocked");
        }
        boolean ok = false;
        try {
            FileOutputStream fos = new FileOutputStream(outFile);
            try {
                copyStreamCapped(in, fos, MAX_AUDIO_DOWNLOAD_BYTES);
            } finally {
                fos.close();
            }
            ok = true;
        } finally {
            if (!ok) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void copyStreamCapped(InputStream in, OutputStream out, long maxBytes) throws IOException {
        byte[] buf = new byte[16384];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("Download exceeds safety cap");
            }
            out.write(buf, 0, n);
        }
        out.flush();
    }

    // ── 12. Pando-Bridge Extractors (Zero R8-Broken Reflection) ────────────────

    private static Object resolveCarouselItem(Object media, int index) {
        if (media == null || index < 0) {
            return media;
        }
        try {
            List<?> pages = mediaCarouselList(media);
            if (pages != null && index < pages.size() && pages.get(index) != null) {
                return pages.get(index);
            }
        } catch (Throwable ignored) {
        }
        return media;
    }

    private static String extractBestVideoUrl(Object media) {
        try {
            List<?> versions = mediaVideoVersions(media);
            if (versions == null || versions.isEmpty()) {
                return null;
            }
            String bestUrl = null;
            int bestWidth = -1;
            for (Object ver : versions) {
                if (ver == null) {
                    continue;
                }
                String u = videoVersionUrl(ver);
                if (u == null || !isAllowedMetaCdnUrl(u)) {
                    continue;
                }
                Integer wObj = videoVersionWidth(ver);
                int w = wObj != null ? wObj : 0;
                if (bestUrl == null || w > bestWidth) {
                    bestUrl = u.trim();
                    bestWidth = w;
                }
            }
            return bestUrl;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractBestImageUrl(Object media) {
        try {
            Object info = mediaImageInfo(media);
            if (info == null) {
                return null;
            }
            List<?> candidates = imageCandidates(info);
            if (candidates == null || candidates.isEmpty()) {
                return null;
            }
            String bestUrl = null;
            int bestWidth = -1;
            for (Object cand : candidates) {
                if (cand == null) {
                    continue;
                }
                String u = imageUrlString(cand);
                if (u == null || !isAllowedMetaCdnUrl(u)) {
                    continue;
                }
                int w = imageUrlWidth(cand);
                if (bestUrl == null || w > bestWidth) {
                    bestUrl = u.trim();
                    bestWidth = w;
                }
            }
            return bestUrl;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String extractCdnMediaUrl(Object media) {
        if (media == null) {
            return null;
        }
        // 1) Primary Pando bytecode bridges (video_versions -> image_versions2 -> carousel page 0)
        String video = extractBestVideoUrl(media);
        if (video != null) {
            return video;
        }
        String image = extractBestImageUrl(media);
        if (image != null) {
            return image;
        }
        try {
            List<?> pages = mediaCarouselList(media);
            if (pages != null && !pages.isEmpty() && pages.get(0) != null && pages.get(0) != media) {
                String firstVid = extractBestVideoUrl(pages.get(0));
                if (firstVid != null) {
                    return firstVid;
                }
                String firstImg = extractBestImageUrl(pages.get(0));
                if (firstImg != null) {
                    return firstImg;
                }
            }
        } catch (Throwable ignored) {
        }
        // 2) Fallback for plain String / kept ImageUrl / test mocks
        String direct = extractAllowedUrlObject(media);
        if (direct != null) {
            return direct;
        }
        String[] candidates = {"getVideoUrl", "getImageUrl", "getUrl"};
        for (String name : candidates) {
            try {
                Method m = media.getClass().getMethod(name);
                if (m.getParameterTypes().length == 0) {
                    String found = extractAllowedUrlObject(m.invoke(media));
                    if (found != null) {
                        return found;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String extractProfilePicUrl(Object user) {
        if (user == null) {
            return null;
        }
        // 1) Primary Pando bytecode bridges (hd_profile_pic_url_info -> profile_pic_url)
        try {
            Object hd = userHdProfilePic(user);
            if (hd != null) {
                String hdUrl = profilePicInfoUrl(hd);
                if (hdUrl != null && isAllowedMetaCdnUrl(hdUrl)) {
                    return hdUrl.trim();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Object pic = userProfilePic(user);
            if (pic != null) {
                String picUrl = imageUrlString(pic);
                if (picUrl != null && isAllowedMetaCdnUrl(picUrl)) {
                    return picUrl.trim();
                }
            }
        } catch (Throwable ignored) {
        }
        // 2) Fallback for test mocks
        String[] methods = {"getHdProfilePicUrlInfo", "getProfilePicUrl"};
        for (String name : methods) {
            try {
                Method m = user.getClass().getMethod(name);
                if (m.getParameterTypes().length == 0) {
                    String found = extractAllowedUrlObject(m.invoke(user));
                    if (found != null) {
                        return found;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return extractCdnMediaUrl(user);
    }

    private static String extractAllowedUrlObject(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            String s = ((String) obj).trim();
            return isAllowedMetaCdnUrl(s) ? s : null;
        }
        try {
            Method getUrl = obj.getClass().getMethod("getUrl");
            if (getUrl.getParameterTypes().length == 0) {
                Object u = getUrl.invoke(obj);
                if (u instanceof String && isAllowedMetaCdnUrl((String) u)) {
                    return ((String) u).trim();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object extractMediaFromHelper(Object helper) {
        if (helper == null) {
            return null;
        }
        try {
            for (Field f : helper.getClass().getDeclaredFields()) {
                if (f.getType().getName().contains("feed.media.Media")) {
                    f.setAccessible(true);
                    return f.get(helper);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T> T extractFieldOfType(Object obj, Class<T> type) {
        if (obj == null) {
            return null;
        }
        try {
            for (Field f : obj.getClass().getDeclaredFields()) {
                if (type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return (T) f.get(obj);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String extractUsername(Object row) {
        if (row == null) {
            return null;
        }
        try {
            String directBridge = userUsername(row);
            if (directBridge != null && !directBridge.isEmpty()) {
                return directBridge;
            }
        } catch (Throwable ignored) {
        }
        String direct = tryGetUsernameDirect(row);
        if (direct != null) {
            return direct;
        }
        try {
            for (Field f : row.getClass().getDeclaredFields()) {
                Class<?> ft = f.getType();
                if (ft.isPrimitive() || ft == String.class) {
                    continue;
                }
                f.setAccessible(true);
                Object nested = f.get(row);
                if (nested == null) {
                    continue;
                }
                String subBridge = userUsername(nested);
                if (subBridge != null && !subBridge.isEmpty()) {
                    return subBridge;
                }
                String sub = tryGetUsernameDirect(nested);
                if (sub != null) {
                    return sub;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String tryGetUsernameDirect(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            Method m = obj.getClass().getMethod("getUsername");
            if (m.getParameterTypes().length == 0 && m.getReturnType() == String.class) {
                Object res = m.invoke(obj);
                if (res instanceof String && !((String) res).isEmpty()) {
                    return (String) res;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Field f = obj.getClass().getDeclaredField("username");
            f.setAccessible(true);
            Object res = f.get(obj);
            if (res instanceof String && !((String) res).isEmpty()) {
                return (String) res;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean looksLikeVideo(String url) {
        String l = url.toLowerCase(Locale.US);
        return l.contains(".mp4") || l.contains("mime_type=video") || l.contains("video_dashinit");
    }

    private static String timestampName() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
    }

    /**
     * Wave 4: Tells Instagram's device_status map that this device has no hardware AV1 decoder
     * while PREFER_VP9_OVER_AV1 is active, preserving the exact runtime value type to prevent ClassCastException.
     */
    public static Object filterHardwareAv1Support(Object reported) {
        try {
            if (!InstagramSettings.isActive(InstagramPatchFeature.PREFER_VP9_OVER_AV1)) {
                return reported;
            }
            if (reported instanceof Boolean) {
                return Boolean.FALSE;
            }
            if (reported instanceof String) {
                String text = (String) reported;
                if ("true".equalsIgnoreCase(text) || "false".equalsIgnoreCase(text)) {
                    return "false";
                }
                if ("1".equals(text) || "0".equals(text)) {
                    return "0";
                }
                return reported;
            }
            if (reported instanceof Integer) {
                return Integer.valueOf(0);
            }
            if (reported instanceof Long) {
                return Long.valueOf(0L);
            }
            return reported;
        } catch (Throwable ignored) {
            return reported;
        }
    }

    private static void toast(final Context ctx, final String text) {
        if (ctx == null || text == null) {
            return;
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        });
    }
}
