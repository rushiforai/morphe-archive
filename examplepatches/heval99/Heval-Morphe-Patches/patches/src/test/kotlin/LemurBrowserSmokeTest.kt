import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val LEMUR_PKG = "com.lemurbrowser.exts"
private const val NEWS_ARTICLE = "Lorg/chromium/chrome/lemur/bean/NewsArticleBean;"
private const val HOME_TILE = "Lorg/chromium/chrome/lemur/bean/HomeTileBean;"
private const val UMENG = "Lcom/umeng/commonsdk/UMConfigure;"

class LemurBrowserSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): Set<String> =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()

    private fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)

    private fun Instruction.shape(): String = buildString {
        append(opcode.name)
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
    }

    private fun List<ClassDef>.single(label: String, predicate: (Method) -> Boolean): Method {
        val hits = flatMap { cls -> cls.methods.filter(predicate) }
        assertEquals(1, hits.size, "$label: ${hits.map { "${it.definingClass}->${it.name}" }}")
        return hits.single()
    }

    private fun List<ClassDef>.method(type: String, name: String, params: List<String> = emptyList()): Method =
        single("$type->$name$params") { it.definingClass == type && it.name == name && it.params() == params }

    private fun assertStockTail(patched: Method, stock: Method, from: Int, label: String) {
        assertEquals(
            stock.instructions().map { it.shape() },
            patched.instructions().drop(from).map { it.shape() },
            "$label: the stock body after the inserted code changed",
        )
    }

    @Test
    fun `Disable ads and Disable telemetry change the intended Lemur methods`() {
        val root = repoRoot()
        val apk = File(root, "apks/lemurbrowser/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val stock = patchedApkClasses(apk)
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = LEMUR_PKG,
            version = "2.7.6.049",
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"
        val bannerStrings = setOf("search_banner", "app_popup", "community_top_banner", "install_plugin_banner")
        fun Method.isBannerLookup() = returnType == "Ljava/util/List;" && params() == listOf("Ljava/lang/String;") &&
            strings().containsAll(bannerStrings)

        // --- Disable ads ---
        // 1. The placement lookup returns Collections.emptyList() first; the stock body follows unchanged.
        val banners = classes.single("placement lookup") { it.isBannerLookup() }
        val stockBanners = stock.single("stock placement lookup") { it.isBannerLookup() }
        val b = banners.instructions()
        assertTrue(b[0].opcode == Opcode.INVOKE_STATIC &&
            ((b[0] as ReferenceInstruction).reference as MethodReference).let { it.definingClass == "Ljava/util/Collections;" && it.name == "emptyList" },
            "placement lookup does not start with Collections.emptyList()\n$diagnostics")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, b[1].opcode)
        assertEquals(Opcode.RETURN_OBJECT, b[2].opcode)
        assertEquals((b[1] as OneRegisterInstruction).registerA, (b[2] as OneRegisterInstruction).registerA)
        assertStockTail(banners, stockBanners, 3, "placement lookup")

        // 2. isRenderable answers false for an ad (isAd() on p0), otherwise runs the stock body.
        val renderable = classes.method(NEWS_ARTICLE, "isRenderable")
        val stockRenderable = stock.method(NEWS_ARTICLE, "isRenderable")
        val r = renderable.instructions()
        val p0 = renderable.implementation!!.registerCount - 1
        val isAd = r[0] as Instruction35c
        assertTrue(isAd.opcode == Opcode.INVOKE_VIRTUAL && isAd.registerC == p0 &&
            (isAd.reference as MethodReference).let { it.definingClass == NEWS_ARTICLE && it.name == "isAd" },
            "isRenderable does not call isAd() on the article first\n$diagnostics")
        val flag = (r[1] as OneRegisterInstruction).registerA
        assertEquals(Opcode.MOVE_RESULT, r[1].opcode)
        assertTrue(r[2].opcode == Opcode.IF_EQZ && (r[2] as OneRegisterInstruction).registerA == flag, "isRenderable: no if-eqz on the isAd result")
        assertTrue(r[3].opcode == Opcode.CONST_4 && (r[3] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            (r[3] as OneRegisterInstruction).registerA == flag, "isRenderable: an ad is not answered with false")
        assertTrue(r[4].opcode == Opcode.RETURN && (r[4] as OneRegisterInstruction).registerA == flag, "isRenderable: no return of false")
        // The branch skips to the nop before the stock body: if-eqz (2) + const/4 (1) + return (1) = 4 code units.
        assertEquals(4, (r[2] as OffsetInstruction).codeOffset, "isRenderable: the non-ad branch does not reach the stock body")
        assertEquals(Opcode.NOP, r[5].opcode)
        assertStockTail(renderable, stockRenderable, 6, "isRenderable")

        // 3. No server home tile is displayable.
        assertForcedBoolean(classes.method(HOME_TILE, "isDisplayable"), false, "HomeTileBean.isDisplayable", diagnostics)

        // --- Disable telemetry ---
        // 1. The analytics gate answers false.
        val gate = classes.single("canCollectAnalytics") {
            it.name == "canCollectAnalytics" && it.returnType == "Z" && it.params().isEmpty() && "first_run_tos_accepted" in it.strings()
        }
        assertForcedBoolean(gate, false, "canCollectAnalytics", diagnostics)

        // 2. Umeng never starts.
        assertReturnsEarlyVoid(classes.method(UMENG, "preInit", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;")), "UMConfigure.preInit", diagnostics)
        assertReturnsEarlyVoid(classes.method(UMENG, "init", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "I", "Ljava/lang/String;")), "UMConfigure.init(5)", diagnostics)
        assertReturnsEarlyVoid(classes.method(UMENG, "init", listOf("Landroid/content/Context;", "I", "Ljava/lang/String;")), "UMConfigure.init(3)", diagnostics)

        // 3. Firebase Analytics, Crashlytics and Sessions switches are forced off; Performance is not bundled.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // 4. The search beacon (not its one-line delegate) and the launch beacon return at once.
        val search = classes.single("search beacon") {
            it.name == "analyzeSearch" && it.params() == listOf("Lorg/chromium/url/GURL;", "Z") && "baidu.com" in it.strings()
        }
        assertReturnsEarlyVoid(search, "analyzeSearch", diagnostics)
        assertReturnsEarlyVoid(classes.method("Lorg/chromium/chrome/lemur/analyze/AnalyzeMode;", "toAnalyze"), "AnalyzeMode.toAnalyze", diagnostics)
        // The delegate and the country lookup in load() stay stock.
        val delegate = classes.single("search delegate") {
            it.name == "analyzeSearch" && it.params() == listOf("Lorg/chromium/url/GURL;", "Z") && it.definingClass != search.definingClass
        }
        assertEquals(Opcode.INVOKE_STATIC, delegate.instructions().first().opcode, "the analyzeSearch delegate was changed")
        val load = classes.method("Lorg/chromium/chrome/lemur/analyze/AnalyzeMode;", "load")
        assertEquals(stock.method("Lorg/chromium/chrome/lemur/analyze/AnalyzeMode;", "load").instructions().map { it.shape() },
            load.instructions().map { it.shape() }, "AnalyzeMode.load (country lookup) changed")
    }
}
