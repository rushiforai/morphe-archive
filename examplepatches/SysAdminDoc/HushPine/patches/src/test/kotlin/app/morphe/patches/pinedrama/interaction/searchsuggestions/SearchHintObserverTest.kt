package app.morphe.patches.pinedrama.interaction.searchsuggestions

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchHintObserverTest {
    /**
     * The observers that put the trending word in the search box are one for the shared search page
     * and one for the drama search page, each with a local beyond its parameters for the guard's
     * own answer.
     */
    @Test
    fun `both search hint observers stay on every declared build`() = Fixtures.forEachDeclared { apk ->
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val observers = container.dexEntryNames.asSequence()
            .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
            .flatMap { it.methods.asSequence() }
            .filter(::isSearchHintObserver).toList()
        assertEquals("search hint observers ${observers.map { "${it.definingClass}->${it.name}" }}", 2, observers.size)
        observers.forEach { observer ->
            val parameterRegisters = observer.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
                if (AccessFlags.STATIC.isSet(observer.accessFlags)) 0 else 1
            assertTrue("${observer.definingClass}->${observer.name} has no local for the guard",
                observer.implementation!!.registerCount - parameterRegisters >= 1)
        }
    }

    /**
     * The method that puts a word in the search box and the one that answers PineDrama's own
     * placeholder are each one method in the search fragment, and the hint they share can be built
     * from the placeholder alone, which is what the patch hands the box instead.
     */
    @Test
    fun `the search box hint applier and its default stay one method each on every declared build`() =
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }.toList()
            val methods = classes.flatMap { it.methods }
            val appliers = methods.filter(::isSearchHintApplier)
            assertEquals("search hint appliers ${appliers.map { it.name }}", 1, appliers.size)
            val defaults = methods.filter(::isDefaultSearchHint)
            assertEquals("default search hints ${defaults.map { it.name }}", 1, defaults.size)
            val applier = appliers.single()
            assertTrue("${applier.name} has fewer than two locals for the swap",
                applier.implementation!!.registerCount - 2 >= 2)
            val hintModel = applier.parameterTypes.single().toString()
            assertTrue("$hintModel has no one-word constructor", classes.single { it.type == hintModel }.methods.any {
                it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            })
        }

    /**
     * The drama search page's board loader is one method, and with the guard it asks the switch
     * first and returns before building the board, while a no lands on the host's own first
     * instruction.
     */
    @Test
    fun `the drama search board loader stays one method and returns first while hidden`() =
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val loaders = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .flatMap { classDef -> classDef.methods.asSequence().filter { isDramaSearchBoardLoader(it, classDef) } }
                .toList()
            assertEquals("drama search board loaders ${loaders.map { "${it.definingClass}->${it.name}" }}", 1, loaders.size)
            val loader = MutableMethod(loaders.single())
            val stockFirst = loader.implementation!!.instructions.first().opcode
            loader.guardDramaSearchBoard()
            val instructions = loader.implementation!!.instructions.toList()
            val ask = instructions[0].getReference<MethodReference>()
            assertEquals("shouldHide", ask?.name)
            assertEquals("Lapp/morphe/extension/pinedrama/search/SearchSuggestions;", ask?.definingClass)
            assertEquals(Opcode.MOVE_RESULT, instructions[1].opcode)
            assertEquals(Opcode.IF_EQZ, instructions[2].opcode)
            assertEquals(Opcode.RETURN_VOID, instructions[3].opcode)
            val through = (instructions[2] as BuilderOffsetInstruction).target.location.index
            assertEquals(Opcode.NOP, instructions[through].opcode)
            assertEquals(stockFirst, instructions[through + 1].opcode)
        }
}
