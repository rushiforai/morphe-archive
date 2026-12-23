package app.morphe.patches.tumblr.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.timeline.COMPOSED_POST
import app.morphe.patches.tumblr.timeline.POST
import app.morphe.patches.tumblr.timeline.TIMELINE_CARD
import app.morphe.patches.tumblr.timeline.TIMELINE_FRAGMENT
import app.morphe.patches.tumblr.timeline.photoBridgePatch
import app.morphe.patches.tumblr.timeline.postIdBridgePatch
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Download all photos in each declared build: the long press, both menus and the block post's post. */
@Category(FixtureTests::class)
class DownloadAllPhotosFixtureTest {
    @Test
    fun `each declared build hands over the pressed photo's post and lets both menus offer them all`() {
        for (build in Fixtures.declaredBuilds()) {
            val screen = FixtureDex.classes(build, setOf(TIMELINE_FRAGMENT, TIMELINE_CARD, COMPOSED_POST))
            val pressed = screen.getValue(TIMELINE_FRAGMENT).methods.single { "Timeline: image long clicked" in it.strings() }
            val made = pressed.instructionList().filter { it.opcode == Opcode.NEW_INSTANCE }
                .map { ((it as ReferenceInstruction).reference as TypeReference).type }.toSet()
            val menu = pressed.instructionList().mapNotNull { it.methodRef() }.filter { it.name == "onLongClick" }
                .map { it.definingClass }.distinct().single()
            val around = FixtureDex.classes(build, made + menu)
            val pageMenu = around.values.single { it.superclass == menu }.type
            val context = PatchContexts.of(ExtensionDex.classes() + screen.values + around.values)

            downloadAllPhotosPatch.execute(context)

            val press = context.mutableClassDefBy(TIMELINE_FRAGMENT).methods
                .single { it.name == pressed.name && it.parameterTypes == pressed.parameterTypes }
            val body = press.instructionList()
            val photo = press.implementation!!.registerCount - 2
            assertEquals("${build.name}: the photo and its card's post, before anything else",
                listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC), body.take(3).map { it.opcode })
            assertEquals(TIMELINE_CARD, body[0].methodRef()!!.definingClass)
            assertEquals("${build.name}: the card is the second parameter", listOf(photo + 1), body[0].namedRegisters())
            assertEquals(PHOTO_PRESS_HOOK, body[2].methodRef().toString())
            assertEquals(listOf(photo) + body[1].namedRegisters(), body[2].namedRegisters())
            assertEquals("${build.name}: Tumblr's own press", pressed.opcodes(), press.opcodes().drop(3))

            for ((type, list) in listOf(menu, pageMenu).zip(PHOTO_MENU_LISTS)) {
                val methods = context.mutableClassDefBy(type).methods
                val choices = methods.single { method -> method.calls(PHOTO_CHOICES_HOOK) == 1 }
                assertTrue("${build.name}: $type shows $list", choices.instructionList().any { it.fieldRef()?.name == list })
                val steps = choices.instructionList()
                val at = steps.indexOfFirst { it.methodRef()?.toString() == PHOTO_CHOICES_HOOK }
                val kept = steps[at - 1].namedRegisters()
                assertEquals("${build.name}: $list is changed the moment it's read", "getStringArray", steps[at - 2].methodRef()!!.name)
                assertEquals("${build.name}: with the menu's arguments",
                    kept + (choices.implementation!!.registerCount - 1), steps[at].namedRegisters())
                assertEquals("${build.name}: the new list takes the old one's place", kept, steps[at + 1].namedRegisters())

                val picked = methods.single { it.calls(PHOTO_PICKED_HOOK) == 1 }
                val tapped = picked.instructionList()
                assertEquals("${build.name}: a tapped choice is offered first",
                    listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), tapped.take(4).map { it.opcode })
                val last = picked.implementation!!.registerCount - 1
                assertEquals("${build.name}: the choice and the arguments", listOf(last - 2, last), tapped[0].namedRegisters())
            }

            val post = context.mutableClassDefBy(COMPOSED_POST)
            assertTrue(HUSH_BLOCK_POST in post.interfaces)
            val bridge = post.methods.single { it.name == "hushBlockPost" }.instructionList()
            assertEquals("${build.name}: the block post's own post", POST, bridge.first().methodRef()!!.returnType)
        }
        assertTrue(downloadAllPhotosPatch.dependencies.containsAll(listOf(postIdBridgePatch, photoBridgePatch)))
    }

    private fun Method.opcodes() = instructionList().map { it.opcode }
    private fun Method.calls(hook: String) = instructionList().count { it.methodRef()?.toString() == hook }
}
