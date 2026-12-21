package app.southstar21.patches.instagram.layout.profilepicture

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/profilepicture/ViewProfilePicturePatch;"

/**
 * The profile page gets the user's full profile from the network here. Unlike the users
 * shown in feeds and lists, this one includes the full size profile picture.
 */
internal object OnUserUpdatedFromNetworkFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/profile/fragment/UserDetailFragment;",
    returnType = "V",
    parameters = listOf("L", "J", "Z", "Z", "Z"),
    strings = listOf("UserDetailFragment.onUserUpdatedFromNetworkCallback"),
)

/**
 * Instagram's class for a user, from the callback above: 459 obfuscated its name (it was
 * com.instagram.user.model.User).
 */
internal fun userClass(): String = OnUserUpdatedFromNetworkFingerprint.originalMethod.parameterTypes.first().toString()

/**
 * User's getter for any of its fields, by the hash code of the field's name. Since 459 the user
 * has no getter of its own per field: "profile_pic_url" gives the picture's url, and
 * "hd_profile_pic_url_info" the full size picture (url, width, height).
 */
internal object UserFieldGetterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I"),
    custom = { _, classDef -> classDef.type == userClass() },
)

/** The profile page's user, read live from Instagram's user store. */
internal object TabControllerUserFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/profile/fragment/UserDetailTabController;",
    parameters = listOf(),
    custom = { method, _ -> method.returnType == userClass() },
)

/** Called once a profile page's view exists, so the patch can track the page. */
internal object UserDetailFragmentOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/profile/fragment/UserDetailFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)
