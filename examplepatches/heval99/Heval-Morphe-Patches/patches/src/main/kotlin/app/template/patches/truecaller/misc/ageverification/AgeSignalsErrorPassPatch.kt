package app.template.patches.truecaller.misc.ageverification

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_TRUECALLER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Truecaller asks Google Play's age signals API at sign-up when the server toggle
 * "featureAgeVerification_MBF_90" is on and Play services are available. "Spoof signature" lets
 * Firebase Remote Config fetch, which turns that toggle on (stock default: debug builds only). When
 * Play cannot answer (no Play Store, a stub or MicroG, no network, ...), the API throws an error code,
 * and for a US or BR user the error mapper turns most codes into "Age verification failed", so
 * "Get started" stops there; everywhere else an error passes.
 *
 * The mapper now jumps straight to its own pass branch, so a failed check behaves as it does
 * outside US/BR. A real answer from Play (the user's age status) is handled elsewhere in the
 * checker and keeps its stock handling; the toggle is left alone.
 */
internal val ageSignalsErrorPassPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_TRUECALLER)

    execute {
        val mapper = AgeSignalsErrorMapperFingerprint.method
        val insns = mapper.instructions.toList()
        val where = "age signals error mapper ${mapper.definingClass}->${mapper.name}"

        // 1. The pass branch is the packed-switch's default (the instruction right after it):
        // `sget-object vX, <Pass>;-><field>:<Pass>;` then `return-object vX`, a Kotlin object singleton.
        val switchIndex = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
        if (switchIndex < 0) throw PatchException("$where: no packed-switch over the error codes")
        val passIndex = switchIndex + 1
        val passField = (insns.getOrNull(passIndex) as? ReferenceInstruction)?.reference as? FieldReference
        if (insns[passIndex].opcode != Opcode.SGET_OBJECT || passField == null ||
            passField.type != passField.definingClass ||
            insns.getOrNull(passIndex + 1)?.opcode != Opcode.RETURN_OBJECT
        ) {
            throw PatchException("$where: the switch default is not `sget-object <singleton>; return-object`")
        }

        // 2. The not-US-or-BR branch must land on the same pass branch: the first if-eqz after the
        // "BR" comparison.
        val brIndex = insns.indexOfFirst {
            it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "BR"
        }
        if (brIndex < 0) throw PatchException("$where: no \"BR\" country comparison")
        val countryBranch = insns.drop(brIndex + 1).take(4).firstOrNull { it.opcode == Opcode.IF_EQZ }
            as? BuilderOffsetInstruction
            ?: throw PatchException("$where: no if-eqz right after the \"BR\" comparison")
        if (countryBranch.target.location.index != passIndex) {
            throw PatchException(
                "$where: the other-country branch goes to ${countryBranch.target.location.index}, not the switch default $passIndex"
            )
        }

        // 3. Every error code takes the other-country path. No register is touched; the rest of the
        // body stays as stock (unreachable).
        mapper.addInstructionsWithLabelsChecked(
            0,
            "goto :pass",
            ExternalLabel("pass", insns[passIndex]),
        )
    }
}
