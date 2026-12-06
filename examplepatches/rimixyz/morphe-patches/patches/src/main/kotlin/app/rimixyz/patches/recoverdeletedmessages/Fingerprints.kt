package app.rimixyz.patches.recoverdeletedmessages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints para Recover Deleted Messages 1.0.30 / versionCode 30
 * (recover.deleted.messages.business.messagerecovery).
 *
 * Âncoras confirmadas no base.apk analisado (SHA-256 do bundle
 * F636E2B4479C241D0F9DAE9B08506975012F3341591D865FC02C7F46865270EC;
 * base.apk classes2.dex). O manager de compras é ofuscado (Lqb/e;), por
 * isso os filtros usam strings e chamadas estáveis, nunca offsets.
 */

private const val BILLING_MANAGER = "Lqb/e;"

/**
 * Setter estático do estado premium: grava `putBoolean("vip", valor)` no
 * SharedPreferences "VDApp" a partir do parâmetro boolean. É o único ponto
 * de escrita persistida do gate; os chamadores já atualizaram o campo
 * estático `s` antes de chamá-lo.
 */
internal object PremiumSetterFingerprint : Fingerprint(
    definingClass = BILLING_MANAGER,
    name = "c",
    returnType = "V",
    parameters = listOf("Z"),
    isStatic = true,
    filters = listOf(
        string("isVip"),
        string("vip"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences\$Editor;",
            name = "putBoolean",
        ),
    ),
)

/**
 * Construtor do manager de compras. Ao final, ele carrega o cache
 * `getBoolean("vip", false)` para o campo estático `s`.
 */
internal object PremiumInitFingerprint : Fingerprint(
    definingClass = BILLING_MANAGER,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    filters = listOf(
        string("vip"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
        ),
    ),
)

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

/**
 * Único ponto de entrada do PairIP neste app: a Application declarada no
 * manifesto (com.pairip.application.Application) chama `checkLicense` em
 * `attachBaseContext`. Não há VMRunner, StartupLauncher nem
 * SignatureCheck do PairIP nesta build — só a camada de licença.
 */
internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("Cannot check license with null context."),
        methodCall(definingClass = PAIRIP_LICENSE_CLIENT, name = "isIsolatedProcess"),
    ),
)
