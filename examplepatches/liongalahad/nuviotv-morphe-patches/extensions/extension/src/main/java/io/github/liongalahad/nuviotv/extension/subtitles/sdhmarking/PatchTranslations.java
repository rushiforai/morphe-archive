package io.github.liongalahad.nuviotv.extension.subtitles.sdhmarking;

import io.github.liongalahad.nuviotv.extension.settings.MorpheTranslations;

/** Owned translation catalogue. Columns: en, es, it, de, fr, pt, ja, ko, zh-Hans, zh-Hant. */
final class PatchTranslations {
    private PatchTranslations() {}
    static void register() { MorpheTranslations.register(ENTRIES); }
    static final String[][] ENTRIES = {
        {"Subtitles", "Subtítulos", "Sottotitoli", "Untertitel", "Sous-titres", "Legendas", "字幕", "자막", "字幕", "字幕"},
        {"Configure subtitle patch settings", "Configura los parches de subtítulos", "Configura le patch dei sottotitoli", "Untertitel-Patches konfigurieren", "Configurer les patchs de sous-titres", "Configurar patches de legendas", "字幕パッチを設定", "자막 패치 설정", "配置字幕补丁设置", "設定字幕修補程式"},
        {"Mark SDH subtitles", "Marcar subtítulos SDH", "Contrassegna i sottotitoli SDH", "SDH-Untertitel kennzeichnen", "Marquer les sous-titres SDH", "Identificar legendas SDH", "SDH 字幕を識別表示", "SDH 자막 표시", "标记 SDH 字幕", "標記 SDH 字幕"},
        {"Label SDH tracks from metadata and scan English subtitles for repeated annotations.", "Marca las pistas SDH según sus metadatos y busca anotaciones repetidas en los subtítulos en inglés.", "Contrassegna le tracce SDH in base ai metadati e cerca annotazioni ripetute nei sottotitoli inglesi.", "Kennzeichnet SDH-Spuren anhand der Metadaten und sucht in englischen Untertiteln nach wiederholten Anmerkungen.", "Identifie les pistes SDH grâce aux métadonnées et recherche les annotations répétées dans les sous-titres anglais.", "Identifica as faixas SDH pelos metadados e procura anotações repetidas nas legendas em inglês.", "メタデータで SDH トラックを識別し、英語字幕の繰り返し現れる注釈を検出します。", "메타데이터로 SDH 트랙을 표시하고 영어 자막에서 반복되는 주석을 찾습니다.", "根据元数据标记 SDH 字幕轨，并检测英文字幕中重复出现的注释。", "根據中繼資料標記 SDH 字幕軌，並偵測英文字幕中重複出現的註解。"},
    };
}
