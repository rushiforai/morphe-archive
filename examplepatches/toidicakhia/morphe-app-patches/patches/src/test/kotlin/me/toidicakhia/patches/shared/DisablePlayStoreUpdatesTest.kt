package me.toidicakhia.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.concurrent.thread
import kotlin.test.*
import me.toidicakhia.patches.claude.system.claudeDisablePlayStoreUpdatesPatch
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.fixes.locketDisablePlayStoreUpdatesPatch
import me.toidicakhia.patches.vtvgo.vtvgoDisablePlayStoreAutoUpdatesPatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_SYSTEM
import me.toidicakhia.patches.w3schools.misc.update.disablePlayStoreUpdatesPatch as w3schoolsDisablePlayStoreUpdatesPatch

class DisablePlayStoreUpdatesTest {
    @Test
    fun `all 4 app patches preserve exact metadata, compatibility, category, and dependencies`() {
        assertEquals("Disable Play Store auto-updates", claudeDisablePlayStoreUpdatesPatch.name)
        assertFalse(claudeDisablePlayStoreUpdatesPatch.default)
        assertNull(claudeDisablePlayStoreUpdatesPatch.category)
        assertEquals(
            setOf("com.anthropic.claude"),
            claudeDisablePlayStoreUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
        assertEquals(1, claudeDisablePlayStoreUpdatesPatch.dependencies.size)

        assertEquals("Disable Play Store auto-updates", vtvgoDisablePlayStoreAutoUpdatesPatch.name)
        assertFalse(vtvgoDisablePlayStoreAutoUpdatesPatch.default)
        assertNull(vtvgoDisablePlayStoreAutoUpdatesPatch.category)
        assertEquals(
            setOf("vn.vtv.vtvgo"),
            vtvgoDisablePlayStoreAutoUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
        assertEquals(1, vtvgoDisablePlayStoreAutoUpdatesPatch.dependencies.size)

        assertEquals("Disable Play Store auto-updates", w3schoolsDisablePlayStoreUpdatesPatch.name)
        assertFalse(w3schoolsDisablePlayStoreUpdatesPatch.default)
        assertEquals(CATEGORY_SYSTEM, w3schoolsDisablePlayStoreUpdatesPatch.category)
        assertEquals(
            setOf("com.w3schools.app.prod"),
            w3schoolsDisablePlayStoreUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
        assertTrue(pairipLicenseBypassPatch in w3schoolsDisablePlayStoreUpdatesPatch.dependencies)
        assertEquals(2, w3schoolsDisablePlayStoreUpdatesPatch.dependencies.size)

        assertEquals("Disable Play Store auto-updates", locketDisablePlayStoreUpdatesPatch.name)
        assertFalse(locketDisablePlayStoreUpdatesPatch.default)
        assertEquals(LocketCategories.SYSTEM, locketDisablePlayStoreUpdatesPatch.category)
        assertEquals(
            setOf("com.locket.Locket"),
            locketDisablePlayStoreUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
        assertEquals(1, locketDisablePlayStoreUpdatesPatch.dependencies.size)

        listOf(claudeDisablePlayStoreUpdatesPatch, vtvgoDisablePlayStoreAutoUpdatesPatch,
            w3schoolsDisablePlayStoreUpdatesPatch, locketDisablePlayStoreUpdatesPatch).forEach { patch ->
            assertNotNull(patch.description)
            assertTrue(patch.description!!.contains("Int.MAX_VALUE"))
        }
    }

    @Test
    fun `PlayStoreUpdatesSession shares state across threads and resets cleanly`() {
        val session = PlayStoreUpdatesSession()
        val writerDone = CountDownLatch(1)
        val readerDone = CountDownLatch(1)
        var observedVersion = -1
        var observedSucceeded = false

        thread(name = "execute-thread") {
            session.originalVersionCode = 26121819
            session.bytecodeSucceeded = true
            writerDone.countDown()
        }
        assertTrue(writerDone.await(5, TimeUnit.SECONDS))

        thread(name = "finalize-thread") {
            observedVersion = session.originalVersionCode
            observedSucceeded = session.bytecodeSucceeded
            session.reset()
            readerDone.countDown()
        }
        assertTrue(readerDone.await(5, TimeUnit.SECONDS))

        assertEquals(26121819, observedVersion)
        assertTrue(observedSucceeded)
        assertEquals(0, session.originalVersionCode)
        assertFalse(session.bytecodeSucceeded)
    }

    @Test
    fun `spoof smali builders embed target package and hex versionCode`() {
        val intSmali = buildSpoofVersionCodeSmali("com.anthropic.claude", "0x18e98af")
        assertTrue(intSmali.contains("""const-string v1, "com.anthropic.claude""""))
        assertTrue(intSmali.contains("const v0, 0x18e98af"))
        assertTrue(intSmali.contains("iget v0, p0, Landroid/content/pm/PackageInfo;->versionCode:I"))

        val longSmali = buildSpoofVersionCodeLongSmali("vn.vtv.vtvgo", "0x3fb52")
        assertTrue(longSmali.contains("""const-string v1, "vn.vtv.vtvgo""""))
        assertTrue(longSmali.contains("const v0, 0x3fb52"))
        assertTrue(longSmali.contains("getLongVersionCode()J"))
    }

    private fun assembleAndAssertRegistersInBounds(
        returnType: String,
        smali: String,
        registerCount: Int = 3,
    ): List<Instruction> {
        val method = ImmutableMethod(
            "Lcom/example/MainActivity;",
            "spoofHelper",
            listOf(ImmutableMethodParameter("Landroid/content/pm/PackageInfo;", null, null)),
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(registerCount),
        ).toMutable().apply {
            addInstructions(0, smali)
        }
        val insns = method.implementation!!.instructions.toList()
        assertTrue(insns.isNotEmpty(), "Expected assembled instructions")
        for (ins in insns) {
            val regs = when (ins) {
                is FiveRegisterInstruction -> {
                    listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
                        .take(ins.registerCount)
                }
                is RegisterRangeInstruction -> {
                    (ins.startRegister until ins.startRegister + ins.registerCount).toList()
                }
                is ThreeRegisterInstruction -> listOf(ins.registerA, ins.registerB, ins.registerC)
                is TwoRegisterInstruction -> listOf(ins.registerA, ins.registerB)
                is OneRegisterInstruction -> listOf(ins.registerA)
                else -> emptyList()
            }
            for (reg in regs) {
                assertTrue(
                    reg in 0 until registerCount,
                    "Instruction ${ins.opcode} references out-of-bounds register v$reg (registerCount=$registerCount)",
                )
            }
        }
        return insns
    }

    @Test
    fun `spoof smali builders assemble into 3 registers with valid bounds and expected opcodes`() {
        val intSmali = buildSpoofVersionCodeSmali("com.anthropic.claude", "0x18e98af")
        val intInsns = assembleAndAssertRegistersInBounds("I", intSmali, registerCount = 3)
        val intOpcodes = intInsns.map { it.opcode }
        assertTrue(Opcode.IF_NEZ in intOpcodes)
        assertTrue(Opcode.CONST_4 in intOpcodes)
        assertTrue(Opcode.IGET_OBJECT in intOpcodes)
        assertTrue(Opcode.CONST_STRING in intOpcodes)
        assertTrue(Opcode.INVOKE_VIRTUAL in intOpcodes)
        assertTrue(Opcode.MOVE_RESULT in intOpcodes)
        assertTrue(Opcode.IF_EQZ in intOpcodes)
        assertTrue(Opcode.CONST in intOpcodes)
        assertTrue(Opcode.IGET in intOpcodes)
        assertTrue(intOpcodes.count { it == Opcode.RETURN } == 3)

        val longSmali = buildSpoofVersionCodeLongSmali("vn.vtv.vtvgo", "0x3fb52")
        val longInsns = assembleAndAssertRegistersInBounds("J", longSmali, registerCount = 3)
        val longOpcodes = longInsns.map { it.opcode }
        assertTrue(Opcode.IF_NEZ in longOpcodes)
        assertTrue(Opcode.CONST_WIDE_16 in longOpcodes)
        assertTrue(Opcode.IGET_OBJECT in longOpcodes)
        assertTrue(Opcode.CONST_STRING in longOpcodes)
        assertTrue(Opcode.INVOKE_VIRTUAL in longOpcodes)
        assertTrue(Opcode.MOVE_RESULT in longOpcodes)
        assertTrue(Opcode.IF_EQZ in longOpcodes)
        assertTrue(Opcode.CONST in longOpcodes)
        assertTrue(Opcode.INT_TO_LONG in longOpcodes)
        assertTrue(Opcode.SGET in longOpcodes)
        assertTrue(Opcode.CONST_16 in longOpcodes)
        assertTrue(Opcode.IF_LT in longOpcodes)
        assertTrue(Opcode.MOVE_RESULT_WIDE in longOpcodes)
        assertTrue(Opcode.IGET in longOpcodes)
        assertTrue(longOpcodes.count { it == Opcode.RETURN_WIDE } == 4)
    }

    @Test
    fun `injectVersionSpoofHelperIfAbsent is idempotent`() {
        val cls = MutableClass(
            ImmutableClassDef(
                "Lcom/example/MainActivity;",
                AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                null,
                null,
                null,
                null,
                null,
            ),
        )
        val smali = buildSpoofVersionCodeSmali("com.example", "0x2a")
        injectVersionSpoofHelperIfAbsent(cls, "exampleSpoofVersionCode", "I", smali)
        injectVersionSpoofHelperIfAbsent(cls, "exampleSpoofVersionCode", "I", smali)

        val helper = cls.methods.single { it.name == "exampleSpoofVersionCode" }
        assertEquals("I", helper.returnType)
        assertEquals(AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, helper.accessFlags)
        assertEquals(3, helper.implementation!!.registerCount)
        assertTrue(helper.implementation!!.instructions.isNotEmpty())
    }

    @Test
    fun `applyMaxVersionCode skips cloned packages when guardPackageName is set`() {
        fun manifestRoot(pkg: String, versionCode: String) =
            DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument().createElement("manifest").apply {
                setAttribute("package", pkg)
                setAttribute("android:versionCode", versionCode)
            }

        val stock = manifestRoot("com.locket.Locket", "676")
        applyMaxVersionCode(stock, guardPackageName = "com.locket.Locket")
        assertEquals(Int.MAX_VALUE.toString(), stock.getAttribute("android:versionCode"))

        val clone = manifestRoot("com.locket.Locket.clone", "676")
        applyMaxVersionCode(clone, guardPackageName = "com.locket.Locket")
        assertEquals("676", clone.getAttribute("android:versionCode"))

        val unguarded = manifestRoot("com.example.other", "42")
        applyMaxVersionCode(unguarded, guardPackageName = null)
        assertEquals(Int.MAX_VALUE.toString(), unguarded.getAttribute("android:versionCode"))
    }
}
