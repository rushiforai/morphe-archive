package dev.materialtidal.extension.tidal.player;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.AsyncListDiffer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.jam.JamAvatarCache;
import dev.materialtidal.extension.tidal.jam.JamBottomSheet;
import dev.materialtidal.extension.tidal.jam.JamModels;
import dev.materialtidal.extension.tidal.jam.JamSessionManager;
import dev.materialtidal.extension.tidal.jam.JamTidalBridge;
import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapeViews;
import dev.materialtidal.extension.tidal.settings.PatchSettingsIcons;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.AddToQueueDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.ClearQueueDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.DragIndicatorDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.MoreToCloseDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.MoreVertDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.PlayingEqualizerDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.PlaylistAddDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.RefreshIconDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.RepeatDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.ShuffleDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.SleepTimerDrawable;
import dev.materialtidal.extension.tidal.player.ExpressivePlayQueueIcons.SourceQueueDrawable;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit.ExpressivePalette;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit.PaletteTransitionController;
import dev.materialtidal.extension.tidal.sheets.ExpressiveSheetsBridge;
import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.ExpressiveLoadingIndicatorDrawable;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Coordinates the Material 3 Expressive redesign for TIDAL's Play Queue bottom sheet
 * ({@code com.aspiro.wamp.nowplaying.view.playqueue.c}) and Suggested Tracks tab
 * ({@code com.aspiro.wamp.nowplaying.view.suggestions.a}):
 * <ul>
 *     <li>Floating 32dp top-rounded bottom sheet with cross-window backdrop blur, drag handle,
 *         velocity-tracked swipe-to-dismiss, and reduced-motion-safe M3 spring physics.</li>
 *     <li>Context-aware display header switching smoothly between Queue ("Up next" + live count +
 *         source pill) and Suggested Tracks ("Suggested" + non-overlapping Refresh pill).</li>
 *     <li>Segmented grouped list containers (22dp outer / 6dp inner corners, clean tonal surface,
 *         zero border noise) paired with a distinct 26dp spotlight Currently Playing card with
 *         animated vertical equalizer bars.</li>
 *     <li>Expressive Suggested Tracks rows with 38dp tonal primaryContainer "+" add-to-queue
 *         buttons that confirm taps with a brief checkmark morph.</li>
 *     <li>Connected M3 Expressive floating split toolbar (Shuffle / Repeat / Sleep Timer morphing
 *         color + corner shape, plus detached tertiary overflow morphing "•••" <-> "×") with
 *         semantic stacked actions (destructive errorContainer Clear queue + primaryAccent Save
 *         as playlist).</li>
 * </ul>
 */
final class ExpressivePlayQueueController {

    private static final int GROUP_SINGLE = 0;
    private static final int GROUP_FIRST = 1;
    private static final int GROUP_MIDDLE = 2;
    private static final int GROUP_LAST = 3;

    private static final int TAG_PLAYING_EQ = 0x7A4D5471;
    private static final int TAG_BTN_BG_COLOR = 0x7A4D5473;
    private static final int TAG_BTN_FG_COLOR = 0x7A4D5474;
    private static final int TAG_BTN_CORNER = 0x7A4D547A;
    private static final int TAG_BTN_ANIM = 0x7A4D5475;
    private static final int TAG_ROW_STYLE_SIG = 0x7A4D5476;
    private static final int TAG_ROW_CONSTRAINTS_APPLIED = 0x7A4D5477;
    private static final int TAG_ROW_OPTIONS_BTN = 0x7A4D5478;
    private static final int TAG_EQ_LAYOUT_HOOKED = 0x7A4D5479;
    private static final int TAG_ADD_HOOKED = 0x7A4D547B;
    private static final int TAG_SUGG_DRAG_SAVED_BG = 0x7A4D547C;
    private static final int TAG_JAM_AVATAR_BADGE = 0x7A4D547D;
    private static final int TAG_JAM_BADGE_LAYOUT_HOOKED = 0x7A4D547E;
    private static final int ID_ROW_OPTIONS_BTN = View.generateViewId();

    private static final Interpolator SPRING_SPATIAL = new ExpressiveSpringInterpolator(0.78f, 8.6f);
    private static final Interpolator SPRING_ENTRANCE = new ExpressiveSpringInterpolator(0.90f, 10.6f);
    private static final Interpolator SPRING_BOUNCY = new ExpressiveSpringInterpolator(0.68f, 10.0f);
    private static final Interpolator EFFECTS_SMOOTH = new PathInterpolator(0.20f, 0.0f, 0.0f, 1.0f);
    private static final Interpolator DISMISS_ACCEL = new PathInterpolator(0.32f, 0.0f, 0.80f, 0.16f);

    private static final Paint SWIPE_BG_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint SWIPE_HALO_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF SWIPE_RECT = new RectF();
    private static final Path SWIPE_PATH = new Path();
    private static long lastReorderHapticMs;
    private static int lastReorderFromPos = RecyclerView.NO_POSITION;
    private static int lastReorderToPos = RecyclerView.NO_POSITION;
    private static WeakReference<View> swipeHapticRowRef = new WeakReference<>(null);
    private static boolean swipeThresholdHapticFired;

    static {
        SWIPE_BG_PAINT.setStyle(Paint.Style.FILL);
        SWIPE_HALO_PAINT.setStyle(Paint.Style.FILL);
    }

    private static final WeakHashMap<Object, ExpressivePlayQueueController> BY_FRAGMENT =
            new WeakHashMap<>();
    private static final WeakHashMap<View, ExpressivePlayQueueController> BY_RV =
            new WeakHashMap<>();
    private static volatile WeakReference<ExpressivePlayQueueController> activeControllerRef =
            new WeakReference<>(null);

    private static Method dfGetDialogMethod;
    private static boolean dfDialogMethodResolved;

    private static Method tabSetTabModeMethod;
    private static Method tabSetTabGravityMethod;
    private static Method tabSetIndicatorFullWidthMethod;
    private static Method tabSetIndicatorGravityMethod;
    private static Method tabSetIndicatorAnimModeMethod;
    private static Method tabSetSelectedIndicatorDrawableMethod;
    private static Method tabSetSelectedIndicatorColorMethod;
    private static Method tabSetTextColorsMethod;
    private static Method tabSetRippleColorMethod;
    private static Class<?> tabLayoutClassCached;

    private static Field swipeColorDrawableField;
    private static boolean swipeFieldResolved;

    private static Field clpStartToStartField;
    private static Field clpStartToEndField;
    private static Field clpEndToStartField;
    private static Field clpEndToEndField;
    private static Field clpTopToTopField;
    private static Field clpBottomToBottomField;
    private static Field clpGoneStartMarginField;
    private static Field clpGuideBeginField;
    private static boolean clpFieldsResolved;

    private static Field listAdapterDifferField;
    private static Field differMaxGenField;
    private static Field differListField;
    private static Field differReadOnlyListField;
    private static boolean differFieldsResolved;

    private static Field itemSectionFieldCached;
    private static Field itemPlayQueueFieldCached;
    private static int cachedHistorySection = Integer.MIN_VALUE;
    private static int cachedCurrentSection = Integer.MIN_VALUE;
    private static boolean sectionMetaResolved;

    private final Context context;
    private final float density;
    private final View rootView;
    private final Object dialogFragment;

    private final int idArtwork;
    private final int idTitle;
    private final int idArtistName;
    private final int idMoveButton;
    private final int idOptions;
    private final int idExplicit;
    private final int idExtraIcon;
    private final int idVideoIcon;
    private final int idAiIcon;
    private final int idPayToStreamIcon;
    private final int idAdd;
    private final int idQualityBadge;
    private final int idLeftGuide;
    private final int idPlaceholder;
    private final int idDuration;

    private ImageView nowPlayingBg;
    private PlayQueueBackdropScrimView backdropScrimView;
    private ViewGroup toolbar;
    private ViewGroup tabLayout;
    private Object tabSelectionListener;
    private Class<?> tabSelectionListenerType;
    private RecyclerView playQueueRv;
    private RecyclerView suggestionsRv;
    private View suggestionsContainer;
    private TextView suggestionsRefreshBtn;
    private ProgressBar suggestionsProgressBar;
    private View suggestionsPlaceholder;
    private RecyclerView.Adapter<?> observedSuggestionsAdapter;
    private RecyclerView.AdapterDataObserver suggestionsObserver;
    private View.OnLayoutChangeListener refreshLayoutListener;

    private GradientDrawable sheetRootBg;
    private GradientDrawable tabContainerBg;
    private GradientDrawable tabIndicatorPill;
    private Drawable tabIndicatorDrawable;
    private int lastTabUnselectedColor;
    private int lastTabSelectedColor;

    private final PaletteTransitionController paletteCtrl =
            new PaletteTransitionController(this::syncAllColors);
    private final ExpressivePalette activePalette = paletteCtrl.active;
    private boolean destroyed;
    private boolean dismissing;
    private boolean entranceAnimated;
    private boolean isPlayingNow;
    private boolean isDraggingItem;
    private boolean isOnSuggestionsTab;
    private WeakReference<View> draggedRowRef = new WeakReference<>(null);
    private int draggedAdapterPos = RecyclerView.NO_POSITION;
    private int draggedSection = Integer.MIN_VALUE;
    private ViewTreeObserver.OnPreDrawListener dragMovePreDrawListener;
    private RecyclerView.ItemAnimator savedItemAnimator;
    private boolean itemAnimatorSuspended;

    // Bottom-sheet chrome
    private Dialog hostDialog;
    private Window dialogWindow;
    private float targetDimAmount = 0.27f;
    private ValueAnimator dimAnimator;
    private ValueAnimator sheetSpringAnim;
    private ViewTreeObserver.OnPreDrawListener entrancePreDrawListener;
    private int entrancePreDrawSkips;
    private GradientDrawable handleDrawable;
    private View.OnLayoutChangeListener handleLayoutListener;
    private RecyclerView.AdapterDataObserver adapterObserver;
    private RecyclerView.Adapter<?> observedAdapter;
    private ViewTreeObserver.OnGlobalLayoutListener globalListener;
    private String lastTitle = "";
    private String lastSubtitle = "";
    private String appliedToolbarTitle = "";
    private String appliedToolbarSubtitle = "";
    private String lastSourceLabel = "";

    // Top-right context pills (Source pill on Queue tab, Jam pill when Jam is active, Refresh pill on Suggestions tab)
    private LinearLayout sourceChip;
    private ImageView sourceChipIcon;
    private TextView sourceChipText;
    private SourceQueueDrawable sourceQueueDrawable;

    private LinearLayout jamChip;
    private ImageView jamChipIcon;
    private TextView jamChipText;
    private PatchSettingsIcons.SettingsVectorDrawable jamIconDrawable;
    private final JamSessionManager.StateListener jamStateListener;

    private LinearLayout refreshChip;
    private ImageView refreshChipIcon;
    private TextView refreshChipText;
    private RefreshIconDrawable refreshIconDrawable;

    // Floating dock & semantic stacked menu
    private FrameLayout actionOverlay;
    private View menuScrim;
    private LinearLayout menuColumn;
    private LinearLayout barRow;
    private LinearLayout pillGroup;
    private ImageView btnShuffle;
    private ImageView btnRepeat;
    private ImageView btnSleep;
    private ImageView btnMore;
    private ShuffleDrawable shuffleDrawable;
    private RepeatDrawable repeatDrawable;
    private RepeatDrawable repeatOneDrawable;
    private SleepTimerDrawable sleepTimerOffDrawable;
    private SleepTimerDrawable sleepTimerOnDrawable;
    private MoreToCloseDrawable moreToCloseDrawable;
    private ClearQueueDrawable clearQueueDrawable;
    private PlaylistAddDrawable playlistAddDrawable;
    private ValueAnimator moreMorphAnimator;
    private final LinearLayout[] menuItems = new LinearLayout[2];
    private boolean menuOpen;
    private boolean dockShownForTab = true;
    private boolean lastShuffleActive;
    private boolean lastRepeatActive;
    private boolean lastRepeatOne;
    private boolean lastSleepActive;
    private boolean actionStateInitialized;

    private final Set<PlayingEqualizerDrawable> activeEqDrawables =
            Collections.newSetFromMap(new WeakHashMap<>());

    // ---------------------------------------------------------------------------------------
    // Public / Package-Private Static Hook Entrypoints (called by ExpressivePlayerBridge)
    // ---------------------------------------------------------------------------------------

    static void onPlayQueueViewCreated(Object dialogFragment, View rootView) {
        if (dialogFragment == null || rootView == null || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        ExpressivePlayQueueController prev = BY_FRAGMENT.remove(dialogFragment);
        if (prev != null) {
            prev.onDestroy();
        }
        ExpressivePlayQueueController controller =
                new ExpressivePlayQueueController(dialogFragment, rootView);
        BY_FRAGMENT.put(dialogFragment, controller);
        activeControllerRef = new WeakReference<>(controller);
    }

    static void onPlayQueueDestroyView(Object dialogFragment) {
        if (dialogFragment == null) {
            return;
        }
        ExpressivePlayQueueController controller = BY_FRAGMENT.remove(dialogFragment);
        if (controller != null) {
            controller.onDestroy();
        }
    }

    static void onPlaybackStateChanged(
            boolean shuffleOn,
            String repeatMode,
            boolean playing,
            String sourceName
    ) {
        ExpressivePlayQueueController ctrl = activeControllerRef.get();
        if (ctrl == null || ctrl.destroyed) {
            return;
        }
        ctrl.rootView.post(() -> {
            if (ctrl.destroyed) {
                return;
            }
            ctrl.isPlayingNow = playing;
            ctrl.updatePlayingEqState();
            ctrl.applyActionState(shuffleOn, repeatMode, ExpressivePlayerBridge.isSleepTimerActiveNow(), true);
            if (sourceName != null && !sourceName.trim().isEmpty()) {
                ctrl.updateSourceChipText(sourceName.trim());
            }
        });
    }

    static void onPlayQueueHeaderBound(View itemView) {
        if (itemView == null || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        resetRowTransforms(itemView);
        ExpressivePlayQueueController ctrl = findControllerForView(itemView);
        if (ctrl != null && !ctrl.destroyed) {
            ctrl.styleHeaderRow(itemView);
        } else {
            styleHeaderRowWithPalette(itemView, ExpressiveMediaStyleKit.buildMonetPalette(),
                    itemView.getContext().getResources().getDisplayMetrics().density,
                    ExpressiveMediaStyleKit.getId(itemView.getContext(), "title"),
                    ExpressiveMediaStyleKit.getId(itemView.getContext(), "options"),
                    false);
        }
    }

    static void onPlayQueueItemBound(View itemView) {
        if (itemView == null || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        ExpressivePlayQueueController ctrl = findControllerForView(itemView);
        if (ctrl == null || !ctrl.isDraggedRow(itemView)) {
            resetRowTransforms(itemView);
        }
        if (ctrl != null && !ctrl.destroyed) {
            ctrl.styleQueueItemRow(itemView, false);
            if (ctrl.isDraggingItem && !ctrl.isDraggedRow(itemView)) {
                itemView.setTranslationY(ctrl.computeDragGapOffsetY(itemView));
            }
        } else {
            styleQueueItemRowFallback(itemView, ExpressiveMediaStyleKit.buildMonetPalette(), false);
        }
    }

    static void onPlayQueueSuggestionsViewCreated(Object fragment, View rootView) {
        if (rootView == null || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        ExpressivePlayQueueController ctrl = activeControllerRef.get();
        if (ctrl != null && !ctrl.destroyed) {
            ctrl.attachSuggestionsView(rootView);
        } else {
            styleSuggestionsStandalone(rootView, ExpressiveMediaStyleKit.buildMonetPalette());
        }
    }

    static void onPlayQueueSuggestionBound(View itemView) {
        if (itemView == null || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        resetRowTransforms(itemView);
        ExpressivePlayQueueController ctrl = findControllerForView(itemView);
        if (ctrl != null && !ctrl.destroyed) {
            ctrl.styleQueueItemRow(itemView, true);
        } else {
            styleQueueItemRowFallback(itemView, ExpressiveMediaStyleKit.buildMonetPalette(), true);
        }
    }

    static void onPlayQueueChildDraw(
            Canvas canvas,
            RecyclerView rv,
            RecyclerView.ViewHolder vh,
            float dX,
            float dY,
            int actionState,
            boolean isCurrentlyActive
    ) {
        if (canvas == null || vh == null || vh.itemView == null
                || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        View row = vh.itemView;
        if (actionState != ItemTouchHelper.ACTION_STATE_SWIPE || Math.abs(dX) < 1f) {
            if (swipeHapticRowRef.get() == row && Math.abs(dX) < 1f) {
                swipeHapticRowRef = new WeakReference<>(null);
                swipeThresholdHapticFired = false;
            }
            return;
        }

        Context ctx = row.getContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        float width = Math.max(1f, row.getWidth());
        float thresholdPx = width * 0.50f;
        float progress = Math.min(1f, Math.abs(dX) / thresholdPx);
        boolean activated = Math.abs(dX) >= thresholdPx;

        if (swipeHapticRowRef.get() != row) {
            swipeHapticRowRef = new WeakReference<>(row);
            swipeThresholdHapticFired = false;
        }
        if (activated && !swipeThresholdHapticFired && isCurrentlyActive) {
            swipeThresholdHapticFired = true;
            row.performHapticFeedback(
                    Build.VERSION.SDK_INT >= 34
                            ? HapticFeedbackConstants.SEGMENT_TICK
                            : HapticFeedbackConstants.CLOCK_TICK);
        } else if (!activated && progress < 0.72f) {
            swipeThresholdHapticFired = false;
        }

        boolean lightMode = MaterialYouColorEngine.isLightMode(ctx);
        int cardBg = resolveCardBg(lightMode);
        int containerBg = lightMode ? 0xFFFFDAD6 : MaterialYouColorEngine.getErrorContainer();
        int containerFg = lightMode ? 0xFF93000A : MaterialYouColorEngine.getOnErrorContainer();
        int activeBg = lightMode ? 0xFFBA1A1A : MaterialYouColorEngine.getError();
        int activeFg = lightMode ? 0xFFFFFFFF : 0xFF690005;

        int neutralSlot = MaterialYouColorEngine.blendRgb(cardBg, containerBg, 0.35f);
        int bgColor;
        int fgColor;
        if (activated) {
            bgColor = activeBg;
            fgColor = activeFg;
        } else {
            float ramp = Math.min(1f, progress * 0.90f);
            bgColor = MaterialYouColorEngine.blendRgb(neutralSlot, containerBg, ramp);
            fgColor = MaterialYouColorEngine.blendRgb(
                    ensureContrast(MaterialYouColorEngine.getOnSurfaceVariant(), bgColor, 4.5),
                    containerFg,
                    ramp);
        }

        float insetH = ExpressiveMediaStyleKit.dp(d, 14f);
        float insetV = ExpressiveMediaStyleKit.dpf(d, 1.5f);
        float ty = row.getTranslationY();
        float slotLeft = row.getLeft() + insetH;
        float slotRight = row.getRight() - insetH;
        float slotTop = row.getTop() + ty + insetV;
        float slotBottom = row.getBottom() + ty - insetV;
        if (slotRight - slotLeft <= 16f * d || slotBottom <= slotTop) {
            return;
        }

        ExpressivePlayQueueController ctrl = (rv != null) ? BY_RV.get(rv) : findControllerForView(row);
        int groupPos = (ctrl != null && !ctrl.destroyed)
                ? ctrl.computeGroupPosition(row, false)
                : GROUP_SINGLE;
        float[] radii = resolveRowCornerRadii(d, false, false, groupPos);
        SWIPE_RECT.set(slotLeft, slotTop, slotRight, slotBottom);
        SWIPE_PATH.reset();
        SWIPE_PATH.addRoundRect(SWIPE_RECT, radii, Path.Direction.CW);

        SWIPE_BG_PAINT.setColor(bgColor);
        canvas.drawPath(SWIPE_PATH, SWIPE_BG_PAINT);

        float revealedW = Math.max(0f, Math.abs(dX) - insetH);
        float iconInset = Math.min(34f * d, Math.max(24f * d, revealedW * 0.5f));
        float iconCx = (dX < 0f) ? (slotRight - iconInset) : (slotLeft + iconInset);
        float iconCy = (slotTop + slotBottom) * 0.5f;

        float alphaFrac = Math.min(1f, Math.max(0f, (progress - 0.06f) / 0.34f));
        int alpha = Math.round(255f * alphaFrac);
        if (alpha <= 2) {
            return;
        }
        int iconColor = MaterialYouColorEngine.withAlpha(fgColor, alpha);
        float iconScale = 0.78f + 0.22f * progress + (activated ? 0.10f : 0f);
        float lidOpen = activated ? 1f : Math.max(0f, (progress - 0.55f) / 0.45f);

        canvas.save();
        canvas.clipPath(SWIPE_PATH);
        if (activated) {
            SWIPE_HALO_PAINT.setColor(MaterialYouColorEngine.withAlpha(fgColor, Math.round(0x28 * alphaFrac)));
            canvas.drawCircle(iconCx, iconCy, 20f * d, SWIPE_HALO_PAINT);
        }
        canvas.translate(iconCx, iconCy);
        canvas.scale(iconScale, iconScale);
        ExpressivePlayQueueIcons.drawTrashDeleteIcon(canvas, 0f, 0f, 22f * d, iconColor, lidOpen);
        canvas.restore();
    }

    static void onPlayQueueSwipeCallbackInit(Object callback) {
        if (callback == null || !MaterialYouConfig.isExpressivePlayQueueEnabled()) {
            return;
        }
        try {
            if (!swipeFieldResolved) {
                swipeFieldResolved = true;
                for (Field f : callback.getClass().getDeclaredFields()) {
                    if (ColorDrawable.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        swipeColorDrawableField = f;
                        break;
                    }
                }
            }
            if (swipeColorDrawableField != null) {
                int errColor = MaterialYouColorEngine.getError();
                Object val = swipeColorDrawableField.get(callback);
                if (val instanceof ColorDrawable) {
                    ((ColorDrawable) val).setColor(errColor);
                } else {
                    swipeColorDrawableField.set(callback, new ColorDrawable(errColor));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static void onPlayQueueSyncMove(
            ListAdapter<?, ?> adapter,
            List<?> newList,
            RecyclerView.ViewHolder source,
            RecyclerView.ViewHolder target
    ) {
        onPlayQueueSyncMove(adapter, newList, source, target, null);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void onPlayQueueSyncMove(
            ListAdapter<?, ?> adapter,
            List<?> newList,
            RecyclerView.ViewHolder source,
            RecyclerView.ViewHolder target,
            Runnable commitCallback
    ) {
        if (adapter == null || newList == null) {
            return;
        }
        if (source == null || target == null) {
            submitQueueListFallback(adapter, newList, commitCallback);
            return;
        }
        ExpressivePlayQueueController active = activeControllerRef.get();
        if (active != null && !active.destroyed) {
            active.isDraggingItem = true;
        }

        final int fromPos;
        final int toPos;
        try {
            fromPos = source.getAbsoluteAdapterPosition();
            toPos = target.getAbsoluteAdapterPosition();
        } catch (Throwable ignored) {
            submitQueueListFallback(adapter, newList, commitCallback);
            return;
        }

        boolean differUpdated = false;
        try {
            if (!differFieldsResolved) {
                differFieldsResolved = true;
                listAdapterDifferField = ListAdapter.class.getDeclaredField("mDiffer");
                listAdapterDifferField.setAccessible(true);
                differMaxGenField = AsyncListDiffer.class.getDeclaredField("mMaxScheduledGeneration");
                differMaxGenField.setAccessible(true);
                differListField = AsyncListDiffer.class.getDeclaredField("mList");
                differListField.setAccessible(true);
                differReadOnlyListField = AsyncListDiffer.class.getDeclaredField("mReadOnlyList");
                differReadOnlyListField.setAccessible(true);
            }
            Object differ = listAdapterDifferField.get(adapter);
            if (differ != null) {
                RecyclerView rv = (active != null && !active.destroyed) ? active.playQueueRv : null;
                LinearLayoutManager llm = (rv != null && rv.getLayoutManager() instanceof LinearLayoutManager)
                        ? (LinearLayoutManager) rv.getLayoutManager()
                        : null;
                int savedFirstPos = RecyclerView.NO_POSITION;
                int savedFirstOffset = 0;
                if (llm != null && fromPos != RecyclerView.NO_POSITION && toPos != RecyclerView.NO_POSITION) {
                    int fp = llm.findFirstVisibleItemPosition();
                    if (fp != RecyclerView.NO_POSITION && (fromPos <= fp + 1 || toPos <= fp + 1)) {
                        View firstView = llm.findViewByPosition(fp);
                        if (firstView != null) {
                            savedFirstPos = fp;
                            savedFirstOffset = firstView.getTop() - rv.getPaddingTop();
                        }
                    }
                }

                IdentityHashMap<View, Float> beforeVisualTops = new IdentityHashMap<>();
                if (rv != null && fromPos != RecyclerView.NO_POSITION
                        && toPos != RecyclerView.NO_POSITION && fromPos != toPos) {
                    for (int i = 0; i < rv.getChildCount(); i++) {
                        View c = rv.getChildAt(i);
                        if (c != null && (active == null || !active.isDraggedRow(c))) {
                            beforeVisualTops.put(c, c.getTop() + c.getTranslationY());
                        }
                    }
                }

                int gen = differMaxGenField.getInt(differ);
                differMaxGenField.setInt(differ, gen + 1);
                differListField.set(differ, newList);
                differReadOnlyListField.set(differ, Collections.unmodifiableList(newList));
                differUpdated = true;
                if (active != null && !active.destroyed && toPos != RecyclerView.NO_POSITION) {
                    active.draggedAdapterPos = toPos;
                    if (active.draggedSection == Integer.MIN_VALUE) {
                        active.draggedSection = active.resolveSectionAtPosition(toPos);
                    }
                }
                if (fromPos != RecyclerView.NO_POSITION
                        && toPos != RecyclerView.NO_POSITION
                        && fromPos != toPos) {
                    adapter.notifyItemMoved(fromPos, toPos);
                    if (llm != null && savedFirstPos != RecyclerView.NO_POSITION) {
                        // Keep the top visible anchor pinned so dragging near the top never bounces up/down.
                        llm.scrollToPositionWithOffset(savedFirstPos, savedFirstOffset);
                    }
                    if (active != null && !active.destroyed) {
                        active.scheduleDragSnapAnimation(beforeVisualTops);
                    }
                    performReorderHaptic(rv != null ? rv : source.itemView, fromPos, toPos);
                }
                runQueueCommitCallback(commitCallback);
                return;
            }
        } catch (Throwable ignored) {
            if (differUpdated) {
                // The list is already updated; do not submit it a second time.
                runQueueCommitCallback(commitCallback);
                return;
            }
        }
        submitQueueListFallback(adapter, newList, commitCallback);
    }

    private static void performReorderHaptic(View target, int fromPos, int toPos) {
        if (target == null) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (fromPos == lastReorderFromPos && toPos == lastReorderToPos && (now - lastReorderHapticMs) < 120L) {
            return;
        }
        if ((now - lastReorderHapticMs) < 42L) {
            return;
        }
        lastReorderHapticMs = now;
        lastReorderFromPos = fromPos;
        lastReorderToPos = toPos;
        int constant = Build.VERSION.SDK_INT >= 34
                ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                : HapticFeedbackConstants.CLOCK_TICK;
        target.performHapticFeedback(constant);
    }

    private static void runQueueCommitCallback(Runnable commitCallback) {
        if (commitCallback == null) {
            return;
        }
        try {
            commitCallback.run();
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void submitQueueListFallback(
            ListAdapter<?, ?> adapter,
            List<?> newList,
            Runnable commitCallback
    ) {
        if (commitCallback != null) {
            ((ListAdapter) adapter).submitList(newList, commitCallback);
        } else {
            ((ListAdapter) adapter).submitList(newList);
        }
    }

    static void onPlayQueueSelectedChanged(RecyclerView.ViewHolder vh, int actionState) {
        ExpressivePlayQueueController ctrl = activeControllerRef.get();
        if (actionState == ItemTouchHelper.ACTION_STATE_DRAG && vh != null && vh.itemView != null) {
            View row = vh.itemView;
            float d = row.getContext().getResources().getDisplayMetrics().density;
            boolean reduced = isReducedMotion(row.getContext());
            ExpressivePalette pal = (ctrl != null && !ctrl.destroyed)
                    ? ctrl.activePalette
                    : ExpressiveMediaStyleKit.buildMonetPalette();

            if (ctrl != null && !ctrl.destroyed) {
                ctrl.isDraggingItem = true;
                ctrl.draggedRowRef = new WeakReference<>(row);
                int pos = vh.getAbsoluteAdapterPosition();
                if (pos == RecyclerView.NO_POSITION && ctrl.playQueueRv != null) {
                    pos = ctrl.playQueueRv.getChildAdapterPosition(row);
                }
                ctrl.draggedAdapterPos = pos;
                ctrl.draggedSection = ctrl.resolveSectionAtPosition(pos);
                ctrl.suspendItemAnimatorForDrag();
            }

            // Lift into a distinct borderless rounded card while dragging
            row.setTag(TAG_SUGG_DRAG_SAVED_BG, row.getBackground());
            boolean light = MaterialYouColorEngine.isLightMode(row.getContext());
            int cardBg = resolveCardBg(light);
            GradientDrawable dragCard = new GradientDrawable();
            dragCard.setShape(GradientDrawable.RECTANGLE);
            dragCard.setCornerRadius(24f * d);
            dragCard.setColor(MaterialYouColorEngine.blendRgb(cardBg, pal.primaryAccent, light ? 0.08f : 0.16f));
            int insetH = Math.round(14f * d);
            int insetV = Math.round(1.5f * d);
            row.setBackground(new InsetDrawable(dragCard, insetH, insetV, insetH, insetV));

            if (ctrl != null && !ctrl.destroyed) {
                ctrl.animateDragParting(true);
            }

            lastReorderFromPos = RecyclerView.NO_POSITION;
            lastReorderToPos = RecyclerView.NO_POSITION;
            row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            row.animate().cancel();
            if (reduced) {
                row.setTranslationZ(8f * d);
            } else {
                row.animate()
                        .scaleX(1.022f)
                        .scaleY(1.016f)
                        .translationZ(10f * d)
                        .setDuration(130L)
                        .setInterpolator(EFFECTS_SMOOTH)
                        .start();
            }
        }
    }

    static void onPlayQueueDragClearView(RecyclerView rv, RecyclerView.ViewHolder vh) {
        ExpressivePlayQueueController ctrl = (rv != null) ? BY_RV.get(rv) : null;
        if (ctrl == null) {
            ctrl = activeControllerRef.get();
        }
        boolean wasDragging = (ctrl != null && !ctrl.destroyed && ctrl.isDraggingItem);
        if (vh != null && vh.itemView != null) {
            View row = vh.itemView;
            if (swipeHapticRowRef.get() == row) {
                swipeHapticRowRef = new WeakReference<>(null);
                swipeThresholdHapticFired = false;
            }
            ItemTouchHelper.Callback.getDefaultUIUtil().clearView(row);
            Object savedBg = row.getTag(TAG_SUGG_DRAG_SAVED_BG);
            if (savedBg instanceof Drawable) {
                row.setBackground((Drawable) savedBg);
            }
            row.setTag(TAG_SUGG_DRAG_SAVED_BG, null);
            row.setTag(TAG_ROW_STYLE_SIG, null);

            if (wasDragging) {
                row.performHapticFeedback(
                        Build.VERSION.SDK_INT >= 30
                                ? HapticFeedbackConstants.GESTURE_END
                                : HapticFeedbackConstants.CLOCK_TICK);
            }

            row.animate().cancel();
            if (isReducedMotion(row.getContext())) {
                row.setScaleX(1f);
                row.setScaleY(1f);
                row.setTranslationZ(0f);
            } else {
                row.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .translationZ(0f)
                        .setDuration(190L)
                        .setInterpolator(SPRING_SPATIAL)
                        .start();
            }
        }
        lastReorderFromPos = RecyclerView.NO_POSITION;
        lastReorderToPos = RecyclerView.NO_POSITION;
        if (ctrl != null && !ctrl.destroyed) {
            ctrl.isDraggingItem = false;
            ctrl.draggedRowRef = new WeakReference<>(null);
            ctrl.draggedAdapterPos = RecyclerView.NO_POSITION;
            ctrl.draggedSection = Integer.MIN_VALUE;
            ctrl.detachDragMovePreDraw();
            ctrl.restoreItemAnimatorAfterDrag();
            View droppedRow = (vh != null) ? vh.itemView : null;
            if (ctrl.playQueueRv != null) {
                boolean reduced = isReducedMotion(ctrl.context);
                for (int i = 0; i < ctrl.playQueueRv.getChildCount(); i++) {
                    View c = ctrl.playQueueRv.getChildAt(i);
                    if (c == null || c == droppedRow) {
                        continue;
                    }
                    c.animate().cancel();
                    if (reduced) {
                        c.setTranslationY(0f);
                        c.setScaleX(1f);
                        c.setScaleY(1f);
                    } else if (Math.abs(c.getTranslationY()) > 0.5f
                            || c.getScaleX() != 1f || c.getScaleY() != 1f) {
                        c.animate()
                                .translationY(0f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(210L)
                                .setInterpolator(SPRING_SPATIAL)
                                .start();
                    }
                }
            }
            ctrl.refreshVisibleQueueRows();
            ctrl.postHeaderUpdate();
        }
    }

    // ---------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------

    private static int resolveSheetBg(boolean lightMode) {
        return ExpressiveSheetsBridge.resolveSheetBackgroundColor(lightMode);
    }

    private static int resolveCardBg(boolean lightMode) {
        return ExpressiveSheetsBridge.resolveOptionCardColor(lightMode);
    }

    /** Guarantees {@code fg} meets {@code minRatio} contrast against {@code bg}. */
    private static int ensureContrast(int fg, int bg, double minRatio) {
        int opaqueFg = fg | 0xFF000000;
        int opaqueBg = bg | 0xFF000000;
        if (MaterialYouColorEngine.contrastRatio(opaqueFg, opaqueBg) >= minRatio) {
            return opaqueFg;
        }
        double bgIsLight = MaterialYouColorEngine.contrastRatio(0xFF000000, opaqueBg);
        double bgIsDark = MaterialYouColorEngine.contrastRatio(0xFFFFFFFF, opaqueBg);
        int anchor = (bgIsLight >= bgIsDark) ? 0xFF0B0E0D : 0xFFFFFFFF;
        if (MaterialYouColorEngine.contrastRatio(anchor, opaqueBg) < minRatio) {
            return anchor;
        }
        float lo = 0f;
        float hi = 1f;
        int best = anchor;
        for (int i = 0; i < 8; i++) {
            float mid = (lo + hi) * 0.5f;
            int cand = MaterialYouColorEngine.blendRgb(opaqueFg, anchor, mid);
            if (MaterialYouColorEngine.contrastRatio(cand, opaqueBg) >= minRatio) {
                best = cand;
                hi = mid;
            } else {
                lo = mid;
            }
        }
        return best;
    }

    private static boolean isReducedMotion(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) {
            return true;
        }
        if (ctx != null) {
            try {
                float scale = Settings.Global.getFloat(
                        ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                return scale <= 0.01f;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private boolean isDraggedRow(View row) {
        return row != null && draggedRowRef.get() == row;
    }

    private static void resetRowTransforms(View row) {
        if (row == null) {
            return;
        }
        row.animate().cancel();
        if (row.getTranslationX() != 0f) row.setTranslationX(0f);
        if (row.getTranslationY() != 0f) row.setTranslationY(0f);
        if (row.getTranslationZ() != 0f) row.setTranslationZ(0f);
        if (row.getScaleX() != 1f) row.setScaleX(1f);
        if (row.getScaleY() != 1f) row.setScaleY(1f);
    }

    private void suspendItemAnimatorForDrag() {
        if (playQueueRv == null || itemAnimatorSuspended) {
            return;
        }
        itemAnimatorSuspended = true;
        savedItemAnimator = playQueueRv.getItemAnimator();
        playQueueRv.setItemAnimator(null);
    }

    private void restoreItemAnimatorAfterDrag() {
        if (playQueueRv == null || !itemAnimatorSuspended) {
            return;
        }
        itemAnimatorSuspended = false;
        playQueueRv.setItemAnimator(savedItemAnimator);
        savedItemAnimator = null;
    }

    private static ExpressivePlayQueueController findControllerForView(View view) {
        View cur = view;
        while (cur != null) {
            if (cur instanceof RecyclerView) {
                ExpressivePlayQueueController ctrl = BY_RV.get(cur);
                if (ctrl != null) {
                    return ctrl;
                }
            }
            if (cur.getParent() instanceof View) {
                cur = (View) cur.getParent();
            } else {
                break;
            }
        }
        ExpressivePlayQueueController active = activeControllerRef.get();
        return (active != null && !active.destroyed) ? active : null;
    }

    // ---------------------------------------------------------------------------------------
    // Construction & View Setup
    // ---------------------------------------------------------------------------------------

    private ExpressivePlayQueueController(Object dialogFragment, View rootView) {
        this.dialogFragment = dialogFragment;
        this.rootView = rootView;
        this.context = rootView.getContext();
        this.jamStateListener = st -> {
            if (!destroyed) {
                rootView.post(() -> {
                    if (destroyed) return;
                    updateHeader(true);
                    syncHeaderActionPillVisibility();
                    refreshVisibleQueueRows();
                });
            }
        };
        this.density = context.getResources().getDisplayMetrics().density;
        this.isPlayingNow = ExpressivePlayerBridge.isPlayingNow();

        idArtwork = ExpressiveMediaStyleKit.getId(context, "artwork");
        idTitle = ExpressiveMediaStyleKit.getId(context, "title");
        idArtistName = ExpressiveMediaStyleKit.getId(context, "artistName");
        idMoveButton = ExpressiveMediaStyleKit.getId(context, "moveButton");
        idOptions = ExpressiveMediaStyleKit.getId(context, "options");
        idExplicit = ExpressiveMediaStyleKit.getId(context, "explicit");
        idExtraIcon = ExpressiveMediaStyleKit.getId(context, "extraIcon");
        idVideoIcon = ExpressiveMediaStyleKit.getId(context, "videoIcon");
        idAiIcon = ExpressiveMediaStyleKit.getId(context, "aiIcon");
        idPayToStreamIcon = ExpressiveMediaStyleKit.getId(context, "payToStreamIcon");
        idAdd = ExpressiveMediaStyleKit.getId(context, "add");
        idQualityBadge = ExpressiveMediaStyleKit.getId(context, "qualityBadge");
        idLeftGuide = ExpressiveMediaStyleKit.getId(context, "leftGuide");
        idPlaceholder = ExpressiveMediaStyleKit.getId(context, "placeholderContainer");
        idDuration = ExpressiveMediaStyleKit.getId(context, "duration");

        bindViews();
        styleDialogWindow();
        setupBackdropScrim();
        styleToolbar();
        setupHeaderActionChips();
        setupSegmentedTabs();
        setupQueueRecyclerView();
        syncAllColors();
        applySheetShape();
        setupHandle();
        updateHeader(false);
        observeAdapter();
        attachChromeListeners();
        if (MaterialYouConfig.isJamSessionPatchInstalled()) {
            JamSessionManager.addListener(jamStateListener);
        }
        prepareEntranceState();
        attachEntrancePreDraw();
        rootView.post(() -> {
            if (destroyed || entranceAnimated) {
                return;
            }
            if (dialogWindow == null) {
                styleDialogWindow();
            } else {
                enforceDialogWindowLayout(false);
            }
            applySheetShape();
            setupActionBar();
            syncTabStateFromLayout();
            playEntranceAnimation();
        });
    }

    private void bindViews() {
        View bg = ExpressiveMediaStyleKit.findView(
                rootView, ExpressiveMediaStyleKit.getId(context, "nowPlayingBackground"));
        if (bg instanceof ImageView) {
            nowPlayingBg = (ImageView) bg;
        }
        View tb = ExpressiveMediaStyleKit.findView(
                rootView, ExpressiveMediaStyleKit.getId(context, "toolbar"));
        if (tb instanceof ViewGroup) {
            toolbar = (ViewGroup) tb;
        }
        View tl = ExpressiveMediaStyleKit.findView(
                rootView, ExpressiveMediaStyleKit.getId(context, "tabLayout"));
        if (tl instanceof ViewGroup) {
            tabLayout = (ViewGroup) tl;
        }
        View pq = ExpressiveMediaStyleKit.findView(
                rootView, ExpressiveMediaStyleKit.getId(context, "playQueue"));
        if (pq instanceof RecyclerView) {
            playQueueRv = (RecyclerView) pq;
            BY_RV.put(playQueueRv, this);
            attachPullToDismiss(playQueueRv);
        }
        suggestionsContainer = ExpressiveMediaStyleKit.findView(
                rootView, ExpressiveMediaStyleKit.getId(context, "suggestionsContainer"));
        if (suggestionsContainer != null) {
            suggestionsContainer.setBackgroundColor(Color.TRANSPARENT);
            suggestionsContainer.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
    }

    private void styleDialogWindow() {
        try {
            if (!dfDialogMethodResolved) {
                dfDialogMethodResolved = true;
                Class<?> cls = dialogFragment.getClass();
                while (cls != null && dfGetDialogMethod == null) {
                    try {
                        dfGetDialogMethod = cls.getMethod("getDialog");
                    } catch (Throwable ignored) {
                        cls = cls.getSuperclass();
                    }
                }
            }
            if (dfGetDialogMethod == null) {
                return;
            }
            Object dlg = dfGetDialogMethod.invoke(dialogFragment);
            if (!(dlg instanceof Dialog)) {
                return;
            }
            hostDialog = (Dialog) dlg;
            hostDialog.setCanceledOnTouchOutside(true);
            hostDialog.setOnKeyListener((d, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK && event != null) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        if (menuOpen) {
                            setMenuOpen(false);
                            return true;
                        }
                        dismissSheetAnimated();
                        return true;
                    }
                    return true;
                }
                return false;
            });

            Window window = hostDialog.getWindow();
            if (window == null) {
                return;
            }
            dialogWindow = window;
            window.setWindowAnimations(0);
            enforceDialogWindowLayout(true);
        } catch (Throwable ignored) {
        }
    }

    private int computeTargetSheetHeight() {
        android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int screenW = dm.widthPixels;
        int screenH = dm.heightPixels;
        if (screenW / density >= 600f && MaterialYouConfig.isPlayerTabletDesktopLayoutEnabled()) {
            boolean landscape = screenW > screenH;
            return Math.round(screenH * (landscape ? 0.90f : 0.85f));
        }
        return Math.round(screenH * 0.88f);
    }

    private void enforceDialogWindowLayout(boolean initialDimZero) {
        if (dialogWindow == null || destroyed) {
            return;
        }
        try {
            dialogWindow.setWindowAnimations(0);
            dialogWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            View decor = dialogWindow.getDecorView();
            if (decor != null) {
                decor.setBackgroundColor(Color.TRANSPARENT);
                decor.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            Object p = rootView.getParent();
            while (p instanceof View) {
                View pv = (View) p;
                pv.setBackgroundColor(Color.TRANSPARENT);
                pv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
                if (pv == decor) {
                    break;
                }
                p = pv.getParent();
            }
            android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int screenW = dm.widthPixels;
            int screenH = dm.heightPixels;
            int sheetH = computeTargetSheetHeight();
            int sheetW;
            int gravity;
            boolean tabletLandscape = false;
            if (screenW / density >= 600f && MaterialYouConfig.isPlayerTabletDesktopLayoutEnabled()) {
                sheetW = Math.min(dp(560f), Math.max(dp(320f), screenW - dp(48f)));
                tabletLandscape = screenW > screenH;
                gravity = tabletLandscape
                        ? (Gravity.BOTTOM | Gravity.END)
                        : (Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            } else {
                sheetW = ViewGroup.LayoutParams.MATCH_PARENT;
                gravity = Gravity.BOTTOM;
            }
            dialogWindow.setLayout(sheetW, sheetH);
            dialogWindow.setGravity(gravity);
            WindowManager.LayoutParams lp = dialogWindow.getAttributes();
            if (lp != null) {
                lp.width = sheetW;
                lp.height = sheetH;
                lp.gravity = gravity;
                lp.windowAnimations = 0;
                if (tabletLandscape) {
                    lp.x = dp(20f);
                }
                dialogWindow.setAttributes(lp);
            }
            dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            try {
                ExpressiveBlurKit.applyWindowBackdropBlur(dialogWindow, 24, 0, 0.48f, 0.56f, density);
            } catch (Throwable ignored) {
            }
            WindowManager.LayoutParams postBlurLp = dialogWindow.getAttributes();
            if (postBlurLp != null) {
                targetDimAmount = Math.max(0f, Math.min(1f, postBlurLp.dimAmount));
                if (initialDimZero && !isReducedMotion(context) && !entranceAnimated) {
                    postBlurLp.dimAmount = 0f;
                    dialogWindow.setAttributes(postBlurLp);
                }
            }
            dialogWindow.setStatusBarColor(Color.TRANSPARENT);
            dialogWindow.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                dialogWindow.setNavigationBarContrastEnforced(false);
            }
            MaterialYouColorEngine.applySystemBarAppearance(
                    dialogWindow, MaterialYouColorEngine.isLightMode(context));
        } catch (Throwable ignored) {
        }
    }

    private void animateDimTo(float target, long durationMs, Interpolator interpolator) {
        if (dialogWindow == null || destroyed) {
            return;
        }
        if (dimAnimator != null) {
            dimAnimator.cancel();
            dimAnimator = null;
        }
        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
        if (lp == null) {
            return;
        }
        float start = lp.dimAmount;
        if (isReducedMotion(context) || durationMs <= 0L || Math.abs(target - start) < 0.01f) {
            lp.dimAmount = target;
            try {
                dialogWindow.setAttributes(lp);
            } catch (Throwable ignored) {
            }
            return;
        }
        final float[] lastApplied = {start};
        dimAnimator = ValueAnimator.ofFloat(start, target);
        dimAnimator.setDuration(durationMs);
        dimAnimator.setInterpolator(interpolator);
        dimAnimator.addUpdateListener(anim -> {
            if (dialogWindow == null) {
                return;
            }
            float val = (float) anim.getAnimatedValue();
            if (Math.abs(val - lastApplied[0]) < 0.015f && val != target && val != 0f) {
                return;
            }
            lastApplied[0] = val;
            try {
                WindowManager.LayoutParams cur = dialogWindow.getAttributes();
                if (cur != null) {
                    cur.dimAmount = val;
                    dialogWindow.setAttributes(cur);
                }
            } catch (Throwable ignored) {
            }
        });
        dimAnimator.start();
    }

    private void prepareEntranceState() {
        // Keep the sheet fully below the viewport edge and invisible until PreDraw confirms
        // the Dialog window has adopted its bottom-sheet height (never flash fullscreen/expanded).
        rootView.setAlpha(1f);
        if (isReducedMotion(context)) {
            rootView.setTranslationY(0f);
            rootView.setVisibility(View.VISIBLE);
        } else {
            int startY = rootView.getHeight() > 0 ? rootView.getHeight() : computeTargetSheetHeight();
            rootView.setTranslationY(startY);
            rootView.setVisibility(View.INVISIBLE);
        }
    }

    private void attachEntrancePreDraw() {
        if (entrancePreDrawListener != null || isReducedMotion(context)) {
            return;
        }
        ViewTreeObserver vto = rootView.getViewTreeObserver();
        if (vto == null || !vto.isAlive()) {
            return;
        }
        entrancePreDrawListener = () -> {
            if (destroyed) {
                detachEntrancePreDraw();
                return true;
            }
            if (dialogWindow == null) {
                styleDialogWindow();
            }
            int expectedH = computeTargetSheetHeight();
            View decor = dialogWindow != null ? dialogWindow.getDecorView() : null;
            if (decor != null && decor.getHeight() > expectedH + dp(16f) && entrancePreDrawSkips < 4) {
                entrancePreDrawSkips++;
                enforceDialogWindowLayout(true);
                return false;
            }
            detachEntrancePreDraw();
            applySheetShape();
            syncTabStateFromLayout();
            playEntranceAnimation();
            rootView.post(() -> {
                if (!destroyed && !dismissing) {
                    setupActionBar();
                    if (actionOverlay != null) {
                        actionOverlay.setAlpha(1f);
                        animateDockEntrance();
                    }
                }
            });
            return true;
        };
        vto.addOnPreDrawListener(entrancePreDrawListener);
    }

    private void detachEntrancePreDraw() {
        if (entrancePreDrawListener == null) {
            return;
        }
        try {
            ViewTreeObserver vto = rootView.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(entrancePreDrawListener);
            }
        } catch (Throwable ignored) {
        }
        entrancePreDrawListener = null;
    }

    private void playEntranceAnimation() {
        if (destroyed || entranceAnimated) {
            return;
        }
        entranceAnimated = true;
        detachEntrancePreDraw();
        boolean reduced = isReducedMotion(context);
        rootView.animate().cancel();
        if (reduced) {
            rootView.setTranslationY(0f);
            rootView.setVisibility(View.VISIBLE);
            animateDimTo(targetDimAmount, 0L, EFFECTS_SMOOTH);
        } else {
            int startY = rootView.getHeight() > 0 ? rootView.getHeight() : computeTargetSheetHeight();
            rootView.setTranslationY(startY);
            rootView.setVisibility(View.VISIBLE);
            animateDimTo(targetDimAmount, 280L, EFFECTS_SMOOTH);
            rootView.animate()
                    .translationY(0f)
                    .setDuration(360L)
                    .setInterpolator(SPRING_ENTRANCE)
                    .start();
        }

        // The dock is attached to the window rather than rootView. Slide it in with the sheet.
        if (actionOverlay != null) {
            actionOverlay.setAlpha(1f);
            animateDockEntrance();
        }
    }

    private void animateDockEntrance() {
        boolean reduced = isReducedMotion(context);
        if (barRow != null && dockShownForTab) {
            barRow.animate().cancel();
            if (reduced) {
                barRow.setAlpha(1f);
                barRow.setTranslationY(0f);
                barRow.setScaleX(1f);
                barRow.setScaleY(1f);
            } else {
                barRow.setAlpha(0f);
                barRow.setTranslationY(dpf(48f));
                barRow.setScaleX(0.92f);
                barRow.setScaleY(0.92f);
                barRow.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setStartDelay(35L)
                        .setDuration(320L)
                        .setInterpolator(SPRING_ENTRANCE)
                        .start();
            }
        }
    }

    private void ensureSheetRootBg(int sheetBg) {
        if (sheetRootBg == null) {
            float r = dpf(32f);
            sheetRootBg = new GradientDrawable();
            sheetRootBg.setShape(GradientDrawable.RECTANGLE);
            sheetRootBg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        }
        sheetRootBg.setColor(sheetBg);
        rootView.setBackground(sheetRootBg);
        rootView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
    }

    private void setupBackdropScrim() {
        int sheetBg = resolveSheetBg(MaterialYouColorEngine.isLightMode(context));
        ensureSheetRootBg(sheetBg);
        if (!(rootView instanceof ViewGroup)) {
            return;
        }
        ViewGroup rootGroup = (ViewGroup) rootView;
        if (nowPlayingBg != null) {
            nowPlayingBg.setForeground(null);
            // Keep the artwork observable for palette extraction, but do not let TIDAL's
            // original image/background flash through the sheet while it is being styled.
            nowPlayingBg.setVisibility(View.GONE);
        }
        backdropScrimView = new PlayQueueBackdropScrimView(context);
        int bgIdx = nowPlayingBg != null ? rootGroup.indexOfChild(nowPlayingBg) : -1;
        int insertIdx = bgIdx >= 0 ? bgIdx + 1 : 0;
        ViewGroup.LayoutParams lp = (nowPlayingBg != null && nowPlayingBg.getLayoutParams() != null)
                ? nowPlayingBg.getLayoutParams()
                : new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        ViewGroup.LayoutParams cloned = null;
        try {
            cloned = (ViewGroup.LayoutParams) lp.getClass().getConstructor(lp.getClass()).newInstance(lp);
        } catch (Throwable ignored) {
            try {
                cloned = lp.getClass().getConstructor(ViewGroup.LayoutParams.class).newInstance(lp);
            } catch (Throwable ignored2) {
            }
        }
        if (cloned != null) {
            rootGroup.addView(backdropScrimView, insertIdx, cloned);
        } else {
            rootGroup.addView(backdropScrimView, insertIdx, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        backdropScrimView.attachArtworkObserver(nowPlayingBg, paletteCtrl::extractFromDrawable);
    }

    private void styleToolbar() {
        if (toolbar == null) {
            return;
        }
        toolbar.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        toolbar.setElevation(0f);
        toolbar.setBackground(null);
        int sheetBg = resolveSheetBg(MaterialYouColorEngine.isLightMode(context));
        ExpressiveMediaStyleKit.tintToolbarMenuAndNav(
                toolbar, ensureContrast(activePalette.onSurface, sheetBg, 8.0));

        invokeReflect(toolbar, "setNavigationIcon", new Class<?>[]{Drawable.class}, new Object[]{null});
        invokeReflect(toolbar, "setContentInsetsRelative", new Class<?>[]{int.class, int.class},
                new Object[]{0, 0});
        invokeReflect(toolbar, "setTitleMarginTop", new Class<?>[]{int.class}, new Object[]{0});
        invokeReflect(toolbar, "setTitleMarginBottom", new Class<?>[]{int.class}, new Object[]{0});
        ViewGroup.LayoutParams tlp = toolbar.getLayoutParams();
        if (tlp != null) {
            tlp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            toolbar.setLayoutParams(tlp);
        }
        toolbar.setMinimumHeight(dp(84f));
        toolbar.setOnApplyWindowInsetsListener((v, insets) -> insets);
        toolbar.setPaddingRelative(dp(20f), dp(22f), dp(16f), dp(8f));
    }

    private void setupHeaderActionChips() {
        if (toolbar == null) {
            return;
        }
        boolean de = isGerman();

        if (sourceChip == null) {
            sourceChip = new LinearLayout(context);
            sourceChip.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            sourceChip.setOrientation(LinearLayout.HORIZONTAL);
            sourceChip.setGravity(Gravity.CENTER_VERTICAL);
            sourceChip.setPaddingRelative(dp(12f), dp(8f), dp(14f), dp(8f));
            sourceChip.setMinimumHeight(dp(36f));
            sourceChip.setClickable(true);
            sourceChip.setFocusable(true);
            sourceChip.setVisibility(View.GONE);
            sourceChip.setContentDescription(de ? "Zum aktuellen Titel springen" : "Scroll to current track");
            sourceChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                locateCurrent();
            });
            ExpressiveMediaStyleKit.attachSpringPressEffect(sourceChip);

            sourceQueueDrawable = new SourceQueueDrawable(density);
            sourceChipIcon = new ImageView(context);
            sourceChipIcon.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            sourceChipIcon.setImageDrawable(sourceQueueDrawable);
            sourceChip.addView(sourceChipIcon, new LinearLayout.LayoutParams(dp(16f), dp(16f)));

            sourceChipText = new TextView(context);
            sourceChipText.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            sourceChipText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            sourceChipText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            sourceChipText.setSingleLine(true);
            sourceChipText.setEllipsize(TextUtils.TruncateAt.END);
            sourceChipText.setMaxWidth(dp(140f));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMarginStart(dp(6f));
            sourceChip.addView(sourceChipText, tlp);

            toolbar.addView(sourceChip, createToolbarEndLayoutParams(toolbar));
        }

        if (jamChip == null) {
            jamChip = new LinearLayout(context);
            jamChip.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            jamChip.setOrientation(LinearLayout.HORIZONTAL);
            jamChip.setGravity(Gravity.CENTER_VERTICAL);
            jamChip.setPaddingRelative(dp(12f), dp(8f), dp(14f), dp(8f));
            jamChip.setMinimumHeight(dp(36f));
            jamChip.setClickable(true);
            jamChip.setFocusable(true);
            jamChip.setVisibility(View.GONE);
            jamChip.setContentDescription(de ? "Jam Session öffnen" : "Open Jam Session");
            jamChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                Object actObj = hostActivity();
                Activity act = (actObj instanceof Activity) ? (Activity) actObj : JamTidalBridge.getCurrentActivity();
                if (act != null) {
                    JamBottomSheet.show(act);
                }
            });
            ExpressiveMediaStyleKit.attachSpringPressEffect(jamChip);

            jamIconDrawable = PatchSettingsIcons.create(
                    PatchSettingsIcons.ICON_JAM, dp(16f), MaterialYouColorEngine.getOnPrimaryContainer());
            jamChipIcon = new ImageView(context);
            jamChipIcon.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            jamChipIcon.setImageDrawable(jamIconDrawable);
            jamChip.addView(jamChipIcon, new LinearLayout.LayoutParams(dp(16f), dp(16f)));

            jamChipText = new TextView(context);
            jamChipText.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            jamChipText.setText("Jam");
            jamChipText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            jamChipText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            jamChipText.setSingleLine(true);
            LinearLayout.LayoutParams jtlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            jtlp.setMarginStart(dp(6f));
            jamChip.addView(jamChipText, jtlp);

            toolbar.addView(jamChip, createToolbarEndLayoutParams(toolbar));
        }

        if (refreshChip == null) {
            refreshChip = new LinearLayout(context);
            refreshChip.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            refreshChip.setOrientation(LinearLayout.HORIZONTAL);
            refreshChip.setGravity(Gravity.CENTER_VERTICAL);
            refreshChip.setPaddingRelative(dp(12f), dp(8f), dp(14f), dp(8f));
            refreshChip.setMinimumHeight(dp(36f));
            refreshChip.setClickable(true);
            refreshChip.setFocusable(true);
            refreshChip.setVisibility(View.GONE);
            refreshChip.setContentDescription(de ? "Vorschläge aktualisieren" : "Refresh suggestions");
            refreshChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if (refreshChipIcon != null && !isReducedMotion(context)) {
                    refreshChipIcon.animate().cancel();
                    refreshChipIcon.setRotation(0f);
                    refreshChipIcon.animate()
                            .rotation(360f)
                            .setDuration(420L)
                            .setInterpolator(EFFECTS_SMOOTH)
                            .start();
                }
                if (suggestionsRefreshBtn != null) {
                    suggestionsRefreshBtn.performClick();
                }
            });
            ExpressiveMediaStyleKit.attachSpringPressEffect(refreshChip);

            refreshIconDrawable = new RefreshIconDrawable(density);
            refreshChipIcon = new ImageView(context);
            refreshChipIcon.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            refreshChipIcon.setImageDrawable(refreshIconDrawable);
            refreshChip.addView(refreshChipIcon, new LinearLayout.LayoutParams(dp(16f), dp(16f)));

            refreshChipText = new TextView(context);
            refreshChipText.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            refreshChipText.setText(de ? "Neu laden" : "Refresh");
            refreshChipText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            refreshChipText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            refreshChipText.setSingleLine(true);
            LinearLayout.LayoutParams rtlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rtlp.setMarginStart(dp(6f));
            refreshChip.addView(refreshChipText, rtlp);

            toolbar.addView(refreshChip, createToolbarEndLayoutParams(toolbar));
        }
    }

    private ViewGroup.LayoutParams createToolbarEndLayoutParams(ViewGroup tb) {
        try {
            Class<?> lpCls = Class.forName(tb.getClass().getName() + "$LayoutParams",
                    false, tb.getClass().getClassLoader());
            Constructor<?> ctor = lpCls.getConstructor(int.class, int.class, int.class);
            Object lp = ctor.newInstance(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.END | Gravity.CENTER_VERTICAL);
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) lp).setMarginStart(dp(10f));
                return (ViewGroup.LayoutParams) lp;
            }
        } catch (Throwable ignored) {
        }
        ViewGroup.MarginLayoutParams fallback = new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fallback.setMarginStart(dp(10f));
        return fallback;
    }

    private void updateSourceChipText(String label) {
        if (destroyed || sourceChip == null || sourceChipText == null) {
            return;
        }
        String clean = label != null ? label.trim() : "";
        lastSourceLabel = clean;
        if (!clean.isEmpty()) {
            sourceChipText.setText(clean);
        }
        syncHeaderActionPillVisibility();
    }

    private void syncHeaderActionPillVisibility() {
        if (destroyed) {
            return;
        }
        boolean jamActive = MaterialYouConfig.isJamSessionPatchInstalled() && JamSessionManager.isSessionActive();
        boolean showJam = !isOnSuggestionsTab && jamActive;
        if (showJam && jamChipText != null) {
            int count = JamSessionManager.getParticipantCount();
            jamChipText.setText(count > 0 ? ("Jam \u00B7 " + count) : "Jam");
        }
        boolean showSource = !isOnSuggestionsTab && !jamActive && !lastSourceLabel.isEmpty();
        boolean showRefresh = isOnSuggestionsTab
                && suggestionsRefreshBtn != null
                && suggestionsRefreshBtn.getVisibility() == View.VISIBLE;

        setChipVisibleAnimated(jamChip, showJam);
        setChipVisibleAnimated(sourceChip, showSource);
        setChipVisibleAnimated(refreshChip, showRefresh);
    }

    private void setChipVisibleAnimated(View chip, boolean show) {
        if (chip == null) {
            return;
        }
        boolean reduced = isReducedMotion(context);
        if (show) {
            if (chip.getVisibility() != View.VISIBLE) {
                chip.setVisibility(View.VISIBLE);
                if (reduced) {
                    chip.setAlpha(1f);
                    chip.setScaleX(1f);
                    chip.setScaleY(1f);
                } else {
                    chip.setAlpha(0f);
                    chip.setScaleX(0.90f);
                    chip.setScaleY(0.90f);
                    chip.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(240L)
                            .setInterpolator(SPRING_SPATIAL)
                            .start();
                }
            }
        } else {
            if (chip.getVisibility() == View.VISIBLE) {
                chip.animate().cancel();
                if (reduced) {
                    chip.setVisibility(View.GONE);
                } else {
                    chip.animate()
                            .alpha(0f)
                            .scaleX(0.92f)
                            .scaleY(0.92f)
                            .setDuration(140L)
                            .setInterpolator(EFFECTS_SMOOTH)
                            .withEndAction(() -> {
                                if (!destroyed && chip.getAlpha() <= 0.05f) {
                                    chip.setVisibility(View.GONE);
                                }
                            })
                            .start();
                }
            }
        }
    }

    private void styleHeaderChipColors() {
        boolean light = MaterialYouColorEngine.isLightMode(context);
        int cardBg = resolveCardBg(light);
        int fill = MaterialYouColorEngine.blendRgb(cardBg, activePalette.primaryAccent, light ? 0.14f : 0.16f);
        int fg = ensureContrast(activePalette.onSurface, fill, 7.0);
        int ripple = MaterialYouColorEngine.withAlpha(activePalette.primaryAccent, 0x2A);

        if (sourceChip != null) {
            sourceChip.setBackground(createRoundedRipple(fill, dpf(18f), 0, 0, ripple));
            if (sourceQueueDrawable != null) {
                sourceQueueDrawable.setColor(fg);
            }
            if (sourceChipText != null) {
                sourceChipText.setTextColor(fg);
            }
        }
        if (jamChip != null) {
            int jamFill = MaterialYouColorEngine.getPrimaryContainer();
            int jamFg = ensureContrast(MaterialYouColorEngine.getOnPrimaryContainer(), jamFill, 7.0);
            jamChip.setBackground(createRoundedRipple(jamFill, dpf(18f), 0, 0, ripple));
            if (jamIconDrawable != null) {
                jamIconDrawable.setTintColor(jamFg);
            }
            if (jamChipText != null) {
                jamChipText.setTextColor(jamFg);
            }
        }
        if (refreshChip != null) {
            int refFill = light
                    ? MaterialYouColorEngine.blendRgb(MaterialYouColorEngine.getPrimaryContainer(), cardBg, 0.18f)
                    : MaterialYouColorEngine.getPrimaryContainer();
            int refFg = ensureContrast(MaterialYouColorEngine.getOnPrimaryContainer(), refFill, 7.0);
            refreshChip.setBackground(createRoundedRipple(refFill, dpf(18f), 0, 0, ripple));
            if (refreshIconDrawable != null) {
                refreshIconDrawable.setColor(refFg);
            }
            if (refreshChipText != null) {
                refreshChipText.setTextColor(refFg);
            }
        }
    }

    private void setupSegmentedTabs() {
        if (tabLayout == null) {
            return;
        }
        tabLayout.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        tabLayout.setElevation(0f);
        tabLayout.setClipToPadding(false);
        tabLayout.setClipChildren(false);
        ViewGroup.LayoutParams lp = tabLayout.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            int screenW = context.getResources().getDisplayMetrics().widthPixels;
            mlp.height = dp(46f);
            mlp.width = Math.min(dp(360f), Math.max(dp(220f), screenW - dp(32f)));
            mlp.setMarginStart(dp(16f));
            mlp.setMarginEnd(dp(16f));
            mlp.topMargin = dp(2f);
            mlp.bottomMargin = dp(10f);
            tabLayout.setLayoutParams(mlp);
        }
        tabLayout.setPadding(0, 0, 0, 0);

        tabContainerBg = new GradientDrawable();
        tabContainerBg.setShape(GradientDrawable.RECTANGLE);
        tabContainerBg.setCornerRadius(dpf(23f));
        tabLayout.setBackground(tabContainerBg);

        tabIndicatorPill = new GradientDrawable();
        tabIndicatorPill.setShape(GradientDrawable.RECTANGLE);
        tabIndicatorPill.setCornerRadius(dpf(19f));
        int inset = dp(4f);
        tabIndicatorDrawable = new InsetDrawable(tabIndicatorPill, inset, inset, inset, inset);

        resolveTabMethods(tabLayout.getClass());
        invokeTabMethod(tabSetTabModeMethod, tabLayout, 1); // MODE_FIXED
        invokeTabMethod(tabSetTabGravityMethod, tabLayout, 0); // GRAVITY_FILL
        invokeTabMethod(tabSetIndicatorFullWidthMethod, tabLayout, true);
        invokeTabMethod(tabSetIndicatorGravityMethod, tabLayout, 3); // INDICATOR_GRAVITY_STRETCH
        invokeTabMethod(tabSetIndicatorAnimModeMethod, tabLayout, 1); // INDICATOR_ANIMATION_MODE_ELASTIC
        // TabLayout tints a custom indicator with the current color whenever the
        // drawable is installed. Set our color first so no white default sliver remains.
        invokeTabMethod(tabSetSelectedIndicatorColorMethod, tabLayout, activePalette.primaryAccent);
        invokeTabMethod(tabSetSelectedIndicatorDrawableMethod, tabLayout, tabIndicatorDrawable);

        tabLayout.post(() -> {
            if (!destroyed && tabLayout != null) {
                styleTabTextViews(tabLayout);
            }
        });
        installTabSelectionListener();
        syncTabStateFromLayout();
    }

    /**
     * TIDAL switches between the queue RecyclerView and a separate suggestions fragment.
     * Listen to the selected tab instead of inferring state from a transient visibility flag.
     * Reflection keeps this extension independent of TIDAL's Material Components version.
     */
    private void installTabSelectionListener() {
        if (tabLayout == null || tabSelectionListener != null) {
            return;
        }
        try {
            Class<?> listenerType = Class.forName(
                    "com.google.android.material.tabs.TabLayout$OnTabSelectedListener",
                    false,
                    tabLayout.getClass().getClassLoader());
            Method addListener = findMethod(tabLayout.getClass(), "addOnTabSelectedListener", listenerType);
            if (addListener == null) {
                return;
            }
            tabSelectionListenerType = listenerType;
            tabSelectionListener = java.lang.reflect.Proxy.newProxyInstance(
                    listenerType.getClassLoader(),
                    new Class<?>[]{listenerType},
                    (proxy, method, args) -> {
                        if ("onTabSelected".equals(method.getName())
                                || "onTabReselected".equals(method.getName())) {
                            boolean handled = false;
                            if (args != null && args.length > 0 && args[0] != null) {
                                Object position = invokeReflect(
                                        args[0], "getPosition", new Class<?>[0], new Object[0]);
                                if (position instanceof Integer) {
                                    updateTabState(((Integer) position) == 1);
                                    handled = true;
                                }
                            }
                            if (!handled) {
                                syncTabStateFromLayout();
                            }
                        }
                        if ("toString".equals(method.getName())) {
                            return "ExpressivePlayQueueTabListener";
                        }
                        if ("hashCode".equals(method.getName())) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(method.getName())) {
                            return proxy == args[0];
                        }
                        return null;
                    });
            addListener.invoke(tabLayout, tabSelectionListener);
        } catch (Throwable ignored) {
            tabSelectionListener = null;
            tabSelectionListenerType = null;
        }
    }

    private void removeTabSelectionListener() {
        if (tabLayout == null || tabSelectionListener == null) {
            return;
        }
        try {
            Method removeListener = findMethod(
                    tabLayout.getClass(), "removeOnTabSelectedListener", tabSelectionListenerType);
            if (removeListener != null) {
                removeListener.invoke(tabLayout, tabSelectionListener);
            }
        } catch (Throwable ignored) {
        }
        tabSelectionListener = null;
        tabSelectionListenerType = null;
    }

    private void syncTabStateFromLayout() {
        if (destroyed) {
            return;
        }
        int selectedTab = -1;
        if (tabLayout != null) {
            Object value = invokeReflect(
                    tabLayout, "getSelectedTabPosition", new Class<?>[0], new Object[0]);
            if (value instanceof Integer) {
                selectedTab = (Integer) value;
            }
        }
        if (selectedTab >= 0) {
            updateTabState(selectedTab == 1);
            return;
        }

        // Fallback for a TabLayout without getSelectedTabPosition(). TIDAL uses
        // suggestionsContainer for the second page and playQueue for the first one.
        if (playQueueRv == null && suggestionsContainer == null) {
            return;
        }
        boolean queueVisible = playQueueRv != null && playQueueRv.getVisibility() == View.VISIBLE;
        boolean suggestionsVisible = suggestionsContainer != null
                && suggestionsContainer.getVisibility() == View.VISIBLE;
        updateTabState(suggestionsContainer != null
                ? suggestionsVisible && !queueVisible
                : playQueueRv != null && !queueVisible);
    }

    private void updateTabState(boolean onSuggestions) {
        if (destroyed) {
            return;
        }
        boolean changed = isOnSuggestionsTab != onSuggestions;
        isOnSuggestionsTab = onSuggestions;
        if (changed) {
            updateHeader(true);
            syncHeaderActionPillVisibility();
        }
        boolean showDock = !onSuggestions;
        if (actionOverlay != null && showDock != dockShownForTab) {
            dockShownForTab = showDock;
            animateDockForTab(showDock);
        }
        if (tabLayout != null) {
            styleTabTextViews(tabLayout);
            tabLayout.post(() -> {
                if (!destroyed && tabLayout != null) {
                    styleTabTextViews(tabLayout);
                }
            });
        }
    }

    private void styleTabTextViews(View v) {
        if (v != null) {
            v.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            tv.setAllCaps(false);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setLetterSpacing(0.01f);
            tv.setSingleLine(true);
            if (lastTabSelectedColor != 0 && lastTabUnselectedColor != 0) {
                ColorStateList csl = new ColorStateList(
                        new int[][]{
                                new int[]{android.R.attr.state_selected},
                                new int[]{}
                        },
                        new int[]{lastTabSelectedColor, lastTabUnselectedColor});
                tv.setTextColor(csl);
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleTabTextViews(vg.getChildAt(i));
            }
        }
    }

    private static void configureScrollRecyclerView(RecyclerView rv, float density, float bottomClearanceDp) {
        rv.setBackgroundColor(Color.TRANSPARENT);
        rv.setClipToPadding(false);
        rv.setVerticalFadingEdgeEnabled(false);
        rv.setHorizontalFadingEdgeEnabled(false);
        ViewGroup.LayoutParams rlp = rv.getLayoutParams();
        if (rlp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) rlp;
            int topM = ExpressiveMediaStyleKit.dp(density, 2f);
            if (mlp.topMargin != topM) {
                mlp.topMargin = topM;
                rv.setLayoutParams(mlp);
            }
        }
        final int padL = 0;
        final int padR = 0;
        final int baseBot = ExpressiveMediaStyleKit.dp(density, bottomClearanceDp);
        rv.setPadding(padL, ExpressiveMediaStyleKit.dp(density, 2f), padR, baseBot);

        rv.setOnApplyWindowInsetsListener((v, insets) -> {
            int navBot = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            v.setPadding(padL, ExpressiveMediaStyleKit.dp(density, 2f), padR, navBot + baseBot);
            return insets;
        });
        rv.requestApplyInsets();
    }

    private void setupQueueRecyclerView() {
        if (playQueueRv == null) {
            return;
        }
        configureScrollRecyclerView(playQueueRv, density, 114f);

        playQueueRv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(View child) {
                if (destroyed || child == null || isDraggedRow(child)) {
                    return;
                }
                if (ExpressiveMediaStyleKit.findView(child, idMoveButton) != null) {
                    styleQueueItemRow(child, false);
                    if (isDraggingItem && !isDraggedRow(child)) {
                        child.setTranslationY(computeDragGapOffsetY(child));
                    }
                } else if (ExpressiveMediaStyleKit.findView(child, idTitle) != null) {
                    styleHeaderRow(child);
                }
            }

            @Override
            public void onChildViewDetachedFromWindow(View child) {
                if (child != null) {
                    pauseEqOnRow(child);
                    clearJamAvatarBadge(child);
                    if (!isDraggedRow(child)) {
                        resetRowTransforms(child);
                    }
                }
            }
        });

        refreshVisibleQueueRows();
    }

    private void refreshVisibleQueueRows() {
        if (destroyed || playQueueRv == null) {
            return;
        }
        for (int i = 0; i < playQueueRv.getChildCount(); i++) {
            View child = playQueueRv.getChildAt(i);
            if (child == null) {
                continue;
            }
            if (ExpressiveMediaStyleKit.findView(child, idMoveButton) != null) {
                styleQueueItemRow(child, false);
            } else if (ExpressiveMediaStyleKit.findView(child, idTitle) != null) {
                styleHeaderRow(child);
            }
        }
    }

    private void refreshVisibleSuggestionRows() {
        if (destroyed || suggestionsRv == null) {
            return;
        }
        for (int i = 0; i < suggestionsRv.getChildCount(); i++) {
            View child = suggestionsRv.getChildAt(i);
            if (child != null) {
                styleQueueItemRow(child, true);
            }
        }
    }

    private void attachSuggestionsView(View suggRoot) {
        if (suggRoot == null) {
            return;
        }
        suggRoot.setBackgroundColor(Color.TRANSPARENT);
        suggRoot.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);

        View pb = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(context, "progressBar"));
        if (pb instanceof ProgressBar) {
            suggestionsProgressBar = (ProgressBar) pb;
            suggestionsProgressBar.setIndeterminateTintList(
                    ColorStateList.valueOf(activePalette.primaryAccent));
            ExpressiveLoadingIndicatorDrawable.install(suggestionsProgressBar, activePalette.primaryAccent);
        }

        View ph = ExpressiveMediaStyleKit.findView(suggRoot, idPlaceholder);
        if (ph != null) {
            suggestionsPlaceholder = ph;
            stylePlaceholderSubtree(suggestionsPlaceholder, activePalette, density);
        }

        View ref = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(context, "refresh"));
        if (ref instanceof TextView) {
            suggestionsRefreshBtn = (TextView) ref;
            // Hide TIDAL's overlapping raw Refresh button; trigger it from our clean header pill instead.
            suggestionsRefreshBtn.setAlpha(0f);
            suggestionsRefreshBtn.setClickable(false);
            suggestionsRefreshBtn.setFocusable(false);
            if (refreshLayoutListener != null) {
                suggestionsRefreshBtn.removeOnLayoutChangeListener(refreshLayoutListener);
            }
            refreshLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> {
                if (!destroyed) {
                    syncHeaderActionPillVisibility();
                }
            };
            suggestionsRefreshBtn.addOnLayoutChangeListener(refreshLayoutListener);
            syncHeaderActionPillVisibility();
        }

        View rv = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(context, "recyclerView"));
        if (rv instanceof RecyclerView) {
            suggestionsRv = (RecyclerView) rv;
            attachPullToDismiss(suggestionsRv);
            suggestionsRv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            BY_RV.put(suggestionsRv, this);
            // Remove TIDAL's 10dp bottom-margin ItemDecoration (gvh) so Suggested Tracks rows
            // stack as one tight segmented M3 Expressive card group matching the Play Queue.
            removeSuggestionsSpacingDecorations(suggestionsRv);
            configureScrollRecyclerView(suggestionsRv, density, 32f);

            suggestionsRv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if (!destroyed && child != null) {
                        styleQueueItemRow(child, true);
                    }
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                    if (child != null) {
                        resetRowTransforms(child);
                    }
                }
            });

            observeSuggestionsAdapter();
            refreshVisibleSuggestionRows();
        }
    }

    private void observeSuggestionsAdapter() {
        if (suggestionsRv == null || destroyed) {
            return;
        }
        RecyclerView.Adapter<?> a = suggestionsRv.getAdapter();
        if (a == null) {
            suggestionsRv.post(() -> {
                if (!destroyed) {
                    observeSuggestionsAdapter();
                }
            });
            return;
        }
        if (observedSuggestionsAdapter == a) {
            return;
        }
        if (observedSuggestionsAdapter != null && suggestionsObserver != null) {
            try {
                observedSuggestionsAdapter.unregisterAdapterDataObserver(suggestionsObserver);
            } catch (Throwable ignored) {
            }
        }
        suggestionsObserver = new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                postRefreshSuggestions();
            }

            @Override
            public void onItemRangeChanged(int positionStart, int itemCount) {
                postRefreshSuggestions();
            }

            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                postRefreshSuggestions();
            }

            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                postRefreshSuggestions();
            }

            @Override
            public void onItemRangeMoved(int fromPosition, int toPosition, int itemCount) {
                postRefreshSuggestions();
            }
        };
        observedSuggestionsAdapter = a;
        a.registerAdapterDataObserver(suggestionsObserver);
    }

    private void postRefreshSuggestions() {
        if (suggestionsRv != null && !destroyed) {
            observeSuggestionsAdapter();
            suggestionsRv.post(() -> {
                if (!destroyed) {
                    refreshVisibleSuggestionRows();
                    syncHeaderActionPillVisibility();
                }
            });
        }
    }

    private static void stylePlaceholderSubtree(View view, ExpressivePalette palette, float density) {
        if (view == null || palette == null) {
            return;
        }
        view.setBackgroundColor(Color.TRANSPARENT);
        stylePlaceholderChildren(view, palette, density);
    }

    private static void stylePlaceholderChildren(View v, ExpressivePalette palette, float density) {
        if (v instanceof Button) {
            Button btn = (Button) v;
            btn.setAllCaps(false);
            btn.setTextColor(palette.onPrimary);
            btn.setBackground(createRoundedRipple(
                    palette.primaryAccent,
                    ExpressiveMediaStyleKit.dpf(density, 24f),
                    0, 0,
                    MaterialYouColorEngine.withAlpha(palette.onPrimary, 0x26)));
            btn.setPaddingRelative(
                    ExpressiveMediaStyleKit.dp(density, 22f),
                    ExpressiveMediaStyleKit.dp(density, 10f),
                    ExpressiveMediaStyleKit.dp(density, 22f),
                    ExpressiveMediaStyleKit.dp(density, 10f));
            return;
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            int sheetBg = resolveSheetBg(MaterialYouColorEngine.isLightMode(v.getContext()));
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            tv.setTextColor(tv.getTextSize() >= 16f * density
                    ? ensureContrast(palette.onSurface, sheetBg, 8.0)
                    : ensureContrast(palette.onSurfaceVariant, sheetBg, 5.5));
            return;
        }
        if (v instanceof ImageView) {
            ((ImageView) v).setImageTintList(ColorStateList.valueOf(palette.onSurfaceVariant));
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                stylePlaceholderChildren(vg.getChildAt(i), palette, density);
            }
        }
    }

    private static void styleSuggestionsStandalone(View suggRoot, ExpressivePalette palette) {
        Context ctx = suggRoot.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        suggRoot.setBackgroundColor(Color.TRANSPARENT);
        suggRoot.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);

        View pb = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(ctx, "progressBar"));
        if (pb instanceof ProgressBar) {
            ((ProgressBar) pb).setIndeterminateTintList(
                    ColorStateList.valueOf(palette.primaryAccent));
            ExpressiveLoadingIndicatorDrawable.install((ProgressBar) pb, palette.primaryAccent);
        }

        View ph = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(ctx, "placeholderContainer"));
        if (ph != null) {
            stylePlaceholderSubtree(ph, palette, density);
        }

        View ref = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(ctx, "refresh"));
        if (ref instanceof TextView) {
            styleSuggestionsRefreshPillStandalone((TextView) ref, palette, density);
        }

        View rvView = ExpressiveMediaStyleKit.findView(
                suggRoot, ExpressiveMediaStyleKit.getId(ctx, "recyclerView"));
        if (rvView instanceof RecyclerView) {
            RecyclerView rv = (RecyclerView) rvView;
            rv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            removeSuggestionsSpacingDecorations(rv);
            configureScrollRecyclerView(rv, density, 32f);
            rv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if (child != null) {
                        styleQueueItemRowFallback(child, palette, true);
                    }
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                    if (child != null) {
                        resetRowTransforms(child);
                    }
                }
            });
        }
    }

    private static void removeSuggestionsSpacingDecorations(RecyclerView rv) {
        if (rv == null) {
            return;
        }
        try {
            for (int i = rv.getItemDecorationCount() - 1; i >= 0; i--) {
                rv.removeItemDecorationAt(i);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void styleSuggestionsRefreshPillStandalone(TextView btn, ExpressivePalette palette, float density) {
        btn.setMinimumHeight(ExpressiveMediaStyleKit.dp(density, 36f));
        btn.setPaddingRelative(
                ExpressiveMediaStyleKit.dp(density, 16f),
                ExpressiveMediaStyleKit.dp(density, 6f),
                ExpressiveMediaStyleKit.dp(density, 16f),
                ExpressiveMediaStyleKit.dp(density, 6f));
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setTextColor(MaterialYouColorEngine.getOnPrimaryContainer());
        btn.setBackground(createRoundedRipple(
                MaterialYouColorEngine.getPrimaryContainer(),
                ExpressiveMediaStyleKit.dpf(density, 18f),
                0, 0,
                MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x2E)));
        ExpressiveMediaStyleKit.attachSpringPressEffect(btn);
    }

    // ---------------------------------------------------------------------------------------
    // Palette Synchronization
    // ---------------------------------------------------------------------------------------

    private int resolveTabTrackBg(boolean light, int sheetBg) {
        return light
                ? MaterialYouColorEngine.blendRgb(sheetBg, activePalette.primaryAccent, 0.12f)
                : MaterialYouColorEngine.blendRgb(sheetBg, resolveCardBg(false), 0.55f);
    }

    private int resolveDockBg(boolean light) {
        if (light) {
            return MaterialYouColorEngine.blendRgb(
                    MaterialYouColorEngine.getSurfaceContainerHighest(),
                    MaterialYouColorEngine.getPrimaryContainer(),
                    0.48f);
        }
        return MaterialYouColorEngine.blendRgb(
                MaterialYouColorEngine.getSurfaceContainerHigh(),
                MaterialYouColorEngine.getSurfaceContainerHighest(),
                0.55f);
    }

    private void syncAllColors() {
        if (destroyed) {
            return;
        }
        boolean light = MaterialYouColorEngine.isLightMode(context);
        int sheetBg = resolveSheetBg(light);

        ensureSheetRootBg(sheetBg);
        if (backdropScrimView != null) {
            backdropScrimView.setColors(sheetBg, sheetBg);
        }
        if (toolbar != null) {
            toolbar.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            toolbar.setBackground(null);
            toolbar.setElevation(0f);
            ExpressiveMediaStyleKit.tintToolbarMenuAndNav(
                    toolbar, ensureContrast(activePalette.onSurface, sheetBg, 8.0));
        }
        if (suggestionsContainer != null) {
            suggestionsContainer.setBackgroundColor(Color.TRANSPARENT);
            suggestionsContainer.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        if (handleDrawable != null) {
            handleDrawable.setColor(MaterialYouColorEngine.withAlpha(
                    ensureContrast(activePalette.onSurfaceVariant, sheetBg, 3.8), 0xA8));
        }
        styleHeaderTexts();
        styleHeaderChipColors();
        applyActionBarColors();

        if (tabLayout != null) {
            int tabTrackBg = resolveTabTrackBg(light, sheetBg);
            tabLayout.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            if (tabContainerBg != null) {
                tabContainerBg.setColor(tabTrackBg);
                tabContainerBg.setStroke(0, 0);
                tabLayout.setBackground(tabContainerBg);
            }
            if (tabIndicatorPill != null) {
                tabIndicatorPill.setColor(activePalette.primaryAccent);
                invokeTabMethod(tabSetSelectedIndicatorColorMethod, tabLayout, activePalette.primaryAccent);
                invokeTabMethod(tabSetSelectedIndicatorDrawableMethod, tabLayout,
                        tabIndicatorDrawable != null ? tabIndicatorDrawable : tabIndicatorPill);
            }
            lastTabUnselectedColor = ensureContrast(activePalette.onSurface, tabTrackBg, 7.0);
            lastTabSelectedColor = ensureContrast(activePalette.onPrimary, activePalette.primaryAccent, 7.0);
            invokeTabMethod(tabSetTextColorsMethod, tabLayout,
                    lastTabUnselectedColor, lastTabSelectedColor);
            invokeTabMethod(tabSetRippleColorMethod, tabLayout,
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(activePalette.primaryAccent, 0x24)));
            styleTabTextViews(tabLayout);
        }

        refreshVisibleQueueRows();

        if (suggestionsProgressBar != null) {
            suggestionsProgressBar.setIndeterminateTintList(
                    ColorStateList.valueOf(activePalette.primaryAccent));
            ExpressiveLoadingIndicatorDrawable.install(suggestionsProgressBar, activePalette.primaryAccent);
        }
        if (suggestionsPlaceholder != null) {
            stylePlaceholderSubtree(suggestionsPlaceholder, activePalette, density);
        }
        refreshVisibleSuggestionRows();
    }

    // ---------------------------------------------------------------------------------------
    // Section Headers & Segmented Grouped Item Rows
    // ---------------------------------------------------------------------------------------

    private void styleHeaderRow(View itemView) {
        boolean isFirstHeader = false;
        if (playQueueRv != null && itemView.getParent() == playQueueRv) {
            isFirstHeader = playQueueRv.getChildAdapterPosition(itemView) == 0;
        }
        styleHeaderRowWithPalette(itemView, activePalette, density, idTitle, idOptions, isFirstHeader);
    }

    private static void styleHeaderRowWithPalette(
            View itemView,
            ExpressivePalette palette,
            float density,
            int idTitle,
            int idOptions,
            boolean isFirstHeader
    ) {
        boolean lightMode = MaterialYouColorEngine.isLightMode(itemView.getContext());
        int sheetBg = resolveSheetBg(lightMode);
        int cardBg = resolveCardBg(lightMode);

        itemView.setBackground(null);
        itemView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        itemView.setPaddingRelative(
                ExpressiveMediaStyleKit.dp(density, 22f),
                ExpressiveMediaStyleKit.dp(density, isFirstHeader ? 6f : 14f),
                ExpressiveMediaStyleKit.dp(density, 16f),
                ExpressiveMediaStyleKit.dp(density, 4f));

        View titleView = ExpressiveMediaStyleKit.findView(itemView, idTitle);
        if (titleView instanceof TextView) {
            TextView tv = (TextView) titleView;
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            ViewGroup.LayoutParams tlp = tv.getLayoutParams();
            if (tlp != null && tlp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                tlp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                tv.setLayoutParams(tlp);
            }
            tv.setMinimumHeight(ExpressiveMediaStyleKit.dp(density, 28f));
            tv.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setLetterSpacing(0.025f);
            int headerColor = isFirstHeader
                    ? ensureContrast(palette.primaryAccent, sheetBg, 5.5)
                    : ensureContrast(palette.onSurfaceVariant, sheetBg, 5.5);
            tv.setTextColor(headerColor);
        }

        View optionsView = ExpressiveMediaStyleKit.findView(itemView, idOptions);
        if (optionsView instanceof ImageView && optionsView.getVisibility() == View.VISIBLE) {
            ImageView iv = (ImageView) optionsView;
            iv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            int size = ExpressiveMediaStyleKit.dp(density, 34f);
            ViewGroup.LayoutParams olp = iv.getLayoutParams();
            if (olp != null) {
                olp.width = size;
                olp.height = size;
                centerConstraintVertically(olp);
                iv.setLayoutParams(olp);
            }
            int pad = ExpressiveMediaStyleKit.dp(density, 7f);
            iv.setPadding(pad, pad, pad, pad);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            MoreVertDrawable mvDrawable = iv.getDrawable() instanceof MoreVertDrawable
                    ? (MoreVertDrawable) iv.getDrawable()
                    : new MoreVertDrawable(density);
            mvDrawable.setColor(ensureContrast(palette.onSurface, cardBg, 5.5));
            iv.setImageDrawable(mvDrawable);
            iv.setImageTintList(null);
            iv.setBackground(createCircularPillDrawable(
                    cardBg,
                    0, 0,
                    MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x33)
            ));
            ExpressiveMediaStyleKit.attachSpringPressEffect(iv);
        }
    }

    private static void ensureSectionMeta(Object itemObj) {
        if (sectionMetaResolved || itemObj == null) {
            return;
        }
        try {
            Class<?> headerCls = Class.forName(itemObj.getClass().getSuperclass().getName() + "$a",
                    false, itemObj.getClass().getClassLoader());
            Field historyField = headerCls.getDeclaredField("e");
            historyField.setAccessible(true);
            cachedHistorySection = historyField.getInt(null);
            Field currentField = headerCls.getDeclaredField("f");
            currentField.setAccessible(true);
            cachedCurrentSection = currentField.getInt(null);
            itemSectionFieldCached = itemObj.getClass().getDeclaredField("b");
            itemSectionFieldCached.setAccessible(true);
            sectionMetaResolved = true;
        } catch (Throwable ignored) {
            // A transient/obfuscation mismatch must not permanently disable section
            // metadata for every later queue update.
            sectionMetaResolved = false;
            itemSectionFieldCached = null;
            cachedHistorySection = -1;
            cachedCurrentSection = -1;
        }
    }

    private int computeGroupPosition(View itemView, boolean isSuggestions) {
        if (isSuggestions) {
            if (suggestionsRv == null || itemView.getParent() != suggestionsRv) {
                return GROUP_SINGLE;
            }
            RecyclerView.Adapter<?> a = suggestionsRv.getAdapter();
            int pos = suggestionsRv.getChildAdapterPosition(itemView);
            int count = a != null ? a.getItemCount() : 0;
            if (pos == RecyclerView.NO_POSITION || count <= 1) {
                return GROUP_SINGLE;
            }
            if (pos == 0) {
                return GROUP_FIRST;
            }
            if (pos == count - 1) {
                return GROUP_LAST;
            }
            return GROUP_MIDDLE;
        }

        if (playQueueRv == null || itemView.getParent() != playQueueRv) {
            return GROUP_SINGLE;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (!(a instanceof ListAdapter)) {
            return GROUP_SINGLE;
        }
        int pos = playQueueRv.getChildAdapterPosition(itemView);
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        if (pos < 0 || pos >= list.size()) {
            return GROUP_SINGLE;
        }
        Object cur = list.get(pos);
        if (cur == null || !cur.getClass().getName().endsWith("$b")) {
            return GROUP_SINGLE;
        }
        ensureSectionMeta(cur);
        if (itemSectionFieldCached == null) {
            return GROUP_SINGLE;
        }
        try {
            int sec = itemSectionFieldCached.getInt(cur);
            if (sec == cachedHistorySection || sec == cachedCurrentSection) {
                return GROUP_SINGLE;
            }
            boolean breakForDrag = isDraggingItem && draggedAdapterPos != RecyclerView.NO_POSITION;
            boolean samePrev = (!breakForDrag || (pos - 1) != draggedAdapterPos)
                    && isSameQueueSectionItem(list, pos - 1, sec);
            boolean sameNext = (!breakForDrag || (pos + 1) != draggedAdapterPos)
                    && isSameQueueSectionItem(list, pos + 1, sec);
            if (samePrev && sameNext) return GROUP_MIDDLE;
            if (sameNext) return GROUP_FIRST;
            if (samePrev) return GROUP_LAST;
            return GROUP_SINGLE;
        } catch (Throwable ignored) {
            return GROUP_SINGLE;
        }
    }

    private static boolean isSameQueueSectionItem(List<?> list, int idx, int targetSec) {
        if (idx < 0 || idx >= list.size() || itemSectionFieldCached == null) {
            return false;
        }
        Object obj = list.get(idx);
        if (obj == null || !obj.getClass().getName().endsWith("$b")) {
            return false;
        }
        try {
            return itemSectionFieldCached.getInt(obj) == targetSec;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private int resolveSectionAtPosition(int pos) {
        if (playQueueRv == null || pos == RecyclerView.NO_POSITION) {
            return Integer.MIN_VALUE;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (!(a instanceof ListAdapter)) {
            return Integer.MIN_VALUE;
        }
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        if (pos < 0 || pos >= list.size()) {
            return Integer.MIN_VALUE;
        }
        Object cur = list.get(pos);
        if (cur == null || !cur.getClass().getName().endsWith("$b")) {
            return Integer.MIN_VALUE;
        }
        ensureSectionMeta(cur);
        if (itemSectionFieldCached == null) {
            return Integer.MIN_VALUE;
        }
        try {
            return itemSectionFieldCached.getInt(cur);
        } catch (Throwable ignored) {
            return Integer.MIN_VALUE;
        }
    }

    private float computeDragGapOffsetY(View child) {
        if (!isDraggingItem
                || draggedAdapterPos == RecyclerView.NO_POSITION
                || draggedSection == Integer.MIN_VALUE
                || playQueueRv == null
                || child == null
                || isDraggedRow(child)
                || isReducedMotion(context)) {
            return 0f;
        }
        int pos = playQueueRv.getChildAdapterPosition(child);
        if (pos == RecyclerView.NO_POSITION || pos == draggedAdapterPos) {
            return 0f;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (!(a instanceof ListAdapter)) {
            return 0f;
        }
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        if (!isSameQueueSectionItem(list, pos, draggedSection)) {
            return 0f;
        }
        return (pos < draggedAdapterPos) ? -dpf(4f) : dpf(4f);
    }

    private void refreshDragGroupCorners() {
        if (destroyed || playQueueRv == null) {
            return;
        }
        for (int i = 0; i < playQueueRv.getChildCount(); i++) {
            View child = playQueueRv.getChildAt(i);
            if (child == null || isDraggedRow(child)) {
                continue;
            }
            if (ExpressiveMediaStyleKit.findView(child, idMoveButton) != null) {
                styleQueueItemRow(child, false);
            }
        }
    }

    private void animateDragParting(boolean animate) {
        if (destroyed || playQueueRv == null) {
            return;
        }
        refreshDragGroupCorners();
        boolean useAnim = animate && !isReducedMotion(context);
        for (int i = 0; i < playQueueRv.getChildCount(); i++) {
            View child = playQueueRv.getChildAt(i);
            if (child == null || isDraggedRow(child)) {
                continue;
            }
            float targetY = computeDragGapOffsetY(child);
            if (useAnim) {
                child.animate().cancel();
                child.animate()
                        .translationY(targetY)
                        .setDuration(190L)
                        .setInterpolator(SPRING_SPATIAL)
                        .start();
            } else {
                child.setTranslationY(targetY);
            }
        }
    }

    private void detachDragMovePreDraw() {
        if (dragMovePreDrawListener == null || playQueueRv == null) {
            dragMovePreDrawListener = null;
            return;
        }
        try {
            ViewTreeObserver vto = playQueueRv.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(dragMovePreDrawListener);
            }
        } catch (Throwable ignored) {
        }
        dragMovePreDrawListener = null;
    }

    private void scheduleDragSnapAnimation(final IdentityHashMap<View, Float> beforeVisualTops) {
        detachDragMovePreDraw();
        if (destroyed || playQueueRv == null) {
            return;
        }
        ViewTreeObserver vto = playQueueRv.getViewTreeObserver();
        if (vto == null || !vto.isAlive()) {
            return;
        }
        dragMovePreDrawListener = () -> {
            detachDragMovePreDraw();
            if (destroyed || playQueueRv == null) {
                return true;
            }
            refreshDragGroupCorners();
            boolean reduced = isReducedMotion(context);
            for (int i = 0; i < playQueueRv.getChildCount(); i++) {
                View child = playQueueRv.getChildAt(i);
                if (child == null || isDraggedRow(child)) {
                    continue;
                }
                if (reduced) {
                    child.setTranslationY(0f);
                    continue;
                }
                float targetGapY = computeDragGapOffsetY(child);
                Float oldVisualTop = beforeVisualTops.get(child);
                if (oldVisualTop != null) {
                    float startY = oldVisualTop - child.getTop();
                    float travel = Math.abs(startY - targetGapY);
                    if (travel > 1f) {
                        child.animate().cancel();
                        child.setTranslationY(startY);
                        if (travel > dpf(24f)) {
                            child.setScaleX(0.985f);
                            child.setScaleY(0.985f);
                            child.animate()
                                    .translationY(targetGapY)
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(230L)
                                    .setInterpolator(SPRING_SPATIAL)
                                    .start();
                        } else {
                            child.animate()
                                    .translationY(targetGapY)
                                    .setDuration(180L)
                                    .setInterpolator(SPRING_SPATIAL)
                                    .start();
                        }
                    }
                } else {
                    child.setTranslationY(targetGapY);
                }
            }
            return true;
        };
        vto.addOnPreDrawListener(dragMovePreDrawListener);
    }

    private void styleQueueItemRow(View itemView, boolean isSuggestions) {
        int groupPos = computeGroupPosition(itemView, isSuggestions);
        boolean isCurrentlyPlaying = styleQueueItemRowInternal(
                itemView,
                activePalette,
                density,
                idArtwork,
                idTitle,
                idArtistName,
                idMoveButton,
                idOptions,
                idExplicit,
                idExtraIcon,
                idVideoIcon,
                idAiIcon,
                idPayToStreamIcon,
                idAdd,
                idQualityBadge,
                idLeftGuide,
                idDuration,
                isSuggestions,
                isPlayingNow && !destroyed,
                groupPos
        );
        if (!isSuggestions) {
            syncPlayingEqOnRow(itemView, isCurrentlyPlaying);
            View artView = ExpressiveMediaStyleKit.findView(itemView, idArtwork);
            View tView = ExpressiveMediaStyleKit.findView(itemView, idTitle);
            boolean isHistory = !isCurrentlyPlaying && tView != null && tView.getAlpha() < 0.75f;
            syncJamAvatarBadgeOnRow(itemView, artView, isCurrentlyPlaying, isHistory);
        }
    }

    private JamModels.TrackAttribution resolveRowAttribution(View itemView) {
        if (!MaterialYouConfig.isJamSessionPatchInstalled()
                || !JamSessionManager.isSessionActive()
                || playQueueRv == null
                || itemView.getParent() != playQueueRv) {
            return null;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (!(a instanceof ListAdapter)) {
            return null;
        }
        int pos = playQueueRv.getChildAdapterPosition(itemView);
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        if (pos < 0 || pos >= list.size()) {
            return null;
        }
        Object cur = list.get(pos);
        if (cur == null || !cur.getClass().getName().endsWith("$b")) {
            return null;
        }
        try {
            if (itemPlayQueueFieldCached == null) {
                Field f = cur.getClass().getDeclaredField("a");
                f.setAccessible(true);
                itemPlayQueueFieldCached = f;
            }
            Object pqItem = itemPlayQueueFieldCached.get(cur);
            if (pqItem == null) {
                return null;
            }
            String[] s = JamTidalBridge.nativeExtractQueueItem(pqItem);
            if (s == null || s.length < 2) {
                return null;
            }
            return JamSessionManager.getTrackAttribution(s[0], s[1]);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void syncJamAvatarBadgeOnRow(
            View itemView,
            View artView,
            boolean isCurrentlyPlaying,
            boolean isHistory
    ) {
        JamModels.TrackAttribution attr = resolveRowAttribution(itemView);
        if (attr == null || artView == null) {
            clearJamAvatarBadge(itemView);
            return;
        }
        Object existing = itemView.getTag(TAG_JAM_AVATAR_BADGE);
        JamAvatarCache.AddedByAvatarBadgeDrawable badge = existing instanceof JamAvatarCache.AddedByAvatarBadgeDrawable
                ? (JamAvatarCache.AddedByAvatarBadgeDrawable) existing
                : null;
        if (badge == null) {
            badge = new JamAvatarCache.AddedByAvatarBadgeDrawable(density, 1.75f);
            itemView.setTag(TAG_JAM_AVATAR_BADGE, badge);
            itemView.getOverlay().add(badge);
            if (!Boolean.TRUE.equals(itemView.getTag(TAG_JAM_BADGE_LAYOUT_HOOKED))) {
                itemView.setTag(TAG_JAM_BADGE_LAYOUT_HOOKED, Boolean.TRUE);
                itemView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                    Object dObj = v.getTag(TAG_JAM_AVATAR_BADGE);
                    if (dObj instanceof JamAvatarCache.AddedByAvatarBadgeDrawable) {
                        View av = ExpressiveMediaStyleKit.findView(v, idArtwork);
                        layoutJamAvatarBadge(av, (JamAvatarCache.AddedByAvatarBadgeDrawable) dObj);
                    }
                });
            }
        }
        boolean lightMode = MaterialYouColorEngine.isLightMode(context);
        boolean amoled = MaterialYouColorEngine.isEffectiveAmoledBlack();
        int ringColor;
        if (isCurrentlyPlaying) {
            ringColor = lightMode
                    ? MaterialYouColorEngine.blendRgb(MaterialYouColorEngine.getPrimaryContainer(), 0xFFFFFFFF, 0.08f)
                    : MaterialYouColorEngine.blendRgb(activePalette.surfaceContainerHigh, activePalette.primaryAccent, 0.22f);
        } else if (isHistory) {
            ringColor = activePalette.surfaceBase;
        } else {
            ringColor = lightMode
                    ? MaterialYouColorEngine.blendRgb(0xFFFFFFFF, activePalette.surfaceBase, 0.24f)
                    : (amoled ? activePalette.surfaceContainer : activePalette.surfaceContainer);
        }
        badge.update(
                attr.addedBy,
                attr.avatarUrl,
                ringColor,
                JamAvatarCache.resolveFallbackBg(attr.addedBy, MaterialYouColorEngine.getPrimaryContainer()),
                JamAvatarCache.resolveFallbackFg(attr.addedBy, MaterialYouColorEngine.getOnPrimaryContainer()),
                itemView
        );
        layoutJamAvatarBadge(artView, badge);
    }

    private void layoutJamAvatarBadge(View artView, JamAvatarCache.AddedByAvatarBadgeDrawable badge) {
        if (artView == null || badge == null || artView.getWidth() <= 0 || artView.getHeight() <= 0) {
            return;
        }
        int sz = dp(19f);
        int right = artView.getRight() + dp(2f);
        int bottom = artView.getBottom() + dp(2f);
        badge.setBounds(right - sz, bottom - sz, right, bottom);
    }

    private static void clearJamAvatarBadge(View itemView) {
        if (itemView == null) {
            return;
        }
        Object existing = itemView.getTag(TAG_JAM_AVATAR_BADGE);
        if (existing instanceof JamAvatarCache.AddedByAvatarBadgeDrawable) {
            itemView.getOverlay().remove((JamAvatarCache.AddedByAvatarBadgeDrawable) existing);
            itemView.setTag(TAG_JAM_AVATAR_BADGE, null);
        }
    }

    private void syncPlayingEqOnRow(View itemView, boolean isCurrentlyPlaying) {
        Object existing = itemView.getTag(TAG_PLAYING_EQ);
        PlayingEqualizerDrawable eq = existing instanceof PlayingEqualizerDrawable
                ? (PlayingEqualizerDrawable) existing
                : null;
        if (isCurrentlyPlaying) {
            if (eq == null) {
                eq = new PlayingEqualizerDrawable(density);
                itemView.setTag(TAG_PLAYING_EQ, eq);
                itemView.getOverlay().add(eq);
                if (!Boolean.TRUE.equals(itemView.getTag(TAG_EQ_LAYOUT_HOOKED))) {
                    itemView.setTag(TAG_EQ_LAYOUT_HOOKED, Boolean.TRUE);
                    itemView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                        Object dObj = v.getTag(TAG_PLAYING_EQ);
                        if (dObj instanceof PlayingEqualizerDrawable) {
                            layoutPlayingEq(v, (PlayingEqualizerDrawable) dObj);
                        }
                    });
                }
            }
            activeEqDrawables.add(eq);
            eq.setColor(activePalette.primaryAccent);
            eq.setReducedMotion(isReducedMotion(context));
            eq.setPlaying(isPlayingNow && !destroyed);
            layoutPlayingEq(itemView, eq);
        } else if (eq != null) {
            eq.setPlaying(false);
            itemView.getOverlay().remove(eq);
            itemView.setTag(TAG_PLAYING_EQ, null);
            activeEqDrawables.remove(eq);
        }
    }

    private void pauseEqOnRow(View itemView) {
        Object existing = itemView.getTag(TAG_PLAYING_EQ);
        if (existing instanceof PlayingEqualizerDrawable) {
            ((PlayingEqualizerDrawable) existing).setPlaying(false);
        }
    }

    private void updatePlayingEqState() {
        boolean playing = isPlayingNow && !destroyed;
        boolean reduced = isReducedMotion(context);
        for (PlayingEqualizerDrawable d : activeEqDrawables) {
            if (d != null) {
                d.setReducedMotion(reduced);
                d.setPlaying(playing);
            }
        }
        syncAttachedQueueArtworkStates(playQueueRv, playing);
        syncAttachedQueueArtworkStates(suggestionsRv, playing);
    }

    private void syncAttachedQueueArtworkStates(RecyclerView rv, boolean playing) {
        if (rv == null) {
            return;
        }
        for (int i = 0; i < rv.getChildCount(); i++) {
            View child = rv.getChildAt(i);
            if (child == null) {
                continue;
            }
            View art = ExpressiveMediaStyleKit.findView(child, idArtwork);
            if (art != null) {
                boolean isCur = child.getTag(TAG_PLAYING_EQ) != null;
                ExpressiveCoverShapeViews.updateExplicitPlayingState(art, isCur, playing);
            }
        }
    }

    private void layoutPlayingEq(View row, PlayingEqualizerDrawable eq) {
        if (row == null || eq == null) {
            return;
        }
        int w = row.getWidth();
        int h = row.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        int dw = dp(20f);
        int dh = dp(20f);
        int right = w - dp(66f);
        int top = (h - dh) / 2;
        eq.setBounds(right - dw, top, right, top + dh);
    }

    private static void styleQueueItemRowFallback(View itemView, ExpressivePalette palette, boolean isSuggestions) {
        Context ctx = itemView.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        styleQueueItemRowInternal(
                itemView,
                palette,
                density,
                ExpressiveMediaStyleKit.getId(ctx, "artwork"),
                ExpressiveMediaStyleKit.getId(ctx, "title"),
                ExpressiveMediaStyleKit.getId(ctx, "artistName"),
                ExpressiveMediaStyleKit.getId(ctx, "moveButton"),
                ExpressiveMediaStyleKit.getId(ctx, "options"),
                ExpressiveMediaStyleKit.getId(ctx, "explicit"),
                ExpressiveMediaStyleKit.getId(ctx, "extraIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "videoIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "aiIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "payToStreamIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "add"),
                ExpressiveMediaStyleKit.getId(ctx, "qualityBadge"),
                ExpressiveMediaStyleKit.getId(ctx, "leftGuide"),
                ExpressiveMediaStyleKit.getId(ctx, "duration"),
                isSuggestions,
                false,
                GROUP_SINGLE
        );
    }

    private static boolean styleQueueItemRowInternal(
            View itemView,
            ExpressivePalette palette,
            float density,
            int idArtwork,
            int idTitle,
            int idArtistName,
            int idMoveButton,
            int idOptions,
            int idExplicit,
            int idExtraIcon,
            int idVideoIcon,
            int idAiIcon,
            int idPayToStreamIcon,
            int idAdd,
            int idQualityBadge,
            int idLeftGuide,
            int idDuration,
            boolean isSuggestions,
            boolean isPlayingNow,
            int groupPos
    ) {
        Context ctx = itemView.getContext();
        boolean lightMode = MaterialYouColorEngine.isLightMode(ctx);
        boolean amoled = MaterialYouColorEngine.isEffectiveAmoledBlack();
        boolean de = "de".equals(Locale.getDefault().getLanguage());
        int sheetBg = resolveSheetBg(lightMode);
        int cardBg = resolveCardBg(lightMode);

        itemView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);

        View artView = ExpressiveMediaStyleKit.findView(itemView, idArtwork);
        View moveBtn = ExpressiveMediaStyleKit.findView(itemView, idMoveButton);
        View tView = ExpressiveMediaStyleKit.findView(itemView, idTitle);
        View aView = ExpressiveMediaStyleKit.findView(itemView, idArtistName);
        View payView = ExpressiveMediaStyleKit.findView(itemView, idPayToStreamIcon);
        View extraView = ExpressiveMediaStyleKit.findView(itemView, idExtraIcon);
        View aiView = ExpressiveMediaStyleKit.findView(itemView, idAiIcon);
        View durationView = isSuggestions ? ExpressiveMediaStyleKit.findView(itemView, idDuration) : null;
        boolean isVideo = isSuggestions && durationView != null;
        View qualityBadge = isSuggestions ? ExpressiveMediaStyleKit.findView(itemView, idQualityBadge) : null;

        // In TIDAL's Suggestions delegates: tracks (suggestions/e) reuse now_playing_cell_item.xml
        // and place the "+" add icon in @id/moveButton; videos (suggestions/f) place it in @id/options.
        View addBtn = null;
        if (isSuggestions) {
            if (isVideo) {
                addBtn = ExpressiveMediaStyleKit.findView(itemView, idOptions);
            } else {
                addBtn = moveBtn != null ? moveBtn : ExpressiveMediaStyleKit.findView(itemView, idAdd);
            }
        }

        boolean isCurrentlyPlaying = !isSuggestions
                && moveBtn != null
                && moveBtn.getVisibility() != View.VISIBLE;
        boolean isHistory = !isSuggestions
                && !isCurrentlyPlaying
                && tView != null
                && tView.getAlpha() < 0.75f;

        if (artView != null) {
            if (isVideo) {
                int vw = ExpressiveMediaStyleKit.dp(density, 64f);
                int vh = ExpressiveMediaStyleKit.dp(density, 36f);
                ViewGroup.LayoutParams alp = artView.getLayoutParams();
                if (alp != null) {
                    boolean changed = alp.width != vw || alp.height != vh;
                    if (alp instanceof ViewGroup.MarginLayoutParams
                            && ((ViewGroup.MarginLayoutParams) alp).getMarginStart() != 0) {
                        ((ViewGroup.MarginLayoutParams) alp).setMarginStart(0);
                        changed = true;
                    }
                    if (changed) {
                        alp.width = vw;
                        alp.height = vh;
                        artView.setLayoutParams(alp);
                    }
                }
                ExpressiveMediaStyleKit.setShapeableImageCornerRadius(
                        artView, ExpressiveMediaStyleKit.dpf(density, 10f));
            } else {
                int artSize = ExpressiveMediaStyleKit.dp(density, isCurrentlyPlaying ? 54f : 48f);
                ViewGroup.LayoutParams alp = artView.getLayoutParams();
                if (alp != null && (alp.width != artSize || alp.height != artSize)) {
                    alp.width = artSize;
                    alp.height = artSize;
                    artView.setLayoutParams(alp);
                }
                if (MaterialYouConfig.isExpressiveCoverShapesEnabled()) {
                    CharSequence tCs = (tView instanceof TextView) ? ((TextView) tView).getText() : null;
                    CharSequence aCs = (aView instanceof TextView) ? ((TextView) aView).getText() : null;
                    String seed = (tCs != null ? tCs : "") + "|" + (aCs != null ? aCs : "");
                    ExpressiveCoverShapeViews.attachExplicitPlayingCover(
                            artView, seed, isCurrentlyPlaying, isPlayingNow, density);
                } else {
                    ExpressiveMediaStyleKit.setShapeableImageCornerRadiusIfSquare(
                            artView, ExpressiveMediaStyleKit.dpf(density, isCurrentlyPlaying ? 14f : 12f), density);
                }
            }
        }

        if (isSuggestions) {
            if (!isVideo) {
                View leftGuide = ExpressiveMediaStyleKit.findView(itemView, idLeftGuide);
                if (leftGuide != null && leftGuide.getLayoutParams() != null) {
                    int gapW = ExpressiveMediaStyleKit.dp(density, 12f);
                    if (leftGuide.getLayoutParams().width != gapW) {
                        leftGuide.getLayoutParams().width = gapW;
                        leftGuide.setLayoutParams(leftGuide.getLayoutParams());
                    }
                }
            }
            if (addBtn instanceof ImageView) {
                styleSuggestedAddButton((ImageView) addBtn, palette, density, de);
            }
        } else if (itemView instanceof ViewGroup) {
            ensureQueueRowLayout((ViewGroup) itemView, artView, moveBtn, aView, payView, extraView, aiView,
                    idArtwork, idMoveButton, density, isCurrentlyPlaying, de);
        }

        // Uniform outer height across GROUP_FIRST/MIDDLE/LAST/SINGLE prevents layout jumps while dragging!
        int insetH = ExpressiveMediaStyleKit.dp(density, 14f);
        int insetTop;
        int insetBot;
        if (isCurrentlyPlaying) {
            insetTop = ExpressiveMediaStyleKit.dp(density, 6f);
            insetBot = ExpressiveMediaStyleKit.dp(density, 6f);
        } else {
            insetTop = ExpressiveMediaStyleKit.dp(density, 1.5f);
            insetBot = ExpressiveMediaStyleKit.dp(density, 1.5f);
        }

        int bodyH = ExpressiveMediaStyleKit.dp(density,
                isCurrentlyPlaying ? 76f : (isHistory ? 62f : (isVideo ? 72f : 68f)));
        int targetH = bodyH + insetTop + insetBot;
        if (itemView.getMinimumHeight() != targetH) {
            itemView.setMinimumHeight(targetH);
        }
        ViewGroup.LayoutParams ilp = itemView.getLayoutParams();
        if (ilp != null && ilp.height != targetH) {
            ilp.height = targetH;
            itemView.setLayoutParams(ilp);
        }

        int effectiveRowBg;
        if (isCurrentlyPlaying) {
            effectiveRowBg = lightMode
                    ? MaterialYouColorEngine.blendRgb(
                            MaterialYouColorEngine.getPrimaryContainer(), cardBg, 0.08f)
                    : MaterialYouColorEngine.blendRgb(cardBg, palette.primaryAccent, 0.24f);
        } else if (isHistory) {
            effectiveRowBg = MaterialYouColorEngine.blendRgb(sheetBg, cardBg, lightMode ? 0.62f : 0.45f);
        } else {
            effectiveRowBg = cardBg;
        }

        long styleSig = (((long) (isCurrentlyPlaying ? 1 : 0)) << 62)
                | (((long) (isHistory ? 1 : 0)) << 61)
                | (((long) (isSuggestions ? 1 : 0)) << 60)
                | (((long) (isVideo ? 1 : 0)) << 59)
                | (((long) (lightMode ? 1 : 0)) << 58)
                | (((long) (amoled ? 1 : 0)) << 57)
                | (((long) (groupPos & 0x3)) << 55)
                | (((long) effectiveRowBg & 0x00FFFFFFL) << 28)
                | ((long) palette.primaryAccent & 0x0FFFFFFFL);
        Object prevSig = itemView.getTag(TAG_ROW_STYLE_SIG);
        boolean styleChanged = !(prevSig instanceof Long) || ((Long) prevSig).longValue() != styleSig;

        if (styleChanged) {
            itemView.setTag(TAG_ROW_STYLE_SIG, styleSig);
            float[] radii = resolveRowCornerRadii(density, isCurrentlyPlaying, isHistory, groupPos);

            GradientDrawable cardFill = new GradientDrawable();
            cardFill.setShape(GradientDrawable.RECTANGLE);
            cardFill.setCornerRadii(radii);
            if (isCurrentlyPlaying) {
                cardFill.setColor(effectiveRowBg);
            } else if (isHistory) {
                cardFill.setColor(MaterialYouColorEngine.withAlpha(cardBg, lightMode ? 0x9E : 0x72));
            } else {
                cardFill.setColor(cardBg);
            }

            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadii(radii);
            mask.setColor(0xFFFFFFFF);

            RippleDrawable ripple = new RippleDrawable(
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x2A)),
                    cardFill,
                    mask
            );
            itemView.setBackground(new InsetDrawable(ripple, insetH, insetTop, insetH, insetBot));

            int padStartInner = isSuggestions ? 12 : (isCurrentlyPlaying ? 14 : (isHistory ? 8 : 6));
            int padEndInner = isSuggestions ? 12 : 12;
            itemView.setPaddingRelative(
                    insetH + ExpressiveMediaStyleKit.dp(density, padStartInner),
                    insetTop + ExpressiveMediaStyleKit.dp(density, 4f),
                    insetH + ExpressiveMediaStyleKit.dp(density, padEndInner),
                    insetBot + ExpressiveMediaStyleKit.dp(density, 4f)
            );
        }

        int titleColor;
        int artistColor;
        if (isCurrentlyPlaying) {
            int rawTitle = lightMode
                    ? MaterialYouColorEngine.getOnPrimaryContainer()
                    : palette.primaryAccent;
            titleColor = ensureContrast(rawTitle, effectiveRowBg, 6.8);
            artistColor = ensureContrast(
                    MaterialYouColorEngine.blendRgb(palette.onSurface, palette.primaryAccent, 0.22f),
                    effectiveRowBg, 5.4);
        } else if (isHistory) {
            titleColor = ensureContrast(palette.onSurface, effectiveRowBg, 5.8);
            artistColor = ensureContrast(palette.onSurfaceVariant, effectiveRowBg, 4.6);
        } else {
            titleColor = ensureContrast(palette.onSurface, effectiveRowBg, 8.8);
            artistColor = ensureContrast(palette.onSurfaceVariant, effectiveRowBg, 5.8);
        }

        if (tView instanceof TextView) {
            TextView tv = (TextView) tView;
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, isCurrentlyPlaying ? 15.5f : 15f);
            tv.setTypeface(Typeface.create("sans-serif-medium",
                    isCurrentlyPlaying ? Typeface.BOLD : Typeface.NORMAL));
            tv.setTextColor(titleColor);
        }
        if (aView instanceof TextView) {
            TextView av = (TextView) aView;
            av.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            av.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            av.setTextColor(artistColor);
        }
        if (durationView instanceof TextView) {
            TextView dv = (TextView) durationView;
            dv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            dv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            dv.setTextColor(artistColor);
        }

        if (moveBtn instanceof ImageView && !isSuggestions) {
            ImageView mv = (ImageView) moveBtn;
            mv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            DragIndicatorDrawable dragIcon = mv.getDrawable() instanceof DragIndicatorDrawable
                    ? (DragIndicatorDrawable) mv.getDrawable()
                    : new DragIndicatorDrawable(density);
            dragIcon.setColor(ensureContrast(palette.onSurfaceVariant, effectiveRowBg, 4.0));
            mv.setImageDrawable(dragIcon);
            mv.setImageTintList(null);
            mv.setBackground(null);
            mv.setContentDescription(de ? "Reihenfolge ändern" : "Reorder track");
        }

        if (!isSuggestions) {
            Object optObj = itemView.getTag(TAG_ROW_OPTIONS_BTN);
            if (optObj instanceof ImageView) {
                styleRowOptionsPill((ImageView) optObj, palette, density, lightMode,
                        isCurrentlyPlaying, isHistory, styleChanged, de);
            }
        }

        int badgeTint = isCurrentlyPlaying
                ? ensureContrast(palette.primaryAccent, effectiveRowBg, 4.5)
                : artistColor;
        View explicitView = ExpressiveMediaStyleKit.findView(itemView, idExplicit);
        if (explicitView instanceof ImageView && explicitView.getVisibility() == View.VISIBLE) {
            ImageView ev = (ImageView) explicitView;
            ev.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            ev.setImageTintMode(PorterDuff.Mode.MULTIPLY);
            ev.setImageTintList(ColorStateList.valueOf(artistColor));
        }
        tintIconView(qualityBadge, badgeTint);
        tintIconView(ExpressiveMediaStyleKit.findView(itemView, idVideoIcon), artistColor);
        tintIconView(ExpressiveMediaStyleKit.findView(itemView, idExtraIcon), badgeTint);
        tintIconView(ExpressiveMediaStyleKit.findView(itemView, idAiIcon), artistColor);
        if (payView instanceof ImageView) {
            ((ImageView) payView).setImageTintList(null);
        }
        return isCurrentlyPlaying;
    }

    private static float[] resolveRowCornerRadii(
            float density,
            boolean isCurrentlyPlaying,
            boolean isHistory,
            int groupPos
    ) {
        if (isCurrentlyPlaying) {
            float r = ExpressiveMediaStyleKit.dpf(density, 26f);
            return new float[]{r, r, r, r, r, r, r, r};
        }
        if (isHistory) {
            float r = ExpressiveMediaStyleKit.dpf(density, 16f);
            return new float[]{r, r, r, r, r, r, r, r};
        }
        float outer = ExpressiveMediaStyleKit.dpf(density, 22f);
        float inner = ExpressiveMediaStyleKit.dpf(density, 6f);
        switch (groupPos) {
            case GROUP_FIRST:
                return new float[]{outer, outer, outer, outer, inner, inner, inner, inner};
            case GROUP_MIDDLE:
                return new float[]{inner, inner, inner, inner, inner, inner, inner, inner};
            case GROUP_LAST:
                return new float[]{inner, inner, inner, inner, outer, outer, outer, outer};
            case GROUP_SINGLE:
            default:
                return new float[]{outer, outer, outer, outer, outer, outer, outer, outer};
        }
    }

    private static void styleSuggestedAddButton(
            ImageView addBtn,
            ExpressivePalette palette,
            float density,
            boolean de
    ) {
        int btnSize = ExpressiveMediaStyleKit.dp(density, 38f);
        ViewGroup.LayoutParams lp = addBtn.getLayoutParams();
        if (lp != null) {
            boolean changed = lp.width != btnSize || lp.height != btnSize;
            if (lp instanceof ViewGroup.MarginLayoutParams
                    && ((ViewGroup.MarginLayoutParams) lp).getMarginEnd() != 0) {
                ((ViewGroup.MarginLayoutParams) lp).setMarginEnd(0);
                changed = true;
            }
            if (changed) {
                lp.width = btnSize;
                lp.height = btnSize;
                addBtn.setLayoutParams(lp);
            }
        }
        addBtn.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        int pad = ExpressiveMediaStyleKit.dp(density, 9f);
        addBtn.setPadding(pad, pad, pad, pad);
        addBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        addBtn.setContentDescription(de ? "Zur Warteschlange hinzufügen" : "Add to queue");

        AddToQueueDrawable icon = addBtn.getDrawable() instanceof AddToQueueDrawable
                ? (AddToQueueDrawable) addBtn.getDrawable()
                : new AddToQueueDrawable(density);
        int bg = MaterialYouColorEngine.getPrimaryContainer();
        int fg = ensureContrast(MaterialYouColorEngine.getOnPrimaryContainer(), bg, 7.0);
        icon.setColor(fg);
        addBtn.setImageDrawable(icon);
        addBtn.setImageTintList(null);
        addBtn.setBackground(createCircularPillDrawable(
                bg, 0, 0,
                MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x36)
        ));

        // Do NOT overwrite TIDAL's OnClickListener — trigger haptic + brief checkmark confirmation via OnTouchListener.
        if (!Boolean.TRUE.equals(addBtn.getTag(TAG_ADD_HOOKED))) {
            addBtn.setTag(TAG_ADD_HOOKED, Boolean.TRUE);
            addBtn.setOnTouchListener((v, ev) -> {
                if (!v.isEnabled()) {
                    return false;
                }
                boolean reduced = isReducedMotion(v.getContext());
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    if (!reduced) {
                        v.animate().cancel();
                        v.animate().scaleX(0.88f).scaleY(0.88f).setDuration(85L)
                                .setInterpolator(EFFECTS_SMOOTH).start();
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (!reduced) {
                        v.animate().cancel();
                        v.animate().scaleX(1f).scaleY(1f).setDuration(240L)
                                .setInterpolator(SPRING_BOUNCY).start();
                    }
                    if (action == MotionEvent.ACTION_UP
                            && ev.getX() >= 0f && ev.getX() <= v.getWidth()
                            && ev.getY() >= 0f && ev.getY() <= v.getHeight()) {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        if (v instanceof ImageView) {
                            Drawable d = ((ImageView) v).getDrawable();
                            if (d instanceof AddToQueueDrawable) {
                                final AddToQueueDrawable ad = (AddToQueueDrawable) d;
                                ad.setChecked(true);
                                v.postDelayed(() -> ad.setChecked(false), 480L);
                            }
                        }
                    }
                }
                return false;
            });
        }
    }

    private static void ensureQueueRowLayout(
            ViewGroup row,
            View artView,
            View moveBtn,
            View artistView,
            View payView,
            View extraView,
            View aiView,
            int idArtwork,
            int idMoveButton,
            float density,
            boolean isCurrentlyPlaying,
            boolean de
    ) {
        if (moveBtn == null || artView == null) {
            return;
        }
        ImageView optBtn;
        Object existingOpt = row.getTag(TAG_ROW_OPTIONS_BTN);
        if (existingOpt instanceof ImageView) {
            optBtn = (ImageView) existingOpt;
        } else {
            optBtn = new ImageView(row.getContext());
            optBtn.setId(ID_ROW_OPTIONS_BTN);
            optBtn.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            optBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int pH = ExpressiveMediaStyleKit.dp(density, 6f);
            int pV = ExpressiveMediaStyleKit.dp(density, 9f);
            optBtn.setPadding(pH, pV, pH, pV);
            optBtn.setClickable(true);
            optBtn.setFocusable(true);
            optBtn.setContentDescription(de ? "Titeloptionen" : "Track options");
            optBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                row.performLongClick();
            });
            ExpressiveMediaStyleKit.attachSpringPressEffect(optBtn);

            ViewGroup.LayoutParams lp = createConstraintParamsLike(moveBtn.getLayoutParams(),
                    ExpressiveMediaStyleKit.dp(density, 30f),
                    ExpressiveMediaStyleKit.dp(density, 36f));
            setConstraintFields(lp, -1, -1, -1, 0, 0, 0, 0);
            row.addView(optBtn, lp);
            row.setTag(TAG_ROW_OPTIONS_BTN, optBtn);
        }

        int optW = ExpressiveMediaStyleKit.dp(density, isCurrentlyPlaying ? 32f : 30f);
        int optH = ExpressiveMediaStyleKit.dp(density, isCurrentlyPlaying ? 38f : 36f);
        ViewGroup.LayoutParams optLp = optBtn.getLayoutParams();
        if (optLp != null && (optLp.width != optW || optLp.height != optH)) {
            optLp.width = optW;
            optLp.height = optH;
            optBtn.setLayoutParams(optLp);
        }

        if (!Boolean.TRUE.equals(row.getTag(TAG_ROW_CONSTRAINTS_APPLIED))) {
            row.setTag(TAG_ROW_CONSTRAINTS_APPLIED, Boolean.TRUE);

            ViewGroup.LayoutParams mlp = moveBtn.getLayoutParams();
            if (mlp != null) {
                mlp.width = ExpressiveMediaStyleKit.dp(density, 36f);
                mlp.height = ExpressiveMediaStyleKit.dp(density, 48f);
                if (mlp instanceof ViewGroup.MarginLayoutParams) {
                    ((ViewGroup.MarginLayoutParams) mlp).setMarginStart(0);
                    ((ViewGroup.MarginLayoutParams) mlp).setMarginEnd(ExpressiveMediaStyleKit.dp(density, 2f));
                }
                setConstraintFields(mlp, 0, -1, idArtwork, -1, 0, 0, -1);
                moveBtn.setLayoutParams(mlp);
                int mpH = ExpressiveMediaStyleKit.dp(density, 8f);
                int mpV = ExpressiveMediaStyleKit.dp(density, 12f);
                moveBtn.setPadding(mpH, mpV, mpH, mpV);
                if (moveBtn instanceof ImageView) {
                    ((ImageView) moveBtn).setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                }
            }

            ViewGroup.LayoutParams alp = artView.getLayoutParams();
            if (alp != null) {
                setConstraintFields(alp, -1, idMoveButton, -2, -2, -2, -2, 0);
                artView.setLayoutParams(alp);
            }

            // Re-anchor every child whose endToStart still points at moveButton (now on the far left)
            // so the full title chain (title -> explicit -> videoIcon -> payToStreamIcon -> extraIcon -> aiIcon)
            // stays intact and terminates cleanly at ID_ROW_OPTIONS_BTN.
            boolean artistReanchored = false;
            int childCount = row.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View c = row.getChildAt(i);
                if (c == null || c == moveBtn || c == artView || c == optBtn) {
                    continue;
                }
                ViewGroup.LayoutParams clp = c.getLayoutParams();
                if (getConstraintEndToStart(clp) == idMoveButton) {
                    setConstraintFields(clp, -2, -2, ID_ROW_OPTIONS_BTN, -2, -2, -2, -2);
                    c.setLayoutParams(clp);
                    if (c == artistView) {
                        artistReanchored = true;
                    }
                }
            }
            if (!artistReanchored && artistView != null && artistView.getLayoutParams() != null) {
                ViewGroup.LayoutParams aLp = artistView.getLayoutParams();
                setConstraintFields(aLp, -2, -2, ID_ROW_OPTIONS_BTN, -2, -2, -2, -2);
                artistView.setLayoutParams(aLp);
            }
        }

        int textEndMargin = ExpressiveMediaStyleKit.dp(density, isCurrentlyPlaying ? 32f : 8f);
        if (artistView != null && artistView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams aMlp = (ViewGroup.MarginLayoutParams) artistView.getLayoutParams();
            if (aMlp.getMarginEnd() != textEndMargin) {
                aMlp.setMarginEnd(textEndMargin);
                artistView.setLayoutParams(aMlp);
            }
        }
        View titleTail = aiView != null ? aiView : (extraView != null ? extraView : payView);
        if (titleTail != null && titleTail.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams pMlp = (ViewGroup.MarginLayoutParams) titleTail.getLayoutParams();
            if (pMlp.getMarginEnd() != textEndMargin) {
                pMlp.setMarginEnd(textEndMargin);
                titleTail.setLayoutParams(pMlp);
            }
        }
    }

    private static void styleRowOptionsPill(
            ImageView optBtn,
            ExpressivePalette palette,
            float density,
            boolean lightMode,
            boolean isCurrentlyPlaying,
            boolean isHistory,
            boolean styleChanged,
            boolean de
    ) {
        optBtn.setAlpha(isHistory ? 0.58f : 1.0f);
        optBtn.setContentDescription(de ? "Titeloptionen" : "Track options");
        if (!styleChanged && optBtn.getDrawable() instanceof MoreVertDrawable) {
            return;
        }
        int pillBg;
        int iconFg;
        int cardBg = resolveCardBg(lightMode);
        if (isCurrentlyPlaying) {
            pillBg = MaterialYouColorEngine.getTertiaryContainer();
            iconFg = ensureContrast(MaterialYouColorEngine.getOnTertiaryContainer(), pillBg, 6.0);
        } else if (!isHistory) {
            pillBg = lightMode
                    ? MaterialYouColorEngine.blendRgb(palette.surfaceContainerHigh, cardBg, 0.35f)
                    : MaterialYouColorEngine.blendRgb(cardBg, MaterialYouColorEngine.getSurfaceContainerHighest(), 0.55f);
            iconFg = ensureContrast(palette.onSurfaceVariant, pillBg, 4.8);
        } else {
            pillBg = Color.TRANSPARENT;
            iconFg = ensureContrast(palette.onSurfaceVariant, resolveSheetBg(lightMode), 4.5);
        }

        MoreVertDrawable dots = optBtn.getDrawable() instanceof MoreVertDrawable
                ? (MoreVertDrawable) optBtn.getDrawable()
                : new MoreVertDrawable(density);
        dots.setColor(iconFg);
        optBtn.setImageDrawable(dots);
        optBtn.setImageTintList(null);

        optBtn.setBackground(createRoundedRipple(
                pillBg,
                ExpressiveMediaStyleKit.dpf(density, 15f),
                0, 0,
                MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x2E)
        ));
    }

    private static void resolveConstraintFields(Class<?> cls) {
        if (clpFieldsResolved) {
            return;
        }
        clpFieldsResolved = true;
        try {
            clpStartToStartField = cls.getField("startToStart");
            clpStartToEndField = cls.getField("startToEnd");
            clpEndToStartField = cls.getField("endToStart");
            clpEndToEndField = cls.getField("endToEnd");
            clpTopToTopField = cls.getField("topToTop");
            clpBottomToBottomField = cls.getField("bottomToBottom");
            clpGoneStartMarginField = cls.getField("goneStartMargin");
            clpGuideBeginField = cls.getField("guideBegin");
        } catch (Throwable ignored) {
        }
    }

    private static void setConstraintGuideBegin(View guideline, int px) {
        if (guideline == null || guideline.getLayoutParams() == null) {
            return;
        }
        ViewGroup.LayoutParams lp = guideline.getLayoutParams();
        Class<?> cls = lp.getClass();
        if (!cls.getName().endsWith("ConstraintLayout$LayoutParams")) {
            return;
        }
        try {
            resolveConstraintFields(cls);
            if (clpGuideBeginField != null && clpGuideBeginField.getInt(lp) != px) {
                clpGuideBeginField.setInt(lp, px);
                guideline.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void centerConstraintVertically(ViewGroup.LayoutParams lp) {
        if (lp == null) {
            return;
        }
        Class<?> cls = lp.getClass();
        if (!cls.getName().endsWith("ConstraintLayout$LayoutParams")) {
            return;
        }
        try {
            resolveConstraintFields(cls);
            if (clpBottomToBottomField != null) {
                clpBottomToBottomField.setInt(lp, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private static ViewGroup.LayoutParams createConstraintParamsLike(
            ViewGroup.LayoutParams template,
            int width,
            int height
    ) {
        if (template != null) {
            try {
                Constructor<?> ctor = template.getClass().getConstructor(int.class, int.class);
                return (ViewGroup.LayoutParams) ctor.newInstance(width, height);
            } catch (Throwable ignored) {
            }
        }
        return new ViewGroup.MarginLayoutParams(width, height);
    }

    private static int getConstraintEndToStart(ViewGroup.LayoutParams lp) {
        if (lp == null) {
            return -1;
        }
        Class<?> cls = lp.getClass();
        if (!cls.getName().endsWith("ConstraintLayout$LayoutParams")) {
            return -1;
        }
        try {
            resolveConstraintFields(cls);
            return clpEndToStartField != null ? clpEndToStartField.getInt(lp) : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Pass -2 to leave a ConstraintLayout$LayoutParams field untouched. */
    private static void setConstraintFields(
            ViewGroup.LayoutParams lp,
            int startToStart,
            int startToEnd,
            int endToStart,
            int endToEnd,
            int topToTop,
            int bottomToBottom,
            int goneStartMargin
    ) {
        if (lp == null) {
            return;
        }
        Class<?> cls = lp.getClass();
        if (!cls.getName().endsWith("ConstraintLayout$LayoutParams")) {
            return;
        }
        try {
            resolveConstraintFields(cls);
            if (startToStart != -2 && clpStartToStartField != null) clpStartToStartField.setInt(lp, startToStart);
            if (startToEnd != -2 && clpStartToEndField != null) clpStartToEndField.setInt(lp, startToEnd);
            if (endToStart != -2 && clpEndToStartField != null) clpEndToStartField.setInt(lp, endToStart);
            if (endToEnd != -2 && clpEndToEndField != null) clpEndToEndField.setInt(lp, endToEnd);
            if (topToTop != -2 && clpTopToTopField != null) clpTopToTopField.setInt(lp, topToTop);
            if (bottomToBottom != -2 && clpBottomToBottomField != null) clpBottomToBottomField.setInt(lp, bottomToBottom);
            if (goneStartMargin != -2 && clpGoneStartMarginField != null) clpGoneStartMarginField.setInt(lp, goneStartMargin);
        } catch (Throwable ignored) {
        }
    }

    private static void tintIconView(View v, int color) {
        if (v instanceof ImageView && v.getVisibility() == View.VISIBLE) {
            ImageView iv = (ImageView) v;
            iv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
            iv.setImageTintList(ColorStateList.valueOf(color));
        }
    }

    private static Drawable createRoundedRipple(
            int fillColor,
            float cornerRadiusPx,
            int strokePx,
            int strokeColor,
            int rippleColor
    ) {
        GradientDrawable fill = new GradientDrawable();
        fill.setShape(GradientDrawable.RECTANGLE);
        fill.setCornerRadius(cornerRadiusPx);
        fill.setColor(fillColor);
        if (strokePx > 0) {
            fill.setStroke(strokePx, strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(cornerRadiusPx);
        mask.setColor(0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), fill, mask);
    }

    private static Drawable createCircularPillDrawable(int fillColor, int strokePx, int strokeColor, int rippleColor) {
        GradientDrawable fill = new GradientDrawable();
        fill.setShape(GradientDrawable.OVAL);
        fill.setColor(fillColor);
        if (strokePx > 0) {
            fill.setStroke(strokePx, strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), fill, mask);
    }

    private static void resolveTabMethods(Class<?> cls) {
        if (tabLayoutClassCached == cls) {
            return;
        }
        tabLayoutClassCached = cls;
        tabSetTabModeMethod = findMethod(cls, "setTabMode", int.class);
        tabSetTabGravityMethod = findMethod(cls, "setTabGravity", int.class);
        tabSetIndicatorFullWidthMethod = findMethod(cls, "setTabIndicatorFullWidth", boolean.class);
        tabSetIndicatorGravityMethod = findMethod(cls, "setSelectedTabIndicatorGravity", int.class);
        tabSetIndicatorAnimModeMethod = findMethod(cls, "setTabIndicatorAnimationMode", int.class);
        tabSetSelectedIndicatorDrawableMethod = findMethod(cls, "setSelectedTabIndicator", Drawable.class);
        tabSetSelectedIndicatorColorMethod = findMethod(cls, "setSelectedTabIndicatorColor", int.class);
        tabSetTextColorsMethod = findMethod(cls, "setTabTextColors", int.class, int.class);
        tabSetRippleColorMethod = findMethod(cls, "setTabRippleColor", ColorStateList.class);
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        try {
            return cls.getMethod(name, params);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void invokeTabMethod(Method m, Object target, Object... args) {
        if (m == null || target == null) {
            return;
        }
        try {
            m.invoke(target, args);
        } catch (Throwable ignored) {
        }
    }

    private static Object invokeReflect(Object target, String name, Class<?>[] types, Object[] args) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(name, types);
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Bottom-sheet chrome: rounded shape, drag handle, header, floating action bar & menu
    // ---------------------------------------------------------------------------------------

    private boolean isGerman() {
        return "de".equals(Locale.getDefault().getLanguage());
    }

    private void applySheetShape() {
        final float r = dpf(32f);
        rootView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                int w = v.getWidth();
                int h = v.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h + Math.round(r), r);
                }
            }
        });
        rootView.setClipToOutline(true);
        rootView.invalidateOutline();
    }

    private void setupHandle() {
        handleDrawable = new GradientDrawable();
        handleDrawable.setShape(GradientDrawable.RECTANGLE);
        handleDrawable.setCornerRadius(dpf(2f));
        handleDrawable.setColor(MaterialYouColorEngine.withAlpha(activePalette.onSurfaceVariant, 0x7A));
        rootView.getOverlay().add(handleDrawable);
        handleLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> layoutHandle(r - l, 0f);
        rootView.addOnLayoutChangeListener(handleLayoutListener);
        if (rootView.getWidth() > 0) {
            layoutHandle(rootView.getWidth(), 0f);
        }
    }

    private void layoutHandle(int width, float dragProgress) {
        if (handleDrawable == null || width <= 0) {
            return;
        }
        float clamped = Math.max(0f, Math.min(1f, dragProgress));
        int hw = dp(36f + 16f * clamped);
        int hh = Math.max(2, dp(4f));
        int x = (width - hw) / 2;
        int y = dp(10f);
        handleDrawable.setBounds(x, y, x + hw, y + hh);
    }

    private static final int TAG_PULL_DISMISS = 0x7A4D5481;

    /**
     * Pull down anywhere in a queue/suggestions list scrolled to the top to drag the sheet closed.
     * Ported from memehammad/CiderTidal (GPL-3.0).
     */
    private void attachPullToDismiss(RecyclerView rv) {
        if (rv == null || rv.getTag(TAG_PULL_DISMISS) != null) {
            return;
        }
        rv.setTag(TAG_PULL_DISMISS, Boolean.TRUE);
        final float slop = ViewConfiguration.get(context).getScaledTouchSlop();
        rv.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {
            private float startX;
            private float startY;
            private float lastDy;
            private boolean dragging;
            private VelocityTracker vt;

            private void recycleVt() {
                if (vt != null) {
                    vt.recycle();
                    vt = null;
                }
            }

            @Override
            public boolean onInterceptTouchEvent(RecyclerView view, MotionEvent ev) {
                if (dismissing || isDraggingItem) {
                    recycleVt();
                    return false;
                }
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        cancelSheetSpring();
                        startX = ev.getRawX();
                        startY = ev.getRawY();
                        dragging = false;
                        lastDy = 0f;
                        recycleVt();
                        vt = VelocityTracker.obtain();
                        vt.addMovement(ev);
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        if (vt != null) {
                            vt.addMovement(ev);
                        }
                        float dy = ev.getRawY() - startY;
                        float dx = ev.getRawX() - startX;
                        if (dy > slop * 1.5f && dy > Math.abs(dx) * 1.4f && !view.canScrollVertically(-1)) {
                            dragging = true;
                            startY = ev.getRawY();
                            if (menuOpen) {
                                setMenuOpen(false);
                            }
                            return true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        recycleVt();
                        dragging = false;
                        return false;
                    default:
                        return false;
                }
            }

            @Override
            public void onTouchEvent(RecyclerView view, MotionEvent ev) {
                if (!dragging) {
                    return;
                }
                if (vt != null) {
                    vt.addMovement(ev);
                }
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_MOVE: {
                        float rawDy = ev.getRawY() - startY;
                        lastDy = Math.max(0f, rawDy);
                        setSheetTranslation(lastDy);
                        layoutHandle(rootView.getWidth(), lastDy / dpf(140f));
                        break;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        float vy = 0f;
                        if (vt != null) {
                            vt.computeCurrentVelocity(1000);
                            vy = vt.getYVelocity();
                            recycleVt();
                        }
                        layoutHandle(rootView.getWidth(), 0f);
                        boolean fling = ev.getActionMasked() == MotionEvent.ACTION_UP
                                && vy > dpf(900f) && lastDy > dpf(24f);
                        if (lastDy > dpf(115f) || fling) {
                            dismissSheetAnimated(vy);
                        } else {
                            animateSheetBack(vy);
                        }
                        dragging = false;
                        break;
                    }
                    default:
                        break;
                }
            }

            @Override
            public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
                if (disallowIntercept && !dragging) {
                    recycleVt();
                }
            }
        });
    }

    private void attachChromeListeners() {
        if (toolbar != null) {
            final float slop = ViewConfiguration.get(context).getScaledTouchSlop();
            toolbar.setClickable(true);
            toolbar.setOnTouchListener(new View.OnTouchListener() {
                private float startY;
                private float lastDy;
                private boolean dragging;
                private VelocityTracker velocityTracker;

                @Override
                public boolean onTouch(View v, MotionEvent ev) {
                    if (dismissing) {
                        return true;
                    }
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            cancelSheetSpring();
                            startY = ev.getRawY();
                            lastDy = 0f;
                            dragging = false;
                            if (velocityTracker != null) {
                                velocityTracker.recycle();
                            }
                            velocityTracker = VelocityTracker.obtain();
                            velocityTracker.addMovement(ev);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            if (velocityTracker != null) {
                                velocityTracker.addMovement(ev);
                            }
                            float rawDy = ev.getRawY() - startY;
                            if (!dragging && Math.abs(rawDy) > slop) {
                                dragging = true;
                                if (menuOpen) {
                                    setMenuOpen(false);
                                }
                            }
                            if (dragging) {
                                if (rawDy >= 0f) {
                                    lastDy = rawDy;
                                    setSheetTranslation(lastDy);
                                    layoutHandle(rootView.getWidth(), lastDy / dpf(140f));
                                } else {
                                    float resist = rawDy * 0.14f;
                                    lastDy = 0f;
                                    setSheetTranslation(resist);
                                    layoutHandle(rootView.getWidth(), 0f);
                                }
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            float vy = 0f;
                            if (velocityTracker != null) {
                                velocityTracker.computeCurrentVelocity(1000);
                                vy = velocityTracker.getYVelocity();
                                velocityTracker.recycle();
                                velocityTracker = null;
                            }
                            layoutHandle(rootView.getWidth(), 0f);
                            boolean flingDown = ev.getActionMasked() == MotionEvent.ACTION_UP
                                    && vy > dpf(900f) && lastDy > dpf(24f);
                            if (dragging && (lastDy > dpf(115f) || flingDown)) {
                                dismissSheetAnimated(vy);
                            } else if (dragging) {
                                animateSheetBack(vy);
                            }
                            dragging = false;
                            return true;
                        default:
                            return false;
                    }
                }
            });
        }
        globalListener = () -> {
            observeAdapter();
            observeSuggestionsAdapter();
            syncTabStateFromLayout();
        };
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(globalListener);
    }

    private void animateDockForTab(boolean show) {
        if (actionOverlay == null || barRow == null) {
            return;
        }
        boolean reduced = isReducedMotion(context);
        if (!show) {
            if (menuOpen) {
                setMenuOpen(false);
            }
            barRow.animate().cancel();
            if (reduced) {
                barRow.setAlpha(0f);
                actionOverlay.setVisibility(View.GONE);
            } else {
                barRow.animate()
                        .translationY(dpf(64f))
                        .alpha(0f)
                        .scaleX(0.90f)
                        .scaleY(0.90f)
                        .setDuration(190L)
                        .setInterpolator(DISMISS_ACCEL)
                        .withEndAction(() -> {
                            if (!dockShownForTab && actionOverlay != null) {
                                actionOverlay.setVisibility(View.GONE);
                            }
                        })
                        .start();
            }
        } else {
            actionOverlay.setVisibility(View.VISIBLE);
            barRow.animate().cancel();
            if (reduced) {
                barRow.setTranslationY(0f);
                barRow.setAlpha(1f);
                barRow.setScaleX(1f);
                barRow.setScaleY(1f);
            } else {
                barRow.setTranslationY(dpf(56f));
                barRow.setAlpha(0f);
                barRow.setScaleX(0.90f);
                barRow.setScaleY(0.90f);
                barRow.animate()
                        .translationY(0f)
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(330L)
                        .setInterpolator(SPRING_SPATIAL)
                        .start();
            }
        }
    }

    private void setSheetTranslation(float dy) {
        rootView.setTranslationY(dy);
        if (actionOverlay != null) {
            actionOverlay.setTranslationY(dy);
        }
    }

    private void cancelSheetSpring() {
        if (sheetSpringAnim != null) {
            sheetSpringAnim.cancel();
            sheetSpringAnim = null;
        }
    }

    private void animateSheetBack() {
        animateSheetBack(0f);
    }

    private void animateSheetBack(float vy) {
        cancelSheetSpring();
        boolean reduced = isReducedMotion(context);
        rootView.animate().cancel();
        if (actionOverlay != null) {
            actionOverlay.animate().cancel();
        }
        if (reduced) {
            setSheetTranslation(0f);
            return;
        }
        float from = rootView.getTranslationY();
        if (Math.abs(from) < 0.5f && Math.abs(vy) < 40f) {
            setSheetTranslation(0f);
            return;
        }
        float clampedVel = Math.max(-dpf(2600f), Math.min(dpf(2600f), vy));
        sheetSpringAnim = MotionSpring.create(from, 0f, clampedVel, 0.88f, this::setSheetTranslation);
        sheetSpringAnim.start();
    }

    private void dismissSheetAnimated() {
        dismissSheetAnimated(0f);
    }

    private void dismissSheetAnimated(float vy) {
        if (destroyed || dismissing) {
            return;
        }
        dismissing = true;
        cancelSheetSpring();
        detachEntrancePreDraw();
        if (menuOpen) {
            setMenuOpen(false);
        }
        if (isReducedMotion(context)) {
            animateDimTo(0f, 0L, EFFECTS_SMOOTH);
            rootView.animate().cancel();
            rootView.animate().alpha(0f).setDuration(120L).withEndAction(this::dismissSheetNow).start();
            if (actionOverlay != null) {
                actionOverlay.animate().cancel();
                actionOverlay.animate().alpha(0f).setDuration(100L).start();
            }
            return;
        }
        float targetY = rootView.getHeight() > 0 ? rootView.getHeight() : computeTargetSheetHeight();
        float curY = Math.max(0f, rootView.getTranslationY());
        float remaining = Math.max(1f, targetY - curY);
        long durMs = 230L;
        if (vy > dpf(400f)) {
            long estMs = Math.round((remaining / vy) * 1000f * 1.15f);
            durMs = Math.max(120L, Math.min(230L, estMs));
        }
        animateDimTo(0f, Math.max(110L, durMs - 20L), DISMISS_ACCEL);
        rootView.animate().cancel();
        rootView.animate()
                .translationY(targetY)
                .setDuration(durMs)
                .setInterpolator(DISMISS_ACCEL)
                .withEndAction(this::dismissSheetNow)
                .start();
        if (actionOverlay != null) {
            actionOverlay.animate().cancel();
            actionOverlay.animate()
                    .translationY(targetY)
                    .alpha(0f)
                    .setDuration(Math.max(110L, durMs - 20L))
                    .setInterpolator(DISMISS_ACCEL)
                    .start();
        }
    }

    private void dismissSheetNow() {
        invokeReflect(dialogFragment, "dismissAllowingStateLoss", new Class<?>[0], new Object[0]);
    }

    private Object hostActivity() {
        return invokeReflect(dialogFragment, "getActivity", new Class<?>[0], new Object[0]);
    }

    private int countQueueTracks() {
        int nativeCount = ExpressivePlayerBridge.upcomingQueueCountNow();
        if (nativeCount >= 0) {
            return nativeCount;
        }
        if (playQueueRv == null) {
            return 0;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (a == null) {
            return 0;
        }
        if (!(a instanceof ListAdapter)) {
            return Math.max(0, a.getItemCount() - 2);
        }
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        int n = 0;
        for (Object o : list) {
            if (o == null || !o.getClass().getName().endsWith("$b")) {
                continue;
            }
            ensureSectionMeta(o);
            if (itemSectionFieldCached != null && cachedHistorySection != -1) {
                try {
                    if (itemSectionFieldCached.getInt(o) == cachedHistorySection) {
                        continue;
                    }
                } catch (Throwable ignored) {
                }
            }
            n++;
        }
        return n;
    }

    private String resolveSourceLabelFromQueue() {
        String fromPlayer = ExpressivePlayerBridge.sourceLabelNow();
        if (fromPlayer != null && !fromPlayer.isEmpty()) {
            return fromPlayer;
        }
        if (playQueueRv == null) {
            return "";
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (!(a instanceof ListAdapter)) {
            return "";
        }
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        for (Object o : list) {
            if (o == null || !o.getClass().getName().endsWith("$a")) {
                continue;
            }
            try {
                Field titleField = o.getClass().getDeclaredField("b");
                titleField.setAccessible(true);
                Object val = titleField.get(o);
                if (val instanceof String && !((String) val).trim().isEmpty()) {
                    return ((String) val).trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private void updateHeader(boolean animateTransition) {
        if (destroyed || toolbar == null) {
            return;
        }
        boolean de = isGerman();
        String title;
        String sub;
        if (isOnSuggestionsTab) {
            title = de ? "Vorgeschlagen" : "Suggested";
            sub = de ? "Passend zu deiner Wiedergabe" : "Matched to what's playing";
        } else {
            int n = countQueueTracks();
            title = de ? "Warteschlange" : "Up next";
            boolean jamActive = MaterialYouConfig.isJamSessionPatchInstalled() && JamSessionManager.isSessionActive();
            if (jamActive) {
                JamModels.JamSessionState jst = JamSessionManager.getCurrentState();
                String hostName = (jst != null && jst.hostName != null && !jst.hostName.isEmpty())
                        ? jst.hostName : "Jam";
                sub = "Jam \u00B7 " + hostName + (n > 0 ? (" \u00B7 " + n + (de ? " Titel" : (n == 1 ? " track" : " tracks"))) : "");
            } else if (n <= 0) {
                sub = de ? "Warteschlange ist leer" : "Queue is empty";
            } else {
                sub = de
                        ? n + (n == 1 ? " Titel in der Warteschlange" : " Titel in der Warteschlange")
                        : n + (n == 1 ? " track up next" : " tracks up next");
            }
        }

        boolean titleChanged = !title.equals(appliedToolbarTitle);
        boolean subtitleChanged = !sub.equals(appliedToolbarSubtitle);
        lastTitle = title;
        lastSubtitle = sub;

        if (titleChanged) {
            appliedToolbarTitle = title;
            invokeReflect(toolbar, "setTitle", new Class<?>[]{CharSequence.class}, new Object[]{title});
        }
        if (subtitleChanged) {
            appliedToolbarSubtitle = sub;
            invokeReflect(toolbar, "setSubtitle", new Class<?>[]{CharSequence.class}, new Object[]{sub});
        }
        if (titleChanged || subtitleChanged) {
            final boolean animate = animateTransition && !isReducedMotion(context);
            final boolean pulseTitle = titleChanged && animate;
            final boolean pulseSub = subtitleChanged && animate;
            toolbar.post(() -> {
                styleHeaderTexts();
                if (pulseTitle || pulseSub) {
                    pulseHeaderTexts(pulseTitle, pulseSub);
                }
            });
        }
        updateSourceChipText(resolveSourceLabelFromQueue());
    }

    private void pulseHeaderTexts(boolean animateTitle, boolean animateSub) {
        if (destroyed || toolbar == null) {
            return;
        }
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (!(child instanceof TextView) || child == sourceChipText || child == refreshChipText) {
                continue;
            }
            TextView tv = (TextView) child;
            boolean isTitle = lastTitle.contentEquals(tv.getText());
            if ((isTitle && animateTitle) || (!isTitle && animateSub)) {
                tv.animate().cancel();
                tv.setAlpha(0.35f);
                tv.animate().alpha(1f).setDuration(220L).setInterpolator(EFFECTS_SMOOTH).start();
            }
        }
    }

    private void styleHeaderTexts() {
        if (destroyed || toolbar == null) {
            return;
        }
        int sheetBg = resolveSheetBg(MaterialYouColorEngine.isLightMode(context));
        int titleColor = ensureContrast(activePalette.onSurface, sheetBg, 8.5);
        int subColor = ensureContrast(activePalette.onSurfaceVariant, sheetBg, 5.8);
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (!(child instanceof TextView) || child == sourceChipText || child == refreshChipText) {
                continue;
            }
            TextView tv = (TextView) child;
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            boolean isTitle = lastTitle.contentEquals(tv.getText());
            if (isTitle) {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
                tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tv.setLetterSpacing(-0.02f);
                tv.setTextColor(titleColor);
            } else {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                tv.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                tv.setTextColor(subColor);
            }
        }
    }

    private void observeAdapter() {
        if (playQueueRv == null || destroyed) {
            return;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (a == null) {
            playQueueRv.post(() -> {
                if (!destroyed) {
                    observeAdapter();
                }
            });
            return;
        }
        if (observedAdapter == a) {
            return;
        }
        if (observedAdapter != null && adapterObserver != null) {
            try {
                observedAdapter.unregisterAdapterDataObserver(adapterObserver);
            } catch (Throwable ignored) {
            }
        }
        adapterObserver = new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                postHeaderUpdate();
            }

            @Override
            public void onItemRangeChanged(int positionStart, int itemCount) {
                postHeaderUpdate();
            }

            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                postHeaderUpdate();
            }

            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                postHeaderUpdate();
            }

            @Override
            public void onItemRangeMoved(int fromPosition, int toPosition, int itemCount) {
                postHeaderUpdate();
            }
        };
        observedAdapter = a;
        a.registerAdapterDataObserver(adapterObserver);
        updateHeader(false);
    }

    private void postHeaderUpdate() {
        if (isDraggingItem) {
            return;
        }
        observeAdapter();
        if (toolbar != null) {
            toolbar.post(() -> {
                if (destroyed || isDraggingItem) {
                    return;
                }
                updateHeader(true);
                refreshVisibleQueueRows();
                refreshActionState(true);
            });
        }
    }

    // ---------------------------------------------------------------------------------------
    // Floating M3 Expressive Split Toolbar & Semantic Overflow Menu
    // ---------------------------------------------------------------------------------------

    private Drawable themedIcon(String name) {
        try {
            int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            if (id != 0) {
                Drawable d = context.getDrawable(id);
                return d != null ? d.mutate() : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private ImageView makeBarButton(
            Drawable iconDrawable,
            String fallbackIconName,
            String contentDesc,
            View.OnClickListener click
    ) {
        ImageView iv = new ImageView(context);
        iv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iv.setPadding(dp(11f), dp(11f), dp(11f), dp(11f));
        iv.setContentDescription(contentDesc);
        iv.setFocusable(true);
        iv.setImageDrawable(iconDrawable != null ? iconDrawable : themedIcon(fallbackIconName));
        iv.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            click.onClick(v);
        });
        ExpressiveMediaStyleKit.attachSpringPressEffect(iv);
        return iv;
    }

    private LinearLayout makeMenuItem(
            Drawable customIcon,
            String fallbackIconName,
            String label,
            View.OnClickListener click
    ) {
        LinearLayout item = new LinearLayout(context);
        item.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPaddingRelative(dp(20f), 0, dp(24f), 0);
        item.setMinimumHeight(dp(54f));
        item.setElevation(dpf(8f));
        item.setClickable(true);
        item.setFocusable(true);
        item.setContentDescription(label);
        item.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            click.onClick(v);
        });

        ImageView icon = new ImageView(context);
        icon.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setImageDrawable(customIcon != null ? customIcon : themedIcon(fallbackIconName));
        item.addView(icon, new LinearLayout.LayoutParams(dp(22f), dp(22f)));

        TextView tv = new TextView(context);
        tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setLetterSpacing(-0.005f);
        tv.setSingleLine(true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMarginStart(dp(12f));
        item.addView(tv, tlp);
        ExpressiveMediaStyleKit.attachSpringPressEffect(item);
        return item;
    }

    private void setupActionBar() {
        if (destroyed || dialogWindow == null || actionOverlay != null) {
            return;
        }
        final boolean de = isGerman();
        final int barBottomBase = dp(18f);

        actionOverlay = new FrameLayout(context);
        actionOverlay.setAlpha(0f);
        actionOverlay.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        actionOverlay.setClipChildren(false);
        actionOverlay.setClipToPadding(false);

        menuScrim = new View(context);
        menuScrim.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        menuScrim.setVisibility(View.GONE);
        menuScrim.setAlpha(0f);
        menuScrim.setContentDescription(de ? "Menü schließen" : "Close menu");
        menuScrim.setOnClickListener(v -> setMenuOpen(false));
        actionOverlay.addView(menuScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Connected M3 Expressive split dock: [Shuffle | Repeat | Sleep] + [•••/×]
        barRow = new LinearLayout(context);
        barRow.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        barRow.setOrientation(LinearLayout.HORIZONTAL);
        barRow.setGravity(Gravity.CENTER_VERTICAL);
        barRow.setClipChildren(false);
        barRow.setClipToPadding(false);

        pillGroup = new LinearLayout(context);
        pillGroup.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        pillGroup.setOrientation(LinearLayout.HORIZONTAL);
        pillGroup.setGravity(Gravity.CENTER);
        pillGroup.setPadding(dp(8f), dp(7f), dp(8f), dp(7f));
        pillGroup.setElevation(dpf(8f));

        shuffleDrawable = new ShuffleDrawable(density);
        repeatDrawable = new RepeatDrawable(density, false);
        repeatOneDrawable = new RepeatDrawable(density, true);
        sleepTimerOffDrawable = new SleepTimerDrawable(density, false);
        sleepTimerOnDrawable = new SleepTimerDrawable(density, true);

        btnShuffle = makeBarButton(shuffleDrawable, "ic_shuffle",
                de ? "Zufallswiedergabe" : "Shuffle", v -> {
                    ExpressivePlayerBridge.toggleShuffleFromQueue();
                    applyActionState(!lastShuffleActive,
                            lastRepeatOne ? "SINGLE" : (lastRepeatActive ? "ALL" : "OFF"),
                            lastSleepActive, true);
                    scheduleStateRefresh();
                });
        btnRepeat = makeBarButton(repeatDrawable, "ic_repeat",
                de ? "Wiederholen" : "Repeat", v -> {
                    ExpressivePlayerBridge.cycleRepeatFromQueue();
                    scheduleStateRefresh();
                });
        btnSleep = makeBarButton(sleepTimerOffDrawable, "ic_sleep_timer",
                de ? "Sleep-Timer" : "Sleep timer", v -> {
                    if (menuOpen) {
                        setMenuOpen(false);
                    }
                    ExpressivePlayerBridge.showSleepTimer(hostActivity());
                    scheduleStateRefresh();
                });
        ImageView[] pills = {btnShuffle, btnRepeat, btnSleep};
        for (ImageView p : pills) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46f), dp(46f));
            lp.setMargins(dp(3.5f), 0, dp(3.5f), 0);
            pillGroup.addView(p, lp);
        }
        barRow.addView(pillGroup, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(60f)));

        moreToCloseDrawable = new MoreToCloseDrawable(density);
        btnMore = makeBarButton(moreToCloseDrawable, "ic_more",
                de ? "Weitere Optionen" : "More options", v -> setMenuOpen(!menuOpen));
        btnMore.setPadding(dp(16f), dp(16f), dp(16f), dp(16f));
        btnMore.setElevation(dpf(8f));
        LinearLayout.LayoutParams moreLp = new LinearLayout.LayoutParams(dp(64f), dp(60f));
        moreLp.setMarginStart(dp(6f));
        barRow.addView(btnMore, moreLp);

        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        blp.bottomMargin = barBottomBase;
        actionOverlay.addView(barRow, blp);

        // Semantic stacked pill menu anchored cleanly ABOVE the floating dock
        menuColumn = new LinearLayout(context);
        menuColumn.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        menuColumn.setOrientation(LinearLayout.VERTICAL);
        menuColumn.setGravity(Gravity.CENTER_HORIZONTAL);
        menuColumn.setClipChildren(false);
        menuColumn.setClipToPadding(false);
        menuColumn.setVisibility(View.GONE);

        clearQueueDrawable = new ClearQueueDrawable(density);
        playlistAddDrawable = new PlaylistAddDrawable(density);

        menuItems[0] = makeMenuItem(clearQueueDrawable, "ic_delete",
                de ? "Warteschlange leeren" : "Clear queue", v -> {
                    setMenuOpen(false);
                    ExpressivePlayerBridge.clearQueueExceptCurrent();
                });
        menuItems[1] = makeMenuItem(playlistAddDrawable, "ic_add_to_playlist",
                de ? "Als Playlist speichern" : "Save as playlist", v -> {
                    setMenuOpen(false);
                    ExpressivePlayerBridge.saveQueueAsPlaylist();
                });
        for (int i = 0; i < menuItems.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = i < menuItems.length - 1 ? dp(10f) : 0;
            menuColumn.addView(menuItems[i], lp);
        }
        FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        mlp.bottomMargin = barBottomBase + dp(72f);
        actionOverlay.addView(menuColumn, mlp);

        actionOverlay.setOnApplyWindowInsetsListener((v, insets) -> {
            int nb = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            ViewGroup.LayoutParams b = barRow.getLayoutParams();
            if (b instanceof FrameLayout.LayoutParams) {
                ((FrameLayout.LayoutParams) b).bottomMargin = barBottomBase + nb;
                barRow.setLayoutParams(b);
            }
            ViewGroup.LayoutParams m = menuColumn.getLayoutParams();
            if (m instanceof FrameLayout.LayoutParams) {
                ((FrameLayout.LayoutParams) m).bottomMargin = barBottomBase + nb + dp(72f);
                menuColumn.setLayoutParams(m);
            }
            return insets;
        });

        try {
            dialogWindow.addContentView(actionOverlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            actionOverlay = null;
            return;
        }
        actionOverlay.requestApplyInsets();
        applyActionBarColors();
        refreshActionState(false);
    }

    private void styleBarButton(ImageView b, boolean active, boolean animate) {
        if (b == null) {
            return;
        }
        b.setSelected(active);
        boolean light = MaterialYouColorEngine.isLightMode(context);
        int dockBg = resolveDockBg(light);
        int targetBg = active
                ? activePalette.primaryAccent
                : (light
                        ? MaterialYouColorEngine.blendRgb(dockBg, activePalette.primaryAccent, 0.16f)
                        : MaterialYouColorEngine.blendRgb(dockBg, activePalette.surfaceBase, 0.35f));
        int targetFg = active
                ? ensureContrast(activePalette.onPrimary, targetBg, 7.0)
                : (light
                        ? ensureContrast(MaterialYouColorEngine.getOnPrimaryContainer(), targetBg, 7.0)
                        : ensureContrast(activePalette.onSurface, targetBg, 7.0));
        float targetCorner = dpf(active ? 15f : 23f);
        int ripple = MaterialYouColorEngine.withAlpha(
                active ? activePalette.onPrimary : activePalette.primaryAccent, 0x2E);

        Integer prevBg = (Integer) b.getTag(TAG_BTN_BG_COLOR);
        Integer prevFg = (Integer) b.getTag(TAG_BTN_FG_COLOR);
        Float prevCorner = (Float) b.getTag(TAG_BTN_CORNER);
        Object oldAnim = b.getTag(TAG_BTN_ANIM);
        if (oldAnim instanceof ValueAnimator) {
            ((ValueAnimator) oldAnim).cancel();
        }

        boolean shouldAnimate = animate && !isReducedMotion(context)
                && prevBg != null && prevFg != null && prevCorner != null
                && (prevBg != targetBg || prevFg != targetFg || Math.abs(prevCorner - targetCorner) > 0.5f);

        if (!shouldAnimate) {
            applyBarButtonVisualsDirect(b, targetBg, targetFg, targetCorner, ripple);
            return;
        }

        final int startBg = prevBg;
        final int startFg = prevFg;
        final float startCorner = prevCorner;
        final ArgbEvaluator eval = new ArgbEvaluator();
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(250L);
        va.setInterpolator(EFFECTS_SMOOTH);
        va.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            int curBg = (int) eval.evaluate(f, startBg, targetBg);
            int curFg = (int) eval.evaluate(f, startFg, targetFg);
            float curCorner = startCorner + (targetCorner - startCorner) * f;
            applyBarButtonVisualsDirect(b, curBg, curFg, curCorner, ripple);
        });
        b.setTag(TAG_BTN_ANIM, va);
        va.start();

        b.animate().cancel();
        b.setScaleX(0.86f);
        b.setScaleY(0.86f);
        b.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300L)
                .setInterpolator(SPRING_BOUNCY)
                .start();
    }

    private void applyBarButtonVisualsDirect(
            ImageView b,
            int bgColor,
            int fgColor,
            float cornerPx,
            int rippleColor
    ) {
        b.setTag(TAG_BTN_BG_COLOR, bgColor);
        b.setTag(TAG_BTN_FG_COLOR, fgColor);
        b.setTag(TAG_BTN_CORNER, cornerPx);
        b.setBackground(createRoundedRipple(bgColor, cornerPx, 0, 0, rippleColor));
        applyBarButtonIconColor(b, fgColor);
    }

    private static void applyBarButtonIconColor(ImageView b, int fgColor) {
        if (b == null) {
            return;
        }
        Drawable d = b.getDrawable();
        if (d instanceof ShuffleDrawable) {
            ((ShuffleDrawable) d).setColor(fgColor);
            b.setImageTintList(null);
        } else if (d instanceof RepeatDrawable) {
            ((RepeatDrawable) d).setColor(fgColor);
            b.setImageTintList(null);
        } else if (d instanceof SleepTimerDrawable) {
            ((SleepTimerDrawable) d).setColor(fgColor);
            b.setImageTintList(null);
        } else {
            b.setImageTintList(ColorStateList.valueOf(fgColor));
        }
    }

    private void applyActionBarColors() {
        if (actionOverlay == null) {
            return;
        }
        boolean light = MaterialYouColorEngine.isLightMode(context);
        int sheetBg = resolveSheetBg(light);
        int dockBg = resolveDockBg(light);

        if (menuScrim != null && !menuOpen) {
            int scrimColor = MaterialYouColorEngine.withAlpha(
                    sheetBg, light ? 0xDA : 0xE6);
            menuScrim.setBackground(new ColorDrawable(scrimColor));
        }

        // Connected left pill group: 30dp outer left, 12dp inner right (borderless tonal dock)
        float big = dpf(30f);
        float small = dpf(12f);
        GradientDrawable groupBg = new GradientDrawable();
        groupBg.setShape(GradientDrawable.RECTANGLE);
        groupBg.setCornerRadii(new float[]{big, big, small, small, small, small, big, big});
        groupBg.setColor(dockBg);
        pillGroup.setBackground(groupBg);

        // Detached right tertiary overflow button: 12dp inner left, 30dp outer right
        int tertiaryBg = MaterialYouColorEngine.getTertiaryContainer();
        int tertiaryFg = MaterialYouColorEngine.getOnTertiaryContainer();

        GradientDrawable moreBg = new GradientDrawable();
        moreBg.setShape(GradientDrawable.RECTANGLE);
        moreBg.setCornerRadii(new float[]{small, small, big, big, big, big, small, small});
        moreBg.setColor(tertiaryBg);

        GradientDrawable moreMask = new GradientDrawable();
        moreMask.setShape(GradientDrawable.RECTANGLE);
        moreMask.setCornerRadii(new float[]{small, small, big, big, big, big, small, small});
        moreMask.setColor(0xFFFFFFFF);

        btnMore.setBackground(new RippleDrawable(
                ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(tertiaryFg, 0x26)),
                moreBg,
                moreMask));
        if (moreToCloseDrawable != null) {
            moreToCloseDrawable.setColor(tertiaryFg);
        }
        btnMore.setImageTintList(null);

        // Semantic stacked menu pills: Clear queue = errorContainer, Save as playlist = primaryAccent
        int destructiveBg = MaterialYouColorEngine.getErrorContainer();
        int destructiveFg = MaterialYouColorEngine.getOnErrorContainer();

        for (int i = 0; i < menuItems.length; i++) {
            LinearLayout item = menuItems[i];
            if (item == null) {
                continue;
            }
            int fill = (i == 0) ? destructiveBg : activePalette.primaryAccent;
            int fg = (i == 0) ? destructiveFg : activePalette.onPrimary;
            item.setBackground(createRoundedRipple(
                    fill, dpf(27f), 0, 0, MaterialYouColorEngine.withAlpha(fg, 0x22)));

            ImageView icon = (ImageView) item.getChildAt(0);
            if (i == 0 && clearQueueDrawable != null) {
                clearQueueDrawable.setColor(fg);
                icon.setImageTintList(null);
            } else if (i == 1 && playlistAddDrawable != null) {
                playlistAddDrawable.setColor(fg);
                icon.setImageTintList(null);
            } else {
                icon.setImageTintList(ColorStateList.valueOf(fg));
            }
            ((TextView) item.getChildAt(1)).setTextColor(fg);
        }
        refreshActionState(false);
    }

    private void refreshActionState(boolean animate) {
        if (actionOverlay == null || destroyed) {
            return;
        }
        boolean shuffle = ExpressivePlayerBridge.isShuffleOnNow();
        String repeat = ExpressivePlayerBridge.repeatModeNow();
        boolean sleepActive = ExpressivePlayerBridge.isSleepTimerActiveNow();
        applyActionState(shuffle, repeat, sleepActive, animate);
    }

    private void applyActionState(boolean shuffle, String repeat, boolean sleepActive, boolean animate) {
        if (actionOverlay == null || destroyed) {
            return;
        }
        boolean de = isGerman();
        boolean repeatOn = repeat != null && !"OFF".equalsIgnoreCase(repeat);
        boolean repeatOne = repeat != null
                && (repeat.toUpperCase(Locale.ROOT).contains("ONE")
                || repeat.toUpperCase(Locale.ROOT).contains("SINGLE"));

        boolean animShuffle = animate && actionStateInitialized && shuffle != lastShuffleActive;
        boolean animRepeat = animate && actionStateInitialized
                && (repeatOn != lastRepeatActive || repeatOne != lastRepeatOne);
        boolean animSleep = animate && actionStateInitialized && sleepActive != lastSleepActive;

        if (!actionStateInitialized || repeatOne != lastRepeatOne) {
            Drawable repeatIcon = repeatOne ? repeatOneDrawable : repeatDrawable;
            if (repeatIcon != null) {
                btnRepeat.setImageDrawable(repeatIcon);
            }
        }
        if (!actionStateInitialized || sleepActive != lastSleepActive) {
            Drawable sleepIcon = sleepActive ? sleepTimerOnDrawable : sleepTimerOffDrawable;
            if (sleepIcon != null) {
                btnSleep.setImageDrawable(sleepIcon);
            }
        }

        lastShuffleActive = shuffle;
        lastRepeatActive = repeatOn;
        lastRepeatOne = repeatOne;
        lastSleepActive = sleepActive;
        actionStateInitialized = true;

        btnShuffle.setContentDescription(shuffle
                ? (de ? "Zufallswiedergabe ein" : "Shuffle on")
                : (de ? "Zufallswiedergabe aus" : "Shuffle off"));
        btnRepeat.setContentDescription(repeatOne
                ? (de ? "Titel wiederholen" : "Repeat one")
                : (repeatOn ? (de ? "Alle wiederholen" : "Repeat all") : (de ? "Wiederholen aus" : "Repeat off")));
        btnSleep.setContentDescription(sleepActive
                ? (de ? "Sleep-Timer aktiv" : "Sleep timer active")
                : (de ? "Sleep-Timer" : "Sleep timer"));

        styleBarButton(btnShuffle, shuffle, animShuffle);
        styleBarButton(btnRepeat, repeatOn, animRepeat);
        styleBarButton(btnSleep, sleepActive, animSleep);
    }

    private void scheduleStateRefresh() {
        if (actionOverlay == null) {
            return;
        }
        actionOverlay.postDelayed(() -> refreshActionState(true), 160L);
        actionOverlay.postDelayed(() -> refreshActionState(true), 520L);
    }

    private void animateMoreIcon(boolean open) {
        if (moreToCloseDrawable == null) {
            return;
        }
        if (moreMorphAnimator != null) {
            moreMorphAnimator.cancel();
        }
        float target = open ? 1f : 0f;
        if (isReducedMotion(context)) {
            moreToCloseDrawable.setProgress(target);
            return;
        }
        float start = moreToCloseDrawable.getProgress();
        moreMorphAnimator = ValueAnimator.ofFloat(start, target);
        moreMorphAnimator.setDuration(260L);
        moreMorphAnimator.setInterpolator(EFFECTS_SMOOTH);
        moreMorphAnimator.addUpdateListener(a -> {
            if (moreToCloseDrawable != null) {
                moreToCloseDrawable.setProgress((float) a.getAnimatedValue());
            }
        });
        moreMorphAnimator.start();
    }

    private void setMenuOpen(boolean open) {
        if (actionOverlay == null || menuColumn == null || menuOpen == open) {
            return;
        }
        menuOpen = open;
        boolean reduced = isReducedMotion(context);
        boolean de = isGerman();

        if (btnMore != null) {
            btnMore.setContentDescription(open
                    ? (de ? "Menü schließen" : "Close menu")
                    : (de ? "Weitere Optionen" : "More options"));
        }
        animateMoreIcon(open);

        if (open) {
            menuScrim.animate().cancel();
            menuScrim.setAlpha(1f);
            menuScrim.setVisibility(View.VISIBLE);

            // Gently recede the left toggle pill group while keeping btnMore (now "×") fully active.
            pillGroup.animate().cancel();
            setChildrenClickable(pillGroup, false);
            if (reduced) {
                pillGroup.setAlpha(0.16f);
            } else {
                pillGroup.animate()
                        .alpha(0.16f)
                        .scaleX(0.94f)
                        .scaleY(0.94f)
                        .setDuration(210L)
                        .setInterpolator(EFFECTS_SMOOTH)
                        .start();
            }

            menuColumn.animate().cancel();
            menuColumn.setAlpha(1f);
            menuColumn.setVisibility(View.VISIBLE);
            int count = menuColumn.getChildCount();
            for (int i = 0; i < count; i++) {
                View c = menuColumn.getChildAt(i);
                c.animate().cancel();
                if (reduced) {
                    c.setAlpha(1f);
                    c.setTranslationY(0f);
                    c.setScaleX(1f);
                    c.setScaleY(1f);
                } else {
                    c.setAlpha(0f);
                    c.setTranslationY(dpf(28f));
                    c.setScaleX(0.84f);
                    c.setScaleY(0.84f);
                    long delay = (count - 1 - i) * 42L;
                    c.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setStartDelay(delay)
                            .setDuration(330L)
                            .setInterpolator(SPRING_BOUNCY)
                            .start();
                }
            }
        } else {
            menuScrim.animate().cancel();
            menuScrim.setAlpha(0f);
            menuScrim.setVisibility(View.GONE);

            pillGroup.animate().cancel();
            setChildrenClickable(pillGroup, true);
            if (reduced) {
                pillGroup.setAlpha(1f);
                pillGroup.setScaleX(1f);
                pillGroup.setScaleY(1f);
            } else {
                pillGroup.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300L)
                        .setInterpolator(SPRING_SPATIAL)
                        .start();
            }

            int count = menuColumn.getChildCount();
            if (reduced) {
                menuColumn.setVisibility(View.GONE);
            } else {
                for (int i = 0; i < count; i++) {
                    final View c = menuColumn.getChildAt(i);
                    final boolean isLast = (i == count - 1);
                    c.animate().cancel();
                    c.animate()
                            .alpha(0f)
                            .translationY(dpf(18f))
                            .scaleX(0.86f)
                            .scaleY(0.86f)
                            .setStartDelay(i * 24L)
                            .setDuration(165L)
                            .setInterpolator(DISMISS_ACCEL)
                            .setListener(isLast ? new AnimatorListenerAdapter() {
                                @Override
                                public void onAnimationEnd(Animator animation) {
                                    c.animate().setListener(null);
                                    if (!menuOpen && menuColumn != null) {
                                        menuColumn.setVisibility(View.GONE);
                                    }
                                }
                            } : null)
                            .start();
                }
            }
        }
    }

    private static void setChildrenClickable(ViewGroup vg, boolean clickable) {
        if (vg == null) {
            return;
        }
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            c.setEnabled(clickable);
            if (c instanceof ViewGroup) {
                setChildrenClickable((ViewGroup) c, clickable);
            }
        }
    }

    private void locateCurrent() {
        if (playQueueRv == null) {
            return;
        }
        RecyclerView.Adapter<?> a = playQueueRv.getAdapter();
        if (!(a instanceof ListAdapter)) {
            return;
        }
        List<?> list = ((ListAdapter<?, ?>) a).getCurrentList();
        int pos = -1;
        for (int i = 0; i < list.size(); i++) {
            Object o = list.get(i);
            if (o == null || !o.getClass().getName().endsWith("$b")) {
                continue;
            }
            ensureSectionMeta(o);
            if (itemSectionFieldCached == null || cachedCurrentSection == -1) {
                break;
            }
            try {
                if (itemSectionFieldCached.getInt(o) == cachedCurrentSection) {
                    pos = i;
                    break;
                }
            } catch (Throwable ignored) {
            }
        }
        if (pos < 0) {
            return;
        }
        final int targetPos = pos;
        final int scrollPos = Math.max(0, targetPos - 1);
        RecyclerView.LayoutManager lm = playQueueRv.getLayoutManager();
        if (isReducedMotion(context)) {
            playQueueRv.scrollToPosition(scrollPos);
            return;
        }
        if (lm instanceof LinearLayoutManager) {
            LinearSmoothScroller scroller = new LinearSmoothScroller(context) {
                @Override
                protected int getVerticalSnapPreference() {
                    return SNAP_TO_START;
                }
            };
            scroller.setTargetPosition(scrollPos);
            lm.startSmoothScroll(scroller);
        } else {
            playQueueRv.smoothScrollToPosition(scrollPos);
        }

        playQueueRv.postDelayed(() -> pulseLocatedRow(targetPos), 260L);
    }

    private void pulseLocatedRow(int adapterPos) {
        if (destroyed || playQueueRv == null || isReducedMotion(context)) {
            return;
        }
        RecyclerView.ViewHolder vh = playQueueRv.findViewHolderForAdapterPosition(adapterPos);
        if (vh == null || vh.itemView == null) {
            return;
        }
        View row = vh.itemView;
        row.animate().cancel();
        row.animate()
                .scaleX(1.03f)
                .scaleY(1.03f)
                .setDuration(140L)
                .setInterpolator(EFFECTS_SMOOTH)
                .withEndAction(() -> {
                    if (!destroyed) {
                        row.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(300L)
                                .setInterpolator(SPRING_BOUNCY)
                                .start();
                    }
                })
                .start();
    }

    private void onDestroy() {
        destroyed = true;
        cancelSheetSpring();
        detachEntrancePreDraw();
        if (dimAnimator != null) {
            dimAnimator.cancel();
            dimAnimator = null;
        }
        draggedRowRef = new WeakReference<>(null);
        detachDragMovePreDraw();
        restoreItemAnimatorAfterDrag();
        if (moreMorphAnimator != null) {
            moreMorphAnimator.cancel();
            moreMorphAnimator = null;
        }
        if (activeControllerRef.get() == this) {
            activeControllerRef = new WeakReference<>(null);
        }
        for (PlayingEqualizerDrawable d : activeEqDrawables) {
            if (d != null) {
                d.setPlaying(false);
            }
        }
        activeEqDrawables.clear();
        removeTabSelectionListener();
        try {
            JamSessionManager.removeListener(jamStateListener);
        } catch (Throwable ignored) {
        }
        try {
            if (hostDialog != null) {
                hostDialog.setOnKeyListener(null);
            }
            if (observedAdapter != null && adapterObserver != null) {
                observedAdapter.unregisterAdapterDataObserver(adapterObserver);
            }
            if (observedSuggestionsAdapter != null && suggestionsObserver != null) {
                observedSuggestionsAdapter.unregisterAdapterDataObserver(suggestionsObserver);
            }
            if (suggestionsRefreshBtn != null && refreshLayoutListener != null) {
                suggestionsRefreshBtn.removeOnLayoutChangeListener(refreshLayoutListener);
            }
            if (globalListener != null && rootView.getViewTreeObserver().isAlive()) {
                rootView.getViewTreeObserver().removeOnGlobalLayoutListener(globalListener);
            }
            if (handleLayoutListener != null) {
                rootView.removeOnLayoutChangeListener(handleLayoutListener);
            }
            if (handleDrawable != null) {
                rootView.getOverlay().remove(handleDrawable);
            }
            if (actionOverlay != null && actionOverlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) actionOverlay.getParent()).removeView(actionOverlay);
            }
            if (sourceChip != null && sourceChip.getParent() instanceof ViewGroup) {
                ((ViewGroup) sourceChip.getParent()).removeView(sourceChip);
            }
            if (jamChip != null && jamChip.getParent() instanceof ViewGroup) {
                ((ViewGroup) jamChip.getParent()).removeView(jamChip);
            }
            if (refreshChip != null && refreshChip.getParent() instanceof ViewGroup) {
                ((ViewGroup) refreshChip.getParent()).removeView(refreshChip);
            }
        } catch (Throwable ignored) {
        }
        observedAdapter = null;
        adapterObserver = null;
        observedSuggestionsAdapter = null;
        suggestionsObserver = null;
        refreshLayoutListener = null;
        actionOverlay = null;
        dialogWindow = null;
        hostDialog = null;
        sourceChip = null;
        sourceChipIcon = null;
        sourceChipText = null;
        jamChip = null;
        jamChipIcon = null;
        jamChipText = null;
        jamIconDrawable = null;
        refreshChip = null;
        refreshChipIcon = null;
        refreshChipText = null;
        paletteCtrl.destroy();
        if (backdropScrimView != null) {
            backdropScrimView.attachArtworkObserver(null, null);
        }
        if (playQueueRv != null) {
            BY_RV.remove(playQueueRv);
        }
        if (suggestionsRv != null) {
            BY_RV.remove(suggestionsRv);
        }
        nowPlayingBg = null;
        backdropScrimView = null;
        toolbar = null;
        tabLayout = null;
        playQueueRv = null;
        suggestionsRv = null;
        suggestionsContainer = null;
        suggestionsRefreshBtn = null;
        suggestionsProgressBar = null;
        suggestionsPlaceholder = null;
    }

    private int dp(float val) {
        return ExpressiveMediaStyleKit.dp(density, val);
    }

    private float dpf(float val) {
        return ExpressiveMediaStyleKit.dpf(density, val);
    }

    // ---------------------------------------------------------------------------------------
    // Analytic M3 Expressive Spring Interpolator & Backdrop Scrim
    // ---------------------------------------------------------------------------------------

    private static final class ExpressiveSpringInterpolator implements Interpolator {
        private final float zeta;
        private final float omega;
        private final float omegaD;
        private final float endVal;

        ExpressiveSpringInterpolator(float dampingRatio, float angularFreq) {
            this.zeta = Math.max(0.25f, Math.min(0.98f, dampingRatio));
            this.omega = Math.max(2f, angularFreq);
            this.omegaD = (float) (omega * Math.sqrt(1.0 - zeta * zeta));
            this.endVal = rawValue(1f);
        }

        private float rawValue(float t) {
            double env = Math.exp(-zeta * omega * t);
            double factor = zeta / Math.sqrt(1.0 - zeta * zeta);
            return (float) (1.0 - env * (Math.cos(omegaD * t) + factor * Math.sin(omegaD * t)));
        }

        @Override
        public float getInterpolation(float t) {
            if (t <= 0f) {
                return 0f;
            }
            if (t >= 1f) {
                return 1f;
            }
            float raw = rawValue(t);
            return endVal > 0.001f ? raw / endVal : t;
        }
    }

    /**
     * Opaque atmospheric tonal gradient behind Play Queue content. TIDAL's artwork remains
     * the palette source, but cannot flash through the sheet during styling or transitions.
     */
    private static final class PlayQueueBackdropScrimView extends View {

        interface OnDrawableListener {
            void onDrawableChanged(Drawable drawable);
        }

        private final Paint scrimPaint = new Paint();
        private WeakReference<ImageView> bgRef;
        private OnDrawableListener listener;
        private Drawable lastObservedDrawable;
        private boolean wasAnimating;
        private ViewTreeObserver.OnPreDrawListener preDrawListener;
        private boolean preDrawAttached;

        private int surfaceBaseColor;
        private int atmosphericTintColor;

        PlayQueueBackdropScrimView(Context context) {
            super(context);
            setWillNotDraw(false);
            setForceDarkAllowed(false);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            int bg = resolveSheetBg(MaterialYouColorEngine.isLightMode(context));
            surfaceBaseColor = bg;
            atmosphericTintColor = bg;
        }

        void attachArtworkObserver(ImageView bgView, OnDrawableListener l) {
            detachPreDraw();
            this.bgRef = bgView != null ? new WeakReference<>(bgView) : null;
            this.listener = l;
            this.lastObservedDrawable = null;
            this.wasAnimating = false;
            if (bgView != null && isAttachedToWindow()) {
                attachPreDraw();
            }
            checkDrawableChanged();
        }

        void setColors(int surfaceBase, int atmosphericTint) {
            if (this.surfaceBaseColor != surfaceBase || this.atmosphericTintColor != atmosphericTint) {
                this.surfaceBaseColor = surfaceBase;
                this.atmosphericTintColor = atmosphericTint;
                invalidate();
            }
        }

        void checkDrawableChanged() {
            ImageView iv = bgRef != null ? bgRef.get() : null;
            if (iv == null) {
                return;
            }
            Drawable cur = iv.getDrawable();
            boolean anim = cur instanceof Animatable && ((Animatable) cur).isRunning();
            if (cur != lastObservedDrawable) {
                lastObservedDrawable = cur;
                wasAnimating = anim;
                if (listener != null) {
                    listener.onDrawableChanged(cur);
                }
                if (anim) {
                    postInvalidateOnAnimation();
                }
            } else if (anim) {
                wasAnimating = true;
                postInvalidateOnAnimation();
            } else if (wasAnimating) {
                wasAnimating = false;
                if (listener != null) {
                    listener.onDrawableChanged(cur);
                }
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            attachPreDraw();
            checkDrawableChanged();
        }

        @Override
        protected void onDetachedFromWindow() {
            detachPreDraw();
            super.onDetachedFromWindow();
        }

        private void attachPreDraw() {
            if (preDrawAttached) {
                return;
            }
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                preDrawListener = () -> {
                    try {
                        if (!isAttachedToWindow()) {
                            detachPreDraw();
                            return true;
                        }
                        checkDrawableChanged();
                    } catch (Throwable ignored) {
                    }
                    return true;
                };
                vto.addOnPreDrawListener(preDrawListener);
                preDrawAttached = true;
            }
        }

        private void detachPreDraw() {
            if (!preDrawAttached || preDrawListener == null) {
                preDrawAttached = false;
                return;
            }
            try {
                ViewTreeObserver vto = getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDrawListener);
                }
            } catch (Throwable ignored) {
            }
            preDrawAttached = false;
            preDrawListener = null;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (canvas == null) {
                return;
            }
            checkDrawableChanged();
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            // Match every other MaterialTidal bottom sheet: solid deep sheet background so
            // elevated lighter content cards read cleanly with crisp contrast.
            scrimPaint.setShader(null);
            scrimPaint.setColor(surfaceBaseColor);
            canvas.drawRect(0f, 0f, w, h, scrimPaint);
        }
    }
}
