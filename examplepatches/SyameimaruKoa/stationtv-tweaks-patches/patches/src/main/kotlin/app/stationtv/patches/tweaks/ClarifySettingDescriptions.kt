package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV

val clarifySettingDescriptionsPatch = patch(
    name = "Clarify setting descriptions",
    description = "Rewrites unclear stock setting descriptions and labels in plain Japanese.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        val replacements = mapOf(
            "label_video_decode_setting_description" to
                "映像のデコード方式を選びます。縦はインターレースのフィールド単位（半分の高さ）でデコードします。デインターレース処理はありません。違いは横の解像度だけです。",
            "label_select_video_decode_soft_1" to
                "ソフトウェアデコード（軽量：横の解像度 半分）",
            "label_select_video_decode_soft_2" to
                "ソフトウェアデコード（高画質：横の解像度 フル）",
            "label_segment_change_setting_description" to
                "受信する放送（ワンセグ／フルセグ）を選びます。ワンセグだけにするとバッテリーを節約できます。",
            "label_terminal_unique_setting_description" to
                "デコード映像の色形式（YUV形式）を切り替えます。設定1＝標準形式、設定2＝カスタム形式1、設定3＝カスタム形式2。標準で色や映像が乱れる機種向けの互換設定です。",
            "label_select_terminal_unique_setting_1" to
                "設定1（標準の色形式）",
            "label_select_terminal_unique_setting_2" to
                "設定2（カスタム色形式1）",
            "label_select_terminal_unique_setting_3" to
                "設定3（カスタム色形式2）",
            "label_terminal_unique_ui_setting_description" to
                "画面幅の扱いを切り替えます。設定2は画面幅を1ピクセル広く計算します。右端の表示が切れるなど、UIがずれる機種向けの補正です。",
            "label_select_terminal_unique_ui_setting_1" to
                "設定1（標準）",
            "label_select_terminal_unique_ui_setting_2" to
                "設定2（画面幅＋1ピクセル）",
            "label_cas_information_description" to
                "フルセグ受信で記録されたCAS情報を初期化します。通常は操作不要です。"
        )
        resourceXml("res/values-ja/strings.xml").use { xml ->
            xml.elements("string").forEach { element ->
                replacements[element.attribute("name")]?.let { element.text = it }
            }
        }
    }
}
