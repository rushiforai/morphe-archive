package app.rimixyz.patches.yourlife

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de com.holandastudios.yourlife v1.1.3
 * (versionCode 30), SHA-256
 * 8f943f2b06fc0ac8a78c56680ab46e86ed1c6abc101cb2fd4a95ea930eb0ec92
 * (bundle .apks APKCubed, classes3.dex).
 *
 * Sem PairIP nesta build (sem marcadores no ZIP/DEX/manifest, sem lib/) —
 * DEX legível, corpos confirmados via REA/JADX + dexdump. Os nomes curtos
 * (y5/g, e6/n, e6/o, l5/Z) são a saída R8 desta versão exata; as âncoras são
 * campos/literais/chamadas estáveis, não só os nomes.
 */

/**
 * Predicado central de ad-free `y5.g.i(Context)Z` (classes3.dex):
 * `if (context == null) return false; if (z.m(context).n) return true;
 * return e6.o.c.a(G.L())` (catch -> false). `n` é a flag do produto pago
 * `no_more_ads` (StoreCatalog$Kind.NO_ADS) gravada no singleton `classes/z`
 * pelo caso NO_ADS de `l5/Z.e`. Consumidores confirmados: `y5.g.h`
 * (rewarded concede sem exibir quando i() é true), `Y5/k0.run`,
 * `MainActivity.H(Z)`, `yourlife/T.run`, `yourlife/w.onClick`, `r6/k.run`.
 */
internal object AdFreeFingerprint : Fingerprint(
    definingClass = "Ly5/g;",
    name = "i",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = "Lcom/holandastudios/yourlife/classes/z;",
            name = "m",
            returnType = "Lcom/holandastudios/yourlife/classes/z;",
        ),
        fieldAccess(
            definingClass = "Lcom/holandastudios/yourlife/classes/z;",
            name = "n",
            type = "Z",
        ),
    ),
)

/**
 * Validade do forever_pass `e6.n.a(J)Z`: `return this.a > j;` (campo `a` é o
 * timestamp de expiração). É o 2º ramo de `y5.g.i` e o corpo inteiro de
 * `career/d.B()` (`e6.o.c.a(System.currentTimeMillis())`, usado para o
 * rótulo free_full/free_full_premium em `h6/D.onClick`).
 */
internal object ForeverPassFingerprint : Fingerprint(
    definingClass = "Le6/n;",
    name = "a",
    returnType = "Z",
    parameters = listOf("J"),
    filters = listOf(
        fieldAccess(
            definingClass = "Le6/n;",
            name = "a",
            type = "J",
        ),
    ),
)

/**
 * Getter da velocidade 2× permanente `classes/o.w()Z`:
 * `return prefs.getBoolean("doubleSpeedForever", false) &&
 * prefs.getBoolean("doubleSpeedOn", true);` (SharedPreferences via o campo
 * `b` do singleton `classes/o`). O item pago é `perm_speed` (Tier FOREVER,
 * 200 diamantes em `e6/m`).
 */
internal object DoubleSpeedForeverFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/classes/o;",
    name = "w",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("doubleSpeedForever"),
        string("doubleSpeedOn"),
    ),
)

/**
 * Predicado genérico de pack fin possuído `fin/g.U(String)Z`:
 * `return e6.o.c != null && e6.o.c.c.contains(str);` (campo `c` de `e6/n` é
 * o Set de productIds possuídos). Consumidores: `fin/g.F` (juros ×0,8 com
 * `fin_investor_plus`), `fin/g.k` (admin_forever) e demais telas fin.
 */
internal object FinOwnedPackFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/fin/g;",
    name = "U",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        fieldAccess(
            definingClass = "Le6/n;",
            name = "c",
            type = "Ljava/util/Set;",
        ),
    ),
)

/**
 * Contador de trips pagas possuídas `shop/d.G()I`: itera a lista `e6/m.c`
 * (`trip_paris`, `trip_maldives`, `trip_japan`, `trip_safari`) contando
 * quantas estão em `e6/o.c.c`. Consumidores (confirmados): placar de
 * prestígio `shop/b.x` (componente `c6/j.e`, peso (G + tripsFeitas)*10/16,
 * teto 10) via `shop/d.m()`/`shop/d.C0()`/`v6/Q.a`/`v6/y.e`, e a tela
 * Shopping (`events/b.o`): carimbos do passaporte (G + trips.size())/16.
 */
internal object TripsOwnedCountFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/shop/d;",
    name = "G",
    returnType = "I",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        fieldAccess(
            definingClass = "Le6/o;",
            name = "c",
            type = "Le6/n;",
        ),
        methodCall(
            definingClass = "Ljava/util/Set;",
            name = "contains",
            returnType = "Z",
        ),
    ),
)

/**
 * `MainActivity.onCreate(Bundle)V` — contém o gate de entrada:
 * `w = prefs.getBoolean("playerRegistered", false)`; se `!w` abre o
 * IntroduceActivity; senão lê `FirebaseAuth.getInstance().f` (usuário
 * corrente, campo ofuscado do SDK) e, se nulo, abre o LoginActivity.
 * Âncoras na ordem das instruções: "playerRegistered" (0825),
 * `FirebaseAuth.getInstance` (0833), "everSignedIn" (08ae).
 */
internal object MainOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("playerRegistered"),
        methodCall(
            definingClass = "Lcom/google/firebase/auth/FirebaseAuth;",
            name = "getInstance",
            returnType = "Lcom/google/firebase/auth/FirebaseAuth;",
        ),
        string("everSignedIn"),
    ),
)

/**
 * `LoginActivity.onCreate(Bundle)V` — tela de conta (Firebase e-mail/Google)
 * + criação de personagem; lê `playerRegistered`/`playerName` do
 * SharedPreferences "gameSystem" logo no início para decidir o passo inicial.
 */
internal object LoginOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/LoginActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("playerRegistered"),
    ),
)

/**
 * Funil único de compra Play `ui/store/z.j(FragmentActivity, String, String)V`:
 * todos os botões da GameStoreFragment (via `W5/c`/`W5/d`) caem aqui com
 * (activity, productId, placement) e ele monta o BillingFlowParams a partir
 * do ProductDetails em cache (`yourlife/e.e`) e chama `launchBillingFlow`.
 * Âncoras na ordem das instruções: "purchase_start" (0078),
 * "launchBillingFlow falhou: " (0115).
 */
internal object StoreBuyFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/ui/store/z;",
    name = "j",
    returnType = "V",
    parameters = listOf(
        "Landroidx/fragment/app/w;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    isStatic = true,
    filters = listOf(
        string("purchase_start"),
        string("launchBillingFlow falhou: "),
    ),
)

/**
 * Predicado de viagem possuída `Y5/q.y0(String)Z`:
 * `return o.c != null && (o.c.c.contains(id) || o.c.c.contains("trips_all"));`
 * (campo `c` de `e6/n` é o Set de possuídos; sget em 0000, iget em 0004,
 * const-string "trips_all" em 000e).
 */
internal object TripsOwnedPredicateFingerprint : Fingerprint(
    definingClass = "LY5/q;",
    name = "y0",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    isStatic = true,
    filters = listOf(
        fieldAccess(
            definingClass = "Le6/n;",
            name = "c",
            type = "Ljava/util/Set;",
        ),
        string("trips_all"),
    ),
)

/**
 * Toggle de velocidade da GameStore (`A5/c.onClick`, case do perm_speed):
 * `putBoolean("doubleSpeedOn", !o.w())` — com `o.w()` forçado, o xor
 * gravaria false; o patch força o valor gravado para true.
 * Ordem: invoke `classes/o.w` (0829) antes do const-string (0832).
 */
internal object SpeedToggleFingerprint : Fingerprint(
    definingClass = "LA5/c;",
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/holandastudios/yourlife/classes/o;",
            name = "w",
            returnType = "Z",
        ),
        string("doubleSpeedOn"),
    ),
)

/**
 * Diálogo do botão de velocidade do HUD (`yourlife/w.onClick`, case 14):
 * escolhe o rótulo "para sempre" lendo `doubleSpeedForever` direto do
 * SharedPreferences (02d8) — com a pref false, mostra o upsell mesmo com
 * `o.w()` forçado. O patch força o resultado desse getBoolean para true.
 */
internal object HudSpeedLabelFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/w;",
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        string("doubleSpeedForever"),
    ),
)

/**
 * Compra com diamantes (`yourlife/P.run()`, case da loja): lê o saldo
 * `classes/z.i` via `z.m()` e compara com o custo (`cmp-long`/`if-gez`);
 * com saldo, chama o servidor (`z5/f.j`) com callback `V3/a` modo 2.
 * Ordem: invoke `z.m` (0059) antes do iget-wide `z.i` (005d).
 */
/**
 * Construtor da tela da loja `GameStoreFragment.g0()V` — monta todas as
 * seções (packs Play, diamantes, forever `perm_*`, no-ads) no container.
 * Ordem das âncoras no corpo: "perm_income_s" (0a9c), "ill_shop_no_ads"
 * (0fe4), "no_more_ads" (1010).
 */
internal object GameStoreBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/profile/GameStoreFragment;",
    name = "g0",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("perm_income_s"),
        string("ill_shop_no_ads"),
        string("no_more_ads"),
    ),
)

/**
 * Porta de entrada do rewarded `y5.g.h(Activity, RewardedAds$Place, y5.f)V`:
 * chama `i(activity)` (ad-free?) logo no início e depois `k(place)` (id do
 * anúncio) para carregar/exibir. Zerar o método remove toda recompensa por
 * anúncio assistido.
 */
/**
 * Criador da view da loja `GameStoreFragment.C(LayoutInflater, ViewGroup,
 * Bundle)View` (onCreateView): guarda `classes/z.m()` no campo `q0` e o
 * ScrollView no `n0` logo no início. Devolver null aqui deixa a aba
 * Compras vazia (o `g0` é só o rebuild das seções).
 */
internal object GameStoreViewFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/profile/GameStoreFragment;",
    name = "C",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/holandastudios/yourlife/classes/z;",
            name = "m",
            returnType = "Lcom/holandastudios/yourlife/classes/z;",
        ),
        fieldAccess(
            definingClass = "Lcom/holandastudios/yourlife/profile/GameStoreFragment;",
            name = "n0",
            type = "Landroid/widget/ScrollView;",
        ),
    ),
)

internal object RewardedShowFingerprint : Fingerprint(
    definingClass = "Ly5/g;",
    name = "h",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/holandastudios/yourlife/ads/RewardedAds${'$'}Place;",
        "Ly5/f;",
    ),
    isStatic = true,
    filters = listOf(
        methodCall(
            definingClass = "Ly5/g;",
            name = "i",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Ly5/g;",
            name = "k",
            returnType = "Ljava/lang/String;",
        ),
    ),
)

/**
 * Funil único de gasto com diamantes no servidor `z5.f.j(Context, String,
 * String, Lz5/e;)V` ("spendDiamonds"): dedup por item (30s) + chamada à
 * Cloud Function via `z5/f.b`, com o callback embrulhado no adapter `z5/c`
 * (sucesso -> `c(null, map, true)`). Chamadores confirmados: `yourlife/P`
 * (loja via z.e0 — o Free store já troca essa chamada por nop),
 * `E5/e` (resgate de hospital, callback O5/d) e `business/m` (resgate de
 * falência, callback R5/d). Âncora: literal "spendDiamonds".
 */
internal object SpendDiamondsFingerprint : Fingerprint(
    definingClass = "Lz5/f;",
    name = "j",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lz5/e;",
    ),
    isStatic = true,
    filters = listOf(
        string("spendDiamonds"),
    ),
)

internal object DiamondBuyFingerprint : Fingerprint(
    definingClass = "Lcom/holandastudios/yourlife/P;",
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/holandastudios/yourlife/classes/z;",
            name = "m",
            returnType = "Lcom/holandastudios/yourlife/classes/z;",
        ),
        fieldAccess(
            definingClass = "Lcom/holandastudios/yourlife/classes/z;",
            name = "i",
            type = "J",
        ),
    ),
)
