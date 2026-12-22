package me.toidicakhia.patches.gnav.watch

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import org.junit.jupiter.api.Test

class HuaweiHealthUnlockPatchTest {
    private val hasSigningCertRef = ImmutableMethodReference("Landroid/content/pm/PackageManager;",
        "hasSigningCertificate", listOf("Ljava/lang/String;", "[B", "I"), "Z")

    private val getPackagesForUidRef = ImmutableMethodReference("Landroid/content/pm/PackageManager;",
        "getPackagesForUid", listOf("I"), "[Ljava/lang/String;")

    private val getPackageInfoRef = ImmutableMethodReference("Landroid/content/pm/PackageManager;", "getPackageInfo",
        listOf("Ljava/lang/String;", "I"), "Landroid/content/pm/PackageInfo;")

    @Test
    fun `patch metadata registers expected name, default on, compatibility, and dependency`() {
        assertEquals("Unlock Huawei Health host", gnavUnlockHuaweiHealthPatch.name)
        assertTrue(gnavUnlockHuaweiHealthPatch.default)
        assertTrue(gnavUnlockHuaweiHealthPatch.compatibility?.contains(GNAV_COMPATIBILITY) == true)
        assertTrue(gnavBypassIntegrityPatch in gnavUnlockHuaweiHealthPatch.dependencies)
    }

    @Test
    fun `guarded getPackagesForUid caller forces move-result to 1 without inserting getPackageInfo`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lcom/gnavigation/mobile/fit4voice/VoiceBridgeService;",
                "e",
                listOf(ImmutableMethodParameter("I", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    8,
                    listOf(
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 7, 0, 0, 0, getPackagesForUidRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 7),
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            2,
                            ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 1, 1),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 5, 2, 4, 1, 0, hasSigningCertRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 4),
                        ImmutableInstruction11x(Opcode.RETURN, 4),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertEquals(1, patchHuaweiHealthSigningMethod(method))

        val insns = method.implementation!!.instructions
        assertTrue(
            insns.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getPackagesForUid"
            },
            "Caller UID package check must remain intact",
        )
        assertFalse(
            insns.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getPackageInfo"
            },
            "Already-guarded caller must not receive a redundant getPackageInfo probe",
        )

        val moveIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
        assertTrue(moveIdx > 0)
        val forced = insns[moveIdx + 1]
        assertEquals(Opcode.CONST_4, forced.opcode)
        assertEquals(4, (forced as OneRegisterInstruction).registerA)
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `negated signature mismatch caller preserves xor-int so mismatch evaluates to false`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/HealthConflict;",
                "isMismatch",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    6,
                    listOf(
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            0,
                            ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 1, 0, 2, 0, 0, getPackageInfoRef),
                        ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 0, 3, 4, 0, hasSigningCertRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                        ImmutableInstruction12x(Opcode.XOR_INT_2ADDR, 3, 4),
                        ImmutableInstruction11x(Opcode.RETURN, 3),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertEquals(1, patchHuaweiHealthSigningMethod(method))

        val insns = method.implementation!!.instructions
        val moveIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
        val forced = insns[moveIdx + 1]
        assertEquals(Opcode.CONST_4, forced.opcode)
        assertEquals(3, (forced as OneRegisterInstruction).registerA)
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.XOR_INT_2ADDR, insns[moveIdx + 2].opcode)
    }

    @Test
    fun `unguarded installed check injects getPackageInfo inside existing TryBlock before forcing 1`() {
        val insns = listOf<Instruction>(
            ImmutableInstruction21c(
                Opcode.CONST_STRING,
                2,
                ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
            ),
            ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 2, 5, 4, 0, hasSigningCertRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
            ImmutableInstruction11x(Opcode.RETURN, 3),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 3),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
            ImmutableInstruction11x(Opcode.RETURN, 3),
        )
        val tryStart = insns.take(2).sumOf { it.codeUnits }
        val tryLen = insns.subList(2, 5).sumOf { it.codeUnits }
        val handlerAddr = insns.take(5).sumOf { it.codeUnits }

        val method = MutableMethod(
            ImmutableMethod(
                "Lx/HealthCompat;",
                "isCompatible",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    8,
                    insns,
                    listOf(
                        ImmutableTryBlock(
                            tryStart,
                            tryLen,
                            listOf(ImmutableExceptionHandler(null, handlerAddr)),
                        ),
                    ),
                    emptyList(),
                ),
            ),
        )

        assertEquals(1, patchHuaweiHealthSigningMethod(method))

        val patched = method.implementation!!.instructions
        val moveIdx = patched.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
        assertTrue(moveIdx >= 0)

        val zeroFlags = patched[moveIdx + 1]
        assertEquals(Opcode.CONST_4, zeroFlags.opcode)
        assertEquals(3, (zeroFlags as OneRegisterInstruction).registerA)
        assertEquals(0, (zeroFlags as NarrowLiteralInstruction).narrowLiteral)

        val probe = patched[moveIdx + 2]
        assertEquals(Opcode.INVOKE_VIRTUAL, probe.opcode)
        val probeRef = (probe as ReferenceInstruction).reference as MethodReference
        assertEquals("Landroid/content/pm/PackageManager;", probeRef.definingClass)
        assertEquals("getPackageInfo", probeRef.name)
        assertEquals(listOf("Ljava/lang/String;", "I"), probeRef.parameterTypes.map { it.toString() })
        assertEquals("Landroid/content/pm/PackageInfo;", probeRef.returnType)
        val probeFive = probe as FiveRegisterInstruction
        assertEquals(listOf(1, 2, 3), listOf(probeFive.registerC, probeFive.registerD, probeFive.registerE))

        val forceOne = patched[moveIdx + 3]
        assertEquals(Opcode.CONST_4, forceOne.opcode)
        assertEquals(3, (forceOne as OneRegisterInstruction).registerA)
        assertEquals(1, (forceOne as NarrowLiteralInstruction).narrowLiteral)

        val tryBlock = method.implementation!!.tryBlocks.single()
        val tryStartAddr = tryBlock.startCodeAddress
        val tryEndAddr = tryStartAddr + tryBlock.codeUnitCount
        val probeOffset = patched.take(moveIdx + 2).sumOf { it.codeUnits }
        val forceOneOffset = patched.take(moveIdx + 3).sumOf { it.codeUnits }
        assertTrue(
            probeOffset >= tryStartAddr && probeOffset + probe.codeUnits <= tryEndAddr,
            "Inserted getPackageInfo [$probeOffset, ${probeOffset + probe.codeUnits}) must lie inside TryBlock [$tryStartAddr, $tryEndAddr)",
        )
        assertTrue(forceOneOffset >= tryStartAddr && forceOneOffset + forceOne.codeUnits <= tryEndAddr,
            "Inserted const/4 1 must lie inside TryBlock [$tryStartAddr, $tryEndAddr)")
    }

    @Test
    fun `unguarded installed check with TryBlock ending right after MOVE_RESULT throws PatchException`() {
        val insns = listOf<Instruction>(
            ImmutableInstruction21c(
                Opcode.CONST_STRING,
                2,
                ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
            ),
            ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 2, 5, 4, 0, hasSigningCertRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
            ImmutableInstruction11x(Opcode.RETURN, 3),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 3),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
            ImmutableInstruction11x(Opcode.RETURN, 3),
        )
        val tryStart = insns.take(2).sumOf { it.codeUnits }
        // Ends right after MOVE_RESULT (excludes RETURN).
        val tryLen = insns.subList(2, 4).sumOf { it.codeUnits }
        val handlerAddr = insns.take(5).sumOf { it.codeUnits }

        val method = MutableMethod(
            ImmutableMethod(
                "Lx/HealthCompat;",
                "tryEndsAtMoveResult",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    8,
                    insns,
                    listOf(
                        ImmutableTryBlock(
                            tryStart,
                            tryLen,
                            listOf(ImmutableExceptionHandler(null, handlerAddr)),
                        ),
                    ),
                    emptyList(),
                ),
            ),
        )

        assertFailsWith<PatchException> {
            patchHuaweiHealthSigningMethod(method)
        }
    }

    @Test
    fun `earlier guard separated by RETURN does not suppress getPackageInfo probe`() {
        val insns = listOf<Instruction>(
            ImmutableInstruction21c(
                Opcode.CONST_STRING,
                2,
                ImmutableStringReference("com.other.app"),
            ),
            ImmutableInstruction11n(Opcode.CONST_4, 4, 0),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 1, 2, 4, 0, 0, getPackageInfoRef),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
            ImmutableInstruction11x(Opcode.RETURN, 3),
            ImmutableInstruction21c(
                Opcode.CONST_STRING,
                2,
                ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
            ),
            ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 2, 5, 4, 0, hasSigningCertRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
            ImmutableInstruction11x(Opcode.RETURN, 3),
            ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 3),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
            ImmutableInstruction11x(Opcode.RETURN, 3),
        )
        val tryStart = insns.take(7).sumOf { it.codeUnits }
        val tryLen = insns.subList(7, 10).sumOf { it.codeUnits }
        val handlerAddr = insns.take(10).sumOf { it.codeUnits }

        val method = MutableMethod(
            ImmutableMethod(
                "Lx/HealthCompat;",
                "separateBranch",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    8,
                    insns,
                    listOf(
                        ImmutableTryBlock(
                            tryStart,
                            tryLen,
                            listOf(ImmutableExceptionHandler(null, handlerAddr)),
                        ),
                    ),
                    emptyList(),
                ),
            ),
        )

        assertEquals(1, patchHuaweiHealthSigningMethod(method))
        val patched = method.implementation!!.instructions
        val moveIdx = patched.indexOfLast { it.opcode == Opcode.MOVE_RESULT }
        val probe = patched[moveIdx + 2]
        assertEquals(Opcode.INVOKE_VIRTUAL, probe.opcode)
        val probeRef = (probe as ReferenceInstruction).reference as MethodReference
        assertEquals("getPackageInfo", probeRef.name)
    }

    @Test
    fun `unguarded installed check without TryBlock throws PatchException`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/HealthCompat;",
                "unsafe",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    8,
                    listOf(
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            2,
                            ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 2, 5, 4, 0, hasSigningCertRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                        ImmutableInstruction11x(Opcode.RETURN, 3),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertFailsWith<PatchException> {
            patchHuaweiHealthSigningMethod(method)
        }
    }

    @Test
    fun `high-register move-result emits CONST_16`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/HighReg;",
                "call",
                emptyList(),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    31,
                    listOf(
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            2,
                            ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 1, 2, 3, 0, 0, getPackageInfoRef),
                        ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 2, 5, 4, 0, hasSigningCertRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 20),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertEquals(1, patchHuaweiHealthSigningMethod(method))

        val insns = method.implementation!!.instructions
        val moveIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
        val forced = insns[moveIdx + 1]
        assertEquals(Opcode.CONST_16, forced.opcode)
        assertEquals(20, (forced as OneRegisterInstruction).registerA)
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `non-Huawei method calling hasSigningCertificate is skipped`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/OtherApp;",
                "check",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    6,
                    listOf(
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            2,
                            ImmutableStringReference("com.xiaomi.wearable"),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 1, 2, 5, 4, 0, hasSigningCertRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                        ImmutableInstruction11x(Opcode.RETURN, 3),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val beforeCount = method.implementation!!.instructions.size

        assertEquals(0, patchHuaweiHealthSigningMethod(method))
        assertEquals(beforeCount, method.implementation!!.instructions.size)
    }

    @Test
    fun `guard before conditional skip over early-exit goto still counts as guarded`() {
        val getPackagesForUidRef = ImmutableMethodReference(
            "Landroid/content/pm/PackageManager;",
            "getPackagesForUid",
            listOf("I"),
            "[Ljava/lang/String;",
        )
        // Models VoiceBridgeService;->e: getPackagesForUid -> if-nez :cert -> goto :ret_false -> hasSigningCertificate
        val method = MutableMethod(
            ImmutableMethod(
                "Lcom/gnavigation/mobile/fit4voice/VoiceBridgeService;",
                "e",
                listOf(ImmutableMethodParameter("I", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    6,
                    listOf(
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, getPackagesForUidRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference(HUAWEI_HEALTH_PACKAGE_NAME)),
                        ImmutableInstruction21t(Opcode.IF_NEZ, 1, 3),
                        ImmutableInstruction10t(Opcode.GOTO, 6),
                        ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 0, 2, 3, 4, 0, hasSigningCertRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT, 4),
                        ImmutableInstruction11x(Opcode.RETURN, 4),
                        ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                        ImmutableInstruction11x(Opcode.RETURN, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertEquals(1, patchHuaweiHealthSigningMethod(method))
        val insns = method.implementation!!.instructions
        val moveIdx = insns.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
        val forced = insns[moveIdx + 1]
        assertEquals(Opcode.CONST_4, forced.opcode)
        assertEquals(4, (forced as OneRegisterInstruction).registerA)
        assertEquals(1, (forced as NarrowLiteralInstruction).narrowLiteral)
    }
}
