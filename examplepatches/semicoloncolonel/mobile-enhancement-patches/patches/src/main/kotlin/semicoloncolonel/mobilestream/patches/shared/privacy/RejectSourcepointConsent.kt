package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import semicoloncolonel.mobilestream.patches.shared.misc.callsExtension
import semicoloncolonel.mobilestream.patches.shared.misc.prependGate

// Rejects Sourcepoint consent in any app that bundles Sourcepoint's Android
// SDK (com.sourcepoint.cmplibrary), as rejectOneTrustConsent() does for
// OneTrust. The "Reject cookie consent" patch calls it. The SDK's classes
// keep their names because it is a library.
//
// The SDK queues the consent messages due for the user and draws them one at
// a time. The hook goes where it takes the next one from the queue, so each
// queued message is answered with the SDK's public rejectAll(campaign) and
// none is drawn. The privacy manager the user opens from the app's settings
// is loaded another way and still opens.
//
//   - SpConsentLibMobileCore.renderNextMessageIfAny() (7.x on mobile-core;
//     Bumble 5.495.0)
//   - SpConsentLibImpl.moveToNextCampaign(Queue, ...) (older 7.x; Bumble For
//     Friends 5.439.0)
//
// Untested on a device: Sourcepoint only sends a message to users in a
// region its campaigns cover (GDPR in the EU and UK, US state laws in the
// US). Bumble also has its own consent screen, which is not touched.

private const val MOBILE_CORE = "Lcom/sourcepoint/cmplibrary/SpConsentLibMobileCore;"
private const val LEGACY = "Lcom/sourcepoint/cmplibrary/SpConsentLibImpl;"
private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/shared/privacy/SourcepointConsent;"

/**
 * Hooks Sourcepoint in the app. Returns false when the app does not bundle a
 * known Sourcepoint SDK. Does nothing when another selected patch already
 * hooked it.
 */
internal fun BytecodePatchContext.rejectSourcepointConsent(): Boolean {
    val present = listOf(MOBILE_CORE, LEGACY).filter { classDefByOrNull(it) != null }
    if (present.isEmpty()) return false
    if (present.any { callsExtension(it, EXTENSION) }) return true
    var hooks = 0

    mutableClassDefByOrNull(MOBILE_CORE)?.methods?.firstOrNull {
        it.name == "renderNextMessageIfAny" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }?.let { method ->
        method.prependGate(
            """
                invoke-static { p0 }, $EXTENSION->rejectQueuedMessages(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :msp_orig
                return-void
            """,
        )
        hooks++
    }

    mutableClassDefByOrNull(LEGACY)?.methods?.firstOrNull {
        it.name == "moveToNextCampaign" && it.returnType == "V" &&
            it.parameterTypes.firstOrNull()?.toString() == "Ljava/util/Queue;"
    }?.let { method ->
        method.prependGate(
            """
                invoke-static { p0, p1 }, $EXTENSION->rejectQueuedCampaigns(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :msp_orig
                return-void
            """,
        )
        hooks++
    }

    if (hooks == 0) {
        throw PatchException("Sourcepoint's message queue was not found; this Sourcepoint version is not supported.")
    }
    return true
}
