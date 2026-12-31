package me.toidicakhia.patches.gnav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ExceptionHandler
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.account.RouteSignedInElsewhereErrorMapperFingerprint
import me.toidicakhia.patches.gnav.account.rewriteRouteSignedInElsewhereErrorCode
import me.toidicakhia.patches.gnav.misc.clearBooleanParamAndReturn
import me.toidicakhia.patches.gnav.misc.injectForceRoadSignDisplay
import me.toidicakhia.patches.gnav.misc.resolveConsentGeneration
import me.toidicakhia.patches.gnav.misc.skipAutoWatchUpdateCheck
import me.toidicakhia.patches.gnav.premium.SignOutHandlerFingerprint
import me.toidicakhia.patches.gnav.premium.injectNullSafeStringEmptyCheck
import me.toidicakhia.patches.gnav.premium.neutralizeFileDelete
import me.toidicakhia.patches.gnav.premium.neutralizeForcedSignOutWipe
import me.toidicakhia.patches.gnav.premium.requireFirstInsnHoldsThisInV0
import me.toidicakhia.patches.gnav.premium.requireParamRegisterBelow16
import me.toidicakhia.patches.gnav.premium.requireRegisterCount
import me.toidicakhia.patches.gnav.premium.validateStampCtorParameters

class GNavPremiumAndMiscPatchTest {
    private val fileDeleteRef = ImmutableMethodReference("Ljava/io/File;", "delete", emptyList(), "Z")
    private val getPrefsRef = ImmutableMethodReference("Landroid/content/Context;", "getSharedPreferences",
        listOf("Ljava/lang/String;", "I"), "Landroid/content/SharedPreferences;")
    private val l86CacheField = ImmutableFieldReference("Ll86;", "b", "Lk86;")

    private fun mutableMethod(instructions: List<Instruction>, registerCount: Int = 8,
        paramTypes: List<String> = emptyList(), returnType: String = "V",
        isStatic: Boolean = true, tryBlocks: List<TryBlock<out ExceptionHandler>> = emptyList()): MutableMethod {
        val flags = AccessFlags.PUBLIC.value or if (isStatic) AccessFlags.STATIC.value else 0
        val impl = ImmutableMethodImplementation(registerCount, instructions, tryBlocks, emptyList())
        return MutableMethod(
            ImmutableMethod(
                "LTestClass;",
                "test",
                paramTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
                returnType,
                flags,
                emptySet(),
                emptySet(),
                impl,
            ),
        )
    }

    private fun Fingerprint.readReturnType(): String? =
        Fingerprint::class.java.getMethod("getReturnType").invoke(this) as String?

    @Suppress("UNCHECKED_CAST")
    private fun Fingerprint.readParameters(): List<String>? =
        Fingerprint::class.java.getMethod("getParameters").invoke(this) as List<String>?

    @Test
    fun `SignOutHandlerFingerprint matches 3_1 sign-out handler signature, strings, and File delete predicate`() {
        assertEquals(
            listOf("Lcom/gnavigation/mobile/MainActivity;", "Z"),
            SignOutHandlerFingerprint.readParameters(),
        )
        assertEquals("V", SignOutHandlerFingerprint.readReturnType())
        assertTrue(
            SignOutHandlerFingerprint.strings?.containsAll(
                listOf("access_token", "https://api.gnavigation.men"),
            ) == true,
        )

        val params = listOf(
            ImmutableMethodParameter("Lcom/gnavigation/mobile/MainActivity;", emptySet(), null),
            ImmutableMethodParameter("Z", emptySet(), null),
        )
        val flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value
        val withDelete = ImmutableMethod(
            "Lpw4;",
            "m",
            params,
            "V",
            flags,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                2,
                listOf(
                    ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, fileDeleteRef),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val withoutDelete = ImmutableMethod(
            "Lpw4;",
            "n",
            params,
            "V",
            flags,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                2,
                listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                emptyList(),
                emptyList(),
            ),
        )
        val fakeClassDef = ImmutableClassDef(
            "Lpw4;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptySet(),
            listOf(withDelete, withoutDelete),
        )

        assertTrue(SignOutHandlerFingerprint.custom?.invoke(withDelete, fakeClassDef) == true)
        assertFalse(SignOutHandlerFingerprint.custom?.invoke(withoutDelete, fakeClassDef) == true)
    }

    @Test
    fun `neutralizeFileDelete replaces following MOVE_RESULT with const zero before NOP`() {
        val lowRegMethod = mutableMethod(
            registerCount = 4,
            instructions = listOf(
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, fileDeleteRef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT, 2),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        neutralizeFileDelete(lowRegMethod)
        val lowInsns = lowRegMethod.implementation!!.instructions
        assertEquals(Opcode.NOP, lowInsns[0].opcode)
        assertEquals(Opcode.CONST_4, lowInsns[1].opcode)
        assertEquals(2, (lowInsns[1] as OneRegisterInstruction).registerA)
        assertEquals(0, (lowInsns[1] as NarrowLiteralInstruction).narrowLiteral)

        val highRegMethod = mutableMethod(
            registerCount = 20,
            instructions = listOf(
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, fileDeleteRef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT, 18),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        neutralizeFileDelete(highRegMethod)
        val highInsns = highRegMethod.implementation!!.instructions
        assertEquals(Opcode.NOP, highInsns[0].opcode)
        assertEquals(Opcode.CONST_16, highInsns[1].opcode)
        assertEquals(18, (highInsns[1] as OneRegisterInstruction).registerA)
        assertEquals(0, (highInsns[1] as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `neutralizeForcedSignOutWipe rejects missing string, nested monitor, try split, branch target, and live def`() {
        val missingPremium = mutableMethod(
            instructions = listOf(
                ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0),
                ImmutableInstruction21c(Opcode.SPUT_OBJECT, 1, l86CacheField),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> {
            neutralizeForcedSignOutWipe(missingPremium, "Ll86;")
        }

        val nestedMonitor = mutableMethod(
            instructions = listOf(
                ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0),
                ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("premium_access")),
                ImmutableInstruction11x(Opcode.MONITOR_ENTER, 2),
                ImmutableInstruction21c(Opcode.SPUT_OBJECT, 1, l86CacheField),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> {
            neutralizeForcedSignOutWipe(nestedMonitor, "Ll86;")
        }

        // Wipe range starts at offset 1 (const-string), ends before return-void at offset 8.
        val trySplit = mutableMethod(
            instructions = listOf(
                ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0), // offset 0..1
                ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("premium_access")), // offset 1..3
                ImmutableInstruction21c(Opcode.SPUT_OBJECT, 1, l86CacheField), // offset 3..5
                ImmutableInstruction10x(Opcode.RETURN_VOID), // offset 5..6
            ),
            tryBlocks = listOf(
                ImmutableTryBlock(
                    0,
                    3,
                    listOf(ImmutableExceptionHandler("Ljava/lang/Throwable;", 5)),
                ),
            ),
        )
        assertFailsWith<PatchException> {
            neutralizeForcedSignOutWipe(trySplit, "Ll86;")
        }

        val branchIntoWipe = mutableMethod(
            instructions = listOf(
                ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3), // offset 0..2, target = 3 (const-string)
                ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0), // offset 2..3
                ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("premium_access")), // offset 3..5
                ImmutableInstruction21c(Opcode.SPUT_OBJECT, 1, l86CacheField), // offset 5..7
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> {
            neutralizeForcedSignOutWipe(branchIntoWipe, "Ll86;")
        }

        val liveMoveResult = mutableMethod(
            returnType = "Ljava/lang/Object;",
            instructions = listOf(
                ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0),
                ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("premium_access")),
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 2, 1, 0, 0, 0, getPrefsRef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3),
                ImmutableInstruction21c(Opcode.SPUT_OBJECT, 0, l86CacheField),
                ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3),
            ),
        )
        assertFailsWith<PatchException> {
            neutralizeForcedSignOutWipe(liveMoveResult, "Ll86;")
        }
        // Verify atomic failure (no partial NOPs written).
        assertEquals(Opcode.MOVE_RESULT_OBJECT, liveMoveResult.implementation!!.instructions[3].opcode)
    }

    @Test
    fun `neutralizeForcedSignOutWipe clears invoke and move-result pair while preserving const`() {
        val method = mutableMethod(
            returnType = "Ljava/lang/Object;",
            instructions = listOf(
                ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0),
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("premium_access")),
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 2, 1, 0, 0, 0, getPrefsRef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                ImmutableInstruction21c(Opcode.SPUT_OBJECT, 0, l86CacheField),
                ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
            ),
        )

        val wiped = neutralizeForcedSignOutWipe(method, "Ll86;")
        assertEquals(1..5, wiped)

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.MONITOR_EXIT, insns[0].opcode)
        assertEquals(Opcode.CONST_4, insns[1].opcode)
        assertEquals(Opcode.NOP, insns[2].opcode)
        assertEquals(Opcode.NOP, insns[3].opcode)
        assertEquals(Opcode.NOP, insns[4].opcode)
        assertEquals(Opcode.NOP, insns[5].opcode)
        assertEquals(Opcode.RETURN_OBJECT, insns[6].opcode)
    }

    @Test
    fun `null-safe string empty check emits IF_EQZ before length and enforces p0 below 16`() {
        val okMethod = mutableMethod(
            registerCount = 5,
            paramTypes = listOf("LTokenHolder;", "Ljava/lang/String;", "J", "Z"),
            returnType = "Z",
            instructions = listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ),
        )
        injectNullSafeStringEmptyCheck(okMethod, "LTokenHolder;", "a", "token_present")
        val insns = okMethod.implementation!!.instructions
        assertEquals(Opcode.IGET_OBJECT, insns[0].opcode)
        assertEquals(Opcode.IF_EQZ, insns[1].opcode)
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[2].opcode)
        val invoked = (insns[2] as ReferenceInstruction).reference as MethodReference
        assertEquals("Ljava/lang/String;", invoked.definingClass)
        assertEquals("length", invoked.name)

        val highP0Method = mutableMethod(
            registerCount = 22,
            paramTypes = listOf("LTokenHolder;", "Ljava/lang/String;", "J", "Z"),
            returnType = "Z",
            instructions = listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ),
        )
        assertFailsWith<PatchException> {
            injectNullSafeStringEmptyCheck(highP0Method, "LTokenHolder;", "a", "token_present")
        }
    }

    @Test
    fun `register count, param, stamp ctor, and this-in-v0 guards reject invalid shapes`() {
        val smallMethod = mutableMethod(registerCount = 4, instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        assertFailsWith<PatchException> { requireRegisterCount(smallMethod, 5) }

        val highP1 = mutableMethod(registerCount = 19,
            paramTypes = listOf("Lcom/gnavigation/mobile/MainActivity;", "Lng1;", "I"),
            instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        assertFailsWith<PatchException> { requireParamRegisterBelow16(highP1, 1) }

        validateStampCtorParameters(listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "J", "I"), "Lk86;-><init>")
        assertFailsWith<PatchException> {
            validateStampCtorParameters(listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "J", "J"),
                "Lk86;-><init>")
        }

        val validPrologue = mutableMethod(
            registerCount = 6,
            isStatic = false,
            instructions = listOf(
                ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, 5),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        requireFirstInsnHoldsThisInV0(validPrologue)

        val badPrologue = mutableMethod(
            registerCount = 6,
            isStatic = false,
            instructions = listOf(
                ImmutableInstruction12x(Opcode.MOVE_OBJECT, 1, 5),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ),
        )
        assertFailsWith<PatchException> { requireFirstInsnHoldsThisInV0(badPrologue) }
    }

    @Test
    fun `DisableUpdatePromptsPatch handles high p1 and adds trailing nop`() {
        val lowP1 = mutableMethod(registerCount = 4, paramTypes = listOf("Ljava/lang/Object;"),
            isStatic = false, instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        clearBooleanParamAndReturn(lowP1)
        assertEquals(Opcode.CONST_4, lowP1.implementation!!.instructions[0].opcode)
        assertEquals(3, (lowP1.implementation!!.instructions[0] as OneRegisterInstruction).registerA)

        val highP1 = mutableMethod(registerCount = 18, paramTypes = listOf("Ljava/lang/Object;"),
            isStatic = false, instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        clearBooleanParamAndReturn(highP1)
        assertEquals(Opcode.CONST_16, highP1.implementation!!.instructions[0].opcode)
        assertEquals(17, (highP1.implementation!!.instructions[0] as OneRegisterInstruction).registerA)

        val autoCheck = mutableMethod(registerCount = 4,
            paramTypes = listOf("Lcom/gnavigation/mobile/MainActivity;", "Z", "Z"),
            isStatic = true, instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        skipAutoWatchUpdateCheck(autoCheck)
        val insns = autoCheck.implementation!!.instructions
        assertEquals(Opcode.IF_NEZ, insns[0].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[1].opcode)
        assertEquals(Opcode.NOP, insns[2].opcode)
    }

    @Test
    fun `NavigationUxTweaksPatch rejects missing consent literal and insufficient registers`() {
        val noLiteral = mutableMethod(
            returnType = "Z",
            instructions = listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ),
        )
        assertFailsWith<PatchException> { resolveConsentGeneration(noLiteral) }

        val withLiteral = mutableMethod(
            returnType = "Z",
            instructions = listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 7),
                ImmutableInstruction11x(Opcode.RETURN, 0),
            ),
        )
        assertEquals("7", resolveConsentGeneration(withLiteral))

        val oneReg = mutableMethod(registerCount = 1,
            instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        assertFailsWith<PatchException> {
            injectForceRoadSignDisplay(oneReg, "LState;->flow:LFlow;",
                "LMode;->BOTH:LMode;", "LFlow;->set(Ljava/lang/Object;)V")
        }

        val twoReg = mutableMethod(registerCount = 2,
            instructions = listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)))
        injectForceRoadSignDisplay(twoReg, "LState;->flow:LFlow;",
            "LMode;->BOTH:LMode;", "LFlow;->set(Ljava/lang/Object;)V")
        assertEquals(Opcode.SGET_OBJECT, twoReg.implementation!!.instructions[0].opcode)
        assertEquals(Opcode.SGET_OBJECT, twoReg.implementation!!.instructions[1].opcode)
        assertEquals(Opcode.INVOKE_VIRTUAL, twoReg.implementation!!.instructions[2].opcode)
        assertEquals(Opcode.RETURN_VOID, twoReg.implementation!!.instructions[3].opcode)
    }

    @Test
    fun `rewriteRouteSignedInElsewhereErrorCode replaces only the route sign-out code`() {
        val method = mutableMethod(
            returnType = "Ljava/lang/String;",
            instructions = listOf(
                ImmutableInstruction21c(
                    Opcode.CONST_STRING, 0, ImmutableStringReference("ROUTING_SIGNED_IN_ELSEWHERE"),
                ),
                ImmutableInstruction21c(
                    Opcode.CONST_STRING, 1, ImmutableStringReference("ROUTING_SIGN_IN_REQUIRED"),
                ),
                ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
            ),
        )

        assertEquals(1, rewriteRouteSignedInElsewhereErrorCode(method))
        val insns = method.implementation!!.instructions.toList()
        assertEquals(
            "ROUTING_HTTP_401",
            ((insns[0] as ReferenceInstruction).reference as StringReference).string,
        )
        assertEquals(
            "ROUTING_SIGN_IN_REQUIRED",
            ((insns[1] as ReferenceInstruction).reference as StringReference).string,
        )
    }

    @Test
    fun `rewriteRouteSignedInElsewhereErrorCode is zero when already neutralized`() {
        val method = mutableMethod(
            returnType = "Ljava/lang/String;",
            instructions = listOf(
                ImmutableInstruction21c(
                    Opcode.CONST_STRING, 0, ImmutableStringReference("ROUTING_HTTP_401"),
                ),
                ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
            ),
        )
        assertEquals(0, rewriteRouteSignedInElsewhereErrorCode(method))
    }

    @Test
    fun `RouteSignedInElsewhereErrorMapperFingerprint targets route error mapping strings`() {
        assertEquals(
            listOf("PREMIUM_REQUIRED", "UNAUTHORIZED", "SIGNED_IN_ELSEWHERE", "ROUTE_DAILY_LIMIT",
                "ROUTING_SIGNED_IN_ELSEWHERE"),
            RouteSignedInElsewhereErrorMapperFingerprint.strings,
        )
        assertEquals("Ljava/lang/String;", RouteSignedInElsewhereErrorMapperFingerprint.readReturnType())
        assertEquals(listOf("I", "Ljava/lang/String;"),
            RouteSignedInElsewhereErrorMapperFingerprint.readParameters())
    }
}
