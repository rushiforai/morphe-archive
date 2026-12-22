package app.morphe.patches.pinedrama.interaction.captions

import app.morphe.Fixtures
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Where Subtitle tools meets PineDrama's caption renderer, held to every PineDrama build the
 * bundle declares: the renderer the caption assem builds, the FrameLayout the bridge reads, the
 * one setTextLayout call the layout hook sits on, and returns where this, the id, the state and
 * the line are still in p0 to p3.
 */
class SubtitleToolsAnchorsTest {
    @Test
    fun `the caption renderer, its layout call and its returns resolve on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = HashMap<String, ClassDef>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
            }
            val version = Fixtures.versionOf(apk)

            val views = classes.values.flatMap { classDef ->
                classDef.methods.filter { CaptionViewFingerprint.takes(it, classDef) }
            }
            assertEquals("$version: the caption assem's onViewCreated", 1, views.size)
            val constructor = captionRendererConstructor(views.single())
            val renderer = classes[constructor.definingClass]
            assertNotNull("$version: ${constructor.definingClass} is in the dex", renderer)
            captionRoot(renderer!!)
            val render = captionRender(renderer, renderer.methods)

            val state = classes[render.parameterTypes[1].toString()]
            assertTrue("$version: ${render.parameterTypes[1]} is the caption state, with an EXPANDED value",
                state != null && state.fields.any { it.name == "EXPANDED" })

            val (index, register) = captionLayoutSite(render)
            val call = render.implementation!!.instructions.toList()[index]
            assertEquals("$version: the layout hook sits on setTextLayout",
                "setTextLayout", call.getReference<MethodReference>()?.name)
            assertTrue("$version: the layout is in a register", register >= 0)

            // Throws when the render writes any of the four registers the return hook reads.
            val returns = captionReturns(render)
            assertTrue("$version: the render returns", returns.isNotEmpty())
            returns.forEach {
                assertEquals("$version: index $it", Opcode.RETURN_VOID, render.implementation!!.instructions.toList()[it].opcode)
            }
        }
    }

    @Test
    fun `the patch hands both hooks, the bridge and its status flag to the extension`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/captions/SubtitleToolsPatch.kt").readText()
        listOf(
            "CaptionTools;->onCaption(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V",
            "CaptionStyle;->layout(Landroid/text/Layout;)Landroid/text/Layout;",
            "it.name == \"rootOf\"",
            "SettingsStatus;->enableSubtitleTools()V",
        ).forEach { call -> assertTrue("SubtitleToolsPatch.kt names $call", call in source) }
    }
}
