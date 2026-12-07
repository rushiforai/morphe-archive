package app.rimixyz.patches.daylio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de net.daylio 1.72.0 (versionCode 291),
 * SHA-256 3ee5911cd7153ad4fe33da609cc501bb313b1e2f3d64828f201fa4c6c0d5b5dc.
 *
 * Atualização do patch de Enable Premium do repo epxec/android-patches
 * (versão antiga, classes f0/k0 e wrapper ri.c): na 1.72.0 o R8 remapeou
 * tudo, mas a estrutura se manteve e os âncoras textuais também:
 * - wrapper de SharedPreferences ri.c -> Lq48; (chaves Lp48;): leitura
 *   genérica ri.c.l -> Lq48;->f(Lp48;)Ljava/lang/Object;, escrita
 *   ri.c.p -> Lq48;->i(Lp48;Ljava/lang/Object;)V. Os campos E
 *   (IS_PRO_VERSION_PURCHASED) e e1 (IS_PREMIUM_EXPIRED) mantiveram o nome.
 * - classe de status premium f0 -> Lpv6; (âncora "p_be_premium_lost").
 * - getter de expirado Lh (k0) -> Lw17;->A()Z: único método do DEX que
 *   lê Lq48;->e1 via Lq48;->f e devolve Z (scan completo em
 *   Daylio-20261206-145750/analysis/dexcheck3-output.txt).
 *
 * Sem PairIP nesta build (0 tipos pairip, sem libpairipcore.so).
 */

/**
 * Árbitro premium (antigo k4()): lê Lq48;->E via Lq48;->f e devolve
 * Boolean.booleanValue. Único Z com esses filtros em Lpv6;.
 */
internal object PremiumStatusFingerprint : Fingerprint(
    definingClass = "Lpv6;",
    name = "x",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lq48;", name = "E", type = "Lp48;"),
        methodCall(
            definingClass = "Lq48;",
            name = "f",
            returnType = "Ljava/lang/Object;",
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)

/**
 * Cópia estática do mesmo getter E em Ldw6; (insns/refs idênticos a x()).
 * Sem forçá-la, checks que passem por ela veriam o valor persistido antes
 * da primeira chamada a Lpv6;->x persistir `true`.
 */
internal object PremiumStatusStaticFingerprint : Fingerprint(
    definingClass = "Ldw6;",
    name = "m",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        fieldAccess(definingClass = "Lq48;", name = "E", type = "Lp48;"),
        methodCall(
            definingClass = "Lq48;",
            name = "f",
            returnType = "Ljava/lang/Object;",
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)

/**
 * Handler de perda de premium (antigo kf(fl.h)): contém "onPremiumLost"/
 * "p_be_premium_lost" e grava E=false via Lq48;->i. Neutralizar impede a
 * revogação local quando a validação de billing falha/expira.
 */
internal object PreventPremiumRevokeFingerprint : Fingerprint(
    definingClass = "Lpv6;",
    name = "C",
    returnType = "V",
    parameters = listOf("Lv44;"),
    filters = listOf(
        string("p_be_premium_lost"),
    ),
)

/**
 * Getter do flag de expirado (antigo Lh()): lê Lq48;->e1 via Lq48;->f.
 * Único método Z do DEX com e1 + f + booleanValue. Forçar false suprime o
 * diálogo de "premium expirado" mesmo se e1=true estiver persistido.
 */
internal object PremiumExpiredGetterFingerprint : Fingerprint(
    definingClass = "Lw17;",
    name = "A",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lq48;", name = "e1", type = "Lp48;"),
        methodCall(
            definingClass = "Lq48;",
            name = "f",
            returnType = "Ljava/lang/Object;",
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)

/**
 * Handler ()V que dispara "p_be_premium_expired" e grava e1=true
 * (equivalente estrutural ao antigo S2()): no-op como defesa em profundidade
 * para a flag nunca ser escrita como true por este caminho.
 */
internal object PremiumExpiredSetterFingerprint : Fingerprint(
    definingClass = "Lsz1;",
    name = "f",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("p_be_premium_expired"),
        fieldAccess(definingClass = "Lq48;", name = "e1", type = "Lp48;"),
    ),
)
