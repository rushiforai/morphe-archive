package app.morphe.extension.chmate;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** Search-only aliases. Display labels and stored preference keys are never rewritten. */
public final class SettingsSearchTerms {
    private static final String[][] GROUPS = {
        {"cookie", "cookies", "クッキー", "クッキ"},
        {"ua", "user agent", "user-agent", "useragent", "ユーザーエージェント", "ユーザエージェント"},
        {"thumbnail", "thumbnails", "サムネイル", "サムネール", "サムネ"},
        {"cache", "キャッシュ"}, {"backup", "バックアップ"},
        {"restore", "リストア", "復元"}, {"search", "サーチ", "検索"},
        {"wacchoi", "ワッチョイ", "ﾜｯﾁｮｲ", "わっちょい", "ワッチョイ検索", "ﾜｯﾁｮｲ検索", "ワッチョイを含める", "スレ内検索にワッチョイを含める"},
        {"thread search", "スレ内検索", "スレッド内検索", "スレッド内の検索", "レス検索", "レス内検索", "スレッド内検索UI", "スレ内検索UI"},
        {"image", "images", "イメージ", "画像"},
        {"video", "videos", "ビデオ", "動画"}, {"gif", "ジフ", "ギフ"},
        {"download", "ダウンロード"}, {"upload", "アップロード"},
        {"browser", "ブラウザー", "ブラウザ"}, {"server", "サーバー", "サーバ"},
        {"folder", "フォルダー", "フォルダ"}, {"viewer", "ビューアー", "ビューア", "ビュワー", "ビューワー"},
        {"toolbar", "ツールバー"}, {"filter", "フィルター", "フィルタ"},
        {"history", "ヒストリー", "履歴"}, {"gesture", "ジェスチャー", "ジェスチャ"},
        {"popup", "ポップアップ"}, {"clipboard", "クリップボード"},
        {"notification", "notifications", "通知"}, {"regex", "regexp", "正規表現"},
        {"font", "フォント"}, {"theme", "テーマ"}, {"password", "パスワード"},
        {"session", "セッション"}, {"login", "ログイン", "サインイン"},
        {"sync", "synchronize", "同期"}, {"wifi", "wi-fi", "wi fi", "ワイファイ"},
        {"edge", "エッヂ", "エッジ"}, {"twitter", "ツイッター"},
        {"orgboard", "オルグ板", "オルグ", "けんも板", "kenmo.org", "kenmo", "00c.org"},
        {"menu", "メニュー"}, {"tab", "tabs", "タブ"}, {"scroll", "スクロール"},
        {"account", "アカウント"}, {"id", "アイディー", "アイディ", "投稿ID", "レスID", "IDを含める", "スレ内検索にIDを含める"},
        {"on", "オン"}, {"off", "オフ"},
        {"スレッド表示", "スレの表示設定", "スレ表示", "スレッドの表示"},
        {"自動リロード", "オートリロード", "スレ自動更新", "スレッド自動更新", "オート更新"},
        {"巡回", "一括更新", "更新対象"},
        {"自動お気に入り", "自動でお気に入り"},
        {"あぼーん", "アボーン"},
        {"書き込み", "書込", "書きこみ", "書込む"},
        {"板一覧", "掲示板一覧", "bbsmenu"}
    };
    private static final Map<String,String> ALIASES = new HashMap<>();
    private static final Pattern WORDS;
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    private static final Pattern HIT=Pattern.compile(""), MISS=Pattern.compile("(?!)");
    static {
        for (String[] group : GROUPS) for (String alias : group) ALIASES.put(fold(alias), group[0]);
        List<String> aliases = new ArrayList<>(ALIASES.keySet());
        aliases.sort(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()));
        StringJoiner alternatives = new StringJoiner("|");
        for (String alias : aliases) {
            // English words must not change substrings such as "on" in "connection".
            String literal = Pattern.quote(alias);
            alternatives.add(alias.matches("[a-z -]+") ? "(?<![a-z])" + literal + "(?![a-z])" : literal);
        }
        WORDS = Pattern.compile(alternatives.toString());
    }
    private static String fold(String value) {
        String text = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        StringBuilder result = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            result.append(c >= '\u30a1' && c <= '\u30f6' ? (char)(c - 0x60) : c);
        }
        return WHITESPACE.matcher(result.toString().trim()).replaceAll(" ");
    }
    static String normalize(String value) {
        return normalizeFolded(fold(value));
    }

    private static String normalizeFolded(String folded) {
        Matcher matcher = WORDS.matcher(folded);
        if (!matcher.find()) return folded;
        StringBuffer result = new StringBuffer(folded.length());
        do { matcher.appendReplacement(result, Matcher.quoteReplacement(ALIASES.get(matcher.group()))); }
        while (matcher.find());
        matcher.appendTail(result);
        return result.toString();
    }
    // 「自動更新」can also describe rule downloads. Expand it only as a search query.
    private static String queryAliases(String folded) {
        return normalizeFolded(folded).replace("自動更新", "自動リロード");
    }

    static boolean matches(String labels, String query) {
        // Preserve partial searches in the original label as well as aliases.
        String original = fold(labels), literal = fold(query);
        String[] words = Query.SEPARATORS.split(literal);
        if (words.length == 0) return false;
        boolean direct = true;
        for (String word : words) {
            if (!original.contains(word)) { direct = false; break; }
        }
        if(direct)return true;
        String text = normalizeFolded(original), terms = queryAliases(literal);
        if (terms.isEmpty()) return true;
        for (String word : Query.SEPARATORS.split(terms)) if (!text.contains(word)) return false;
        return true;
    }
    static boolean matchesAny(String labels, String query) {
        String literal = fold(labels), normalized = normalizeFolded(literal), foldedQuery = fold(query);
        for (String word : Query.SEPARATORS.split(queryAliases(foldedQuery)))
            if (!word.isEmpty() && normalized.contains(word)) return true;
        for (String word : Query.SEPARATORS.split(foldedQuery))
            if (!word.isEmpty() && literal.contains(word)) return true;
        return false;
    }

    static final class Query {
        private static final Pattern SEPARATORS = Pattern.compile("[\\s・、]+");
        private final String[] literal, aliases;
        private final boolean sameWords;

        Query(String value) {
            String query = fold(value);
            literal = SEPARATORS.split(query);
            aliases = SEPARATORS.split(queryAliases(query));
            sameWords = Arrays.equals(literal, aliases);
        }

        int match(String value, Map<String, SearchText> cache) {
            SearchText text = cache.computeIfAbsent(value, SearchText::new);
            int originals = hits(text.literal, literal);
            if (originals == literal.length && originals != 0) return 2;
            String normalizedText = text.aliases();
            if (normalizedText.equals(text.literal) && sameWords) return originals == 0 ? 0 : 1;
            int normalized = hits(normalizedText, aliases);
            if (normalized == aliases.length && normalized != 0) return 2;
            return (originals | normalized) != 0 ? 1 : 0;
        }

        private static int hits(String text, String[] words) {
            int count = 0;
            for (String word : words) if (!word.isEmpty() && text.contains(word)) count++;
            return count;
        }
    }

    static final class SearchText {
        final String literal;
        private String aliases;

        SearchText(String text) {
            literal = fold(text);
        }

        String aliases() {
            if (aliases == null) aliases = normalizeFolded(literal);
            return aliases;
        }
    }

    /** Expand literal native preference queries while requiring every entered word to match. */
    public static Matcher reset(Matcher original, CharSequence text) {
        String source = original.pattern().pattern();
        if (!source.startsWith("\\Q") || !source.endsWith("\\E")) return original.reset(text);
        String query = source.substring(2, source.length() - 2).replace("\\E\\\\E\\Q", "\\E");
        if (!Pattern.quote(query).equals(source)) return original.reset(text);
        return (matches(text == null ? "" : text.toString(), query) ? HIT : MISS).matcher("");
    }
    private SettingsSearchTerms() {}
}
