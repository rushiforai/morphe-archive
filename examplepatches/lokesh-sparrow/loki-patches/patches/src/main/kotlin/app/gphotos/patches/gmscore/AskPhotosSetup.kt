/*
 * Copyright (C) 2027 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.gmscore

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ASK = "Lapp/loki/extension/PhotosAsk;"

/** The log name of the "Great to meet you" page of Ask Photos' setup. */
private const val CONFIRM_PAGE = "GenAiConfirmMeCtr"

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.registers() = (this as TwoRegisterInstruction).let { it.registerA to it.registerB }
private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference

/**
 * The index of `if (saved) state = DONE else state = ERROR` on the confirm page, or -1: a branch right before a
 * singleton state is read, shortly after the page's own state holder.
 */
private fun List<Instruction>.savedBranch(page: String) = indices.firstOrNull { i ->
    this[i].opcode == Opcode.IF_EQZ && getOrNull(i + 1)?.let { next ->
        next.opcode == Opcode.SGET_OBJECT && next.field()?.let { it.type == it.definingClass } == true
    } == true && subList(maxOf(0, i - 7), i).any {
        it.opcode == Opcode.IGET_OBJECT && it.field()?.definingClass == page
    }
} ?: -1

/** Where "Done" reads the saved face, keeps the face on the page, and picks the request that saves it. */
private class FaceRequest(val savedFace: Int, val face: Int, val byGroup: Int, val askServer: Int)

private fun List<Instruction>.faceRequest(page: String): FaceRequest? {
    fun Instruction.onPage(opcode: Opcode) = this.opcode == opcode && field()?.definingClass == page
    val savedFace = indices.firstOrNull { i ->
        this[i].opcode == Opcode.MOVE_RESULT_OBJECT && getOrNull(i - 1)?.opcode == Opcode.INVOKE_INTERFACE &&
            getOrNull(i + 1)?.let { it.onPage(Opcode.IPUT_OBJECT) && it.field()?.type == "Ljava/lang/String;" } == true
    } ?: return null
    val faceField = this[savedFace + 1].field()!!.name
    val face = (savedFace + 2 until size).firstOrNull {
        this[it].onPage(Opcode.IPUT_OBJECT) && this[it].field()!!.name == faceField
    } ?: return null
    val byGroup = (face + 1 until minOf(size, face + 6)).firstOrNull {
        this[it].onPage(Opcode.IGET_BOOLEAN) && getOrNull(it + 1)?.opcode == Opcode.IF_EQZ
    } ?: return null
    val askServer = (byGroup + 1 until minOf(size, byGroup + 9)).firstOrNull { this[it].onPage(Opcode.IGET_BOOLEAN) } ?: return null
    return FaceRequest(savedFace, face, byGroup, askServer)
}

/**
 * The settings page "Which one is you?" shows single face pictures while Google has made no face groups yet, but saves
 * every choice as a face group, which always fails. The setup page has the request for a picture: [done] is its code.
 * The one method that saves a group now uses that request when the choice was a picture, whichever page asks.
 */
private fun BytecodePatchContext.saveFacePictures(done: List<Instruction>) {
    fun missing(what: String): Nothing = throw PatchException("Ask Photos' request for a face picture has changed: $what")
    fun MethodReference.parameters() = parameterTypes.map { it.toString() }

    // new Task(saver, account, picture, null, kind), then run(context, task, continuation)
    val newTask = done.indices.singleOrNull { i ->
        done[i].method()?.let { m ->
            val p = m.parameters()
            m.name == "<init>" && p.size == 5 && p[1] == "I" && p[4] == "I" && p[0].startsWith("L") && p[2].startsWith("L")
        } == true
    } ?: missing("its task")
    val task = done[newTask].method()!!
    val (saver, _, picture, continuation) = task.parameters()
    val kind = (newTask - 1 downTo newTask - 3).firstNotNullOfOrNull { (done[it] as? NarrowLiteralInstruction)?.narrowLiteral?.takeIf { n -> n != 0 } }
        ?: missing("its kind")
    val run = done.drop(newTask + 1).take(3).firstNotNullOfOrNull { it.method()?.takeIf { m -> m.parameters().size == 3 } } ?: missing("its start")
    val at = (newTask - 1 downTo 0).firstOrNull { done[it].opcode == Opcode.IGET_OBJECT && done[it].field()?.definingClass == saver } ?: missing("its saver")
    val lazy = done[at].field()!!
    val get = done[at + 1].method() ?: missing("its thread")
    val threads = (done[at + 3] as? ReferenceInstruction)?.reference?.toString() ?: missing("its thread")
    val thread = done[at + 4].method() ?: missing("its thread")

    val tiles = mutableListOf<ClassDef>()
    val savers = mutableListOf<ClassDef>()
    val groupSave = listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "I", "I", "Z", continuation)
    fun Method.savesGroup() = parameterTypes.map { it.toString() }.let { it.size == 8 && it.drop(1) == groupSave } &&
        returnType == "Ljava/lang/Object;" && implementation != null
    classDefForEach { def ->
        if (def.methods.any { m -> m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf(picture) }) tiles += def
        if (def.methods.any { it.savesGroup() }) savers += def
    }
    if (tiles.size != 1 || savers.size != 1) missing("${tiles.size} tiles, ${savers.size} savers")
    val id = classDefBy(picture).fields.singleOrNull { it.type == "Ljava/lang/String;" } ?: missing("the picture's id")
    val context = classDefBy(savers.single().type).fields.singleOrNull { it.type == "Landroid/content/Context;" } ?: missing("the context")

    mutableClassDefBy(tiles.single()).methods.single { it.name == "<init>" }.let { init ->
        init.addInstructions(
            init.code().indexOfLast { it.opcode == Opcode.RETURN_VOID },
            """
                iget-object v0, p1, $picture->${id.name}:Ljava/lang/String;
                invoke-static { v0, p1 }, $ASK->picture(Ljava/lang/String;Ljava/lang/Object;)V
            """,
        )
    }
    val save = mutableClassDefBy(savers.single()).methods.single { it.savesGroup() }
    if (save.implementation!!.registerCount - 9 < 8) missing("too few registers")
    save.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p3 .. p3 }, $ASK->pictureFor(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v3
            if-eqz v3, :group
            check-cast v3, $picture
            move-object/from16 v7, p0
            iget-object v7, v7, ${context.definingClass}->${context.name}:Landroid/content/Context;
            new-instance v1, $saver
            invoke-direct { v1, v7 }, $saver-><init>(Landroid/content/Context;)V
            iget-object v6, v1, $lazy
            invoke-interface { v6 }, $get
            move-result-object v6
            check-cast v6, $threads
            move-object/from16 v7, p1
            invoke-virtual { v6, v7 }, $thread
            move-result-object v6
            move/from16 v2, p2
            const/4 v4, 0x0
            const/16 v5, $kind
            new-instance v0, ${task.definingClass}
            invoke-direct/range { v0 .. v5 }, $task
            move-object/from16 v7, p8
            invoke-static { v6, v0, v7 }, $run
            move-result-object v0
            return-object v0
            :group
            nop
        """,
    )
}

/**
 * Ask Photos' setup ends with "There was a problem" when Google's server does not save which face is the user, and
 * AI search then never turns on. A face Photos already knows is sent with the request meant for it, the setup goes on
 * if it is refused anyway, and the reason is written to the diagnostic log.
 */
internal fun BytecodePatchContext.finishAskPhotosSetup() {
    var page: String? = null
    var status: String? = null
    classDefForEach { def ->
        def.methods.forEach { method ->
            val strings = method.code().mapNotNull { it.string() }
            if (CONFIRM_PAGE in strings) page = def.type
            if (method.name == "toString" && strings.containsAll(listOf("code", "description", "cause"))) status = def.type
        }
    }
    val confirm = page ?: throw PatchException("Ask Photos' confirm page was not found")
    val refusal = status ?: throw PatchException("Google Photos' server status was not found")

    val steps = mutableListOf<ClassDef>()
    val exceptions = mutableListOf<ClassDef>()
    classDefForEach { def ->
        if (def.type != confirm && def.methods.any { it.code().savedBranch(confirm) >= 0 }) steps += def
        if (def.superclass == "Ljava/lang/Exception;" &&
            def.methods.any { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == refusal }
        ) exceptions += def
    }
    if (steps.size != 1 || exceptions.size != 1) {
        throw PatchException("Ask Photos' setup has changed: ${steps.size} steps, ${exceptions.size} server errors")
    }

    saveFacePictures(steps.single().methods.first { it.code().savedBranch(confirm) >= 0 }.code())
    mutableClassDefBy(steps.single()).methods.forEach { method ->
        val at = method.code().savedBranch(confirm)
        if (at >= 0) {
            val request = method.code().faceRequest(confirm)
                ?: throw PatchException("Ask Photos' request that saves the face was not found")
            val saved = (method.code()[at] as OneRegisterInstruction).registerA
            method.addInstructions(
                at,
                """
                    invoke-static/range { v$saved .. v$saved }, $ASK->faceSaved(Z)Z
                    move-result v$saved
                """,
            )
            // Last to first, so the earlier indices stay right.
            if (at < request.askServer) throw PatchException("Ask Photos' setup has changed: the answer comes before the request")
            val (askServer, _) = method.code()[request.askServer].registers()
            method.addInstructions(
                request.askServer + 1,
                """
                    invoke-static/range { v$askServer .. v$askServer }, $ASK->askServer(Z)Z
                    move-result v$askServer
                """,
            )
            val (byGroup, _) = method.code()[request.byGroup].registers()
            val (face, _) = method.code()[request.face].registers()
            if (byGroup > 15 || face > 15) throw PatchException("Ask Photos' face request uses registers out of reach")
            method.addInstructions(
                request.byGroup + 1,
                """
                    invoke-static { v$byGroup, v$face }, $ASK->byGroup(ZLjava/lang/String;)Z
                    move-result v$byGroup
                """,
            )
            val known = (method.code()[request.savedFace] as OneRegisterInstruction).registerA
            method.addInstructions(
                request.savedFace + 1,
                "invoke-static/range { v$known .. v$known }, $ASK->knownFace(Ljava/lang/String;)V",
            )
        }
    }
    // Photos' own summary of AI search ("Result(askPhotosGeoFenceDecision=…, isReadyToQueryAskPhotos=…)"), for the log.
    val results = mutableListOf<ClassDef>()
    classDefForEach { def ->
        if (def.methods.any { m -> m.name == "toString" && m.code().any { it.string()?.startsWith("Result(askPhotosGeoFenceDecision=") == true } }) results += def
    }
    results.singleOrNull()?.let { def ->
        mutableClassDefBy(def).methods.filter { it.name == "<init>" }.forEach { init ->
            val end = init.code().indexOfLast { it.opcode == Opcode.RETURN_VOID }
            init.addInstructions(end, "invoke-static/range { p0 .. p0 }, $ASK->state(Ljava/lang/Object;)V")
        }
    }
    mutableClassDefBy(exceptions.single()).methods.filter {
        it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == refusal
    }.forEach { it.addInstructions(0, "invoke-static/range { p1 .. p1 }, $ASK->refused(Ljava/lang/Object;)V") }
}
