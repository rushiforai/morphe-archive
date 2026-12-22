/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.videooverlays

import app.morphe.Fixtures
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private const val REPORT_VIEW = "Lcom/ss/android/ugc/aweme/feed/assem/report/ReportViewAssem;"
private const val RIGHT_AREA = "Lcom/ss/android/ugc/feed/platform/cell/interact/right/InteractRightAreaComponent;"

/**
 * What Hide video overlays hooks on each declared PineDrama build: the Full screen pill's slot,
 * the regional Report button's gate and the badge renderer's list. Each is found once, and each
 * write leaves PineDrama's own instructions as they were behind the hook.
 */
class HideVideoOverlaysAnchorsTest {
    @Test
    fun `the Full screen pill hands its own view over first and the slot keeps the rest`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classes(apk)
            val found = matches(classes) { method, classDef -> FullscreenEntranceFingerprint.takes(method, classDef) }
            assertEquals("$version: ${found.map { it.definingClass + "->" + it.name }}", 1, found.size)
            val native = found.single()
            assertEquals(CELL_SLOT, classes.getValue(FULLSCREEN_COMPONENT).superclass)
            val before = native.implementation!!.instructions.toList()
            val hooked = MutableMethod(native)
            resolveFullscreen(hooked) { classes[it] }()
            val after = hooked.implementation!!.instructions.toList()

            val call = after[0]
            assertEquals("$version: the hand-over", Opcode.INVOKE_STATIC_RANGE, call.opcode)
            val target = call.getReference<MethodReference>()!!
            assertEquals(OVERLAY_CONTROLS, target.definingClass)
            assertEquals("bindFullscreen", target.name)
            assertEquals(listOf("Landroid/view/View;"), target.parameterTypes.map(CharSequence::toString))
            // p1, the view: the last register of an instance method with one object parameter.
            val range = call as RegisterRangeInstruction
            assertEquals(1, range.registerCount)
            assertEquals(native.implementation!!.registerCount - 1, range.startRegister)
            assertEquals("$version: PineDrama's own instructions follow", before.map { it.opcode }, after.drop(1).map { it.opcode })
        }
    }

    @Test
    fun `the Report gate is the one both report builders ask, and the guard answers false in front of it`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classes(apk)
            val found = matches(classes) { method, classDef -> FeedReportButtonGateFingerprint.takes(method, classDef) }
            assertEquals("$version: ${found.map { it.definingClass + "->" + it.name }}", 1, found.size)
            val gate = found.single()
            // The slot that draws the button and the right area that places it both ask this gate.
            val askers = classes.values.flatMap { classDef ->
                classDef.methods.filter { method ->
                    method.implementation?.instructions?.any {
                        it.getReference<MethodReference>()?.let { ref ->
                            ref.definingClass == gate.definingClass && ref.name == gate.name &&
                                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                        } == true
                    } == true
                }.map { it.definingClass }
            }.toSet()
            assertEquals("$version: who asks the gate", setOf(REPORT_VIEW, RIGHT_AREA), askers)

            val before = gate.implementation!!.instructions.toList()
            val guarded = MutableMethod(gate)
            guarded.guardReportGate()
            val after = guarded.implementation!!.instructions.toList()
            assertEquals(
                "$version: the guard",
                listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN),
                after.take(5).map { it.opcode },
            )
            val call = after[0].getReference<MethodReference>()!!
            assertEquals(OVERLAY_CONTROLS, call.definingClass)
            assertEquals("shouldHideReportButton", call.name)
            assertEquals("Z", call.returnType)
            assertTrue(call.parameterTypes.isEmpty())
            assertEquals(0, (after[1] as OneRegisterInstruction).registerA)
            assertEquals(0, (after[4] as OneRegisterInstruction).registerA)
            assertTrue("$version: v0 is a local", gate.implementation!!.registerCount > 0)
            assertEquals(before.map { it.opcode }, after.takeLast(before.size).map { it.opcode })
        }
    }

    @Test
    fun `the badge renderer's copy of the anchors goes through the filter and the video keeps its own`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classes(apk)
            val found = matches(classes) { method, classDef -> LocationBadgeListFingerprint.takes(method, classDef) }
            assertEquals("$version: ${found.map { it.definingClass + "->" + it.name }}", 1, found.size)
            val native = found.single()
            val before = native.implementation!!.instructions.toList()
            val getter = before.indexOfFirst {
                it.getReference<MethodReference>()?.let { ref -> ref.definingClass == OVERLAY_AWEME && ref.name == "getAnchors" } == true
            }
            val register = (before[getter + 1] as OneRegisterInstruction).registerA
            assertEquals(getter + 2, locationBadgeHookIndex(native))

            val hooked = MutableMethod(native)
            hooked.resolveLocationBadgeList()()
            val after = hooked.implementation!!.instructions.toList()
            val at = getter + 2
            assertEquals("$version: the filter", Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
            val call = after[at].getReference<MethodReference>()!!
            assertEquals(LOCATION_BADGES, call.definingClass)
            assertEquals("visibleAnchors", call.name)
            assertEquals("Ljava/util/List;", call.returnType)
            assertEquals(register, (after[at] as RegisterRangeInstruction).startRegister)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, after[at + 1].opcode)
            assertEquals(register, (after[at + 1] as OneRegisterInstruction).registerA)
            // The getter and the copy PineDrama makes from its answer are left as they were.
            assertEquals(before.take(at).map { it.opcode }, after.take(at).map { it.opcode })
            assertEquals(before.drop(at).map { it.opcode }, after.drop(at + 2).map { it.opcode })
        }
    }

    @Test
    fun `a branch onto the hook point, a missing copy or a moved result are refused`() {
        val lands = badgeList(branchOntoHook = true)
        assertTrue(isLocationBadgeListFactory(lands))
        assertThrows(PatchException::class.java) { locationBadgeHookIndex(lands) }
        val clean = badgeList(branchOntoHook = false)
        assertEquals(3, locationBadgeHookIndex(clean))
        assertFalse("a list that isn't copied", isLocationBadgeListFactory(badgeList(branchOntoHook = false, copy = false)))
        assertFalse("a static method", isLocationBadgeListFactory(badgeList(branchOntoHook = false, flags = AccessFlags.STATIC.value)))
    }

    @Test
    fun `only a static no-argument boolean that reads the key is the Report gate`() {
        fun gate(flags: Int, returns: String, key: String) = ImmutableMethod(
            "LX/gate;", "LIZ", listOf(), returns, flags, null, null,
            ImmutableMethodImplementation(2, listOf(
                ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(key)),
                ImmutableInstruction11x(Opcode.RETURN, 1),
            ), null, null),
        )
        assertTrue(isFeedReportButtonGate(gate(AccessFlags.STATIC.value, "Z", FEED_REPORT_GATE_KEY)))
        assertFalse(isFeedReportButtonGate(gate(0, "Z", FEED_REPORT_GATE_KEY)))
        assertFalse(isFeedReportButtonGate(gate(AccessFlags.STATIC.value, "V", FEED_REPORT_GATE_KEY)))
        assertFalse(isFeedReportButtonGate(gate(AccessFlags.STATIC.value, "Z", "id_hide_report")))
    }

    private fun MutableMethod.guardReportGate() = hideReportButton()

    /**
     * A lambda shaped like 48.3.3's: read the multi-tag slot, call getAnchors, copy the answer.
     * Index 3, right after the result, is where the hook goes. With [branchOntoHook] a goto
     * further down lands there, which would skip the filter.
     */
    private fun badgeList(branchOntoHook: Boolean, copy: Boolean = true, flags: Int = 0): Method =
        MutableMethod(
            ImmutableMethod(
                "LX/badges;", "invoke", listOf(), "Ljava/lang/Object;", flags,
                null, null, ImmutableMethodImplementation(5, emptyList(), null, null),
            ),
        ).apply {
            val copier = if (copy) "Ljava/util/Collection;" else "I"
            addInstructions(
                0,
                listOf(
                    "iget-object v1, v4, $MULTI_TAG->LIZ:$OVERLAY_AWEME",
                    "invoke-virtual {v1}, $OVERLAY_AWEME->getAnchors()Ljava/util/List;",
                    "move-result-object v0",
                    ":hook",
                    "new-instance v2, Ljava/util/ArrayList;",
                    "invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>($copier)V",
                    if (branchOntoHook) "goto :hook" else "nop",
                    "invoke-virtual {v3}, Lcom/ss/android/ugc/aweme/feed/model/AnchorCommonStruct;->getComponentKey()Ljava/lang/String;",
                    "return-object v2",
                ).joinToString("\n"),
            )
        }

    private fun classes(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val out = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) out.putIfAbsent(classDef.type, classDef)
        }
        return out
    }

    private fun matches(classes: Map<String, ClassDef>, take: (Method, ClassDef) -> Boolean): List<Method> =
        classes.values.flatMap { classDef -> classDef.methods.filter { take(it, classDef) } }
}
