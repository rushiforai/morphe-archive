package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.firstInvokedMethod
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.instructionDump
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.signature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HookTransformationTest {
    private fun freshIndex() = ListClassIndex(DexTestSupport.assemble(*SyntheticGboard.all().toTypedArray()))

    @Test
    fun resolverFindsEveryTargetFromStableAnchorsOnly() {
        val t = DynamicResolver.resolveAll(freshIndex())
        assertEquals("Lfhv;", t.agentic.extensionClass.type)
        assertEquals("C()Z", t.agentic.triggerMethod.signature())
        assertEquals("I(Landroid/view/inputmethod/EditorInfo;)V", t.agentic.activateMethod.signature())
        assertEquals("hj()V", t.agentic.deactivateMethod!!.signature())
        assertEquals("b", t.agentic.contextField)
        assertEquals("c", t.agentic.uiManagerField)
        assertEquals("h", t.agentic.uiStateGetter)
        val ic = t.inputConnection
        assertEquals("Lpcn;", ic.pcnType)
        assertEquals("Lpcg;", ic.wrapperImplType)
        assertEquals("u", ic.providerMethod)
        assertEquals("q", ic.commitText)
        assertEquals("E", ic.setComposingText)
        assertEquals("u", ic.finishComposingText)
        assertEquals("L", ic.textBeforeCursor)
        assertEquals("K", ic.textAfterCursor)
        assertEquals("J", ic.selectedText)
        assertEquals("k", ic.editorInfo)
        assertEquals("I", t.preference.performClickMethod.name)
        assertEquals("j", t.preference.contextField)
        assertEquals("s", t.preference.intentField)
        val n = t.nativeUi!!
        assertEquals("Lfkj;", n.uiManagerType)
        assertEquals("Lfkw;", n.stateEnumType)
        assertEquals("x", n.setStateMethod) // not s(fkw) (store only) nor q() (onStartRecognition)
        assertEquals("w", n.speechLevelMethod) // not A(ILjava/lang/Runnable;)
        assertEquals("x()V", n.abortMethod!!.signature())
        val v = Hooks.configValues(t)
        assertEquals("fkw", v["UI_STATE_CLASS"])
        assertEquals("x", v["UI_MANAGER_SET_STATE_METHOD"])
        assertEquals("w", v["UI_MANAGER_SPEECH_LEVEL_METHOD"])
        assertEquals("x", v["AGENTIC_ABORT_METHOD"])
    }

    @Test
    fun nativeUiIsOptionalAndNeverBreaksThePatchOnUnrecognizedBuilds() {
        // Enum without PROCESSING → no native UI, no abort hook, everything else still resolves.
        val noProcessing = ListClassIndex(DexTestSupport.assemble(*SyntheticGboard.with(
            uiState = SyntheticGboard.uiState(listOf("IDLING", "WAITING", "LISTENING")),
        ).toTypedArray()))
        val t1 = DynamicResolver.resolveAll(noProcessing)
        assertNull(t1.nativeUi)
        assertEquals("C()Z", t1.agentic.triggerMethod.signature())
        val before = t1.agentic.extensionClass.methods.single { it.name == "x" }.instructionDump()
        applyHooks(t1)
        assertEquals(before, t1.agentic.extensionClass.methods.single { it.name == "x" }.instructionDump())
        val v = Hooks.configValues(t1)
        listOf("UI_STATE_CLASS", "UI_MANAGER_SET_STATE_METHOD", "UI_MANAGER_SPEECH_LEVEL_METHOD", "AGENTIC_ABORT_METHOD")
            .forEach { assertEquals(it, "", v[it]) }

        // UI manager without the AgenticDictationUiManager log tag → not trusted → no native UI.
        val untagged = SyntheticGboard.UI_MANAGER.replace(
            "com/google/android/apps/inputmethod/libs/agenticdictation/ui/AgenticDictationUiManager",
            "something/else",
        )
        assertNull(DynamicResolver.resolveAll(
            ListClassIndex(DexTestSupport.assemble(*SyntheticGboard.with(uiManager = untagged).toTypedArray())),
        ).nativeUi)
    }

    @Test
    fun abortHookIsAGuardedEarlyReturnThatFallsThroughToStock() {
        val t = DynamicResolver.resolveAll(freshIndex())
        val abort = t.nativeUi!!.abortMethod!!
        val stockFirst = abort.implementation!!.instructions.first()
        Hooks.installAbortHook(abort)
        val insns = abort.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        val ref = (insns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals(RUNTIME_TYPE, ref.definingClass)
        assertEquals("onAbortVoiceSession", ref.name)
        assertEquals(listOf("Ljava/lang/Object;"), ref.parameterTypes.map { it.toString() })
        assertEquals("Z", ref.returnType)
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)
        assertSame(stockFirst, insns[4])
        val rt = DexTestSupport.roundTrip(t.agentic.extensionClass)
        DexTestSupport.assertBranchesValid(rt)
        val branch = rt.methods.single { it.name == "x" }.implementation!!.instructions.toList()[2] as Instruction21t
        // if-eqz(2) + return-void(1) → lands on the stock first instruction.
        assertEquals(3, branch.codeOffset)
    }

    @Test
    fun triggerHookIsAGuardedEarlyReturnThatFallsThroughToStock() {
        val t = DynamicResolver.resolveAll(freshIndex())
        val stockFirst = t.agentic.triggerMethod.implementation!!.instructions.first()
        Hooks.installTriggerHook(t.agentic.triggerMethod)
        val insns = t.agentic.triggerMethod.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        val ref = (insns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals(RUNTIME_TYPE, ref.definingClass)
        assertEquals("interceptTrigger", ref.name)
        assertEquals("Z", ref.returnType)
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(Opcode.CONST_4, insns[3].opcode)
        assertEquals(Opcode.RETURN, insns[4].opcode)
        // The if-eqz lands exactly on the untouched stock first instruction.
        assertSame(stockFirst, insns[5])
        val roundTripped = DexTestSupport.roundTrip(t.agentic.extensionClass)
        DexTestSupport.assertBranchesValid(roundTripped)
        val c = roundTripped.methods.single { it.name == "C" }
        val branch = c.implementation!!.instructions.toList()[2] as Instruction21t
        // invoke/range(3) + move-result(1) + if-eqz(2) + const/4(1) + return(1) = 8 code units.
        assertEquals(8 - 4, branch.codeOffset)
    }

    @Test
    fun observeOnlyHooksUseRangeInvokesSoHighRegisterMethodsVerify() {
        val t = DynamicResolver.resolveAll(freshIndex())
        Hooks.installActivateHook(t.agentic.activateMethod)
        Hooks.installDeactivateHook(t.agentic.deactivateMethod!!)
        val act = t.agentic.activateMethod.implementation!!.instructions.first()
        assertEquals(Opcode.INVOKE_STATIC_RANGE, act.opcode)
        assertEquals("onActivate", ((act as ReferenceInstruction).reference as MethodReference).name)
        val deact = t.agentic.deactivateMethod!!.implementation!!.instructions.first()
        assertEquals("onDeactivate", ((deact as ReferenceInstruction).reference as MethodReference).name)
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(t.agentic.extensionClass))
    }

    @Test
    fun applyHooksIsIdempotent() {
        val t = DynamicResolver.resolveAll(freshIndex())
        applyHooks(t)
        fun sizes() = listOf(t.agentic.triggerMethod, t.agentic.activateMethod, t.agentic.deactivateMethod!!,
            t.preference.performClickMethod, t.nativeUi!!.abortMethod!!).map { it.implementation!!.instructions.size }
        val counts = sizes()
        applyHooks(t)
        assertEquals(counts, sizes())
    }

    @Test
    fun onlyTheFourIntendedMethodsChangeAndGboardWuProtectedMethodsStayByteIdentical() {
        val index = freshIndex()
        val before = index.mutable("Lfhv;").methods.associate { it.signature() to it.instructionDump() }
        val t = DynamicResolver.resolveAll(index)
        applyHooks(t)
        val after = t.agentic.extensionClass.methods.associate { it.signature() to it.instructionDump() }
        val changed = before.keys.filter { before[it] != after[it] }.toSet()
        assertEquals(
            setOf("C()Z", "I(Landroid/view/inputmethod/EditorInfo;)V", "hj()V", "x()V"),
            changed,
        )
        // The native UI controller itself is only called, never modified.
        val ui = index.mutable("Lfkj;")
        assertTrue(ui.methods.none { Hooks.isHooked(it) })
        assertEquals(before["hU()V"], after["hU()V"])
        assertEquals(before.keys, after.keys) // no methods added/renamed on Gboard classes
    }

    // --- Coexistence with Gboard Rambler Enhancements v1.3.8 (both patch orders) ------------

    private fun applyRamblerEnhancementsLikeHooks(t: ResolvedTargets) {
        // Mirrors abotmaker/gboard-rambler-enhancements v1.3.8 RamblerSharedPatches.kt.
        val pc = t.preference.performClickMethod
        pc.addInstructionsWithLabels(
            0,
            """
            invoke-static {p0}, Ldev/abotmaker/ramblerenhancements/RamblerPreferenceLauncher;->maybeLaunch(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :rambler_stock_pref_click
            return-void
            """.trimIndent(),
            ExternalLabel("rambler_stock_pref_click", pc.implementation!!.instructions.first()),
        )
        t.agentic.activateMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, Ldev/abotmaker/ramblerenhancements/RamblerTextPipeline;->onExtensionActivate(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V",
        )
        t.agentic.deactivateMethod!!.addInstructions(
            0,
            "invoke-static {}, Ldev/abotmaker/ramblerenhancements/RamblerLearnedFixesTracker;->onExtensionDeactivate()V",
        )
    }

    private fun assertRamblerEnhancementsResolversStillMatch(cls: MutableClass) {
        // RE resolveAppendSpacingTargets: exactly one invoke-interface (IILjava/lang/CharSequence;)Z.
        val appendCalls = cls.methods.sumOf { m ->
            m.implementation?.instructions?.count { insn ->
                (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let {
                        it.parameterTypes.map { p -> p.toString() } == listOf("I", "I", "Ljava/lang/CharSequence;") &&
                            it.returnType == "Z"
                    }
            } ?: 0
        }
        assertEquals(1, appendCalls)
        // RE resolveSpacebarTriggerTargets / resolveActivateHookTargets / learned-fixes singleOrNull.
        with(DynamicResolver) {
            assertEquals(1, cls.methods.count { it.parameterTypes.isEmpty() && it.returnType == "Z" && it.containsString(TRIGGER_ANCHOR) })
            assertEquals(1, cls.methods.count { it.returnType == "V" && it.containsString(ACTIVATE_ANCHOR) })
            assertEquals(1, cls.methods.count { it.parameterTypes.isEmpty() && it.returnType == "V" && it.containsString(DEACTIVATE_ANCHOR) })
        }
    }

    private fun assertBothPreferenceLaunchersPresent(pc: MutableMethod) {
        val owners = pc.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { r -> r.name == "maybeLaunch" }?.definingClass
        }
        assertEquals(
            setOf(PREF_LAUNCHER_TYPE, "Ldev/abotmaker/ramblerenhancements/RamblerPreferenceLauncher;"),
            owners.toSet(),
        )
        // Each launcher's if-eqz falls through to the next block; stock startActivity is still last.
        val startActivity = pc.implementation!!.instructions.count {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "startActivity"
        }
        assertEquals(1, startActivity)
    }

    @Test
    fun stacksWithRamblerEnhancementsWhenRamblerEnhancementsRunsFirst() {
        val index = freshIndex()
        val reTargets = DynamicResolver.resolveAll(index)
        applyRamblerEnhancementsLikeHooks(reTargets)
        val ours = DynamicResolver.resolveAll(index) // re-resolve on already-modified classes
        assertSame(reTargets.agentic.triggerMethod, ours.agentic.triggerMethod)
        applyHooks(ours)
        assertRamblerEnhancementsResolversStillMatch(ours.agentic.extensionClass)
        assertBothPreferenceLaunchersPresent(ours.preference.performClickMethod)
        val act = ours.agentic.activateMethod.implementation!!.instructions.take(2).map {
            ((it as ReferenceInstruction).reference as MethodReference).name
        }
        assertEquals(listOf("onActivate", "onExtensionActivate"), act)
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(ours.agentic.extensionClass))
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(index.mutable(DynamicResolver.ANDROIDX_PREFERENCE_TYPE)))
    }

    @Test
    fun stacksWithRamblerEnhancementsWhenOursRunsFirst() {
        val index = freshIndex()
        val ours = DynamicResolver.resolveAll(index)
        applyHooks(ours)
        // RE resolves after us and must still find unique targets.
        assertRamblerEnhancementsResolversStillMatch(ours.agentic.extensionClass)
        val reTargets = DynamicResolver.resolveAll(index)
        applyRamblerEnhancementsLikeHooks(reTargets)
        assertBothPreferenceLaunchersPresent(ours.preference.performClickMethod)
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(ours.agentic.extensionClass))
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(index.mutable(DynamicResolver.ANDROIDX_PREFERENCE_TYPE)))
    }

    // --- Coexistence with GboardWu v4.5.0's hU() wrapper (rename + wrapper) ------------------

    private fun applyGboardWuHuWrapper(cls: MutableClass) {
        val hu = cls.methods.single { it.name == "hU" }
        val renamed = ImmutableMethod(cls.type, "morpheRamblerStockhU", hu.parameters, hu.returnType,
            AccessFlags.PRIVATE.value, hu.annotations, hu.hiddenApiRestrictions, hu.implementation).toMutable()
        cls.methods.remove(hu)
        cls.methods.add(renamed)
        val wrapper = ImmutableMethod(cls.type, "hU", emptyList(), "V", hu.accessFlags, emptySet(), emptySet(),
            MutableMethodImplementation(3)).toMutable()
        wrapper.addInstructions(
            0,
            """
            invoke-static {}, Ldev/jason/gboardpatches/extension/rambler/GboardRamblerOfficialSelectionRuntime;->enter()V
            invoke-direct/range {p0 .. p0}, Lfhv;->morpheRamblerStockhU()V
            return-void
            """.trimIndent(),
        )
        cls.methods.add(wrapper)
    }

    @Test
    fun gboardWuHuWrapperComposesInEitherOrderAndIsNeverTouched() {
        // GboardWu first.
        val wuFirst = freshIndex()
        applyGboardWuHuWrapper(wuFirst.mutable("Lfhv;"))
        val huBefore = wuFirst.mutable("Lfhv;").methods.filter { it.name.endsWith("hU") }
            .associate { it.name to it.instructionDump() }
        val t1 = DynamicResolver.resolveAll(wuFirst)
        applyHooks(t1)
        assertEquals(huBefore, t1.agentic.extensionClass.methods.filter { it.name.endsWith("hU") }
            .associate { it.name to it.instructionDump() })
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(t1.agentic.extensionClass))

        // Ours first.
        val oursFirst = freshIndex()
        val t2 = DynamicResolver.resolveAll(oursFirst)
        applyHooks(t2)
        applyGboardWuHuWrapper(t2.agentic.extensionClass)
        val rt = DexTestSupport.roundTrip(t2.agentic.extensionClass)
        DexTestSupport.assertBranchesValid(rt)
        assertNotNull(rt.methods.singleOrNull { it.name == "morpheRamblerStockhU" })
        assertEquals("interceptTrigger", rt.methods.single { it.name == "C" }.firstInvokedMethod()!!.name)
    }

    // --- Config clinit ---------------------------------------------------------------------

    @Test
    fun configClinitIsSynthesizedWithTwoRegistersAndEveryBinding() {
        val classes = DexTestSupport.assemble(SyntheticGboard.CONFIG)
        val config = MutableClass(classes.single())
        assertNull(config.methods.firstOrNull { it.name == "<clinit>" })
        val t = DynamicResolver.resolveAll(freshIndex())
        val values = Hooks.configValues(t)
        Hooks.rewriteConfigClinit(config, values)
        Hooks.rewriteConfigClinit(config, values) // idempotent: replaces, never duplicates
        val rt = DexTestSupport.roundTrip(config)
        val clinits = rt.methods.filter { it.name == "<clinit>" }
        assertEquals(1, clinits.size)
        val impl = clinits.single().implementation!!
        assertEquals(2, impl.registerCount)
        val stored = impl.instructions.mapNotNull { insn ->
            if (insn.opcode == Opcode.SPUT_OBJECT || insn.opcode == Opcode.SPUT_BOOLEAN) {
                ((insn as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.FieldReference).name
            } else {
                null
            }
        }.toSet()
        assertEquals(values.keys + "PATCHED", stored)
        assertEquals("fhv", values["AGENTIC_CLASS"])
        assertEquals("pcn", values["PCN_CLASS"])
        assertTrue(impl.instructions.all { it !is OneRegisterInstruction || it.registerA < 2 })
    }
}
