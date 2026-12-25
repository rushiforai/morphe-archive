package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag

internal const val SYNTHETIC_HIDE_CALL_INVITE = "$ACTIVE_CALL_CONTROLS->G6t(LX/SRg;)V"
private const val INVITE_BUTTON = "$ACTIVE_CALL_CONTROLS->A0K:Lcom/facebook/resources/ui/FbImageButton;"
private const val INVITE_GONE = "const/16 v5, 0x8"
private const val INVITE_ICON = "invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V"

/**
 * The call screen's render as 591 writes it, cut down (fourteen registers, so p0 is v12 and the state v13): the flag
 * that shows the header button, the button's visibility from it, then the header's icon on the same button.
 */
private val INVITE_RENDER_BODY = """
    const/4 v5, 0x0
    check-cast v13, LX/ATd;
    iget-boolean v1, v13, LX/ATd;->A0T:Z
    iget-object v0, v12, $INVITE_BUTTON
    if-eqz v0, :set
    if-nez v1, :shown
    $INVITE_GONE
    :shown
    invoke-virtual {v0, v5}, Landroid/view/View;->setVisibility(I)V
    :set
    if-eqz v1, :done
    invoke-virtual {v12}, $ACTIVE_CALL_CONTROLS->A0p()Landroid/graphics/drawable/Drawable;
    move-result-object v2
    iget-object v0, v12, $INVITE_BUTTON
    if-eqz v0, :done
    $INVITE_ICON
    :done
    return-void
""".trimIndent()

private fun inviteRender(body: String = INVITE_RENDER_BODY, registers: Int = 14) = fixtureMethod(SYNTHETIC_HIDE_CALL_INVITE, body, registers)

/** The call screen's controls class with its render. */
internal fun hideCallInviteFixture(render: MutableMethod = inviteRender()): List<MutableClass> =
    listOf(fixtureClass(ACTIVE_CALL_CONTROLS, listOf(render)))

private fun MutableMethod.inviteCode(): List<Instruction> = implementation!!.instructions.toList()

/** The switch went in as two instructions right after the flag read, and every stock instruction is kept around them. */
private fun assertInviteSwitch(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.inviteCode()
    assertEquals(before.size + 2, after.size, label)
    val at = after.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == CALL_INVITE_HELPER }
    assertTrue(at > 0, "$label: no switch call")
    val flag = after[at - 1]
    assertEquals(Opcode.IGET_BOOLEAN, flag.opcode, label)
    val shown = (flag as TwoRegisterInstruction).registerA
    assertEquals(Opcode.INVOKE_STATIC, after[at].opcode, label)
    assertEquals(1, (after[at] as FiveRegisterInstruction).registerCount, label)
    assertEquals(shown, (after[at] as FiveRegisterInstruction).registerC, label)
    assertEquals(Opcode.MOVE_RESULT, after[at + 1].opcode, label)
    assertEquals(shown, (after[at + 1] as OneRegisterInstruction).registerA, label)
    assertStockKept(before, after.take(at) + after.drop(at + 2), label)
}

class HideCallInviteTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theSwitchAnswersTheHeaderButtonFlagRightAfterTheRenderReadsIt() {
        assertEquals(setOf(SYNTHETIC_HIDE_CALL_INVITE), findControls(hideCallInviteFixture()).getValue(HIDE_CALL_INVITE).map { it.hookId() }.toSet())
        val render = inviteRender()
        val before = render.inviteCode()
        injectControl(HIDE_CALL_INVITE, mapOf(HIDE_CALL_INVITE to listOf(render)))
        assertInviteSwitch(render, before, "fixture")
        assertEquals(setOf(SYNTHETIC_HIDE_CALL_INVITE), SYNTHETIC_PROFILE.hooks.getValue(HIDE_CALL_INVITE))
    }

    @Test fun aRenderOfAnotherShapeIsNotTakenAndABranchOntoTheHookPointIsRefusedBeforeAnyEdit() {
        fun changed(from: String, to: String): String {
            assertEquals(1, INVITE_RENDER_BODY.split(from).size - 1, from)
            return INVITE_RENDER_BODY.replace(from, to)
        }
        val cases = listOf(
            "the button hidden some other way" to changed(INVITE_GONE, "const/16 v5, 0x4"),
            "a button that never takes the header's icon" to changed(INVITE_ICON, "invoke-virtual {v0, v2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V"),
            "a button of another class" to INVITE_RENDER_BODY.replace(INVITE_BUTTON, "LX/Other;->A0K:Lcom/facebook/resources/ui/FbImageButton;"),
        )
        for ((case, body) in cases) {
            assertEquals(emptyList(), findHideCallInvite(hideCallInviteFixture(inviteRender(body))).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(hideCallInviteFixture(inviteRender(body))).getValue(HIDE_CALL_INVITE), case)
        }
        // A branch that lands between the flag read and the button would skip the switch, so the patch stops first.
        val landing = inviteRender(changed("check-cast v13, LX/ATd;\niget-boolean v1, v13, LX/ATd;->A0T:Z\n",
            "check-cast v13, LX/ATd;\nif-nez v5, :button\niget-boolean v1, v13, LX/ATd;->A0T:Z\n:button\n"))
        val before = landing.inviteCode()
        assertEquals(listOf(SYNTHETIC_HIDE_CALL_INVITE), findControls(hideCallInviteFixture(landing)).getValue(HIDE_CALL_INVITE).map { it.hookId() })
        assertFailsWith<PatchException> { injectControl(HIDE_CALL_INVITE, mapOf(HIDE_CALL_INVITE to listOf(landing))) }
        assertEquals(before, landing.inviteCode())
    }

    @Tag("native") @Test fun everySupportedBuildGetsTheSwitchOnItsOneHeaderButtonFlag() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val hooks = findHideCallInvite(StockFixtureCache.classes(apk))
            assertEquals(1, hooks.size, code)
            assertEquals(activeProfile.hooks.getValue(HIDE_CALL_INVITE), hooks.map { it.hookId() }.toSet(), code)
            val render = MutableMethod(hooks.single())
            val before = render.inviteCode()
            injectControl(HIDE_CALL_INVITE, mapOf(HIDE_CALL_INVITE to listOf(render)))
            assertInviteSwitch(render, before, code)
        }
    }
}
