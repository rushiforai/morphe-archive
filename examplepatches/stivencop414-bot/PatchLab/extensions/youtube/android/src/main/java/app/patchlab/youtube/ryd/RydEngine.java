package app.patchlab.youtube.ryd;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.patchlab.settings.PatchLabPrefs;

/**
 * PatchLab Return YouTube Dislike — Native Inline Counters Engine.
 *
 * Queries the documented public RYD endpoint:
 *   GET https://returnyoutubedislikeapi.com/votes?videoId=VIDEO_ID
 *
 * Native button integration (zero extra floating bars or cards):
 * 1. Litho RollingNumber hook (onRollingNumberLoaded): formats the Like count directly inside
 *    YouTube's native segmented Like button ("👍 110,720" or "👍 110.7 K").
 * 2. Yoga layout hook (onYogaSetWidth): adds clean horizontal end margin to the native Dislike
 *    icon inside YouTube's segmented pill so the pill widens naturally for the dislike count.
 * 3. Litho ComponentHost hook (onComponentHostContentDescription): attaches a native Canvas
 *    overlay Drawable to the Dislike button host view that draws the estimated dislike count
 *    directly next to the thumbs-down icon ("[ 👍 110,720 | 👎 18,722 ]") in YouTube's exact
 *    typography and live foreground color (or right below the icon on square compact buttons).
 * 4. Litho TextComponentSpec hook (onLithoTextLoaded): injects dislike/like counts directly
 *    into text-based Litho buttons when present.
 *
 * Privacy & integrity guarantees:
 * - Zero Google account credentials, cookies, tokens, or PII sent.
 * - Read-only by default (no vote submission without explicit consent).
 * - Never fabricates numbers or substitutes "0" when data is unavailable.
 * - Handles HTTP 400, 404, 429 backoff, stale-request cancellation, and local TTL cache.
 *
 * Attribution: Powered by Return YouTube Dislike (https://returnyoutubedislike.com, GPLv3).
 */
public final class RydEngine {
    private static final String TAG = "PatchLab-RYD";
    private static final String API_BASE = "https://returnyoutubedislikeapi.com/votes?videoId=";
    private static final String CACHE_PREFS = "patchlab_ryd_cache";
    private static final int CONNECT_TIMEOUT_MS = 6000;
    private static final int READ_TIMEOUT_MS = 8000;
    private static final int MAX_RETRIES = 1;
    private static final int MAX_MEM_CACHE = 120;
    private static final long LITHO_BG_WAIT_MS = 750L;

    // YogaNative YGEdge constants
    private static final int YOGA_EDGE_LEFT = 0;
    private static final int YOGA_EDGE_RIGHT = 2;

    private static final Typeface COUNT_TYPEFACE = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final float BESIDE_TEXT_SP = 12.5f;
    private static final float BELOW_TEXT_SP = 9.5f;

    public static final class VoteData {
        public final String videoId;
        public final long likes;
        public final long dislikes;
        public final double rating;
        public final long viewCount;
        public final boolean deleted;
        public final long fetchedAtWallMs;
        public final boolean available;
        public final String errorReason;

        public VoteData(
                String videoId, long likes, long dislikes, double rating,
                long viewCount, boolean deleted, long fetchedAtWallMs,
                boolean available, String errorReason
        ) {
            this.videoId = videoId;
            this.likes = likes;
            this.dislikes = dislikes;
            this.rating = rating;
            this.viewCount = viewCount;
            this.deleted = deleted;
            this.fetchedAtWallMs = fetchedAtWallMs;
            this.available = available;
            this.errorReason = errorReason;
        }

        public static VoteData unavailable(String videoId, String reason) {
            return new VoteData(videoId, -1L, -1L, -1.0, -1L, false,
                    System.currentTimeMillis(), false, reason);
        }

        public double approvalPercent(long officialLikesOverride) {
            long effectiveLikes = officialLikesOverride >= 0 ? officialLikesOverride : likes;
            if (effectiveLikes < 0 || dislikes < 0) return -1.0;
            long total = effectiveLikes + dislikes;
            if (total <= 0) return -1.0;
            return (effectiveLikes * 100.0) / total;
        }
    }

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<String, VoteData> MEM_CACHE =
            new ConcurrentHashMap<String, VoteData>();
    private static final ConcurrentHashMap<String, Future<?>> IN_FLIGHT =
            new ConcurrentHashMap<String, Future<?>>();
    private static final AtomicReference<String> ACTIVE_VIDEO_ID = new AtomicReference<String>(null);
    private static final AtomicInteger LOG_BUDGET = new AtomicInteger(10);

    // Main-thread only map tracking Litho ComponentHosts carrying inline Dislike drawables
    private static final WeakHashMap<View, DislikeButtonCountDrawable> DISLIKE_HOSTS =
            new WeakHashMap<View, DislikeButtonCountDrawable>();

    // Thread-local sliding window of last 2 Yoga widths on layout thread to spot [like -> 1dp divider -> dislike icon]
    private static final ThreadLocal<float[]> PREV_YOGA_WIDTHS = new ThreadLocal<float[]>() {
        @Override
        protected float[] initialValue() {
            return new float[2];
        }
    };

    // Reusable ThreadLocal Paint for Yoga text measurement (avoids per-node Paint allocation on layout thread)
    private static final ThreadLocal<Paint> YOGA_MEASURE_PAINT = new ThreadLocal<Paint>() {
        @Override
        protected Paint initialValue() {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setTypeface(COUNT_TYPEFACE);
            return p;
        }
    };

    private static volatile long rateLimitedUntilElapsedMs = 0L;
    private static volatile WeakReference<Activity> hostActivityRef = new WeakReference<Activity>(null);
    private static volatile long lastOfficialLikes = -1L;
    private static volatile String lastOfficialLikesVideoId = null;
    private static volatile boolean activeDataMismatch = false;
    private static volatile float lastDislikeIconWidthPx = -1f;
    private static volatile int accessibilityTagId = -1;
    private static volatile Method yogaSetMarginMethod = null;
    private static volatile boolean yogaMethodResolved = false;

    private RydEngine() {}

    public static void attachActivity(Activity activity) {
        if (activity != null) {
            hostActivityRef = new WeakReference<Activity>(activity);
        }
    }

    public static void recordOfficialLikes(String videoId, long officialLikes) {
        if (videoId != null && officialLikes >= 0) {
            lastOfficialLikesVideoId = videoId;
            lastOfficialLikes = officialLikes;
        }
    }

    public static void onVideoChanged(String videoId) {
        if (!PatchLabPrefs.isRydEnabled()) {
            ACTIVE_VIDEO_ID.set(null);
            invalidateDislikeOverlaysOnMain();
            return;
        }
        if (videoId == null || videoId.trim().isEmpty()) return;
        final String cleanId = videoId.trim();
        activeDataMismatch = false;
        String prev = ACTIVE_VIDEO_ID.getAndSet(cleanId);
        if (cleanId.equals(prev)) {
            if (getCachedValid(cleanId) != null) {
                invalidateDislikeOverlaysOnMain();
                return;
            }
        } else {
            LOG_BUDGET.set(10);
            // Clear stale numbers immediately on video switch!
            invalidateDislikeOverlaysOnMain();
            if (prev != null) {
                Future<?> stale = IN_FLIGHT.remove(prev);
                if (stale != null) stale.cancel(true);
            }
        }

        VoteData cached = getCachedValid(cleanId);
        if (cached != null) {
            invalidateDislikeOverlaysOnMain();
            return;
        }

        if (IN_FLIGHT.containsKey(cleanId)) return;

        Future<?> f = EXECUTOR.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    VoteData data = fetchVotes(cleanId);
                    if (data.available) {
                        putCache(cleanId, data);
                    }
                    if (cleanId.equals(ACTIVE_VIDEO_ID.get())) {
                        invalidateDislikeOverlaysOnMain();
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "RYD fetch error for " + cleanId + ": " + t.getMessage());
                    if (cleanId.equals(ACTIVE_VIDEO_ID.get())) {
                        invalidateDislikeOverlaysOnMain();
                    }
                } finally {
                    IN_FLIGHT.remove(cleanId);
                }
            }
        });
        IN_FLIGHT.put(cleanId, f);
    }

    // ---- 1. Yoga Layout Hook: widens native Dislike button inside YouTube's segmented pill ----

    public static void onYogaSetWidth(long nodePointer, float width) {
        try {
            if (!PatchLabPrefs.isRydEnabled() || !PatchLabPrefs.isRydShowDislikes()) return;
            Context ctx = getBestContext();
            if (ctx == null) return;
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();

            float[] prev = PREV_YOGA_WIDTHS.get();
            if (prev == null) return;

            float dp1 = exactDp(1f, dm);
            float dp24 = exactDp(24f, dm);
            float dp260 = exactDp(260f, dm);

            // Pattern inside segmented_like_dislike_button:
            // [like section (>=24dp..260dp)] -> [1dp vertical divider] -> [dislike icon (16/18/20/24dp)]
            boolean afterSeparator = prev[0] >= dp24 && prev[0] < dp260 && Math.abs(prev[1] - dp1) < 1.15f;
            prev[0] = prev[1];
            prev[1] = width;

            if (!afterSeparator) return;

            boolean isIconWidth = Math.abs(width - exactDp(16f, dm)) < 1.2f
                    || Math.abs(width - exactDp(18f, dm)) < 1.2f
                    || Math.abs(width - exactDp(20f, dm)) < 1.2f
                    || Math.abs(width - exactDp(24f, dm)) < 1.2f;
            if (!isIconWidth) return;

            lastDislikeIconWidthPx = width;

            boolean narrowScreen = dm.widthPixels < exactDp(380f, dm);
            String sample = buildDislikeDisplayText(!narrowScreen);
            if (sample == null || sample.isEmpty()) {
                boolean full = PatchLabPrefs.isRydFullNumbers() && !narrowScreen;
                sample = full ? "888,888" : "88.8 K";
                if (!narrowScreen && PatchLabPrefs.isRydShowPercent()) {
                    sample = sample + " · 99%";
                }
            }

            Paint p = YOGA_MEASURE_PAINT.get();
            if (p == null) {
                p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setTypeface(COUNT_TYPEFACE);
            }
            p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, BESIDE_TEXT_SP, dm));

            float startGap = exactDp(8f, dm);
            float endGap = exactDp(6f, dm);
            float maxMargin = exactDp(narrowScreen ? 72f : 96f, dm);
            float margin = Math.min(maxMargin, startGap + endGap + (float) Math.ceil(p.measureText(sample)));

            int edge = isRtlLocale() ? YOGA_EDGE_LEFT : YOGA_EDGE_RIGHT;
            if (invokeYogaSetMargin(nodePointer, edge, margin)) {
                if (LOG_BUDGET.getAndDecrement() > 0) {
                    Log.i(TAG, "Yoga widened native Dislike pill: iconW=" + width + " margin=" + margin + " sample='" + sample + "'");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onYogaSetWidth error: " + t.getMessage());
        }
    }

    private static boolean invokeYogaSetMargin(long nodePtr, int edge, float margin) {
        if (!yogaMethodResolved) {
            yogaMethodResolved = true;
            try {
                Class<?> cls = Class.forName("com.facebook.yoga.YogaNative");
                Method m = cls.getDeclaredMethod("jni_YGNodeStyleSetMarginJNI", long.class, int.class, float.class);
                m.setAccessible(true);
                yogaSetMarginMethod = m;
            } catch (Throwable t) {
                Log.w(TAG, "Could not resolve YogaNative.jni_YGNodeStyleSetMarginJNI: " + t.getMessage());
            }
        }
        Method m = yogaSetMarginMethod;
        if (m == null) return false;
        try {
            m.invoke(null, Long.valueOf(nodePtr), Integer.valueOf(edge), Float.valueOf(margin));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // ---- 2. Litho ComponentHost Hook: draws Dislike count natively inside the Dislike button ----

    public static CharSequence onComponentHostContentDescription(View host, CharSequence description) {
        try {
            if (host == null) return description;
            if (!PatchLabPrefs.isRydEnabled()) {
                detachHostOverlay(host);
                return description;
            }

            // If this is the video's native Like button, detach any recycled Dislike overlay,
            // harvest the exact official like count, and reconcile against any stale video state
            // (e.g. returning from a Short to a paused Watch video before progress ticks).
            if (isVideoLikeButtonHost(host, description)) {
                detachHostOverlay(host);
                long parsedLikes = extractLikesFromAccessibility(description);
                if (parsedLikes > 0L) {
                    reconcileActiveVideoFromOfficialLikes(parsedLikes);
                }
                return description;
            }

            if (!PatchLabPrefs.isRydShowDislikes()) {
                detachHostOverlay(host);
                return description;
            }

            boolean isDislike = isDislikeButtonHost(host, description);
            if (!isDislike) {
                detachHostOverlay(host);
                return description;
            }

            DislikeButtonCountDrawable drawable = DISLIKE_HOSTS.get(host);
            if (drawable == null) {
                drawable = new DislikeButtonCountDrawable(host);
                host.getOverlay().add(drawable);
                DISLIKE_HOSTS.put(host, drawable);
                final DislikeButtonCountDrawable dRef = drawable;
                host.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(
                            View v, int left, int top, int right, int bottom,
                            int oldLeft, int oldTop, int oldRight, int oldBottom
                    ) {
                        int w = right - left;
                        int h = bottom - top;
                        if (w > 0 && h > 0) {
                            dRef.setBounds(0, 0, w, h);
                            dRef.invalidateSelf();
                        }
                    }
                });
            }
            drawable.setExpectedDescription(description != null ? description.toString() : "");
            drawable.refresh();

            if (LOG_BUDGET.getAndDecrement() > 0) {
                Log.i(TAG, "Attached native inline Dislike drawable to ComponentHost ("
                        + host.getWidth() + "x" + host.getHeight() + ") desc='" + description + "'");
            }
        } catch (Throwable t) {
            Log.w(TAG, "onComponentHostContentDescription error: " + t.getMessage());
        }
        return description;
    }

    private static void detachHostOverlay(View host) {
        DislikeButtonCountDrawable existing = DISLIKE_HOSTS.remove(host);
        if (existing != null) {
            try {
                host.getOverlay().remove(existing);
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isCommentOrReplyDesc(String descLower) {
        return descLower.contains("comment")
                || descLower.contains("reply")
                || descLower.contains("comentario")
                || descLower.contains("respuesta")
                || descLower.contains("commentaire")
                || descLower.contains("réponse")
                || descLower.contains("kommentar")
                || descLower.contains("antwort")
                || descLower.contains("commento")
                || descLower.contains("risposta")
                || descLower.contains("comentário")
                || descLower.contains("resposta")
                || descLower.contains("post")
                || descLower.contains("publicación");
    }

    private static boolean isVideoLikeButtonHost(View host, CharSequence description) {
        String accId = getElementsAccessibilityId(host);
        if (accId != null) {
            if (accId.startsWith("id.comment") || accId.contains("comment")) return false;
            if (accId.startsWith("id.video.like") || accId.startsWith("id.reel.like")) {
                return true;
            }
        }
        if (description != null && description.length() > 0) {
            String desc = description.toString().toLowerCase(Locale.ROOT);
            if (isCommentOrReplyDesc(desc)) return false;
            if (desc.contains("dislike") || desc.contains("no me gusta") || desc.contains("no me gustó")
                    || desc.contains("não gostei") || desc.contains("je n'aime pas")) {
                return false;
            }
            return desc.contains("like this video")
                    || desc.contains("me gusta")
                    || desc.contains("j'aime cette vidéo")
                    || desc.contains("marcar este video como")
                    || desc.contains("gostei deste vídeo")
                    || desc.contains("mag dieses video");
        }
        return false;
    }

    private static long extractLikesFromAccessibility(CharSequence description) {
        if (description == null || description.length() == 0) return -1L;
        String s = description.toString();
        // Extract first number (exact grouped "110,839" / "19.536.115" OR spoken "16 thousand" / "1.2 million")
        int len = s.length();
        int start = -1;
        int end = -1;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                if (start < 0) start = i;
                end = i + 1;
            } else if (start >= 0) {
                if ((c == ',' || c == '.' || c == '\u00A0' || c == ' ')
                        && i + 1 < len && s.charAt(i + 1) >= '0' && s.charAt(i + 1) <= '9') {
                    continue;
                }
                break;
            }
        }
        if (start < 0 || end <= start) return -1L;
        String numToken = s.substring(start, end);
        String tail = end < len ? s.substring(end).trim().toLowerCase(Locale.ROOT) : "";
        double mult = 1.0;
        if (tail.startsWith("thousand") || tail.startsWith("mil ") || tail.equals("mil") || tail.startsWith("k ")) {
            mult = 1_000.0;
        } else if (tail.startsWith("million") || tail.startsWith("millon") || tail.startsWith("millón")) {
            mult = 1_000_000.0;
        } else if (tail.startsWith("billion") || tail.startsWith("mil millones")) {
            mult = 1_000_000_000.0;
        }
        try {
            if (mult > 1.0) {
                String norm = numToken.replace('\u00A0', ' ').replace(" ", "").replace(',', '.');
                double v = Double.parseDouble(norm);
                return v > 0.0 ? Math.round(v * mult) : -1L;
            }
            StringBuilder digits = new StringBuilder(numToken.length());
            for (int i = 0; i < numToken.length(); i++) {
                char c = numToken.charAt(i);
                if (c >= '0' && c <= '9') digits.append(c);
            }
            if (digits.length() == 0 || digits.length() > 12) return -1L;
            return Long.parseLong(digits.toString());
        } catch (Throwable t) {
            return -1L;
        }
    }

    private static boolean isDislikeButtonHost(View host, CharSequence description) {
        // 1. Check YouTube Elements accessibility tag ID ("id.video.dislike...")
        String accId = getElementsAccessibilityId(host);
        if (accId != null) {
            if (accId.startsWith("id.comment") || accId.contains("comment") || accId.contains("reply")) {
                return false;
            }
            if (accId.startsWith("id.video.dislike") || accId.startsWith("id.reel.dislike")) {
                return true;
            }
        }
        // 2. Check localized content description (strictly excluding comments, replies & community posts)
        if (description != null && description.length() > 0) {
            String desc = description.toString().toLowerCase(Locale.ROOT);
            if (isCommentOrReplyDesc(desc)) {
                return false;
            }
            if (desc.contains("dislike")
                    || desc.contains("no me gusta")
                    || desc.contains("no me gustó")
                    || desc.contains("não gostei")
                    || desc.contains("je n'aime pas")
                    || desc.contains("mag ich nicht")
                    || desc.contains("non mi piace")) {
                return true;
            }
        }
        return false;
    }

    private static String getElementsAccessibilityId(View host) {
        try {
            if (accessibilityTagId < 0) {
                Context ctx = host.getContext();
                accessibilityTagId = ctx.getResources().getIdentifier(
                        "elements_accessibility_view_tag_id", "id", ctx.getPackageName());
            }
            if (accessibilityTagId != 0) {
                Object tag = host.getTag(accessibilityTagId);
                return tag != null ? tag.toString() : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void invalidateDislikeOverlaysOnMain() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    for (DislikeButtonCountDrawable d : DISLIKE_HOSTS.values()) {
                        if (d != null) d.refresh();
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static String buildDislikeDisplayText(boolean allowPercent) {
        if (activeDataMismatch) return null;
        String activeId = ACTIVE_VIDEO_ID.get();
        if (activeId == null) return null;
        // Hot path (Canvas.draw / Yoga layout): read ONLY in-memory cache (zero SharedPreferences I/O)
        VoteData data = getMemCachedValid(activeId);
        if (data == null) return null;
        if (!data.available || data.dislikes < 0) return "\u2014";

        String countStr = formatCount(data.dislikes, PatchLabPrefs.isRydFullNumbers());
        if (allowPercent && PatchLabPrefs.isRydShowPercent()) {
            long officialOverride = activeId.equals(lastOfficialLikesVideoId) ? lastOfficialLikes : -1L;
            double pct = data.approvalPercent(officialOverride);
            if (pct >= 0) {
                return countStr + " \u00B7 " + formatApprovalPercent(pct);
            }
        }
        return countStr;
    }

    private static final class DislikeButtonCountDrawable extends Drawable {
        private final View host;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private String expectedDesc = "";
        private int alpha = 255;

        DislikeButtonCountDrawable(View host) {
            this.host = host;
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(COUNT_TYPEFACE);
        }

        void setExpectedDescription(String desc) {
            this.expectedDesc = desc != null ? desc : "";
        }

        void refresh() {
            int w = host.getWidth();
            int h = host.getHeight();
            if (w > 0 && h > 0) {
                setBounds(0, 0, w, h);
            }
            invalidateSelf();
            host.invalidate();
        }

        @Override
        public void draw(Canvas canvas) {
            try {
                if (!PatchLabPrefs.isRydEnabled() || !PatchLabPrefs.isRydShowDislikes()) return;
                if (!host.isShown()) return;
                int w = host.getWidth();
                int h = host.getHeight();
                if (w <= 0 || h <= 0) return;

                // Ensure Litho didn't recycle this ComponentHost for another button (like or comment)
                CharSequence curDesc = host.getContentDescription();
                if (curDesc == null) return;
                String curDescStr = curDesc.toString();
                if (!TextUtils.equals(curDescStr, expectedDesc)
                        || isCommentOrReplyDesc(curDescStr.toLowerCase(Locale.ROOT))) {
                    return;
                }

                boolean beside = w > h * 1.15f;
                String text = buildDislikeDisplayText(beside);
                if (text == null || text.isEmpty()) return;

                DisplayMetrics dm = host.getResources().getDisplayMetrics();
                if (!beside && text.length() > 6) {
                    // Compact square button: use abbreviated format so it fits neatly under the icon
                    String activeId = ACTIVE_VIDEO_ID.get();
                    VoteData data = activeId != null ? getMemCachedValid(activeId) : null;
                    if (data != null && data.available && data.dislikes >= 0) {
                        text = formatCount(data.dislikes, false);
                    }
                }

                paint.setTextSize(TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP,
                        beside ? BESIDE_TEXT_SP : BELOW_TEXT_SP,
                        dm
                ));

                int color = resolveNativeButtonTextColor(host);
                paint.setColor(color);
                paint.setAlpha((Color.alpha(color) * alpha) / 255);

                if (beside) {
                    float iconW = lastDislikeIconWidthPx > 0 ? lastDislikeIconWidthPx : exactDp(18f, dm);
                    float startShift = iconW + exactDp(8f, dm) - exactDp(6f, dm);
                    float cx = (w + (isRtlLocale() ? -startShift : startShift)) / 2f;
                    Paint.FontMetrics fm = paint.getFontMetrics();
                    float cy = (h - fm.bottom - fm.top) / 2f;
                    canvas.drawText(text, cx, cy, paint);
                } else {
                    float cx = w / 2f;
                    float cy = h - exactDp(2.5f, dm);
                    canvas.drawText(text, cx, cy, paint);
                }

                // Optional subtle 2dp hairline along the bottom of the button ONLY when explicitly enabled in Settings
                if (PatchLabPrefs.isRydShowRatioBar()) {
                    String activeId = ACTIVE_VIDEO_ID.get();
                    VoteData data = activeId != null ? getMemCachedValid(activeId) : null;
                    if (data != null && data.available) {
                        long officialOverride = activeId.equals(lastOfficialLikesVideoId) ? lastOfficialLikes : -1L;
                        double pct = data.approvalPercent(officialOverride);
                        if (pct >= 0) {
                            float padX = exactDp(8f, dm);
                            float barH = exactDp(2f, dm);
                            float barW = Math.max(0f, w - 2f * padX);
                            if (barW > 4f) {
                                float top = h - barH - exactDp(1.5f, dm);
                                float splitX = padX + barW * (float) (pct / 100.0);
                                barPaint.setColor(0x44888888);
                                barRect.set(padX, top, padX + barW, top + barH);
                                canvas.drawRoundRect(barRect, barH, barH, barPaint);
                                barPaint.setColor(isYouTubeDark(host.getContext()) ? PatchLabPrefs.getAccentColor() : 0xFF065FD4);
                                barRect.set(padX, top, splitX, top + barH);
                                canvas.drawRoundRect(barRect, barH, barH, barPaint);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static int resolveNativeButtonTextColor(View host) {
        try {
            // Walk up to the segmented pill container & borrow the exact color of YouTube's Like TextView
            View cur = host;
            int targetW = Math.max(1, host.getHeight() * 2);
            for (int i = 0; i < 4; i++) {
                ViewParent p = cur.getParent();
                if (!(p instanceof View)) break;
                cur = (View) p;
                if (cur.getWidth() >= targetW) {
                    TextView tv = findFirstTextView(cur, 0);
                    if (tv != null) {
                        int c = tv.getCurrentTextColor();
                        if (Color.alpha(c) > 64) return c;
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        return isYouTubeDark(host.getContext()) ? 0xFFF1F1F1 : 0xFF0F0F0F;
    }

    private static TextView findFirstTextView(View v, int depth) {
        if (v instanceof TextView) return (TextView) v;
        if (depth >= 5 || !(v instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) v;
        for (int i = 0; i < vg.getChildCount(); i++) {
            TextView tv = findFirstTextView(vg.getChildAt(i), depth + 1);
            if (tv != null) return tv;
        }
        return null;
    }

    // ---- 3. Native Litho Bytecode Hooks (TextComponentSpec & RollingNumber) ----

    public static CharSequence onLithoTextLoaded(
            StringBuilder pathBuilder,
            String rootTemplate,
            CharSequence original
    ) {
        try {
            if (!PatchLabPrefs.isRydEnabled()) return original;
            if (pathBuilder == null && rootTemplate == null) return original;
            // Zero-alloc fast exit: 99%+ of Litho text nodes are unrelated to like/dislike buttons.
            if (!quickHasLikeToken(pathBuilder, rootTemplate)) return original;

            String pLower = buildLowerPath(pathBuilder, rootTemplate);
            if (!isLikeDislikePathCandidate(pLower)) return original;

            String origStr = original != null ? original.toString().trim() : "";
            boolean inSegmented = pLower.contains("segmented_like_dislike");
            boolean isExplicitDislike = pLower.contains("reel_dislike")
                    || pLower.contains("shorts_dislike")
                    || (pLower.contains("dislike_button") && !inSegmented)
                    || (inSegmented && isDislikeWord(origStr));

            boolean isExplicitLike = !isExplicitDislike
                    && (pLower.contains("like_button")
                    || pLower.contains("reel_like")
                    || pLower.contains("shorts_like")
                    || inSegmented);

            if (!isExplicitDislike && !isExplicitLike) return original;

            String activeId = ACTIVE_VIDEO_ID.get();
            if (activeId == null) return original;

            VoteData data = resolveVoteDataForLitho(activeId);
            if (data == null || !data.available) return original;

            boolean full = PatchLabPrefs.isRydFullNumbers();
            if (isExplicitDislike && PatchLabPrefs.isRydShowDislikes() && !activeDataMismatch && data.dislikes >= 0) {
                String formatted = formatCount(data.dislikes, full);
                return copySpansToNewText(original, formatted);
            }

            if (isExplicitLike && PatchLabPrefs.isRydShowLikes()) {
                // Never clobber empty spans or non-count labels unless it's explicitly a "Like"/"Me gusta"
                // hidden-count placeholder and RYD has a positive like count for the active video.
                boolean hasDigit = containsDigit(origStr);
                boolean isLikePlaceholder = !hasDigit && isLikeWord(origStr);
                if (!hasDigit && !isLikePlaceholder) return original;
                if (!full && hasDigit) {
                    // Preserve YouTube's native abbreviated like count untouched.
                    return original;
                }
                if (activeDataMismatch) return original;
                long officialOverride = activeId.equals(lastOfficialLikesVideoId) ? lastOfficialLikes : -1L;
                long displayLikes = officialOverride > 0L ? officialOverride : data.likes;
                if (displayLikes > 0L) {
                    if (hasDigit) {
                        // Cross-check against YouTube's own abbreviated label (e.g. "16K") so a stale
                        // previous video's count (e.g. 110,840) can NEVER overwrite a new Short/video!
                        long approxOrig = parseApproxAbbreviatedCount(origStr);
                        if (approxOrig > 0L && !countsRoughlyMatch(approxOrig, displayLikes)) {
                            return original;
                        }
                    }
                    return copySpansToNewText(original, formatCount(displayLikes, full));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onLithoTextLoaded error: " + t.getMessage());
        }
        return original;
    }

    public static String onRollingNumberLoaded(
            StringBuilder pathBuilder,
            String rootTemplate,
            String updatedCount,
            Long comparableValue
    ) {
        try {
            if (!PatchLabPrefs.isRydEnabled()) return null;
            if (!quickHasLikeToken(pathBuilder, rootTemplate)) return null;

            String pLower = buildLowerPath(pathBuilder, rootTemplate);
            if (!isLikeDislikePathCandidate(pLower)) return null;

            String activeId = ACTIVE_VIDEO_ID.get();
            boolean inSegmented = pLower.contains("segmented_like_dislike");
            boolean isDislike = pLower.contains("reel_dislike")
                    || pLower.contains("shorts_dislike")
                    || (pLower.contains("dislike_button") && !inSegmented);

            if (isDislike) {
                if (activeId == null || !PatchLabPrefs.isRydShowDislikes()) return null;
                VoteData data = resolveVoteDataForLitho(activeId);
                if (data != null && data.available && data.dislikes >= 0) {
                    return formatCount(data.dislikes, PatchLabPrefs.isRydFullNumbers());
                }
                return null;
            }

            // Native Like counter inside segmented_like_dislike_button / like_button / Shorts!
            boolean origHasDigit = updatedCount != null && containsDigit(updatedCount);
            boolean origIsZero = "0".equals(updatedCount != null ? updatedCount.trim() : "");
            long exactLikes = (comparableValue != null && (comparableValue > 0L || origIsZero))
                    ? comparableValue : -1L;

            if (exactLikes > 0L) {
                reconcileActiveVideoFromOfficialLikes(exactLikes);
            }

            if (!PatchLabPrefs.isRydShowLikes()) {
                // Keep YouTube's native Like text visible rather than blanking it out.
                return null;
            }

            boolean full = PatchLabPrefs.isRydFullNumbers();
            // If user prefers abbreviated counts and YouTube already provided a numeric count,
            // leave YouTube's native RollingNumber string completely untouched.
            if (!full && origHasDigit) {
                return null;
            }

            // If YouTube didn't supply comparableValue (e.g. hidden likes or Shorts), fall back to RYD
            // ONLY when RYD has a positive like count for the current video.
            if (exactLikes <= 0L && activeId != null && !origHasDigit) {
                VoteData data = resolveVoteDataForLitho(activeId);
                if (data != null && data.available && data.likes > 0L) {
                    exactLikes = data.likes;
                }
            }

            if (exactLikes > 0L) {
                String formatted = formatCount(exactLikes, full);
                if (formatted != null && !formatted.isEmpty()) {
                    if (LOG_BUDGET.getAndDecrement() > 0) {
                        Log.i(TAG, "Formatted native Like RollingNumber='" + formatted
                                + "' (orig='" + updatedCount + "', id=" + activeId + ")");
                    }
                    return formatted;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onRollingNumberLoaded error: " + t.getMessage());
        }
        return null;
    }

    private static boolean quickHasLikeToken(StringBuilder pb, String root) {
        if (pb != null && containsIgnoreCase(pb, "like")) return true;
        return root != null && containsIgnoreCase(root, "like");
    }

    private static boolean containsIgnoreCase(CharSequence hay, String needleLower) {
        int hLen = hay.length();
        int nLen = needleLower.length();
        if (hLen < nLen) return false;
        char first = needleLower.charAt(0);
        char firstUp = Character.toUpperCase(first);
        int max = hLen - nLen;
        for (int i = 0; i <= max; i++) {
            char c = hay.charAt(i);
            if (c != first && c != firstUp) continue;
            boolean ok = true;
            for (int j = 1; j < nLen; j++) {
                char hc = hay.charAt(i + j);
                char nc = needleLower.charAt(j);
                if (hc != nc && Character.toLowerCase(hc) != nc) {
                    ok = false;
                    break;
                }
            }
            if (ok) return true;
        }
        return false;
    }

    private static boolean containsDigit(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') return true;
        }
        return false;
    }

    /**
     * Reconciles ACTIVE_VIDEO_ID against YouTube's authoritative official like count observed in
     * RollingNumber or Like button accessibility text. Prevents a previous video/Short's cached
     * counts from ever bleeding onto a newly focused video or paused watch page before playback ticks.
     */
    private static void reconcileActiveVideoFromOfficialLikes(long observedLikes) {
        if (observedLikes <= 0L) return;
        String activeId = ACTIVE_VIDEO_ID.get();
        VoteData activeData = activeId != null ? getMemCachedValid(activeId) : null;
        if (activeData != null && activeData.available && activeData.likes > 0L
                && !countsRoughlyMatch(observedLikes, activeData.likes)) {
            // Active video data contradicts the visible Like button! Look for a matching cached video.
            String bestId = null;
            double bestErr = Double.MAX_VALUE;
            for (java.util.Map.Entry<String, VoteData> e : MEM_CACHE.entrySet()) {
                VoteData v = e.getValue();
                if (v == null || !v.available || v.likes <= 0L) continue;
                if (countsRoughlyMatch(observedLikes, v.likes)) {
                    double err = Math.abs((double) observedLikes - (double) v.likes)
                            / Math.max(1.0, (double) observedLikes);
                    if (err < bestErr) {
                        bestErr = err;
                        bestId = e.getKey();
                    }
                }
            }
            if (bestId != null) {
                ACTIVE_VIDEO_ID.set(bestId);
                activeDataMismatch = false;
                recordOfficialLikes(bestId, observedLikes);
                invalidateDislikeOverlaysOnMain();
                Log.i(TAG, "Reconciled active video to cached id=" + bestId
                        + " via official likes=" + observedLikes);
            } else {
                activeDataMismatch = true;
                invalidateDislikeOverlaysOnMain();
            }
            return;
        }
        if (activeId != null) {
            activeDataMismatch = false;
            recordOfficialLikes(activeId, observedLikes);
        }
    }

    private static boolean countsRoughlyMatch(long a, long b) {
        if (a <= 0L || b <= 0L) return true;
        long diff = Math.abs(a - b);
        long max = Math.max(a, b);
        return diff <= Math.max(600L, (long) (max * 0.25));
    }

    /**
     * Parses YouTube's abbreviated or formatted count strings ("16K", "110K", "1.2M", "16 mil",
     * "110,839", "19.536.115") into an approximate integer for stale-video sanity checking.
     */
    private static long parseApproxAbbreviatedCount(String raw) {
        if (raw == null || raw.isEmpty()) return -1L;
        String s = raw.trim().toLowerCase(Locale.ROOT);
        double mult = 1.0;
        if (s.endsWith("mil")) {
            mult = 1_000.0;
            s = s.substring(0, s.length() - 3).trim();
        } else if (s.endsWith("k")) {
            mult = 1_000.0;
            s = s.substring(0, s.length() - 1).trim();
        } else if (s.endsWith("m")) {
            mult = 1_000_000.0;
            s = s.substring(0, s.length() - 1).trim();
        } else if (s.endsWith("b") || s.endsWith("g")) {
            mult = 1_000_000_000.0;
            s = s.substring(0, s.length() - 1).trim();
        }
        if (s.isEmpty()) return -1L;
        try {
            if (mult > 1.0) {
                // Decimal abbreviated value like "16", "1.2", "19,5"
                String norm = s.replace('\u00A0', ' ').replace(" ", "").replace(',', '.');
                double val = Double.parseDouble(norm);
                return val > 0.0 ? Math.round(val * mult) : -1L;
            }
            // Exact grouped integer like "110,839" or "19.536.115"
            StringBuilder digits = new StringBuilder(s.length());
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c >= '0' && c <= '9') digits.append(c);
            }
            return digits.length() > 0 ? Long.parseLong(digits.toString()) : -1L;
        } catch (Throwable t) {
            return -1L;
        }
    }

    private static String buildLowerPath(StringBuilder pb, String root) {
        StringBuilder sb = new StringBuilder(128);
        if (root != null) sb.append(root).append('|');
        if (pb != null) sb.append(pb);
        return sb.toString().toLowerCase(Locale.US);
    }

    private static boolean isLikeDislikePathCandidate(String pLower) {
        // Strictly exclude comment, reply, community post & live chat like/dislike buttons!
        if (pLower.contains("comment")
                || pLower.contains("reply")
                || pLower.contains("thread")
                || pLower.contains("composer")
                || pLower.contains("live_chat")
                || pLower.contains("backstage_post")) {
            return false;
        }
        return pLower.contains("segmented_like_dislike")
                || pLower.contains("like_button")
                || pLower.contains("dislike_button")
                || pLower.contains("reel_like")
                || pLower.contains("reel_dislike")
                || pLower.contains("shorts_like")
                || pLower.contains("shorts_dislike");
    }

    private static boolean isLikeWord(String s) {
        if (s == null || s.isEmpty()) return false;
        String l = s.toLowerCase(Locale.ROOT).trim();
        return l.equals("like")
                || l.equals("me gusta")
                || l.equals("gostei")
                || l.equals("j'aime")
                || l.equals("mag ich")
                || l.equals("mi piace");
    }

    private static boolean isDislikeWord(String s) {
        if (s == null || s.isEmpty()) return false;
        String l = s.toLowerCase(Locale.ROOT).trim();
        return l.equals("dislike")
                || l.equals("no me gusta")
                || l.equals("no me gustó")
                || l.equals("não gostei")
                || l.equals("je n'aime pas")
                || l.equals("mag ich nicht")
                || l.equals("non mi piace");
    }

    private static VoteData resolveVoteDataForLitho(String videoId) {
        VoteData cached = getCachedValid(videoId);
        if (cached != null) return cached;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Future<?> f = IN_FLIGHT.get(videoId);
            if (f != null) {
                try {
                    f.get(LITHO_BG_WAIT_MS, TimeUnit.MILLISECONDS);
                } catch (Throwable ignored) {
                }
                return getCachedValid(videoId);
            }
        }
        return null;
    }

    private static CharSequence copySpansToNewText(CharSequence original, String replacement) {
        SpannableString out = new SpannableString(replacement);
        if (original instanceof Spanned && original.length() > 0 && replacement.length() > 0) {
            Spanned sp = (Spanned) original;
            Object[] spans = sp.getSpans(0, original.length(), Object.class);
            if (spans != null) {
                for (Object span : spans) {
                    int flags = sp.getSpanFlags(span);
                    try {
                        out.setSpan(span, 0, replacement.length(), flags);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return out;
    }

    // ---- Cache & RYD HTTP API ----

    public static VoteData getCurrentVoteData() {
        String id = ACTIVE_VIDEO_ID.get();
        return id != null ? MEM_CACHE.get(id) : null;
    }

    public static void clearCache() {
        MEM_CACHE.clear();
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null) {
                ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE).edit().clear().apply();
            }
        } catch (Throwable ignored) {
        }
        Log.i(TAG, "RYD cache cleared");
    }

    public static int getCacheSize() {
        return MEM_CACHE.size();
    }

    /** Trims expired entries (and excess entries under memory pressure) without touching active video. */
    public static void trimMemoryCache() {
        long ttl = getTtlMs();
        long now = System.currentTimeMillis();
        String active = ACTIVE_VIDEO_ID.get();
        for (java.util.Map.Entry<String, VoteData> e : MEM_CACHE.entrySet()) {
            VoteData v = e.getValue();
            if (v == null || (now - v.fetchedAtWallMs) > ttl) {
                MEM_CACHE.remove(e.getKey());
            }
        }
        if (MEM_CACHE.size() > 32) {
            VoteData keep = active != null ? MEM_CACHE.get(active) : null;
            MEM_CACHE.clear();
            if (active != null && keep != null) {
                MEM_CACHE.put(active, keep);
            }
        }
    }

    private static VoteData getMemCachedValid(String videoId) {
        if (videoId == null) return null;
        VoteData mem = MEM_CACHE.get(videoId);
        if (mem != null && (System.currentTimeMillis() - mem.fetchedAtWallMs) <= getTtlMs()) {
            return mem;
        }
        return null;
    }

    private static long getTtlMs() {
        return PatchLabPrefs.getRydCacheTtlMin() * 60_000L;
    }

    private static VoteData getCachedValid(String videoId) {
        VoteData mem = getMemCachedValid(videoId);
        if (mem != null) return mem;
        long ttl = getTtlMs();
        long now = System.currentTimeMillis();
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null) {
                SharedPreferences sp = ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE);
                String raw = sp.getString("v_" + videoId, null);
                if (raw != null) {
                    JSONObject j = new JSONObject(raw);
                    long ts = j.optLong("ts", 0L);
                    if ((now - ts) <= ttl) {
                        VoteData restored = new VoteData(
                                videoId,
                                j.optLong("likes", -1L),
                                j.optLong("dislikes", -1L),
                                j.optDouble("rating", -1.0),
                                j.optLong("views", -1L),
                                j.optBoolean("deleted", false),
                                ts, true, null
                        );
                        MEM_CACHE.put(videoId, restored);
                        return restored;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void putCache(String videoId, VoteData data) {
        if (MEM_CACHE.size() >= MAX_MEM_CACHE) {
            trimMemoryCache();
        }
        MEM_CACHE.put(videoId, data);
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null) {
                JSONObject j = new JSONObject();
                j.put("likes", data.likes);
                j.put("dislikes", data.dislikes);
                j.put("rating", data.rating);
                j.put("views", data.viewCount);
                j.put("deleted", data.deleted);
                j.put("ts", data.fetchedAtWallMs);
                ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
                        .edit().putString("v_" + videoId, j.toString()).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static VoteData fetchVotes(String videoId) {
        long nowElapsed = SystemClock.elapsedRealtime();
        if (nowElapsed < rateLimitedUntilElapsedMs) {
            return VoteData.unavailable(videoId, "rate_limited");
        }
        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            if (!videoId.equals(ACTIVE_VIDEO_ID.get()) || Thread.currentThread().isInterrupted()) {
                return VoteData.unavailable(videoId, "cancelled");
            }
            HttpURLConnection conn = null;
            try {
                String urlStr = API_BASE + URLEncoder.encode(videoId, "UTF-8");
                conn = app.patchlab.youtube.net.PatchLabHttp.openConnection(new URL(urlStr));
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setUseCaches(false);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", "PatchLab-YouTube/" + PatchLabPrefs.BUNDLE_VERSION);
                // Strictly no Cookie, Authorization, or Google identity headers!

                int code = conn.getResponseCode();
                if (code == 200) {
                    String body = readStream(conn.getInputStream());
                    JSONObject obj = new JSONObject(body);
                    long likes = obj.has("likes") && !obj.isNull("likes") ? obj.optLong("likes", -1L) : -1L;
                    long dislikes = obj.has("dislikes") && !obj.isNull("dislikes") ? obj.optLong("dislikes", -1L) : -1L;
                    double rating = obj.optDouble("rating", -1.0);
                    long views = obj.optLong("viewCount", -1L);
                    boolean deleted = obj.optBoolean("deleted", false);
                    Log.i(TAG, "Fetched RYD for " + videoId + ": likes=" + likes + " est_dislikes=" + dislikes);
                    return new VoteData(videoId, likes, dislikes, rating, views, deleted,
                            System.currentTimeMillis(), true, null);
                } else if (code == 400) {
                    return VoteData.unavailable(videoId, "http_400_invalid_id");
                } else if (code == 404) {
                    return VoteData.unavailable(videoId, "http_404_not_found");
                } else if (code == 429) {
                    rateLimitedUntilElapsedMs = SystemClock.elapsedRealtime() + 60_000L;
                    Log.w(TAG, "RYD API HTTP 429 rate-limited; backing off 60s");
                    return VoteData.unavailable(videoId, "http_429_rate_limit");
                } else if (code >= 500 && attempt < MAX_RETRIES) {
                    Thread.sleep(750L);
                } else {
                    return VoteData.unavailable(videoId, "http_" + code);
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return VoteData.unavailable(videoId, "cancelled");
            } catch (Throwable t) {
                if (attempt >= MAX_RETRIES) {
                    return VoteData.unavailable(videoId, "network_error");
                }
                try { Thread.sleep(500L); } catch (InterruptedException ignored) { break; }
            } finally {
                if (conn != null) {
                    try { conn.disconnect(); } catch (Throwable ignored) {}
                }
            }
        }
        return VoteData.unavailable(videoId, "unavailable");
    }

    private static String readStream(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder(256);
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        } finally {
            try { br.close(); } catch (Throwable ignored) {}
        }
        return sb.toString();
    }

    // ---- Formatting & utility helpers ----

    public static String formatCount(long count, boolean fullNumbers) {
        if (count < 0) return "\u2014";
        Locale loc = Locale.getDefault();
        if (fullNumbers || count < 1000L) {
            NumberFormat nf = NumberFormat.getIntegerInstance(loc);
            nf.setGroupingUsed(true);
            return nf.format(count);
        }
        DecimalFormat df = (DecimalFormat) NumberFormat.getNumberInstance(loc);
        df.applyPattern("#.#");
        if (count >= 1_000_000_000L) {
            return df.format(count / 1_000_000_000.0) + " B";
        } else if (count >= 1_000_000L) {
            return df.format(count / 1_000_000.0) + " M";
        } else {
            return df.format(count / 1_000.0) + " K";
        }
    }

    public static String formatApprovalPercent(double pct) {
        if (pct < 0) return "";
        DecimalFormat df = (DecimalFormat) NumberFormat.getNumberInstance(Locale.getDefault());
        df.applyPattern("0.0");
        return df.format(pct) + "%";
    }

    private static Context getBestContext() {
        Activity a = hostActivityRef.get();
        if (a != null) return a;
        return PatchLabPrefs.getAppContext();
    }

    private static float exactDp(float dp, DisplayMetrics dm) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, dm);
    }

    private static boolean isRtlLocale() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == View.LAYOUT_DIRECTION_RTL;
    }

    private static boolean isYouTubeDark(Context ctx) {
        if (PatchLabPrefs.isAmoledTheme()) return true;
        String mode = PatchLabPrefs.getThemeMode();
        if ("light".equals(mode)) return false;
        if (ctx == null) return false;
        int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }
}
