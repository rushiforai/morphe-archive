package semicoloncolonel.mobilestream.patches.universal.shared

import java.util.logging.Logger

private val logger = Logger.getLogger("MobileStreamPatches")

/**
 * Runs each SDK's hook in [hooks], keyed by the SDK's name, and logs which
 * ones changed the app. A hook returns false when its SDK is absent or another
 * selected patch already handles it. An app
 * with none of them is left unchanged, so selecting the patch for the wrong
 * app never stops the patch run.
 */
internal fun applySdkHooks(patch: String, hooks: Map<String, () -> Boolean>) {
    val applied = hooks.filter { (_, hook) -> hook() }.keys
    if (applied.isEmpty()) {
        logger.info("$patch: nothing was changed for ${hooks.keys.joinToString()}.")
    } else {
        logger.info("$patch: applied to ${applied.joinToString()}.")
    }
}
