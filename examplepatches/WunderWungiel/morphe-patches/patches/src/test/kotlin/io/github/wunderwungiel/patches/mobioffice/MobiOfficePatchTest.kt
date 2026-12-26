package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.util.AppArchive
import java.io.ByteArrayInputStream
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class MobiOfficePatchTest {
    @Test
    fun `patch metadata is concise and restricted to analyzed 17_0_61953`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks MobiOffice Premium and removes paywall restrictions.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
        val compatibility = unlockPremiumPatch.compatibility!!.single()
        assertEquals("com.mobisystems.office", compatibility.packageName)
        assertEquals("MobiOffice", compatibility.name)
        val target = compatibility.targets.single()
        assertEquals("17.0.61953", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 61953 }, target.versionCodes)
        assertEquals(29, target.minSdk)
        assertFalse(target.isExperimental)
        assertTrue(originalDexCheck in unlockPremiumPatch.dependencies)
    }

    @Test
    fun `validate accepts only the analyzed build`() {
        MobiOfficeBuild.validate("com.mobisystems.office", "17.0.61953", "61953")
        assertFailsWith<PatchException> { MobiOfficeBuild.validate("com.mobisystems.office.beta", "17.0.61953", "61953") }
        assertFailsWith<PatchException> { MobiOfficeBuild.validate("com.mobisystems.office", "17.0.61954", "61953") }
        assertFailsWith<PatchException> { MobiOfficeBuild.validate("com.mobisystems.office", "17.0.61953", "61954") }
    }

    @Test
    fun `premium readers are found and every flag read is forced without touching other methods`() {
        val reader = readerClass()
        assertTrue(PremiumEdits.hasPremiumFlagRead(reader))
        assertEquals(2, PremiumEdits.premiumReadCount(reader))
        val classes = syntheticClasses().toMutableMap().apply { put(reader.type, MutableClass(reader)) }
        val before = classes.getValue(reader.type).methods.single { it.name == "keep" }.implementation!!.instructions.toList()
        PremiumEdits.apply({ classes.getValue(it) }, listOf(reader.type))

        val read = classes.getValue(reader.type).methods.single { it.name == "read" }.implementation!!
        val instructions = read.instructions
        assertEquals(
            listOf(Opcode.IGET_BOOLEAN, Opcode.CONST_4, Opcode.IGET_BOOLEAN, Opcode.CONST_4, Opcode.RETURN),
            instructions.map { it.opcode },
        )
        for (index in listOf(1, 3)) {
            val instruction = instructions[index]
            assertTrue(instruction is OneRegisterInstruction && instruction.registerA == 0)
            assertTrue(instruction is NarrowLiteralInstruction && instruction.narrowLiteral == 1)
        }
        assertEquals(before, classes.getValue(reader.type).methods.single { it.name == "keep" }.implementation!!.instructions.toList())
    }

    @Test
    fun `premium edits normalize license level features trial and purchase checks`() {
        val classes = syntheticClasses().toMutableMap().apply {
            put(readerType, MutableClass(readerClass()))
        }
        PremiumEdits.apply({ classes.getValue(it) }, listOf(readerType))

        val level = classes.getValue(PremiumEdits.licenseLevelType)
        val init = level.methods.single { it.name == "<init>" }.implementation!!.instructions
        assertEquals(3, init.size)
        assertConst(init[0], 3, 2)
        assertEquals(Opcode.IPUT, init[1].opcode)

        assertConstReturn(level.methods.single { it.name == "d" }.implementation!!.instructions, 2, returnObject = false)

        val plan = classes.getValue(PremiumEdits.pricingPlanType)
        val planLicense = plan.methods.single { it.name == "j" }.implementation!!.instructions
        assertEquals(Opcode.SGET_OBJECT, planLicense[0].opcode)
        assertEquals("c", ((planLicense[0] as ReferenceInstruction).reference as FieldReference).name)
        assertEquals(Opcode.RETURN_OBJECT, planLicense[1].opcode)
        val planFeature = plan.methods.single { it.name == "e" }.implementation!!.instructions
        assertEquals(Opcode.CONST_STRING_JUMBO, planFeature[0].opcode)
        assertEquals("yes", ((planFeature[0] as ReferenceInstruction).reference as StringReference).string)
        assertEquals(Opcode.RETURN_OBJECT, planFeature[1].opcode)

        assertConstReturn(
            classes.getValue(PremiumEdits.serialNumberType).methods.single { it.name == "isLicenseLevelPremium" }
                .implementation!!.instructions,
            1, returnObject = false,
        )
        assertConstReturn(
            classes.getValue(PremiumEdits.premiumOwner).methods.single { it.name == "x" }.implementation!!.instructions,
            0, returnObject = false,
        )
        assertConstReturn(
            classes.getValue(PremiumEdits.goPremiumBaseType).methods.single { it.name == "shouldCheckIfPurchased" }
                .implementation!!.instructions,
            0, returnObject = false,
        )
        val finish = classes.getValue(PremiumEdits.goPremiumActivityType)
            .methods.single { it.name == "startAddOnsIfPremiumAndFinish" }.implementation!!.instructions
        assertEquals(listOf(Opcode.RETURN_VOID), finish.map { it.opcode })
    }

    @Test
    fun `license level parser is kept so that test activation stays off`() {
        val classes = syntheticClasses().toMutableMap().apply { put(readerType, MutableClass(readerClass())) }
        val before = parserBody(classes.getValue(PremiumEdits.licenseLevelType))
        PremiumEdits.apply({ classes.getValue(it) }, listOf(readerType))
        assertEquals(before, parserBody(classes.getValue(PremiumEdits.licenseLevelType)))
    }

    @Test
    fun `malformed targets and already patched inputs fail without changing any class`() {
        val missingTarget = syntheticClasses().toMutableMap().apply {
            remove(PremiumEdits.serialNumberType)
            put(readerType, MutableClass(readerClass()))
        }
        val beforeMissing = bodies(missingTarget.getValue(readerType))
        assertFailsWith<PatchException> {
            PremiumEdits.apply({ missingTarget[it] ?: throw PatchException("missing class") }, listOf(readerType))
        }
        assertEquals(beforeMissing, bodies(missingTarget.getValue(readerType)))

        val wrongLevels = syntheticClasses().toMutableMap().apply {
            val level = getValue(PremiumEdits.licenseLevelType)
            val fields = level.fields.filter { it.name != "c" }
            put(PremiumEdits.licenseLevelType, MutableClass(ImmutableClassDef(
                level.type, 1, level.superclass, level.interfaces, null, emptySet(), fields, level.methods)))
            put(readerType, MutableClass(readerClass()))
        }
        val beforeLevels = bodies(wrongLevels.getValue(readerType))
        assertFailsWith<PatchException> { PremiumEdits.apply({ wrongLevels.getValue(it) }, listOf(readerType)) }
        assertEquals(beforeLevels, bodies(wrongLevels.getValue(readerType)))

        val classes = syntheticClasses().toMutableMap().apply { put(readerType, MutableClass(readerClass())) }
        PremiumEdits.apply({ classes.getValue(it) }, listOf(readerType))
        val patched = classes.mapValues { bodies(it.value) }
        assertFailsWith<PatchException> { PremiumEdits.apply({ classes.getValue(it) }, listOf(readerType)) }
        assertEquals(patched, classes.mapValues { bodies(it.value) })

        assertFailsWith<PatchException> {
            PremiumEdits.apply({ classes[it] ?: throw PatchException("missing class") }, listOf("Lcom/example/Missing;"))
        }
    }

    @Test
    fun `integration - exact dex hashes and premium edits against the original archive`() {
        val path = System.getProperty("mobioffice.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set MOBIOFFICE_TEST_ARCHIVE to the original APKS")
        AppArchive(path!!).use { archive ->
            val selected = linkedMapOf<String, ClassDef>()
            val readers = mutableListOf<String>()
            var totalReads = 0
            for ((dexPath, expectedHash) in MobiOfficeBuild.dexSha256) {
                val bytes = archive.read(dexPath)
                assertEquals(expectedHash, NativePatcher.sha256(bytes), dexPath)
                val dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(bytes))
                for (classDef in dex.classes) {
                    val reads = PremiumEdits.premiumReadCount(classDef)
                    if (reads > 0) {
                        readers += classDef.type
                        totalReads += reads
                    }
                    if (reads > 0 || classDef.type in targetTypes) selected[classDef.type] = classDef
                }
            }
            assertEquals(110, totalReads)
            assertEquals(67, readers.size)
            val classes = selected.mapValues { MutableClass(it.value) }.toMutableMap()
            val parserBefore = parserBody(classes.getValue(PremiumEdits.licenseLevelType))
            PremiumEdits.apply({ classes.getValue(it) }, readers)

            for (type in readers) {
                val owner = classes.getValue(type)
                for (method in owner.methods) {
                    val instructions = method.implementation?.instructions ?: continue
                    instructions.forEachIndexed { index, instruction ->
                        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                        if (instruction.opcode == Opcode.IGET_BOOLEAN && field?.definingClass == PremiumEdits.premiumOwner &&
                            field.name == PremiumEdits.premiumFlag && field.type == "Z") {
                            val destination = (instruction as TwoRegisterInstruction).registerA
                            val next = instructions.getOrNull(index + 1)
                            assertNotNull(next, "$type->${method.name} premium read without forced constant")
                            assertTrue(next.opcode == Opcode.CONST_4 && next is OneRegisterInstruction &&
                                next.registerA == destination && next is NarrowLiteralInstruction && next.narrowLiteral == 1,
                                "$type->${method.name} premium read was not forced")
                        }
                    }
                }
            }
            val level = classes.getValue(PremiumEdits.licenseLevelType)
            val levelInit = level.methods.single { it.name == "<init>" }.implementation!!.instructions
            val levelInitWrite = levelInit.indexOfFirst { it.opcode == Opcode.IPUT }
            assertTrue(levelInitWrite > 0)
            val levelInitRegister = (levelInit[levelInitWrite] as TwoRegisterInstruction).registerA
            assertConst(levelInit[levelInitWrite - 1], levelInitRegister, 2)
            // Lyve.U() turns on test activation if the parser returns a level for a missing setting.
            assertEquals(parserBefore, parserBody(level))
            assertEquals(
                listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT),
                level.methods.single { it.name == "a" }.implementation!!.instructions.takeLast(2).map { it.opcode },
            )
            assertConstReturn(
                level.methods.single { it.name == "d" }.implementation!!.instructions,
                2, returnObject = false,
            )
            val plan = classes.getValue(PremiumEdits.pricingPlanType)
            val planLicense = plan.methods.single { it.name == "j" }.implementation!!.instructions
            val planField = (planLicense[0] as ReferenceInstruction).reference as FieldReference
            assertEquals(PremiumEdits.licenseLevelType, planField.definingClass)
            assertEquals("c", planField.name)
            assertEquals(Opcode.RETURN_OBJECT, planLicense[1].opcode)
            val planFeature = plan.methods.single { it.name == "e" }.implementation!!.instructions
            assertEquals("yes", ((planFeature[0] as ReferenceInstruction).reference as StringReference).string)
            assertEquals(Opcode.RETURN_OBJECT, planFeature[1].opcode)

            assertConstReturn(
                classes.getValue(PremiumEdits.serialNumberType).methods
                    .single { it.name == "isLicenseLevelPremium" && it.parameterTypes.isEmpty() }.implementation!!.instructions,
                1, returnObject = false,
            )
            assertConstReturn(
                classes.getValue(PremiumEdits.premiumOwner).methods
                    .single { it.name == "x" && it.parameterTypes.isEmpty() }.implementation!!.instructions,
                0, returnObject = false,
            )
            assertConstReturn(
                classes.getValue(PremiumEdits.goPremiumBaseType).methods
                    .single { it.name == "shouldCheckIfPurchased" }.implementation!!.instructions,
                0, returnObject = false,
            )
            val finish = classes.getValue(PremiumEdits.goPremiumActivityType).methods
                .single { it.name == "startAddOnsIfPremiumAndFinish" }.implementation!!.instructions
            assertEquals(listOf(Opcode.RETURN_VOID), finish.map { it.opcode })
            assertFailsWith<PatchException> { PremiumEdits.apply({ classes.getValue(it) }, readers) }
        }
    }

    private fun syntheticClasses(): Map<String, MutableClass> {
        val levelFields = listOf("a", "b", "c").map { field(PremiumEdits.licenseLevelType, it, PremiumEdits.licenseLevelType) } +
            field(PremiumEdits.licenseLevelType, "_oldLicenseType", "I")
        val level = MutableClass(ImmutableClassDef(
            PremiumEdits.licenseLevelType, 1, "Ljava/lang/Enum;", emptyList(), null, emptySet(), levelFields,
            listOf(
                method(PremiumEdits.licenseLevelType, "<init>", listOf("Ljava/lang/String;", "I", "I"), "V", 4, listOf(
                    ImmutableInstruction22c(Opcode.IPUT, 3, 0,
                        ImmutableFieldReference(PremiumEdits.licenseLevelType, "_oldLicenseType", "I")),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                )),
                method(PremiumEdits.licenseLevelType, "a", listOf("Ljava/lang/String;"), PremiumEdits.licenseLevelType, 2, listOf(
                    ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("premium")),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                )),
                method(PremiumEdits.licenseLevelType, "d", emptyList(), "I", 1, listOf(
                    ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                    ImmutableInstruction11x(Opcode.RETURN, 0),
                )),
            ),
        ))
        val plan = MutableClass(ImmutableClassDef(
            PremiumEdits.pricingPlanType, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(),
            listOf(
                method(PremiumEdits.pricingPlanType, "j",
                    listOf(PremiumEdits.licenseLevelType, "Ljava/util/Map;"), PremiumEdits.licenseLevelType, 3, listOf(
                        ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    )),
                method(PremiumEdits.pricingPlanType, "e", listOf("Ljava/lang/String;"), "Ljava/lang/String;", 2, listOf(
                    ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("no")),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                )),
            ),
        ))
        val serial = MutableClass(ImmutableClassDef(
            PremiumEdits.serialNumberType, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(),
            listOf(method(PremiumEdits.serialNumberType, "isLicenseLevelPremium", emptyList(), "Z", 2, listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ))),
        ))
        val license = MutableClass(ImmutableClassDef(
            PremiumEdits.premiumOwner, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(),
            listOf(field(PremiumEdits.premiumOwner, PremiumEdits.premiumFlag, "Z")),
            listOf(method(PremiumEdits.premiumOwner, "x", emptyList(), "Z", 2, listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ))),
        ))
        val goPremiumBase = MutableClass(ImmutableClassDef(
            PremiumEdits.goPremiumBaseType, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(),
            listOf(method(PremiumEdits.goPremiumBaseType, "shouldCheckIfPurchased", emptyList(), "Z", 1, listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ))),
        ))
        val goPremium = MutableClass(ImmutableClassDef(
            PremiumEdits.goPremiumActivityType, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(),
            listOf(method(PremiumEdits.goPremiumActivityType, "startAddOnsIfPremiumAndFinish", emptyList(), "V", 4, listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ))),
        ))
        return linkedMapOf(
            PremiumEdits.licenseLevelType to level,
            PremiumEdits.pricingPlanType to plan,
            PremiumEdits.serialNumberType to serial,
            PremiumEdits.premiumOwner to license,
            PremiumEdits.goPremiumBaseType to goPremiumBase,
            PremiumEdits.goPremiumActivityType to goPremium,
        )
    }

    private fun readerClass(): ImmutableClassDef {
        val field = ImmutableFieldReference(PremiumEdits.premiumOwner, PremiumEdits.premiumFlag, "Z")
        return ImmutableClassDef(
            readerType, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(),
            listOf(
                method(readerType, "read", emptyList(), "Z", 3, listOf(
                    ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, field),
                    ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, field),
                    ImmutableInstruction11x(Opcode.RETURN, 0),
                )),
                method(readerType, "keep", emptyList(), "I", 1, listOf(
                    ImmutableInstruction11n(Opcode.CONST_4, 0, 7),
                    ImmutableInstruction11x(Opcode.RETURN, 0),
                )),
            ),
        )
    }

    private fun field(owner: String, name: String, type: String) =
        ImmutableField(owner, name, type, 1, null, emptyList(), emptySet())

    private fun method(
        owner: String, name: String, parameters: List<String>, result: String, registers: Int,
        instructions: List<Instruction>,
    ) = ImmutableMethod(
        owner, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, result,
        1, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, instructions, emptyList(), emptyList()),
    )

    private fun parserBody(level: MutableClass): List<Instruction> =
        level.methods.single { it.name == "a" }.implementation!!.instructions.toList()

    private fun bodies(type: MutableClass): Map<String, List<Instruction>> =
        type.methods.associate { method ->
            val signature = method.name + "(" + method.parameterTypes.joinToString(",") + ")" + method.returnType
            signature to method.implementation?.instructions?.toList().orEmpty()
        }

    private fun assertConstReturn(instructions: List<Instruction>, value: Int, returnObject: Boolean) {
        assertEquals(2, instructions.size)
        assertConst(instructions[0], 0, value)
        assertEquals(if (returnObject) Opcode.RETURN_OBJECT else Opcode.RETURN, instructions[1].opcode)
    }

    private fun assertConst(instruction: Instruction, register: Int, value: Int) {
        assertEquals(Opcode.CONST_4, instruction.opcode)
        assertTrue(instruction is OneRegisterInstruction && instruction.registerA == register)
        assertTrue(instruction is NarrowLiteralInstruction && instruction.narrowLiteral == value)
    }

    private val targetTypes = setOf(
        PremiumEdits.licenseLevelType,
        PremiumEdits.pricingPlanType,
        PremiumEdits.serialNumberType,
        PremiumEdits.premiumOwner,
        PremiumEdits.goPremiumBaseType,
        PremiumEdits.goPremiumActivityType,
    )

    private companion object {
        const val readerType = "Lcom/example/Reader;"
    }
}
