package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Multilingual natural-language ("describe what you want") settings search layer supporting all
 * app languages ({@code en}, {@code ru}, {@code uk}, {@code zh-Hant}) with zero downloads or
 * native libraries, plus an optional on-demand BYOK AI fallback when the user already configured
 * an AI service.
 */
final class RamblerSmartSearch {
    private static final int MAX_AI_RESULTS = 4;

    interface AiRunner {
        RamblerWritingToolsByokClient.CallResult run(
                RamblerWritingToolsByokClient.Config config,
                String systemPrompt,
                String userPrompt);
    }

    static volatile AiRunner aiRunnerOverrideForTesting;

    static final class AiMatch {
        final RamblerSettingsSearch.Entry entry;
        final String reason;

        AiMatch(RamblerSettingsSearch.Entry entry, String reason) {
            this.entry = entry;
            this.reason = reason == null ? "" : reason.trim();
        }
    }

    static final class AiSearchResult {
        final boolean success;
        final List<AiMatch> matches;
        final String errorMessage;
        final String serviceName;

        AiSearchResult(
                boolean success,
                List<AiMatch> matches,
                String errorMessage,
                String serviceName) {
            this.success = success;
            this.matches = matches == null ? Collections.<AiMatch>emptyList() : matches;
            this.errorMessage = errorMessage == null ? "" : errorMessage;
            this.serviceName = serviceName == null ? "" : serviceName;
        }
    }

    private static final class Intent {
        final String[] keys;
        final String[] triggers;

        Intent(String[] keys, String... triggers) {
            this.keys = keys;
            this.triggers = triggers;
        }
    }

    private static final Set<String> STOP_WORDS = new HashSet<String>(Arrays.asList(
            // English conversational fillers
            "how", "do", "does", "did", "i", "me", "my", "to", "the", "a", "an", "in", "on",
            "at", "of", "for", "from", "with", "without", "when", "where", "what", "which",
            "can", "could", "would", "should", "want", "need", "like", "please", "is", "are",
            "be", "it", "this", "that", "there", "turn", "switch", "toggle", "enable", "disable",
            "stop", "start", "make", "change", "set", "get", "rid", "remove", "hide", "show",
            "add", "adding", "put", "putting", "end",
            "keep", "use", "using", "off", "up", "into", "more", "less", "settings", "setting",
            "option", "feature", "rambler", "gboard",
            // Russian conversational fillers
            "как", "где", "что", "мне", "мой", "мои", "хочу", "нужно", "можно", "пожалуйста",
            "включить", "выключить", "отключить", "убрать", "удалить", "скрыть", "показать",
            "сделать", "изменить", "поменять", "настроить", "настройка", "настройки", "перестать",
            "не", "без", "на", "в", "во", "по", "для", "при", "или", "и", "чтобы", "чтоб",
            "когда", "после", "если", "это", "все", "всё",
            // Ukrainian conversational fillers
            "як", "де", "що", "мені", "мій", "мої", "потрібно", "будь", "ласка",
            "увімкнути", "вимкнути", "відключити", "прибрати", "видалити", "сховати", "показати",
            "зробити", "змінити", "налаштувати", "налаштування", "перестати",
            "та", "й", "або", "щоб", "коли", "після", "якщо", "це", "усе"
    ));

    private static final String[] CJK_FILLERS = {
            "怎麼", "如何", "請問", "我想", "想要", "可以", "不要", "別再", "停止",
            "關閉", "開啟", "打開", "打開", "啟用", "停用", "取消", "移除", "隱藏",
            "顯示", "調整", "修改", "更改", "設定", "功能", "選項", "自動", "讓", "把",
            "的", "了", "嗎", "呢", "在", "跟", "和"
    };

    /**
     * Multilingual semantic intent rules covering every Rambler feature across English, Russian,
     * Ukrainian, and Traditional Chinese.
     */
    private static final Intent[] INTENTS = new Intent[] {
            new Intent(
                    new String[]{"strip_trailing_period", "search_strip_period"},
                    "period", "periods", "full stop", "trailing dot", "dot at the end",
                    "punctuation", "no period", "end period", "extra dot",
                    "точк", "крапк", "пунктуац", "в конце", "у кінці",
                    "句號", "句點", "標點", "最後的點"),

            new Intent(
                    new String[]{"spacebar_long_press", "spacebar_mode", "spacebar_gestures"},
                    "spacebar", "space bar", "hold space", "press space", "push to talk", "ptt",
                    "hands free", "hands-free", "lock mic", "swipe left", "swipe up", "swipe right",
                    "пробел", "пробіл", "удержив", "утримув", "зажат", "затисн",
                    "свайп", "жест", "закреп", "закріп", "фиксац", "фіксац",
                    "空白鍵", "空格", "長按", "按住說話", "手勢", "滑動", "鎖定"),

            new Intent(
                    new String[]{"live_transcription_preview", "live_preview_style",
                            "live_preview_lines", "live_preview_active_badges"},
                    "live preview", "see words", "while talking", "while speaking", "as i talk",
                    "as i speak", "real time", "realtime", "captions", "subtitles", "floating pill",
                    "docked bar", "active badge", "preview badge", "live text",
                    "предпросмотр", "попередн", "во время речи", "під час мовлення",
                    "показывать текст", "показувати текст", "в реальном времени", "у реальному часі",
                    "плавающ", "плаваюч", "субтитр", "значк", "бейдж",
                    "即時預覽", "邊說邊看", "邊說邊顯示", "即時字幕", "浮動膠囊", "停靠列", "狀態徽章"),

            new Intent(
                    new String[]{"waveform_presets", "listening_animation", "processing_animation",
                            "listening_color", "processing_color", "hex_tuning"},
                    "waveform", "wave", "dots", "dot scope", "glow", "halo", "brighter", "dimmer",
                    "animation", "pulse", "color", "colour", "spacing", "sensitivity", "visual",
                    "анимац", "анімац", "волн", "хвил", "точк", "свечен", "світін", "подсвет",
                    "підсвіт", "ореол", "цвет", "колір", "ярк", "яскрав", "чувствительн", "чутлив",
                    "波形", "聲波", "動畫", "圓點", "發光", "光暈", "顏色", "配色", "間距", "靈敏度", "外觀"),

            new Intent(
                    new String[]{"dictation_haptics"},
                    "vibrate", "vibration", "vibrating", "haptic", "haptics", "buzz", "buzzing",
                    "tactile", "rumble", "feedback",
                    "вибрац", "вібрац", "вибро", "вібро", "отклик", "відгук", "тактильн",
                    "震動", "振動", "觸覺", "震一下"),

            new Intent(
                    new String[]{"dictation_sounds", "sound_style"},
                    "sound", "sounds", "beep", "beeping", "chime", "ding", "audio", "noise",
                    "silent", "mute", "thock",
                    "звук", "писк", "сигнал", "щелч", "клац",
                    "聲音", "音效", "提示音", "嗶聲", "靜音"),

            new Intent(
                    new String[]{"sound_volume", "dictation_sounds"},
                    "volume", "loud", "louder", "loudness", "quiet", "quieter",
                    "громк", "гучн", "тише", "тих",
                    "音量", "大聲", "小聲"),

            new Intent(
                    new String[]{"headphones_only", "dictation_sounds"},
                    "headphone", "headphones", "earbud", "earbuds", "bluetooth", "speaker",
                    "наушник", "навушник", "гарнитур", "гарнітур", "динамик", "динамік",
                    "耳機", "藍牙"),

            new Intent(
                    new String[]{"voice_translate", "post_action_chips"},
                    "translate", "translation", "translating", "bilingual", "foreign language",
                    "spanish", "french", "german", "japanese", "korean", "hindi", "arabic",
                    "перевод", "переклад", "перевести", "перекласти", "испанск", "француз",
                    "английск", "англійськ", "двуязыч", "двомов",
                    "翻譯", "翻成", "雙語", "外語", "英文", "日文", "韓文", "法文", "西班牙文"),

            new Intent(
                    new String[]{"post_action_chips", "post_action_bar_countdown", "custom_post_prompts"},
                    "quick action", "quick actions", "action bar", "action chip", "chips",
                    "countdown", "timer", "progress bar", "auto close", "auto dismiss",
                    "swipe down", "toolbar button", "after dictation", "after talking",
                    "быстрые действ", "швидкі дії", "панель действ", "панель дій",
                    "таймер", "обратный отсчет", "зворотний відлік", "полос", "смуг",
                    "смахнут", "свайп вниз", "после диктовки", "після диктування",
                    "快捷動作", "動作列", "快速動作", "倒數", "計時", "進度條", "自動收合", "往下滑", "下滑關閉"),

            new Intent(
                    new String[]{"writing_tools_saved_prompts", "writing_tools_saved_prompts_bar",
                            "writing_tools_main_placement"},
                    "saved prompt", "saved prompts", "rewrite", "rephrase", "polish", "shorten",
                    "shorter", "longer", "grammar", "proofread", "formal", "friendly", "ai write",
                    "промпт", "перепис", "рерайт", "улучш", "покращ", "сократ", "скорот",
                    "грамматик", "граматик", "исправ", "виправ",
                    "提示詞", "已儲存提示", "改寫", "潤飾", "縮短", "文法", "校正", "重寫"),

            new Intent(
                    new String[]{"writing_tools_byok_config"},
                    "api key", "apikey", "byok", "ai service", "provider", "model", "groq",
                    "gemini", "openai", "chatgpt", "openrouter", "ollama", "lm studio",
                    "local server", "backup service", "failover", "fallback", "rate limit",
                    "multiple keys", "second key", "quota",
                    "ключ", "апи", "нейросет", "сервис ии", "сервіс ші", "модел", "провайдер",
                    "резервн", "запасн", "лимит", "ліміт", "квот", "локальн",
                    "金鑰", "服務", "模型", "供應商", "備援", "速率上限", "額度", "本機伺服器"),

            new Intent(
                    new String[]{"app_rules", "default_instruction", "locale_rules", "disabled_apps"},
                    "writing style", "tone", "per app", "per-app", "whatsapp", "slack", "gmail",
                    "telegram", "email", "chat", "casual", "professional", "custom instruction",
                    "exclude app", "disable app", "turn off in app", "blacklist", "ignore app",
                    "стиль письм", "тон", "инструкц", "інструкц", "правил", "приложен", "додатк",
                    "исключ", "виключ", "отключить в приложен", "вимкнути в додатк", "черный список", "чорний список",
                    "寫作風格", "語氣", "依應用程式", "自訂指示", "規則", "排除應用程式", "停用應用程式"),

            new Intent(
                    new String[]{"pause_resume_dictation", "pause_transcript_peek"},
                    "pause", "resume", "take a break", "continue speaking", "continue talking",
                    "paused text", "peek", "word count", "captured words",
                    "пауз", "приостанов", "призупин", "продолж", "продовж", "перерыв", "перерв",
                    "фрагмент", "захвачен", "захоплен",
                    "暫停", "繼續說", "繼續聽寫", "預覽文字", "已說字數"),

            new Intent(
                    new String[]{"minimize_keyboard_button"},
                    "minimize", "collapse", "shrink", "hide keyboard", "fold keyboard",
                    "small bar", "more screen", "compact keyboard",
                    "свернут", "згорнут", "скрыть клав", "сховати клав", "уменьш", "зменш",
                    "компактн", "место на экране", "місце на екрані",
                    "縮小鍵盤", "收起鍵盤", "隱藏鍵盤", "折疊", "迷你列"),

            new Intent(
                    new String[]{"survive_screen_rotation", "rescue_detached_transcript"},
                    "rotate", "rotation", "screen turn", "landscape", "portrait", "orientation",
                    "lost text", "rescue", "clipboard rescue", "detached",
                    "поворот", "переворот", "ориентац", "орієнтац", "альбомн", "горизонтальн",
                    "спас", "врятув", "буфер", "пропадает текст", "зникає текст",
                    "旋轉", "橫向", "直向", "螢幕轉向", "搶救", "剪貼簿"),

            new Intent(
                    new String[]{"auto_parallel_retry", "max_duration"},
                    "network", "offline", "flaky", "wifi", "wi-fi", "signal", "retry", "drop",
                    "timeout", "cut off", "cuts off", "stops early", "max duration", "longer recording",
                    "recording length", "time limit",
                    "сеть", "мереж", "интернет", "інтернет", "связь", "зв язок", "повтор",
                    "длительн", "триваліст", "лимит времени", "ліміт часу", "обрыва", "перерива",
                    "網路", "斷線", "重試", "連線不穩", "錄音時長", "最長時間", "太快停止", "中斷"),

            new Intent(
                    new String[]{"voice_send", "voice_search", "auto_search"},
                    "send by voice", "say send", "auto send", "hands free send", "voice search",
                    "say search", "auto search", "submit search", "chrome", "youtube",
                    "отправить голосом", "відправити голосом", "автоотправ", "автовідправ",
                    "поиск голосом", "пошук голосом", "автопоиск", "автопошук",
                    "語音傳送", "說傳送", "自動傳送", "語音搜尋", "自動搜尋"),

            new Intent(
                    new String[]{"voice_snippets", "find_replace", "auto_learn"},
                    "snippet", "snippets", "macro", "macros", "shortcut", "shortcuts", "expand",
                    "replace", "find and replace", "substitution", "regex", "misspell", "typo",
                    "auto learn", "learn fixes", "remember my edits", "always writes wrong",
                    "сниппет", "сніпет", "макрос", "шаблон", "сокращен", "скорочен",
                    "замен", "замін", "исправлен", "виправлен", "автообуч", "автонавч",
                    "запомина", "запам ятов",
                    "片段", "捷徑", "巨集", "展開", "尋找並取代", "替換", "自動學習", "記住修正"),

            new Intent(
                    new String[]{"use_dictionary", "stored_words", "strict_guard", "dual_stream",
                            "auto_sync_contacts", "sync_contacts"},
                    "dictionary", "custom word", "custom words", "vocabulary", "jargon", "slang",
                    "name", "names", "contact", "contacts", "address book", "people", "mishear",
                    "mishears", "wrong word", "phonetic", "accuracy",
                    "словар", "словник", "свои слова", "власні слова", "имен", "імен",
                    "контакт", "людей", "ошиб", "помилк", "неправильно слышит", "неправильно чує",
                    "詞典", "辭典", "字典", "自訂詞彙", "專有名詞", "聯絡人", "人名", "聽錯", "辨識度"),

            new Intent(
                    new String[]{"append_only", "cursor_editing", "smart_cursor",
                            "reselect_after_edit", "keep_transcript_undo"},
                    "append", "overwrite", "overwriting", "replace existing", "cursor", "caret",
                    "mid text", "middle of text", "selection", "undo", "revert", "raw transcript",
                    "дописыв", "дописув", "перезапис", "стирает", "стирає", "курсор",
                    "выделен", "виділен", "отмен", "скасув", "вернуть", "повернут",
                    "附加", "覆寫", "蓋掉", "游標", "選取文字", "復原", "還原原文"),

            new Intent(
                    new String[]{"dictation_stats", "dictation_history"},
                    "stats", "statistics", "wpm", "words per minute", "speed", "time saved",
                    "streak", "chart", "latency", "history", "past dictation", "recent", "log",
                    "previous text", "transcripts",
                    "статист", "скорост", "швидкіст", "слов в минуту", "слів за хвилину",
                    "сэконом", "зеконом", "график", "графік", "истор", "істор", "прошлые", "минулі",
                    "統計", "速度", "字數", "省下時間", "紀錄", "記錄", "歷史", "過去聽寫"),

            new Intent(
                    new String[]{"backup_export", "backup_import", "restore_defaults"},
                    "backup", "export", "import", "save settings", "transfer", "new phone",
                    "restore", "reset", "defaults", "factory", "start over", "json",
                    "резервн", "бэкап", "бекап", "экспорт", "експорт", "импорт", "імпорт",
                    "перенос", "перенес", "восстанов", "віднов", "сброс", "скинут", "по умолчанию",
                    "за замовчуванням",
                    "備份", "匯出", "匯入", "轉移", "換手機", "還原", "重置", "恢復預設"),

            new Intent(
                    new String[]{RamblerSettingsCatalog.KEY_UI_LANGUAGE},
                    "ui language", "app language", "interface language", "change language",
                    "russian", "ukrainian", "chinese", "english",
                    "язык интерфейс", "язык прилож", "сменить язык", "русск", "украин",
                    "мова інтерфейс", "мова додатк", "змінити мову", "україн", "російськ",
                    "介面語言", "切換語言", "繁體中文", "中文", "英文", "俄文", "烏克蘭文"),

            new Intent(
                    new String[]{RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR},
                    "accent color", "accent colour", "theme color", "theme colour",
                    "change accent", "change theme color", "ui color", "settings color",
                    "monochrome theme", "material you color",
                    "цвет акцента", "цвет темы", "сменить цвет", "акцентный цвет",
                    "колір акценту", "колір теми", "змінити колір",
                    "強調色", "主題顏色", "介面顏色", "更改顏色", "換顏色"),

            new Intent(
                    new String[]{RamblerSettingsCatalog.KEY_REPORT_PROBLEM,
                            RamblerSettingsCatalog.KEY_TRY_SANDBOX, "toolbar_button"},
                    "report", "bug", "debug", "log", "logs", "crash", "broken", "not working",
                    "problem", "issue", "help", "sandbox", "test mic", "try dictating",
                    "toolbar icon", "pin button",
                    "отчет", "звіт", "проблем", "ошибк", "помилк", "не работает", "не працює",
                    "лог", "песочниц", "пісочниц", "проверить", "перевірити", "попробовать", "спробувати",
                    "回報", "問題", "錯誤", "日誌", "故障", "無法使用", "沙盒", "測試", "試用")
    };

    private RamblerSmartSearch() {
    }

    static boolean containsCjk(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (isCjk(cp)) {
                return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }

    private static boolean isCjk(int cp) {
        return (cp >= 0x4E00 && cp <= 0x9FFF)
                || (cp >= 0x3400 && cp <= 0x4DBF)
                || (cp >= 0xF900 && cp <= 0xFAFF);
    }

    /**
     * Extracts content tokens for natural-language matching: drops conversational stop-words across
     * {@code en}/{@code ru}/{@code uk}/{@code zh-Hant} and expands unspaced CJK phrases into
     * 2-character bigrams so Traditional Chinese sentences match reliably.
     */
    static List<String> extractContentTokens(String rawQuery) {
        String normalized = RamblerSettingsSearch.normalize(rawQuery);
        if (normalized.isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        for (String rawTok : normalized.split(" ")) {
            if (rawTok.isEmpty()) {
                continue;
            }
            if (containsCjk(rawTok)) {
                String stripped = stripCjkFillers(rawTok);
                if (!stripped.isEmpty()) {
                    out.add(stripped);
                    addCjkBigrams(stripped, out);
                } else {
                    addCjkBigrams(rawTok, out);
                }
            } else if (!STOP_WORDS.contains(rawTok) && rawTok.length() >= 2) {
                out.add(rawTok);
            }
        }
        return new ArrayList<String>(out);
    }

    private static String stripCjkFillers(String token) {
        String cur = token;
        for (String filler : CJK_FILLERS) {
            cur = cur.replace(filler, " ");
        }
        return cur.replaceAll("\\s+", " ").trim();
    }

    private static void addCjkBigrams(String text, Set<String> out) {
        for (String seg : text.split(" ")) {
            if (seg.isEmpty()) {
                continue;
            }
            if (seg.length() <= 2) {
                out.add(seg);
                continue;
            }
            for (int i = 0; i < seg.length() - 1; i++) {
                int cp1 = seg.codePointAt(i);
                int c1Len = Character.charCount(cp1);
                if (i + c1Len >= seg.length()) {
                    break;
                }
                int cp2 = seg.codePointAt(i + c1Len);
                if (isCjk(cp1) && isCjk(cp2)) {
                    out.add(seg.substring(i, i + c1Len + Character.charCount(cp2)));
                }
            }
        }
    }

    /**
     * Matches natural-language queries against the multilingual intent concept table and returns
     * ranked {@link RamblerSettingsSearch.Match} items whose target entries exist in {@code entries}.
     */
    static List<RamblerSettingsSearch.Match> matchIntents(
            List<RamblerSettingsSearch.Entry> entries, String rawQuery) {
        String normalized = RamblerSettingsSearch.normalize(rawQuery);
        if (entries == null || entries.isEmpty() || normalized.isEmpty()) {
            return Collections.emptyList();
        }
        String spaced = " " + normalized + " ";
        String compact = normalized.replace(" ", "");
        boolean hasCjk = containsCjk(normalized);

        Map<String, Integer> keyScores = new LinkedHashMap<String, Integer>();
        for (Intent intent : INTENTS) {
            int hitScore = 0;
            for (String trigger : intent.triggers) {
                String normTrigger = RamblerSettingsSearch.normalize(trigger);
                if (normTrigger.isEmpty()) {
                    continue;
                }
                boolean triggerCjk = containsCjk(normTrigger);
                boolean matched;
                int weight;
                if (triggerCjk) {
                    matched = hasCjk && compact.contains(normTrigger.replace(" ", ""));
                    weight = normTrigger.length() >= 3 ? 95 : 75;
                } else if (normTrigger.contains(" ")) {
                    int lastSpace = normTrigger.lastIndexOf(' ');
                    boolean lastWordStem = (normTrigger.length() - lastSpace - 1) >= 4;
                    matched = spaced.contains(" " + normTrigger + " ")
                            || (lastWordStem && spaced.contains(" " + normTrigger));
                    weight = 110;
                } else if (normTrigger.length() >= 4) {
                    // Prefix/stem match handles English plurals and Russian/Ukrainian inflections
                    matched = spaced.contains(" " + normTrigger);
                    weight = normTrigger.length() >= 6 ? 80 : 65;
                } else {
                    matched = spaced.contains(" " + normTrigger + " ");
                    weight = 55;
                }
                if (matched) {
                    hitScore += weight;
                }
            }
            if (hitScore <= 0) {
                continue;
            }
            for (int i = 0; i < intent.keys.length; i++) {
                String key = intent.keys[i];
                int rankBonus = (i == 0) ? 120 : Math.max(0, (intent.keys.length - i) * 12);
                int total = hitScore + rankBonus;
                Integer prev = keyScores.get(key);
                if (prev == null || total > prev.intValue()) {
                    keyScores.put(key, Integer.valueOf(total));
                }
            }
        }
        if (keyScores.isEmpty()) {
            return Collections.emptyList();
        }

        List<RamblerSettingsSearch.Match> out = new ArrayList<RamblerSettingsSearch.Match>();
        for (Map.Entry<String, Integer> ks : keyScores.entrySet()) {
            RamblerSettingsSearch.Entry entry = findEntryByKey(entries, ks.getKey());
            if (entry != null) {
                out.add(new RamblerSettingsSearch.Match(
                        entry, entry.summary, false, ks.getValue().intValue()));
            }
        }
        Collections.sort(out, (a, b) -> Integer.compare(b.score(), a.score()));
        return out;
    }

    /** True when the query looks descriptive enough to offer optional BYOK AI search. */
    static boolean shouldOfferAiSearch(String rawQuery) {
        String normalized = RamblerSettingsSearch.normalize(rawQuery);
        if (normalized.isEmpty()) {
            return false;
        }
        if (containsCjk(normalized)) {
            return normalized.replace(" ", "").length() >= 3;
        }
        return normalized.split(" ").length >= 2 && normalized.length() >= 6;
    }

    /**
     * Runs an on-demand BYOK AI query over ONLY the static settings catalog (never user history,
     * saved prompts, dictionary words, or API keys) to find the top matching settings in the
     * active app language.
     */
    static AiSearchResult askAi(
            Context context,
            RamblerWritingToolsByokClient.Config config,
            List<RamblerSettingsSearch.Entry> entries,
            String rawQuery) {
        String serviceName = config != null ? config.serviceName() : "AI";
        if (config == null || !config.isReady()) {
            return new AiSearchResult(false, Collections.<AiMatch>emptyList(), "AI not ready", serviceName);
        }
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.isEmpty() || entries == null || entries.isEmpty()) {
            return new AiSearchResult(false, Collections.<AiMatch>emptyList(), "Empty query", serviceName);
        }

        String langTag = RamblerText.resolveLanguageTag(context);
        String langName = RamblerText.nativeDisplayName(langTag);
        String catalog = buildPrivacySafeCatalog(context, entries);

        String systemPrompt =
                "You help users find Android keyboard settings by meaning.\n"
                + "Given the settings catalog below, pick up to 3 settings that best match what the user describes.\n"
                + "Reply ONLY with a valid JSON array of objects: [{\"key\":\"<exact_key>\",\"reason\":\"<short 1-line reason in "
                + langName + ">\"}].\n"
                + "Use ONLY exact keys from the catalog. If nothing matches, reply [].\n\n"
                + "Catalog:\n" + catalog;

        AiRunner runner = aiRunnerOverrideForTesting;
        RamblerWritingToolsByokClient.CallResult res = runner != null
                ? runner.run(config, systemPrompt, query)
                : RamblerWritingToolsByokClient.callCustom(config, systemPrompt, query);

        String usedService = (res != null && res.service != null)
                ? res.service.serviceName()
                : serviceName;
        if (res == null || !res.success || res.text == null || res.text.trim().isEmpty()) {
            String err = RamblerByokError.message(context, res, config);
            return new AiSearchResult(false, Collections.<AiMatch>emptyList(), err, usedService);
        }
        List<AiMatch> parsed = parseAiMatches(res.text, entries);
        return new AiSearchResult(true, parsed, "", usedService);
    }

    /**
     * Lists the settings for the AI service. The search entries are read from the settings pages, so
     * their texts can hold what the user saved: an instruction, dictionary words, a prompt. Only
     * their keys are used here. Every title and summary comes from the app's own strings.
     */
    static String buildPrivacySafeCatalog(
            Context context, List<RamblerSettingsSearch.Entry> entries) {
        Map<String, RamblerSettingsCatalog.SettingSearchItem> own =
                new HashMap<String, RamblerSettingsCatalog.SettingSearchItem>();
        for (RamblerSettingsCatalog.SettingSearchItem item
                : RamblerSettingsCatalog.allSearchableSettings(context)) {
            if (!own.containsKey(item.key)) {
                own.put(item.key, item);
            }
        }
        StringBuilder sb = new StringBuilder();
        Set<String> seenKeys = new HashSet<String>();
        for (RamblerSettingsSearch.Entry e : entries) {
            if (e == null || e.key == null || e.key.isEmpty()
                    || RamblerSettingsSearch.KEY_HISTORY_TEXT.equals(e.key)
                    || !seenKeys.add(e.key)) {
                continue;
            }
            RamblerSettingsCatalog.SettingSearchItem item = own.get(e.key);
            sb.append("- ").append(e.key).append(": ")
                    .append(item == null ? e.key.replace('_', ' ') : item.title);
            if (item != null && item.summary != null && !item.summary.isEmpty()) {
                String shortSum = item.summary.replace('\n', ' ').trim();
                if (shortSum.length() > 90) {
                    shortSum = shortSum.substring(0, 90) + "…";
                }
                sb.append(" — ").append(shortSum);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    static List<AiMatch> parseAiMatches(
            String rawResponse, List<RamblerSettingsSearch.Entry> entries) {
        if (rawResponse == null || rawResponse.trim().isEmpty() || entries == null) {
            return Collections.emptyList();
        }
        String text = rawResponse.trim();
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start < 0 || end <= start) {
            return Collections.emptyList();
        }
        String jsonSlice = text.substring(start, end + 1);
        List<AiMatch> out = new ArrayList<AiMatch>();
        Set<String> seen = new HashSet<String>();
        try {
            JSONArray arr = new JSONArray(jsonSlice);
            for (int i = 0; i < arr.length() && out.size() < MAX_AI_RESULTS; i++) {
                JSONObject obj = arr.optJSONObject(i);
                String key;
                String reason = "";
                if (obj != null) {
                    key = obj.optString("key", "").trim();
                    reason = obj.optString("reason", "").trim();
                } else {
                    key = arr.optString(i, "").trim();
                }
                if (key.isEmpty() || !seen.add(key)) {
                    continue;
                }
                RamblerSettingsSearch.Entry entry = findEntryByKey(entries, key);
                if (entry != null) {
                    out.add(new AiMatch(entry, reason));
                }
            }
        } catch (Throwable ignored) {
            // Invalid JSON -> return whatever valid matches were collected.
        }
        return out;
    }

    private static RamblerSettingsSearch.Entry findEntryByKey(
            List<RamblerSettingsSearch.Entry> entries, String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }
        for (RamblerSettingsSearch.Entry e : entries) {
            if (e != null && key.equals(e.key)) {
                return e;
            }
        }
        return null;
    }
}
