/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.foldable

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.takes
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Foldable split comment view rests on, held to each declared PineDrama build: the two
 * split checks it answers first, the feed's one server read before its container registration,
 * the feed activity's configuration change, and the four places Comment panel side and width
 * hook. Each fingerprint is the patch's own and must take exactly one method, since the patcher
 * takes the first it meets. PineDrama's registration is a Redex-moved static taking (View,
 * Fragment, String), and its tab bar's observer change a merged static `onChanged$N`, where
 * TikTok had a SplitContainerManager static and a plain `onChanged`.
 */
class FoldableSplitViewAnchorsTest {
    @Test
    fun `every anchor is taken once, with the room its hook needs`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)

            val change = configurationChangeOf(FEED_ACTIVITY) { classes[it] }
            assertNotNull("$version: nothing from the feed activity up takes configuration changes", change)
            assertEquals("$version: p0 .. p1 of ${change!!.definingClass}->onConfigurationChanged are the activity and the configuration",
                2, change.numberOfParameterRegisters)

            for (check in listOf(SplitLiveCheckFingerprint, SplitContainerCheckFingerprint)) {
                val method = only(version, check, classes)
                assertTrue("$version: ${method.name} is static", AccessFlags.STATIC.isSet(method.accessFlags))
                assertTrue("$version: ${method.name} has a local for the answer", locals(method) >= 1)
            }

            val feed = only(version, FeedSplitContainerFingerprint, classes)
            // One server read, ahead of the registration, or this throws.
            feed.splitContainerInitRead()
            val registrar = feed.splitContainerRegistration()
            val registrarMethod = classes[registrar.definingClass]?.methods?.singleOrNull {
                it.name == registrar.name && it.parameterTypes.map(CharSequence::toString) ==
                    listOf(VIEW, "Landroidx/fragment/app/Fragment;", "Ljava/lang/String;")
            }
            assertNotNull("$version: the registrar $registrar is in the app", registrarMethod)
            assertTrue("$version: the registrar $registrar reaches SplitContainerManager",
                registrarMethod!!.touchesSplitContainerManager())

            only(version, SplitPanelWidthFingerprint, classes)

            val controller = only(version, SplitControllerFingerprint, classes)
            assertNotNull("$version: the controller keeps its drawer", controller.splitDrawerField())
            assertNotNull("$version: the controller keeps the feed's view", controller.splitFeedField())
            assertTrue("$version: the controller has two locals for the hand-over", locals(controller) >= 2)
            assertFalse("$version: the controller writes over this",
                controller.writesOver(controller.implementation!!.registerCount - controller.numberOfParameterRegisters))
            assertTrue("$version: the controller returns",
                controller.implementation!!.instructions.any { it.opcode == Opcode.RETURN_VOID })

            val tabBar = only(version, TabBarPanelRoomFingerprint, classes)
            assertTrue("$version: the tab bar's margin read and write are plain calls the hook swaps",
                (tabBar.marginCalls("getMarginEnd") + tabBar.marginCalls("setMarginEnd")).all {
                    tabBar.implementation!!.instructions.elementAt(it) is FiveRegisterInstruction
                })

            only(version, SeekLayersBesidePanelFingerprint, classes)

            val seekRoom = only(version, SeekPanelRoomFingerprint, classes)
            val helpers = seekRoom.marginHelperCalls()
            assertEquals("$version: margin helper calls in the seek bar's observer", 1, helpers.size)
            // Throws for a call form the hook can't read the view from.
            seekRoom.marginHelperView(helpers.single())
        }
    }

    private fun only(version: String, fingerprint: Fingerprint, classes: Map<String, ClassDef>): Method {
        val taken = classes.values.flatMap { classDef -> classDef.methods.filter { fingerprint.takes(it, classDef) } }
        assertEquals("$version: ${fingerprint.javaClass.simpleName} takes ${taken.map { "${it.definingClass}->${it.name}" }}",
            1, taken.size)
        return taken.single()
    }

    private fun locals(method: Method): Int = method.implementation!!.registerCount - method.numberOfParameterRegisters

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }

    private companion object {
        const val FEED_ACTIVITY = "Lcom/ss/android/ugc/aweme/main/MainActivity;"
        const val VIEW = "Landroid/view/View;"
    }
}
