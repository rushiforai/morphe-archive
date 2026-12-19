import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val AGE_PKG = "com.truecaller"
private const val AGE_TOGGLE = "featureAgeVerification_MBF_90"
private const val AGE_FEATURE_STATE = "Lcom/truecaller/featuretoggles/FeatureState;"

// Play's AgeSignalsErrorCode names in the checker's static initializer (the patch's class anchor).
private val AGE_ERROR_NAMES = listOf("PLAY_STORE_NOT_FOUND", "PLAY_STORE_VERSION_OUTDATED", "APP_NOT_OWNED", "SDK_VERSION_OUTDATED")

/**
 * Focused test of the unnamed age signals fix that "Spoof signature" pulls in on Truecaller 26.48.7: the
 * error mapper's first instruction is a goto to its own pass branch (the switch default and other-country
 * target), its stock body is otherwise unchanged, and the checker's success path and the toggle gate are
 * exactly stock.
 */
class TruecallerAgeSignalsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    private fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

    /** Branch and switch targets of each instruction, as instruction indices; switch payloads as key -> index. */
    private fun branchTargets(insns: List<Instruction>): Pair<Map<Int, List<Int>>, Map<Int, Map<Int, Int>>> {
        val offsets = insns.runningFold(0) { acc, insn -> acc + insn.codeUnits }
        val indexAt = offsets.dropLast(1).withIndex().associate { (index, offset) -> offset to index }
        val switchAt = mutableMapOf<Int, Int>() // payload offset -> switch instruction offset
        val targets = mutableMapOf<Int, List<Int>>()
        val cases = mutableMapOf<Int, Map<Int, Int>>()
        insns.forEachIndexed { index, insn ->
            if (insn is OffsetInstruction) {
                val target = offsets[index] + insn.codeOffset
                if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) switchAt[target] = offsets[index]
                targets[index] = listOf(indexAt.getValue(target))
            }
        }
        insns.forEachIndexed { index, insn ->
            if (insn is SwitchPayload) {
                val base = switchAt.getValue(offsets[index])
                targets[index] = insn.switchElements.map { indexAt.getValue(base + it.offset) }
                cases[index] = insn.switchElements.associate { it.key to indexAt.getValue(base + it.offset) }
            }
        }
        return targets to cases
    }

    /**
     * Opcode, every register operand, literal, reference and branch target: equal lists mean identical code.
     * Payload-alignment NOPs (which dexlib2 adds or drops when an insert shifts a switch payload) are left out,
     * and targets are counted without them; [mapTarget] then translates a target index.
     */
    private fun signature(insns: List<Instruction>, mapTarget: (Int) -> Int = { it }): List<String> {
        val targets = branchTargets(insns).first
        val compact = insns.runningFold(0) { acc, insn -> if (insn.opcode == Opcode.NOP) acc else acc + 1 }
        return insns.mapIndexedNotNull { index, insn ->
            if (insn.opcode == Opcode.NOP) return@mapIndexedNotNull null
            buildString {
                append(insn.opcode)
                if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
                if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
                if (insn is ThreeRegisterInstruction) append(" c=").append(insn.registerC)
                if (insn is FiveRegisterInstruction) {
                    append(" regs=").append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                        .take(insn.registerCount))
                }
                if (insn is RegisterRangeInstruction) append(" range=").append(insn.startRegister).append('+').append(insn.registerCount)
                if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
                if (insn is WideLiteralInstruction) append(" w=").append(insn.wideLiteral)
                if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
                targets[index]?.let { append(" t=").append(it.map { raw -> mapTarget(compact[raw]) }) }
            }
        }
    }

    private fun assertSameAsStock(method: Method, label: String) {
        val stock = StockMethods.find(method) ?: error("stock $label not found")
        assertEquals(stock.implementation?.registerCount, method.implementation?.registerCount, "$label register count")
        assertEquals(signature(stock.instructions()), signature(method.instructions()), "$label differs from stock")
    }

    /**
     * Result kind of the stock block at [index]: "pass" for `sget-object <singleton>; return-object`, else the
     * reason singleton passed to the failure object (`new-instance; sget-object <Reason>; invoke-direct; return-object`).
     */
    private fun resultAt(insns: List<Instruction>, index: Int, passField: String): String {
        val first = insns[index]
        if (first.opcode == Opcode.SGET_OBJECT && ReferenceUtil.getReferenceString(first.fieldRef()!!) == passField &&
            insns[index + 1].opcode == Opcode.RETURN_OBJECT
        ) return "pass"
        assertEquals(Opcode.NEW_INSTANCE, first.opcode, "failure block at $index starts with new-instance")
        assertEquals(Opcode.SGET_OBJECT, insns[index + 1].opcode, "failure block at $index reads its reason")
        assertEquals(Opcode.RETURN_OBJECT, insns[index + 3].opcode, "failure block at $index returns")
        return insns[index + 1].fieldRef()!!.definingClass
    }

    @Test
    fun `Age signals errors take the pass branch while the success path and the toggle stay stock`() {
        val root = repoRoot()
        val apk = File(root, "apks/truecaller/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = AGE_PKG,
            version = "26.49.9",
            patchNames = setOf("Spoof signature"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // Find the checker and its mapper the way the patch does: the class whose static initializer holds
        // Play's error names, its public final (I)L method comparing "US" and "BR".
        val checker: ClassDef = classes.single { cls ->
            cls.methods.any { m -> m.name == "<clinit>" && m.strings().containsAll(AGE_ERROR_NAMES) }
        }
        val mapper = checker.methods.single { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("I") && m.returnType.startsWith("L") &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) && AccessFlags.FINAL.isSet(m.accessFlags) &&
                m.strings().containsAll(listOf("US", "BR"))
        }
        val stockMapper = StockMethods.find(mapper) ?: error("stock mapper not found")
        val stock = stockMapper.instructions()
        val patched = mapper.instructions()

        // 1. Fixture check: in stock, for US/BR the switch maps -1,-2,-4..-7 to one failure ("Age verification
        // failed"), -3,-8,0 and the -100 test to another ("Something went wrong"), -10 to a third ("Update
        // required"); -9 and the default take the pass branch, which the not-US/BR if-eqz also targets.
        val (stockTargets, stockCases) = branchTargets(stock)
        val switchIndex = stock.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
        val passIndex = switchIndex + 1
        val passField = ReferenceUtil.getReferenceString(stock[passIndex].fieldRef()!!)!!
        val payloadIndex = stock.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH_PAYLOAD }
        val byCode = stockCases.getValue(payloadIndex).mapValues { (_, target) -> resultAt(stock, target, passField) }
        val failed = byCode.getValue(-1)
        val wrong = byCode.getValue(0)
        val update = byCode.getValue(-10)
        assertTrue(setOf(failed, wrong, update).none { it == "pass" } && setOf(failed, wrong, update).size == 3, "stock results $byCode")
        for (code in listOf(-1, -2, -4, -5, -6, -7)) assertEquals(failed, byCode[code], "stock code $code")
        for (code in listOf(-3, -8, 0)) assertEquals(wrong, byCode[code], "stock code $code")
        assertEquals("pass", byCode[-9], "stock code -9")
        val minus100 = stock.indexOfFirst { it is NarrowLiteralInstruction && it.narrowLiteral == -100 }
        val minus100Branch = (minus100 + 1 until switchIndex).first { stock[it].opcode == Opcode.IF_EQ }
        assertEquals(wrong, resultAt(stock, stockTargets.getValue(minus100Branch).single(), passField), "stock code -100")
        val br = stock.indexOfFirst { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string == "BR" } }
        val countryBranch = (br + 1 until switchIndex).first { stock[it].opcode == Opcode.IF_EQZ }
        assertEquals(listOf(passIndex), stockTargets[countryBranch], "the not-US/BR branch goes to the pass branch")

        // 2. The hook: one goto at index 0 to the pass branch (shifted by one), nothing else inserted, so
        // every error code (and the IllegalArgumentException path's 0) returns the pass object.
        assertTrue(patched[0].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32), "mapper starts with ${patched[0].opcode}")
        assertEquals(
            stock.count { it.opcode != Opcode.NOP } + 1,
            patched.count { it.opcode != Opcode.NOP },
            "exactly one instruction inserted",
        )
        assertEquals(listOf(passIndex + 1), branchTargets(patched).first[0], "the goto lands on the pass branch")
        assertEquals(passField, ReferenceUtil.getReferenceString(patched[passIndex + 1].fieldRef()!!), "pass branch reads $passField")
        assertEquals(Opcode.RETURN_OBJECT, patched[passIndex + 2].opcode, "pass branch returns its object")

        // 3. The rest of the mapper is the stock body: same instructions, registers and (shifted) targets, same
        // register count (the goto uses none).
        assertEquals(stockMapper.implementation?.registerCount, mapper.implementation?.registerCount, "mapper register count")
        // Patched targets count the goto; stock targets are shifted by one to match.
        assertEquals(signature(stock) { it + 1 }, signature(patched).drop(1), "mapper body after the goto differs from stock")

        // 4. Success path: every other checker method (the Play request and its userStatus mapping, the
        // range/tier lookup, the constructor and the name tables) is exactly stock.
        val others = checker.methods.filter { it != mapper && it.implementation != null }
        assertEquals(4, others.size, "checker methods besides the mapper: ${others.map { it.name }}")
        for (method in others) assertSameAsStock(method, "${checker.type}->${method.name}")
        val callers = others.filter { m ->
            m.instructions().any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                r.definingClass == checker.type && r.name == mapper.name && r.parameterTypes.map(CharSequence::toString) == listOf("I")
            } == true }
        }
        assertEquals(1, callers.size, "one checker method maps errors: ${callers.map { it.name }}")

        // 5. The toggle is not overridden: the sign-up gate that reads "featureAgeVerification_MBF_90" with the
        // ENABLED_ALPHA_DEBUG default and then runs the checker is exactly stock.
        // A toggle read is `const-string key; sget-object FeatureState.<default>; invoke (String, FeatureState)Z`.
        fun toggleRead(m: Method): FieldReference? {
            val insns = m.instructions()
            val key = insns.indexOfFirst { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string == AGE_TOGGLE } }
            if (key < 0) return null
            val default = insns.getOrNull(key + 1)?.fieldRef()?.takeIf { it.definingClass == AGE_FEATURE_STATE } ?: return null
            val call = (insns.getOrNull(key + 2) as? ReferenceInstruction)?.reference as? MethodReference ?: return null
            return default.takeIf {
                call.returnType == "Z" && call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", AGE_FEATURE_STATE)
            }
        }
        val gates = classes.flatMap { cls -> cls.methods.filter { m -> toggleRead(m) != null } }
        assertEquals(1, gates.size, "toggle reads: ${gates.map { "${it.definingClass}->${it.name}" }}")
        val gate = gates.single()
        assertEquals("ENABLED_ALPHA_DEBUG", toggleRead(gate)?.name, "toggle default")
        assertTrue(
            gate.instructions().any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == checker.type },
            "the gate calls the checker",
        )
        assertSameAsStock(gate, "toggle gate ${gate.definingClass}->${gate.name}")
    }
}
