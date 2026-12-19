import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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

private const val PKG = "com.lb.lwp_plus"
private const val CONTEXT = "Landroid/content/Context;"

class LwpPlusSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    private fun Method.calls(owner: String, name: String): Boolean = instructions().any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == owner && ref.name == name
    }

    private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

    /** Opcode and reference of each instruction (registers are checked separately where they matter). */
    private fun List<Instruction>.shape(): List<String> = map { insn ->
        insn.opcode.name + ((insn as? ReferenceInstruction)?.let { " " + ReferenceUtil.getReferenceString(it.reference) } ?: "")
    }

    private fun stock(method: Method): Method =
        StockMethods.find(method) ?: error("no stock ${method.definingClass}->${method.name}")

    /** The enum <clinit> whose strings are exactly [names] (the patch's own anchor). */
    private fun List<ClassDef>.enumClinit(vararg names: String): Method {
        val hits = filter { it.superclass == "Ljava/lang/Enum;" }.flatMap { cls ->
            cls.methods.filter { it.name == "<clinit>" && it.strings().toSet() == names.toSet() }
        }
        assertEquals(1, hits.size, "enum <clinit> with ${names.toList()}: ${hits.map { it.definingClass }}")
        return hits.single()
    }

    /** Constant name -> its static field, from the stock <clinit> (sput-object after each name). */
    private fun constantFields(clinit: Method): Map<String, FieldReference> {
        val insns = stock(clinit).instructions()
        return insns.withIndex().mapNotNull { (i, insn) ->
            val name = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return@mapNotNull null
            val field = insns.drop(i + 1).first { it.opcode == Opcode.SPUT_OBJECT && it.field()?.definingClass == clinit.definingClass }.field()!!
            name to field
        }.toMap()
    }

    /**
     * The patched [clinit] is the stock body plus, right before the final return-void, one sget-object
     * of [target] into a register and one sput-object of that same register per alias, in order.
     */
    private fun assertAliased(clinit: Method, target: String, aliases: List<String>, label: String) {
        val fields = constantFields(clinit)
        val stockInsns = stock(clinit).instructions()
        val insns = clinit.instructions()
        val added = insns.size - stockInsns.size
        assertEquals(1 + aliases.size, added, "$label: expected ${1 + aliases.size} added instructions")
        assertEquals(stockInsns.dropLast(1).shape(), insns.take(stockInsns.size - 1).shape(), "$label: the stock body changed")
        assertEquals(Opcode.RETURN_VOID, insns.last().opcode, "$label: no final return-void")
        val inserted = insns.subList(stockInsns.size - 1, insns.size - 1)
        val load = inserted.first()
        assertEquals(Opcode.SGET_OBJECT, load.opcode, "$label: alias does not load the target")
        assertEquals(fields.getValue(target).name, load.field()!!.name, "$label: loads the wrong constant")
        val register = (load as OneRegisterInstruction).registerA
        assertEquals(
            aliases.map { fields.getValue(it).name },
            inserted.drop(1).map { insn ->
                assertEquals(Opcode.SPUT_OBJECT, insn.opcode, "$label: alias is not a sput-object")
                assertEquals(register, (insn as OneRegisterInstruction).registerA, "$label: alias stores another register")
                assertEquals(clinit.definingClass, insn.field()!!.definingClass, "$label: alias writes another class")
                insn.field()!!.name
            },
            "$label: aliased fields",
        )
        // values() still holds the real constants: the $VALUES store is in the untouched stock body.
        assertTrue(stockInsns.any { it.opcode == Opcode.FILLED_NEW_ARRAY }, "$label: stock <clinit> has no values array")
    }

    /** [method] starts with [prefixSize] inserted instructions followed by its untouched stock body. */
    private fun assertStockAfter(method: Method, prefixSize: Int, label: String) {
        val stockInsns = stock(method).instructions()
        val insns = method.instructions()
        assertEquals(stockInsns.size + prefixSize, insns.size, "$label: unexpected size")
        assertEquals(stockInsns.shape(), insns.drop(prefixSize).shape(), "$label: stock body behind the early return changed")
    }

    @Test
    fun `ad state and purchase state aliases, ad sdk starter, providers and telemetry switches`() {
        val root = repoRoot()
        val apk = File(root, "apks/lwpplus/base.apk")

        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "3.83",
            patchNames = setOf("Disable ads", "Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"
        val byType = classes.associateBy { it.type }

        // 1. Shared ad-free state (Disable ads and Enable Premium): Loading and NotDonated point at Donated.
        val adState = classes.enumClinit("Loading", "Donated", "NotDonated")
        assertAliased(adState, "Donated", listOf("Loading", "NotDonated"), "ad state ${adState.definingClass}")

        // 2. Enable Premium only: the purchase state's NotDonatedYet points at Donated; Loading stays.
        val purchaseState = classes.enumClinit("Loading", "NotDonatedYet", "Donated")
        assertAliased(purchaseState, "Donated", listOf("NotDonatedYet"), "purchase state ${purchaseState.definingClass}")

        // 3. Disable ads: the one static (Context)V reading the "Initialization" ad SDK state returns at once,
        // with its stock body behind the return-void.
        val sdkState = classes.enumClinit("Idle", "WaitingBeforeInitialization", "Initialization", "Initialized")
        val initialization = constantFields(sdkState).getValue("Initialization")
        val starters = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT) &&
                m.instructions().any {
                    it.opcode == Opcode.SGET_OBJECT && it.field()?.let { f ->
                        f.definingClass == initialization.definingClass && f.name == initialization.name
                    } == true
                }
        }
        assertEquals(1, starters.size, "ad SDK starters: ${starters.map { "${it.definingClass}->${it.name}" }}")
        val starter = starters.single()
        assertReturnsEarlyVoid(starter, "${starter.definingClass}->${starter.name}(Context) (ad SDK starter)", diagnostics)
        assertStockAfter(starter, 1, "ad SDK starter")

        // 4. Disable ads: the four ad startup providers answer true at once, stock body behind.
        listOf(
            "Lcom/yandex/mobile/ads/core/initializer/YandexAdsInitializeProvider;",
            "Lcom/admob/mobileads/AdMobIntegrityCheckProvider;",
            "Lcom/facebook/ads/AudienceNetworkContentProvider;",
            "Lcom/vungle/ads/VungleProvider;",
        ).forEach { type ->
            val onCreate = byType.getValue(type).method("onCreate", listOf())
            assertForcedBoolean(onCreate, true, "$type.onCreate()", diagnostics)
            assertStockAfter(onCreate, 2, "$type.onCreate()")
        }

        // 5. Disable telemetry: Analytics (deactivated TRUE, ad id FALSE), the Crashlytics arbiter getter and
        // the Sessions override; this build has no Performance.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // 6. The app's signing-certificate check (static (Context)Z hashing the signatures with CRC32) stays
        // stock: no patch forces it (it also gates extra crash data).
        val certChecks = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT) &&
                m.calls("Landroid/content/pm/Signature;", "toByteArray") && m.calls("Ljava/util/zip/CRC32;", "getValue")
        }
        assertEquals(1, certChecks.size, "certificate checks: ${certChecks.map { "${it.definingClass}->${it.name}" }}")
        val certCheck = certChecks.single()
        assertEquals(stock(certCheck).instructions().shape(), certCheck.instructions().shape(), "certificate check changed")
    }
}
