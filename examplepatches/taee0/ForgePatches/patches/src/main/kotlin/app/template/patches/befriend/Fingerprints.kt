package app.template.patches.befriend

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Finds the method that decodes the roles from the JWT token.
 *
 * The method is static, takes the token String and returns a Set of Role.
 * It contains the unique strings "roles" and "decode(...)".
 */
internal object DecodeRolesFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/util/Set;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("decode(...)"),
        string("roles")
    )
)

/**
 * Finds the click handler of the capture button on the pose verification camera screen.
 *
 * This is the synthetic lambda `VerifyCameraFragment.onViewCreated$lambda$5`, which takes a
 * photo with CameraX and saves it as `verify_<timestamp>.jpg` in the cache directory.
 */
internal object CaptureButtonFingerprint : Fingerprint(
    definingClass = "Lcom/guppir/swipr/ui/verify/VerifyCameraFragment;",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lcom/guppir/swipr/ui/verify/VerifyCameraFragment;", "Landroid/view/View;"),
    filters = listOf(
        string("verify_"),
        string(".jpg")
    )
)

/**
 * Finds `GoogleIdTokenRequestOptions.Builder.setSupported(boolean)`.
 *
 * The app calls this with `false`, which makes MicroG answer the One Tap
 * request with an internal error instead of a sign-in PendingIntent.
 */
internal object GoogleIdTokenSupportedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/auth/api/identity/c;",
    name = "b",
    returnType = "V",
    parameters = listOf()
)

/**
 * Finds `GoogleSignatureVerifier.zza(PackageInfo, boolean)`.
 *
 * This is the "is this package signed by Google?" check that the Play services
 * library bundled in the app runs against the Play services package. MicroG is
 * signed with its own key, so the check fails and every Play services API
 * answers with SERVICE_INVALID (9), which also breaks One Tap sign-in.
 */
internal object GoogleSignatureVerifierFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "zza",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z")
)

/**
 * Finds `GoogleSignatureVerifier.isUidGoogleSigned(int)`.
 *
 * Same check as [GoogleSignatureVerifierFingerprint], but for a whole uid.
 * Used by the bundled measurement library.
 */
internal object IsUidGoogleSignedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "isUidGoogleSigned",
    returnType = "Z",
    parameters = listOf("I")
)

/**
 * Finds `ChatRoomViewModel.sendReadReceiptIfNeeded(Message, String)`.
 *
 * The only caller of `ChatService.sendReadReceipt()` (`POST v2/conversations/lastReadTimestamps`),
 * which is what makes the other side see the message as read.
 */
internal object SendReadReceiptFingerprint : Fingerprint(
    definingClass = "Lcom/guppir/swipr/ui/chatroom/ChatRoomViewModel;",
    name = "sendReadReceiptIfNeeded",
    returnType = "V",
    parameters = listOf("Lcom/guppir/swipr/model/internal/Message;", "Ljava/lang/String;")
)

/**
 * Finds the primary constructor of `ShowOnlineRequest(boolean showOnline)`.
 *
 * The request body of `PUT v3/profiles/show-online`.
 */
internal object ShowOnlineRequestCtorFingerprint : Fingerprint(
    definingClass = "Lcom/guppir/swipr/model/request/ShowOnlineRequest;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z")
)

/**
 * Finds `VisibilityControlActivity.setupToggles()`.
 *
 * Called from `onCreate` right after the layout is inflated; it is the screen that holds the
 * "show online status" switch.
 */
internal object SetupTogglesFingerprint : Fingerprint(
    definingClass = "Lcom/guppir/swipr/ui/VisibilityControlActivity;",
    name = "setupToggles",
    returnType = "V",
    parameters = listOf()
)

/**
 * Finds `ProfileResponse.getShowOnline()`.
 *
 * The server-side "show online status" flag, read by the Visibility Control screen.
 */
internal object ShowOnlineGetterFingerprint : Fingerprint(
    definingClass = "Lcom/guppir/swipr/model/response/ProfileResponse;",
    name = "getShowOnline",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf()
)

/**
 * Finds `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)`.
 *
 * The single entry point every Play services API uses to ask "is Play services
 * usable?". Besides the signature check it also compares the Play Store
 * certificate with the Play services certificate, which never matches for
 * MicroG. Returning 0 (SUCCESS) short-circuits all of it.
 */
internal object IsGooglePlayServicesAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)
