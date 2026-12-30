package app.crimera.patches.newx.ads

import app.crimera.patches.newx.models.ModelFieldAccessor
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Regression test for ART VerifyError defects on NewXTimelineFilter bridges:
 *  - prompt bridges clobbering the sole Object parameter register (v0) via instance-of
 *  - return-object merging Reference:Object with Reference:String on a String-returning method
 */
class TimelinePromptBridgeVerifierTest {
    private val filterType = "Lapp/morphe/extension/newx/timeline/NewXTimelineFilter;"
    private val msgPromptType = "Lcom/x/models/timelines/items/MsgPrompt;"
    private val relPromptType = "Lcom/x/models/timelines/items/RelPrompt;"
    private val eventInfoType = "Lcom/x/models/ClientEventInfo;"

    @Test
    fun `prompt bridges keep parameter register intact and pass ART type-flow verification`() {
        val filterClass = MutableClass(
            ImmutableClassDef(
                filterType,
                AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(
                    oneRegisterStub("isTimelinePrompt", "Z", "const/4 v0, 0x0", "return v0"),
                    oneRegisterStub("getPromptEntryId", "Ljava/lang/String;", "const/4 v0, 0x0", "return-object v0"),
                    oneRegisterStub("getPromptClientEventInfo", "Ljava/lang/Object;", "const/4 v0, 0x0", "return-object v0"),
                ),
            ),
        )

        val msgEntryField = ImmutableFieldReference(msgPromptType, "entryId", "Ljava/lang/String;")
        val msgEventField = ImmutableFieldReference(msgPromptType, "eventInfo", eventInfoType)
        val relEntryField = ImmutableFieldReference(relPromptType, "entryId", "Ljava/lang/String;")
        val relEventField = ImmutableFieldReference(relPromptType, "eventInfo", eventInfoType)

        emitTimelinePromptBridges(
            filterClass = filterClass,
            msgClassType = msgPromptType,
            msgEntryAccessor = ModelFieldAccessor(msgEntryField, getter = null),
            msgEventAccessor = ModelFieldAccessor(msgEventField, getter = null),
            relClassType = relPromptType,
            relEntryAccessor = ModelFieldAccessor(relEntryField, getter = null),
            relEventAccessor = ModelFieldAccessor(relEventField, getter = null),
        )

        for (name in listOf("isTimelinePrompt", "getPromptEntryId", "getPromptClientEventInfo")) {
            val method = filterClass.methods.single { it.name == name }
            val errors = verifyMethodTypes(method)
            assertEquals(emptyList<String>(), errors, "ART type-flow errors in $name: $errors")
        }
    }

    @Test
    fun `type-flow verifier catches instance-of clobbering reference and Object-to-String return merge`() {
        // Broken pattern 1: instance-of v0, v0, T followed by check-cast v0, T
        val brokenPrompt = ImmutableMethod(
            filterType,
            "brokenPrompt",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
            "Ljava/lang/String;",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            MethodImplementationBuilder(1).apply {
                addInstruction("instance-of v0, v0, $msgPromptType".toInstruction())
                addInstruction("check-cast v0, $msgPromptType".toInstruction())
                addInstruction("const/4 v0, 0x0".toInstruction())
                addInstruction("return-object v0".toInstruction())
            }.methodImplementation,
        )
        val errors1 = verifyMethodTypes(brokenPrompt)
        assertTrue(errors1.any { "non-reference" in it }, "Expected non-reference check-cast error, got $errors1")

        // Broken pattern 2: move-object v0, p0; if-eqz v0, :ret; const-string v0, "ok"; :ret return-object v0
        val brokenReturn = ImmutableMethod(
            filterType,
            "brokenReturn",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
            "Ljava/lang/String;",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            MethodImplementationBuilder(2).apply {
                val retLabel = getLabel("ret")
                addInstruction("move-object v0, v1".toInstruction())
                addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 0, retLabel))
                addInstruction("const-string v0, \"ok\"".toInstruction())
                addLabel("ret")
                addInstruction("return-object v0".toInstruction())
            }.methodImplementation,
        )
        val errors2 = verifyMethodTypes(brokenReturn)
        assertTrue(errors2.any { "returning" in it }, "Expected incompatible return-object error, got $errors2")
    }

    private fun oneRegisterStub(
        name: String,
        returnType: String,
        vararg smali: String,
    ): ImmutableMethod =
        ImmutableMethod(
            filterType,
            name,
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
            returnType,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            MethodImplementationBuilder(1).apply {
                smali.forEach { addInstruction(it.toInstruction()) }
            }.methodImplementation,
        )

    private sealed interface RegType {
        data object Uninit : RegType
        data object Zero : RegType
        data object Prim : RegType
        data class Ref(val desc: String) : RegType
        data object Conflict : RegType
    }

    private fun join(a: RegType, b: RegType): RegType {
        if (a == b) return a
        if (a == RegType.Uninit) return b
        if (b == RegType.Uninit) return a
        if (a == RegType.Conflict || b == RegType.Conflict) return RegType.Conflict
        if (a == RegType.Zero) return b
        if (b == RegType.Zero) return a
        if (a is RegType.Ref && b is RegType.Ref) return RegType.Ref("Ljava/lang/Object;")
        return RegType.Conflict
    }

    private fun verifyMethodTypes(method: Method): List<String> {
        val impl = method.implementation ?: return emptyList()
        val insns = impl.instructions.toList()
        val regCount = impl.registerCount
        val codeUnits = IntArray(insns.size + 1)
        val offsetToIndex = HashMap<Int, Int>()
        var off = 0
        for (i in insns.indices) {
            codeUnits[i] = off
            offsetToIndex[off] = i
            off += insns[i].codeUnits
        }

        val initial = Array<RegType>(regCount) { RegType.Uninit }
        val paramSlots = method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
            if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        var slot = regCount - paramSlots
        if (!AccessFlags.STATIC.isSet(method.accessFlags)) {
            initial[slot++] = RegType.Ref(method.definingClass)
        }
        for (p in method.parameterTypes) {
            val d = p.toString()
            initial[slot] = if (d.startsWith("L") || d.startsWith("[")) RegType.Ref(d) else RegType.Prim
            slot += if (d == "J" || d == "D") 2 else 1
        }

        val states = arrayOfNulls<Array<RegType>>(insns.size)
        val work = ArrayDeque<Int>()
        states[0] = initial
        work.add(0)
        val errors = mutableListOf<String>()

        while (work.isNotEmpty()) {
            val idx = work.removeFirst()
            val cur = states[idx]!!.copyOf()
            val ins: Instruction = insns[idx]
            val op = ins.opcode

            fun requireRef(reg: Int, what: String) {
                val t = cur[reg]
                if (t !is RegType.Ref && t != RegType.Zero) {
                    errors.add("@$idx $what on non-reference in v$reg ($t)")
                }
            }

            when (op) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> {
                    val r1 = ins as OneRegisterInstruction
                    val lit = (ins as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral
                    cur[r1.registerA] = if (lit == 0) RegType.Zero else RegType.Prim
                }
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                    cur[(ins as OneRegisterInstruction).registerA] = RegType.Ref("Ljava/lang/String;")
                }
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                    val r2 = ins as TwoRegisterInstruction
                    requireRef(r2.registerB, op.name)
                    cur[r2.registerA] = cur[r2.registerB]
                }
                Opcode.INSTANCE_OF -> {
                    val r2 = ins as TwoRegisterInstruction
                    requireRef(r2.registerB, "instance-of")
                    cur[r2.registerA] = RegType.Prim
                }
                Opcode.CHECK_CAST -> {
                    val r1 = ins as OneRegisterInstruction
                    requireRef(r1.registerA, "check-cast")
                    val target = ((ins as ReferenceInstruction).reference as TypeReference).type
                    cur[r1.registerA] = RegType.Ref(target)
                }
                Opcode.IGET_OBJECT -> {
                    val r2 = ins as TwoRegisterInstruction
                    requireRef(r2.registerB, "iget-object")
                    val field = (ins as ReferenceInstruction).reference as FieldReference
                    cur[r2.registerA] = RegType.Ref(field.type)
                }
                Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC -> {
                    val ref = (ins as ReferenceInstruction).reference as MethodReference
                    val next = insns.getOrNull(idx + 1)
                    if (next != null && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        // handled at move-result-object via prev call
                    }
                    if (op != Opcode.INVOKE_STATIC && ins is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction) {
                        requireRef(ins.registerC, op.name)
                    }
                    // keep ref unused check clean
                    ref.name
                }
                Opcode.MOVE_RESULT_OBJECT -> {
                    val prev = insns.getOrNull(idx - 1) as? ReferenceInstruction
                    val ret = (prev?.reference as? MethodReference)?.returnType ?: "Ljava/lang/Object;"
                    cur[(ins as OneRegisterInstruction).registerA] = RegType.Ref(ret)
                }
                Opcode.MOVE_RESULT -> {
                    cur[(ins as OneRegisterInstruction).registerA] = RegType.Prim
                }
                Opcode.RETURN_OBJECT -> {
                    val r1 = ins as OneRegisterInstruction
                    val t = cur[r1.registerA]
                    val declared = method.returnType
                    if (t !is RegType.Ref && t != RegType.Zero) {
                        errors.add("@$idx return-object on non-reference v${r1.registerA} ($t)")
                    } else if (t is RegType.Ref && declared != "Ljava/lang/Object;" && t.desc != declared) {
                        errors.add("@$idx returning '${t.desc}', expected '$declared'")
                    }
                }
                Opcode.RETURN -> {
                    val r1 = ins as OneRegisterInstruction
                    val t = cur[r1.registerA]
                    if (t != RegType.Prim && t != RegType.Zero) {
                        errors.add("@$idx return primitive on non-primitive v${r1.registerA} ($t)")
                    }
                }
                else -> {}
            }

            fun propagate(dst: Int) {
                val existing = states[dst]
                if (existing == null) {
                    states[dst] = cur.copyOf()
                    work.add(dst)
                } else {
                    var changed = false
                    for (r in 0 until regCount) {
                        val merged = join(existing[r], cur[r])
                        if (merged != existing[r]) {
                            existing[r] = merged
                            changed = true
                        }
                    }
                    if (changed) work.add(dst)
                }
            }

            if (ins is OffsetInstruction) {
                offsetToIndex[codeUnits[idx] + ins.codeOffset]?.let(::propagate)
            }
            if (op.canContinue() && idx + 1 < insns.size) {
                propagate(idx + 1)
            }
        }
        return errors.distinct()
    }
}
