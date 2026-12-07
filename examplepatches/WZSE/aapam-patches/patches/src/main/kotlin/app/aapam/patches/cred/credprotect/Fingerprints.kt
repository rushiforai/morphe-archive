package app.aapam.patches.cred.credprotect

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Navigation coroutine lambda (`Navigator$1.invokeSuspend`) that receives every
 * `NavigationData` event before forwarding it to `MutableSharedFlow`.
 */
internal object NavigatorSuspendLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        "Navigator",
        "WebView provider unavailable; skipping ",
    ),
)

/**
 * Navigator extension helper that logs `"cred_protect_custom_load"` and posts
 * `CredProtectOptInFragment`'s `NavigationData` onto `Navigator`.
 */
internal object CredProtectCustomLoadNavFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf(
        "cred_protect_custom_load",
        "source",
    ),
)

/**
 * `NavigationData` subclass identifying the Hidden Charges CRED Protect screen.
 */
internal object HiddenChargesNavDataFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("CPHiddenCharges"),
)

/**
 * `NavigationData` subclass identifying the CRED Protect relink screen.
 */
internal object CredProtectRelinkNavDataFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("CredProtectRelink"),
)

/**
 * `NavigationData` subclass identifying the headless CRED Protect auth screen
 * used by Flutter (`CardManagementPigeon`, `NetworthPigeon`).
 */
internal object CredProtectHeadlessNavDataFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("CredProtectHeadless"),
)

/**
 * `NavigationData` subclass identifying `LinkEmailListDialog` (`"EmailSelectionList"`),
 * shown to link a Gmail account for CRED Protect after card linking or relink flows.
 */
internal object EmailSelectionListNavDataFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("EmailSelectionList"),
)

/**
 * `CardManagementPigeon.CardsHandler` setup method registering
 * `getCpConsentShownStatus`.
 */
internal object CardManagementPigeonSetupFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "dev.flutter.pigeon.card_management.CardsHandler.getCpConsentShownStatus",
        "dev.flutter.pigeon.card_management.CardsHandler.fetchHomeHeaders",
    ),
)

/**
 * `CardManagementPigeon.CredProtectHostApi.triggerAuth` Pigeon channel setup.
 */
internal object CredProtectHostApiSetupFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("dev.flutter.pigeon.card_management.CredProtectHostApi.triggerAuth"),
)

/**
 * `GrowthPigeons.OnboardingCredProtectHostApi.triggerAuth` Pigeon channel setup.
 */
internal object OnboardingCredProtectHostApiSetupFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("dev.flutter.pigeon.growth.OnboardingCredProtectHostApi.triggerAuth"),
)

/**
 * `NetworthPigeon.SgbCredProtectHostApi.triggerAuth` Pigeon channel setup.
 */
internal object SgbCredProtectHostApiSetupFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("dev.flutter.pigeon.networth.SgbCredProtectHostApi.triggerAuth"),
)

/**
 * `PortalHelperPigeons` binary/cache response builder (`build()` checking `"Nonnull field \"bytes\" is null."`).
 */
internal object PortalBytesResponseBuilderFingerprint : Fingerprint(
    parameters = emptyList(),
    strings = listOf("Nonnull field \"bytes\" is null."),
)

/**
 * `CredProtectAuthorizationHelper` default implementation (`DefaultImpls`) for
 * Google Sign-In / Gmail (`gmail.readonly`) authorization.
 */
internal object CredProtectAuthGoogleOnlyFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "Authorization already in progress, ignoring duplicate request",
        "Fragment not attached, skipping authorization request",
    ),
)

/**
 * `NetworkManager` MethodChannel handler (`onRtlPropertiesChanged`) that forwards
 * OkHttp/Retrofit `ResponseBody` strings and byte arrays back to Flutter.
 */
internal object NetworkManagerHandlerFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "is_proto_request",
        "use_new_exception",
        "multipart_post",
    ),
)
