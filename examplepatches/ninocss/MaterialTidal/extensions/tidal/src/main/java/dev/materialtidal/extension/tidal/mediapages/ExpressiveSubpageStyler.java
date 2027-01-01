package dev.materialtidal.extension.tidal.mediapages;

import dev.materialtidal.extension.tidal.theme.ExpressiveLoadingIndicatorDrawable;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit.ExpressivePalette;
import dev.materialtidal.extension.tidal.search.ExpressiveSearchStyler;
import dev.materialtidal.extension.tidal.search.ExpressiveSearchStyler.SearchPageIds;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Applies Material 3 Expressive Monet styling to legacy XML Fragments and DialogFragments
 * not already owned by dedicated screen patches (in-collection/in-playlist search, Library
 * subpages, Downloads & Download Queue, Credits & Info pages, Playlist Editor / Selection /
 * Folder dialogs, Unblock & Settings subpages).
 */
public final class ExpressiveSubpageStyler {

    private static final WeakHashMap<Object, WeakReference<View>> TRACKED_FRAGMENTS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> STYLED_ROOTS = new WeakHashMap<>();

    private ExpressiveSubpageStyler() {
    }

    public static void onFragmentViewCreated(Object fragment, View rootView) {
        if (!MaterialYouConfig.isMaterialYouEnabled() || fragment == null || rootView == null) {
            return;
        }
        String cls = fragment.getClass().getName();
        if (shouldSkipFragment(cls, rootView)) {
            return;
        }

        TRACKED_FRAGMENTS.put(fragment, new WeakReference<>(rootView));
        rootView.post(() -> {
            if (rootView.isAttachedToWindow()) {
                MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
            }
        });
        rootView.postDelayed(() -> {
            if (rootView.isAttachedToWindow()) {
                MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
            }
        }, 180L);
        if (Boolean.TRUE.equals(STYLED_ROOTS.get(rootView))) {
            return;
        }
        STYLED_ROOTS.put(rootView, Boolean.TRUE);

        Context ctx = rootView.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        ExpressivePalette palette = ExpressiveMediaStyleKit.buildMonetPalette();

        // Compose-hosted fragments: ensure solid Monet surface behind ComposeView without walking AndroidComposeView.
        if (isComposeOnlyRoot(rootView)) {
            rootView.setBackgroundColor(palette.surfaceBase);
            return;
        }

        // Route 1: In-Collection & In-Playlist Search (SearchPlaylistItemsView, SearchPlaylistsView, SearchAlbumsView, SearchArtistsView)
        View backIcon = find(rootView, ctx, "backIcon");
        View searchView = find(rootView, ctx, "searchView");
        if ((backIcon != null && searchView != null)
                || cls.endsWith(".SearchPlaylistItemsView")
                || cls.endsWith(".SearchPlaylistsView")
                || cls.endsWith(".SearchAlbumsView")
                || cls.endsWith(".SearchArtistsView")) {
            styleInCollectionSearch(rootView, ctx, density, palette, backIcon, searchView);
            return;
        }

        // Route 2: Library / Collection & Downloads Subpages
        if (cls.endsWith(".MyPlaylistsView") && MaterialYouConfig.isExpressiveCollectionEnabled()) {
            ExpressiveMyPlaylistsController.onViewCreated(fragment, rootView);
            return;
        }
        if (cls.endsWith(".MyPlaylistsView")
                || cls.endsWith(".MyMixesAndRadioView")
                || cls.endsWith(".FavoriteVideosFragmentFull")
                || cls.endsWith(".DownloadedFragment")
                || cls.endsWith(".DownloadedAlbumsFragment")
                || cls.endsWith(".DownloadedPlaylistsFragment")
                || cls.endsWith(".DownloadedMixesAndRadioView")
                || cls.endsWith(".DownloadQueueView")
                || find(rootView, ctx, "progressWrapper") != null) {
            styleCollectionSubpage(rootView, ctx, density, palette);
            return;
        }

        // Route 2b: My Activity & Top Artists Legacy XML Subpages
        if (cls.startsWith("com.tidal.android.feature.myactivity.ui.")
                || cls.endsWith(".ActivityView")
                || cls.endsWith(".TopArtistsView")
                || cls.endsWith(".TopArtistsDetailView")
                || cls.endsWith(".ShareTopArtistsView")
                || (find(rootView, ctx, "smallToolbar") != null && find(rootView, ctx, "recyclerView") != null)) {
            styleMyActivityPage(rootView, ctx, density, palette);
            return;
        }

        // Route 3: Album/Track Credits & Info/Bio Pages
        if (cls.endsWith(".AlbumCreditsFragment")
                || cls.endsWith(".TrackCreditsFragment")
                || cls.endsWith(".AlbumInfoFragment")
                || cls.endsWith(".ArtistInfoFragment")
                || cls.endsWith(".PlaylistInfoFragment")
                || cls.endsWith(".MediaItemInfoFragment")
                || cls.endsWith(".TextFragment")) {
            styleCreditsOrInfoPage(cls, rootView, ctx, density, palette);
            return;
        }

        // Route 4: Playlist Editor, Add-to-Playlist, Create Playlist & Folder Dialogs
        if (cls.startsWith("com.aspiro.wamp.playlist.ui.dialog.edit.")
                || cls.endsWith(".FolderSelectionDialog")
                || cls.contains("CreatePlaylist")
                || cls.contains("EditFolder")
                || cls.contains("PlaylistSelection")
                || (find(rootView, ctx, "playlistPrivacyTitle") != null
                        && find(rootView, ctx, "publicSwitch") != null)) {
            stylePlaylistOrFolderDialog(rootView, ctx, density, palette);
            return;
        }

        // Route 5: Settings, Moderation, Feed & Remaining Legacy XML Subpages
        if (cls.endsWith(".UnblockFragment")
                || cls.endsWith(".UnblockItemsFragment")
                || cls.endsWith(".AuthorizedDevicesFragment")
                || cls.endsWith(".RestoreOfflineContentFragment")
                || cls.endsWith(".FeedContainerFragment")
                || cls.contains("DjSession")
                || cls.contains("FeedFragment")) {
            styleGenericSubpage(rootView, ctx, density, palette);
            return;
        }

        // Safe baseline for any other legacy XML screen containing a Toolbar or RecyclerView
        if (find(rootView, ctx, "toolbar") != null || find(rootView, ctx, "recyclerView") != null) {
            styleGenericSubpage(rootView, ctx, density, palette);
        }
    }

    public static void onFragmentResumed(Object fragment) {
        if (!MaterialYouConfig.isMaterialYouEnabled() || fragment == null) {
            return;
        }
        String cls = fragment.getClass().getName();
        if (MaterialYouConfig.isExpressivePlayQueueEnabled()
                && (cls.startsWith("com.aspiro.wamp.nowplaying.view.playqueue.")
                || cls.startsWith("com.aspiro.wamp.nowplaying.view.suggestions."))) {
            return;
        }
        WeakReference<View> ref = TRACKED_FRAGMENTS.get(fragment);
        View root = ref != null ? ref.get() : null;
        if (root == null && fragment instanceof Fragment) {
            root = ((Fragment) fragment).getView();
        }
        if (root == null) {
            return;
        }
        if (fragment.getClass().getName().endsWith(".MyPlaylistsView")
                && MaterialYouConfig.isExpressiveCollectionEnabled()) {
            ExpressiveMyPlaylistsController.onResumed(fragment, root);
            MaterialYouColorEngine.adaptSubtreeForLightMode(root);
            return;
        }
        Context ctx = root.getContext();
        ExpressivePalette palette = ExpressiveMediaStyleKit.buildMonetPalette();
        View tb = find(root, ctx, "toolbar");
        if (tb == null) {
            tb = find(root, ctx, "smallToolbar");
        }
        if (tb instanceof ViewGroup) {
            ExpressiveMediaStyleKit.tintToolbarMenuAndNav((ViewGroup) tb, palette.onSurface);
        }
        MaterialYouColorEngine.adaptSubtreeForLightMode(root);
    }

    private static boolean shouldSkipFragment(String cls, View rootView) {
        if (MaterialYouConfig.isExpressivePlayQueueEnabled()
                && (cls.startsWith("com.aspiro.wamp.nowplaying.view.playqueue.")
                || cls.startsWith("com.aspiro.wamp.nowplaying.view.suggestions."))) {
            return true;
        }
        if (cls.endsWith(".HomeScreenFragment")
                || cls.endsWith(".MyCollectionScreenFragment")
                || cls.endsWith(".PlaylistFragment")
                || cls.endsWith(".FavoriteTracksFragment")
                || cls.endsWith(".UnifiedSearchView")
                || cls.endsWith(".MyAlbumsView")
                || cls.endsWith(".MyArtistsView")
                || cls.contains("BottomSheet")
                || cls.contains("SheetFragment")
                || cls.contains("DynamicPage")) {
            return true;
        }
        Context ctx = rootView.getContext();
        if (MaterialYouConfig.isExpressivePlayQueueEnabled()
                && find(rootView, ctx, "playQueue") != null
                && find(rootView, ctx, "suggestionsContainer") != null) {
            return true;
        }
        View tb = find(rootView, ctx, "toolbar");
        if (tb != null && tb.getClass().getName().endsWith(".FadingToolbar")) {
            return true;
        }
        if (find(rootView, ctx, "searchBar") != null && find(rootView, ctx, "recyclerView") != null) {
            return true;
        }
        if (find(rootView, ctx, "mixHeaderLayout") != null) {
            return true;
        }
        return find(rootView, ctx, "headerContainer") != null
                && find(rootView, ctx, "roleCategoryFilterRecyclerView") != null;
    }

    private static boolean isComposeOnlyRoot(View rootView) {
        String name = rootView.getClass().getName();
        if ("androidx.compose.ui.platform.ComposeView".equals(name)) {
            return true;
        }
        if (rootView instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) rootView;
            if (vg.getChildCount() == 1) {
                View only = vg.getChildAt(0);
                return only != null && "androidx.compose.ui.platform.ComposeView".equals(only.getClass().getName());
            }
        }
        return false;
    }

    // ---- Route 1: In-Collection & In-Playlist Search ----

    private static void styleInCollectionSearch(
            View rootView,
            Context ctx,
            float density,
            ExpressivePalette palette,
            View backIcon,
            View searchView
    ) {
        rootView.setBackgroundColor(palette.surfaceBase);
        if (searchView != null) {
            ExpressiveSearchStyler.styleTidalSearchView(searchView, true);
            if (searchView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp =
                        (ViewGroup.MarginLayoutParams) searchView.getLayoutParams();
                int minTop = ExpressiveMediaStyleKit.dp(density, 8f);
                int minBottom = ExpressiveMediaStyleKit.dp(density, 10f);
                boolean changed = false;
                if (mlp.topMargin < minTop) {
                    mlp.topMargin = minTop;
                    changed = true;
                }
                if (mlp.bottomMargin < minBottom) {
                    mlp.bottomMargin = minBottom;
                    changed = true;
                }
                if (changed) {
                    searchView.setLayoutParams(mlp);
                }
            }
        }
        if (backIcon != null) {
            ExpressiveSearchStyler.styleBackButton(backIcon, searchView);
        }

        View pb = find(rootView, ctx, "progressBar");
        if (pb instanceof ProgressBar) {
            ((ProgressBar) pb).setIndeterminateTintList(ColorStateList.valueOf(palette.primaryAccent));
            ExpressiveLoadingIndicatorDrawable.install((ProgressBar) pb, palette.primaryAccent);
        }

        final SearchPageIds searchIds = new SearchPageIds(ctx);
        View emptyView = find(rootView, ctx, "emptySearchResultsView");
        if (emptyView != null) {
            ExpressiveSearchStyler.styleEmptyView(emptyView, searchIds);
        }

        View rvView = find(rootView, ctx, "recyclerView");
        if (rvView instanceof RecyclerView) {
            RecyclerView rv = (RecyclerView) rvView;
            rv.setBackgroundColor(palette.surfaceBase);
            rv.setClipToPadding(false);
            rv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if (child == null) {
                        return;
                    }
                    ExpressiveSearchStyler.styleUnifiedSearchResultChild(child, searchIds);
                    MaterialYouColorEngine.adaptSubtreeForLightMode(child);
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                }
            });
            for (int i = 0; i < rv.getChildCount(); i++) {
                View child = rv.getChildAt(i);
                ExpressiveSearchStyler.styleUnifiedSearchResultChild(child, searchIds);
                MaterialYouColorEngine.adaptSubtreeForLightMode(child);
            }
        }
        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    // ---- Route 2b: My Activity & Top Artists Subpages ----

    private static void styleMyActivityPage(
            View rootView,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        rootView.setBackgroundColor(palette.surfaceBase);

        View appBar = find(rootView, ctx, "appBar");
        if (appBar != null) {
            appBar.setBackgroundColor(palette.surfaceBase);
            appBar.setElevation(0f);
        }
        View headerBg = find(rootView, ctx, "headerBackgroundImage");
        if (headerBg != null) {
            headerBg.setBackgroundColor(palette.surfaceBase);
        }

        View tb = find(rootView, ctx, "smallToolbar");
        if (tb == null) {
            tb = find(rootView, ctx, "toolbar");
        }
        if (tb instanceof ViewGroup) {
            styleToolbar((ViewGroup) tb, palette, 22f);
        }

        View tabLayout = find(rootView, ctx, "tabLayout");
        if (tabLayout != null) {
            styleTabLayout(tabLayout, palette);
        }

        tintProgressBarIfFound(rootView, ctx, "progressBar", palette);

        View placeholderView = find(rootView, ctx, "placeholderView");
        if (placeholderView != null) {
            placeholderView.setBackgroundColor(Color.TRANSPARENT);
            MaterialYouColorEngine.adaptSubtreeForLightMode(placeholderView);
        }

        View rvView = find(rootView, ctx, "recyclerView");
        if (rvView instanceof RecyclerView) {
            RecyclerView rv = (RecyclerView) rvView;
            rv.setBackgroundColor(palette.surfaceBase);
            rv.setClipToPadding(false);
            rv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if (child != null) {
                        styleMyActivityChild(child, ctx, density, palette);
                    }
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                }
            });
            for (int i = 0; i < rv.getChildCount(); i++) {
                styleMyActivityChild(rv.getChildAt(i), ctx, density, palette);
            }
        }

        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    private static void styleMyActivityChild(
            View child,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        if (child == null) {
            return;
        }

        // 1. Month Hero Cards (activity_current_month_card_item / activity_previous_month_card_item)
        View cardView = find(child, ctx, "cardView");
        if (cardView != null) {
            stripOpaqueNeutralBackground(child);
            float cardRadius = ExpressiveMediaStyleKit.dpf(density, 24f);
            ExpressiveMediaStyleKit.configureCardViewFlat(cardView, cardRadius, 0f);
            View artworkContainer = find(cardView, ctx, "artworkContainer");
            if (artworkContainer != null) {
                GradientDrawable fallbackBg = new GradientDrawable();
                fallbackBg.setShape(GradientDrawable.RECTANGLE);
                fallbackBg.setCornerRadius(cardRadius);
                fallbackBg.setColor(palette.surfaceContainer);
                artworkContainer.setBackground(fallbackBg);
            }
            View art = find(cardView, ctx, "artwork");
            if (art != null) {
                ExpressiveMediaStyleKit.setShapeableImageCornerRadius(art, cardRadius);
            }
            View progress = find(cardView, ctx, "remainingDaysProgress");
            if (progress != null) {
                ExpressiveMediaStyleKit.tintCircularProgressIndicator(
                        progress, palette.primaryAccent, 0x38FFFFFF);
                progress.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            View remDiv = find(cardView, ctx, "remainingDaysDivider");
            if (remDiv != null) {
                remDiv.setBackgroundColor(0x28FFFFFF);
                remDiv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            // Protect overlay text over dark photography so Light Mode keeps crisp contrast.
            markOverlayText(find(cardView, ctx, "preTitle"), 0xF2FFFFFF, false);
            markOverlayText(find(cardView, ctx, "title"), 0xFFFFFFFF, true);
            markOverlayText(find(cardView, ctx, "remainingDaysText"), 0xD9FFFFFF, false);
            markOverlayText(find(cardView, ctx, "updateFrequency"), 0xD9FFFFFF, false);
            cardView.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            return;
        }

        // 2. Top Artists Header (top_artists_current_month_header_item / top_artists_previous_month_header_item)
        View shareBtn = find(child, ctx, "shareButton");
        if (shareBtn != null) {
            stripOpaqueNeutralBackground(child);
            View artworkContainer = find(child, ctx, "artworkContainer");
            if (artworkContainer != null) {
                artworkContainer.setBackgroundColor(Color.TRANSPARENT);
                artworkContainer.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            View artwork = find(child, ctx, "artwork");
            if (artwork != null) {
                GradientDrawable scrim = new GradientDrawable(
                        GradientDrawable.Orientation.BOTTOM_TOP,
                        new int[]{
                                palette.surfaceBase,
                                MaterialYouColorEngine.withAlpha(palette.surfaceBase, 0xD8),
                                0x00000000
                        });
                artwork.setForeground(scrim);
                artwork.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            View progress = find(child, ctx, "remainingDaysProgress");
            if (progress != null) {
                ExpressiveMediaStyleKit.tintCircularProgressIndicator(
                        progress,
                        palette.primaryAccent,
                        MaterialYouColorEngine.withAlpha(palette.outlineVariant, 0x66));
                progress.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            styleActivitySharePill(shareBtn, palette, density);
            markOverlayText(find(child, ctx, "preTitle"), palette.onSurfaceVariant, false);
            markOverlayText(find(child, ctx, "title"), palette.onSurface, true);
            markOverlayText(find(child, ctx, "subTitle"), palette.onSurfaceVariant, false);
            markOverlayText(find(child, ctx, "remainingDaysText"), palette.onSurfaceVariant, false);
            child.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            return;
        }

        // 3. Educational & Video Cards (activity_educational_card / activity_video_card)
        if (find(child, ctx, "externalLinkIcon") != null || find(child, ctx, "playButton") != null) {
            stripOpaqueNeutralBackground(child);
            float cardRadius = ExpressiveMediaStyleKit.dpf(density, 22f);
            roundAllShapeableImages(child, cardRadius, density);
            markOverlayText(find(child, ctx, "title"), 0xFFFFFFFF, true);
            return;
        }

        // 4. Payout & Royalty Cards (top_artists_payout_card_item / top_artists_royalty_card_item)
        View learnMore = find(child, ctx, "learnMore");
        if (learnMore != null) {
            stripOpaqueNeutralBackground(child);
            if (child instanceof ViewGroup) {
                ViewGroup rootVg = (ViewGroup) child;
                for (int i = 0; i < rootVg.getChildCount(); i++) {
                    View inner = rootVg.getChildAt(i);
                    if (inner instanceof ViewGroup) {
                        GradientDrawable cardBg = new GradientDrawable();
                        cardBg.setShape(GradientDrawable.RECTANGLE);
                        cardBg.setCornerRadius(ExpressiveMediaStyleKit.dpf(density, 22f));
                        cardBg.setColor(palette.surfaceContainer);
                        inner.setBackground(cardBg);
                        inner.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
                        break;
                    }
                }
            }
            styleText(find(child, ctx, "title"), palette.onSurface, true);
            styleText(find(child, ctx, "subTitle"), palette.onSurfaceVariant, false);
            styleText(find(child, ctx, "description"), palette.onSurfaceVariant, false);
            if (learnMore instanceof TextView) {
                TextView tv = (TextView) learnMore;
                tv.setTextColor(palette.primaryAccent);
                tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                tv.setCompoundDrawableTintList(ColorStateList.valueOf(palette.primaryAccent));
                tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            View tidalLogo = find(child, ctx, "tidalLogo");
            if (tidalLogo instanceof android.widget.ImageView) {
                ((android.widget.ImageView) tidalLogo).setImageTintList(ColorStateList.valueOf(palette.primaryAccent));
                tidalLogo.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            View royaltyLogo = find(child, ctx, "royaltyLogo");
            if (royaltyLogo instanceof android.widget.ImageView) {
                ((android.widget.ImageView) royaltyLogo).setImageTintList(ColorStateList.valueOf(palette.primaryAccent));
                royaltyLogo.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            return;
        }

        // 5. Streamed Artist Row (top_artists_streamed_artist_item)
        View artistNumber = find(child, ctx, "artistNumber");
        if (artistNumber != null) {
            stripOpaqueNeutralBackground(child);
            if (artistNumber instanceof TextView) {
                TextView tv = (TextView) artistNumber;
                CharSequence rank = tv.getText();
                boolean podium = "1".equals(rank != null ? rank.toString().trim() : "")
                        || "2".equals(rank != null ? rank.toString().trim() : "")
                        || "3".equals(rank != null ? rank.toString().trim() : "");
                tv.setTextColor(podium ? palette.primaryAccent : palette.onSurfaceVariant);
                tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            styleText(find(child, ctx, "artistName"), palette.onSurface, true);
            styleText(find(child, ctx, "noOfStreams"), palette.onSurfaceVariant, false);
            styleText(find(child, ctx, "royaltyAmount"), palette.onSurfaceVariant, false);
            applyRoundedRippleForeground(child, density, palette.primaryAccent);
            MaterialYouColorEngine.adaptSubtreeForLightMode(child);
            return;
        }

        // 6. No Activity Empty State (top_artists_no_activity)
        View activityIcon = find(child, ctx, "activityIcon");
        if (activityIcon != null) {
            stripOpaqueNeutralBackground(child);
            if (activityIcon instanceof android.widget.ImageView) {
                android.widget.ImageView iv = (android.widget.ImageView) activityIcon;
                GradientDrawable badge = new GradientDrawable();
                badge.setShape(GradientDrawable.OVAL);
                badge.setColor(palette.surfaceContainerHigh);
                iv.setBackground(badge);
                int pad = ExpressiveMediaStyleKit.dp(density, 14f);
                iv.setPadding(pad, pad, pad, pad);
                iv.setImageTintList(ColorStateList.valueOf(palette.primaryAccent));
                iv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            styleText(find(child, ctx, "title"), palette.onSurface, true);
            styleText(find(child, ctx, "subTitle"), palette.onSurfaceVariant, false);
            return;
        }

        // 7. Disclaimer (top_artists_disclaimer_item)
        View disclaimerText = find(child, ctx, "disclaimerText");
        if (disclaimerText != null) {
            stripOpaqueNeutralBackground(child);
            styleText(disclaimerText, palette.onSurfaceVariant, false);
            return;
        }

        stripOpaqueNeutralBackground(child);
        MaterialYouColorEngine.adaptSubtreeForLightMode(child);
    }

    private static void stripOpaqueNeutralBackground(View view) {
        if (view == null) {
            return;
        }
        Drawable bg = view.getBackground();
        if (bg instanceof ColorDrawable) {
            int c = ((ColorDrawable) bg).getColor();
            if ((c >>> 24) > 0) {
                view.setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }

    private static void markOverlayText(View v, int color, boolean bold) {
        if (!(v instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) v;
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        }
        tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
    }

    private static void styleText(View v, int color, boolean bold) {
        if (!(v instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) v;
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        }
        tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
    }

    private static void roundAllShapeableImages(View view, float radiusPx, float density) {
        if (view == null) {
            return;
        }
        if (view.getClass().getName().contains("ShapeableImageView")) {
            ExpressiveMediaStyleKit.setShapeableImageCornerRadius(view, radiusPx);
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                roundAllShapeableImages(vg.getChildAt(i), radiusPx, density);
            }
        }
    }

    private static void styleActivitySharePill(View shareBtn, ExpressivePalette palette, float density) {
        float pillR = ExpressiveMediaStyleKit.dpf(density, 999f);
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.RECTANGLE);
        pill.setCornerRadius(pillR);
        pill.setColor(palette.primaryAccent);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(pillR);
        mask.setColor(0xFFFFFFFF);
        shareBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(palette.onPrimary, 0x2A)),
                pill,
                mask));
        ExpressiveMediaStyleKit.attachSpringPressEffect(shareBtn);
        tintChildrenForPill(shareBtn, palette.onPrimary);
        shareBtn.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
    }

    private static void tintChildrenForPill(View view, int fgColor) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            tv.setTextColor(fgColor);
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        } else if (view instanceof android.widget.ImageView) {
            ((android.widget.ImageView) view).setImageTintList(ColorStateList.valueOf(fgColor));
            view.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintChildrenForPill(vg.getChildAt(i), fgColor);
            }
        }
    }

    private static void applyRoundedRippleForeground(View child, float density, int accent) {
        if (child.getForeground() != null) {
            return;
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(ExpressiveMediaStyleKit.dpf(density, 16f));
        mask.setColor(0xFFFFFFFF);
        RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(accent, 0x24)),
                null,
                mask);
        child.setForeground(new InsetDrawable(
                ripple,
                ExpressiveMediaStyleKit.dp(density, 8f),
                ExpressiveMediaStyleKit.dp(density, 2f),
                ExpressiveMediaStyleKit.dp(density, 8f),
                ExpressiveMediaStyleKit.dp(density, 2f)));
    }

    // ---- Route 2: Library / Collection & Downloads Subpages ----

    private static void styleCollectionSubpage(
            View rootView,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        View tb = find(rootView, ctx, "toolbar");
        View rv = find(rootView, ctx, "recyclerView");
        View hpb = find(rootView, ctx, "horizontalProgressBar");
        View cpb = find(rootView, ctx, "contentLoadingProgressBar");

        ExpressiveMediaStyleKit.styleCollectionListPage(
                rootView,
                tb instanceof ViewGroup ? (ViewGroup) tb : null,
                rv,
                hpb instanceof ProgressBar ? (ProgressBar) hpb : null,
                cpb instanceof ProgressBar ? (ProgressBar) cpb : null
        );

        tintProgressBarIfFound(rootView, ctx, "progressBar", palette);
        tintProgressBarIfFound(rootView, ctx, "loadMoreProgressBar", palette);

        if (rv instanceof RecyclerView) {
            final int idOptions = ExpressiveMediaStyleKit.getId(ctx, "options");
            final int idArtwork = ExpressiveMediaStyleKit.getId(ctx, "artwork");
            final int idArtistName = ExpressiveMediaStyleKit.getId(ctx, "artistName");
            RecyclerView recyclerView = (RecyclerView) rv;
            recyclerView.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if (child != null && MaterialYouConfig.isPlaylistTrackRowPolishEnabled()
                            && idOptions != 0 && ExpressiveMediaStyleKit.findView(child, idOptions) != null) {
                        ExpressiveMediaStyleKit.styleCleanTrackRow(
                                child, palette, density, idArtwork, idArtistName, idOptions);
                    }
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                }
            });
        }

        // MyPlaylistsView: primary M3 pill "Create Playlist" button
        View createBtn = find(rootView, ctx, "createButton");
        if (createBtn != null) {
            int idIcon = ExpressiveMediaStyleKit.getId(ctx, "icon");
            int idText = ExpressiveMediaStyleKit.getId(ctx, "text");
            ExpressiveMediaStyleKit.stylePrimaryPillButton(createBtn, true, palette, density, idIcon, idText);
            ExpressiveMediaStyleKit.attachSpringPressEffect(createBtn);
            createBtn.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }

        // DownloadedFragment: tonal Download Queue banner card
        View progressWrapper = find(rootView, ctx, "progressWrapper");
        if (progressWrapper != null) {
            paintScrollContainers(rootView, palette.surfaceBase);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setShape(GradientDrawable.RECTANGLE);
            cardBg.setCornerRadius(ExpressiveMediaStyleKit.dpf(density, 20f));
            cardBg.setColor(palette.surfaceContainer);
            cardBg.setStroke(
                    Math.max(1, ExpressiveMediaStyleKit.dp(density, 1f)),
                    MaterialYouColorEngine.withAlpha(palette.outlineVariant, 0x80));
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(ExpressiveMediaStyleKit.dpf(density, 20f));
            mask.setColor(0xFFFFFFFF);
            progressWrapper.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x26)),
                    cardBg,
                    mask));
            progressWrapper.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);

            View spinner = find(progressWrapper, ctx, "progressSpinner");
            if (spinner != null) {
                ExpressiveMediaStyleKit.tintCircularProgressIndicator(
                        spinner, palette.primaryAccent, MaterialYouColorEngine.getSurfaceContainerHighest());
                spinner.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            View progText = find(progressWrapper, ctx, "progressText");
            if (progText instanceof TextView) {
                TextView tv = (TextView) progText;
                tv.setTextColor(palette.onSurface);
                tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
        }

        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    // ---- Route 3: Credits & Info/Bio Pages ----

    private static void styleCreditsOrInfoPage(
            String cls,
            View rootView,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        rootView.setBackgroundColor(palette.surfaceBase);

        View appBar = find(rootView, ctx, "appBarLayout");
        if (appBar != null) {
            appBar.setBackgroundColor(palette.surfaceBase);
            appBar.setElevation(0f);
        }
        View collapsing = find(rootView, ctx, "collapsingToolbarLayout");
        if (collapsing != null) {
            collapsing.setBackgroundColor(palette.surfaceBase);
        }

        View tb = find(rootView, ctx, "toolbar");
        if (tb instanceof ViewGroup) {
            styleToolbar((ViewGroup) tb, palette, 20f);
        }

        if (cls.endsWith(".AlbumCreditsFragment")) {
            View art = find(rootView, ctx, "artwork");
            if (art != null) {
                ExpressiveMediaStyleKit.setShapeableImageCornerRadiusIfSquare(
                        art, ExpressiveMediaStyleKit.dpf(density, 18f), density);
            }
            View albumTitle = find(rootView, ctx, "albumTitle");
            if (albumTitle instanceof TextView) {
                TextView tv = (TextView) albumTitle;
                tv.setTextColor(palette.onSurface);
                tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            }
            styleCreditsChipText(find(rootView, ctx, "artist"), palette, density);
            styleCreditsChipText(find(rootView, ctx, "albumInfo"), palette, density);
        }

        View tabLayout = find(rootView, ctx, "tabLayout");
        if (tabLayout != null) {
            styleTabLayout(tabLayout, palette);
        }

        View stickyHeader = find(rootView, ctx, "stickyHeaderView");
        if (stickyHeader != null) {
            GradientDrawable fill = new GradientDrawable();
            fill.setShape(GradientDrawable.RECTANGLE);
            fill.setColor(palette.surfaceContainer);
            GradientDrawable divider = new GradientDrawable();
            divider.setShape(GradientDrawable.RECTANGLE);
            divider.setColor(MaterialYouColorEngine.withAlpha(palette.outlineVariant, 0x80));
            LayerDrawable bg = new LayerDrawable(new android.graphics.drawable.Drawable[]{divider, fill});
            bg.setLayerInset(1, 0, 0, 0, Math.max(1, ExpressiveMediaStyleKit.dp(density, 1f)));
            stickyHeader.setBackground(bg);
            stickyHeader.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);

            View art = find(stickyHeader, ctx, "artwork");
            if (art != null) {
                ExpressiveMediaStyleKit.setShapeableImageCornerRadiusIfSquare(
                        art, ExpressiveMediaStyleKit.dpf(density, 10f), density);
            }
            if (stickyHeader instanceof ViewGroup) {
                tintContainerTextHierarchy((ViewGroup) stickyHeader, palette);
            }
        }

        tintProgressBarIfFound(rootView, ctx, "progressBar", palette);
        tintProgressBarIfFound(rootView, ctx, "contentLoadingProgressBar", palette);

        View rv = find(rootView, ctx, "recyclerView");
        if (rv instanceof RecyclerView) {
            setupSubpageRecycler((RecyclerView) rv, ctx, density, palette);
        }

        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    private static void styleCreditsChipText(View view, ExpressivePalette palette, float density) {
        if (!(view instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) view;
        tv.setTextColor(palette.onSurfaceVariant);
        if (tv.getBackground() != null) {
            float radius = ExpressiveMediaStyleKit.dpf(density, 1000f);
            GradientDrawable pill = new GradientDrawable();
            pill.setShape(GradientDrawable.RECTANGLE);
            pill.setCornerRadius(radius);
            pill.setColor(palette.surfaceContainer);
            pill.setStroke(
                    Math.max(1, ExpressiveMediaStyleKit.dp(density, 1f)),
                    MaterialYouColorEngine.withAlpha(palette.outlineVariant, 0x70));
            tv.setBackground(pill);
        }
        tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
    }

    // ---- Route 4: Playlist Editor, Add-to-Playlist, Create Playlist & Folder Dialogs ----

    private static void stylePlaylistOrFolderDialog(
            View rootView,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        rootView.setBackgroundColor(palette.surfaceBase);

        View tb = find(rootView, ctx, "toolbar");
        if (tb instanceof ViewGroup) {
            styleToolbar((ViewGroup) tb, palette, 20f);
        }

        View saveBtn = find(rootView, ctx, "saveButton");
        if (saveBtn instanceof TextView) {
            TextView tv = (TextView) saveBtn;
            if (tv.getBackground() != null) {
                float r = ExpressiveMediaStyleKit.dpf(density, 1000f);
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(r);
                bg.setColor(palette.primaryAccent);
                tv.setBackground(bg);
                tv.setTextColor(palette.onPrimary);
            } else {
                tv.setTextColor(palette.primaryAccent);
            }
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }

        View privacyTitle = find(rootView, ctx, "playlistPrivacyTitle");
        if (privacyTitle instanceof TextView) {
            TextView tv = (TextView) privacyTitle;
            tv.setTextColor(palette.onSurface);
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        View privacySub = find(rootView, ctx, "playlistPrivacySubtitle");
        if (privacySub instanceof TextView) {
            TextView tv = (TextView) privacySub;
            tv.setTextColor(palette.onSurfaceVariant);
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }
        View publicSwitch = find(rootView, ctx, "publicSwitch");
        if (publicSwitch != null) {
            ExpressiveMediaStyleKit.tintSwitchCompat(
                    publicSwitch,
                    palette.primaryAccent,
                    palette.onPrimary,
                    palette.surfaceContainerHigh,
                    palette.onSurfaceVariant);
            publicSwitch.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        }

        tintProgressBarIfFound(rootView, ctx, "progressBar", palette);
        tintProgressBarIfFound(rootView, ctx, "contentLoadingProgressBar", palette);

        View rv = find(rootView, ctx, "recyclerView");
        if (rv instanceof RecyclerView) {
            setupSubpageRecycler((RecyclerView) rv, ctx, density, palette);
        }

        styleInputsAndButtonsRecursive(rootView, palette, density);
        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    // ---- Route 5: Settings, Moderation & Remaining XML Subpages ----

    private static void styleGenericSubpage(
            View rootView,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        rootView.setBackgroundColor(palette.surfaceBase);

        View tb = find(rootView, ctx, "toolbar");
        if (tb instanceof ViewGroup) {
            styleToolbar((ViewGroup) tb, palette, 20f);
        }

        View tabLayout = find(rootView, ctx, "tabLayout");
        if (tabLayout != null) {
            styleTabLayout(tabLayout, palette);
        }

        tintProgressBarIfFound(rootView, ctx, "progressBar", palette);
        tintProgressBarIfFound(rootView, ctx, "horizontalProgressBar", palette);
        tintProgressBarIfFound(rootView, ctx, "contentLoadingProgressBar", palette);

        View rv = find(rootView, ctx, "recyclerView");
        if (rv instanceof RecyclerView) {
            setupSubpageRecycler((RecyclerView) rv, ctx, density, palette);
        }

        styleInputsAndButtonsRecursive(rootView, palette, density);
        MaterialYouColorEngine.adaptSubtreeForLightMode(rootView);
    }

    // ---- Shared Helpers ----

    private static void styleToolbar(ViewGroup toolbar, ExpressivePalette palette, float titleSp) {
        toolbar.setBackgroundColor(palette.surfaceBase);
        toolbar.setElevation(0f);
        ExpressiveMediaStyleKit.tintToolbarMenuAndNav(toolbar, palette.onSurface);
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                tv.setTextColor(palette.onSurface);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSp);
                tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            }
        }
        ExpressiveMediaStyleKit.attachToolbarChromeAutoRefresh(toolbar, () -> {
            ExpressivePalette live = ExpressiveMediaStyleKit.buildMonetPalette();
            ExpressiveMediaStyleKit.tintToolbarMenuAndNav(toolbar, live.onSurface);
        });
        toolbar.post(() -> {
            ExpressivePalette live = ExpressiveMediaStyleKit.buildMonetPalette();
            ExpressiveMediaStyleKit.tintToolbarMenuAndNav(toolbar, live.onSurface);
        });
    }

    private static void styleTabLayout(View tabLayout, ExpressivePalette palette) {
        try {
            Class<?> cls = tabLayout.getClass();
            tabLayout.setBackgroundColor(palette.surfaceBase);
            try {
                cls.getMethod("setSelectedTabIndicatorColor", int.class).invoke(tabLayout, palette.primaryAccent);
            } catch (Throwable ignored) {
            }
            try {
                cls.getMethod("setTabTextColors", int.class, int.class)
                        .invoke(tabLayout, palette.onSurfaceVariant, palette.onSurface);
            } catch (Throwable ignored) {
            }
            try {
                cls.getMethod("setTabRippleColor", ColorStateList.class)
                        .invoke(tabLayout, ColorStateList.valueOf(
                                MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x26)));
            } catch (Throwable ignored) {
            }
            try {
                int[][] states = new int[][]{
                        new int[]{android.R.attr.state_selected},
                        new int[]{}
                };
                cls.getMethod("setTabIconTint", ColorStateList.class)
                        .invoke(tabLayout, new ColorStateList(states, new int[]{palette.onSurface, palette.onSurfaceVariant}));
            } catch (Throwable ignored) {
            }
            tabLayout.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    private static void setupSubpageRecycler(
            RecyclerView rv,
            Context ctx,
            float density,
            ExpressivePalette palette
    ) {
        rv.setBackgroundColor(palette.surfaceBase);
        rv.setClipToPadding(false);

        final int idArtwork = ExpressiveMediaStyleKit.getId(ctx, "artwork");
        final int idAlbumArtwork = ExpressiveMediaStyleKit.getId(ctx, "albumArtwork");
        final int idCover = ExpressiveMediaStyleKit.getId(ctx, "cover");
        final int idImage = ExpressiveMediaStyleKit.getId(ctx, "image");
        final int idOptions = ExpressiveMediaStyleKit.getId(ctx, "options");
        final int idArtistName = ExpressiveMediaStyleKit.getId(ctx, "artistName");

        rv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(View child) {
                if (child != null) {
                    styleSubpageRow(child, density, palette, idArtwork, idAlbumArtwork, idCover, idImage, idOptions, idArtistName);
                }
            }

            @Override
            public void onChildViewDetachedFromWindow(View child) {
            }
        });
        for (int i = 0; i < rv.getChildCount(); i++) {
            styleSubpageRow(rv.getChildAt(i), density, palette, idArtwork, idAlbumArtwork, idCover, idImage, idOptions, idArtistName);
        }
    }

    private static void styleSubpageRow(
            View child,
            float density,
            ExpressivePalette palette,
            int idArtwork,
            int idAlbumArtwork,
            int idCover,
            int idImage,
            int idOptions,
            int idArtistName
    ) {
        if (MaterialYouConfig.isPlaylistTrackRowPolishEnabled()
                && idOptions != 0 && ExpressiveMediaStyleKit.findView(child, idOptions) != null) {
            ExpressiveMediaStyleKit.styleCleanTrackRow(
                    child, palette, density, idArtwork, idArtistName, idOptions);
            MaterialYouColorEngine.adaptSubtreeForLightMode(child);
            return;
        }
        roundIfFound(child, idArtwork, ExpressiveMediaStyleKit.dpf(density, 14f), density);
        roundIfFound(child, idAlbumArtwork, ExpressiveMediaStyleKit.dpf(density, 14f), density);
        roundIfFound(child, idCover, ExpressiveMediaStyleKit.dpf(density, 14f), density);
        roundIfFound(child, idImage, ExpressiveMediaStyleKit.dpf(density, 14f), density);
        if (child.isClickable() && child.getForeground() == null) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(ExpressiveMediaStyleKit.dpf(density, 16f));
            mask.setColor(0xFFFFFFFF);
            RippleDrawable ripple = new RippleDrawable(
                    ColorStateList.valueOf(MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x26)),
                    null,
                    mask);
            child.setForeground(new InsetDrawable(
                    ripple,
                    ExpressiveMediaStyleKit.dp(density, 6f),
                    ExpressiveMediaStyleKit.dp(density, 2f),
                    ExpressiveMediaStyleKit.dp(density, 6f),
                    ExpressiveMediaStyleKit.dp(density, 2f)));
        }
        MaterialYouColorEngine.adaptSubtreeForLightMode(child);
    }

    private static void roundIfFound(View root, int id, float radiusPx, float density) {
        if (id == 0) {
            return;
        }
        View v = ExpressiveMediaStyleKit.findView(root, id);
        if (v != null) {
            ExpressiveMediaStyleKit.setShapeableImageCornerRadiusIfSquare(v, radiusPx, density);
        }
    }

    private static void styleInputsAndButtonsRecursive(View view, ExpressivePalette palette, float density) {
        if (view == null) {
            return;
        }
        String cls = view.getClass().getName();
        if (cls.endsWith(".IconAndTextButton")) {
            Context ctx = view.getContext();
            ExpressiveMediaStyleKit.stylePrimaryPillButton(
                    view,
                    true,
                    palette,
                    density,
                    ExpressiveMediaStyleKit.getId(ctx, "icon"),
                    ExpressiveMediaStyleKit.getId(ctx, "text"));
            ExpressiveMediaStyleKit.attachSpringPressEffect(view);
            view.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            return;
        }
        if (view instanceof EditText) {
            EditText et = (EditText) view;
            et.setTextColor(palette.onSurface);
            et.setHintTextColor(MaterialYouColorEngine.withAlpha(palette.onSurfaceVariant, 0xB8));
            et.setHighlightColor(MaterialYouColorEngine.withAlpha(palette.primaryAccent, 0x44));
            et.setBackgroundTintList(ColorStateList.valueOf(palette.primaryAccent));
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    GradientDrawable cursor = new GradientDrawable();
                    cursor.setShape(GradientDrawable.RECTANGLE);
                    cursor.setSize(Math.max(2, ExpressiveMediaStyleKit.dp(density, 2f)), 1);
                    cursor.setColor(palette.primaryAccent);
                    Method m = TextView.class.getMethod("setTextCursorDrawable", android.graphics.drawable.Drawable.class);
                    m.invoke(et, cursor);
                } catch (Throwable ignored) {
                }
            }
            et.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleInputsAndButtonsRecursive(vg.getChildAt(i), palette, density);
            }
        }
    }

    private static void paintScrollContainers(View view, int surfaceBase) {
        if (view instanceof ScrollView) {
            view.setBackgroundColor(surfaceBase);
            ScrollView sv = (ScrollView) view;
            for (int i = 0; i < sv.getChildCount(); i++) {
                View c = sv.getChildAt(i);
                if (c != null) {
                    c.setBackgroundColor(surfaceBase);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                paintScrollContainers(vg.getChildAt(i), surfaceBase);
            }
        }
    }

    private static void tintContainerTextHierarchy(ViewGroup vg, ExpressivePalette palette) {
        boolean firstText = true;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof TextView) {
                TextView tv = (TextView) c;
                if (firstText) {
                    firstText = false;
                    tv.setTextColor(palette.onSurface);
                    tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                } else {
                    tv.setTextColor(palette.onSurfaceVariant);
                }
                tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            } else if (c instanceof ViewGroup) {
                tintContainerTextHierarchy((ViewGroup) c, palette);
            }
        }
    }

    private static void tintProgressBarIfFound(View root, Context ctx, String name, ExpressivePalette palette) {
        View pb = find(root, ctx, name);
        if (pb instanceof ProgressBar) {
            ProgressBar bar = (ProgressBar) pb;
            if ("horizontalProgressBar".equals(name)) {
                ExpressiveMediaStyleKit.tintHorizontalProgressBar(
                        bar,
                        palette.primaryAccent,
                        MaterialYouColorEngine.withAlpha(palette.outlineVariant, 0x44));
            } else {
                bar.setIndeterminateTintList(ColorStateList.valueOf(palette.primaryAccent));
                ExpressiveLoadingIndicatorDrawable.install(bar, palette.primaryAccent);
            }
        }
    }

    private static View find(View root, Context ctx, String idName) {
        int id = ExpressiveMediaStyleKit.getId(ctx, idName);
        return id != 0 ? ExpressiveMediaStyleKit.findView(root, id) : null;
    }
}
