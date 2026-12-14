import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.yarakids.game_learning_kids"
private const val FLAG = "key_is_subscribed"
private const val PREFS = "Landroid/content/SharedPreferences;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val CONTEXT = "Landroid/content/Context;"

class YaraKidsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    private fun Method.calls(owner: String, name: String): Boolean = instructions().any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == owner && ref.name == name
    }

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

    /** Index of the single SharedPreferences.getBoolean call in [this]. */
    private fun Method.getBooleanAt(): Int {
        val insns = instructions()
        val reads = insns.indices.filter {
            val ref = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == PREFS && ref.name == "getBoolean"
        }
        assertEquals(1, reads.size, "$definingClass->$name getBoolean reads")
        return reads.single()
    }

    /**
     * A direct reader: the getBoolean result register is the stock one and the very next instruction
     * overwrites exactly that register with 1; removing that one instruction gives the stock code.
     */
    private fun assertDirectReadForced(method: Method, label: String, expectedInserts: Int) {
        val stock = StockMethods.find(method) ?: error("no stock $label")
        val at = method.getBooleanAt()
        val stockAt = stock.getBooleanAt()
        assertEquals(stockAt, at, "$label getBoolean moved")
        val insns = method.instructions()
        val stockInsns = stock.instructions()
        assertEquals(Opcode.MOVE_RESULT, stockInsns[stockAt + 1].opcode, "$label stock result")
        val register = (stockInsns[stockAt + 1] as OneRegisterInstruction).registerA
        assertEquals(Opcode.MOVE_RESULT, insns[at + 1].opcode, "$label result")
        assertEquals(register, (insns[at + 1] as OneRegisterInstruction).registerA, "$label result register")
        val forced = insns[at + 2]
        assertTrue(
            forced is NarrowLiteralInstruction && forced.narrowLiteral == 1 &&
                (forced as OneRegisterInstruction).registerA == register &&
                forced.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16),
            "$label does not overwrite v$register with 1; got ${forced.opcode}",
        )
        // Enable Premium and Disable ads each insert one const: the banner constructor gets both, the other reader
        // only Enable Premium's. Exactly that many, so a lost step in either patch fails here.
        val inserts = (at + 2..at + 3).count { i ->
            val c = insns.getOrNull(i)
            c != null && c.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) &&
                (c as OneRegisterInstruction).registerA == register && (c as NarrowLiteralInstruction).narrowLiteral == 1
        }
        assertEquals(expectedInserts, inserts, "$label forced-read inserts")
        // Everything else is the stock code.
        val rest = insns.filterIndexed { i, it ->
            !(i > at + 1 && it.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) &&
                (it as OneRegisterInstruction).registerA == register && (it as NarrowLiteralInstruction).narrowLiteral == 1 &&
                i <= at + 3)
        }.map { it.opcode }.filter { it != Opcode.NOP }
        assertEquals(stockInsns.map { it.opcode }.filter { it != Opcode.NOP }, rest, "$label changed more than the forced read")
    }

    private fun assertUnchanged(method: Method, label: String) {
        val stock = StockMethods.find(method) ?: error("no stock $label")
        val sig = { m: Method ->
            m.instructions().map { i ->
                i.opcode.toString() + ((i as? ReferenceInstruction)?.reference?.let { r ->
                    com.android.tools.smali.dexlib2.util.ReferenceUtil.getReferenceString(r)
                } ?: "")
            }
        }
        assertEquals(sig(stock), sig(method), "$label must be unchanged")
    }

    @Test
    fun `premium getter and direct reads, ad cuts and telemetry switches`() {
        val root = repoRoot()
        val apk = File(root, "apks/yarakids/base.apk")

        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "47",
            patchNames = setOf("Enable Premium", "Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"
        val methods = classes.flatMap { cls -> cls.methods.map { cls to it } }.filter { it.second.implementation != null }
        fun find(what: String, predicate: (Method) -> Boolean): Method =
            methods.map { it.second }.filter(predicate).also { assertEquals(1, it.size, "$what: ${it.map { m -> m.definingClass + "." + m.name }}") }.single()

        // 1. The static getter (Context)Z reads name_is_subscribed / key_is_subscribed and answers true.
        val getter = find("premium getter") {
            it.isStatic() && it.returnType == "Z" && it.params() == listOf("Landroid/content/Context;") &&
                "name_is_subscribed" in it.strings() && FLAG in it.strings() && it.calls(PREFS, "getBoolean")
        }
        assertForcedBoolean(getter, true, "${getter.definingClass}.${getter.name}(Context)", diagnostics)

        // 2. The six readers of the flag in 47 (getter + five direct readers); the writer stays.
        val flagMethods = methods.map { it.second }.filter { FLAG in it.strings() }
        val readers = flagMethods.filter { it.calls(PREFS, "getBoolean") }
        assertEquals(6, readers.size, "readers of $FLAG: ${readers.map { it.definingClass + "." + it.name }}")
        val writers = flagMethods.filter { it.calls("Landroid/content/SharedPreferences\$Editor;", "putBoolean") }
        assertEquals(1, writers.size, "writers of $FLAG")
        assertTrue(StockMethods.find(writers.single())?.let { stock ->
            stock.instructions().map { it.opcode } == writers.single().instructions().map { it.opcode }
        } == true, "the $FLAG writer changed")

        // 3. The banner constructor and the (Activity, int)V reader are the two forced direct reads.
        val banner = find("banner ctor") {
            it.name == "<init>" && it.params() == listOf(ACTIVITY) && FLAG in it.strings() &&
                it.calls("Landroid/view/ViewTreeObserver;", "addOnGlobalLayoutListener")
        }
        val intReader = find("(Activity,int) reader") {
            it.returnType == "V" && it.params() == listOf(ACTIVITY, "I") && FLAG in it.strings()
        }
        assertTrue(
            readers.map { it.signatureKey() }.toSet().containsAll(
                setOf(getter.signatureKey(), banner.signatureKey(), intReader.signatureKey()),
            ),
            "the getter, banner constructor and (Activity,int) reader must remain readers",
        )
        assertDirectReadForced(banner, "banner constructor", expectedInserts = 2)
        assertDirectReadForced(intReader, "(Activity,int) reader", expectedInserts = 1)
        // The three new 47 readers are forced too, so premium cannot leak through them.
        val known = setOf(getter.signatureKey(), banner.signatureKey(), intReader.signatureKey())
        val newReaders = readers.filter { it.signatureKey() !in known }
        assertEquals(3, newReaders.size, "new readers: ${newReaders.map { it.definingClass + "." + it.name }}")
        newReaders.forEach {
            assertDirectReadForced(it, "new premium reader ${it.definingClass}.${it.name}", expectedInserts = 1)
        }

        // 4. Disable ads: the interstitial loader returns at once.
        // Found by its STOCK shape (the patched body no longer holds the strings).
        val loader = find("interstitial loader") {
            it.returnType == "V" && it.params() == listOf(CONTEXT) &&
                StockMethods.find(it)?.let { s ->
                    s.strings().containsAll(listOf("req_ad_type", "interstitial", "admob_requested"))
                } == true
        }
        assertReturnsEarlyVoid(loader, "interstitial loader ${loader.definingClass}.${loader.name}(Context)", diagnostics)

        // 5. The show method is unchanged when its shape is still present, and so is every
        // MobileAds method (initialize / setPlugin stay). 47 may move the show method; the patch
        // does not touch it either way.
        val show = classes.flatMap { it.methods }.firstOrNull {
            it.returnType == "V" && "cooldownEvent" in it.strings() && "is_ad_shown_cooldown" in it.strings()
        }
        if (show != null) assertUnchanged(show, "interstitial show ${show.definingClass}.${show.name}")
        val mobileAds = classes.firstOrNull { it.type == "Lcom/google/android/gms/ads/MobileAds;" }
        if (mobileAds != null) {
            val concrete = mobileAds.methods.filter { it.implementation != null }
            assertTrue(concrete.any { it.name == "setPlugin" }, "MobileAds.setPlugin missing")
            concrete.forEach { assertUnchanged(it, "MobileAds.${it.name}") }
        }
        // The rewarded-interstitial loader (user-started) is untouched too, when 47 still keeps
        // its shape; the patch never targets it.
        val rewarded = classes.flatMap { it.methods }.firstOrNull {
            "rew_interstitial" in it.strings() && "admob_requested" in it.strings()
        }
        if (rewarded != null) {
            assertUnchanged(rewarded, "rewarded interstitial loader ${rewarded.definingClass}.${rewarded.name}")
        }

        // 6. Disable telemetry: Analytics, Crashlytics and Sessions are forced off; no Performance SDK.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)
    }

    private fun Method.signatureKey() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
}
