package app.morphe.patches.mediafire

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// MediaFire 5.9.18 (xapk da APKPure, versionCode 200009).
// App React Native + Hermes: a lógica fica em assets/index.android.bundle (bytecode). Os patches
// editam funções por índice e conferem nome, tamanho e SHA-256 antes de gravar, então ficam
// presos a esta versão exata (outra versão = falha clara em vez de patch que não faz nada).
internal val MEDIAFIRE_COMPATIBILITY = Compatibility(
    name = "MediaFire",
    packageName = "com.mediafire.android",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x0070F0,
    targets = listOf(AppTarget(version = "5.9.18")),
)

internal const val MEDIAFIRE_BUNDLE = "assets/index.android.bundle"
