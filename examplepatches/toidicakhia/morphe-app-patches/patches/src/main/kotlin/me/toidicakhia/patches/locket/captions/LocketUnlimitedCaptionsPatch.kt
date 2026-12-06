package me.toidicakhia.patches.locket.captions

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

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/** The three caption-limit getters in the untouched 1.247.3 bundle. */
private const val MAX_LINES_INDEX = 51120
private const val MAX_LINES_OFFSET = 0x004033a5
private const val MAX_LINES_SLOT = 0
private const val MAX_LINES_VALUE = 100

private const val MAX_MULTILINE_CHARS_INDEX = 51121
private const val MAX_MULTILINE_CHARS_OFFSET = 0x00404724
private const val MAX_MULTILINE_CHARS_SLOT = 1
private const val MAX_MULTILINE_CHARS_VALUE = 1000

private const val MAX_CHARS_INDEX = 51122
private const val MAX_CHARS_OFFSET = 0x00413e10
private const val MAX_CHARS_SLOT = 2
private const val MAX_CHARS_VALUE = 1000

/** `getLocalOverlayProps` renders/uploads the standard caption with this line cap. */
private const val STANDARD_CAPTION_MAX_LINES_OFFSET = 0x0095D05D
private const val STANDARD_CAPTION_MAX_LINES_VALUE = 100
private const val UNUSED_CAPTION_KEY_STRING = "battery-charging-wireless-outline"

private fun HermesBytecodeBuilder.configOrOriginal(
    slot: Int,
    fallback: Int,
    configModuleId: Int,
    nativeModuleProxyId: Int,
    unlimitedCaptionsId: Int
) {
    val original = Label()
    getGlobalObject(0)
    getById(0, 0, 0, nativeModuleProxyId)
    getById(0, 0, 1, configModuleId)
    getById(0, 0, 2, unlimitedCaptionsId)
    jmpFalse(original, 0)
    loadConstInt(0, fallback)
    ret(0)
    mark(original)
    getEnvironment(0, 0)
    loadFromEnvironment(0, 0, slot)
    ret(0)
}

internal val locketUnlimitedCaptionsCodePatch = resourcePatch(
    description = "Points Locket's three caption-limit getters at the native Extra switch."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch sees the untouched bundle.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.replaceHermesString(
            oldValue = UNUSED_CAPTION_KEY_STRING,
            newValue = "android_unlimited_captions",
            label = "the unused unlimited-caption identifier"
        )

        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val unlimitedCaptionsId = bytecode.hermesStringId("android_unlimited_captions")
        if (unlimitedCaptionsId > 0xFFFF) {
            throw PatchException(
                "The Hermes unlimited-caption string ID $unlimitedCaptionsId is too large."
            )
        }

        data class Site(
            val index: Int,
            val offset: Int,
            val slot: Int,
            val value: Int,
            val label: String
        )

        val sites = listOf(
            Site(
                MAX_LINES_INDEX,
                MAX_LINES_OFFSET,
                MAX_LINES_SLOT,
                MAX_LINES_VALUE,
                "MULTILINE_MAX_LINES"
            ),
            Site(
                MAX_MULTILINE_CHARS_INDEX,
                MAX_MULTILINE_CHARS_OFFSET,
                MAX_MULTILINE_CHARS_SLOT,
                MAX_MULTILINE_CHARS_VALUE,
                "MULTILINE_MAX_CHARS"
            ),
            Site(
                MAX_CHARS_INDEX,
                MAX_CHARS_OFFSET,
                MAX_CHARS_SLOT,
                MAX_CHARS_VALUE,
                "MAX_CHARS"
            )
        )

        var patched = bytecode
        for (site in sites) {
            if (patched[site.offset] != 0x29.toByte() ||
                patched[site.offset + 6] != site.slot.toByte() ||
                patched[site.offset + 7] != 0x5C.toByte() ||
                patched[site.offset + 8] != 0x00.toByte()
            ) {
                throw PatchException("Unexpected ${site.label} getter.")
            }
            val replacement = HermesBytecodeBuilder().apply {
                configOrOriginal(
                    slot = site.slot,
                    fallback = site.value,
                    configModuleId = configModuleId,
                    nativeModuleProxyId = nativeModuleProxyId,
                    unlimitedCaptionsId = unlimitedCaptionsId
                )
            }.build()
            patched = patched.replaceHermesFunctionBodyWithAppendedCopyAtHeader(
                headerOffset = HERMES_HEADER_SIZE + site.index * HERMES_FUNCTION_HEADER_SIZE,
                functionOffset = site.offset,
                functionSize = 9,
                replacement = replacement,
                highestReadCacheIndex = 2,
                label = "${site.label} getter",
                frameSize = 1,
                clearOriginal = false
            )
        }

        // getLocalOverlayProps caps the rendered/uploaded standard caption at
        // four lines independently of the input getters.
        if (patched[STANDARD_CAPTION_MAX_LINES_OFFSET] != 0x04.toByte()) {
            throw PatchException("Unexpected standard-caption maxLines value.")
        }
        patched[STANDARD_CAPTION_MAX_LINES_OFFSET] =
            STANDARD_CAPTION_MAX_LINES_VALUE.toByte()
        patched.rehashHermes()
        bundle.writeBytes(patched)
    }
}

/**
 * Raises the Moment caption limits. The stock single-line limit is 36
 * characters and the multi-line limit is 4 lines / 200 characters; the switch
 * raises them to 1000 characters and 100 lines. Applies after restart.
 */
@Suppress("unused")
val locketUnlimitedCaptionsPatch = bytecodePatch(
    name = "Unlimited captions",
    description = "Raises the Moment caption limits from 36 characters / 4 lines to " +
        "1000 characters / 100 lines. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketUnlimitedCaptionsCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markUnlimitedCaptionsPatchApplied()V")
        }

        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addUnlimitedCaptionsConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
