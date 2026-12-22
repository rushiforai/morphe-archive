/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.follow

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.captchapopup.CALL_SERVER_INTERCEPTOR_DESCRIPTOR
import app.morphe.patches.pinedrama.captchapopup.NETWORK_EXECUTE_CALL_METHOD
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FollowDiagnosticsCallTest {
    private val userService = "Lcom/ss/android/ugc/aweme/userservice/api/IUserService;"
    private val followStatus = "Lcom/ss/android/ugc/aweme/profile/model/FollowStatus;"
    private val string = "Ljava/lang/String;"
    private val integer = "Ljava/lang/Integer;"
    private val jediParameters = listOf(string, string, "I", "I", integer, string, integer, string, string, string, integer)
    private val diagnostics = "Lapp/morphe/extension/pinedrama/follow/FollowDiagnostics;"

    @Test
    fun `detailed user service delegates without an outer logger that treats integers as strings`() {
        val method = caller(
            "invoke-interface/range {v3 .. v12}, $userService->LJ(${COMMON_FOLLOW_PARAMETERS.joinToString("")})$followStatus",
        )
        assertUnchanged(method)
    }

    @Test
    fun `simple user service delegates to the common hook without another diagnostic request`() {
        assertUnchanged(caller("invoke-interface {v0, v1, v2, v3}, $userService->LIZLLL(I$string$string)$followStatus"))
    }

    @Test
    fun `both native Jedi branches log their eleven arguments and complete with the returned stream`() {
        // PineDrama's requestActual has two such invoke ranges, both followed by a move-result-object.
        for (firstRegister in listOf(0, 2)) {
            val method = caller(
                "invoke-interface/range {v$firstRegister .. v${firstRegister + 11}}, " +
                    "$JEDI_FOLLOW_API_DESCRIPTOR->followWithRetrofitPost(${jediParameters.joinToString("")})LX/1A8d;",
                resultRegister = 1,
            )
            val original = method.implementation!!.instructions.toList()
            instrumentCalls(method)
            val after = method.implementation!!.instructions.toList()
            assertEquals(original.size + 2, after.size)
            assertSame(original[0], after[1])
            assertSame(original[1], after[2])
            assertSame(original[2], after[4])
            assertLogger(after[0], "logJediFollowRequest", jediParameters, firstRegister + 1, 11)
            assertLogger(after[3], "logFollowStream", listOf("Ljava/lang/Object;"), 1, 1)
        }
    }

    @Test
    fun `common API logs its nine parameters and every returned follow status`() {
        val method = MutableMethod(
            ImmutableMethod(
                COMMON_FOLLOW_API_DESCRIPTOR, "LIZ",
                COMMON_FOLLOW_PARAMETERS.map { ImmutableMethodParameter(it, null, null) }, followStatus,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
                ImmutableMethodImplementation(14, emptyList(), null, null),
            ),
        )
        method.addInstructions(
            """
                const/4 v0, 0
                if-eqz p0, :second
                return-object v0
                :second
                const/4 v4, 0
                return-object v4
            """,
        )
        patchCommonFollowApi(method)
        val instructions = method.implementation!!.instructions.toList()
        assertLogger(instructions[0], "logCommonFollowRequest", COMMON_FOLLOW_PARAMETERS, 5, 9)
        assertLogger(instructions[3], "logFollowResult", listOf("Ljava/lang/Object;"), 0, 1)
        assertEquals(Opcode.RETURN_OBJECT, instructions[4].opcode)
        assertLogger(instructions[6], "logFollowResult", listOf("Ljava/lang/Object;"), 4, 1)
        assertEquals(Opcode.RETURN_OBJECT, instructions[7].opcode)
    }

    /**
     * Each declared PineDrama build: the follow request takes its nine parameters into the hook
     * and logs every follow status it returns, every Jedi follow call is a range the hook can
     * copy, and both network lancets have the request, response and exception the hooks read.
     */
    @Test
    fun `every hook finds its anchors on each declared PineDrama build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val common = classes[COMMON_FOLLOW_API_DESCRIPTOR]
                ?: throw AssertionError("${apk.name}: no $COMMON_FOLLOW_API_DESCRIPTOR")
            val liz = common.methods.filter { it.name == "LIZ" && it.implementation != null }
            assertEquals("${apk.name}: one CommonFollowApi.LIZ", 1, liz.size)
            val method = MutableMethod(liz.single())
            val returns = method.implementation!!.instructions.count { it.opcode == Opcode.RETURN_OBJECT }
            patchCommonFollowApi(method)
            val patched = method.implementation!!.instructions.toList()
            val registers = method.implementation!!.registerCount
            assertLogger(patched[0], "logCommonFollowRequest", COMMON_FOLLOW_PARAMETERS, registers - 9, 9)
            patched.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.RETURN_OBJECT) {
                    assertEquals("${apk.name}: a follow status returned unlogged", "logFollowResult",
                        patched[index - 1].getReference<MethodReference>()?.name)
                }
            }
            assertTrue("${apk.name}: LIZ returns nothing", returns > 0)

            var jediCalls = 0
            for (classDef in classes.values) {
                if (classDef.type.startsWith("Lapp/morphe/")) continue
                for (candidate in classDef.methods) {
                    val body = candidate.implementation ?: continue
                    for (instruction in body.instructions) {
                        val reference = instruction.getReference<MethodReference>() ?: continue
                        if (reference.definingClass != JEDI_FOLLOW_API_DESCRIPTOR ||
                            reference.name != "followWithRetrofitPost") continue
                        jediCalls++
                        assertTrue("${apk.name}: ${candidate.name} calls the Jedi follow outside a range",
                            followRequestInstructions(instruction) != null)
                    }
                }
            }
            assertTrue("${apk.name}: no Jedi follow call", jediCalls > 0)

            val interceptor = classes.getValue(CALL_SERVER_INTERCEPTOR_DESCRIPTOR)
            for ((name, twin, hooks) in listOf(
                Triple(NETWORK_EXECUTE_CALL_METHOD, "com_bytedance_retrofit2_CallServerInterceptor__executeCall\$___twin___", 3),
                Triple(NETWORK_PARSE_RESPONSE_METHOD, "com_bytedance_retrofit2_CallServerInterceptor__parseResponse\$___twin___", 2),
            )) {
                val lancet = interceptor.methods.single { it.name == name && it.implementation != null }
                val insertions = planNetworkLancet(lancet, twin, if (hooks == 3) "x" else null, "y", "z")
                assertEquals("${apk.name}: $name", hooks, insertions.size)
            }
        }
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }

    private fun caller(call: String, resultRegister: Int = 0): MutableMethod = MutableMethod(
        ImmutableMethod(
            "Lcom/example/FollowCaller;", "call", emptyList(), "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value, null, null, ImmutableMethodImplementation(16, emptyList(), null, null),
        ),
    ).apply {
        addInstructions("$call\nmove-result-object v$resultRegister\nreturn-object v$resultRegister")
    }

    private fun instrumentCalls(method: MutableMethod) {
        val original = method.implementation!!.instructions.toList()
        for (index in original.indices.reversed()) {
            val before = followRequestInstructions(original[index]) ?: continue
            method.patchFollowCall(index, before)
        }
    }

    private fun assertUnchanged(method: MutableMethod) {
        val original = method.implementation!!.instructions.toList()
        instrumentCalls(method)
        val after = method.implementation!!.instructions.toList()
        assertEquals(original.size, after.size)
        for (index in original.indices) assertSame(original[index], after[index])
    }

    private fun assertLogger(
        instruction: Instruction,
        methodName: String,
        parameters: List<String>,
        firstRegister: Int,
        registerCount: Int,
    ) {
        assertEquals(Opcode.INVOKE_STATIC_RANGE, instruction.opcode)
        val target = (instruction as ReferenceInstruction).reference as MethodReference
        assertEquals(diagnostics, target.definingClass)
        assertEquals(methodName, target.name)
        assertEquals(parameters, target.parameterTypes.map(CharSequence::toString))
        assertEquals("V", target.returnType)
        val call = instruction as RegisterRangeInstruction
        assertEquals(firstRegister, call.startRegister)
        assertEquals(registerCount, call.registerCount)
    }
}
