package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.util.LruCache;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Runtime decorator for SoundCloud's existing player AppWidget (RemoteViews).
 *
 * Preserves all native PendingIntents, playback controls and metadata bindings while rendering
 * an adaptive dark-glass look. All motion is native to the launcher: ViewFlipper in/out
 * animations and state-list animators from XML resources. Nothing here sends animation frames.
 */
public final class GlassPlayerWidget {

    private static final String TAG = "GlassWidget";
    private static final String PROVIDER_CLASS =
            "com.soundcloud.android.playback.widget.service.PlayerAppWidgetProvider";

    private static final long COVER_ANIM_MS = 380L;
    private static final long ICON_ANIM_MS = 240L;
    private static final int COLOR_ICON = 0xFFF2F5FA;
    private static final int COLOR_PLAY = 0xFFFFFFFF;
    private static final int COLOR_HEART_OFF = 0xFFE6ECF5;
    private static final int COLOR_TITLE = 0xFFF7F9FC;
    private static final int COLOR_ARTIST = 0xFFC3CCDA;
    private static final int COLOR_SEPARATOR = 0x80FFFFFF;

    private static final LruCache<String, ArtCacheEntry> ART_CACHE = new LruCache<>(8);
    private static final LruCache<String, Bitmap> BG_CACHE = new LruCache<>(4);

    private static final class ArtCacheEntry {
        final int sourceId;
        final int contentHash;
        final WidgetPaletteExtractor.PaletteColors palette;
        final Bitmap roundedArt;

        ArtCacheEntry(int sourceId, int contentHash, WidgetPaletteExtractor.PaletteColors palette, Bitmap roundedArt) {
            this.sourceId = sourceId;
            this.contentHash = contentHash;
            this.palette = palette;
            this.roundedArt = roundedArt;
        }
    }

    // Per-update transient fields passed from PlayerWidgetPresenter.
    private static Bitmap pendingArtwork;
    private static Boolean pendingPlaying;
    private static String pendingTrackKey = "";
    private static boolean pendingIsTrack;
    private static boolean pendingIsLiked;
    private static boolean pendingEmpty;

    // Mirror of what the launcher is currently showing. Used only to decide which native
    // animation to trigger, never to drive frames.
    private static WidgetPaletteExtractor.PaletteColors lastPalette;
    private static boolean layoutIsPlayer;
    private static int lastArtSourceId;
    private static int lastArtContentHash;
    private static Bitmap lastRoundedArt;
    private static String lastTrackKey = "";
    private static boolean coverOnNextFlipper = true;
    private static long coverAnimUntil;
    private static long playAnimUntil;
    private static long likeAnimUntil;
    private static int nextFlipperChild;
    private static int prevFlipperChild;
    private static Boolean lastPlaying;
    private static Boolean lastLiked;

    // Slide direction: a recent press on the widget's next / previous button wins, otherwise the
    // history of shown covers decides (going back to the cover shown before the current one).
    private static final long PRESS_WINDOW_MS = 6000L;
    private static final Pattern PREV_WORD = Pattern.compile("(^|[^a-z])prev([^a-z]|$)");
    private static final Pattern NEXT_WORD = Pattern.compile("(^|[^a-z])(next|skip)([^a-z]|$)");
    private static boolean pressWasNext = true;
    private static long pressTime;
    private static final ArrayList<String> COVER_KEYS = new ArrayList<>();
    private static String lastCoverKey = "";
    private static boolean lastSlideNext = true;

    // Cached resource IDs (resolved by name to survive APK updates).
    private static volatile int idBg;
    private static volatile int idEmptyBg;
    private static volatile int idIcon;
    private static volatile int idLogo;
    private static volatile int idUserTxt;
    private static volatile int idSeparatorTxt;
    private static volatile int idTitleTxt;
    private static volatile int idTextPrompt;
    private static volatile int idPrev;
    private static volatile int idToggle;
    private static volatile int idNext;
    private static volatile int idLike;
    private static volatile int idAppearArt;
    private static volatile int idAppearText;
    private static volatile int idArtNext;
    private static volatile int idArtPrev;
    private static volatile int idArtN0;
    private static volatile int idArtN1;
    private static volatile int idArtP0;
    private static volatile int idArtP1;
    private static volatile int idPlayFlipper;
    private static volatile int idPlayIconPlay;
    private static volatile int idPlayIconPause;
    private static volatile int idLikeFlipper;
    private static volatile int idLikeOff;
    private static volatile int idLikeOn;

    private static volatile int drBtnPrev;
    private static volatile int drBtnNext;
    private static volatile int drPressPlay;
    private static volatile int drPressPause;
    private static volatile int drPressHeart;

    private GlassPlayerWidget() {
    }

    public static void prepareMedia(Bitmap artwork, Boolean isPlaying) {
        pendingArtwork = artwork;
        pendingPlaying = isPlaying;
        Log.d(TAG, "prepareMedia playing=" + isPlaying);
    }

    public static void prepareTrack(String trackKey, int flags) {
        pendingTrackKey = trackKey != null ? trackKey : "";
        pendingIsTrack = (flags & 1) != 0;
        pendingIsLiked = (flags & 2) != 0;
        pendingEmpty = (flags & 4) != 0;
    }

    public static void decorate(Context context, AppWidgetManager manager, RemoteViews rv) {
        if (context == null || rv == null) return;
        try {
            ensureIds(context);
            AppWidgetManager mgr = manager != null ? manager : AppWidgetManager.getInstance(context);
            int[] widgetIds = getWidgetIds(context, mgr);
            float[] sizeDp = resolveWidgetSizeDp(context, mgr, widgetIds);
            float density = context.getResources().getDisplayMetrics().density;
            int artPx = Math.round(64f * Math.max(1.5f, Math.min(2.5f, density)));

            if (pendingEmpty) {
                layoutIsPlayer = false;
                lastRoundedArt = null;
                lastArtSourceId = 0;
                lastArtContentHash = 0;
                lastTrackKey = "";
                lastPlaying = null;
                lastLiked = null;
                coverAnimUntil = 0L;
                playAnimUntil = 0L;
                likeAnimUntil = 0L;
                WidgetPaletteExtractor.PaletteColors emptyPalette = WidgetPaletteExtractor.defaultPalette();
                lastPalette = emptyPalette;
                Bitmap bg = getOrRenderBackground(sizeDp[0], sizeDp[1], density, emptyPalette);
                if (idEmptyBg != 0 && bg != null) {
                    rv.setImageViewBitmap(idEmptyBg, bg);
                }
                if (idLogo != 0) {
                    Bitmap art = GlassWidgetRenderer.renderPlaceholderArtwork(
                            artPx, artPx * 0.22f, emptyPalette);
                    rv.setImageViewBitmap(idLogo, art);
                }
                if (idTextPrompt != 0) {
                    rv.setTextColor(idTextPrompt, 0xFFF5F7FA);
                }
                return;
            }

            boolean fresh = !layoutIsPlayer;
            layoutIsPlayer = true;
            if (fresh) {
                nextFlipperChild = 0;
                prevFlipperChild = 0;
                coverOnNextFlipper = true;
                coverAnimUntil = 0L;
                playAnimUntil = 0L;
                likeAnimUntil = 0L;
                COVER_KEYS.clear();
                lastCoverKey = "";
                lastTrackKey = "";
            }

            String trackKey = pendingTrackKey;
            boolean sameTrack = !trackKey.isEmpty() && trackKey.equals(lastTrackKey);
            Bitmap rawArt = pendingArtwork;
            boolean isTrack = pendingIsTrack;
            boolean isLiked = pendingIsLiked;
            boolean isPlaying = pendingPlaying != null
                    ? pendingPlaying
                    : (sameTrack && lastPlaying != null && lastPlaying);

            WidgetPaletteExtractor.PaletteColors palette;
            Bitmap roundedArt;
            int artSourceId;
            int artContentHash;

            if (rawArt == null && sameTrack && lastRoundedArt != null && lastArtSourceId != 0) {
                // Keep existing artwork/palette on partial play/pause/like updates that omit bitmap.
                palette = lastPalette != null ? lastPalette : WidgetPaletteExtractor.defaultPalette();
                roundedArt = lastRoundedArt;
                artSourceId = lastArtSourceId;
                artContentHash = lastArtContentHash;
            } else {
                ArtCacheEntry entry = getOrBuildArtEntry(trackKey, rawArt, artPx, lastPalette);
                palette = entry.palette;
                roundedArt = entry.roundedArt;
                artSourceId = entry.sourceId;
                artContentHash = entry.contentHash;
            }

            String coverKey = Integer.toHexString(palette.cacheHash());

            boolean animateCover = !fresh && rawArt != null && lastRoundedArt != null
                    && artContentHash != lastArtContentHash;

            boolean slideToNext = !animateCover || decideSlideDirection(trackKey, coverKey);
            if (fresh) {
                rememberFirstCover(coverKey);
            }

            applyPlayerStyle(rv, sizeDp[0], sizeDp[1], density, palette, roundedArt,
                    lastRoundedArt, animateCover, slideToNext, fresh, isTrack, isLiked, isPlaying);

            lastPalette = palette;
            lastTrackKey = trackKey;
            if (rawArt != null || lastRoundedArt == null) {
                lastArtSourceId = artSourceId;
                lastArtContentHash = artContentHash;
                lastRoundedArt = roundedArt;
            }
            lastPlaying = isPlaying;
            if (isTrack) lastLiked = isLiked;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to decorate widget", t);
        } finally {
            pendingArtwork = null;
            pendingPlaying = null;
        }
    }

    public static void onOptionsChanged(Context context, int appWidgetId, Bundle newOptions) {
        BG_CACHE.evictAll();
    }

    public static void clear() {
        ART_CACHE.evictAll();
        BG_CACHE.evictAll();
        lastPalette = null;
        pendingArtwork = null;
        pendingPlaying = null;
        layoutIsPlayer = false;
        lastArtSourceId = 0;
        lastArtContentHash = 0;
        lastRoundedArt = null;
        lastTrackKey = "";
        lastPlaying = null;
        lastLiked = null;
        coverOnNextFlipper = true;
        coverAnimUntil = 0L;
        playAnimUntil = 0L;
        likeAnimUntil = 0L;
        nextFlipperChild = 0;
        prevFlipperChild = 0;
        pressWasNext = true;
        pressTime = 0L;
        COVER_KEYS.clear();
        lastCoverKey = "";
        lastSlideNext = true;
    }

    /**
     * Called for every broadcast the widget provider receives. A press on the widget's next or
     * previous button is remembered for a few seconds so the cover slides the matching way.
     */
    public static void onWidgetIntent(Intent intent) {
        try {
            if (intent == null) return;
            StringBuilder sb = new StringBuilder();
            String action = intent.getAction();
            if (action != null) sb.append(action);
            if (intent.getComponent() != null) {
                sb.append(' ').append(intent.getComponent().getShortClassName());
            }
            Bundle extras = intent.getExtras();
            if (extras != null) {
                for (String key : extras.keySet()) {
                    sb.append(' ').append(key);
                    Object value = extras.get(key);
                    if (value != null) sb.append('=').append(value);
                }
            }
            Log.d(TAG, "widget intent: " + sb);
            String text = sb.toString().toLowerCase(Locale.ROOT);
            if (text.contains("previous") || PREV_WORD.matcher(text).find()) {
                pressWasNext = false;
                pressTime = SystemClock.elapsedRealtime();
            } else if (text.contains("next") || NEXT_WORD.matcher(text).find()) {
                pressWasNext = true;
                pressTime = SystemClock.elapsedRealtime();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void rememberFirstCover(String key) {
        COVER_KEYS.clear();
        lastCoverKey = key != null ? key : "";
        if (key != null && !key.isEmpty()) {
            COVER_KEYS.add(key);
        }
        lastSlideNext = true;
    }

    /**
     * Previous (button on the widget, or a return to the cover shown before the current one):
     * the cover slides right. Next, auto-advance and anything else: it slides left.
     */
    private static boolean decideSlideDirection(String trackKey, String coverKey) {
        boolean pressRecent = pressTime != 0L
                && SystemClock.elapsedRealtime() - pressTime < PRESS_WINDOW_MS;
        if (trackKey != null && !trackKey.isEmpty() && trackKey.equals(lastTrackKey)) {
            // Second cover update for the same track (e.g., placeholder -> real art): keep direction.
            return lastSlideNext;
        }

        String historyKey = (coverKey != null && !coverKey.isEmpty()) ? coverKey : trackKey;
        boolean next;
        if (pressRecent) {
            next = pressWasNext;
            pressTime = 0L;
            if (historyKey != null && !historyKey.isEmpty()) {
                int size = COVER_KEYS.size();
                if (!next && size >= 2 && historyKey.equals(COVER_KEYS.get(size - 2))) {
                    COVER_KEYS.remove(size - 1);
                } else if (size == 0 || !historyKey.equals(COVER_KEYS.get(size - 1))) {
                    COVER_KEYS.add(historyKey);
                    if (COVER_KEYS.size() > 12) COVER_KEYS.remove(0);
                }
            }
        } else {
            if (historyKey == null || historyKey.isEmpty()) {
                return true;
            }
            if (historyKey.equals(lastCoverKey)) {
                return lastSlideNext;
            }
            int size = COVER_KEYS.size();
            boolean backByHistory = size >= 2 && historyKey.equals(COVER_KEYS.get(size - 2));
            next = !backByHistory;
            if (backByHistory) {
                COVER_KEYS.remove(size - 1);
            } else if (size == 0 || !historyKey.equals(COVER_KEYS.get(size - 1))) {
                COVER_KEYS.add(historyKey);
                if (COVER_KEYS.size() > 12) COVER_KEYS.remove(0);
            }
        }
        lastCoverKey = coverKey != null ? coverKey : "";
        lastSlideNext = next;
        return next;
    }

    private static void applyPlayerStyle(
            RemoteViews rv,
            float widthDp,
            float heightDp,
            float density,
            WidgetPaletteExtractor.PaletteColors palette,
            Bitmap art,
            Bitmap oldArt,
            boolean animateCover,
            boolean slideToNext,
            boolean fresh,
            boolean isTrack,
            boolean isLiked,
            boolean isPlaying
    ) {
        Bitmap bg = getOrRenderBackground(widthDp, heightDp, density, palette);
        if (idBg != 0 && bg != null) {
            rv.setImageViewBitmap(idBg, bg);
        }

        applyCover(rv, art, oldArt, animateCover, slideToNext, fresh);

        if (idTitleTxt != 0) rv.setTextColor(idTitleTxt, COLOR_TITLE);
        if (idSeparatorTxt != 0) rv.setTextColor(idSeparatorTxt, COLOR_SEPARATOR);
        if (idUserTxt != 0) rv.setTextColor(idUserTxt, COLOR_ARTIST);

        if (idPrev != 0 && drBtnPrev != 0) {
            rv.setImageViewResource(idPrev, drBtnPrev);
            rv.setInt(idPrev, "setColorFilter", COLOR_ICON);
        }
        if (idNext != 0 && drBtnNext != 0) {
            rv.setImageViewResource(idNext, drBtnNext);
            rv.setInt(idNext, "setColorFilter", COLOR_ICON);
        }

        applyPlayPause(rv, isPlaying, fresh);
        applyLike(rv, palette, isTrack, isLiked, fresh);

        if (fresh) {
            if (idAppearArt != 0) rv.setDisplayedChild(idAppearArt, 0);
            if (idAppearText != 0) rv.setDisplayedChild(idAppearText, 0);
        }
    }

    private static void applyCover(
            RemoteViews rv,
            Bitmap art,
            Bitmap oldArt,
            boolean animate,
            boolean slideToNext,
            boolean fresh
    ) {
        if (art == null) return;
        boolean haveFlippers = idArtNext != 0 && idArtPrev != 0
                && idArtN0 != 0 && idArtN1 != 0 && idArtP0 != 0 && idArtP1 != 0;
        if (!haveFlippers) {
            if (idIcon != 0) rv.setImageViewBitmap(idIcon, art);
            return;
        }

        if (animate && oldArt != null && !fresh) {
            int flipper = slideToNext ? idArtNext : idArtPrev;
            int other = slideToNext ? idArtPrev : idArtNext;
            int shown = slideToNext ? nextFlipperChild : prevFlipperChild;
            int incoming = 1 - shown;
            int shownView = slideToNext ? (shown == 0 ? idArtN0 : idArtN1) : (shown == 0 ? idArtP0 : idArtP1);
            int incomingView = slideToNext ? (incoming == 0 ? idArtN0 : idArtN1) : (incoming == 0 ? idArtP0 : idArtP1);

            rv.setViewVisibility(other, View.GONE);
            rv.setViewVisibility(flipper, View.VISIBLE);
            rv.setImageViewBitmap(shownView, oldArt);
            rv.setImageViewBitmap(incomingView, art);
            // Single setDisplayedChild prevents double-flip race when ViewFlipper is re-inflated.
            rv.setDisplayedChild(flipper, incoming);

            if (slideToNext) nextFlipperChild = incoming; else prevFlipperChild = incoming;
            coverOnNextFlipper = slideToNext;
            coverAnimUntil = SystemClock.uptimeMillis() + COVER_ANIM_MS;
            return;
        }

        int flipper = coverOnNextFlipper ? idArtNext : idArtPrev;
        int other = coverOnNextFlipper ? idArtPrev : idArtNext;
        int shown = coverOnNextFlipper ? nextFlipperChild : prevFlipperChild;
        int view0 = coverOnNextFlipper ? idArtN0 : idArtP0;
        int view1 = coverOnNextFlipper ? idArtN1 : idArtP1;
        int shownView = shown == 0 ? view0 : view1;
        int hiddenView = shown == 0 ? view1 : view0;

        rv.setViewVisibility(other, View.GONE);
        rv.setViewVisibility(flipper, View.VISIBLE);
        if (!fresh && SystemClock.uptimeMillis() < coverAnimUntil) {
            // Keep the outgoing child untouched until the native slide finishes.
            rv.setImageViewBitmap(shownView, art);
        } else {
            rv.setImageViewBitmap(view0, art);
            rv.setImageViewBitmap(view1, art);
            rv.setViewVisibility(shownView, View.VISIBLE);
            rv.setViewVisibility(hiddenView, View.GONE);
        }
    }

    private static void applyPlayPause(RemoteViews rv, boolean isPlaying, boolean fresh) {
        if (idPlayFlipper != 0 && idPlayIconPlay != 0 && idPlayIconPause != 0) {
            long now = SystemClock.uptimeMillis();
            if (fresh || lastPlaying == null) {
                // Direct visibility on fresh inflation avoids starting an alpha-fade from 0 on first draw.
                rv.setViewVisibility(idPlayIconPlay, isPlaying ? View.GONE : View.VISIBLE);
                rv.setViewVisibility(idPlayIconPause, isPlaying ? View.VISIBLE : View.GONE);
                playAnimUntil = 0L;
            } else if (lastPlaying != isPlaying) {
                rv.setDisplayedChild(idPlayFlipper, isPlaying ? 1 : 0);
                playAnimUntil = now + ICON_ANIM_MS;
            } else if (now >= playAnimUntil) {
                rv.setViewVisibility(idPlayIconPlay, isPlaying ? View.GONE : View.VISIBLE);
                rv.setViewVisibility(idPlayIconPause, isPlaying ? View.VISIBLE : View.GONE);
            }
            rv.setInt(idPlayIconPlay, "setColorFilter", COLOR_PLAY);
            rv.setInt(idPlayIconPause, "setColorFilter", COLOR_PLAY);
        }
        if (idToggle != 0) {
            int pressRes = isPlaying ? drPressPause : drPressPlay;
            if (pressRes != 0) {
                rv.setImageViewResource(idToggle, pressRes);
            }
            rv.setInt(idToggle, "setColorFilter", COLOR_PLAY);
        }
    }

    private static void applyLike(
            RemoteViews rv,
            WidgetPaletteExtractor.PaletteColors palette,
            boolean isTrack,
            boolean isLiked,
            boolean fresh
    ) {
        if (idLikeFlipper == 0 || idLikeOff == 0 || idLikeOn == 0) return;
        if (!isTrack) {
            rv.setViewVisibility(idLikeFlipper, View.GONE);
            return;
        }
        rv.setViewVisibility(idLikeFlipper, View.VISIBLE);
        long now = SystemClock.uptimeMillis();
        if (fresh || lastLiked == null) {
            rv.setViewVisibility(idLikeOff, isLiked ? View.GONE : View.VISIBLE);
            rv.setViewVisibility(idLikeOn, isLiked ? View.VISIBLE : View.GONE);
            likeAnimUntil = 0L;
        } else if (lastLiked != isLiked) {
            rv.setDisplayedChild(idLikeFlipper, isLiked ? 1 : 0);
            likeAnimUntil = now + 300L;
        } else if (now >= likeAnimUntil) {
            rv.setViewVisibility(idLikeOff, isLiked ? View.GONE : View.VISIBLE);
            rv.setViewVisibility(idLikeOn, isLiked ? View.VISIBLE : View.GONE);
        }
        rv.setInt(idLikeOff, "setColorFilter", COLOR_HEART_OFF);
        rv.setInt(idLikeOn, "setColorFilter", palette.likedTint);
        if (idLike != 0) {
            if (drPressHeart != 0) {
                rv.setImageViewResource(idLike, drPressHeart);
            }
            rv.setInt(idLike, "setColorFilter", isLiked ? palette.likedTint : COLOR_HEART_OFF);
        }
    }

    private static ArtCacheEntry getOrBuildArtEntry(
            String trackKey,
            Bitmap rawArt,
            int artPx,
            WidgetPaletteExtractor.PaletteColors fallbackPalette
    ) {
        String key = (trackKey != null && !trackKey.isEmpty() ? trackKey : "_")
                + "@" + artPx;
        int sourceIdentity = rawArt != null ? System.identityHashCode(rawArt) : 0;

        synchronized (ART_CACHE) {
            ArtCacheEntry cached = ART_CACHE.get(key);
            if (cached != null && cached.sourceId == sourceIdentity) {
                return cached;
            }
        }

        WidgetPaletteExtractor.PaletteColors palette;
        if (rawArt != null) {
            palette = WidgetPaletteExtractor.extract(rawArt);
        } else if (fallbackPalette != null) {
            palette = fallbackPalette;
        } else {
            palette = WidgetPaletteExtractor.defaultPalette();
        }

        int contentHash = rawArt != null
                ? (31 * palette.cacheHash() + rawArt.getWidth() * 31 + rawArt.getHeight())
                : 0;

        float cornerRadiusPx = artPx * 0.22f;
        Bitmap rounded = rawArt != null
                ? GlassWidgetRenderer.renderRoundedArtwork(rawArt, artPx, cornerRadiusPx)
                : null;
        if (rounded == null) {
            rounded = GlassWidgetRenderer.renderPlaceholderArtwork(artPx, cornerRadiusPx, palette);
        }

        ArtCacheEntry created = new ArtCacheEntry(sourceIdentity, contentHash, palette, rounded);
        synchronized (ART_CACHE) {
            ART_CACHE.put(key, created);
        }
        return created;
    }

    private static Bitmap getOrRenderBackground(
            float widthDp,
            float heightDp,
            float density,
            WidgetPaletteExtractor.PaletteColors palette
    ) {
        int[] dims = GlassWidgetRenderer.computeBoundedCanvasSize(widthDp, heightDp, density);
        String key = dims[0] + "x" + dims[1] + ":" + palette.cacheHash();
        synchronized (BG_CACHE) {
            Bitmap cached = BG_CACHE.get(key);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
        }
        Bitmap rendered = GlassWidgetRenderer.renderGlassBackground(dims[0], dims[1], widthDp, palette);
        synchronized (BG_CACHE) {
            BG_CACHE.put(key, rendered);
        }
        return rendered;
    }

    private static int[] getWidgetIds(Context context, AppWidgetManager mgr) {
        if (mgr == null) return new int[0];
        try {
            return mgr.getAppWidgetIds(new ComponentName(context, PROVIDER_CLASS));
        } catch (Throwable ignored) {
            return new int[0];
        }
    }

    private static float[] resolveWidgetSizeDp(Context context, AppWidgetManager mgr, int[] ids) {
        float w = 328f;
        float h = 96f;
        if (mgr == null || ids == null || ids.length == 0) {
            return new float[]{w, h};
        }
        try {
            Bundle opts = mgr.getAppWidgetOptions(ids[0]);
            if (opts != null) {
                boolean landscape = context.getResources().getConfiguration().orientation
                        == Configuration.ORIENTATION_LANDSCAPE;
                int minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
                int maxW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0);
                int minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0);
                int maxH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
                int pickedW = landscape ? (maxW > 0 ? maxW : minW) : (minW > 0 ? minW : maxW);
                int pickedH = landscape ? (minH > 0 ? minH : maxH) : (maxH > 0 ? maxH : minH);
                if (pickedW >= 160) w = pickedW;
                if (pickedH >= 64) h = Math.min(pickedH, 160);
            }
        } catch (Throwable ignored) {
        }
        return new float[]{w, h};
    }

    private static void ensureIds(Context context) {
        if (idBg != 0 && drBtnPrev != 0) return;
        Resources res = context.getResources();
        String pkg = context.getPackageName();

        idBg = res.getIdentifier("morphe_widget_bg", "id", pkg);
        idEmptyBg = res.getIdentifier("morphe_widget_empty_bg", "id", pkg);
        idIcon = res.getIdentifier("icon", "id", pkg);
        idLogo = res.getIdentifier("logo", "id", pkg);
        idUserTxt = res.getIdentifier("user_txt", "id", pkg);
        idSeparatorTxt = res.getIdentifier("separator_txt", "id", pkg);
        idTitleTxt = res.getIdentifier("title_txt", "id", pkg);
        idTextPrompt = res.getIdentifier("text_prompt", "id", pkg);
        idPrev = res.getIdentifier("prev", "id", pkg);
        idToggle = res.getIdentifier("toggle_playback", "id", pkg);
        idNext = res.getIdentifier("next", "id", pkg);
        idLike = res.getIdentifier("btn_like", "id", pkg);

        idAppearArt = res.getIdentifier("morphe_appear_art", "id", pkg);
        idAppearText = res.getIdentifier("morphe_appear_text", "id", pkg);
        idArtNext = res.getIdentifier("morphe_art_next", "id", pkg);
        idArtPrev = res.getIdentifier("morphe_art_prev", "id", pkg);
        idArtN0 = res.getIdentifier("morphe_art_n0", "id", pkg);
        idArtN1 = res.getIdentifier("morphe_art_n1", "id", pkg);
        idArtP0 = res.getIdentifier("morphe_art_p0", "id", pkg);
        idArtP1 = res.getIdentifier("morphe_art_p1", "id", pkg);
        idPlayFlipper = res.getIdentifier("morphe_play_flipper", "id", pkg);
        idPlayIconPlay = res.getIdentifier("morphe_play_icon_play", "id", pkg);
        idPlayIconPause = res.getIdentifier("morphe_play_icon_pause", "id", pkg);
        idLikeFlipper = res.getIdentifier("morphe_like_flipper", "id", pkg);
        idLikeOff = res.getIdentifier("morphe_like_off", "id", pkg);
        idLikeOn = res.getIdentifier("morphe_like_on", "id", pkg);

        drBtnPrev = res.getIdentifier("morphe_btn_prev", "drawable", pkg);
        drBtnNext = res.getIdentifier("morphe_btn_next", "drawable", pkg);
        drPressPlay = res.getIdentifier("morphe_press_play", "drawable", pkg);
        drPressPause = res.getIdentifier("morphe_press_pause", "drawable", pkg);
        drPressHeart = res.getIdentifier("morphe_press_heart", "drawable", pkg);
    }
}