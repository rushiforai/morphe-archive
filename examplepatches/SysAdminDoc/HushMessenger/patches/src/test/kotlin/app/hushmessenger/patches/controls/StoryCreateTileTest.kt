package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The stories unit's row builder and its own tile, as 589 names them. */
private const val ST_BUILDER = "LX/2Wf;"
private const val ST_TILE = "LX/28z;"
/** The own tile's call and cast, the extension's answer and its jump, the empty list into five lists and null into one. */
private const val ST_HOOK_SIZE = 15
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
        assertEquals(setOf(SYNTHETIC_STORY_CREATE_TILE), findControls(storyTrayFixture()).getValue(STORY_CREATE_TILE).map { it.hookId() }.toSet())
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

    /**
     * #224: with Only your own story and note on, the five lists (v32 to v36 in 589) take Guava's empty list and the
     * reels tile between them and the own tile (v31) takes null; off, the jump lands on the builder's own first line.
     */
    @Test fun everyoneElsesTilesGoOnlyWhileTheExtensionSaysSo() {
        val method = stBuilder()
        hook(method)
        val code = method.stCode()
        assertEquals(STORY_OTHERS_CALL, code[3].stReference())
        assertEquals(Opcode.MOVE_RESULT, code[4].opcode)
        assertEquals(0, (code[4] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, code[5].opcode)
        assertEquals(0, (code[5] as OneRegisterInstruction).registerA)
        assertEquals(ST_HOOK_SIZE, (code[5] as BuilderOffsetInstruction).target.location.index)
        assertEquals(EMPTY_IMMUTABLE_LIST, code[6].stReference())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[7].opcode)
        assertEquals(0, (code[7] as OneRegisterInstruction).registerA)
        assertEquals(listOf(32, 33, 34, 35, 36), code.subList(8, 13).map { (it as TwoRegisterInstruction).registerA })
        assertTrue(code.subList(8, 13).all { it.opcode == Opcode.MOVE_OBJECT_FROM16 && (it as TwoRegisterInstruction).registerB == 0 })
        assertEquals(Opcode.CONST_4, code[13].opcode)
        assertEquals(0, (code[13] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.MOVE_OBJECT_FROM16, code[14].opcode)
        assertEquals(31, (code[14] as TwoRegisterInstruction).registerA)
        assertEquals(0, (code[14] as TwoRegisterInstruction).registerB)
    }

    /** 588's builder took one more argument ahead of the tile: 41 registers, `this` v32, the tile second, v34. */
    @Test fun the588BuilderStillHooksItsSecondArgument() {
        val method = stBuilder(id = STORY_TRAY_588, locals = 32)
        val classes = listOf(fixtureClass(ST_BUILDER, listOf(method)), stTile())
        assertEquals(listOf(STORY_TRAY_588), findStoryCreateTile(classes).map { it.hookId() })
        assertEquals(listOf(STORY_TRAY_588), findControls(classes).getValue(STORY_CREATE_TILE).map { it.hookId() })
        hook(method)
        val code = method.stCode()
        assertEquals(listOf(34), code[0].stRange())
        assertEquals(ST_TILE, code[2].stReference())
        assertEquals(listOf(36, 37, 38, 39, 40), code.subList(8, 13).map { (it as TwoRegisterInstruction).registerA })
        assertEquals(35, (code[14] as TwoRegisterInstruction).registerA)
    }

    /** Only your own story and note has no hook of its own: selecting it alone hooks the builder the same way. */
    @Test fun onlyYourOwnRidesTheCreateStoryHook() {
        assertEquals(setOf(STORY_CREATE_TILE), controlHooks.getValue("story_others"))
        val method = stBuilder()
        val before = method.stCode().size
        injectControl("story_others", mapOf(STORY_CREATE_TILE to listOf(method)))
        assertEquals(before + ST_HOOK_SIZE, method.stCode().size)
        hook(method)
        assertEquals(before + ST_HOOK_SIZE, method.stCode().size)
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

    /** move-result-object, check-cast and move-object/from16 can't reach past v255, and the last list sits six past the tile. */
    @Test fun aTileRegisterPastTheEightBitRangeIsRefused() {
        val method = stBuilder(locals = 255)
        assertEquals(256, method.storyCreateTileRegister())
        assertFailsWith<PatchException> { method.validateStoryCreateTile() }
        assertFailsWith<PatchException> { stBuilder(locals = 249).validateStoryCreateTile() }
        stBuilder(locals = 248).validateStoryCreateTile()
    }

    /** The extension's answer goes in v0, so a builder with no local before `this` is refused. */
    @Test fun aBuilderWithNoLocalIsRefused() {
        assertFailsWith<PatchException> { stBuilder(locals = 0).validateStoryCreateTile() }
        stBuilder(locals = 1).validateStoryCreateTile()
    }
}
