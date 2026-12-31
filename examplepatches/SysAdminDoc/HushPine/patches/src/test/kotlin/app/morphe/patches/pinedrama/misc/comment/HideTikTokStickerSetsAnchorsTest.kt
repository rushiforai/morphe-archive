/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.comment

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val STICKER_SET_CREATOR_INFO = "Lcom/ss/android/ugc/aweme/im/sticker/api/model/StickerSetCreatorInfo;"

/**
 * What Hide TikTok's sticker sets rests on, held to each declared build: the sticker panel's sets
 * collector, which splits the account's sets between the curated sets section and the sticker
 * sets section with the curated check (setKind against CURATED), the StickerSetInfo fields the
 * extension reads by name, and a hook that hands the whole list over before that split.
 */
class HideTikTokStickerSetsAnchorsTest {
    @Test
    fun `each declared build has one sets collector that splits its list by setKind, and the fields the extension reads`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val collector = collectorOf(apk, classes.values)
            val instructions = collector.implementation!!.instructions.toList()
            val iterator = collector.panelSetsIteratorIndex()
            assertNotNull("$version: the collector no longer walks a list before its curated check", iterator)
            val check = instructions.indexOfFirst { it.getReference<MethodReference>()?.isCuratedCheck() == true }
            val section = instructions.indexOfFirst { it.getReference<MethodReference>()?.isCuratedSectionCall() == true }
            assertTrue("$version: iterator $iterator, curated check $check, section $section", iterator!! < check && check < section)
            // The split loop adds each set to one of two lists, so a set the hook leaves out reaches neither section.
            val adds = instructions.subList(iterator, section).count {
                it.getReference<MethodReference>()?.let { call -> call.name == "add" && call.definingClass == "Ljava/util/ArrayList;" } == true
            }
            assertTrue("$version: the split loop adds to $adds lists", adds >= 2)

            // The curated check reads StickerSetInfo.setKind and compares it with an enum's CURATED.
            val checkCall = instructions[check].getReference<MethodReference>()!!
            val checkBody = classes[checkCall.definingClass]!!.methods
                .single { it.name == checkCall.name && it.parameterTypes.map(CharSequence::toString) == listOf(STICKER_SET_INFO) }
                .implementation!!.instructions.mapNotNull { it.getReference<FieldReference>() }
            assertTrue("$version: ${checkCall.name} doesn't read setKind", checkBody.any { it.definingClass == STICKER_SET_INFO && it.name == "setKind" })
            assertTrue("$version: ${checkCall.name} doesn't compare with CURATED", checkBody.any { it.name == "CURATED" && it.type == it.definingClass })

            val info = classes[STICKER_SET_INFO]
            assertNotNull("$version: no $STICKER_SET_INFO", info)
            val fields = info!!.fields.filterNot { AccessFlags.STATIC.isSet(it.accessFlags) }.associate { it.name to it.type }
            mapOf(
                "setId" to "Ljava/lang/Long;",
                "name" to "Ljava/lang/String;",
                "setKind" to "Ljava/lang/Integer;",
                "viewerHasAdded" to "Ljava/lang/Boolean;",
                "authorUid" to "Ljava/lang/Long;",
                "creatorUserInfo" to STICKER_SET_CREATOR_INFO,
                "tierId" to "Ljava/lang/String;",
            ).forEach { (name, type) -> assertEquals("$version: StickerSetInfo.$name", type, fields[name]) }
            assertEquals(
                "$version: StickerSetCreatorInfo.uid",
                "Ljava/lang/Long;",
                classes[STICKER_SET_CREATOR_INFO]?.fields?.singleOrNull { it.name == "uid" && !AccessFlags.STATIC.isSet(it.accessFlags) }?.type,
            )
        }
    }

    @Test
    fun `the whole list goes through the extension right before the split loop and comes back in its register`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val native = collectorOf(apk, classesOf(apk).values)
            val before = native.implementation!!.instructions.toList()
            val index = native.panelSetsIteratorIndex()!!
            val sets = registersOf(before[index]).first()

            val hooked = MutableMethod(native)
            val landings = hooked.implementation!!.instructions
                .mapNotNull { (it as? BuilderOffsetInstruction)?.target?.location?.index }
            assertFalse("$version: something jumps to the iterator call the hook goes in front of", index in landings)
            hooked.filterPanelSets()
            val after = hooked.implementation!!.instructions.toList()

            assertEquals("$version: the hook", Opcode.INVOKE_STATIC_RANGE, after[index].opcode)
            val call = after[index] as RegisterRangeInstruction
            assertEquals("$version: the list's register", sets, call.startRegister)
            assertEquals(1, call.registerCount)
            val target = after[index].getReference<MethodReference>()!!
            assertEquals(STICKER_SETS_EXTENSION, target.definingClass)
            assertEquals("panelSets", target.name)
            assertEquals(listOf("Ljava/util/List;"), target.parameterTypes.map { it.toString() })
            assertEquals("Ljava/util/List;", target.returnType)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, after[index + 1].opcode)
            assertEquals(sets, (after[index + 1] as OneRegisterInstruction).registerA)
            assertEquals("$version: the iterator call follows", "iterator", after[index + 2].getReference<MethodReference>()?.name)
            assertEquals(
                "$version: everything around the hook is PineDrama's, in its own order",
                before.filter { it.opcode != Opcode.NOP }.map { it.opcode.kind() },
                (after.take(index) + after.drop(index + 2)).filter { it.opcode != Opcode.NOP }.map { it.opcode.kind() },
            )
            assertEquals(
                "$version: every jump still lands on the instruction it did",
                landings.map { if (it >= index) it + 2 else it },
                hooked.implementation!!.instructions.mapNotNull { (it as? BuilderOffsetInstruction)?.target?.location?.index },
            )
        }
    }

    /** The one method of the build the fingerprint takes. */
    private fun collectorOf(apk: File, classes: Collection<ClassDef>): Method {
        val taken = classes.flatMap { classDef -> classDef.methods.filter { StickerPanelSetsCollectorFingerprint.takes(it, classDef) } }
        assertEquals("${apk.name}: collectors ${taken.map { "${it.definingClass}->${it.name}" }}", 1, taken.size)
        return taken.single()
    }

    /** Every class of one build by type, the first dex holding a type winning, as Android loads it. */
    private fun classesOf(apk: File): Map<String, ClassDef> {
        val found = linkedMapOf<String, ClassDef>()
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) found.putIfAbsent(classDef.type, classDef)
        }
        return found
    }

    /** The registers an invoke names, in order. */
    private fun registersOf(instruction: Instruction): List<Int> = when (instruction) {
        is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
        is FiveRegisterInstruction -> listOf(
            instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG,
        ).take(instruction.registerCount)
        else -> emptyList()
    }

    /** GOTO_16 and GOTO_32 read as GOTO: an insert can push a plain goto past its reach. */
    private fun Opcode.kind(): Opcode = if (this == Opcode.GOTO_16 || this == Opcode.GOTO_32) Opcode.GOTO else this
}
