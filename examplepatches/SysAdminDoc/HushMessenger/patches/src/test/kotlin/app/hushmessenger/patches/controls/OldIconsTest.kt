package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag

private const val LOOKUP_CLASS = "LX/236;"
internal const val SYNTHETIC_OLD_ICONS = "$LOOKUP_CLASS->A0D(Lcom/facebook/auth/usersession/FbUserSession;)I"
private const val CONFIG = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
private const val ROW_CLASS = "LX/4df;"
private const val ROW = "$ROW_CLASS->A0q(Ljava/lang/Object;)Z"
private const val GETTER = "$CONFIG->A09()Z"
private const val FLAG = "const-wide v0, ${OLD_ICONS_FLAG}L"
private const val READ = "invoke-interface {v2, v0, v1}, $CONFIG->BJN(J)Z"
private val STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

/**
 * The icon lookup as 591 writes it: the session's config cast to the interface, the flag loaded into a pair, the long
 * check of it, and a branch on the answer between the redrawn icon's id and the old one's.
 */
private val LOOKUP_BODY = """
    move-object v2, p0
    $FLAG
    check-cast v2, $CONFIG
    $READ
    move-result v0
    if-eqz v0, :old
    const v0, 0x7f1b0ce4
    return v0
    :old
    const v0, 0x7f1b0001
    return v0
""".trimIndent()

/** A row builder's read through the config's static check, with the pair moved over first, the way 591 writes it. */
private val ROW_BODY = """
    const-wide v4, ${OLD_ICONS_FLAG}L
    move-object v2, p0
    move-wide v0, v4
    invoke-static {v2, v0, v1}, $CONFIG->A0C(Ljava/lang/Object;J)Z
    move-result v0
    return v0
""".trimIndent()

/** The static getter Redex kept for the callers it didn't copy the read into: the answer goes straight back. */
private val GETTER_BODY = """
    invoke-static {}, LX/0Sa;->A00()Ljava/lang/Object;
    move-result-object v2
    $FLAG
    check-cast v2, $CONFIG
    $READ
    move-result v0
    return v0
""".trimIndent()

private fun lookup(body: String = LOOKUP_BODY) = fixtureMethod(SYNTHETIC_OLD_ICONS, body, 6, STATIC)

private fun row(body: String = ROW_BODY) = fixtureMethod(ROW, body, 8, STATIC)

private fun getter(body: String = GETTER_BODY) = fixtureMethod(GETTER, body, 3, STATIC)

/** The lookup with the first [from] swapped for [to]. */
private fun changed(from: String, to: String) =
    lookup(LOOKUP_BODY.replaceFirst(from, to).also { check(it != LOOKUP_BODY) })

internal fun oldIconsFixture(method: MutableMethod = lookup()): List<MutableClass> =
    listOf(fixtureClass(LOOKUP_CLASS, listOf(method)))

private fun others(row: MutableMethod = row()) =
    listOf(fixtureClass(ROW_CLASS, listOf(row)), fixtureClass(CONFIG, listOf(getter()), flags = AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value))

private fun Method.code() = implementation!!.instructions.toList()

/** Two instructions going in can push a jump that was already there past 127 code units, which smali widens. */
private fun Instruction.jump() = if (opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) Opcode.GOTO else opcode

private fun Method.helperCalls() =
    code().indices.filter { (code()[it] as? ReferenceInstruction)?.reference?.toString() == OLD_ICONS_HELPER }

class OldIconsTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun found(classes: List<MutableClass>) = findControls(classes).getValue(OLD_ICONS).map { it.hookId() }.toSet()

    @Test fun theIconLookupIsFoundWhereItAsksForTheIconSetsFlag() {
        assertEquals(setOf(SYNTHETIC_OLD_ICONS), found(oldIconsFixture()))
        validateControls(findControls(oldIconsFixture()), setOf(OLD_ICONS))
        assertEquals(1, lookup().oldIconsSites().size)
    }

    // The tab bar, both lookups, the colors and the getter all read the one flag, and the switch has to answer every
    // read, through the interface's check or the static one, with the pair moved over first or not.
    @Test fun everyOtherReaderOfTheFlagIsTakenWithIt() {
        val classes = oldIconsFixture() + others()
        assertEquals(setOf(SYNTHETIC_OLD_ICONS, ROW, GETTER), found(classes))
        activeProfile = syntheticProfileWith(OLD_ICONS to setOf(SYNTHETIC_OLD_ICONS, ROW, GETTER))
        validateControls(findControls(classes), setOf(OLD_ICONS))
        assertEquals(1, row().oldIconsSites().size)
        assertEquals(1, getter().oldIconsSites().size)
        // A method that reads it more than once, like the tab bar's builder, gets every read answered.
        val twice = lookup(LOOKUP_BODY.replaceFirst("const v0, 0x7f1b0001", "$FLAG\n    $READ\n    move-result v3\n    const v0, 0x7f1b0001"))
        assertEquals(2, twice.oldIconsSites().size)
    }

    @Test fun eachMappingHooksEveryReader() {
        assertEquals(setOf(SYNTHETIC_OLD_ICONS), SYNTHETIC_PROFILE.hooks.getValue(OLD_ICONS))
        assertEquals(14, BASE_PROFILE.hooks.getValue(OLD_ICONS).size)
        // Two of 591's six mappings copied the getter into one more caller.
        assertEquals(15, controlProfileFor("348119478").hooks.getValue(OLD_ICONS).size)
        assertEquals(15, controlProfileFor("348119494").hooks.getValue(OLD_ICONS).size)
        for (profile in controlProfiles.values) assertContains(14..15, profile.hooks.getValue(OLD_ICONS).size)
    }

    // One read the switch couldn't answer would leave redrawn icons next to old ones, so a build whose reads don't all
    // match gets no hook and the switch stays unapplied.
    @Test fun anyOtherShapeLeavesTheControlUnapplied() {
        val readers = mapOf(
            "a read on another class" to changed(READ, "invoke-interface {v2, v0, v1}, LX/4qO;->BJN(J)Z"),
            "a read that isn't a yes or no" to changed(READ, "invoke-interface {v2, v0, v1}, $CONFIG->BJN(J)I"),
            "a read that takes another kind of argument" to changed(READ, "invoke-interface {v2, v0, v1}, $CONFIG->BJN(LX/30w;)Z"),
            "a read that doesn't take the flag" to changed(READ, "invoke-interface {v2, v3, v4}, $CONFIG->BJN(J)Z"),
            "a static read without a receiver" to changed(READ, "invoke-static {v2, v0, v1}, $CONFIG->BJN(J)Z"),
            "an answer nothing takes" to changed("move-result v0", "const/4 v0, 0x1"),
            "a step between that isn't a move or a cast" to changed("check-cast v2, $CONFIG", "invoke-static {v2}, LX/01Q;->A00(Ljava/lang/Object;)V"),
            "a step that overwrites the flag" to changed("check-cast v2, $CONFIG", "move-object v1, v2"),
            "the read too far from the flag" to changed("check-cast v2, $CONFIG", "check-cast v2, $CONFIG\n    move-object v3, v2\n    move-object v4, v2\n    move-object v5, v2"),
            "a jump onto what follows the answer" to lookup(LOOKUP_BODY.replaceFirst("if-eqz v0, :old", ":again\n    if-eqz v0, :old")
                .replaceFirst("const v0, 0x7f1b0ce4", "const v0, 0x7f1b0ce4\n    if-nez v0, :again")),
        )
        val cases = readers.mapValues { (_, method) -> oldIconsFixture(method) } + mapOf(
            "one reader the switch can't answer" to oldIconsFixture() + others(row(ROW_BODY.replaceFirst("move-wide v0, v4", "move-wide v0, v6"))),
        )
        for ((case, classes) in cases) {
            assertTrue(found(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(OLD_ICONS)) }
        }
    }

    @Test fun everyAnswerPassesThroughTheSwitchBeforeMessengerUsesIt() {
        for (method in listOf(lookup(), row(), getter())) {
            val before = method.code()
            injectControl(OLD_ICONS, mapOf(OLD_ICONS to listOf(method)))
            val code = method.code()
            val at = method.helperCalls().single()
            // The flag's own answer goes in, and the switch's answer comes back to the same register Messenger reads.
            val answer = (code[at - 1] as OneRegisterInstruction).registerA
            assertEquals(Opcode.MOVE_RESULT, code[at - 1].opcode)
            assertEquals(Opcode.INVOKE_STATIC_RANGE, code[at].opcode)
            assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
            assertEquals(answer, (code[at + 1] as OneRegisterInstruction).registerA)
            assertEquals(before[before.indexOfFirst { it.opcode == Opcode.MOVE_RESULT } + 1].opcode, code[at + 2].opcode)
            // Everything else runs as Messenger wrote it.
            assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i != at && i != at + 1 }.map { it.opcode })
        }
    }

    @Test fun anUnusableMethodRefusesTheSwitchBeforeAnyEdit() {
        val cases = mapOf(
            "a method that never asks" to fixtureMethod("$LOOKUP_CLASS->A00()V", "return-void", 1),
            "a read whose answer nothing takes" to changed("move-result v0", "const/4 v0, 0x1"),
        )
        for ((case, bad) in cases) {
            val badBefore = bad.code()
            assertFailsWith<PatchException>(case) { injectControl(OLD_ICONS, mapOf(OLD_ICONS to listOf(bad))) }
            assertEquals(badBefore, bad.code(), case)
        }
    }

    @Tag("native") @Test fun everySupportedBuildPassesEveryIconSetReadThroughTheSwitch() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val hooks = findOldIcons(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(OLD_ICONS), hooks.map { it.hookId() }.toSet(), code)
            assertContains(14..15, hooks.size, code)
            validateControls(mapOf(OLD_ICONS to hooks), setOf(OLD_ICONS))
            for (hook in hooks) {
                val method = MutableMethod(hook)
                val sites = method.oldIconsSites().size
                val before = method.code()
                method.injectOldIcons()
                val calls = method.helperCalls()
                assertEquals(sites, calls.size, code)
                val after = method.code()
                assertTrue(calls.all { after[it - 1].opcode == Opcode.MOVE_RESULT && after[it + 1].opcode == Opcode.MOVE_RESULT }, code)
                assertEquals(before.map { it.jump() }.filter { it != Opcode.NOP },
                    after.filterIndexed { i, _ -> calls.none { i == it || i == it + 1 } }.map { it.jump() }.filter { it != Opcode.NOP }, code)
            }
        }
    }
}
