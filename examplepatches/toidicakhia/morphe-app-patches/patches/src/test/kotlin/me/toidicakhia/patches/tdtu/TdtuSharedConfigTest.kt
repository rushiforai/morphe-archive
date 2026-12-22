package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TdtuSharedConfigTest {

    private fun buildRuntimeConfigClass(registerCount: Int): MutableClass {
        val impl = MutableMethodImplementation(registerCount)
        impl.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val initMethod = ImmutableMethod(
            TDTU_RUNTIME_CONFIG_TYPE,
            "init",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            impl,
        )
        return ImmutableClassDef(
            TDTU_RUNTIME_CONFIG_TYPE,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(initMethod),
        ).toMutable()
    }

    @Test
    fun `ensureMinRegisterCount upgrades zero-register init and allows appending const and sput instructions`() {
        val mutableClass = buildRuntimeConfigClass(registerCount = 0)
        assertEquals(0, mutableClass.methods.single().implementation!!.registerCount)

        val upgraded = ensureMinRegisterCount(mutableClass, "init", 2)
        assertEquals(2, upgraded.implementation!!.registerCount)
        assertEquals(1, mutableClass.methods.size)
        assertEquals(listOf(Opcode.RETURN_VOID), upgraded.instructions.map { it.opcode })

        appendSmaliBeforeReturnVoid(
            upgraded,
            """
                const/4 v0, 0x1
                sput-boolean v0, $TDTU_RUNTIME_CONFIG_TYPE->keepScreenOn:Z
            """.trimIndent(),
        )
        appendSmaliBeforeReturnVoid(
            upgraded,
            """
                const v0, ${formatSmaliInt(60)}
                sput v0, $TDTU_RUNTIME_CONFIG_TYPE->m3eRefreshIntervalMinutes:I
            """.trimIndent(),
        )
        val escaped = escapeSmaliString("TDTU \"Alert\" \\ Line1\nLine2")
        appendSmaliBeforeReturnVoid(
            upgraded,
            """
                const-string v0, "$escaped"
                sput-object v0, $TDTU_RUNTIME_CONFIG_TYPE->notificationChannelName:Ljava/lang/String;
            """.trimIndent(),
        )

        val insns = upgraded.instructions.toList()
        assertEquals(7, insns.size)
        assertEquals(Opcode.CONST_4, insns[0].opcode)
        assertEquals(Opcode.SPUT_BOOLEAN, insns[1].opcode)
        assertEquals("keepScreenOn", ((insns[1] as ReferenceInstruction).reference as FieldReference).name)

        assertEquals(Opcode.CONST, insns[2].opcode)
        assertEquals(60, (insns[2] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.SPUT, insns[3].opcode)
        assertEquals("m3eRefreshIntervalMinutes", ((insns[3] as ReferenceInstruction).reference as FieldReference).name)

        assertEquals(Opcode.CONST_STRING, insns[4].opcode)
        assertEquals(
            "TDTU \"Alert\" \\ Line1\nLine2",
            ((insns[4] as ReferenceInstruction).reference as StringReference).string,
        )
        assertEquals(Opcode.SPUT_OBJECT, insns[5].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[6].opcode)

        // Calling ensureMinRegisterCount again when registerCount >= 2 must preserve existing instructions.
        val secondPass = ensureMinRegisterCount(mutableClass, "init", 2)
        assertEquals(2, secondPass.implementation!!.registerCount)
        assertEquals(7, secondPass.instructions.count())
    }

    @Test
    fun `escapeSmaliString escapes quotes, backslashes, newlines, carriage returns, tabs, and control chars`() {
        assertEquals("", escapeSmaliString(""))
        assertEquals("plain text", escapeSmaliString("plain text"))
        assertEquals("""a\"b\\c\nd\re\tf""", escapeSmaliString("a\"b\\c\nd\re\tf"))
        assertEquals("Thông báo TDTU", escapeSmaliString("Thông báo TDTU"))
        assertEquals("""\u0000\u0007\u001f """, escapeSmaliString("\u0000\u0007\u001f "))
    }

    @Test
    fun `formatSmaliInt handles full signed 32-bit range including negative ARGB and Int MIN_VALUE`() {
        val mutableClass = buildRuntimeConfigClass(registerCount = 0)
        val method = ensureMinRegisterCount(mutableClass, "init", 2)

        val values = listOf(0, 1, -1, 0x7FFFFFFF, Int.MIN_VALUE, 0xFF0F172A.toInt(), 0x1D4ED8)
        for (value in values) {
            appendSmaliBeforeReturnVoid(method, "const v0, ${formatSmaliInt(value)}")
        }

        val literals = method.instructions
            .filter { it.opcode == Opcode.CONST }
            .map { (it as NarrowLiteralInstruction).narrowLiteral }
            .toList()

        assertEquals(values, literals)
        assertTrue(method.instructions.last().opcode == Opcode.RETURN_VOID)
    }

    @Test
    fun `hookBeforeAllReturnVoid inserts before every return-void in reverse order`() {
        val method = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :early
                return-void
                :early
                nop
                return-void
            """.trimIndent(),
        )
        hookBeforeAllReturnVoid(
            method,
            "invoke-static/range {p0 .. p0}, $TDTU_WINDOW_HOOK_TYPE->applyOnResume(Landroid/app/Activity;)V",
        )
        val insns = method.instructions.toList()
        val invokes = insns.mapIndexedNotNull { i, insn ->
            if (insn.opcode == Opcode.INVOKE_STATIC_RANGE) i else null
        }
        assertEquals(2, invokes.size)
        assertEquals(Opcode.RETURN_VOID, insns[invokes[0] + 1].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[invokes[1] + 1].opcode)
    }

    @Test
    fun `hookBeforeAllReturnVoid preserves incoming branch labels targeting return-void directly`() {
        val method = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :ret
                goto :ret
                throw v1
                :ret
                return-void
            """.trimIndent(),
        )
        hookBeforeAllReturnVoid(
            method,
            "invoke-static/range {p0 .. p0}, $TDTU_WINDOW_HOOK_TYPE->applyOnCreate(Landroid/app/Activity;)V",
        )
        val insns = method.instructions.toList()
        val ifEqz = insns[0] as BuilderOffsetInstruction
        val gotoInsn = insns[1] as BuilderOffsetInstruction
        assertEquals(Opcode.THROW, insns[2].opcode)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[3].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
        assertEquals(3, ifEqz.target.location.index, "if-eqz must target injected hook, not shifted return-void")
        assertEquals(3, gotoInsn.target.location.index, "goto must target injected hook, not shifted return-void")
    }

    @Test
    fun `appendSmaliBeforeReturnVoid preserves incoming branch labels targeting return-void`() {
        val method = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :done
                nop
                :done
                return-void
            """.trimIndent(),
        )
        appendSmaliBeforeReturnVoid(
            method,
            """
                const/4 v0, 0x1
                sput-boolean v0, $TDTU_RUNTIME_CONFIG_TYPE->keepScreenOn:Z
            """.trimIndent(),
        )
        val insns = method.instructions.toList()
        val ifEqz = insns[0] as BuilderOffsetInstruction
        assertEquals(Opcode.CONST_4, insns[2].opcode)
        assertEquals(Opcode.SPUT_BOOLEAN, insns[3].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
        assertEquals(2, ifEqz.target.location.index, "if-eqz must target injected const/4, not shifted return-void")
    }

    @Test
    fun `appendSmaliBeforeReturnVoid uses nop fallback when hook contains internal labels or leading directive`() {
        val labelMethod = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :done
                nop
                :done
                return-void
            """.trimIndent(),
        )
        appendSmaliBeforeReturnVoid(
            labelMethod,
            """
                if-eqz v1, :skip_set
                const/4 v0, 0x1
                :skip_set
            """.trimIndent(),
        )
        val labelInsns = labelMethod.instructions.toList()
        val labelBranch = labelInsns[0] as BuilderOffsetInstruction
        assertEquals(Opcode.NOP, labelInsns[2].opcode, "Label-bearing hook must fall back to nop at original return-void")
        assertEquals(2, labelBranch.target.location.index, "Branch targeting return-void must land on fallback nop")
        assertEquals(Opcode.IF_EQZ, labelInsns[3].opcode)
        assertEquals(Opcode.CONST_4, labelInsns[4].opcode)
        assertEquals(Opcode.RETURN_VOID, labelInsns[5].opcode)

        val directiveMethod = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :done
                :done
                return-void
            """.trimIndent(),
        )
        appendSmaliBeforeReturnVoid(
            directiveMethod,
            """
                .line 42
                const/4 v0, 0x1
            """.trimIndent(),
        )
        val dirInsns = directiveMethod.instructions.toList()
        val dirBranch = dirInsns[0] as BuilderOffsetInstruction
        assertEquals(Opcode.NOP, dirInsns[1].opcode, "Directive-leading hook must fall back to nop")
        assertEquals(1, dirBranch.target.location.index)
        assertEquals(Opcode.CONST_4, dirInsns[2].opcode)
        assertEquals(Opcode.RETURN_VOID, dirInsns[3].opcode)
    }

    @Test
    fun `hookSharedPrefsGetAll preserves incoming branch labels targeting return-object and guards static and high registers`() {
        val method = buildMutableMethod(
            parameters = listOf(
                ImmutableMethodParameter("Ljava/lang/String;", null, "prefix"),
                ImmutableMethodParameter("Ljava/util/List;", null, "allowList"),
            ),
            returnType = "Ljava/util/HashMap;",
            registerCount = 12,
            smaliBody = """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
                :loop
                if-eqz v1, :ret
                goto :loop
                :ret
                return-object v0
            """.trimIndent(),
        )
        hookSharedPrefsGetAll(method)
        val insns = method.instructions.toList()
        val ifEqz = insns[2] as BuilderOffsetInstruction
        val hook = insns[4] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, hook.opcode)
        assertEquals(10, hook.registerC) // p1 = 12 - 3 + 1 = v10
        assertEquals(0, hook.registerD)
        assertEquals(Opcode.RETURN_OBJECT, insns[5].opcode)
        assertEquals(4, ifEqz.target.location.index, "Loop-exit branch must land on onGetAll hook, not shifted return-object")

        val staticMethod = buildMutableMethod(
            parameters = listOf(
                ImmutableMethodParameter("Ljava/lang/String;", null, "prefix"),
                ImmutableMethodParameter("Ljava/util/List;", null, "allowList"),
            ),
            returnType = "Ljava/util/HashMap;",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 4,
            smaliBody = "return-object v0",
        )
        assertFailsWith<PatchException> { hookSharedPrefsGetAll(staticMethod) }

        val highRegMethod = buildMutableMethod(
            parameters = listOf(
                ImmutableMethodParameter("Ljava/lang/String;", null, "prefix"),
                ImmutableMethodParameter("Ljava/util/List;", null, "allowList"),
            ),
            returnType = "Ljava/util/HashMap;",
            registerCount = 20,
            smaliBody = "return-object v16",
        )
        assertFailsWith<PatchException> { hookSharedPrefsGetAll(highRegMethod) }

        // Atomicity: a valid return-object paired with a high-register return-object must leave all instructions untouched.
        val mixedParams = listOf(
            ImmutableMethodParameter("Ljava/lang/String;", null, "prefix"),
            ImmutableMethodParameter("Ljava/util/List;", null, "allowList"),
        )
        for (body in listOf(
            """
                if-eqz v0, :second
                return-object v1
                :second
                return-object v16
            """.trimIndent(),
            """
                if-eqz v0, :second
                return-object v16
                :second
                return-object v1
            """.trimIndent(),
        )) {
            val mixedMethod = buildMutableMethod(
                parameters = mixedParams,
                returnType = "Ljava/util/HashMap;",
                registerCount = 20,
                smaliBody = body,
            )
            val beforeOpcodes = mixedMethod.instructions.map { it.opcode }
            assertFailsWith<PatchException> { hookSharedPrefsGetAll(mixedMethod) }
            assertEquals(
                beforeOpcodes,
                mixedMethod.instructions.map { it.opcode },
                "High-register failure in hookSharedPrefsGetAll must not leave earlier return-object half-mutated",
            )
        }

        // Clobbered p1 (prefix) before return-object must throw PatchException without mutating instructions.
        val clobberedP1Method = buildMutableMethod(
            parameters = mixedParams,
            returnType = "Ljava/util/HashMap;",
            registerCount = 6, // p0=v3, p1=v4, p2=v5
            smaliBody = """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
                const-string v4, "clobbered"
                return-object v0
            """.trimIndent(),
        )
        val clobberedBefore = clobberedP1Method.instructions.map { it.opcode }
        assertFailsWith<PatchException> { hookSharedPrefsGetAll(clobberedP1Method) }
        assertEquals(clobberedBefore, clobberedP1Method.instructions.map { it.opcode })

        // Wide-register write to (p1 - 1) also clobbers p1 and must throw PatchException.
        val wideClobberedP1Method = buildMutableMethod(
            parameters = mixedParams,
            returnType = "Ljava/util/HashMap;",
            registerCount = 6, // p0=v3, p1=v4, p2=v5
            smaliBody = """
                const-wide/16 v3, 0x0
                return-object v0
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookSharedPrefsGetAll(wideClobberedP1Method) }

        // Throwing catch block reachable via try/catch that reuses p1 via move-exception (like R8 in LG5/a;->b) cannot reach return-object.
        val throwingCatchMethod = buildMutableMethod(
            parameters = mixedParams,
            returnType = "Ljava/util/HashMap;",
            registerCount = 6, // p0=v3, p1=v4, p2=v5
            smaliBody = """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
                goto :ret
                move-exception v4
                throw v4
                :ret
                return-object v0
            """.trimIndent(),
        )
        (throwingCatchMethod.implementation as MutableMethodImplementation).apply {
            val start = newLabelForIndex(0)
            val end = newLabelForIndex(2)
            val handler = newLabelForIndex(3)
            addCatch(ImmutableTypeReference("Ljava/io/IOException;"), start, end, handler)
        }
        hookSharedPrefsGetAll(throwingCatchMethod)
        val catchHook = throwingCatchMethod.instructions.toList().dropLast(1).last() as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, catchHook.opcode)
        assertEquals(4, catchHook.registerC)

        // Catch block reachable via try/catch that overwrites p1 AND falls through to return-object must throw PatchException.
        val fallthroughCatchMethod = buildMutableMethod(
            parameters = mixedParams,
            returnType = "Ljava/util/HashMap;",
            registerCount = 6, // p0=v3, p1=v4, p2=v5
            smaliBody = """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
                goto :ret
                move-exception v4
                :ret
                return-object v0
            """.trimIndent(),
        )
        (fallthroughCatchMethod.implementation as MutableMethodImplementation).apply {
            val start = newLabelForIndex(0)
            val end = newLabelForIndex(2)
            val handler = newLabelForIndex(3)
            addCatch(ImmutableTypeReference("Ljava/io/IOException;"), start, end, handler)
        }
        assertFailsWith<PatchException> { hookSharedPrefsGetAll(fallthroughCatchMethod) }
    }

    @Test
    fun `hookWindowOnCreate injects onCreateStart at index 0 before super onCreate and keeps applyOnCreate before every return-void`() {
        val method = buildMutableMethod(
            parameters = listOf(ImmutableMethodParameter("Landroid/os/Bundle;", null, "savedInstanceState")),
            returnType = "V",
            registerCount = 4,
            smaliBody = """
                invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
                if-eqz v0, :early
                nop
                :early
                return-void
            """.trimIndent(),
        )

        hookWindowOnCreate(method)

        val insns = method.instructions.toList()
        val firstInvoke = insns[0] as ReferenceInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        val firstRef = firstInvoke.reference as MethodReference
        assertEquals(TDTU_WINDOW_HOOK_TYPE, firstRef.definingClass)
        assertEquals("onCreateStart", firstRef.name)
        assertEquals(listOf("Landroid/app/Activity;"), firstRef.parameterTypes.map { it.toString() })
        assertEquals("V", firstRef.returnType)

        assertEquals(Opcode.INVOKE_SUPER, insns[1].opcode, "onCreateStart must execute BEFORE super.onCreate()")

        val ifEqz = insns[2] as BuilderOffsetInstruction
        val tailInvoke = insns[4] as ReferenceInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[4].opcode)
        val tailRef = tailInvoke.reference as MethodReference
        assertEquals(TDTU_WINDOW_HOOK_TYPE, tailRef.definingClass)
        assertEquals("applyOnCreate", tailRef.name)
        assertEquals(Opcode.RETURN_VOID, insns[5].opcode)
        assertEquals(4, ifEqz.target.location.index, "Branch targeting return-void must land on applyOnCreate")
        assertTrue(ifEqz.target.location.instruction === insns[4], "Branch target instruction must be applyOnCreate")
    }

    @Test
    fun `hookSharedPrefsSetString injects onSetString range call across low and high registers and guards static methods`() {
        val params = listOf(
            ImmutableMethodParameter("Ljava/lang/String;", null, "key"),
            ImmutableMethodParameter("Ljava/lang/String;", null, "value"),
        )
        for (regCount in listOf(6, 20)) {
            val method = buildMutableMethod(
                parameters = params,
                returnType = "Ljava/lang/Boolean;",
                registerCount = regCount,
                smaliBody = """
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
            hookSharedPrefsSetString(method)
            val insns = method.instructions.toList()
            val hook = insns[0] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals(2, hook.registerCount)
            assertEquals(regCount - 2, hook.startRegister) // p1 = regCount - 3 + 1
            val ref = (insns[0] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_PREFS_HOOK_TYPE, ref.definingClass)
            assertEquals("onSetString", ref.name)
            assertEquals(listOf("Ljava/lang/String;", "Ljava/lang/String;"), ref.parameterTypes.map { it.toString() })
            assertEquals("V", ref.returnType)
        }

        val staticMethod = buildMutableMethod(
            parameters = params,
            returnType = "Ljava/lang/Boolean;",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 4,
            smaliBody = "return-object v0",
        )
        assertFailsWith<PatchException> { hookSharedPrefsSetString(staticMethod) }
    }

    @Test
    fun `hookNotificationChannelSetup supports high register counts via invoke-static-range`() {
        val params = listOf(
            ImmutableMethodParameter("Landroid/content/Context;", null, "context"),
            ImmutableMethodParameter(
                "Lcom/dexterous/flutterlocalnotifications/models/NotificationChannelDetails;",
                null,
                "details",
            ),
        )
        val highRegMethod = buildMutableMethod(
            definingClass = "Lcom/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin;",
            name = "setupNotificationChannel",
            parameters = params,
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 20, // p0 = v18, p1 = v19
            smaliBody = "return-void",
        )
        hookNotificationChannelSetup(highRegMethod)
        val insns = highRegMethod.instructions.toList()
        val hook = insns[0] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
        assertEquals(19, hook.startRegister)
        assertEquals(1, hook.registerCount)
        assertEquals(Opcode.RETURN_VOID, insns[1].opcode)
    }

    @Test
    fun `appendAppliedPatchBitSmali inserts sget, const, or-int, sput before return-void and preserves branch targets`() {
        val mutableClass = buildRuntimeConfigClass(registerCount = 0)
        val initMethod = ensureMinRegisterCount(mutableClass, "init", 2)

        appendAppliedPatchBitSmali(initMethod, TDTU_BIT_KEEP_SCREEN_ON)
        appendAppliedPatchBitSmali(initMethod, TDTU_BIT_SETTINGS_MENU)

        val insns = initMethod.instructions.toList()
        assertEquals(9, insns.size)

        // First bit (BIT_KEEP_SCREEN_ON = 1 << 6)
        assertEquals(Opcode.SGET, insns[0].opcode)
        assertEquals("appliedPatchesMask", ((insns[0] as ReferenceInstruction).reference as FieldReference).name)
        assertEquals(Opcode.CONST, insns[1].opcode)
        assertEquals(1 shl 6, (insns[1] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.OR_INT, insns[2].opcode)
        assertEquals(Opcode.SPUT, insns[3].opcode)
        assertEquals("appliedPatchesMask", ((insns[3] as ReferenceInstruction).reference as FieldReference).name)

        // Second bit (BIT_SETTINGS_MENU = 1 << 15)
        assertEquals(Opcode.SGET, insns[4].opcode)
        assertEquals(Opcode.CONST, insns[5].opcode)
        assertEquals(1 shl 15, (insns[5] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.OR_INT, insns[6].opcode)
        assertEquals(Opcode.SPUT, insns[7].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[8].opcode)

        // Branch targeting return-void must redirect to injected sget, not shifted return-void
        val branchingMethod = buildMutableMethod(
            registerCount = 4,
            smaliBody = """
                if-eqz v0, :done
                nop
                :done
                return-void
            """.trimIndent(),
        )
        appendAppliedPatchBitSmali(branchingMethod, TDTU_BIT_M3E_UI)
        val branchInsns = branchingMethod.instructions.toList()
        val ifEqz = branchInsns[0] as BuilderOffsetInstruction
        assertEquals(Opcode.SGET, branchInsns[2].opcode)
        assertEquals(Opcode.CONST, branchInsns[3].opcode)
        assertEquals(1 shl 16, (branchInsns[3] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.OR_INT, branchInsns[4].opcode)
        assertEquals(Opcode.SPUT, branchInsns[5].opcode)
        assertEquals(Opcode.RETURN_VOID, branchInsns[6].opcode)
        assertEquals(2, ifEqz.target.location.index, "if-eqz must target injected sget, not shifted return-void")
    }
}
