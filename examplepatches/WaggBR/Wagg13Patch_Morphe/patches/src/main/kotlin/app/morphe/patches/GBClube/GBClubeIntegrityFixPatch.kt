/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gbclube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Patch essencial OCULTO (sem name): sem ele o app patchado abre a tela da Play
// Store ("Acesso Bloqueado") porque detecta que não foi instalado pela Play /
// foi reassinado. Regra do repo (patcher-notes §19): fix de instalação/assinatura
// não é opção do usuário -> patch sem name, puxado por dependsOn() dos patches
// visíveis do app.
//
// Três pontos de checagem no APK 4.2.18 (com.devmarques.gcambrasil, versionCode
// 191), todos verificados no DEX decompilado (jadx) do base.apk do xapk:
//
// 1. PairIP: o AndroidManifest declara android:name="com.pairip.application.Application"
//    e attachBaseContext chama LicenseClient.checkLicense(Context). O fluxo faz
//    performLocalInstallerCheck() (InstallSourceInfo.getInstallingPackageName() !=
//    "com.android.vending" -> falha) e depois liga no ILicensingService da Play.
//    Cortar em checkLicense (return-void no início) desliga o fluxo inteiro —
//    mesmo padrão do BlackmagicCamera/NativeCamera deste repo.
//
// 2. install source visto pelo Dart: o plugin package_info_plus (classe ofuscada
//    LD7/a;) devolve installerStore em c() via getInstallSourceInfo().getInitiatingPackageName()
//    (API 30+). Com adb install esse valor é null e o Dart manda abrir a loja.
//    Devolvemos "com.android.vending" direto.
//
// 3. assinatura vista pelo Dart: LD7/a;->b(PackageManager) devolve buildSignature
//    (SHA-256 hex do certificado de assinatura atual). O Morphe reassina o APK
//    patchado, então devolvemos o SHA-256 do certificado original do app, lido do
//    stamp-cert-sha256 do split config.arm64_v8a do xapk 4.2.18 (bundletool:
//    SHA-256 do X.509 do signing block = mesmo byte[] que Signature.toByteArray()).
// ============================================================================

private object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private const val PACKAGE_INFO_PLUGIN_CLASS = "LD7/a;"

// SHA-256 do certificado original do GB Clube 4.2.18 (fonte: stamp-cert-sha256 do
// split config.arm64_v8a do xapk). É o mesmo valor que package_info_plus calcularia
// (SHA-256 hex minúsculo do DER do certificado) num APK original da Play.
private const val STOCK_CERTIFICATE_SHA256 =
    "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

private const val PLAY_STORE_PACKAGE = "com.android.vending"

@Suppress("unused")
internal val gbClubeIntegrityFixPatch = bytecodePatch {
    compatibleWith(GBCLUBE_COMPATIBILITY)

    execute {
        // 1. PairIP: nunca inicia a checagem de licença/distribuição.
        val checkLicense = PairIpCheckLicenseFingerprint.methodOrNull
            ?: throw PatchException("PairIP LicenseClient.checkLicense(Context) not found")
        checkLicense.addInstructions(0, "return-void")

        // 2 e 3. package_info_plus (LD7/a;): installerStore e buildSignature.
        val plugin = mutableClassDefBy(classDefBy(PACKAGE_INFO_PLUGIN_CLASS))

        val installerStore = plugin.methods.firstOrNull {
            it.name == "c" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("$PACKAGE_INFO_PLUGIN_CLASS->c()Ljava/lang/String; not found")
        installerStore.addInstructions(
            0,
            "const-string v0, \"$PLAY_STORE_PACKAGE\"\nreturn-object v0",
        )

        val buildSignature = plugin.methods.firstOrNull {
            it.name == "b" && it.parameterTypes.map { p -> p.toString() } ==
                listOf("Landroid/content/pm/PackageManager;") && it.returnType == "Ljava/lang/String;"
        } ?: throw PatchException(
            "$PACKAGE_INFO_PLUGIN_CLASS->b(PackageManager)Ljava/lang/String; not found",
        )
        buildSignature.addInstructions(
            0,
            "const-string v0, \"$STOCK_CERTIFICATE_SHA256\"\nreturn-object v0",
        )
    }
}
