import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.gmail.jmartindev.timetune"
private const val SUPPORT_FLAG = "PREF_SHOW_SUPPORT_ANNOUNCEMENT"
private const val PREFS = "Landroid/content/SharedPreferences;"
private const val EDITOR = "Landroid/content/SharedPreferences\$Editor;"

class TimeTuneSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun premiumGetters(classes: List<ClassDef>) = classes.flatMap { cls ->
        cls.methods.filter { method ->
            method.returnType == "Z" &&
                method.parameterTypes == listOf("Landroid/content/Context;") &&
                method.implementation != null &&
                method.instructions().mapNotNull { instruction ->
                    (instruction as? ReferenceInstruction)?.reference as? StringReference
                }.any { it.string == "PREF_PREMIUM_SUBS" }
        }.map { cls to it }
    }

    private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Instruction.calls(owner: String, name: String) =
        ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { it.definingClass == owner && it.name == name } == true

    /** Index of the [owner].[name] call within 3 instructions after `const-string SUPPORT_FLAG`, or -1. */
    private fun Method.flagCallIndex(owner: String, name: String): Int {
        val insns = instructions()
        insns.forEachIndexed { i, insn ->
            if (insn.string() == SUPPORT_FLAG) {
                (i + 1..minOf(i + 3, insns.lastIndex)).firstOrNull { insns[it].calls(owner, name) }?.let { return it }
            }
        }
        return -1
    }

    private fun Method.strings() = instructions().mapNotNull { it.string() }.toSet()

    // Same shapes as the patch's fingerprints.
    private fun supportMethods(classes: List<ClassDef>) = classes.flatMap { it.methods }.filter { it.implementation != null }.let { all ->
        Triple(
            all.filter {
                it.returnType == "V" && it.parameterTypes.isEmpty() &&
                    it.strings().containsAll(listOf("PREF_SUPPORT_ANNOUNCEMENT_SHOWN", "PREF_RATE_APP")) &&
                    it.flagCallIndex(EDITOR, "putBoolean") >= 0
            },
            all.filter {
                it.returnType == "V" && it.parameterTypes == listOf("Landroid/view/Menu;") && it.flagCallIndex(PREFS, "getBoolean") >= 0
            },
            all.filter {
                it.returnType == "V" && it.parameterTypes.isEmpty() && it.flagCallIndex(PREFS, "getBoolean") >= 0
            },
        )
    }

    private fun Instruction.signature(): String = buildString {
        append(opcode)
        if (this@signature is OneRegisterInstruction) append(" a=").append(registerA)
        if (this@signature is TwoRegisterInstruction) append(" b=").append(registerB)
        if (this@signature is NarrowLiteralInstruction) append(" n=").append(narrowLiteral)
        if (this@signature is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(reference))
    }

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString("")})"

    private fun List<ClassDef>.findPatched(stock: Method): Method = single { it.type == stock.definingClass }.methods.single {
        it.name == stock.name && it.returnType == stock.returnType &&
            it.parameterTypes.map(CharSequence::toString) == stock.parameterTypes.map(CharSequence::toString)
    }

    /**
     * The support flag read in [patched] is overwritten with 0 on its own move-result register right
     * after the move-result, the stock branch that follows reads that register, and every other
     * instruction is the stock one.
     */
    private fun assertFlagReadForcedFalse(stock: Method, patched: Method) {
        val label = patched.label()
        val stockInsns = stock.instructions()
        val insns = patched.instructions()
        val moveResult = stock.flagCallIndex(PREFS, "getBoolean") + 1
        val stockMoveResult = stockInsns[moveResult]
        assertEquals(Opcode.MOVE_RESULT, stockMoveResult.opcode, "$label: stock read has no move-result")
        val register = (stockMoveResult as OneRegisterInstruction).registerA
        val stockBranch = stockInsns[moveResult + 1]
        assertTrue(
            stockBranch.opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) && (stockBranch as OneRegisterInstruction).registerA == register,
            "$label: the stock instruction after the read is ${stockBranch.signature()}, not a branch on v$register",
        )

        val forced = insns[moveResult + 1]
        assertTrue(
            forced.opcode == Opcode.CONST_16 && (forced as OneRegisterInstruction).registerA == register &&
                (forced as NarrowLiteralInstruction).narrowLiteral == 0,
            "$label: expected const/16 v$register, 0x0 after the support flag read, got ${forced.signature()}",
        )
        assertEquals(stockInsns.size + 1, insns.size, "$label: expected exactly one inserted instruction")
        assertEquals(
            stockInsns.take(moveResult + 1).map { it.signature() },
            insns.take(moveResult + 1).map { it.signature() },
            "$label: code before the forced read differs from stock",
        )
        assertEquals(
            stockInsns.drop(moveResult + 1).map { it.signature() },
            insns.drop(moveResult + 2).map { it.signature() },
            "$label: code after the forced read differs from stock",
        )
    }

    @Test
    fun `TimeTune patches enable Premium, disable telemetry and hide the support nag`() {
        val root = repoRoot()
        val apk = File(root, "apks/timetune/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val stockClasses = patchedApkClasses(apk)
        val stock = premiumGetters(stockClasses)
        assertEquals(1, stock.size, "subscription getters: ${stock.map { "${it.second.definingClass}->${it.second.name}" }}")
        val (cls, getter) = stock.single()

        val (writers, menuReaders, dialogReaders) = supportMethods(stockClasses)
        assertEquals(1, writers.size, "support flag writers: ${writers.map { it.label() }}")
        assertEquals(1, menuReaders.size, "support flag menu readers: ${menuReaders.map { it.label() }}")
        assertEquals(1, dialogReaders.size, "support flag dialog readers: ${dialogReaders.map { it.label() }}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "5.6.3",
            patchNames = setOf("Enable Premium", "Disable telemetry", "Disable nags"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val patched = classes.single { it.type == cls.type }
            .methods.single { it.name == getter.name && it.parameterTypes == getter.parameterTypes && it.returnType == "Z" }
        assertForcedBoolean(patched, expected = true, label = "${cls.type}->${getter.name}(Context)Z")

        // Disable telemetry: Firebase Analytics only (deactivated reads TRUE, ad ID reads FALSE, each
        // overwrite on the read's own result register); Crashlytics, Sessions and Performance absent.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = false, sessions = false, performance = false)

        // Disable nags: 1. the support flag writer returns at once.
        assertReturnsEarlyVoid(classes.findPatched(writers.single()), label = writers.single().label())

        // 2. A flag set before patching reads false in the schedule menu and on the settings screen.
        assertFlagReadForcedFalse(menuReaders.single(), classes.findPatched(menuReaders.single()))
        assertFlagReadForcedFalse(dialogReaders.single(), classes.findPatched(dialogReaders.single()))
    }
}
