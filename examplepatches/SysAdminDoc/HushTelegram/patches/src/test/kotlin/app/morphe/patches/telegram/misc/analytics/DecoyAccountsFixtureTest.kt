/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.analytics

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.chattypefolders.CLIENT_ACTIVATED
import app.morphe.patches.telegram.misc.chattypefolders.USER_CONFIG
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.proxymenu.NOTIFICATIONS_CONTROLLER
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.io.File
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val COUNT = "$USER_CONFIG->getActivatedAccountsCount()I"
private const val USER = "$USER_CONFIG->getCurrentUser()Lorg/telegram/tgnet/TLRPC\$User;"
private const val SIGN_IN_REQUEST = "Lorg/telegram/tgnet/TLRPC\$TL_messages_requestUrlAuth;"
private const val INCOMING = "Lorg/telegram/tgnet/tl/TL_phone\$phoneCallRequested;"
private val DECOY_HOST_CACHE = KeptClasses<String, ClassDef>()

private fun Method.refs(): List<String?> = implementation?.instructions?.map { (it as? ReferenceInstruction)?.reference?.origString() } ?: emptyList()

/**
 * The classes Decoy accounts hides accounts in: Telegram's account count and checks, its
 * notifications, log-out, calls and main screen, the web sign-in's account list and the account
 * picker. A test that runs Disable analytics with [duressWipeHosts] and expects nothing to warn
 * about adds these too.
 */
internal fun decoyAccountsHosts(build: File): List<ClassDef> = DECOY_HOST_CACHE.hostsOf(build.path) {
    val named = FixtureDex.classes(build, setOf(USER_CONFIG, NOTIFICATIONS_CONTROLLER, DECOY_MESSAGES_CONTROLLER,
        DECOY_LAUNCH_ACTIVITY, DECOY_CALL)).values
    val lists = FixtureDex.classesWhere(build, { true }) { method ->
        val takes = method.parameterTypes.map(CharSequence::toString)
        SIGN_IN_REQUEST in takes && CLIENT_ACTIVATED in method.refs() ||
            takes.size == 2 && takes[0] == "Landroid/app/Activity;" && method.refs().let { COUNT in it && USER in it }
    }
    (named + lists).distinctBy { it.type }
}

/**
 * Decoy accounts on each declared build (#136): every place Telegram lists, counts, opens, rings or
 * notifies an account asks the extension, and a build missing one of them keeps the rest of the
 * patch with none of these edits.
 */
class DecoyAccountsFixtureTest {
    private fun context(build: File, hosts: List<ClassDef> = decoyAccountsHosts(build)) =
        PatchContexts.of(ExtensionDex.classes() + (duressWipeHosts(build) + hosts).distinctBy { it.type })

    private fun lines(body: List<Instruction>) = body.map { "${it.opcode} ${it.controlRef().orEmpty()} ${runCatching { it.namedRegisters() }.getOrNull()}" }

    /** Without the nops that line up Telegram's tables, which an insert before them adds or drops. */
    private fun code(body: List<Instruction>) = lines(body.filter { it.opcode != Opcode.NOP })

    @Test
    fun `each declared build asks about hidden accounts everywhere it lists, counts or opens one`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            val sites = context.resolveDecoyAccounts()
            val before = sites.asks.associate { (method, _) -> method to lines(method.controlBody()) }
            assertEquals("$where: Telegram's own three, its log-out, the main screen and both of the web sign-in's",
                listOf("getActivatedAccountsCount", "getTotalAllUnreadCount", "isValidAccount", "performLogout"),
                sites.asks.map { it.first.origName }.filter { name -> name in listOf("getActivatedAccountsCount", "getTotalAllUnreadCount",
                    "isValidAccount", "performLogout") }.sorted())
            assertEquals(where, 7, sites.asks.size)
            assertEquals("$where: one question each", sites.asks.map { 1 }, sites.asks.map { it.second.size })

            context.applyDecoyAccounts(sites)
            for ((method, at) in sites.asks) {
                val stock = before.getValue(method)
                val after = method.controlBody()
                assertEquals("$where ${method.origName}: nothing added", stock.size, after.size)
                val call = after[at.single()]
                assertEquals(Opcode.INVOKE_STATIC, call.opcode)
                assertEquals(DECOY_ACTIVATED, call.controlRef())
                assertTrue("$where ${method.origName}: the same account", stock[at.single()].endsWith("${call.namedRegisters()}"))
                assertEquals("$where ${method.origName}: the rest as it was", stock.filterIndexed { k, _ -> k !in at },
                    lines(after).filterIndexed { k, _ -> k !in at })
            }
            // The server hears which other accounts this phone holds, or their notifications would stop for good.
            val logOut = sites.asks.single { it.first.origName == "performLogout" }.first.controlBody()
            assertEquals("$where: the log-out still names every account to the server", 1, logOut.count { it.controlRef() == CLIENT_ACTIVATED })
            assertTrue(logOut.indexOfFirst { it.controlRef() == CLIENT_ACTIVATED } < logOut.indexOfFirst { it.controlRef() == DECOY_ACTIVATED })
        }
    }

    @Test
    fun `each declared build holds notifications, calls and the account picker for a hidden account`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            val sites = context.resolveDecoyAccounts()
            val listing = lines(sites.picker.controlBody())
            val shown = code(sites.notify.controlBody())
            val ringing = code(sites.ring.controlBody())
            context.applyDecoyAccounts(sites)

            val picker = sites.picker.controlBody()
            assertEquals(DECOY_LISTED, picker[sites.pickerAt].controlRef())
            assertEquals("$where: only the picker's yes or no", listing.filterIndexed { k, _ -> k != sites.pickerAt },
                lines(picker).filterIndexed { k, _ -> k != sites.pickerAt })
            assertEquals("$where: asked once for each account", 1, picker.count { it.controlRef() == DECOY_LISTED })

            val notify = sites.notify.controlBody()
            assertEquals("$where: a held notification leaves first",
                listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), notify.take(4).map { it.opcode })
            assertEquals(DECOY_HELD, notify[0].controlRef())
            assertEquals("$where: Telegram's controller", sites.notify.implementation!!.registerCount - 2, notify[0].namedRegisters().single())
            assertEquals("$where: the rest runs from its start", 4, (notify[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals(where, shown, code(notify.drop(4)))

            val ring = sites.ring.controlBody()
            val at = sites.ringAt
            assertEquals(INCOMING, ring[at].controlRef())
            val (answer, call) = ring[at].namedRegisters()
            assertEquals(DECOY_RINGS, ring[at + 1].controlRef())
            assertEquals(listOf(call, answer), ring[at + 1].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, ring[at + 2].opcode)
            assertEquals(listOf(answer), ring[at + 2].namedRegisters())
            assertEquals("$where: Telegram's branch reads the answer", Opcode.IF_EQZ, ring[at + 3].opcode)
            assertEquals(where, ringing, code(ring.take(at + 1) + ring.drop(at + 3)))

            val stubs = context.tgMutableClassDefBy(DECOY_ACCOUNTS).methods.associateBy { it.origName }
            val open = stubs.getValue("switchTo").controlBody().single { it.opcode == Opcode.INVOKE_VIRTUAL }
            assertEquals("$where: Telegram's own switch", "$DECOY_LAUNCH_ACTIVITY->${sites.switch.name}", open.controlRef()!!.substringBefore("("))
            assertEquals(1, stubs.getValue("currentUser").controlBody().count { it.controlRef() == USER })
            assertEquals(1, stubs.getValue("calleeOf").controlBody().count { it.controlRef() == "$DECOY_CALL->participant_id:J" })
        }
    }

    @Test
    fun `the whole patch claims Decoy accounts, and a build missing a part keeps Duress passcode without them`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val metrics = FixtureDex.classesWhere(build, { true }) { method ->
                method.implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE &&
                    (it as ReferenceInstruction).reference.origString() == REPORT_READ_METRICS } == true
            }
            val whole = context(build, decoyAccountsHosts(build) + metrics)
            val warnings = PatchLogCapture.warnings { disableAnalyticsPatch.execute(whole) }
            assertTrue("$where: $warnings", warnings.none { "Decoy accounts" in it })
            assertFlag(whole, "decoyAccounts", 1)
            assertFlag(whole, "duressWipe", 1)
            assertNotEquals(where, untouched(build), counting(whole))

            for (gone in listOf(DECOY_LAUNCH_ACTIVITY, NOTIFICATIONS_CONTROLLER)) {
                val part = context(build, (decoyAccountsHosts(build) + metrics).filter { it.origType != gone })
                val missing = PatchLogCapture.warnings { disableAnalyticsPatch.execute(part) }
                assertEquals("$where without $gone: $missing", 1, missing.count { "goes on without Decoy accounts" in it })
                assertFlag(part, "decoyAccounts", 0)
                assertFlag(part, "duressWipe", 1)
                assertEquals("$where without $gone: Telegram's count is left alone", untouched(build), counting(part))
            }
        }
    }

    private fun counting(context: BytecodePatchContext) =
        lines(context.tgMutableClassDefBy(USER_CONFIG).methods.single { it.origName == "getActivatedAccountsCount" }.controlBody())

    private fun untouched(build: File) = counting(context(build))

    private fun assertFlag(context: BytecodePatchContext, name: String, expected: Int) {
        val body = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody()
        assertEquals(name, expected, (body[0] as NarrowLiteralInstruction).narrowLiteral)
    }

    companion object {
        @JvmStatic @AfterClass fun forget() {
            DECOY_HOST_CACHE.kept.clear()
        }
    }
}
