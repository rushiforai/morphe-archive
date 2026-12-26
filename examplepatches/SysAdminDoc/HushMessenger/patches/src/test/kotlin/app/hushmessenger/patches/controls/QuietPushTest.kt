package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

/** The push token registration and its channel importance helper, as Redex names them on 348119500. */
internal const val SYNTHETIC_PUSH_REGISTRATION = "LX/7WC;->A08(Lcom/facebook/auth/usersession/FbUserSession;)Z"
private const val IMPORTANCE_HELPER = "LX/4Or;->A00(Landroid/app/NotificationChannel;)I"
private const val NOTIFICATION_MANAGER = "Landroid/app/NotificationManager;"

/**
 * The registration cut down to its two reads, in the registers 348119500 moves them into (v49 and v42, past what a
 * plain invoke can name), with its own path for a missing NotificationManager that answers true without asking.
 */
private fun body(
    shownCalls: Int = 1,
    shownResult: Boolean = true,
    importanceResult: Boolean = true,
    name: String = PUSH_REGISTRATION,
) = buildString {
    appendLine("const-string v0, \"$name\"")
    appendLine("const/4 v1, 0x0")
    appendLine("check-cast v1, $NOTIFICATION_MANAGER")
    appendLine("if-eqz v1, :no_manager")
    repeat(shownCalls) {
        appendLine("invoke-virtual {v1}, $NOTIFICATIONS_ENABLED")
        if (shownResult) appendLine("move-result v49")
    }
    appendLine(":after_shown")
    appendLine("const/4 v2, 0x0")
    appendLine("check-cast v2, Landroid/app/NotificationChannel;")
    appendLine("invoke-static {v2}, $IMPORTANCE_HELPER")
    if (importanceResult) appendLine("move-result v42")
    appendLine("return v49")
    appendLine(":no_manager")
    appendLine("const/16 v49, 0x1")
    append("goto :after_shown")
}

private fun registration(body: String = body(), id: String = SYNTHETIC_PUSH_REGISTRATION) =
    fixtureMethod(id, body, 56, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

private fun classes(vararg methods: MutableMethod): List<MutableClass> =
    methods.groupBy { it.definingClass }.map { (type, group) -> fixtureClass(type, group) }

/** The registration's class, for the complete discovery fixture. */
internal fun quietPushFixture(): List<MutableClass> = classes(registration())

private fun Method.code() = implementation!!.instructions.toList()
private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

class QuietPushTest {
    @BeforeTest @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theRegistrationIsFoundWithBothReads() {
        assertEquals(listOf(SYNTHETIC_PUSH_REGISTRATION), findQuietLogPush(quietPushFixture()).map { it.hookId() })
        val found = findControls(quietPushFixture())
        assertEquals(listOf(SYNTHETIC_PUSH_REGISTRATION), found.getValue(QUIET_LOG_PUSH).map { it.hookId() })
        assertEquals(setOf(SYNTHETIC_PUSH_REGISTRATION), SYNTHETIC_PROFILE.hooks.getValue(QUIET_LOG_PUSH))
        val report = registration().pushReport()!!
        assertEquals(listOf(5, 49, 9, 42), listOf(report.shown, report.shownRegister, report.importance, report.importanceRegister))
    }

    @Test fun bothAnswersGoThroughTheExtensionInTheirOwnRegisters() {
        val method = registration()
        val before = method.code().size
        injectControl("message_log", mapOf(QUIET_LOG_PUSH to listOf(method)))
        val after = method.code()
        assertEquals(before + 4, after.size)
        for ((read, helper, register) in listOf(Triple(NOTIFICATIONS_ENABLED, PUSH_SHOWN, 49), Triple(IMPORTANCE_HELPER, PUSH_IMPORTANCE, 42))) {
            val at = after.indexOfFirst { it.ref() == read }
            assertEquals(Opcode.MOVE_RESULT, after[at + 1].opcode)
            val call = after[at + 2]
            assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode, helper)
            assertEquals(helper, call.ref())
            assertEquals(register, (call as RegisterRangeInstruction).startRegister)
            assertEquals(1, call.registerCount)
            assertEquals(Opcode.MOVE_RESULT, after[at + 3].opcode)
            assertEquals(register, (after[at + 3] as OneRegisterInstruction).registerA)
        }
        // Messenger's own path for a missing NotificationManager still answers true on its own and skips the hand-off.
        assertEquals(1, after.count { it.ref() == PUSH_SHOWN })
        val jump = method.implementation!!.instructions.last() as BuilderOffsetInstruction
        assertEquals(Opcode.CONST_4, jump.target.location.instruction!!.opcode)
        assertEquals(after.indexOfFirst { it.ref() == PUSH_SHOWN } + 2, jump.target.location.index)
    }

    @Test fun injectingTwiceChangesNothingMore() {
        val method = registration()
        method.injectQuietLogPush()
        val once = method.code().map { it.opcode to it.ref() }
        method.injectQuietLogPush()
        assertEquals(once, method.code().map { it.opcode to it.ref() })
    }

    @Test fun aRegistrationOfAnotherShapeIsNotTaken() {
        val shapes = mapOf(
            "two notification checks" to body(shownCalls = 2),
            "a check whose answer isn't moved out" to body(shownResult = false),
            "an importance read whose answer isn't moved out" to body(importanceResult = false),
            "another name" to body(name = "registerPushToken"),
        )
        for ((why, shape) in shapes) {
            val method = registration(shape)
            assertNull(method.pushReport(), why)
            assertEquals(emptyList(), findQuietLogPush(classes(method)), why)
            val before = method.code()
            assertFailsWith<PatchException>(why) { injectControl("message_log", mapOf(QUIET_LOG_PUSH to listOf(method))) }
            assertEquals(before, method.code(), why)
        }
    }

    @Test fun twoRegistrationsWithTheShapeAreNeitherTaken() {
        val other = registration(id = "LX/7WD;->A01(Lcom/facebook/auth/usersession/FbUserSession;)Z")
        assertEquals(emptyList(), findQuietLogPush(classes(registration(), other)))
    }

    @Tag("native") @Test fun everySupportedBuildTakesTheRegistration() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findQuietLogPush(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(QUIET_LOG_PUSH), found.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(found.single())
            method.injectQuietLogPush()
            val refs = method.code().map { it.ref() }
            assertEquals(listOf(1, 1), listOf(PUSH_SHOWN, PUSH_IMPORTANCE).map { call -> refs.count { it == call } }, code)
        }
    }
}
