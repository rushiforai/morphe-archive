package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeyPressRipple;"
private const val EXTENSION_KEYBOARD_VIEW_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeyPressRipple\$KeyboardView;"

private const val RECT_F = "Landroid/graphics/RectF;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val OBJECT = "Ljava/lang/Object;"

private val Instruction.fieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.typeRef get() = (this as? ReferenceInstruction)?.reference as? TypeReference

// The base keyboard view (every key layout extends it) converts a normalised point to pixels.
// The Kotlin null check on that parameter keeps its name, which anchors the class.
// The same class resolves the key under each pointer and draws the keys in onDraw.
private object KeyboardViewPoint : Fingerprint(
    returnType = "Landroid/graphics/Point;",
    parameters = listOf("Landroid/graphics/PointF;"),
    strings = listOf("virtualPoint"),
)

// A key's geometry (its area plus the theme's inset for the background, both normalised).
// Only the helper that turns the inset into a ratio throws this.
private object KeyGeometryInsetRatio : Fingerprint(
    returnType = "Landroid/graphics/RectF;",
    parameters = emptyList(),
    strings = listOf("Divisor cannot have 0 height or width"),
)

// Registers taken by a parameter list, plus p0 for `this`. Long and double take two.
private fun List<String>.registersWithThis() = 1 + sumOf { if (it == "J" || it == "D") 2 else 1 }

private fun Instruction.isInvoke() = opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_VIRTUAL

private fun Instruction.invokeMnemonic() =
    if (opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"

@Suppress("unused")
val keyPressRipplePatch = bytecodePatch(
    name = "Key press ripple",
    description = "Sends a thin rainbow ring outwards from the edge of every pressed key.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    // Records where each key's background really draws, which the ring and its dimmed overlap follow.
    dependsOn(keyDrawHookPatch)

    extendWith("extensions/swiftkey.mpe")

    execute {
        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find KeyPressRipple.isPatchEnabled()")

        val keyboardViewClass = mutableClassDefBy(KeyboardViewPoint.method.definingClass)
        val keyboardViewType = keyboardViewClass.type

        fun findMethod(description: String, predicate: (List<String>, String) -> Boolean) =
            keyboardViewClass.methods.singleOrNull { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null &&
                    predicate(method.parameterTypes.map(CharSequence::toString), method.returnType)
            } ?: throw PatchException("Could not find the keyboard view's $description method")

        // onDraw draws every key: it reads the key list, the theme, each key's drawable and its area.
        // Taking all of these references from it keeps the patch free of hardcoded obfuscated names.
        val onDrawMethod = keyboardViewClass.methods.singleOrNull {
            it.name == "onDraw" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
        } ?: throw PatchException("Could not find the keyboard view's onDraw method")
        val onDrawInstructions = onDrawMethod.instructions.toList()

        fun onDrawIndex(description: String, predicate: (Instruction) -> Boolean) =
            onDrawInstructions.indexOfFirst(predicate).takeIf { it >= 0 }
                ?: throw PatchException("Could not find the $description in the keyboard view's onDraw")

        fun onDrawInstruction(description: String, predicate: (Instruction) -> Boolean) =
            onDrawInstructions[onDrawIndex(description, predicate)]

        val keyListIndex = onDrawIndex("key list") {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.type == "Ljava/util/ArrayList;"
        }
        val keyListField = onDrawInstructions[keyListIndex].fieldRef!!
        val keyboardModelField = onDrawInstructions.getOrNull(keyListIndex - 1)?.fieldRef
            ?.takeIf { it.type == keyListField.definingClass }
            ?: throw PatchException("Could not find the keyboard model field in the keyboard view's onDraw")

        val keyDrawableIndex = onDrawIndex("key drawable call") {
            it.isInvoke() && it.methodRef?.let { reference ->
                reference.returnType == DRAWABLE && reference.parameterTypes.size == 1
            } == true
        }
        val keyDrawableInstruction = onDrawInstructions[keyDrawableIndex]
        val keyDrawableMethod = keyDrawableInstruction.methodRef!!
        val themeType = keyDrawableMethod.parameterTypes.single().toString()

        // 9.13.19.3: the drawable method is defined on the key class itself.
        // 9.13.21.4: onDraw reads a drawable-factory field from the key first.
        // The call's receiver register tells which: it is the iget result, or the key.
        val drawableReceiver = (keyDrawableInstruction as? FiveRegisterInstruction)?.registerC
        val keyDrawableField = onDrawInstructions.subList(0, keyDrawableIndex).lastOrNull { insn ->
            insn.opcode == Opcode.IGET_OBJECT && insn.fieldRef?.type == keyDrawableMethod.definingClass &&
                (insn as? TwoRegisterInstruction)?.registerA == drawableReceiver
        }?.fieldRef
        val keyType = keyDrawableField?.definingClass ?: keyDrawableMethod.definingClass

        // Theme: a view field in 9.13.19.3; a no-arg getter (getCurrentTheme) in 9.13.21.4.
        val themeField = onDrawInstructions.firstOrNull {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.type == themeType
        }?.fieldRef
        val themeGetterInstruction = onDrawInstructions.firstOrNull {
            it.isInvoke() && it.methodRef?.let { reference ->
                reference.returnType == themeType && reference.parameterTypes.isEmpty()
            } == true
        }
        val themeGetter = themeGetterInstruction?.methodRef
        if ((themeField == null) == (themeGetter == null)) {
            throw PatchException("Could not find the theme field in the keyboard view's onDraw")
        }

        // Geometry: a no-arg method on the key (19.3), or a key field read just before
        // the RectF area field (21.4).
        val keyGeometryInstruction = onDrawInstructions.firstOrNull {
            it.isInvoke() && it.methodRef?.let { reference ->
                reference.definingClass == keyType && reference.parameterTypes.isEmpty() &&
                    reference.returnType.startsWith("L")
            } == true
        }
        val keyGeometryMethod = keyGeometryInstruction?.methodRef
        val keyGeometryField: FieldReference?
        val geometryType: String
        val keyAreaField: FieldReference
        if (keyGeometryMethod != null) {
            geometryType = keyGeometryMethod.returnType
            keyAreaField = onDrawInstruction("key area field") {
                it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.let { reference ->
                    reference.definingClass == geometryType && reference.type == RECT_F
                } == true
            }.fieldRef!!
            keyGeometryField = null
        } else {
            val keyAreaIndex = onDrawIndex("key area field") {
                it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.type == RECT_F
            }
            keyAreaField = onDrawInstructions[keyAreaIndex].fieldRef!!
            geometryType = keyAreaField.definingClass
            keyGeometryField = onDrawInstructions.getOrNull(keyAreaIndex - 1)?.fieldRef?.takeIf { reference ->
                reference.type == geometryType && reference.definingClass == keyType
            } ?: throw PatchException("Could not find the key geometry field in the keyboard view's onDraw")
        }

        // The geometry class has two RectF getters: the inset ratio (with the "Divisor" check)
        // and the background rect (area minus inset). The extension uses the latter only for a key
        // drawable that hasn't drawn yet.
        if (KeyGeometryInsetRatio.method.definingClass != geometryType) {
            throw PatchException("The key geometry class from onDraw is not the one with the inset ratio helper")
        }
        val keyBackgroundMethod = classDefBy(geometryType).methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == RECT_F &&
                it.parameterTypes.isEmpty() && it.name != KeyGeometryInsetRatio.method.name
        }?.let { "$geometryType->${it.name}()$RECT_F" }
            ?: throw PatchException("Could not find the key background rect method")

        // f(…, MotionEvent) wraps the event in a touch event object and reads it back with a cast.
        // 9.13.21.4 instead builds that wrapper via its constructor and passes it everywhere typed
        // as Object, so the field is the constructor's iput of the MotionEvent parameter.
        val touchEventMethod = findMethod("touch") { parameters, returnType ->
            returnType == "Z" && parameters.size == 2 && parameters[1] == "Landroid/view/MotionEvent;"
        }
        val touchEventInstructions = touchEventMethod.instructions.toList()
        val motionEventField = touchEventInstructions.withIndex().firstOrNull { (index, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                touchEventInstructions.getOrNull(index + 1)?.let {
                    it.opcode == Opcode.CHECK_CAST && it.typeRef?.type == "Landroid/view/MotionEvent;"
                } == true
        }?.value?.fieldRef ?: run {
            val wrapperCtor = touchEventInstructions.firstOrNull { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT && instruction.methodRef?.let { reference ->
                    reference.name == "<init>" &&
                        reference.parameterTypes.map(CharSequence::toString)
                            .contains("Landroid/view/MotionEvent;")
                } == true
            }?.methodRef ?: throw PatchException("Could not find the touch event's MotionEvent field")

            val wrapperClass = classDefBy(wrapperCtor.definingClass)
            val ctor = wrapperClass.methods.singleOrNull { method ->
                method.name == "<init>" && method.implementation != null &&
                    method.parameterTypes.map(CharSequence::toString) ==
                        wrapperCtor.parameterTypes.map(CharSequence::toString)
            } ?: throw PatchException("Could not find the touch event wrapper constructor")
            val ctorTypes = ctor.parameterTypes.map(CharSequence::toString)
            val motionIndex = ctorTypes.indexOf("Landroid/view/MotionEvent;")
            val suffixRegisters = ctorTypes.drop(motionIndex + 1)
                .sumOf { if (it == "J" || it == "D") 2 else 1 }
            val motionRegister = ctor.implementation!!.registerCount - suffixRegisters - 1
            ctor.instructions.firstOrNull { instruction ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    (instruction as? TwoRegisterInstruction)?.registerA == motionRegister
            }?.fieldRef ?: throw PatchException("Could not find the touch event's MotionEvent field")
        }

        // Resolves the key under one pointer of a touch event. It runs for every pointer on every
        // event, including the delegated ones the main keyboard forwards to other key views.
        val keyForPointerMethod = findMethod("key for pointer") { parameters, returnType ->
            parameters == listOf(motionEventField.definingClass, "I") && returnType.startsWith("L")
        }

        // Let the extension reach the keys through an interface instead of obfuscated names.
        // Subclasses (main keyboard, popups, etc.) inherit the methods.
        (keyboardViewClass.interfaces as MutableList<String>).add(EXTENSION_KEYBOARD_VIEW_INTERFACE)

        fun addAccessor(name: String, parameterTypes: List<String>, returnType: String, registers: Int, smali: String) {
            val method = MutableMethod(
                ImmutableMethod(
                    keyboardViewType,
                    name,
                    parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
                    returnType,
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
                ),
            ).apply { addInstructions(0, smali) }
            keyboardViewClass.methods.add(method)
        }

        addAccessor(
            "patch_getRippleKeys",
            emptyList(),
            "Ljava/util/List;",
            2,
            """
                iget-object v0, p0, $keyboardModelField
                iget-object v0, v0, $keyListField
                return-object v0
            """,
        )

        val themeSmali = if (themeField != null) "iget-object v0, p0, $themeField"
            else "${themeGetterInstruction!!.invokeMnemonic()} { p0 }, $themeGetter\n                move-result-object v0"
        val drawableSmali = if (keyDrawableField != null) """
                iget-object v1, p1, $keyDrawableField
                ${keyDrawableInstruction.invokeMnemonic()} { v1, v0 }, $keyDrawableMethod""" else """
                ${keyDrawableInstruction.invokeMnemonic()} { p1, v0 }, $keyDrawableMethod"""
        addAccessor(
            "patch_getRippleKeyDrawable",
            listOf(OBJECT),
            DRAWABLE,
            4,
            """
                $themeSmali
                check-cast p1, $keyType
                $drawableSmali
                move-result-object v0
                return-object v0
            """,
        )

        val geometrySmali = if (keyGeometryMethod != null) """
                ${keyGeometryInstruction!!.invokeMnemonic()} { p1 }, $keyGeometryMethod
                move-result-object v0""" else """
                iget-object v0, p1, $keyGeometryField"""
        addAccessor(
            "patch_getRippleKeyArea",
            listOf(OBJECT),
            RECT_F,
            3,
            """
                check-cast p1, $keyType
                $geometrySmali
                iget-object v0, v0, $keyAreaField
                return-object v0
            """,
        )

        addAccessor(
            "patch_getRippleKeyBackground",
            listOf(OBJECT),
            RECT_F,
            3,
            """
                check-cast p1, $keyType
                $geometrySmali
                invoke-virtual { v0 }, $keyBackgroundMethod
                move-result-object v0
                return-object v0
            """,
        )

        keyForPointerMethod.apply {
            val localCount = implementation!!.registerCount -
                parameterTypes.map(CharSequence::toString).registersWithThis()
            if (localCount < 3) throw PatchException("Not enough local registers in $this")

            // At each return only the result is live, so any other local is free. The touch event
            // parameter may already be overwritten by then (the result reuses p1 in 9.13.17.6),
            // which is why the event is handed over separately at entry.
            instructions.withIndex().filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }.reversed().forEach { index ->
                    val resultRegister = getInstruction<OneRegisterInstruction>(index).registerA
                    val (viewRegister, keyRegister) = (0 until localCount).filter { it != resultRegister }.take(2)

                    addInstructions(
                        index,
                        """
                            move-object/from16 v$viewRegister, p0
                            move-object/from16 v$keyRegister, v$resultRegister
                            invoke-static { v$viewRegister, v$keyRegister }, $EXTENSION_CLASS_DESCRIPTOR->onKeyResolved(Landroid/view/View;Ljava/lang/Object;)V
                        """,
                    )
                }

            // Every local is unassigned at entry. Parameter registers can be above v15, which iget can't address.
            addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    iget-object v0, v0, $motionEventField
                    move/from16 v1, p2
                    invoke-static { v0, v1 }, $EXTENSION_CLASS_DESCRIPTOR->onResolveKey(Ljava/lang/Object;I)V
                """,
            )
        }
    }
}
