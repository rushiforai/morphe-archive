package dev.materialtidal.extension.tidal.mediapages;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.RecordingCanvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapeViews;
import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Coordinates the Material 3 Expressive redesign of {@code MyPlaylistsView}:
 * <ul>
 *   <li>Edge-to-edge layout under the transparent status bar (clearing {@code Insetter} from both
 *       the root container and {@code Toolbar}) with the ambient Monet top glow.</li>
 *   <li>Unified borderless M3E toolbar + {@link ExpressiveBlurKit.ExpressiveToolbarBlurView}
 *       progressive blur matching {@code PlaylistFragment} and {@code FavoriteTracksFragment}.</li>
 *   <li>Scrolling M3E Hero Header card with a compact circular Create ({@code +}) action button
 *       on the right, smoothly fading into the toolbar title when scrolled.</li>
 *   <li>Borderless playlist &amp; folder rows with {@link ExpressiveCoverShapeViews} on playlists
 *       and clean rounded outlines on native folder art.</li>
 * </ul>
 */
final class ExpressiveMyPlaylistsController {

    private static final WeakHashMap<Object, ExpressiveMyPlaylistsController> CONTROLLERS = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> STYLED_ROW_ACCENTS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> ROUNDED_FOLDER_ARTWORK = new WeakHashMap<>();

    /**
     * Custom {@code dev.materialtidal.*} container so
     * {@link MaterialYouColorEngine}'s legacy XML background pass skips its subtree.
     */
    private static final class ExpressivePlaylistsHeaderContainer extends LinearLayout {
        ExpressivePlaylistsHeaderContainer(Context context) {
            super(context);
            setOrientation(VERTICAL);
        }
    }

    private final Context context;
    private final float density;
    private final View rootView;
    private final int actionBarPx;
    private final String playlistsLabel;

    private final int idArtwork;
    private final int idTitle;
    private final int idItemsInfo;
    private final int idSubtitle;
    private final int idThirdRow;
    private final int idOptions;

    private ViewGroup toolbar;
    private View createButton;
    private RecyclerView recyclerView;
    private View placeholderView;
    private ProgressBar horizontalProgressBar;
    private ProgressBar contentLoadingProgressBar;

    private ExpressivePlaylistsHeaderContainer heroHeaderContainer;
    private LinearLayout heroCard;
    private ImageView heroBadgeView;
    private TextView heroTitleView;
    private TextView itemCountView;
    private ImageView createActionButton;

    private TextView toolbarTitleView;
    private CharSequence lastSyncedTitle;
    private GradientDrawable fallbackScrimDrawable;
    private int lastFallbackScrimColor = Integer.MIN_VALUE;
    private View fallbackScrimView;
    private PlaylistsTopBlurView topBlurView;
    private FrameLayout hiddenCreateHost;

    private RecyclerView.Adapter<?> observedAdapter;
    private RecyclerView.AdapterDataObserver countObserver;
    private ViewTreeObserver.OnPreDrawListener preDrawListener;

    private int statusBarInsetPx;
    private int lastAppliedGlowInsetPx = -1;
    private int lastHeroMeasuredHeight = -1;
    private int scrollOffsetPx;
    private float lastCollapseFraction;
    private boolean lastCreateVisible;

    private ExpressiveMyPlaylistsController(View rootView) {
        this.rootView = rootView;
        this.context = rootView.getContext();
        this.density = context.getResources().getDisplayMetrics().density;
        this.actionBarPx = resolveActionBarSizePx();
        this.playlistsLabel = ExpressiveCollectionChrome.resolveString(context, "playlists", "Playlists");
        this.statusBarInsetPx = Math.round(ExpressiveMediaStyleKit.resolveStatusBarInsetPx(rootView, density));

        this.idArtwork = ExpressiveMediaStyleKit.getId(context, "artwork");
        this.idTitle = ExpressiveMediaStyleKit.getId(context, "title");
        this.idItemsInfo = ExpressiveMediaStyleKit.getId(context, "itemsInfo");
        this.idSubtitle = ExpressiveMediaStyleKit.getId(context, "subtitle");
        this.idThirdRow = ExpressiveMediaStyleKit.getId(context, "thirdRow");
        this.idOptions = ExpressiveMediaStyleKit.getId(context, "options");

        bindViews();
        applyExpressiveStyle();
    }

    static void onViewCreated(Object fragment, View rootView) {
        if (fragment == null || rootView == null) {
            return;
        }
        ExpressiveMyPlaylistsController prev = CONTROLLERS.remove(fragment);
        if (prev != null && prev.rootView != rootView) {
            prev.release();
        }
        CONTROLLERS.put(fragment, new ExpressiveMyPlaylistsController(rootView));
    }

    static void onResumed(Object fragment, View rootView) {
        ExpressiveMyPlaylistsController c = fragment != null ? CONTROLLERS.get(fragment) : null;
        if ((c == null || c.rootView != rootView) && rootView != null) {
            c = new ExpressiveMyPlaylistsController(rootView);
            if (fragment != null) {
                CONTROLLERS.put(fragment, c);
            }
        }
        if (c != null) {
            c.refreshChrome();
        }
    }

    private void bindViews() {
        View tb = find("toolbar");
        if (tb instanceof ViewGroup) {
            toolbar = (ViewGroup) tb;
        }
        createButton = find("createButton");
        View rv = find("recyclerView");
        if (rv instanceof RecyclerView) {
            recyclerView = (RecyclerView) rv;
        }
        placeholderView = find("placeholderView");
        View hpb = find("horizontalProgressBar");
        if (hpb instanceof ProgressBar) {
            horizontalProgressBar = (ProgressBar) hpb;
        }
        View cpb = find("contentLoadingProgressBar");
        if (cpb instanceof ProgressBar) {
            contentLoadingProgressBar = (ProgressBar) cpb;
        }
    }

    private View find(String name) {
        return ExpressiveMediaStyleKit.findView(rootView, ExpressiveMediaStyleKit.getId(context, name));
    }

    private void applyExpressiveStyle() {
        clearEdgeInsetsListeners();

        if (horizontalProgressBar != null) {
            ExpressiveMediaStyleKit.tintHorizontalProgressBar(
                    horizontalProgressBar,
                    MaterialYouColorEngine.getPrimaryAccent(),
                    MaterialYouColorEngine.withAlpha(MaterialYouColorEngine.getOutlineVariant(), 0x44)
            );
        }
        if (contentLoadingProgressBar != null) {
            contentLoadingProgressBar.setIndeterminateTintList(
                    ColorStateList.valueOf(MaterialYouColorEngine.getPrimaryAccent()));
        }
        if (placeholderView != null) {
            placeholderView.setBackgroundColor(Color.TRANSPARENT);
        }

        buildHeroHeader();
        hideNativeCreateButton();
        setupToolbarAndBlurZOrder();
        setupRecyclerView();
        updateTopInsetsLayout();
        syncHeroThemeAndState();
        styleToolbar();

        if (toolbar != null) {
            toolbar.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    syncToolbarTitleAndState();
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
            ExpressiveMediaStyleKit.attachToolbarChromeAutoRefresh(toolbar, () -> {
                styleToolbar();
                syncToolbarTitleAndState();
            });
            toolbar.post(() -> {
                updateTopInsetsLayout();
                styleToolbar();
                syncToolbarTitleAndState();
            });
        }

        if (preDrawListener == null) {
            preDrawListener = () -> {
                syncCreateButtonVisibility();
                syncToolbarTitleTextIfChanged();
                syncScrollCollapseFromRecycler();
                return true;
            };
            rootView.getViewTreeObserver().addOnPreDrawListener(preDrawListener);
        }

        applyScrollCollapse(0f);
        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
        rootView.post(() -> rootView.requestApplyInsets());
    }

    private void refreshChrome() {
        lastAppliedGlowInsetPx = -1;
        clearEdgeInsetsListeners();
        updateTopInsetsLayout();
        syncHeroThemeAndState();
        styleToolbar();
        syncToolbarTitleAndState();
        applyScrollCollapse(lastCollapseFraction);
        if (recyclerView != null) {
            for (int i = 0; i < recyclerView.getChildCount(); i++) {
                stylePlaylistOrFolderRow(recyclerView.getChildAt(i));
            }
        }
        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    private void release() {
        unregisterCountObserver();
        if (preDrawListener != null) {
            ViewTreeObserver vto = rootView.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
            }
            preDrawListener = null;
        }
        if (topBlurView != null) {
            topBlurView.release();
            detachFromParent(topBlurView);
            topBlurView = null;
        }
    }

    private int resolveActionBarSizePx() {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
            int size = TypedValue.complexToDimensionPixelSize(tv.data, context.getResources().getDisplayMetrics());
            if (size > 0) {
                return size;
            }
        }
        return dp(56f);
    }

    /**
     * Clears {@code dev.chrisbanes.insetter} listeners installed by both the parent fragment ({@code rootView})
     * and {@code MyPlaylistsView.onViewCreated} ({@code Lx2k.b(toolbar)}), preventing double status-bar insets.
     */
    private void clearEdgeInsetsListeners() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, null);
        resetTopMarginAndPadding(rootView);

        if (toolbar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(toolbar, null);
            toolbar.setOnApplyWindowInsetsListener(null);
            resetTopMarginOnly(toolbar);
        }

        rootView.setOnApplyWindowInsetsListener((v, insets) -> {
            resetTopMarginAndPadding(v);
            if (toolbar != null) {
                resetTopMarginOnly(toolbar);
            }
            int resolved = insets.getInsets(WindowInsets.Type.statusBars()).top;
            if (resolved <= 0) {
                resolved = Math.round(ExpressiveMediaStyleKit.resolveStatusBarInsetPx(v, density));
            }
            if (resolved > 0 && resolved != statusBarInsetPx) {
                statusBarInsetPx = resolved;
                updateTopInsetsLayout();
            }
            return insets;
        });
    }

    private static void resetTopMarginAndPadding(View v) {
        if (v == null) {
            return;
        }
        resetTopMarginOnly(v);
        if (v.getPaddingTop() != 0) {
            v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
        }
    }

    private static void resetTopMarginOnly(View v) {
        if (v == null) {
            return;
        }
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.topMargin != 0) {
                mlp.topMargin = 0;
                v.setLayoutParams(mlp);
            }
        }
    }

    private void buildHeroHeader() {
        if (heroHeaderContainer != null) {
            return;
        }
        heroHeaderContainer = new ExpressivePlaylistsHeaderContainer(context);
        heroHeaderContainer.setPaddingRelative(dp(16f), dp(6f), dp(16f), dp(10f));
        heroHeaderContainer.setClipChildren(false);
        heroHeaderContainer.setClipToPadding(false);

        heroCard = new LinearLayout(context);
        heroCard.setOrientation(LinearLayout.HORIZONTAL);
        heroCard.setGravity(Gravity.CENTER_VERTICAL);
        heroCard.setPaddingRelative(dp(18f), dp(16f), dp(16f), dp(16f));
        heroCard.setClipChildren(false);
        heroCard.setClipToPadding(false);

        // Left: M3E Polar-Shape Playlists badge
        heroBadgeView = new ImageView(context);
        Drawable playlistsIcon = ExpressiveCollectionChrome.loadMutatedDrawable(context, "ic_playlists");
        if (playlistsIcon == null) {
            playlistsIcon = ExpressiveCollectionChrome.loadMutatedDrawable(context, "ic_add");
        }
        if (playlistsIcon != null) {
            heroBadgeView.setImageDrawable(playlistsIcon);
        }
        int badgePad = dp(14f);
        heroBadgeView.setPadding(badgePad, badgePad, badgePad, badgePad);
        heroBadgeView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        heroCard.addView(heroBadgeView, new LinearLayout.LayoutParams(dp(52f), dp(52f)));

        // Center: Title + live count
        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(LinearLayout.VERTICAL);

        heroTitleView = new TextView(context);
        heroTitleView.setText(playlistsLabel);
        heroTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        heroTitleView.setTypeface(ExpressiveCollectionChrome.typeface(750));
        heroTitleView.setLetterSpacing(-0.02f);
        heroTitleView.setSingleLine(true);
        heroTitleView.setEllipsize(TextUtils.TruncateAt.END);
        heroTitleView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        titleCol.addView(heroTitleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        itemCountView = new TextView(context);
        itemCountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        itemCountView.setTypeface(ExpressiveCollectionChrome.typeface(600));
        itemCountView.setSingleLine(true);
        itemCountView.setVisibility(View.GONE);
        itemCountView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        countLp.topMargin = dp(2f);
        titleCol.addView(itemCountView, countLp);

        LinearLayout.LayoutParams titleColLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleColLp.setMarginStart(dp(14f));
        heroCard.addView(titleCol, titleColLp);

        // Right: Compact 42dp round Create (+) action button
        createActionButton = new ImageView(context);
        Drawable addIcon = ExpressiveCollectionChrome.loadMutatedDrawable(context, "ic_add");
        if (addIcon != null) {
            createActionButton.setImageDrawable(addIcon);
        }
        int btnPad = dp(10f);
        createActionButton.setPadding(btnPad, btnPad, btnPad, btnPad);
        createActionButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        createActionButton.setClickable(true);
        createActionButton.setFocusable(true);
        CharSequence createDesc = null;
        if (createButton != null) {
            View textView = ExpressiveMediaStyleKit.findView(
                    createButton, ExpressiveMediaStyleKit.getId(context, "text"));
            if (textView instanceof TextView) {
                createDesc = ((TextView) textView).getText();
            }
        }
        createActionButton.setContentDescription(
                createDesc != null && createDesc.length() > 0 ? createDesc : playlistsLabel);
        ExpressiveMediaStyleKit.attachSpringPressEffect(createActionButton);
        createActionButton.setOnClickListener(v -> {
            if (createButton != null) {
                createButton.performClick();
            }
        });
        LinearLayout.LayoutParams createBtnLp = new LinearLayout.LayoutParams(dp(42f), dp(42f));
        createBtnLp.setMarginStart(dp(10f));
        heroCard.addView(createActionButton, createBtnLp);

        heroHeaderContainer.addView(heroCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        heroHeaderContainer.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
            int h = b - t;
            if (h > 0 && h != lastHeroMeasuredHeight) {
                lastHeroMeasuredHeight = h;
                updateScrollAndPlaceholderInsets();
            }
        });
    }

    private void hideNativeCreateButton() {
        if (createButton == null) {
            return;
        }
        if (hiddenCreateHost == null) {
            hiddenCreateHost = new FrameLayout(context);
            hiddenCreateHost.setAlpha(0f);
            hiddenCreateHost.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        if (createButton.getParent() != hiddenCreateHost) {
            detachFromParent(createButton);
            hiddenCreateHost.addView(createButton, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }
    }

    private void setupToolbarAndBlurZOrder() {
        if (!(rootView instanceof ViewGroup) || toolbar == null) {
            return;
        }
        ViewGroup rootGroup = (ViewGroup) rootView;

        if (fallbackScrimView == null) {
            fallbackScrimView = new View(context);
            fallbackScrimView.setClickable(false);
            fallbackScrimView.setFocusable(false);
            fallbackScrimView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            fallbackScrimView.setVisibility(View.GONE);
        }
        if (topBlurView == null) {
            topBlurView = new PlaylistsTopBlurView(context);
        }

        int initH = actionBarPx + statusBarInsetPx;
        int blurH = initH + dp(24f);

        // Re-constrain RecyclerView to fill parent from y = 0 so rows scroll under toolbar & status bar
        if (recyclerView != null) {
            detachFromParent(recyclerView);
            ViewGroup.MarginLayoutParams rvLp = createConstraintLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, true);
            rvLp.topMargin = 0;
            rootGroup.addView(recyclerView, 0, rvLp);
        }

        // Exact Z-order: recyclerView -> heroHeaderContainer -> fallbackScrimView -> topBlurView -> toolbar -> placeholder/progress -> hiddenCreateHost
        int insertIdx = recyclerView != null ? rootGroup.indexOfChild(recyclerView) + 1 : 0;

        if (heroHeaderContainer != null) {
            detachFromParent(heroHeaderContainer);
            ViewGroup.MarginLayoutParams heroLp = createConstraintLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, false);
            heroLp.topMargin = initH;
            rootGroup.addView(heroHeaderContainer, insertIdx++, heroLp);
        }

        detachFromParent(fallbackScrimView);
        detachFromParent(topBlurView);
        detachFromParent(toolbar);

        rootGroup.addView(fallbackScrimView, insertIdx++,
                createConstraintLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, blurH, false));
        rootGroup.addView(topBlurView, insertIdx++,
                createConstraintLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, blurH, false));
        rootGroup.addView(toolbar, insertIdx++,
                createConstraintLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initH, false));

        if (placeholderView != null) {
            placeholderView.bringToFront();
        }
        if (horizontalProgressBar != null) {
            horizontalProgressBar.bringToFront();
        }
        if (contentLoadingProgressBar != null) {
            contentLoadingProgressBar.bringToFront();
        }
        if (hiddenCreateHost != null) {
            detachFromParent(hiddenCreateHost);
            rootGroup.addView(hiddenCreateHost, createConstraintLayoutParams(0, 0, false));
        }

        topBlurView.attach(rootGroup, fallbackScrimView);
    }

    private void updateTopInsetsLayout() {
        int resolvedInset = Math.round(ExpressiveMediaStyleKit.resolveStatusBarInsetPx(rootView, density));
        if (resolvedInset > 0) {
            statusBarInsetPx = resolvedInset;
        }
        if (statusBarInsetPx != lastAppliedGlowInsetPx || rootView.getBackground() == null) {
            lastAppliedGlowInsetPx = statusBarInsetPx;
            rootView.setBackground(
                    ExpressiveCollectionChrome.createTopGlowBackground(statusBarInsetPx + dp(180f)));
        }

        int toolbarTotalH = actionBarPx + statusBarInsetPx;
        if (toolbar != null) {
            resetTopMarginOnly(toolbar);
            ViewGroup.LayoutParams tlp = toolbar.getLayoutParams();
            if (tlp != null && tlp.height != toolbarTotalH) {
                tlp.height = toolbarTotalH;
                toolbar.setLayoutParams(tlp);
            }
            // Toolbar.onLayout uses getMinimumHeight() as alignmentHeight for nav & menu icons;
            // keeping it at actionBarPx (not actionBarPx + statusBarInsetPx) prevents bottom clipping.
            if (toolbar.getMinimumHeight() != actionBarPx) {
                toolbar.setMinimumHeight(actionBarPx);
            }
            int padSide = dp(12f);
            if (toolbar.getPaddingStart() != padSide
                    || toolbar.getPaddingTop() != statusBarInsetPx
                    || toolbar.getPaddingEnd() != padSide
                    || toolbar.getPaddingBottom() != 0) {
                toolbar.setPaddingRelative(padSide, statusBarInsetPx, padSide, 0);
            }
        }

        if (heroHeaderContainer != null && heroHeaderContainer.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams hlp = (ViewGroup.MarginLayoutParams) heroHeaderContainer.getLayoutParams();
            if (hlp.topMargin != toolbarTotalH) {
                hlp.topMargin = toolbarTotalH;
                heroHeaderContainer.setLayoutParams(hlp);
            }
        }

        int blurTotalH = toolbarTotalH + dp(24f);
        syncFixedTopBarHeight(fallbackScrimView, blurTotalH);
        syncFixedTopBarHeight(topBlurView, blurTotalH);
        updateScrollAndPlaceholderInsets();
    }

    private static void syncFixedTopBarHeight(View v, int targetH) {
        if (v == null) {
            return;
        }
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp != null && lp.height != targetH) {
            lp.height = targetH;
            v.setLayoutParams(lp);
        }
    }

    private int measureHeroHeightPx() {
        if (heroHeaderContainer == null) {
            return dp(96f);
        }
        int measured = heroHeaderContainer.getHeight();
        if (measured > 0) {
            return measured;
        }
        int availW = rootView.getWidth() > 0
                ? rootView.getWidth()
                : context.getResources().getDisplayMetrics().widthPixels;
        heroHeaderContainer.measure(
                View.MeasureSpec.makeMeasureSpec(availW, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        int h = heroHeaderContainer.getMeasuredHeight();
        return h > 0 ? h : dp(96f);
    }

    private void updateScrollAndPlaceholderInsets() {
        int toolbarTotalH = actionBarPx + statusBarInsetPx;
        int heroH = measureHeroHeightPx();

        if (recyclerView != null) {
            int padTop = toolbarTotalH + heroH + dp(4f);
            int padBottom = Math.max(recyclerView.getPaddingBottom(), dp(16f));
            if (recyclerView.getPaddingTop() != padTop || recyclerView.getPaddingBottom() != padBottom) {
                boolean atTop = scrollOffsetPx == 0 && !recyclerView.canScrollVertically(-1);
                recyclerView.setPaddingRelative(
                        recyclerView.getPaddingStart(),
                        padTop,
                        recyclerView.getPaddingEnd(),
                        padBottom
                );
                if (atTop) {
                    recyclerView.post(() -> {
                        if (recyclerView != null && scrollOffsetPx == 0 && !recyclerView.canScrollVertically(-1)) {
                            View first = recyclerView.getChildAt(0);
                            if (first != null && recyclerView.getChildAdapterPosition(first) == 0
                                    && first.getTop() < recyclerView.getPaddingTop()) {
                                recyclerView.scrollBy(0, first.getTop() - recyclerView.getPaddingTop());
                            }
                        }
                    });
                }
            }
        }

        if (placeholderView != null && placeholderView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams plp = (ViewGroup.MarginLayoutParams) placeholderView.getLayoutParams();
            if (plp.topMargin != heroH) {
                plp.topMargin = heroH;
                placeholderView.setLayoutParams(plp);
            }
        }
    }

    private void syncHeroThemeAndState() {
        boolean light = MaterialYouColorEngine.isLightMode();
        int primaryContainer = MaterialYouColorEngine.getPrimaryContainer();
        int primaryAccent = MaterialYouColorEngine.getPrimaryAccent();
        int onPrimary = MaterialYouColorEngine.getOnPrimary();
        int onPrimaryContainer = MaterialYouColorEngine.getOnPrimaryContainer();
        int surfaceContainerHigh = MaterialYouColorEngine.getSurfaceContainerHigh();
        int surfaceContainer = MaterialYouColorEngine.getSurfaceContainer();

        if (heroCard != null) {
            int gradStart = light
                    ? primaryContainer
                    : MaterialYouColorEngine.blendRgb(primaryContainer, surfaceContainerHigh, 0.16f);
            int gradEnd = light
                    ? MaterialYouColorEngine.blendRgb(primaryContainer, primaryAccent, 0.14f)
                    : MaterialYouColorEngine.blendRgb(primaryContainer, surfaceContainer, 0.42f);
            heroCard.setBackground(ExpressiveCollectionChrome.createExpressiveCardDrawable(
                    gradStart,
                    gradEnd,
                    dpf(28f),
                    ExpressiveCoverShapes.SHAPE_SOFT_BURST,
                    primaryAccent,
                    light ? 24 : 20,
                    false,
                    density
            ));
        }

        if (heroBadgeView != null) {
            heroBadgeView.setBackground(ExpressiveCollectionChrome.createShapeBadgeDrawable(
                    ExpressiveCoverShapes.SHAPE_CLOVER_4, primaryAccent));
            heroBadgeView.setImageTintList(ColorStateList.valueOf(onPrimary));
            heroBadgeView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        if (heroTitleView != null) {
            heroTitleView.setTextColor(onPrimaryContainer);
        }
        if (itemCountView != null) {
            itemCountView.setTextColor(MaterialYouColorEngine.withAlpha(onPrimaryContainer, 0xCC));
        }

        if (createActionButton != null) {
            GradientDrawable oval = new GradientDrawable();
            oval.setShape(GradientDrawable.OVAL);
            oval.setColor(primaryAccent);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(0xFFFFFFFF);
            createActionButton.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(onPrimary, 0x2A)),
                    oval,
                    mask
            ));
            createActionButton.setImageTintList(ColorStateList.valueOf(onPrimary));
            createActionButton.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }

        syncCreateButtonVisibility();
        updateItemCountText();
    }

    private void syncCreateButtonVisibility() {
        if (createActionButton == null) {
            return;
        }
        boolean visible = createButton != null && createButton.getVisibility() == View.VISIBLE;
        if (visible != lastCreateVisible || (createActionButton.getVisibility() == View.VISIBLE) != visible) {
            lastCreateVisible = visible;
            createActionButton.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void styleToolbar() {
        if (toolbar == null) {
            return;
        }
        ExpressiveCollectionChrome.styleExpressiveToolbar(toolbar, density, 18f, false);
        toolbar.setBackgroundColor(Color.TRANSPARENT);
        toolbar.setElevation(0f);
        toolbar.setOutlineProvider(null);

        toolbarTitleView = findToolbarTitleView();
        applyScrollCollapse(lastCollapseFraction);
    }

    private TextView findToolbarTitleView() {
        if (toolbar == null) {
            return null;
        }
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof TextView) {
                return (TextView) child;
            }
        }
        return null;
    }

    private void syncToolbarTitleAndState() {
        TextView found = findToolbarTitleView();
        if (found != null && found != toolbarTitleView) {
            styleToolbar();
        } else {
            toolbarTitleView = found;
        }
        syncToolbarTitleTextIfChanged();
        applyScrollCollapse(lastCollapseFraction);
    }

    private void syncToolbarTitleTextIfChanged() {
        if (toolbarTitleView == null) {
            toolbarTitleView = findToolbarTitleView();
            if (toolbarTitleView == null) {
                return;
            }
            styleToolbar();
        }
        CharSequence title = toolbarTitleView.getText();
        if (title != null && title.length() > 0 && !TextUtils.equals(lastSyncedTitle, title)) {
            lastSyncedTitle = title;
            if (heroTitleView != null) {
                heroTitleView.setText(title);
            }
        }
    }

    private void setupRecyclerView() {
        if (recyclerView == null) {
            return;
        }
        recyclerView.setBackgroundColor(Color.TRANSPARENT);
        recyclerView.setClipToPadding(false);

        recyclerView.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(View child) {
                if (child != null) {
                    observeItemCount();
                    stylePlaylistOrFolderRow(child);
                }
            }

            @Override
            public void onChildViewDetachedFromWindow(View child) {
            }
        });
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                syncScrollCollapseFromRecycler();
            }
        });

        for (int i = 0; i < recyclerView.getChildCount(); i++) {
            stylePlaylistOrFolderRow(recyclerView.getChildAt(i));
        }
        observeItemCount();
        syncScrollCollapseFromRecycler();
    }

    private int computeRecyclerScrollOffsetPx() {
        if (recyclerView == null) {
            return 0;
        }
        int childCount = recyclerView.getChildCount();
        if (childCount == 0) {
            return 0;
        }
        if (!recyclerView.canScrollVertically(-1)) {
            for (int i = 0; i < childCount; i++) {
                View child = recyclerView.getChildAt(i);
                if (child != null && recyclerView.getChildAdapterPosition(child) == 0) {
                    return Math.max(0, recyclerView.getPaddingTop() - child.getTop());
                }
            }
            return 0;
        }
        boolean sawValidPos = false;
        for (int i = 0; i < childCount; i++) {
            View child = recyclerView.getChildAt(i);
            if (child == null) {
                continue;
            }
            int pos = recyclerView.getChildAdapterPosition(child);
            if (pos == 0) {
                return Math.max(0, recyclerView.getPaddingTop() - child.getTop());
            }
            if (pos > 0) {
                sawValidPos = true;
            }
        }
        if (sawValidPos) {
            return Math.max(scrollOffsetPx, measureHeroHeightPx() + actionBarPx + statusBarInsetPx);
        }
        return scrollOffsetPx;
    }

    private void syncScrollCollapseFromRecycler() {
        int nextOffset = computeRecyclerScrollOffsetPx();
        int heroH = measureHeroHeightPx();
        int heroSpan = Math.max(1, heroH);
        float nextCollapse = clamp01(nextOffset / (float) heroSpan);
        if (nextOffset != scrollOffsetPx || Math.abs(nextCollapse - lastCollapseFraction) > 0.001f) {
            scrollOffsetPx = nextOffset;
            applyScrollCollapse(nextCollapse);
        }
    }

    private void applyScrollCollapse(float collapse) {
        lastCollapseFraction = clamp01(collapse);

        if (heroHeaderContainer != null) {
            int heroH = measureHeroHeightPx();
            float maxShift = heroH + actionBarPx + statusBarInsetPx;
            heroHeaderContainer.setTranslationY(-Math.min(scrollOffsetPx * 1.12f, maxShift));
            if (heroHeaderContainer.getWidth() > 0) {
                heroHeaderContainer.setPivotX(heroHeaderContainer.getWidth() * 0.5f);
            }
            heroHeaderContainer.setPivotY(0f);
            float scale = 1f - 0.08f * smoothstep(0.05f, 0.90f, lastCollapseFraction);
            heroHeaderContainer.setScaleX(scale);
            heroHeaderContainer.setScaleY(scale);

            float heroAlpha = 1f - smoothstep(0.45f, 0.95f, lastCollapseFraction);
            heroHeaderContainer.setAlpha(heroAlpha);
            heroHeaderContainer.setVisibility(heroAlpha <= 0.01f ? View.INVISIBLE : View.VISIBLE);
            if (createActionButton != null) {
                createActionButton.setClickable(heroAlpha > 0.25f);
            }
        }

        if (toolbarTitleView != null) {
            if (lastCollapseFraction <= 0.48f) {
                toolbarTitleView.setAlpha(0f);
                toolbarTitleView.setVisibility(View.INVISIBLE);
            } else {
                float tf = smoothstep(0.48f, 0.88f, lastCollapseFraction);
                toolbarTitleView.setVisibility(View.VISIBLE);
                toolbarTitleView.setAlpha(tf);
                toolbarTitleView.setTranslationY((1f - tf) * dpf(6f));
            }
        }

        float bgFrac = smoothstep(0.02f, 0.42f, lastCollapseFraction);
        boolean useBlur = topBlurView != null && isToolbarBlurActive();
        int surfaceBase = MaterialYouColorEngine.getSurfaceBase();
        if (topBlurView != null) {
            topBlurView.updateAppearance(useBlur ? bgFrac : 0f, surfaceBase);
            if (useBlur && bgFrac > 0.01f) {
                topBlurView.invalidate();
            }
        }
        updateFallbackScrimAppearance(useBlur ? 0f : bgFrac, surfaceBase);
    }

    private void updateFallbackScrimAppearance(float alphaFrac, int surfaceBase) {
        if (fallbackScrimView == null) {
            return;
        }
        float clamped = clamp01(alphaFrac);
        if (clamped <= 0.01f) {
            if (fallbackScrimView.getVisibility() != View.GONE) {
                fallbackScrimView.setVisibility(View.GONE);
            }
            return;
        }
        if (fallbackScrimDrawable == null || lastFallbackScrimColor != surfaceBase) {
            lastFallbackScrimColor = surfaceBase;
            int[] colors = new int[]{
                    surfaceBase,
                    surfaceBase,
                    MaterialYouColorEngine.withAlpha(surfaceBase, 0xCC),
                    MaterialYouColorEngine.withAlpha(surfaceBase, 0x00)
            };
            fallbackScrimDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
            fallbackScrimView.setBackground(fallbackScrimDrawable);
        }
        if (fallbackScrimView.getVisibility() != View.VISIBLE) {
            fallbackScrimView.setVisibility(View.VISIBLE);
        }
        fallbackScrimView.setAlpha(clamped);
    }

    private static boolean isToolbarBlurActive() {
        return ExpressiveBlurKit.isHardwareBlurSupported()
                && MaterialYouConfig.isExpressiveBlurEnabled()
                && !MaterialYouColorEngine.isEffectiveAmoledBlack();
    }

    private void observeItemCount() {
        if (recyclerView == null) {
            return;
        }
        RecyclerView.Adapter<?> current = recyclerView.getAdapter();
        if (current == observedAdapter) {
            updateItemCountText();
            return;
        }
        unregisterCountObserver();
        observedAdapter = current;
        if (current != null) {
            countObserver = new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    updateItemCountText();
                }

                @Override
                public void onItemRangeInserted(int positionStart, int itemCount) {
                    updateItemCountText();
                }

                @Override
                public void onItemRangeRemoved(int positionStart, int itemCount) {
                    updateItemCountText();
                }
            };
            try {
                current.registerAdapterDataObserver(countObserver);
            } catch (Throwable ignored) {
                countObserver = null;
            }
        }
        updateItemCountText();
    }

    private void unregisterCountObserver() {
        if (observedAdapter != null && countObserver != null) {
            try {
                observedAdapter.unregisterAdapterDataObserver(countObserver);
            } catch (Throwable ignored) {
            }
        }
        observedAdapter = null;
        countObserver = null;
    }

    private void updateItemCountText() {
        if (itemCountView == null) {
            return;
        }
        if (rootView.isInLayout()) {
            itemCountView.post(this::updateItemCountText);
            return;
        }
        int count = observedAdapter != null ? observedAdapter.getItemCount() : 0;
        if (count > 0) {
            String next = count + " " + playlistsLabel;
            if (!TextUtils.equals(itemCountView.getText(), next)) {
                itemCountView.setText(next);
            }
            if (itemCountView.getVisibility() != View.VISIBLE) {
                itemCountView.setVisibility(View.VISIBLE);
                itemCountView.requestLayout();
            }
        } else if (itemCountView.getVisibility() != View.GONE) {
            itemCountView.setVisibility(View.GONE);
        }
    }

    private ViewGroup.MarginLayoutParams createConstraintLayoutParams(
            int width,
            int height,
            boolean matchBottom
    ) {
        try {
            Class<?> clpClass = Class.forName("androidx.constraintlayout.widget.ConstraintLayout$LayoutParams");
            Constructor<?> ctor = clpClass.getConstructor(int.class, int.class);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) ctor.newInstance(width, height);
            setIntField(clpClass, lp, "topToTop", 0);
            setIntField(clpClass, lp, "topToBottom", -1);
            setIntField(clpClass, lp, "startToStart", 0);
            setIntField(clpClass, lp, "endToEnd", 0);
            setIntField(clpClass, lp, "bottomToBottom", matchBottom ? 0 : -1);
            return lp;
        } catch (Throwable ignored) {
            return new ViewGroup.MarginLayoutParams(width, height);
        }
    }

    private static void setIntField(Class<?> cls, Object target, String fieldName, int value) {
        try {
            Field f = cls.getField(fieldName);
            f.setInt(target, value);
        } catch (Throwable ignored) {
        }
    }

    private void stylePlaylistOrFolderRow(View child) {
        if (child == null) {
            return;
        }
        View art = ExpressiveMediaStyleKit.findView(child, idArtwork);
        View title = ExpressiveMediaStyleKit.findView(child, idTitle);
        if (art == null || title == null) {
            return;
        }

        View itemsInfo = ExpressiveMediaStyleKit.findView(child, idItemsInfo);
        View subtitle = ExpressiveMediaStyleKit.findView(child, idSubtitle);
        View thirdRow = ExpressiveMediaStyleKit.findView(child, idThirdRow);
        View options = ExpressiveMediaStyleKit.findView(child, idOptions);

        boolean isFolder = !art.getClass().getName().contains("ShapeableImageView")
                && (itemsInfo == null || subtitle != null);

        ViewGroup.LayoutParams lp = child.getLayoutParams();
        int targetH = dp(88f);
        if (lp != null && lp.height > 0 && lp.height < targetH) {
            lp.height = targetH;
            child.setLayoutParams(lp);
        }

        int surfaceContainerHigh = MaterialYouColorEngine.getSurfaceContainerHigh();
        int primaryAccent = MaterialYouColorEngine.getPrimaryAccent();
        int onSurface = MaterialYouColorEngine.getOnSurface();
        int onSurfaceVariant = MaterialYouColorEngine.getOnSurfaceVariant();

        Integer prevAccent = STYLED_ROW_ACCENTS.get(child);
        if (prevAccent == null || prevAccent != primaryAccent) {
            STYLED_ROW_ACCENTS.put(child, primaryAccent);
            if (child.getBackground() != null) {
                child.setBackground(null);
            }
            GradientDrawable rippleMask = new GradientDrawable();
            rippleMask.setShape(GradientDrawable.RECTANGLE);
            rippleMask.setCornerRadius(dpf(16f));
            rippleMask.setColor(0xFFFFFFFF);
            RippleDrawable ripple = new RippleDrawable(
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(primaryAccent, 0x26)),
                    null,
                    rippleMask
            );
            child.setForeground(new InsetDrawable(ripple, dp(8f), dp(2f), dp(8f), dp(2f)));
        }

        if (isFolder) {
            if (!Boolean.TRUE.equals(ROUNDED_FOLDER_ARTWORK.get(art))) {
                ROUNDED_FOLDER_ARTWORK.put(art, Boolean.TRUE);
                final float cornerPx = dpf(16f);
                art.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        int w = view.getWidth();
                        int h = view.getHeight();
                        if (w > 0 && h > 0) {
                            outline.setRoundRect(0, 0, w, h, cornerPx);
                        }
                    }
                });
                art.setClipToOutline(true);
            }
        } else {
            if (MaterialYouConfig.isExpressiveCoverShapesEnabled()) {
                ExpressiveCoverShapeViews.attachCollectionCover(art, child, idTitle, density);
            } else {
                ExpressiveMediaStyleKit.setShapeableImageCornerRadius(art, dpf(16f));
                GradientDrawable artBg = new GradientDrawable();
                artBg.setShape(GradientDrawable.RECTANGLE);
                artBg.setCornerRadius(dpf(16f));
                artBg.setColor(surfaceContainerHigh);
                art.setBackground(artBg);
            }
            art.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }

        if (title instanceof TextView) {
            TextView tv = (TextView) title;
            tv.setTextColor(onSurface);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            tv.setTypeface(ExpressiveCollectionChrome.typeface(680));
            tv.setLetterSpacing(-0.015f);
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        styleSecondaryText(itemsInfo, onSurfaceVariant);
        styleSecondaryText(subtitle, onSurfaceVariant);
        styleSecondaryText(thirdRow, onSurfaceVariant);

        if (options instanceof ImageView) {
            ((ImageView) options).setImageTintList(
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(onSurfaceVariant, 0xCC)));
            options.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
    }

    private static void styleSecondaryText(View view, int color) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(color);
            view.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3f - 2f * t);
    }

    private static void detachFromParent(View v) {
        if (v != null && v.getParent() instanceof ViewGroup) {
            ((ViewGroup) v.getParent()).removeView(v);
        }
    }

    private int dp(float val) {
        return ExpressiveMediaStyleKit.dp(density, val);
    }

    private float dpf(float val) {
        return ExpressiveMediaStyleKit.dpf(density, val);
    }

    /**
     * Full-bleed top-down progressive blur backdrop covering the status bar, toolbar, and a
     * 24dp feather zone below the toolbar so the Playlists hero sheet and rows blur smoothly
     * as they scroll under the top bar.
     */
    private static final class PlaylistsTopBlurView extends View {

        private static final float[] TIER_RADII_DP = new float[]{4f, 12f, 24f, 42f};
        private static final float[] TIER_STARTS = new float[]{0.00f, 0.24f, 0.50f, 0.74f};

        private final ExpressiveBlurKit.MultiTierProgressiveBlurRenderer renderer =
                new ExpressiveBlurKit.MultiTierProgressiveBlurRenderer("myPlaylistsTopBlur");
        private final float density;

        private ViewGroup backdropRoot;
        private View skippedSibling;
        private float blurFraction = 0f;
        private int tintBaseColor;
        private boolean lastLightMode;
        private long lastCapturedStateHash = 0L;
        private boolean hasCapturedState = false;
        private boolean listenersAttached = false;

        private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            try {
                if (!isAttachedToWindow() || backdropRoot == null) {
                    return true;
                }
                if (blurFraction <= 0.01f || getVisibility() != VISIBLE) {
                    hasCapturedState = false;
                    return true;
                }
                if (!MaterialYouConfig.isExpressiveBlurEnabled()
                        || MaterialYouColorEngine.isEffectiveAmoledBlack()) {
                    return true;
                }
                long stateHash = computeBackdropStateHash();
                if (!hasCapturedState || stateHash != lastCapturedStateHash) {
                    invalidate();
                }
            } catch (Throwable ignored) {
            }
            return true;
        };

        private final ViewTreeObserver.OnScrollChangedListener scrollListener = () -> {
            try {
                if (isAttachedToWindow() && blurFraction > 0.01f && getVisibility() == VISIBLE) {
                    hasCapturedState = false;
                    invalidate();
                }
            } catch (Throwable ignored) {
            }
        };

        PlaylistsTopBlurView(Context context) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            this.tintBaseColor = MaterialYouColorEngine.getSurfaceBase();
            this.lastLightMode = MaterialYouColorEngine.isLightMode(context);
            setWillNotDraw(false);
            setForceDarkAllowed(false);
            setClickable(false);
            setFocusable(false);
            setFocusableInTouchMode(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            setVisibility(GONE);
        }

        void attach(ViewGroup root, View fallbackScrim) {
            detachListeners();
            this.backdropRoot = root;
            this.skippedSibling = fallbackScrim;
            configureRenderer();
            if (isAttachedToWindow()) {
                attachListeners();
            }
            syncVisibility();
        }

        void updateAppearance(float fraction, int tintColor) {
            float clamped = clamp01(fraction);
            boolean lightMode = MaterialYouColorEngine.isLightMode(getContext());
            boolean changed = Math.abs(this.blurFraction - clamped) > 0.008f
                    || this.tintBaseColor != tintColor
                    || this.lastLightMode != lightMode;
            this.blurFraction = clamped;
            this.tintBaseColor = tintColor;
            if (changed) {
                hasCapturedState = false;
                configureRenderer();
                syncVisibility();
                invalidate();
            } else {
                syncVisibility();
            }
        }

        private void configureRenderer() {
            boolean lightMode = MaterialYouColorEngine.isLightMode(getContext());
            lastLightMode = lightMode;
            renderer.configure(
                    ExpressiveBlurKit.MultiTierProgressiveBlurRenderer.DIR_TOP_DOWN,
                    0.02f,
                    TIER_RADII_DP,
                    TIER_STARTS,
                    tintBaseColor,
                    0.16f,
                    (lightMode ? 0.68f : 0.56f) * blurFraction
            );
        }

        private void syncVisibility() {
            boolean show = blurFraction > 0.01f
                    && MaterialYouConfig.isExpressiveBlurEnabled()
                    && !MaterialYouColorEngine.isEffectiveAmoledBlack();
            int targetVis = show ? VISIBLE : GONE;
            if (getVisibility() != targetVis) {
                setVisibility(targetVis);
            }
        }

        private long computeBackdropStateHash() {
            long h = 17L;
            h = h * 31L + getWidth();
            h = h * 31L + getHeight();
            h = h * 31L + Float.floatToIntBits(blurFraction);
            h = h * 31L + tintBaseColor;
            if (backdropRoot == null) {
                return h;
            }
            int myIdx = backdropRoot.indexOfChild(this);
            int limit = myIdx >= 0 ? myIdx : backdropRoot.getChildCount();
            h = h * 31L + limit;
            for (int i = 0; i < limit; i++) {
                View child = backdropRoot.getChildAt(i);
                if (child == null || child == this || child == skippedSibling || child.getVisibility() != VISIBLE) {
                    continue;
                }
                h = h * 31L + child.getLeft();
                h = h * 31L + child.getTop();
                h = h * 31L + child.getWidth();
                h = h * 31L + child.getHeight();
                h = h * 31L + Math.round(child.getTranslationX());
                h = h * 31L + Math.round(child.getTranslationY());
                h = h * 31L + Float.floatToIntBits(child.getScaleX());
                h = h * 31L + Float.floatToIntBits(child.getScaleY());
                h = h * 31L + child.getScrollX();
                h = h * 31L + child.getScrollY();
                h = h * 31L + Float.floatToIntBits(child.getAlpha());
                if (child instanceof ViewGroup) {
                    ViewGroup vg = (ViewGroup) child;
                    int vgCount = vg.getChildCount();
                    int hashed = 0;
                    for (int j = 0; j < vgCount && hashed < 8; j++) {
                        View sub = vg.getChildAt(j);
                        if (sub != null && sub.getVisibility() == VISIBLE) {
                            h = h * 31L + System.identityHashCode(sub);
                            h = h * 31L + sub.getTop();
                            h = h * 31L + sub.getBottom();
                            h = h * 31L + Math.round(sub.getTranslationY());
                            hashed++;
                        }
                    }
                }
            }
            return h;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            try {
                if (canvas == null || blurFraction <= 0.01f || backdropRoot == null) {
                    return;
                }
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                if (!MaterialYouConfig.isExpressiveBlurEnabled()
                        || MaterialYouColorEngine.isEffectiveAmoledBlack()) {
                    return;
                }
                boolean lightMode = MaterialYouColorEngine.isLightMode(getContext());
                if (lightMode != lastLightMode) {
                    configureRenderer();
                }

                float bleedPx = 24f * density;
                if (renderer.canUseHardwareBlur(canvas)
                        && !ExpressiveBlurKit.CAPTURING_BACKDROP
                        && backdropRoot.isAttachedToWindow()) {
                    RecordingCanvas rc = renderer.beginBackdropCapture(w, h, bleedPx, 0.5f, tintBaseColor);
                    if (rc != null) {
                        lastCapturedStateHash = computeBackdropStateHash();
                        hasCapturedState = true;
                        int myIdx = backdropRoot.indexOfChild(this);
                        int tx = Math.round(getLeft() + getTranslationX());
                        int ty = Math.round(getTop() + getTranslationY());
                        int outerSave = rc.save();
                        rc.clipRect(-bleedPx, -bleedPx, w + bleedPx, h + bleedPx);
                        rc.translate(-tx, -ty);
                        ExpressiveBlurKit.CAPTURING_BACKDROP = true;
                        try {
                            int limit = myIdx >= 0 ? myIdx : backdropRoot.getChildCount();
                            for (int i = 0; i < limit; i++) {
                                View child = backdropRoot.getChildAt(i);
                                if (child == null
                                        || child == this
                                        || child == skippedSibling
                                        || child.getVisibility() != VISIBLE) {
                                    continue;
                                }
                                int childW = child.getWidth();
                                int childH = child.getHeight();
                                float childAlpha = child.getAlpha();
                                if (childW <= 0 || childH <= 0 || childAlpha <= 0.005f) {
                                    continue;
                                }
                                int cs = rc.save();
                                try {
                                    int childScrollX = child.getScrollX();
                                    int childScrollY = child.getScrollY();
                                    rc.translate(
                                            child.getLeft() + child.getTranslationX() - childScrollX,
                                            child.getTop() + child.getTranslationY() - childScrollY);
                                    float sx = child.getScaleX();
                                    float sy = child.getScaleY();
                                    if (Math.abs(sx - 1f) > 0.001f || Math.abs(sy - 1f) > 0.001f) {
                                        rc.scale(sx, sy, child.getPivotX() + childScrollX,
                                                child.getPivotY() + childScrollY);
                                    }
                                    if (childAlpha < 0.995f) {
                                        rc.saveLayerAlpha(
                                                childScrollX,
                                                childScrollY,
                                                childScrollX + childW,
                                                childScrollY + childH,
                                                Math.max(0, Math.min(255, Math.round(childAlpha * 255f)))
                                        );
                                    } else {
                                        rc.clipRect(childScrollX, childScrollY,
                                                childScrollX + childW, childScrollY + childH);
                                    }
                                    child.draw(rc);
                                } catch (Throwable ignored) {
                                } finally {
                                    rc.restoreToCount(cs);
                                }
                            }
                        } finally {
                            ExpressiveBlurKit.CAPTURING_BACKDROP = false;
                            rc.restoreToCount(outerSave);
                            renderer.endBackdropCapture(density);
                        }
                        if (computeBackdropStateHash() != lastCapturedStateHash) {
                            postInvalidateOnAnimation();
                        }
                    }
                }
                int layerAlpha = Math.max(0, Math.min(255, Math.round(255f * blurFraction)));
                int sc = canvas.saveLayerAlpha(0f, 0f, w, h, layerAlpha);
                try {
                    renderer.draw(canvas, w, h, bleedPx);
                } finally {
                    canvas.restoreToCount(sc);
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return false;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            return false;
        }

        private void attachListeners() {
            if (listenersAttached || backdropRoot == null) {
                return;
            }
            try {
                ViewTreeObserver vto = backdropRoot.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnPreDrawListener(preDrawListener);
                    vto.addOnScrollChangedListener(scrollListener);
                    listenersAttached = true;
                }
            } catch (Throwable ignored) {
            }
        }

        private void detachListeners() {
            if (!listenersAttached) {
                return;
            }
            try {
                if (backdropRoot != null) {
                    ViewTreeObserver vto = backdropRoot.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnPreDrawListener(preDrawListener);
                        vto.removeOnScrollChangedListener(scrollListener);
                    }
                }
            } catch (Throwable ignored) {
            }
            listenersAttached = false;
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            attachListeners();
        }

        @Override
        protected void onDetachedFromWindow() {
            detachListeners();
            renderer.release();
            super.onDetachedFromWindow();
        }

        void release() {
            detachListeners();
            renderer.release();
            backdropRoot = null;
            skippedSibling = null;
        }
    }
}
