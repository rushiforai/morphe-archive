package app.morphe.patches.pinterest.trash

// ATENÇÃO: ajuste os imports/DSL à versão do Morphe patcher usada no seu repo.
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXT = "Lapp/morphe/extension/pinterest/TrashBubble;"
private const val ITEM_VIEW = "Lcom/pinterest/ui/menu/ContextMenuItemView;"
private const val PIN_SERVICE = "Lcom/pinterest/repository/pin/PinService;"
private const val MENU_VIEW = "Lcom/pinterest/ui/menu/ContextMenuView;"

// Iguais nas versões suportadas
private const val PIN_OWNED_BY_VIEWER = "W5()Ljava/lang/Boolean;" // is_owned_by_viewer
private const val PIN_UID = "c()Ljava/lang/String;"               // uid
private const val FIELD_M = "m"                                   // ContextMenuItemView.m (boolean)
private const val FIELD_N = "n"                                   // ContextMenuItemView.n (boolean)
private const val FIELD_R = "r"                                   // ContextMenuItemView.r (int)

/** Nomes ofuscados que mudam entre versões do Pinterest. */
private data class PinterestNames(
    val pinModel: String,      // classe Pin
    val iconEnum: String,      // enum de ícones gestalt (tem TRASH_CAN + drawableRes(Context))
    val deleteConfirm: String, // R.string.delete_confirm ("Excluir")
    val setIcon: String,       // ContextMenuItemView: setter de ícone por resource id
    val setLabel: String,      // ContextMenuItemView: setter de rótulo por resource id
    // Versões novas (14.45+): o menu não usa mais a bolha do WhatsApp. O botão é ADICIONADO ao menu.
    val menuItem: MenuItemNames? = null,
    // 14.44: a bolha do WhatsApp ainda existe e só aparece em alguns pins. Com o botão no menu ela
    // deixa de ser criada (o método devolve null, caso que o app já trata), senão haveria itens demais.
    val neutralizeBubble: Boolean = false,
)

/** Nomes usados só quando o botão é adicionado ao menu (sem a bolha do WhatsApp). */
private data class MenuItemNames(
    val pinField: String,        // campo do apresentador que guarda o Pin atual (tipo = pinModel)
    val itemFactory: String,     // método do apresentador que cria um item (LayoutInflater, Integer)
)

/** Chave = classe que define o método que monta a bolha do WhatsApp. */
private val NAMES_BY_BUBBLE_CLASS = mapOf(
    // 14.39.0
    "La/a;" to PinterestNames(
        pinModel = "Lcom/pinterest/api/model/oe;",
        iconEnum = "Lzx1/n0;",
        deleteConfirm = "Loi0/b;->delete_confirm:I",
        setIcon = "f(I)V",
        setLabel = "i(I)V",
    ),
    // 14.40.0
    "Ll60/d0;" to PinterestNames(
        pinModel = "Lcom/pinterest/api/model/pe;",
        iconEnum = "Lfy1/o0;",
        deleteConfirm = "Lri0/b;->delete_confirm:I",
        setIcon = "f(I)V",
        setLabel = "h(I)V",
    ),
    // 14.41.0 (a bolha agora fica numa classe do pacote kotlin.jvm.internal, efeito do R8)
    "Lkotlin/jvm/internal/r;" to PinterestNames(
        pinModel = "Lcom/pinterest/api/model/pe;",
        iconEnum = "Lyy1/n0;",
        deleteConfirm = "Ldj0/b;->delete_confirm:I",
        setIcon = "f(I)V",
        setLabel = "h(I)V",
    ),
    // 14.44.0
    "Lxb3/f;" to PinterestNames(
        pinModel = "Lcom/pinterest/api/model/pe;",
        iconEnum = "Lk02/o0;",
        deleteConfirm = "Lkk0/b;->delete_confirm:I",
        setIcon = "f(I)V",
        setLabel = "h(I)V",
        // Antes a lixeira trocava a bolha do WhatsApp, que só existe em alguns pins. Agora é um item
        // do menu (apresentador e33/q0: campo x = Pin, método d = cria item), igual ao 14.45.
        menuItem = MenuItemNames(pinField = "x", itemFactory = "d"),
        neutralizeBubble = true,
    ),
    // 14.45.0 (setters renomeados: ícone g, rótulo i). A bolha do WhatsApp não aparece mais no menu,
    // então o botão é adicionado ao menu (campo x = Pin atual, método d = cria um item).
    "Lm93/d;" to PinterestNames(
        pinModel = "Lcom/pinterest/api/model/uu;",
        iconEnum = "Ld52/o0;",
        deleteConfirm = "Lrl0/b;->delete_confirm:I",
        setIcon = "g(I)V",
        setLabel = "i(I)V",
        menuItem = MenuItemNames(pinField = "x", itemFactory = "d"),
    ),
)

/** Monta a bolha "compartilhar no app recente" (WhatsApp). Casa em 14.39, 14.40, 14.41, 14.44 e 14.45. */
private object RecentShareBubbleFingerprint : Fingerprint(
    // Sem accessFlags: o método é public static FINAL e o Morphe exige igualdade exata.
    returnType = ITEM_VIEW,
    strings = listOf("copy_link", "more_apps", "com.whatsapp", "com.kakao.talk"),
)

/** Construtor do apresentador do long-press de pin: recebe o PinService. */
private object LongPressPresenterCtorFingerprint : Fingerprint(
    custom = { method, classDef ->
        method.name == "<init>" &&
            method.parameterTypes.any { it.toString() == PIN_SERVICE } &&
            classDef.methods.any { it.returnType == ITEM_VIEW && it.name != "<init>" }
    },
)

/** Instrução que entrega a lista final de itens ao menu circular: ContextMenuView.a(List). */
private fun Instruction.isMenuShowCall(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == MENU_VIEW && ref.returnType == "V" &&
        ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "Ljava/util/List;"
}

/** Runnable que mostra o menu e guarda o contexto do callback (campo ContextMenuView). Versão 14.45: ia3/l0. */
private object MenuShowWithFieldFingerprint : Fingerprint(
    custom = { method, classDef ->
        method.name == "run" && method.parameterTypes.isEmpty() &&
            classDef.fields.any { it.type == MENU_VIEW } &&
            method.implementation?.instructions?.any { it.isMenuShowCall() } == true
    },
)

/** Runnable "genérico" (switch por inteiro) que também mostra o menu. Versão 14.45: ia3/j0. */
private object MenuShowSwitchFingerprint : Fingerprint(
    custom = { method, classDef ->
        method.name == "run" && method.parameterTypes.isEmpty() &&
            classDef.fields.none { it.type == MENU_VIEW } &&
            method.implementation?.instructions?.any { it.isMenuShowCall() } == true
    },
)

/**
 * Registradores de cada ponto de injeção (conferidos no bytecode do 14.45.0).
 * Os temporários estão mortos naquele ponto. Se não baterem, o patch para com erro claro.
 */
private data class MenuSite(
    val list: Int, val presenter: Int, val menu: Int,
    val t1: Int, val t2: Int, val t3: Int,
    val nullReg: Int, val initNull: Boolean,
)

private val SITE_WITH_FIELD = MenuSite(list = 0, presenter = 2, menu = 7, t1 = 1, t2 = 5, t3 = 6, nullReg = 4, initNull = false)
private val SITE_SWITCH = MenuSite(list = 2, presenter = 1, menu = 3, t1 = 4, t2 = 5, t3 = 6, nullReg = 7, initNull = true)

/** Layouts de registradores do 14.46 (app re-ofuscado; mesma estrutura, registradores diferentes). */
private val SITE_WITH_FIELD_V2 = MenuSite(list = 0, presenter = 2, menu = 8, t1 = 1, t2 = 5, t3 = 6, nullReg = 7, initNull = true)
private val SITE_WITH_FIELD_V3 = MenuSite(list = 0, presenter = 2, menu = 9, t1 = 1, t2 = 5, t3 = 6, nullReg = 7, initNull = true) // 14.47
private val SITE_SWITCH_V2 = MenuSite(list = 0, presenter = 5, menu = 3, t1 = 4, t2 = 6, t3 = 7, nullReg = 8, initNull = true)

/**
 * Fábrica de item do apresentador: d(LayoutInflater, Integer) -> ContextMenuItemView (cria o item da lupa).
 * Do corpo dela lemos, SEM tabela de nomes: o enum de ícones (sget-object de constante do próprio tipo),
 * o nome do drawableRes e os dois setters (I)V do item, na ordem ícone -> rótulo.
 * Conferido em 14.44, 14.45 e 14.46.
 */
private object MenuItemFactoryFingerprint : Fingerprint(
    custom = { method, classDef ->
        method.name != "<init>" && method.returnType == ITEM_VIEW &&
            method.parameterTypes.map { it.toString() } ==
            listOf("Landroid/view/LayoutInflater;", "Ljava/lang/Integer;") &&
            classDef.methods.any { it.name == "<init>" && it.parameterTypes.any { p -> p.toString() == PIN_SERVICE } }
    },
)

@Suppress("unused")
val pinterestTrashBubblePatch = bytecodePatch(
    // Título e descrição visíveis ao usuário: sempre em inglês, simples e curtos.
    name = "Delete button in pin menu",
    description = "Adds a delete button to the menu that opens when you press and hold your saved pin. " +
        "On older app versions it takes the place of the WhatsApp button.",
) {
    compatibleWith("com.pinterest"("14.39.0", "14.40.0", "14.41.0", "14.44.0", "14.45.0", "14.46.0", "14.47.0"))

    // OBRIGATÓRIO: leva a classe TrashBubble para o APK (use o mesmo caminho dos seus outros patches).
    extendWith("extensions/extension.mpe")

    execute {
        // A bolha só serve de chave da tabela (14.39 a 14.45). Sem entrada na tabela (14.46+), os nomes
        // são lidos do código do app por formato (ver abaixo).
        val bubbleMethod = RecentShareBubbleFingerprint.methodOrNull
        val names = bubbleMethod?.let { NAMES_BY_BUBBLE_CLASS[it.definingClass] }

        // 1) Guardar o PinService quando o apresentador do long-press é criado.
        LongPressPresenterCtorFingerprint.method.apply {
            val idx = parameterTypes.indexOfFirst { it.toString() == PIN_SERVICE }
            val reg = "p${idx + 1}" // p0 = this
            val last = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                last,
                "invoke-static/range { $reg .. $reg }, $EXT->setPinService(Ljava/lang/Object;)V",
            )
        }

        // 2b) Versões novas: adicionar o botão ao menu (a bolha do WhatsApp não é mais usada).
        if (names == null || names.menuItem != null) {
            val presenterType = LongPressPresenterCtorFingerprint.method.definingClass

            // Sem tabela (14.46+): lê do código do app o que é preciso, por formato.
            var factoryName = ""
            var enumType = ""
            var drawableRes = ""
            var setIconSig = ""
            var setLabelSig = ""
            if (names == null) {
                val factory = MenuItemFactoryFingerprint.method
                factoryName = factory.name
                val setters = mutableListOf<String>()
                for (ins in factory.implementation!!.instructions) {
                    val ref = (ins as? ReferenceInstruction)?.reference
                    if (enumType.isEmpty() && ins.opcode == Opcode.SGET_OBJECT && ref is FieldReference &&
                        ref.definingClass == ref.type
                    ) {
                        enumType = ref.type
                    }
                    if (ins.opcode == Opcode.INVOKE_VIRTUAL && ref is MethodReference) {
                        if (enumType.isNotEmpty() && ref.definingClass == enumType && ref.returnType == "I" &&
                            ref.parameterTypes.size == 1 &&
                            ref.parameterTypes[0].toString() == "Landroid/content/Context;"
                        ) {
                            drawableRes = ref.name
                        }
                        if (ref.definingClass == ITEM_VIEW && ref.returnType == "V" &&
                            ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "I"
                        ) {
                            setters += "${ref.name}(I)V"
                        }
                    }
                }
                if (enumType.isEmpty() || drawableRes.isEmpty() || setters.size != 2) {
                    throw PatchException(
                        "Fábrica de item do menu com formato inesperado (enum='$enumType', " +
                            "drawableRes='$drawableRes', setters=$setters).",
                    )
                }
                setIconSig = setters[0]   // primeiro (I)V = ícone
                setLabelSig = setters[1]  // segundo (I)V = rótulo
            }

            val sites = listOfNotNull(
                runCatching { MenuShowWithFieldFingerprint.method }.getOrNull()
                    ?.to(listOf(SITE_WITH_FIELD, SITE_WITH_FIELD_V2, SITE_WITH_FIELD_V3)),
                runCatching { MenuShowSwitchFingerprint.method }.getOrNull()
                    ?.to(listOf(SITE_SWITCH, SITE_SWITCH_V2)),
            )
            if (sites.isEmpty()) throw PatchException("Ponto de montagem do menu não encontrado.")
            sites.forEach { (m, candidates) ->
                m.apply {
                    // Antes de ContextMenuView.a(lista): cria um item (copiando o da lupa), troca ícone e
                    // rótulo, liga o clique e coloca na lista. A extensão ajusta a ordem para 1 item a mais.
                    // O Pin e o apresentador vão para a extensão, que acha o repositório de pins do app
                    // (exclusão pelo caminho nativo: o pin some da grade sem atualizar).
                    val callIdx = implementation!!.instructions.indexOfFirst { it.isMenuShowCall() }
                    val call = getInstruction<FiveRegisterInstruction>(callIdx)

                    // Acha a chamada anterior ao ordenador do apresentador (a(ArrayList, List)) para ler o registrador dele.
                    var sortIdx = -1
                    for (i in callIdx - 1 downTo 0) {
                        val ins = getInstruction<Instruction>(i)
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ins.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == presenterType &&
                            ref.parameterTypes.size == 2
                        ) {
                            sortIdx = i
                            break
                        }
                    }
                    if (sortIdx < 0) throw PatchException("Chamada do ordenador do menu não encontrada.")
                    val presenterReg = getInstruction<FiveRegisterInstruction>(sortIdx).registerC

                    // Só aceita um layout de registradores já conferido no bytecode; senão, erro claro.
                    val site = candidates.firstOrNull {
                        call.registerD == it.list && call.registerC == it.menu && presenterReg == it.presenter
                    } ?: throw PatchException(
                        "Registradores inesperados no menu (lista v${call.registerD}, menu v${call.registerC}, " +
                            "apresentador v$presenterReg).",
                    )

                    val nullInit = if (site.initNull) "const/4 v${site.nullReg}, 0x0" else ""
                    val smali = if (names == null) {
                        // Versão sem tabela: o Pin e o uid vêm da extensão (lê o campo is_owned_by_viewer/id
                        // do modelo pela anotação do Gson), o rótulo é o texto "delete_confirm" do app.
                        """
                        invoke-static { v${site.presenter} }, $EXT->prepare(Ljava/lang/Object;)Ljava/lang/String;
                        move-result-object v${site.t1}
                        if-eqz v${site.t1}, :morphe_menu_skip

                        invoke-virtual { v${site.menu} }, Landroid/view/View;->getContext()Landroid/content/Context;
                        move-result-object v${site.t2}
                        sget-object v${site.t3}, $enumType->TRASH_CAN:$enumType
                        invoke-virtual { v${site.t3}, v${site.t2} }, $enumType->$drawableRes(Landroid/content/Context;)I
                        move-result v${site.t3}
                        invoke-static { v${site.t2} }, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;
                        move-result-object v${site.t2}

                        $nullInit
                        invoke-virtual { v${site.presenter}, v${site.t2}, v${site.nullReg} }, $presenterType->$factoryName(Landroid/view/LayoutInflater;Ljava/lang/Integer;)$ITEM_VIEW
                        move-result-object v${site.t2}
                        invoke-virtual { v${site.t2}, v${site.t3} }, $ITEM_VIEW->$setIconSig

                        invoke-virtual { v${site.menu} }, Landroid/view/View;->getContext()Landroid/content/Context;
                        move-result-object v${site.t3}
                        invoke-static { v${site.t3} }, $EXT->labelRes(Landroid/content/Context;)I
                        move-result v${site.t3}
                        invoke-virtual { v${site.t2}, v${site.t3} }, $ITEM_VIEW->$setLabelSig

                        invoke-static { v${site.t2}, v${site.t1} }, $EXT->bind(Landroid/view/View;Ljava/lang/String;)V
                        invoke-static { v${site.list}, v${site.t2} }, $EXT->place(Ljava/util/List;Landroid/view/View;)V
                        :morphe_menu_skip
                        nop
                        """
                    } else {
                        val menuItem = names.menuItem!!
                        """
                        iget-object v${site.t1}, v${site.presenter}, $presenterType->${menuItem.pinField}:${names.pinModel}
                        if-eqz v${site.t1}, :morphe_menu_skip
                        invoke-virtual { v${site.t1} }, ${names.pinModel}->$PIN_OWNED_BY_VIEWER
                        move-result-object v${site.t2}
                        if-eqz v${site.t2}, :morphe_menu_skip
                        invoke-virtual { v${site.t2} }, Ljava/lang/Boolean;->booleanValue()Z
                        move-result v${site.t2}
                        if-eqz v${site.t2}, :morphe_menu_skip
                        invoke-static { v${site.t1}, v${site.presenter} }, $EXT->setDeleteContext(Ljava/lang/Object;Ljava/lang/Object;)V
                        invoke-virtual { v${site.t1} }, ${names.pinModel}->$PIN_UID
                        move-result-object v${site.t1}

                        invoke-virtual { v${site.menu} }, Landroid/view/View;->getContext()Landroid/content/Context;
                        move-result-object v${site.t2}
                        sget-object v${site.t3}, ${names.iconEnum}->TRASH_CAN:${names.iconEnum}
                        invoke-virtual { v${site.t3}, v${site.t2} }, ${names.iconEnum}->drawableRes(Landroid/content/Context;)I
                        move-result v${site.t3}
                        invoke-static { v${site.t2} }, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;
                        move-result-object v${site.t2}

                        $nullInit
                        invoke-virtual { v${site.presenter}, v${site.t2}, v${site.nullReg} }, $presenterType->${menuItem.itemFactory}(Landroid/view/LayoutInflater;Ljava/lang/Integer;)$ITEM_VIEW
                        move-result-object v${site.t2}
                        invoke-virtual { v${site.t2}, v${site.t3} }, $ITEM_VIEW->${names.setIcon}
                        sget v${site.t3}, ${names.deleteConfirm}
                        invoke-virtual { v${site.t2}, v${site.t3} }, $ITEM_VIEW->${names.setLabel}

                        invoke-static { v${site.t2}, v${site.t1} }, $EXT->bind(Landroid/view/View;Ljava/lang/String;)V
                        invoke-static { v${site.list}, v${site.t2} }, $EXT->place(Ljava/util/List;Landroid/view/View;)V
                        :morphe_menu_skip
                        nop
                        """
                    }
                    addInstructionsWithLabels(callIdx, smali)
                }
            }
            if (names != null && names.neutralizeBubble) {
                bubbleMethod?.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
            }
            return@execute
        }

        // Daqui para baixo: versões antigas com a bolha (14.39 a 14.41). names e bolha existem aqui.
        val bubble = bubbleMethod ?: throw PatchException("Bolha do menu não encontrada.")

        // 2) Antes do return do item montado, trocar ícone/rótulo/clique se o pin for do usuário.
        bubble.apply {
            val retIdx = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val view = getInstruction<OneRegisterInstruction>(retIdx).registerA
            if (view !in 3..15) throw PatchException("Registrador do item inesperado: v$view")

            // p9 = pin; p1 = Context. v0..v2 estão mortos neste ponto.
            addInstructionsWithLabels(
                retIdx,
                """
                move-object/from16 v0, p9
                instance-of v1, v0, ${names.pinModel}
                if-eqz v1, :morphe_skip
                check-cast v0, ${names.pinModel}
                invoke-virtual { v0 }, ${names.pinModel}->$PIN_OWNED_BY_VIEWER
                move-result-object v1
                if-eqz v1, :morphe_skip
                invoke-virtual { v1 }, Ljava/lang/Boolean;->booleanValue()Z
                move-result v1
                if-eqz v1, :morphe_skip
                invoke-virtual { v0 }, ${names.pinModel}->$PIN_UID
                move-result-object v0

                const/4 v1, 0x0
                iput-boolean v1, v$view, $ITEM_VIEW->$FIELD_M:Z
                iput-boolean v1, v$view, $ITEM_VIEW->$FIELD_N:Z
                iput v1, v$view, $ITEM_VIEW->$FIELD_R:I

                sget-object v1, ${names.iconEnum}->TRASH_CAN:${names.iconEnum}
                move-object/from16 v2, p1
                invoke-virtual { v1, v2 }, ${names.iconEnum}->drawableRes(Landroid/content/Context;)I
                move-result v1
                invoke-virtual { v$view, v1 }, $ITEM_VIEW->${names.setIcon}
                sget v1, ${names.deleteConfirm}
                invoke-virtual { v$view, v1 }, $ITEM_VIEW->${names.setLabel}

                invoke-static { v$view, v0 }, $EXT->bind(Landroid/view/View;Ljava/lang/String;)V
                :morphe_skip
                nop
                """,
            )
        }
    }
}
