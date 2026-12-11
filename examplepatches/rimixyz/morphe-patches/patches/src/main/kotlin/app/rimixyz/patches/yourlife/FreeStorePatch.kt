package app.rimixyz.patches.yourlife

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_YOURLIFE
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Compra Play sem BillingClient: concede pelo mesmo caminho interno da
// compra real — l5/Z.e aplica o benefício do SKU (dinheiro, créditos de
// pack, cash de business, diamantes...) e o evento postado no MESMO
// LiveData dos handlers de compra (yourlife/e.h, classe yourlife/d) passa
// pelo observer real da MainActivity (registro de possuído/pass/UI).
// Montado via dexlib2 (sem parser de smali inline — ele rejeita refs como
// Ll5/Z;). registerCount=10: activity=v7, productId=v8, placement=v9.
private fun storeBuyInstructions() = listOf(
    ImmutableInstruction21c(
        Opcode.CHECK_CAST, 7,
        ImmutableTypeReference("Lcom/holandastudios/yourlife/MainActivity;"),
    ),
    ImmutableInstruction35c(
        Opcode.INVOKE_STATIC, 2, 7, 8, 0, 0, 0,
        ImmutableMethodReference(
            "Ll5/Z;", "e",
            listOf("Lcom/holandastudios/yourlife/MainActivity;", "Ljava/lang/String;"),
            "Lz5/b;",
        ),
    ),
    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    ImmutableInstruction35c(
        Opcode.INVOKE_STATIC, 1, 7, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/ui/store/z;", "g",
            listOf("Landroidx/fragment/app/w;"),
            "Lcom/holandastudios/yourlife/e;",
        ),
    ),
    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
    ImmutableInstruction21c(
        Opcode.NEW_INSTANCE, 2,
        ImmutableTypeReference("Lcom/holandastudios/yourlife/d;"),
    ),
    ImmutableInstruction35c(
        Opcode.INVOKE_DIRECT, 3, 2, 8, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/d;", "<init>",
            listOf("Ljava/lang/String;", "Lz5/b;"),
            "V",
        ),
    ),
    ImmutableInstruction22c(
        Opcode.IGET_OBJECT, 1, 1,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/e;", "h",
            "Landroidx/lifecycle/D;",
        ),
    ),
    ImmutableInstruction35c(
        Opcode.INVOKE_VIRTUAL, 2, 1, 2, 0, 0, 0,
        ImmutableMethodReference(
            "Landroidx/lifecycle/D;", "k",
            listOf("Ljava/lang/Object;"),
            "V",
        ),
    ),
    // Crédito de diamantes: no fluxo real o saldo só muda via snapshot do
    // servidor (z.B a partir do doc do usuário) — sem conta, nunca chega.
    // Aqui creditamos local: B(i + k.d * endsWith("_diamonds")) — para
    // outros SKUs a flag é 0 e o B é no-op sobre o saldo atual.
    ImmutableInstruction35c(
        Opcode.INVOKE_STATIC, 1, 8, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Le6/m;", "e",
            listOf("Ljava/lang/String;"),
            "Le6/k;",
        ),
    ),
    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    ImmutableInstruction22c(
        Opcode.IGET_WIDE, 2, 0,
        ImmutableFieldReference("Le6/k;", "d", "J"),
    ),
    ImmutableInstruction21c(
        Opcode.CONST_STRING, 0,
        ImmutableStringReference("_diamonds"),
    ),
    ImmutableInstruction35c(
        Opcode.INVOKE_VIRTUAL, 2, 8, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/lang/String;", "endsWith",
            listOf("Ljava/lang/String;"),
            "Z",
        ),
    ),
    ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
    ImmutableInstruction12x(Opcode.INT_TO_LONG, 4, 0),
    ImmutableInstruction23x(
        Opcode.MUL_LONG, 2, 2, 4,
    ),
    ImmutableInstruction35c(
        Opcode.INVOKE_STATIC, 1, 7, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/classes/z;", "m",
            listOf("Landroid/content/Context;"),
            "Lcom/holandastudios/yourlife/classes/z;",
        ),
    ),
    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 6),
    ImmutableInstruction22c(
        Opcode.IGET_WIDE, 0, 6,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/classes/z;", "i", "J",
        ),
    ),
    ImmutableInstruction23x(
        Opcode.ADD_LONG, 0, 0, 2,
    ),
    ImmutableInstruction35c(
        Opcode.INVOKE_VIRTUAL, 3, 6, 0, 1, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/classes/z;", "B",
            listOf("J"),
            "V",
        ),
    ),
    ImmutableInstruction10x(Opcode.RETURN_VOID),
)

// Sucesso local da compra com diamantes, no lugar da chamada ao servidor
// (z5/f.j): sincroniza o saldo atual (sem débito), registra o item em
// e6/o (cosméticos/contadores, mesmo idioma de V3/a.c modo 2) e roda o
// Runnable de sucesso da sessão (ui/store/D.g). Montado via dexlib2 (o
// parser de smali inline rejeita refs como Le6/o; e Lstore/D;).
// Registradores do case em P.run: v3=contexto, v4=sessão D, v5/v6=custo,
// v2=monitor do bloco (NÃO tocar — usado no monitor-exit do handler).
private fun diamondSuccessInstructions(
    skipRunLabel: com.android.tools.smali.dexlib2.builder.Label,
) = listOf<com.android.tools.smali.dexlib2.builder.BuilderInstruction>(
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 1, 3, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/classes/z;", "m",
            listOf("Landroid/content/Context;"),
            "Lcom/holandastudios/yourlife/classes/z;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    BuilderInstruction22c(
        Opcode.IGET_WIDE, 0, 0,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/classes/z;", "i", "J",
        ),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/lang/Long;", "valueOf",
            listOf("J"),
            "Ljava/lang/Long;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
    BuilderInstruction21c(
        Opcode.NEW_INSTANCE, 7,
        ImmutableTypeReference("Ljava/util/HashMap;"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_DIRECT, 1, 7, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/util/HashMap;", "<init>", emptyList(), "V",
        ),
    ),
    BuilderInstruction21c(
        Opcode.CONST_STRING, 0,
        ImmutableStringReference("diamonds"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_VIRTUAL, 3, 7, 0, 1, 0, 0,
        ImmutableMethodReference(
            "Ljava/util/HashMap;", "put",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            "Ljava/lang/Object;",
        ),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 2, 3, 7, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/ui/store/z;", "b",
            listOf("Landroid/content/Context;", "Ljava/util/Map;"),
            "V",
        ),
    ),
    BuilderInstruction21c(
        Opcode.SGET_OBJECT, 0,
        ImmutableFieldReference("Le6/o;", "c", "Le6/n;"),
    ),
    BuilderInstruction22c(
        Opcode.IGET_OBJECT, 1, 4,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/ui/store/D;", "a",
            "Ljava/lang/String;",
        ),
    ),
    BuilderInstruction11n(Opcode.CONST_4, 7, 0),
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 3, 0, 1, 7, 0, 0,
        ImmutableMethodReference(
            "Le6/o;", "a",
            listOf("Le6/n;", "Ljava/lang/String;", "Z"),
            "Le6/n;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    BuilderInstruction21c(
        Opcode.SPUT_OBJECT, 0,
        ImmutableFieldReference("Le6/o;", "c", "Le6/n;"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
        ImmutableMethodReference("Le6/o;", "b", emptyList(), "V"),
    ),
    // Renda permanente local: perm_income_s/l somam em playerPermaIncome
    // (classes/z.l) — no fluxo real esse campo vem do sync do servidor
    // (Z6/j.m) e é a fonte do resumo mensal (z.r) e do "You have +$X/month"
    // da linha. Sem isso o contador sobe (preço escala) mas a renda fica $0.
    // Branchless: amount = 500*eq(perm_income_s) + 1200*eq(perm_income_l);
    // registradores: v3=activity (salva em v5), v4=sessão (preservada p/ D.g).
    BuilderInstruction12x(Opcode.MOVE_OBJECT, 5, 3),
    BuilderInstruction22c(
        Opcode.IGET_OBJECT, 6, 4,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/ui/store/D;", "a",
            "Ljava/lang/String;",
        ),
    ),
    BuilderInstruction21c(
        Opcode.CONST_STRING, 7,
        ImmutableStringReference("perm_income_s"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_VIRTUAL, 2, 6, 7, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/lang/String;", "equals",
            listOf("Ljava/lang/Object;"),
            "Z",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
    BuilderInstruction21s(Opcode.CONST_16, 1, 500),
    BuilderInstruction23x(Opcode.MUL_INT, 0, 0, 1),
    BuilderInstruction22c(
        Opcode.IGET_OBJECT, 6, 4,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/ui/store/D;", "a",
            "Ljava/lang/String;",
        ),
    ),
    BuilderInstruction21c(
        Opcode.CONST_STRING, 7,
        ImmutableStringReference("perm_income_l"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_VIRTUAL, 2, 6, 7, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/lang/String;", "equals",
            listOf("Ljava/lang/Object;"),
            "Z",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT, 1),
    BuilderInstruction21s(Opcode.CONST_16, 2, 1200),
    BuilderInstruction23x(Opcode.MUL_INT, 1, 1, 2),
    BuilderInstruction23x(Opcode.ADD_INT, 0, 0, 1),
    BuilderInstruction12x(Opcode.INT_TO_LONG, 6, 0),
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 1, 5, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/classes/z;", "m",
            listOf("Landroid/content/Context;"),
            "Lcom/holandastudios/yourlife/classes/z;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
    BuilderInstruction22c(
        Opcode.IGET_WIDE, 0, 2,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/classes/z;", "l", "J",
        ),
    ),
    BuilderInstruction23x(Opcode.ADD_LONG, 0, 0, 6),
    BuilderInstruction22c(
        Opcode.IPUT_WIDE, 0, 2,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/classes/z;", "l", "J",
        ),
    ),
    BuilderInstruction22c(
        Opcode.IGET_OBJECT, 0, 4,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/ui/store/D;", "g",
            "Ljava/lang/Runnable;",
        ),
    ),
    // if-eqz v0, :skip_run (label anexado ao nop seguinte pelo caller)
    BuilderInstruction21t(Opcode.IF_EQZ, 0, skipRunLabel),
    BuilderInstruction35c(
        Opcode.INVOKE_INTERFACE, 1, 0, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/lang/Runnable;", "run", emptyList(), "V",
        ),
    ),
)

// Sucesso local do funil de gasto com diamantes do servidor (z5/f.j,
// "spendDiamonds"): em vez da Cloud Function, chama o callback real com
// sucesso e o mapa {diamonds: saldo atual} — mesmo formato que o adapter
// z5/c entrega no sucesso (c(null, map, true)). Os callbacks consumidores
// (V3/a modo 2 via P.run — aqui o P.run nem chega a chamar, pois substitui
// a chamada por nop —, O5/d do resgate de hospital e R5/d do resgate de
// falência) sincronizam o saldo via z.b a partir desse mapa (sem débito,
// como no restante do patch) e seguem seu fluxo de sucesso.
// registerCount=8: v4=context, v5=itemId, v6=tag, v7=callback (parâmetros).
private fun spendDiamondsLocalInstructions() = listOf<com.android.tools.smali.dexlib2.builder.BuilderInstruction>(
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 1, 4, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Lcom/holandastudios/yourlife/classes/z;", "m",
            listOf("Landroid/content/Context;"),
            "Lcom/holandastudios/yourlife/classes/z;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    BuilderInstruction22c(
        Opcode.IGET_WIDE, 0, 0,
        ImmutableFieldReference(
            "Lcom/holandastudios/yourlife/classes/z;", "i", "J",
        ),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/lang/Long;", "valueOf",
            listOf("J"),
            "Ljava/lang/Long;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
    BuilderInstruction21c(
        Opcode.NEW_INSTANCE, 3,
        ImmutableTypeReference("Ljava/util/HashMap;"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_DIRECT, 1, 3, 0, 0, 0, 0,
        ImmutableMethodReference(
            "Ljava/util/HashMap;", "<init>", emptyList(), "V",
        ),
    ),
    BuilderInstruction21c(
        Opcode.CONST_STRING, 0,
        ImmutableStringReference("diamonds"),
    ),
    BuilderInstruction35c(
        Opcode.INVOKE_VIRTUAL, 3, 3, 0, 2, 0, 0,
        ImmutableMethodReference(
            "Ljava/util/HashMap;", "put",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            "Ljava/lang/Object;",
        ),
    ),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    BuilderInstruction11n(Opcode.CONST_4, 0, 0),
    BuilderInstruction11n(Opcode.CONST_4, 1, 1),
    BuilderInstruction35c(
        Opcode.INVOKE_INTERFACE, 4, 7, 0, 3, 1, 0,
        ImmutableMethodReference(
            "Lz5/e;", "c",
            listOf("Ljava/lang/String;", "Ljava/util/Map;", "Z"),
            "V",
        ),
    ),
    BuilderInstruction10x(Opcode.RETURN_VOID),
)

/**
 * Loja inteira de graça (v1.1.3):
 * 1. Play (dinheiro real): todos os botões da GameStoreFragment passam por
 *    `ui/store/z.j(activity, productId, placement)` (único launchBillingFlow
 *    do app). O corpo é substituído pela concessão local equivalente à
 *    compra real, sem abrir o fluxo do Play nem fabricar Purchase/recibo:
 *    `l5/Z.e` aplica o benefício e o evento `yourlife/d` postado no mesmo
 *    LiveData (`yourlife/e.h`) aciona o observer real da MainActivity.
 * 2. Diamantes (itens do mapa `e6/m.b` — perm_*, biz_*, cosméticos...):
 *    `yourlife/P.run` compara o saldo local (`classes/z.i`) com o custo e,
 *    com saldo, chama o servidor (`z5/f.j`, callback `V3/a` modo 2). O
 *    patch força a comparação para "suficiente" e troca a chamada ao
 *    servidor pelo ramo de sucesso local (sincroniza saldo sem débito,
 *    registra o item e roda o Runnable da sessão). Itens perm_income_s/l
 *    também creditam playerPermaIncome (classes/z.l) localmente — no fluxo
 *    real esse campo só é escrito pelo sync do servidor (Z6/j.m).
 * 3. Gasto com diamantes fora da loja (resgate de hospital, resgate de
 *    falência): os únicos chamadores de `z5/f.j` além do P.run são
 *    `E5/e` (callback O5/d) e `business/m` (callback R5/d). O corpo de
 *    `z5/f.j` vira sucesso local imediato — callback real com
 *    {diamonds: saldo atual} —, então esses fluxos completam sem
 *    conta/servidor, como a loja.
 *
 * Limites conhecidos:
 * - sem conta (patch Remove login), o servidor da loja de diamantes não
 *   teria como validar — o bypass local ignora isso por desenho; efeitos
 *   puramente de servidor (ranking por UID etc.) seguem fora;
 * - o teto de compra por token (`purchaseMoney` em `yourlife/e.d`) não é
 *   gravado nos grants locais — consumíveis podem ser comprados de novo
 *   sem limite, como num farm;
 * - restauração de compras continua sendo só de compras reais da Play.
 *
 * Sem PairIP nesta build. Evidência: corpos de `ui/store/z.j`,
 * `yourlife/P.run` (case 0x59–0x78), `V3/a.c` modo 2, `ui/store/z.b`,
 * `l5/Z.e` e dos listeners `W5/c`/`W5/d` sobre o base.apk exato v1.1.3
 * (REA/JADX + dexdump).
 */
@Suppress("unused")
val freeStoreInYourLifePatch = patch(
    name = "Free store",
    description = "Makes all store items free locally (both real-money and diamond items). Do not combine with Remove paid content.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOURLIFE)

    execute {
        verifyTarget(COMPATIBILITY_YOURLIFE)

        StoreBuyFingerprint.method.replaceBodyWithInstructions(
            registerCount = 10,
            newInstructions = storeBuyInstructions(),
        )

        // Gasto com diamantes fora da loja (hospital, resgate de falência):
        // o funil único do servidor vira sucesso local com o saldo atual.
        SpendDiamondsFingerprint.method.replaceBodyWithInstructions(
            registerCount = 8,
            newInstructions = spendDiamondsLocalInstructions(),
        )

        val diamondBuy = DiamondBuyFingerprint.method
        diamondBuy.forceDiamondSufficientBalance()
        diamondBuy.skipDiamondServerCall()
    }
}

private fun MutableMethod.forceDiamondSufficientBalance() {
    val igetIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.IGET_WIDE &&
            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                it.definingClass == "Lcom/holandastudios/yourlife/classes/z;" && it.name == "i"
            } == true
    }
    check(igetIdx >= 0) { "YourLife: saldo de diamantes não encontrado em P.run" }

    val cmpIdx = (igetIdx + 1 until minOf(igetIdx + 4, instructions.size))
        .firstOrNull { idx -> instructions[idx].opcode == Opcode.CMP_LONG }
        ?: error("YourLife: cmp-long do custo em diamantes não encontrado em P.run")

    val reg = (instructions[cmpIdx] as TwoRegisterInstruction).registerA
    replaceInstruction(cmpIdx, "const/4 v$reg, 0x1")
}

private fun MutableMethod.skipDiamondServerCall() {
    val invokeIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_STATIC &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Lz5/f;" && it.name == "j"
            } == true
    }
    check(invokeIdx >= 0) { "YourLife: chamada ao servidor da loja de diamantes não encontrada em P.run" }

    replaceInstruction(invokeIdx, "nop")
    // Label bound ao nop que sobrou do invoke original: se o Runnable for
    // nulo, o if-eqz pula o run() e cai nele (logo depois do bloco inserido).
    val impl = implementation ?: error("YourLife: P.run sem implementation")
    val skipRunLabel = impl.newLabelForIndex(invokeIdx)
    addInstructions(invokeIdx, diamondSuccessInstructions(skipRunLabel))
}

/**
 * Substitui o corpo inteiro do método por instruções dexlib2 já montadas,
 * com [registerCount] explícito (sem passar pelo parser de smali inline).
 */
private fun MutableMethod.replaceBodyWithInstructions(
    registerCount: Int,
    newInstructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            newInstructions,
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    check(clazz.methods.remove(this)) {
        "YourLife: falha ao substituir corpo de $definingClass->$name"
    }
    clazz.methods.add(replacement)
}

/**
 * Substitui o corpo inteiro do método por [smali] com [registerCount]
 * explícito (mesmo padrão de `replaceBody` em thedaycouple/daylio). O NOP
 * temporário só existe para o ImmutableMethod nascer com implementação; é
 * removido depois que o smali é inserido.
 */
private fun MutableMethod.replaceBody(registerCount: Int, smali: String) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(clazz.methods.remove(this)) {
        "YourLife: falha ao substituir corpo de $definingClass->$name"
    }
    clazz.methods.add(replacement)
}
