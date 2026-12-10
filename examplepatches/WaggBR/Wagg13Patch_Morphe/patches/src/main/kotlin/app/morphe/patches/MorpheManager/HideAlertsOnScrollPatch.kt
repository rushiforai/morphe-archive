/*
 * Recolhe os alertas da tela inicial quando a lista de apps é rolada e os traz de volta no topo.
 *
 * Como funciona:
 *  - O app já anima a saída e a volta dos cards quando o parâmetro `showAlerts` muda; o patch só
 *    força esse parâmetro para "falso" enquanto a lista não está no topo.
 *  - Quem decide se a lista foi rolada é a extensão (`ManagerAlerts.isScrolledAway`), que lê a
 *    posição do `LazyListState` capturado na criação do estado da seção de apps.
 *  - O callback de altura dos alertas também é embrulhado: enquanto a lista está rolada ele não
 *    repassa a nova altura. Sem isso o espaço no topo encolheria no meio da rolagem e o conteúdo
 *    daria um salto.
 *  - Alerta deslizado para o lado continua indo para trás do sino, como no app original.
 */

package app.morphe.patches.morphemanager

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val LAZY_LIST_STATE = "Landroidx/compose/foundation/lazy/LazyListState;"

/** Construtor do estado da seção de apps: um dos parâmetros é o estado da lista (LazyListState). */
internal object HomeAppsSectionStateInitFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/manager/ui/screen/home/HomeAppsSectionState;",
    name = "<init>",
    custom = { method, _ ->
        method.parameterTypes.any { it.toString() == LAZY_LIST_STATE } &&
            method.parameterTypes.none { it.toString().endsWith("DefaultConstructorMarker;") }
    },
)

/** Função que desenha a pilha de alertas; o 3º parâmetro (p2) é o `showAlerts`, o 4º (p3) a altura. */
internal object NotificationsOverlayFingerprint : Fingerprint(
    name = "NotificationsOverlay",
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.endsWith("HomeNotificationsKt;") &&
            method.parameterTypes.take(4).map { it.toString() } == listOf(
                "Lapp/morphe/manager/ui/screen/home/HomeAlerts;",
                "Landroidx/compose/ui/Modifier;",
                "Z",
                "Lkotlin/jvm/functions/Function1;",
            )
    },
)

@Suppress("unused")
val hideAlertsOnScrollPatch = bytecodePatch(
    name = "Hide alerts while scrolling",
    description = "Tucks the home alerts away while you scroll the app list and shows them again at the top.",
    default = true,
) {
    compatibleWith(MORPHE_MANAGER_COMPATIBILITY)
    dependsOn(managerExtensionPatch)

    execute {
        // 1) Guarda o estado da lista de apps para a extensão acompanhar a rolagem. O registrador
        //    do parâmetro é calculado (p0 é o `this`, então o 1º parâmetro é p1).
        HomeAppsSectionStateInitFingerprint.method.let { method ->
            val position = method.parameterTypes.indexOfFirst { it.toString() == LAZY_LIST_STATE }
            if (position < 0) throw PatchException("LazyListState não encontrado no construtor")
            method.addInstructions(
                0,
                "invoke-static { p${position + 1} }, " +
                    "Lapp/morphe/extension/morphemanager/ManagerAlerts;->setListState(Ljava/lang/Object;)V",
            )
        }

        // 2) Enquanto a lista não está no topo, `showAlerts` vira falso e os cards saem animados.
        //    O callback de altura é embrulhado para congelar o espaço reservado durante a rolagem.
        NotificationsOverlayFingerprint.method.let { method ->
            // O trecho usa v0 e os registradores p2/p3 (acima de v15, por isso o invoke-static/range).
            method.requireRegisterCount(37)
            method.addInstructionsWithLabels(
                0,
                """
            invoke-static {}, Lapp/morphe/extension/morphemanager/ManagerAlerts;->isScrolledAway()Z
            move-result v0
            if-eqz v0, :alerts_keep
            const/16 p2, 0x0
            :alerts_keep
            invoke-static/range {p3 .. p3}, Lapp/morphe/extension/morphemanager/ManagerAlerts;->wrapHeightCallback(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p3
            check-cast p3, Lkotlin/jvm/functions/Function1;
        """.trimIndent(),
            )
        }
    }
}
