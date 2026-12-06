package me.toidicakhia.patches.locket.privacy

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
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/** Group-chat `markAsRead` generator in the untouched 1.247.3 bundle. */
private const val MARK_AS_READ_OFFSET = 0x00808137
private const val MARK_AS_READ_SIZE = 142

/** Original body prefix used to fail loudly on a different Locket build. */
private val MARK_AS_READ_PREFIX =
    "866c07016c06028700019181000000012902032e01020a37030101c87403".hexToByteArray()

/** Legacy direct-message `markAsRead` body in the untouched 1.247.3 bundle. */
private val LEGACY_MARK_AS_READ =
    ("2900002e0100159238012e02001673016a5cbe2d02012e0200177901be230201" +
        "2901012e01011637020101818e03012e000001400100a1e37600530002000176005c00")
        .hexToByteArray()

/** A safe unused 18-byte identifier repurposed for the new config key. */
private const val GHOST_CHAT_KEY_SOURCE = "basketball-outline"
private const val GHOST_CHAT_KEY = "android_ghost_chat"

/**
 * Replaces the group-chat `markAsRead` generator. When ghost mode is on it
 * skips the `groupChatOp("markAsRead")` call but still runs the local
 * `setLastRead`/refresh block, so the user's own unread state stays correct.
 */
internal val locketGhostChatCodePatch = resourcePatch(
    description = "Skips Locket's group-chat read receipt while keeping local read state."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch sees the untouched bundle.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.replaceHermesString(
            oldValue = GHOST_CHAT_KEY_SOURCE,
            newValue = GHOST_CHAT_KEY,
            label = "the unused ghost-chat identifier"
        )

        val original = bytecode.copyOfRange(
            MARK_AS_READ_OFFSET,
            MARK_AS_READ_OFFSET + MARK_AS_READ_SIZE
        )
        if (!original.copyOfRange(0, MARK_AS_READ_PREFIX.size)
                .contentEquals(MARK_AS_READ_PREFIX)
        ) {
            throw PatchException("Unexpected group-chat markAsRead body.")
        }

        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val ghostChatId = bytecode.hermesStringId(GHOST_CHAT_KEY)
        if (ghostChatId > 0xFFFF) {
            throw PatchException("The Hermes ghost-chat string ID $ghostChatId is too large.")
        }

        val normal = Label()
        val localOnly = Label()
        val end = Label()
        val replacement = HermesBytecodeBuilder().apply {
            startGenerator()
            loadParam(7, 1)
            loadParam(6, 2)
            resumeGenerator(0, 1)
            jmpTrueLong(end, 1)

            getGlobalObject(8)
            getById(8, 8, 4, nativeModuleProxyId)
            getById(8, 8, 5, configModuleId)
            getById(8, 8, 6, ghostChatId)
            jmpFalse(normal, 8)
            jmpLong(localOnly)

            // Ghost off: run the stock markAsRead body (API call + local state).
            mark(normal)
            append(original.copyOfRange(0x10, MARK_AS_READ_SIZE))

            // Ghost on: skip only the API call; keep setLastRead and refresh.
            mark(localOnly)
            append(original.copyOfRange(0x50, MARK_AS_READ_SIZE))

            mark(end)
            completeGenerator()
            loadConstUndefined(0)
            ret(0)
        }.build()

        var patched = bytecode.replaceHermesFunctionBodyWithAppendedCopyAt(
            functionOffset = MARK_AS_READ_OFFSET,
            functionSize = MARK_AS_READ_SIZE,
            replacement = replacement,
            highestReadCacheIndex = 6,
            label = "group-chat markAsRead()",
            frameSize = 17
        )

        // The older direct-message screen has a second, unconditional
        // markAsRead callable. Return early there too.
        val legacyOriginal = Label()
        val legacyReplacement = HermesBytecodeBuilder().apply {
            getGlobalObject(0)
            getById(0, 0, 0, nativeModuleProxyId)
            getById(0, 0, 1, configModuleId)
            getById(0, 0, 2, ghostChatId)
            jmpFalse(legacyOriginal, 0)
            loadConstUndefined(0)
            ret(0)
            mark(legacyOriginal)
            append(LEGACY_MARK_AS_READ)
        }.build()
        patched = patched.replaceHermesFunctionBodyWithAppendedCopy(
            pattern = LEGACY_MARK_AS_READ,
            replacement = legacyReplacement,
            highestReadCacheIndex = 4,
            label = "legacy markAsRead()"
        )
        bundle.writeBytes(patched)
    }
}

/**
 * Suppresses chat read receipts. The switch defaults to off; when enabled it
 * applies after an app restart because the RNFB constants are read when the
 * React Native bridge starts.
 */
@Suppress("unused")
val locketPrivacyGhostChatPatch = bytecodePatch(
    name = "Ghost mode for chat",
    description = "Stops Locket from telling the other person that you read their chat " +
        "messages. Your own unread state still updates. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketGhostChatCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markGhostChatPatchApplied()V")
        }

        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addGhostChatConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
