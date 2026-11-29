package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal const val SYNTHETIC_MENU_TAB_FLAG = "LX/Mtb;->A02($FB_USER_SESSION)Z"
private const val MENU_CONFIG = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
private const val HOLD_BACK = "const-wide v0, 0x10104c400003fa3L"
private const val READ = "invoke-interface {v2, v0, v1}, $MENU_CONFIG->BA3(J)Z"

/**
 * The Menu tab check as 588 writes it: the answer starts as no, the flag has to be on and the hold-back flag off, and
 * both "no" branches land on the one return.
 */
private fun check(
    id: String = SYNTHETIC_MENU_TAB_FLAG,
    start: String = "const/4 v3, 0x0",
    session: String = "p1",
    firstNo: String = "if-eqz v0, :no",
    flag: String = "const-wide v0, ${MENU_TAB_FLAG}L",
    yes: String = "const/4 v3, 0x1",
    end: String = ":no\nreturn v3",
    flags: Int = AccessFlags.PUBLIC.value,
) = fixtureMethod(id, """
    $start
    invoke-static {$session}, LX/Mtc;->A00($FB_USER_SESSION)$MENU_CONFIG
    move-result-object v2
    $flag
    $READ
    move-result v0
    $firstNo
    $HOLD_BACK
    $READ
    move-result v0
    if-nez v0, :no
    $yes
    $end
""".trimIndent(), flags = flags)

internal fun menuTabFlagFixture() = listOf(fixtureClass("LX/Mtb;", listOf(check())))

private fun Method.code() = implementation!!.instructions.toList()

/** The branches whose label sits on [index]. */
private fun List<Instruction>.landingOn(index: Int) = filter { (it as? BuilderOffsetInstruction)?.target?.location?.index == index }

/** Two instructions go in where the return was: the answer through the helper and back into its register. */
private fun assertMenuTabHook(before: List<Instruction>, after: List<Instruction>, answer: MenuTabAnswer, label: String) {
    assertEquals(before.size + 2, after.size, label)
    assertEquals(before.map { it.opcode }, after.filterIndexed { i, _ -> i != answer.index && i != answer.index + 1 }.map { it.opcode }, label)
    val helper = after[answer.index]
    assertEquals(Opcode.INVOKE_STATIC_RANGE, helper.opcode, label)
    assertEquals(MENU_TAB_HELPER, (helper as ReferenceInstruction).reference.toString(), label)
    assertEquals(listOf(1, answer.register), listOf((helper as RegisterRangeInstruction).registerCount, helper.startRegister), label)
    assertEquals(Opcode.MOVE_RESULT, after[answer.index + 1].opcode, label)
    assertEquals(answer.register, (after[answer.index + 1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.RETURN, after[answer.index + 2].opcode, label)
    assertEquals(answer.register, (after[answer.index + 2] as OneRegisterInstruction).registerA, label)
}

class MenuTabTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun found(vararg methods: MutableMethod) =
        mirroredControls(methods.groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) })

    @Test fun theAnswerGoesThroughTheExtensionOnEveryPathToTheReturn() {
        val method = check()
        val found = found(method)
        assertEquals(listOf(SYNTHETIC_MENU_TAB_FLAG), found.getValue(TAB_MENU_FLAG).map { it.hookId() })
        validateControls(found, setOf(TAB_MENU_FLAG))
        val before = method.code()
        val answer = method.menuTabAnswer()!!
        // Both "no" branches land on the return, which is why the call can't just go in at its index.
        val jumpers = before.landingOn(answer.index)
        assertEquals(listOf(Opcode.IF_EQZ, Opcode.IF_NEZ), jumpers.map { it.opcode })
        injectControl("tab_menu_show", mapOf(TAB_MENU_FLAG to listOf(method)))
        val after = method.code()
        assertMenuTabHook(before, after, answer, "check")
        assertEquals(jumpers, after.landingOn(answer.index), "a no skips the extension")
    }

    @Test fun theMenuTabControlTakesTheCheckAndTheTabList() {
        assertEquals(setOf(TAB_MENU_FLAG, TAB_CONFIG), controlHooks.getValue("tab_menu_show").toSet())
        assertTrue(TAB_MENU_FLAG !in controlHooks.filterKeys { it != "tab_menu_show" }.values.flatten())
    }

    @Test fun onlyTheFlagsOwnCheckCounts() {
        // Without the flag the same code isn't the check.
        assertTrue(found(check(flag = "const-wide v0, 0x10104c400003fa4L")).getValue(TAB_MENU_FLAG).isEmpty())
        // Two readers make the set differ from the build's, so the controls stop.
        val twice = found(check(), check(id = "LX/Mtd;->A02($FB_USER_SESSION)Z"))
        assertEquals(2, twice.getValue(TAB_MENU_FLAG).size)
        assertFailsWith<PatchException> { validateControls(twice, setOf(TAB_MENU_FLAG)) }
    }

    @Test fun aShapeThatMovedStopsBeforeAnyEdit() {
        val cases = mapOf(
            "a static check" to check(session = "p0", flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "an int answer" to check(id = "LX/Mtb;->A02($FB_USER_SESSION)I"),
            "another parameter" to check(id = "LX/Mtb;->A02(Landroid/content/Context;)Z"),
            "a second parameter" to check(id = "LX/Mtb;->A02(${FB_USER_SESSION}I)Z"),
            "the flag read twice" to check(firstNo = "if-eqz v0, :no\nconst-wide v0, ${MENU_TAB_FLAG}L"),
            "two returns" to check(firstNo = "if-nez v0, :on\nreturn v3\n:on"),
            "the answer starts as yes" to check(start = "const/4 v3, 0x1"),
            "the answer starts in another register" to check(start = "const/4 v4, 0x0"),
            "nothing turns it yes" to check(yes = "const/4 v3, 0x0"),
            "another register comes back" to check(end = ":no\nreturn v4"),
        )
        for ((case, bad) in cases) {
            val before = bad.code()
            // CompatReport has to turn the same shape down: the mirror fails this call if it still reports the hook.
            assertEquals(1, found(bad).getValue(TAB_MENU_FLAG).size, case)
            val failure = assertFailsWith<PatchException>(case) { injectControl("tab_menu_show", mapOf(TAB_MENU_FLAG to listOf(bad))) }
            assertContains(failure.message.orEmpty(), "Menu tab check no longer matches", message = case)
            assertEquals(before, bad.code(), case)
        }
    }

    @Test fun everySupportedBuildHooksItsMenuTabCheck() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val checks = findMenuTabFlag(classes)
            assertEquals(activeProfile.hooks.getValue(TAB_MENU_FLAG), checks.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(TAB_MENU_FLAG to checks), setOf(TAB_MENU_FLAG))
            val method = MutableMethod(checks.single())
            val before = method.code()
            val answer = method.menuTabAnswer()!!
            val jumpers = before.landingOn(answer.index)
            assertTrue(jumpers.isNotEmpty(), "$code: no branch lands on the return")
            injectControl("tab_menu_show", mapOf(TAB_MENU_FLAG to listOf(method)))
            val after = method.code()
            assertMenuTabHook(before, after, answer, code)
            assertEquals(jumpers, after.landingOn(answer.index), "$code: a no skips the extension")
        }
    }
}
