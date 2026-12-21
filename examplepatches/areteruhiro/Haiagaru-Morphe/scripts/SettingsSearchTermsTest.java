package app.morphe.extension.chmate;
import java.util.regex.*;
public final class SettingsSearchTermsTest {
    static int checks;
    static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);checks++;}
    public static void main(String[] args){
        String[][] pairs={{"Cookieを板ごとに管理する","クッキー"},{"クッキーを削除","COOKIE"},
            {"動画サムネイルを生成","ｻﾑﾈ"},{"ワッチョイを検索","わっちょい"},
            {"User Agentの設定","ユーザーエージェント"},{"閲覧UA","user agent"},
            {"画像ビューアの設定","ビュワー"},{"フォルダーを選択","フォルダ"},
            {"Wi-Fiで取得","wifi"},{"検索履歴を保存","Search History"},
            {"GIFの自動再生","ジフ"},{"正規表現で置換","REGEX"},
            {"エッヂの記者ID","エッジ"},{"Twitterの投稿表示","ツイッター"},
            {"ユーザーエージェントを変更","User-Agent"},
            {"オルグ板の閲覧・板一覧","kenmo.org"},{"kenmo.orgの記者ID","オルグ板"},
            {"オルグ板の閲覧・板一覧","オル"},{"オルグ板の閲覧・板一覧","kenmo"},
            {"動画サムネイル","サム"},{"Cookieを削除","cook"},
            {"スレッド表示の設定","スレの表示設定"},{"新着時に自動リロードを行う","自動更新"},
            {"掲示板一覧を編集","BBSMENU"},{"送信済みの書込履歴","書き込み"},
            {"画像を表示・動画サムネイルを生成","サムネイル・画像"}};
        String rulesLabel = "F9対策ルールの自動更新（開発中）";
        check(!SettingsSearchTerms.matches(rulesLabel,"自動リロード"),"no unrelated rules updater");
        check(!SettingsSearchTerms.matchesAny(rulesLabel,"リロード"),"no unrelated partial match");
        check(SettingsSearchTerms.matches(rulesLabel,"自動更新"),"literal rule update retained");
        check(new SettingsSearchTerms.Query("自動リロード").match(rulesLabel,new java.util.HashMap<>()) == 0,"rank excludes rule updates");
        check(new SettingsSearchTerms.Query("自動更新").match("自動リロードの通知音",new java.util.HashMap<>()) == 2,"reverse search retained");
        for(String[] pair:pairs){
            check(SettingsSearchTerms.matches(pair[0],pair[1]),"Haiagaru alias "+pair[1]);
            check(SettingsSearchTerms.reset(Pattern.compile(Pattern.quote(pair[1]),2).matcher(""),pair[0]).find(),"native alias "+pair[1]);
        }
        check(!SettingsSearchTerms.matches("Cookieを削除","クッキー 動画"),"all search terms required");
        check(!SettingsSearchTerms.reset(Pattern.compile(Pattern.quote("クッキー 動画")).matcher(""),
                "Cookieを削除").find(),"native settings search requires all entered words");
        check(SettingsSearchTerms.matches("ローカル自動バックアップを有効にする","ローカル自動バックアップ"),
                "deep automatic backup setting matches its full label");
        check(!SettingsSearchTerms.matches("MEGAバックアップ・同期","ローカル自動バックアップ"),
                "other backup types do not match automatic local backup");
        check(!SettingsSearchTerms.matches("画像の自動保存","クッキー"),"unrelated option stays excluded");
        check(!SettingsSearchTerms.matches("動画の専用ビューアで再生", "サムネイル・画像"),
                "related category wording does not match an unrelated option");
        check(!SettingsSearchTerms.matches("あぼーんを表示", "透明あぼーん"),
                "transparent abone remains a distinct search term");
        check(!SettingsSearchTerms.matches("Cookieを削除", "・・"), "punctuation only does not match");
        check(SettingsSearchTerms.matchesAny("Cookieを削除","クッキー 動画"),"partial multiword alias hit");
        check(SettingsSearchTerms.matchesAny("画面の設定","タブ 画面"),"literal token hits out of order");
        check(!SettingsSearchTerms.matchesAny("画像を表示","クッキー 通知"),"no matching term stays excluded");
        check(!SettingsSearchTerms.matchesAny("画面の設定","・・"),"empty tokens stay excluded");
        java.util.Map<String, SettingsSearchTerms.SearchText> cache = new java.util.HashMap<>();
        SettingsSearchTerms.Query compiled = new SettingsSearchTerms.Query("クッキー 動画");
        check(compiled.match("Cookieと動画を表示", cache) == 2,"compiled query ranks full match first");
        check(compiled.match("Cookieを削除", cache) == 1,"compiled query preserves partial aliases");
        check(compiled.match("通知を消す", cache) == 0,"compiled query excludes unrelated labels");
        check(new SettingsSearchTerms.Query("通知").match("通知を消す", cache) == 2,
                "cached labels work across distinct queries");
        Pattern query=Pattern.compile(Pattern.quote("クッキー"),2);Matcher reused=query.matcher("");
        check(SettingsSearchTerms.reset(reused,"Cookieを削除").find(),"first row");
        check(!SettingsSearchTerms.reset(reused,"動画を保存").find(),"no row-state leak");
        check(SettingsSearchTerms.reset(Pattern.compile("a.*b").matcher(""),"axxb").find(),"regex fallback preserved");
        String escaped="Cookie\\E文字";
        check(SettingsSearchTerms.reset(Pattern.compile(Pattern.quote(escaped)).matcher(""),escaped).find(),"embedded quote boundary");
        check(SettingsSearchTerms.matches("Cookieを削除","　ＣＯＯＫＩＥ　"),"NFKC and trim");
        check(SettingsSearchTerms.matches("エッヂ:記者ID/スレ名から過去スレを検索 エッヂの記者IDから検索",
                "エッジの記者IDから検索"), "natural reporter-search button query");
        for (String[] pair : pairs) {
            String input = pair[0] + "　別の設定";
            String q = pair[1] + "、別の設定";
            check(SettingsSearchTerms.matches(input, q), "mixed separator alias " + q);
            check(SettingsSearchTerms.matchesAny(input, pair[1] + "・未一致"), "mixed token alias " + q);
        }
        System.out.println("Settings aliases: "+checks+" checks passed");
    }
}
