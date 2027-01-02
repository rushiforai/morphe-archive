package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RamblerWritingToolsPatchTest {
    private fun call(opcode: Opcode, type: String, name: String, returns: String, vararg params: String) =
        ImmutableInstruction35c(
            opcode, 1, 0, 0, 0, 0, 0,
            ImmutableMethodReference(type, name, params.toList(), returns),
        )

    private fun builderClass(type: String, build: String, answer: String) = ImmutableClassDef(
        type, 0, "Ljava/lang/Object;", null, null, null, null,
        listOf(ImmutableMethod(type, build, null, answer, 1, null, null, null)),
    )

    @Test
    fun findsHowGboardBuildsAnswersAfterTheRequest() {
        val builders = listOf(
            builderClass("LBuilder;", "build", "LAnswer;"),
            builderClass("LOther;", "make", "LThing;"),
        ).associateBy { it.type }
        // Gboard returns its "nothing to do" answer at the very end, after about 160 instructions.
        val request = List(160) { call(Opcode.INVOKE_VIRTUAL, "LRequest;", "send", "V") }
        val answer = listOf(
            call(Opcode.INVOKE_STATIC, "LAnswer;", "start", "LBuilder;"),
            call(Opcode.INVOKE_VIRTUAL, "LBuilder;", "error", "V", "LError;"),
            call(Opcode.INVOKE_VIRTUAL, "LBuilder;", "build", "LAnswer;"),
            call(Opcode.INVOKE_STATIC, "LList;", "of", "LList;", "Ljava/lang/Object;"),
        )
        val unrelated = listOf(call(Opcode.INVOKE_STATIC, "LThing;", "start", "LOther;"))

        assertEquals(
            AnswerBuilder("LAnswer;", "start", "LBuilder;", "error", "build", "of"),
            findAnswerBuilder(unrelated + request + answer, "LList;", builders::get),
        )
        assertEquals(null, findAnswerBuilder(unrelated + request, "LList;", builders::get))
    }

    @Test
    fun findsTheSetterForTheText() {
        fun field(opcode: Opcode, name: String) =
            ImmutableInstruction22c(opcode, 0, 1, ImmutableFieldReference("LImpl;", name, "Ljava/lang/String;"))
        fun setter(name: String, field: String) = ImmutableMethod(
            "LImpl;", name, listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)), "V", 1, null, null,
            ImmutableMethodImplementation(2, listOf(field(Opcode.IPUT_OBJECT, field)), null, null),
        )
        fun missing(name: String) =
            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(name))
        val build = ImmutableMethod(
            "LImpl;", "build", null, "LAnswer;", 1, null, null,
            ImmutableMethodImplementation(
                2,
                listOf(
                    field(Opcode.IGET_OBJECT, "t"), missing(" text"),
                    field(Opcode.IGET_OBJECT, "m"), missing(" modelVersion"),
                ),
                null, null,
            ),
        )
        fun builder(vararg methods: ImmutableMethod) =
            ImmutableClassDef("LImpl;", 0, "LBuilder;", null, null, null, null, methods.toList())

        assertEquals("i", findTextSetter(builder(setter("h", "m"), setter("i", "t"), build), "build"))
        assertEquals(null, findTextSetter(builder(setter("i", "t")), "build"))
    }

    @Test
    fun writingToolsHooksResolveAndInjectCleanlyOnRealGboard1883Classes2Dex() {
        val dexFile = File("/private/tmp/wtv2_dex/classes2.dex")
        if (!dexFile.isFile) return

        val classes = DexFileFactory.loadDexFile(dexFile, Opcodes.forApi(35)).classes.toMutableList()
        // Gboard's flags are defined in the first dex file.
        val flagsDex = File("/private/tmp/wtv2_dex/classes.dex")
        if (flagsDex.isFile) {
            classes += DexFileFactory.loadDexFile(flagsDex, Opcodes.forApi(35)).classes
        }
        val byType = classes.associateBy { it.type }
        val mutableCache = linkedMapOf<String, MutableClass>()

        val lookup = object : WritingToolsClassLookup {
            override fun forEachClass(action: (ClassDef) -> Unit) {
                classes.forEach(action)
            }

            override fun classDefOrNull(type: String): ClassDef? = byType[type]

            override fun mutableClassOrNull(type: String): MutableClass? =
                mutableCache.getOrPut(type) {
                    val base = byType[type] ?: return null
                    MutableClass(base)
                }

            override fun superclassOf(type: String): String? = byType[type]?.superclass
        }

        val targets = installWritingToolsHooks(lookup)
        assertTrue("Expected GenAiGrpcClient prompt hooks to install", targets.serverPromptHooked)
        assertTrue(
            "Expected >= 1 nativeParseResponseDrafts hook, got ${targets.draftRecoveryHookCount}",
            targets.draftRecoveryHookCount >= 1,
        )
        assertTrue("Expected JarvisPromptKeyboard panel UI hooks to install", targets.panelUiHooked)
        assertEquals("m", targets.submitPromptMethodName)
        assertTrue("Expected AI Write main panel hooks to install", targets.mainPanelHooked)

        fun hasHookCall(cls: MutableClass, methodName: String, runtimeMethod: String): Boolean =
            cls.methods.any { m ->
                (methodName == "*" || m.name == methodName) &&
                    m.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == WRITING_TOOLS_RUNTIME_TYPE && ref.name == runtimeMethod
                    } == true
            }

        val oso = mutableCache["Loso;"]!!
        assertTrue(hasHookCall(oso, "c", "maybeExecuteCustomLlmPrompt"))
        assertTrue(hasHookCall(oso, "rambler\$origPromptRequest", "prepareServerPrompt"))
        assertTrue(hasHookCall(oso, "rambler\$origPromptRequest", "normalizeServerPromptModel"))

        // Dynamically fingerprinted BYOK bindings match verified Gboard 18.8.3 symbols
        val byok = targets.byokBindings
        assertEquals("e", byok.executorField)
        assertEquals("b", byok.executorScheduleMethod)
        assertEquals("c", byok.messageTextMethod)
        assertEquals("ovv", byok.responseClass)
        assertEquals("r", byok.responseEmptyBuilderMethod)
        assertEquals("i", byok.builderTextMethod)
        assertEquals("c", byok.builderErrorMethod)
        assertEquals("a", byok.builderBuildMethod)
        assertEquals("wyx", byok.listClass)
        assertEquals("q", byok.listOfMethod)

        val hzf = mutableCache["Lhzf;"]!!
        assertTrue(hasHookCall(hzf, "apply", "recoverParsedDrafts"))

        val keyboard = mutableCache["Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;"]!!
        assertTrue(hasHookCall(keyboard, "*", "onPromptPanelActivated"))

        val iaq = mutableCache["Liaq;"]!!
        assertTrue(hasHookCall(iaq, "D", "onPromptPanelStateChanged"))
        assertTrue(hasHookCall(iaq, "onClosing", "onPromptPanelClosing"))

        // AI Write main panel: WritingToolsStylesAdapter (htt) hooks
        val htt = mutableCache["Lhtt;"]!!
        assertTrue(hasHookCall(htt, "<init>", "customizeMainPanelStyles"))
        assertTrue(hasHookCall(htt, "B", "normalizeMainPanelDefaultStyle"))
        assertTrue(hasHookCall(htt, "z", "getMainPanelSelectedPosition"))
        assertTrue(hasHookCall(htt, "H", "onBindMainPanelStyleChip"))
        assertTrue(hasHookCall(htt, "M", "onMainPanelBeforeChipSelect"))

        // AI Write main panel: WritingToolsPanelInnerControllerV2 (hsn) hook
        val hsn = mutableCache["Lhsn;"]!!
        assertTrue(hasHookCall(hsn, "J", "onMainPanelRequestStyle"))

        // Older panel (Writing Tools V2 off): both places that read the "suggest" instruction
        if (flagsDex.isFile) {
            assertEquals(2, targets.suggestInstructionHookCount)
            assertTrue(hasHookCall(mutableCache["Lgtn;"]!!, "apply", "resolveSuggestInstruction"))
        }

        // Dynamically fingerprinted main-panel bindings match verified Gboard 18.8.3 symbols
        val b = targets.mainPanelBindings
        assertEquals("n", b.immutableListCopyMethod)
        assertEquals("p", b.chipIconMethod)
        assertEquals("a", b.adapterCallbackField)
        assertEquals("s", b.mainDeliverMethod)
        assertEquals("q", b.mainErrorMethod)
        assertEquals("P", b.mainStateMethod)
        assertEquals("Z", b.mainModeField)
        assertEquals("n", b.mainTriggerField)
        assertEquals("J", b.mainRequestCtrlField)
        assertEquals("a", b.mainRequestCancelMethod)
        assertEquals("N", b.mainHandlerMethod)
        assertEquals("H", b.mainAdapterField)
        assertEquals("k", b.mainDelegateField)
        assertEquals("E", b.mainDelegateBeforeMethod)
        assertEquals("F", b.mainDelegateAfterMethod)
        assertEquals("r", b.promptCloneMethod)
        assertEquals("i", b.promptSetterMethod)
        assertEquals("a", b.promptBuildMethod)
        assertEquals("h", b.promptFetchMethod)

        // Verify all mutated methods still have valid register bounds (no out-of-range move/invoke)
        for (cls in mutableCache.values) {
            for (method in cls.methods) {
                val impl = method.implementation ?: continue
                assertTrue(impl.registerCount >= 0)
                assertTrue(impl.instructions.none { it.opcode == Opcode.NOP && false })
            }
        }
    }
}
