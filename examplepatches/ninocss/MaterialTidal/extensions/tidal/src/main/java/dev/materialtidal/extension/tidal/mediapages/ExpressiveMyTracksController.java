package dev.materialtidal.extension.tidal.mediapages;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit.ExpressivePalette;
import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Coordinates the Material 3 Expressive redesign of TIDAL's My Collection subpages:
 * {@code FavoriteTracksFragment} (Tracks / Likes), {@code MyAlbumsView}, and {@code MyArtistsView}.
 */
final class ExpressiveMyTracksController {

    private static final WeakHashMap<Object, ExpressiveMyTracksController> CONTROLLERS = new WeakHashMap<>();

    /**
     * Custom {@code dev.materialtidal.*} container so
     * {@link MaterialYouColorEngine}'s legacy XML background pass skips its subtree.
     */
    private static final class ExpressiveMyTracksHeaderContainer extends LinearLayout {
        ExpressiveMyTracksHeaderContainer(Context context) {
            super(context);
            setOrientation(VERTICAL);
        }
    }

    private final Context context;
    private final float density;
    private final View rootView;
    private final ExpressivePalette palette;
    private final int actionBarPx;

    private final int idIcon;
    private final int idText;
    private final int idArtwork;
    private final int idArtistName;
    private final int idOptions;

    private ViewGroup headerLayout;
    private View playButton;
    private View shuffleButton;
    private TextView downloadText;
    private View offlineSwitch;
    private View divider;
    private ViewGroup toolbarLayout;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;

    private View appBarView;
    private View collapsingView;
    private LinearLayout heroCard;
    private ImageView heroBadgeView;
    private TextView heroTitleView;
    private TextView trackCountView;
    private ImageView offlineActionButton;
    private TextView toolbarTitleView;
    private ColorDrawable toolbarFallbackBg;
    private View blurAnchorView;
    private View fallbackScrimView;
    private ExpressiveBlurKit.ExpressiveToolbarBlurView toolbarBlurView;
    private ViewTreeObserver.OnPreDrawListener scrollPreDrawListener;
    private final String tracksLabel;

    private int statusBarInsetPx;
    private int lastAppliedGlowInsetPx = -1;
    private float lastCollapseFraction;
    private int lastVerticalOffset = Integer.MIN_VALUE;
    private int lastScrollRange = -1;

    private RecyclerView.Adapter<?> observedAdapter;
    private RecyclerView.AdapterDataObserver trackCountObserver;
    private boolean headerRebuilt;
    private boolean destroyed;

    static void onMyTracksViewCreated(Object fragment, View rootView) {
        if (fragment == null || rootView == null || !MaterialYouConfig.isExpressiveMyTracksEnabled()) {
            return;
        }
        ExpressiveMyTracksController prev = CONTROLLERS.remove(fragment);
        if (prev != null) {
            prev.onDestroy();
        }
        CONTROLLERS.put(fragment, new ExpressiveMyTracksController(rootView));
    }

    static void onMyTracksDestroyView(Object fragment) {
        if (fragment == null) {
            return;
        }
        ExpressiveMyTracksController prev = CONTROLLERS.remove(fragment);
        if (prev != null) {
            prev.onDestroy();
        }
    }

    static void onMyTracksStateUpdated(Object fragment) {
        ExpressiveMyTracksController c = fragment != null ? CONTROLLERS.get(fragment) : null;
        if (c != null && !c.destroyed) {
            c.syncControls();
        }
    }

    static void onMyTracksMenuUpdated(Object fragment) {
        ExpressiveMyTracksController c = fragment != null ? CONTROLLERS.get(fragment) : null;
        if (c != null && !c.destroyed) {
            c.styleToolbar();
        }
    }

    static void styleMyAlbums(View rootView) {
        if (rootView == null || !MaterialYouConfig.isExpressiveAlbumsEnabled()) {
            return;
        }
        styleCollectionView(rootView);
    }

    static void styleMyArtists(View rootView) {
        if (rootView == null || !MaterialYouConfig.isExpressiveArtistsEnabled()) {
            return;
        }
        styleCollectionView(rootView);
    }

    /**
     * Styles recycled {@code MediaItemViewHolder} rows (used by Liked Songs / Favorite Tracks
     * and Downloaded Tracks) right after {@code ViewStub} inflation so {@code @id/listFormat}
     * {@code ShapeableImageView} covers match Playlist track rows.
     */
    static void styleBoundTrackRow(View itemView) {
        if (itemView == null
                || !MaterialYouConfig.isExpressiveMyTracksEnabled()
                || !MaterialYouConfig.isPlaylistTrackRowPolishEnabled()) {
            return;
        }
        Context ctx = itemView.getContext();
        if (ctx == null) {
            return;
        }
        int idArtwork = ExpressiveMediaStyleKit.getId(ctx, "artwork");
        View art = ExpressiveMediaStyleKit.findTrackRowArtworkView(itemView, idArtwork);
        if (!(art instanceof ImageView)) {
            return;
        }
        int idArtistName = ExpressiveMediaStyleKit.getId(ctx, "artistName");
        int idOptions = ExpressiveMediaStyleKit.getId(ctx, "options");
        float density = ctx.getResources().getDisplayMetrics().density;
        ExpressivePalette palette = ExpressiveMediaStyleKit.buildMonetPalette();
        ExpressiveMediaStyleKit.styleCleanTrackRow(itemView, palette, density, idArtwork, idArtistName, idOptions);
        MaterialYouColorEngine.adaptSubtreeForLightMode(itemView);
    }

    private static void styleCollectionView(View rootView) {
        Context ctx = rootView.getContext();
        View tb = ExpressiveMediaStyleKit.findView(rootView, ExpressiveMediaStyleKit.getId(ctx, "toolbar"));
        View rv = ExpressiveMediaStyleKit.findView(rootView, ExpressiveMediaStyleKit.getId(ctx, "recyclerView"));
        View hpb = ExpressiveMediaStyleKit.findView(rootView, ExpressiveMediaStyleKit.getId(ctx, "horizontalProgressBar"));
        View cpb = ExpressiveMediaStyleKit.findView(rootView, ExpressiveMediaStyleKit.getId(ctx, "contentLoadingProgressBar"));
        ExpressiveMediaStyleKit.styleCollectionListPage(
                rootView,
                tb instanceof ViewGroup ? (ViewGroup) tb : null,
                rv,
                hpb instanceof ProgressBar ? (ProgressBar) hpb : null,
                cpb instanceof ProgressBar ? (ProgressBar) cpb : null
        );
    }

    private ExpressiveMyTracksController(View rootView) {
        this.rootView = rootView;
        this.context = rootView.getContext();
        this.density = context.getResources().getDisplayMetrics().density;
        this.palette = ExpressiveMediaStyleKit.buildMonetPalette();
        this.actionBarPx = resolveActionBarHeightPx();
        this.tracksLabel = ExpressiveCollectionChrome.resolveString(context, "tracks", "Tracks");
        this.statusBarInsetPx = Math.round(ExpressiveMediaStyleKit.resolveStatusBarInsetPx(rootView, density));

        idIcon = ExpressiveMediaStyleKit.getId(context, "icon");
        idText = ExpressiveMediaStyleKit.getId(context, "text");
        idArtwork = ExpressiveMediaStyleKit.getId(context, "artwork");
        idArtistName = ExpressiveMediaStyleKit.getId(context, "artistName");
        idOptions = ExpressiveMediaStyleKit.getId(context, "options");

        bindViews();
        applyExpressiveStyle();
    }

    private int resolveActionBarHeightPx() {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
            int h = TypedValue.complexToDimensionPixelSize(tv.data, context.getResources().getDisplayMetrics());
            if (h > 0) {
                return h;
            }
        }
        return dp(56f);
    }

    private void bindViews() {
        View h = find("header");
        if (h instanceof ViewGroup) {
            headerLayout = (ViewGroup) h;
        }
        playButton = find("playButton");
        shuffleButton = find("shufflePlayButton");
        View dl = find("downloadText");
        if (dl instanceof TextView) {
            downloadText = (TextView) dl;
        }
        offlineSwitch = find("offlineSwitch");
        divider = find("divider");

        View tb = find("toolbarLayout");
        if (tb instanceof ViewGroup) {
            toolbarLayout = (ViewGroup) tb;
            if (tb.getParent() instanceof View) {
                collapsingView = (View) tb.getParent();
                if (collapsingView.getParent() instanceof View) {
                    appBarView = (View) collapsingView.getParent();
                }
            }
        }

        View rv = find("recyclerView");
        if (rv instanceof RecyclerView) {
            recyclerView = (RecyclerView) rv;
        }
        View pb = find("progressBar");
        if (pb instanceof ProgressBar) {
            progressBar = (ProgressBar) pb;
        }
    }

    private View find(String name) {
        return ExpressiveMediaStyleKit.findView(rootView, ExpressiveMediaStyleKit.getId(context, name));
    }

    private void applyExpressiveStyle() {
        clearRootTopInsets();

        if (collapsingView != null) {
            collapsingView.setBackgroundColor(Color.TRANSPARENT);
            collapsingView.setMinimumHeight(0);
            invokeSafe(collapsingView.getLayoutParams(), "setScrollFlags", int.class, 1);
        }
        if (appBarView != null) {
            appBarView.setBackgroundColor(Color.TRANSPARENT);
            appBarView.setElevation(0f);
            appBarView.setMinimumHeight(0);
        }
        if (progressBar != null) {
            progressBar.setIndeterminateTintList(
                    ColorStateList.valueOf(MaterialYouColorEngine.getPrimaryAccent()));
        }

        if (recyclerView != null) {
            recyclerView.setBackgroundColor(Color.TRANSPARENT);
            recyclerView.setClipToPadding(false);
            int padTop = Math.max(recyclerView.getPaddingTop(), dp(4f));
            int padBottom = Math.max(recyclerView.getPaddingBottom(), dp(16f));
            if (recyclerView.getPaddingTop() != padTop || recyclerView.getPaddingBottom() != padBottom) {
                recyclerView.setPaddingRelative(
                        recyclerView.getPaddingStart(),
                        padTop,
                        recyclerView.getPaddingEnd(),
                        padBottom
                );
            }

            recyclerView.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if (destroyed || child == null) {
                        return;
                    }
                    observeTrackCount();
                    if (MaterialYouConfig.isPlaylistTrackRowPolishEnabled()
                            && ExpressiveMediaStyleKit.findView(child, idOptions) != null) {
                        ExpressiveMediaStyleKit.styleCleanTrackRow(
                                child, palette, density, idArtwork, idArtistName, idOptions);
                    }
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                }
            });
            for (int i = 0; i < recyclerView.getChildCount(); i++) {
                View child = recyclerView.getChildAt(i);
                if (MaterialYouConfig.isPlaylistTrackRowPolishEnabled()
                        && ExpressiveMediaStyleKit.findView(child, idOptions) != null) {
                    ExpressiveMediaStyleKit.styleCleanTrackRow(
                            child, palette, density, idArtwork, idArtistName, idOptions);
                }
            }
            observeTrackCount();
        }

        rebuildHeader();
        moveToolbarToCoordinatorRoot();
        styleToolbar();
        setupToolbarBlur();
        updateTopInsetsLayout();

        if (toolbarLayout != null) {
            ExpressiveMediaStyleKit.attachToolbarChromeAutoRefresh(toolbarLayout, () -> {
                if (!destroyed) {
                    styleToolbar();
                }
            });
            toolbarLayout.post(() -> {
                if (!destroyed) {
                    styleToolbar();
                    updateTopInsetsLayout();
                    observeTrackCount();
                }
            });
        }
        syncControls();
        applyScrollCollapse(lastCollapseFraction);
        rootView.post(() -> {
            if (!destroyed) {
                rootView.requestApplyInsets();
            }
        });
    }

    /**
     * Replaces {@code Lgtj;->b(rootView)} (which adds statusBar topMargin to the root CoordinatorLayout)
     * so the screen draws edge-to-edge underneath the status bar, matching {@code PlaylistFragment}.
     */
    private void clearRootTopInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, null);
        resetRootTopMarginAndPadding(rootView);
        rootView.setOnApplyWindowInsetsListener((v, insets) -> {
            resetRootTopMarginAndPadding(v);
            int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
            if (top > 0 && top != statusBarInsetPx) {
                statusBarInsetPx = top;
                updateTopInsetsLayout();
            }
            return insets;
        });
    }

    private static void resetRootTopMarginAndPadding(View v) {
        if (v == null) {
            return;
        }
        if (v.getPaddingTop() != 0) {
            v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
        }
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams && ((ViewGroup.MarginLayoutParams) lp).topMargin != 0) {
            ((ViewGroup.MarginLayoutParams) lp).topMargin = 0;
            v.setLayoutParams(lp);
        }
    }

    /**
     * Detaches {@code toolbarLayout} from {@code InsetsCollapsingToolbarLayout} and pins it directly
     * at the top of the root {@code CoordinatorLayout}, allowing {@code AppBarLayout} and
     * {@code RecyclerView} to scroll completely underneath the toolbar and status bar.
     */
    private void moveToolbarToCoordinatorRoot() {
        if (!(rootView instanceof ViewGroup) || toolbarLayout == null) {
            return;
        }
        ViewGroup rootGroup = (ViewGroup) rootView;
        if (toolbarLayout.getParent() != rootGroup) {
            detachFromParent(toolbarLayout);
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    actionBarPx + statusBarInsetPx
            );
            rootGroup.addView(toolbarLayout, lp);
        }
    }

    private void updateTopInsetsLayout() {
        if (destroyed) {
            return;
        }
        if (lastAppliedGlowInsetPx != statusBarInsetPx) {
            lastAppliedGlowInsetPx = statusBarInsetPx;
            rootView.setBackground(ExpressiveCollectionChrome.createTopGlowBackground(
                    statusBarInsetPx + dp(180f)));
        }

        int toolbarTotalH = actionBarPx + statusBarInsetPx;
        if (toolbarLayout != null) {
            ViewGroup.LayoutParams tlp = toolbarLayout.getLayoutParams();
            if (tlp != null && tlp.height != toolbarTotalH) {
                tlp.height = toolbarTotalH;
                toolbarLayout.setLayoutParams(tlp);
            }
            if (toolbarLayout.getPaddingTop() != statusBarInsetPx) {
                toolbarLayout.setPaddingRelative(
                        dp(12f),
                        statusBarInsetPx,
                        dp(12f),
                        0
                );
            }
        }

        if (headerLayout != null && headerLayout.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams hlp = (ViewGroup.MarginLayoutParams) headerLayout.getLayoutParams();
            if (hlp.topMargin != toolbarTotalH) {
                hlp.topMargin = toolbarTotalH;
                headerLayout.setLayoutParams(hlp);
            }
        }

        syncBlurAnchorBounds();
    }

    private void rebuildHeader() {
        if (headerRebuilt || headerLayout == null) {
            return;
        }
        headerRebuilt = true;

        headerLayout.setBackgroundColor(Color.TRANSPARENT);
        ViewGroup.LayoutParams hLp = headerLayout.getLayoutParams();
        if (hLp != null) {
            hLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            hLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            if (hLp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) hLp).topMargin = actionBarPx + statusBarInsetPx;
            }
            headerLayout.setLayoutParams(hLp);
        }

        detachFromParent(playButton);
        detachFromParent(shuffleButton);
        detachFromParent(downloadText);
        detachFromParent(offlineSwitch);
        detachFromParent(divider);
        headerLayout.removeAllViews();

        if (divider != null) {
            divider.setVisibility(View.GONE);
        }
        if (downloadText != null) {
            downloadText.setVisibility(View.GONE);
        }

        ExpressiveMyTracksHeaderContainer column = new ExpressiveMyTracksHeaderContainer(context);
        column.setPaddingRelative(dp(16f), dp(6f), dp(16f), dp(10f));
        column.setClipChildren(false);
        column.setClipToPadding(false);

        // Borderless Tertiary "Tracks / Likes" Hero Card
        heroCard = new LinearLayout(context);
        heroCard.setOrientation(LinearLayout.VERTICAL);
        heroCard.setPaddingRelative(dp(18f), dp(18f), dp(18f), dp(18f));
        heroCard.setClipChildren(false);
        heroCard.setClipToPadding(false);

        LinearLayout identityRow = new LinearLayout(context);
        identityRow.setOrientation(LinearLayout.HORIZONTAL);
        identityRow.setGravity(Gravity.CENTER_VERTICAL);

        heroBadgeView = new ImageView(context);
        Drawable tracksIcon = ExpressiveCollectionChrome.loadMutatedDrawable(context, "ic_tracks");
        if (tracksIcon != null) {
            heroBadgeView.setImageDrawable(tracksIcon);
        }
        int badgePad = dp(14f);
        heroBadgeView.setPadding(badgePad, badgePad, badgePad, badgePad);
        heroBadgeView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        identityRow.addView(heroBadgeView, new LinearLayout.LayoutParams(dp(52f), dp(52f)));

        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(LinearLayout.VERTICAL);

        heroTitleView = new TextView(context);
        heroTitleView.setText(tracksLabel);
        heroTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        heroTitleView.setTypeface(ExpressiveCollectionChrome.typeface(750));
        heroTitleView.setLetterSpacing(-0.02f);
        heroTitleView.setSingleLine(true);
        heroTitleView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        titleCol.addView(heroTitleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        trackCountView = new TextView(context);
        trackCountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        trackCountView.setTypeface(ExpressiveCollectionChrome.typeface(600));
        trackCountView.setSingleLine(true);
        trackCountView.setVisibility(View.GONE);
        trackCountView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        countLp.topMargin = dp(2f);
        titleCol.addView(trackCountView, countLp);

        LinearLayout.LayoutParams titleColLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleColLp.setMarginStart(dp(14f));
        identityRow.addView(titleCol, titleColLp);

        // Compact borderless top-right Download action button inside the Hero Card
        offlineActionButton = new ImageView(context);
        Drawable dlIcon = ExpressiveCollectionChrome.loadMutatedDrawable(context, "ic_downloaded");
        if (dlIcon != null) {
            offlineActionButton.setImageDrawable(dlIcon);
        }
        int dlPad = dp(10f);
        offlineActionButton.setPadding(dlPad, dlPad, dlPad, dlPad);
        offlineActionButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        offlineActionButton.setClickable(true);
        offlineActionButton.setFocusable(true);
        CharSequence switchDesc = offlineSwitch != null ? offlineSwitch.getContentDescription() : null;
        offlineActionButton.setContentDescription(
                switchDesc != null && switchDesc.length() > 0
                        ? switchDesc
                        : ExpressiveCollectionChrome.resolveString(context, "my_collection_downloads", "Download"));
        ExpressiveMediaStyleKit.attachSpringPressEffect(offlineActionButton);
        offlineActionButton.setOnClickListener(v -> {
            if (offlineSwitch != null) {
                offlineSwitch.performClick();
                v.post(this::syncControls);
            }
        });
        LinearLayout.LayoutParams dlBtnLp = new LinearLayout.LayoutParams(dp(42f), dp(42f));
        dlBtnLp.setMarginStart(dp(10f));
        identityRow.addView(offlineActionButton, dlBtnLp);

        heroCard.addView(identityRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Primary 52dp borderless Play + Shuffle stadium pills inside Hero Card
        LinearLayout primaryRow = new LinearLayout(context);
        primaryRow.setOrientation(LinearLayout.HORIZONTAL);
        primaryRow.setGravity(Gravity.CENTER_VERTICAL);
        primaryRow.setClipChildren(false);
        primaryRow.setClipToPadding(false);

        if (playButton != null) {
            ExpressiveMediaStyleKit.attachSpringPressEffect(playButton);
            primaryRow.addView(playButton, new LinearLayout.LayoutParams(0, dp(52f), 1f));
        }
        if (shuffleButton != null) {
            ExpressiveMediaStyleKit.attachSpringPressEffect(shuffleButton);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52f), 1f);
            lp.setMarginStart(dp(10f));
            primaryRow.addView(shuffleButton, lp);
        }
        LinearLayout.LayoutParams actionRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        actionRowLp.topMargin = dp(18f);
        heroCard.addView(primaryRow, actionRowLp);

        column.addView(heroCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        headerLayout.addView(column, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Keep native offlineSwitch attached invisibly at 0x0 so TIDAL's state & visibility updates stay live
        if (offlineSwitch != null) {
            FrameLayout hiddenHost = new FrameLayout(context);
            hiddenHost.setAlpha(0f);
            hiddenHost.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            hiddenHost.addView(offlineSwitch, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            headerLayout.addView(hiddenHost, new LinearLayout.LayoutParams(0, 0));
        }
    }

    private void syncControls() {
        boolean light = MaterialYouColorEngine.isLightMode();
        int primaryAccent = MaterialYouColorEngine.getPrimaryAccent();
        int onPrimary = MaterialYouColorEngine.getOnPrimary();
        int tertiaryAccent = MaterialYouColorEngine.getTertiaryAccent();
        int tertiaryContainer = MaterialYouColorEngine.getTertiaryContainer();
        int onTertiary = MaterialYouColorEngine.getOnTertiary();
        int onTertiaryContainer = MaterialYouColorEngine.getOnTertiaryContainer();
        int surfaceBase = MaterialYouColorEngine.getSurfaceBase();
        int surfaceContainer = MaterialYouColorEngine.getSurfaceContainer();
        int surfaceContainerHigh = MaterialYouColorEngine.getSurfaceContainerHigh();
        int surfaceContainerHighest = MaterialYouColorEngine.getSurfaceContainerHighest();
        int onSurface = MaterialYouColorEngine.getOnSurface();

        if (heroCard != null) {
            int gradStart = light
                    ? tertiaryContainer
                    : MaterialYouColorEngine.blendRgb(tertiaryContainer, surfaceContainerHigh, 0.16f);
            int gradEnd = light
                    ? MaterialYouColorEngine.blendRgb(tertiaryContainer, tertiaryAccent, 0.14f)
                    : MaterialYouColorEngine.blendRgb(tertiaryContainer, surfaceContainer, 0.42f);
            heroCard.setBackground(ExpressiveCollectionChrome.createExpressiveCardDrawable(
                    gradStart,
                    gradEnd,
                    ExpressiveMediaStyleKit.dpf(density, 28f),
                    ExpressiveCoverShapes.SHAPE_CLOVER_4,
                    tertiaryAccent,
                    light ? 24 : 20,
                    false,
                    density
            ));
        }
        if (heroBadgeView != null) {
            heroBadgeView.setBackground(ExpressiveCollectionChrome.createShapeBadgeDrawable(
                    ExpressiveCoverShapes.SHAPE_COOKIE_8, tertiaryAccent));
            heroBadgeView.setImageTintList(ColorStateList.valueOf(onTertiary));
            heroBadgeView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        if (heroTitleView != null) {
            heroTitleView.setTextColor(onTertiaryContainer);
        }
        if (trackCountView != null) {
            trackCountView.setTextColor(MaterialYouColorEngine.withAlpha(onTertiaryContainer, 0xCC));
        }
        updateTrackCountText();

        float pillRadius = ExpressiveMediaStyleKit.dpf(density, 26f);
        ExpressiveCollectionChrome.styleBorderlessPillButton(
                playButton,
                primaryAccent,
                onPrimary,
                MaterialYouColorEngine.withAlpha(onPrimary, 0x26),
                pillRadius,
                density,
                idIcon,
                idText
        );
        int shuffleFill = light
                ? surfaceBase
                : MaterialYouColorEngine.blendRgb(surfaceContainerHighest, tertiaryAccent, 0.14f);
        ExpressiveCollectionChrome.styleBorderlessPillButton(
                shuffleButton,
                shuffleFill,
                onSurface,
                MaterialYouColorEngine.withAlpha(primaryAccent, 0x26),
                pillRadius,
                density,
                idIcon,
                idText
        );

        boolean offlineChecked = offlineSwitch instanceof CompoundButton
                && ((CompoundButton) offlineSwitch).isChecked();
        if (offlineActionButton != null) {
            boolean showDownload = offlineSwitch != null && offlineSwitch.getVisibility() == View.VISIBLE;
            offlineActionButton.setVisibility(showDownload ? View.VISIBLE : View.GONE);

            int btnBg = offlineChecked
                    ? primaryAccent
                    : MaterialYouColorEngine.withAlpha(tertiaryAccent, light ? 34 : 42);
            int btnFg = offlineChecked ? onPrimary : onTertiaryContainer;
            int btnRipple = offlineChecked
                    ? MaterialYouColorEngine.withAlpha(onPrimary, 0x28)
                    : MaterialYouColorEngine.withAlpha(tertiaryAccent, 0x2C);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(btnBg);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(0xFFFFFFFF);
            offlineActionButton.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(btnRipple), circle, mask));
            offlineActionButton.setImageTintList(ColorStateList.valueOf(btnFg));
            offlineActionButton.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
    }

    private void setupToolbarBlur() {
        if (!(rootView instanceof ViewGroup) || appBarView == null || toolbarLayout == null) {
            return;
        }
        ViewGroup rootGroup = (ViewGroup) rootView;

        if (fallbackScrimView == null) {
            fallbackScrimView = new View(context);
            fallbackScrimView.setBackground(toolbarFallbackBg);
        }
        if (blurAnchorView == null) {
            blurAnchorView = new View(context);
            blurAnchorView.setWillNotDraw(true);
        }
        if (toolbarBlurView == null) {
            toolbarBlurView = new ExpressiveBlurKit.ExpressiveToolbarBlurView(context);
        }

        // Guarantee Z-order: appBarView & recyclerView -> fallbackScrimView -> blurAnchorView -> toolbarBlurView -> toolbarLayout -> progressBar
        int initH = actionBarPx + statusBarInsetPx;
        detachFromParent(fallbackScrimView);
        detachFromParent(blurAnchorView);
        detachFromParent(toolbarBlurView);
        detachFromParent(toolbarLayout);

        int afterScrollIdx = Math.max(
                rootGroup.indexOfChild(appBarView),
                recyclerView != null ? rootGroup.indexOfChild(recyclerView) : -1
        ) + 1;
        afterScrollIdx = Math.max(0, Math.min(afterScrollIdx, rootGroup.getChildCount()));

        rootGroup.addView(fallbackScrimView, afterScrollIdx++,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initH));
        rootGroup.addView(blurAnchorView, afterScrollIdx++,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initH));
        rootGroup.addView(toolbarBlurView, afterScrollIdx++,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initH));
        rootGroup.addView(toolbarLayout, afterScrollIdx,
                new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initH));
        if (progressBar != null) {
            progressBar.bringToFront();
        }

        syncBlurAnchorBounds();
        toolbarBlurView.attach(rootGroup, blurAnchorView, recyclerView != null ? recyclerView : appBarView);

        if (scrollPreDrawListener == null) {
            scrollPreDrawListener = () -> {
                if (destroyed || appBarView == null) {
                    return true;
                }
                int toolbarTotalH = actionBarPx + statusBarInsetPx;
                int heroSpan = Math.max(1, appBarView.getHeight() - toolbarTotalH);
                int verticalOffset = appBarView.getTop();
                if (verticalOffset != lastVerticalOffset || heroSpan != lastScrollRange) {
                    lastVerticalOffset = verticalOffset;
                    lastScrollRange = heroSpan;
                    float collapse = clamp01(-verticalOffset / (float) heroSpan);
                    applyScrollCollapse(collapse);
                }
                return true;
            };
            appBarView.getViewTreeObserver().addOnPreDrawListener(scrollPreDrawListener);
        }
    }

    private void syncBlurAnchorBounds() {
        if (blurAnchorView == null) {
            return;
        }
        int targetH = (toolbarLayout != null && toolbarLayout.getHeight() > 0)
                ? toolbarLayout.getHeight()
                : (actionBarPx + statusBarInsetPx);
        ViewGroup.LayoutParams lp = blurAnchorView.getLayoutParams();
        if (lp != null && lp.height != targetH) {
            lp.height = targetH;
            blurAnchorView.setLayoutParams(lp);
        }
        if (fallbackScrimView != null) {
            ViewGroup.LayoutParams slp = fallbackScrimView.getLayoutParams();
            if (slp != null && slp.height != targetH) {
                slp.height = targetH;
                fallbackScrimView.setLayoutParams(slp);
            }
        }
    }

    private void applyScrollCollapse(float collapse) {
        lastCollapseFraction = clamp01(collapse);

        if (heroCard != null) {
            float heroAlpha = 1f - smoothstep(0.08f, 0.56f, lastCollapseFraction);
            heroCard.setAlpha(heroAlpha);
            heroCard.setVisibility(heroAlpha <= 0.01f ? View.INVISIBLE : View.VISIBLE);
        }

        if (toolbarTitleView != null) {
            if (lastCollapseFraction <= 0.48f) {
                toolbarTitleView.setAlpha(0f);
                toolbarTitleView.setVisibility(View.INVISIBLE);
            } else {
                float tf = smoothstep(0.50f, 0.88f, lastCollapseFraction);
                toolbarTitleView.setVisibility(View.VISIBLE);
                toolbarTitleView.setAlpha(tf);
                toolbarTitleView.setTranslationY((1f - tf) * ExpressiveMediaStyleKit.dpf(density, 6f));
            }
        }

        float bgFrac = smoothstep(0.04f, 0.55f, lastCollapseFraction);
        boolean useBlur = toolbarBlurView != null && isToolbarBlurActive();
        int surfaceBase = MaterialYouColorEngine.getSurfaceBase();
        if (toolbarBlurView != null) {
            toolbarBlurView.updateAppearance(useBlur ? bgFrac : 0f, surfaceBase);
        }
        if (toolbarFallbackBg != null) {
            toolbarFallbackBg.setColor(surfaceBase);
            toolbarFallbackBg.setAlpha(useBlur ? 0 : Math.round(bgFrac * 255f));
        }
    }

    /** Removes AppBar shadow/lift and CollapsingToolbar scrims so only the progressive blur remains. */
    private void disableAppBarChrome() {
        if (appBarView != null) {
            appBarView.setStateListAnimator(null);
            appBarView.setElevation(0f);
            appBarView.setOutlineProvider(null);
            invokeSafe(appBarView, "setLiftOnScroll", boolean.class, Boolean.FALSE);
            invokeSafe(appBarView, "setStatusBarForeground", android.graphics.drawable.Drawable.class, null);
        }
        if (collapsingView != null) {
            invokeSafe(collapsingView, "setContentScrim", android.graphics.drawable.Drawable.class, null);
            invokeSafe(collapsingView, "setStatusBarScrim", android.graphics.drawable.Drawable.class, null);
            collapsingView.setElevation(0f);
        }
        if (toolbarLayout != null) {
            toolbarLayout.setElevation(0f);
            toolbarLayout.setOutlineProvider(null);
        }
    }

    private static void invokeSafe(Object target, String method, Class<?> paramType, Object arg) {
        if (target == null) {
            return;
        }
        try {
            java.lang.reflect.Method m = target.getClass().getMethod(method, paramType);
            m.invoke(target, arg);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isToolbarBlurActive() {
        return ExpressiveBlurKit.isHardwareBlurSupported()
                && MaterialYouConfig.isExpressiveBlurEnabled()
                && !MaterialYouColorEngine.isEffectiveAmoledBlack();
    }

    private void observeTrackCount() {
        if (recyclerView == null || destroyed) {
            return;
        }
        RecyclerView.Adapter<?> current = recyclerView.getAdapter();
        if (current == observedAdapter) {
            updateTrackCountText();
            return;
        }
        unregisterTrackCountObserver();
        observedAdapter = current;
        if (current != null) {
            trackCountObserver = new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    updateTrackCountText();
                }

                @Override
                public void onItemRangeInserted(int positionStart, int itemCount) {
                    updateTrackCountText();
                }

                @Override
                public void onItemRangeRemoved(int positionStart, int itemCount) {
                    updateTrackCountText();
                }
            };
            try {
                current.registerAdapterDataObserver(trackCountObserver);
            } catch (Throwable ignored) {
                trackCountObserver = null;
            }
        }
        updateTrackCountText();
    }

    private void unregisterTrackCountObserver() {
        if (observedAdapter != null && trackCountObserver != null) {
            try {
                observedAdapter.unregisterAdapterDataObserver(trackCountObserver);
            } catch (Throwable ignored) {
            }
        }
        observedAdapter = null;
        trackCountObserver = null;
    }

    private void updateTrackCountText() {
        if (trackCountView == null) {
            return;
        }
        int count = observedAdapter != null ? observedAdapter.getItemCount() : 0;
        if (count > 0) {
            trackCountView.setText(count + " " + tracksLabel);
            trackCountView.setVisibility(View.VISIBLE);
        } else {
            trackCountView.setVisibility(View.GONE);
        }
    }

    private void styleToolbar() {
        if (toolbarLayout == null || destroyed) {
            return;
        }
        if (toolbarFallbackBg == null) {
            toolbarFallbackBg = new ColorDrawable(MaterialYouColorEngine.getSurfaceBase());
            toolbarFallbackBg.setAlpha(0);
        }
        ExpressiveCollectionChrome.styleExpressiveToolbar(toolbarLayout, density, 18f, false);
        toolbarLayout.setBackgroundColor(Color.TRANSPARENT);
        disableAppBarChrome();

        for (int i = 0; i < toolbarLayout.getChildCount(); i++) {
            View child = toolbarLayout.getChildAt(i);
            if (child instanceof TextView) {
                toolbarTitleView = (TextView) child;
                break;
            }
        }
        applyScrollCollapse(lastCollapseFraction);
    }

    private void onDestroy() {
        destroyed = true;
        unregisterTrackCountObserver();
        if (appBarView != null && scrollPreDrawListener != null) {
            ViewTreeObserver vto = appBarView.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.removeOnPreDrawListener(scrollPreDrawListener);
            }
            scrollPreDrawListener = null;
        }
        if (toolbarBlurView != null) {
            toolbarBlurView.release();
            detachFromParent(toolbarBlurView);
            toolbarBlurView = null;
        }
        if (blurAnchorView != null) {
            detachFromParent(blurAnchorView);
            blurAnchorView = null;
        }
        if (fallbackScrimView != null) {
            detachFromParent(fallbackScrimView);
            fallbackScrimView = null;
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
}
