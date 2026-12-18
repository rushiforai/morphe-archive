/*
 * Botão de alerta no cabeçalho para os avisos de falha ao atualizar fontes ("metadados de patches
 * não encontrados" e "não pôde ser atualizado").
 *
 * Esses avisos eram mensagens brancas que apareciam sozinhas. Agora o patch:
 *  1. troca a chamada que mostrava a mensagem por `ManagerAlerts.capture`, que só a guarda;
 *  2. desenha um segundo botão ao lado do sino (ícone de alerta + contador). Ele reaproveita as
 *     mesmas funções do sino, que já têm animação e contador. O que diferencia os dois é o
 *     parâmetro `alerts`: no botão novo ele vai nulo, e aí o ícone, a descrição e o toque mudam;
 *  3. ao tocar no botão, a extensão mostra as mensagens guardadas do jeito original e zera o contador.
 *
 * Os trechos de smali usam os registradores que estavam livres naqueles métodos; o tamanho de cada
 * método é conferido antes de editar (ver `requireRegisterCount`).
 */

package app.morphe.patches.morphemanager

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val HOME_HEADER = "Lapp/morphe/manager/ui/screen/home/HomeHeaderKt;"

/** Função que monta os botões do cabeçalho: é a única que mostra o contador do sino e anima botões. */
internal object HeaderActionsFingerprint : Fingerprint(
    definingClass = HOME_HEADER,
    returnType = "Lkotlin/Unit;",
    custom = { method, _ -> method.callsMethod("getSnoozedCount") && method.callsMethod("AnimatedVisibility") },
)

/** Conteúdo do botão do sino: ícone de sino + descrição de acessibilidade. */
internal object BellButtonFingerprint : Fingerprint(
    definingClass = HOME_HEADER,
    custom = { method, _ -> method.callsMethod("getNotifications") && method.callsMethod("pluralStringResource") },
)

/** Referência de função chamada ao tocar no sino: `alerts::restoreSnoozed`. */
internal object BellClickFingerprint : Fingerprint(
    name = "invoke",
    returnType = "V",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.superclass == "Lkotlin/jvm/internal/FunctionReferenceImpl;" &&
            method.callsMethod("restoreSnoozed")
    },
)

/** Função que mostra as mensagens de falha ao atualizar uma fonte de patches. */
internal object SourceDownloadMessagesFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/manager/domain/repository/PatchBundleRepository;",
    custom = { method, _ ->
        method.readsField("sources_download_endpoint_not_found") &&
            method.readsField("sources_download_fail_named") &&
            method.callsMethod("showIfInForeground")
    },
)

@Suppress("unused")
val sourcesWarningButtonPatch = bytecodePatch(
    name = "Sources warning button",
    description = "Adds a warning button next to the bell. Source update warnings wait there instead of popping up.",
    default = true,
) {
    compatibleWith(MORPHE_MANAGER_COMPATIBILITY)
    dependsOn(managerExtensionPatch)

    execute {
        // 1) As mensagens deixam de aparecer na hora e passam a ser guardadas pela extensão:
        //    "metadados de patches não encontrados" e "não pôde ser atualizado, verifique a conexão".
        //    A de "chave de assinatura mudou" não é tocada: é um aviso de segurança e continua visível.
        SourceDownloadMessagesFingerprint.method.let { method ->
            listOf("sources_download_endpoint_not_found", "sources_download_fail_named").forEach { resource ->
                val resourceIndex = method.indexOfField(resource)
                method.replaceInstruction(
                    method.indexOfCall("showIfInForeground", resourceIndex),
                    """
            invoke-static {p0, p1, p2}, Lapp/morphe/extension/morphemanager/ManagerAlerts;->capture(Ljava/lang/Object;I[Ljava/lang/Object;)V
        """.trimIndent(),
                )
            }
        }

        // 2) Ícone, descrição e toque do botão novo (ele chega com `alerts` nulo). A descrição fica
        //    mais abaixo no método, então é inserida primeiro para não deslocar o índice do ícone.
        BellButtonFingerprint.method.let { method ->
            method.requireRegisterCount(16)

            val descriptionIndex = method.indexOfCall("pluralStringResource") + 2
            method.addInstructionsWithLabels(
                descriptionIndex,
                """
            if-nez p1, :keep_desc
            invoke-static {p0}, Lapp/morphe/extension/morphemanager/ManagerAlerts;->describe(I)Ljava/lang/String;
            move-result-object v2
        """.trimIndent(),
                ExternalLabel("keep_desc", method.getInstruction(descriptionIndex)),
            )

            val iconIndex = method.indexOfCall("getNotifications") + 2
            method.addInstructionsWithLabels(
                iconIndex,
                """
            if-nez p1, :bell_icon
            sget-object v2, Lcom/composables/icons/materialsymbols/MaterialSymbols${'$'}Rounded;->INSTANCE:Lcom/composables/icons/materialsymbols/MaterialSymbols${'$'}Rounded;
            invoke-static {v2}, Lcom/composables/icons/materialsymbols/rounded/WarningKt;->getWarning(Lcom/composables/icons/materialsymbols/MaterialSymbols${'$'}Rounded;)Landroidx/compose/ui/graphics/vector/ImageVector;
            move-result-object v1
        """.trimIndent(),
                ExternalLabel("bell_icon", method.getInstruction(iconIndex)),
            )
        }

        BellClickFingerprint.method.let { method ->
            method.requireRegisterCount(1)
            // A 1ª instrução lê o receptor (alerts); a checagem entra logo depois dela.
            method.addInstructionsWithLabels(
                1,
                """
            if-nez p0, :bell_click
            invoke-static {}, Lapp/morphe/extension/morphemanager/ManagerAlerts;->onWarningClick()V
            return-void
        """.trimIndent(),
                ExternalLabel("bell_click", method.getInstruction(1)),
            )
        }

        // 3) O botão novo, desenhado antes do sino.
        HeaderActionsFingerprint.method.let { method ->
            method.requireRegisterCount(22)

            val bellIndex = method.indexOfCall("getSnoozedCount")
            // O trecho espera estar logo depois do fechamento do grupo anterior do Compose.
            if (!method.isCallAt(bellIndex - 1, "endReplaceGroup")) {
                throw PatchException("O trecho do sino mudou: o botão de alerta não pode ser encaixado")
            }
            method.addInstructionsWithLabels(
                bellIndex,
                """
            move p0, v1
            invoke-static {}, Lapp/morphe/extension/morphemanager/ManagerAlerts;->getCount()I
            move-result v8
            const/4 v5, 0x0
            new-instance v7, Lapp/morphe/manager/ui/screen/home/HomeHeaderKt${'$'}${'$'}ExternalSyntheticLambda4;
            invoke-direct {v7, v8, v5}, Lapp/morphe/manager/ui/screen/home/HomeHeaderKt${'$'}${'$'}ExternalSyntheticLambda4;-><init>(ILapp/morphe/manager/ui/screen/home/HomeAlerts;)V
            const v3, 0x6352eb81
            const/16 v9, 0x36
            invoke-static {v3, v4, v7, v6, v9}, Landroidx/compose/runtime/internal/ComposableLambdaKt;->rememberComposableLambda(IZLjava/lang/Object;Landroidx/compose/runtime/Composer;I)Landroidx/compose/runtime/internal/ComposableLambda;
            move-result-object v7
            if-lez v8, :warn_hidden
            move v1, v4
            goto :warn_go
            :warn_hidden
            move v1, v10
            :warn_go
            sget-object v3, Lapp/morphe/manager/ui/screen/shared/Animations;->INSTANCE:Lapp/morphe/manager/ui/screen/shared/Animations;
            move-object v5, v3
            invoke-virtual {v5}, Lapp/morphe/manager/ui/screen/shared/Animations;->getHeaderActionEnter()Landroidx/compose/animation/EnterTransition;
            move-result-object v3
            invoke-virtual {v5}, Lapp/morphe/manager/ui/screen/shared/Animations;->getHeaderActionExit()Landroidx/compose/animation/ExitTransition;
            move-result-object v5
            move-object v2, v7
            move-object v7, v6
            move-object v6, v2
            move-object v4, v5
            const/4 v2, 0x0
            const/4 v5, 0x0
            and-int/lit8 v8, p0, 0xe
            const/high16 v9, 0x180000
            or-int/2addr v8, v9
            const/16 v9, 0x12
            invoke-static/range {v0 .. v9}, Landroidx/compose/animation/AnimatedVisibilityKt;->AnimatedVisibility(Landroidx/compose/foundation/layout/RowScope;ZLandroidx/compose/ui/Modifier;Landroidx/compose/animation/EnterTransition;Landroidx/compose/animation/ExitTransition;Ljava/lang/String;Lkotlin/jvm/functions/Function3;Landroidx/compose/runtime/Composer;II)V
            const/4 v4, 0x1
            move-object/from16 v6, p9
            move v1, p0
        """.trimIndent(),
            )
        }
    }
}
