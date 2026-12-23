/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.popups

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.takes
import app.morphe.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Block popups rests on, held to each declared PineDrama build: the popup layer's task start
 * with its filter call, Pop Suite's trigger with its campaign cast and failure callback, the one
 * method that queues the rating sheet, and the three wind-down triggers with the check the
 * sleep-hour slot asks them. Each fingerprint is the
 * patch's own and must take exactly one method, since the patcher takes the first it meets.
 * Hushfeed's LIVE bubble switch has no LiveBubbleUtil to hook here and isn't ported.
 */
class BlockPopupsAnchorsTest {
    @Test
    fun `every anchor is taken once, with the room its hook needs`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)

            val start = only(version, PopupTaskStartFingerprint, classes)
            val calls = popupFilterCalls(start)
            assertNotNull("$version: ${start.name} asks the popup filter and reads its answer right away", calls)
            for (call in calls!!) {
                val scratch = start.getFreeRegisterProvider(call.index, 1, call.callRegisters + call.resultRegister)
                    .getFreeRegister()
                assertTrue("$version: the hook's scratch register v$scratch fits or-int", scratch <= 255)
                assertTrue("$version: the filter's answer v${call.resultRegister} fits or-int", call.resultRegister <= 255)
            }

            val trigger = only(version, PopSuiteTriggerFingerprint, classes)
            assertNotNull("$version: Pop Suite casts the campaign it reads from currPopupConfigObj", campaignCast(trigger))
            assertNotNull("$version: Pop Suite's trigger takes one failure callback", failureCallbackRegister(trigger))

            // The rating sheet's queue method: every trigger goes through it, it hands its task to
            // the popup layer without a label, and v0 is free for the hook's answer.
            val rating = only(version, RatingPromptFingerprint, classes)
            assertTrue("$version: ${rating.name} has no v0 of its own",
                rating.implementation!!.registerCount > rating.parameterTypes.size)
            val queued = rating.calls().filter { it.definingClass == "Lcom/bytedance/poplayer/core/PopupManager;" }
            assertTrue("$version: ${rating.name} queues no popup", queued.isNotEmpty())
            assertTrue("$version: the rating sheet has a label of its own now: $queued",
                queued.none { call -> call.parameterTypes.any { it.toString() == "Ljava/lang/String;" } })
            val triggers = classes.values.flatMap { it.methods }.filter { method ->
                method.calls().any { it.definingClass == rating.definingClass && it.name == rating.name &&
                    it.parameterTypes.map(Any::toString) == rating.parameterTypes.map(Any::toString) }
            }
            assertEquals("$version: what raises the rating sheet: ${triggers.map { it.definingClass }}", 3, triggers.size)

            // The names the extension reads off a popup, and the two widget offers it names itself.
            val task = (start.implementation!!.instructions.toList()[calls.first().index] as ReferenceInstruction)
                .let { (it.reference as MethodReference).parameterTypes[1].toString() }
            for (getter in listOf("getElementLabel", "getTriggerId")) {
                assertEquals("$version: $task.$getter", listOf("Ljava/lang/String;"), classes[task]!!.methods
                    .filter { it.name == getter && it.parameterTypes.isEmpty() }.map { it.returnType })
            }
            val offers = listOf(WidgetPromptFingerprint, SharedWidgetPromptFingerprint).map { only(version, it, classes) }
            assertEquals("$version: the two widget offers are classes of their own", 2, offers.distinctBy { it.definingClass }.size)
            for (offer in offers) {
                assertTrue("$version: ${offer.definingClass} is a popup layer task",
                    generateSequence(offer.definingClass) { classes[it]?.superclass }.any { it == task })
                assertTrue("$version: ${offer.definingClass} asks for the widget",
                    offer.calls().any { it.name == "requestPinAppWidget" })
            }

            val windDown = windDownSites { classes[it] }
            assertEquals("$version: one check per wind-down trigger", WIND_DOWN_TRIGGERS.size, windDown.triggers.size)
        }
    }

    private fun Method.calls(): List<MethodReference> = implementation?.instructions.orEmptyList()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

    private fun <T> Iterable<T>?.orEmptyList(): List<T> = this?.toList() ?: emptyList()

    private fun only(version: String, fingerprint: Fingerprint, classes: Map<String, ClassDef>): Method {
        val taken = classes.values.flatMap { classDef -> classDef.methods.filter { fingerprint.takes(it, classDef) } }
        assertEquals("$version: ${fingerprint.javaClass.simpleName} takes ${taken.map { "${it.definingClass}->${it.name}" }}",
            1, taken.size)
        return taken.single()
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
