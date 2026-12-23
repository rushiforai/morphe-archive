package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private fun isTabModelImplInit(params: List<CharSequence>): Boolean =
    params.size >= 8 &&
        params.firstOrNull()?.toString() == "Lorg/chromium/chrome/browser/profiles/Profile;" &&
        params.lastOrNull()?.toString() == "Z" &&
        params.any { it.toString() == "Lorg/chromium/chrome/browser/tab_ui/TabContentManager;" }

internal object TabModelImplInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> isTabModelImplInit(method.parameterTypes) },
)

internal object IncognitoModelInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            (insn.opcode == Opcode.INVOKE_DIRECT_RANGE || insn.opcode == Opcode.INVOKE_DIRECT) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.name == "<init>" && isTabModelImplInit(ref.parameterTypes)
                } == true
        } == true
    },
)

internal object TabModelSelectorInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/chromium/chrome/browser/tab_ui/TabContentManager;"),
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Landroid/content/Context;" }
    },
)

internal object UndoBarPendingClosureFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;", "Z", "I"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.returnType == "Lorg/chromium/chrome/browser/tabmodel/TabModel;" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0].toString() == "Z"
                } == true
        } == true
    },
)

internal object UndoSnackbarShowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Bare.Appearance.Snackbars"),
)

internal object UndoChromeTabbedActivityFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
)

@Suppress("unused")
val incognitoUndoPatch = bytecodePatch(
    name = "Undo close tab (Regular & Incognito)",
    description = "Shows the Undo snackbar when closing tabs in both Regular and Incognito modes.",
    default = false,
) {
    execute {
        // 1. Wymuś supportUndo = true przy tworzeniu TabModelImpl w trybie Incognito
        val tabModelImplClass = TabModelImplInitFingerprint.classDef
        val tabModelImplType = tabModelImplClass.type

        val initMethod = IncognitoModelInitFingerprint.method
        val initInstructions = initMethod.instructions.toList()
        val tabModelInitIndex = initInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == tabModelImplType && it.name == "<init>"
                } == true
        }

        if (tabModelInitIndex != -1) {
            val rangeInstr = initInstructions[tabModelInitIndex] as RegisterRangeInstruction
            val lastArgReg = rangeInstr.startRegister + rangeInstr.registerCount - 1
            initMethod.addInstructions(
                tabModelInitIndex,
                """
                    const/16 v$lastArgReg, 0x1
                """.trimIndent(),
            )
        }

        // 2. Zwróć false dla pierwszego Profile.isOffTheRecord() w konstruktorze TabModelImpl
        val tabModelInitMethod = TabModelImplInitFingerprint.method
        val tabModelInitInsns = tabModelInitMethod.instructions.toList()
        val isOffTheRecordIndex = tabModelInitInsns.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Lorg/chromium/chrome/browser/profiles/Profile;" &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "Z"
                } == true
        }

        if (isOffTheRecordIndex != -1 && isOffTheRecordIndex + 1 < tabModelInitInsns.size) {
            val moveResultIndex = isOffTheRecordIndex + 1
            if (tabModelInitInsns[moveResultIndex].opcode == Opcode.MOVE_RESULT) {
                val reg = (tabModelInitInsns[moveResultIndex] as OneRegisterInstruction).registerA
                tabModelInitMethod.addInstructions(
                    moveResultIndex + 1,
                    """
                        const/4 v$reg, 0x0
                    """.trimIndent(),
                )
            }
        }

        // 3. Wymuś włączenie snackbarów ("Bare.Appearance.Snackbars")
        val snackbarMethod = UndoSnackbarShowFingerprint.method
        val snackbarInstructions = snackbarMethod.instructions.toList()
        val prefStringIndex = snackbarInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "Bare.Appearance.Snackbars"
        }

        if (prefStringIndex != -1) {
            val moveResultIndex = (prefStringIndex until snackbarInstructions.size).firstOrNull { idx ->
                snackbarInstructions[idx].opcode == Opcode.MOVE_RESULT
            }
            if (moveResultIndex != null) {
                val reg = (snackbarInstructions[moveResultIndex] as OneRegisterInstruction).registerA
                snackbarMethod.addInstructions(
                    moveResultIndex + 1,
                    """
                        const/4 v$reg, 0x1
                    """.trimIndent(),
                )
            }
        }

        // 4. Wykryj klasy i pola dla UndoBarController, TabModelObserver i TabModelSelectorBase
        val selectorClass = TabModelSelectorInitFingerprint.classDef
        val selectorType = selectorClass.type
        val selectorInitMethod = TabModelSelectorInitFingerprint.method
        val contextField = selectorClass.fields.first { it.type == "Landroid/content/Context;" }

        val undoObserverClass = UndoBarPendingClosureFingerprint.classDef
        val undoObserverType = undoObserverClass.type
        val candidateObserverTypes = buildSet {
            addAll(undoObserverClass.interfaces)
            undoObserverClass.superclass?.let { if (it != "Ljava/lang/Object;") add(it) }
        }
        if (candidateObserverTypes.isEmpty()) {
            error("IncognitoUndo: brak interfejsu TabModelObserver na $undoObserverType")
        }

        val pendingClosureMethod = UndoBarPendingClosureFingerprint.method
        val pendingInstructions = pendingClosureMethod.instructions.toList()
        val getModelIndex = pendingInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.returnType == "Lorg/chromium/chrome/browser/tabmodel/TabModel;" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0].toString() == "Z"
                } == true
        }
        if (getModelIndex == -1) {
            error("IncognitoUndo: nie znaleziono getModel(Z) w $undoObserverType")
        }

        val getModelRef = (pendingInstructions[getModelIndex] as ReferenceInstruction).reference as MethodReference
        val selectorBaseType = getModelRef.definingClass
        val getModelMethodName = getModelRef.name

        val selectorBaseClass = object : Fingerprint(definingClass = selectorBaseType) {}.classDef
        val getCurrentModelMethod = selectorBaseClass.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "Lorg/chromium/chrome/browser/tabmodel/TabModel;"
        } ?: error("IncognitoUndo: nie znaleziono getCurrentModel() w $selectorBaseType")

        val ctaClass = UndoChromeTabbedActivityFingerprint.classDef
        val ctaFieldTypes = ctaClass.fields.map { it.type }.toSet()
        val undoControllerType = undoObserverClass.fields.firstOrNull { it.type in ctaFieldTypes }?.type
            ?: error("IncognitoUndo: nie znaleziono typu UndoBarController między ChromeTabbedActivity a $undoObserverType")
        val ctaUndoControllerField = ctaClass.fields.first { it.type == undoControllerType }

        val undoControllerClass = object : Fingerprint(definingClass = undoControllerType) {}.classDef
        val controllerObserverField = undoControllerClass.fields.firstOrNull { it.type == undoObserverType }
            ?: error("IncognitoUndo: nie znaleziono pola $undoObserverType w $undoControllerType")

        fun findAddObserverRef(insns: Iterable<Instruction>): MethodReference? =
            insns.filter {
                it.opcode == Opcode.INVOKE_INTERFACE ||
                    it.opcode == Opcode.INVOKE_INTERFACE_RANGE ||
                    it.opcode == Opcode.INVOKE_VIRTUAL ||
                    it.opcode == Opcode.INVOKE_VIRTUAL_RANGE
            }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull { ref ->
                    (ref.definingClass == "Lorg/chromium/chrome/browser/tabmodel/TabModel;" ||
                        ref.definingClass == tabModelImplType) &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() in candidateObserverTypes
                }

        // Wykryj TabModel.addObserver(TabModelObserver) z ensureTabModelImpl (Incognito) lub z selektora/kontrolera
        val addObserverRef = findAddObserverRef(initInstructions)
            ?: findAddObserverRef(selectorInitMethod.instructions)
            ?: selectorBaseClass.methods.firstNotNullOfOrNull { method ->
                method.implementation?.instructions?.let { findAddObserverRef(it) }
            }
            ?: undoControllerClass.methods
                .filterNot { it.name.contains("destroy", ignoreCase = true) }
                .firstNotNullOfOrNull { method ->
                    method.implementation?.instructions?.let { findAddObserverRef(it) }
                }
            ?: error("IncognitoUndo: nie znaleziono addObserver($candidateObserverTypes) na TabModel")

        val addObserverMethodName = addObserverRef.name
        val observerInterfaceType = addObserverRef.parameterTypes[0].toString()

        // 5. Podepnij obserwator UndoBar do obu modeli (Regular + Incognito)
        val attachHelper = ImmutableMethod(
            selectorType,
            "attachUndoObservers",
            listOf(ImmutableMethodParameter(selectorType, null, "selector")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        attachHelper.addInstructions(
            0,
            """
                iget-object v0, p0, $selectorType->${contextField.name}:Landroid/content/Context;
                instance-of v1, v0, Lorg/chromium/chrome/browser/ChromeTabbedActivity;
                if-eqz v1, :end_attach
                check-cast v0, Lorg/chromium/chrome/browser/ChromeTabbedActivity;
                iget-object v0, v0, Lorg/chromium/chrome/browser/ChromeTabbedActivity;->${ctaUndoControllerField.name}:$undoControllerType
                if-eqz v0, :end_attach
                iget-object v0, v0, $undoControllerType->${controllerObserverField.name}:$undoObserverType
                if-eqz v0, :end_attach
                const/4 v1, 0x0
                invoke-virtual { p0, v1 }, $selectorBaseType->$getModelMethodName(Z)Lorg/chromium/chrome/browser/tabmodel/TabModel;
                move-result-object v1
                if-eqz v1, :attach_incognito
                invoke-interface { v1, v0 }, Lorg/chromium/chrome/browser/tabmodel/TabModel;->$addObserverMethodName($observerInterfaceType)V
                :attach_incognito
                const/4 v1, 0x1
                invoke-virtual { p0, v1 }, $selectorBaseType->$getModelMethodName(Z)Lorg/chromium/chrome/browser/tabmodel/TabModel;
                move-result-object v1
                if-eqz v1, :end_attach
                invoke-interface { v1, v0 }, Lorg/chromium/chrome/browser/tabmodel/TabModel;->$addObserverMethodName($observerInterfaceType)V
                :end_attach
                return-void
            """.trimIndent(),
        )

        selectorClass.methods.add(attachHelper)

        selectorInitMethod.addInstructions(
            selectorInitMethod.instructions.count() - 1,
            """
                invoke-static/range { p0 .. p0 }, $selectorType->attachUndoObservers($selectorType)V
            """.trimIndent(),
        )

        // 6. W UndoBarPendingClosure zamień getModel(false) na getCurrentModel()
        val reg = when (val insn = pendingInstructions[getModelIndex]) {
            is FiveRegisterInstruction -> insn.registerC
            is RegisterRangeInstruction -> insn.startRegister
            else -> error("IncognitoUndo: nieobsługiwany typ instrukcji getModel")
        }
        pendingClosureMethod.replaceInstruction(
            getModelIndex,
            "invoke-virtual { v$reg }, $selectorBaseType->${getCurrentModelMethod.name}()Lorg/chromium/chrome/browser/tabmodel/TabModel;",
        )
    }
}
