package app.morphe.patches.happymod

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// HappyMod 3.4.5 (versionCode 292), APK único (não é bundle).
// O app vem empacotado com o SecShell (com.SecShell.SecShell.AW + libSecShell.so): o dex
// "real" só existe em memória (injetado em runtime) e o classes.dex visível é só o loader.
// Por isso os patches visíveis NÃO tocam em bytecode: só manifest e network_security_config.
//
// Mas "não tocar no dex" NÃO basta: o SecShell valida hashes de arquivo
// (assets/meta-data/manifest.mf) e o rebuild do Morphe muda manifest/resources,
// então ~7s após abrir ele executa um bloco suicida e o app fecha
// (pc == x0 == 0xa01/0x785, sp == lr == 0). Por isso os patches ocultos de
// desempacotamento (happyModUnpackDexPatch + happyModUnpackResourcesPatch,
// dependências dos três visíveis) removem o packer e injetam os dexes reais
// dumpados da memória. Detalhes em IA-Tools\docs\happymod-notes.md.
internal val HAPPYMOD_COMPATIBILITY = Compatibility(
    name = "HappyMod",
    packageName = "com.happymod.apk",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2EBD59,
    targets = listOf(
        AppTarget(version = "3.4.5"),
    ),
)
