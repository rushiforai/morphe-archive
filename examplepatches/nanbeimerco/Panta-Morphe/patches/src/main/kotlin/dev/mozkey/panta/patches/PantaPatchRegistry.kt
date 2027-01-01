package dev.mozkey.panta.patches

import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Patch
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import com.akshaykadam.pixelboard.patches.shared.stringOption
import dev.mozkey.panta.patches.branding.pantaRebrandResourcePatch
import dev.mozkey.panta.patches.engine.mozkeyEngineBridgePatch
import dev.mozkey.panta.patches.engine.mozkeyNativeLibsResourcePatch
import dev.mozkey.panta.patches.engine.mozkeySegmentStripPatch
import dev.mozkey.panta.patches.engine.mozkeySoftCommitPatch
import dev.mozkey.panta.patches.keys.pantaKeyDefCachePatch
import dev.mozkey.panta.patches.keys.pantaModeKeySwipeResourcePatch
import dev.mozkey.panta.patches.offline.pantaOfflineResourcePatch
import dev.mozkey.panta.patches.settings.mozkeySettingsResourcePatch
import dev.mozkey.panta.patches.theme.pantaGlassThemeResourcePatch
import dev.mozkey.panta.patches.theme.pantaScienceThemeResourcePatch

val pantaMozkeyEnginePatch = resourcePatch(
    name = "Mozkey Japanese Engine",
    description = "Gboard の日本語入力エンジンを Mozkey と Zenz のニューラル変換に置き換え、" +
        "確定状態での入力（SoftCommit）、文節編集バー（SegmentStrip）、キーの長押しポップアップ、" +
        "日本語入力の設定画面を追加します（辞書と Zenz モデルはアプリ内で取得できます）。",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val mozcDataPath = stringOption(
        key = "mozc_data_path",
        title = "mozc.data のパス（任意）",
        description = "パッチ適用時に埋め込む mozc.data の端末内のパスです。" +
            "空のままなら、インストール後に設定の「日本語入力」から取得または取り込みます。",
        required = false,
    )
    val zenzModelPath = stringOption(
        key = "zenz_model_path",
        title = "zenz.gguf のパス（任意）",
        description = "パッチ適用時に埋め込む zenz.gguf の端末内のパスです。" +
            "空のままなら、インストール後に設定の「日本語入力」から取得または取り込みます。",
        required = false,
    )

    dependsOn(
        mozkeyEngineBridgePatch,
        mozkeySoftCommitPatch,
        mozkeySegmentStripPatch,
        mozkeyNativeLibsResourcePatch(
            mozcDataPathProvider = { mozcDataPath.value },
            zenzModelPathProvider = { zenzModelPath.value },
        ),
        mozkeySettingsResourcePatch,
        pantaModeKeySwipeResourcePatch,
        pantaKeyDefCachePatch,
        pantaGlassThemeResourcePatch,
    )
}

val pantaScienceThemePatch = resourcePatch(
    name = "Panta Science Theme",
    description = "Gboard に濃い青のテーマ（Science）を追加します。",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(pantaScienceThemeResourcePatch)
}

val pantaBrandingPatch = resourcePatch(
    name = "Panta Branding",
    description = "ランチャーのアイコンと、設定・キーボード画面の表示名を Panta にします。",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(pantaRebrandResourcePatch)
}

// Off unless chosen (Morphe's Expert mode): voice typing, GIF search, language packs and the
// in-app dictionary and model downloads stop working without the network.
val pantaOfflinePatch = resourcePatch(
    name = "Panta Offline Mode",
    description = "インターネット権限を外し、キーボードがどのサーバーにも接続できないようにします。" +
        "オンラインの音声入力、GIF・ステッカー検索、言語パックの取得、アプリ内の辞書・モデルの取得は" +
        "使えなくなります（これらのファイルは端末から取り込めます）。",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(pantaOfflineResourcePatch)
}

internal val pantaPublishedPatches: Set<Patch<*>> = linkedSetOf(
    pantaMozkeyEnginePatch,
    pantaScienceThemePatch,
    pantaBrandingPatch,
    pantaOfflinePatch,
)
