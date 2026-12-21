import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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

private const val TILES_LAYOUT = "Lorg/chromium/chrome/browser/suggestions/tile/MostVisitedTilesLayout;"
private const val BG_IMAGE_PREF = "brave.new_tab_page.show_background_image"
private const val NTP_PREF_SERVICE = "Lorg/chromium/components/prefs/PrefService;"
private const val NTP_LAYOUT_TYPE = "Lorg/chromium/chrome/browser/ntp/BraveNewTabPageLayout;"
private const val SPEED_DIAL_TYPE = "Lapp/template/extension/brave/SpeedDial;"

class BraveNtpTabsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
    private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

    /** Opcode, registers, literal and reference of one instruction. */
    private fun Instruction.signature() = buildString {
        append(opcode)
        if (this@signature is OneRegisterInstruction) append(" a=").append(registerA)
        if (this@signature is TwoRegisterInstruction) append(" b=").append(registerB)
        if (this@signature is NarrowLiteralInstruction) append(" n=").append(narrowLiteral)
        if (this@signature is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(reference))
    }

    /** Instruction index a branch at [index] jumps to (offsets are in code units). */
    private fun List<Instruction>.branchTarget(index: Int): Int {
        val addresses = runningFold(0) { address, insn -> address + insn.codeUnits }
        val target = addresses[index] + (this[index] as OffsetInstruction).codeOffset
        return addresses.indexOf(target).also { assertTrue(it >= 0, "branch at #$index does not land on an instruction") }
    }

    @Test
    fun `four-column tiles and the speed dial patch the NTP together`() {
        val root = repoRoot()
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.67",
            patchNames = setOf("Four-column new tab tiles", "Bookmark speed dial"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }

        // ── Four-column tiles: found like the patch (the background pref plus the grid flag write) ──
        val writers = classes.flatMap { it.methods }.filter { method ->
            val insns = method.instructions()
            insns.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == BG_IMAGE_PREF } &&
                insns.any { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.definingClass == TILES_LAYOUT }
        }
        assertEquals(1, writers.size, "expected one NTP method with the background pref and the grid flag write: $writers")
        val ctor: Method = writers.single()
        val insns = ctor.instructions()
        val read = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == BG_IMAGE_PREF }
        val write = insns.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.definingClass == TILES_LAYOUT }
        val call = insns[read + 1]
        assertTrue(
            call.methodRef()?.definingClass == NTP_PREF_SERVICE && call.methodRef()?.returnType == "Z",
            "the background pref is no longer read through PrefService: ${call.signature()}",
        )
        assertEquals(Opcode.MOVE_RESULT, insns[read + 2].opcode, "the pref result is not kept")
        val gate = read + 3
        assertEquals(Opcode.NOP, insns[gate].opcode, "the background pref gate was not replaced by a nop: ${insns[gate].signature()}")

        // Nothing between the nop and the write may test the pref register any more (the write is unconditional).
        val prefRegister = (insns[read + 2] as OneRegisterInstruction).registerA
        val between = insns.subList(gate + 1, write)
        assertTrue(
            between.none { it is OffsetInstruction && it is OneRegisterInstruction && it.registerA == prefRegister },
            "a branch on the pref register v$prefRegister still guards the grid flag write",
        )
        // The write stores a constant true into the flag through the stock registers.
        val constTrue = insns[write - 1]
        val valueRegister = (insns[write] as TwoRegisterInstruction).registerA
        assertTrue(
            constTrue.opcode == Opcode.CONST_4 && (constTrue as OneRegisterInstruction).registerA == valueRegister &&
                (constTrue as NarrowLiteralInstruction).narrowLiteral == 1,
            "the grid flag write no longer stores const true: ${constTrue.signature()} -> ${insns[write].signature()}",
        )
        // Stock remainder: the layout lookup's instance-of guard still skips only the write.
        val guard = (gate + 1 until write).single { insns[it].opcode == Opcode.IF_EQZ }
        assertEquals(write + 1, insns.branchTarget(guard), "the instance-of guard no longer lands right after the write")

        // Byte-for-byte stock everywhere else: same length, only the gate changed (if-nez -> nop).
        val stock = StockMethods.find(ctor) ?: error("no stock copy of ${ctor.definingClass}->${ctor.name}")
        val stockInsns = stock.instructions()
        assertEquals(stockInsns.size, insns.size, "the NTP constructor changed length")
        assertEquals(Opcode.IF_NEZ, stockInsns[gate].opcode, "stock #$gate is not the if-nez gate")
        assertEquals(prefRegister, (stockInsns[gate] as OneRegisterInstruction).registerA, "the stock gate did not test the pref")
        assertEquals(write + 1, stockInsns.branchTarget(gate), "the stock gate did not skip exactly the write")
        val changed = insns.indices.filter { stockInsns[it].signature() != insns[it].signature() }
        assertEquals(listOf(gate), changed, "only the gate may differ from stock")

        // The measure pass that turns the flag into a 4-column GridLayout is untouched.
        val tilesLayout = byType[TILES_LAYOUT] ?: error("$TILES_LAYOUT is gone")
        val measure = tilesLayout.methods.single { m ->
            m.instructions().any { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef() == insns[write].fieldRef() }
        }
        assertTrue(
            measure.instructions().any { it.methodRef()?.name == "setColumnCount" },
            "the grid flag reader no longer sets a column count",
        )
        assertEquals(
            StockMethods.find(measure)!!.instructions().map { it.signature() },
            measure.instructions().map { it.signature() },
            "the grid measure pass must stay stock",
        )

        // ── Composition with Bookmark speed dial: its NTP hook is still in onFinishInflate ─────────
        val ntp = byType[NTP_LAYOUT_TYPE] ?: error("$NTP_LAYOUT_TYPE is gone")
        val inflate = ntp.method("onFinishInflate", emptyList()).instructions()
        val wrap = inflate.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == SPEED_DIAL_TYPE && r.name == "wrapTiles" } == true }
        assertTrue(wrap >= 0, "Bookmark speed dial no longer wraps the tiles view")
        val wrapperField = inflate.drop(wrap).first { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.definingClass == NTP_LAYOUT_TYPE }.fieldRef()!!
        // The grid flag code finds the tiles layout with findViewById on an NTP ViewGroup field; when that is the
        // field holding the speed dial wrapper, the lookup still reaches the tiles layout inside it.
        val lookupField = between.first { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == NTP_LAYOUT_TYPE }.fieldRef()!!
        assertTrue(
            between.any { it.methodRef()?.name == "findViewById" },
            "the tiles layout is no longer looked up by id (a direct cast would break with the speed dial wrapper)",
        )
        println("four-column gate: ${ctor.definingClass}->${ctor.name} #$gate; lookup field ${lookupField.name}, speed dial field ${wrapperField.name}")
    }
}
