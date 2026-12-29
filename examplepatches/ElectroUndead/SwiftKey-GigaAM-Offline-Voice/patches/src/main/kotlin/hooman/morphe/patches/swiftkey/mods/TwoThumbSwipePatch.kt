package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.builder.instruction.BuilderArrayPayload
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/TwoThumbSwipe;"
private const val EXTENSION_KEYBOARD_VIEW_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/TwoThumbSwipe\$KeyboardView;"
private const val EXTENSION_MODE_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/TwoThumbMode;"
private const val EXTENSION_INPUT_MODEL_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/TwoThumbMode\$InputModel;"
private const val EXTENSION_KEY_FEEDBACK_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/TwoThumbSwipe\$KeyFeedback;"
private const val EXTENSION_VOCAB_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/VocabBridge;"
private const val EXTENSION_DATA_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/twothumb/NintypeData;"

private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val RECT_F = "Landroid/graphics/RectF;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val OBJECT = "Ljava/lang/Object;"
private const val PREDICTIONS = "Lcom/microsoft/fluency/Predictions;"
private const val PREDICTION = "Lcom/microsoft/fluency/Prediction;"
private const val TRAINER = "Lcom/microsoft/fluency/Trainer;"
private const val KEYBOARD_SERVICE = "Lcom/touchtype/KeyboardService;"

// Data files the engine reads, bundled in the patches jar under swiftkey/nintype/, in the order of
// TwoThumbSwipe.DATA_FILES. They ship in the dex rather than the APK's assets, so the patch needs no
// resource changes (the extension writes them to storage on first start).
private val NINTYPE_FILES = listOf(
    "e2e/BOOT.json",
    "e2e/moopad_boot.bin",
    "e2e_search_boot.json",
    "trie/english/english.nbipack",
)

private val Instruction.fieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.stringRef get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private val Instruction.typeRef get() = (this as? ReferenceInstruction)?.reference as? TypeReference

private fun Instruction.isInvokeTT() =
    opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_VIRTUAL

private fun Instruction.invokeMnemonicTT() =
    if (opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"

// The base keyboard view (every key layout extends it) converts a normalised point to pixels.
private object TraceKeyboardViewPoint : Fingerprint(
    returnType = "Landroid/graphics/Point;",
    parameters = listOf("Landroid/graphics/PointF;"),
    strings = listOf("virtualPoint"),
)

// A key of the layout. Its toString keeps the original layout, which anchors the class.
private object TraceKeyToString : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf(" { Content: ", ", Area: "),
)

// The input model's onFlowComplete(breadcrumb, top candidate, secondary candidate).
private object TraceFlowComplete : Fingerprint(
    returnType = "V",
    strings = listOf("onFlowComplete"),
)

// The main keyboard view (the one that delegates pointers to other key views).
private object TraceMainKeyboardSetter : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method.name.startsWith("setOnboardingCoachmarkDisplayer") },
)

// The candidate update callable (runs on Fluency's thread).
private object TraceUpdateCandidates : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("UpdateCandidatesCallable"),
)

// SwiftKey's "add to user model" Fluency task.
private object TraceAddToUserModel : Fingerprint(
    strings = listOf("User model must be writable when calling addToUserModel"),
)

// The bar's candidate tap: onPredictionSelected(breadcrumb, candidate, commit origin, position).
private object TracePredictionSelected : Fingerprint(
    returnType = "V",
    strings = listOf("onPredictionSelected"),
)

// SwiftKey's long-press delegate: its constructor's argument check keeps this message.
private object TraceLongPressDelegate : Fingerprint(
    name = "<init>",
    strings = listOf("LongPressDelegate invalid timeout (must be > 0)"),
)

/**
 * Replaces the extension's NintypeData.file(I)[B stub with one that builds file i's bytes from an
 * array payload (fill-array-data), which has no size limit in a dex.
 */
private fun BytecodePatchContext.addNintypeData() {
    val dataClass = mutableClassDefBy(EXTENSION_DATA_DESCRIPTOR)
    val stub = dataClass.methods.singleOrNull { it.name == "file" }
        ?: throw PatchException("Could not find NintypeData.file")
    val files = NINTYPE_FILES.map { name ->
        object {}.javaClass.classLoader.getResourceAsStream("swiftkey/nintype/$name")?.use { it.readBytes() }
            ?: throw PatchException("Missing bundled resource swiftkey/nintype/$name")
    }
    // v0 the array, v1 the index being tested, v2 (p0) the index asked for.
    val builder = MethodImplementationBuilder(3)
    files.forEachIndexed { index, bytes ->
        builder.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 1, index))
        builder.addInstruction(BuilderInstruction22t(Opcode.IF_NE, 2, 1, builder.getLabel("next_$index")))
        builder.addInstruction(BuilderInstruction31i(Opcode.CONST, 0, bytes.size))
        builder.addInstruction(BuilderInstruction22c(Opcode.NEW_ARRAY, 0, 0, ImmutableTypeReference("[B")))
        builder.addInstruction(BuilderInstruction31t(Opcode.FILL_ARRAY_DATA, 0, builder.getLabel("data_$index")))
        builder.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
        builder.addLabel("next_$index")
    }
    builder.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
    builder.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
    files.forEachIndexed { index, bytes ->
        builder.addLabel("data_$index")
        builder.addInstruction(BuilderArrayPayload(1, bytes.map { it as Number }))
    }
    dataClass.methods.remove(stub)
    dataClass.methods.add(
        MutableMethod(
            ImmutableMethod(
                dataClass.type,
                stub.name,
                stub.parameters.map { ImmutableMethodParameter(it.type, emptySet(), null) },
                stub.returnType,
                stub.accessFlags,
                emptySet(),
                emptySet(),
                builder.methodImplementation,
            ),
        ),
    )
}

@Suppress("unused")
val twoThumbSwipePatch = bytecodePatch(
    name = "Two-finger input",
    description = "Two-finger input mode: Nintype-style input (a port of its decoder) on SwiftKey letter keys — taps and swipes with either thumb, toggled by a button on the toolbar or in Settings → Mod settings. When off, stock SwiftKey.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    dependsOn(modsToolbarPatch)

    extendWith("extensions/swiftkey.mpe")

    execute {
        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find TwoThumbSwipe.isPatchEnabled()")

        addNintypeData()

        // Snapshot of every class for the read-only searches below (mirrors the upstream scan).
        val allClasses = mutableListOf<ClassDef>()
        classDefForEach { allClasses += it }
        fun classByType(type: String) = allClasses.firstOrNull { it.type == type }

        // 1. Start: load the engine in the background; commit an open word when the keyboard goes
        // away; save the learned state when the keyboard service goes away.
        val keyboardService = mutableClassDefBy(KEYBOARD_SERVICE)
        keyboardService.methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->init(Landroid/content/Context;)V",
        )
        keyboardService.methods.single {
            it.name == "onFinishInputView" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                it.returnType == "V"
        }.addInstructions(0, "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->onKeyboardHidden()V")
        keyboardService.methods.single {
            it.name == "onDestroy" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(0, "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->onDestroy()V")

        // Toolbar button "Two-finger swipe" (id in TwoThumbMode.TOOLBAR_ITEM_ID).
        registerToolbarItem("addTwoThumb")

        // 2. Geometry: key list, key area and label on the base keyboard view (all key layouts).
        val keyboardViewClass = mutableClassDefBy(TraceKeyboardViewPoint.method.definingClass)
        val keyboardViewType = keyboardViewClass.type
        val onDrawInstructions = keyboardViewClass.methods.singleOrNull {
            it.name == "onDraw" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
        }?.instructions?.toList() ?: throw PatchException("Could not find the keyboard view's onDraw method")

        fun onDrawInstruction(description: String, predicate: (Instruction) -> Boolean) =
            onDrawInstructions.firstOrNull(predicate)
                ?: throw PatchException("Could not find the $description in the keyboard view's onDraw")

        val keyListIndex = onDrawInstructions.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.type == "Ljava/util/ArrayList;"
        }.takeIf { it >= 0 } ?: throw PatchException("Could not find the key list in the keyboard view's onDraw")
        val keyListField = onDrawInstructions[keyListIndex].fieldRef!!
        val keyboardModelField = onDrawInstructions.getOrNull(keyListIndex - 1)?.fieldRef
            ?.takeIf { it.type == keyListField.definingClass }
            ?: throw PatchException("Could not find the keyboard model field in the keyboard view's onDraw")
        val keyAreaIndex = onDrawInstructions.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.type == RECT_F
        }.takeIf { it >= 0 } ?: throw PatchException("Could not find the key area field in the keyboard view's onDraw")
        val keyAreaField = onDrawInstructions[keyAreaIndex].fieldRef!!
        val geometryType = keyAreaField.definingClass
        // 9.13.19.3: a no-arg method on the key returns the geometry object.
        // 9.13.21.4: onDraw reads it from a key field just before the area field.
        val keyGeometryInstruction = onDrawInstructions.firstOrNull {
            it.isInvokeTT() && it.methodRef?.let { reference ->
                reference.returnType == geometryType && reference.parameterTypes.isEmpty()
            } == true
        }
        val keyGeometryMethod = keyGeometryInstruction?.methodRef
        val keyGeometryField = if (keyGeometryMethod == null) {
            onDrawInstructions.getOrNull(keyAreaIndex - 1)?.fieldRef?.takeIf { it.type == geometryType }
                ?: throw PatchException("Could not find the key geometry in the keyboard view's onDraw")
        } else null
        val keyType = keyGeometryMethod?.definingClass ?: keyGeometryField!!.definingClass
        val keyClassType = TraceKeyToString.method.definingClass
        val keyLabelMethod = classByType(keyClassType)?.methods?.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == CHAR_SEQUENCE && it.parameterTypes.isEmpty()
        }?.let { "$keyClassType->${it.name}()$CHAR_SEQUENCE" }
            ?: throw PatchException("Could not find the key label method in $keyClassType")

        (keyboardViewClass.interfaces as MutableList<String>).add(EXTENSION_KEYBOARD_VIEW_INTERFACE)

        fun addAccessor(name: String, parameterTypes: List<String>, returnType: String, registers: Int, smali: String) {
            val parameters = if (name == "patch_getTwoThumbKeys") emptyList()
            else parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) }
            keyboardViewClass.methods.add(
                MutableMethod(
                    ImmutableMethod(
                        keyboardViewType,
                        name,
                        parameters,
                        returnType,
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        emptySet(),
                        emptySet(),
                        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
                    ),
                ).apply { addInstructionsWithLabels(0, smali) },
            )
        }

        addAccessor(
            "patch_getTwoThumbKeys", emptyList(), "Ljava/util/List;", 2,
            """
                iget-object v0, p0, $keyboardModelField
                iget-object v0, v0, $keyListField
                return-object v0
            """,
        )
        val twoThumbGeometrySmali = if (keyGeometryMethod != null) """
                ${keyGeometryInstruction!!.invokeMnemonicTT()} { p1 }, $keyGeometryMethod
                move-result-object v0""" else """
                iget-object v0, p1, $keyGeometryField"""
        addAccessor(
            "patch_getTwoThumbKeyArea", listOf(OBJECT), RECT_F, 3,
            """
                instance-of v0, p1, $keyType
                if-eqz v0, :not_a_key
                check-cast p1, $keyType
                $twoThumbGeometrySmali
                iget-object v0, v0, $keyAreaField
                return-object v0
                :not_a_key
                const/4 v0, 0x0
                return-object v0
            """,
        )
        addAccessor(
            "patch_getTwoThumbKeyLabel", listOf(OBJECT), CHAR_SEQUENCE, 3,
            """
                instance-of v0, p1, $keyClassType
                if-eqz v0, :not_a_key
                check-cast p1, $keyClassType
                invoke-virtual { p1 }, $keyLabelMethod
                move-result-object v0
                return-object v0
                :not_a_key
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Key feedback: every keyboard view's base class holds SwiftKey's key feedback object (the
        // one whose methods call View.performHapticFeedback). Its key press (View, I)V gives the
        // vibration (via its other (View, I)V, which calls performHapticFeedback) and then the
        // sound for the given type, each behind SwiftKey's own setting.
        val baseViewType = keyboardViewClass.superclass
            ?: throw PatchException("The keyboard view has no superclass")
        val baseViewClassDef = classByType(baseViewType)
            ?: throw PatchException("Could not find the keyboard view base class $baseViewType")

        fun callsHaptic(method: com.android.tools.smali.dexlib2.iface.Method) =
            method.implementation?.instructions?.any {
                it.methodRef?.let { reference ->
                    reference.name == "performHapticFeedback" && reference.definingClass == "Landroid/view/View;"
                } == true
            } == true

        val feedbackField = baseViewClassDef.fields.firstOrNull { field ->
            classByType(field.type)?.methods?.any { callsHaptic(it) } == true
        } ?: throw PatchException("Could not find the key feedback field in $baseViewType")
        val feedbackClass = classByType(feedbackField.type)
            ?: throw PatchException("Could not find the key feedback class ${feedbackField.type}")
        val keyPressMethod = feedbackClass.methods.singleOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "I") &&
                !callsHaptic(method) &&
                method.implementation?.instructions?.any {
                    it.methodRef?.let { reference ->
                        reference.definingClass == feedbackClass.type &&
                            reference.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "I")
                    } == true
                } == true
        } ?: throw PatchException("Could not find the key press feedback method in ${feedbackClass.type}")
        // Key sounds are parked: call the vibration-only key press (View)V, which checks
        // SwiftKey's vibration setting and strength itself, instead of the sound + vibration one.
        val hapticMethod = feedbackClass.methods.singleOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
        } ?: throw PatchException("Could not find the key vibration method in ${feedbackClass.type}")
        val baseViewClass = mutableClassDefBy(baseViewType)
        (baseViewClass.interfaces as MutableList<String>).add(EXTENSION_KEY_FEEDBACK_INTERFACE)
        baseViewClass.methods.add(
            MutableMethod(
                ImmutableMethod(
                    baseViewType,
                    "patch_twoThumbKeyFeedback",
                    listOf(ImmutableMethodParameter("I", emptySet(), null)),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
                ),
            ).apply {
                addInstructionsWithLabels(
                    0,
                    """
                        iget-object v0, p0, $feedbackField
                        if-eqz v0, :none
                        invoke-virtual { v0, p0 }, ${feedbackClass.type}->${hapticMethod.name}(Landroid/view/View;)V
                        :none
                        return-void
                    """,
                )
            },
        )

        // 3. Gate: the main keyboard view's dispatch f(breadcrumb, MotionEvent), at its start.
        val coachmarkMethod = TraceMainKeyboardSetter.method
        if (coachmarkMethod.parameterTypes.size != 1 ||
            !coachmarkMethod.parameterTypes.single().toString().startsWith("L")) {
            throw PatchException("Main keyboard coachmark setter signature changed: $coachmarkMethod")
        }
        val mainKeyboardClass = mutableClassDefBy(coachmarkMethod.definingClass)
        val dispatchMethod = mainKeyboardClass.methods.singleOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null &&
                method.returnType == "Z" && method.parameterTypes.size == 2 &&
                method.parameterTypes[1].toString() == MOTION_EVENT
        } ?: throw PatchException("Could not find the main keyboard view's pointer dispatch method")
        val patchedDispatch = if (dispatchMethod.implementation!!.registerCount - 3 < 1) {
            dispatchMethod.addFreeRegisters(1).first
        } else {
            dispatchMethod
        }
        patchedDispatch.apply {
            // p0 .. p2 = this, breadcrumb, MotionEvent; v0 is a free local at entry.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS_DESCRIPTOR->filterTouch(Landroid/view/View;$OBJECT$MOTION_EVENT)$MOTION_EVENT
                    move-result-object p2
                    if-nez p2, :dispatch
                    const/4 v0, 0x1
                    return v0
                    :dispatch
                    nop
                """,
            )
        }

        // 3b. Long-press delay: every post(delay, runnable) in SwiftKey's long-press delegate gets
        // its delay through TwoThumbMode.longPressDelay. 3c. Key repeat: the repeat delegate is
        // the long-press delegate's sibling (same superclass) that holds the repeat behaviour.
        run {
            val delegateType = TraceLongPressDelegate.method.definingClass
            val delegateClassDef = classByType(delegateType)
                ?: throw PatchException("Could not find the long-press delegate $delegateType")
            var hooked = 0
            mutableClassDefBy(delegateType).methods.filter { it.implementation != null }.toList().forEach { method ->
                val calls = method.instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_INTERFACE && insn.methodRef?.let { ref ->
                        ref.returnType == "V" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("J", "Ljava/lang/Runnable;")
                    } == true
                }.map { it.index }
                calls.reversed().forEach { index ->
                    val call = method.getInstruction<FiveRegisterInstruction>(index)
                    val low = call.registerD
                    if (call.registerE != low + 1) throw PatchException("Unexpected delay registers in $method")
                    method.addInstructions(
                        index,
                        """
                            invoke-static { v$low, v${low + 1} }, $EXTENSION_MODE_DESCRIPTOR->longPressDelay(J)J
                            move-result-wide v$low
                        """,
                    )
                    hooked++
                }
            }
            if (hooked == 0) throw PatchException("No delayed post in the long-press delegate $delegateType")

            val delegateSuper = delegateClassDef.superclass
            fun isRepeatBehaviour(type: String): Boolean {
                val iface = classByType(type) ?: return false
                if (!AccessFlags.INTERFACE.isSet(iface.accessFlags)) return false
                val shapes = iface.methods.map { it.parameterTypes.map(CharSequence::toString) to it.returnType }.toSet()
                return shapes == setOf(emptyList<String>() to "I", listOf("I") to "I")
            }
            val repeatClasses = allClasses.filter { classDef ->
                classDef.superclass == delegateSuper && classDef.type != delegateType &&
                    classDef.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && isRepeatBehaviour(it.type) }
            }
            val repeatClass = repeatClasses.singleOrNull()
                ?: throw PatchException("Expected one key-repeat delegate, found ${repeatClasses.map { it.type }}")
            var repeatHooked = 0
            mutableClassDefBy(repeatClass.type).methods.filter { it.implementation != null }.toList().forEach { method ->
                val calls = method.instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_INTERFACE && insn.methodRef?.let { ref ->
                        ref.returnType == "V" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("J", "Ljava/lang/Runnable;")
                    } == true
                }.map { it.index }
                calls.reversed().forEach { index ->
                    val call = method.getInstruction<FiveRegisterInstruction>(index)
                    val low = call.registerD
                    if (call.registerE != low + 1) throw PatchException("Unexpected delay registers in $method")
                    method.addInstructions(
                        index,
                        """
                            invoke-static { v$low, v${low + 1} }, $EXTENSION_MODE_DESCRIPTOR->repeatDelay(J)J
                            move-result-wide v$low
                        """,
                    )
                    repeatHooked++
                }
            }
            if (repeatHooked != 1) {
                throw PatchException("Expected one delayed post in the key-repeat delegate ${repeatClass.type}, found $repeatHooked")
            }
        }

        // 4. Substitution: the candidate update callable, right after Fluency's predict call.
        val updateCandidatesFingerprintMethod = TraceUpdateCandidates.method
        if (updateCandidatesFingerprintMethod.parameterTypes.size != 1 ||
            !updateCandidatesFingerprintMethod.parameterTypes.single().toString().startsWith("L")) {
            throw PatchException("Update candidates callable signature changed: $updateCandidatesFingerprintMethod")
        }
        val updateCandidatesMethod = mutableClassDefBy(updateCandidatesFingerprintMethod.definingClass)
            .methods.single { it.toString() == updateCandidatesFingerprintMethod.toString() }
        var requestTypeEnum: String? = null
        updateCandidatesMethod.apply {
            val callIndex = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef?.returnType == PREDICTIONS
            }.takeIf { it >= 0 } ?: throw PatchException("Could not find the predict call in $updateCandidatesMethod")
            val moveIndex = callIndex + 1
            val move = getInstruction<OneRegisterInstruction>(moveIndex)
            if (getInstruction<Instruction>(moveIndex).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Unexpected instruction after the predict call in $updateCandidatesMethod")
            }
            val predictionsRegister = move.registerA
            // Next: iget-object vT, p0, <request field>; iget-object vT, vT, <type field>;
            // check-cast vT, <enum>; sget-object vS, <enum constant>. Both vT and vS are
            // overwritten there, so they are free at the hook.
            if (getInstruction<Instruction>(moveIndex + 1).opcode != Opcode.IGET_OBJECT ||
                getInstruction<Instruction>(moveIndex + 2).opcode != Opcode.IGET_OBJECT ||
                getInstruction<Instruction>(moveIndex + 3).opcode != Opcode.CHECK_CAST ||
                getInstruction<Instruction>(moveIndex + 4).opcode != Opcode.SGET_OBJECT
            ) {
                throw PatchException("Unexpected request type read after the predict call in $updateCandidatesMethod")
            }
            val requestGet = getInstruction<TwoRegisterInstruction>(moveIndex + 1)
            val typeGet = getInstruction<TwoRegisterInstruction>(moveIndex + 2)
            val enumGet = getInstruction<OneRegisterInstruction>(moveIndex + 4)
            val requestField = getInstruction<Instruction>(moveIndex + 1).fieldRef!!
            val typeField = getInstruction<Instruction>(moveIndex + 2).fieldRef!!
            requestTypeEnum = (getInstruction<ReferenceInstruction>(moveIndex + 3).reference as TypeReference).type
            val typeRegister = typeGet.registerA
            val requestRegister = enumGet.registerA
            if (typeRegister == requestRegister || typeRegister > 15 || requestRegister > 15 ||
                predictionsRegister > 15 || requestGet.registerB > 15
            ) {
                throw PatchException("Unexpected registers around the predict call in $updateCandidatesMethod")
            }
            addInstructions(
                moveIndex + 1,
                """
                    iget-object v$requestRegister, p0, $requestField
                    iget-object v$typeRegister, v$requestRegister, $typeField
                    invoke-static { v$predictionsRegister, v$typeRegister, v$requestRegister }, $EXTENSION_CLASS_DESCRIPTOR->substitute($OBJECT$OBJECT$OBJECT)$OBJECT
                    move-result-object v$predictionsRegister
                    check-cast v$predictionsRegister, $PREDICTIONS
                """,
            )
        }

        // 4b. Shared vocabulary: at the start of the same callable (Fluency's thread), hand the
        // predictor context and SwiftKey's own "user model writable" check to VocabBridge.
        run {
            val taskInstructions = TraceAddToUserModel.method.instructions.toList()
            val predictorType = updateCandidatesFingerprintMethod.parameterTypes.single().toString()
            val holderField = taskInstructions.firstNotNullOfOrNull { instruction ->
                instruction.takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef
                    ?.takeIf { it.definingClass == predictorType }
            } ?: throw PatchException("Could not find the predictor's model holder in the add-to-user-model task")
            val writableMethod = taskInstructions.firstNotNullOfOrNull { instruction ->
                instruction.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.methodRef?.takeIf {
                    it.definingClass == holderField.type && it.returnType == "Z" && it.parameterTypes.isEmpty()
                }
            } ?: throw PatchException("Could not find the user model writable check")
            updateCandidatesMethod.apply {
                if (implementation!!.registerCount - 2 < 1) {
                    throw PatchException("No local register in $updateCandidatesMethod")
                }
                if (implementation!!.registerCount - 1 > 15) {
                    throw PatchException("Predictor register out of range in $updateCandidatesMethod")
                }
                addInstructionsWithLabels(
                    0,
                    """
                        iget-object v0, p1, $holderField
                        if-eqz v0, :no_holder
                        invoke-virtual { v0 }, $writableMethod
                        move-result v0
                        invoke-static { p1, v0 }, $EXTENSION_VOCAB_DESCRIPTOR->onFluencyTask(Ljava/lang/Object;Z)V
                        :no_holder
                        nop
                    """,
                )
            }
        }

        // 4c. Two-thumb bar refresh: SwiftKey's input model (the onFlowComplete class) gets
        // patch_refreshTwoThumbBar() and patch_resyncTwoThumbEditor(). Every constructor hands
        // the instance to TwoThumbMode.
        run {
            val enumType = requestTypeEnum ?: throw PatchException("No candidate request type")
            val flowMethod = TraceFlowComplete.method
            val flowParams = flowMethod.parameterTypes.map(CharSequence::toString)
            if (flowParams.size != 3 || flowParams.any { !it.startsWith("L") }) {
                throw PatchException("onFlowComplete signature changed: $flowMethod")
            }
            val inputModelClass = mutableClassDefBy(flowMethod.definingClass)
            val inputModelType = inputModelClass.type
            val breadcrumbType = flowParams.first()
            val refreshMethod = inputModelClass.methods.singleOrNull { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(breadcrumbType, "Z", enumType)
            } ?: throw PatchException("Could not find the update candidates method in $inputModelType")
            if ((classByType(breadcrumbType)?.methods?.any {
                    it.name == "<init>" && it.parameterTypes.isEmpty()
                } ?: false) != true) {
                throw PatchException("No breadcrumb constructor in $breadcrumbType")
            }
            val enumClinit = classByType(enumType)?.methods?.singleOrNull { it.name == "<clinit>" }
                ?.instructions?.toList() ?: throw PatchException("No static initialiser in $enumType")
            val defaultIndex = enumClinit.indexOfFirst {
                it.opcode == Opcode.CONST_STRING && it.stringRef == "DEFAULT"
            }.takeIf { it >= 0 } ?: throw PatchException("No DEFAULT constant in $enumType")
            val defaultField = enumClinit.drop(defaultIndex).firstOrNull {
                it.opcode == Opcode.SPUT_OBJECT && it.fieldRef?.let { f ->
                    f.type == enumType && f.definingClass == enumType
                } == true
            }?.fieldRef ?: throw PatchException("No DEFAULT field in $enumType")

            (inputModelClass.interfaces as MutableList<String>).add(EXTENSION_INPUT_MODEL_INTERFACE)
            inputModelClass.methods.add(
                MutableMethod(
                    ImmutableMethod(
                        inputModelType,
                        "patch_refreshTwoThumbBar",
                        emptyList(),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        emptySet(),
                        emptySet(),
                        ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
                    ),
                ).apply {
                    addInstructions(
                        0,
                        """
                            new-instance v0, $breadcrumbType
                            invoke-direct { v0 }, $breadcrumbType-><init>()V
                            const/4 v1, 0x1
                            sget-object v2, $defaultField
                            invoke-virtual { p0, v0, v1, v2 }, $inputModelType->${refreshMethod.name}(${breadcrumbType}Z$enumType)V
                            return-void
                        """,
                    )
                },
            )
            // patch_resyncTwoThumbEditor(): SwiftKey's own selection-update handler with every
            // position -1: it re-reads the editor into its mirror and re-applies its composing
            // region, so a key passed on after the glue's writes works from the editor's real text.
            val selectionMethod = inputModelClass.methods.singleOrNull { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(breadcrumbType) + List(6) { "I" }
            } ?: throw PatchException("Could not find the selection update method in $inputModelType")
            inputModelClass.methods.add(
                MutableMethod(
                    ImmutableMethod(
                        inputModelType,
                        "patch_resyncTwoThumbEditor",
                        emptyList(),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        emptySet(),
                        emptySet(),
                        ImmutableMethodImplementation(9, emptyList(), emptyList(), emptyList()),
                    ),
                ).apply {
                    addInstructions(
                        0,
                        """
                            move-object v0, p0
                            new-instance v1, $breadcrumbType
                            invoke-direct { v1 }, $breadcrumbType-><init>()V
                            const/4 v2, -0x1
                            const/4 v3, -0x1
                            const/4 v4, -0x1
                            const/4 v5, -0x1
                            const/4 v6, -0x1
                            const/4 v7, -0x1
                            invoke-virtual/range { v0 .. v7 }, $inputModelType->${selectionMethod.name}(${breadcrumbType}IIIIII)V
                            return-void
                        """,
                    )
                },
            )
            val constructors = inputModelClass.methods.filter { it.name == "<init>" && it.implementation != null }
            if (constructors.isEmpty()) throw PatchException("No constructor in $inputModelType")
            constructors.forEach { constructor ->
                val returns = constructor.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                returns.sortedDescending().forEach { index ->
                    constructor.addInstruction(
                        index,
                        "invoke-static/range { p0 .. p0 }, $EXTENSION_MODE_DESCRIPTOR->setInputModel($OBJECT)V",
                    )
                }
            }
        }

        // 4d. Bar taps: candidates the two-thumb bar created are committed by TwoThumbMode (its
        // anchored write), never by SwiftKey's own replace.
        val predictionSelectedFp = TracePredictionSelected.method
        val predictionSelectedParams = predictionSelectedFp.parameterTypes.map(CharSequence::toString)
        if (predictionSelectedParams.size != 4 || predictionSelectedParams[3] != "I" ||
            predictionSelectedParams.take(3).any { !it.startsWith("L") }) {
            throw PatchException("onPredictionSelected signature changed: $predictionSelectedFp")
        }
        val predictionSelectedMethod = mutableClassDefBy(predictionSelectedFp.definingClass)
            .methods.single { it.toString() == predictionSelectedFp.toString() }
        predictionSelectedMethod.apply {
            if (implementation!!.registerCount - 5 < 1) {
                throw PatchException("No local register in $predictionSelectedMethod")
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $EXTENSION_MODE_DESCRIPTOR->onCandidateSelected($OBJECT)Z
                    move-result v0
                    if-eqz v0, :stock
                    return-void
                    :stock
                    nop
                """,
            )
        }

        // 5. Learning guard: the Fluency trainer wrapper's learnFrom overloads that take a Prediction.
        val trainerType = allClasses.firstOrNull { classDef ->
            classDef.type.startsWith("Lcom/touchtype_fluency/") && TRAINER in classDef.interfaces &&
                classDef.methods.any { it.name == "learnFrom" && it.implementation != null }
        }?.type ?: throw PatchException("Could not find the Fluency trainer wrapper")
        val learnFromMethods = mutableClassDefBy(trainerType).methods.filter { method ->
            method.name == "learnFrom" && method.implementation != null && method.returnType == "V" &&
                method.parameterTypes.lastOrNull()?.toString() == PREDICTION
        }
        if (learnFromMethods.isEmpty()) throw PatchException("No learnFrom(..., Prediction) in $trainerType")
        learnFromMethods.forEach { method ->
            if (method.implementation!!.registerCount <= method.parameterTypes.size + 1) {
                throw PatchException("No local register in $method")
            }
            val predictionParameter = "p${method.parameterTypes.size}"
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { $predictionParameter }, $EXTENSION_CLASS_DESCRIPTOR->skipLearning($OBJECT)Z
                    move-result v0
                    if-eqz v0, :learn
                    return-void
                    :learn
                    nop
                """,
            )
        }
    }
}
