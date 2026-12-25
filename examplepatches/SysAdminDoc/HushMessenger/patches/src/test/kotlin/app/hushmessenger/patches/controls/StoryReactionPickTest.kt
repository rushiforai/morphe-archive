package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val STATIC = 0x19
internal const val SYNTHETIC_STORY_REACTION_FILL = "$STORY_REACTION_ROW->A04($SESSION$STORY_REACTION_ROW)V"

/** 591's fill cut down, with its 30 registers, so p0 and p1 sit past what a plain invoke reaches: it walks the row's list. */
private val FILL_BODY = """
    move-object/from16 v9, p1
    iget-object v0, v9, $STORY_REACTION_ROW->A0K:LX/Sm6;
    iget-object v0, v0, LX/Sm6;->A00:Ljava/util/List;
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v1
    return-void
""".trimIndent()

private fun fill(body: String = FILL_BODY, flags: Int = STATIC) = fixtureMethod(SYNTHETIC_STORY_REACTION_FILL, body, 30, flags)

internal fun storyReactionPickFixture(method: MutableMethod = fill(), others: List<MutableMethod> = emptyList()): List<MutableClass> =
    listOf(fixtureClass(STORY_REACTION_ROW, listOf(method) + others))

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

/** One replacement in a fixture body, which has to be there exactly once. */
private fun String.swapOnce(old: String, new: String): String {
    assertEquals(1, split(old).size - 1, "\"$old\" in the fixture")
    return replace(old, new)
}

/** The fill hands its session and row to the extension first, and its own body follows untouched. */
private fun assertFillHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.code()
    val call = after[0] as RegisterRangeInstruction
    assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode, label)
    assertEquals(STORY_REACTION_HELPER, (call as ReferenceInstruction).reference.toString(), label)
    val registers = method.implementation!!.registerCount
    assertEquals(registers - 2, call.startRegister, label)
    assertEquals(2, call.registerCount, label)
    assertEquals(before.map { it.opcode }, after.drop(1).map { it.opcode }, label)
}

class StoryReactionPickTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theFillHandsTheSessionAndTheRowToTheExtensionFirstAndGoesInOnce() {
        val method = fill()
        assertEquals(listOf(SYNTHETIC_STORY_REACTION_FILL), findStoryReactionPick(storyReactionPickFixture(method)).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_STORY_REACTION_FILL),
            findControls(storyReactionPickFixture()).getValue(STORY_REACTION_PICK).map { it.hookId() })
        val before = method.code()
        injectControl("story_reaction_pick", mapOf(STORY_REACTION_PICK to listOf(method)))
        assertFillHook(method, before, "first")
        method.injectStoryReactionPick()
        assertFillHook(method, before, "again")
    }

    @Test fun aChangedFillIsNotTakenAndABranchOntoTheStartIsRefusedBeforeAnyEdit() {
        for ((case, fixture) in listOf(
            "the fill became an instance method" to storyReactionPickFixture(fill(flags = 0x1)),
            "the fill stopped walking a list" to storyReactionPickFixture(fill(FILL_BODY.swapOnce(
                "invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;\nmove-result-object v1\n", ""))),
            "a second static fill" to storyReactionPickFixture(others = listOf(fixtureMethod(
                "$STORY_REACTION_ROW->A06($SESSION$STORY_REACTION_ROW)V", FILL_BODY, 30, STATIC))),
        )) assertEquals(emptyList(), findStoryReactionPick(fixture).map { it.hookId() }, case)
        val looping = fill(":top\n" + FILL_BODY.swapOnce("return-void", "if-eqz v1, :top\nreturn-void"))
        val before = looping.code()
        assertFailsWith<PatchException> { injectControl("story_reaction_pick", mapOf(STORY_REACTION_PICK to listOf(looping))) }
        assertEquals(before, looping.code())
    }

    @Tag("native") @Test fun everySupportedBuildHandsTheRowToTheExtensionAtTheFill() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val fills = findStoryReactionPick(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(STORY_REACTION_PICK), fills.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(fills.single())
            val before = method.code()
            injectControl("story_reaction_pick", mapOf(STORY_REACTION_PICK to listOf(method)))
            assertFillHook(method, before, code)
        }
    }
}
