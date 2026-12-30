import app.template.patches.flashscore.misc.theme.AMOLED_BLACK
import app.template.patches.flashscore.misc.theme.FLASHSCORE_COLOUR_BLIND
import app.template.patches.flashscore.misc.theme.FLASHSCORE_RATING_CONFIG
import app.template.patches.flashscore.misc.theme.FLASHSCORE_RATING_SCALE
import app.template.patches.flashscore.misc.theme.RATING_SCALE_INIT_PARAMETERS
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.w3c.dom.Element

internal fun FlashscoreRun.assertSystemFont() {
    // Use system font: ResourcesCompat.getFont(int, Context) asks SystemFonts first and returns its
    // typeface when it has one; the app's own font families (and their weights) are untouched.
    val getFonts = classes.flatMap { it.methods }.filter { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Landroid/graphics/Typeface;" &&
            m.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/content/Context;") &&
            m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isRestricted"
            } == true
    }
    assertTrue(getFonts.size == 1, "ResourcesCompat.getFont candidates: ${getFonts.map { "${it.definingClass}->${it.name}" }}")
    val fontInsns = getFonts.single().instructions()
    val lookup = (fontInsns[0] as? ReferenceInstruction)?.reference as? MethodReference
    assertTrue(
        fontInsns[0].opcode == Opcode.INVOKE_STATIC &&
            lookup?.definingClass == "Lapp/template/extension/flashscore/SystemFonts;" && lookup.name == "typeface" &&
            fontInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && fontInsns[2].opcode == Opcode.IF_EQZ &&
            fontInsns[3].opcode == Opcode.RETURN_OBJECT,
        "ResourcesCompat.getFont does not ask SystemFonts first: ${fontInsns.take(4).map { it.opcode }}",
    )
    assertTrue(classes.any { it.type == "Lapp/template/extension/flashscore/SystemFonts;" }, "SystemFonts is not merged")

    // Use system font (#128): the app's Bold-text override (the static (Activity)V that reads
    // Configuration.fontWeightAdjustment and writes 1 back) returns at once, and it was the only
    // method in the stock APK that writes the field; nothing writes it any more.
    fun Method.writesFontWeightAdjustment() = instructions().any {
        it.opcode == Opcode.IPUT && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
            f.definingClass == "Landroid/content/res/Configuration;" && f.name == "fontWeightAdjustment"
        }
    }
    val stockWriters = original.values.flatMap { it.methods }.filter { it.implementation != null && it.writesFontWeightAdjustment() }
    assertEquals(1, stockWriters.size, "stock fontWeightAdjustment writers: ${stockWriters.map { "${it.definingClass}->${it.name}" }}")
    val stockWriter = stockWriters.single()
    assertTrue(
        AccessFlags.STATIC.isSet(stockWriter.accessFlags) && stockWriter.returnType == "V" && stockWriter.parameterTypes.size == 1,
        "the fontWeightAdjustment writer is no longer a static one-parameter void method",
    )
    val patchedWriter = classes.single { it.type == stockWriter.definingClass }
        .methods.single { it.name == stockWriter.name && it.params() == stockWriter.params() }
    assertReturnsEarlyVoid(patchedWriter, label = "fontWeightAdjustment override ${stockWriter.definingClass}->${stockWriter.name}", diagnostics)
    val leftWriters = classes.flatMap { it.methods }.filter { it.implementation != null && it.writesFontWeightAdjustment() }
    assertTrue(
        leftWriters.all { it.definingClass == stockWriter.definingClass && it.name == stockWriter.name },
        "other methods write fontWeightAdjustment: ${leftWriters.map { "${it.definingClass}->${it.name}" }}",
    )

    // Use system font (styles): the decoded text appearances and layouts no longer name the
    // custom families, and the weight mapping uses the system families.
    val styles = workDir.walkTopDown()
        .singleOrNull { it.name == "styles.xml" && it.parentFile.name == "values" }
        ?: error("res/values/styles.xml was not decoded under $workDir")
    val stylesDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(styles)
    val fontItems = stylesDoc.getElementsByTagName("item").let { items ->
        (0 until items.length).map { items.item(it) as Element }
    }.filter { it.getAttribute("name") in setOf("android:fontFamily", "fontFamily") }
    assertTrue(fontItems.isNotEmpty(), "styles.xml has no fontFamily items")
    val customLeft = fontItems.filter { it.textContent.trim().startsWith("@font/") }
    assertTrue(customLeft.isEmpty(), "${customLeft.size} text appearances still name a custom font")
    assertTrue(
        fontItems.map { it.textContent.trim() }.any { it.startsWith("sans-serif") },
        "styles.xml fontFamily items are not system families: ${fontItems.map { it.textContent.trim() }.distinct()}",
    )
    val layoutFonts = workDir.walkTopDown()
        .filter { it.parentFile?.name == "layout" && it.extension == "xml" }
        .flatMap { file ->
            val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                .getElementsByTagName("*")
            (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.flatMap { element ->
                val attributes = element.attributes
                (0 until attributes.length).map { attributes.item(it) }.filter { it.nodeName.endsWith("fontFamily") }
            }
        }
        .map { it.nodeValue }
    assertTrue(layoutFonts.none { it.startsWith("@font/") }, "layouts still name a custom font: $layoutFonts")
    // The three layouts that set a custom family inline were decoded and now use system families
    // (the v2.3.0-dev.1 check passed vacuously because no layout was decoded).
    for (name in listOf("duel_detail_header_with_tabs.xml", "fragment_event_participant_page_squad_row.xml", "tooltip_with_tip.xml")) {
        val file = workDir.walkTopDown().singleOrNull { it.name == name && it.parentFile?.name == "layout" }
            ?: error("$name was not decoded under $workDir")
        val fonts = Regex("""fontFamily="([^"]+)"""").findAll(file.readText()).map { it.groupValues[1] }.toList()
        assertTrue(fonts.isNotEmpty() && fonts.all { it.startsWith("sans-serif") }, "$name font families: $fonts")
    }
}

internal fun FlashscoreRun.assertAmoledBlack() {
    // AMOLED black (2026-11-14): the night entries of the decoded values-night/colors.xml are
    // pure black (build-time only, a read-only row in Patch settings); the elevated fills and
    // the borders keep their stock values. The light values are compared with aapt2 (CLI check).
    assertTrue(AMOLED_BLACK.buildTimeOnly, "flashscore.amoled_black must be a build-time-only row")

    for (name in listOf(
        "background_primary", "background_dualTone", "background_secondary", "background_dialog",
        "background_highlight", "background_input", "background_base", "navigationHeader_primary",
        "modalContent_primary", "tab_bg", "event_info_background_non_live",
    )) {
        assertEquals("#000000", nightValues[name], "AMOLED black: $name")
    }
    assertEquals("#213d46", nightValues["background_baseAlt"], "background_baseAlt stays elevated")
    // Borders, dividers and tints that follow the recolored colors keep their stock shade at night.
    assertEquals("#0f2d37", nightValues["participant_logo_border"], "participant_logo_border")
    assertEquals("#001e28", nightValues["fs_support_1"], "fs_support_1")
    // The launch screen follows the black theme at night (2026-12-19).
    assertEquals("#000000", nightValues["splash_screen_background"], "splash_screen_background")
}

internal fun FlashscoreRun.assertColourBlindPalette() {
    // Colour-blind palette (2026-12-13): every listed token of the decoded values/colors.xml carries its
    // replacement (the patch itself checks the stock values first); the "no rating" grey, live red and
    // status_win keep their stock values, and none of the tokens gained a night value.
    val dayColors = workDir.walkTopDown().singleOrNull { it.name == "colors.xml" && it.parentFile.name == "values" }
        ?: error("res/values/colors.xml was not decoded under $workDir")
    val dayDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(dayColors)
    val dayValues = dayDoc.getElementsByTagName("color").let { nodes ->
        (0 until nodes.length).associate { index ->
            val node = nodes.item(index) as Element
            node.getAttribute("name") to node.textContent.trim().lowercase()
        }
    }
    for ((name, values) in FLASHSCORE_COLOUR_BLIND) {
        assertNotEquals(values.first, values.second, "Colour-blind palette: $name must change")
        assertEquals(values.second, dayValues[name], "Colour-blind palette: $name")
        assertFalse(name in nightValues, "Colour-blind palette: $name must not have a night value")
    }
    assertEquals("#ff555e61", dayValues["rating_nan"], "rating_nan stays grey")
    assertEquals("#ffe80040", dayValues["background_live"], "live red is untouched")
    assertEquals("#ff0e9c35", dayValues["status_win"], "status_win is untouched")
    // The Compose screens' rating scale: its constructor passes the best colour (p1) and the threshold map (p3)
    // through the extension before the stock body, which is otherwise unchanged.
    fun Method.texts() = instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    fun List<ClassDef>.scaleInit(): Method {
        val scale = single { c -> c.methods.any { m -> m.name == "<clinit>" && "555E61" in m.texts() && FLASHSCORE_RATING_CONFIG.keys.all { it in m.texts() } } }
        return scale.methods.single { it.name == "<init>" && it.parameterTypes.map(Any::toString) == RATING_SCALE_INIT_PARAMETERS }
    }
    val stockInit = original.values.toList().scaleInit()
    val init = classes.scaleInit()
    val stockInitInsns = stockInit.instructions()
    val initInsns = init.instructions()
    assertEquals(stockInitInsns.size + 4, initInsns.size, "rating scale constructor gains 4 instructions")
    assertEquals(stockInit.implementation!!.registerCount, init.implementation!!.registerCount, "rating scale register count")
    val firstParam = init.implementation!!.registerCount - 4 // p0 = this, p1..p3
    listOf("colour" to firstParam + 1, "scale" to firstParam + 3).forEachIndexed { k, (helper, register) ->
        val call = initInsns[2 * k]
        assertEquals(Opcode.INVOKE_STATIC, call.opcode, "rating scale hook $k")
        val ref = (call as ReferenceInstruction).reference as MethodReference
        assertEquals(FLASHSCORE_RATING_SCALE, ref.definingClass, "rating scale hook $k class")
        assertEquals(helper, ref.name, "rating scale hook $k method")
        assertEquals(register, (call as FiveRegisterInstruction).registerC, "rating scale hook $k argument")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, initInsns[2 * k + 1].opcode, "rating scale hook $k result")
        assertEquals(register, (initInsns[2 * k + 1] as OneRegisterInstruction).registerA, "rating scale hook $k result register")
    }
    stockInitInsns.forEachIndexed { k, insn -> assertEquals(insn.opcode, initInsns[k + 4].opcode, "rating scale stock instruction $k") }
    // The extension's table is the patch's table (D8 may reorder the array stores, pairs stay adjacent).
    val table = classes.single { it.type == FLASHSCORE_RATING_SCALE }.methods.single { it.name == "<clinit>" }.texts()
    assertEquals(FLASHSCORE_RATING_CONFIG, table.chunked(2).associate { (stock, colour) -> stock to colour }, "RatingScale.TABLE matches the patch")
}

internal fun FlashscoreRun.assertEdgeToEdge() {
    // Force edge-to-edge: every navigation-bar colour write is preceded by a zero constant in
    // the register the call passes, so the bar is transparent (the status bar is untouched).
    fun Instruction.navigationColour() = (this as? ReferenceInstruction)?.reference.let { reference ->
        val ref = reference as? MethodReference
        ref?.definingClass == "Landroid/view/Window;" && ref.name == "setNavigationBarColor"
    }
    var edgeSites = 0
    for (cls in classes) {
        for (method in cls.methods) {
            if (method.implementation == null) continue
            val insns = method.instructions()
            insns.forEachIndexed { index, insn ->
                if (!insn.navigationColour()) return@forEachIndexed
                val colour = (insn as FiveRegisterInstruction).registerD
                val previous = insns.getOrNull(index - 1)
                assertTrue(
                    previous is NarrowLiteralInstruction && previous.opcode == Opcode.CONST_16 &&
                        previous.narrowLiteral == 0 && (previous as OneRegisterInstruction).registerA == colour,
                    "${cls.type}->${method.name}: the navigation bar colour is not forced transparent",
                )
                assertTrue(
                    insns.indices.none { insns[it] is OffsetInstruction && insns.branchTarget(it) === insn },
                    "${cls.type}->${method.name}: a jump skips the transparent colour",
                )
                edgeSites++
            }
        }
    }
    assertTrue(edgeSites > 0, "no navigation-bar colour write was patched")
    // Android 15+: the content view gets the navigation-bar strip right after its lookup.
    val eventList = classes.single { it.type == "Leu/livesport/LiveSport_cz/EventListActivity;" }
        .methods.single { it.name == "onCreate" && it.parameterTypes.size == 1 }.instructions()
    val contentAt = eventList.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x01020002 }
    val strip = eventList.getOrNull(contentAt + 3)
    assertTrue(
        strip?.opcode == Opcode.INVOKE_STATIC_RANGE &&
            ((strip as ReferenceInstruction).reference as MethodReference).let {
                it.definingClass == "Lapp/template/extension/flashscore/NavigationBarStrip;" && it.name == "install"
            } &&
            (strip as RegisterRangeInstruction).startRegister == (eventList[contentAt + 2] as OneRegisterInstruction).registerA,
        "EventListActivity.onCreate does not install the navigation-bar strip on the content view",
    )
}
