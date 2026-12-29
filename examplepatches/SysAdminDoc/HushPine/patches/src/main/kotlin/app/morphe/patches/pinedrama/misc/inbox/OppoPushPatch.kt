/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.inbox

import app.morphe.patcher.Fingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.registerForBuildDetails
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.shared.compat.AppCompatibilities

/** PineDrama's adapter for OPPO's HeyTap push, kept by name since its push SDK loads it from a string. */
internal const val OPPO_PUSH_ADAPTER = "Lcom/coloros/OpPushAdapter;"
internal const val OPPO_PUSH_EXTENSION = "Lapp/morphe/extension/pinedrama/inbox/OppoPush;"
private const val OPPO_PUSH_PATCH = "Fix notifications on OPPO, OnePlus and realme"

/**
 * Whether this phone has OPPO's push service, asked when PineDrama lists the push services it can
 * take for its server and before each registration. It calls HeytapPushManager.isSupportPush.
 */
internal object OppoPushAvailableFingerprint : Fingerprint(
    definingClass = OPPO_PUSH_ADAPTER,
    name = "isPushAvailable",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "I"),
)

/** PineDrama's registration with OPPO's push service, which uploads the token it gets back. */
internal object OppoPushRegisterFingerprint : Fingerprint(
    definingClass = OPPO_PUSH_ADAPTER,
    name = "registerPush",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
)

/**
 * PineDrama carries TikTok's push SDK, OPPO's HeyTap channel included (type 10, "op"). OPPO's
 * service delivers only to the app as its maker signed it, so on OPPO, OnePlus and realme phones
 * the pushes routed there never reach a patched copy. Ported from Hushfeed (#496 there).
 */
@Suppress("unused")
val oppoPushPatch = bytecodePatch(
    name = "Fix notifications on OPPO, OnePlus and realme",
    description = "On OPPO, OnePlus and realme phones PineDrama can send its notifications through " +
        "OPPO's push service, which only delivers to PineDrama as PineDrama signed it, not to a patched " +
        "copy. This has PineDrama use Google's push service on those phones, like it does on other " +
        "phones. Other phones don't change. Works as soon as you patch it in, with no switch.",
    default = true,
) {
    category("Inbox")
    dependsOn(sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Both found before anything is written.
        val available = OppoPushAvailableFingerprint.method
        val register = OppoPushRegisterFingerprint.method
        available.guardAtEntry(
            OPPO_PUSH_PATCH,
            "invoke-static {}, $OPPO_PUSH_EXTENSION->skipOppoPush()Z",
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        register.guardAtEntry(
            OPPO_PUSH_PATCH,
            "invoke-static {}, $OPPO_PUSH_EXTENSION->skipOppoPush()Z",
            "return-void",
        )
        registerForBuildDetails("enableOppoPushFix")
    }
}
