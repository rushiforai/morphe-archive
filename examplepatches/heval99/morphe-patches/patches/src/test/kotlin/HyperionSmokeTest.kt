import app.template.patches.shared.isGoto
import app.template.patches.shared.isIf
import app.template.patches.shared.isSwitch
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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.reandroid.arsc.chunk.TableBlock
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

private const val PKG = "projekt.launcher"
private const val APP = "Lprojekt/launcher/App;"
private const val BOOLEAN = "Ljava/lang/Boolean;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

private data class Range(val first: Int, val last: Int, val step: Int)

// Grid page sliders in builder order: desktop columns, desktop rows, drawer columns, drawer row
// height, dock icons, dock pages.
private val GRID_STOCK = listOf(Range(4, 12, 1), Range(4, 12, 1), Range(4, 12, 1), Range(70, 130, 1), Range(4, 8, 1), Range(1, 5, 1))
private val GRID_WIDENED = mapOf(0 to Range(3, 16, 1), 1 to Range(3, 16, 1), 2 to Range(3, 16, 1), 4 to Range(2, 10, 1))
private val ICON_STOCK = Range(60, 140, 1)
private val ICON_WIDENED = Range(40, 200, 1)
private val LABEL_STOCK = Range(60, 140, 1)
private val LABEL_WIDENED = Range(60, 160, 1)
private val LITERAL_CONSTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

class HyperionSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.isBoolean(name: String): Boolean =
        opcode == Opcode.SGET_OBJECT && fieldRef()?.let { it.definingClass == BOOLEAN && it.name == name } == true

    private fun Method.calls(definingClass: String, name: String) =
        instructions().any { it.methodRef()?.let { ref -> ref.definingClass == definingClass && ref.name == name } == true }

    // Mirrors the patch: the holder declares the app's only token signer, a static
    // (Context, String, String, String)String using SecretKeySpec, Mac and Base64.
    private fun isPremiumHolder(cls: ClassDef): Boolean = cls.methods.any { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == STRING &&
            method.params() == listOf("Landroid/content/Context;", STRING, STRING, STRING) &&
            method.calls("Ljavax/crypto/spec/SecretKeySpec;", "<init>") &&
            method.calls("Ljavax/crypto/Mac;", "getInstance") &&
            method.calls("Landroid/util/Base64;", "encodeToString")
    }

    private fun List<Instruction>.lastWriterBefore(index: Int, register: Int): Int? =
        (index - 1 downTo 0).firstOrNull { i ->
            val instruction = this[i]
            instruction.opcode.setsRegister() && instruction is OneRegisterInstruction &&
                instruction.registerA == register
        }

    // Writes into the flow: (Object, Object)Z on the flow type, receiver loaded from the field.
    // Returns the index of the instruction that last set the written value.
    private fun Method.flowValueSources(flow: FieldReference): List<Int> {
        val insns = instructions()
        return insns.withIndex().mapNotNull { (index, instruction) ->
            val call = instruction.methodRef() ?: return@mapNotNull null
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL || call.definingClass != flow.type ||
                call.returnType != "Z" || call.parameterTypes.map(CharSequence::toString) != listOf(OBJECT, OBJECT)
            ) return@mapNotNull null
            val invoke = instruction as FiveRegisterInstruction
            val receiver = insns.lastWriterBefore(index, invoke.registerC) ?: return@mapNotNull null
            val field = insns[receiver].fieldRef()
            if (insns[receiver].opcode != Opcode.SGET_OBJECT || field?.definingClass != flow.definingClass ||
                field.name != flow.name
            ) return@mapNotNull null
            insns.lastWriterBefore(index, invoke.registerE)
        }
    }

    private fun Method.literals() = instructions().filter { it.opcode in LITERAL_CONSTS }.map { (it as NarrowLiteralInstruction).narrowLiteral }

    private fun Method.hasBranches() = instructions().any { insn ->
        insn.opcode.isIf || insn.opcode.isGoto || insn.opcode.isSwitch
    }

    // The full shape of one instruction (opcode, every register, literal, reference).
    private fun Instruction.shape(): String {
        val insn = this
        return buildString {
            // A rewritten class lands in a new dex, where a string may need the jumbo form.
            append(if (insn.opcode == Opcode.CONST_STRING_JUMBO) Opcode.CONST_STRING else insn.opcode)
            if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
            if (insn is TwoRegisterInstruction) append(" b=").append(insn.registerB)
            if (insn is FiveRegisterInstruction) {
                append(" regs=").append(listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount))
            }
            if (insn is RegisterRangeInstruction) append(" range=").append(insn.startRegister).append('+').append(insn.registerCount)
            if (insn is NarrowLiteralInstruction) append(" n=").append(insn.narrowLiteral)
            if (insn is WideLiteralInstruction) append(" w=").append(insn.wideLiteral)
            if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
        }
    }

    private fun Method.progressionSites(progression: String): List<Int> = instructions().withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.INVOKE_DIRECT && insn.methodRef()?.let {
            it.definingClass == progression && it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "I")
        } == true
    }.map { it.index }

    // Straight-line code (asserted branch-free): the literal [register] holds at [index], through int moves.
    private fun List<Instruction>.literalAt(index: Int, register: Int): Int? {
        for (i in index - 1 downTo 0) {
            val insn = this[i]
            if (!insn.opcode.setsRegister() || insn !is OneRegisterInstruction || insn.registerA != register) continue
            return when (insn.opcode) {
                in LITERAL_CONSTS -> (insn as NarrowLiteralInstruction).narrowLiteral
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> literalAt(i, (insn as TwoRegisterInstruction).registerB)
                else -> null
            }
        }
        return null
    }

    private fun Method.rangeAt(index: Int): Range? {
        val insns = instructions()
        val invoke = insns[index] as FiveRegisterInstruction
        val first = insns.literalAt(index, invoke.registerD) ?: return null
        val last = insns.literalAt(index, invoke.registerE) ?: return null
        val step = insns.literalAt(index, invoke.registerF) ?: return null
        return Range(first, last, step)
    }

    private fun Method.ranges(progression: String) = progressionSites(progression).map { rangeAt(it) }

    private fun Instruction.isConst16(register: Int, value: Int) =
        opcode == Opcode.CONST_16 && (this as OneRegisterInstruction).registerA == register &&
            (this as NarrowLiteralInstruction).narrowLiteral == value

    /**
     * [patched] builds [expected] where [stockRanges] had their stock range: two const/16 into the
     * constructor's own first/last registers right before the call, the stock values loaded back
     * right after it, and everything else identical to the stock method.
     */
    private fun assertWidened(patched: Method, progression: String, stockRanges: List<Range>, expected: Map<Int, Range>) {
        val label = "${patched.definingClass}->${patched.name}"
        val stock = StockMethods.find(patched) ?: error("$label is not in the stock APK")
        assertTrue(!stock.hasBranches() && !patched.hasBranches(), "$label has branches; the straight-line checks do not hold")
        assertTrue(stock.ranges(progression) == stockRanges, "$label stock ranges ${stock.ranges(progression)} != $stockRanges")
        val sites = patched.progressionSites(progression)
        val effective = sites.map { patched.rangeAt(it) }
        val wanted = stockRanges.indices.map { expected[it] ?: stockRanges[it] }
        assertTrue(effective == wanted, "$label builds $effective, expected $wanted")
        val insns = patched.instructions()
        val inserted = mutableSetOf<Int>()
        expected.keys.forEach { k ->
            val i = sites[k]
            val invoke = insns[i] as FiveRegisterInstruction
            val (d, e) = invoke.registerD to invoke.registerE
            assertTrue(
                insns[i - 2].isConst16(d, expected.getValue(k).first) && insns[i - 1].isConst16(e, expected.getValue(k).last),
                "$label site $k: new bounds are not loaded into v$d/v$e right before the constructor: ${insns[i - 2].shape()}, ${insns[i - 1].shape()}",
            )
            assertTrue(
                insns[i + 1].isConst16(d, stockRanges[k].first) && insns[i + 2].isConst16(e, stockRanges[k].last),
                "$label site $k: stock values are not restored into v$d/v$e right after the constructor: ${insns[i + 1].shape()}, ${insns[i + 2].shape()}",
            )
            inserted += listOf(i - 2, i - 1, i + 1, i + 2)
        }
        val remainder = insns.filterIndexed { index, _ -> index !in inserted }.map { it.shape() }
        assertTrue(remainder == stock.instructions().map { it.shape() }, "$label changed beyond the inserted bound loads")
    }

    @Test
    fun `Enable Premium keeps premium true, Disable telemetry turns Firebase off and the grid and icon size ranges are widened`() {
        val root = repoRoot()
        val apk = File(root, "apks/hyperion/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        var patchedApk: File? = null

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "2.2.22",
            patchNames = setOf("Enable Premium", "Disable telemetry", "Extend grid and icon size ranges"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patchedApk = it },
        )

        val holder = classes.singleOrNull { isPremiumHolder(it) }
            ?: error("premium holder (token signer shape) not found in emitted dexes")

        // 3. <clinit> seeds the flow from Boolean.TRUE: TRUE -> MutableStateFlow(Object) ->
        // sput-object into the holder's own field, and FALSE is no longer loaded.
        val clinit = holder.method("<clinit>")
        val clinitInsns = clinit.instructions()
        val seed = clinitInsns.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == BOOLEAN }
        assertTrue(seed >= 0 && clinitInsns[seed].isBoolean("TRUE"), "${holder.type}.<clinit> does not seed Boolean.TRUE")
        assertTrue(clinitInsns.none { it.isBoolean("FALSE") }, "${holder.type}.<clinit> still loads Boolean.FALSE")
        val factory = clinitInsns[seed + 1].methodRef()
        val store = clinitInsns[seed + 3]
        val flow = store.fieldRef()
        assertTrue(
            clinitInsns[seed + 1].opcode == Opcode.INVOKE_STATIC && factory?.parameterTypes?.map(CharSequence::toString) == listOf(OBJECT) &&
                store.opcode == Opcode.SPUT_OBJECT && flow?.definingClass == holder.type && flow.type == factory.returnType,
            "${holder.type}.<clinit> does not store the seeded flow in its own field"
        )
        flow!!

        // 2. Every holder method (not constructors or <clinit>) that writes FALSE into the flow.
        // 2.2.20's reset takes a boolean setter parameter: force that parameter true at entry so
        // the true path survives; older no-arg resets become inert.
        val resets = holder.methods.filter { method ->
            method.name != "<clinit>" && method.name != "<init>" && method.returnType == "V" &&
                method.implementation != null &&
                method.flowValueSources(flow).any { method.instructions()[it].isBoolean("FALSE") }
        }
        assertTrue(resets.isNotEmpty(), "no reset writing FALSE into ${flow.name} found in ${holder.type}")
        resets.forEach { method ->
            when (val params = method.parameterTypes.map(CharSequence::toString)) {
                listOf("Z") -> {
                    val first = method.instructions().first()
                    val paramRegister = method.implementation!!.registerCount - 1
                    assertTrue(
                        first is NarrowLiteralInstruction && first.narrowLiteral == 1 &&
                            (first as OneRegisterInstruction).registerA == paramRegister,
                        "${holder.type}.${method.name}: boolean setter is not forced true",
                    )
                }
                emptyList<String>() -> assertReturnsEarlyVoid(
                    method,
                    "${holder.type}.${method.name} (premium reset)",
                )
                else -> error("${holder.type}.${method.name}(${params.joinToString("")}) is not the expected reset shape")
            }
        }

        // 1. App.onCreate loads 1 into the boolean right before the Boolean.valueOf whose
        // result it writes into the flow.
        val onCreate = classes.firstOrNull { it.type == APP }?.method("onCreate", emptyList())
            ?: error("$APP not found in emitted dexes")
        val insns = onCreate.instructions()
        val valueOfs = onCreate.flowValueSources(flow).mapNotNull { source ->
            val box = insns.getOrNull(source - 1)
            val ref = box?.methodRef()
            if (insns[source].opcode == Opcode.MOVE_RESULT_OBJECT && box?.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == BOOLEAN && ref.name == "valueOf"
            ) source - 1 else null
        }
        assertTrue(valueOfs.isNotEmpty(), "App.onCreate writes no Boolean.valueOf(Z) into ${flow.name}")
        valueOfs.forEach { index ->
            val register = (insns[index] as FiveRegisterInstruction).registerC
            val const = insns.getOrNull(index - 1)
            assertTrue(
                const is NarrowLiteralInstruction && const.opcode == Opcode.CONST_4 &&
                    const.narrowLiteral == 1 && (const as OneRegisterInstruction).registerA == register,
                "App.onCreate does not load 1 into v$register before Boolean.valueOf; found ${const?.opcode}"
            )
        }

        // 4. Disable telemetry: Analytics reads (deactivated TRUE, ad ID FALSE, on each read's own
        // result register), the Crashlytics arbiter getter (the only synchronized ()Z of the class
        // whose constructor holds the key; the log line is stripped in this build) and the Sessions
        // override. No Performance.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // 5. Extend grid and icon size ranges. The IntProgression constructor is the (III)V <init>
        // holding Kotlin's "Step must be non-zero." text.
        val progression = classes.filter { cls ->
            cls.methods.any { it.name == "<init>" && it.params() == listOf("I", "I", "I") && "Step must be non-zero." in it.strings() }
        }.singleOrNull()?.type ?: error("IntProgression class not found")

        // 5a. Grid page (static, one argument, 70/130 literals, "grid" key): columns, rows and
        // drawer columns 3..16, dock icons 2..10, row height and pages stock.
        val grid = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 1 && "grid" in m.strings() &&
                m.literals().containsAll(listOf(70, 130))
        }.singleOrNull() ?: error("Grid settings page builder not found (or not unique)")
        assertWidened(grid, progression, GRID_STOCK, GRID_WIDENED)

        // 5b. Icon size pages (desktop, dock, drawer, folder): every page factory of the same shape
        // that loads the "Icon size" title id. The range built after that title is 40..200, the one after
        // the "Label size" title 60..160 (stock builds both from the same registers); everything else stays stock.
        fun table(file: File) = ZipFile(file).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        val stockTable = table(apk)
        val iconTitle = (stockTable.getLocalResource("string", "iconography_drawer_icon_size_title")
            ?: error("string/iconography_drawer_icon_size_title is not in resources.arsc")).resourceId
        val labelTitle = (stockTable.getLocalResource("string", "iconography_drawer_text_size")
            ?: error("string/iconography_drawer_text_size is not in resources.arsc")).resourceId
        val iconPages = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == grid.returnType && m.params() == grid.params() &&
                m.instructions().any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == iconTitle } &&
                m.progressionSites(progression).isNotEmpty()
        }
        assertTrue(iconPages.size == 4, "expected 4 icon size pages, found ${iconPages.map { "${it.definingClass}->${it.name}" }}")
        iconPages.forEach { page ->
            val stock = StockMethods.find(page) ?: error("${page.definingClass}->${page.name} is not in the stock APK")
            val stockRanges = stock.ranges(progression).map { it ?: error("${page.definingClass}: a stock range is not built from literals") }
            val stockSites = stock.progressionSites(progression)
            fun siteAfter(title: Int): Int {
                val titles = stock.instructions().withIndex().filter { (_, insn) -> insn.opcode == Opcode.CONST && (insn as NarrowLiteralInstruction).narrowLiteral == title }
                assertTrue(titles.size == 1, "${page.definingClass}: title $title is loaded ${titles.size} times")
                return stockSites.indexOfFirst { it > titles.single().index }
            }
            val iconSite = siteAfter(iconTitle)
            val labelSite = siteAfter(labelTitle)
            assertTrue(iconSite >= 0 && stockRanges[iconSite] == ICON_STOCK, "${page.definingClass}: stock icon size range is ${stockRanges.getOrNull(iconSite)}")
            assertTrue(
                labelSite >= 0 && labelSite != iconSite && stockRanges[labelSite] == LABEL_STOCK,
                "${page.definingClass}: stock label size range is ${stockRanges.getOrNull(labelSite)}",
            )
            assertWidened(page, progression, stockRanges, mapOf(iconSite to ICON_WIDENED, labelSite to LABEL_WIDENED))
        }

        // 5c. The runtime clamp bounds: integer/iconography_size_min/max 60/140 -> 40/200 in every config.
        fun integers(table: TableBlock, name: String) =
            (table.getLocalResource("integer", name) ?: error("integer/$name is not in resources.arsc")).mapNotNull { it?.resValue?.data }
        val patchedTable = table(patchedApk ?: error("no patched APK"))
        for ((name, stockValue, newValue) in listOf(Triple("iconography_size_min", 60, 40), Triple("iconography_size_max", 140, 200))) {
            assertTrue(integers(stockTable, name) == listOf(stockValue), "stock integer/$name is ${integers(stockTable, name)}")
            assertTrue(integers(patchedTable, name) == listOf(newValue), "patched integer/$name is ${integers(patchedTable, name)}")
        }
    }
}
