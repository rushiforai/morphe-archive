package dev.materialtidal.extension.tidal.player;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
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
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapeViews;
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
    private static final int ID_ROW_OPTIONS_BTN = View.generateViewId();

    private static final Interpolator SPRING_SPATIAL = new ExpressiveSpringInterpolator(0.78f, 8.6f);
    private static final Interpolator SPRING_BOUNCY = new ExpressiveSpringInterpolator(0.68f, 10.0f);
    private static final Interpolator EFFECTS_SMOOTH = new PathInterpolator(0.20f, 0.0f, 0.0f, 1.0f);
    private static final Interpolator DISMISS_ACCEL = new PathInterpolator(0.32f, 0.0f, 0.80f, 0.16f);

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

    private GradientDrawable tabContainerBg;
    private GradientDrawable tabIndicatorPill;
    private Drawable tabIndicatorDrawable;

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
    private RecyclerView.ItemAnimator savedItemAnimator;
    private boolean itemAnimatorSuspended;

    // Bottom-sheet chrome
    private Dialog hostDialog;
    private Window dialogWindow;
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

    // Top-right context pills (Source pill on Queue tab, Refresh pill on Suggestions tab)
    private LinearLayout sourceChip;
    private ImageView sourceChipIcon;
    private TextView sourceChipText;
    private SourceQueueDrawable sourceQueueDrawable;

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
                int gen = differMaxGenField.getInt(differ);
                differMaxGenField.setInt(differ, gen + 1);
                differListField.set(differ, newList);
                differReadOnlyListField.set(differ, Collections.unmodifiableList(newList));
                differUpdated = true;
                if (fromPos != RecyclerView.NO_POSITION
                        && toPos != RecyclerView.NO_POSITION
                        && fromPos != toPos) {
                    adapter.notifyItemMoved(fromPos, toPos);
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
                ctrl.suspendItemAnimatorForDrag();
            }

            // Lift into a distinct full-pill card with subtle primaryAccent outline while dragging
            row.setTag(TAG_SUGG_DRAG_SAVED_BG, row.getBackground());
            GradientDrawable dragCard = new GradientDrawable();
            dragCard.setShape(GradientDrawable.RECTANGLE);
            dragCard.setCornerRadius(24f * d);
            dragCard.setColor(MaterialYouColorEngine.blendRgb(
                    pal.surfaceContainerHigh, pal.primaryAccent, 0.14f));
            dragCard.setStroke(Math.max(1, Math.round(1.5f * d)),
                    MaterialYouColorEngine.withAlpha(pal.primaryAccent, 0xCC));
            int insetH = Math.round(14f * d);
            int insetV = Math.round(2f * d);
            row.setBackground(new InsetDrawable(dragCard, insetH, insetV, insetH, insetV));

            row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            row.animate().cancel();
            if (reduced) {
                row.setTranslationZ(8f * d);
            } else {
                row.animate()
                        .scaleX(1.024f)
                        .scaleY(1.024f)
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
        if (vh != null && vh.itemView != null) {
            View row = vh.itemView;
            ItemTouchHelper.Callback.getDefaultUIUtil().clearView(row);
            Object savedBg = row.getTag(TAG_SUGG_DRAG_SAVED_BG);
            if (savedBg instanceof Drawable) {
                row.setBackground((Drawable) savedBg);
            }
            row.setTag(TAG_SUGG_DRAG_SAVED_BG, null);
            row.setTag(TAG_ROW_STYLE_SIG, null);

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
        if (ctrl != null && !ctrl.destroyed) {
            ctrl.isDraggingItem = false;
            ctrl.draggedRowRef = new WeakReference<>(null);
            ctrl.restoreItemAnimatorAfterDrag();
            ctrl.refreshVisibleQueueRows();
            ctrl.postHeaderUpdate();
        }
    }

    // ---------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------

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
        prepareEntranceState();
        rootView.post(() -> {
            if (destroyed) {
                return;
            }
            if (dialogWindow == null) {
                styleDialogWindow();
            } else {
                enforceDialogWindowLayout();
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
        }
        suggestionsContainer = ExpressiveMediaStyleKit.findView(
                rootView, ExpressiveMediaStyleKit.getId(context, "suggestionsContainer"));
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
            enforceDialogWindowLayout();
        } catch (Throwable ignored) {
        }
    }

    private void enforceDialogWindowLayout() {
        if (dialogWindow == null || destroyed) {
            return;
        }
        try {
            dialogWindow.setWindowAnimations(0);
            dialogWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            View decor = dialogWindow.getDecorView();
            if (decor != null) {
                decor.setBackgroundColor(Color.TRANSPARENT);
            }
            android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int screenW = dm.widthPixels;
            int screenH = dm.heightPixels;
            if (screenW / density >= 600f && MaterialYouConfig.isPlayerTabletDesktopLayoutEnabled()) {
                int sheetW = Math.min(dp(560f), Math.max(dp(320f), screenW - dp(48f)));
                boolean landscape = screenW > screenH;
                int sheetH = Math.round(screenH * (landscape ? 0.90f : 0.85f));
                dialogWindow.setLayout(sheetW, sheetH);
                dialogWindow.setGravity(landscape
                        ? (Gravity.BOTTOM | Gravity.END)
                        : (Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
                if (landscape) {
                    WindowManager.LayoutParams lp = dialogWindow.getAttributes();
                    lp.x = dp(20f);
                    dialogWindow.setAttributes(lp);
                }
            } else {
                dialogWindow.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, Math.round(screenH * 0.88f));
                dialogWindow.setGravity(Gravity.BOTTOM);
            }
            dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            try {
                ExpressiveBlurKit.applyWindowBackdropBlur(dialogWindow, 24, 0, 0.48f, 0.56f, density);
            } catch (Throwable ignored) {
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

    private void prepareEntranceState() {
        // Keep the sheet surface opaque from the first frame. Animating the root alpha
        // makes the window, backdrop and content flash through during dialog show.
        rootView.setAlpha(1f);
        rootView.setTranslationY(isReducedMotion(context) ? 0f : dpf(96f));
    }

    private void playEntranceAnimation() {
        if (destroyed || entranceAnimated) {
            return;
        }
        entranceAnimated = true;
        boolean reduced = isReducedMotion(context);
        rootView.animate().cancel();
        if (reduced) {
            rootView.setTranslationY(0f);
        } else {
            rootView.animate()
                    .translationY(0f)
                    .setDuration(380L)
                    .setInterpolator(SPRING_SPATIAL)
                    .start();
        }

        // The dock is attached to the window rather than rootView. Keep its container
        // hidden until this callback, then let only the dock itself fade in.
        if (actionOverlay != null) {
            actionOverlay.setAlpha(1f);
        }
        if (barRow != null && dockShownForTab) {
            barRow.animate().cancel();
            if (reduced) {
                barRow.setAlpha(1f);
                barRow.setTranslationY(0f);
                barRow.setScaleX(1f);
                barRow.setScaleY(1f);
            } else {
                barRow.setAlpha(0f);
                barRow.setTranslationY(dpf(32f));
                barRow.setScaleX(0.90f);
                barRow.setScaleY(0.90f);
                barRow.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setStartDelay(65L)
                        .setDuration(360L)
                        .setInterpolator(SPRING_BOUNCY)
                        .start();
            }
        }
    }

    private void setupBackdropScrim() {
        rootView.setBackgroundColor(activePalette.surfaceBase);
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
        toolbar.setElevation(0f);
        toolbar.setBackground(null);
        ExpressiveMediaStyleKit.tintToolbarMenuAndNav(toolbar, activePalette.onSurface);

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
        boolean showSource = !isOnSuggestionsTab && !lastSourceLabel.isEmpty();
        boolean showRefresh = isOnSuggestionsTab
                && suggestionsRefreshBtn != null
                && suggestionsRefreshBtn.getVisibility() == View.VISIBLE;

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
        int fill = light
                ? MaterialYouColorEngine.blendRgb(activePalette.surfaceContainerHigh, activePalette.primaryAccent, 0.14f)
                : MaterialYouColorEngine.withAlpha(
                        MaterialYouColorEngine.blendRgb(activePalette.surfaceContainerHigh, activePalette.primaryAccent, 0.18f),
                        0xEC);
        int fg = light
                ? MaterialYouColorEngine.blendRgb(activePalette.onSurface, activePalette.primaryAccent, 0.18f)
                : activePalette.onSurface;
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
        if (refreshChip != null) {
            int refFill = light
                    ? MaterialYouColorEngine.blendRgb(MaterialYouColorEngine.getPrimaryContainer(), activePalette.surfaceContainerHigh, 0.18f)
                    : MaterialYouColorEngine.withAlpha(MaterialYouColorEngine.getPrimaryContainer(), 0xE6);
            int refFg = MaterialYouColorEngine.getOnPrimaryContainer();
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
    }

    private void styleTabTextViews(View v) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            tv.setAllCaps(false);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setLetterSpacing(0.01f);
            tv.setSingleLine(true);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleTabTextViews(vg.getChildAt(i));
            }
        }
    }

    private static void configureScrollRecyclerView(RecyclerView rv, float density) {
        rv.setBackgroundColor(Color.TRANSPARENT);
        rv.setClipToPadding(false);
        // The sheet already has a continuous tonal background. A fading edge here
        // makes rows and the background appear to dissolve while scrolling.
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
        // The floating dock can remain visible during tab transitions. Reserve its
        // clearance on both pages so no suggestion or queue row is covered.
        final int baseBot = ExpressiveMediaStyleKit.dp(density, 114f);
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
        configureScrollRecyclerView(playQueueRv, density);

        playQueueRv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(View child) {
                if (destroyed || child == null) {
                    return;
                }
                if (ExpressiveMediaStyleKit.findView(child, idMoveButton) != null) {
                    styleQueueItemRow(child, false);
                } else if (ExpressiveMediaStyleKit.findView(child, idTitle) != null) {
                    styleHeaderRow(child);
                }
            }

            @Override
            public void onChildViewDetachedFromWindow(View child) {
                if (child != null) {
                    pauseEqOnRow(child);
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
            BY_RV.put(suggestionsRv, this);
            configureScrollRecyclerView(suggestionsRv, density);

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
            tv.setTextColor(tv.getTextSize() >= 16f * density
                    ? palette.onSurface
                    : palette.onSurfaceVariant);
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
            configureScrollRecyclerView(rv, density);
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

    private void syncAllColors() {
        if (destroyed) {
            return;
        }
        rootView.setBackgroundColor(activePalette.surfaceBase);
        if (backdropScrimView != null) {
            backdropScrimView.setColors(activePalette.surfaceBase, activePalette.atmosphericTint);
        }
        if (toolbar != null) {
            ExpressiveMediaStyleKit.tintToolbarMenuAndNav(toolbar, activePalette.onSurface);
        }
        if (handleDrawable != null) {
            handleDrawable.setColor(MaterialYouColorEngine.withAlpha(activePalette.onSurfaceVariant, 0x7A));
        }
        styleHeaderTexts();
        styleHeaderChipColors();
        applyActionBarColors();

        if (tabLayout != null) {
            boolean light = MaterialYouColorEngine.isLightMode(context);
            if (tabContainerBg != null) {
                tabContainerBg.setColor(MaterialYouColorEngine.withAlpha(
                        activePalette.surfaceContainerHigh, light ? 0xF0 : 0xD8));
                tabContainerBg.setStroke(Math.max(1, dp(0.9f)),
                        MaterialYouColorEngine.withAlpha(activePalette.outlineVariant, light ? 0x38 : 0x4E));
            }
            if (tabIndicatorPill != null) {
                tabIndicatorPill.setColor(activePalette.primaryAccent);
                invokeTabMethod(tabSetSelectedIndicatorColorMethod, tabLayout, activePalette.primaryAccent);
                invokeTabMethod(tabSetSelectedIndicatorDrawableMethod, tabLayout,
                        tabIndicatorDrawable != null ? tabIndicatorDrawable : tabIndicatorPill);
            }
            invokeTabMethod(tabSetTextColorsMethod, tabLayout,
                    activePalette.onSurfaceVariant, activePalette.onPrimary);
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
        itemView.setBackground(null);
        itemView.setPaddingRelative(
                ExpressiveMediaStyleKit.dp(density, 22f),
                ExpressiveMediaStyleKit.dp(density, isFirstHeader ? 6f : 14f),
                ExpressiveMediaStyleKit.dp(density, 16f),
                ExpressiveMediaStyleKit.dp(density, 4f));

        View titleView = ExpressiveMediaStyleKit.findView(itemView, idTitle);
        if (titleView instanceof TextView) {
            TextView tv = (TextView) titleView;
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
            tv.setTextColor(isFirstHeader ? palette.primaryAccent : palette.onSurfaceVariant);
        }

        View optionsView = ExpressiveMediaStyleKit.findView(itemView, idOptions);
        if (optionsView instanceof ImageView && optionsView.getVisibility() == View.VISIBLE) {
            ImageView iv = (ImageView) optionsView;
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
            mvDrawable.setColor(palette.onSurface);
            iv.setImageDrawable(mvDrawable);
            iv.setImageTintList(null);
            iv.setBackground(createCircularPillDrawable(
                    MaterialYouColorEngine.withAlpha(palette.surfaceContainerHigh, 0xE0),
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
            boolean samePrev = isSameQueueSectionItem(list, pos - 1, sec);
            boolean sameNext = isSameQueueSectionItem(list, pos + 1, sec);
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
                idExplicit,
                idExtraIcon,
                idVideoIcon,
                idAiIcon,
                idPayToStreamIcon,
                idAdd,
                idQualityBadge,
                idLeftGuide,
                isSuggestions,
                isPlayingNow && !destroyed,
                groupPos
        );
        if (!isSuggestions) {
            syncPlayingEqOnRow(itemView, isCurrentlyPlaying);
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
                ExpressiveMediaStyleKit.getId(ctx, "explicit"),
                ExpressiveMediaStyleKit.getId(ctx, "extraIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "videoIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "aiIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "payToStreamIcon"),
                ExpressiveMediaStyleKit.getId(ctx, "add"),
                ExpressiveMediaStyleKit.getId(ctx, "qualityBadge"),
                ExpressiveMediaStyleKit.getId(ctx, "leftGuide"),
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
            int idExplicit,
            int idExtraIcon,
            int idVideoIcon,
            int idAiIcon,
            int idPayToStreamIcon,
            int idAdd,
            int idQualityBadge,
            int idLeftGuide,
            boolean isSuggestions,
            boolean isPlayingNow,
            int groupPos
    ) {
        Context ctx = itemView.getContext();
        boolean lightMode = MaterialYouColorEngine.isLightMode(ctx);
        boolean amoled = MaterialYouColorEngine.isEffectiveAmoledBlack();
        boolean de = "de".equals(Locale.getDefault().getLanguage());

        View artView = ExpressiveMediaStyleKit.findView(itemView, idArtwork);
        View moveBtn = ExpressiveMediaStyleKit.findView(itemView, idMoveButton);
        View tView = ExpressiveMediaStyleKit.findView(itemView, idTitle);
        View aView = ExpressiveMediaStyleKit.findView(itemView, idArtistName);
        View payView = ExpressiveMediaStyleKit.findView(itemView, idPayToStreamIcon);
        View addBtn = isSuggestions ? ExpressiveMediaStyleKit.findView(itemView, idAdd) : null;
        View qualityBadge = isSuggestions ? ExpressiveMediaStyleKit.findView(itemView, idQualityBadge) : null;

        boolean isCurrentlyPlaying = !isSuggestions
                && moveBtn != null
                && moveBtn.getVisibility() != View.VISIBLE;
        boolean isHistory = !isSuggestions
                && !isCurrentlyPlaying
                && tView != null
                && tView.getAlpha() < 0.75f;

        if (artView != null) {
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

        if (isSuggestions) {
            // TIDAL reuses now_playing_cell_item here; leftGuide is a Space in that
            // layout, not a Guideline. Keep its original constraints untouched.
            if (addBtn instanceof ImageView) {
                styleSuggestedAddButton((ImageView) addBtn, palette, density, de);
            }
        } else if (itemView instanceof ViewGroup) {
            ensureQueueRowLayout((ViewGroup) itemView, artView, moveBtn, aView, payView,
                    idArtwork, idMoveButton, density, isCurrentlyPlaying, de);
        }

        // Compute segmented grouped card insets & corner radii
        int insetH = ExpressiveMediaStyleKit.dp(density, 14f);
        int insetTop;
        int insetBot;
        if (isCurrentlyPlaying) {
            insetTop = ExpressiveMediaStyleKit.dp(density, 6f);
            insetBot = ExpressiveMediaStyleKit.dp(density, 6f);
        } else if (isHistory) {
            insetTop = ExpressiveMediaStyleKit.dp(density, 2f);
            insetBot = ExpressiveMediaStyleKit.dp(density, 2f);
        } else {
            insetTop = ExpressiveMediaStyleKit.dp(density,
                    (groupPos == GROUP_FIRST || groupPos == GROUP_SINGLE) ? 4f : 1.25f);
            insetBot = ExpressiveMediaStyleKit.dp(density,
                    (groupPos == GROUP_LAST || groupPos == GROUP_SINGLE) ? 4f : 1.25f);
        }

        int bodyH = ExpressiveMediaStyleKit.dp(density,
                isCurrentlyPlaying ? 76f : (isHistory ? 62f : 68f));
        int targetH = bodyH + insetTop + insetBot;
        if (itemView.getMinimumHeight() != targetH) {
            itemView.setMinimumHeight(targetH);
        }
        ViewGroup.LayoutParams ilp = itemView.getLayoutParams();
        if (ilp != null && ilp.height != targetH) {
            ilp.height = targetH;
            itemView.setLayoutParams(ilp);
        }

        long styleSig = (((long) (isCurrentlyPlaying ? 1 : 0)) << 62)
                | (((long) (isHistory ? 1 : 0)) << 61)
                | (((long) (isSuggestions ? 1 : 0)) << 60)
                | (((long) (lightMode ? 1 : 0)) << 59)
                | (((long) (amoled ? 1 : 0)) << 58)
                | (((long) (groupPos & 0x3)) << 56)
                | (((long) palette.surfaceContainer & 0x00FFFFFFL) << 28)
                | ((long) palette.primaryAccent & 0x0FFFFFFFL);
        Object prevSig = itemView.getTag(TAG_ROW_STYLE_SIG);
        boolean styleChanged = !(prevSig instanceof Long) || ((Long) prevSig).longValue() != styleSig;

        if (styleChanged) {
            itemView.setTag(TAG_ROW_STYLE_SIG, styleSig);
            float[] radii = resolveRowCornerRadii(density, isCurrentlyPlaying, isHistory, groupPos);

            GradientDrawable cardFill = null;
            if (isCurrentlyPlaying) {
                cardFill = new GradientDrawable();
                cardFill.setShape(GradientDrawable.RECTANGLE);
                cardFill.setCornerRadii(radii);
                int bgColor = lightMode
                        ? MaterialYouColorEngine.withAlpha(
                                MaterialYouColorEngine.blendRgb(
                                        MaterialYouColorEngine.getPrimaryContainer(), 0xFFFFFFFF, 0.22f),
                                0xF5)
                        : MaterialYouColorEngine.withAlpha(
                                MaterialYouColorEngine.blendRgb(
                                        palette.surfaceContainerHigh, palette.primaryAccent, 0.22f),
                                0xF2);
                cardFill.setColor(bgColor);
                cardFill.setStroke(Math.max(1, ExpressiveMediaStyleKit.dp(density, 1.25f)),
                        MaterialYouColorEngine.withAlpha(palette.primaryAccent, lightMode ? 0x6E : 0xA6));
            } else if (!isHistory) {
                cardFill = new GradientDrawable();
                cardFill.setShape(GradientDrawable.RECTANGLE);
                cardFill.setCornerRadii(radii);
                int bgColor = lightMode
                        ? MaterialYouColorEngine.withAlpha(
                                MaterialYouColorEngine.blendRgb(0xFFFFFFFF, palette.surfaceBase, 0.24f), 0xF2)
                        : (amoled
                                ? palette.surfaceContainer
                                : MaterialYouColorEngine.withAlpha(palette.surfaceContainer, 0xE8));
                cardFill.setColor(bgColor);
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
            int padEndInner = isSuggestions ? 10 : 12;
            itemView.setPaddingRelative(
                    insetH + ExpressiveMediaStyleKit.dp(density, padStartInner),
                    insetTop + ExpressiveMediaStyleKit.dp(density, 4f),
                    insetH + ExpressiveMediaStyleKit.dp(density, padEndInner),
                    insetBot + ExpressiveMediaStyleKit.dp(density, 4f)
            );
        }

        if (tView instanceof TextView) {
            TextView tv = (TextView) tView;
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, isCurrentlyPlaying ? 15.5f : 15f);
            tv.setTypeface(Typeface.create("sans-serif-medium",
                    isCurrentlyPlaying ? Typeface.BOLD : Typeface.NORMAL));
            tv.setTextColor(isCurrentlyPlaying
                    ? (lightMode
                            ? MaterialYouColorEngine.getOnPrimaryContainer()
                            : palette.primaryAccent)
                    : palette.onSurface);
        }
        if (aView instanceof TextView) {
            TextView av = (TextView) aView;
            av.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            av.setTextColor(isCurrentlyPlaying
                    ? MaterialYouColorEngine.blendRgb(palette.onSurfaceVariant, palette.primaryAccent, 0.30f)
                    : palette.onSurfaceVariant);
        }

        if (moveBtn instanceof ImageView && !isSuggestions) {
            ImageView mv = (ImageView) moveBtn;
            DragIndicatorDrawable dragIcon = mv.getDrawable() instanceof DragIndicatorDrawable
                    ? (DragIndicatorDrawable) mv.getDrawable()
                    : new DragIndicatorDrawable(density);
            dragIcon.setColor(MaterialYouColorEngine.withAlpha(palette.onSurfaceVariant, 0xC4));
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

        int badgeTint = isCurrentlyPlaying ? palette.primaryAccent : palette.onSurfaceVariant;
        View explicitView = ExpressiveMediaStyleKit.findView(itemView, idExplicit);
        if (explicitView instanceof ImageView && explicitView.getVisibility() == View.VISIBLE) {
            ImageView ev = (ImageView) explicitView;
            ev.setImageTintMode(PorterDuff.Mode.MULTIPLY);
            ev.setImageTintList(ColorStateList.valueOf(palette.onSurfaceVariant));
        }
        tintIconView(qualityBadge, badgeTint);
        tintIconView(ExpressiveMediaStyleKit.findView(itemView, idVideoIcon), palette.onSurfaceVariant);
        tintIconView(ExpressiveMediaStyleKit.findView(itemView, idExtraIcon), badgeTint);
        tintIconView(ExpressiveMediaStyleKit.findView(itemView, idAiIcon), palette.onSurfaceVariant);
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
        if (lp != null && (lp.width != btnSize || lp.height != btnSize)) {
            lp.width = btnSize;
            lp.height = btnSize;
            addBtn.setLayoutParams(lp);
        }
        int pad = ExpressiveMediaStyleKit.dp(density, 9f);
        addBtn.setPadding(pad, pad, pad, pad);
        addBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        addBtn.setContentDescription(de ? "Zur Warteschlange hinzufügen" : "Add to queue");

        AddToQueueDrawable icon = addBtn.getDrawable() instanceof AddToQueueDrawable
                ? (AddToQueueDrawable) addBtn.getDrawable()
                : new AddToQueueDrawable(density);
        int bg = MaterialYouColorEngine.getPrimaryContainer();
        int fg = MaterialYouColorEngine.getOnPrimaryContainer();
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

            if (artistView != null && artistView.getLayoutParams() != null) {
                setConstraintFields(artistView.getLayoutParams(), -2, -2, ID_ROW_OPTIONS_BTN, -2, -2, -2, -2);
            }
            if (payView != null && payView.getLayoutParams() != null) {
                setConstraintFields(payView.getLayoutParams(), -2, -2, ID_ROW_OPTIONS_BTN, -2, -2, -2, -2);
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
        if (payView != null && payView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams pMlp = (ViewGroup.MarginLayoutParams) payView.getLayoutParams();
            if (pMlp.getMarginEnd() != textEndMargin) {
                pMlp.setMarginEnd(textEndMargin);
                payView.setLayoutParams(pMlp);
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
        if (isCurrentlyPlaying) {
            pillBg = MaterialYouColorEngine.getTertiaryContainer();
            iconFg = MaterialYouColorEngine.getOnTertiaryContainer();
        } else if (!isHistory) {
            pillBg = lightMode
                    ? MaterialYouColorEngine.blendRgb(palette.surfaceContainerHigh, palette.primaryAccent, 0.14f)
                    : MaterialYouColorEngine.withAlpha(palette.surfaceContainerHigh, 0xD0);
            iconFg = palette.onSurfaceVariant;
        } else {
            pillBg = Color.TRANSPARENT;
            iconFg = palette.onSurfaceVariant;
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
                                dismissSheetAnimated();
                            } else if (dragging) {
                                animateSheetBack();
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

    private void animateSheetBack() {
        boolean reduced = isReducedMotion(context);
        rootView.animate().cancel();
        if (reduced) {
            rootView.setTranslationY(0f);
            if (actionOverlay != null) actionOverlay.setTranslationY(0f);
            return;
        }
        rootView.animate()
                .translationY(0f)
                .setDuration(330L)
                .setInterpolator(SPRING_SPATIAL)
                .start();
        if (actionOverlay != null) {
            actionOverlay.animate().cancel();
            actionOverlay.animate()
                    .translationY(0f)
                    .setDuration(330L)
                    .setInterpolator(SPRING_SPATIAL)
                    .start();
        }
    }

    private void dismissSheetAnimated() {
        if (destroyed || dismissing) {
            return;
        }
        dismissing = true;
        if (menuOpen) {
            setMenuOpen(false);
        }
        if (isReducedMotion(context)) {
            rootView.animate().cancel();
            rootView.animate().alpha(0f).setDuration(120L).withEndAction(this::dismissSheetNow).start();
            if (actionOverlay != null) {
                actionOverlay.animate().cancel();
                actionOverlay.animate().alpha(0f).setDuration(100L).start();
            }
            return;
        }
        float targetY = rootView.getHeight() > 0 ? rootView.getHeight() * 0.92f : dpf(520f);
        rootView.animate().cancel();
        rootView.animate()
                .translationY(targetY)
                .alpha(0.35f)
                .setDuration(220L)
                .setInterpolator(DISMISS_ACCEL)
                .withEndAction(this::dismissSheetNow)
                .start();
        if (actionOverlay != null) {
            actionOverlay.animate().cancel();
            actionOverlay.animate()
                    .translationY(targetY)
                    .alpha(0f)
                    .setDuration(200L)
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
            if (n <= 0) {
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
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (!(child instanceof TextView) || child == sourceChipText || child == refreshChipText) {
                continue;
            }
            TextView tv = (TextView) child;
            boolean isTitle = lastTitle.contentEquals(tv.getText());
            if (isTitle) {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
                tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tv.setLetterSpacing(-0.02f);
                tv.setTextColor(activePalette.onSurface);
            } else {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                tv.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                tv.setTextColor(activePalette.onSurfaceVariant);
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
        int targetBg = active
                ? activePalette.primaryAccent
                : (light
                        ? MaterialYouColorEngine.withAlpha(
                                MaterialYouColorEngine.blendRgb(0xFFFFFFFF, activePalette.surfaceBase, 0.24f), 0xE8)
                        : MaterialYouColorEngine.withAlpha(activePalette.surfaceContainer, 0xD8));
        int targetFg = active ? activePalette.onPrimary : activePalette.onSurface;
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

        if (menuScrim != null && !menuOpen) {
            // A single tonal scrim avoids the nearly transparent top edge and the
            // visible transparency jump when the overflow menu opens.
            int scrimColor = MaterialYouColorEngine.withAlpha(
                    activePalette.surfaceBase, light ? 0xD8 : 0xE8);
            menuScrim.setBackground(new ColorDrawable(scrimColor));
        }

        // Connected left pill group: 30dp outer left, 12dp inner right
        float big = dpf(30f);
        float small = dpf(12f);
        GradientDrawable groupBg = new GradientDrawable();
        groupBg.setShape(GradientDrawable.RECTANGLE);
        groupBg.setCornerRadii(new float[]{big, big, small, small, small, small, big, big});
        int dockFill = light
                ? MaterialYouColorEngine.withAlpha(
                        MaterialYouColorEngine.blendRgb(activePalette.surfaceContainerHigh, activePalette.primaryAccent, 0.10f),
                        0xF4)
                : MaterialYouColorEngine.withAlpha(activePalette.surfaceContainerHigh, 0xF5);
        groupBg.setColor(dockFill);
        groupBg.setStroke(Math.max(1, dp(0.9f)),
                MaterialYouColorEngine.withAlpha(activePalette.outlineVariant, light ? 0x36 : 0x4E));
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
        draggedRowRef = new WeakReference<>(null);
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
        private int cachedH = -1;
        private int cachedBase;
        private int cachedTint;
        private boolean cachedAmoled;
        private boolean cachedLightMode;
        private LinearGradient scrimShader;

        PlayQueueBackdropScrimView(Context context) {
            super(context);
            setWillNotDraw(false);
            setForceDarkAllowed(false);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            surfaceBaseColor = MaterialYouColorEngine.getSurfaceBase();
            atmosphericTintColor = surfaceBaseColor;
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
                cachedH = -1;
                scrimShader = null;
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
            boolean lightMode = MaterialYouColorEngine.isLightMode(getContext());
            boolean amoled = MaterialYouColorEngine.isEffectiveAmoledBlack();
            if (amoled) {
                scrimPaint.setShader(null);
                scrimPaint.setColor(0xFF000000);
                canvas.drawRect(0f, 0f, w, h, scrimPaint);
                return;
            }

            if (scrimShader == null
                    || cachedH != h
                    || cachedBase != surfaceBaseColor
                    || cachedTint != atmosphericTintColor
                    || cachedAmoled != amoled
                    || cachedLightMode != lightMode) {
                cachedH = h;
                cachedBase = surfaceBaseColor;
                cachedTint = atmosphericTintColor;
                cachedAmoled = amoled;
                cachedLightMode = lightMode;
                int topTone = MaterialYouColorEngine.blendRgb(
                        surfaceBaseColor, atmosphericTintColor, lightMode ? 0.16f : 0.24f);
                int midTone = MaterialYouColorEngine.blendRgb(
                        surfaceBaseColor, atmosphericTintColor, lightMode ? 0.08f : 0.14f);
                scrimShader = new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{topTone, midTone, surfaceBaseColor},
                        new float[]{0f, 0.45f, 1f},
                        Shader.TileMode.CLAMP
                );
            }
            scrimPaint.setShader(scrimShader);
            canvas.drawRect(0f, 0f, w, h, scrimPaint);
        }
    }
}
