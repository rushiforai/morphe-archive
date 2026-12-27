package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Translates only known UI labels in Discover/Search metadata into Japanese, never track/user entities. */
public final class JapaneseLabels {
    private static final Map<String, String> LABELS;
    private static final Map<String, String> SYSTEM_PLAYLIST_LABELS;

    static {
        Map<String, String> labels = new HashMap<>();
        String[][] entries = {
            {"All", "すべて"}, {"Tracks", "トラック"}, {"Profiles", "プロフィール"},
            {"People", "ユーザー"}, {"Playlists", "プレイリスト"},
            {"Albums", "アルバム"}, {"Stations", "ステーション"}, {"Users", "ユーザー"},
            {"Artists", "アーティスト"}, {"Audio", "オーディオ"}, {"Music", "ミュージック"},
            {"Playlists & albums", "プレイリスト & アルバム"},
            {"Albums & playlists", "アルバム & プレイリスト"},
            {"Top Result", "上位の結果"}, {"Top result", "上位の結果"},
            {"More results", "他の結果"}, {"Top results", "上位の結果"},
            {"See all", "すべて表示"}, {"View all", "すべて表示"}, {"Show all", "すべて表示"},
            {"More of what you like", "お気に入りの曲をもっと"},
            {"We think you’ll like", "あなたへのおすすめ"},
            {"We think you'll like", "あなたへのおすすめ"},
            {"Trending by genre", "ジャンル別トレンド"},
            {"Discover with Stations", "ステーションで発見"},
            {"Your daily mixes", "デイリーミックス"},
            {"Selected for you", "あなたへのセレクト"},
            {"All genres", "すべてのジャンル"}, {"ALL GENRES", "すべてのジャンル"},
            {"All music genres", "すべての音楽ジャンル"},
            {"Artists to watch out for", "注目のアーティスト"},
            {"Curated by SoundCloud", "SoundCloudによるキュレーション"},
            {"New", "新着"}, {"New!", "新着！"}, {"Discover", "発見"},
            {"Discover more", "もっと見つける"}, {"Made for you", "メイド・フォー・ユー"},
            {"Recommended for you", "あなたへのおすすめ"}, {"Recommended", "おすすめ"},
            {"Suggested for you", "あなたへの提案"}, {"Picked for you", "あなたへのピックアップ"},
            {"Hot for you", "あなたに人気の曲"}, {"Hot For You", "あなたに人気の曲"},
            {"Hot For You ", "あなたに人気の曲 "},
            {"Recently played", "最近再生した曲"}, {"Your listening history", "再生履歴"},
            {"Your likes", "いいねした曲"}, {"Your playlists", "あなたのプレイリスト"},
            {"Your stations", "あなたのステーション"}, {"Your uploads", "アップロード"},
            {"Your albums", "あなたのアルバム"}, {"Your library", "ライブラリ"},
            {"Your Collection", "コレクション"}, {"Collection", "コレクション"},
            {"Your mixes", "あなたのミックス"}, {"Mixes", "ミックス"},
            {"New releases", "ニューリリース"}, {"Latest releases", "最新リリース"},
            {"Fresh releases", "新着リリース"}, {"New releases for you", "あなたへの新着リリース"},
            {"Fresh tracks for you", "あなたへの新着トラック"},
            {"New music", "新着ミュージック"}, {"Popular tracks", "人気のトラック"},
            {"Popular playlists", "人気のプレイリスト"}, {"Charts", "チャート"},
            {"SoundCloud Charts", "SoundCloud チャート"},
            {"Charts: Top 50", "チャート: トップ50"},
            {"Charts: New & hot", "チャート: 新着 & ホット"},
            {"Top 50", "トップ50"}, {"Global Top 50", "グローバル トップ50"},
            {"Top 50: All music genres", "トップ50: 全ジャンル"},
            {"New & hot: All music genres", "新着 & ホット: 全ジャンル"},
            {"Trending", "トレンド"}, {"Trending today", "今日のトレンド"},
            {"Trending this week", "今週のトレンド"},
            {"Popular in the scenes you love", "お気に入りのシーンで人気"},
            {"What's new on SoundCloud", "SoundCloudの新着"},
            {"What’s new on SoundCloud", "SoundCloudの新着"},
            {"Because you listened to", "よく聴く曲に基づくおすすめ"},
            {"Related tracks", "関連トラック"}, {"More like this", "似た曲"},
            {"Similar artists", "似たアーティスト"},
            {"Artists you should know", "知っておきたいアーティスト"},
            {"Fans also like", "ファンに人気の曲"},
            {"Fans also listened to", "ファンがよく聴く曲"},
            {"From artists you follow", "フォロー中のアーティストから"},
            {"From your follows", "フォロー中のユーザーから"},
            {"New from artists you follow", "フォロー中アーティストの新曲"},
            {"Liked by", "いいね済み"},
            {"Liked by you", "いいねした曲"},
            {"Liked by your crew", "仲間がいいねした曲"},
            {"Liked By Your Crew", "仲間がいいねした曲"},
            {"Liked by your friends", "友達がいいねした曲"},
            {"Liked by people you follow", "フォロー中の人がいいねした曲"},
            {"Liked by people I follow", "フォロー中の人がいいねした曲"},
            {"Liked by artists you follow", "フォロー中アーティストがいいねした曲"},
            {"Reposted by", "リポスト:"}, {"Followed by", "フォロワー:"},
            {"Daily Drops", "デイリードロップ"}, {"Weekly Wave", "ウィークリーウェーブ"},
            {"Play", "再生"}, {"Play all", "すべて再生"}, {"Shuffle", "シャッフル"},
            {"Follow", "フォロー"}, {"Following", "フォロー中"},
            {"Like", "いいね"}, {"Liked", "いいね済み"}, {"Likes", "いいね"},
            {"Repost", "リポスト"}, {"Reposted", "リポスト済み"}, {"Reposts", "リポスト"},
            {"Comments", "コメント"}, {"Followers", "フォロワー"},
            {"Share", "共有"}, {"Listen now", "今すぐ聴く"},
            {"Listen again", "もう一度聴く"}, {"Listen next", "次に聴く"},
            {"Play next", "次に再生"}, {"Add to queue", "キューに追加"},
            {"Add to playlist", "プレイリストに追加"},
            {"Start station", "ステーションを開始"}, {"Go to artist", "アーティストへ"},
            {"View profile", "プロフィールを見る"},
            {"Search", "検索"}, {"Search results", "検索結果"},
            {"Genres", "ジャンル"}, {"Moods", "ムード"}, {"Vibes", "バイブス"},
            {"Subscriptions", "登録プラン"}, {"More", "その他"},
            {"Featured", "注目"}, {"For you", "あなたへ"},
            {"Liked tracks", "いいねした曲"}, {"Offline Backup", "オフラインバックアップ"},
            {"Listening history", "再生履歴"}, {"Downloads", "ダウンロード"},
            {"Uploads", "アップロード"}, {"Library", "ライブラリ"}, {"Feed", "フィード"},
            {"Home", "ホーム"}, {"Explore", "探索"},
            {"Shortcuts", "ショートカット"}, {"Artist Shortcuts", "アーティストショートカット"},
            {"Artist stations", "アーティストステーション"}, {"Track stations", "トラックステーション"},
            {"Recent", "最近"}, {"Recently added", "最近追加"},
            {"Recently updated", "最近更新"}, {"Most played", "よく聴く曲"},
            {"Uploaded by you", "アップロードした曲"}, {"Created by you", "作成したプレイリスト"},
            {"Saved", "保存済み"}, {"On Repeat", "オンリピート"}, {"On repeat", "オンリピート"},
            {"Throwback", "懐かしの曲"}, {"Throwbacks", "懐かしの名曲"},
            {"Your Playback", "あなたの Playback"},
            {"First Fans", "最初のファン"}, {"First fans", "最初のファン"},
            {"Top Fans", "トップファン"}, {"Top fans", "トップファン"},
            {"Fan Support", "ファンサポート"}, {"Behind this track", "トラックの裏話"},
            {"Top tracks", "トップトラック"}, {"Top artists", "トップアーティスト"},
            {"Top albums", "トップアルバム"}, {"Top playlists", "トッププレイリスト"},
            {"Learn more", "詳細を見る"}, {"More Info", "詳細情報"},
            {"Start listening", "聴き始める"}, {"Upgrade", "アップグレード"},
            {"Upgrade now", "今すぐアップグレード"}, {"Try it free", "無料で試す"},
            {"Try Go+ free", "Go+を無料で試す"}, {"Get Go+", "Go+に登録"},
            {"Get Artist Pro", "Artist Proに登録"}, {"Get Pro", "Proに登録"},
            {"No ads", "広告なし"}, {"Dismiss", "閉じる"}, {"Not now", "今はしない"},
            {"Maybe later", "あとで"}, {"Got it", "OK"},
            {"Get started", "始める"}, {"Continue", "続行"},
            {"Refresh", "更新"}, {"Retry", "再試行"}, {"Undo", "元に戻す"},
            {"Clear", "クリア"}, {"Filter", "フィルター"}, {"Sort", "並び替え"},
            {"Cancel", "キャンセル"}, {"Save", "保存"}, {"Done", "完了"}, {"Close", "閉じる"},
            {"Skip", "スキップ"}, {"Next", "次へ"}, {"Back", "戻る"},
            {"Import your music", "音楽をインポート"},
            {"Transfer your library", "ライブラリを移行"},
            {"Offline listening", "オフライン再生"},
            {"Ad-free listening", "広告なし再生"},
            {"High quality audio", "高音質オーディオ"},
            {"Genres & Moods", "ジャンル & ムード"},
            {"Moods & genres", "ムード & ジャンル"},
            {"Explore genres", "ジャンルを探す"}, {"Browse genres", "ジャンル一覧"},
            {"Top charts", "トップチャート"}, {"New & hot", "新着 & ホット"},
            {"Trending & Hot", "トレンド & ホット"},
            {"Buzzing", "話題の曲"}, {"Fresh pressed", "できたての新曲"},
            {"Spotlight", "スポットライト"}, {"The Upload", "The Upload ミックス"},
            {"Mixed for you", "あなた向けミックス"},
            {"Curated playlists", "厳選プレイリスト"},
            {"Featured playlists", "注目のプレイリスト"},
            {"Recommended tracks", "おすすめトラック"},
            {"Recommended playlists", "おすすめプレイリスト"},
            {"Recommended artists", "おすすめアーティスト"},
            {"Recommended albums", "おすすめアルバム"},
            {"Playlists for you", "あなたへのプレイリスト"},
            {"Albums for you", "あなたへのアルバム"},
            {"Stations for you", "あなたへのステーション"},
            {"Tracks for you", "あなたへのトラック"},
            {"Artists on the rise", "急上昇アーティスト"},
            {"Emerging artists", "新進アーティスト"},
            {"Trending playlists", "トレンドプレイリスト"},
            {"Trending tracks", "トレンドトラック"},
            {"Trending albums", "トレンドアルバム"},
            {"Tracks & mixes", "トラック & ミックス"},
            {"Hip Hop & Rap", "ヒップホップ & ラップ"},
            {"Healing Era", "ヒーリング"},
            {"Soul", "ソウル"}, {"Country", "カントリー"}, {"Latin", "ラテン"},
            {"Chill", "チル"}, {"Workout", "ワークアウト"}, {"Party", "パーティー"},
            {"Focus", "集中"}, {"Study", "勉強"}, {"Sleep", "睡眠"},
            {"Gaming", "ゲーム"}, {"Driving", "ドライブ"}, {"Romance", "ロマンス"},
            {"Feel Good", "ハッピー気分"}, {"Happy", "ハッピー"}, {"Sad", "切ない"},
            {"At Home", "おうち時間"}, {"Cooking", "料理"}, {"Meditation", "瞑想"},
            {"Running", "ランニング"}, {"Summer", "サマー"}, {"Classical", "クラシック"},
            {"Ambient", "アンビエント"}, {"Electronic", "エレクトロニック"}, {"House", "ハウス"},
            {"Hip Hop", "ヒップホップ"}, {"Hardcore", "ハードコア"}, {"Jazz", "ジャズ"},
            {"drum & bass", "ドラムンベース"}, {"Folk", "フォーク"}, {"Indie", "インディー"},
            {"Breakbeat", "ブレイクビーツ"}, {"Brakebeat", "ブレイクビーツ"},
            {"Pop", "ポップ"}, {"Trance", "トランス"},
            {"downtempo", "ダウンテンポ"}, {"dubstep", "ダブステップ"}, {"synthwave", "シンセウェイブ"},
            {"alternative hip hop", "オルタナティブ・ヒップホップ"},
            {"alternative rock", "オルタナティブ・ロック"},
            {"techno", "テクノ"}, {"Rock", "ロック"},
            {"Soundtrack", "サウンドトラック"}, {"Audiobooks", "オーディオブック"},
            {"Comedy", "コメディ"}, {"Storytelling", "ストーリー"},
            {"News & Politics", "ニュース & 政治"}, {"Science", "科学"},
            {"Technology", "テクノロジー"}, {"Business", "ビジネス"},
            {"Sports", "スポーツ"}, {"Religion & Spirituality", "宗教 & スピリチュアル"},
            {"Entertainment", "エンタメ"}, {"Learning", "学習"},
            {"Mutual", "共通のフォロー"}, {"My tracks for sale", "販売中のトラック"},
            {"View in Collection", "コレクションで見る"},
            {"Studio", "スタジオ"},
            {"people just liked this track", "人がこの曲をいいねしました"},
            {"Your Discoveries", "あなたの発見"},
            {"Deep cuts", "隠れた名曲"},
            {"Forgotten faves", "忘れられたお気に入り"},
            {"Hidden gems from the archive", "アーカイブに眠る名曲"},
            {"The tracks you forgot you love", "好きだったのを忘れていた曲"},
            {"Your Favorites", "お気に入り"},
            {"Your current obsessions", "今ハマっている曲"},
            {"Timeless tracks you never skip", "何度でも聴きたい名曲"},
            {"Latest from artists you follow", "フォロー中アーティストの最新曲"},
            {"Latest from artists you followed", "フォローしたアーティストの最新曲"},
            {"New track", "新曲！"},
            {"Just dropped", "リリースされたばかり"},
            {"New album", "新アルバム！"},
            {"New crew, suggested for you", "おすすめのアーティスト"},
            {"New releases based on your taste. Updated every day", "好みに合わせた新着リリース（毎日更新）"},
            {"The best of SoundCloud just for you. Updated every Monday", "あなたのためのSoundCloudベスト（毎週月曜更新）"},
            {"Today's Pick", "今日のおすすめ"}
        };
        for (String[] entry : entries) {
            labels.put(entry[0], entry[1]);
            labels.putIfAbsent(entry[0].toLowerCase(Locale.ROOT), entry[1]);
        }
        LABELS = Collections.unmodifiableMap(labels);

        Map<String, String> sysPlaylists = new HashMap<>();
        String[][] sysEntries = {
            {"Liked by", "いいね済み"}, {"Liked By", "いいね済み"},
            {"Liked by your crew", "仲間がいいねした曲"},
            {"Liked By Your Crew", "仲間がいいねした曲"},
            {"Liked by your friends", "友達がいいねした曲"},
            {"Liked by people you follow", "フォロー中の人がいいねした曲"},
            {"Liked by artists you follow", "フォロー中アーティストがいいねした曲"},
            {"Daily Drops", "デイリードロップ"}, {"Weekly Wave", "ウィークリーウェーブ"},
            {"The Upload", "The Upload ミックス"}
        };
        for (String[] entry : sysEntries) {
            sysPlaylists.put(entry[0], entry[1]);
            sysPlaylists.putIfAbsent(entry[0].toLowerCase(Locale.ROOT), entry[1]);
        }
        SYSTEM_PLAYLIST_LABELS = Collections.unmodifiableMap(sysPlaylists);
    }

    public static String translate(String text) {
        return translateForLanguage(text, PatchStrings.getLanguage(null));
    }

    public static String translateChoice(String text) {
        return translateChoiceForLanguage(text, PatchStrings.getLanguage(null));
    }

    public static String translateSystemPlaylist(String text) {
        return translateSystemPlaylistForLanguage(text, PatchStrings.getLanguage(null));
    }

    static String translateChoiceForLanguage(String text, String language) {
        if ("ja".equals(language) && text != null && "playlists".equalsIgnoreCase(text)) {
            return "プレイリスト";
        }
        return translateForLanguage(text, language);
    }

    static String translateSystemPlaylistForLanguage(String text, String language) {
        if (text == null || !"ja".equals(language)) return text;
        String exact = SYSTEM_PLAYLIST_LABELS.get(text);
        if (exact == null) exact = SYSTEM_PLAYLIST_LABELS.get(text.toLowerCase(Locale.ROOT));
        if (exact != null) return exact;
        String[][] patterns = {
            {"Liked by: ", "", " がいいね"}, {"Liked By: ", "", " がいいね"},
            {"Liked by ", "", " がいいね"}, {"Liked By ", "", " がいいね"},
            {"Mixed for ", "", " 向けミックス"}
        };
        for (String[] p : patterns) {
            if (text.startsWith(p[0])) return p[1] + text.substring(p[0].length()) + p[2];
        }
        return text;
    }

    static String translateForLanguage(String text, String language) {
        if (text == null || !"ja".equals(language)) return text;
        String translated = LABELS.get(text);
        if (translated == null) translated = LABELS.get(text.toLowerCase(Locale.ROOT));
        if (translated != null) return translated;
        // {englishPrefix, jaPrefix, jaSuffix} so Japanese word order sounds natural.
        String[][] patterns = {
            {"Based on ", "", " に基づく"},
            {"Because you listened to ", "", " を聴いたため"},
            {"Because you follow ", "", " をフォロー中のため"},
            {"Because you followed ", "", " をフォローしたため"},
            {"Mixed for ", "", " 向けミックス"},
            {"Because you liked ", "", " にいいねしたため"},
            {"Liked by: ", "", " がいいね"}, {"Liked By: ", "", " がいいね"},
            {"Liked by ", "", " がいいね"}, {"Liked By ", "", " がいいね"},
            {"Reposted by ", "リポスト: ", ""},
            {"Followed by ", "フォロワー: ", ""},
            {"Popular with listeners of ", "", " のリスナーに人気"},
            {"Popular with fans of ", "", " のファンに人気"},
            {"For fans of ", "", " のファン向け"},
            {"Similar to ", "", " に似た曲"},
            {"Inspired by ", "", " にインスパイア"},
            {"Featuring ", "フィーチャリング: ", ""},
            {"Feat. ", "Feat. ", ""},
            {"Curated by ", "選曲: ", ""},
            {"Created by ", "作成: ", ""},
            {"Playlist by ", "プレイリスト作成: ", ""},
            {"Station based on ", "", " のステーション"},
            {"Trending in ", "トレンド: ", ""},
            {"Top tracks in ", "トップトラック: ", ""},
            {"New in ", "新着: ", ""},
            {"Best of ", "ベスト: ", ""},
            {"Related tracks: ", "関連トラック: ", ""},
            {"Recommended from ", "", " からのおすすめ"},
            {"Artists like ", "", " に似たアーティスト"},
            {"More from ", "", " の他の曲"},
            {"New from ", "", " の新着"},
            {"Latest tracks: ", "最新トラック: ", ""},
            {"Made for ", "", " 向け"}
        };
        for (String[] p : patterns) {
            if (text.startsWith(p[0])) return p[1] + text.substring(p[0].length()) + p[2];
        }
        return text;
    }

    private JapaneseLabels() {}
}