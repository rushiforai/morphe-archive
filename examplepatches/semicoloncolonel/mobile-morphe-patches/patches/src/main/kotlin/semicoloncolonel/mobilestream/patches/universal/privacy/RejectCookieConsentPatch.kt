package semicoloncolonel.mobilestream.patches.universal.privacy

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.shared.privacy.rejectOneTrustConsent
import semicoloncolonel.mobilestream.patches.shared.privacy.rejectSourcepointConsent
import semicoloncolonel.mobilestream.patches.universal.shared.applySdkHooks
import java.util.logging.Logger

// Universal: answers whichever consent SDK the app bundles with "Reject all"
// (see shared/privacy/RejectOneTrustConsent.kt and
// RejectSourcepointConsent.kt). An app with neither is left unchanged.
//
// Some apps have their own consent patch, which hooks the app's own layer
// instead of the SDK and can answer differently: Al Jazeera keeps the
// Functional category on so embedded posts load. When one of those is also
// selected, the app's patch handles that SDK and this one leaves it alone.
// The check runs in finalize, after every selected patch has run, so it sees
// the app's patch whichever order the two run in.

private val logger = Logger.getLogger("MobileStreamPatches")

private const val EXTENSION_PACKAGE = "Lsemicoloncolonel/mobilestream/extension/"

// The extension classes that the app-specific consent patches call from the
// app's code. Add a new app-specific OneTrust or Sourcepoint patch here.
private val ONETRUST_APP_PATCHES = setOf(
    "${EXTENSION_PACKAGE}aljazeera/OneTrustConsent;",
    "${EXTENSION_PACKAGE}cspan/CookieConsent;",
    "${EXTENSION_PACKAGE}reuters/OneTrustConsent;",
)
private val SOURCEPOINT_APP_PATCHES = setOf(
    "${EXTENSION_PACKAGE}wsj/CookieConsent;",
)

// BBC News answers Sourcepoint's queue with inline code in the SDK itself:
// renderNextMessageIfAny calls rejectAll.
private const val SOURCEPOINT_CORE = "Lcom/sourcepoint/cmplibrary/SpConsentLibMobileCore;"

private fun BytecodePatchContext.appCalls(extensionClasses: Set<String>): Boolean {
    var found = false
    classDefForEach { classDef ->
        if (found || classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        found = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass in
                    extensionClasses
            } == true
        }
    }
    return found
}

private fun BytecodePatchContext.sourcepointAnsweredInline(): Boolean =
    classDefByOrNull(SOURCEPOINT_CORE)?.methods?.firstOrNull { it.name == "renderNextMessageIfAny" }
        ?.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == SOURCEPOINT_CORE && reference.name == "rejectAll"
        } == true

// True when the app's own consent patch already handles [sdk].
private fun handledByAppPatch(sdk: String, handled: Boolean): Boolean {
    if (handled) logger.info("Reject cookie consent: the app's own consent patch handles $sdk, so it was left alone.")
    return handled
}

@Suppress("unused")
val rejectCookieConsentPatch = bytecodePatch(
    name = "Reject cookie consent",
    description = "Answers the cookie and privacy banner with \"Reject all\" before it is shown, in apps that " +
        "use OneTrust or Sourcepoint. Choices made later in the app's privacy settings are kept. " +
        "Apps without them are left unchanged.",
    default = false,
) {
    category("Universal")
    extendWith("extensions/extension.mpe")

    finalize {
        applySdkHooks(
            "Reject cookie consent",
            mapOf(
                "OneTrust" to {
                    !handledByAppPatch("OneTrust", appCalls(ONETRUST_APP_PATCHES)) && rejectOneTrustConsent()
                },
                "Sourcepoint" to {
                    !handledByAppPatch(
                        "Sourcepoint",
                        appCalls(SOURCEPOINT_APP_PATCHES) || sourcepointAnsweredInline(),
                    ) && rejectSourcepointConsent()
                },
            ),
        )
    }
}
