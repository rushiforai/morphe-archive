package app.instatube.patches.youtube.instagram

import app.instatube.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val EXTENSION_CLASS = "Lapp/instatube/extension/InstaTube;"

/**
 * InstaTube: 3 toques na aba Shorts trocam o Shorts pelo Instagram Reels
 * e a aba Inscrições pelas Conversas (DMs) do Instagram. Tudo em WebView.
 *
 * Ganchos (todos na barra inferior, a classe PivotBar):
 * 1. ao criar cada aba: avisa a extensão qual aba é (enum) e qual é a view dela;
 * 2. no início de PivotBar.dispatchTouchEvent: a extensão vê cada toque e,
 *    no modo Instagram, pode "engolir" o toque em Shorts/Inscrições para o
 *    YouTube não abrir a tela dele. Aí a extensão mostra o WebView por cima.
 *
 * No modo Shorts nada é engolido: o YouTube funciona igual ao normal.
 */
@Suppress("unused")
val instagramModePatch = patch(
    name = "InstaTube: Reels no lugar do Shorts",
    description = "Toque 3 vezes na aba Shorts para trocar Shorts por Instagram Reels " +
        "e Inscrições por Conversas do Instagram. Toque 3 vezes de novo para voltar.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    execute {
        // Insere "invoke-static ExtClass->metodo(resultado)" logo depois de cada
        // chamada que casa com o predicado (e do move-result que vem a seguir).
        // Mesma técnica do navigationBarHookPatch do Morphe.
        fun MutableMethod.hookCallResult(
            extensionMethod: String,
            parameterType: String,
            predicate: Instruction.() -> Boolean
        ) {
            val matches = instructions.filter(predicate)
            if (matches.isEmpty()) {
                throw PatchException("InstaTube: nenhum ponto encontrado para $extensionMethod")
            }
            matches.forEach {
                val insertIndex = it.location.index + 2
                val register = getInstruction<OneRegisterInstruction>(insertIndex - 1).registerA
                addInstruction(
                    insertIndex,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$EXTENSION_CLASS->$extensionMethod($parameterType)V"
                )
            }
        }

        // 1. Criação das abas.
        InitializeButtonsFingerprint.method.apply {
            // Enum da aba que está sendo criada.
            val navigationEnumClass = NavigationEnumFingerprint.classDef.type
            hookCallResult("setLastAppNavigationEnum", "Ljava/lang/Enum;") {
                opcode == Opcode.INVOKE_STATIC &&
                    getReference<MethodReference>()?.definingClass == navigationEnumClass
            }

            // View da aba criada a partir de um Drawable (é o caso do Shorts e Inscrições até o 21.42).
            val drawableTabMethod = runCatching {
                PivotBarButtonsCreateDrawableViewFingerprint.method
            }.getOrNull()
            if (drawableTabMethod != null) {
                hookCallResult("navigationTabLoaded", "Landroid/view/View;") predicate@{
                    MethodUtil.methodSignaturesMatch(
                        getReference<MethodReference>() ?: return@predicate false,
                        drawableTabMethod
                    )
                }
            }

            // View da aba criada a partir de um recurso de imagem (Criar e Você; a aba Você
            // não tem enum, e a extensão a reconhece por isso).
            val resourceTabMethod = PivotBarButtonsCreateResourceStyledViewFingerprint.originalMethod
            hookCallResult("navigationImageResourceTabLoaded", "Landroid/view/View;") predicate@{
                MethodUtil.methodSignaturesMatch(
                    getReference<MethodReference>() ?: return@predicate false,
                    resourceTabMethod
                )
            }
        }

        // 2. Toques na barra: se a extensão devolver true, o toque é engolido.
        PivotBarDispatchTouchEventFingerprint.method.apply {
            val resultRegister = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onPivotBarTouch(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
                    move-result v$resultRegister
                    if-eqz v$resultRegister, :instatube_original
                    return v$resultRegister
                """,
                ExternalLabel("instatube_original", getInstruction(0))
            )
        }
    }
}
