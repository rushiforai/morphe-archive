/*
 * Google Flow (com.google.android.apps.labs.whisk) - remove Google One upsell flows.
 *
 * The app ships the Google One SDK (billingclient 9.2.1, libraries.subscriptions) and a
 * dedicated activity — com.google.android.flutter.plugins.googleone.GoogleOneFlowActivity —
 * that renders the subscription/upgrade/storage-purchase CTA. When Dart calls
 * GoogleOneApi.launch/launchWithUrl/launchWithPromoApiCta/launchWithG1Cta, this activity
 * is started with the CTA protobuf bytes; it renders the purchase UI and returns the result
 * via the 'flutter_googleone' MethodChannel.
 *
 * The activity class is NOT obfuscated (it ships under its real package path), so it can be
 * addressed directly. The patch stubs onCreate to immediately call finish(), so:
 *
 *   - the purchase/upgrade UI never renders
 *   - the activity result fires immediately (RESULT_CANCELLED)
 *   - Dart receives the cancellation callback and proceeds normally
 *
 * This is the "user pressed back" path, which is already a first-class flow:
 * GoogleOneFlowActivity.onBackPressed sends "User cancelled the flow." as the failure message.
 * The patch makes every launch behave as an instant cancel.
 *
 * What this does NOT do:
 *   - It does not suppress the G1 promo eligibility checks (those run in Dart and are
 *     gated by Phenotype flags enableG1DynamicPromos/enableG1PromoAlerts). Those flags
 *     can be overridden via the Phenotype flag_override_store from Dart, no smali needed.
 *   - It does not remove the "Add credits" / "Upgrade" menu entries (those are string
 *     anchors for the enclosing boolean checks in Dart AOT, not Java).
 *   - It does not disable the Workspace business upsell (WsRouterActivity etc.) — those
 *     are separate activities that can be disabled in the manifest if needed.
 *
 * Play Billing is already code-dead in this build: R8 stripped BillingClient$Builder and
 * every launchBillingFlow/queryPurchasesAsync call site. Only Purchase/SkuDetails types
 * survive. So there is no in-app purchase path to patch — the Google One flow is the only
 * monetisation surface, and this patch kills it cleanly.
 */
package app.morphe.patches.whisk

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val COMPATIBLE_PACKAGE = "com.google.android.apps.labs.whisk"

/**
 * GoogleOneFlowActivity — NOT obfuscated.
 * com.google.android.flutter.plugins.googleone.GoogleOneFlowActivity
 */
private const val GOOGLE_ONE_FLOW_ACTIVITY =
    "Lcom/google/android/flutter/plugins/googleone/GoogleOneFlowActivity;"

private const val ON_CREATE = "onCreate"
private const val ON_CREATE_DESC = "(Landroid/os/Bundle;)V"

/**
 * Locates GoogleOneFlowActivity.onCreate and stubs it to immediately finish().
 *
 * finish() is Activity.finish(), which closes the activity before any purchase UI renders.
 * The Dart side receives an instant cancellation callback.
 */
private fun BytecodePatchContext.stubGoogleOneFlow() {
    val cls = mutableClassDefByOrNull(GOOGLE_ONE_FLOW_ACTIVITY)
        ?: error("GoogleOneFlowActivity not found in this build")

    val onCreate = cls.methods.firstOrNull {
        it.name == ON_CREATE && it.parameterTypes.size == 1
    } ?: error("onCreate not found on $GOOGLE_ONE_FLOW_ACTIVITY")

    // Replace the body with: invoke-virtual/range {p0 .. p0}, ...Activity;->finish()V; return-void
    // Use invoke-virtual/range because .locals=15 means p0=register 16, beyond invoke-virtual's v0-v15 limit.
    val total = onCreate.instructions.size
    onCreate.removeInstructions(0, total)
    onCreate.clearTryBlocks()
    onCreate.addInstruction(0, "invoke-virtual/range {p0 .. p0}, Landroid/app/Activity;->finish()V")
    onCreate.addInstruction(1, "return-void")
}


private fun MutableMethod.clearTryBlocks() {
    val impl = this.implementation ?: return
    try {
        var cls: Class<*>? = impl::class.java
        while (cls != null) {
            try {
                val f = cls.getDeclaredField("tryBlocks")
                f.isAccessible = true
                (f.get(impl) as? MutableList<*>)?.clear()
                return
            } catch (nsf: NoSuchFieldException) {
                cls = cls.superclass
            }
        }
    } catch (e: Exception) {
        // best effort
    }
}

@Suppress("unused")
val removeGoogleOneUpsells: Patch = bytecodePatch(
    name = "Remove Google One upsells",
    description = "Prevents the Google One subscription/upgrade/storage-purchase flow from ever " +
        "rendering. GoogleOneFlowActivity.onCreate is stubbed to immediately finish(), so every " +
        "launch behaves as an instant user-cancel. Does not remove menu entries or promo banners " +
        "(those are Dart-side, gated by Phenotype flags).",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        stubGoogleOneFlow()
    }
}
