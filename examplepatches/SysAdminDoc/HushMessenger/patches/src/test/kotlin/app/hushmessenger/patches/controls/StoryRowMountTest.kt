package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag

private const val SRM_BASE = "Lcom/facebook/litho/BaseMountingView;"
private const val SRM_LITHO = "Lcom/facebook/litho/LithoView;"

internal const val SYNTHETIC_STORY_ROW_MOUNT = "$SRM_BASE->A0x()Z"
internal const val SYNTHETIC_LITHO_VIEW_MOUNT = "$SRM_LITHO->A18(LX/1zg;Z)V"
private const val SRM_ELSEWHERE = "LX/OtherView;->A00()Z"

/** BaseMountingView.A0x as 591 has it: a new Rect, the read on this, its answer returned. */
private fun baseBody(owner: String = "Landroid/view/View;") = """
    new-instance v1, Landroid/graphics/Rect;
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V
    invoke-virtual {p0, v1}, $owner->getLocalVisibleRect(Landroid/graphics/Rect;)Z
    move-result v0
    return v0
""".trimIndent()

/** LithoView.A18: the read on a field's Rect, then a branch on the answer. */
private val lithoBody = """
    iget-object v1, p0, $SRM_BASE->A0N:Landroid/graphics/Rect;
    invoke-virtual {p0, v1}, Landroid/view/View;->getLocalVisibleRect(Landroid/graphics/Rect;)Z
    move-result v0
    if-eqz v0, :gone
    return-void
    :gone
    return-void
""".trimIndent()

private fun srmMethod(id: String, body: String) = fixtureMethod(id, body, registers = 6, flags = AccessFlags.PUBLIC.value)

internal fun storyRowMountFixture(base: String = baseBody()): List<MutableClass> = listOf(
    fixtureClass(SRM_BASE, listOf(srmMethod(SYNTHETIC_STORY_ROW_MOUNT, base))),
    fixtureClass(SRM_LITHO, listOf(srmMethod(SYNTHETIC_LITHO_VIEW_MOUNT, lithoBody))),
    fixtureClass("LX/OtherView;", listOf(srmMethod(SRM_ELSEWHERE, baseBody()))),
)

private fun MutableMethod.srmCode() = implementation!!.instructions.toList()

private fun Instruction.srmReference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun List<MutableClass>.mountMethod(id: String) = flatMap { it.methods }.single { it.hookId() == id }

class StoryRowMountTest {
    @AfterTest fun resetProfile() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun hook(vararg methods: MutableMethod) = injectControl(STORY_ROW_MOUNT, mapOf(STORY_ROW_MOUNT to methods.toList()))

    @Test fun theFinderAndItsMirrorTakeOnlyLithosMountingViews() {
        val expected = setOf(SYNTHETIC_STORY_ROW_MOUNT, SYNTHETIC_LITHO_VIEW_MOUNT)
        assertEquals(expected, findStoryRowMount(storyRowMountFixture()).map { it.hookId() }.toSet())
        assertEquals(expected, findControls(storyRowMountFixture()).getValue(STORY_ROW_MOUNT).map { it.hookId() }.toSet())
        val throughLitho = storyRowMountFixture(base = baseBody(owner = SRM_BASE))
        assertEquals(expected, findStoryRowMount(throughLitho).map { it.hookId() }.toSet(), "a read named through Litho's own view")
    }

    @Test fun eachReadBecomesTheSameSizeCallOnTheSameRegisters() {
        val fixture = storyRowMountFixture()
        for (id in listOf(SYNTHETIC_STORY_ROW_MOUNT, SYNTHETIC_LITHO_VIEW_MOUNT)) {
            val method = fixture.mountMethod(id)
            val before = method.srmCode()
            val at = before.indexOfFirst { it.isLocalVisibleRectRead() }
            val read = before[at] as FiveRegisterInstruction
            hook(method)
            val code = method.srmCode()
            assertEquals(Opcode.INVOKE_STATIC, code[at].opcode, id)
            assertEquals(STORY_ROW_MOUNT_CALL, code[at].srmReference(), id)
            val call = code[at] as FiveRegisterInstruction
            assertEquals(listOf(read.registerC, read.registerD), listOf(call.registerC, call.registerD), id)
            assertEquals(2, call.registerCount, id)
            assertEquals(before.size, code.size, id)
            assertEquals(before.map { it.codeUnits }, code.map { it.codeUnits }, "branch offsets stay put in $id")
            assertTrue(code.none { it.isLocalVisibleRectRead() }, id)
        }
    }

    @Test fun aLithoMethodWithNoReadIsRefusedBeforeAnyEdit() {
        val bare = storyRowMountFixture(base = "const/4 v0, 0x1\nreturn v0").mountMethod(SYNTHETIC_STORY_ROW_MOUNT)
        val before = bare.srmCode()
        assertFailsWith<PatchException> { hook(bare) }
        assertEquals(before, bare.srmCode())
    }

    @Tag("native") @Test fun everyStockProfileHooksEveryReadInLithosMountingViews() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findStoryRowMount(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(STORY_ROW_MOUNT), found.map { it.hookId() }.toSet(), code)
            for (method in found.map { MutableMethod(it) }) {
                method.injectStoryRowMount()
                assertTrue(method.srmCode().any { it.srmReference() == STORY_ROW_MOUNT_CALL }, "$code ${method.hookId()}")
                assertTrue(method.srmCode().none { it.isLocalVisibleRectRead() }, "$code ${method.hookId()}")
            }
        }
    }
}
