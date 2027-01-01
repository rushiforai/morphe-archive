package com.rov3r.patches.vsco

import app.morphe.patcher.Fingerprint

private const val MEDIA_DETAIL_VIEW = "Lcom/vsco/cam/detail/MediaDetailView;"
private const val IMAGE_MEDIA_MODEL =
    "Lco/vsco/vsn/response/models/media/image/ImageMediaModel;"

// VSCO 508+ ships with R8 name obfuscation, so most methods no longer carry their
// original names. Fingerprints below match on the defining class, signature and,
// where a signature alone is ambiguous, on string constants used by the method.

/**
 * Locates the image-binding method used to retain the active post.
 * `setUpImage` is still kept by name in 508 (it is referenced from data binding).
 */
internal object SetUpImageFingerprint : Fingerprint(
    definingClass = MEDIA_DETAIL_VIEW,
    name = "setUpImage",
    returnType = "V",
    parameters = listOf(IMAGE_MEDIA_MODEL)
)

/**
 * Formerly `showImageMenu(BottomMenuState)`. In 508 it is an obfuscated method,
 * but it is the only method on MediaDetailView taking a BottomMenuState.
 */
internal object ShowImageMenuFingerprint : Fingerprint(
    definingClass = MEDIA_DETAIL_VIEW,
    returnType = "V",
    parameters = listOf("Lcom/vsco/cam/bottommenu/BottomMenuState;")
)

internal object LithiumActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/vsco/cam/navigation/LithiumActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

/**
 * The profile header view-holder bind method. In 508 the old
 * `setHeaderProfileImage(holder, userModel)` was inlined into it.
 */
internal object ProfileHeaderBindFingerprint : Fingerprint(
    definingClass = "Lcom/vsco/cam/profile/profiles/views/ProfileHeaderDelegate;",
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;")
)

/**
 * The Spaces profile header bind method. In 508 the old
 * `setHeaderProfileImage(userModel)` was inlined into this no-arg method, which is
 * the only no-arg method on the class that underlines the external link text.
 */
internal object ProfileSpacesHeaderBindFingerprint : Fingerprint(
    definingClass = "Lcom/vsco/cam/profile/profiles/views/ProfileSpacesTabHeaderCardView;",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("<u>")
)

/**
 * Your own profile's header bind method. 508 uses a separate delegate for it,
 * so the other profile hooks never see your own photo.
 */
internal object PersonalProfileHeaderBindFingerprint : Fingerprint(
    definingClass = "Lcom/vsco/cam/profile/personalprofile/views/PersonalProfileHeaderDelegate;",
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;")
)

/**
 * VideoDetailViewModel's data-binding bind method, called from
 * VideoDetailFragment.onCreateView. It's the only method declared on the class.
 */
internal object VideoDetailViewModelBindFingerprint : Fingerprint(
    definingClass = "Lcom/vsco/cam/detail/VideoDetailViewModel;",
    returnType = "V",
    parameters = listOf(
        "Landroidx/databinding/ViewDataBinding;",
        "I",
        "Landroidx/lifecycle/LifecycleOwner;"
    )
)

/** Large image cards; the runtime hook excludes non-home-feed media models. */
internal object FeedImageBindFingerprint : Fingerprint(
    definingClass = "Lcom/vsco/cam/medialist/adapterdelegate/ImageItemAdapterDelegate;",
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "I", "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;")
)
