/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.screentime

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerPlayFingerprint
import app.morphe.patches.pinedrama.misc.extension.HostApplicationAttachBaseContextFingerprint
import app.morphe.patches.pinedrama.misc.extension.MainActivityOnCreateFingerprint
import app.morphe.patches.pinedrama.misc.extension.afterHostAttach
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Screen time's own hooks on each declared build: PineDrama's own start and its main activity's, the
 * daily reminder once it's attached, the feed pager's touches and the play a paused video is asked
 * about first. The link into the running app, the end of a video and the player's own resume are
 * held by FeedLockAnchorsTest, FinishLastVideoAnchorsTest and AppLockAnchorsTest.
 */
class ScreenTimeAnchorsTest {
    @Test
    fun `each hook has its one method and room for its edit`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val reminders = mutableListOf<Method>()
            val starts = mutableListOf<Method>()
            val attaches = mutableListOf<Method>()
            val plays = mutableListOf<Method>()
            var pager: ClassDef? = null
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) {
                    if (classDef.type == "Lcom/ss/android/ugc/aweme/common/widget/VerticalViewPager;") pager = classDef
                    for (method in classDef.methods) {
                        if (method.implementation == null) continue
                        if (DailyScreenTimeReminderFingerprint.takes(method, classDef)) reminders += method
                        if (MainActivityOnCreateFingerprint.takes(method, classDef)) starts += method
                        if (HostApplicationAttachBaseContextFingerprint.takes(method, classDef)) attaches += method
                        if (PlayerPlayFingerprint.takes(method, classDef)) plays += method
                    }
                }
            }

            assertEquals("$version: main activity onCreate", 1, starts.size)
            // PineDrama's own start, where its screens are followed from. AppLockAnchorsTest holds
            // that p0 is the application there and that nothing is split from its result.
            assertEquals("$version: host application attachBaseContext", 1, attaches.size)
            val attach = attaches.single()
            val attached = attach.afterHostAttach("Screen time")
            val before = attach.implementation!!.instructions.toList()[attached - 1]
            assertEquals("$version: the start isn't right after the framework call", "attachBaseContext",
                before.getReference<MethodReference>()?.name)
            assertEquals("$version: daily reminders", 1, reminders.size)
            val at = reminders.single().reminderAttachedAt()
            assertNotNull("$version: the reminder's onViewCreated has no super call", at)
            // Past the early return for a missing context, and with something of its own after it.
            val body = reminders.single().implementation!!.instructions.toList()
            assertTrue("$version: nothing follows the reminder's super call", body[at!!].opcode != Opcode.RETURN_VOID)

            for (name in PAGER_TOUCH) {
                val touch = pager?.methods?.pagerTouch(name)
                assertNotNull("$version: VerticalViewPager has no $name", touch)
                assertTrue("$version: $name has no local for the answer", touch!!.implementation!!.registerCount > 2)
            }

            assertEquals("$version: PlayerController's play", 1, plays.size)
            val play = MutableMethod(plays.single()).apply { keepPausedOnPlay() }
            assertEquals("Ljava/lang/String;", play.returnType)
            assertEquals(1, play.implementation!!.instructions.take(4).count {
                it.getReference<MethodReference>()?.name == "refusePlay"
            })
        }
    }
}
