package app.morphe.patches.tinder.swipe

import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val BLOCK_BUTTON = "Lapp/morphe/extension/tinder/patches/TinderBlockButton;"

/**
 * Botão de bloquear no deck: reaproveita o botão "First Impression".
 *
 * 17.44.0 + 17.46.1 (descoberta dinâmica, âncoras do kazexor-patches):
 *  1. `FirstImpressionButton` (nome preservado) → superclasse `StyleableButton`
 *     expõe `setIconDrawableRes`/`setIconTint` (nomes preservados).
 *  2. Método de acessibilidade `(String)V` que chama `setContentDescription`.
 *  3. Listener `Function1` do `GamepadView.setListener(...)` — achado caminhando
 *     para trás a partir da chamada, sem nome R8 fixo.
 * A lógica de abertura do fluxo nativo fica na extensão (`TinderBlockButton`).
 */
@Suppress("unused")
val tinderSwipeBlockUserPatch = bytecodePatch(
    name = "Tinder Block User Button",
    description = "Replaces the swipe screen's First Impression button with Tinder's block-user flow.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        fun methodRef(insn: Instruction): MethodReference? =
            (insn as? ReferenceInstruction)?.reference as? MethodReference

        fun typeRef(insn: Instruction): TypeReference? =
            (insn as? ReferenceInstruction)?.reference as? TypeReference

        fun localRegisterCount(method: Method): Int {
            val impl = method.implementation ?: return 0
            val thisSlot = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
            val paramWords = method.parameterTypes.sumOf { p ->
                if (p.toString() == "J" || p.toString() == "D") 2 else 1
            }
            return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
        }

        fun resolveKotlinUnitField(): String {
            val unitCls = classDefByOrNull("Lkotlin/Unit;")
                ?: throw PatchException("Tinder: Lkotlin/Unit; class not found in DEX.")
            return unitCls.staticFields.firstOrNull { it.type == "Lkotlin/Unit;" }?.name
                ?: throw PatchException("Tinder: Could not resolve Lkotlin/Unit; singleton field.")
        }

        // 1) Estilo do botão (superclasse StyleableButton de FirstImpressionButton)
        val firstImpressionType = "Lcom/tinder/gamepad/view/FirstImpressionButton;"
        val firstImpressionDef = classDefByOrNull(firstImpressionType)
            ?: throw PatchException("Tinder Block User Button: FirstImpressionButton not found.")
        val styleableSuperType = firstImpressionDef.superclass
            ?: throw PatchException("Tinder Block User Button: FirstImpressionButton superclass not found.")
        val styleableCls = mutableClassDefBy(styleableSuperType)

        val iconSetter = styleableCls.methods.firstOrNull {
            it.name == "setIconDrawableRes" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Integer;") &&
                it.returnType == "V"
        } ?: throw PatchException("Tinder Block User Button: $styleableSuperType missing setIconDrawableRes(Integer)V.")
        iconSetter.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $BLOCK_BUTTON->overrideIconRes(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object p1
            """.trimIndent(),
        )

        val tintSetter = styleableCls.methods.firstOrNull {
            it.name == "setIconTint" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Integer;") &&
                it.returnType == "V"
        } ?: throw PatchException("Tinder Block User Button: $styleableSuperType missing setIconTint(Integer)V.")
        tintSetter.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $BLOCK_BUTTON->overrideIconTint(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object p1
            """.trimIndent(),
        )

        // 2) Descrição de acessibilidade do FirstImpressionButton
        val mutFirstImp = mutableClassDefBy(firstImpressionType)
        val a11yMethod = mutFirstImp.methods.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                m.implementation?.instructions?.any { insn ->
                    methodRef(insn)?.name == "setContentDescription"
                } == true
        } ?: throw PatchException("Tinder Block User Button: FirstImpressionButton accessibility method not found.")
        check(localRegisterCount(a11yMethod) >= 1) {
            "Tinder Block User Button: accessibility method has no local register."
        }
        val origA11y = a11yMethod.implementation!!.instructions.first() as Instruction
        a11yMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $BLOCK_BUTTON->overrideContentDescription(Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :morphe_keep_a11y
                return-void
            """.trimIndent(),
            ExternalLabel("morphe_keep_a11y", origA11y),
        )

        // 3) Listener do GamepadView: intercepta OnFirstImpressionClick
        var listenerType: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val setIdx = insns.indexOfFirst { insn ->
                    val ref = methodRef(insn)
                    ref?.definingClass == "Lcom/tinder/feature/mainrecscardstack/internal/view/GamepadView;" &&
                        ref.name == "setListener"
                }
                if (setIdx < 0) continue
                for (k in (setIdx - 1) downTo maxOf(0, setIdx - 8)) {
                    if (insns[k].opcode == Opcode.NEW_INSTANCE) {
                        val t = typeRef(insns[k])
                        if (t != null) {
                            listenerType = t.type
                            break
                        }
                    }
                }
            }
        }

        val targetType = listenerType
            ?: throw PatchException("Tinder Block User Button: Could not locate GamepadView.setListener(Function1) implementation class.")
        val listenerCls = mutableClassDefBy(targetType)
        val invokeMethod = listenerCls.methods.firstOrNull {
            it.name == "invoke" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                it.returnType == "Ljava/lang/Object;" &&
                it.implementation != null
        } ?: throw PatchException("Tinder Block User Button: $targetType missing invoke(Object)Object")

        val fragmentField = listenerCls.instanceFields.firstOrNull {
            val ft = it.type
            ft.startsWith("L") && ft != "Ljava/lang/Object;"
        } ?: throw PatchException("Tinder Block User Button: $targetType missing Fragment field reference.")

        val regCount = invokeMethod.implementation?.registerCount ?: 0
        val localCount = localRegisterCount(invokeMethod)
        val unitField = resolveKotlinUnitField()
        val original = invokeMethod.implementation!!.instructions.first() as Instruction
        if (regCount > 16) {
            check(localCount >= 3) {
                "Tinder Block User Button: $targetType->invoke requires >=3 locals when registerCount=$regCount."
            }
            invokeMethod.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p0
                    iget-object v1, v0, ${fragmentField.definingClass}->${fragmentField.name}:${fragmentField.type}
                    move-object/from16 v2, p1
                    invoke-static { v0, v1, v2 }, $BLOCK_BUTTON->handleGamepadEvent(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_gamepad_continue
                    sget-object v0, Lkotlin/Unit;->$unitField:Lkotlin/Unit;
                    return-object v0
                """.trimIndent(),
                ExternalLabel("morphe_gamepad_continue", original),
            )
        } else {
            check(localCount >= 1) { "Tinder Block User Button: $targetType->invoke lacks local register." }
            invokeMethod.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, ${fragmentField.definingClass}->${fragmentField.name}:${fragmentField.type}
                    invoke-static { p0, v0, p1 }, $BLOCK_BUTTON->handleGamepadEvent(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_gamepad_continue
                    sget-object v0, Lkotlin/Unit;->$unitField:Lkotlin/Unit;
                    return-object v0
                """.trimIndent(),
                ExternalLabel("morphe_gamepad_continue", original),
            )
        }
    }
}