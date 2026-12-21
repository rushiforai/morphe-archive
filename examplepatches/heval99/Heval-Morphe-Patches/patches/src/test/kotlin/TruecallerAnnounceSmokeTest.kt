import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val ANNOUNCE_PKG = "com.truecaller"
private const val ANNOUNCE_FEATURE = "truecaller.plain_caller_announcement"
private const val ANNOUNCE_HELPER = "morphePlainCallerAnnouncement"

// 26.49.9 resource ids (resources.arsc): incoming_call_announcement_prefix and VisiblePushCallerIdTitle.
private const val BRANDED_SENTENCE_ID = 0x7f1412e5
private const val PLAIN_SENTENCE_ID = 0x7f1407af

/**
 * Focused test of "Plain caller announcement" on Truecaller 26.49.9: right before Announce caller ID's
 * getString(id, name) the id passes through a Heval-gated (I)I helper that answers the plain sentence's id,
 * the id register is still the stock one loaded from the field the constructor fills with the branded
 * sentence, and nothing else in the speak method changes.
 */
class TruecallerAnnounceSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.methodRef(): MethodReference? =
        (this as? ReferenceInstruction)?.reference as? MethodReference

    private fun getStringIndex(method: Method): Int = method.instructions().indices.single { index ->
        val call = method.instructions()[index].methodRef()
        call?.definingClass == "Landroid/content/Context;" && call.name == "getString" &&
            call.parameterTypes.map(CharSequence::toString) == listOf("I", "[Ljava/lang/Object;")
    }

    @Test
    fun `Announce caller ID formats the plain sentence while the feature is on`() {
        val root = repoRoot()
        val apk = File(root, "apks/truecaller/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = ANNOUNCE_PKG,
            version = "26.49.9",
            patchNames = setOf("Plain caller announcement"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // Find the speak method the way the patch does: returns void, reads "keyAnnounceCallerIdText" and
        // "[CALLERID]", then calls Context.getString(int, Object[]).
        val speak = classes.flatMap { it.methods }.single { m ->
            m.returnType == "V" && m.strings().containsAll(listOf("keyAnnounceCallerIdText", "[CALLERID]"))
        }
        val announcer = classes.single { it.type == speak.definingClass }
        val stockSpeak = StockMethods.find(speak) ?: error("stock speak method not found")
        val stock = stockSpeak.instructions()
        val patched = speak.instructions()

        // 1. Stock: the getString id register is loaded by an iget of an int field of the announcer, and the
        // constructor stores incoming_call_announcement_prefix into that field.
        val stockCall = getStringIndex(stockSpeak)
        val idRegister = (stock[stockCall] as FiveRegisterInstruction).registerD
        val idLoad = (stockCall - 1 downTo 0).first { (stock[it] as? OneRegisterInstruction)?.registerA == idRegister }
        assertEquals(Opcode.IGET, stock[idLoad].opcode, "stock id load")
        val idField = (stock[idLoad] as ReferenceInstruction).reference as FieldReference
        assertEquals(speak.definingClass, idField.definingClass, "id field owner")
        val constructors = announcer.methods.filter { it.name == "<init>" }
        assertTrue(
            constructors.any { c ->
                val body = c.instructions()
                body.indices.any { i ->
                    (body[i] as? NarrowLiteralInstruction)?.narrowLiteral == BRANDED_SENTENCE_ID &&
                        body.getOrNull(i + 1)?.opcode == Opcode.IPUT &&
                        ((body[i + 1] as ReferenceInstruction).reference as FieldReference).name == idField.name
                }
            },
            "the constructor stores the branded sentence id into ${idField.name}",
        )

        // 2. The hook: exactly two instructions in front of getString, invoke-static/range {vId}, helper and
        // move-result vId, with vId the stock id register; getString keeps its stock operands.
        assertEquals(stock.size + 2, patched.size, "two instructions inserted")
        val call = getStringIndex(speak)
        assertEquals(stockCall + 2, call, "getString shifted by the hook")
        val invoke = patched[call - 2]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, invoke.opcode, "helper call opcode")
        assertEquals(idRegister, (invoke as RegisterRangeInstruction).startRegister, "helper takes the stock id register")
        assertEquals(1, invoke.registerCount, "helper takes one register")
        val helperRef = invoke.methodRef()!!
        assertEquals(speak.definingClass, helperRef.definingClass, "helper owner")
        assertEquals(ANNOUNCE_HELPER, helperRef.name, "helper name")
        assertEquals(listOf("I"), helperRef.parameterTypes.map(CharSequence::toString), "helper parameters")
        assertEquals("I", helperRef.returnType, "helper return type")
        assertEquals(Opcode.MOVE_RESULT, patched[call - 1].opcode, "helper result")
        assertEquals(idRegister, (patched[call - 1] as OneRegisterInstruction).registerA, "helper result goes back to the id register")
        assertEquals(idRegister, (patched[call] as FiveRegisterInstruction).registerD, "getString still reads the id register")
        // Everything before the hook and from getString on is stock.
        for (i in 0 until stockCall) assertEquals(stock[i].opcode, patched[i].opcode, "instruction $i")
        for (i in stockCall until stock.size) assertEquals(stock[i].opcode, patched[i + 2].opcode, "instruction $i (+2)")
        assertEquals(idField, (patched[idLoad] as ReferenceInstruction).reference, "the id load is stock")

        // 3. The helper: gated on the feature through the Heval settings; when on it answers the plain
        // sentence id, when off it returns its argument.
        val helper = announcer.methods.single { it.name == ANNOUNCE_HELPER }
        val body = helper.instructions()
        assertTrue(helper.strings().contains(ANNOUNCE_FEATURE), "helper reads $ANNOUNCE_FEATURE")
        assertTrue(
            body.any { it.methodRef()?.let { r -> r.definingClass == HEVAL_SETTINGS_CLASS && r.name == "isEnabled" } == true },
            "helper asks the Heval settings",
        )
        val literals = body.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
        assertTrue(PLAIN_SENTENCE_ID in literals, "helper loads VisiblePushCallerIdTitle; literals $literals")
        assertTrue(BRANDED_SENTENCE_ID !in literals, "helper never loads the branded id")
        val returns = body.filter { it.opcode == Opcode.RETURN }
        assertEquals(2, returns.size, "helper returns the plain id or its argument")
        val argument = helper.implementation!!.registerCount - 1
        assertTrue(returns.any { (it as OneRegisterInstruction).registerA == argument }, "the stock path returns the argument p0")
    }
}
