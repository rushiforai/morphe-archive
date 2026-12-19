package app.template.patches.tv2nyheder.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_TV2NYHEDER
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.misc.telemetry.disableBugsnagDelivery
import app.template.patches.shared.telemetry.disableGemiusAudience
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * TV 2 Nyheder reports usage to Chartbeat, Gemius and Adobe Experience Platform, and crashes to
 * Bugsnag. Chartbeat is stopped at its Tracker.setupTracker entry (both overloads), so the ping
 * service, the foreground tracker and the engagement timer never start. The Gemius audience events
 * are no-opped by the shared helper. Adobe keeps running (the wrapper still asks Identity for the
 * visitor ID and copes with an empty one) but every privacy status the app sets becomes opted-out,
 * so Analytics and Media drop their hits, Identity stops syncing and Campaign Classic does not
 * register. Bugsnag is started from NyhedscenterApplication.onCreate (since 2026.12.1-10191; before
 * that from its ContentProvider) and MainActivity reads the client later, so the SDK must keep its
 * client: instead its single HTTP delivery method reports DELIVERED at once and nothing is sent.
 * TV 2's own backend calls and the ad stack are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_TV2NYHEDER)

    execute {
        // 1. Chartbeat: both setupTracker overloads return at once.
        val tracker = mutableClassDefBy(CHARTBEAT_TRACKER)
        val setups = tracker.methods.filter {
            it.name == "setupTracker" && it.returnType == "V" && it.implementation != null
        }
        if (setups.isEmpty()) throw PatchException("Disable telemetry: no Chartbeat Tracker.setupTracker")
        setups.forEach { it.returnEarly() }

        // 2. Bugsnag: the HTTP delivery returns DELIVERED without a request.
        disableBugsnagDelivery()

        // 3. Gemius audience: the three sendEvent() implementations return at once.
        disableGemiusAudience()

        // 4. Adobe: setPrivacyStatus replaces its argument with OPT_OUT before the stock body, which
        //    writes it as the "global.privacy" configuration override (persisted, wins over the
        //    remote configuration). The app calls it at start and after every consent change.
        val setPrivacy = AdobeSetPrivacyStatusFingerprint.method
        val statusType = setPrivacy.parameterTypes.single().toString()
        classDefBy(statusType).fields.singleOrNull {
            it.name == ADOBE_OPT_OUT && it.type == statusType && AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("Disable telemetry: $statusType has no $ADOBE_OPT_OUT constant")
        // Static method with one parameter: p0 is the status argument.
        setPrivacy.addInstructionChecked(0, "sget-object p0, $statusType->$ADOBE_OPT_OUT:$statusType")
    }
}
