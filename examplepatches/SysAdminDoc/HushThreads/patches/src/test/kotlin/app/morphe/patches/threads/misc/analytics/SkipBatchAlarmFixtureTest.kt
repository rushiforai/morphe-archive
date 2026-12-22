/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 * Original regression test for discussion #46.
 */
package app.morphe.patches.threads.misc.analytics

import app.morphe.ExtensionDex
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.*
import org.junit.Assert.*
import org.junit.Test

class SkipBatchAlarmFixtureTest {
    @Test fun onlyTheBatchGuardChanges() {
        for (build in Fixtures.declaredBuilds()) {
            val owners = FixtureDex.classesWhere(build, { BatchAlarmSite.ACTION in it.stringSection }) {
                BatchAlarmSite.locate(it) != null
            }
            val owner = owners.single()
            val method = owner.methods.single { BatchAlarmSite.locate(it) != null }
            val site = BatchAlarmSite.locate(method)!!
            // Refuse a flag branch redirected into the scheduler or a replaced broadcast token.
            val redirected = MutableMethod(method)
            redirected.implementation!!.apply {
                replaceInstruction(site.insert, BuilderInstruction21t(
                    Opcode.IF_NEZ, site.register, newLabelForIndex(site.insert + 1),
                ))
            }
            assertNull(BatchAlarmSite.locate(redirected))
            val overwritten = MutableMethod(method)
            overwritten.implementation!!.apply {
                val factory = instructions.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() == site.factory
                }
                val token = (instructions[factory + 1] as OneRegisterInstruction).registerA
                addInstruction(factory + 2, BuilderInstruction11n(Opcode.CONST_4, token, 0))
            }
            assertNull(BatchAlarmSite.locate(overwritten))
            val wrongFlag = MutableMethod(method)
            wrongFlag.implementation!!.apply {
                val source = (instructions.first() as OneRegisterInstruction).registerA
                replaceInstruction(0, BuilderInstruction11n(Opcode.CONST_4, source, 0))
            }
            assertNull(BatchAlarmSite.locate(wrongFlag))
            val wrongIntent = MutableMethod(method)
            wrongIntent.implementation!!.apply {
                val action = instructions.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() == BatchAlarmSite.ACTION
                }
                val intent = (instructions[action + 1] as FiveRegisterInstruction).registerC
                addInstruction(action + 2, BuilderInstruction11n(Opcode.CONST_4, intent, 0))
            }
            assertNull(BatchAlarmSite.locate(wrongIntent))
            val controls = FixtureDex.classes(build, setOf(
                BatchAlarmSite.RECEIVER, site.factory.substringBefore("->"),
            ))
            assertEquals(2, controls.size)
            val inputs = (owners + controls.values).distinctBy { it.type }
            val ctx = PatchContexts.of(ExtensionDex.classes() + inputs)
            val status = "Lapp/morphe/extension/hushthreads/settings/SettingsStatus;"
            fun flag() = ctx.mutableClassDefBy(status).methods.single {
                it.name == "skipBatchAlarm"
            }.implementation!!.instructions.first() as WideLiteralInstruction
            assertEquals(0L, flag().wideLiteral)
            skipBatchAlarmPatch.execute(ctx)
            assertEquals(1L, flag().wideLiteral)
            for (type in inputs) for (original in type.methods) {
                val before = original.implementation?.instructions?.toList() ?: continue
                val changed = ctx.mutableClassDefBy(type.type).methods.single { it.toString() == original.toString() }
                val after = changed.implementation!!.instructions.toList()
                fun keys(ins: List<Instruction>) = ins.map {
                    it.opcode to (it as? ReferenceInstruction)?.reference?.toString()
                }
                if (original != method) {
                    assertEquals(keys(before), keys(after))
                    continue
                }
                val i = site.insert
                assertEquals(before.size + 2, after.size)
                assertEquals(keys(before), keys(after.take(i) + after.drop(i + 2)))
                assertEquals(Opcode.INVOKE_STATIC_RANGE, after[i].opcode)
                assertEquals(BatchAlarmSite.HELPER + "->" + BatchAlarmSite.NAME + "(Z)Z",
                    (after[i] as ReferenceInstruction).reference.toString())
                assertEquals(site.register, (after[i] as RegisterRangeInstruction).startRegister)
                assertEquals(Opcode.MOVE_RESULT, after[i + 1].opcode)
                assertEquals(site.register, (after[i + 1] as OneRegisterInstruction).registerA)
                assertEquals(Opcode.IF_NEZ, after[i + 2].opcode)
                assertEquals(site.register, (after[i + 2] as OneRegisterInstruction).registerA)
                fun target(ins: List<Instruction>, branch: Int): Int {
                    val offset = (ins[branch] as OffsetInstruction).codeOffset
                    var distance = 0
                    var cursor = branch
                    while (distance < offset) distance += ins[cursor++].codeUnits
                    assertEquals(offset, distance)
                    return cursor
                }
                val exit = target(before, i)
                assertEquals(exit + 2, target(after, i + 2))
                assertEquals(Opcode.RETURN_VOID, after[exit + 2].opcode)
                assertNull(BatchAlarmSite.locate(changed))
            }
            val twin = ImmutableMethod(owner.type, "syntheticDuplicateScheduler", method.parameters,
                method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions, method.implementation)
            val duplicateOwner = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass,
                owner.interfaces, owner.sourceFile, owner.annotations, owner.fields, owner.methods.toList() + twin)
            val ambiguous = PatchContexts.of(ExtensionDex.classes() + controls.values + duplicateOwner)
            val error = assertThrows(PatchException::class.java) { skipBatchAlarmPatch.execute(ambiguous) }
            assertTrue(error.message!!.contains("found 2"))
            val missing = PatchContexts.of(ExtensionDex.classes() + controls.values)
            assertThrows(PatchException::class.java) { skipBatchAlarmPatch.execute(missing) }
        }
    }
}
