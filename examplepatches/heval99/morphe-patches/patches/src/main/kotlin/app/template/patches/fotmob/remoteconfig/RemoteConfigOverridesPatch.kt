package app.template.patches.fotmob.remoteconfig

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.controls.FOTMOB_EXTENSION
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsWithLabelsChecked

internal const val FOTMOB_REMOTE_CONFIG_OVERRIDES = "Lapp/template/extension/fotmob/RemoteConfigOverrides;"

/**
 * The shared Remote Config hook (unnamed; the feature patches that force a key depend on it).
 * FotMob reads its Remote Config booleans through one static getter (key, default). Its first
 * instructions ask RemoteConfigOverrides.get(key): -1 runs the stock code, 0 or 1 is returned as the
 * value. The extension forces a key only while that key's Patch settings switch is on, so a
 * patch that is not part of the build never changes a key.
 */
internal val remoteConfigOverridesPatch = bytecodePatch(
    description = "Lets selected FotMob Remote Config values follow Patch settings.",
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    extendWith(FOTMOB_EXTENSION)

    execute {
        classDefBy(FOTMOB_REMOTE_CONFIG_OVERRIDES)

        val getter = RemoteConfigBooleanFingerprint.method
        val implementation = getter.implementation
            ?: throw PatchException("FotMob Remote Config boolean getter has no implementation")
        // Static (String, boolean): p0 is the key and the method needs one local for the answer.
        if (implementation.registerCount < 3) {
            throw PatchException("FotMob Remote Config boolean getter has too few registers (${implementation.registerCount})")
        }
        // p0 = v(registers - 2) must fit the 4-bit operand of the non-range invoke.
        if (implementation.registerCount - 2 > 15) {
            throw PatchException("FotMob Remote Config boolean getter: p0 is above v15")
        }
        getter.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static { p0 }, $FOTMOB_REMOTE_CONFIG_OVERRIDES->get(Ljava/lang/String;)I
                move-result v0
                if-ltz v0, :heval_stock
                return v0
            """.trimIndent(),
            ExternalLabel("heval_stock", getter.getInstruction(0)),
        )
    }
}
