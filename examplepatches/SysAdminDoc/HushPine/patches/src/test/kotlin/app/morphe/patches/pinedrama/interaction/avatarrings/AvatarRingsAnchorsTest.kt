/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.avatarrings

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Remove avatar rings rests on, held to each declared PineDrama build: the feed avatar's bind
 * with its one story status read, the author live check it calls, and the profile picture's tap
 * with its LIVE check on the avatar view's map. Each fingerprint is the patch's own and must take
 * exactly one method, since the patcher takes the first it meets. PineDrama renames TikTok's
 * AvatarComponentView, so the profile tap is found by its getCurrentActiveBusiness call alone.
 */
class AvatarRingsAnchorsTest {
    @Test
    fun `every anchor is taken once, with the room its hook needs`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)

            val bind = only(version, FeedAvatarWrapBindFingerprint, classes)
            val reads = bind.feedStoryStatusReads()
            assertEquals("$version: the feed avatar reads the author's story status once", 1, reads.size)
            val (read, _) = reads.single()
            assertFalse("$version: nothing in ${bind.name} jumps past the story status read onto its filter",
                read + 2 in branchTargets(bind))

            val liveCheck = bind.authorLiveCheck()
            val live = classes[liveCheck.definingClass]?.methods?.singleOrNull {
                it.name == liveCheck.name && it.parameterTypes.map(CharSequence::toString) ==
                    liveCheck.parameterTypes.map(CharSequence::toString) && it.returnType == "Z"
            }
            assertNotNull("$version: the author live check $liveCheck is in the app", live)
            assertTrue("$version: the author live check returns its answer",
                live!!.implementation!!.instructions.any { it.opcode == Opcode.RETURN })

            val tap = only(version, ProfileAvatarClickFingerprint, classes)
            val site = storyOverLiveSite(tap)
            assertNotNull("$version: the profile picture's tap checks LIVE on the avatar view's map", site)
            assertFalse("$version: nothing in ${tap.name} jumps onto the LIVE key's load",
                site!!.index in branchTargets(tap))
        }
    }

    private fun only(version: String, fingerprint: Fingerprint, classes: Map<String, ClassDef>): Method {
        val taken = classes.values.flatMap { classDef -> classDef.methods.filter { fingerprint.takes(it, classDef) } }
        assertEquals("$version: ${fingerprint.javaClass.simpleName} takes ${taken.map { "${it.definingClass}->${it.name}" }}",
            1, taken.size)
        return taken.single()
    }

    /** The indexes of the instructions a branch or switch in [method] lands on. */
    private fun branchTargets(method: Method): Set<Int> {
        val code = method.implementation!!.instructions.toList()
        val addresses = ArrayList<Int>(code.size)
        var address = 0
        for (instruction in code) {
            addresses += address
            address += instruction.codeUnits
        }
        val indexAt = addresses.withIndex().associate { (index, at) -> at to index }
        val targets = HashSet<Int>()
        for ((index, instruction) in code.withIndex()) {
            if (instruction is OffsetInstruction && instruction.opcode != Opcode.PACKED_SWITCH &&
                instruction.opcode != Opcode.SPARSE_SWITCH
            ) {
                indexAt[addresses[index] + instruction.codeOffset]?.let(targets::add)
            }
        }
        // A switch's payload offsets count from the switch itself.
        for ((index, instruction) in code.withIndex()) {
            if (instruction.opcode != Opcode.PACKED_SWITCH && instruction.opcode != Opcode.SPARSE_SWITCH) continue
            val payloadIndex = indexAt[addresses[index] + (instruction as OffsetInstruction).codeOffset] ?: continue
            val payload = code[payloadIndex] as? SwitchPayload ?: continue
            for (element in payload.switchElements) {
                indexAt[addresses[index] + element.offset]?.let(targets::add)
            }
        }
        return targets
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
