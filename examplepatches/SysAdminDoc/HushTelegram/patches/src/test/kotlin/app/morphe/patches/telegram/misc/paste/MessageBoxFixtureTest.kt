/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.paste

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private val MESSAGE_BOX_HOSTS = KeptClasses<String, ClassDef>()
private const val BOLD_CURSOR = "Lorg/telegram/ui/Components/EditTextBoldCursor;"
private const val FRAME = "Landroid/widget/FrameLayout;"
private const val HTML_TEXT = "Landroid/content/ClipData\$Item;->getHtmlText()Ljava/lang/String;"

private fun ClassDef.inits() = methods.filter { it.origName == "<init>" }
private fun ClassDef.makesAnyOf(types: Set<String>) = inits().any { init ->
    init.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() in types }
}

/** The text editor for messages and captions, everything built on it, and what makes those. */
internal fun messageBoxHosts(build: File): List<ClassDef> = MESSAGE_BOX_HOSTS.hostsOf(build.path) {
    val parents = HashMap<String, String>()
    FixtureDex.forEach(build) { dex -> dex.classes.forEach { cls -> cls.superclass?.let { parents[cls.type] = it } } }
    fun under(base: Set<String>) = parents.filterValues { it in base }.keys
    val boxes = under(setOf(BOLD_CURSOR))
    val frames = parents.values.groupingBy { it }.eachCount().filter { it.value > 1 && parents[it.key] == FRAME }.keys
    val editors = under(boxes)
    val fields = FixtureDex.classes(build, frames).values.filter { it.makesAnyOf(editors) }.map { it.type }.toSet()
    val built = under(fields)
    val makers = FixtureDex.classesWhere(build, { true }) { m ->
        m.origName == "<init>" && m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() in built }
    }
    (FixtureDex.classes(build, boxes + editors + fields + built + setOf(BOLD_CURSOR)).values + makers).distinctBy { it.type }
}

/** The two editors that paste HTML; the message box's own is one level further down. */
internal fun pasteHosts(build: File): List<ClassDef> {
    val have = messageBoxHosts(build).map { it.type }.toSet()
    return FixtureDex.classesWhere(build, { true }) { it.origName == "onTextContextMenuItem" }.filter { it.type !in have }
}

/** Where Telegram makes its text editor, and how the patch tells a caption's field from a name's. */
class MessageBoxFixtureTest {
    private fun Method.code() = controlBody().filter { it.opcode != Opcode.NOP }.map { listOf(it.opcode, it.namedRegisters(), it.controlRef()) }

    private fun context(build: File, without: Set<String> = emptySet()) =
        PatchContexts.of(ExtensionDex.classes() + messageBoxHosts(build).filter { it.type !in without })

    /** EditTextCaption: the editor under Telegram's cursor editor that pastes HTML. */
    private fun editor(build: File) = messageBoxHosts(build).single { cls -> cls.superclass == BOLD_CURSOR &&
        cls.methods.any { m -> m.origName == "onTextContextMenuItem" && m.controlBody().any { it.controlRef() == HTML_TEXT } } }.type

    @Test fun `the editor is handed over once it is built and only the attach menu and the photo viewer hold captions`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.resolveMessageBox(editor(build))
            val before = ImmutableMethod.of(site.made).code()
            assertEquals("$name: the stub answers nothing until it is written", listOf(Opcode.CONST_4, Opcode.RETURN),
                context.kind().controlBody().map { it.opcode })
            site.insert(context)

            val after = site.made.code()
            assertEquals("$name: the stock constructor is whole", before.dropLast(1), after.dropLast(2))
            assertEquals("$name: then the editor goes to the extension",
                listOf(Opcode.INVOKE_STATIC, listOf(site.self), MESSAGE_BOX_MADE), after[after.size - 2])
            assertEquals(before.last(), after.last())

            // The attach menu's class is the one that shows the keyboard for a caption; the caption view is a plain frame.
            val attach = context.tgClassDefByOrNull(site.attachMenu)!!
            assertTrue("$name: ${attach.type}", attach.methods.any { m -> m.parameterTypes.map { it.toString() } == listOf(BOLD_CURSOR, "Z", "I") })
            assertEquals("$name: the caption view", FRAME, context.tgClassDefByOrNull(site.captionView)!!.superclass)
            val captions = site.captions + site.viewer
            assertEquals("$name: two captions in the attach menu, one in the viewer", 3, captions.distinct().size)
            val field = captions.map { context.tgClassDefByOrNull(it)!!.superclass }.distinct().single()
            val others = messageBoxHosts(build).filter { it.superclass == field && it.type !in captions }
            assertEquals("$name: names, gift notes and the share sheet's comment stay out", 3, others.size)
            val asked = context.kind().controlBody().filter { it.opcode == Opcode.INSTANCE_OF }.map { it.controlRef() }
            assertEquals("$name: what the extension asks", listOf("Lorg/telegram/ui/Components/ChatActivityEnterView;", site.viewer) + site.captions, asked)
        }
    }

    @Test fun `a build where captions can't be told apart keeps plain paste and leaves this out`() {
        for (build in Fixtures.declaredBuilds()) {
            val site = context(build).let { it.resolveMessageBox(editor(build)) }
            for (gone in listOf(site.attachMenu, site.captionView)) {
                val context = PatchContexts.of(ExtensionDex.classes() + messageBoxHosts(build).filter { it.type != gone } + pasteHosts(build))
                val warnings = PatchLogCapture.warnings { useNormalPastePatch.execute(context) }
                assertTrue("${build.name}: $warnings", warnings.any { it.contains("Text replacements is left out") })
                assertEquals("${build.name}: the switch isn't offered", false, context.answers("textReplacements"))
                assertEquals("${build.name}: plain paste is", true, context.answers("normalPaste"))
            }
        }
    }

    private fun BytecodePatchContext.kind() = tgMutableClassDefBy(MESSAGE_BOX).methods.single { it.origName == "holderKind" }
    private fun BytecodePatchContext.answers(flag: String) = tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }
        .controlBody().first().let { (it as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 1 }
}
