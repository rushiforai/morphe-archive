package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraEntryPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

/**
 * Points Locket's own `androidGoldSubscriptionOverride()` and
 * `androidFeatureGatesOverride()` getters at the native constants added by
 * [locketUnlockGoldPatch].
 *
 * <p>Locket's Hermes config module reads Remote Config values from a JavaScript
 * cache that is populated from bundled defaults in this build. The native
 * `getAll()` result is not delivered to that cache, so replacing the cache
 * entries there has no effect. The getters are therefore rewritten to read the
 * two switch values from `NativeModules.RNFBConfigModule`, which the native
 * patch fills synchronously before the bridge starts.
 */
internal val locketGoldRuntimePatch = resourcePatch(
    description = "Makes Locket's Gold and feature-gate getters follow Locket Extra."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketExtraEntryPatch)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)
        bytecode.replaceHermesFunctionBody(
            pattern = GOLD_GETTER,
            replacement = GOLD_GETTER_STUB,
            label = "androidGoldSubscriptionOverride()"
        )
        bytecode.replaceHermesFunctionBody(
            pattern = FEATURE_GATES_GETTER,
            replacement = FEATURE_GATES_GETTER_STUB,
            label = "androidFeatureGatesOverride()"
        )
        bundle.writeBytes(bytecode)
    }
}

private val GOLD_GETTER =
    "2900002e000002360100015c76005102010037010202c56d730091d353000102005c00".hexToByteArray()

private val GOLD_GETTER_STUB =
    "300037010000fee337020101652f3703020291d35c03".hexToByteArray()

private val FEATURE_GATES_GETTER =
    "2900002e000002360100015c76005102010037010202c56d730084d353000102005c00".hexToByteArray()

private val FEATURE_GATES_GETTER_STUB =
    "300037010000fee337020101652f3703020284d35c03".hexToByteArray()
