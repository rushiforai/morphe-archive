package app.template.patches.mydialog.trackers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.mydialog.isRebuiltNative
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.returnEarly

/**
 * CleverTap is initialized in app-owned code, and every beacon URL it sends is
 * built from one domain answer:
 *
 * 18.6.5: `ActivityLifecycleCallback.b(app)` (auto session tracking),
 * `CleverTapRnAPI.a(app)` (RN bridge) and `CleverTapAPI.H2(extras)` (push-click
 * attribution) are no-op'd; `CtApi.h(boolean)` — the URL authority — resolves to
 * a dead loopback so residual `/a1` beacons fail instantly on the SDK's own
 * retry path.
 *
 * 18.7.0 (rebuilt): the SDK classes are renamed. `a/qw.m(Context)` is required
 * by both MainApplication and MainActivity, so it must stay intact. Instead,
 * `a/vF.c(boolean)` — the URL builder every request goes through
 * ("<domain>" + ["-spiky"] + ".clevertap-prod.com") — resolves to a dead
 * loopback like 18.6.5's CtApi.h.
 *
 * CleverTap's push receiver (CTFirebaseMessagingReceiver) is left untouched, so
 * FCM push notifications themselves keep working; only the profile/session
 * telemetry and click attribution die. The CleverTap inbox UI stays intact for
 * any cached content.
 */
@Suppress("unused")
val myDialogDisableCleverTapPatch = bytecodePatch(
    name = "Disable CleverTap",
    description = "Stops CleverTap session/activity tracking and push-click " +
        "attribution. Push notifications themselves keep working.",
    default = true,
) {
    category("Privacy")
    compatibleWith(MYDIALOG_COMPATIBILITY)

    execute {
        if (isRebuiltNative()) {
            // Keep CT_INIT_CLASS.CT_INIT_METHOD intact: MainActivity.onCreate
            // dereferences the returned configuration's `b` field immediately.
            // Nulling this factory closes the app before React renders.

            // Every CleverTap URL resolves to a dead loopback.
            val url = mutableClassDefBy(CT_URL_BUILDER_CLASS).methods.first {
                it.name == CT_URL_BUILDER_METHOD && it.returnType == "Ljava/lang/String;" &&
                    it.parameterTypes == listOf("Z")
            }
            url.clearBody()
            // Instance method: p0=this, p1=z — scratch must start at v2.
            url.ensureRegisters(3)
            url.addInstructions(
                0,
                """
                const-string v2, "127.0.0.1"
                return-object v2
                """.trimIndent(),
            )
        } else {
            // 18.6.5.
            CleverTapLifecycleInit.method.returnEarly()
            CleverTapRnInit.method.returnEarly()
            CleverTapPushTracking.method.returnEarly()

            val h = CtApiDomainResolver.method
            h.clearBody()
            h.ensureRegisters(2)
            h.addInstructions(
                0,
                """
                const-string v0, "127.0.0.1"
                return-object v0
                """.trimIndent(),
            )
        }
    }
}
