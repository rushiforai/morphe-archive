package app.ayufa.extension.twitch;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Built-in multi-language localization for Ayufa Twitch Settings.
 * Automatically detects the Android system language (Locale.getDefault()) and falls back to English.
 * Supported languages: en, ja, ko, zh-CN, zh-TW, es, fr, de, pt, ru.
 */
@SuppressWarnings("unused")
public final class TwitchI18n {
    public static final String LANG_SYSTEM = "system";

    public static final String[] LANGUAGE_CODES = {
            LANG_SYSTEM, "en", "ja", "ko", "zh-CN", "zh-TW", "es", "fr", "de", "pt", "ru"
    };

    public static final String[] LANGUAGE_NATIVE_NAMES = {
            null,
            "English",
            "日本語",
            "한국어",
            "简体中文",
            "繁體中文",
            "Español",
            "Français",
            "Deutsch",
            "Português",
            "Русский"
    };

    // Header & Status
    public static final String MENU_TITLE = "menu_title";
    public static final String HEADER_TITLE = "header_title";
    public static final String HEADER_SUBTITLE = "header_subtitle";
    public static final String STATUS_ACTIVE = "status_active";
    public static final String STATUS_PAUSED = "status_paused";
    public static final String STATUS_CHECKING = "status_checking";
    public static final String STATUS_UNHEALTHY = "status_unhealthy";
    public static final String STATUS_UNREACHABLE = "status_unreachable";
    public static final String STATUS_UNKNOWN = "status_unknown";
    public static final String BTN_TEST_CONNECTION = "btn_test_connection";
    public static final String STAT_LATENCY = "stat_latency";
    public static final String STAT_REDIRECTED = "stat_redirected";

    // Sections
    public static final String SEC_TURBO_PROXY = "sec_turbo_proxy";
    public static final String SEC_EXTRA_BLOCKING = "sec_extra_blocking";
    public static final String SEC_CHAT_REWARDS = "sec_chat_rewards";
    public static final String SEC_PLAYBACK_NAV = "sec_playback_nav";
    public static final String SEC_INTERFACE_THEME = "sec_interface_theme";
    public static final String SEC_APPEARANCE = "sec_appearance";

    // Turbo & Ads
    public static final String OPT_PROXY_ENABLED = "opt_proxy_enabled";
    public static final String OPT_PROXY_ENABLED_DESC = "opt_proxy_enabled_desc";
    public static final String OPT_AUTO_FALLBACK = "opt_auto_fallback";
    public static final String OPT_AUTO_FALLBACK_DESC = "opt_auto_fallback_desc";
    public static final String OPT_SERVER_URL = "opt_server_url";
    public static final String OPT_SERVER_URL_DESC = "opt_server_url_desc";
    public static final String OPT_DISPLAY_ADS = "opt_display_ads";
    public static final String OPT_DISPLAY_ADS_DESC = "opt_display_ads_desc";
    public static final String OPT_CLIENT_ADS = "opt_client_ads";
    public static final String OPT_CLIENT_ADS_DESC = "opt_client_ads_desc";

    // Chat & Rewards
    public static final String OPT_AUTO_CLAIM = "opt_auto_claim";
    public static final String OPT_AUTO_CLAIM_DESC = "opt_auto_claim_desc";
    public static final String OPT_AUTO_CLAIM_DROPS = "opt_auto_claim_drops";
    public static final String OPT_AUTO_CLAIM_DROPS_DESC = "opt_auto_claim_drops_desc";
    public static final String OPT_SHOW_DELETED = "opt_show_deleted";
    public static final String OPT_SHOW_DELETED_DESC = "opt_show_deleted_desc";
    public static final String OPT_IGNORE_CLEARS = "opt_ignore_clears";
    public static final String OPT_IGNORE_CLEARS_DESC = "opt_ignore_clears_desc";
    public static final String OPT_CHAT_TIMESTAMPS = "opt_chat_timestamps";
    public static final String OPT_CHAT_TIMESTAMPS_DESC = "opt_chat_timestamps_desc";

    // Playback & Navigation
    public static final String OPT_BG_AUDIO = "opt_bg_audio";
    public static final String OPT_BG_AUDIO_DESC = "opt_bg_audio_desc";
    public static final String BG_AUDIO_NEVER = "bg_audio_never";
    public static final String BG_AUDIO_ALWAYS = "bg_audio_always";
    public static final String BG_AUDIO_HEADPHONES = "bg_audio_headphones";
    public static final String OPT_STARTUP_TAB = "opt_startup_tab";
    public static final String OPT_STARTUP_TAB_DESC = "opt_startup_tab_desc";
    public static final String TAB_HOME = "tab_home";
    public static final String TAB_BROWSE = "tab_browse";
    public static final String TAB_FOLLOWING = "tab_following";
    public static final String TAB_ACTIVITY = "tab_activity";

    // Interface & Theme
    public static final String OPT_AMOLED = "opt_amoled";
    public static final String OPT_AMOLED_DESC = "opt_amoled_desc";
    public static final String OPT_EXACT_COUNTS = "opt_exact_counts";
    public static final String OPT_EXACT_COUNTS_DESC = "opt_exact_counts_desc";
    public static final String OPT_BLOCK_UPDATES = "opt_block_updates";
    public static final String OPT_BLOCK_UPDATES_DESC = "opt_block_updates_desc";

    // Language & Dialogs
    public static final String OPT_LANGUAGE = "opt_language";
    public static final String OPT_LANGUAGE_DESC = "opt_language_desc";
    public static final String LANG_SYSTEM_LABEL = "lang_system_label";
    public static final String DIALOG_SERVER_TITLE = "dialog_server_title";
    public static final String DIALOG_SERVER_HINT = "dialog_server_hint";
    public static final String DIALOG_SERVER_INVALID = "dialog_server_invalid";
    public static final String DIALOG_BTN_SAVE = "dialog_btn_save";
    public static final String DIALOG_BTN_CANCEL = "dialog_btn_cancel";
    public static final String DIALOG_BTN_RESET = "dialog_btn_reset";
    public static final String DIALOG_LANG_TITLE = "dialog_lang_title";
    public static final String FOOTER_NOTE = "footer_note";

    private static final Map<String, Map<String, String>> TABLES = new HashMap<>();

    static {
        initEn();
        initJa();
        initKo();
        initZhCn();
        initZhTw();
        initEs();
        initFr();
        initDe();
        initPt();
        initRu();
    }

    private TwitchI18n() {
    }

    public static String menuTitle() {
        return t(MENU_TITLE);
    }

    public static String resolveLanguage() {
        String selected = TwitchSettings.getLanguageCode();
        if (selected != null && !selected.isEmpty() && !LANG_SYSTEM.equals(selected) && TABLES.containsKey(selected)) {
            return selected;
        }
        return detectSystemLanguage();
    }

    public static String detectSystemLanguage() {
        Locale locale = Locale.getDefault();
        if (locale == null) return "en";
        String lang = locale.getLanguage().toLowerCase(Locale.ROOT);
        String country = locale.getCountry().toUpperCase(Locale.ROOT);
        String script = locale.getScript();
        if ("zh".equals(lang)) {
            if ("Hant".equalsIgnoreCase(script) || "TW".equals(country) || "HK".equals(country) || "MO".equals(country)) {
                return "zh-TW";
            }
            return "zh-CN";
        }
        if (TABLES.containsKey(lang)) return lang;
        return "en";
    }

    public static String t(String key) {
        String lang = resolveLanguage();
        Map<String, String> table = TABLES.get(lang);
        if (table != null) {
            String value = table.get(key);
            if (value != null) return value;
        }
        Map<String, String> fallback = TABLES.get("en");
        if (fallback != null) {
            String value = fallback.get(key);
            if (value != null) return value;
        }
        return key;
    }

    public static String currentLanguageDisplay() {
        String selected = TwitchSettings.getLanguageCode();
        if (selected == null || selected.isEmpty() || LANG_SYSTEM.equals(selected)) {
            return t(LANG_SYSTEM_LABEL) + " (" + nativeNameFor(detectSystemLanguage()) + ")";
        }
        return nativeNameFor(selected);
    }

    public static String nativeNameFor(String code) {
        if (LANG_SYSTEM.equals(code)) {
            return t(LANG_SYSTEM_LABEL) + " (" + nativeNameFor(detectSystemLanguage()) + ")";
        }
        for (int i = 1; i < LANGUAGE_CODES.length; i++) {
            if (LANGUAGE_CODES[i].equals(code)) return LANGUAGE_NATIVE_NAMES[i];
        }
        return "English";
    }

    private static Map<String, String> putLang(String code) {
        Map<String, String> m = new HashMap<>();
        TABLES.put(code, m);
        return m;
    }

    private static void initEn() {
        Map<String, String> m = putLang("en");
        m.put(MENU_TITLE, "Ayufa Settings");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo Playlist Proxy & Stream Enhancement Suite");
        m.put(STATUS_ACTIVE, "ACTIVE · AD-FREE READY");
        m.put(STATUS_PAUSED, "PAUSED");
        m.put(STATUS_CHECKING, "CHECKING SERVER...");
        m.put(STATUS_UNHEALTHY, "SERVER NEEDS ATTENTION");
        m.put(STATUS_UNREACHABLE, "SERVER UNREACHABLE");
        m.put(STATUS_UNKNOWN, "NOT CHECKED YET");
        m.put(BTN_TEST_CONNECTION, "Test Connection");
        m.put(STAT_LATENCY, "Latency");
        m.put(STAT_REDIRECTED, "Streams Proxied");
        m.put(SEC_TURBO_PROXY, "TURBO PLAYLIST PROXY");
        m.put(SEC_EXTRA_BLOCKING, "EXTRA AD BLOCKING");
        m.put(SEC_CHAT_REWARDS, "CHAT & REWARDS");
        m.put(SEC_PLAYBACK_NAV, "PLAYBACK & NAVIGATION");
        m.put(SEC_INTERFACE_THEME, "INTERFACE & THEME");
        m.put(SEC_APPEARANCE, "LANGUAGE");
        m.put(OPT_PROXY_ENABLED, "Enable Turbo Playlist Proxy");
        m.put(OPT_PROXY_ENABLED_DESC, "Fetches ad-free live playlists via a Turbo proxy server instead of blocking ads in-app. Video streams directly from Twitch CDN.");
        m.put(OPT_AUTO_FALLBACK, "Auto-Fallback on Error");
        m.put(OPT_AUTO_FALLBACK_DESC, "Step aside and play normally if the proxy is unreachable or loses Turbo.");
        m.put(OPT_SERVER_URL, "Proxy Server URL");
        m.put(OPT_SERVER_URL_DESC, "Tap to edit or switch to your self-hosted server.");
        m.put(OPT_DISPLAY_ADS, "Block Display & Feed Ads");
        m.put(OPT_DISPLAY_ADS_DESC, "Block banner, squeezeback, audio, and feed ad requests.");
        m.put(OPT_CLIENT_ADS, "Block Client-Side Ads");
        m.put(OPT_CLIENT_ADS_DESC, "Decline native client ad eligibility requests.");
        m.put(OPT_AUTO_CLAIM, "Auto-Claim Channel Points");
        m.put(OPT_AUTO_CLAIM_DESC, "Automatically claim bonus chests when they appear in chat.");
        m.put(OPT_AUTO_CLAIM_DROPS, "Auto-Claim Drops");
        m.put(OPT_AUTO_CLAIM_DROPS_DESC, "Automatically claim eligible Drops from channel notifications.");
        m.put(OPT_SHOW_DELETED, "Show Deleted Messages");
        m.put(OPT_SHOW_DELETED_DESC, "Keep moderated chat messages struck through instead of hiding them.");
        m.put(OPT_IGNORE_CLEARS, "Ignore Chat Clears");
        m.put(OPT_IGNORE_CLEARS_DESC, "Keep chat history when a moderator clears the chat.");
        m.put(OPT_CHAT_TIMESTAMPS, "Chat Timestamps");
        m.put(OPT_CHAT_TIMESTAMPS_DESC, "Show the time in front of every live chat message.");
        m.put(OPT_BG_AUDIO, "Background Audio Default");
        m.put(OPT_BG_AUDIO_DESC, "Default setting when leaving a stream.");
        m.put(BG_AUDIO_NEVER, "Never (Stock)");
        m.put(BG_AUDIO_ALWAYS, "Always");
        m.put(BG_AUDIO_HEADPHONES, "Headphones / Speaker");
        m.put(OPT_STARTUP_TAB, "Startup Tab");
        m.put(OPT_STARTUP_TAB_DESC, "Choose which screen opens when launching Twitch.");
        m.put(TAB_HOME, "Home");
        m.put(TAB_BROWSE, "Browse");
        m.put(TAB_FOLLOWING, "Following");
        m.put(TAB_ACTIVITY, "Activity");
        m.put(OPT_AMOLED, "AMOLED Black Theme");
        m.put(OPT_AMOLED_DESC, "Use pure black (#000000) backgrounds in dark mode. Restart recommended.");
        m.put(OPT_EXACT_COUNTS, "Show Exact Counts");
        m.put(OPT_EXACT_COUNTS_DESC, "Show full viewer and follower numbers (e.g. 24,213 instead of 24.2K).");
        m.put(OPT_BLOCK_UPDATES, "Block Update Prompts");
        m.put(OPT_BLOCK_UPDATES_DESC, "Hide optional and forced app update dialogs.");
        m.put(OPT_LANGUAGE, "Display Language");
        m.put(OPT_LANGUAGE_DESC, "Automatically follows system language by default.");
        m.put(LANG_SYSTEM_LABEL, "System Default");
        m.put(DIALOG_SERVER_TITLE, "Proxy Server URL");
        m.put(DIALOG_SERVER_HINT, "https://adblock.muleyo.dev");
        m.put(DIALOG_SERVER_INVALID, "Enter a valid https:// server address (without path).");
        m.put(DIALOG_BTN_SAVE, "Save");
        m.put(DIALOG_BTN_CANCEL, "Cancel");
        m.put(DIALOG_BTN_RESET, "Reset Default");
        m.put(DIALOG_LANG_TITLE, "Select Language");
        m.put(FOOTER_NOTE, "Only the channel name is sent to the playlist server — your login token and cookies are never forwarded.");
    }

    private static void initJa() {
        Map<String, String> m = putLang("ja");
        m.put(MENU_TITLE, "Ayufa設定");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo プレイリストプロキシ＆Twitch 拡張スイート");
        m.put(STATUS_ACTIVE, "稼働中 · 広告なし準備完了");
        m.put(STATUS_PAUSED, "一時停止中");
        m.put(STATUS_CHECKING, "サーバー確認中...");
        m.put(STATUS_UNHEALTHY, "サーバー要確認 (Turbo切れ等)");
        m.put(STATUS_UNREACHABLE, "サーバーに接続できません");
        m.put(STATUS_UNKNOWN, "未確認");
        m.put(BTN_TEST_CONNECTION, "接続テスト");
        m.put(STAT_LATENCY, "応答速度");
        m.put(STAT_REDIRECTED, "適用済み配信");
        m.put(SEC_TURBO_PROXY, "TURBO プレイリストプロキシ");
        m.put(SEC_EXTRA_BLOCKING, "追加の広告ブロック");
        m.put(SEC_CHAT_REWARDS, "チャット＆リワード");
        m.put(SEC_PLAYBACK_NAV, "再生＆ナビゲーション");
        m.put(SEC_INTERFACE_THEME, "外観＆テーマ");
        m.put(SEC_APPEARANCE, "言語設定");
        m.put(OPT_PROXY_ENABLED, "Turbo プレイリストプロキシを有効化");
        m.put(OPT_PROXY_ENABLED_DESC, "アプリ内で広告を遮断するのではなく、プロキシサーバー経由で広告なしのライブプレイリストを取得します。映像本体は Twitch から直接配信されます。");
        m.put(OPT_AUTO_FALLBACK, "障害時の自動フォールバック");
        m.put(OPT_AUTO_FALLBACK_DESC, "サーバー停止や Turbo 切れを検知した場合、自動で通常再生へ切り替えます。");
        m.put(OPT_SERVER_URL, "プロキシサーバー URL");
        m.put(OPT_SERVER_URL_DESC, "タップして接続先 URL を変更（自前サーバーにも対応）。");
        m.put(OPT_DISPLAY_ADS, "ディスプレイ・フィード広告をブロック");
        m.put(OPT_DISPLAY_ADS_DESC, "バナー・スクイーズバック・音声・フィード広告を遮断します。");
        m.put(OPT_CLIENT_ADS, "クライアント側広告を拒否");
        m.put(OPT_CLIENT_ADS_DESC, "ネイティブプレイヤーの広告要求を拒否します。");
        m.put(OPT_AUTO_CLAIM, "チャンネルポイント自動受け取り");
        m.put(OPT_AUTO_CLAIM_DESC, "チャットにボーナス宝箱が出たら自動で受け取ります。");
        m.put(OPT_AUTO_CLAIM_DROPS, "Drops 自動受け取り");
        m.put(OPT_AUTO_CLAIM_DROPS_DESC, "チャンネル通知に受け取り可能な Drops が表示されたら自動で受け取ります。");
        m.put(OPT_SHOW_DELETED, "削除されたメッセージを表示");
        m.put(OPT_SHOW_DELETED_DESC, "削除されたコメントに取り消し線を付けて残します。");
        m.put(OPT_IGNORE_CLEARS, "チャット一括消去を無視");
        m.put(OPT_IGNORE_CLEARS_DESC, "モデレーターによるチャット消去（CLEARCHAT）後も履歴を保持します。");
        m.put(OPT_CHAT_TIMESTAMPS, "チャットにタイムスタンプを表示");
        m.put(OPT_CHAT_TIMESTAMPS_DESC, "ライブチャットの各コメントに送信時刻を表示します。");
        m.put(OPT_BG_AUDIO, "バックグラウンド音声再生の既定値");
        m.put(OPT_BG_AUDIO_DESC, "アプリを離れた際の音声再生の初期設定を選びます。");
        m.put(BG_AUDIO_NEVER, "オフ（標準）");
        m.put(BG_AUDIO_ALWAYS, "常に再生");
        m.put(BG_AUDIO_HEADPHONES, "ヘッドホン・スピーカー接続時");
        m.put(OPT_STARTUP_TAB, "起動時の初期タブ");
        m.put(OPT_STARTUP_TAB_DESC, "Twitch 起動時に最初に開く画面を選びます。");
        m.put(TAB_HOME, "ホーム");
        m.put(TAB_BROWSE, "ブラウズ");
        m.put(TAB_FOLLOWING, "フォロー中");
        m.put(TAB_ACTIVITY, "アクティビティ");
        m.put(OPT_AMOLED, "AMOLED 完全ブラックテーマ");
        m.put(OPT_AMOLED_DESC, "ダークモード時の背景を純黒（#000000）にします（再起動推奨）。");
        m.put(OPT_EXACT_COUNTS, "正確な視聴者数・フォロワー数");
        m.put(OPT_EXACT_COUNTS_DESC, "24.2K のような省略ではなく 24,213 のように正確に数値表示します。");
        m.put(OPT_BLOCK_UPDATES, "アプリ更新ポップアップをブロック");
        m.put(OPT_BLOCK_UPDATES_DESC, "任意および必須のアップデート案内を非表示にします。");
        m.put(OPT_LANGUAGE, "表示言語");
        m.put(OPT_LANGUAGE_DESC, "既定では端末のシステム言語に自動で合わせます。");
        m.put(LANG_SYSTEM_LABEL, "システム設定に従う");
        m.put(DIALOG_SERVER_TITLE, "プロキシサーバー URL");
        m.put(DIALOG_SERVER_HINT, "https://adblock.muleyo.dev");
        m.put(DIALOG_SERVER_INVALID, "有効な https:// サーバーURL（パスなし）を入力してください。");
        m.put(DIALOG_BTN_SAVE, "保存");
        m.put(DIALOG_BTN_CANCEL, "キャンセル");
        m.put(DIALOG_BTN_RESET, "初期値に戻す");
        m.put(DIALOG_LANG_TITLE, "言語を選択");
        m.put(FOOTER_NOTE, "プロキシへ送信されるのはチャンネル名のみで、ログイン情報や再生トークンは一切送信されません。");
    }

    private static void initKo() {
        Map<String, String> m = putLang("ko");
        m.put(MENU_TITLE, "Ayufa 설정");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo 플레이리스트 프록시 및 스트림 확장");
        m.put(STATUS_ACTIVE, "활성 · 광고 제거 준비됨");
        m.put(STATUS_PAUSED, "일시 중지됨");
        m.put(STATUS_CHECKING, "서버 확인 중...");
        m.put(STATUS_UNHEALTHY, "서버 점검 필요");
        m.put(STATUS_UNREACHABLE, "서버에 연결할 수 없음");
        m.put(STATUS_UNKNOWN, "확인되지 않음");
        m.put(BTN_TEST_CONNECTION, "연결 테스트");
        m.put(STAT_LATENCY, "응답 시간");
        m.put(STAT_REDIRECTED, "프록시된 방송");
        m.put(SEC_TURBO_PROXY, "TURBO 플레이리스트 프록시");
        m.put(SEC_EXTRA_BLOCKING, "추가 광고 차단");
        m.put(SEC_CHAT_REWARDS, "채팅 및 보상");
        m.put(SEC_PLAYBACK_NAV, "재생 및 탐색");
        m.put(SEC_INTERFACE_THEME, "인터페이스 및 테마");
        m.put(SEC_APPEARANCE, "언어");
        m.put(OPT_PROXY_ENABLED, "Turbo 플레이리스트 프록시 사용");
        m.put(OPT_AUTO_FALLBACK, "오류 시 자동 복귀");
        m.put(OPT_SERVER_URL, "프록시 서버 URL");
        m.put(OPT_DISPLAY_ADS, "디스플레이 및 피드 광고 차단");
        m.put(OPT_CLIENT_ADS, "클라이언트 광고 거부");
        m.put(OPT_AUTO_CLAIM, "채널 포인트 자동 수령");
        m.put(OPT_AUTO_CLAIM_DROPS, "Drops 자동 수령");
        m.put(OPT_AUTO_CLAIM_DROPS_DESC, "채널 알림에 수령 가능한 Drops가 표시되면 자동으로 받습니다.");
        m.put(OPT_SHOW_DELETED, "삭제된 메시지 표시");
        m.put(OPT_IGNORE_CLEARS, "채팅 전체 삭제 무시");
        m.put(OPT_CHAT_TIMESTAMPS, "채팅 타임스탬프");
        m.put(OPT_BG_AUDIO, "백그라운드 오디오 기본값");
        m.put(BG_AUDIO_NEVER, "사용 안 함(기본)");
        m.put(BG_AUDIO_ALWAYS, "항상");
        m.put(BG_AUDIO_HEADPHONES, "헤드폰/스피커 연결 시");
        m.put(OPT_STARTUP_TAB, "시작 탭");
        m.put(TAB_HOME, "홈");
        m.put(TAB_BROWSE, "탐색");
        m.put(TAB_FOLLOWING, "팔로잉");
        m.put(TAB_ACTIVITY, "활동");
        m.put(OPT_AMOLED, "AMOLED 블랙 테마");
        m.put(OPT_EXACT_COUNTS, "정확한 시청자/팔로워 수");
        m.put(OPT_BLOCK_UPDATES, "업데이트 팝업 차단");
        m.put(OPT_LANGUAGE, "표시 언어");
        m.put(LANG_SYSTEM_LABEL, "시스템 기본값");
        m.put(DIALOG_SERVER_TITLE, "프록시 서버 URL");
        m.put(DIALOG_BTN_SAVE, "저장");
        m.put(DIALOG_BTN_CANCEL, "취소");
        m.put(DIALOG_BTN_RESET, "기본값");
        m.put(DIALOG_LANG_TITLE, "언어 선택");
    }

    private static void initZhCn() {
        Map<String, String> m = putLang("zh-CN");
        m.put(MENU_TITLE, "Ayufa 设置");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo 播放列表代理与直播增强套件");
        m.put(STATUS_ACTIVE, "运行中 · 无广告就绪");
        m.put(STATUS_PAUSED, "已暂停");
        m.put(STATUS_CHECKING, "正在检测服务器...");
        m.put(STATUS_UNHEALTHY, "服务器异常");
        m.put(STATUS_UNREACHABLE, "无法连接服务器");
        m.put(STATUS_UNKNOWN, "尚未检测");
        m.put(BTN_TEST_CONNECTION, "测试连接");
        m.put(STAT_LATENCY, "延迟");
        m.put(STAT_REDIRECTED, "已代理直播");
        m.put(SEC_TURBO_PROXY, "TURBO 播放列表代理");
        m.put(SEC_EXTRA_BLOCKING, "额外广告拦截");
        m.put(SEC_CHAT_REWARDS, "聊天与奖励");
        m.put(SEC_PLAYBACK_NAV, "播放与导航");
        m.put(SEC_INTERFACE_THEME, "界面与主题");
        m.put(SEC_APPEARANCE, "语言");
        m.put(OPT_PROXY_ENABLED, "启用 Turbo 播放列表代理");
        m.put(OPT_AUTO_FALLBACK, "异常时自动回退");
        m.put(OPT_SERVER_URL, "代理服务器 URL");
        m.put(OPT_DISPLAY_ADS, "拦截展示与信息流广告");
        m.put(OPT_CLIENT_ADS, "拒绝客户端广告");
        m.put(OPT_AUTO_CLAIM, "自动领取频道点数");
        m.put(OPT_AUTO_CLAIM_DROPS, "自动领取 Drops");
        m.put(OPT_AUTO_CLAIM_DROPS_DESC, "频道通知中出现可领取的 Drops 时自动领取。");
        m.put(OPT_SHOW_DELETED, "显示已删除消息");
        m.put(OPT_IGNORE_CLEARS, "忽略清屏事件");
        m.put(OPT_CHAT_TIMESTAMPS, "聊天时间戳");
        m.put(OPT_BG_AUDIO, "后台音频默认设置");
        m.put(BG_AUDIO_NEVER, "从不（默认）");
        m.put(BG_AUDIO_ALWAYS, "始终播放");
        m.put(BG_AUDIO_HEADPHONES, "连接耳机/扬声器时");
        m.put(OPT_STARTUP_TAB, "启动默认标签页");
        m.put(TAB_HOME, "首页");
        m.put(TAB_BROWSE, "浏览");
        m.put(TAB_FOLLOWING, "关注");
        m.put(TAB_ACTIVITY, "动态");
        m.put(OPT_AMOLED, "AMOLED 纯黑主题");
        m.put(OPT_EXACT_COUNTS, "显示精确人数");
        m.put(OPT_BLOCK_UPDATES, "屏蔽更新提示");
        m.put(OPT_LANGUAGE, "显示语言");
        m.put(LANG_SYSTEM_LABEL, "跟随系统");
        m.put(DIALOG_SERVER_TITLE, "代理服务器 URL");
        m.put(DIALOG_BTN_SAVE, "保存");
        m.put(DIALOG_BTN_CANCEL, "取消");
        m.put(DIALOG_BTN_RESET, "恢复默认");
        m.put(DIALOG_LANG_TITLE, "选择语言");
    }

    private static void initZhTw() {
        Map<String, String> m = putLang("zh-TW");
        m.put(MENU_TITLE, "Ayufa 設定");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo 播放清單代理與直播增強套件");
        m.put(STATUS_ACTIVE, "運作中 · 無廣告就緒");
        m.put(STATUS_PAUSED, "已暫停");
        m.put(STATUS_CHECKING, "正在檢查伺服器...");
        m.put(STATUS_UNHEALTHY, "伺服器異常");
        m.put(STATUS_UNREACHABLE, "無法連線至伺服器");
        m.put(STATUS_UNKNOWN, "尚未檢查");
        m.put(BTN_TEST_CONNECTION, "測試連線");
        m.put(STAT_LATENCY, "延遲");
        m.put(STAT_REDIRECTED, "已代理直播");
        m.put(SEC_TURBO_PROXY, "TURBO 播放清單代理");
        m.put(SEC_EXTRA_BLOCKING, "額外廣告攔截");
        m.put(SEC_CHAT_REWARDS, "聊天室與獎勵");
        m.put(SEC_PLAYBACK_NAV, "播放與導覽");
        m.put(SEC_INTERFACE_THEME, "介面與主題");
        m.put(SEC_APPEARANCE, "語言");
        m.put(OPT_PROXY_ENABLED, "啟用 Turbo 播放清單代理");
        m.put(OPT_AUTO_FALLBACK, "錯誤時自動回復");
        m.put(OPT_SERVER_URL, "代理伺服器 URL");
        m.put(OPT_DISPLAY_ADS, "攔截顯示與動態廣告");
        m.put(OPT_CLIENT_ADS, "拒絕用戶端廣告");
        m.put(OPT_AUTO_CLAIM, "自動領取頻道點數");
        m.put(OPT_AUTO_CLAIM_DROPS, "自動領取 Drops");
        m.put(OPT_AUTO_CLAIM_DROPS_DESC, "頻道通知出現可領取的 Drops 時自動領取。");
        m.put(OPT_SHOW_DELETED, "顯示已刪除訊息");
        m.put(OPT_IGNORE_CLEARS, "忽略清除聊天室");
        m.put(OPT_CHAT_TIMESTAMPS, "聊天時間戳記");
        m.put(OPT_BG_AUDIO, "背景音訊預設值");
        m.put(BG_AUDIO_NEVER, "永不（預設）");
        m.put(BG_AUDIO_ALWAYS, "一律播放");
        m.put(BG_AUDIO_HEADPHONES, "連接耳機／喇叭時");
        m.put(OPT_STARTUP_TAB, "啟動分頁");
        m.put(TAB_HOME, "首頁");
        m.put(TAB_BROWSE, "瀏覽");
        m.put(TAB_FOLLOWING, "追隨中");
        m.put(TAB_ACTIVITY, "動態");
        m.put(OPT_AMOLED, "AMOLED 純黑主題");
        m.put(OPT_EXACT_COUNTS, "顯示精確人數");
        m.put(OPT_BLOCK_UPDATES, "封鎖更新提示");
        m.put(OPT_LANGUAGE, "顯示語言");
        m.put(LANG_SYSTEM_LABEL, "跟隨系統");
        m.put(DIALOG_SERVER_TITLE, "代理伺服器 URL");
        m.put(DIALOG_BTN_SAVE, "儲存");
        m.put(DIALOG_BTN_CANCEL, "取消");
        m.put(DIALOG_BTN_RESET, "重設預設值");
        m.put(DIALOG_LANG_TITLE, "選擇語言");
    }

    private static void initEs() {
        Map<String, String> m = putLang("es");
        m.put(MENU_TITLE, "Ajustes de Ayufa");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Proxy Turbo y mejoras para Twitch");
        m.put(STATUS_ACTIVE, "ACTIVO · SIN ANUNCIOS");
        m.put(STATUS_PAUSED, "EN PAUSA");
        m.put(STATUS_CHECKING, "COMPROBANDO...");
        m.put(STATUS_UNHEALTHY, "REQUIERE ATENCIÓN");
        m.put(STATUS_UNREACHABLE, "INACCESIBLE");
        m.put(STATUS_UNKNOWN, "SIN COMPROBAR");
        m.put(BTN_TEST_CONNECTION, "Probar");
        m.put(STAT_LATENCY, "Latencia");
        m.put(STAT_REDIRECTED, "Directos proxy");
        m.put(SEC_TURBO_PROXY, "PROXY TURBO");
        m.put(SEC_EXTRA_BLOCKING, "BLOQUEO ADICIONAL");
        m.put(SEC_CHAT_REWARDS, "CHAT Y RECOMPENSAS");
        m.put(SEC_PLAYBACK_NAV, "REPRODUCCIÓN Y NAVEGACIÓN");
        m.put(SEC_INTERFACE_THEME, "INTERFAZ Y TEMA");
        m.put(SEC_APPEARANCE, "IDIOMA");
        m.put(OPT_PROXY_ENABLED, "Activar proxy de playlist Turbo");
        m.put(OPT_AUTO_FALLBACK, "Respaldo automático");
        m.put(OPT_SERVER_URL, "URL del servidor proxy");
        m.put(OPT_DISPLAY_ADS, "Bloquear anuncios visuales");
        m.put(OPT_CLIENT_ADS, "Bloquear anuncios del cliente");
        m.put(OPT_AUTO_CLAIM, "Reclamar puntos automáticamente");
        m.put(OPT_AUTO_CLAIM_DROPS, "Reclamar Drops automáticamente");
        m.put(OPT_SHOW_DELETED, "Mostrar mensajes eliminados");
        m.put(OPT_IGNORE_CLEARS, "Ignorar borrados de chat");
        m.put(OPT_CHAT_TIMESTAMPS, "Marcas de tiempo en chat");
        m.put(OPT_BG_AUDIO, "Audio en segundo plano");
        m.put(BG_AUDIO_NEVER, "Nunca");
        m.put(BG_AUDIO_ALWAYS, "Siempre");
        m.put(BG_AUDIO_HEADPHONES, "Auriculares / Altavoz");
        m.put(OPT_STARTUP_TAB, "Pestaña de inicio");
        m.put(TAB_HOME, "Inicio");
        m.put(TAB_BROWSE, "Explorar");
        m.put(TAB_FOLLOWING, "Siguiendo");
        m.put(TAB_ACTIVITY, "Actividad");
        m.put(OPT_AMOLED, "Tema negro AMOLED");
        m.put(OPT_EXACT_COUNTS, "Mostrar cifras exactas");
        m.put(OPT_BLOCK_UPDATES, "Bloquear avisos de actualización");
        m.put(OPT_LANGUAGE, "Idioma");
        m.put(LANG_SYSTEM_LABEL, "Sistema");
        m.put(DIALOG_SERVER_TITLE, "URL del servidor proxy");
        m.put(DIALOG_BTN_SAVE, "Guardar");
        m.put(DIALOG_BTN_CANCEL, "Cancelar");
        m.put(DIALOG_BTN_RESET, "Restablecer");
        m.put(DIALOG_LANG_TITLE, "Seleccionar idioma");
    }

    private static void initFr() {
        Map<String, String> m = putLang("fr");
        m.put(MENU_TITLE, "Paramètres Ayufa");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Proxy Turbo et suite Twitch");
        m.put(STATUS_ACTIVE, "ACTIF · SANS PUB");
        m.put(STATUS_PAUSED, "EN PAUSE");
        m.put(STATUS_CHECKING, "VÉRIFICATION...");
        m.put(STATUS_UNHEALTHY, "À VÉRIFIER");
        m.put(STATUS_UNREACHABLE, "INJOIGNABLE");
        m.put(STATUS_UNKNOWN, "NON VÉRIFIÉ");
        m.put(BTN_TEST_CONNECTION, "Tester");
        m.put(STAT_LATENCY, "Latence");
        m.put(STAT_REDIRECTED, "Streams relayés");
        m.put(SEC_TURBO_PROXY, "PROXY TURBO");
        m.put(SEC_EXTRA_BLOCKING, "BLOCAGE SUPPLÉMENTAIRE");
        m.put(SEC_CHAT_REWARDS, "CHAT ET RÉCOMPENSES");
        m.put(SEC_PLAYBACK_NAV, "LECTURE ET NAVIGATION");
        m.put(SEC_INTERFACE_THEME, "INTERFACE ET THÈME");
        m.put(SEC_APPEARANCE, "LANGUE");
        m.put(OPT_PROXY_ENABLED, "Activer le proxy de playlist Turbo");
        m.put(OPT_AUTO_FALLBACK, "Repli automatique");
        m.put(OPT_SERVER_URL, "URL du serveur proxy");
        m.put(OPT_DISPLAY_ADS, "Bloquer les pubs d'affichage");
        m.put(OPT_CLIENT_ADS, "Bloquer les pubs client");
        m.put(OPT_AUTO_CLAIM, "Récupérer les points auto");
        m.put(OPT_AUTO_CLAIM_DROPS, "Récupérer les Drops auto");
        m.put(OPT_SHOW_DELETED, "Afficher les messages supprimés");
        m.put(OPT_IGNORE_CLEARS, "Ignorer les effacements du chat");
        m.put(OPT_CHAT_TIMESTAMPS, "Horodatage du chat");
        m.put(OPT_BG_AUDIO, "Audio en arrière-plan");
        m.put(BG_AUDIO_NEVER, "Jamais");
        m.put(BG_AUDIO_ALWAYS, "Toujours");
        m.put(BG_AUDIO_HEADPHONES, "Casque / Haut-parleur");
        m.put(OPT_STARTUP_TAB, "Onglet de démarrage");
        m.put(TAB_HOME, "Accueil");
        m.put(TAB_BROWSE, "Parcourir");
        m.put(TAB_FOLLOWING, "Suivis");
        m.put(TAB_ACTIVITY, "Activité");
        m.put(OPT_AMOLED, "Thème noir AMOLED");
        m.put(OPT_EXACT_COUNTS, "Compteurs exacts");
        m.put(OPT_BLOCK_UPDATES, "Bloquer les mises à jour");
        m.put(OPT_LANGUAGE, "Langue");
        m.put(LANG_SYSTEM_LABEL, "Système");
        m.put(DIALOG_SERVER_TITLE, "URL du serveur proxy");
        m.put(DIALOG_BTN_SAVE, "Enregistrer");
        m.put(DIALOG_BTN_CANCEL, "Annuler");
        m.put(DIALOG_BTN_RESET, "Réinitialiser");
        m.put(DIALOG_LANG_TITLE, "Choisir la langue");
    }

    private static void initDe() {
        Map<String, String> m = putLang("de");
        m.put(MENU_TITLE, "Ayufa-Einstellungen");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo-Playlist-Proxy & Twitch-Suite");
        m.put(STATUS_ACTIVE, "AKTIV · WERBEFREI");
        m.put(STATUS_PAUSED, "PAUSIERT");
        m.put(STATUS_CHECKING, "PRÜFE SERVER...");
        m.put(STATUS_UNHEALTHY, "PRÜFUNG NÖTIG");
        m.put(STATUS_UNREACHABLE, "NICHT ERREICHBAR");
        m.put(STATUS_UNKNOWN, "UNGEPRÜFT");
        m.put(BTN_TEST_CONNECTION, "Testen");
        m.put(STAT_LATENCY, "Latenz");
        m.put(STAT_REDIRECTED, "Streams umgeleitet");
        m.put(SEC_TURBO_PROXY, "TURBO-PROXY");
        m.put(SEC_EXTRA_BLOCKING, "ZUSÄTZLICHER WERBEBLOCKER");
        m.put(SEC_CHAT_REWARDS, "CHAT & PUNKTE");
        m.put(SEC_PLAYBACK_NAV, "WIEDERGABE & START");
        m.put(SEC_INTERFACE_THEME, "OBERFLÄCHE & DESIGN");
        m.put(SEC_APPEARANCE, "SPRACHE");
        m.put(OPT_PROXY_ENABLED, "Turbo-Playlist-Proxy aktivieren");
        m.put(OPT_AUTO_FALLBACK, "Auto-Fallback bei Fehler");
        m.put(OPT_SERVER_URL, "Proxy-Server-URL");
        m.put(OPT_DISPLAY_ADS, "Display- & Feed-Werbung blockieren");
        m.put(OPT_CLIENT_ADS, "Client-Werbung ablehnen");
        m.put(OPT_AUTO_CLAIM, "Kanalpunkte automatisch abholen");
        m.put(OPT_AUTO_CLAIM_DROPS, "Drops automatisch abholen");
        m.put(OPT_SHOW_DELETED, "Gelöschte Nachrichten anzeigen");
        m.put(OPT_IGNORE_CLEARS, "Chat-Löschungen ignorieren");
        m.put(OPT_CHAT_TIMESTAMPS, "Chat-Zeitstempel");
        m.put(OPT_BG_AUDIO, "Hintergrund-Audio");
        m.put(BG_AUDIO_NEVER, "Nie");
        m.put(BG_AUDIO_ALWAYS, "Immer");
        m.put(BG_AUDIO_HEADPHONES, "Kopfhörer / Lautsprecher");
        m.put(OPT_STARTUP_TAB, "Start-Tab");
        m.put(TAB_HOME, "Startseite");
        m.put(TAB_BROWSE, "Durchsuchen");
        m.put(TAB_FOLLOWING, "Folge ich");
        m.put(TAB_ACTIVITY, "Aktivität");
        m.put(OPT_AMOLED, "AMOLED-Schwarz-Theme");
        m.put(OPT_EXACT_COUNTS, "Genaue Zahlen anzeigen");
        m.put(OPT_BLOCK_UPDATES, "Update-Hinweise blockieren");
        m.put(OPT_LANGUAGE, "Sprache");
        m.put(LANG_SYSTEM_LABEL, "Systemstandard");
        m.put(DIALOG_SERVER_TITLE, "Proxy-Server-URL");
        m.put(DIALOG_BTN_SAVE, "Speichern");
        m.put(DIALOG_BTN_CANCEL, "Abbrechen");
        m.put(DIALOG_BTN_RESET, "Zurücksetzen");
        m.put(DIALOG_LANG_TITLE, "Sprache wählen");
    }

    private static void initPt() {
        Map<String, String> m = putLang("pt");
        m.put(MENU_TITLE, "Configurações Ayufa");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Proxy Turbo e recursos Twitch");
        m.put(STATUS_ACTIVE, "ATIVO · SEM ANÚNCIOS");
        m.put(STATUS_PAUSED, "PAUSADO");
        m.put(STATUS_CHECKING, "VERIFICANDO...");
        m.put(STATUS_UNHEALTHY, "ATENÇÃO");
        m.put(STATUS_UNREACHABLE, "INACESSÍVEL");
        m.put(STATUS_UNKNOWN, "NÃO VERIFICADO");
        m.put(BTN_TEST_CONNECTION, "Testar");
        m.put(STAT_LATENCY, "Latência");
        m.put(STAT_REDIRECTED, "Lives via proxy");
        m.put(SEC_TURBO_PROXY, "PROXY TURBO");
        m.put(SEC_EXTRA_BLOCKING, "BLOQUEIO EXTRA");
        m.put(SEC_CHAT_REWARDS, "CHAT E RECOMPENSAS");
        m.put(SEC_PLAYBACK_NAV, "REPRODUÇÃO E NAVEGAÇÃO");
        m.put(SEC_INTERFACE_THEME, "INTERFACE E TEMA");
        m.put(SEC_APPEARANCE, "IDIOMA");
        m.put(OPT_PROXY_ENABLED, "Ativar proxy de playlist Turbo");
        m.put(OPT_AUTO_FALLBACK, "Fallback automático");
        m.put(OPT_SERVER_URL, "URL do servidor proxy");
        m.put(OPT_DISPLAY_ADS, "Bloquear anúncios visuais");
        m.put(OPT_CLIENT_ADS, "Bloquear anúncios do cliente");
        m.put(OPT_AUTO_CLAIM, "Resgatar pontos automaticamente");
        m.put(OPT_AUTO_CLAIM_DROPS, "Resgatar Drops automaticamente");
        m.put(OPT_SHOW_DELETED, "Mostrar mensagens excluídas");
        m.put(OPT_IGNORE_CLEARS, "Ignorar limpeza do chat");
        m.put(OPT_CHAT_TIMESTAMPS, "Horário no chat");
        m.put(OPT_BG_AUDIO, "Áudio em segundo plano");
        m.put(BG_AUDIO_NEVER, "Nunca");
        m.put(BG_AUDIO_ALWAYS, "Sempre");
        m.put(BG_AUDIO_HEADPHONES, "Fones / Alto-falante");
        m.put(OPT_STARTUP_TAB, "Aba inicial");
        m.put(TAB_HOME, "Início");
        m.put(TAB_BROWSE, "Procurar");
        m.put(TAB_FOLLOWING, "Seguindo");
        m.put(TAB_ACTIVITY, "Atividade");
        m.put(OPT_AMOLED, "Tema preto AMOLED");
        m.put(OPT_EXACT_COUNTS, "Mostrar números exatos");
        m.put(OPT_BLOCK_UPDATES, "Bloquear avisos de atualização");
        m.put(OPT_LANGUAGE, "Idioma");
        m.put(LANG_SYSTEM_LABEL, "Sistema");
        m.put(DIALOG_SERVER_TITLE, "URL do servidor proxy");
        m.put(DIALOG_BTN_SAVE, "Salvar");
        m.put(DIALOG_BTN_CANCEL, "Cancelar");
        m.put(DIALOG_BTN_RESET, "Restaurar");
        m.put(DIALOG_LANG_TITLE, "Selecionar idioma");
    }

    private static void initRu() {
        Map<String, String> m = putLang("ru");
        m.put(MENU_TITLE, "Настройки Ayufa");
        m.put(HEADER_TITLE, "AYUFA TWITCH");
        m.put(HEADER_SUBTITLE, "Turbo-прокси и расширения Twitch");
        m.put(STATUS_ACTIVE, "АКТИВНО · БЕЗ РЕКЛАМЫ");
        m.put(STATUS_PAUSED, "ПРИОСТАНОВЛЕНО");
        m.put(STATUS_CHECKING, "ПРОВЕРКА...");
        m.put(STATUS_UNHEALTHY, "ТРЕБУЕТ ВНИМАНИЯ");
        m.put(STATUS_UNREACHABLE, "НЕДОСТУПЕН");
        m.put(STATUS_UNKNOWN, "НЕ ПРОВЕРЕНО");
        m.put(BTN_TEST_CONNECTION, "Проверить");
        m.put(STAT_LATENCY, "Задержка");
        m.put(STAT_REDIRECTED, "Стримов");
        m.put(SEC_TURBO_PROXY, "TURBO-ПРОКСИ");
        m.put(SEC_EXTRA_BLOCKING, "ДОП. БЛОКИРОВКА");
        m.put(SEC_CHAT_REWARDS, "ЧАТ И НАГРАДЫ");
        m.put(SEC_PLAYBACK_NAV, "ВОСПРОИЗВЕДЕНИЕ И НАВИГАЦИЯ");
        m.put(SEC_INTERFACE_THEME, "ИНТЕРФЕЙС И ТЕМА");
        m.put(SEC_APPEARANCE, "ЯЗЫК");
        m.put(OPT_PROXY_ENABLED, "Включить Turbo-прокси плейлистов");
        m.put(OPT_AUTO_FALLBACK, "Автооткат при сбое");
        m.put(OPT_SERVER_URL, "URL прокси-сервера");
        m.put(OPT_DISPLAY_ADS, "Блокировать баннеры и ленту");
        m.put(OPT_CLIENT_ADS, "Отклонять клиентскую рекламу");
        m.put(OPT_AUTO_CLAIM, "Автосбор баллов канала");
        m.put(OPT_AUTO_CLAIM_DROPS, "Автосбор Drops");
        m.put(OPT_SHOW_DELETED, "Показывать удалённые сообщения");
        m.put(OPT_IGNORE_CLEARS, "Игнорировать очистку чата");
        m.put(OPT_CHAT_TIMESTAMPS, "Время сообщений в чате");
        m.put(OPT_BG_AUDIO, "Фоновый звук");
        m.put(BG_AUDIO_NEVER, "Никогда");
        m.put(BG_AUDIO_ALWAYS, "Всегда");
        m.put(BG_AUDIO_HEADPHONES, "Наушники / динамик");
        m.put(OPT_STARTUP_TAB, "Стартовая вкладка");
        m.put(TAB_HOME, "Главная");
        m.put(TAB_BROWSE, "Обзор");
        m.put(TAB_FOLLOWING, "Отслеживаемое");
        m.put(TAB_ACTIVITY, "Активность");
        m.put(OPT_AMOLED, "AMOLED чёрная тема");
        m.put(OPT_EXACT_COUNTS, "Точные счётчики");
        m.put(OPT_BLOCK_UPDATES, "Блокировать запросы обновлений");
        m.put(OPT_LANGUAGE, "Язык");
        m.put(LANG_SYSTEM_LABEL, "Системный");
        m.put(DIALOG_SERVER_TITLE, "URL прокси-сервера");
        m.put(DIALOG_BTN_SAVE, "Сохранить");
        m.put(DIALOG_BTN_CANCEL, "Отмена");
        m.put(DIALOG_BTN_RESET, "Сбросить");
        m.put(DIALOG_LANG_TITLE, "Выберите язык");
    }
}
