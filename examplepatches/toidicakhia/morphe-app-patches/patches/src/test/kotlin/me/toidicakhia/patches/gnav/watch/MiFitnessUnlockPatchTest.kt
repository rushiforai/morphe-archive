package me.toidicakhia.patches.gnav.watch

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import org.junit.jupiter.api.Test

class MiFitnessUnlockPatchTest {
    private val getBooleanRef = ImmutableMethodReference("Landroid/content/SharedPreferences;", "getBoolean",
        listOf("Ljava/lang/String;", "Z"), "Z")

    @Test
    fun `patch metadata registers expected name, default on, compatibility, option, and dependency`() {
        assertEquals("Unlock Mi Fitness host & watch models", gnavUnlockMiFitnessPatch.name)
        assertTrue(gnavUnlockMiFitnessPatch.default)
        assertTrue(gnavUnlockMiFitnessPatch.compatibility?.contains(GNAV_COMPATIBILITY) == true)
        assertTrue(gnavBypassIntegrityPatch in gnavUnlockMiFitnessPatch.dependencies)
        val option = assertNotNull(gnavUnlockMiFitnessPatch.options["enableHiddenTools"])
        assertEquals(true, option.default)
    }

    @Test
    fun `patchMiFitnessHiddenToolsDefault flips dedicated const4 initializer in place`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/Settings;",
                "load",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("mifitness_tools_unlocked")),
                        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                        ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 3, 0, 1, 2, 0, 0, getBooleanRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 2),
                        ImmutableInstruction11x(Opcode.RETURN, 2),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchMiFitnessHiddenToolsDefault(method))
        val insns = method.implementation!!.instructions
        assertEquals(5, insns.size)
        val init = insns[1]
        assertEquals(Opcode.CONST_4, init.opcode)
        assertEquals(2, (init as OneRegisterInstruction).registerA)
        assertEquals(1, (init as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `patchMiFitnessHiddenToolsDefault inserts dedicated const4 when default register is shared before getBoolean`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/Settings;",
                "load",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    5,
                    listOf(
                        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("other_flag")),
                        ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 3, 0, 3, 2, 0, 0, getBooleanRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("mifitness_tools_unlocked")),
                        ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 3, 0, 1, 2, 0, 0, getBooleanRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 2),
                        ImmutableInstruction11x(Opcode.RETURN, 2),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchMiFitnessHiddenToolsDefault(method))
        val insns = method.implementation!!.instructions
        // Original shared const/4 v2, 0x0 must remain 0 so other_flag stays false.
        assertEquals(0, (insns[0] as NarrowLiteralInstruction).narrowLiteral)
        // Dedicated const/4 v2, 0x1 inserted right before the mifitness_tools_unlocked getBoolean call.
        assertEquals(Opcode.CONST_4, insns[5].opcode)
        assertEquals(2, (insns[5] as OneRegisterInstruction).registerA)
        assertEquals(1, (insns[5] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.INVOKE_INTERFACE, insns[6].opcode)
    }

    @Test
    fun `patchMiFitnessHiddenToolsDefault throws when default register is reused after getBoolean`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/Settings;",
                "load",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("mifitness_tools_unlocked")),
                        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                        ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 3, 0, 1, 2, 0, 0, getBooleanRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                        // defaultValReg v2 is still live after getBoolean.
                        ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 3, 0, 1, 2, 0, 0, getBooleanRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                        ImmutableInstruction11x(Opcode.RETURN, 3),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertFailsWith<PatchException> {
            patchMiFitnessHiddenToolsDefault(method)
        }
    }

    @Test
    fun `patchMiFitnessHiddenToolsDefault supports invoke-interface range`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/Settings;",
                "load",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("mifitness_tools_unlocked")),
                        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                        ImmutableInstruction3rc(Opcode.INVOKE_INTERFACE_RANGE, 0, 3, getBooleanRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 2),
                        ImmutableInstruction11x(Opcode.RETURN, 2),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchMiFitnessHiddenToolsDefault(method))
        val init = method.implementation!!.instructions[1]
        assertEquals(Opcode.CONST_4, init.opcode)
        assertEquals(2, (init as OneRegisterInstruction).registerA)
        assertEquals(1, (init as NarrowLiteralInstruction).narrowLiteral)
    }
}
