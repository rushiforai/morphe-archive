package app.morphe.patches.tinder.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val READ_PROXY = "Lapp/morphe/extension/tinder/patches/TinderReadProxy;"

/**
 * `ReleaseTinderApplication.onCreate` roda uma vez por processo; é onde o proxy
 * recebe o contexto para carregar e gravar o estado em disco. (nome preservado nas duas builds)
 */
private object TinderApplicationFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/application/ReleaseTinderApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** 17.44.0: `TypingIndicatorViewModelProvider.observe(matchId)`. */
private object TypingIndicatorProviderFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/typingindicator/provider/b;",
    name = "a",
    returnType = "Lsxc;",
    parameters = listOf("Ljava/lang/String;"),
)

/** `TypingIndicatorView.onDraw` só roda enquanto o "..." está visível (nome preservado nas duas builds). */
private object TypingIndicatorDrawFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/typingindicator/view/TypingIndicatorView;",
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
)

/** 17.44.0: footer `Ln13;.a(SafeViewFlipper, Ly6l;)`. */
private object MessageStatusFooterFingerprint : Fingerprint(
    definingClass = "Ln13;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lcom/tinder/common/view/SafeViewFlipper;", "Ly6l;"),
)

/** 17.44.0: linha da lista de conversas (`v1l.onBindViewHolder`). */
private object MatchRowBinderFingerprint : Fingerprint(
    definingClass = "Lv1l;",
    name = "onBindViewHolder",
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/j;", "I"),
)

/** 17.44.0: `MatchDataStore.deleteMatch(matchId)`. */
private object MatchDeleteFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/data/match/g;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

@Suppress("unused")
val tinderTypingReadProxyPatch = bytecodePatch(
    name = "Tinder Typing Read Proxy",
    description = "While the other person is typing, shows the sent-status marker on your outgoing " +
        "messages and on the chat list, treating their typing as a read receipt.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        TinderApplicationFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, $READ_PROXY->attach(Landroid/content/Context;)V",
        )

        TypingIndicatorDrawFingerprint.method.addInstructions(
            0,
            "invoke-static {}, $READ_PROXY->markTypingDraw()V",
        )

        // --- Conversa atual ---------------------------------------------------
        // 17.44.0: provider.observe(matchId). 17.46.1: provider sumiu; o estado de
        // UI do typing (`<init>(String,String,State)`, campo a = matchId, confirmado
        // pelo mapper que copia Lwec0.a e pelo toString "TypingIndicator(matchId="...)
        val legacyProvider = TypingIndicatorProviderFingerprint.methodOrNull
        if (legacyProvider != null) {
            legacyProvider.addInstructions(
                0,
                "invoke-static {p1}, $READ_PROXY->setCurrentConversation(Ljava/lang/String;)V",
            )
        } else {
            val stateType =
                "Lcom/tinder/typingindicator/view/model/TypingIndicatorViewModel\$TypingIndicator\$State;"
            val uiStateClasses = mutableListOf<String>()
            classDefForEach { cls ->
                if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
                val hasInit = cls.methods.any { m ->
                    m.name == "<init>" && m.returnType == "V" &&
                        m.parameterTypes.map(CharSequence::toString) ==
                        listOf("Ljava/lang/String;", "Ljava/lang/String;", stateType)
                }
                if (hasInit) uiStateClasses += cls.type
            }
            check(uiStateClasses.size == 1) {
                "Tinder Typing Read Proxy: esperava 1 ui-state de typing, achei ${uiStateClasses.size}: $uiStateClasses"
            }
            val uiStateType = uiStateClasses.single()
            mutableClassDefBy(uiStateType).methods
                .first {
                    it.name == "<init>" &&
                        it.parameterTypes.map(CharSequence::toString) ==
                        listOf("Ljava/lang/String;", "Ljava/lang/String;", stateType)
                }
                .addInstructions(0, "invoke-static {p1}, $READ_PROXY->setCurrentConversation(Ljava/lang/String;)V")
        }

        // --- Footer de status ---------------------------------------------------
        // 17.44.0: Ln13;.a(SafeViewFlipper, Ly6l;). 17.46.1: Loc4;.a(SafeViewFlipper, Ljxs;)
        // — mesma estrutura/campos (m=Instant, o=SenderDirection, s, t). Descoberta pela
        // assinatura: estático (SafeViewFlipper, P)V onde P tem esses campos.
        val legacyFooter = MessageStatusFooterFingerprint.methodOrNull
        val footerMethod: MutableMethod
        val messageType: String
        if (legacyFooter != null) {
            footerMethod = legacyFooter
            messageType = "Ly6l;"
        } else {
            val senderDirectionType =
                "Lcom/tinder/feature/chat/internal/chat/view/model/SenderDirection;"
            val footerHits = mutableListOf<Triple<String, String, String>>()
            classDefForEach { cls ->
                if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
                // Classe do parâmetro da mensagem
                cls.methods.forEach { m ->
                    if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" ||
                        m.parameterTypes.size != 2 ||
                        m.parameterTypes[0].toString() != "Lcom/tinder/common/view/SafeViewFlipper;" ||
                        m.implementation == null
                    ) return@forEach
                    val paramType = m.parameterTypes[1].toString()
                    val paramDef = classDefByOrNull(paramType) ?: return@forEach
                    val fields = paramDef.instanceFields.associateBy { it.name }
                    if (fields["m"]?.type == "Ljava/time/Instant;" &&
                        fields["o"]?.type == senderDirectionType &&
                        fields["s"]?.type == "Z" && fields["t"]?.type == "Z"
                    ) {
                        footerHits += Triple(cls.type, m.name, paramType)
                    }
                }
            }
            check(footerHits.size == 1) {
                "Tinder Typing Read Proxy: esperava 1 footer (SafeViewFlipper, msg), achei ${footerHits.size}: $footerHits"
            }
            val (footerCls, footerName, msgType) = footerHits.single()
            footerMethod = mutableClassDefBy(footerCls).methods.single {
                it.name == footerName && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Lcom/tinder/common/view/SafeViewFlipper;", msgType)
            }
            messageType = msgType
        }

        footerMethod.apply {
            val instructions = implementation!!.instructions.toList()

            // Texto do rodapé ("Sent") no ramo outbound; p0 vira o TextView depois do cast.
            val setTextIndex = instructions.indices.last { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Landroid/widget/TextView;" &&
                    reference.name == "setText" &&
                    reference.toString().contains("(I)V")
            }
            addInstructionsWithLabels(
                setTextIndex + 1,
                """
                    invoke-static {}, $READ_PROXY->read()Z
                    move-result v0
                    if-eqz v0, :morphe_read_proxy_glyph_end
                    const-string v1, "\u2713\u2713"
                    invoke-virtual {p0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
                    const v1, -14776091
                    invoke-virtual {p0, v1}, Landroid/widget/TextView;->setTextColor(I)V
                """,
                ExternalLabel("morphe_read_proxy_glyph_end", instructions[setTextIndex + 1]),
            )

            val showIndex = instructions.indices.last { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lcom/tinder/common/view/SafeViewFlipper;" &&
                    reference.name == "setDisplayedChild"
            }
            check(showIndex >= 0) { "Tinder Typing Read Proxy: setDisplayedChild não encontrado no footer" }

            val original = getInstruction(0)
            // Sem iget da classe da mensagem: o lexer de smali inline do patcher 2.9
            // rejeita o `;` de classes curtas ofuscadas (Ly6l;/Ljxs;). Os campos
            // m/o são lidos por reflexão na extensão (noteMessageFromFooter).
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $READ_PROXY->noteMessageFromFooter(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_read_proxy_continue
                    const/4 v1, 0x0
                    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V
                    goto :morphe_read_proxy_show
                """,
                ExternalLabel("morphe_read_proxy_continue", original),
                ExternalLabel("morphe_read_proxy_show", instructions[showIndex]),
            )
        }

        // --- Selo na lista + esquecimento no unmatch (só 17.44.0) ----------------
        // Na 17.46.1 a lista de conversas virou Compose (TrailingLabelView.setLabelText
        // sem chamadores) e o MatchDataStore foi renomeado: o selo "✓✓" na lista e o
        // forget() no unmatch ficam de fora; o registro persistido continua valendo
        // para o footer (entradas de matches desfeitos apenas ocupam o registro).
        val legacyBinder = MatchRowBinderFingerprint.methodOrNull
        if (legacyBinder != null) {
            legacyBinder.apply {
                val instructions = implementation!!.instructions.toList()
                val labelStartIndex = instructions.indexOfFirst { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    reference?.definingClass == "Lfyj;" && reference.name == "i"
                }
                val labelEndIndex = instructions.indexOfFirst { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    reference?.definingClass == "Lfyj;" && reference.name == "h"
                }
                check(labelStartIndex > 0 && labelEndIndex > labelStartIndex) {
                    "Tinder match row label block was not found"
                }

                addInstructionsWithLabels(
                    labelStartIndex,
                    """
                        iget-object v13, v0, Lfyj;->i:Ltn20;
                        instance-of v13, v13, Ltfz;
                        if-nez v13, :morphe_read_proxy_list_read
                        goto :morphe_read_proxy_list_normal
                        :morphe_read_proxy_list_read
                        invoke-static {v0}, $READ_PROXY->isListRowRead(Ljava/lang/Object;)Z
                        move-result v13
                        if-eqz v13, :morphe_read_proxy_list_normal
                        sget-object v13, Lcom/tinder/matches/ui/widget/common/views/TrailingLabel;->YOUR_TURN:Lcom/tinder/matches/ui/widget/common/views/TrailingLabel;
                        invoke-virtual {v8, v13}, Lcom/tinder/matches/ui/widget/common/views/TrailingLabelView;->setLabelText(Lcom/tinder/matches/ui/widget/common/views/TrailingLabel;)V
                        invoke-virtual {v8, v7}, Landroid/view/View;->setVisibility(I)V
                        iget-object v13, v8, Lcom/tinder/matches/ui/widget/common/views/TrailingLabelView;->z:Lny00;
                        iget-object v13, v13, Lny00;->b:Landroid/view/View;
                        check-cast v13, Landroid/widget/TextView;
                        const-string v6, "\u2713\u2713"
                        invoke-virtual {v13, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
                        const v6, -14776091
                        invoke-virtual {v13, v6}, Landroid/widget/TextView;->setTextColor(I)V
                        goto :morphe_read_proxy_list_end
                    """,
                    ExternalLabel("morphe_read_proxy_list_normal", instructions[labelStartIndex]),
                    ExternalLabel("morphe_read_proxy_list_end", instructions[labelEndIndex]),
                )
            }

            MatchDeleteFingerprint.methodOrNull?.addInstructions(
                0,
                "invoke-static {p1}, $READ_PROXY->forget(Ljava/lang/String;)V",
            )
        }
    }
}