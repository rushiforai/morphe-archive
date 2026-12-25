package app.template.extension;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Path;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Rect;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.media.MediaMetadata;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Replaces the native Full Player content area while preserving Samsung's real
 * controller-owned action views, SeekBar, media session and lyrics lifecycle.
 *
 * Every Samsung action and the native SeekBar remain inside their original parents.
 * Independent mirror controls render the OEM state and forward clicks/progress back
 * to those original views; no Samsung control is detached or reparented.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class FullPlayerReplacementExtension {
    private static final String TAG = "FullPlayerReplacement";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService ARTWORK_EXECUTOR =
        Executors.newSingleThreadExecutor();
    private static final Map<Object, Object> LATEST_METADATA_BY_CONTROLLER =
        new WeakHashMap<>();
    private static final int CONTROLLER_ROOT_ID = 0x7f0b01b7;
    private static final int BACKGROUND_CONTAINER_ID = 0x7f0b00c7;
    private static final int BACKGROUND_VIEW_ID = 0x7f0b00c9;
    private static final int PLAYER_TOOLBAR_ID = 0x7f0b0463;
    private static final int NAVIGATION_BAR_BG_ID = 0x7f0b03fa;

    private static final int ALBUM_PAGER_ID = 0x7f0b02b3;
    private static final int ALBUM_TRANSITION_ID = 0x7f0b007e;
    private static final int TITLE_ID = 0x7f0b062d;
    private static final int ARTIST_ID = 0x7f0b00ad;
    private static final int SEEK_BAR_ID = 0x7f0b04f2;
    private static final int QUEUE_ID = 0x7f0b032a;
    private static final int FAVORITE_ID = 0x7f0b0270;
    private static final int ADD_PLAYLIST_ID = 0x7f0b006a;
    private static final int SHUFFLE_ID = 0x7f0b055b;
    private static final int PREVIOUS_ID = 0x7f0b0470;
    private static final int PLAY_PAUSE_ID = 0x7f0b045e;
    private static final int NEXT_ID = 0x7f0b0409;
    private static final int REPEAT_ID = 0x7f0b04b0;

    private static final Pattern TIME_LABEL = Pattern.compile(
        "^\\s*(?:\\d{1,2}:)?\\d{1,2}:\\d{2}\\s*$"
    );
    private static final Map<ViewGroup, PlayerState> STATES = new WeakHashMap<>();
    private static PlayerState activeState;
    private static long attachGeneration;

    private FullPlayerReplacementExtension() {
    }

    private static final class HiddenViewRecord {
        final View view;
        final int visibility;
        final int accessibility;
        final float alpha;

        HiddenViewRecord(View view) {
            this.view = view;
            visibility = view.getVisibility();
            accessibility = view.getImportantForAccessibility();
            alpha = view.getAlpha();
        }
    }

    private static final class ToolbarTintRecord {
        final ImageView view;
        final ColorFilter colorFilter;
        final float alpha;

        ToolbarTintRecord(ImageView view) {
            this.view = view;
            colorFilter = view.getColorFilter();
            alpha = view.getAlpha();
        }
    }

    private static final class BackgroundRecord {
        final View view;
        final Drawable background;

        BackgroundRecord(View view) {
            this.view = view;
            this.background = view.getBackground();
        }
    }

    private static final class PlayerState {
        final WeakReference<Object> controller;
        final WeakReference<ViewGroup> sceneHost;
        final WeakReference<ViewGroup> root;
        final WeakReference<ViewGroup> contentRoot;
        WeakReference<ViewGroup> nativeContentRoot = new WeakReference<>(null);
        int nativeTopInsetPx;
        WeakReference<View> nativeArtworkRoot = new WeakReference<>(null);
        final ArrayList<NativeActionMirror> actionMirrors = new ArrayList<>();
        final ArrayList<HiddenViewRecord> hiddenViews = new ArrayList<>();
        final ArrayList<ToolbarTintRecord> toolbarTintRecords = new ArrayList<>();
        final ArrayList<BackgroundRecord> backgroundRecords = new ArrayList<>();
        final ArrayList<Runnable> pending = new ArrayList<>();
        final ArrayList<WeakReference<TextView>> nativeTimeLabels = new ArrayList<>();
        final WeakHashMap<TextView, CharSequence> textAnimationTargets = new WeakHashMap<>();

        FrameLayout backdropLayer;
        FrameLayout surface;
        ImageView backdropImage;
        View backdropScrim;
        LinearLayout contentColumn;
        FrameLayout artworkFrame;
        FrameLayout artworkCard;
        ArtworkGlowView artworkGlow;
        ImageView artworkBackdropImage;
        ImageView artworkImage;
        FrameLayout transportDock;
        ImageView artworkCrossfadeOverlay;
        Bitmap artworkCrossfadeBitmap;
        ValueAnimator paletteAnimator;
        long lastPositionReadFailureUptimeMs;
        int durationMs;
        boolean durationKnown;
        boolean artworkLookupInFlight;
        boolean artworkLookupComplete;
        boolean artworkMissing;
        boolean artworkMetadataAuthoritative;
        long lastTransitionSuppressionUptimeMs;
        int lastLivePositionProgress;
        boolean hasLastLivePositionProgress;
        AmbientGlowView ambientGlow;
        TextView title;
        TextView artist;
        FrameLayout lyricsCard;
        TextView lyricsText;
        TextView elapsedText;
        TextView durationText;
        SeekBar nativeSeekBar;
        SeekBar mirrorSeekBar;
        boolean isUserSeeking;
        boolean hasPendingSeek;
        int pendingSeekProgress;
        long seekSyncHoldUntilUptimeMs;
        long seekSyncDeadlineUptimeMs;
        Boolean isPlaying;
        boolean playbackStateKnown;
        Boolean isFavorite;
        boolean favoriteOverridePending;
        boolean favoriteOverrideValue;
        long favoriteOverrideUntilUptimeMs;
        int trackGeneration;
        int lastArtworkTrackGeneration = -1;
        Drawable lastArtworkDrawable;
        Bitmap lastArtworkBitmap;
        String requestedArtworkUri;
        long currentAudioId = -1L;
        boolean hasRealArtwork;
        int artworkAccentColor = Color.rgb(74, 77, 84);
        int artworkMutedColor = Color.rgb(39, 43, 51);
        int topInsetPx;
        View.OnLayoutChangeListener rootLayoutListener;
        ViewTreeObserver.OnGlobalLayoutListener sceneLayoutListener;
        boolean queueLayerActive;
        View backgroundContainer;
        Drawable originalRootBackground;
        Drawable originalBackgroundContainerBackground;
        Window originalWindow;
        Drawable originalWindowBackground;
        int originalStatusBarColor;
        int originalNavigationBarColor;
        int originalSystemUiVisibility;
        int originalWindowFlags;
        boolean windowBarsChanged;
        Runnable ticker;
        long lastUiRefreshUptimeMs;
        long lastQueueCheckUptimeMs;
        boolean active = true;
        boolean refreshing;
        boolean restoring;

        PlayerState(
            Object controller,
            ViewGroup sceneHost,
            ViewGroup root,
            ViewGroup contentRoot
        ) {
            this.controller = new WeakReference<>(controller);
            this.sceneHost = new WeakReference<>(sceneHost);
            this.root = new WeakReference<>(root);
            this.contentRoot = new WeakReference<>(contentRoot);
        }
    }

    /** Animated but intentionally low-contrast radial ambient light. */
    private static final class AmbientGlowView extends View {
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int primary = Color.rgb(94, 82, 62);
        private int muted = Color.rgb(51, 41, 38);

        AmbientGlowView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setPalette(int primaryColor, int mutedColor) {
            primary = primaryColor;
            muted = mutedColor;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (getVisibility() != View.VISIBLE || getWidth() <= 0 || getHeight() <= 0) return;
            float w = getWidth();
            float h = getHeight();
            float t = (SystemClock.uptimeMillis() % 42000L) / 42000.0f;
            float phaseB = (float) (Math.sin((t + 0.37f) * Math.PI * 2.0) * 0.5 + 0.5);
            float ax = w * (0.18f + 0.50f * t);
            float ay = h * (0.34f + 0.08f
                * (float) Math.sin(t * Math.PI * 2.0));
            float ar = Math.max(w, h) * 0.58f;
            glowPaint.setShader(new RadialGradient(ax, ay, ar,
                new int[] { Color.argb(84, Color.red(primary), Color.green(primary), Color.blue(primary)),
                    Color.argb(0, Color.red(primary), Color.green(primary), Color.blue(primary)) },
                new float[] { 0.0f, 1.0f }, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, glowPaint);

            float bx = w * (0.82f - 0.22f * t);
            float by = h * (0.72f + 0.06f
                * (float) Math.sin((t + 0.37f) * Math.PI * 2.0));
            float br = Math.max(w, h) * (0.54f + 0.06f * phaseB);
            glowPaint.setShader(new RadialGradient(bx, by, br,
                new int[] { Color.argb(68, Color.red(muted), Color.green(muted), Color.blue(muted)),
                    Color.argb(0, Color.red(muted), Color.green(muted), Color.blue(muted)) },
                new float[] { 0.0f, 1.0f }, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, glowPaint);

            float[] opposite = new float[3];
            Color.colorToHSV(primary, opposite);
            opposite[0] = (opposite[0] + 148.0f) % 360.0f;
            opposite[1] = Math.max(0.46f, opposite[1]);
            opposite[2] = Math.min(0.94f, opposite[2]);
            int tertiary = Color.HSVToColor(opposite);
            float cx = w * (0.24f + 0.22f
                * (float) Math.sin((t + 0.19f) * Math.PI * 2.0));
            float cy = h * (0.48f + 0.05f
                * (float) Math.sin((t + 0.62f) * Math.PI * 2.0));
            float cr = Math.max(w, h) * 0.40f;
            glowPaint.setShader(new RadialGradient(cx, cy, cr,
                new int[] { Color.argb(48, Color.red(tertiary), Color.green(tertiary),
                        Color.blue(tertiary)),
                    Color.argb(0, Color.red(tertiary), Color.green(tertiary),
                        Color.blue(tertiary)) },
                new float[] { 0.0f, 1.0f }, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, glowPaint);
            glowPaint.setShader(null);
            if (isAttachedToWindow()) postInvalidateDelayed(72L);
        }
    }

    /** Soft cover-colored halo around the artwork frame. */
    private static final class ArtworkGlowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int color = Color.rgb(38, 133, 154);
        ArtworkGlowView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        void setColor(int value) { color = value; invalidate(); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (getWidth() <= 0 || getHeight() <= 0) return;
            float radius = Math.max(getWidth(), getHeight()) * 0.76f;
            int red = Color.red(color), green = Color.green(color), blue = Color.blue(color);
            paint.setShader(new RadialGradient(getWidth() * 0.5f, getHeight() * 0.5f,
                radius, new int[] { Color.argb(112, red, green, blue),
                    Color.argb(42, red, green, blue), Color.TRANSPARENT },
                new float[] { 0.0f, 0.62f, 1.0f }, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
            paint.setShader(null);
        }
    }

    /** Thin luminous ring outside the white Play/Pause disc. */
    private static final class SoftCircleGlowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        SoftCircleGlowView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float radius = Math.min(getWidth(), getHeight()) * 0.5f;
            if (radius <= 0.0f) return;
            paint.setShader(new RadialGradient(getWidth() * 0.5f, getHeight() * 0.5f,
                radius, new int[] { Color.TRANSPARENT, Color.argb(92, 238, 247, 255),
                    Color.TRANSPARENT },
                new float[] { 0.58f, 0.78f, 1.0f }, Shader.TileMode.CLAMP));
            canvas.drawCircle(getWidth() * 0.5f, getHeight() * 0.5f, radius, paint);
            paint.setShader(null);
        }
    }

    /** Hooked at the beginning of Samsung FullPlayer.k.d(ViewGroup, analytics). */
    public static void attachAfter(Object controller, ViewGroup sceneHost) {
        Log.i("SMusicFP", "HOOK_FIRED FullPlayerCreateUiFingerprint"
            + " controller=" + describeObject(controller)
            + " sceneHost=" + describeView(sceneHost));
        if (controller == null || sceneHost == null) {
            Log.e("SMusicFP", "HOOK_ABORT null controller/sceneHost controllerNull="
                + (controller == null) + " sceneHostNull=" + (sceneHost == null));
            return;
        }
        final long generation = ++attachGeneration;
        Runnable resolve = () -> resolveRoot(controller, sceneHost, generation, 0);
        boolean posted = sceneHost.post(resolve);
        Log.i("SMusicFP", "HOOK_POST queued=" + posted
            + " attached=" + sceneHost.isAttachedToWindow()
            + " generation=" + generation);
        if (!posted) {
            Log.e("SMusicFP", "HOOK_POST failed; fallback to main handler");
            MAIN.post(resolve);
        }
    }

    /**
     * FullPlayer.k.m(MediaMetadataModel) receives the exact active metadata object.
     * Its model.a field is MediaMetadata and model.a() is the current audio id.
     */
    public static void onMetadata(Object controller, Object metadataModel) {
        if (controller == null || metadataModel == null) return;
        MAIN.post(() -> {
            LATEST_METADATA_BY_CONTROLLER.put(controller, metadataModel);
            PlayerState state = activeState;
            if (state != null && state.active && state.controller.get() == controller) {
                bindArtworkFromMetadata(state, metadataModel);
            }
        });
    }

    private static void bindArtworkFromMetadata(PlayerState state, Object metadataModel) {
        if (state == null || !state.active || metadataModel == null) return;
        try {
            MediaMetadata metadata = metadataModel instanceof MediaMetadata
                ? (MediaMetadata) metadataModel : findMediaMetadata(metadataModel);
            if (metadata == null) {
                Object idValue = invokeNoArg(metadataModel, "a");
                long audioId = idValue instanceof Number
                    ? ((Number) idValue).longValue() : -1L;
                state.currentAudioId = audioId;
                state.artworkMetadataAuthoritative = true;
                state.artworkLookupInFlight = false;
                state.artworkLookupComplete = true;
                state.artworkMissing = true;
                state.hasRealArtwork = false;
                try {
                    long durationMs = InlineLyricsExtension.readPlayerDurationMs();
                    if (durationMs > 0L) {
                        state.durationMs = (int) Math.min(
                            (long) Integer.MAX_VALUE, durationMs
                        );
                        state.durationKnown = true;
                        applyDurationToSeekUi(state);
                    }
                } catch (Throwable durationError) {
                    Log.w("SMusicFP", "TRACK_DURATION_SOURCE_READ_FAILED audioId="
                        + audioId, durationError);
                }
                Bitmap previous = state.lastArtworkBitmap;
                state.lastArtworkBitmap = null;
                state.lastArtworkDrawable = null;
                state.lastArtworkTrackGeneration = state.trackGeneration;
                installNoArtworkPlaceholder(state, previous);
                animateArtworkPalette(
                    state, Color.rgb(76, 91, 108), Color.rgb(36, 47, 62)
                );
                Log.w("SMusicFP", "METADATA_ARTWORK_ABORT no android.media.MediaMetadata "
                    + "inside " + metadataModel.getClass().getName()
                    + "; using neutral no-art placeholder audioId=" + audioId);
                return;
            }
            Object idValue = invokeNoArg(metadataModel, "a");
            long audioId = idValue instanceof Number ? ((Number) idValue).longValue() : -1L;
            int cpAttrs = (int) metadata.getLong(
                "com.samsung.android.app.music.metadata.CP_ATTRS"
            );
            long albumId = metadata.getLong(
                "com.samsung.android.app.music.metadata.ALBUM_ID"
            );
            long durationMs = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            if (durationMs <= 0L) {
                try {
                    durationMs = InlineLyricsExtension.readPlayerDurationMs();
                } catch (Throwable durationError) {
                    Log.w("SMusicFP", "TRACK_DURATION_SOURCE_READ_FAILED audioId="
                        + audioId, durationError);
                }
            }
            state.durationMs = (int) Math.max(0L,
                Math.min((long) Integer.MAX_VALUE, durationMs));
            state.durationKnown = state.durationMs > 0;
            applyDurationToSeekUi(state);
            Log.i("SMusicFP", "TRACK_DURATION audioId=" + audioId
                + " durationMs=" + state.durationMs
                + " source=" + (metadata.getLong(MediaMetadata.METADATA_KEY_DURATION) > 0L
                    ? "MediaMetadata.DURATION" : "SamsungPlayerSource"));
            String artworkUri = resolveSamsungArtworkUri(cpAttrs, audioId, albumId);
            if (TextUtils.isEmpty(artworkUri)) {
                artworkUri = firstNonEmpty(
                    metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI),
                    metadata.getString(MediaMetadata.METADATA_KEY_ART_URI),
                    metadata.getString("com.samsung.android.app.music.metadata.ALBUM_ART_URI")
                );
            }
            if (TextUtils.isEmpty(artworkUri)) {
                Log.w("SMusicFP", "METADATA_ARTWORK_URI_EMPTY audioId=" + audioId
                    + " cpAttrs=" + cpAttrs + " albumId=" + albumId);
                artworkUri = "";
            }

            state.currentAudioId = audioId;
            state.artworkMetadataAuthoritative = true;
            state.requestedArtworkUri = artworkUri;
            state.hasRealArtwork = false;
            state.artworkLookupInFlight = true;
            state.artworkLookupComplete = false;
            state.artworkMissing = false;
            final String requestedUri = artworkUri;
            final int generation = state.trackGeneration;
            final Context context = state.surface == null
                ? state.root.get().getContext() : state.surface.getContext();
            Log.i("SMusicFP", "METADATA_ARTWORK_REQUEST audioId=" + audioId
                + " albumId=" + albumId + " cpAttrs=" + cpAttrs
                + " uri=" + requestedUri + " generation=" + generation);

            ARTWORK_EXECUTOR.execute(() -> {
                Bitmap bitmap = null;
                if (!TextUtils.isEmpty(requestedUri)) {
                    bitmap = decodeArtworkUri(context, requestedUri);
                }
                if (bitmap == null) {
                    try {
                        Bitmap embedded = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
                        if (embedded == null) {
                            embedded = metadata.getBitmap("android.media.metadata.ART");
                        }
                        if (embedded != null && !embedded.isRecycled()) {
                            bitmap = scaleArtworkBitmap(embedded);
                        }
                    } catch (Throwable fallbackError) {
                        Log.w("SMusicFP", "METADATA_EMBEDDED_ARTWORK_UNAVAILABLE", fallbackError);
                    }
                }
                final Bitmap loaded = bitmap;
                MAIN.post(() -> {
                    if (!state.active || activeState != state
                        || state.trackGeneration != generation
                        || state.currentAudioId != audioId
                        || !TextUtils.equals(state.requestedArtworkUri, requestedUri)) {
                        if (loaded != null && !loaded.isRecycled()) loaded.recycle();
                        Log.i("SMusicFP", "METADATA_ARTWORK_STALE_DISCARDED audioId="
                            + audioId + " generation=" + generation);
                        return;
                    }

                    state.artworkLookupInFlight = false;
                    state.artworkLookupComplete = true;
                    if (loaded == null || loaded.isRecycled()) {
                        state.artworkMissing = true;
                        state.hasRealArtwork = false;
                        Bitmap previous = state.lastArtworkBitmap;
                        state.lastArtworkBitmap = null;
                        state.lastArtworkDrawable = null;
                        state.lastArtworkTrackGeneration = generation;
                        installNoArtworkPlaceholder(state, previous);
                        animateArtworkPalette(
                            state, Color.rgb(76, 91, 108), Color.rgb(36, 47, 62)
                        );
                        Log.i("SMusicFP", "METADATA_ARTWORK_NONE audioId=" + audioId
                            + "; switched to neutral music-note placeholder");
                        return;
                    }

                    state.artworkMissing = false;
                    Bitmap previous = state.lastArtworkBitmap;
                    state.lastArtworkBitmap = loaded;
                    state.lastArtworkDrawable = null;
                    state.lastArtworkTrackGeneration = generation;
                    state.hasRealArtwork = true;
                    installArtworkWithCrossfade(state, loaded, previous);
                    applyArtworkPalette(state, loaded);
                    Log.i("SMusicFP", "METADATA_ARTWORK_BOUND audioId=" + audioId
                        + " source=SamsungMediaMetadataUri bitmap="
                        + loaded.getWidth() + "x" + loaded.getHeight());
                });
            });
        } catch (Throwable error) {
            Log.e("SMusicFP", "METADATA_ARTWORK_RESOLVE_FAILED", error);
        }
    }

    private static void installArtworkWithCrossfade(
        PlayerState state, Bitmap next, Bitmap previous
    ) {
        if (state == null || next == null || next.isRecycled()) return;
        ImageView artwork = state.artworkImage;
        FrameLayout card = state.artworkCard;
        if (artwork == null || card == null) {
            if (artwork != null) {
                artwork.setImageBitmap(next);
                artwork.setVisibility(View.VISIBLE);
            }
            if (state.artworkBackdropImage != null) {
                state.artworkBackdropImage.setImageBitmap(next);
            }
            if (state.backdropImage != null) state.backdropImage.setImageBitmap(next);
            if (previous != null && previous != next && !previous.isRecycled()) previous.recycle();
            return;
        }

        Bitmap visiblePrevious = previous;
        ImageView oldOverlay = state.artworkCrossfadeOverlay;
        if (oldOverlay != null) {
            Bitmap priorTarget = state.artworkCrossfadeBitmap;
            Bitmap oldBase = artwork.getDrawable() instanceof android.graphics.drawable.BitmapDrawable
                ? ((android.graphics.drawable.BitmapDrawable) artwork.getDrawable()).getBitmap()
                : null;
            if (priorTarget != null && !priorTarget.isRecycled()) {
                artwork.setImageBitmap(priorTarget);
                visiblePrevious = priorTarget;
            } else if (oldBase != null && !oldBase.isRecycled()) {
                // A null crossfade bitmap denotes the in-flight default music-note layer.
                visiblePrevious = oldBase;
            }
            if (oldOverlay.getParent() == card) card.removeView(oldOverlay);
            state.artworkCrossfadeOverlay = null;
            state.artworkCrossfadeBitmap = null;
            if (oldBase != null && oldBase != visiblePrevious && oldBase != next
                && !oldBase.isRecycled()) oldBase.recycle();
        } else if (visiblePrevious != null && !visiblePrevious.isRecycled()
            && artwork.getDrawable() == null) {
            artwork.setImageBitmap(visiblePrevious);
        }

        ImageView overlay = new ImageView(card.getContext());
        overlay.setScaleType(ImageView.ScaleType.FIT_CENTER);
        overlay.setAdjustViewBounds(false);
        overlay.setImageBitmap(next);
        overlay.setAlpha(0.0f);
        overlay.setScaleX(1.025f);
        overlay.setScaleY(1.025f);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        card.addView(overlay, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        state.artworkCrossfadeOverlay = overlay;
        state.artworkCrossfadeBitmap = next;
        artwork.setVisibility(View.VISIBLE);

        if (state.artworkBackdropImage != null) {
            state.artworkBackdropImage.animate().cancel();
            state.artworkBackdropImage.setAlpha(0.58f);
            state.artworkBackdropImage.setImageBitmap(next);
            state.artworkBackdropImage.animate().alpha(1.0f).setDuration(280L).start();
        }
        if (state.backdropImage != null) {
            state.backdropImage.animate().cancel();
            state.backdropImage.setAlpha(0.48f);
            state.backdropImage.setImageBitmap(next);
            state.backdropImage.animate().alpha(0.42f).setDuration(300L).start();
        }

        Bitmap recycleAfterTransition = visiblePrevious;
        overlay.animate()
            .alpha(1.0f)
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(285L)
            .setInterpolator(new DecelerateInterpolator())
            .withEndAction(() -> {
                if (state.active && state.artworkCrossfadeOverlay == overlay
                    && state.lastArtworkBitmap == next) {
                    artwork.setImageBitmap(next);
                    artwork.setVisibility(View.VISIBLE);
                }
                if (overlay.getParent() == card) card.removeView(overlay);
                if (state.artworkCrossfadeOverlay == overlay) {
                    state.artworkCrossfadeOverlay = null;
                    state.artworkCrossfadeBitmap = null;
                }
                if (recycleAfterTransition != null && recycleAfterTransition != next
                    && !recycleAfterTransition.isRecycled()) {
                    recycleAfterTransition.recycle();
                }
            })
            .start();
    }

    private static final class MusicNotePlaceholderDrawable extends Drawable {
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final GradientDrawable background = makeNeutralArtworkBackground();

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;
            background.setBounds(bounds);
            background.draw(canvas);

            float size = Math.min(bounds.width(), bounds.height());
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();

            // Soft inner slate-blue radial glow, kept subtle behind the symbol.
            float glowRadius = size * 0.43f;
            int glow = Color.rgb(125, 165, 194);
            glowPaint.setShader(new RadialGradient(
                cx, cy, glowRadius,
                new int[] {
                    Color.argb(66, Color.red(glow), Color.green(glow), Color.blue(glow)),
                    Color.argb(20, Color.red(glow), Color.green(glow), Color.blue(glow)),
                    Color.argb(0, Color.red(glow), Color.green(glow), Color.blue(glow))
                },
                new float[] {0.0f, 0.58f, 1.0f},
                Shader.TileMode.CLAMP
            ));
            canvas.drawCircle(cx, cy, glowRadius, glowPaint);
            glowPaint.setShader(null);

            // Standard Material "music_note" silhouette (24 x 24 viewBox).
            Path note = new Path();
            note.moveTo(12.0f, 3.0f);
            note.lineTo(12.0f, 13.55f);
            note.cubicTo(11.41f, 13.21f, 10.73f, 13.0f, 10.0f, 13.0f);
            note.cubicTo(7.79f, 13.0f, 6.0f, 14.79f, 6.0f, 17.0f);
            note.cubicTo(6.0f, 19.21f, 7.79f, 21.0f, 10.0f, 21.0f);
            note.cubicTo(12.21f, 21.0f, 14.0f, 19.21f, 14.0f, 17.0f);
            note.lineTo(14.0f, 7.0f);
            note.lineTo(18.0f, 7.0f);
            note.lineTo(18.0f, 3.0f);
            note.close();

            iconPaint.setShader(null);
            iconPaint.setStyle(Paint.Style.FILL);
            iconPaint.setColor(Color.argb(232, 237, 245, 251));
            iconPaint.setShadowLayer(size * 0.012f, 0.0f, size * 0.008f,
                Color.argb(45, 0, 0, 0));
            float iconSize = size * 0.43f;
            canvas.save();
            canvas.translate(cx - iconSize / 2.0f, cy - iconSize / 2.0f);
            canvas.scale(iconSize / 24.0f, iconSize / 24.0f);
            canvas.drawPath(note, iconPaint);
            canvas.restore();
            iconPaint.clearShadowLayer();
        }

        @Override
        public void setAlpha(int alpha) {
            iconPaint.setAlpha(alpha);
            glowPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            iconPaint.setColorFilter(colorFilter);
            glowPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    private static GradientDrawable makeNeutralArtworkBackground() {
        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] { Color.rgb(48, 62, 78), Color.rgb(27, 38, 52) }
        );
        background.setCornerRadius(30.0f);
        background.setStroke(1, Color.argb(42, 235, 243, 250));
        return background;
    }

    private static void installNoArtworkPlaceholder(PlayerState state, Bitmap previous) {
        if (state == null || state.artworkImage == null || state.artworkCard == null) {
            if (previous != null && !previous.isRecycled()) previous.recycle();
            return;
        }
        ImageView artwork = state.artworkImage;
        FrameLayout card = state.artworkCard;
        if (previous == null && artwork.getDrawable()
            instanceof android.graphics.drawable.BitmapDrawable) {
            previous = ((android.graphics.drawable.BitmapDrawable) artwork.getDrawable()).getBitmap();
        }
        final Bitmap recycleAfterTransition = previous;
        ImageView oldOverlay = state.artworkCrossfadeOverlay;
        if (oldOverlay != null) {
            Bitmap priorTarget = state.artworkCrossfadeBitmap;
            if (priorTarget != null && !priorTarget.isRecycled()) {
                artwork.setImageBitmap(priorTarget);
            }
            if (oldOverlay.getParent() == card) card.removeView(oldOverlay);
            state.artworkCrossfadeOverlay = null;
            state.artworkCrossfadeBitmap = null;
        }

        ImageView overlay = new ImageView(card.getContext());
        overlay.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        overlay.setImageDrawable(new MusicNotePlaceholderDrawable());
        overlay.setBackgroundColor(Color.TRANSPARENT);
        overlay.setAlpha(0.0f);
        overlay.setScaleX(1.02f);
        overlay.setScaleY(1.02f);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        card.addView(overlay, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        state.artworkCrossfadeOverlay = overlay;
        state.artworkCrossfadeBitmap = null;
        card.setBackground(makeNeutralArtworkBackground());
        artwork.setVisibility(View.VISIBLE);

        ImageView backdrop = state.backdropImage;
        if (backdrop != null) {
            backdrop.animate().cancel();
            backdrop.setAlpha(0.0f);
            backdrop.setImageDrawable(null);
            backdrop.setBackground(makeNeutralArtworkBackground());
            backdrop.animate().alpha(0.76f).setDuration(320L)
                .setInterpolator(new DecelerateInterpolator()).start();
        }
        overlay.animate()
            .alpha(1.0f)
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(285L)
            .setInterpolator(new DecelerateInterpolator())
            .withEndAction(() -> {
                if (state.active && state.artworkMissing
                    && state.artworkCrossfadeOverlay == overlay) {
                    artwork.setImageDrawable(new MusicNotePlaceholderDrawable());
                    artwork.setVisibility(View.VISIBLE);
                }
                if (overlay.getParent() == card) card.removeView(overlay);
                if (state.artworkCrossfadeOverlay == overlay) {
                    state.artworkCrossfadeOverlay = null;
                    state.artworkCrossfadeBitmap = null;
                }
                if (recycleAfterTransition != null && !recycleAfterTransition.isRecycled()) {
                    recycleAfterTransition.recycle();
                }
            })
            .start();
    }

    private static void crossfadeText(PlayerState state, TextView view, CharSequence nextText) {
        if (state == null || view == null || nextText == null
            || android.text.TextUtils.equals(view.getText(), nextText)) return;
        CharSequence requested = state.textAnimationTargets.get(view);
        if (android.text.TextUtils.equals(requested, nextText)) return;
        CharSequence target = nextText.toString();
        state.textAnimationTargets.put(view, target);
        view.animate().cancel();
        view.animate()
            .alpha(0.0f)
            .setDuration(115L)
            .withEndAction(() -> {
                if (!state.active || !android.text.TextUtils.equals(
                    state.textAnimationTargets.get(view), target)) return;
                view.setText(target);
                view.animate()
                    .alpha(1.0f)
                    .setDuration(165L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            })
            .start();
    }

    private static MediaMetadata findMediaMetadata(Object model) {
        if (model == null) return null;
        for (Class<?> type = model.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                try {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                    if (!MediaMetadata.class.isAssignableFrom(field.getType())) continue;
                    field.setAccessible(true);
                    Object value = field.get(model);
                    if (value instanceof MediaMetadata) return (MediaMetadata) value;
                } catch (Throwable error) {
                    Log.w("SMusicFP", "METADATA_FIELD_READ_FAILED " + field.getName(), error);
                }
            }
        }
        // Some model wrappers expose MediaMetadata through a zero-argument accessor.
        for (Method method : model.getClass().getDeclaredMethods()) {
            if (method.getParameterTypes().length != 0
                || !MediaMetadata.class.isAssignableFrom(method.getReturnType())) continue;
            try {
                method.setAccessible(true);
                Object value = method.invoke(model);
                if (value instanceof MediaMetadata) return (MediaMetadata) value;
            } catch (Throwable error) {
                Log.w("SMusicFP", "METADATA_ACCESSOR_FAILED " + method.getName(), error);
            }
        }
        return null;
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) return null;
        for (String value : values) {
            if (!TextUtils.isEmpty(value)) return value;
        }
        return null;
    }

    private static String resolveSamsungArtworkUri(int cpAttrs, long audioId, long albumId) {
        try {
            Class<?> loader = Class.forName(
                "com.samsung.android.app.musiclibrary.ui.imageloader.a"
            );
            for (Method method : loader.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (!method.getName().equals("d") || parameters.length != 3
                    || parameters[0] != int.class
                    || parameters[1] != long.class
                    || parameters[2] != long.class
                    || !java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
                method.setAccessible(true);
                Object result = method.invoke(null, cpAttrs, audioId, albumId);
                if (result instanceof Uri) return result.toString();
                if (result instanceof String) return (String) result;
                if (result != null) {
                    String candidate = result.toString();
                    if (candidate.startsWith("content://")
                        || candidate.startsWith("file://")
                        || candidate.startsWith("android.resource://")) return candidate;
                }
            }
        } catch (Throwable error) {
            Log.e("SMusicFP", "Samsung imageloader.a.d(cpAttrs,audioId,albumId) failed",
                error);
        }
        return null;
    }

    private static Bitmap decodeArtworkUri(Context context, String artworkUri) {
        if (context == null || TextUtils.isEmpty(artworkUri)) return null;
        Uri uri;
        try {
            uri = Uri.parse(artworkUri);
        } catch (RuntimeException error) {
            Log.w("SMusicFP", "Invalid Samsung artwork URI: " + artworkUri, error);
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) return null;
            BitmapFactory.decodeStream(input, null, bounds);
        } catch (Throwable error) {
            Log.w("SMusicFP", "Artwork bounds read failed for " + artworkUri, error);
            return null;
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        int sample = 1;
        int maxDimension = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxDimension / sample > 1200) sample *= 2;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) return null;
            Bitmap decoded = BitmapFactory.decodeStream(input, null, options);
            if (decoded == null) return null;
            return scaleArtworkBitmap(decoded);
        } catch (Throwable error) {
            Log.e("SMusicFP", "Samsung artwork decode failed for " + artworkUri, error);
            return null;
        }
    }

    private static Bitmap scaleArtworkBitmap(Bitmap source) {
        if (source == null || source.isRecycled()) return null;
        int largest = Math.max(source.getWidth(), source.getHeight());
        if (largest <= 1200) {
            return source.copy(Bitmap.Config.ARGB_8888, false);
        }
        float scale = 1200.0f / largest;
        int width = Math.max(1, Math.round(source.getWidth() * scale));
        int height = Math.max(1, Math.round(source.getHeight() * scale));
        return Bitmap.createScaledBitmap(source, width, height, true);
    }

    private static void resolveRoot(
        Object controller, ViewGroup sceneHost, long generation, int attempt
    ) {
        if (generation != attachGeneration) {
            Log.i("SMusicFP", "RESOLVE_ABORT stale generation=" + generation
                + " activeGeneration=" + attachGeneration + " attempt=" + attempt);
            return;
        }
        if (!sceneHost.isAttachedToWindow()) {
            retryResolve(controller, sceneHost, generation, attempt,
                "sceneHost is not attached yet: " + describeView(sceneHost));
            return;
        }

        View candidate = sceneHost.getId() == CONTROLLER_ROOT_ID
            ? sceneHost : sceneHost.findViewById(CONTROLLER_ROOT_ID);
        if (!(candidate instanceof ViewGroup)) {
            Log.i("SMusicFP", "ROOT_LOOKUP attempt=" + attempt
                + " sceneHost=" + describeView(sceneHost)
                + " candidate=" + describeView(candidate));
            retryResolve(controller, sceneHost, generation, attempt,
                "controller_root not found or is not a ViewGroup");
            return;
        }

        ViewGroup root = (ViewGroup) candidate;
        int sceneHeight = sceneHost.getHeight();
        boolean expanded = sceneHeight > 0
            && root.getHeight() >= sceneHeight * 0.60f
            && root.getPaddingTop() == 0;
        if (attempt == 0 || !expanded || !root.isAttachedToWindow()) {
            Log.i("SMusicFP", "ROOT_STATE attempt=" + attempt
                + " sceneHost=" + describeView(sceneHost)
                + " controllerRoot=" + describeView(root)
                + " sceneHeight=" + sceneHeight
                + " expanded=" + expanded);
        }

        if (!expanded || !root.isAttachedToWindow()) {
            retryResolve(controller, sceneHost, generation, attempt,
                "controller_root is not expanded/attached");
            return;
        }

        boolean requiredViewsFound = hasRequiredViews(root, attempt == 0);
        if (!requiredViewsFound) {
            if (attempt == 27) logNativeViewInventory(root);
            retryResolve(controller, sceneHost, generation, attempt,
                "one or more required native Full Player views are missing or have the wrong type");
            return;
        }

        View previous = root.findViewById(PREVIOUS_ID);
        View playPause = root.findViewById(PLAY_PAUSE_ID);
        View next = root.findViewById(NEXT_ID);
        View actionAnchor = root.findViewById(QUEUE_ID);
        if (previous == null || playPause == null || next == null
            || actionAnchor == null || !actionAnchor.isLaidOut()
            || actionAnchor.getHeight() <= 0 || actionAnchor.getTop() <= 0
            || previous.getVisibility() != View.VISIBLE
            || playPause.getVisibility() != View.VISIBLE
            || next.getVisibility() != View.VISIBLE) {
            Log.i("SMusicFP", "NATIVE_CONTROLS_NOT_READY attempt=" + attempt
                + " previous=" + describeView(previous)
                + " playPause=" + describeView(playPause)
                + " next=" + describeView(next)
                + " actionAnchor=" + describeView(actionAnchor));
            retryResolve(controller, sceneHost, generation, attempt,
                "native transport controls have not reached VISIBLE/layout-ready yet");
            return;
        }

        Log.i("SMusicFP", "ROOT_READY controllerRoot=" + describeView(root)
            + " requiredNativeViews=present; proceeding to attach");
        attach(controller, sceneHost, root, generation, attempt);
    }

    private static void retryResolve(
        Object controller, ViewGroup sceneHost, long generation,
        int attempt, String reason
    ) {
        if (attempt >= 28) {
            Log.e("SMusicFP", "RESOLVE_GAVE_UP attempts=" + attempt + " reason=" + reason
                + " sceneHost=" + describeView(sceneHost));
            View candidate = sceneHost.getId() == CONTROLLER_ROOT_ID
                ? sceneHost : sceneHost.findViewById(CONTROLLER_ROOT_ID);
            if (candidate instanceof ViewGroup) logNativeViewInventory((ViewGroup) candidate);
            return;
        }
        if (attempt == 0 || attempt == 4 || attempt == 9 || attempt == 19 || attempt >= 27) {
            Log.i("SMusicFP", "RESOLVE_RETRY attempt=" + attempt + " reason=" + reason);
        }
        MAIN.postDelayed(
            () -> resolveRoot(controller, sceneHost, generation, attempt + 1),
            120L
        );
    }

    private static boolean hasRequiredViews(ViewGroup root, boolean logInventory) {
        if (logInventory) logNativeViewInventory(root);
        View album = root.findViewById(ALBUM_PAGER_ID);
        View title = root.findViewById(TITLE_ID);
        View artist = root.findViewById(ARTIST_ID);
        View seek = root.findViewById(SEEK_BAR_ID);
        View queue = root.findViewById(QUEUE_ID);
        View favorite = root.findViewById(FAVORITE_ID);
        View addPlaylist = root.findViewById(ADD_PLAYLIST_ID);
        View shuffle = root.findViewById(SHUFFLE_ID);
        View previous = root.findViewById(PREVIOUS_ID);
        View playPause = root.findViewById(PLAY_PAUSE_ID);
        View next = root.findViewById(NEXT_ID);
        View repeat = root.findViewById(REPEAT_ID);

        boolean valid = album != null
            && title instanceof TextView
            && artist instanceof TextView
            && seek instanceof SeekBar
            && queue != null
            && favorite != null
            && addPlaylist != null
            && shuffle != null
            && previous != null
            && playPause != null
            && next != null
            && repeat != null;

        Log.i("SMusicFP", "REQUIRED_VIEW_CHECK valid=" + valid
            + " album=" + (album != null)
            + " titleTextView=" + (title instanceof TextView)
            + " artistTextView=" + (artist instanceof TextView)
            + " seekBar=" + (seek instanceof SeekBar)
            + " queue=" + (queue != null)
            + " favorite=" + (favorite != null)
            + " addPlaylist=" + (addPlaylist != null)
            + " shuffle=" + (shuffle != null)
            + " previous=" + (previous != null)
            + " playPause=" + (playPause != null)
            + " next=" + (next != null)
            + " repeat=" + (repeat != null));
        return valid;
    }

    private static void logNativeViewInventory(ViewGroup root) {
        Log.i("SMusicFP", "NATIVE_VIEW_INVENTORY root=" + describeView(root));
        logNativeView(root, "albumPager", ALBUM_PAGER_ID);
        logNativeView(root, "albumTransition", ALBUM_TRANSITION_ID);
        logNativeView(root, "title", TITLE_ID);
        logNativeView(root, "artist", ARTIST_ID);
        logNativeView(root, "seekBar", SEEK_BAR_ID);
        logNativeView(root, "queue", QUEUE_ID);
        logNativeView(root, "favorite", FAVORITE_ID);
        logNativeView(root, "addPlaylist", ADD_PLAYLIST_ID);
        logNativeView(root, "shuffle", SHUFFLE_ID);
        logNativeView(root, "previous", PREVIOUS_ID);
        logNativeView(root, "playPause", PLAY_PAUSE_ID);
        logNativeView(root, "next", NEXT_ID);
        logNativeView(root, "repeat", REPEAT_ID);
        logNativeView(root, "backgroundContainer", BACKGROUND_CONTAINER_ID);
        logNativeView(root, "navigationBarBackground", NAVIGATION_BAR_BG_ID);
    }

    private static void logNativeView(ViewGroup root, String name, int id) {
        View view = root.findViewById(id);
        Log.i("SMusicFP", "NATIVE_VIEW " + name
            + " id=0x" + Integer.toHexString(id)
            + " state=" + describeView(view));
    }

    private static String describeObject(Object value) {
        if (value == null) return "null";
        return value.getClass().getName() + "@"
            + Integer.toHexString(System.identityHashCode(value));
    }

    private static String resourceName(View view) {
        if (view == null || view.getId() == View.NO_ID) return "<no-id>";
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (Throwable ignored) {
            return "<unresolved>";
        }
    }

    private static String describeView(View view) {
        if (view == null) return "null";
        ViewParent parent = view.getParent();
        return view.getClass().getName()
            + "@id=0x" + Integer.toHexString(view.getId())
            + ",name=" + resourceName(view)
            + ",vis=" + view.getVisibility()
            + ",size=" + view.getWidth() + "x" + view.getHeight()
            + ",measured=" + view.getMeasuredWidth() + "x" + view.getMeasuredHeight()
            + ",top=" + view.getTop()
            + ",elevation=" + view.getElevation()
            + ",z=" + view.getZ()
            + ",attached=" + view.isAttachedToWindow()
            + ",parent=" + (parent == null ? "null" : parent.getClass().getName());
    }

    /**
     * Dumps the actual runtime chain, including window coordinates, clipping,
     * fitsSystemWindows, padding, backgrounds and layout margins. This is emitted
     * for the toolbar, both Samsung background views and controller_root so that
     * OEM hierarchy changes are visible in one ADB log.
     */
    private static void logViewAncestry(String label, View start) {
        View current = start;
        int depth = 0;
        while (current != null && depth < 12) {
            int[] location = new int[2];
            current.getLocationInWindow(location);
            String clipping = "clip=n/a";
            if (current instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) current;
                clipping = "clipChildren=" + group.getClipChildren()
                    + ",clipToPadding=" + group.getClipToPadding();
            }
            Drawable background = current.getBackground();
            String backgroundName = background == null ? "null"
                : background.getClass().getName();
            Log.i("SMusicFP", "VIEW_HIERARCHY label=" + label
                + " depth=" + depth
                + " view=" + describeView(current)
                + " windowXY=" + location[0] + "," + location[1]
                + " size=" + current.getWidth() + "x" + current.getHeight()
                + " padding=" + current.getPaddingLeft() + ","
                    + current.getPaddingTop() + "," + current.getPaddingRight()
                    + "," + current.getPaddingBottom()
                + " fitsSystemWindows=" + current.getFitsSystemWindows()
                + " " + clipping
                + " background=" + backgroundName
                + " lp=" + describeLayoutParams(current));
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
            depth++;
        }
    }

    private static void logDirectChildOrder(String label, ViewGroup parent) {
        if (parent == null) return;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            Log.i("SMusicFP", "VIEW_CHILD_ORDER parent=" + label
                + " index=" + i + " child=" + describeView(child)
                + " lp=" + describeLayoutParams(child));
        }
    }

    private static void attach(
        Object controller, ViewGroup sceneHost, ViewGroup root,
        long generation, int attempt
    ) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Log.i("SMusicFP", "ATTACH repost to main thread");
            MAIN.post(() -> attach(controller, sceneHost, root, generation, attempt));
            return;
        }

        PlayerState existing = STATES.get(root);
        if (existing != null && existing.active) {
            View existingSurface = existing.surface;
            if (existing.controller.get() == controller
                && existingSurface != null
                && existingSurface.getParent() == existing.contentRoot.get()) {
                Log.i("SMusicFP", "ATTACH_SKIP already attached surface="
                    + describeView(existingSurface));
                return;
            }
            Log.e("SMusicFP", "ATTACH_RECOVER stale PlayerState; clearing old surface="
                + describeView(existingSurface));
            clearState(existing);
        }
        if (activeState != null && activeState.root.get() != root) {
            Log.i("SMusicFP", "ATTACH_CLEAR previous active root="
                + describeView(activeState.root.get()));
            clearState(activeState);
        }

        View albumPager = root.findViewById(ALBUM_PAGER_ID);
        View toolbarView = root.findViewById(PLAYER_TOOLBAR_ID);
        View nativeBackgroundView = root.findViewById(BACKGROUND_VIEW_ID);
        View titleSource = root.findViewById(TITLE_ID);
        View artistSource = root.findViewById(ARTIST_ID);
        SeekBar seek = (SeekBar) root.findViewById(SEEK_BAR_ID);
        logNativeViewInventory(root);
        if (toolbarView == null) {
            Log.e(TAG, "ROOT_LOOKUP required player_toolbar id=0x"
                + Integer.toHexString(PLAYER_TOOLBAR_ID) + " is missing");
            retryResolve(controller, sceneHost, generation, attempt,
                "Samsung player_toolbar view is unavailable");
            return;
        }

        ArrayList<View> anchors = new ArrayList<>();
        Collections.addAll(anchors,
            albumPager,
            titleSource,
            artistSource,
            seek,
            root.findViewById(QUEUE_ID),
            root.findViewById(FAVORITE_ID),
            root.findViewById(ADD_PLAYLIST_ID),
            root.findViewById(SHUFFLE_ID),
            root.findViewById(PREVIOUS_ID),
            root.findViewById(PLAY_PAUSE_ID),
            root.findViewById(NEXT_ID),
            root.findViewById(REPEAT_ID)
        );

        ViewGroup commonRoot = findLowestCommonContainer(root, anchors);
        ViewGroup nativeContentRoot = findSafeContentContainer(root, commonRoot);
        View backgroundContainer = sceneHost.getId() == BACKGROUND_CONTAINER_ID
            ? sceneHost : sceneHost.findViewById(BACKGROUND_CONTAINER_ID);
        if (backgroundContainer == null) {
            backgroundContainer = root.findViewById(BACKGROUND_CONTAINER_ID);
        }
        ViewGroup surfaceHost = findSurfaceStackHost(
            sceneHost, root, nativeContentRoot, anchors, backgroundContainer, toolbarView
        );
        Log.i("SMusicFP", "CONTENT_ROOT common=" + describeView(commonRoot)
            + " nativeSelected=" + describeView(nativeContentRoot)
            + " stackHost=" + describeView(surfaceHost)
            + " backgroundContainer=" + describeView(backgroundContainer)
            + " backgroundView=" + describeView(nativeBackgroundView)
            + " toolbar=" + describeView(toolbarView)
            + " toolbarInStackHost=" + (surfaceHost != null
                && isDescendant(surfaceHost, toolbarView)));
        logViewAncestry("controller_root", root);
        logViewAncestry("player_toolbar", toolbarView);
        logViewAncestry("background_container", backgroundContainer);
        logViewAncestry("background_view", nativeBackgroundView);
        logDirectChildOrder("controller_root", root);
        if (nativeContentRoot == null || nativeContentRoot.getWidth() <= 0
            || nativeContentRoot.getHeight() <= 0
            || surfaceHost == null || surfaceHost.getWidth() <= 0
            || surfaceHost.getHeight() <= 0
            || !isDescendant(surfaceHost, toolbarView)) {
            Log.e("SMusicFP", "CONTENT_ROOT_NOT_READY native="
                + describeView(nativeContentRoot)
                + " stackHost=" + describeView(surfaceHost)
                + " common=" + describeView(commonRoot)
                + "; will retry without hiding Samsung views");
            retryResolve(controller, sceneHost, generation, attempt,
                "native content root or layer-aware stack host is not measured");
            return;
        }

        PlayerState state = new PlayerState(controller, sceneHost, root, surfaceHost);
        state.nativeSeekBar = seek;
        state.nativeArtworkRoot = new WeakReference<>(albumPager);
        state.backgroundContainer = backgroundContainer;
        // controller_root and DecorView share the same gradient so transparent
        // system bars never expose the Activity's default black window backing.
        ViewGroup outerScene = state.sceneHost.get();
        if (outerScene != null && outerScene != root) {
            setRecordedBackground(state, outerScene,
                makeEdgeToEdgeBackdrop(state.artworkAccentColor, state.artworkMutedColor));
        }
        if (backgroundContainer != null) {
            setRecordedBackground(state, backgroundContainer,
                makeBackdropScrim(state.artworkAccentColor, state.artworkMutedColor));
        }
        applyTransparentSystemBars(state);
        applyEdgeToEdgeBackdropToAncestors(
            state, state.artworkAccentColor, state.artworkMutedColor
        );
        state.isPlaying = readIsPlayingFromView(root.findViewById(PLAY_PAUSE_ID));
        state.playbackStateKnown = state.isPlaying != null;
        STATES.put(root, state);
        activeState = state;
        Object knownMetadata = LATEST_METADATA_BY_CONTROLLER.get(controller);
        if (knownMetadata != null) bindArtworkFromMetadata(state, knownMetadata);

        // The OEM toolbar is a sibling of the merged album/controller contents inside
        // controller_root. Measure its real bottom in controller_root coordinates;
        // never infer the top edge from the first child of a lower content subtree.
        LinkedHashSet<View> rootContentBranches = collectContentBranches(root, anchors);
        makeToolbarBandTransparent(state, root, rootContentBranches);
        makeExplicitToolbarContainersTransparent(state, root);
        int nativeTopInsetPx = findToolbarBottom(root, toolbarView);
        state.nativeContentRoot = new WeakReference<>(root);
        state.nativeTopInsetPx = nativeTopInsetPx;
        state.topInsetPx = offsetInsetToStackHost(root, surfaceHost, nativeTopInsetPx);
        logViewAncestry("anchor_content_root", nativeContentRoot);
        Log.i("SMusicFP", "CONTENT_GEOMETRY chromeRoot=" + describeView(root)
            + " anchorContentRoot=" + describeView(nativeContentRoot)
            + " stackHost=" + describeView(surfaceHost)
            + " rootChildCount=" + root.getChildCount()
            + " anchorBranches=" + rootContentBranches.size()
            + " toolbarBottomPx=" + nativeTopInsetPx
            + " customSurfaceTopPx=" + state.topInsetPx
            + " artClearanceDp=14");

        findNativeTimeLabels(root, seek, state.nativeTimeLabels);
        for (WeakReference<TextView> labelRef : state.nativeTimeLabels) {
            TextView nativeTimeLabel = labelRef.get();
            if (nativeTimeLabel != null) hideNative(state, nativeTimeLabel);
        }

        try {
            if (!buildReplacementSurface(
                state, root, surfaceHost, anchors, backgroundContainer
            )) {
                Log.e("SMusicFP", "SURFACE_BUILD_RETURNED_FALSE; clear state and retry");
                clearState(state);
                retryResolve(controller, sceneHost, generation, attempt,
                    "buildReplacementSurface returned false");
                return;
            }
        } catch (Throwable error) {
            Log.e("SMusicFP", "SURFACE_BUILD_EXCEPTION; clear state", error);
            clearState(state);
            return;
        }

        Log.i("SMusicFP", "SURFACE_CREATED parent=" + describeView(surfaceHost)
            + " surface=" + describeView(state.surface)
            + " lp=" + describeLayoutParams(state.surface));

        // Keep all Samsung controls and the SeekBar in their original parents.
        // Hide only the original view objects; their ids, parents and listeners remain intact.
        hideNative(state, root.findViewById(QUEUE_ID));
        View nativeFavorite = root.findViewById(FAVORITE_ID);
        hideNative(state, nativeFavorite);
        hideNativeFavoriteAnimationLayers(state, root, nativeFavorite);
        hideNative(state, root.findViewById(ADD_PLAYLIST_ID));
        hideNative(state, root.findViewById(SHUFFLE_ID));
        hideNative(state, root.findViewById(PREVIOUS_ID));
        hideNative(state, root.findViewById(PLAY_PAUSE_ID));
        hideNative(state, root.findViewById(NEXT_ID));
        hideNative(state, root.findViewById(REPEAT_ID));
        hideNative(state, seek);
        hideNative(state, albumPager);
        hideNative(state, root.findViewById(ALBUM_TRANSITION_ID));
        suppressAllAlbumTransitionViews(state);
        hideNative(state, root.findViewById(NAVIGATION_BAR_BG_ID));
        hideNative(state, titleSource);
        hideNative(state, artistSource);
        ViewGroup lyricsSearchRoot = state.sceneHost.get();
        hideNativeLyricsTitleLabels(state,
            lyricsSearchRoot == null ? root : lyricsSearchRoot);

        boolean backgroundContainsRoot = backgroundContainer instanceof ViewGroup
            && isDescendant((ViewGroup) backgroundContainer, root);
        boolean backgroundInsideStack = backgroundContainer != null
            && isDescendant(surfaceHost, backgroundContainer);
        Log.i("SMusicFP", "STOCK_BACKGROUND_PRESERVED view="
            + describeView(backgroundContainer)
            + " parent=" + describeView(backgroundContainer == null
                || !(backgroundContainer.getParent() instanceof View)
                    ? null : (View) backgroundContainer.getParent())
            + " containsControllerRoot=" + backgroundContainsRoot
            + " insideStackHost=" + backgroundInsideStack
            + "; custom surface is inserted above its entire stack branch");
        for (WeakReference<TextView> timeLabel : state.nativeTimeLabels) {
            hideNative(state, timeLabel.get());
        }

        // The toolbar band is excluded by the surface's top inset. The surface is
        // inserted after the background/body branches but before later overlay siblings.
        // Do not call bringToFront(): native sheets and menu layers must retain their order.
        state.rootLayoutListener = (view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> {
                updateSurfaceStackGeometry(state);
                updateExpandedVisibility(state);
                layoutArtwork(state);
            };
        root.addOnLayoutChangeListener(state.rootLayoutListener);
        updateSurfaceStackGeometry(state);
        tintNativeToolbarIconsWhite(state, root, surfaceHost);
        updateExpandedVisibility(state);

        ViewGroup scene = state.sceneHost.get();
        if (scene != null) {
            state.sceneLayoutListener = () -> updateQueueLayerVisibility(state);
            ViewTreeObserver observer = scene.getViewTreeObserver();
            if (observer.isAlive()) observer.addOnGlobalLayoutListener(state.sceneLayoutListener);
        }
        updateQueueLayerVisibility(state);
        InlineLyricsExtension.setExternalLyricsTarget(root, state.lyricsText);
        refresh(state, true);
        // Samsung may populate the current ViewPager2 page just after scene attach.
        // Re-capture the exact current item while keeping the replacement surface visible.
        for (long delay : new long[] {80L, 190L, 360L}) {
            scheduleArtworkRefresh(state, state.trackGeneration, delay);
        }
        layoutArtwork(state);
        startTicker(state);

        Log.i("SMusicFP", "ATTACH_COMPLETE surface=" + describeView(state.surface)
            + " parent=" + describeView(surfaceHost)
            + " lyricsCard=" + describeView(state.lyricsCard)
            + " topInsetPx=" + state.topInsetPx);
    }

    private static String describeLayoutParams(View view) {
        if (view == null) return "null";
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null) return "null";
        String result = params.getClass().getName()
            + "(" + params.width + "x" + params.height + ")";
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            result += " margins=(" + margins.leftMargin + "," + margins.topMargin
                + "," + margins.rightMargin + "," + margins.bottomMargin + ")";
        }
        return result;
    }

    private static boolean buildReplacementSurface(
        PlayerState state, ViewGroup root, ViewGroup stackHost,
        ArrayList<View> anchors, View backgroundContainer
    ) {
        Log.i("SMusicFP", "SURFACE_BUILD_BEGIN root=" + describeView(root)
            + " stackHost=" + describeView(stackHost)
            + " background=" + describeView(backgroundContainer)
            + " topInsetPx=" + state.topInsetPx
            + " childCount=" + stackHost.getChildCount());
        Context context = root.getContext();
        FrameLayout surface = new FrameLayout(context);
        // Samsung applies ConstraintSet to controller_root during scene transitions.
        surface.setId(View.generateViewId());
        surface.setClipChildren(false);
        Log.i("SMusicFP", "SURFACE_NEW id=0x" + Integer.toHexString(surface.getId())
            + " generatedId=true");
        surface.setClipToPadding(false);
        surface.setBackgroundColor(Color.TRANSPARENT);
        surface.setClickable(false);
        surface.setElevation(0.0f);
        surface.setTranslationZ(0.0f);
        surface.setFocusable(false);
        state.surface = surface;

        // Full-height album-derived background is a sibling of the body surface.
        // It spans controller_root from y=0, below player_toolbar and above the OEM
        // background_container/background_view layers; it never receives touches.
        FrameLayout backdropLayer = new FrameLayout(context);
        // ConstraintSet transitions require every dynamically inserted child to
        // carry a stable generated id, even though this layer is visually inert.
        backdropLayer.setId(View.generateViewId());
        backdropLayer.setClipChildren(false);
        backdropLayer.setClipToPadding(false);
        // This is the actual full-screen paint surface: it is inserted above
        // background_container/background_view and immediately below player_toolbar.
        // Paint the palette gradient here, not only on ancestors behind OEM siblings.
        backdropLayer.setBackground(makeEdgeToEdgeBackdrop(
            state.artworkAccentColor, state.artworkMutedColor
        ));
        backdropLayer.setClickable(false);
        backdropLayer.setFocusable(false);
        backdropLayer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        View nativeBackgroundForZ = root.findViewById(BACKGROUND_VIEW_ID);
        backdropLayer.setElevation(nativeBackgroundForZ == null
            ? 0.0f : nativeBackgroundForZ.getElevation());
        backdropLayer.setTranslationZ(nativeBackgroundForZ == null
            ? 0.0f : nativeBackgroundForZ.getTranslationZ());
        state.backdropLayer = backdropLayer;

        ImageView backdrop = new ImageView(context);
        backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        backdrop.setClickable(false);
        backdrop.setFocusable(false);
        backdrop.setAlpha(0.42f);
        applyBlurEffectCompat(backdrop, dp(context, 54));
        state.backdropImage = backdrop;
        backdropLayer.addView(backdrop, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        View scrim = new View(context);
        scrim.setClickable(false);
        scrim.setFocusable(false);
        scrim.setBackground(makeBackdropScrim(
            state.artworkAccentColor, state.artworkMutedColor
        ));
        state.backdropScrim = scrim;
        backdropLayer.addView(scrim, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        AmbientGlowView ambient = new AmbientGlowView(context);
        ambient.setPalette(state.artworkAccentColor, state.artworkMutedColor);
        state.ambientGlow = ambient;
        backdropLayer.addView(ambient, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        surface.addView(scroll, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        // Top-align the content. The previous CENTER_VERTICAL gravity centered an
        // over-height column above the toolbar-inset viewport, cutting the rounded
        // top corners of the artwork. The 4dp column + 10dp card inset keeps exactly
        // 14dp of clean space below the toolbar; WRAP_CONTENT preserves scroll fallback.
        column.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        column.setClipChildren(false);
        column.setClipToPadding(false);
        column.setPadding(
            dp(context, 18),
            dp(context, 4),
            dp(context, 18),
            dp(context, 6)
        );
        scroll.addView(column, new ScrollView.LayoutParams(
            ScrollView.LayoutParams.MATCH_PARENT,
            ScrollView.LayoutParams.WRAP_CONTENT
        ));
        state.contentColumn = column;

        // A separate halo frame keeps the 28dp artwork corners clean while allowing
        // the dominant-color glow to extend beyond the clipped image surface.
        FrameLayout artworkFrame = new FrameLayout(context);
        artworkFrame.setClipChildren(false);
        artworkFrame.setClipToPadding(false);
        state.artworkFrame = artworkFrame;

        ArtworkGlowView artworkGlow = new ArtworkGlowView(context);
        artworkGlow.setColor(state.artworkAccentColor);
        state.artworkGlow = artworkGlow;
        artworkFrame.addView(artworkGlow, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        FrameLayout artworkCard = new FrameLayout(context);
        artworkCard.setClipChildren(true);
        artworkCard.setClipToOutline(true);
        artworkCard.setOutlineProvider(roundOutline(dp(context, 28)));
        artworkCard.setElevation(dp(context, 16));
        artworkCard.setBackgroundColor(Color.TRANSPARENT);
        state.artworkCard = artworkCard;

        // Landscape artwork uses a softly blurred fill behind a full-frame foreground;
        // the source image itself is FIT_CENTER and is never cropped.
        ImageView artBackdrop = new ImageView(context);
        artBackdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artBackdrop.setAdjustViewBounds(false);
        artBackdrop.setAlpha(0.58f);
        artBackdrop.setClickable(false);
        artBackdrop.setFocusable(false);
        applyBlurEffectCompat(artBackdrop, dp(context, 26));
        artworkCard.addView(artBackdrop, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        state.artworkBackdropImage = artBackdrop;

        ImageView art = new ImageView(context);
        art.setScaleType(ImageView.ScaleType.FIT_CENTER);
        art.setAdjustViewBounds(false);
        art.setBackgroundColor(Color.TRANSPARENT);
        art.setVisibility(View.INVISIBLE);
        art.setPadding(0, 0, 0, 0);
        artworkCard.addView(art, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        state.artworkImage = art;
        if (state.lastArtworkBitmap != null && !state.lastArtworkBitmap.isRecycled()) {
            artBackdrop.setImageBitmap(state.lastArtworkBitmap);
            art.setImageBitmap(state.lastArtworkBitmap);
            art.setVisibility(View.VISIBLE);
        } else if (state.artworkMissing) {
            artBackdrop.setBackground(makeNeutralArtworkBackground());
            art.setImageDrawable(new MusicNotePlaceholderDrawable());
            art.setVisibility(View.VISIBLE);
            artworkCard.setBackground(makeNeutralArtworkBackground());
            backdrop.setBackground(makeNeutralArtworkBackground());
        }

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.CENTER
        );
        // 4dp column top padding + 10dp card clearance = 14dp below toolbar.
        // Keep horizontal halo room and a smaller bottom margin for the larger cover.
        cardParams.setMargins(dp(context, 12), dp(context, 10),
            dp(context, 12), dp(context, 4));
        artworkFrame.addView(artworkCard, cardParams);
        column.addView(artworkFrame, new LinearLayout.LayoutParams(
            dp(context, 324), dp(context, 314)
        ));

        // Bidi-aware centered title and artist.
        TextView title = new TextView(context);
        title.setGravity(Gravity.CENTER);
        title.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        title.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        title.setTextColor(Color.WHITE);
        title.setTextSize(20.0f);
        title.setTypeface(android.graphics.Typeface.create(
            "sans-serif-medium", android.graphics.Typeface.NORMAL
        ));
        title.setSingleLine(true);
        title.setMaxLines(1);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 30)
        );
        titleParams.topMargin = dp(context, 10);
        column.addView(title, titleParams);
        state.title = title;

        TextView artist = new TextView(context);
        artist.setGravity(Gravity.CENTER);
        artist.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        artist.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        artist.setTextColor(Color.argb(194, 242, 245, 250));
        artist.setTextSize(14.5f);
        artist.setSingleLine(true);
        artist.setMaxLines(1);
        artist.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams artistParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 23)
        );
        artistParams.topMargin = dp(context, 2);
        artistParams.bottomMargin = dp(context, 16);
        column.addView(artist, artistParams);
        state.artist = artist;

        // Frosted capsule with floating badge and three synchronized lines.
        FrameLayout lyricsCard = new FrameLayout(context);
        lyricsCard.setClipChildren(false);
        lyricsCard.setClipToPadding(false);
        lyricsCard.setBackground(liquidGlassBackground(
            context, dp(context, 46), state.artworkAccentColor
        ));
        lyricsCard.setElevation(dp(context, 4));
        state.lyricsCard = lyricsCard;

        TextView lyricsText = new AnimatedLyricsTextView(context);
        lyricsText.setGravity(Gravity.CENTER);
        lyricsText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        lyricsText.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        lyricsText.setTextColor(Color.WHITE);
        lyricsText.setTextSize(14.2f);
        lyricsText.setLineSpacing(dp(context, 3), 1.0f);
        lyricsText.setMaxLines(3);
        lyricsText.setMinLines(3);
        lyricsText.setPadding(dp(context, 18), dp(context, 11),
            dp(context, 18), dp(context, 8));
        lyricsText.setClickable(true);
        lyricsText.setFocusable(true);
        lyricsText.setContentDescription("Open full synchronized lyrics");
        lyricsText.setOnClickListener(v ->
            InlineLyricsExtension.openFullLyricsFromCustomPlayer()
        );
        lyricsText.setVerticalFadingEdgeEnabled(true);
        lyricsText.setFadingEdgeLength(dp(context, 12));
        lyricsCard.addView(lyricsText, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        state.lyricsText = lyricsText;

        TextView badge = new TextView(context);
        badge.setText("LYRICS");
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(10.5f);
        badge.setTypeface(android.graphics.Typeface.create(
            "sans-serif-medium", android.graphics.Typeface.NORMAL
        ));
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(context, 11), dp(context, 2), dp(context, 11), dp(context, 2));
        badge.setBackground(glassBackground(
            Color.argb(190, 43, 58, 74),
            Color.argb(92, 245, 250, 255),
            dp(context, 18)
        ));
        badge.setElevation(dp(context, 5));
        FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 23),
            Gravity.TOP | Gravity.CENTER_HORIZONTAL
        );
        badgeParams.topMargin = -dp(context, 11);
        lyricsCard.addView(badge, badgeParams);
        LinearLayout.LayoutParams lyricsParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 86)
        );
        lyricsParams.bottomMargin = dp(context, 12);
        column.addView(lyricsCard, lyricsParams);

        // Four independent quick-action mirrors forward to the corresponding OEM actions.
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        actions.setClipChildren(false);
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 50)
        );
        actionParams.bottomMargin = dp(context, 8);
        column.addView(actions, actionParams);

        View queueButton = root.findViewById(QUEUE_ID);
        View favoriteButton = root.findViewById(FAVORITE_ID);
        View addPlaylistButton = root.findViewById(ADD_PLAYLIST_ID);
        addNativeButton(state, actions, queueButton, 48, Color.WHITE, false);
        addNativeButton(state, actions, favoriteButton, 48, Color.rgb(245, 104, 119), false);
        addNativeButton(state, actions, addPlaylistButton, 48, Color.WHITE, false);
        addNativeButton(state, actions, root.findViewById(REPEAT_ID), 48,
            Color.WHITE, false);

        // The OEM SeekBar and its listener stay untouched; a styled mirror forwards user scrubs.
        LinearLayout seekColumn = new LinearLayout(context);
        seekColumn.setOrientation(LinearLayout.VERTICAL);
        seekColumn.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams seekColumnParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 52)
        );
        seekColumnParams.bottomMargin = dp(context, 8);
        column.addView(seekColumn, seekColumnParams);

        createMirrorSeekBar(state, seekColumn);
        if (state.nativeSeekBar == null || state.nativeSeekBar.getParent() == null
            || state.mirrorSeekBar == null) {
            Log.w(TAG, "Replacement skipped: OEM SeekBar or its independent mirror is unavailable");
            return false;
        }

        LinearLayout timeRow = new LinearLayout(context);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        seekColumn.addView(timeRow, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 18)
        ));
        state.elapsedText = makeTimeLabel(context, Gravity.START);
        state.durationText = makeTimeLabel(context, Gravity.END);
        timeRow.addView(state.elapsedText, new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.MATCH_PARENT, 1.0f));
        timeRow.addView(state.durationText, new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.MATCH_PARENT, 1.0f));

        // Frosted dock mirrors Samsung's real transport controls and forwards each click.
        FrameLayout dock = new FrameLayout(context);
        dock.setClipChildren(false);
        dock.setClipToPadding(false);
        // Keep the outline for elevation, but never clip the primary circular control to it.
        dock.setClipToOutline(false);
        dock.setOutlineProvider(roundOutline(dp(context, 38)));
        dock.setBackground(liquidGlassBackground(
            context, dp(context, 38), state.artworkAccentColor
        ));
        dock.setElevation(dp(context, 8));
        state.transportDock = dock;
        LinearLayout transport = new LinearLayout(context);
        transport.setOrientation(LinearLayout.HORIZONTAL);
        transport.setGravity(Gravity.CENTER);
        transport.setClipChildren(false);
        transport.setClipToPadding(false);
        transport.setPadding(dp(context, 7), dp(context, 1), dp(context, 7), dp(context, 1));
        dock.addView(transport, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        LinearLayout.LayoutParams dockParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 70)
        );
        dockParams.topMargin = dp(context, 2);
        column.addView(dock, dockParams);

        addNativeButton(state, transport, root.findViewById(SHUFFLE_ID), 46,
            Color.WHITE, false);
        addNativeButton(state, transport, root.findViewById(PREVIOUS_ID), 46,
            Color.WHITE, false);
        addNativeButton(state, transport, root.findViewById(PLAY_PAUSE_ID), 58,
            Color.rgb(24, 35, 50), true);
        addNativeButton(state, transport, root.findViewById(NEXT_ID), 46,
            Color.WHITE, false);
        addNativeButton(state, transport, queueButton, 46, Color.WHITE, false);

        state.lyricsCard.setVisibility(View.INVISIBLE);

        // A full-size surface is required; any unresolved params abort before
        // OEM views are hidden so the stock player remains recoverable.
        View toolbar = root.findViewById(PLAYER_TOOLBAR_ID);
        View nativeBackgroundView = root.findViewById(BACKGROUND_VIEW_ID);
        int backdropIndex = findBackdropInsertionIndex(
            stackHost, toolbar, backgroundContainer, nativeBackgroundView
        );
        ViewGroup.LayoutParams backdropParams =
            createSurfaceLayoutParams(context, stackHost, 0);
        if (backdropIndex < 0 || backdropParams == null) {
            Log.e(TAG, "BACKDROP_LAYER_ABORT no safe slot for shared toolbar background"
                + " host=" + describeView(stackHost)
                + " toolbar=" + describeView(toolbar)
                + " backgroundView=" + describeView(nativeBackgroundView));
            return false;
        }
        if (backdropParams instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins =
                (ViewGroup.MarginLayoutParams) backdropParams;
            margins.topMargin = 0;
            margins.bottomMargin = 0;
        }
        FrameLayout.LayoutParams surfaceBackdropParams = backdropParams
            instanceof FrameLayout.LayoutParams
                ? (FrameLayout.LayoutParams) backdropParams : null;
        if (surfaceBackdropParams != null) {
            surfaceBackdropParams.gravity = Gravity.TOP | Gravity.START;
        }

        ViewGroup.LayoutParams surfaceParams =
            createSurfaceLayoutParams(context, stackHost, state.topInsetPx);
        if (surfaceParams == null) {
            Log.e("SMusicFP", "SURFACE_ADD_ABORT layoutParams=null parent="
                + describeView(stackHost));
            return false;
        }
        surface.setVisibility(View.VISIBLE);
        surface.setAlpha(1.0f);
        surface.addOnLayoutChangeListener((view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> {
                if (right - left > 0 && bottom - top > 0
                    && (right - left != oldRight - oldLeft
                        || bottom - top != oldBottom - oldTop)) {
                    Log.i("SMusicFP", "SURFACE_MEASURED width=" + (right - left)
                        + " height=" + (bottom - top)
                        + " visibility=" + view.getVisibility()
                        + " parent=" + describeView((View) view.getParent()));
                }
            });
        // Add the non-interactive background at the actual shared parent's origin.
        // Child order is after the OEM background layers and immediately before the
        // Toolbar branch, keeping icons/menu hit targets above our visual-only layer.
        try {
            stackHost.addView(backdropLayer, backdropIndex, backdropParams);
        } catch (Throwable addError) {
            Log.e(TAG, "BACKDROP_LAYER_ADD_FAILED host=" + describeView(stackHost), addError);
            return false;
        }
        if (backdropLayer.getParent() != stackHost) {
            Log.e(TAG, "BACKDROP_LAYER_ADD_FAILED actualParent="
                + describeView((View) backdropLayer.getParent())
                + " intendedParent=" + describeView(stackHost));
            return false;
        }
        int attachedBackdropIndex = stackHost.indexOfChild(backdropLayer);
        View attachedToolbarBranch = directChildUnder(stackHost, toolbar);
        View attachedBackgroundBranch = directChildUnder(stackHost, nativeBackgroundView);
        int attachedToolbarIndex = attachedToolbarBranch == null ? -1
            : stackHost.indexOfChild(attachedToolbarBranch);
        int attachedBackgroundIndex = attachedBackgroundBranch == null ? -1
            : stackHost.indexOfChild(attachedBackgroundBranch);
        boolean backdropIsBetweenChromeLayers = attachedBackgroundIndex >= 0
            && attachedToolbarIndex > attachedBackdropIndex
            && attachedBackdropIndex > attachedBackgroundIndex;
        Log.i(TAG, "BACKDROP_LAYER_ATTACHED parent=" + describeView(stackHost)
            + " layer=" + describeView(backdropLayer)
            + " generatedId=true"
            + " index=" + attachedBackdropIndex
            + " lp=" + describeLayoutParams(backdropLayer)
            + " backgroundViewIndex=" + attachedBackgroundIndex
            + " toolbarIndex=" + attachedToolbarIndex
            + " behindToolbar=" + (attachedToolbarIndex > attachedBackdropIndex)
            + " aboveOEMBackground=" + (attachedBackdropIndex > attachedBackgroundIndex)
            + " z(background,layer,toolbar)="
                + (nativeBackgroundView == null ? -1.0f : nativeBackgroundView.getZ())
                + "," + backdropLayer.getZ() + ","
                + (toolbar == null ? -1.0f : toolbar.getZ())
            + " toolbar=" + describeView(toolbar)
            + " toolbarParent=" + describeView(
                toolbar == null || !(toolbar.getParent() instanceof View)
                    ? null : (View) toolbar.getParent()));
        if (!backdropIsBetweenChromeLayers) {
            Log.e(TAG, "BACKDROP_LAYER_ORDER_VERIFY_FAILED; top band may remain covered");
        }
        backdropLayer.post(() -> {
            int[] layerLocation = new int[2];
            int[] hostLocation = new int[2];
            backdropLayer.getLocationInWindow(layerLocation);
            stackHost.getLocationInWindow(hostLocation);
            Log.i(TAG, "BACKDROP_LAYER_GEOMETRY layerXY=" + layerLocation[0] + ","
                + layerLocation[1] + " hostXY=" + hostLocation[0] + "," + hostLocation[1]
                + " layerSize=" + backdropLayer.getWidth() + "x" + backdropLayer.getHeight()
                + " hostSize=" + stackHost.getWidth() + "x" + stackHost.getHeight()
                + " startsAtParentOrigin="
                + (layerLocation[0] == hostLocation[0] && layerLocation[1] == hostLocation[1])
                + " fillsHost="
                + (backdropLayer.getWidth() == stackHost.getWidth()
                    && backdropLayer.getHeight() >= stackHost.getHeight() - dp(context, 8)));
        });

        int insertionIndex = findSurfaceInsertionIndex(
            stackHost, anchors, backgroundContainer
        );
        float bodyLayerZ = findBodyLayerZ(stackHost, anchors, backgroundContainer);
        surface.setElevation(bodyLayerZ);
        surface.setTranslationZ(0.0f);
        Log.i("SMusicFP", "SURFACE_STACK_PLACEMENT host=" + describeView(stackHost)
            + " background=" + describeView(backgroundContainer)
            + " insertionIndex=" + insertionIndex
            + " baseBodyZ=" + bodyLayerZ
            + " childrenBefore=" + stackHost.getChildCount()
            + " higherSiblingsPreserved=" + Math.max(0,
                stackHost.getChildCount() - insertionIndex));
        Log.i("SMusicFP", "SURFACE_ADD_REQUEST parent=" + describeView(stackHost)
            + " paramsClass=" + surfaceParams.getClass().getName()
            + " params=" + surfaceParams.width + "x" + surfaceParams.height
            + " topInsetPx=" + state.topInsetPx
            + " requestedVisibility=" + surface.getVisibility());
        try {
            // Place the custom surface above both the native body branch and the
            // Samsung background branch, but before existing overlay/menu siblings.
            // New PopupWindow/dialog roots remain above the activity content naturally.
            stackHost.addView(surface, insertionIndex, surfaceParams);
        } catch (Throwable addError) {
            Log.e("SMusicFP", "SURFACE_ADD_EXCEPTION parent="
                + describeView(stackHost) + " params=" + describeLayoutParams(surface),
                addError);
            throw addError;
        }
        if (surface.getParent() != stackHost) {
            Log.e("SMusicFP", "SURFACE_ADD_FAILED actualParent="
                + describeView((View) surface.getParent())
                + " intendedParent=" + describeView(stackHost));
            return false;
        }
        Log.i("SMusicFP", "SURFACE_ADD_OK parentChildCount=" + stackHost.getChildCount()
            + " childIndex=" + stackHost.indexOfChild(surface)
            + " surface=" + describeView(surface)
            + " lp=" + describeLayoutParams(surface));
        logDirectChildOrder("shared_chrome_parent_after_attach", stackHost);
        surface.post(() -> Log.i("SMusicFP", "SURFACE_POST_LAYOUT surface="
            + describeView(surface) + " lp=" + describeLayoutParams(surface)
            + " parent=" + describeView(stackHost)));
        return true;
    }

    private static final class AnimatedLyricsTextView extends TextView {
        AnimatedLyricsTextView(Context context) {
            super(context);
        }

        @Override
        public void setText(CharSequence text, BufferType type) {
            boolean changed = getText() != null
                && !android.text.TextUtils.equals(getText(), text)
                && getWidth() > 0 && isShown();
            if (changed) {
                animate().cancel();
                setTranslationY(dp(getContext(), 5));
                setAlpha(0.54f);
            }
            super.setText(text, type);
            if (changed) {
                animate()
                    .translationY(0.0f)
                    .alpha(1.0f)
                    .setDuration(190L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            }
        }
    }


    private static void tintNativeToolbarIconsWhite(
        PlayerState state, ViewGroup root, ViewGroup contentRoot
    ) {
        if (state == null || root == null || contentRoot == null) return;
        int[] rootLocation = new int[2];
        root.getLocationInWindow(rootLocation);
        int limit = Math.max(dp(root.getContext(), 76),
            Math.min(dp(root.getContext(), 136), state.topInsetPx + dp(root.getContext(), 20)));
        ArrayList<ImageView> icons = new ArrayList<>();
        collectToolbarIconImages(root, root, rootLocation[1], limit, icons);
        for (ImageView icon : icons) {
            boolean recorded = false;
            for (ToolbarTintRecord item : state.toolbarTintRecords) {
                if (item.view == icon) {
                    recorded = true;
                    break;
                }
            }
            if (!recorded) state.toolbarTintRecords.add(new ToolbarTintRecord(icon));
            icon.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            icon.setAlpha(1.0f);
            View owner = findNativeClickTarget(icon, root);
            Log.i("SMusicFP", "TOOLBAR_ICON_WHITE icon=" + describeView(icon)
                + " actionOwner=" + describeView(owner)
                + " clickHandler=" + (owner != null && owner.hasOnClickListeners())
                + " touchHandler=" + hasOnTouchListener(owner));
        }
        Log.i("SMusicFP", "TOOLBAR_TINT_COMPLETE icons=" + icons.size()
            + " toolbarBandHeight=" + limit);
    }

    private static void collectToolbarIconImages(
        View view, ViewGroup root, int rootWindowY, int toolbarBandHeight,
        ArrayList<ImageView> output
    ) {
        if (view == null) return;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            int[] location = new int[2];
            image.getLocationInWindow(location);
            int relativeTop = location[1] - rootWindowY;
            int width = image.getWidth();
            int height = image.getHeight();
            if (image.getVisibility() == View.VISIBLE && image.getDrawable() != null
                && width > 0 && height > 0
                && relativeTop >= -dp(root.getContext(), 8)
                && relativeTop <= toolbarBandHeight
                && height <= dp(root.getContext(), 64)
                && width <= dp(root.getContext(), 64)) {
                output.add(image);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectToolbarIconImages(group.getChildAt(i), root, rootWindowY,
                    toolbarBandHeight, output);
            }
        }
    }

    private static void addNativeButton(
        PlayerState state, LinearLayout row, View nativeView, int requestedSizeDp
    ) {
        addNativeButton(state, row, nativeView, requestedSizeDp, Color.WHITE, false);
    }

    /**
     * Independent visual proxy: artwork is read from the exact OEM view id, while
     * click execution is sent to the nearest native View that actually owns the
     * Samsung click listener. performClick() does not bubble from a child to parent.
     */
    private static void addNativeButton(
        PlayerState state, LinearLayout row, View nativeView, int requestedSizeDp,
        int tintColor, boolean primary
    ) {
        if (nativeView == null || nativeView.getParent() == null) {
            throw new IllegalStateException("Required Samsung native button is unavailable");
        }
        ViewGroup root = state.root.get();
        View clickTarget = findNativeClickTarget(nativeView, root);
        if (clickTarget == null) clickTarget = nativeView;

        Context context = row.getContext();
        FrameLayout slot = new FrameLayout(context);
        slot.setClipChildren(false);
        slot.setClipToPadding(false);
        slot.setClipToOutline(false);
        slot.setClickable(true);
        slot.setFocusable(true);
        CharSequence description = nativeView.getContentDescription();
        slot.setContentDescription(description == null
            ? actionDescription(nativeView.getId()) : description);
        if (primary) {
            GradientDrawable disc = new GradientDrawable();
            disc.setShape(GradientDrawable.OVAL);
            disc.setColor(Color.WHITE);
            disc.setStroke(dp(context, 1), Color.argb(120, 255, 255, 255));
            slot.setBackground(disc);
            slot.setElevation(dp(context, 6));
            SoftCircleGlowView playGlow = new SoftCircleGlowView(context);
            FrameLayout.LayoutParams glowParams = new FrameLayout.LayoutParams(
                dp(context, 78), dp(context, 78), Gravity.CENTER
            );
            slot.addView(playGlow, glowParams);
        }
        LinearLayout.LayoutParams slotParams = primary
            ? new LinearLayout.LayoutParams(
                dp(context, requestedSizeDp), dp(context, requestedSizeDp)
            )
            : new LinearLayout.LayoutParams(
                0, dp(context, requestedSizeDp), 1.0f
            );
        row.addView(slot, slotParams);

        boolean playPause = nativeView.getId() == PLAY_PAUSE_ID;
        boolean favorite = nativeView.getId() == FAVORITE_ID;
        NativeActionMirror mirror = new NativeActionMirror(
            context, state, nativeView, clickTarget, tintColor, primary, playPause, favorite
        );
        state.actionMirrors.add(mirror);
        slot.addView(mirror, new FrameLayout.LayoutParams(
            dp(context, primary ? 46 : 32),
            dp(context, primary ? 46 : 32),
            Gravity.CENTER
        ));
        mirror.syncFromNative(true);

        View initialClickTarget = clickTarget;
        slot.setOnClickListener(v -> {
            // Resolve again at click time because Samsung may install the action
            // listener after the Full Player transition finishes.
            View liveClickTarget = findNativeClickTarget(nativeView, state.root.get());
            if (liveClickTarget == null) liveClickTarget = initialClickTarget;
            boolean clicked = performNativeAction(state, nativeView, liveClickTarget);
            Log.i("SMusicFP", "NATIVE_ACTION_CLICK id=0x"
                + Integer.toHexString(nativeView.getId())
                + " source=" + describeView(nativeView)
                + " initialOwner=" + describeView(initialClickTarget)
                + " liveOwner=" + describeView(liveClickTarget)
                + " result=" + clicked);
            if (playPause && clicked) {
                state.isPlaying = !Boolean.TRUE.equals(state.isPlaying);
                state.playbackStateKnown = true;
            }
            if (favorite && clicked) {
                boolean nextFavorite = !Boolean.TRUE.equals(state.isFavorite);
                state.isFavorite = nextFavorite;
                state.favoriteOverridePending = true;
                state.favoriteOverrideValue = nextFavorite;
                state.favoriteOverrideUntilUptimeMs = SystemClock.uptimeMillis() + 2200L;
                if (nextFavorite) mirror.startHeartBurst();
                Log.i("SMusicFP", "FAVORITE_TOGGLE optimistic=" + nextFavorite
                    + " nativeOwner=" + describeView(liveClickTarget));
            }
            mirror.syncFromNative(true);
            MAIN.postDelayed(() -> mirror.syncFromNative(true), 120L);
            MAIN.postDelayed(() -> mirror.syncFromNative(true), 360L);
        });
    }

    private static View findNativeClickTarget(View source, ViewGroup root) {
        if (source == null) return null;
        if (source.hasOnClickListeners()) return source;
        if (hasOnTouchListener(source)) return source;

        // Some resource ids identify the button container, while Samsung attaches
        // the action listener to the nested ImageButton/ImageView below that id.
        View descendant = findDescendantActionHandler(source);
        if (descendant != null) return descendant;

        View current = source;
        View touchCandidate = null;
        while (current != null) {
            if (current.hasOnClickListeners()) return current;
            if (touchCandidate == null && hasOnTouchListener(current)) {
                touchCandidate = current;
            }
            if (current == root) break;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        if (touchCandidate != null) return touchCandidate;

        current = source;
        while (current != null) {
            if (current.isClickable()) return current;
            if (current == root) break;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return source;
    }

    private static View findDescendantActionHandler(View source) {
        if (!(source instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) source;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.hasOnClickListeners() || hasOnTouchListener(child)) return child;
            View nested = findDescendantActionHandler(child);
            if (nested != null) return nested;
        }
        return null;
    }

    private static boolean hasOnTouchListener(View view) {
        if (view == null) return false;
        try {
            Field listenerInfoField = View.class.getDeclaredField("mListenerInfo");
            listenerInfoField.setAccessible(true);
            Object listenerInfo = listenerInfoField.get(view);
            if (listenerInfo == null) return false;
            Field touchField = listenerInfo.getClass().getDeclaredField("mOnTouchListener");
            touchField.setAccessible(true);
            return touchField.get(listenerInfo) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean performNativeAction(
        PlayerState state, View originalView, View clickTarget
    ) {
        if (originalView == null || clickTarget == null
            || !originalView.isEnabled() || !clickTarget.isEnabled()) {
            return false;
        }
        int originalVisibility = originalView.getVisibility();
        float originalAlpha = originalView.getAlpha();
        int ownerVisibility = clickTarget.getVisibility();
        float ownerAlpha = clickTarget.getAlpha();
        if (originalVisibility != View.VISIBLE) {
            originalView.setVisibility(View.VISIBLE);
            originalView.setAlpha(1.0f);
        }
        if (clickTarget != originalView && ownerVisibility != View.VISIBLE) {
            clickTarget.setVisibility(View.VISIBLE);
            clickTarget.setAlpha(1.0f);
        }
        boolean clicked = false;
        try {
            clicked = clickTarget.performClick();
            if (!clicked) {
                // Some Samsung controls are wired through an OnTouchListener rather than
                // an OnClickListener. Dispatch a real down/up pair to that exact owner.
                clicked = dispatchNativeClickTouch(clickTarget);
            }
        } catch (RuntimeException error) {
            Log.e("SMusicFP", "NATIVE_ACTION_DISPATCH_FAILED source="
                + describeView(originalView) + " owner=" + describeView(clickTarget), error);
        } finally {
            if (originalVisibility != View.VISIBLE) {
                originalView.setAlpha(originalAlpha);
                originalView.setVisibility(originalVisibility);
            }
            if (clickTarget != originalView && ownerVisibility != View.VISIBLE) {
                clickTarget.setAlpha(ownerAlpha);
                clickTarget.setVisibility(ownerVisibility);
            }
        }
        return clicked;
    }

    private static boolean dispatchNativeClickTouch(View target) {
        if (target == null || !target.isEnabled()
            || (!target.isClickable() && !hasOnTouchListener(target))) return false;
        int oldVisibility = target.getVisibility();
        if (oldVisibility != View.VISIBLE) target.setVisibility(View.VISIBLE);
        long downTime = SystemClock.uptimeMillis();
        float x = Math.max(1.0f, target.getWidth() / 2.0f);
        float y = Math.max(1.0f, target.getHeight() / 2.0f);
        boolean downHandled = false;
        try {
            downHandled = dispatchNativeTouchEvent(target, MotionEvent.ACTION_DOWN,
                downTime, SystemClock.uptimeMillis(), x, y);
            dispatchNativeTouchEvent(target, MotionEvent.ACTION_UP,
                downTime, SystemClock.uptimeMillis(), x, y);
            return downHandled;
        } finally {
            if (oldVisibility != View.VISIBLE) target.setVisibility(oldVisibility);
        }
    }

    private static boolean dispatchNativeTouchEvent(
        View target, int action, long downTime, long eventTime, float x, float y
    ) {
        MotionEvent event = MotionEvent.obtain(
            downTime, eventTime, action, x, y, 0
        );
        try {
            return target.dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    private static String actionDescription(int id) {
        if (id == QUEUE_ID) return "Queue";
        if (id == FAVORITE_ID) return "Favorite";
        if (id == ADD_PLAYLIST_ID) return "Add to playlist";
        if (id == SHUFFLE_ID) return "Shuffle";
        if (id == PREVIOUS_ID) return "Previous";
        if (id == PLAY_PAUSE_ID) return "Play or pause";
        if (id == NEXT_ID) return "Next";
        if (id == REPEAT_ID) return "Repeat";
        return "Playback action";
    }

    private static final class NativeActionMirror extends View {
        private final PlayerState state;
        private final View iconTarget;
        private final View clickTarget;
        private final int tintColor;
        private final boolean primary;
        private final boolean playPause;
        private final boolean favorite;
        private final int actionId;
        private long heartBurstStartUptimeMs;
        private final Paint heartPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.FILTER_BITMAP_FLAG);
        private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint discPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap snapshot;
        private int lastSignature = Integer.MIN_VALUE;
        private ImageView iconImage;

        NativeActionMirror(
            Context context, PlayerState state, View iconTarget, View clickTarget,
            int tintColor, boolean primary, boolean playPause, boolean favorite
        ) {
            super(context);
            this.state = state;
            this.iconTarget = iconTarget;
            this.clickTarget = clickTarget;
            this.tintColor = tintColor;
            this.primary = primary;
            this.playPause = playPause;
            this.favorite = favorite;
            this.actionId = iconTarget == null ? View.NO_ID : iconTarget.getId();
            iconImage = findActionIconImage(iconTarget);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void syncFromNative(boolean force) {
            if (iconTarget == null || clickTarget == null) return;
            int signature = nativeViewSignature(iconTarget)
                + 31 * nativeViewSignature(clickTarget);
            if (force || snapshot == null || signature != lastSignature) {
                if (!playPause && !favorite) captureNativeIcon();
                lastSignature = signature;
            }
            setEnabled(iconTarget.isEnabled() && clickTarget.isEnabled());
            setSelected(iconTarget.isSelected() || clickTarget.isSelected());
            setActivated(iconTarget.isActivated() || clickTarget.isActivated());
            setAlpha(isEnabled() ? 1.0f : 0.42f);
            if (favorite && state.isFavorite == null) state.isFavorite = Boolean.FALSE;
            if (playPause && !state.playbackStateKnown) {
                Boolean inferred = readIsPlayingFromView(iconTarget);
                if (inferred != null) state.isPlaying = inferred;
            }
            invalidate();
        }

        private void captureNativeIcon() {
            Bitmap next = null;
            if (iconImage == null) iconImage = findActionIconImage(iconTarget);
            if (iconImage != null && iconImage.getDrawable() != null) {
                next = snapshotActionDrawable(iconImage);
            }
            if (next == null) {
                int width = Math.max(1, iconTarget.getWidth());
                int height = Math.max(1, iconTarget.getHeight());
                try {
                    next = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                    iconTarget.draw(new Canvas(next));
                    next = cropTransparentBounds(next);
                } catch (RuntimeException error) {
                    if (next != null && !next.isRecycled()) next.recycle();
                    Log.e("SMusicFP", "ACTION_MIRROR_DRAW_FAILED target="
                        + describeView(iconTarget), error);
                    return;
                }
            }
            if (snapshot != null && !snapshot.isRecycled()) snapshot.recycle();
            snapshot = next;
        }

        void startHeartBurst() {
            heartBurstStartUptimeMs = SystemClock.uptimeMillis();
            invalidate();
        }

        void release() {
            if (snapshot != null && !snapshot.isRecycled()) snapshot.recycle();
            snapshot = null;
            heartBurstStartUptimeMs = 0L;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2.0f;
            float cy = getHeight() / 2.0f;
            if (primary) {
                discPaint.setColor(Color.WHITE);
                discPaint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy,
                    Math.min(getWidth(), getHeight()) / 2.0f - dp(getContext(), 1), discPaint);
            }
            if (playPause) {
                drawPlaybackGlyph(canvas, getContext(), cx, cy,
                    Boolean.TRUE.equals(state.isPlaying),
                    tintColor, primary ? 32.0f : 24.0f);
                return;
            }
            if (favorite) {
                drawFavoriteHeart(canvas, getContext(), cx, cy,
                    Boolean.TRUE.equals(state.isFavorite), tintColor);
                if (drawHeartBurst(canvas, getContext(), cx, cy, heartBurstStartUptimeMs)) {
                    postInvalidateDelayed(28L);
                }
                return;
            }
            if (actionId == PREVIOUS_ID || actionId == NEXT_ID) {
                drawSkipTrackGlyph(canvas, getContext(), cx, cy,
                    actionId == PREVIOUS_ID, tintColor);
                return;
            }
            if (snapshot == null || snapshot.isRecycled()) return;
            float maxWidth = dp(getContext(), primary ? 30 : 24);
            float maxHeight = dp(getContext(), primary ? 30 : 24);
            float scale = Math.min(maxWidth / snapshot.getWidth(),
                maxHeight / snapshot.getHeight());
            float drawWidth = snapshot.getWidth() * scale;
            float drawHeight = snapshot.getHeight() * scale;
            RectF destination = new RectF(cx - drawWidth / 2.0f,
                cy - drawHeight / 2.0f, cx + drawWidth / 2.0f, cy + drawHeight / 2.0f);
            bitmapPaint.setColorFilter(new PorterDuffColorFilter(
                tintColor, PorterDuff.Mode.SRC_IN
            ));
            canvas.drawBitmap(snapshot, null, destination, bitmapPaint);
            bitmapPaint.setColorFilter(null);
        }
    }

    private static void drawFavoriteHeart(
        Canvas canvas, Context context, float cx, float cy, boolean filled, int outlineColor
    ) {
        float size = dp(context, 24);
        Path heart = createHeartPath(cx, cy, size);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(filled ? Color.rgb(255, 77, 109) : Color.WHITE);
        paint.setStyle(filled ? Paint.Style.FILL : Paint.Style.STROKE);
        paint.setStrokeWidth(dp(context, 1.9f));
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawPath(heart, paint);
    }

    private static boolean drawHeartBurst(
        Canvas canvas, Context context, float cx, float cy, long startedAt
    ) {
        if (startedAt <= 0L) return false;
        long elapsed = SystemClock.uptimeMillis() - startedAt;
        final long duration = 1120L;
        if (elapsed < 0L || elapsed >= duration) return false;
        float progress = elapsed / (float) duration;
        int coral = Color.rgb(255, 77, 109);
        Paint particle = new Paint(Paint.ANTI_ALIAS_FLAG);
        particle.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            float phase = i / 4.0f;
            float drift = (phase - 0.5f) * dp(context, 34)
                + (float) Math.sin(progress * Math.PI * 2.1 + i * 0.8f) * dp(context, 5);
            float rise = dp(context, 12 + progress * (48 + (i % 2) * 10));
            float particleSize = dp(context, 8.0f + (i % 2) * 1.8f)
                * (1.0f - progress * 0.18f);
            int alpha = Math.max(0, Math.round(238.0f
                * (float) Math.pow(1.0f - progress, 1.12f)));
            particle.setColor(Color.argb(alpha,
                Color.red(coral), Color.green(coral), Color.blue(coral)));
            canvas.save();
            canvas.translate(cx + drift, cy - rise);
            canvas.rotate((phase - 0.5f) * 18.0f);
            canvas.scale(particleSize / dp(context, 9), particleSize / dp(context, 9));
            canvas.drawPath(createHeartPath(0.0f, 0.0f, dp(context, 9)), particle);
            canvas.restore();
        }
        return true;
    }

    private static Path createHeartPath(float cx, float cy, float size) {
        // Symmetric rounded Material-style heart with a softly tapered lower point.
        Path path = new Path();
        path.moveTo(cx, cy + size * 0.43f);
        path.cubicTo(
            cx - size * 0.14f, cy + size * 0.30f,
            cx - size * 0.50f, cy + size * 0.02f,
            cx - size * 0.50f, cy - size * 0.23f
        );
        path.cubicTo(
            cx - size * 0.50f, cy - size * 0.48f,
            cx - size * 0.20f, cy - size * 0.58f,
            cx, cy - size * 0.34f
        );
        path.cubicTo(
            cx + size * 0.20f, cy - size * 0.58f,
            cx + size * 0.50f, cy - size * 0.48f,
            cx + size * 0.50f, cy - size * 0.23f
        );
        path.cubicTo(
            cx + size * 0.50f, cy + size * 0.02f,
            cx + size * 0.14f, cy + size * 0.30f,
            cx, cy + size * 0.43f
        );
        path.close();
        return path;
    }

    private static void drawRoundedTriangle(
        Canvas canvas, Paint paint,
        float x1, float y1, float x2, float y2, float x3, float y3,
        float requestedRadius
    ) {
        float[][] points = new float[][] {{x1, y1}, {x2, y2}, {x3, y3}};
        float[][] incoming = new float[3][2];
        float[][] outgoing = new float[3][2];
        for (int i = 0; i < 3; i++) {
            float[] current = points[i];
            float[] previous = points[(i + 2) % 3];
            float[] next = points[(i + 1) % 3];
            float prevDx = previous[0] - current[0];
            float prevDy = previous[1] - current[1];
            float nextDx = next[0] - current[0];
            float nextDy = next[1] - current[1];
            float prevLength = (float) Math.hypot(prevDx, prevDy);
            float nextLength = (float) Math.hypot(nextDx, nextDy);
            float radius = Math.min(requestedRadius,
                Math.min(prevLength, nextLength) * 0.22f);
            incoming[i][0] = current[0] + prevDx / Math.max(0.001f, prevLength) * radius;
            incoming[i][1] = current[1] + prevDy / Math.max(0.001f, prevLength) * radius;
            outgoing[i][0] = current[0] + nextDx / Math.max(0.001f, nextLength) * radius;
            outgoing[i][1] = current[1] + nextDy / Math.max(0.001f, nextLength) * radius;
        }
        Path path = new Path();
        path.moveTo(outgoing[0][0], outgoing[0][1]);
        for (int step = 1; step <= 3; step++) {
            int index = step % 3;
            path.lineTo(incoming[index][0], incoming[index][1]);
            path.quadTo(points[index][0], points[index][1],
                outgoing[index][0], outgoing[index][1]);
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private static void drawSkipTrackGlyph(
        Canvas canvas, Context context, float cx, float cy, boolean previous, int color
    ) {
        float size = dp(context, 24.0f);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);

        float barWidth = dp(context, 2.8f);
        float barHeight = size * 0.76f;
        float barRadius = barWidth / 2.0f;
        float roundedCorner = size * 0.105f;
        if (previous) {
            // The left pill nearly meets the rounded tip of the left-facing triangle.
            canvas.drawRoundRect(new RectF(
                cx - size * 0.50f, cy - barHeight / 2.0f,
                cx - size * 0.50f + barWidth, cy + barHeight / 2.0f
            ), barRadius, barRadius, paint);
            drawRoundedTriangle(canvas, paint,
                cx - size * 0.425f, cy,
                cx + size * 0.315f, cy - size * 0.425f,
                cx + size * 0.315f, cy + size * 0.425f,
                roundedCorner);
        } else {
            // Mirror geometry: the right-facing point sits just before the right pill.
            drawRoundedTriangle(canvas, paint,
                cx + size * 0.425f, cy,
                cx - size * 0.315f, cy - size * 0.425f,
                cx - size * 0.315f, cy + size * 0.425f,
                roundedCorner);
            canvas.drawRoundRect(new RectF(
                cx + size * 0.50f - barWidth, cy - barHeight / 2.0f,
                cx + size * 0.50f, cy + barHeight / 2.0f
            ), barRadius, barRadius, paint);
        }
    }

    private static Boolean readFavoriteStateFromNative(View view) {
        if (view == null) return null;
        if (view.isSelected()) return Boolean.TRUE;
        if (view.isActivated()) return Boolean.TRUE;
        CharSequence description = view.getContentDescription();
        if (description != null) {
            String value = description.toString().toLowerCase(java.util.Locale.ROOT);
            if (value.contains("remove from favorite") || value.contains("unfavorite")
                || value.contains("in favorites") || value.contains("in favourites")) {
                return Boolean.TRUE;
            }
            if (value.contains("add to favorite") || value.contains("add to favourite")
                || value.contains("not in favorites") || value.contains("not in favourites")) {
                return Boolean.FALSE;
            }
        }
        if (view instanceof android.widget.CompoundButton) {
            return ((android.widget.CompoundButton) view).isChecked();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Boolean child = readFavoriteStateFromNative(group.getChildAt(i));
                if (child != null) return child;
            }
        }
        return null;
    }

    private static void updateFavoriteState(PlayerState state) {
        if (state == null) return;
        ViewGroup root = state.root.get();
        View nativeButton = root == null ? null : root.findViewById(FAVORITE_ID);
        Boolean actual = readFavoriteStateFromNative(nativeButton);
        if (actual == null) return;
        if (state.favoriteOverridePending) {
            if (actual == state.favoriteOverrideValue) {
                state.favoriteOverridePending = false;
                state.isFavorite = actual;
            } else if (SystemClock.uptimeMillis() < state.favoriteOverrideUntilUptimeMs) {
                return;
            } else {
                Log.w("SMusicFP", "FAVORITE_NATIVE_STATE_DID_NOT_CONFIRM optimistic="
                    + state.favoriteOverrideValue + " native=" + actual);
                state.favoriteOverridePending = false;
                state.isFavorite = actual;
            }
        } else {
            state.isFavorite = actual;
        }
    }

    private static ImageView findActionIconImage(View view) {
        ImageView[] best = new ImageView[] {null};
        long[] bestArea = new long[] {0L};
        collectActionIconImages(view, best, bestArea);
        return best[0];
    }

    private static void collectActionIconImages(
        View view, ImageView[] best, long[] bestArea
    ) {
        if (view == null) return;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            Drawable drawable = image.getDrawable();
            long area = (long) Math.max(image.getWidth(), drawable == null ? 0
                : drawable.getIntrinsicWidth())
                * (long) Math.max(image.getHeight(), drawable == null ? 0
                : drawable.getIntrinsicHeight());
            if (drawable != null && area > bestArea[0]) {
                best[0] = image;
                bestArea[0] = area;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectActionIconImages(group.getChildAt(i), best, bestArea);
            }
        }
    }

    private static Bitmap snapshotActionDrawable(ImageView source) {
        Drawable original = source.getDrawable();
        if (original == null) return null;
        int intrinsicWidth = original.getIntrinsicWidth();
        int intrinsicHeight = original.getIntrinsicHeight();
        int width = intrinsicWidth > 0 ? intrinsicWidth : source.getWidth();
        int height = intrinsicHeight > 0 ? intrinsicHeight : source.getHeight();
        width = Math.max(1, Math.min(256, width));
        height = Math.max(1, Math.min(256, height));
        Drawable drawable = original;
        Rect originalBounds = new Rect(original.getBounds());
        Bitmap bitmap = null;
        try {
            Drawable.ConstantState constantState = original.getConstantState();
            if (constantState != null) {
                drawable = constantState.newDrawable(source.getResources()).mutate();
            }
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            drawable.setBounds(0, 0, width, height);
            drawable.draw(new Canvas(bitmap));
            return cropTransparentBounds(bitmap);
        } catch (RuntimeException error) {
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            Log.e("SMusicFP", "ACTION_ICON_SNAPSHOT_FAILED source=" + describeView(source), error);
            return null;
        } finally {
            if (drawable == original) original.setBounds(originalBounds);
        }
    }

    private static Bitmap cropTransparentBounds(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return bitmap;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int left = width;
        int top = height;
        int right = -1;
        int bottom = -1;
        int[] row = new int[width];
        for (int y = 0; y < height; y++) {
            bitmap.getPixels(row, 0, width, 0, y, width, 1);
            for (int x = 0; x < width; x++) {
                if (Color.alpha(row[x]) > 12) {
                    if (x < left) left = x;
                    if (x > right) right = x;
                    if (y < top) top = y;
                    if (y > bottom) bottom = y;
                }
            }
        }
        if (right < left || bottom < top) return bitmap;
        int cropWidth = right - left + 1;
        int cropHeight = bottom - top + 1;
        if (left == 0 && top == 0 && cropWidth == width && cropHeight == height) return bitmap;
        Bitmap cropped = Bitmap.createBitmap(bitmap, left, top, cropWidth, cropHeight);
        if (cropped != bitmap && !bitmap.isRecycled()) bitmap.recycle();
        return cropped;
    }

    private static void drawPlaybackGlyph(
        Canvas canvas, Context context, float cx, float cy,
        boolean isPlaying, int color, float sizeDp
    ) {
        float size = dp(context, sizeDp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        if (isPlaying) {
            // Playing => pause bars. Paused => play triangle.
            float barWidth = size * 0.18f;
            float barHeight = size * 0.58f;
            float gap = size * 0.14f;
            float radius = barWidth * 0.50f;
            canvas.drawRoundRect(new RectF(
                cx - gap / 2.0f - barWidth, cy - barHeight / 2.0f,
                cx - gap / 2.0f, cy + barHeight / 2.0f
            ), radius, radius, paint);
            canvas.drawRoundRect(new RectF(
                cx + gap / 2.0f, cy - barHeight / 2.0f,
                cx + gap / 2.0f + barWidth, cy + barHeight / 2.0f
            ), radius, radius, paint);
        } else {
            drawRoundedTriangle(canvas, paint,
                cx - size * 0.20f, cy - size * 0.34f,
                cx + size * 0.34f, cy,
                cx - size * 0.20f, cy + size * 0.34f,
                size * 0.12f);
        }
    }

    private static Boolean readIsPlayingFromView(View view) {
        if (view == null) return null;
        CharSequence description = view.getContentDescription();
        if (description == null && view instanceof ImageView) {
            description = ((ImageView) view).getContentDescription();
        }
        if (description != null) {
            String value = description.toString().trim().toLowerCase(java.util.Locale.ROOT);
            if (value.equals("pause") || value.startsWith("pause ")
                || value.contains("pause playback")) return Boolean.TRUE;
            if (value.equals("play") || value.startsWith("play ")
                || value.contains("start playback")) return Boolean.FALSE;
        }
        ImageView icon = findActionIconImage(view);
        if (icon != null && icon != view && icon.getContentDescription() != null) {
            String value = icon.getContentDescription().toString()
                .trim().toLowerCase(java.util.Locale.ROOT);
            if (value.equals("pause") || value.startsWith("pause ")
                || value.contains("pause playback")) return Boolean.TRUE;
            if (value.equals("play") || value.startsWith("play ")
                || value.contains("start playback")) return Boolean.FALSE;
        }
        return null;
    }

    private static Boolean readIsPlaying(Object playbackState) {
        if (playbackState == null) return null;
        for (String methodName : new String[] {
            "isPlaying", "getIsPlaying", "isPlay", "playing"
        }) {
            Object value = invokeNoArg(playbackState, methodName);
            if (value instanceof Boolean) return (Boolean) value;
            if (value instanceof Number) return ((Number) value).intValue() != 0;
        }
        for (String methodName : new String[] {
            "getState", "state", "getPlaybackState", "a"
        }) {
            Object value = invokeNoArg(playbackState, methodName);
            Boolean playing = interpretPlaybackState(value, playbackState.getClass());
            if (playing != null) return playing;
        }
        for (String fieldName : new String[] {"isPlaying", "playing", "mIsPlaying"}) {
            Object value = readObjectField(playbackState, fieldName);
            if (value instanceof Boolean) return (Boolean) value;
            if (value instanceof Number) return ((Number) value).intValue() != 0;
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String name) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable error) {
                Log.w("SMusicFP", "PLAYBACK_STATE_METHOD_FAILED " + type.getName() + "." + name,
                    error);
                return null;
            }
        }
        return null;
    }

    private static Object readObjectField(Object target, String name) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable error) {
                Log.w("SMusicFP", "PLAYBACK_STATE_FIELD_FAILED " + type.getName() + "." + name,
                    error);
                return null;
            }
        }
        return null;
    }

    private static Boolean interpretPlaybackState(Object value, Class<?> stateClass) {
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof CharSequence) {
            String name = value.toString().toLowerCase(java.util.Locale.ROOT);
            if (name.contains("playing")) return Boolean.TRUE;
            if (name.contains("paused") || name.contains("stopped")) return Boolean.FALSE;
            return null;
        }
        if (!(value instanceof Number)) return null;
        int state = ((Number) value).intValue();
        for (Class<?> type = stateClass; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || !field.getName().toUpperCase(java.util.Locale.ROOT).contains("PLAYING")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object constant = field.get(null);
                    if (constant instanceof Number) {
                        return state == ((Number) constant).intValue();
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        // Android PlaybackStateCompat.STATE_PLAYING is 3. Other state integers
        // are deliberately not guessed as "playing".
        return state == 3 ? Boolean.TRUE : null;
    }

    private static int nativeViewSignature(View view) {
        if (view == null) return 0;
        int signature = 17;
        signature = 31 * signature + view.getVisibility();
        signature = 31 * signature + (view.isEnabled() ? 1 : 0);
        signature = 31 * signature + (view.isSelected() ? 1 : 0);
        signature = 31 * signature + (view.isActivated() ? 1 : 0);
        signature = 31 * signature + System.identityHashCode(view.getBackground());
        if (view instanceof ImageView) {
            Drawable drawable = ((ImageView) view).getDrawable();
            signature = 31 * signature + System.identityHashCode(drawable);
            if (drawable != null) {
                signature = 31 * signature + drawable.getLevel();
                signature = 31 * signature + drawable.getAlpha();
            }
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            signature = 31 * signature + (text == null ? 0 : text.toString().hashCode());
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            signature = 31 * signature + group.getChildCount();
            for (int i = 0; i < group.getChildCount(); i++) {
                signature = 31 * signature + nativeViewSignature(group.getChildAt(i));
            }
        }
        return signature;
    }

    private static void applyDurationToSeekUi(PlayerState state) {
        if (state == null) return;
        int maximum = Math.max(1, state.durationMs);
        if (state.mirrorSeekBar != null) {
            state.mirrorSeekBar.setMax(maximum);
            state.mirrorSeekBar.setEnabled(state.durationKnown
                && (state.nativeSeekBar == null || state.nativeSeekBar.isEnabled()));
            int progress = state.hasLastLivePositionProgress
                ? state.lastLivePositionProgress : state.mirrorSeekBar.getProgress();
            state.mirrorSeekBar.setProgress(Math.max(0, Math.min(maximum, progress)));
        }
        if (state.durationText != null) {
            state.durationText.setText(state.durationKnown
                ? formatTime(state.durationMs) : "0:00");
        }
    }

    private static void createMirrorSeekBar(PlayerState state, LinearLayout host) {
        SeekBar nativeSeek = state.nativeSeekBar;
        if (nativeSeek == null) return;
        Context context = host.getContext();
        SeekBar mirror = new SeekBar(context);
        mirror.setMax(Math.max(1, state.durationMs));
        mirror.setProgress(Math.min(Math.max(0, state.durationMs),
            state.hasLastLivePositionProgress ? state.lastLivePositionProgress : 0));
        mirror.setSecondaryProgress(nativeSeek.getSecondaryProgress());
        mirror.setEnabled(state.durationKnown && nativeSeek.isEnabled());
        mirror.setProgressDrawable(createRoundedProgress(context));
        mirror.setThumb(createThumb(context));
        mirror.setPadding(dp(context, 7), 0, dp(context, 7), 0);
        mirror.setSplitTrack(false);
        mirror.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) return;
                state.isUserSeeking = true;
                state.hasPendingSeek = true;
                state.pendingSeekProgress = Math.min(progress, Math.max(1, state.durationMs));
                if (state.elapsedText != null) {
                    state.elapsedText.setText(formatTime(progress));
                }
                if (state.durationText != null) {
                    state.durationText.setText(formatTime(bar.getMax()));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                state.isUserSeeking = true;
                state.hasPendingSeek = true;
                state.pendingSeekProgress = bar.getProgress();
                state.seekSyncHoldUntilUptimeMs = Long.MAX_VALUE;
                Log.i("SMusicFP", "SEEK_DRAG_START position=" + bar.getProgress()
                    + " nativeProgress=" + (state.nativeSeekBar == null
                        ? -1 : state.nativeSeekBar.getProgress()));
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                // The native SeekBar's max/progress and source.position() are both ms.
                int targetMs = Math.min(bar.getProgress(), Math.max(0, state.durationMs));
                state.isUserSeeking = false;
                state.hasPendingSeek = true;
                state.pendingSeekProgress = targetMs;
                long seekNow = SystemClock.uptimeMillis();
                state.seekSyncHoldUntilUptimeMs = seekNow + 550L;
                state.seekSyncDeadlineUptimeMs = seekNow + 3500L;
                boolean dispatched = InlineLyricsExtension.seekFromCustomPlayer(targetMs);
                Log.i("SMusicFP", "SEEK_COMMIT targetMs=" + targetMs
                    + " dispatchedToSamsungPlayerSource=" + dispatched
                    + " source=seekTo/seek");
                if (!dispatched) {
                    Log.e("SMusicFP", "SEEK_COMMIT_FAILED: Samsung player source seek API unavailable");
                }
                refresh(state, false);
            }
        });
        host.addView(mirror, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 30)
        ));
        state.mirrorSeekBar = mirror;
    }

    private static void layoutArtwork(PlayerState state) {
        if (state == null || !state.active || state.surface == null
            || state.artworkCard == null) return;
        int width = state.surface.getWidth();
        int height = state.surface.getHeight();
        if (width <= 0 || height <= 0) return;

        Context context = state.surface.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int widthDp = Math.round(width / density);
        int heightDp = Math.round(height / density);
        int availableByWidth = Math.round(widthDp * 0.76f);
        int availableByHeight = Math.max(220, heightDp - 410);
        int artDp = Math.max(220, Math.min(310,
            Math.min(availableByWidth, availableByHeight)));
        int frameWidthDp = artDp + 24;
        int frameHeightDp = artDp + 14;
        ViewGroup.LayoutParams frameParams = state.artworkFrame == null
            ? null : state.artworkFrame.getLayoutParams();
        if (frameParams != null && (frameParams.width != dp(context, frameWidthDp)
            || frameParams.height != dp(context, frameHeightDp))) {
            frameParams.width = dp(context, frameWidthDp);
            frameParams.height = dp(context, frameHeightDp);
            state.artworkFrame.setLayoutParams(frameParams);
        }
        Log.i("SMusicFP", "ARTWORK_LAYOUT sizeDp=" + artDp
            + " screenWidthDp=" + widthDp
            + " widthPercent=" + (100.0f * artDp / widthDp));
    }

    /**
     * The same controller_root id is reused during Full Player collapse. Hide the
     * entire replacement surface while it is Mini Player-sized so neither its
     * lyrics capsule nor any custom controls can remain over the Mini Player.
     */
    private static void updateQueueLayerVisibility(PlayerState state) {
        if (state == null || !state.active || state.surface == null) return;
        boolean activeQueue = containsQueueOrPlaylistLayer(
            state.sceneHost.get(), state.surface
        );
        if (state.queueLayerActive != activeQueue) {
            state.queueLayerActive = activeQueue;
            Log.i("SMusicFP", "NATIVE_QUEUE_LAYER active=" + activeQueue
                + " action=" + (activeQueue ? "hide-custom-player" : "restore-custom-player"));
        }
        updateExpandedVisibility(state);
    }

    private static boolean containsQueueOrPlaylistLayer(View view, View customSurface) {
        if (view == null || view == customSurface || view.getVisibility() != View.VISIBLE
            || view.getAlpha() < 0.02f) return false;
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (isQueueHeader(text)) return true;
        }
        CharSequence description = view.getContentDescription();
        if (isQueueHeader(description)) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsQueueOrPlaylistLayer(group.getChildAt(i), customSurface)) return true;
            }
        }
        return false;
    }

    private static boolean isQueueHeader(CharSequence value) {
        if (value == null) return false;
        String text = value.toString().trim().toLowerCase(java.util.Locale.ROOT)
            .replaceAll("\\s+", " ");
        return text.equals("custom order")
            || text.equals("now playing")
            || text.equals("now playing list")
            || text.equals("queue")
            || text.equals("add to playlist")
            || text.equals("edit playlist")
            || text.equals("edit queue")
            || text.equals("select playlist")
            || text.equals("choose playlist");
    }

    private static void setRecordedBackground(
        PlayerState state, View view, Drawable background
    ) {
        if (state == null || view == null) return;
        boolean alreadyRecorded = false;
        for (BackgroundRecord record : state.backgroundRecords) {
            if (record.view == view) {
                alreadyRecorded = true;
                break;
            }
        }
        if (!alreadyRecorded) state.backgroundRecords.add(new BackgroundRecord(view));
        view.setBackground(background);
    }

    private static void applyTransparentSystemBars(PlayerState state) {
        if (state == null) return;
        Activity activity = findActivity(state.root.get() == null
            ? null : state.root.get().getContext());
        if (activity == null || activity.getWindow() == null) {
            Log.w(TAG, "EDGE_TO_EDGE unavailable: Full Player Activity not found");
            return;
        }
        Window window = activity.getWindow();
        View decor = window.getDecorView();
        state.originalWindow = window;
        state.originalWindowBackground = decor.getBackground();
        state.originalStatusBarColor = window.getStatusBarColor();
        state.originalNavigationBarColor = window.getNavigationBarColor();
        state.originalSystemUiVisibility = decor.getSystemUiVisibility();
        state.originalWindowFlags = window.getAttributes().flags;

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        int flags = state.originalSystemUiVisibility
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decor.setSystemUiVisibility(flags);
        state.windowBarsChanged = true;
        Log.i("SMusicFP", "EDGE_TO_EDGE_STATUS_BAR transparent=true"
            + " originalColor=0x" + Integer.toHexString(state.originalStatusBarColor)
            + " uiFlags=0x" + Integer.toHexString(flags));
    }

    private static void restoreTransparentSystemBars(PlayerState state) {
        if (state == null || !state.windowBarsChanged || state.originalWindow == null) return;
        try {
            Window window = state.originalWindow;
            window.setStatusBarColor(state.originalStatusBarColor);
            window.setNavigationBarColor(state.originalNavigationBarColor);
            int barFlagMask = WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS
                | WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS;
            if ((state.originalWindowFlags
                & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) != 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            }
            if ((state.originalWindowFlags
                & WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS) != 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            }
            window.setBackgroundDrawable(state.originalWindowBackground);
            window.getDecorView().setSystemUiVisibility(state.originalSystemUiVisibility);
            Log.i("SMusicFP", "EDGE_TO_EDGE_STATUS_BAR restored");
        } catch (Throwable error) {
            Log.w(TAG, "Could not restore original status bar/window flags", error);
        } finally {
            state.windowBarsChanged = false;
            state.originalWindow = null;
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) break;
            current = base;
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    private static void updateExpandedVisibility(PlayerState state) {
        if (state == null || !state.active || state.surface == null) {
            Log.i("SMusicFP", "VISIBILITY_SKIP state/surface unavailable");
            return;
        }
        ViewGroup root = state.root.get();
        if (root == null) {
            Log.e("SMusicFP", "VISIBILITY_SKIP controller_root was collected");
            return;
        }
        int screenHeight = root.getResources().getDisplayMetrics().heightPixels;
        // Keep the custom surface attached throughout an interactive drag. It only
        // hides once controller_root has actually collapsed to Mini Player dimensions.
        boolean expanded = root.isAttachedToWindow()
            && root.getPaddingTop() == 0
            && screenHeight > 0
            && root.getHeight() > screenHeight * 0.30f;
        boolean queueLayerActive =
            containsQueueOrPlaylistLayer(state.sceneHost.get(), state.surface);
        state.queueLayerActive = queueLayerActive;
        int wanted = queueLayerActive ? View.GONE
            : expanded ? View.VISIBLE : View.INVISIBLE;
        if (state.surface.getVisibility() != wanted) {
            state.surface.setVisibility(wanted);
        }
        Log.i("SMusicFP", "SURFACE_VISIBILITY expanded=" + expanded
            + " rootHeight=" + root.getHeight()
            + " screenHeight=" + screenHeight
            + " paddingTop=" + root.getPaddingTop()
            + " attached=" + root.isAttachedToWindow()
            + " visibility=" + state.surface.getVisibility()
            + " size=" + state.surface.getWidth() + "x" + state.surface.getHeight()
            + " z=" + state.surface.getZ());
    }

    private static void refresh(PlayerState state, boolean forceArtwork) {
        if (state == null || !state.active || state.refreshing) return;
        state.refreshing = true;
        try {
            ViewGroup root = state.root.get();
            if (root == null) return;
            TextView titleSource = (TextView) root.findViewById(TITLE_ID);
            TextView artistSource = (TextView) root.findViewById(ARTIST_ID);
            if (titleSource != null) crossfadeText(state, state.title, titleSource.getText());
            if (artistSource != null) crossfadeText(state, state.artist, artistSource.getText());

            boolean artworkPending = state.artworkLookupInFlight
                || (state.artworkMetadataAuthoritative && !state.artworkLookupComplete);
            ImageView source = artworkPending || state.artworkMissing
                || state.artworkMetadataAuthoritative
                ? null : findAlbumArtwork(state);
            Drawable drawable = source == null ? null : source.getDrawable();
            if (source != null && drawable != null
                && (forceArtwork
                    || state.lastArtworkTrackGeneration != state.trackGeneration
                    || drawable != state.lastArtworkDrawable
                    || state.artworkImage.getDrawable() == null)) {
                int captureGeneration = state.trackGeneration;
                Bitmap bitmap = snapshotArtwork(source);
                if (bitmap != null && state.trackGeneration == captureGeneration) {
                    Bitmap previous = state.lastArtworkBitmap;
                    state.lastArtworkBitmap = bitmap;
                    state.lastArtworkDrawable = drawable;
                    state.lastArtworkTrackGeneration = captureGeneration;
                    state.hasRealArtwork = true;
                    installArtworkWithCrossfade(state, bitmap, previous);
                    applyArtworkPalette(state, bitmap);
                    Log.i("SMusicFP", "TRACK_ARTWORK_BOUND generation=" + captureGeneration
                        + " source=" + describeView(source)
                        + " drawable=" + drawable.getClass().getName()
                        + " bitmap=" + bitmap.getWidth() + "x" + bitmap.getHeight());
                } else if (bitmap != null) {
                    bitmap.recycle();
                }
            }

            synchronizeSeekMirror(state);
            updateTimeLabels(state);
            updateFavoriteState(state);
            for (NativeActionMirror mirror : state.actionMirrors) {
                mirror.syncFromNative(false);
            }
            enforceNativeHidden(state);
            if (state.lyricsText != null && state.lyricsCard != null) {
                state.lyricsCard.setVisibility(
                    state.lyricsText.getVisibility() == View.VISIBLE
                        ? View.VISIBLE : View.INVISIBLE
                );
            }
        } catch (RuntimeException error) {
            Log.e("SMusicFP", "REPLACEMENT_REFRESH_FAILED", error);
        } finally {
            state.refreshing = false;
        }
    }

    private static int readLivePositionProgress(PlayerState state, int maximum) {
        try {
            long positionMs = InlineLyricsExtension.readPlayerPositionMs();
            if (positionMs >= 0L) {
                state.lastPositionReadFailureUptimeMs = 0L;
                int progress = (int) Math.max(0L, Math.min((long) maximum, positionMs));
                state.lastLivePositionProgress = progress;
                state.hasLastLivePositionProgress = true;
                return progress;
            }
        } catch (Throwable error) {
            long now = SystemClock.uptimeMillis();
            if (now - state.lastPositionReadFailureUptimeMs > 5000L) {
                state.lastPositionReadFailureUptimeMs = now;
                Log.e("SMusicFP", "SEEK_POSITION_READ_FAILED; falling back to OEM SeekBar progress",
                    error);
            }
        }
        if (state.hasLastLivePositionProgress) {
            return Math.max(0, Math.min(maximum, state.lastLivePositionProgress));
        }
        return state.nativeSeekBar == null ? 0
            : Math.max(0, Math.min(maximum, state.nativeSeekBar.getProgress()));
    }

    private static void synchronizeSeekMirror(PlayerState state) {
        if (state == null || state.nativeSeekBar == null || state.mirrorSeekBar == null) return;
        SeekBar nativeSeek = state.nativeSeekBar;
        SeekBar mirror = state.mirrorSeekBar;
        int max = Math.max(1, state.durationMs);
        int liveProgress = readLivePositionProgress(state, max);
        mirror.setMax(max);
        mirror.setSecondaryProgress(nativeSeek.getSecondaryProgress());
        mirror.setEnabled(state.durationKnown && nativeSeek.isEnabled());

        long now = SystemClock.uptimeMillis();
        if (state.isUserSeeking || now < state.seekSyncHoldUntilUptimeMs) {
            mirror.setProgress(Math.min(max, state.pendingSeekProgress));
            return;
        }

        if (state.hasPendingSeek) {
            int target = Math.min(max, state.pendingSeekProgress);
            int tolerance = Math.max(550, Math.round(max * 0.003f));
            boolean playerReachedTarget = Math.abs(liveProgress - target) <= tolerance;
            if (playerReachedTarget) {
                state.hasPendingSeek = false;
                Log.i("SMusicFP", "SEEK_SYNC_CONFIRMED livePositionMs=" + liveProgress
                    + " targetMs=" + target);
            } else if (SystemClock.uptimeMillis() < state.seekSyncDeadlineUptimeMs) {
                // Keep the committed position until the live player source catches up.
                // Do not let the hidden OEM SeekBar's stale 0 progress overwrite the mirror.
                mirror.setProgress(target);
                return;
            } else {
                state.hasPendingSeek = false;
                state.seekSyncDeadlineUptimeMs = 0L;
                Log.w("SMusicFP", "SEEK_SYNC_DEADLINE livePositionMs=" + liveProgress
                    + " targetMs=" + target + "; releasing UI hold to live player position");
            }
        }

        mirror.setProgress(liveProgress);
    }

    private static void updateTimeLabels(PlayerState state) {
        if (state == null || state.elapsedText == null || state.durationText == null) return;
        int durationMs = Math.max(0, state.durationMs);
        if (state.isUserSeeking || state.hasPendingSeek
            || SystemClock.uptimeMillis() < state.seekSyncHoldUntilUptimeMs) {
            state.elapsedText.setText(formatTime(state.pendingSeekProgress));
            state.durationText.setText(formatTime(durationMs));
            return;
        }

        if (state.nativeSeekBar != null) {
            int liveProgress = readLivePositionProgress(state, Math.max(1, durationMs));
            state.elapsedText.setText(formatTime(liveProgress));
            state.durationText.setText(formatTime(durationMs));
        }
    }

    private static void startTicker(PlayerState state) {
        if (state.ticker != null) MAIN.removeCallbacks(state.ticker);
        state.ticker = new Runnable() {
            @Override
            public void run() {
                if (!state.active || activeState != state) return;
                long now = SystemClock.uptimeMillis();
                // Geometry follows Samsung's transition frame at display cadence.
                updateSurfaceStackGeometry(state);
                enforceNativeHidden(state);
                if (now - state.lastTransitionSuppressionUptimeMs >= 80L) {
                    suppressAllAlbumTransitionViews(state);
                    ViewGroup playerRoot = state.root.get();
                    makeExplicitToolbarContainersTransparent(state, playerRoot);
                    ViewGroup lyricsSearchRoot = state.sceneHost.get();
                    hideNativeLyricsTitleLabels(state,
                        lyricsSearchRoot == null ? playerRoot : lyricsSearchRoot);
                    state.lastTransitionSuppressionUptimeMs = now;
                }
                if (now - state.lastQueueCheckUptimeMs >= 80L) {
                    updateQueueLayerVisibility(state);
                    state.lastQueueCheckUptimeMs = now;
                }
                // Metadata, playback and lyric observers already update independently;
                // refresh more slowly to avoid doing reflection and artwork work every frame.
                if (now - state.lastUiRefreshUptimeMs >= 140L) {
                    refresh(state, false);
                    state.lastUiRefreshUptimeMs = now;
                }
                MAIN.postDelayed(this, 16L);
            }
        };
        MAIN.post(state.ticker);
    }

    public static void onTrackChanged(Object controller) {
        MAIN.post(() -> {
            PlayerState state = activeState;
            if (state == null || !state.active || state.controller.get() != controller) return;
            state.trackGeneration++;
            state.isUserSeeking = false;
            state.hasPendingSeek = false;
            state.pendingSeekProgress = 0;
            state.durationMs = 0;
            state.durationKnown = false;
            state.artworkLookupInFlight = false;
            state.artworkLookupComplete = false;
            state.artworkMissing = false;
            state.artworkMetadataAuthoritative = false;
            state.hasLastLivePositionProgress = false;
            state.lastLivePositionProgress = 0;
            state.seekSyncHoldUntilUptimeMs = 0L;
            state.seekSyncDeadlineUptimeMs = 0L;
            state.lastArtworkDrawable = null;
            state.lastArtworkTrackGeneration = -1;
            state.isFavorite = null;
            state.favoriteOverridePending = false;
            state.requestedArtworkUri = null;
            state.currentAudioId = -1L;
            // Keep the previous artwork and palette visible until the next track's
            // bitmap has decoded and its palette is ready; never flash an empty/black frame.
            state.hasRealArtwork = state.lastArtworkBitmap != null
                && !state.lastArtworkBitmap.isRecycled();
            if (state.artworkImage != null && state.hasRealArtwork) {
                state.artworkImage.setVisibility(View.VISIBLE);
            }
            Log.i("SMusicFP", "TRACK_CHANGED generation=" + state.trackGeneration
                + "; preserving previous artwork until next metadata bitmap is ready");
            Object metadata = LATEST_METADATA_BY_CONTROLLER.get(controller);
            if (metadata != null) bindArtworkFromMetadata(state, metadata);
            for (long delay : new long[] {70L, 180L, 340L, 620L, 980L}) {
                scheduleArtworkRefresh(state, state.trackGeneration, delay);
            }
        });
    }

    public static void onPlaybackStateChanged(Object controller, Object playbackState) {
        MAIN.post(() -> {
            PlayerState state = activeState;
            if (state == null || !state.active || state.controller.get() != controller) return;
            Boolean playing = readIsPlaying(playbackState);
            if (playing == null) {
                playing = readIsPlayingFromView(
                    state.root.get() == null ? null : state.root.get().findViewById(PLAY_PAUSE_ID)
                );
            }
            if (playing != null) {
                state.isPlaying = playing;
                state.playbackStateKnown = true;
                Log.i("SMusicFP", "PLAYBACK_ICON_STATE playing=" + playing
                    + " source=" + (playbackState == null
                        ? "native-contentDescription" : playbackState.getClass().getName()));
            } else {
                Log.w("SMusicFP", "PLAYBACK_ICON_STATE could not read current state from "
                    + (playbackState == null ? "null" : playbackState.getClass().getName()));
            }
            refresh(state, false);
        });
    }

    private static void scheduleArtworkRefresh(
        PlayerState state, int expectedGeneration, long delay
    ) {
        Runnable pending = new Runnable() {
            @Override
            public void run() {
                state.pending.remove(this);
                if (state.active && activeState == state
                    && state.trackGeneration == expectedGeneration) {
                    refresh(state, true);
                }
            }
        };
        state.pending.add(pending);
        MAIN.postDelayed(pending, delay);
    }

    /** Hooked at Full Player scene detach. The argument may be the outer scene host. */
    public static void detach(Object controller, ViewGroup sceneHost) {
        if (controller == null) return;
        runOnMain(() -> {
            ArrayList<PlayerState> matches = new ArrayList<>();
            for (Map.Entry<ViewGroup, PlayerState> entry : STATES.entrySet()) {
                PlayerState state = entry.getValue();
                if (state != null && state.controller.get() == controller) {
                    ViewGroup owner = state.sceneHost.get();
                    if (sceneHost == null || owner == sceneHost
                        || state.root.get() == sceneHost) matches.add(state);
                }
            }
            for (PlayerState state : matches) clearState(state);
        });
    }

    public static void release(Object controller) {
        if (controller == null) return;
        runOnMain(() -> {
            ArrayList<PlayerState> matches = new ArrayList<>();
            for (PlayerState state : STATES.values()) {
                if (state != null && state.controller.get() == controller) matches.add(state);
            }
            for (PlayerState state : matches) clearState(state);
        });
    }

    private static void clearState(PlayerState state) {
        if (state == null || !state.active || state.restoring) return;
        state.restoring = true;
        state.active = false;
        for (Runnable pending : new ArrayList<>(state.pending)) MAIN.removeCallbacks(pending);
        state.pending.clear();
        if (state.ticker != null) MAIN.removeCallbacks(state.ticker);
        if (state.paletteAnimator != null) {
            state.paletteAnimator.cancel();
            state.paletteAnimator = null;
        }
        if (state.artworkCrossfadeOverlay != null
            && state.artworkCrossfadeOverlay.getParent() == state.artworkCard) {
            state.artworkCard.removeView(state.artworkCrossfadeOverlay);
        }
        state.artworkCrossfadeOverlay = null;
        state.artworkCrossfadeBitmap = null;

        ViewGroup root = state.root.get();
        if (root != null) {
            if (state.rootLayoutListener != null) {
                root.removeOnLayoutChangeListener(state.rootLayoutListener);
                state.rootLayoutListener = null;
            }
            InlineLyricsExtension.clearExternalLyricsTarget(root);
        }
        ViewGroup scene = state.sceneHost.get();
        if (scene != null && state.sceneLayoutListener != null) {
            ViewTreeObserver observer = scene.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(state.sceneLayoutListener);
            state.sceneLayoutListener = null;
        }

        if (state.surface != null && state.surface.getParent() instanceof ViewGroup) {
            ((ViewGroup) state.surface.getParent()).removeView(state.surface);
        }
        if (state.backdropLayer != null
            && state.backdropLayer.getParent() instanceof ViewGroup) {
            ((ViewGroup) state.backdropLayer.getParent()).removeView(state.backdropLayer);
        }

        restoreHiddenViews(state);
        for (NativeActionMirror mirror : state.actionMirrors) mirror.release();
        state.actionMirrors.clear();

        if (state.artworkImage != null) state.artworkImage.setImageDrawable(null);
        if (state.artworkBackdropImage != null) {
            state.artworkBackdropImage.setImageDrawable(null);
        }
        if (state.backdropImage != null) state.backdropImage.setImageDrawable(null);
        for (ToolbarTintRecord record : state.toolbarTintRecords) {
            if (record.view != null) {
                record.view.setColorFilter(record.colorFilter);
                record.view.setAlpha(record.alpha);
            }
        }
        state.toolbarTintRecords.clear();
        for (BackgroundRecord record : state.backgroundRecords) {
            if (record.view != null) record.view.setBackground(record.background);
        }
        state.backgroundRecords.clear();
        restoreTransparentSystemBars(state);
        if (state.lastArtworkBitmap != null && !state.lastArtworkBitmap.isRecycled()) {
            state.lastArtworkBitmap.recycle();
            state.lastArtworkBitmap = null;
        }
        if (root != null) STATES.remove(root);
        if (activeState == state) activeState = null;
        Log.i(TAG, "Replacement detached; original native hierarchy and controls restored");
    }

    private static void hideNativeLyricsTitleLabels(PlayerState state, View root) {
        if (state == null || root == null) return;
        hideNativeLyricsTitleLabelsRecursive(state, root);
    }

    private static void hideNativeLyricsTitleLabelsRecursive(PlayerState state, View view) {
        if (view == null) return;
        String name = "";
        if (view.getId() != View.NO_ID) {
            try {
                name = view.getResources().getResourceEntryName(view.getId())
                    .toLowerCase(java.util.Locale.ROOT);
            } catch (Throwable ignored) {
            }
        }
        String label = view instanceof TextView
            ? String.valueOf(((TextView) view).getText()).trim()
                .replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT)
            : "";
        boolean idMatch = name.equals("lyric_title") || name.equals("lyrics_title")
            || (name.contains("lyric") && (name.contains("title") || name.contains("sync")));
        boolean textMatch = label.contains("synced lyric");
        if (idMatch || textMatch) {
            hideNative(state, view);
            Log.i("SMusicFP", "NATIVE_LYRICS_TITLE_SUPPRESSED idName="
                + (name.isEmpty() ? "<no-resource-id>" : name)
                + " id=0x" + Integer.toHexString(view.getId())
                + " text=" + label + " view=" + describeView(view));
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                hideNativeLyricsTitleLabelsRecursive(state, group.getChildAt(i));
            }
        }
    }

    private static void hideNativeFavoriteAnimationLayers(
        PlayerState state, View root, View nativeFavorite
    ) {
        hideNativeFavoriteAnimationLayersRecursive(state, root, nativeFavorite);
    }

    private static void hideNativeFavoriteAnimationLayersRecursive(
        PlayerState state, View view, View nativeFavorite
    ) {
        if (view == null) return;
        if (view != nativeFavorite && view.getId() != View.NO_ID) {
            String name = null;
            try {
                name = view.getResources().getResourceEntryName(view.getId())
                    .toLowerCase(java.util.Locale.ROOT);
            } catch (Throwable ignored) {
            }
            if (name != null && (name.contains("heart") || name.contains("favorite")
                || name.contains("favourite"))
                && (name.contains("anim") || name.contains("burst")
                    || name.contains("effect") || name.contains("particle")
                    || name.contains("transition") || name.contains("overlay"))) {
                hideNative(state, view);
                Log.i("SMusicFP", "NATIVE_FAVORITE_ANIMATION_SUPPRESSED idName=" + name
                    + " view=" + describeView(view));
                return;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                hideNativeFavoriteAnimationLayersRecursive(
                    state, group.getChildAt(i), nativeFavorite
                );
            }
        }
    }

    private static void hideNative(PlayerState state, View view) {
        if (view == null) return;
        boolean recorded = false;
        for (HiddenViewRecord record : state.hiddenViews) {
            if (record.view == view) {
                recorded = true;
                break;
            }
        }
        if (!recorded) state.hiddenViews.add(new HiddenViewRecord(view));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        view.setAlpha(0.0f);
        view.setVisibility(View.INVISIBLE);
    }

    private static void enforceNativeHidden(PlayerState state) {
        if (state == null || !state.active) return;
        for (HiddenViewRecord record : state.hiddenViews) {
            View view = record.view;
            if (view != null && view.getParent() != null) {
                if (view.getAlpha() != 0.0f) view.setAlpha(0.0f);
                if (view.getVisibility() != View.INVISIBLE) {
                    view.setVisibility(View.INVISIBLE);
                }
            }
        }
    }

    private static void restoreHiddenViews(PlayerState state) {
        for (HiddenViewRecord record : state.hiddenViews) {
            if (record.view == null || record.view.getParent() == null) continue;
            record.view.setImportantForAccessibility(record.accessibility);
            record.view.setAlpha(record.alpha);
            record.view.setVisibility(record.visibility);
        }
        state.hiddenViews.clear();
    }

    private static LinkedHashSet<View> collectContentBranches(
        ViewGroup contentRoot, ArrayList<View> anchors
    ) {
        LinkedHashSet<View> branches = new LinkedHashSet<>();
        for (View anchor : anchors) {
            if (anchor == null || anchor == contentRoot) continue;
            View current = anchor;
            while (current.getParent() instanceof ViewGroup
                && current.getParent() != contentRoot) {
                current = (View) current.getParent();
            }
            if (current.getParent() == contentRoot) branches.add(current);
        }
        return branches;
    }

    /**
     * Selects the nearest supported parent above Samsung's background view that also
     * contains every native Full Player anchor. This lets the replacement cover the
     * opaque OEM backdrop instead of being trapped below it inside controller_root.
     */
    private static ViewGroup findSurfaceStackHost(
        ViewGroup sceneHost, ViewGroup root, ViewGroup nativeContentRoot,
        ArrayList<View> anchors, View backgroundContainer, View toolbarView
    ) {
        if (backgroundContainer != null && backgroundContainer != sceneHost) {
            ViewParent parent = backgroundContainer.getParent();
            while (parent instanceof ViewGroup) {
                ViewGroup candidate = (ViewGroup) parent;
                boolean insideScene = candidate == sceneHost
                    || isDescendant(sceneHost, candidate);
                if (insideScene && isSupportedSurfaceHost(candidate)
                    && containsAllAnchors(candidate, anchors)
                    && toolbarView != null && isDescendant(candidate, toolbarView)) {
                    Log.i("SMusicFP", "SURFACE_STACK_HOST selectedSharedChromeParent="
                        + describeView(candidate)
                        + " toolbar=" + describeView(toolbarView)
                        + " backgroundContainer=" + describeView(backgroundContainer));
                    return candidate;
                }
                if (candidate == sceneHost) break;
                parent = candidate.getParent();
            }
        }

        ViewParent rootParent = root.getParent();
        if (rootParent instanceof ViewGroup) {
            ViewGroup candidate = (ViewGroup) rootParent;
            boolean insideScene = candidate == sceneHost
                || isDescendant(sceneHost, candidate);
            if (insideScene && isSupportedSurfaceHost(candidate)
                && containsAllAnchors(candidate, anchors)
                && toolbarView != null && isDescendant(candidate, toolbarView)) {
                Log.i("SMusicFP", "SURFACE_STACK_HOST selectedFromControllerRootParent="
                    + describeView(candidate));
                return candidate;
            }
        }

        if (root != null && isSupportedSurfaceHost(root)
            && containsAllAnchors(root, anchors)
            && toolbarView != null && isDescendant(root, toolbarView)) {
            Log.i("SMusicFP", "SURFACE_STACK_HOST selectedControllerRoot="
                + describeView(root));
            return root;
        }

        Log.e("SMusicFP", "SURFACE_STACK_HOST_NO_SHARED_CHROME_PARENT"
            + " controllerRoot=" + describeView(root)
            + " nativeContentRoot=" + describeView(nativeContentRoot)
            + " toolbar=" + describeView(toolbarView)
            + " background=" + describeView(backgroundContainer));
        return null;
    }

    private static boolean isSupportedSurfaceHost(ViewGroup candidate) {
        return candidate instanceof FrameLayout || isConstraintLayoutContainer(candidate);
    }

    private static boolean containsAllAnchors(ViewGroup candidate, ArrayList<View> anchors) {
        if (candidate == null || anchors == null || anchors.isEmpty()) return false;
        for (View anchor : anchors) {
            if (anchor == null || !isDescendant(candidate, anchor)) return false;
        }
        return true;
    }

    private static int offsetInsetToStackHost(
        ViewGroup nativeContentRoot, ViewGroup stackHost, int nativeInsetPx
    ) {
        if (nativeContentRoot == null || stackHost == null
            || nativeContentRoot == stackHost) return nativeInsetPx;
        int[] nativeLocation = new int[2];
        int[] hostLocation = new int[2];
        nativeContentRoot.getLocationInWindow(nativeLocation);
        stackHost.getLocationInWindow(hostLocation);
        int result = nativeInsetPx + nativeLocation[1] - hostLocation[1];
        Log.i("SMusicFP", "SURFACE_TOP_INSET_CONVERT nativeTop=" + nativeLocation[1]
            + " hostTop=" + hostLocation[1]
            + " nativeInset=" + nativeInsetPx + " hostInset=" + Math.max(0, result));
        return Math.max(0, result);
    }

    /**
     * Keeps the overlay geometrically attached to controller_root when Samsung
     * expands, collapses, or drags the Full Player inside its outer stack host.
     */
    private static void updateSurfaceStackGeometry(PlayerState state) {
        if (state == null || state.surface == null) return;
        ViewGroup root = state.root.get();
        ViewGroup nativeRoot = state.nativeContentRoot.get();
        ViewGroup host = state.contentRoot.get();
        if (root == null || nativeRoot == null || host == null
            || state.surface.getParent() != host) return;

        int[] rootLocation = new int[2];
        int[] nativeLocation = new int[2];
        int[] hostLocation = new int[2];
        root.getLocationInWindow(rootLocation);
        nativeRoot.getLocationInWindow(nativeLocation);
        host.getLocationInWindow(hostLocation);

        int rootTop = rootLocation[1] - hostLocation[1];
        // The toolbar inset is measured in nativeContentRoot coordinates; keep it
        // relative to that same view so nested OEM containers and drag translations align.
        int topMargin = Math.max(0,
            nativeLocation[1] - hostLocation[1] + state.nativeTopInsetPx);
        int rootBottom = rootTop + root.getHeight();
        int bottomMargin = Math.max(dp(host.getContext(), 6),
            host.getHeight() - rootBottom + dp(host.getContext(), 6));

        ViewGroup.LayoutParams raw = state.surface.getLayoutParams();
        if (!(raw instanceof ViewGroup.MarginLayoutParams)) {
            Log.w(TAG, "SURFACE_GEOMETRY unsupported params="
                + (raw == null ? "null" : raw.getClass().getName()));
            return;
        }
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) raw;
        if (params.topMargin != topMargin || params.bottomMargin != bottomMargin) {
            params.topMargin = topMargin;
            params.bottomMargin = bottomMargin;
            state.surface.setLayoutParams(params);
            state.topInsetPx = topMargin;
            Log.i("SMusicFP", "SURFACE_GEOMETRY_UPDATED rootTop=" + rootTop
                + " rootHeight=" + root.getHeight()
                + " hostHeight=" + host.getHeight()
                + " topMargin=" + topMargin
                + " bottomMargin=" + bottomMargin);
        }
    }

    private static View directChildUnder(ViewGroup host, View descendant) {
        if (host == null || descendant == null || descendant == host
            || !isDescendant(host, descendant)) return null;
        View current = descendant;
        while (current.getParent() instanceof ViewGroup
            && current.getParent() != host) {
            current = (View) current.getParent();
        }
        return current.getParent() == host ? current : null;
    }

    private static int findBackdropInsertionIndex(
        ViewGroup host, View toolbar, View backgroundContainer, View backgroundView
    ) {
        if (host == null || toolbar == null) return -1;
        View toolbarBranch = directChildUnder(host, toolbar);
        if (toolbarBranch == null) {
            Log.e(TAG, "BACKDROP_LAYER_ABORT toolbar is not a direct descendant of stack host");
            return -1;
        }
        int toolbarIndex = host.indexOfChild(toolbarBranch);
        int lastBackgroundIndex = -1;
        View[] backgrounds = new View[] {backgroundContainer, backgroundView};
        for (View background : backgrounds) {
            View branch = directChildUnder(host, background);
            if (branch == null) continue;
            int index = host.indexOfChild(branch);
            if (index >= toolbarIndex) {
                Log.e(TAG, "BACKDROP_LAYER_ABORT OEM background is not below toolbar"
                    + " background=" + describeView(background)
                    + " backgroundIndex=" + index
                    + " toolbarIndex=" + toolbarIndex);
                return -1;
            }
            lastBackgroundIndex = Math.max(lastBackgroundIndex, index);
        }
        if (lastBackgroundIndex < 0) {
            Log.e(TAG, "BACKDROP_LAYER_ABORT no OEM background branch in shared parent");
            return -1;
        }
        int insertionIndex = Math.min(toolbarIndex, lastBackgroundIndex + 1);
        Log.i(TAG, "BACKDROP_LAYER_ORDER parent=" + describeView(host)
            + " backgroundContainerIndex="
                + host.indexOfChild(directChildUnder(host, backgroundContainer))
            + " backgroundViewIndex="
                + host.indexOfChild(directChildUnder(host, backgroundView))
            + " toolbarIndex=" + toolbarIndex
            + " insertionIndex=" + insertionIndex
            + " bandTop=parent.top");
        return insertionIndex;
    }

    private static int findSurfaceInsertionIndex(
        ViewGroup host, ArrayList<View> anchors, View backgroundContainer
    ) {
        if (host == null) return 0;
        int highestBodyIndex = -1;
        if (anchors != null) {
            for (View anchor : anchors) {
                View branch = directChildUnder(host, anchor);
                if (branch != null) {
                    highestBodyIndex = Math.max(highestBodyIndex, host.indexOfChild(branch));
                }
            }
        }
        View backgroundBranch = directChildUnder(host, backgroundContainer);
        if (backgroundBranch != null) {
            highestBodyIndex = Math.max(
                highestBodyIndex, host.indexOfChild(backgroundBranch)
            );
        }
        if (highestBodyIndex < 0) return host.getChildCount();
        return Math.min(host.getChildCount(), highestBodyIndex + 1);
    }

    private static float findBodyLayerZ(
        ViewGroup host, ArrayList<View> anchors, View backgroundContainer
    ) {
        if (host == null) return 0.0f;
        float z = 0.0f;
        if (anchors != null) {
            for (View anchor : anchors) {
                View branch = directChildUnder(host, anchor);
                if (branch != null) z = Math.max(z, branch.getZ());
            }
        }
        View backgroundBranch = directChildUnder(host, backgroundContainer);
        if (backgroundBranch != null) z = Math.max(z, backgroundBranch.getZ());
        return z;
    }

    private static ViewGroup findLowestCommonContainer(
        ViewGroup root, ArrayList<View> anchors
    ) {
        if (anchors.isEmpty()) return root;
        View first = anchors.get(0);
        if (first == null) return root;
        ViewParent parent = first.getParent();
        while (parent instanceof ViewGroup) {
            ViewGroup candidate = (ViewGroup) parent;
            boolean containsAll = true;
            for (View view : anchors) {
                if (view == null || !isDescendant(candidate, view)) {
                    containsAll = false;
                    break;
                }
            }
            if (containsAll) return candidate;
            if (candidate == root) break;
            parent = candidate.getParent();
        }
        return root;
    }

    private static ViewGroup findSafeContentContainer(
        ViewGroup root, ViewGroup candidate
    ) {
        if (candidate == null) {
            Log.e("SMusicFP", "CONTENT_ROOT_LOOKUP candidate=null root=" + describeView(root));
            return null;
        }
        String candidateClass = candidate.getClass().getName();
        boolean frame = candidate instanceof FrameLayout;
        boolean constraint = isConstraintLayoutContainer(candidate);
        Log.i("SMusicFP", "CONTENT_ROOT_CANDIDATE class=" + candidateClass
            + " frameLayout=" + frame + " constraintLayout=" + constraint
            + " geometry=" + describeView(candidate));
        if (frame || constraint) return candidate;

        // The OEM root is a OneUiConstraintLayout subclass on supported devices.
        // Fall back to the controller_root only if it is itself a supported container.
        if (root != candidate
            && (root instanceof FrameLayout || isConstraintLayoutContainer(root))) {
            Log.w("SMusicFP", "CONTENT_ROOT_FALLBACK from=" + candidateClass
                + " to controller_root=" + describeView(root));
            return root;
        }
        Log.e("SMusicFP", "CONTENT_ROOT_UNSUPPORTED candidate="
            + candidateClass + " root=" + describeView(root));
        return null;
    }

    private static boolean isConstraintLayoutContainer(ViewGroup group) {
        Class<?> type = group == null ? null : group.getClass();
        while (type != null) {
            if (type.getName().contains("ConstraintLayout")) return true;
            type = type.getSuperclass();
        }
        return false;
    }

    private static boolean isDescendant(ViewGroup ancestor, View view) {
        View current = view;
        while (current != null) {
            if (current == ancestor) return true;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    /**
     * The opaque black strip is the background of Samsung's toolbar-band siblings,
     * not the status-bar color alone. Clear only the same top-band children used by
     * findToolbarBottom(), preserving their descendants/listeners and restoring each
     * original Drawable on Full Player detach.
     */
    private static void makeToolbarBandTransparent(
        PlayerState state,
        ViewGroup contentRoot,
        LinkedHashSet<View> contentBranches
    ) {
        if (state == null || contentRoot == null) return;
        int toolbarLimit = dp(contentRoot.getContext(), 112);
        int maxToolbarHeight = dp(contentRoot.getContext(), 104);
        int maxToolbarBottom = dp(contentRoot.getContext(), 152);
        int[] rootLocation = new int[2];
        contentRoot.getLocationInWindow(rootLocation);
        int[] changed = new int[] {0};
        for (int i = 0; i < contentRoot.getChildCount(); i++) {
            View child = contentRoot.getChildAt(i);
            if (contentBranches.contains(child)) continue;
            makeToolbarDescendantsTransparent(
                state, child, rootLocation[1], toolbarLimit, maxToolbarHeight,
                maxToolbarBottom, changed
            );
        }
        Log.i("SMusicFP", "TOOLBAR_BACKGROUND_TRANSPARENT_COMPLETE changed=" + changed[0]);
    }

    private static void makeToolbarDescendantsTransparent(
        PlayerState state, View view, int rootWindowY, int toolbarLimit,
        int maxToolbarHeight, int maxToolbarBottom, int[] changed
    ) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int relativeTop = location[1] - rootWindowY;
        int height = view.getHeight();
        int relativeBottom = relativeTop + height;
        if (height > 0 && height <= maxToolbarHeight
            && relativeTop <= toolbarLimit && relativeBottom <= maxToolbarBottom
            && view.getBackground() != null) {
            setRecordedBackground(state, view, new ColorDrawable(Color.TRANSPARENT));
            changed[0]++;
            Log.i("SMusicFP", "TOOLBAR_BACKGROUND_TRANSPARENT view="
                + describeView(view) + " relativeTop=" + relativeTop);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                makeToolbarDescendantsTransparent(
                    state, group.getChildAt(i), rootWindowY, toolbarLimit,
                    maxToolbarHeight, maxToolbarBottom, changed
                );
            }
        }
    }

    private static void makeExplicitToolbarContainersTransparent(
        PlayerState state, ViewGroup root
    ) {
        if (state == null || root == null) return;
        makeNamedToolbarTransparentRecursive(state, root, root);
    }

    private static void makeNamedToolbarTransparentRecursive(
        PlayerState state, View view, ViewGroup root
    ) {
        if (view == null) return;
        String resourceName = "";
        if (view.getId() != View.NO_ID) {
            try {
                resourceName = view.getResources().getResourceEntryName(view.getId())
                    .toLowerCase(java.util.Locale.ROOT);
            } catch (Throwable ignored) {
            }
        }
        String className = view.getClass().getName().toLowerCase(java.util.Locale.ROOT);
        boolean namedToolbar = resourceName.equals("player_toolbar")
            || resourceName.equals("toolbar")
            || resourceName.contains("appbar");
        boolean appBarClass = className.contains("appbarlayout");
        if (namedToolbar || appBarClass) {
            setRecordedBackground(state, view, new ColorDrawable(Color.TRANSPARENT));
            Log.i("SMusicFP", "EXPLICIT_TOOLBAR_TRANSPARENT view=" + describeView(view)
                + " resourceName=" + resourceName);
            ViewParent parent = view.getParent();
            if (parent instanceof View && parent != root) {
                View wrapper = (View) parent;
                int[] rootLocation = new int[2];
                int[] wrapperLocation = new int[2];
                root.getLocationInWindow(rootLocation);
                wrapper.getLocationInWindow(wrapperLocation);
                int top = wrapperLocation[1] - rootLocation[1];
                int height = wrapper.getHeight();
                if (height > 0 && height <= dp(root.getContext(), 128)
                    && top <= dp(root.getContext(), 152)
                    && top + height <= dp(root.getContext(), 190)) {
                    setRecordedBackground(state, wrapper, new ColorDrawable(Color.TRANSPARENT));
                    Log.i("SMusicFP", "EXPLICIT_TOOLBAR_WRAPPER_TRANSPARENT view="
                        + describeView(wrapper));
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                makeNamedToolbarTransparentRecursive(state, group.getChildAt(i), root);
            }
        }
    }

    private static void suppressAllAlbumTransitionViews(PlayerState state) {
        if (state == null) return;
        ViewGroup scene = state.sceneHost.get();
        if (scene == null) scene = state.root.get();
        suppressAlbumTransitionRecursive(state, scene);
    }

    private static void suppressAlbumTransitionRecursive(PlayerState state, View view) {
        if (view == null) return;
        if (view.getId() != View.NO_ID) {
            try {
                String name = view.getResources().getResourceEntryName(view.getId());
                if ("album_transition_view".equalsIgnoreCase(name)) {
                    hideNative(state, view);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                suppressAlbumTransitionRecursive(state, group.getChildAt(i));
            }
        }
    }

    private static int findToolbarBottom(ViewGroup chromeRoot, View toolbar) {
        if (chromeRoot == null || toolbar == null
            || !isDescendant(chromeRoot, toolbar)) {
            Log.e("SMusicFP", "TOOLBAR_BOTTOM_UNAVAILABLE root="
                + describeView(chromeRoot) + " toolbar=" + describeView(toolbar));
            return 0;
        }
        int[] rootLocation = new int[2];
        int[] toolbarLocation = new int[2];
        chromeRoot.getLocationInWindow(rootLocation);
        toolbar.getLocationInWindow(toolbarLocation);
        int bottom = toolbarLocation[1] + toolbar.getHeight() - rootLocation[1];
        bottom = Math.max(0, bottom);
        Log.i("SMusicFP", "TOOLBAR_BOTTOM_MEASURED idName="
            + resourceName(toolbar)
            + " id=0x" + Integer.toHexString(toolbar.getId())
            + " rootTop=" + rootLocation[1]
            + " toolbarTop=" + toolbarLocation[1]
            + " toolbarHeight=" + toolbar.getHeight()
            + " bottomInChromeRootPx=" + bottom
            + " noExtraMargin=true");
        return bottom;
    }

    private static void findNativeTimeLabels(
        View root, SeekBar seek, ArrayList<WeakReference<TextView>> output
    ) {
        ArrayList<TextView> candidates = new ArrayList<>();
        int[] seekLocation = new int[2];
        seek.getLocationInWindow(seekLocation);
        int seekCenterY = seekLocation[1] + seek.getHeight() / 2;
        collectTimeLabels(root, seekCenterY, dp(root.getContext(), 100), candidates);
        Collections.sort(candidates, Comparator.comparingInt(view -> {
            int[] location = new int[2];
            view.getLocationInWindow(location);
            return location[0];
        }));
        if (candidates.size() >= 2) {
            output.add(new WeakReference<>(candidates.get(0)));
            output.add(new WeakReference<>(candidates.get(candidates.size() - 1)));
        }
    }

    private static void collectTimeLabels(
        View view, int seekCenterY, int maxDistance, ArrayList<TextView> output
    ) {
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE) {
            TextView text = (TextView) view;
            CharSequence value = text.getText();
            if (value != null && TIME_LABEL.matcher(value).matches()
                && text.getWidth() > 0 && text.getHeight() > 0) {
                int[] location = new int[2];
                text.getLocationInWindow(location);
                int centerY = location[1] + text.getHeight() / 2;
                if (Math.abs(centerY - seekCenterY) <= maxDistance) output.add(text);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectTimeLabels(group.getChildAt(i), seekCenterY, maxDistance, output);
            }
        }
    }

    private static ImageView findAlbumArtwork(PlayerState state) {
        View pager = state.nativeArtworkRoot == null ? null : state.nativeArtworkRoot.get();
        View currentPage = findCurrentPagerPage(pager);
        ImageView source = findLargestArtwork(currentPage);
        if (source != null) {
            Log.i("SMusicFP", "ARTWORK_SOURCE currentPagerPage=" + describeView(currentPage)
                + " image=" + describeView(source));
            return source;
        }

        // Samsung may render a transition-frame cover outside ViewPager2 while the
        // new page is animating. Use only that dedicated transition host as fallback.
        ViewGroup root = state.root.get();
        View transition = root == null ? null : root.findViewById(ALBUM_TRANSITION_ID);
        source = findLargestArtwork(transition);
        if (source != null) {
            Log.i("SMusicFP", "ARTWORK_SOURCE transitionFallback="
                + describeView(transition) + " image=" + describeView(source));
        } else {
            Log.w(TAG, "Current album pager item and album transition host have no active cover");
        }
        return source;
    }

    private static View findCurrentPagerPage(View pager) {
        if (pager == null) return null;
        if (!pager.getClass().getName().contains("ViewPager2")
            || !(pager instanceof ViewGroup)) return pager;

        Object currentValue = invokeNoArg(pager, "getCurrentItem");
        if (!(currentValue instanceof Number)) {
            Log.e("SMusicFP", "ARTWORK_PAGER currentItem unavailable pager="
                + describeView(pager));
            return null;
        }
        int currentItem = ((Number) currentValue).intValue();
        ViewGroup pagerGroup = (ViewGroup) pager;
        View recycler = pagerGroup.getChildCount() > 0 ? pagerGroup.getChildAt(0) : null;
        Object layoutManager = invokeNoArg(recycler, "getLayoutManager");
        Object page = invokeWithViewPosition(layoutManager, "findViewByPosition", currentItem);
        if (page instanceof View && ((View) page).isAttachedToWindow()
            && ((View) page).getVisibility() == View.VISIBLE) {
            Log.i("SMusicFP", "ARTWORK_PAGER currentItem=" + currentItem
                + " page=" + describeView((View) page));
            return (View) page;
        }

        // RecyclerView may have not completed layout yet. Match its attached child
        // to the adapter position instead of taking the largest offscreen cached page.
        if (recycler instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) recycler;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                Object position = invokeOneArg(recycler, "getChildAdapterPosition", child);
                if (position instanceof Number
                    && ((Number) position).intValue() == currentItem
                    && child.isAttachedToWindow() && child.getVisibility() == View.VISIBLE) {
                    Log.i("SMusicFP", "ARTWORK_PAGER currentItem=" + currentItem
                        + " attachedPage=" + describeView(child));
                    return child;
                }
            }
        }

        Log.i("SMusicFP", "ARTWORK_PAGER current page not laid out yet; currentItem="
            + currentItem + " recycler=" + describeView(recycler));
        return null;
    }

    private static Object invokeWithViewPosition(Object target, String name, int position) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name, int.class);
                method.setAccessible(true);
                return method.invoke(target, position);
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable error) {
                Log.w("SMusicFP", "ARTWORK_PAGER_METHOD_FAILED " + name, error);
                return null;
            }
        }
        return null;
    }

    private static Object invokeOneArg(Object target, String name, Object argument) {
        if (target == null || argument == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (!method.getName().equals(name) || method.getParameterTypes().length != 1
                    || !method.getParameterTypes()[0].isInstance(argument)) continue;
                try {
                    method.setAccessible(true);
                    return method.invoke(target, argument);
                } catch (Throwable error) {
                    Log.w("SMusicFP", "ARTWORK_PAGER_METHOD_FAILED " + name, error);
                    return null;
                }
            }
        }
        return null;
    }

    private static ImageView findLargestArtwork(View view) {
        ImageView[] best = new ImageView[] {null};
        long[] area = new long[] {0L};
        findLargestArtwork(view, best, area);
        return best[0];
    }

    private static void findLargestArtwork(View view, ImageView[] best, long[] area) {
        if (view == null) return;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            long candidateArea = (long) image.getWidth() * (long) image.getHeight();
            if (image.getVisibility() == View.VISIBLE && image.isAttachedToWindow()
                && image.getAlpha() > 0.1f && image.getDrawable() != null
                && image.getWidth() > 0 && image.getHeight() > 0
                && candidateArea > area[0]) {
                Drawable drawable = image.getDrawable();
                if (drawable instanceof android.graphics.drawable.BitmapDrawable) {
                    Bitmap candidate = ((android.graphics.drawable.BitmapDrawable) drawable).getBitmap();
                    if (candidate == null || candidate.isRecycled()) return;
                }
                best[0] = image;
                area[0] = candidateArea;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findLargestArtwork(group.getChildAt(i), best, area);
            }
        }
    }

    private static Bitmap snapshotArtwork(ImageView source) {
        if (source == null || source.getDrawable() == null) return null;
        Drawable original = source.getDrawable();
        int intrinsicWidth = original.getIntrinsicWidth();
        int intrinsicHeight = original.getIntrinsicHeight();
        if (intrinsicWidth <= 0 || intrinsicHeight <= 0) {
            intrinsicWidth = Math.max(1, source.getWidth());
            intrinsicHeight = Math.max(1, source.getHeight());
        }
        float scale = Math.min(1.0f, 960.0f / Math.max(intrinsicWidth, intrinsicHeight));
        int targetWidth = Math.max(1, Math.round(intrinsicWidth * scale));
        int targetHeight = Math.max(1, Math.round(intrinsicHeight * scale));
        Bitmap bitmap = null;
        Drawable drawable = original;
        Rect previousBounds = new Rect(original.getBounds());
        try {
            Drawable.ConstantState constantState = original.getConstantState();
            if (constantState != null) {
                drawable = constantState.newDrawable(source.getResources()).mutate();
            }
            bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, targetWidth, targetHeight);
            drawable.draw(canvas);
            return bitmap;
        } catch (RuntimeException error) {
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            Log.e("SMusicFP", "ALBUM_ART_SNAPSHOT_FAILED; attempting measured ImageView", error);
            int width = Math.max(1, source.getWidth());
            int height = Math.max(1, source.getHeight());
            try {
                bitmap = Bitmap.createBitmap(Math.min(width, 960), Math.min(height, 960),
                    Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                drawable = source.getDrawable();
                Rect oldBounds = new Rect(drawable.getBounds());
                drawable.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
                drawable.draw(canvas);
                drawable.setBounds(oldBounds);
                return bitmap;
            } catch (RuntimeException fallbackError) {
                if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
                Log.e("SMusicFP", "ALBUM_ART_FALLBACK_SNAPSHOT_FAILED", fallbackError);
                return null;
            }
        } finally {
            if (drawable == original) original.setBounds(previousBounds);
        }
    }

    /**
     * Android 12+ blur is resolved reflectively so the extension remains compatible
     * with the repository's Android API 26 verification signature.
     */
    private static void applyBlurEffectCompat(View view, float radiusPx) {
        if (Build.VERSION.SDK_INT < 31 || view == null) return;
        try {
            Class<?> effectClass = Class.forName("android.graphics.RenderEffect");
            Class<?> tileModeClass = Class.forName("android.graphics.Shader$TileMode");
            Object clamp = tileModeClass.getField("CLAMP").get(null);
            Method create = effectClass.getMethod(
                "createBlurEffect", float.class, float.class, tileModeClass
            );
            Object effect = create.invoke(null, radiusPx, radiusPx, clamp);
            Method setEffect = View.class.getMethod("setRenderEffect", effectClass);
            setEffect.invoke(view, effect);
        } catch (Throwable error) {
            Log.e("SMusicFP", "BLUR_EFFECT_FAILED; using palette gradient", error);
        }
    }

    private static int mixColor(int color, int target, float amount) {
        float inverse = 1.0f - amount;
        return Color.rgb(
            Math.round(Color.red(color) * inverse + Color.red(target) * amount),
            Math.round(Color.green(color) * inverse + Color.green(target) * amount),
            Math.round(Color.blue(color) * inverse + Color.blue(target) * amount)
        );
    }

    private static int extractAccentColor(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return Color.rgb(38, 133, 154);
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float bestScore = -1.0f;
        int best = Color.rgb(38, 133, 154);
        float[] hsv = new float[3];
        int stepX = Math.max(1, width / 28);
        int stepY = Math.max(1, height / 28);
        for (int y = stepY / 2; y < height; y += stepY) {
            for (int x = stepX / 2; x < width; x += stepX) {
                int color = bitmap.getPixel(x, y);
                Color.colorToHSV(color, hsv);
                if (hsv[2] < 0.18f || hsv[2] > 0.92f) continue;
                float score = hsv[1] * (1.0f - Math.abs(hsv[2] - 0.56f));
                if (score > bestScore) {
                    bestScore = score;
                    best = color;
                }
            }
        }
        // Keep the sampled artwork hue; do not bias warm album covers toward teal.
        return best;
    }

    private static int extractMutedColor(Bitmap bitmap, int accentFallback) {
        if (bitmap == null || bitmap.isRecycled()) {
            return mixColor(accentFallback, Color.BLACK, 0.36f);
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int stepX = Math.max(1, width / 24);
        int stepY = Math.max(1, height / 24);
        long red = 0L;
        long green = 0L;
        long blue = 0L;
        long count = 0L;
        float[] hsv = new float[3];
        for (int y = stepY / 2; y < height; y += stepY) {
            for (int x = stepX / 2; x < width; x += stepX) {
                int pixel = bitmap.getPixel(x, y);
                if (Color.alpha(pixel) < 80) continue;
                Color.colorToHSV(pixel, hsv);
                if (hsv[2] < 0.12f || hsv[2] > 0.86f) continue;
                // Muted palette sample: keep low-to-mid saturation pixels and
                // avoid pure black/white highlights skewing the ambient gradient.
                if (hsv[1] > 0.62f) continue;
                red += Color.red(pixel);
                green += Color.green(pixel);
                blue += Color.blue(pixel);
                count++;
            }
        }
        if (count == 0L) return mixColor(accentFallback, Color.BLACK, 0.36f);
        int average = Color.rgb((int) (red / count), (int) (green / count),
            (int) (blue / count));
        float[] result = new float[3];
        Color.colorToHSV(average, result);
        result[1] = Math.min(0.70f, result[1] + 0.12f);
        result[2] = Math.max(0.20f, Math.min(0.48f, result[2] * 0.88f));
        return Color.HSVToColor(result);
    }

    private static Drawable makeBackdropScrim(int accent, int muted) {
        int base = Color.rgb(10, 15, 22);
        int shadow = mixColor(muted, base, 0.82f);
        int vivid = mixColor(accent, base, 0.48f);
        int lowerGlow = mixColor(muted, base, 0.52f);
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] {
            shadow, vivid, lowerGlow, base
        });
    }

    /**
     * Opaque equivalent of the dynamic player scrim. Applying this to the content
     * host ancestors makes the status-bar band reveal the same palette rather than
     * a transparent window over Samsung's default black parent background.
     */
    private static Drawable makeEdgeToEdgeBackdrop(int accent, int muted) {
        int base = Color.rgb(10, 15, 22);
        int shadow = mixColor(muted, base, 0.78f);
        int primaryGlow = mixColor(accent, base, 0.46f);
        int secondaryGlow = mixColor(muted, base, 0.48f);
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] {
            shadow, primaryGlow, secondaryGlow, base
        });
    }

    private static void applyEdgeToEdgeBackdropToAncestors(
        PlayerState state, int accent, int muted
    ) {
        if (state == null) return;
        ViewGroup root = state.root.get();
        if (root == null) return;

        Drawable rootGradient = makeEdgeToEdgeBackdrop(accent, muted);
        setRecordedBackground(state, root, rootGradient);
        if (state.backdropLayer != null) {
            state.backdropLayer.setBackground(makeEdgeToEdgeBackdrop(accent, muted));
        }

        // The OEM hierarchy is controller_root -> ContentFrameLayout ->
        // FitWindowsFrameLayout -> DecorView. The two content hosts cover the
        // status-bar band too, so both receive the same live palette gradient.
        Activity activity = findActivity(root.getContext());
        View decor = activity == null || activity.getWindow() == null
            ? null : activity.getWindow().getDecorView();
        View current = root;
        int depth = 0;
        boolean decorPainted = false;
        while (current.getParent() instanceof View && depth < 8) {
            View ancestor = (View) current.getParent();
            setRecordedBackground(state, ancestor, makeEdgeToEdgeBackdrop(accent, muted));
            current = ancestor;
            depth++;
            if (ancestor == decor) {
                decorPainted = true;
                break;
            }
        }
        if (decor != null && !decorPainted) {
            setRecordedBackground(state, decor, makeEdgeToEdgeBackdrop(accent, muted));
        }

        ViewGroup sceneHost = state.sceneHost.get();
        if (sceneHost != null && sceneHost != root) {
            // sceneHost can be one of the recorded ancestors; setRecordedBackground
            // preserves its original drawable only once even across palette frames.
            setRecordedBackground(state, sceneHost, makeEdgeToEdgeBackdrop(accent, muted));
        }
    }

    private static Drawable makeArtworkCardBackground(int accent) {
        int top = mixColor(accent, Color.rgb(224, 232, 236), 0.58f);
        int bottom = mixColor(accent, Color.rgb(90, 112, 124), 0.40f);
        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {
                Color.argb(220, Color.red(top), Color.green(top), Color.blue(top)),
                Color.argb(190, Color.red(bottom), Color.green(bottom), Color.blue(bottom))
            }
        );
        background.setCornerRadius(30.0f);
        background.setStroke(1, Color.argb(58, 255, 255, 255));
        return background;
    }

    private static void applyArtworkPalette(PlayerState state, Bitmap bitmap) {
        if (state == null || bitmap == null || bitmap.isRecycled()) return;
        int accent = extractAccentColor(bitmap);
        int muted = extractMutedColor(bitmap, accent);
        animateArtworkPalette(state, accent, muted);
        if (state.artworkCard != null) {
            state.artworkCard.setBackgroundColor(Color.TRANSPARENT);
        }
        View background = state.backgroundContainer;
        if (background != null) background.setBackgroundColor(Color.TRANSPARENT);
    }

    private static void animateArtworkPalette(
        PlayerState state, int targetAccent, int targetMuted
    ) {
        int startAccent = state.artworkAccentColor;
        int startMuted = state.artworkMutedColor;
        if (state.paletteAnimator != null) {
            ValueAnimator previous = state.paletteAnimator;
            state.paletteAnimator = null;
            previous.cancel();
        }
        ArgbEvaluator evaluator = new ArgbEvaluator();
        ValueAnimator animator = ValueAnimator.ofFloat(0.0f, 1.0f);
        animator.setDuration(500L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> {
            float fraction = (Float) value.getAnimatedValue();
            int accent = (Integer) evaluator.evaluate(fraction, startAccent, targetAccent);
            int muted = (Integer) evaluator.evaluate(fraction, startMuted, targetMuted);
            state.artworkAccentColor = accent;
            state.artworkMutedColor = muted;
            applyBackdropPaletteFrame(state, accent, muted);
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (state.paletteAnimator == animator) {
                    state.artworkAccentColor = targetAccent;
                    state.artworkMutedColor = targetMuted;
                    applyBackdropPaletteFrame(state, targetAccent, targetMuted);
                    state.paletteAnimator = null;
                }
            }
        });
        state.paletteAnimator = animator;
        animator.start();
    }

    private static void applyBackdropPaletteFrame(
        PlayerState state, int accent, int muted
    ) {
        Drawable gradient = makeBackdropScrim(accent, muted);
        if (state.backdropScrim != null) {
            state.backdropScrim.setBackground(gradient.getConstantState() == null
                ? gradient : gradient.getConstantState().newDrawable().mutate());
        }
        applyEdgeToEdgeBackdropToAncestors(state, accent, muted);
        if (state.backgroundContainer != null) {
            state.backgroundContainer.setBackgroundColor(Color.TRANSPARENT);
        }
        if (state.ambientGlow != null) state.ambientGlow.setPalette(accent, muted);
        if (state.artworkGlow != null) state.artworkGlow.setColor(accent);
        Context context = state.surface == null ? null : state.surface.getContext();
        if (context != null && state.lyricsCard != null) {
            state.lyricsCard.setBackground(liquidGlassBackground(
                context, dp(context, 46), accent
            ));
        }
        if (context != null && state.transportDock != null) {
            state.transportDock.setBackground(liquidGlassBackground(
                context, dp(context, 38), accent
            ));
        }
    }

    private static TextView makeTimeLabel(Context context, int gravity) {
        TextView label = new TextView(context);
        label.setGravity(gravity | Gravity.CENTER_VERTICAL);
        label.setTextColor(Color.argb(205, 221, 229, 237));
        label.setTextSize(10.5f);
        label.setTypeface(android.graphics.Typeface.create(
            "sans-serif-medium", android.graphics.Typeface.NORMAL
        ));
        return label;
    }

    private static Drawable liquidGlassBackground(
        Context context, int radius, int tintColor
    ) {
        int top = mixColor(Color.WHITE, tintColor, 0.12f);
        int middle = mixColor(Color.WHITE, tintColor, 0.16f);
        int bottom = mixColor(Color.WHITE, tintColor, 0.18f);
        GradientDrawable drawable = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {
                Color.argb(44, Color.red(top), Color.green(top), Color.blue(top)),
                Color.argb(28, Color.red(middle), Color.green(middle), Color.blue(middle)),
                Color.argb(14, Color.red(bottom), Color.green(bottom), Color.blue(bottom))
            }
        );
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(radius);
        drawable.setStroke(dp(context, 1), Color.argb(72, 255, 255, 255));
        return drawable;
    }

    private static Drawable glassBackground(int fill, int stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {fill, Color.argb(Color.alpha(fill) + 10, Color.red(fill),
                Color.green(fill), Color.blue(fill))}
        );
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(radius);
        drawable.setStroke(Math.max(1, radius / 24), stroke);
        return drawable;
    }

    private static Drawable createRoundedProgress(Context context) {
        int height = Math.max(1, dp(context, 4));
        GradientDrawable track = new GradientDrawable();
        track.setColor(Color.argb(66, 255, 255, 255));
        track.setCornerRadius(height / 2f);
        GradientDrawable progress = new GradientDrawable();
        progress.setColor(Color.argb(242, 245, 249, 253));
        progress.setCornerRadius(height / 2f);
        LayerDrawable layers = new LayerDrawable(new Drawable[] {
            track,
            new ClipDrawable(progress, Gravity.START, ClipDrawable.HORIZONTAL)
        });
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        for (int i = 0; i < 2; i++) {
            layers.setLayerWidth(i, -1);
            layers.setLayerHeight(i, height);
            layers.setLayerGravity(i, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        }
        return layers;
    }

    private static Drawable createThumb(Context context) {
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setCornerRadius(dp(context, 8));
        thumb.setColor(Color.argb(242, 245, 249, 253));
        thumb.setStroke(dp(context, 1), Color.argb(190, 255, 255, 255));
        thumb.setSize(dp(context, 16), dp(context, 16));
        return thumb;
    }

    private static ViewOutlineProvider roundOutline(final float radius) {
        return new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (view.getWidth() <= 0 || view.getHeight() <= 0) {
                    outline.setEmpty();
                    return;
                }
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        };
    }

    private static ViewGroup.LayoutParams createSurfaceLayoutParams(
        Context context, ViewGroup parent, int topInsetPx
    ) {
        if (parent == null) {
            Log.e("SMusicFP", "LAYOUT_PARAMS parent=null");
            return null;
        }

        if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.TOP | Gravity.START
            );
            params.topMargin = topInsetPx;
            params.bottomMargin = dp(context, 6);
            Log.i("SMusicFP", "LAYOUT_PARAMS FrameLayout MATCH_PARENTxMATCH_PARENT"
                + " marginsTop=" + params.topMargin
                + " marginsBottom=" + params.bottomMargin);
            return params;
        }

        if (isConstraintLayoutContainer(parent)) {
            try {
                Class<?> paramsClass = findConstraintLayoutParamsClass(parent);
                if (paramsClass == null) {
                    Log.e("SMusicFP", "LAYOUT_PARAMS no ConstraintLayout.LayoutParams class"
                        + " parent=" + describeView(parent)
                        + " children=" + parent.getChildCount());
                    return new ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    );
                }
                Constructor<?> constructor =
                    paramsClass.getConstructor(int.class, int.class);
                ViewGroup.LayoutParams params = (ViewGroup.LayoutParams) constructor.newInstance(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                );
                params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                params.height = ViewGroup.LayoutParams.MATCH_PARENT;
                setConstraint(params, "leftToLeft", 0);
                setConstraint(params, "rightToRight", 0);
                setConstraint(params, "topToTop", 0);
                setConstraint(params, "bottomToBottom", 0);
                if (params instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams margins =
                        (ViewGroup.MarginLayoutParams) params;
                    margins.topMargin = topInsetPx;
                    margins.bottomMargin = dp(context, 6);
                }
                Log.i("SMusicFP", "LAYOUT_PARAMS ConstraintLayout class="
                    + params.getClass().getName()
                    + " MATCH_PARENTxMATCH_PARENT"
                    + " marginsTop=" + topInsetPx
                    + " marginsBottom=" + dp(context, 6));
                return params;
            } catch (Throwable error) {
                Log.e("SMusicFP", "LAYOUT_PARAMS ConstraintLayout creation failed; "
                    + "using MATCH_PARENT generic params parent=" + describeView(parent), error);
                return new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                );
            }
        }

        Log.e("SMusicFP", "LAYOUT_PARAMS unsupported parent=" + describeView(parent));
        return null;
    }

    private static Class<?> findConstraintLayoutParamsClass(ViewGroup parent) {
        // Prefer the actual LayoutParams class already used by this Samsung parent.
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            ViewGroup.LayoutParams childParams = child.getLayoutParams();
            if (childParams == null) continue;
            Class<?> type = childParams.getClass();
            while (type != null) {
                if (type.getName().endsWith("ConstraintLayout$LayoutParams")) {
                    return type;
                }
                type = type.getSuperclass();
            }
        }
        try {
            return Class.forName(
                "androidx.constraintlayout.widget.ConstraintLayout$LayoutParams",
                true, parent.getClass().getClassLoader()
            );
        } catch (ClassNotFoundException classFromParentMissing) {
            Log.e("SMusicFP", "LAYOUT_PARAMS parent class loader could not resolve "
                + "ConstraintLayout.LayoutParams; trying extension class loader",
                classFromParentMissing);
            try {
                return Class.forName(
                    "androidx.constraintlayout.widget.ConstraintLayout$LayoutParams",
                    true, FullPlayerReplacementExtension.class.getClassLoader()
                );
            } catch (ClassNotFoundException missing) {
                Log.e("SMusicFP", "LAYOUT_PARAMS ConstraintLayout params class not on classpath",
                    missing);
                return null;
            }
        }
    }

    private static void setConstraint(Object params, String fieldName, int value)
        throws ReflectiveOperationException {
        Field field = params.getClass().getField(fieldName);
        field.setInt(params, value);
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static String formatTime(int milliseconds) {
        int totalSeconds = Math.max(0, milliseconds) / 1000;
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds / 60) % 60;
        int seconds = totalSeconds % 60;
        if (hours > 0) {
            return hours + ":" + twoDigits(minutes) + ":" + twoDigits(seconds);
        }
        return (totalSeconds / 60) + ":" + twoDigits(seconds);
    }

    private static String twoDigits(int value) {
        return value < 10 ? "0" + value : Integer.toString(value);
    }

    private static void runOnMain(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) runnable.run();
        else MAIN.post(runnable);
    }
}
