package dev.utaa.linimal.extension.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.utaa.linimal.extension.config.LinimalFeature;

/** アプリに同梱する更新履歴。新しい順に並べ、確認済みの版より新しい項目だけを表示します。 */
final class UpdateNotes {
    static final class Item {
        final String title;
        final String description;

        Item(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    private static final class Release {
        final String version;
        final List<LinimalFeature> features;
        final List<Item> items;

        Release(String version, List<LinimalFeature> features, Item... items) {
            this.version = version;
            this.features = features;
            this.items = Arrays.asList(items);
        }
    }

    // 公開版単位でまとめます。途中の検証版でガイドを閉じても、未公開の変更点は省きません。
    private static final List<Release> RELEASES = Arrays.asList(
            new Release(null, Arrays.asList(LinimalFeature.FONT_SETTINGS_ENTRY, LinimalFeature.FONT_PREMIUM_PROMOTION),
                    new Item("送信取消時の案内を非表示",
                            "送信取消の確認画面と取消履歴で、LINE Premium の登録案内を非表示にします。"),
                    new Item("フォントのプレビュー",
                            "Linimal の外観設定で、取り込んだフォントの書体を確認できるようになりました。"),
                    new Item("アプリアイコンの維持",
                            "カスタムフォントを反映するために再起動すると、アプリアイコンが既定に戻ることがある問題を修正しました。")),
            new Release("0.18.0", Collections.emptyList(),
                    new Item("トーク内のカメラ",
                            "一部の端末で撮影できない問題への対策として、カメラと撮影前後の画面を AMOLED テーマの対象から外しました。"),
                    new Item("更新時のご案内",
                            "更新後は変更点だけを表示します。使い方ガイドは Linimal 設定からいつでも開けます。")),
            new Release("0.17.0", Collections.singletonList(LinimalFeature.KEEP_UNSENT_MESSAGES)),
            // ガイド導入前の版からの更新では 0.17.0 の新機能も案内します。
            new Release("0.16.0", Collections.emptyList()));

    final List<Item> items = new ArrayList<>();
    private final List<LinimalFeature> features = new ArrayList<>();

    private UpdateNotes() {
    }

    static UpdateNotes since(String seenVersion) {
        // 履歴のない旧版は全件。未知の開発版やダウングレードでは過去の案内を繰り返さない。
        int count = seenVersion == null ? RELEASES.size() : 1;
        for (int i = 1; i < RELEASES.size(); i++) {
            // 例: 0.17.0-camera.1 は 0.17.0 を基にした検証版。次の公開版の変更はまだ省略しない。
            String version = RELEASES.get(i).version;
            if (version.equals(seenVersion) || (seenVersion != null && seenVersion.startsWith(version + "-"))) {
                count = i;
                break;
            }
        }
        UpdateNotes notes = new UpdateNotes();
        for (Release release : RELEASES.subList(0, count)) {
            notes.items.addAll(release.items);
            notes.features.addAll(release.features);
        }
        return notes;
    }

    List<FeatureCatalog.Entry> newFeatures(List<String> installedFeatureIds) {
        return TutorialFlow.installedEntries(features, installedFeatureIds);
    }
}
