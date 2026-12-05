package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.hexToByteArray

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/**
 * Hermes bytecode of `androidUnsendMessageEnabled()` in the Locket 1.247.3
 * bundle:
 *
 *   GetEnvironment r0
 *   LoadFromEnvironment r0, r0, 2
 *   GetByIdShort r1, r0, 1, "default"
 *   LoadConstUndefined r0
 *   Call1 r2, r1, r0
 *   GetById r1, r2, 2, "getBoolean"
 *   LoadConstString r0, "android_unsend_message_enabled"
 *   Call2 r0, r1, r2, r0
 *   Ret r0
 *
 * The getter hides the "Undo Send" entry in a chat message's long-press menu
 * when it returns false. The bundled default is true, but Remote Config can
 * still turn it off after install, so the patch replaces the lookup with the
 * native Extra switch value.
 */
private val UNSEND_MESSAGE_ENABLED_GETTER =
    "2900002e000002360100015c76005102010037010202c56d7300c9cc53000102005c00".hexToByteArray()

/**
 * Replaces `androidUnsendMessageEnabled()` with a lookup of the RNFB config
 * module constant injected by [locketUnsendMessagePatch]. The key is the stock
 * Remote Config key, so the native module map and the JavaScript cache do not
 * need a new string.
 */
internal val locketUnsendMessageCodePatch = resourcePatch(
    description = "Points Locket's unsend-message getter at the native Extra switch value."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch still sees the untouched
    // bundle SHA-1 in its execute block.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        // Return NativeModules.RNFBConfigModule.android_unsend_message_enabled
        // unless it is exactly false. The stock getter defaults to true, so a
        // missing native constant must keep Undo Send visible instead of
        // hiding it; the loose comparison does that for undefined/null.
        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val unsendMessageId = bytecode.hermesStringId("android_unsend_message_enabled")
        if (unsendMessageId > 0xFFFF) {
            throw PatchException(
                "The Hermes unsend-message string ID $unsendMessageId does not fit in GetById."
            )
        }

        val getter = HermesBytecodeBuilder().apply {
            getGlobalObject(0)
            getById(0, 0, 0, nativeModuleProxyId)
            getById(0, 0, 1, configModuleId)
            getById(1, 0, 2, unsendMessageId)
            loadConstFalse(2)
            neq(0, 1, 2)
            ret(0)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = UNSEND_MESSAGE_ENABLED_GETTER,
            replacement = getter,
            label = "androidUnsendMessageEnabled()"
        )

        bundle.writeBytes(bytecode)
    }
}

/**
 * Adds an "Unsend message" switch to Locket Extra. The switch defaults to on;
 * turning it off publishes false to the patched getter, which hides the
 * "Undo Send" entry. The value is read when the React Native bridge starts, so
 * a change applies after an app restart.
 *
 * The stock feature only offers unsend for the sender's own messages within
 * 24 hours. The server still has to accept the action, so the description
 * marks it experimental.
 */
@Suppress("unused")
val locketUnsendMessagePatch = bytecodePatch(
    name = "Enable unsend message",
    description = "Shows Undo Send for your own chat messages within Locket's 24-hour window. " +
        "A Locket Extra switch can turn it off. Experimental: the server must accept the unsend.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketUnsendMessageCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize settings before the React Native bridge reads constants,
        // and mark the unsend hook as available to the Extra menu.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markUnsendMessagePatchApplied()V")
        }

        // Publish the switch value as an RNFB config module constant. The
        // patched getter reads it when the chat menu is built.
        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addUnsendMessageConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
