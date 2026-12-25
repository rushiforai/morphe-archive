package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag

private const val HOST = "LX/QuietChatHeadNotice;"
internal const val SYNTHETIC_QUIET_CHAT_HEAD_NOTICE = "$HOST->A02(Lcom/facebook/auth/usersession/FbUserSession;I)Ljava/lang/Integer;"

/** 591's tray start cut down to the notice build, the null check after it and the start, with [extraBuild] adding a second build. */
private fun trayStart(extraBuild: Boolean = false) = """
    iget-object v0, p0, $HOST->A05:Landroid/app/Service;
    const-string v1, "chat_head"
    iget-object v2, p0, $HOST->A0A:LX/QuietChatHeadBuilder;
    invoke-virtual {v2}, LX/QuietChatHeadBuilder;->A08()Landroid/app/Notification;
    move-result-object v3
    invoke-static {v3}, LX/Vka;->A0r(Ljava/lang/Object;)V
""".trimIndent() + (if (extraBuild) "\n" + """
    invoke-virtual {v2}, LX/QuietChatHeadBuilder;->A08()Landroid/app/Notification;
    move-result-object v3
""".trimIndent() else "") + "\n" + """
    const-string v4, "ChatHeadTrayNotificationManager"
    const/16 v5, 0x4e21
    const/high16 v6, 0x40000000
    invoke-virtual {v0, v5, v3, v6}, Landroid/app/Service;->startForeground(ILandroid/app/Notification;I)V
    sget-object v0, LX/0PC;->A00:Ljava/lang/Integer;
    return-object v0
""".trimIndent()

/** The hook as the stock build writes it. */
internal fun quietChatHeadNoticeFixture(extraBuild: Boolean = false): List<MutableClass> = listOf(
    fixtureClass(HOST, listOf(fixtureMethod(SYNTHETIC_QUIET_CHAT_HEAD_NOTICE, trayStart(extraBuild), 10))),
)

private fun MutableMethod.chatHeadCode() = implementation!!.instructions.toList()

class QuietChatHeadNoticeTest {
    @AfterTest fun resetProfile() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun theFinderAndItsMirrorTakeTheStockHook() {
        assertEquals(setOf(SYNTHETIC_QUIET_CHAT_HEAD_NOTICE), findControls(quietChatHeadNoticeFixture()).getValue(QUIET_CHAT_HEAD_NOTICE).map { it.hookId() }.toSet())
    }

    @Test fun theBuiltNoticeGoesThroughTheExtensionBeforeAnythingUsesIt() {
        val start = quietChatHeadNoticeFixture().single().methods.single()
        val before = start.chatHeadCode()
        start.injectQuietChatHeadNotice()
        start.injectQuietChatHeadNotice()
        val after = start.chatHeadCode()
        assertEquals(CHAT_HEAD_NOTICE_CALL, (after[5] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(3, 1), (after[5] as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
        assertEquals(Opcode.MOVE_RESULT_OBJECT, after[6].opcode)
        assertEquals(3, (after[6] as OneRegisterInstruction).registerA)
        assertEquals(before.map { it.opcode }, (after.take(5) + after.drop(7)).map { it.opcode })
    }

    @Test fun aSecondNoticeBuildIsRefused() {
        val changed = quietChatHeadNoticeFixture(extraBuild = true)
        assertTrue(findQuietChatHeadNotice(changed).isEmpty())
        assertTrue(findControls(changed).getValue(QUIET_CHAT_HEAD_NOTICE).isEmpty())
        assertFailsWith<PatchException> { changed.single().methods.single().validateQuietChatHeadNotice() }
    }

    @Tag("native") @Test fun everyStockProfileHooksItsTrayStart() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val starts = findQuietChatHeadNotice(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(QUIET_CHAT_HEAD_NOTICE), starts.map { it.hookId() }.toSet(), code)
            val start = MutableMethod(starts.single())
            val build = start.validateQuietChatHeadNotice()
            start.injectQuietChatHeadNotice()
            val after = start.chatHeadCode()
            assertEquals(CHAT_HEAD_NOTICE_CALL, (after[build.result + 1] as ReferenceInstruction).reference.toString(), code)
            assertEquals(build.register, (after[build.result + 2] as OneRegisterInstruction).registerA, code)
        }
    }
}
