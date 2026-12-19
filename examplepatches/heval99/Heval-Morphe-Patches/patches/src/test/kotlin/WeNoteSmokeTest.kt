import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.yocto.wenote"
private const val APP_ACCESS_KEY = "SHARED_PREFERENCES_APP_ACCESS_DONE_COUNT"

class WeNoteSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings() =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

    /** Opcode, registers, literal and reference of [insn]; branch offsets and goto width are ignored. */
    private fun sig(insn: Instruction): String = buildString {
        append(
            when (insn.opcode) {
                Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
                else -> insn.opcode
            },
        )
        if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
        if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
        if (insn is ThreeRegisterInstruction) append(" c=").append(insn.registerC)
        if (insn is FiveRegisterInstruction) {
            append(" regs=").append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount))
        }
        if (insn is RegisterRangeInstruction) append(" range=").append(insn.startRegister).append('+').append(insn.registerCount)
        if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
        if (insn is WideLiteralInstruction) append(" w=").append(insn.wideLiteral)
        if (insn is ReferenceInstruction) append(" r=").append(insn.reference.toString())
    }

    private fun List<Instruction>.sigs() = filter { it.opcode != Opcode.NOP }.map(::sig)

    /** The option getter of [field]: non-static ()Z = iget-boolean of [field] on its own class, return. */
    private fun isOptionGetter(cls: ClassDef, m: Method, field: String): Boolean {
        val insns = m.instructions()
        if (m.isStatic() || m.returnType != "Z" || m.params().isNotEmpty() || insns.size != 2) return false
        val ref = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
        return insns[0].opcode == Opcode.IGET_BOOLEAN && ref?.name == field && ref.type == "Z" &&
            ref.definingClass == cls.type && insns[1].opcode == Opcode.RETURN
    }

    @Test
    fun `Disable ads, Enable Premium and Disable telemetry change the real code`() {
        val root = repoRoot()
        val apk = File(root, "apks/wenote/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is absent.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Locate the targets in the stock dex the same way the patches do (strings, field names, shape).
        val stockClasses = patchedApkClasses(apk)
        fun findAll(predicate: (ClassDef, Method) -> Boolean) =
            stockClasses.flatMap { cls -> cls.methods.filter { predicate(cls, it) }.map { cls to it } }
        fun find(label: String, predicate: (ClassDef, Method) -> Boolean): Pair<ClassDef, Method> {
            val hits = findAll(predicate)
            check(hits.size == 1) { "expected one $label, found ${hits.map { (c, m) -> "${c.type}.${m.name}" }}" }
            return hits.single()
        }

        val (adClass, adGate) = find("should display ad gate") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.params().isEmpty() &&
                m.strings().containsAll(listOf("ads_enabled_key_v3", "ads_activity_launched_count_key", "ads_app_first_launched_duration_key"))
        }
        val (premiumClass, premiumGetter) = find("premiumUser getter") { c, m -> isOptionGetter(c, m, "premiumUser") }
        val (paidClass, paidGetter) = find("paidUser getter") { c, m -> isOptionGetter(c, m, "paidUser") }
        val (cloudClass, cloudGetter) = find("cloudUser getter") { c, m -> isOptionGetter(c, m, "cloudUser") }
        val (mainClass, onCreate) = find("MainActivity.onCreate with the app_access count") { c, m ->
            c.type == "Lcom/yocto/wenote/MainActivity;" && m.name == "onCreate" && m.params() == listOf("Landroid/os/Bundle;") &&
                APP_ACCESS_KEY in m.strings()
        }

        // Stock shape of the app_access gate: getInt(key) -> move-result vN, then if-lt vN, limit.
        val stockMain = onCreate.instructions()
        val keyAt = stockMain.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == APP_ACCESS_KEY }
        val readAt = (keyAt + 1..keyAt + 3).first {
            ((stockMain[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getInt"
        }
        assertEquals(Opcode.MOVE_RESULT, stockMain[readAt + 1].opcode, "stock app_access count read has no move-result")
        val countRegister = (stockMain[readAt + 1] as OneRegisterInstruction).registerA
        val stockBranch = stockMain.subList(readAt + 2, readAt + 5).first {
            it.opcode in setOf(Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE, Opcode.IF_EQ, Opcode.IF_NE)
        }
        assertEquals(Opcode.IF_LT, stockBranch.opcode, "stock app_access gate is not if-lt")
        assertEquals(countRegister, (stockBranch as TwoRegisterInstruction).registerA, "stock if-lt does not test the count")

        val deactivatedReaders = findAll { _, m -> "firebase_analytics_collection_deactivated" in m.strings() }
        check(deactivatedReaders.isNotEmpty()) { "no firebase_analytics_collection_deactivated reader" }
        val crashlyticsClasses = findAll { _, m -> "firebase_crashlytics_collection_enabled" in m.strings() }.map { it.first.type }.toSet()
        val crashGetters = findAll { cls, m ->
            cls.type in crashlyticsClasses && AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) &&
                !m.isStatic() && m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null
        }
        check(crashGetters.size == 1) { "expected one Crashlytics collection getter, found ${crashGetters.map { it.second.name }}" }
        val (sessionClass, sessionOverride) = find("sessions override") { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.params().isEmpty() && "firebase_sessions_enabled" in m.strings()
        }

        val patched = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "6.95",
            patchNames = setOf("Disable ads", "Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = patched.associateBy { it.type }
        fun patchedMethod(owner: ClassDef, method: Method) =
            (byType[owner.type] ?: error("${owner.type} not found")).method(method.name, method.params())

        // Forced returns, with the stock body left intact behind them.
        fun assertForcedWithStockBody(owner: ClassDef, method: Method, expected: Boolean, label: String) {
            val now = patchedMethod(owner, method)
            assertForcedBoolean(now, expected = expected, label = label)
            assertEquals(method.instructions().sigs(), now.instructions().drop(2).sigs(), "$label: stock body changed behind the early return")
        }

        // Disable ads: the gate answers false.
        assertForcedWithStockBody(adClass, adGate, false, "${adClass.type}.${adGate.name}() (should display ad)")

        // Enable Premium: premiumUser and paidUser answer true; cloudUser (server-checked) stays stock.
        assertForcedWithStockBody(premiumClass, premiumGetter, true, "${premiumClass.type}.${premiumGetter.name}() (premiumUser)")
        assertForcedWithStockBody(paidClass, paidGetter, true, "${paidClass.type}.${paidGetter.name}() (paidUser)")
        assertEquals(
            cloudGetter.instructions().sigs(), patchedMethod(cloudClass, cloudGetter).instructions().sigs(),
            "cloudUser getter must stay stock",
        )

        // Disable telemetry 1: deactivated flag reads TRUE, Crashlytics getter false, sessions FALSE.
        for ((cls, m) in deactivatedReaders) {
            check(patchedMethod(cls, m).instructions().any {
                it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->TRUE")
            }) { "${cls.type}.${m.name} does not force Boolean.TRUE for the analytics deactivated flag" }
        }
        val (crashClass, crashGetter) = crashGetters.single()
        assertForcedBoolean(patchedMethod(crashClass, crashGetter), expected = false, label = "${crashClass.type}.${crashGetter.name}() (Crashlytics collection)")
        val sessions = patchedMethod(sessionClass, sessionOverride).instructions()
        check(sessions.getOrNull(0)?.opcode == Opcode.SGET_OBJECT &&
            (sessions[0] as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->FALSE") &&
            sessions.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) { "sessions override does not return Boolean.FALSE first" }

        // Disable telemetry 2: right after the app_access count's move-result, the same register is set
        // to Integer.MAX_VALUE, and removing that one instruction gives the stock onCreate back.
        val main = patchedMethod(mainClass, onCreate)
        assertChangedFromStock(main, "MainActivity.onCreate (app_access gate)")
        val now = main.instructions()
        val forced = now[readAt + 2]
        assertTrue(
            forced.opcode == Opcode.CONST && (forced as OneRegisterInstruction).registerA == countRegister &&
                (forced as NarrowLiteralInstruction).narrowLiteral == Int.MAX_VALUE,
            "app_access count v$countRegister is not forced to Integer.MAX_VALUE after its read: ${sig(forced)}",
        )
        assertEquals(sig(stockMain[readAt + 1]), sig(now[readAt + 1]), "app_access count move-result moved")
        assertEquals(stockMain.sigs(), (now.take(readAt + 2) + now.drop(readAt + 3)).sigs(), "onCreate differs from stock beyond the forced count")
    }
}
