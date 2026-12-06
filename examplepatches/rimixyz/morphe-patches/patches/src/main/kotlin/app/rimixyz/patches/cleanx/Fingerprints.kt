package app.rimixyz.patches.cleanx

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de com.xstudios.cleanx 1.0.10 (versionCode 37),
 * SHA-256 80d3de828e682e84d69a803c8e86c562dd4f4fda45dc137f9cec188e43fd9afa.
 *
 * O nome ofuscado da classe do árbitro (`Le9;`) é estável apenas nesta versão; o
 * TargetGuard e o compatibleWith com assinatura impedem aplicação em outro alvo.
 * Análise estática via REA (jadx-headless-mcp 0.8.0) sobre o base.apk exato.
 */

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val ADAPTY_PROFILE = "Lcom/adapty/models/AdaptyProfile;"
private const val ADAPTY_ACCESS_LEVEL = "Lcom/adapty/models/AdaptyProfile\$AccessLevel;"
private const val ADAPTY_IMMUTABLE_MAP = "Lcom/adapty/utils/ImmutableMap;"

// ---------------------------------------------------------------------------
// Gate premium
// ---------------------------------------------------------------------------

/**
 * Árbitro único do estado premium do app: `Le9;->g()Z`.
 *
 * Corpo confirmado por descompilação (REA/jadx):
 *   profile = (AdaptyProfile) this.e.getValue()
 *   return profile != null &&
 *          profile.getAccessLevels().get("premium")?.isActive() == true
 *
 * Todos os gates passam por aqui: guarda de navegação que monta Route$Paywall,
 * features atrás das flags Remote Config (deletePhotosPremium etc.), paywall de
 * sessão e o auto-dismiss "Already premium without active purchase" (11 chamadores
 * diretos no classes3.dex). O mesmo cálculo é refeito na escrita do perfil
 * (`a(AdaptyProfile, int)`) e na checagem pós-restore, mas a leitura é este método.
 */
internal object PremiumArbiterFingerprint : Fingerprint(
    definingClass = "Le9;",
    name = "g",
    returnType = "Z",
    parameters = emptyList(),
    // Ordem dos filtros = ordem das instruções no corpo (getAccessLevels -> "premium" -> get -> isActive).
    filters = listOf(
        methodCall(definingClass = ADAPTY_PROFILE, name = "getAccessLevels"),
        string("premium"),
        methodCall(definingClass = ADAPTY_IMMUTABLE_MAP, name = "get"),
        methodCall(definingClass = ADAPTY_ACCESS_LEVEL, name = "isActive", returnType = "Z"),
    ),
)

/**
 * Publicação do estado premium reativo: `Le9;->a(AdaptyProfile, int)`.
 *
 * Além do `g()` imperativo, telas assinam o estado publicado aqui: o método grava o
 * perfil em `e` e publica em `c` o objeto `k98.a` (premium) ou `i98.a` (free),
 * conforme `accessLevels["premium"]?.isActive()`. Para conta sem o nível "premium"
 * no perfil, o cálculo cai em free mesmo com `isActive` forçado (nível ausente ⇒
 * nunca chama o getter). O patch força o booleano local (`v2`) para 1 antes da
 * publicação, cobrindo perfil sem o nível.
 */
internal object PremiumStatePublishFingerprint : Fingerprint(
    definingClass = "Le9;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lcom/adapty/models/AdaptyProfile;", "I"),
    filters = listOf(
        string("Skipping profile write from stale session epoch ("),
        string("premium"),
        methodCall(definingClass = ADAPTY_ACCESS_LEVEL, name = "isActive", returnType = "Z"),
    ),
)

/**
 * Inicialização da assinatura: `Le9;->f(Continuation)`.
 *
 * Registra o listener de perfil do Adapty, publica o estado inicial `j98.a` e busca
 * o perfil (`"initialize"`). No caminho de erro dessa busca, publica `i98.a` (free)
 * em `c`. O patch troca essa publicação de erro para `k98.a` (premium), para o
 * estado reativo não voltar a free quando o fetch falha (ex.: offline).
 */
internal object PremiumInitStateFingerprint : Fingerprint(
    definingClass = "Le9;",
    name = "f",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lbv1;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/adapty/Adapty;",
            name = "setOnProfileUpdatedListener",
        ),
        string("initialize"),
    ),
)

/**
 * Getter do entitlement no modelo do Adapty: `AccessLevel.isActive()`.
 *
 * Corpo confirmado: `return this.isActive` (campo vindo do perfil/cache do SDK).
 * É a montante dos dois caminhos de leitura do app: o `g()` imperativo e a publicação
 * no StateFlow de estado (`a(AdaptyProfile, int)` grava `e` e publica o booleano em
 * `c` a partir deste getter). Forçar `true` aqui cobre os dois — inclusive telas que
 * assinam o estado publicado em vez de chamar `g()`. Único access level usado pelo
 * app: `"premium"`.
 */
internal object AdaptyAccessLevelActiveFingerprint : Fingerprint(
    definingClass = ADAPTY_ACCESS_LEVEL,
    name = "isActive",
    returnType = "Z",
    parameters = emptyList(),
)

// ---------------------------------------------------------------------------
// Banner de trial (home + Ajustes)
// ---------------------------------------------------------------------------

/**
 * Badge "Teste grátis" da home: `Lr32;->T(int, Composer, Modifier, Function0)`.
 *
 * Composable puro (ícone de brilho + texto `clean_free_trial_badge_label`,
 * clicável). Não lê estado premium: aparece incondicionalmente para todos.
 * Retornar cedo no início esconde o badge sem efeitos colaterais.
 */
internal object TrialBadgeFingerprint : Fingerprint(
    definingClass = "Lr32;",
    name = "T",
    returnType = "V",
    parameters = listOf("I", "Lpn3;", "Lbh5;", "Lkotlin/jvm/functions/Function0;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getValue"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getDrawable"),
    ),
)

/**
 * Card "pro" de Ajustes: `Lxn7;->j(Function0, Composer, int)`.
 *
 * Composable puro (título, três features e CTA `settings_get_trial`, card inteiro
 * clicável). Também incondicional — não consulta o entitlement. Retornar cedo no
 * início esconde o card sem efeitos colaterais.
 */
internal object SettingsProCardFingerprint : Fingerprint(
    definingClass = "Lxn7;",
    name = "j",
    returnType = "V",
    parameters = listOf("Lkotlin/jvm/functions/Function0;", "Lpn3;", "I"),
    filters = listOf(
        methodCall(definingClass = "Lwz5;", name = "q"),
    ),
)

// ---------------------------------------------------------------------------
// PairIP license check
// ---------------------------------------------------------------------------

/**
 * Único ponto de entrada do PairIP no app: a Application declarada no manifesto
 * (`com.pairip.application.Application`, que estende `com.xstudios.cleanx.CleanX`)
 * chama `checkLicense` em `attachBaseContext`, antes de delegar à Application real.
 * Fora do classes2.dex não há outras referências ao PairIP.
 */
internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    // Ordem dos filtros = ordem das instruções no corpo (string -> isIsolatedProcess -> string).
    filters = listOf(
        string("Cannot check license with null context."),
        methodCall(definingClass = PAIRIP_LICENSE_CLIENT, name = "isIsolatedProcess"),
        string("Skipping license check in isolated process."),
    ),
)
