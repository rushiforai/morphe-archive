package app.rimixyz.patches.readest

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de com.bilingify.readest 0.12.26 (versionCode 12027).
 * Bundle analisado: SHA-256 DB22541C0F6F17D56B5F611BC20A991E11D644B73D536A95952CDD1DC922FA93;
 * base.apk D8ABCBC6D177C224C88879036E639A347B22C670289F2418B7CC7CE1ADDA0EF6.
 *
 * Análise via REA (jadx-headless-mcp 0.8.0) + runtime Frida no LDPlayer (Android 14).
 * Nenhuma fingerprint usa ordinal puro: combinam classe, assinatura e
 * chamadas/literais estáveis do corpo confirmado.
 */

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

/**
 * Único ponto de entrada do PairIP no app: a Application declarada no manifesto
 * (`com.pairip.application.Application`, estende diretamente
 * `android.app.Application`) chama `LicenseClient.checkLicense(Context)` em
 * `attachBaseContext`, antes do `super`. O corpo de `checkLicense` confirma os
 * três filtros na ordem (log de contexto nulo -> `isIsolatedProcess` -> log de skip).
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

private const val RUST_WEBVIEW_CLIENT = "Lcom/bilingify/readest/RustWebViewClient;"
private const val RUST_BRIDGE = "Lcom/bilingify/readest/Rust;"

/**
 * Interceptador de requisições do WebView (Tauri): no ramo principal
 * (`e == null`) delega ao nativo `Rust.handleRequest(id, request, q)` e marca
 * `Cache-Control: no-store` na resposta. É logo após esse `invoke-static`
 * (e o `move-result-object` seguinte) que o patch injeta a reescrita dos
 * chunks JS do frontend.
 */
internal object RustWebViewInterceptRequestFingerprint : Fingerprint(
    definingClass = RUST_WEBVIEW_CLIENT,
    name = "shouldInterceptRequest",
    returnType = "Landroid/webkit/WebResourceResponse;",
    parameters = listOf(
        "Landroid/webkit/WebView;",
        "Landroid/webkit/WebResourceRequest;",
    ),
    // Ordem dos filtros = ordem das instruções no corpo.
    filters = listOf(
        methodCall(definingClass = RUST_BRIDGE, name = "handleRequest"),
        string("no-store"),
        string("Cache-Control"),
    ),
)
