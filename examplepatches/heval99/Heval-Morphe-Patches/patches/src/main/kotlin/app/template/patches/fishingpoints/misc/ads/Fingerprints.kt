package app.template.patches.fishingpoints.misc.ads

import app.morphe.patcher.Fingerprint

// The coroutine the app's ad manager launches to initialize the Google Mobile Ads SDK with the
// app's own AdMob app ID (4.8.3: ue$d.invokeSuspend). The app ID is the publisher's, so it stays
// across versions; the class and method names around it are R8-renamed and not used.
internal const val ADMOB_APP_ID = "ca-app-pub-5568998715422879~6879119544"

internal object AdsSdkInitCoroutineFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    strings = listOf(ADMOB_APP_ID),
)

// Audience Network's auto-init provider, declared in the manifest, so the class name and the
// framework onCreate override survive R8. It starts the Facebook ads SDK before Application.onCreate.
internal object AudienceNetworkProviderFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/AudienceNetworkContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)
