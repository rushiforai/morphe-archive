/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSpoilerGuard.java
// Java / Android API 26+ / Clean-room Anti-Spoiler Episode Blur/Synopsis Mask + Auto-Title Details IMDb/Fansub Chip

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ToggleButton;

import app.zaxor.aurora.AuroraReflectCache;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Addresses two major 2026 Netflix mobile user complaints:
 * <ol>
 *     <li><b>Anti-Spoiler Episode Guard:</b> Masks plot-spoiling episode synopses and blurs episode
 *         thumbnails on unwatched episodes ({@code progress <= 0 && !currentEpisode}) with 1-tap reveal,
 *         cleanly resetting recycled ViewHolders for watched episodes.</li>
 *     <li><b>Auto-Title MovieDetails 1-Tap IMDb / TMDB / Fansub SRT Chip:</b> Attaches a compact floating
 *         shortcut on {@code DetailsActivity} that auto-reads the open movie/series title so users can check
 *         IMDb/TMDB ratings or fetch Fansub {@code .srt} subtitles without typing a single character.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class NetflixSpoilerGuard {

    private static final String TAG_DETAILS_LOOKUP_CHIP = "zaxor_details_lookup_chip";
    private static final int TAG_KEY_ORIGINAL_SYNOPSIS = 0x5A580101;
    private static final int TAG_KEY_REVEALED = 0x5A580102;

    private static volatile String fieldSynopsis = "";
    private static volatile String fieldProgress = "";
    private static volatile String fieldCurrentEp = "";
    private static volatile String fieldEpNum = "";

    private static final ConcurrentHashMap<Class<?>, Method> HOLDER_VIEW_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> HOLDER_VIEW_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Activity, ViewTreeObserver.OnGlobalLayoutListener> LAYOUT_LISTENERS =
            Collections.synchronizedMap(new WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener>());
    private static final Map<Activity, Runnable> PENDING_SYNCS =
            Collections.synchronizedMap(new WeakHashMap<Activity, Runnable>());
    private static final Handler UI_HANDLER = new Handler(Looper.getMainLooper());
    private static final Set<String> IGNORED_TITLE_LABELS = buildIgnoredLabels();

    private static final class Api31 {
        static void applyBlur(View v, boolean enable) {
            if (enable) {
                v.setRenderEffect(RenderEffect.createBlurEffect(24f, 24f, Shader.TileMode.CLAMP));
            } else {
                v.setRenderEffect(null);
            }
        }
    }

    private NetflixSpoilerGuard() {
    }

    private static Set<String> buildIgnoredLabels() {
        Set<String> s = new HashSet<>();
        String[] noise = {
                "play", "resume", "download", "my list", "rate", "share", "episodes",
                "more like this", "trailers & more", "cast", "starring", "creator",
                "hd", "4k", "hdr", "dolby vision", "spatial audio", "ad", "cc",
                "phát", "tiếp tục", "tải xuống", "danh sách của tôi", "xếp hạng",
                "chia sẻ", "các tập", "tương tự", "trailer & nội dung khác", "mới",
                "new", "top 10", "series", "film", "netflix",
                "trang chủ", "clip", "tìm kiếm", "netflix của tôi", "danh sách",
                "nội dung tương tự", "xem phim", "đánh giá", "home", "search", "my netflix",
                "đã tắt tiếng", "bật tiếng", "mới & hot", "thể loại", "phim", "kỳ nghỉ lễ"
        };
        for (String n : noise) s.add(n);
        return s;
    }

    public static void configureEpisodeFields(String packed) {
        if (packed == null || packed.isEmpty()) return;
        String[] parts = packed.split("\\|", -1);
        if (parts.length >= 4) {
            fieldSynopsis = parts[0].trim();
            fieldProgress = parts[1].trim();
            fieldCurrentEp = parts[2].trim();
            fieldEpNum = parts[3].trim();
        }
    }

    /** Pure-JVM decision rule: mask unwatched non-current episodes when Anti-Spoiler is enabled. */
    public static boolean shouldMaskEpisode(
            boolean antiSpoilerEnabled,
            int progressPct,
            boolean isCurrentEpisode,
            int episodeNumber
    ) {
        if (!antiSpoilerEnabled) return false;
        if (isCurrentEpisode) return false;
        return progressPct <= 0;
    }

    public static String getMaskedSynopsisPlaceholder() {
        return NetflixI18n.t(
                "🙈 Đã ẩn mô tả chống spoil • Chạm để xem",
                "🙈 Spoiler hidden • Tap to reveal");
    }

    /**
     * Hooked structurally at the end of {@code DpEpisodeRowModel.bind(ViewHolder)}.
     * Always clears blur/masking on recycled ViewHolders when the bound episode is watched or feature is off.
     */
    public static void onEpisodeRowBound(Object model, Object holder) {
        if (model == null || holder == null) return;
        if (fieldSynopsis.isEmpty()) {
            String packed = NetflixSettings.getEpisodeFieldsPacked();
            if (packed != null && !packed.isEmpty()) {
                configureEpisodeFields(packed);
            }
        }
        try {
            View root = resolveHolderRootView(holder);
            if (root == null) return;
            Activity hostAct = unwrapActivity(root.getContext());
            if (hostAct != null) {
                syncDetailsChip(hostAct, true);
            }

            boolean enabled = NetflixSettings.isActive(NetflixPatchFeature.DECLUTTER_HOME_FEED)
                    && NetflixSettings.isAntiSpoilerEpisodes();

            int progress = readIntFieldSafe(model, fieldProgress, 0);
            boolean currentEp = readBooleanFieldSafe(model, fieldCurrentEp, false);
            int epNum = readIntFieldSafe(model, fieldEpNum, 0);
            CharSequence synopsisCs = readCharSeqFieldSafe(model, fieldSynopsis);
            String synopsis = synopsisCs != null ? synopsisCs.toString() : "";

            ImageView thumb = findLargestImageView(root);
            TextView synView = !synopsis.isEmpty() ? findMatchingTextView(root, synopsis) : null;

            boolean mask = shouldMaskEpisode(enabled, progress, currentEp, epNum);
            if (!mask) {
                applyThumbSpoilerMask(thumb, false);
                if (synView != null) {
                    synView.setTag(TAG_KEY_ORIGINAL_SYNOPSIS, null);
                    synView.setTag(TAG_KEY_REVEALED, null);
                }
                return;
            }

            applyThumbSpoilerMask(thumb, true);
            if (synView != null) {
                final String origText = synopsis;
                final ImageView targetThumb = thumb;
                synView.setTag(TAG_KEY_ORIGINAL_SYNOPSIS, origText);
                synView.setTag(TAG_KEY_REVEALED, Boolean.FALSE);
                synView.setText(getMaskedSynopsisPlaceholder());
                synView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean revealed = Boolean.TRUE.equals(v.getTag(TAG_KEY_REVEALED));
                        boolean next = !revealed;
                        v.setTag(TAG_KEY_REVEALED, next);
                        if (v instanceof TextView) {
                            ((TextView) v).setText(next ? origText : getMaskedSynopsisPlaceholder());
                        }
                        applyThumbSpoilerMask(targetThumb, !next);
                    }
                });
            }
        } catch (Throwable t) {
            NetflixLogger.warn("onEpisodeRowBound skipped: " + t.getMessage());
        }
    }

    private static void applyThumbSpoilerMask(ImageView iv, boolean mask) {
        if (iv == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                Api31.applyBlur(iv, mask);
            }
            if (mask) {
                ColorMatrix cm = new ColorMatrix();
                cm.setScale(0.28f, 0.28f, 0.28f, 1.0f);
                iv.setColorFilter(new ColorMatrixColorFilter(cm));
            } else {
                iv.clearColorFilter();
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Auto-Title MovieDetails 1-Tap IMDb / TMDB / Fansub SRT Bridge ----

    public static boolean isDetailsActivity(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        return name.contains("DetailsActivity")
                && !name.contains("ProfileDetailsActivity")
                && !name.contains("NetflixSettingsActivity");
    }

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        boolean directDetails = isDetailsActivity(activity);
        boolean browseHost = !directDetails && NetflixRuntime.isBrowseExitCandidate(activity);
        if (!directDetails && !browseHost) {
            return;
        }
        syncDetailsChip(activity, directDetails);
        if (browseHost) {
            ensureLayoutObserver(activity);
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        Runnable pending = PENDING_SYNCS.remove(activity);
        if (pending != null) {
            UI_HANDLER.removeCallbacks(pending);
        }
        ViewTreeObserver.OnGlobalLayoutListener l = LAYOUT_LISTENERS.remove(activity);
        if (l != null) {
            try {
                Window w = activity.getWindow();
                View decor = w != null ? w.getDecorView() : null;
                if (decor != null && decor.getViewTreeObserver().isAlive()) {
                    decor.getViewTreeObserver().removeOnGlobalLayoutListener(l);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void ensureLayoutObserver(final Activity activity) {
        if (LAYOUT_LISTENERS.containsKey(activity)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null || !decor.getViewTreeObserver().isAlive()) return;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        final Runnable debouncedSync = new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return;
                syncDetailsChip(a, false);
            }
        };
        PENDING_SYNCS.put(activity, debouncedSync);
        ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // Trailing-edge debounce guarantees sync runs AFTER fragment transition animations settle
                UI_HANDLER.removeCallbacks(debouncedSync);
                UI_HANDLER.postDelayed(debouncedSync, 240L);
            }
        };
        LAYOUT_LISTENERS.put(activity, listener);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private static void syncDetailsChip(final Activity activity, boolean forceDetails) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean eligible = NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                || NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE);
        boolean settingOn = eligible
                && NetflixSettings.isDetailsLookupChipEnabled()
                && !NetflixAppLock.isLocked();

        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        final ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DETAILS_LOOKUP_CHIP);

        boolean want = settingOn && (forceDetails || isDetailsActivity(activity) || isDetailsFragmentVisible(root, activity));
        if (!want) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float d = activity.getResources().getDisplayMetrics().density;
        TextView chip = new TextView(activity);
        chip.setTag(TAG_DETAILS_LOOKUP_CHIP);
        chip.setText(NetflixI18n.t("⭐ IMDb · Fansub", "⭐ IMDb · SRT"));
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setPadding(Math.round(11 * d), Math.round(6 * d), Math.round(11 * d), Math.round(6 * d));
        chip.setElevation(14 * d);
        chip.setAlpha(0.92f);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD812141E);
        bg.setCornerRadius(16 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0xCCE50914);
        chip.setBackground(bg);

        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = extractBestTitleFromViewTree(root);
                NetflixMediaLookup.openLookupDialog(activity, title);
            }
        });

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.setMargins(0, Math.round(46 * d), Math.round(16 * d), 0);
        root.addView(chip, lp);
    }

    private static Activity unwrapActivity(Context ctx) {
        int hops = 0;
        while (ctx instanceof ContextWrapper && hops++ < 8) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return ctx instanceof Activity ? (Activity) ctx : null;
    }

    /**
     * Structurally detects whether Netflix 9.95.0+'s single-Activity navigation host ({@code o.mMB})
     * is currently presenting a Movie/Series Details fragment (zero hardcoded class or 0x7f IDs):
     * requires a top-left Back/Up {@link ImageButton} AND either a full-width primary CTA {@link Button}
     * paired with a {@link ToggleButton} (Watchlist / Trailer mute) or visible episode rows, while
     * excluding Search screens ({@link EditText}).
     */
    private static boolean isDetailsFragmentVisible(View root, Activity activity) {
        if (root == null || activity == null) return false;
        int sw = activity.getResources().getDisplayMetrics().widthPixels;
        int sh = activity.getResources().getDisplayMetrics().heightPixels;
        if (sw <= 0 || sh <= 0) return false;
        // Flags: [0]=hasTopLeftBackBtn, [1]=hasWidePlayBtn, [2]=hasToggleBtn, [3]=hasSearchEditText, [4]=hasEpisodeRow
        boolean[] flags = new boolean[5];
        int[] loc = new int[2];
        scanDetailsSignature(root, 0, sw, sh, flags, loc);
        if (flags[3]) return false;
        return flags[0] && (flags[4] || (flags[1] && flags[2]));
    }

    private static void scanDetailsSignature(View v, int depth, int sw, int sh, boolean[] flags, int[] loc) {
        if (v == null || depth > 14 || v.getVisibility() != View.VISIBLE || !v.isShown()) return;
        if (TAG_DETAILS_LOOKUP_CHIP.equals(v.getTag())) return;

        if (v instanceof EditText) {
            flags[3] = true;
            return;
        }
        if (!flags[0] && v instanceof ImageButton) {
            int w = v.getWidth();
            int h = v.getHeight();
            if (w > 0 && w <= sw * 0.22f && h > 0 && h <= sh * 0.12f) {
                v.getLocationOnScreen(loc);
                if (loc[0] < sw * 0.20f && loc[1] < sh * 0.16f) {
                    flags[0] = true;
                }
            }
        } else if (!flags[2] && v instanceof ToggleButton) {
            if (v.getWidth() > 0 && v.getHeight() > 0) {
                flags[2] = true;
            }
        } else if (!flags[1] && v instanceof Button && !(v instanceof ToggleButton)) {
            if (v.getWidth() >= sw * 0.60f && v.getHeight() > 0 && v.getHeight() <= sh * 0.12f) {
                flags[1] = true;
            }
        }
        if (!flags[4]) {
            int id = v.getId();
            if (id != View.NO_ID) {
                try {
                    String entry = v.getResources().getResourceEntryName(id);
                    if ("episode_row_title".equals(entry) || "episode_row_download_button".equals(entry)) {
                        flags[4] = true;
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanDetailsSignature(vg.getChildAt(i), depth + 1, sw, sh, flags, loc);
                if (flags[3]) return;
            }
        }
    }

    /** Pure-JVM helper: checks whether a candidate UI label is a plausible movie/series title. */
    public static boolean isPlausibleMovieTitle(String candidate) {
        if (candidate == null) return false;
        String s = candidate.trim();
        if (s.length() < 2 || s.length() > 90) return false;
        String low = s.toLowerCase(Locale.US);
        if (IGNORED_TITLE_LABELS.contains(low)) return false;
        if (low.startsWith("⭐ imdb") || low.startsWith("season ") || low.startsWith("mùa ")
                || low.startsWith("#") || low.startsWith("tải xuống") || low.startsWith("download ")
                || low.startsWith("diễn viên:") || low.startsWith("starring:") || low.startsWith("🙈")) return false;
        if (low.matches("^\\d{4}$") || low.matches("^\\d+[hm](\\s+\\d+m)?$")
                || low.matches("^t\\d+\\+$") || low.matches("^\\d+\\s+(tập|episodes?|mùa|seasons?)$")
                || low.matches("^\\d+\\.\\s+.*")) {
            return false;
        }
        return true;
    }

    private static String extractBestTitleFromViewTree(View root) {
        if (root == null) return "";
        String[] best = {""};
        float[] bestScore = {-1f};
        scanTitleCandidates(root, 0, best, bestScore);
        return best[0];
    }

    private static void scanTitleCandidates(View v, int depth, String[] best, float[] bestScore) {
        if (v == null || depth > 14 || v.getVisibility() != View.VISIBLE) return;
        if (TAG_DETAILS_LOOKUP_CHIP.equals(v.getTag())) return;

        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String txt = cs.toString().trim();
                if (isPlausibleMovieTitle(txt) && txt.indexOf('\n') < 0) {
                    float score = ((TextView) v).getTextSize();
                    // Favor prominent headline titles over long body descriptions
                    if (txt.length() <= 45) score += 12f;
                    if (score > bestScore[0]) {
                        bestScore[0] = score;
                        best[0] = txt;
                    }
                }
            }
        } else if (v instanceof ImageView) {
            CharSequence cd = v.getContentDescription();
            if (cd != null) {
                String txt = cd.toString().trim();
                if (isPlausibleMovieTitle(txt) && txt.length() <= 60) {
                    float score = 46f; // Logo artwork contentDescription is often exact title
                    if (score > bestScore[0]) {
                        bestScore[0] = score;
                        best[0] = txt;
                    }
                }
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanTitleCandidates(vg.getChildAt(i), depth + 1, best, bestScore);
            }
        }
    }

    private static View resolveHolderRootView(Object holder) {
        if (holder instanceof View) return (View) holder;
        Class<?> cls = holder.getClass();
        Method cachedM = HOLDER_VIEW_METHOD_CACHE.get(cls);
        if (cachedM != null) {
            try {
                Object r = cachedM.invoke(holder);
                return r instanceof View ? (View) r : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        Field cachedF = HOLDER_VIEW_FIELD_CACHE.get(cls);
        if (cachedF != null) {
            try {
                Object r = cachedF.get(holder);
                return r instanceof View ? (View) r : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && View.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(holder);
                        if (v instanceof View) {
                            HOLDER_VIEW_FIELD_CACHE.put(cls, f);
                            return (View) v;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        for (Method m : cls.getMethods()) {
            if (!Modifier.isStatic(m.getModifiers())
                    && m.getParameterTypes().length == 0
                    && View.class.isAssignableFrom(m.getReturnType())) {
                try {
                    m.setAccessible(true);
                    Object v = m.invoke(holder);
                    if (v instanceof View) {
                        HOLDER_VIEW_METHOD_CACHE.put(cls, m);
                        return (View) v;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static ImageView findLargestImageView(View root) {
        ImageView[] best = {null};
        int[] bestArea = {-1};
        scanImageViews(root, 0, best, bestArea);
        return best[0];
    }

    private static void scanImageViews(View v, int depth, ImageView[] best, int[] bestArea) {
        if (v == null || depth > 8) return;
        if (v instanceof ImageView) {
            int area = Math.max(v.getWidth(), v.getMeasuredWidth()) * Math.max(v.getHeight(), v.getMeasuredHeight());
            if (area > bestArea[0]) {
                bestArea[0] = area;
                best[0] = (ImageView) v;
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanImageViews(vg.getChildAt(i), depth + 1, best, bestArea);
            }
        }
    }

    private static TextView findMatchingTextView(View v, String expectedText) {
        return findMatchingTextViewRec(v, expectedText, 0);
    }

    private static TextView findMatchingTextViewRec(View v, String expectedText, int depth) {
        if (v == null || depth > 8) return null;
        if (v instanceof TextView) {
            CharSequence cur = ((TextView) v).getText();
            if (cur != null && expectedText.equals(cur.toString())) {
                return (TextView) v;
            }
            Object tagged = v.getTag(TAG_KEY_ORIGINAL_SYNOPSIS);
            if (tagged instanceof String && expectedText.equals(tagged)) {
                return (TextView) v;
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView hit = findMatchingTextViewRec(vg.getChildAt(i), expectedText, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static int readIntFieldSafe(Object obj, String name, int fallback) {
        if (obj == null || name == null || name.isEmpty()) return fallback;
        Field f = findField(obj.getClass(), name);
        if (f == null) return fallback;
        try {
            return f.getInt(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean readBooleanFieldSafe(Object obj, String name, boolean fallback) {
        if (obj == null || name == null || name.isEmpty()) return fallback;
        Field f = findField(obj.getClass(), name);
        if (f == null) return fallback;
        try {
            return f.getBoolean(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static CharSequence readCharSeqFieldSafe(Object obj, String name) {
        if (obj == null || name == null || name.isEmpty()) return null;
        Field f = findField(obj.getClass(), name);
        if (f == null) return null;
        try {
            Object v = f.get(obj);
            return v instanceof CharSequence ? (CharSequence) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findField(Class<?> cls, String name) {
        return AuroraReflectCache.findField(cls, name);
    }
}
