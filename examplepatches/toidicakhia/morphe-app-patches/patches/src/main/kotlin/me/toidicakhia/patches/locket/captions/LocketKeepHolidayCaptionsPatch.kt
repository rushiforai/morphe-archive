package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.rehashHermes
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

/**
 * In `isItemEnabled`, every remote caption is checked against startDate,
 * endDate, startAt/endAt and the daily hour window. This is the first date
 * check; replacing it with `return true` keeps remote holiday items visible
 * all year. Local captions take the earlier `source == "local"` branch and
 * are unaffected.
 */
private const val REMOTE_DATE_CHECK_OFFSET = 0x0098C429 + 0x74
private val REMOTE_DATE_CHECK_PREFIX = "37020008f7dd".hexToByteArray()
private val RETURN_TRUE = "78005c00".hexToByteArray()

@Suppress("unused")
val locketKeepHolidayCaptionsPatch = resourcePatch(
    name = "Keep holiday captions",
    description = "Keeps holiday and other dated Remote Config captions available outside " +
        "their date window. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        if (!bytecode.copyOfRange(
                REMOTE_DATE_CHECK_OFFSET,
                REMOTE_DATE_CHECK_OFFSET + REMOTE_DATE_CHECK_PREFIX.size
            ).contentEquals(REMOTE_DATE_CHECK_PREFIX)
        ) {
            throw PatchException("Unexpected remote-caption date check in $HERMES_BUNDLE_PATH.")
        }

        RETURN_TRUE.copyInto(bytecode, REMOTE_DATE_CHECK_OFFSET)
        bytecode.fill(
            0x00,
            REMOTE_DATE_CHECK_OFFSET + RETURN_TRUE.size,
            REMOTE_DATE_CHECK_OFFSET + REMOTE_DATE_CHECK_PREFIX.size
        )
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}
