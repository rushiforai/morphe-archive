package app.morphe.patches.payback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// PATCHES INTERNOS (sem name): dependências ocultas puxadas por dependsOn(...) do
// patch visível "Mod menu".
//
// 1) paybackModMenuResourcesPatch (rawResourcePatch): empacota o liban0nmods.so
//    v1.6 (arm64-v8a, sha256
//    C60CF2F7B5CAF9EF481B55094C489099D9EEE8F1593A3FA10B42366810D703A6) como
//    patches/src/main/resources/payback/liban0nmods.so e o copia para
//    lib/arm64-v8a/liban0nmods.so no APK alvo. Fonte:
//    Payback3_v3.0.6_an0nmods-v1.6.apk (lib/arm64-v8a/liban0nmods.so) — binário
//    de terceiro, build privado.
//    Também empacota a lib própria libpaybackmoney.so (dinheiro ilimitado, ver
//    PaybackMoney.java): trava o campo de dinheiro ($) em ctx+0x7ef8
//    (ctx = *(base+0x5cd610), global .bss de libpayback3.so) a cada 200 ms
//    enquanto a opção está ativa. Fonte: IA-Tools/scratch/payback-3-modmenu/money.
// 2) paybackModMenuManifestPatch (resourcePatch): o manifest da 3.0.6 declara
//    android:extractNativeLibs="false"; sem "true" o loader não acha a .so
//    adicionada (precedente: 70ny0 InjectNativeLibPatch / ajstrick81
//    BundleNativeHookPatch). Também registra o ContentProvider da extensão que
//    instala o overlay (precedente: Alastor-Kaneki RedditGalleryOriginalsPatch).
//    Fica em resourcePatch porque document("AndroidManifest.xml") só enxerga o
//    manifest decodificado; rawResourcePatch/bytecodePatch não decodificam recursos
//    (padrão do PixelCameraAiEnhancePatch: rawResourcePatch para arquivos +
//    resourcePatch para o manifest).
// Só adiciona/ajusta componentes; idempotente.
// ============================================================================

private const val PAYBACK_NATIVE_LIB = "lib/arm64-v8a/liban0nmods.so"
private const val PAYBACK_MONEY_LIB = "lib/arm64-v8a/libpaybackmoney.so"
private const val PAYBACK_GUARD_LIB = "lib/arm64-v8a/libpaybackguard.so"
private const val MOD_MENU_PROVIDER = "app.morphe.extension.payback.PaybackModMenuInitProvider"
private const val MOD_MENU_AUTHORITY = "net.apex_designs.pb3.morphe.modmenu"

internal val paybackModMenuResourcesPatch = rawResourcePatch {
    compatibleWith(PaybackCompatibility.PAYBACK_3_306)

    execute {
        check(listApkEntries("lib/arm64-v8a").isNotEmpty()) {
            "Payback: lib/arm64-v8a ausente no APK alvo"
        }

        val so = object {}.javaClass.getResourceAsStream("/payback/liban0nmods.so")
            ?.use { it.readBytes() }
            ?: throw PatchException("Payback: recurso /payback/liban0nmods.so ausente no bundle")
        get(PAYBACK_NATIVE_LIB).apply {
            parentFile?.mkdirs()
            writeBytes(so)
        }

        // Dinheiro ilimitado: lib própria que trava o campo de dinheiro ($) do jogo (ver PaybackMoney).
        val money = object {}.javaClass.getResourceAsStream("/payback/libpaybackmoney.so")
            ?.use { it.readBytes() }
            ?: throw PatchException("Payback: recurso /payback/libpaybackmoney.so ausente no bundle")
        get(PAYBACK_MONEY_LIB).apply {
            parentFile?.mkdirs()
            writeBytes(money)
        }

        // God Mode: guard nativo supplemental (ver PaybackGodGuard.java). Fonte:
        // IA-Tools/scratch/payback-3-modmenu/guard/paybackguard.c — intercepta os 21 pontos de
        // subtração de vida (+0x600) e 52 pontos seguros de estado 6/7/18 (+0x7e4) do player em
        // libpayback3.so 3.0.6 (inclui a explosão em 0x2ca508 e o ragdoll em 0x2b0370), forçando
        // vida 32000 e estado 2 quando a instrução age sobre o player cacheado do liban0nmods.so.
        // Também expõe o helper JNI de wanted (PaybackPolice: lê/limpa +0x5df/0x5e0 do player).
        val guard = object {}.javaClass.getResourceAsStream("/payback/libpaybackguard.so")
            ?.use { it.readBytes() }
            ?: throw PatchException("Payback: recurso /payback/libpaybackguard.so ausente no bundle")
        get(PAYBACK_GUARD_LIB).apply {
            parentFile?.mkdirs()
            writeBytes(guard)
        }
    }
}

internal val paybackModMenuManifestPatch = resourcePatch {
    compatibleWith(PaybackCompatibility.PAYBACK_3_306)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Payback: <application> ausente no AndroidManifest.xml")
            application.setAttribute("android:extractNativeLibs", "true")

            val hasProvider = (0 until application.getElementsByTagName("provider").length)
                .any {
                    (application.getElementsByTagName("provider").item(it) as Element)
                        .getAttribute("android:name") == MOD_MENU_PROVIDER
                }
            if (!hasProvider) {
                application.appendChild(doc.createElement("provider").apply {
                    setAttribute("android:name", MOD_MENU_PROVIDER)
                    setAttribute("android:authorities", MOD_MENU_AUTHORITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:enabled", "true")
                    setAttribute("android:initOrder", "100")
                })
            }
        }
    }
}
