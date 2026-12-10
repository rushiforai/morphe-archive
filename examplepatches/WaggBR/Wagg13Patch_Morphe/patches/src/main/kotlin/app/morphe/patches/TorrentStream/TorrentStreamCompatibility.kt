package app.morphe.patches.torrentstream

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TorrentStreamCompatibility {
    // Travado em 2.0.4 (versionCode 13) de propósito: o R8 renomeia as classes a cada versão
    // (fr4, xp0, e9...), então os fingerprints foram escritos para esta build. Quando possível
    // eles ancoram em strings/nomes que o R8 não troca ("Subscription(isPremium=", AppRemoteConfig),
    // mas só 2.0.4 foi conferida contra o smali.
    //
    // Aplicar no APK BASE de dentro do .xapk (com.inceptionapps.torrentstream.apk); os splits
    // (config.*.apk) não têm código e não precisam de patch.
    val TORRENT_STREAM = Compatibility(
        name = "Torrent Stream",
        packageName = "com.inceptionapps.torrentstream",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.0.4", versionCode = 13)
        )
    )
}
