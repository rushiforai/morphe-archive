package app.morphe.extension.newx.translation;

import android.content.Context;
import android.icu.util.ULocale;
import android.os.Build;
import android.view.textclassifier.TextClassificationManager;
import android.view.textclassifier.TextClassifier;
import android.view.textclassifier.TextLanguage;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Utils;

/**
 * Fast, pure-Java language detector for deciding whether posts, replies, quoted posts, and DMs
 * with missing or mis-tagged language metadata should be auto-translated, plus an optional
 * background-only Android API 29+ {@link TextClassifier#detectLanguage} confirmation helper.
 */
final class LanguageDetector {
    private static final Pattern NON_CONTENT_TOKENS =
            Pattern.compile("https?://\\S+|@[A-Za-z0-9_]+");
    private static final float PLATFORM_CONFIDENCE_THRESHOLD = 0.75f;

    // Strictly disjoint, high-frequency Simplified-only vs Traditional-only Han characters.
    private static final String SIMPLIFIED_EXCLUSIVE =
            "这们为说国会时来对发经学进还没让给从种实机关点问题电网现产业体应该样后么万与专东两严义乐书买乱争亲亿仅优传伤伦伪余佣侠侦侧侨俩俭债倾偿储儿党兰兴养写军农冲决况冻净准凉减几凤凭击划则刚创删剂剑剧劝办务动励劲劳势勋区医华协单卖卫却厂厅历厉压厌厕厢厦厨县参双变叙叠叶号叹吓吗吨听启吴呐员呗哑响哟唤啧啸喷嘘嘱团园围图圆圣场坏块坚坛坝坞坟坠垄垒垦垫堕墙声处备够头夸夹夺奋奖奥妆妇妈娇娱婴婶孙宁宝宠审宪宽宾寻导寿将尔尘尝尴尸尽层届属屡屿岁岂岗岛岭岳峡崭币帅师帐帘帜带帧帮广庄庆庐库庙庞废异弃张弥弯弹归当录彻径御忆忧怀态怂怜总恋恳恶恼惊惨惯爱愤愿慑懒戏战扑执扩扫扬扰抚抛报拟拥择挂损换据摄摆摇摊敌敛数斋斗断无旧显晋晒晓暂术机杀杂权条杨极构枢枪枫标栈栋栏树样桥梦检横樱欢欧欲残毁毕气氢汇汉汤沟泪泽洁浅测济浑浓涂涌涛涨渐湾湿满滤滥滨滩灭灯灵灾灿炉炼烂烟烦烧热爷牵牺独狭猎猪猫献犹环现产电画疗疯痴皱监盖盗盘睁矿码砖础硕确碍礼离称稳穷窝竞笔筑筛简篮筹签类紧红约级纪纯纲纳纵纷纸纹纺纽线练组绅细织终绍结绕绘绝统继绩绪续维绵综绿缓编缘缝缩缴罗罚罢职联聪肠肤胆胜脉脏脑脚脱脸腾舍舰艺节范荣药获营萧葱蒋蓝虑虚虫虽虾蚁补袭装裤见观规视览觉触誉计订认讨训议讯记讲许论设访证评识诉词译试诗诚话诞详语误请诸诺读课谁调谈谋谢谨贝负贡财责贤败账货质贪贫购贯贴贵贷贸费贺资赌赏赔赖赚赛赞赠赢赵赶趋迹车轨轩软轰轻载较辅辆辈辉输辞辩边辽达迁过迈运远违连迟选递遗邮邻郑释鉴针钉钓钟钢钠钥钦钩钱钻铁铃铅铜铭银铸铺链销锁锅锋错锡锦键镜镇长门闪闭闯闲间闷闹闻阁阅阔阳阴阵阶际陆陈险随隐难雾静韵页顶项顺须顽顾顿预领颇颈频颗额颜颠风飘飞饥饭饮饰饱饲饼馆马驱驶驻驾骂骄验骑骗骚骤鱼鲁鲜鸟鸡鸣鸭鹅鹤鹰麦黄齐齿龄龙龟";

    private static final String TRADITIONAL_EXCLUSIVE =
            "這們為說國會時來對發經學進還沒讓給從種實機關點問題電網現產業體應該樣後麼萬與專東兩嚴義樂書買亂爭親億僅優傳傷倫偽餘傭俠偵側僑倆儉債傾償儲兒黨蘭興養寫軍農衝決況凍淨準涼減幾鳳憑擊劃則剛創刪劑劍劇勸辦務動勵勁勞勢勳區醫華協單賣衛卻廠廳歷厲壓厭廁廂廈廚縣參雙變敘疊葉號歎嚇嗎噸聽啟吳吶員唄啞響喲喚嘖嘯噴噓囑團園圍圖圓聖場壞塊堅壇壩塢墳墜壟壘墾墊墮牆聲處備夠頭誇夾奪奮獎奧妝婦媽嬌娛嬰嬸孫寧寶寵審憲寬賓尋導壽將爾塵嘗尷屍盡層屆屬屢嶼歲豈崗島嶺嶽峽嶄幣帥師帳簾幟帶幀幫廣莊慶廬庫廟龐廢異棄張彌彎彈歸當錄徹徑禦憶憂懷態慫憐總戀懇惡惱驚慘慣愛憤願懾懶戲戰撲執擴掃揚擾撫拋報擬擁擇掛損換據攝擺搖攤敵斂數齋鬥斷無舊顯晉曬曉暫術機殺雜權條楊極構樞槍楓標棧棟欄樹樣橋夢檢橫櫻歡歐慾殘毀畢氣氫匯漢湯溝淚澤潔淺測濟渾濃塗湧濤漲漸灣濕滿濾濫濱灘滅燈靈災燦爐煉爛煙煩燒熱爺牽犧獨狹獵豬貓獻猶環現產電畫療瘋癡皺監蓋盜盤睜礦碼磚礎碩確礙禮離稱穩窮窩競筆築篩簡籃籌簽類緊紅約級紀純綱納縱紛紙紋紡紐線練組紳細織終紹結繞繪絕統繼績緒續維綿綜綠緩編緣縫縮繳羅罰罷職聯聰腸膚膽勝脈臟腦腳脫臉騰捨艦藝節範榮藥獲營蕭蔥蔣藍慮虛蟲雖蝦蟻補襲裝褲見觀規視覽覺觸譽計訂認討訓議訊記講許論設訪證評識訴詞譯試詩誠話誕詳語誤請諸諾讀課誰調談謀謝謹貝負貢財責賢敗賬貨質貪貧購貫貼貴貸貿費賀資賭賞賠賴賺賽讚贈贏趙趕趨跡車軌軒軟轟輕載較輔輛輩輝輸辭辯邊遼達遷過邁運遠違連遲選遞遺郵鄰鄭釋鑑針釘釣鐘鋼鈉鑰欽鉤錢鑽鐵鈴鉛銅銘銀鑄鋪鏈銷鎖鍋鋒錯錫錦鍵鏡鎮長門閃閉闖閒間悶鬧聞閣閱闊陽陰陣階際陸陳險隨隱難霧靜韻頁頂項順須頑顧頓預領頗頸頻顆額顏顛風飄飛飢飯飲飾飽飼餅館馬驅駛駐駕罵驕驗騎騙騷驟魚魯鮮鳥雞鳴鴨鵝鶴鷹麥黃齊齒齡龍龜";

    private static final String URDU_EXCLUSIVE = "ٹڈڑںےھہۂ";
    private static final String PERSIAN_SPECIFIC = "پچژگکی";
    private static final String UKRAINIAN_ONLY = "їєґЇЄҐ";
    private static final String CYRILLIC_I = "іІ";
    private static final String SERBIAN_EXCLUSIVE = "ђјљњћџѕќѓЂЈЉЊЋЏЅЌЃ";
    private static final String KAZAKH_EXCLUSIVE = "әғқңөұүһӘҒҚҢӨҰҮҺ";

    private static final String VIETNAMESE_CHARS =
            "ăâđêôơưĂÂĐÊÔƠƯảạằắẳẵặầấẩẫậẻẽẹềếểễệỉĩịỏọồốổỗộờớởỡợủũụừứửữựỷỹỵ";
    private static final String TURKISH_CHARS = "ğışĞİŞ";
    private static final String POLISH_CHARS = "ąćęłńśźżĄĆĘŁŃŚŹŻ";
    private static final String CZECH_CHARS = "ěščřžůďťňĚŠČŘŽŮĎŤŇ";
    private static final String ROMANIAN_CHARS = "șțşţăâîȘȚŞŢĂÂÎ";
    private static final String HUNGARIAN_CHARS = "őűŐŰ";
    private static final String SPANISH_CHARS = "¿¡ñÑ";
    private static final String PORTUGUESE_CHARS = "ãõÃÕ";
    private static final String GERMAN_CHARS = "ß";
    private static final String NORDIC_CHARS = "øåæØÅÆ";

    private static final Map<String, Set<String>> LATIN_STOPWORDS = buildLatinStopwords();

    private LanguageDetector() {
    }

    /**
     * True when {@code text} appears to be in a non-target, non-excluded language even when X
     * provides no language metadata (or mis-tags it as the target language). Handles non-target
     * Unicode scripts, Simplified vs Traditional Chinese, Arabic/Persian/Urdu, Cyrillic variants,
     * and same-script Latin languages (Spanish, French, German, Portuguese, Italian, Dutch,
     * Indonesian, Malay, Turkish, Vietnamese, Polish, Filipino, Swedish, Romanian, Catalan, etc.).
     */
    static boolean shouldAutoTranslateText(
            @Nullable String text,
            @Nullable String targetLanguage,
            Set<String> excludedLanguages
    ) {
        if (text == null || text.trim().isEmpty()) return false;
        if (targetLanguage == null || targetLanguage.trim().isEmpty()) return false;

        if (TranslatorConfig.hasDistinctForeignScript(text, targetLanguage, excludedLanguages)) {
            return true;
        }

        String cleaned = NON_CONTENT_TOKENS.matcher(text).replaceAll(" ").trim();
        if (cleaned.isEmpty()) return false;

        String detectedSameScript = detectSameScriptLanguage(cleaned, targetLanguage);
        if (detectedSameScript == null) return false;
        if (TranslatorConfig.sameTranslationLanguage(detectedSameScript, targetLanguage)) {
            return false;
        }
        return !TranslatorConfig.isLanguageExcluded(detectedSameScript, excludedLanguages);
    }

    /**
     * True when X's declared {@code sourceLanguage} clearly contradicts the script or strong
     * linguistic signals actually in {@code text} (for example X tagging pure-Han Chinese posts as
     * Japanese {@code ja}, or tagging non-Latin posts as {@code en}/{@code fr}/{@code es}). When
     * true, callers should clear the source hint so providers auto-detect accurately.
     */
    static boolean conflictsWithTextScript(@Nullable String declaredSource, @Nullable String text) {
        if (declaredSource == null || declaredSource.trim().isEmpty()) return false;
        if (text == null || text.trim().isEmpty()) return false;
        String primary = TranslatorConfig.primaryLanguage(declaredSource);
        if (primary.isEmpty()) return false;

        String cleaned = NON_CONTENT_TOKENS.matcher(text).replaceAll(" ");
        Map<Character.UnicodeScript, Integer> counts = countScripts(cleaned);
        if (counts.isEmpty()) return false;

        // X frequently mis-tags pure-Han Chinese posts as Japanese ("ja") because Kanji shares Han.
        if ("ja".equals(primary)) {
            int han = counts.getOrDefault(Character.UnicodeScript.HAN, 0);
            int kana = counts.getOrDefault(Character.UnicodeScript.HIRAGANA, 0)
                    + counts.getOrDefault(Character.UnicodeScript.KATAKANA, 0);
            if (han >= 4 && kana == 0) {
                return true;
            }
        }

        // If the text clearly contains a distinct script foreign to the declared source, distrust it.
        if (TranslatorConfig.hasDistinctForeignScript(text, declaredSource, Collections.emptySet())) {
            return true;
        }

        // Also catch same-script mis-tags (e.g. X tagging a Spanish/French/Indonesian post as "en").
        String sameScript = detectSameScriptLanguage(cleaned, declaredSource);
        return sameScript != null && !TranslatorConfig.sameTranslationLanguage(sameScript, declaredSource);
    }

    /**
     * Detects a distinct same-script language for {@code cleanedText} relative to
     * {@code targetLanguage}, or returns {@code null} when indeterminate or matching the target.
     */
    @Nullable
    static String detectSameScriptLanguage(String cleanedText, String targetLanguage) {
        if (cleanedText == null || cleanedText.isEmpty() || targetLanguage == null) return null;
        Set<Character.UnicodeScript> targetScripts = TranslatorConfig.scriptsForLanguage(targetLanguage);
        if (targetScripts == null || targetScripts.isEmpty()) return null;
        String targetPrimary = TranslatorConfig.primaryLanguage(targetLanguage);

        if ("zh".equals(targetPrimary) || "yue".equals(targetPrimary)) {
            return detectChineseScriptVariant(cleanedText, targetLanguage);
        }
        if (targetScripts.contains(Character.UnicodeScript.ARABIC)) {
            return detectArabicScriptVariant(cleanedText, targetPrimary);
        }
        if (targetScripts.contains(Character.UnicodeScript.CYRILLIC)) {
            return detectCyrillicScriptVariant(cleanedText, targetPrimary);
        }
        if (targetScripts.contains(Character.UnicodeScript.LATIN)) {
            return detectLatinLanguage(cleanedText, targetPrimary);
        }
        return null;
    }

    @Nullable
    private static String detectChineseScriptVariant(String text, String targetLanguage) {
        int simp = 0;
        int trad = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (SIMPLIFIED_EXCLUSIVE.indexOf(c) >= 0) {
                simp++;
            } else if (TRADITIONAL_EXCLUSIVE.indexOf(c) >= 0) {
                trad++;
            }
        }
        boolean targetTraditional = !TranslatorConfig.sameTranslationLanguage("zh-CN", targetLanguage);
        if (targetTraditional && simp >= 2 && simp >= trad * 2) {
            return "zh-CN";
        }
        if (!targetTraditional && trad >= 2 && trad >= simp * 2) {
            return "zh-TW";
        }
        return null;
    }

    @Nullable
    private static String detectArabicScriptVariant(String text, String targetPrimary) {
        int urdu = 0;
        int persian = 0;
        int arabicMarbuta = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (URDU_EXCLUSIVE.indexOf(c) >= 0) urdu++;
            if (PERSIAN_SPECIFIC.indexOf(c) >= 0) persian++;
            if (c == '\u0629' || c == '\u0649') arabicMarbuta++; // ة ى
        }
        if (urdu >= 2 && !"ur".equals(targetPrimary)) return "ur";
        if (persian >= 2 && urdu == 0 && !"fa".equals(targetPrimary) && !"ur".equals(targetPrimary)) {
            return "fa";
        }
        if (arabicMarbuta >= 2 && urdu == 0 && persian == 0 && !"ar".equals(targetPrimary)) {
            return "ar";
        }
        return null;
    }

    @Nullable
    private static String detectCyrillicScriptVariant(String text, String targetPrimary) {
        int ukOnly = 0;
        int cyrillicI = 0;
        int sr = 0;
        int kk = 0;
        int be = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (UKRAINIAN_ONLY.indexOf(c) >= 0) ukOnly++;
            if (CYRILLIC_I.indexOf(c) >= 0) cyrillicI++;
            if (SERBIAN_EXCLUSIVE.indexOf(c) >= 0) sr++;
            if (KAZAKH_EXCLUSIVE.indexOf(c) >= 0) kk++;
            if (c == 'ў' || c == 'Ў') be++;
        }
        if (be >= 1 && !"be".equals(targetPrimary)) return "be";
        if (kk >= 1 && !"kk".equals(targetPrimary)) return "kk";
        if (sr >= 1 && !"sr".equals(targetPrimary) && !"mk".equals(targetPrimary)) return "sr";
        if (ukOnly >= 1 && !"uk".equals(targetPrimary)) return "uk";
        if (cyrillicI >= 1 && !"uk".equals(targetPrimary)
                && !"be".equals(targetPrimary) && !"kk".equals(targetPrimary)) {
            return "uk";
        }
        return null;
    }

    @Nullable
    private static String detectLatinLanguage(String text, String targetPrimary) {
        // 1. Score unambiguous function words across major Latin-script languages.
        Map<String, Integer> scores = new HashMap<>();
        int totalWords = 0;
        int accentedWords = 0;
        int accentedChars = 0;

        int i = 0;
        int len = text.length();
        while (i < len) {
            while (i < len && !Character.isLetter(text.codePointAt(i))) {
                i += Character.charCount(text.codePointAt(i));
            }
            if (i >= len) break;
            int start = i;
            int wordAccents = 0;
            while (i < len) {
                int cp = text.codePointAt(i);
                if (!Character.isLetter(cp) && cp != '\'' && cp != '\u2019') break;
                if (cp > 127 && Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN) {
                    wordAccents++;
                }
                i += Character.charCount(cp);
            }
            String word = text.substring(start, i).toLowerCase(Locale.ROOT);
            if (word.length() < 2) continue;
            totalWords++;
            if (wordAccents > 0) {
                accentedWords++;
                accentedChars += wordAccents;
            }
            for (Map.Entry<String, Set<String>> entry : LATIN_STOPWORDS.entrySet()) {
                if (entry.getValue().contains(word)) {
                    scores.put(entry.getKey(), scores.getOrDefault(entry.getKey(), 0) + 1);
                }
            }
        }

        int targetScore = scores.getOrDefault(targetPrimary, 0);
        String bestLang = null;
        int bestScore = 0;
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            if (entry.getKey().equals(targetPrimary)) continue;
            int score = entry.getValue();
            if (score > bestScore) {
                bestScore = score;
                bestLang = entry.getKey();
            }
        }

        if (bestLang != null && bestScore >= 2) {
            if (targetScore == 0 || (targetScore == 1 && bestScore >= 2) || bestScore >= targetScore * 2) {
                return bestLang;
            }
        }

        // 2. Language-specific Latin diacritics / special letters (especially decisive when target is English).
        if ("en".equals(targetPrimary)) {
            int vi = countChars(text, VIETNAMESE_CHARS);
            if (vi >= 2) return "vi";
            int tr = countChars(text, TURKISH_CHARS);
            if (tr >= 2 || (tr >= 1 && scores.getOrDefault("tr", 0) >= 1)) return "tr";
            int pl = countChars(text, POLISH_CHARS);
            if (pl >= 2 || (pl >= 1 && scores.getOrDefault("pl", 0) >= 1)) return "pl";
            int cs = countChars(text, CZECH_CHARS);
            if (cs >= 2) return "cs";
            int ro = countChars(text, ROMANIAN_CHARS);
            if (ro >= 2 && targetScore == 0) return "ro";
            int hu = countChars(text, HUNGARIAN_CHARS);
            if (hu >= 2) return "hu";
            int es = countChars(text, SPANISH_CHARS);
            if (es >= 1 && (targetScore == 0 || es >= 2)) return "es";
            int pt = countChars(text, PORTUGUESE_CHARS);
            if (pt >= 1 && (targetScore == 0 || pt >= 2)) return "pt";
            int de = countChars(text, GERMAN_CHARS);
            if (de >= 1 && targetScore <= 1) return "de";
            int nordic = countChars(text, NORDIC_CHARS);
            if (nordic >= 2 && targetScore == 0) return "no";

            // Generic accented Latin prose (e.g. French/Italian/Spanish without ñ/¿) when English words don't dominate.
            if (accentedChars >= 3 && accentedWords >= 2 && targetScore < 2 && totalWords >= 2) {
                return bestLang != null ? bestLang : "fr";
            }
        } else {
            // Non-English Latin target: still detect Vietnamese / Turkish / Polish / German / Spanish distinctive marks.
            if (!"vi".equals(targetPrimary) && countChars(text, VIETNAMESE_CHARS) >= 2) return "vi";
            if (!"tr".equals(targetPrimary) && countChars(text, TURKISH_CHARS) >= 2) return "tr";
            if (!"pl".equals(targetPrimary) && countChars(text, POLISH_CHARS) >= 2) return "pl";
            if (!"de".equals(targetPrimary) && countChars(text, GERMAN_CHARS) >= 1 && targetScore == 0) return "de";
            if (!"es".equals(targetPrimary) && countChars(text, SPANISH_CHARS) >= 2 && targetScore == 0) return "es";
            if (!"pt".equals(targetPrimary) && countChars(text, PORTUGUESE_CHARS) >= 2 && targetScore == 0) return "pt";
        }
        return null;
    }

    /**
     * Background-only on-device language identification via Android API 29+ {@link TextClassifier}.
     * Never call on the UI/Compose thread. Returns {@code null} when unavailable, on JVM tests, or
     * when confidence is below {@value #PLATFORM_CONFIDENCE_THRESHOLD}.
     */
    @Nullable
    static String detectWithPlatformClassifier(@Nullable String text) {
        if (text == null || text.trim().isEmpty()) return null;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null;
        try {
            Context context = Utils.getContext();
            if (context == null) return null;
            TextClassificationManager manager = context.getSystemService(TextClassificationManager.class);
            if (manager == null) return null;
            TextClassifier classifier = manager.getTextClassifier();
            if (classifier == null) return null;
            String sample = text.length() > 500 ? text.substring(0, 500) : text;
            TextLanguage result = classifier.detectLanguage(
                    new TextLanguage.Request.Builder(sample).build()
            );
            if (result == null || result.getLocaleHypothesisCount() <= 0) return null;
            ULocale top = result.getLocale(0);
            if (top == null) return null;
            float confidence = result.getConfidenceScore(top);
            if (confidence < PLATFORM_CONFIDENCE_THRESHOLD) return null;
            return TranslatorConfig.normalizeLanguage(top.toLanguageTag());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int countChars(String text, String alphabet) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (alphabet.indexOf(text.charAt(i)) >= 0) count++;
        }
        return count;
    }

    private static Map<Character.UnicodeScript, Integer> countScripts(String text) {
        Map<Character.UnicodeScript, Integer> counts = new EnumMap<>(Character.UnicodeScript.class);
        for (int index = 0; index < text.length(); ) {
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            Character.UnicodeScript script = Character.UnicodeScript.of(codePoint);
            if (script == Character.UnicodeScript.COMMON
                    || script == Character.UnicodeScript.INHERITED
                    || script == Character.UnicodeScript.UNKNOWN) {
                continue;
            }
            counts.put(script, counts.getOrDefault(script, 0) + 1);
        }
        return counts;
    }

    private static Map<String, Set<String>> buildLatinStopwords() {
        Map<String, Set<String>> map = new HashMap<>();
        map.put("en", wordSet(
                "the", "and", "that", "have", "with", "this", "from", "they", "would", "there",
                "their", "what", "about", "which", "when", "make", "could", "just", "know",
                "people", "into", "your", "some", "them", "than", "then", "only", "because",
                "these", "those", "should", "really", "didn't", "don't", "doesn't", "can't",
                "won't", "isn't", "aren't", "wasn't", "weren't", "you're", "they're", "we're",
                "it's", "that's", "there's", "everyone", "something", "nothing", "everything"
        ));
        map.put("es", wordSet(
                "que", "qué", "para", "pero", "como", "cómo", "porque", "cuando", "cuándo",
                "también", "tambien", "estoy", "está", "esta", "están", "estan", "estamos",
                "todos", "todas", "muy", "más", "hola", "gracias", "buenos", "buenas", "puede",
                "pueden", "tiene", "tienen", "sobre", "entre", "desde", "hasta", "donde", "dónde",
                "quien", "quién", "algo", "nada", "siempre", "nunca", "ahora", "aquí", "aqui",
                "esto", "ellos", "ellas", "nosotros", "usted", "ustedes", "los", "las", "una",
                "unos", "unas", "del", "pero", "sino", "aunque", "mejor", "peor", "mucho",
                "mucha", "muchos", "muchas", "poco", "bien", "todo", "toda", "este", "estas",
                "estos", "hacer", "hace", "creo", "quiero", "vamos", "había", "habia"
        ));
        map.put("fr", wordSet(
                "les", "des", "une", "dans", "avec", "sur", "pas", "mais",
                "tout", "tous", "toute", "toutes", "cette", "cet", "ces", "vous", "nous", "ils",
                "elles", "suis", "sont", "était", "etait", "être", "etre", "avoir", "fait",
                "faire", "comme", "aussi", "très", "tres", "bien", "donc", "alors", "quand",
                "quoi", "pourquoi", "comment", "ici", "toujours", "jamais", "rien", "quelque",
                "merci", "bonjour", "salut", "c'est", "n'est", "qu'il", "qu'on", "d'un", "d'une",
                "j'ai", "l'on", "voilà", "voila", "vraiment", "beaucoup", "peut", "peuvent",
                "chez", "entre", "sans", "sous", "depuis", "encore", "déjà", "deja", "voir"
        ));
        map.put("de", wordSet(
                "und", "der", "das", "nicht", "ich", "ist", "ein", "eine", "einen", "einem",
                "einer", "auch", "auf", "für", "fuer", "mit", "sich", "des", "dem",
                "aber", "noch", "nach", "wie", "über", "ueber", "oder", "nur", "sehr", "mehr",
                "schon", "wenn", "weil", "dann", "hier", "heute", "immer", "wieder", "wir",
                "ihr", "sind", "wird", "werden", "kann", "können", "koennen", "muss", "müssen",
                "haben", "hatte", "wurde", "diese", "dieser", "dieses", "alle", "alles", "viele",
                "danke", "bitte", "hallo", "gute", "guten", "etwas", "nichts", "einfach", "wirklich"
        ));
        map.put("pt", wordSet(
                "não", "nao", "que", "para", "uma", "por", "mais", "como", "foi",
                "são", "sao", "tem", "seu", "sua", "seus", "suas", "isso", "esse", "essa",
                "este", "esta", "muito", "muita", "muitos", "muitas", "também", "tambem",
                "quando", "onde", "porque", "obrigado", "obrigada", "você", "voce", "vocês",
                "voces", "eles", "elas", "nós", "nos", "tudo", "todos", "todas", "agora",
                "sempre", "nunca", "ainda", "aqui", "fazer", "pode", "podem", "melhor", "bom",
                "boa", "olá", "ola", "então", "entao", "sobre", "entre", "depois", "antes", "pelo", "pela"
        ));
        map.put("it", wordSet(
                "che", "una", "sono", "anche", "questo", "questa",
                "questi", "queste", "quello", "quella", "molto", "tutto", "tutti", "tutte",
                "sempre", "mai", "grazie", "ciao", "buongiorno", "perché", "perche", "quando",
                "dove", "cosa", "bene", "meglio", "essere", "avere", "fare", "può", "puo",
                "possono", "della", "delle", "degli", "dello", "nella", "nelle", "sulla",
                "ancora", "dopo", "prima", "senza", "proprio", "davvero", "quindi", "però", "pero"
        ));
        map.put("nl", wordSet(
                "het", "een", "dat", "niet", "voor", "zijn", "met", "maar", "ook",
                "als", "naar", "bij", "uit", "nog", "wel", "meer", "heeft", "hebben", "wordt",
                "worden", "deze", "dit", "alles", "iedereen", "altijd", "nooit", "heel", "erg",
                "goed", "beter", "waarom", "wanneer", "waar", "omdat", "toch", "gewoon", "echt",
                "bedankt", "dank", "hallo", "mijn", "jouw", "onze", "jullie", "zij", "hun"
        ));
        map.put("id", wordSet(
                "yang", "dan", "untuk", "dengan", "tidak", "ini", "itu", "dari", "pada", "juga",
                "bisa", "akan", "sudah", "sangat", "kalau", "karena", "atau", "kita", "kami",
                "mereka", "saya", "kamu", "anda", "semua", "banyak", "sekali", "bagus", "lebih",
                "lagi", "hanya", "masih", "belum", "harus", "dapat", "jadi", "sama", "tapi",
                "tetapi", "terima", "kasih", "selamat", "memang", "banget", "gimana", "kenapa"
        ));
        map.put("tr", wordSet(
                "bir", "ve", "bu", "için", "icin", "ile", "çok", "cok", "ama", "daha", "gibi",
                "olan", "olarak", "kadar", "sonra", "önce", "şimdi", "simdi", "nasıl",
                "nasil", "neden", "değil", "degil", "evet", "hayır", "hayir", "teşekkür",
                "tesekkur", "merhaba", "herkes", "hiç", "hic", "hep", "zaten", "gerçekten",
                "gercekten", "güzel", "guzel", "harika", "benim", "senin", "bizim", "onlar"
        ));
        map.put("vi", wordSet(
                "của", "cua", "và", "là", "có", "không", "khong", "được", "duoc", "cho", "này",
                "trong", "những", "nhung", "người", "nguoi", "một", "mot", "với", "voi", "như",
                "nhu", "rất", "cũng", "cung", "đã", "đang", "sẽ", "nhiều", "nhieu",
                "chỉ", "khi", "nếu", "neu", "vì", "nhưng", "tôi", "bạn", "chúng", "cảm", "ơn"
        ));
        map.put("pl", wordSet(
                "nie", "się", "sie", "jest", "jak", "ale", "tylko", "bardzo", "tego", "tym",
                "już", "juz", "jeszcze", "może", "moze", "można", "mozna", "przez", "przed",
                "wszystko", "wszyscy", "zawsze", "nigdy", "teraz", "tutaj", "dlaczego", "kiedy",
                "gdzie", "dzięki", "dzieki", "cześć", "czesc", "dobrze", "lepiej", "naprawdę",
                "naprawde", "będzie", "bedzie", "który", "ktory", "która", "ktora", "które", "ktore"
        ));
        map.put("tl", wordSet(
                "ang", "mga", "nang", "para", "pero", "hindi", "naman", "talaga",
                "salamat", "kumusta", "kamusta", "kaya", "kasi", "dahil", "kapag", "kung",
                "dito", "diyan", "doon", "lahat", "sobra", "sobrang", "maganda", "masaya",
                "grabe", "sana", "yung", "iyong", "aming", "natin", "kayo", "sila", "ako"
        ));
        map.put("sv", wordSet(
                "och", "att", "som", "för", "inte", "eller",
                "också", "ocksa", "från", "fran", "här", "där", "dar", "när",
                "varför", "varfor", "alla", "allt", "mycket", "väldigt", "valdigt", "tack",
                "hej", "bättre", "battre", "alltid", "aldrig", "kanske", "verkligen", "bara"
        ));
        map.put("ro", wordSet(
                "este", "sunt", "pentru", "dar", "mai", "foarte", "mult", "toate",
                "toți", "toti", "acum", "aici", "mereu", "niciodată", "niciodata", "mulțumesc",
                "multumesc", "bună", "buna", "salut", "când", "cand", "unde", "dacă", "daca",
                "doar", "încă", "inca", "deja", "bine", "nimic", "ceva", "fără", "fara"
        ));
        map.put("ca", wordSet(
                "amb", "però", "pero", "aquest", "aquesta", "aquests", "aquestes", "molt",
                "molts", "sempre", "mai", "gràcies", "gracies", "bona", "tots", "totes",
                "quan", "perquè", "perque", "també", "tambe", "ara", "aquí", "aqui",
                "ningú", "ningu", "només", "nomes", "encara", "millor", "això", "aixo"
        ));
        return Collections.unmodifiableMap(map);
    }

    private static Set<String> wordSet(String... words) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(words)));
    }
}
