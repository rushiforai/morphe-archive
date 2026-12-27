/*
 * Google Flow (com.google.android.apps.labs.whisk) - remove Workspace upsell.
 *
 * The app ships the Google Workspace growth library under
 * com.google.ccc.hosted.growth.android.ws.lib, with four activities:
 *
 *   WsRouterActivity      — the ONLY self-exported component beyond MainActivity;
 *                           handles google-wsa://workspace.google.com/business/signup/deeplink
 *   WsSignupActivity      — Workspace signup UI (not exported)
 *   WsUpgradeActivity     — Workspace upgrade UI (not exported)
 *   WsMwebUpgradeActivity  — MWeb upgrade UI (not exported)
 *
 * WsRouterActivity is NOT obfuscated and extends Lnyk; (a FragmentActivity base).
 * Stubbing its onCreate to immediately finish() prevents the Workspace signup/upgrade
 * flow from ever rendering. The deep-link still resolves but the activity closes
 * instantly — the Dart side receives a cancel result.
 *
 * ANCHORING: direct class name — com.google.ccc.hosted.growth.android.ws.lib is
 * a Google SDK package, not obfuscated by R8.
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

private const val WS_ROUTER_ACTIVITY =
    "Lcom/google/ccc/hosted/growth/android/ws/lib/deeplink/WsRouterActivity;"

private const val ON_CREATE = "onCreate"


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
val removeWorkspaceUpsell: Patch = bytecodePatch(
    name = "Remove Workspace upsell",
    description = "Stubs WsRouterActivity.onCreate to immediately finish(). Prevents the Google " +
        "Workspace business signup/upgrade flow from ever rendering. The google-wsa:// deep link " +
        "still resolves but the activity closes instantly.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        val cls = mutableClassDefByOrNull(WS_ROUTER_ACTIVITY)
            ?: error("WsRouterActivity not found in this build")

        val onCreate = cls.methods.firstOrNull {
            it.name == ON_CREATE && it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Landroid/os/Bundle;"
        } ?: error("onCreate not found on $WS_ROUTER_ACTIVITY")

        val total = onCreate.instructions.size
        onCreate.removeInstructions(0, total)
        onCreate.clearTryBlocks()
        onCreate.addInstruction(0, "invoke-virtual {p0}, Landroid/app/Activity;->finish()V")
        onCreate.addInstruction(1, "return-void")
    }
}
