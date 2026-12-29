package dev.materialtidal.patches.tidal.layout.mediapages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FADING_TOOLBAR_TYPE = "Lcom/aspiro/wamp/dynamicpages/ui/widget/FadingToolbar;"
private const val ALBUM_HEADER_STATE_TYPE = "Lcom/aspiro/wamp/dynamicpages/modules/albumheader/a;"
private const val ANIMATED_ALBUM_COVER_TYPE = "Lcom/aspiro/wamp/albumcover/view/animatedcover/AnimatedAlbumCoverView;"
private const val ICON_AND_TEXT_BUTTON_TYPE = "Lcom/aspiro/wamp/widgets/IconAndTextButton;"
private const val SECONDARY_ACTION_BUTTON_TYPE = "Lcom/aspiro/wamp/widgets/SecondaryActionButton;"
private const val DOWNLOAD_SECONDARY_BUTTON_TYPE = "Lcom/aspiro/wamp/widgets/DownloadSecondaryActionButton;"
private const val FAVORITE_TRACKS_FRAGMENT_TYPE =
    "Lcom/aspiro/wamp/mycollection/subpages/favoritetracks/FavoriteTracksFragment;"
private const val OFFLINE_TOGGLE_BUTTON_TYPE = "Lcom/aspiro/wamp/widgets/OfflineToggleButton;"
private const val MY_ALBUMS_VIEW_TYPE =
    "Lcom/aspiro/wamp/mycollection/subpages/albums/myalbums/MyAlbumsView;"
private const val MY_ARTISTS_VIEW_TYPE =
    "Lcom/aspiro/wamp/mycollection/subpages/artists/myartists/MyArtistsView;"

// ---- DynamicPage (Album, Artist, Contributor, Mix) Base Fragment ----

internal object DynamicPageOnViewCreatedFingerprint : Fingerprint(
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
    strings = listOf("_recycler_view_saved_state", "displayStateManager"),
)

internal object DynamicPageOnDestroyViewFingerprint : Fingerprint(
    name = "onDestroyView",
    parameters = emptyList(),
    returnType = "V",
    strings = listOf("_recycler_view_saved_state"),
)

// ---- FadingToolbar ----

internal object FadingToolbarInitFingerprint : Fingerprint(
    definingClass = FADING_TOOLBAR_TYPE,
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    returnType = "V",
)

internal object FadingToolbarSetAlphaFingerprint : Fingerprint(
    definingClass = FADING_TOOLBAR_TYPE,
    parameters = listOf("F"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setAlpha",
            parameters = listOf("F"),
        ),
        methodCall(
            definingClass = "Landroid/graphics/drawable/Drawable;",
            name = "setAlpha",
            parameters = listOf("I"),
        ),
    ),
)

// ---- Album & Artist Header Adapter Delegates ----

internal object AlbumHeaderDelegateBindFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;"),
    returnType = "V",
    filters = listOf(
        checkCast(ALBUM_HEADER_STATE_TYPE),
        fieldAccess(type = ANIMATED_ALBUM_COVER_TYPE),
    ),
)

internal object ArtistHeaderDelegateBindFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;"),
    returnType = "V",
    filters = listOf(
        fieldAccess(type = ICON_AND_TEXT_BUTTON_TYPE),
        fieldAccess(type = SECONDARY_ACTION_BUTTON_TYPE),
        methodCall(
            definingClass = SECONDARY_ACTION_BUTTON_TYPE,
            name = "setButtonActivated",
            parameters = listOf("Z"),
        ),
        fieldAccess(
            definingClass = "Lcom/aspiro/wamp/R\$dimen;",
            name = "module_header_playback_control_height",
        ),
    ),
    custom = { method, _ ->
        val insns = method.implementation?.instructions?.toList().orEmpty()
        var secondaryFields = 0
        var hasForbiddenType = false
        for (insn in insns) {
            val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (fieldRef.type == SECONDARY_ACTION_BUTTON_TYPE) {
                secondaryFields++
            } else if (fieldRef.type == ANIMATED_ALBUM_COVER_TYPE || fieldRef.type == DOWNLOAD_SECONDARY_BUTTON_TYPE) {
                hasForbiddenType = true
                break
            }
        }
        !hasForbiddenType && secondaryFields >= 4
    },
)

// ---- My Tracks (FavoriteTracksFragment) ----

internal object FavoriteTracksOnViewCreatedFingerprint : Fingerprint(
    definingClass = FAVORITE_TRACKS_FRAGMENT_TYPE,
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)

internal object FavoriteTracksOnDestroyViewFingerprint : Fingerprint(
    definingClass = FAVORITE_TRACKS_FRAGMENT_TYPE,
    name = "onDestroyView",
    parameters = emptyList(),
    returnType = "V",
)

internal object FavoriteTracksOnCreateOptionsMenuFingerprint : Fingerprint(
    definingClass = FAVORITE_TRACKS_FRAGMENT_TYPE,
    name = "onCreateOptionsMenu",
    parameters = listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;"),
    returnType = "V",
)

internal object FavoriteTracksUpdateMenuVisibilityFingerprint : Fingerprint(
    definingClass = FAVORITE_TRACKS_FRAGMENT_TYPE,
    parameters = listOf("Z"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/appcompat/widget/Toolbar;",
            name = "getMenu",
        ),
    ),
)

internal object FavoriteTracksShowHeaderFingerprint : Fingerprint(
    definingClass = FAVORITE_TRACKS_FRAGMENT_TYPE,
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setVisibility",
            parameters = listOf("I"),
        ),
    ),
    custom = { method, _ ->
        val insns = method.implementation?.instructions?.toList().orEmpty()
        val hasVisibleConst = insns.any { insn ->
            insn.opcode == Opcode.CONST_4 && (insn as? NarrowLiteralInstruction)?.narrowLiteral == 0
        }
        val hasConstraintLayoutRef = insns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference
            (insn.opcode == Opcode.CHECK_CAST && (ref as? TypeReference)?.type == "Landroidx/constraintlayout/widget/ConstraintLayout;") ||
                (insn.opcode == Opcode.IGET_OBJECT && (ref as? FieldReference)?.type == "Landroidx/constraintlayout/widget/ConstraintLayout;")
        }
        hasVisibleConst && hasConstraintLayoutRef
    },
)

internal object FavoriteTracksSetOfflineCheckedFingerprint : Fingerprint(
    definingClass = FAVORITE_TRACKS_FRAGMENT_TYPE,
    parameters = listOf("Z"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/appcompat/widget/SwitchCompat;",
            name = "setChecked",
            parameters = listOf("Z"),
        ),
    ),
    custom = { method, _ ->
        val insns = method.implementation?.instructions?.toList().orEmpty()
        insns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference
            (insn.opcode == Opcode.CHECK_CAST && (ref as? TypeReference)?.type == OFFLINE_TOGGLE_BUTTON_TYPE) ||
                (insn.opcode == Opcode.IGET_OBJECT && (ref as? FieldReference)?.type == OFFLINE_TOGGLE_BUTTON_TYPE)
        }
    },
)

// ---- My Albums & My Artists Collection Pages ----

internal object MyAlbumsViewOnViewCreatedFingerprint : Fingerprint(
    definingClass = MY_ALBUMS_VIEW_TYPE,
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)

internal object MyArtistsViewOnViewCreatedFingerprint : Fingerprint(
    definingClass = MY_ARTISTS_VIEW_TYPE,
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
)

// ---- Compose Profile / Artist Page v2 ----

private const val PROFILE_SCREEN_KT_TYPE = "Lcom/tidal/android/feature/profile/ui/v2/ProfileScreenKt;"
private const val PROFILE_HEADER_VIEW_KT_TYPE =
    "Lcom/tidal/android/feature/profile/ui/v2/composables/ProfileHeaderViewKt;"

internal object ProfileHeaderViewFingerprint : Fingerprint(
    definingClass = PROFILE_HEADER_VIEW_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.composables.ProfileHeaderView (ProfileHeaderView.kt:99)"),
    ),
)

internal object ProfileCircularActionFingerprint : Fingerprint(
    definingClass = PROFILE_HEADER_VIEW_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.composables.CircularAction (ProfileHeaderView.kt:729)"),
    ),
)

internal object ProfileScreenContentFingerprint : Fingerprint(
    definingClass = PROFILE_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.ProfileScreen (ProfileScreen.kt:96)"),
    ),
)

internal object ProfileTopBarFingerprint : Fingerprint(
    definingClass = PROFILE_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.ProfileTopBar (ProfileScreen.kt:230)"),
    ),
)

internal object ProfileTabsRowLambdaFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.composables.ProfileTabsRow.<anonymous> (ProfileTabsRow.kt:42)"),
    ),
)

internal object ProfilePageThemeLambdaFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.ProfilePageTheme.<anonymous> (ProfilePageTheme.kt:29)"),
    ),
)

internal object ProfileSecondaryActionFingerprint : Fingerprint(
    definingClass = PROFILE_HEADER_VIEW_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.composables.SecondaryAction (ProfileHeaderView.kt:644)"),
    ),
)

internal object ProfileAppBarIconFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.profile.ui.v2.AppBarIcon (ProfileScreen.kt:", StringComparisonType.STARTS_WITH),
    ),
)

// ---- Compose Collection Screen (MyCollectionScreenKt) ----

private const val MY_COLLECTION_SCREEN_KT_TYPE =
    "Lcom/aspiro/wamp/mycollectionscreen/presentation/MyCollectionScreenKt;"

internal object MyCollectionItemsFingerprint : Fingerprint(
    definingClass = MY_COLLECTION_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.MyCollectionItems (MyCollectionScreen.kt:301)"),
    ),
)

internal object MyCollectionAppBarIconFingerprint : Fingerprint(
    definingClass = MY_COLLECTION_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.AppBarIcon (MyCollectionScreen.kt:499)"),
    ),
)

internal object MyCollectionToolbarActionsFingerprint : Fingerprint(
    definingClass = MY_COLLECTION_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.MyCollectionToolbarActions (MyCollectionScreen.kt:453)"),
    ),
)

internal object MyCollectionTopBarTitleLambdaFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(
            "com.aspiro.wamp.mycollectionscreen.presentation.ComposableSingletons\$MyCollectionScreenKt.",
            StringComparisonType.STARTS_WITH,
        ),
        fieldAccess(
            definingClass = "Lcom/aspiro/wamp/R\$string;",
            name = "collection_title",
        ),
    ),
)

internal object AvatarProfileIconFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.catalogue.ui.composables.AvatarProfileIcon (ProfileIcon.kt:108)"),
    ),
)

internal object WaveAvatarAbbreviationFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/wave2/components/atoms/WaveAvatarKt;",
    returnType = "V",
    filters = listOf(
        string("com.tidal.wave2.components.atoms.AbbreviationInTheCircle (WaveAvatar.kt:302)"),
    ),
)

internal object RecentActivityAlbumArtworkFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.recentactivity.AlbumGridItemCell.<anonymous> (RecentActivityItem.kt:157)"),
    ),
)

internal object RecentActivityMixArtworkFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.recentactivity.MixGridItemCell.<anonymous> (RecentActivityItem.kt:222)"),
    ),
)

internal object RecentActivityPlaylistArtworkFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.recentactivity.PlaylistGridItemCell.<anonymous> (RecentActivityItem.kt:251)"),
    ),
)

internal object RecentActivityTrackArtworkFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.aspiro.wamp.mycollectionscreen.presentation.recentactivity.TrackGridItemCell.<anonymous> (RecentActivityItem.kt:285)"),
    ),
)

// Compose SaveForLater, Purchases, and Activity Inbox screen fingerprints

internal const val SAVE_FOR_LATER_SCREEN_KT_TYPE =
    "Lcom/tidal/android/feature/saveforlater/ui/SaveForLaterScreenKt;"
internal const val PURCHASES_SCREEN_KT_TYPE =
    "Lcom/tidal/android/feature/marketplace/ui/paygating/purchases/PurchasesScreenKt;"
internal const val ACTIVITY_ROW_KT_TYPE =
    "Lcom/tidal/android/feature/activity/ui/ActivityRowKt;"
internal const val ACTIVITY_CONTENT_VIEW_KT_TYPE =
    "Lcom/tidal/android/feature/activity/ui/ActivityContentViewKt;"

internal object SaveForLaterScreenScaffoldFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.saveforlater.ui.SaveForLaterScreen.<anonymous> (SaveForLaterScreen.kt:92)"),
    ),
)

internal object SaveForLaterBackButtonFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.saveforlater.ui.SaveForLaterScreen.<anonymous>.<anonymous>.<anonymous> (SaveForLaterScreen.kt:109)"),
    ),
)

internal object SaveForLaterFilterChipFingerprint : Fingerprint(
    definingClass = SAVE_FOR_LATER_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.saveforlater.ui.FilterChip (SaveForLaterScreen.kt:306)"),
    ),
)

internal object SaveForLaterItemArtworkFingerprint : Fingerprint(
    definingClass = SAVE_FOR_LATER_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.saveforlater.ui.SaveForLaterItemArtwork (SaveForLaterScreen.kt:379)"),
    ),
)

internal object SaveForLaterItemRowFingerprint : Fingerprint(
    definingClass = SAVE_FOR_LATER_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.saveforlater.ui.SaveForLaterItemRow (SaveForLaterScreen.kt:338)"),
    ),
)

internal object SaveForLaterLoadingFingerprint : Fingerprint(
    definingClass = SAVE_FOR_LATER_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.saveforlater.ui.LoadingContent (SaveForLaterScreen.kt:143)"),
    ),
)

internal object PurchasesScreenScaffoldFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.marketplace.ui.paygating.purchases.PurchasesScreen.<anonymous> (PurchasesScreen.kt:81)"),
    ),
)

internal object PurchasesBackButtonFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.marketplace.ui.paygating.purchases.PurchasesScreen.<anonymous>.<anonymous>.<anonymous> (PurchasesScreen.kt:101)"),
    ),
)

internal object PurchasesRowFingerprint : Fingerprint(
    definingClass = PURCHASES_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.marketplace.ui.paygating.purchases.PurchaseRow (PurchasesScreen.kt:256)"),
    ),
)

internal object PurchasesTabsFingerprint : Fingerprint(
    definingClass = PURCHASES_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.marketplace.ui.paygating.purchases.PurchasesTabs (PurchasesScreen.kt:171)"),
    ),
)

internal object PurchasesLoadingFingerprint : Fingerprint(
    definingClass = PURCHASES_SCREEN_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.marketplace.ui.paygating.purchases.PurchasesLoading (PurchasesScreen.kt:143)"),
    ),
)

internal object ActivityArtworkFingerprint : Fingerprint(
    definingClass = ACTIVITY_ROW_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.activity.ui.ActivityArtwork (ActivityRow.kt:", StringComparisonType.STARTS_WITH),
    ),
)

internal object ActivityRowFingerprint : Fingerprint(
    definingClass = ACTIVITY_ROW_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.activity.ui.ActivityRow (ActivityRow.kt:", StringComparisonType.STARTS_WITH),
    ),
)

internal object ActivityLoadingFingerprint : Fingerprint(
    definingClass = ACTIVITY_CONTENT_VIEW_KT_TYPE,
    returnType = "V",
    filters = listOf(
        string("com.tidal.android.feature.activity.ui.ActivityLoading (ActivityContentView.kt:", StringComparisonType.STARTS_WITH),
    ),
)

internal object ActivityTabsContentFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.tidal.android.feature.activity.ui.ActivityScreen.<anonymous>.<anonymous> (ActivityScreen.kt:", StringComparisonType.STARTS_WITH),
    ),
)

// ---- MediaItemViewHolder (Favorite Tracks / Liked Songs & Downloaded Tracks rows) ----

internal object MediaItemViewHolderBindForCoversFingerprint : Fingerprint(
    parameters = listOf("Lcom/aspiro/wamp/model/MediaItem;"),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            definingClass = "this",
            opcode = Opcode.IPUT_OBJECT,
            type = "Lcom/aspiro/wamp/model/MediaItem;",
        ),
        fieldAccess(type = "Lcom/tidal/android/resources/widget/PlaybackTitleTextView;"),
        methodCall(
            definingClass = "Lcom/aspiro/wamp/model/MediaItem;",
            name = "getDisplayTitle",
        ),
    ),
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/aspiro/wamp/model/Availability\$MediaItem;" }
    },
)
