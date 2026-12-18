package app.morphe.patches.happymod

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

// Desempacotamento do HappyMod 3.4.5 (parte recursos): remove o packer
// SecShell/Bangcle do APK e aponta o manifest para a Application real.
//
// O SecShell valida hashes de arquivo (assets/meta-data/manifest.mf) e o
// rebuild do Morphe muda manifest/resources, entao ~7s apos abrir ele executa
// um bloco suicida (pc == x0 == 0xa01/0x785, sp == lr == 0) e o app fecha --
// mesmo com o dex intacto. A assinatura do APK NAO e verificada (original
// so reassinado abre normal). Neutralizar os blocos em runtime funciona, mas
// em disco a lib esta cifrada e o decryptor rejeita byte trocado, entao a
// correcao e remover o packer: os dexes reais (dumpados da memoria de um
// processo original rodando, com root) entram pelo happyModUnpackDexPatch.
//
// Ver IA-Tools\docs\happymod-notes.md para o diagnostico completo e a tabela
// de verificacao (original x patchado x so-reassinado x unpacked, no aparelho).
//
// Sem `name`: essencial para qualquer patch visivel funcionar (sem ele o app
// crasha sozinho). AGENTS.md, "Patch selection".
@Suppress("unused")
internal val happyModUnpackResourcesPatch = resourcePatch {
    compatibleWith(HAPPYMOD_COMPATIBILITY)

    execute {
        // Tira o runtime do packer das tres ABIs presentes no APK.
        val secShellLibs = listApkEntries("lib/").filter { "libSecShell" in it.substringAfterLast('/') }
        if (secShellLibs.isEmpty()) {
            throw PatchException("HappyMod: libSecShell*.so não encontrado (versão diferente de 3.4.5?).")
        }
        secShellLibs.forEach { delete(it) }

        // E o material de integridade que ele conferia (hashes + RSA).
        val metaData = listApkEntries("assets/meta-data/")
        if (metaData.isEmpty()) {
            throw PatchException("HappyMod: assets/meta-data/ não encontrado (versão diferente de 3.4.5?).")
        }
        metaData.forEach { delete(it) }

        // Application real (a do packer, com.SecShell.SecShell.AW, sumiu com o
        // classes.dex visivel; HappyApplication esta nos dexes dumpados) e fora
        // o factory/provider do SecShell.
        document("AndroidManifest.xml").use { doc ->
            if (!doc.setApplicationAttribute("android:name", "com.happymod.apk.HappyApplication")) {
                throw PatchException("HappyMod: <application> não encontrado no AndroidManifest.xml.")
            }
            val application = doc.elements("application").first()
            application.removeAttribute("android:appComponentFactory")

            val secShellProvider = doc.elements("provider").firstOrNull {
                it.getAttribute("android:name") == "com.SecShell.SecShell.CP"
            } ?: throw PatchException("HappyMod: provider do SecShell não encontrado no manifest.")
            secShellProvider.parentNode?.removeChild(secShellProvider)
        }
    }
}
