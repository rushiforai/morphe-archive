/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.patches.music.interaction.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** What the app logs where it leaves out the playback statistics of a response that has no urls for them. */
private const val MISSING_URLS = "Missing QoE or Vss base url"

/**
 * Keeps Music from closing when a song that was loaded paused starts from a stored response without playback
 * tracking.
 * <p>
 * The response stored with an audio download has no playback tracking, so it has no urls for the playback
 * statistics. The app creates the statistics client of a song in several places. The one a song that just starts
 * goes through reads the two urls first and creates no client without them. The one of a song that was loaded
 * paused (the song Music restores when it opens) and is then played creates the client at once, and that
 * constructor throws on the missing url. Here every such place gets the same two reads, and goes on as it does
 * when the client exists already.
 * <p>
 * Optional: where the app has another shape nothing changes.
 */
internal fun BytecodePatchContext.installStatsClientGuard() {
    try {
        val guarded = Fingerprint(strings = listOf(MISSING_URLS)).method
        val code = guarded.implementation!!.instructions.toList()

        // The app's own guard: two fields of the tracking model, each read and tested for null, then the factory.
        val reads = code.indices.filter { index ->
            val field = code[index].getReference<FieldReference>()
            val test = code.getOrNull(index + 1)

            code[index].opcode == Opcode.IGET_OBJECT && field!!.definingClass != guarded.definingClass &&
                (test?.opcode == Opcode.IF_EQZ || test?.opcode == Opcode.IF_NEZ) &&
                (test as OneRegisterInstruction).registerA == (code[index] as OneRegisterInstruction).registerA
        }.take(2)
        check(reads.size == 2) { "the app's own url test is not found" }

        val urls = reads.map { code[it].getReference<FieldReference>()!! }
        val trackingType = urls[0].definingClass
        check(urls[1].definingClass == trackingType && urls[0].type == urls[1].type) { "unexpected url fields" }

        val trackingCall = (reads[0] - 1 downTo 0).first {
            code[it].getReference<MethodReference>()?.returnType == trackingType
        }
        val tracking = code[trackingCall].getReference<MethodReference>()!!
        check(tracking.parameterTypes.isEmpty()) { "unexpected tracking accessor" }
        val trackingInvoke = if (code[trackingCall].opcode.name.startsWith("invoke-interface")) {
            "invoke-interface/range"
        } else {
            "invoke-virtual/range"
        }

        val factory = code.drop(reads[1] + 2).firstNotNullOf { step ->
            step.getReference<MethodReference>()?.takeIf { call ->
                tracking.definingClass in call.parameterTypes.map(CharSequence::toString)
            }
        }
        val modelWord = 1 + factory.parameterTypes.takeWhile { it.toString() != tracking.definingClass }
            .sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

        var guards = 0
        mutableClassDefBy(guarded.definingClass).methods.forEach { method ->
            val body = method.implementation?.instructions?.toList() ?: return@forEach
            val create = body.indexOfFirst { it.getReference<MethodReference>() == factory }
            val tested = body.take(maxOf(create, 0)).any { it.getReference<FieldReference>() == urls[1] }
            if (create < 0 || tested) return@forEach

            // The factory is loaded right after the test for a client that exists; its register is free there.
            val scratch = body[create].argument(0)
            val load = (create - 1 downTo 0).first { body[it].writesRegister(scratch) }
            val exists = body[load - 1]
            check(body[load].opcode == Opcode.IGET_OBJECT && exists.opcode == Opcode.IF_NEZ && scratch <= 15) {
                "unexpected client creation in ${method.name}"
            }
            check(body.none { it is BuilderOffsetInstruction && it.target.location.index == load }) {
                "a branch enters the client creation in ${method.name}"
            }

            val model = body[create].argument(modelWord)
            val goOn = body[(exists as BuilderOffsetInstruction).target.location.index]
            check(goOn.writesRegister(scratch)) { "the client register is read after its creation in ${method.name}" }
            method.addInstructionsWithLabels(load, """
                $trackingInvoke {v$model .. v$model}, $tracking
                move-result-object v$scratch
                iget-object v$scratch, v$scratch, ${urls[0]}
                if-eqz v$scratch, :no_client
                $trackingInvoke {v$model .. v$model}, $tracking
                move-result-object v$scratch
                iget-object v$scratch, v$scratch, ${urls[1]}
                if-eqz v$scratch, :no_client
            """, ExternalLabel("no_client", goOn))
            guards++
        }
        printInfo("Stats client guard: $guards place(s) in ${guarded.definingClass} now test the urls")
    } catch (failure: Exception) {
        printWarn("The playback statistics keep their own url tests on Music ${packageMetadata.versionName}: " +
            failure.message)
    }
}

/** The register of an invoke's argument word, the receiver being word 0. */
private fun Instruction.argument(word: Int): Int = when (this) {
    is RegisterRangeInstruction -> startRegister + word
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)[word]
    else -> error("not an invoke")
}

private fun Instruction.writesRegister(register: Int): Boolean =
    opcode.setsRegister() && this is OneRegisterInstruction && registerA == register
