package app.template.patches.tv2nyheder.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// TV 2 Nyheder reports usage to Chartbeat, Gemius audience measurement and Adobe Experience Platform
// (Analytics, Media, Identity, Lifecycle, Campaign Classic), and crashes to Bugsnag.
//   - Chartbeat starts from Tracker.setupTracker (the app's own wrapper calls it), which starts the
//     ping service, the foreground tracker and the engagement timer. Tracker keeps its name.
//   - Gemius is handled by the shared disableGemiusAudience (its event classes keep their names).
//   - Adobe: the app's wrapper sets the privacy status to opted-in at start and after every consent
//     change. Every Adobe extension that sends anything obeys that status, so it is forced to
//     opted-out where the SDK applies it (MobileCore.setPrivacyStatus, R8-renamed).
//   - Bugsnag is handled by the shared disableBugsnagDelivery (its HTTP delivery is found by shape).

/** The Chartbeat tracker whose setupTracker overloads start every reporter. */
internal const val CHARTBEAT_TRACKER = "Lcom/chartbeat/androidsdk/Tracker;"

/** The Adobe privacy enum constant every extension treats as "send nothing". */
internal const val ADOBE_OPT_OUT = "OPT_OUT"

// MobileCore.setPrivacyStatus(MobilePrivacyStatus): static, void, one parameter, with the SDK's own
// null-argument log line and the "global.privacy" configuration key it writes.
internal object AdobeSetPrivacyStatusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("setPrivacyStatus failed - privacyStatus is null.", "global.privacy"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)
