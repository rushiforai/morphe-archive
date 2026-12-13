package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The stories unit's row builder and its own tile, as 589 names them. */
private const val ST_BUILDER = "LX/2Wf;"
private const val ST_TILE = "LX/28z;"
private const val ST_HOOK_SIZE = 3
private val ST_LISTS = IMMUTABLE_LIST.repeat(5)

/** 589's builder: the own tile first, then the presence source and the five lists. */
internal val SYNTHETIC_STORY_CREATE_TILE = "$ST_BUILDER->A00(${ST_TILE}LX/4ff;$ST_LISTS)$IMMUTABLE_LIST"
/** 588's took one more argument ahead of the tile, so the tile was second of eight. */
private val STORY_TRAY_588 = "$ST_BUILDER->A00(LX/3P3;${ST_TILE}LX/3P0;$ST_LISTS)$IMMUTABLE_LIST"

/** The builder cut down to the anchor it logs and an early return, with [locals] registers before its parameters. */
private fun stBuilder(id: String = SYNTHETIC_STORY_CREATE_TILE, locals: Int = 29, anchor: String = STORY_TRAY_ANCHOR, flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value) =
    fixtureMethod(id, """
        const-string v0, "$anchor"
        const/4 v0, 0x0
        return-object v0
    """.trimIndent(), registers = locals + 1 + stArguments(id), flags = flags)

/** How many arguments [id] takes, none of them wide. */
private fun stArguments(id: String) = Regex("\\[*(?:L[^;]+;|[ZBSCIFD])").findAll(id.substringAfter('(').substringBefore(')')).count()

/** The own tile's class, whose constructor takes the session, the unit's config, your story and your note. */
private fun stTile(constructor: List<String> = OWN_TILE_CONSTRUCTOR, type: String = ST_TILE) = fixtureClass(type, listOf(
    fixtureMethod("$type-><init>(${constructor.joinToString("")})V", "return-void", registers = constructor.size + 1,
        flags = AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value),
))

internal fun storyTrayFixture(): List<MutableClass> = listOf(fixtureClass(ST_BUILDER, listOf(stBuilder())), stTile())

private fun MutableMethod.stCode() = implementation!!.instructions.toList()

private fun Instruction.stReference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.stRange() = (this as RegisterRangeInstruction).let { it.startRegister until it.startRegister + it.registerCount }.toList()

class StoryCreateTileTest {
    private fun hook(method: MutableMethod) = injectControl(STORY_CREATE_TILE, mapOf(STORY_CREATE_TILE to listOf(method)))

    @Test fun theFinderAndItsMirrorTakeTheStockBuilder() {
        assertEquals(setOf(SYNTHETIC_STORY_CREATE_TILE), findStoryCreateTile(storyTrayFixture()).map { it.hookId() }.toSet())
        assertEquals(setOf(SYNTHETIC_STORY_CREATE_TILE), mirroredControls(storyTrayFixture()).getValue(STORY_CREATE_TILE).map { it.hookId() }.toSet())
    }

    /** 589's builder has 37 registers, so `this` is v29 and the own tile, its first argument, is v30. */
    @Test fun theOwnTileGoesThroughTheExtensionAndBackAsItsOwnType() {
        val method = stBuilder()
        val before = method.stCode()
        hook(method)
        val code = method.stCode()
        assertEquals(before.size + ST_HOOK_SIZE, code.size)
        assertEquals(STORY_CREATE_TILE_CALL, code[0].stReference())
        assertEquals(listOf(30), code[0].stRange())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[1].opcode)
        assertEquals(30, (code[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.CHECK_CAST, code[2].opcode)
        assertEquals(30, (code[2] as OneRegisterInstruction).registerA)
        assertEquals(ST_TILE, code[2].stReference())
        assertEquals(before.map { it.opcode }, code.drop(ST_HOOK_SIZE).map { it.opcode })
    }

    /** 588's builder took one more argument ahead of the tile: 41 registers, `this` v32, the tile second, v34. */
    @Test fun the588BuilderStillHooksItsSecondArgument() {
        val method = stBuilder(id = STORY_TRAY_588, locals = 32)
        val classes = listOf(fixtureClass(ST_BUILDER, listOf(method)), stTile())
        assertEquals(listOf(STORY_TRAY_588), findStoryCreateTile(classes).map { it.hookId() })
        assertEquals(listOf(STORY_TRAY_588), mirroredControls(classes).getValue(STORY_CREATE_TILE).map { it.hookId() })
        hook(method)
        val code = method.stCode()
        assertEquals(listOf(34), code[0].stRange())
        assertEquals(ST_TILE, code[2].stReference())
    }

    @Test fun theTileRegisterIsReadFromTheParametersWhateverTheLocals() {
        val method = stBuilder(locals = 3)
        hook(method)
        assertEquals(listOf(4), method.stCode()[0].stRange())
    }

    @Test fun aSecondPassLeavesTheHookAsItIs() {
        val method = stBuilder()
        val size = method.stCode().size
        hook(method)
        method.validateStoryCreateTile()
        hook(method)
        assertEquals(size + ST_HOOK_SIZE, method.stCode().size)
    }

    @Test fun onlyTheStockShapeIsTaken() {
        // A builder that logs something else.
        assertTrue(findStoryCreateTile(listOf(fixtureClass(ST_BUILDER, listOf(stBuilder(anchor = "invalid_user"))), stTile())).isEmpty())
        // Two builders with the shape.
        val second = SYNTHETIC_STORY_CREATE_TILE.replace("->A00(", "->A02(")
        assertTrue(findStoryCreateTile(listOf(fixtureClass(ST_BUILDER, listOf(stBuilder(), stBuilder(id = second))), stTile())).isEmpty())
        // An own-tile argument whose class isn't the own tile.
        assertTrue(findStoryCreateTile(listOf(fixtureClass(ST_BUILDER, listOf(stBuilder())), stTile(OWN_TILE_CONSTRUCTOR.dropLast(1)))).isEmpty())
        assertTrue(findStoryCreateTile(listOf(fixtureClass(ST_BUILDER, listOf(stBuilder())))).isEmpty())
        // Four lists, too few or too many arguments, a list where the tile goes, or a static builder.
        val shorter = "$ST_BUILDER->A00(${ST_TILE}LX/4ff;${IMMUTABLE_LIST.repeat(4)}I)$IMMUTABLE_LIST"
        val noTile = "$ST_BUILDER->A00(LX/4ff;$ST_LISTS)$IMMUTABLE_LIST"
        val nine = "$ST_BUILDER->A00(LX/3P2;LX/3P3;${ST_TILE}LX/3P0;$ST_LISTS)$IMMUTABLE_LIST"
        val listTile = "$ST_BUILDER->A00(${IMMUTABLE_LIST}LX/4ff;$ST_LISTS)$IMMUTABLE_LIST"
        for (id in listOf(shorter, noTile, nine, listTile)) {
            assertEquals(null, stBuilder(id = id).storyCreateTileRegister(), id)
            assertFailsWith<PatchException> { stBuilder(id = id).validateStoryCreateTile() }
        }
        assertEquals(null, stBuilder(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value).storyCreateTileRegister())
    }

    /** move-result-object and check-cast can't reach past v255. */
    @Test fun aTileRegisterPastTheEightBitRangeIsRefused() {
        val method = stBuilder(locals = 255)
        assertEquals(256, method.storyCreateTileRegister())
        assertFailsWith<PatchException> { method.validateStoryCreateTile() }
    }
}
