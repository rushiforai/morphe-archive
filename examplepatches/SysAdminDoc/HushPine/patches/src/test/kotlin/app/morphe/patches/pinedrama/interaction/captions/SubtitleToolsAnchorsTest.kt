package app.morphe.patches.pinedrama.interaction.captions

import app.morphe.Fixtures
import app.morphe.patcher.patch.PatchException
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction32x
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Where Subtitle tools meets PineDrama's caption renderer, held to every PineDrama build the
 * bundle declares: the renderer the caption assem builds, the FrameLayout the bridge reads, the
 * one setTextLayout call the layout hook sits on, returns where this, the id, the state and the
 * line are still in p0 to p3, and the one method that starts and ends clear display on a video.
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
            val transitions = classes.values.flatMap { classDef ->
                classDef.methods.filter { ClearTransitionFingerprint.takes(it, classDef) }
            }
            assertEquals("$version: the clear display transition", 1, transitions.size)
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

            // A drama's own captions, which have a text view class to themselves.
            val places = classes.values.flatMap { classDef ->
                classDef.methods.filter { DramaCaptionPlaceFingerprint.takes(it, classDef) }.map { classDef to it }
            }
            assertEquals("$version: where a drama's caption is placed", 1, places.size)
            val (dramaView, place) = places.single()
            val drama = dramaCaptionSites(dramaView, dramaView.methods, place)
            val move = place.implementation!!.instructions.toList()[drama.placeIndex]
            assertEquals("$version: the place hook sits on setTranslationY",
                "setTranslationY", move.getReference<MethodReference>()?.name)
            // The hook reads the view at the style's return, so nothing before it may write over it.
            val style = drama.style.implementation!!
            val self = style.registerCount - 2
            assertTrue("$version: the caption view is still in p0 when its style ends", style.instructions.none {
                it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == self
            })
            // A build that puts something else in p0 is refused, not hooked with the wrong view.
            val restyled = dramaView.methods.map { if (it == drama.style) writingOver(it, self) else it }
            assertTrue("$version: a style that reuses p0", "no longer has the caption view" in
                assertThrows(PatchException::class.java) { dramaCaptionSites(dramaView, restyled, place) }.message!!)
            val replaced = writingOver(place, place.implementation!!.registerCount - 1)
            assertTrue("$version: a placing that reuses p0", "puts something else where" in
                assertThrows(PatchException::class.java) { dramaCaptionSites(dramaView, dramaView.methods, replaced) }.message!!)
            // Caption outline (#19) writes the view's own outline fields, which its onDraw reads.
            val draw = dramaView.methods.single {
                it.name == "onDraw" && it.parameterTypes.map(Any::toString) == listOf("Landroid/graphics/Canvas;")
            }
            val outline = dramaOutlineFields(dramaView, draw)
            assertEquals("$version: the outline fields' types",
                listOf("Z", "I", "F"), listOf(outline.on.type, outline.color.type, outline.width.type))
            assertEquals("$version: three different fields", 3, setOf(outline.on.name, outline.color.name, outline.width.name).size)
            // Nothing but PineDrama's style writes the switch, so the one the bridge sets after it stays.
            val switchWriters = classes.values.flatMap { classDef ->
                classDef.methods.filter { method ->
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.IPUT_BOOLEAN && it.getReference<FieldReference>() == outline.on
                    } == true
                }
            }
            assertEquals("$version: what writes the outline switch", listOf(drama.style.name), switchWriters.map { it.name })
            assertEquals("$version: the style is in the view's own class", dramaView.type, switchWriters.single().definingClass)
            assertEquals("$version: only the drama caption class styles itself this way", 1, classes.values.count { classDef ->
                classDef.superclass == "Landroid/widget/TextView;" && classDef.methods.any { method ->
                    method.parameterTypes.map(Any::toString) == drama.style.parameterTypes.map(Any::toString) && method.returnType == "V"
                }
            })
        }
    }

    /** [method] with a write into [register] in front of everything else it does. */
    private fun writingOver(method: Method, register: Int) = ImmutableMethod(
        method.definingClass, method.name, method.parameters, method.returnType, method.accessFlags,
        method.annotations, method.hiddenApiRestrictions,
        method.implementation!!.let { body ->
            ImmutableMethodImplementation(body.registerCount,
                listOf(ImmutableInstruction32x(Opcode.MOVE_OBJECT_16, register, register)) + body.instructions,
                null, null)
        },
    )

    @Test
    fun `the patch hands its hooks, the bridge and its status flag to the extension`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/captions/SubtitleToolsPatch.kt").readText()
        listOf(
            "CaptionTools;->onCaption(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V",
            "CaptionStyle;->layout(Landroid/text/Layout;)Landroid/text/Layout;",
            "CaptionTools;->onClear(Ljava/lang/Object;Z)V",
            "DramaCaption;->onStyle(Landroid/widget/TextView;)V",
            "DramaCaption;->onText(Landroid/widget/TextView;Ljava/lang/CharSequence;)V",
            "DramaCaption;->place(Landroid/widget/TextView;F)F",
            "it.name == \"rootOf\"",
            "it.name == \"outline\"",
            "SettingsStatus;->enableSubtitleTools()V",
        ).forEach { call -> assertTrue("SubtitleToolsPatch.kt names $call", call in source) }
    }
}
