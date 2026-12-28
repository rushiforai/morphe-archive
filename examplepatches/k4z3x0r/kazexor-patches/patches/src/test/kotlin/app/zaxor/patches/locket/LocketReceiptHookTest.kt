/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.locket.camera.locketVolumeZoomPatch
import app.zaxor.patches.locket.feed.applyNicknames
import app.zaxor.patches.locket.feed.locketFriendBookPatch
import app.zaxor.patches.locket.feed.locketHistoryVideoSoundPatch
import app.zaxor.patches.locket.feed.recordFetchedUser
import app.zaxor.patches.locket.privacy.locketStealthGhostModePatch
import app.zaxor.patches.locket.settings.locketConfigReaderPatch
import app.zaxor.patches.locket.setup.locketLiveFlagLabPatch
import app.zaxor.patches.locket.shared.filterHistoryVideoVolume
import app.zaxor.patches.locket.shared.filterReadReceipts
import app.zaxor.patches.locket.shared.filterTimeCaption
import app.zaxor.patches.locket.shared.reportSendStage
import app.zaxor.patches.locket.shared.forcePrivateUpload
import app.zaxor.patches.locket.shared.guardMomentViewReport
import app.zaxor.patches.locket.shared.reportZoomState
import app.zaxor.patches.locket.shared.torchPath
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LocketReceiptHookTest {

    private fun method(
        parameters: List<String>,
        flags: Int = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        body: MutableMethodImplementation.() -> Unit,
    ): MutableMethod =
        ImmutableMethod(
            "Lcom/example/Caller;",
            "run",
            parameters.map { ImmutableMethodParameter(it, null, null) },
            "Ljava/lang/Object;",
            flags,
            null,
            null,
            MutableMethodImplementation(8).apply(body),
        ).toMutable()

    private fun MutableMethod.references() = instructions.map {
        (it as? ReferenceInstruction)?.reference?.toString().orEmpty()
    }

    private fun viewMethod(beforeRequest: Opcode) = method(emptyList(), AccessFlags.PUBLIC.value) {
        if (beforeRequest == Opcode.SGET_OBJECT) {
            val serializer = ImmutableFieldReference("Lcom/example/Json;", "d", "Lcom/example/Json;")
            addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 2, serializer))
        } else {
            addInstruction(BuilderInstruction10x(Opcode.NOP))
        }
        addInstruction(BuilderInstruction21c(Opcode.NEW_INSTANCE, 3, ImmutableTypeReference("Lcom/example/Request;")))
        addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 4, ImmutableStringReference("markMomentAsViewed")))
        addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 4))
    }

    @Test
    fun `view report returns early before the request is built`() {
        val patched = viewMethod(Opcode.SGET_OBJECT).apply { guardMomentViewReport() }
        val opcodes = patched.instructions.map { it.opcode }

        assertTrue(patched.references().first().contains("->hideMomentView(Ljava/lang/Object;)Z"))
        assertEquals(Opcode.RETURN_OBJECT, opcodes[4])
        assertEquals(Opcode.SGET_OBJECT, opcodes[5])
        assertEquals(Opcode.NEW_INSTANCE, opcodes[6])
    }

    @Test
    fun `view report hook refuses a changed request shape`() {
        assertFailsWith<IllegalStateException> { viewMethod(Opcode.NOP).guardMomentViewReport() }
    }

    @Test
    fun `read receipts filter both the outgoing flag and the read request body`() {
        val command = "Lcom/example/Command;"
        val patched = method(listOf(command)) {
            val flag = ImmutableMethodReference(command, "d", emptyList(), "Z")
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 7, 0, 0, 0, 0, flag))
            addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT, 2))
            addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("markAsRead")))
            val send = ImmutableMethodReference(
                "Lcom/example/Server;",
                "a",
                listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
                "Ljava/lang/Object;",
            )
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 0, 3, 4, 5, 0, send))
            addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 3))
        }.apply { filterReadReceipts() }
        val refs = patched.references()

        assertTrue(refs[2].contains("->readReceiptFlag(Z)Z"))
        assertEquals(Opcode.MOVE_RESULT, patched.instructions.elementAt(3).opcode)
        val body = refs.indexOfFirst { it.contains("->readReceiptBody(") }
        assertEquals("markAsRead", refs[body - 1])
        assertEquals(Opcode.MOVE_RESULT_OBJECT, patched.instructions.elementAt(body + 1).opcode)
        assertTrue(refs[body + 2].startsWith("Lcom/example/Server;->a("))
    }

    @Test
    fun `history player volume passes through the hook before it is set`() {
        val setter = ImmutableMethodReference("Lcom/example/Player;", "G", listOf("F"), "V")
        val patched = method(emptyList()) {
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 5, 3, 0, 0, 0, setter))
            addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
        }.apply { filterHistoryVideoVolume() }

        assertTrue(patched.references()[0].contains("->historyVideoVolume(F)F"))
        assertEquals(Opcode.MOVE_RESULT, patched.instructions.elementAt(1).opcode)
        assertEquals("Locket History Video Sound", locketHistoryVideoSoundPatch.name)
    }

    @Test
    fun `private upload rewrites the arguments of the full send constructor`() {
        val strings = List(6) { "Ljava/lang/String;" }
        val types = strings + listOf("J", "Ljava/util/List;", "Z", "Z") + List(9) { "I" } +
            listOf("Ljava/lang/Long;", "Z", "Lcom/example/Group;", "Ljava/lang/Long;")
        val full = ImmutableMethodReference("Lcom/example/Caller;", "<init>", types, "V")
        val patched = method(emptyList()) {
            addInstruction(BuilderInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 2, 27, full))
            addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        }.apply { forcePrivateUpload() }
        val hooked = patched.instructions.filterIsInstance<RegisterRangeInstruction>()
            .dropLast(1)
            .associate { it.startRegister to (it as ReferenceInstruction).reference.toString().substringAfter("->") }

        assertTrue(hooked.getValue(11).startsWith("privateUploadRecipients"))
        assertTrue(hooked.getValue(12).startsWith("privateUploadSelfOnly"))
        assertTrue(hooked.getValue(13).startsWith("privateUploadAllSelected"))
        assertTrue(hooked.getValue(25).startsWith("privateUploadGroup"))
        assertTrue(hooked.getValue(26).startsWith("privateUploadGroup"))
    }

    @Test
    fun `time caption hook shifts the instant and decorates the returned text`() {
        val make = ImmutableMethodReference("Ljava/time/Instant;", "ofEpochMilli", listOf("J"), "Ljava/time/Instant;")
        val patched = method(emptyList()) {
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 1, 2, 0, 0, 0, make))
            addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3))
            addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 4))
        }.apply {
            filterTimeCaption()
            filterTimeCaption()
        }
        val refs = patched.references()

        assertTrue(refs[2].contains("->captionInstant("))
        assertTrue(refs[4].contains("->timeCaption("))
        assertEquals(1, refs.count { it.contains("->captionInstant(") })
        assertEquals(Opcode.RETURN_OBJECT, patched.instructions.last().opcode)
    }

    @Test
    fun `send stage hook passes the id and stage on entry`() {
        val patched = ImmutableMethod(
            "Lcom/example/Send;",
            "<init>",
            (List(12) { "I" } + "Lcom/example/Stage;").map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(15).apply { addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID)) },
        ).toMutable().apply { reportSendStage() }

        assertTrue(patched.references()[0].contains("->onSendStage(Ljava/lang/String;Ljava/lang/Object;)V"))
    }

    @Test
    fun `zoom hook captures the camera on entry and every returned state`() {
        val patched = method(emptyList()) {
            addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 1))
            addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 3))
        }.apply { reportZoomState("p") }
        val refs = patched.references()

        assertEquals("p", refs[0])
        assertTrue(refs[1].contains("->attachZoomCamera("))
        assertEquals(2, refs.count { it.contains("->zoomState(") })
        assertEquals("Locket Hardware Button Zoom", locketVolumeZoomPatch.name)
    }

    @Test
    fun `torch path is read from the zoom setter and refused when the shape changes`() {
        val camera = "Lcom/example/Camera;"
        val control = "Lcom/example/Control;"
        val future = "Lcom/example/Future;"
        val code = method(emptyList()) {
            val field = ImmutableFieldReference("Lcom/example/Wrapper;", "P0", camera)
            addInstruction(BuilderInstruction22c(Opcode.IGET_OBJECT, 0, 6, field))
            val getter = ImmutableMethodReference(camera, "b", emptyList(), "Lcom/example/Base;")
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, getter))
            val zoom = ImmutableMethodReference(control, "e", listOf("F"), future)
            addInstruction(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 7, 6, 0, 0, 0, zoom))
            addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
        }.instructions.toList()

        assertEquals("P0,b,i", torchPath(code) { type, result -> "i".takeIf { type == control && result == future } })
        assertNull(torchPath(code) { _, _ -> null })
        assertNull(torchPath(code.drop(1)) { _, _ -> "i" })
        assertNull(torchPath(emptyList()) { _, _ -> "i" })
    }

    @Test
    fun `display models are renamed and the fetched model is only read`() {
        val text = "Ljava/lang/String;"
        fun constructor() = ImmutableMethod(
            "Lcom/example/Profile;", "<init>", List(5) { ImmutableMethodParameter(text, null, null) }, "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, null, null,
            MutableMethodImplementation(6).apply { addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID)) },
        ).toMutable()

        val renamed = constructor().apply { applyNicknames(2, 4) }
        assertEquals(2, renamed.references().count { it.contains("->displayName(") })
        assertEquals(Opcode.RETURN_VOID, renamed.instructions.elementAt(4).opcode)

        val read = constructor().apply { recordFetchedUser() }
        assertTrue(read.references()[0].contains("->fetched("))
        assertEquals(Opcode.RETURN_VOID, read.instructions.elementAt(1).opcode)
        // Five parameters plus `this` fill all six registers, so v0 is p0.
        val reused = constructor().apply {
            addInstructions(0, "const/4 v0, 0x0")
        }
        assertEquals(0, reused.recordFetchedUser())
        assertEquals("Locket Friend Nicknames", locketFriendBookPatch.name)
    }

    @Test
    fun `ghost mode is published and Flag Lab loads the config reader hook`() {
        assertEquals("Locket Stealth Moment & Chat Ghost", locketStealthGhostModePatch.name)
        assertTrue(locketConfigReaderPatch in locketLiveFlagLabPatch.dependencies)
    }
}
