/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.profile

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.patches.threads.misc.extension.indexOfNote
import app.morphe.patches.threads.misc.extension.noteAt
import app.morphe.patches.threads.misc.extension.noteSmali
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.util.argumentRegister
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide ghost post bubbles on each declared build: the profile header's bubble asks the extension
 * for its flag first thing, and the main feed asks it for the row's flag right before its
 * AnimatedVisibility takes it. Anything that would make a hook miss the flag it's meant for is
 * refused before either method changes.
 */
class HideGhostPostBubblesFixtureTest {
    @Test
    fun `each declared build asks the extension whether its ghost post bubbles show`() {
        for (name in listOf("showOnProfile", "showTray")) {
            val extension = ExtensionDex.classDef(GHOST_POST_BUBBLES).methods.single { it.name == name }
            assertTrue(name, AccessFlags.STATIC.isSet(extension.accessFlags) && AccessFlags.PUBLIC.isSet(extension.accessFlags))
            assertEquals(name, "Z", extension.parameterTypes.joinToString(""))
            assertEquals(name, "Z", extension.returnType)
        }

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val methods = classes(build).flatMap { it.methods }
            // Read apart from the patch: Compose's AnimatedVisibility functions share one class.
            val animated = methods.filter { it.holdsNote(ANIMATED_VISIBILITY_NOTE) }.map { it.definingClass }.distinct().single()

            // The header bubble: one function, whose last parameter, a boolean, goes unchanged into
            // its one AnimatedVisibility call as the flag.
            val bubble = methods.filter { it.holdsNote(PROFILE_BUBBLE_NOTE) }.one("$where: the header bubble") { it.signature() }
            val bubbleBody = bubble.body()
            val parameter = bubble.parameterTypes.lastIndex
            assertEquals("$where: the flag", "Z", bubble.parameterTypes[parameter].toString())
            // The eighth parameter, after two Compose ints, on 450.
            assertEquals(where, 7, parameter)
            val register = bubble.parameterRegisterNumber(parameter)
            val bubbleCall = bubbleBody.indices.filter { bubbleBody[it].callsInto(animated) }
                .one("$where: the header bubble's AnimatedVisibility call") { "$it ${bubbleBody[it].getReference<MethodReference>()}" }
            assertEquals(where, register, bubbleBody[bubbleCall].flagRegister())

            // The feed's row: one function, drawn from a content lambda, a three argument invoke, whose
            // class one AnimatedVisibility caller builds with the row's key. Since 459 the class is a
            // merged lambda another screen hands to AnimatedVisibility too, with its own key. There the
            // flag is a boolean field of the caller.
            val tray = methods.single { method -> FEED_TRAY_NOTES.any { method.holdsNote(it) } }
            val drawer = methods.single { it.drawsRow(tray) }
            val trayKey = drawer.caseHolding(drawer.body().indexOfFirst { it.calls(tray) })
            val wrapper = methods.filter { method ->
                method.body().any { it.callsInto(animated) } && method.buildsWithKey(drawer.definingClass, trayKey)
            }.one("$where: the AnimatedVisibility building ${drawer.definingClass} with key $trayKey") { it.signature() }
            val wrapperBody = wrapper.body()
            val trayCall = wrapperBody.indices.filter { wrapperBody[it].callsInto(animated) }
                .one("$where: the row's AnimatedVisibility call") { "$it ${wrapperBody[it].getReference<MethodReference>()}" }
            val flag = wrapperBody[trayCall].flagRegister()
            val set = (trayCall - 1 downTo 0).first { (wrapperBody[it] as? OneRegisterInstruction)?.registerA == flag }
            assertEquals(where, Opcode.IGET_BOOLEAN, wrapperBody[set].opcode)
            assertEquals(where, wrapper.definingClass, wrapperBody[set].getReference<FieldReference>()!!.definingClass)

            val context = context(build)
            assertEquals(where, 0, status(context))
            val profile = context.profileBubble()
            assertEquals(where, bubble.signature(), profile.method.signature())
            assertEquals(where, parameter, profile.parameter)
            assertEquals(where, bubbleCall, profile.call)
            val row = context.feedTray()
            assertEquals(where, wrapper.signature(), row.method.signature())
            assertEquals(where, trayCall, row.call)
            assertEquals(where, flag, row.flag)
            hideGhostPostBubblesPatch.execute(context)

            val patchedBubble = context.mutable(bubble).body()
            assertEquals(where, bubble.implementation!!.registerCount, context.mutable(bubble).implementation!!.registerCount)
            assertEquals(where, bubbleBody.size + 2, patchedBubble.size)
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, patchedBubble[0].opcode)
            assertEquals(where, SHOW_ON_PROFILE, patchedBubble[0].getReference<MethodReference>().toString())
            assertEquals(where, register, (patchedBubble[0] as RegisterRangeInstruction).startRegister)
            assertEquals(where, 1, (patchedBubble[0] as RegisterRangeInstruction).registerCount)
            // The answer goes back in the flag's own register and nowhere else.
            assertEquals(where, Opcode.MOVE_RESULT, patchedBubble[1].opcode)
            assertEquals(where, register, (patchedBubble[1] as OneRegisterInstruction).registerA)
            assertEquals(where, bubbleBody.map { it.opcode }, patchedBubble.drop(2).map { it.opcode })
            assertEquals(where, register, patchedBubble[bubbleCall + 2].flagRegister())

            val patchedWrapper = context.mutable(wrapper).body()
            assertEquals(where, wrapper.implementation!!.registerCount, context.mutable(wrapper).implementation!!.registerCount)
            assertEquals(where, wrapperBody.size + 2, patchedWrapper.size)
            assertEquals(where, SHOW_TRAY, patchedWrapper[trayCall].getReference<MethodReference>().toString())
            assertEquals(where, flag, (patchedWrapper[trayCall] as RegisterRangeInstruction).startRegister)
            assertEquals(where, 1, (patchedWrapper[trayCall] as RegisterRangeInstruction).registerCount)
            assertEquals(where, Opcode.MOVE_RESULT, patchedWrapper[trayCall + 1].opcode)
            assertEquals(where, flag, (patchedWrapper[trayCall + 1] as OneRegisterInstruction).registerA)
            // The AnimatedVisibility call follows the answer and reads it.
            assertTrue(where, patchedWrapper[trayCall + 2].callsInto(animated))
            assertEquals(where, flag, patchedWrapper[trayCall + 2].flagRegister())
            assertEquals(where, wrapperBody.map { it.opcode },
                patchedWrapper.take(trayCall).map { it.opcode } + patchedWrapper.drop(trayCall + 2).map { it.opcode })

            // Nothing else in the feed or the tray changed.
            assertEquals(where, tray.body().map { it.opcode }, context.mutable(tray).body().map { it.opcode })
            assertEquals(where, drawer.body().map { it.opcode }, context.mutable(drawer).body().map { it.opcode })
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a header flag written over before its AnimatedVisibility call is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val profile = context.profileBubble()
            val register = profile.method.parameterRegisterNumber(profile.parameter)
            context.mutable(profile.method).addInstructions(profile.call, "const/16 v$register, 0x1")
            val error = assertThrows(build.name, PatchException::class.java) { hideGhostPostBubblesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("writes over parameter ${profile.parameter}"))
            assertEquals(build.name, 0, status(context))
            assertFalse(build.name, context.mutable(profile.method).body().any { it.calls(SHOW_ON_PROFILE) })
        }
    }

    @Test
    fun `a jump to the feed's AnimatedVisibility call is refused, and the header is left alone`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val profile = context.profileBubble()
            val row = context.feedTray()
            val wrapper = context.mutable(row.method)
            wrapper.addInstructionsWithLabels(0, "goto :call", ExternalLabel("call", wrapper.getInstruction(row.call)))
            val error = assertThrows(build.name, PatchException::class.java) { hideGhostPostBubblesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("not only from the instruction before it"))
            assertEquals(build.name, 0, status(context))
            // Both are checked before either changes.
            assertFalse(build.name, context.mutable(profile.method).body().any { it.calls(SHOW_ON_PROFILE) })
            assertFalse(build.name, wrapper.body().any { it.calls(SHOW_TRAY) })
        }
    }

    @Test
    fun `another screen's AnimatedVisibility built with the row's key is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val methods = classes(build).flatMap { it.methods }
            val animated = methods.filter { it.holdsNote(ANIMATED_VISIBILITY_NOTE) }.map { it.definingClass }.distinct().single()
            val tray = methods.single { method -> FEED_TRAY_NOTES.any { method.holdsNote(it) } }
            val drawer = methods.single { it.drawsRow(tray) }
            val trayKey = drawer.caseHolding(drawer.body().indexOfFirst { it.calls(tray) })!!
            val context = context(build)
            val profile = context.profileBubble()
            val row = context.feedTray()
            // The other screen that hands the drawer to AnimatedVisibility, built with the row's key instead.
            val other = methods.single { method ->
                method.body().any { it.callsInto(animated) } && method.builds(setOf(drawer.definingClass)) &&
                    method.signature() != row.method.signature()
            }
            val mutable = context.mutable(other)
            val init = mutable.body().indexOfFirst {
                it.getReference<MethodReference>()?.let { called -> called.definingClass == drawer.definingClass && called.name == "<init>" } == true
            }
            val register = mutable.body()[init].argumentRegister(1)!!
            mutable.addInstructions(init, "const/16 v$register, $trayKey")
            val error = assertThrows(build.name, PatchException::class.java) { hideGhostPostBubblesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertEquals(build.name, 0, status(context))
            assertFalse(build.name, context.mutable(profile.method).body().any { it.calls(SHOW_ON_PROFILE) })
            assertFalse(build.name, context.mutable(row.method).body().any { it.calls(SHOW_TRAY) })
        }
    }

    @Test
    fun `a second header bubble note is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val bubble = context.mutable(context.profileBubble().method)
            val note = bubble.body().indexOfNote(PROFILE_BUBBLE_NOTE)
            val register = (bubble.body()[note] as OneRegisterInstruction).registerA
            bubble.addInstructions(note, noteSmali(PROFILE_BUBBLE_NOTE, register))
            val error = assertThrows(build.name, PatchException::class.java) { hideGhostPostBubblesPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertEquals(build.name, 0, status(context))
        }
    }

    @Test
    fun `a missing or second feed tray note is refused before either hook changes`() {
        for (build in Fixtures.declaredBuilds()) {
            for (duplicate in listOf(false, true)) {
                val context = context(build)
                val profile = context.profileBubble()
                val tray = classes(build).flatMap { it.methods }.single { method -> FEED_TRAY_NOTES.any { method.holdsNote(it) } }
                val method = context.mutable(tray)
                val note = FEED_TRAY_NOTES.map { method.body().indexOfNote(it) }.single { it >= 0 }
                val register = (method.body()[note] as OneRegisterInstruction).registerA
                if (duplicate) {
                    method.addInstructions(note, noteSmali(method.body().noteAt(note)!!, register))
                } else {
                    method.replaceInstruction(note, "const v$register, 0x1234567")
                }
                val error = assertThrows(build.name, PatchException::class.java) { hideGhostPostBubblesPatch.execute(context) }
                assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("expected exactly one match, found ${if (duplicate) 2 else 0}"))
                assertEquals(build.name, 0, status(context))
                assertFalse(build.name, context.mutable(profile.method).body().any { it.calls(SHOW_ON_PROFILE) })
                assertFalse(build.name, method.body().any { it.calls(SHOW_TRAY) })
            }
        }
    }

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun Instruction.calls(method: String) = getReference<MethodReference>()?.toString() == method

    private fun Instruction.calls(method: Method) = calls(method.signature())

    /** A content lambda's invoke that draws [tray]. */
    /** The one element, or a failure that names every candidate. */
    private fun <T> List<T>.one(what: String, describe: (T) -> String): T =
        singleOrNull() ?: throw AssertionError("$what: expected one, found ${map(describe)}")

    private fun Method.drawsRow(tray: Method) = name == "invoke" && parameterTypes.size == 3 &&
        implementation?.instructions?.any { it.calls(tray) } == true

    private fun Method.builds(types: Set<String>) = implementation?.instructions?.any {
        it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type in types
    } == true

    /**
     * The key of the switch case in this merged lambda's invoke that holds instruction [at], read by
     * layout: the case whose code starts last at or before it. Null when the invoke doesn't switch.
     */
    private fun Method.caseHolding(at: Int): Int? {
        val body = body()
        val switchAt = body.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
        if (switchAt < 0) return null
        val addresses = body.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        val payload = body[addresses.indexOf(addresses[switchAt] + (body[switchAt] as OffsetInstruction).codeOffset)] as SwitchPayload
        return payload.switchElements.filter { addresses[switchAt] + it.offset <= addresses[at] }.maxBy { it.offset }.key
    }

    /**
     * Whether this method builds [type] with [key] as its constructor's first argument, set by a
     * constant right above the call, or builds it at all when [key] is null.
     */
    private fun Method.buildsWithKey(type: String, key: Int?): Boolean {
        if (key == null) return builds(setOf(type))
        val body = body()
        return body.indices.any { made ->
            if (body[made].opcode != Opcode.NEW_INSTANCE || body[made].getReference<TypeReference>()?.type != type) return@any false
            val init = (made + 1 until body.size).first {
                body[it].getReference<MethodReference>()?.let { called -> called.definingClass == type && called.name == "<init>" } == true
            }
            // `this` is argument 0; the key is the int after it. Every write that can reach the
            // constructor has to load the key: Redex reuses a register holding a constant, so the
            // last load above it in the listing can sit on a path that never gets there.
            val register = body[init].argumentRegister(1)!!
            val reaching = reaching(init, setOf(register))
            !reaching.fromEntry && reaching.writes.isNotEmpty() && reaching.writes.all { set ->
                body[set].opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                    (body[set] as NarrowLiteralInstruction).narrowLiteral == key
            }
        }
    }

    /** A static call into [type] that takes one boolean: an AnimatedVisibility function, when [type] holds them. */
    private fun Instruction.callsInto(type: String) =
        (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
            getReference<MethodReference>()?.let { it.definingClass == type && it.parameterTypes.count { p -> p.toString() == "Z" } == 1 } == true

    /** The register a call to an AnimatedVisibility function hands its visible flag in, its one boolean. */
    private fun Instruction.flagRegister(): Int {
        val types = getReference<MethodReference>()!!.parameterTypes.map { it.toString() }
        return argumentRegister(types.takeWhile { it != "Z" }.sumOf { if (it == "J" || it == "D") 2 else 1 })!!
    }

    private fun BytecodePatchContext.mutable(method: Method) = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + classes(build))

    private fun classes(build: File): List<ClassDef> = fixtures.getOrPut(build) {
        val noted = FixtureDex.classesWhere(build, { true }) { method -> NOTES.any { method.holdsNote(it) } }
        val tray = noted.flatMap { it.methods }.single { method -> FEED_TRAY_NOTES.any { method.holdsNote(it) } }
        val drawers = FixtureDex.classesWhere(build, { true }) { it.drawsRow(tray) }
        val types = drawers.map { it.type }.toSet()
        (noted + drawers + FixtureDex.classesWhere(build, { true }) { it.builds(types) }).distinctBy { it.type }
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideGhostPostBubbles" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        val NOTES = listOf(PROFILE_BUBBLE_NOTE, ANIMATED_VISIBILITY_NOTE) + FEED_TRAY_NOTES

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<List<ClassDef>>()
    }
}
